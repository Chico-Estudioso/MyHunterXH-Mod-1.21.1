package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.particle.GlowParticleOptions;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Yango Sergon, el que despierta contigo. Cuando quien tiene delante ya va por el nivel que toca ({@code foe_growth.awaken_level}), lleva el Nen dentro y sin encender:
 * al empezar la pelea se para, lo enciende a la vista y desde ahí pelea con él. Mientras se para no se defiende, y es cuando más le entra.
 */
public final class Awakening extends Knack {

    /** Lo que dice de su casa. Quien conozca a Sergon le oirá hablar de la misma silla ({@code expedition/ActFour}); que son familia no lo dice nadie. */
    public static final String HOME = "tutorial.myhunterxh.yango";
    /** Y la segunda vez que se cruza con alguien. Por qué estaba caliente lo cuenta Lía, en la trama de Cazador ({@code plot/fase/Hideout}). */
    public static final String WARM = "tutorial.myhunterxh.yango_warm";

    private int rising;

    Awakening(WorldNpcEntity foe) { super(foe); }

    /** Lleva el Nen y todavía no lo ha encendido. */
    public boolean isAsleep() {
        INenCapability cap = NenCapabilityProvider.get(foe);
        return cap.isNenUnlocked() && !cap.isNenActivated() && cap.getActiveTechnique() == NenTechnique.NONE;
    }

    @Override
    public void tick() {
        if (!isAsleep() || !foe.isAlive() || NenControl.isSilenced(foe)) {
            rising = 0;
            return;
        }
        NenConfig c = NenConfig.COMMON;
        if (rising == 0) {
            if (!(foe.getTarget() instanceof ServerPlayer p) || foe.distanceTo(p) > c.knackWakeRange.get() || !foe.hasLineOfSight(p)) return;
            foe.getNavigation().stop();
            foe.triggerAnim("wind_gather");
            ModSounds.play(foe, ModSounds.AURA_ON, 1.4F, 0.6F);
            p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_wakes", foe.getDisplayName()), true);
            Tutorial.once(p, "foe_wakes", "tutorial.myhunterxh.foe_wakes");
        }
        rising++;
        // El aura le sube por el cuerpo, desde los pies.
        double up = foe.getBbHeight() * Math.min(1.0, rising / (double) c.knackWakeTicks.get());
        level().sendParticles(Dust.of(Minds.color(foe), 1.1F), foe.getX(), foe.getY() + up * 0.5, foe.getZ(), 3, 0.3, up * 0.3, 0.3, 0);
        if (rising >= c.knackWakeTicks.get()) wake();
    }

    private void wake() {
        rising = 0;
        INenCapability cap = NenCapabilityProvider.get(foe);
        cap.setNenActivated(true);
        Stances.enter(foe, cap, NenTechnique.TEN);
        cap.setCurrentAura(cap.getMaxAura());
        foe.triggerAnim("hit_release");
        ModSounds.play(foe, ModSounds.REN, 1.2F, 1.1F);
        level().sendParticles(new GlowParticleOptions(Minds.color(foe), 1.4F), foe.getX(), foe.getY(0.5), foe.getZ(), 1, 0, 0, 0, 0);
        level().sendParticles(ParticleTypes.CLOUD, foe.getX(), foe.getY() + 0.1, foe.getZ(), 16, 0.2, 0, 0.2, 0.12);
        // Lo de su casa: una frase, y otra la próxima vez que se crucen. Si ya le están diciendo algo, será en otra: el consejo de la primera es lo que urge.
        if (foe.getTarget() instanceof ServerPlayer p && !Speech.isListening(p) && !Tutorial.once(p, "yango", HOME)) Tutorial.once(p, "yango_warm", WARM);
    }

    @Override
    public boolean holds() { return rising > 0; }

    @Override
    public void hurry() { if (isAsleep()) wake(); }
}
