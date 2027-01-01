package com.myhunterxh.foe;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Un salto corto para quitarse de en medio. Nunca a un hueco ni contra una pared. */
final class Skip extends Move {

    private static final int LASTS = 9;
    /** Lo que avanza, más o menos. */
    private static final double LONG = 2.7, SPEED = 0.5, UP = 0.28;

    Skip(AbstractNenNpc foe, ServerPlayer p, Vec3 way) {
        super(foe, p);
        foe.getNavigation().stop();
        foe.setDeltaMovement(way.x * SPEED, UP, way.z * SPEED);
        foe.hurtMarked = true;
        level.sendParticles(ParticleTypes.POOF, foe.getX(), foe.getY() + 0.1, foe.getZ(), 4, 0.2, 0.05, 0.2, 0.02);
        level.playSound(null, foe.blockPosition(), ModSounds.vanilla("entity.player.attack.nodamage"), SoundSource.HOSTILE, 0.7F, 1.4F);
    }

    /** ¿Cabe ahí, y hay suelo? */
    static boolean hasRoom(AbstractNenNpc foe, Vec3 way) {
        Level level = foe.level();
        for (double far : new double[] {LONG / 2, LONG}) {
            BlockPos at = BlockPos.containing(foe.position().add(way.scale(far)).add(0, 0.1, 0));
            if (isSolid(level, at.above()) || !level.getFluidState(at).isEmpty() || !level.getFluidState(at.below()).isEmpty()) return false;
            if (far == LONG && !isSolid(level, at) && !isSolid(level, at.below()) && !isSolid(level, at.below(2))) return false;
        }
        return true;
    }

    private static boolean isSolid(Level level, BlockPos at) { return !level.getBlockState(at).getCollisionShape(level, at).isEmpty(); }

    @Override
    boolean tick() {
        face(p.getEyePosition());
        return ++age < LASTS;
    }

    @Override
    boolean breaks(double share) { return true; }
}
