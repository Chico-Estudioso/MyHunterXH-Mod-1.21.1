package com.myhunterxh.nen.innate;

import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.birth.BirthHatsu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.ToIntFunction;

/**
 * Lo que se elige cada vez que se renace, y todas sus reglas: <b>recordar</b> un Hatsu de la vida que se deja, con su maestría, o <b>abrirse</b> a uno de
 * los dos tipos vecinos, que pasa a costar como el propio. Lo elegido es para siempre. <b>Nada de esto pega más fuerte.</b>
 *
 * <p>Lo recordado vuelve con la estrella que pide su rango: uno de Principiante responde al momento; los demás se saben, pero duermen hasta tenerla.</p>
 */
public final class Recall {

    private Recall() {}

    // ── Qué se puede elegir ───────────────────────────────────────────────────

    /** Cuántas le quedan por elegir: una por cada vez que ha renacido. */
    public static int pending(INenCapability cap) { return Math.max(0, cap.innate().rebirths() - cap.innate().chosen()); }

    /** ¿Le queda algo por elegir, y algo entre lo que elegir? Sin lo segundo no se le pide nada: nadie se queda esperando. */
    public static boolean mustChoose(INenCapability cap) { return pending(cap) > 0 && !(doors(cap).isEmpty() && memories(cap).isEmpty()); }

    /** Los Hatsus que puede recordar, los más usados primero. Son los de la vida que dejó; si no quedaron apuntados, los que sabe ahora. */
    public static List<HatsuTechnique> memories(INenCapability cap) {
        List<HatsuTechnique> left = memories(cap, cap.innate().past().keySet(), id -> cap.innate().past().get(id));
        return left.isEmpty() ? memories(cap, cap.getLearnedHatsu(), cap::getAbilityUsage) : left;
    }

    private static List<HatsuTechnique> memories(INenCapability cap, Iterable<String> ids, ToIntFunction<String> uses) {
        Map<HatsuTechnique, Integer> known = new HashMap<>();
        for (String id : ids) if (isTaught(id) && !cap.innate().remembers(id)) known.put(Objects.requireNonNull(HatsuRegistry.get(id)), uses.applyAsInt(id));
        return known.keySet().stream().sorted(Comparator.<HatsuTechnique>comparingInt(t -> -known.get(t)).thenComparing(HatsuTechnique::rank).thenComparing(HatsuTechnique::id)).toList();
    }

    /** De los que enseña alguien. Los del Creador se quedan por su cuenta, y los del cuerpo nunca se pierden. */
    static boolean isTaught(String id) {
        HatsuTechnique tech = HatsuRegistry.get(id);
        return tech != null && !(tech instanceof BirthHatsu) && !HatsuSheets.isWaiting(id);
    }

    /** Veces que había usado uno de los que puede recordar. */
    public static int uses(INenCapability cap, String id) { return Math.max(cap.getAbilityUsage(id), cap.innate().past().getOrDefault(id, 0)); }

    /** Los tipos a los que aún puede abrirse: los dos vecinos del suyo. */
    public static List<NenType> doors(INenCapability cap) {
        NenType own = cap.getNenType();
        return own == NenType.UNKNOWN ? List.of() : NenType.hexagon().stream().filter(t -> own.isAdjacentTo(t) && !cap.innate().opened().contains(t)).toList();
    }

    // ── Elegir ────────────────────────────────────────────────────────────────

    /** Ese Hatsu ya no se le olvida. Falso si no podía elegirlo. */
    public static boolean remember(INenCapability cap, String id) {
        if (pending(cap) <= 0 || memories(cap).stream().noneMatch(t -> t.id().equals(id))) return false;
        cap.getAbilityUsage().put(id, uses(cap, id));
        keep(cap, Objects.requireNonNull(HatsuRegistry.get(id)));
        return true;
    }

    private static void keep(INenCapability cap, HatsuTechnique tech) {
        cap.innate().remember(tech.id(), !tech.rank().canTrain(cap.getHunterRank()));
        Loadout.learn(cap, tech.id());
    }

    /** Lo que se le dice al recordarlo. */
    public static Component told(INenCapability cap, String id) {
        HatsuTechnique tech = Objects.requireNonNull(HatsuRegistry.get(id));
        Component name = Component.translatable(tech.nameKey());
        return sleeps(cap, tech) ? Component.translatable("innate.myhunterxh.recall.remembered.asleep", name, tech.rank().getMinHunterRank().getDisplayName())
                : Component.translatable("innate.myhunterxh.recall.remembered", name);
    }

    /** Ese tipo ya cuenta como suyo. Falso si no podía elegirlo. */
    public static boolean open(INenCapability cap, NenType type) {
        if (pending(cap) <= 0 || !doors(cap).contains(type)) return false;
        cap.innate().open(type);
        return true;
    }

    /** Elige por su cuenta todo lo que quede, para probar lo que viene después: primero los dos tipos, y luego lo primero que enseña alguien. */
    public static void settle(INenCapability cap) {
        for (NenType door : doors(cap)) open(cap, door);
        for (HatsuTechnique tech : HatsuRegistry.all()) if (pending(cap) > 0 && isTaught(tech.id()) && !cap.innate().remembers(tech.id())) keep(cap, tech);
    }

    // ── Qué hace ──────────────────────────────────────────────────────────────

    /** Lo que se multiplica lo que cuesta un Hatsu de ese tipo: con el tipo abierto, lo mismo que si fuera del suyo. */
    public static float costMult(INenCapability cap, NenType type) { return cap.innate().opened().contains(type) ? 1.0F / cap.getNenType().costMultiplier(type) : 1.0F; }

    /** Lo sabe, pero aún no responde. */
    public static boolean sleeps(INenCapability cap, HatsuTechnique tech) { return cap.innate().isAsleep(tech.id()); }

    /** Una vez por segundo: despierta lo que ya tenga su estrella. True si ha cambiado algo. */
    public static boolean tickSecond(ServerPlayer p, INenCapability cap) {
        InnateState state = cap.innate();
        boolean changed = false;
        for (String id : List.copyOf(state.asleep())) {
            HatsuTechnique tech = HatsuRegistry.get(id);
            if (tech != null && !tech.rank().canTrain(cap.getHunterRank())) continue;
            state.setAsleep(id, false);
            changed = true;
            if (tech != null) wakes(p, Component.translatable("innate.myhunterxh.recall.awake", Component.translatable(tech.nameKey())));
        }
        if (!state.dormantHatsu().isEmpty() && cap.getHunterRank().ordinal() >= HunterRank.STAR_2.ordinal()) {
            state.setDormantHatsu("");
            changed = true;
            wakes(p, Component.translatable("innate.myhunterxh.dormant.awake"));
        }
        return changed;
    }

    private static void wakes(ServerPlayer p, Component what) {
        p.sendSystemMessage(what);
        p.playNotifySound(SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.8F, 1.4F);
    }
}
