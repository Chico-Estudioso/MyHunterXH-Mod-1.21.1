package com.myhunterxh.village;

import com.myhunterxh.dimension.Landing;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.GyoHandler;
import com.myhunterxh.village.tale.Tales;
import com.myhunterxh.worldgen.island.IslandSitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;

/**
 * La entrada de una aldea, en un claro del Umbral donde no hay nada. Está escondida con In: no es un bloque del mundo, sino lo que se le manda solo a quien
 * lleva esa sangre y la ha mirado con el Gyo. Los demás, aunque estén al lado, ni la ven ni pueden pasar.
 */
final class Threshold {

    /** Desde dónde se nota que hay algo, desde dónde se ve con el Gyo y hasta dónde se sigue viendo. */
    private static final double FEEL = 18, LOOK = 30, FORGET = 64;

    /** El arco, contado desde el suelo de su centro. Se cruza de norte a sur. */
    private static final Map<BlockPos, String> ARCH = arch();
    private static final Map<Hollow, BlockPos> FEET = new EnumMap<>(Hollow.class);
    private static final Map<UUID, Hollow> SEEN = new HashMap<>();
    /** A quién se le ha dicho ya que ahí hay algo, para no repetirlo. */
    private static final Map<UUID, Hollow> FELT = new HashMap<>();

    private Threshold() {}

    private static Map<BlockPos, String> arch() {
        Map<BlockPos, String> out = new LinkedHashMap<>();
        for (int side = -1; side <= 1; side += 2) {
            for (int y = 1; y <= 4; y++) out.put(new BlockPos(2 * side, y, 0), y == 2 ? "cracked_stone_bricks" : y == 4 ? "chiseled_stone_bricks" : "stone_bricks");
            out.put(new BlockPos(3 * side, 1, 0), "stone_brick_stairs[facing=" + (side < 0 ? "east" : "west") + "]");
            out.put(new BlockPos(3 * side, 5, 0), "stone_brick_stairs[facing=" + (side < 0 ? "east" : "west") + ",half=top]");
            out.put(new BlockPos(2 * side, 3, -1), "soul_wall_torch[facing=north]");
            out.put(new BlockPos(2 * side, 6, 0), "stone_brick_slab");
        }
        for (int x = -2; x <= 2; x++) out.put(new BlockPos(x, 5, 0), x == 0 ? "chiseled_stone_bricks" : "stone_bricks");
        for (int x = -1; x <= 1; x++) {
            out.put(new BlockPos(x, 6, 0), x == 0 ? "polished_deepslate" : "stone_brick_slab");
            // Detrás no se ve nada: está oscuro.
            for (int y = 1; y <= 4; y++) out.put(new BlockPos(x, y, 1), "black_concrete");
        }
        return out;
    }

    /** El suelo del centro del arco. */
    static BlockPos feet(ServerLevel level, Hollow home) {
        return FEET.computeIfAbsent(home, h -> {
            level.getChunk(h.doorX >> 4, h.doorZ >> 4);
            return new BlockPos(h.doorX, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, h.doorX, h.doorZ) - 1, h.doorZ);
        });
    }

    /** Delante del arco, a esos pasos, mirando hacia él. */
    static void travel(ServerPlayer p, Hollow home, int steps) {
        ServerLevel level = p.server.getLevel(Porpora.DIM);
        if (level == null) return;
        BlockPos at = feet(level, home);
        level.getChunk(at.getX() >> 4, at.getZ() - steps >> 4);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ() - steps);
        p.stopRiding();
        Landing.to(p, level, at.getX() + 0.5, y, at.getZ() - steps + 0.5, 0, 0);
    }

    static boolean isSeen(ServerPlayer p, Hollow home) { return SEEN.get(p.getUUID()) == home; }

    /** Cada medio segundo. {@code slow}: toca volver a mandarlo, por si su terreno se ha vuelto a cargar. */
    static void tick(ServerPlayer p, boolean slow) {
        Hollow home = mine(p);
        Hollow seen = SEEN.get(p.getUUID());
        if (seen != null && (seen != home || far(p, seen) > FORGET)) hide(p, seen);
        if (home == null || far(p, home) > FORGET) {
            FELT.remove(p.getUUID());
            return;
        }
        double far = far(p, home);
        if (!isSeen(p, home)) {
            if (far <= LOOK && GyoHandler.isActive(NenCapabilityProvider.get(p))) show(p, home);
            else if (far <= FEEL && FELT.put(p.getUUID(), home) != home) {
                p.displayClientMessage(Villages.tr("near"), true);
                p.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.AMBIENT, 0.7F, 0.5F);
            }
            return;
        }
        if (slow) draw(p, home);
        BlockPos at = feet(p.serverLevel(), home);
        p.serverLevel().sendParticles(p, ParticleTypes.ASH, false, at.getX() + 0.5, at.getY() + 2.5, at.getZ() + 0.4, 10, 0.8, 1.2, 0.1, 0);
        if (isInside(p, at)) Villages.enter(p, home);
    }

    /** ¿Ha metido el pie? */
    private static boolean isInside(ServerPlayer p, BlockPos at) {
        Vec3 to = p.position().subtract(at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5);
        return Math.abs(to.x) < 1.6 && Math.abs(to.z) < 0.7 && to.y > -1 && to.y < 4;
    }

    private static @Nullable Hollow mine(ServerPlayer p) {
        if (!Porpora.isInside(p)) return null;
        for (Hollow home : Hollow.values()) if (far(p, home) <= FORGET && Villages.isWelcome(p, home) && Tales.knowsWay(p, home)) return home;
        return null;
    }

    private static double far(ServerPlayer p, Hollow home) { return Math.hypot(p.getX() - home.doorX - 0.5, p.getZ() - home.doorZ - 0.5); }

    private static void show(ServerPlayer p, Hollow home) {
        SEEN.put(p.getUUID(), home);
        draw(p, home);
        BlockPos at = feet(p.serverLevel(), home);
        p.serverLevel().sendParticles(p, ParticleTypes.POOF, false, at.getX() + 0.5, at.getY() + 3, at.getZ() + 0.5, 40, 1.6, 1.6, 0.3, 0.02);
        p.playNotifySound(SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.AMBIENT, 1, 0.7F);
    }

    private static void draw(ServerPlayer p, Hollow home) {
        BlockPos at = feet(p.serverLevel(), home);
        ARCH.forEach((d, block) -> p.connection.send(new ClientboundBlockUpdatePacket(at.offset(d), IslandSitePiece.state(block))));
    }

    /** Vuelve a ver lo que hay. */
    private static void hide(ServerPlayer p, Hollow home) {
        SEEN.remove(p.getUUID());
        ServerLevel level = p.server.getLevel(Porpora.DIM);
        if (level == null || p.level() != level) return;
        BlockPos at = feet(level, home);
        for (BlockPos d : ARCH.keySet()) if (level.isLoaded(at.offset(d))) p.connection.send(new ClientboundBlockUpdatePacket(level, at.offset(d)));
    }

    static void forget(ServerPlayer p) {
        SEEN.remove(p.getUUID());
        FELT.remove(p.getUUID());
    }

    static void forgetAll() {
        SEEN.clear();
        FELT.clear();
        FEET.clear();
    }
}
