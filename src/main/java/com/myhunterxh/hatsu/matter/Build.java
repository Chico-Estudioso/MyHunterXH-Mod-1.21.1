package com.myhunterxh.hatsu.matter;

import com.myhunterxh.hatsu.Aim;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Algo construido con bloques prestados: sale de un tirón, aguanta su rato y se recoge igual de deprisa. */
final class Build extends Work {

    /** Más lejos que esto de quien lo hizo, se recoge antes de tiempo. */
    private static final double FAR = 72;
    /** Ticks antes de acabar en los que cruje. */
    private static final int WARN = 40;

    record Piece(BlockPos pos, BlockState state) {}

    private final Loan loan;
    private final List<Piece> plan;
    private final BlockPos center;
    private final int ticks, pace;
    /** Los suyos corren más por encima. */
    private final boolean quick;
    private int next;
    private boolean over;

    /** @param pace bloques por tick, al salir y al recogerse */
    Build(ServerPlayer p, List<Piece> plan, int ticks, int pace, boolean quick) {
        super(p);
        this.loan = new Loan(level);
        this.plan = plan;
        this.center = plan.getFirst().pos;
        this.ticks = ticks;
        this.pace = pace;
        this.quick = quick;
    }

    @Override
    boolean go() {
        age++;
        if (!over && (age > ticks || gone() || !center.closerToCenterThan(p.position(), FAR))) {
            over = true;
            give(MobEffects.SLOW_FALLING, 100, 0); // quien esté encima baja despacio
        }
        if (over) {
            sound(false);
            return loan.giveBack(pace);
        }
        for (int i = 0; i < pace && next < plan.size(); i++) raise(plan.get(next++));
        if (next < plan.size() || age <= 2) sound(true);
        if (age == ticks - WARN || age == ticks - WARN / 2) sound(false);
        if (quick && age % 10 == 0) give(MobEffects.MOVEMENT_SPEED, 20, 1);
        return true;
    }

    /** A los suyos que estén pisándolo. */
    private void give(Holder<MobEffect> effect, int lasts, int level) {
        for (LivingEntity one : this.level.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(40), e -> Aim.friend(p, e))) {
            if (Loan.isHeld(this.level, one.getOnPos())) one.addEffect(new MobEffectInstance(effect, lasts, level, false, false));
        }
    }

    private void raise(Piece piece) {
        AABB box = new AABB(piece.pos);
        List<LivingEntity> there = level.getEntitiesOfClass(LivingEntity.class, box.deflate(0.01), LivingEntity::isAlive);
        // A los suyos los levanta. Encima de otro no sale.
        if (there.stream().anyMatch(e -> !lifts(e, piece.pos))) return;
        if (!loan.put(piece.pos, piece.state)) return;
        for (LivingEntity e : there) {
            e.teleportTo(e.getX(), piece.pos.getY() + 1, e.getZ());
            e.resetFallDistance();
        }
    }

    private boolean lifts(LivingEntity e, BlockPos pos) {
        return Aim.friend(p, e) && level.noCollision(e, e.getBoundingBox().move(0, pos.getY() + 1 - e.getY(), 0));
    }

    private void sound(boolean up) {
        SoundType kind = plan.getFirst().state.getSoundType();
        level.playSound(null, center, up ? kind.getPlaceSound() : kind.getBreakSound(), SoundSource.PLAYERS, 0.7F, up ? 1.2F : 0.9F);
    }

    @Override
    public void close() { loan.giveBack(); }
}
