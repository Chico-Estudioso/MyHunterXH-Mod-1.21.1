package com.myhunterxh.race.birth;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.hatsu.TwoStep;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.particle.AuraParticleOptions;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.piece.Change;
import com.myhunterxh.story.Speech;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Los Hatsus que son del cuerpo: dos por raza. El de nacimiento se despierta solo al llegar a su nivel; el de la aldea lo da {@link #teach}. Como no
 * son cosa del aura, renacer no los quita. Quien cambia de raza pierde los suyos y tiene que esperar a los otros.
 */
public final class Births {

    private static final Map<Race, BirthHatsu> ALL = new EnumMap<>(Race.class);
    private static final Map<Race, VillageHatsu> VILLAGE = new EnumMap<>(Race.class);

    private Births() {}

    public static void register() {
        for (BirthHatsu b : List.of(new LifeRay(), new BloodControl(), new CableArm(), new Tide(), new Howl(), new HungerLimbs())) {
            ALL.put(b.race, b);
            HatsuRegistry.register(b);
        }
        for (VillageHatsu v : List.of(new Flock(), new RedMist(), new CoreCannon(), new Bubble(), new Rend(), new Bite())) {
            VILLAGE.put(v.race, v);
            HatsuRegistry.register(v);
        }
    }

    /** El de nacimiento de esa raza. */
    public static BirthHatsu of(Race race) { return ALL.get(race); }

    /** El que enseñan en la aldea de esa raza. */
    public static VillageHatsu villageOf(Race race) { return VILLAGE.get(race); }

    public static int level() { return NenConfig.COMMON.birthLevel.get(); }

    /** Viales que caben en la reserva de un vampiro. */
    public static int vials(RaceState state) { return NenConfig.COMMON.birthVials.get() + (int) Math.round(state.worth(Change.RESERVA)); }

    /** Los Hatsus que le ha enseñado alguien o que se ha hecho. Los del cuerpo no cuentan. */
    public static int learned(INenCapability cap) {
        return (int) cap.getLearnedHatsu().stream().filter(id -> !(HatsuRegistry.get(id) instanceof BirthHatsu)).count();
    }

    /** Una vez por segundo: se despierta si le toca, y si ya era suyo y no lo tiene, es que ha renacido. */
    public static void tick(ServerPlayer p, INenCapability cap) {
        RaceState state = cap.race();
        BirthHatsu own = of(state.race());
        boolean wakes = !state.isAwake() && cap.isNenUnlocked() && cap.getHunterLevel() >= level();
        if (wakes) state.wake(vials(state));
        if (state.isAwake() && give(p, cap, own) && wakes) tell(p, own, "wakes");
        if (state.isTaught()) give(p, cap, villageOf(state.race()));
    }

    /** Le enseña el de la aldea de su raza. Falso si ya lo sabía. */
    public static boolean teach(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (cap.race().isTaught()) return false;
        VillageHatsu own = villageOf(cap.race().race());
        cap.race().teach();
        give(p, cap, own);
        Races.share(p);
        tell(p, own, "taught");
        return true;
    }

    /** Se lo pone entre los que sabe. Falso si ya estaba. */
    private static boolean give(ServerPlayer p, INenCapability cap, BirthHatsu own) {
        if (cap.hasLearnedHatsu(own.id())) return false;
        cap.learnHatsu(own.id());
        equip(cap, own.id());
        NenCapabilityProvider.sync(p);
        return true;
    }

    /** En la primera ranura libre. Con las ocho llenas se queda en la lista. */
    private static void equip(INenCapability cap, String id) {
        List<String> on = new ArrayList<>(cap.getEquippedHatsus());
        int free = on.indexOf("");
        if (free < 0 || on.contains(id)) return;
        on.set(free, id);
        cap.setEquippedHatsus(on);
    }

    private static void tell(ServerPlayer p, BirthHatsu own, String how) {
        NenFlavor.ring(p.serverLevel(), p.position().add(0, 0.2, 0), 1.2, new AuraParticleOptions(own.race.color), 24);
        p.serverLevel().sendParticles(new AuraParticleOptions(own.race.color), p.getX(), p.getY(0.5), p.getZ(), 30, 0.4, 0.8, 0.4, 0);
        p.level().playSound(null, p.blockPosition(), ModSounds.REVEAL_TYPE.get(), SoundSource.PLAYERS, 0.8F, 0.9F);
        Speech.tell(p, Component.translatable("birth.myhunterxh." + how, Component.translatable(own.nameKey())));
    }

    /** Deja de tener los suyos, porque deja de ser de esa raza. */
    public static void forget(ServerPlayer p, INenCapability cap) {
        Race race = cap.race().race();
        for (BirthHatsu own : List.of(of(race), villageOf(race))) forget(p, cap, own.id());
    }

    private static void forget(ServerPlayer p, INenCapability cap, String id) {
        if (!cap.getLearnedHatsu().remove(id)) return;
        cap.setEquippedHatsus(cap.getEquippedHatsus().stream().map(e -> e.equals(id) ? "" : e).toList());
        cap.setHatsuCooldown(id, 0);
        if (id.equals(cap.getPrimedHatsu())) TwoStep.disarm(p, cap);
        NenCapabilityProvider.sync(p);
    }
}
