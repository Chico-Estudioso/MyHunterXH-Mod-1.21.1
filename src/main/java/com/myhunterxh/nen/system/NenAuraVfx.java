package com.myhunterxh.nen.system;

import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.technique.EnHandler;
import com.myhunterxh.particle.AuraParticleOptions;
import net.minecraft.server.level.ServerPlayer;

/** El anillo del En, que sale del cuerpo y llega hasta donde se percibe. El aura alrededor del cuerpo la dibuja el cliente: {@code client/aura/AuraRenderer}. */
public final class NenAuraVfx {

    private static final int POINTS = 28;

    private NenAuraVfx() {}

    /** Cada tick de cada jugador: es barato si no hay nada. */
    public static void tick(ServerPlayer player, INenCapability cap) {
        if (!cap.isEnActive() || player.tickCount % 4 != 0) return;
        AuraParticleOptions aura = new AuraParticleOptions(cap.auraColor());
        double speed = EnHandler.perceptionRadius(cap) * 0.04, y = player.getY() + player.getBbHeight() * 0.5;
        for (int i = 0; i < POINTS; i++) {
            double turn = Math.PI * 2.0 / POINTS * i, x = Math.cos(turn), z = Math.sin(turn);
            // Con cero partículas, Minecraft toma lo que va detrás como velocidad exacta de una sola.
            player.serverLevel().sendParticles(aura, player.getX() + x * 0.6, y, player.getZ() + z * 0.6, 0, x * speed, 0.0, z * speed, 1.0);
        }
    }
}
