package com.myhunterxh.village;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedSet;
import java.util.Set;
import java.util.UUID;

/**
 * Cuándo se dice cada {@link Saying}: al pasar cerca, de vez en cuando y de uno en uno, y siempre que se les habla. Quien ha oído una no vuelve a oírla hasta que ha
 * pasado por todas las demás que tocan. Vale para cualquiera que esté en {@link Saying#voice}, lo haya puesto quien lo haya puesto.
 */
public final class Sayings {

    /** Cada cuántos ticks mira cada uno si tiene a alguien delante. */
    public static final int LOOK = 20;

    /** Lo que recuerda quien escucha, hasta que se va de la partida. */
    private static final class Ear {
        /** Las que ha oído, de la que hace más tiempo a la última. */
        final SequencedSet<Saying> heard = new LinkedHashSet<>();
        /** Quién le ha dicho algo y aún lo tiene cerca. */
        final Set<CastEntity> met = new HashSet<>();
        /** Hasta cuándo no le dice nadie nada al pasar, en ticks del servidor. */
        int quiet;
    }

    private static final Map<UUID, Ear> EARS = new HashMap<>();

    private Sayings() {}

    /**
     * Si tiene delante a alguien que acaba de acercarse, le dice algo. Lo llama cada uno de ellos una vez por segundo, y solo mira a los jugadores de su mundo: no hay
     * que buscar a nadie.
     */
    public static void look(CastEntity who) {
        if (Saying.voice(who.cast()) == null || !who.isAlive()) return;
        double near = NenConfig.COMMON.sayingNear.get();
        for (Player each : who.level().players()) {
            if (!(each instanceof ServerPlayer p)) continue;
            Ear ear = EARS.get(p.getUUID());
            double far = who.distanceTo(p);
            if (ear != null && far > near * 2) ear.met.remove(who);
            if (far > near || ear != null && (ear.met.contains(who) || p.server.getTickCount() < ear.quiet)) continue;
            if (!isListening(p) && Happenings.isCalm(p, NenCapabilityProvider.get(p)) && who.hasLineOfSight(p)) say(p, who, Saying.When.NEAR);
        }
    }

    /** Le ha hablado. False si no es de los que dicen estas cosas, o si quien pregunta está escuchando otra. */
    public static boolean talk(ServerPlayer p, CastEntity who) { return !isListening(p) && say(p, who, Saying.When.TALK); }

    private static boolean isListening(ServerPlayer p) { return Speech.isListening(p) || StoryDialogue.isPlaying(p); }

    private static boolean say(ServerPlayer p, CastEntity who, Saying.When when) {
        List<Saying> fit = Saying.of(who.cast(), when);
        if (fit.isEmpty()) return false;
        Ear ear = EARS.computeIfAbsent(p.getUUID(), id -> new Ear());
        Saying it = next(fit, ear.heard, p.getRandom());
        ear.met.removeIf(Entity::isRemoved);
        ear.met.add(who);
        who.getLookControl().setLookAt(p, 60, 30);
        who.triggerAnim(ear.heard.size() % 2 == 0 ? "talk_right" : "talk_left");
        ear.quiet = p.server.getTickCount() + tell(p, who.cast(), it) + NenConfig.COMMON.sayingEvery.get() * 20;
        return true;
    }

    /** Esa persona le dice esa, con su voz, tenga o no que decirla ahora. Devuelve lo que se tarda en leer. */
    public static int tell(ServerPlayer p, Cast who, Saying it) {
        Saying.Voice voice = Saying.voice(who);
        Component name = who.label(), line = Component.literal("§6[").append(name).append("] §f").append(it.words());
        return Speech.remark(p, new Speaker(name.getString(), it.race.color, who.actor(), Speaker.Kind.PERSON, false), line, it.tone * (voice == null ? 1 : voice.by().voice));
    }

    /** La que toca de esas, y queda apuntada como la última: una que no haya oído, al azar, o la que hace más tiempo que oyó. */
    public static Saying next(List<Saying> fit, SequencedSet<Saying> heard, RandomSource random) {
        List<Saying> fresh = fit.stream().filter(s -> !heard.contains(s)).toList();
        Saying it = fresh.isEmpty() ? heard.stream().filter(fit::contains).findFirst().orElseThrow() : fresh.get(random.nextInt(fresh.size()));
        heard.remove(it);
        heard.add(it);
        return it;
    }

    /** Las que ha oído, de la que hace más tiempo a la última. */
    public static List<Saying> heard(ServerPlayer p) {
        Ear ear = EARS.get(p.getUUID());
        return ear == null ? List.of() : List.copyOf(ear.heard);
    }

    static void forget(ServerPlayer p) { EARS.remove(p.getUUID()); }

    static void forgetAll() { EARS.clear(); }
}
