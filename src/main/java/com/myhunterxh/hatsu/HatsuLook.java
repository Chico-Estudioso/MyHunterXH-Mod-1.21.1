package com.myhunterxh.hatsu;

import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.network.HatsuHitPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Set;

/**
 * Los Hatsus que ya tienen su propio aspecto. Lo dibuja cada cliente ({@code client/render/hatsu/HatsuRenderer}): el servidor solo le cuenta cuándo se carga, que va
 * con la postura, y a quién ha dado, que va aquí. Las chispas de antes las pone el cliente que tenga lo 3D apagado.
 */
public final class HatsuLook {

    private HatsuLook() {}

    private static final Set<String> READY = Set.of("jajanken_rock");
    /** A más distancia que esta no se dibuja. */
    public static final double FAR = 96;
    /** Lo que tarda la Roca en llegar y romperse, en ticks: hasta entonces no se abre el suelo. */
    public static final int ROCK_BREAKS = 5;

    /** Donde van las chispas: al mundo del servidor o al de un cliente. */
    @FunctionalInterface
    public interface Sparks {
        void send(ParticleOptions what, double x, double y, double z, int count, double dx, double dy, double dz, double speed);
    }

    public static boolean has(String technique) { return READY.contains(technique); }
    public static Set<String> all() { return READY; }

    /**
     * Le ha dado a {@code target}: lo ve quien no lo tenga escondido.
     *
     * @param power  lo fuerte que ha sido, para las chispas de antes
     * @param crater hasta dónde se abre el suelo, o 0 si ahí no se rompe
     */
    public static void hit(ServerPlayer p, HatsuTechnique tech, float charge, LivingEntity target, float power, int crater) {
        HatsuHitPacket packet = new HatsuHitPacket(p.getId(), tech.id(), NenCapabilityProvider.get(p).getNenType().getColor(), charge, target.getId(), target.position(), power, crater);
        for (ServerPlayer viewer : p.serverLevel().players()) {
            if (viewer == p || viewer.distanceToSqr(p) < FAR * FAR && !Unseen.hides(viewer)) PacketDistributor.sendToPlayer(viewer, packet);
        }
    }

    /** El cráter, cuando el golpe que se ve llegue al suelo. */
    public static void craterLater(ServerLevel level, BlockPos center, int radius, int ticks) {
        MauEffects.add(new MauEffects.Active() {
            private int left = ticks;

            @Override
            public boolean tick() {
                if (--left > 0) return true;
                HatsuImpact.crater(level, center, radius);
                return false;
            }
        });
    }
}
