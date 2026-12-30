package com.myhunterxh.client.hud;

import com.myhunterxh.common.registry.ModCapabilities;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.entity.LivingEntity;

/** Las motas con las que el En y el Gyo señalan a quien tiene Nen. El aura en sí la dibuja {@link com.myhunterxh.client.aura.AuraRenderer}. */
public final class AuraParticleHandler {

    private AuraParticleHandler() {}

    /**
     * Resaltado sutil de percepcion de En: una particula tenue del color del tipo
     * alrededor del contorno de una entidad con aura activa (no Zetsu). Lo invoca solo
     * el cliente del jugador que tiene En activo.
     */
    public static void emitEnHighlight(LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        INenCapability cap = entity.getData(ModCapabilities.NEN);
        if (cap == null || !cap.isNenUnlocked()) return;
        if (!cap.isNenActivated() || cap.getActiveTechnique() == NenTechnique.ZETSU) return;

        DustParticleOptions dust = Dust.of(cap.auraColor(), 0.8F);
        var random = entity.getRandom();
        double angle = random.nextDouble() * Math.PI * 2.0;
        double r = entity.getBbWidth() * 0.8;
        double ox = Math.cos(angle) * r;
        double oz = Math.sin(angle) * r;
        double oy = entity.getBbHeight() * (0.3 + random.nextDouble() * 0.7);
        mc.level.addParticle(dust, entity.getX() + ox, entity.getY() + oy, entity.getZ() + oz, 0.0, 0.01, 0.0);
    }

    /**
     * Revelado de Gyo: muestra el color del tipo de cualquier entidad con Nen, incluso
     * si esta en Zetsu o con el aura apagada (revela auras ocultas). Solo lo invoca el
     * cliente del jugador con Gyo activo.
     */
    public static void emitGyoReveal(LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        INenCapability cap = entity.getData(ModCapabilities.NEN);
        if (cap == null || !cap.isNenUnlocked()) return;

        DustParticleOptions dust = Dust.of(cap.auraColor(), 1.0F);
        var random = entity.getRandom();
        for (int i = 0; i < 2; i++) {
            double ox = (random.nextDouble() - 0.5) * entity.getBbWidth() * 1.4;
            double oy = random.nextDouble() * entity.getBbHeight();
            double oz = (random.nextDouble() - 0.5) * entity.getBbWidth() * 1.4;
            mc.level.addParticle(dust, entity.getX() + ox, entity.getY() + oy, entity.getZ() + oz, 0.0, 0.01, 0.0);
        }
    }
}
