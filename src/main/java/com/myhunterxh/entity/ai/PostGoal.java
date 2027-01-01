package com.myhunterxh.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.function.BooleanSupplier;

/**
 * Va derecho al sitio que se le ha dado con {@code restrictTo}, andando, y se queda en él. Es para quien no pasea: {@code MoveTowardsRestrictionGoal}, la de
 * Minecraft, prueba puntos al azar y descarta los que caen fuera del sitio, así que si el sitio es un solo bloque casi nunca echa a andar.
 */
public final class PostGoal extends Goal {

    /** Hasta dónde busca el camino, en bloques, y cada cuántos ticks lo vuelve a buscar si se ha quedado a medias. */
    private static final int REACH = 64, AGAIN = 10;
    /** A esta distancia del centro del bloque ya está. Lo justo para que valga cualquier punto de él. */
    private static final double THERE = 0.75;

    private final PathfinderMob mob;
    private final double speed;
    private final BooleanSupplier waits;
    private @Nullable BlockPos to;
    private int next;

    /** @param waits mientras sea verdad, no se mueve de donde esté */
    public PostGoal(PathfinderMob mob, double speed, BooleanSupplier waits) {
        this.mob = mob;
        this.speed = speed;
        this.waits = waits;
        setFlags(EnumSet.of(Flag.MOVE));
    }

    private boolean isThere() {
        Vec3 off = Vec3.atBottomCenterOf(mob.getRestrictCenter()).subtract(mob.position());
        return off.horizontalDistanceSqr() < THERE * THERE && Math.abs(off.y) < 1.5;
    }

    @Override
    public boolean canUse() { return mob.hasRestriction() && !isThere() && !waits.getAsBoolean(); }

    @Override
    public boolean canContinueToUse() { return canUse(); }

    @Override
    public void start() { to = null; }

    @Override
    public void tick() {
        BlockPos post = mob.getRestrictCenter();
        if (post.equals(to) && (!mob.getNavigation().isDone() || --next > 0)) return;
        to = post;
        next = adjustedTickDelay(AGAIN);
        mob.getNavigation().moveTo(mob.getNavigation().createPath(post, 0, REACH), speed);
    }

    @Override
    public void stop() { mob.getNavigation().stop(); }
}
