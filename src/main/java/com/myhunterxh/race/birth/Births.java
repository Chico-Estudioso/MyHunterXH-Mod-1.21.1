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
 * Los seis Hatsus de nacimiento: uno por raza. Se despierta solo al llegar a su nivel, y como es cosa del cuerpo y no del aura, renacer no lo
 * quita. Quien cambia de raza pierde el suyo y tiene que esperar al otro.
 */
public final class Births {

    private static final Map<Race, BirthHatsu> ALL = new EnumMap<>(Race.class);

    private Births() {}

    public static void register() {
        for (BirthHatsu b : List.of(new LifeRay(), new BloodControl(), new CableArm(), new Tide(), new Howl(), new HungerLimbs())) {
            ALL.put(b.race, HatsuRegistry.register(b));
        }
    }

    public static BirthHatsu of(Race race) { return ALL.get(race); }

    public static int level() { return NenConfig.COMMON.birthLevel.get(); }

    /** Viales que caben en la reserva de un vampiro. */
    public static int vials(RaceState state) { return NenConfig.COMMON.birthVials.get() + (int) Math.round(state.worth(Change.RESERVA)); }

    /** Los Hatsus que le ha enseñado alguien o que se ha hecho. El de nacimiento no cuenta: ese viene solo. */
    public static int learned(INenCapability cap) {
        return (int) cap.getLearnedHatsu().stream().filter(id -> !(HatsuRegistry.get(id) instanceof BirthHatsu)).count();
    }

    /** Una vez por segundo: se despierta si le toca, y si ya estaba despierto y no lo tiene, es que ha renacido. */
    public static void tick(ServerPlayer p, INenCapability cap) {
        RaceState state = cap.race();
        BirthHatsu own = of(state.race());
        boolean wakes = !state.isAwake() && cap.isNenUnlocked() && cap.getHunterLevel() >= level();
        if (wakes) state.wake(vials(state));
        if (!state.isAwake() || cap.hasLearnedHatsu(own.id())) return;
        cap.learnHatsu(own.id());
        equip(cap, own.id());
        NenCapabilityProvider.sync(p);
        if (wakes) tell(p, own);
    }

    /** En la primera ranura libre. Con las ocho llenas se queda en la lista. */
    private static void equip(INenCapability cap, String id) {
        List<String> on = new ArrayList<>(cap.getEquippedHatsus());
        int free = on.indexOf("");
        if (free < 0 || on.contains(id)) return;
        on.set(free, id);
        cap.setEquippedHatsus(on);
    }

    private static void tell(ServerPlayer p, BirthHatsu own) {
        NenFlavor.ring(p.serverLevel(), p.position().add(0, 0.2, 0), 1.2, new AuraParticleOptions(own.race.color), 24);
        p.serverLevel().sendParticles(new AuraParticleOptions(own.race.color), p.getX(), p.getY(0.5), p.getZ(), 30, 0.4, 0.8, 0.4, 0);
        p.level().playSound(null, p.blockPosition(), ModSounds.REVEAL_TYPE.get(), SoundSource.PLAYERS, 0.8F, 0.9F);
        Speech.tell(p, Component.translatable("birth.myhunterxh.wakes", Component.translatable(own.nameKey())));
    }

    /** Deja de tenerlo, porque deja de ser de esa raza. */
    public static void forget(ServerPlayer p, INenCapability cap) {
        String id = of(cap.race().race()).id();
        if (!cap.getLearnedHatsu().remove(id)) return;
        cap.setEquippedHatsus(cap.getEquippedHatsus().stream().map(e -> e.equals(id) ? "" : e).toList());
        cap.setHatsuCooldown(id, 0);
        if (id.equals(cap.getPrimedHatsu())) TwoStep.disarm(p, cap);
        NenCapabilityProvider.sync(p);
    }
}
