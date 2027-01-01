package com.myhunterxh.hatsu.matter;

import com.myhunterxh.block.LentBlock;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.NenFlavor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Ramas: madera que sale y se recoge. Agarra y estampa, te sube, o te va poniendo el suelo por delante. */
public final class Branches {

    public static final String ID = "branches";

    private Branches() {}

    private static ParticleOptions bark() { return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LOG.defaultBlockState()); }

    /** Lo agarran desde el suelo y, si nadie le pega a quien las lanza, lo estampan. */
    public static void grab(ServerPlayer p, LivingEntity t, float damage) {
        int hold = Work.cfg().branchHold.get();
        HatsuLook.blow(p, ID).on(t).lasts(hold).send();
        t.hurt(p.damageSources().playerAttack(p), damage);
        NenControl.bind(t, hold + 10);
        new Grab(p, t, hold, damage).start();
    }

    /** Un tronco debajo de los pies, con una tarima arriba. */
    public static boolean rise(ServerPlayer p) {
        List<Build.Piece> plan = new ArrayList<>();
        BlockPos feet = p.blockPosition();
        int top = Work.cfg().branchHeight.get() - 1;
        BlockState wood = ModBlocks.LENT_WOOD.get().defaultBlockState();
        for (int up = 0; up <= top && Loan.allows(p.serverLevel(), feet.above(up)); up++) plan.add(new Build.Piece(feet.above(up), wood));
        if (plan.size() <= top / 2) return false;
        BlockPos crown = plan.getLast().pos();
        for (BlockPos pos : BlockPos.betweenClosed(crown.offset(-1, 0, -1), crown.offset(1, 0, 1))) {
            if (!pos.equals(crown) && Loan.allows(p.serverLevel(), pos)) plan.add(new Build.Piece(pos.immutable(), wood.setValue(LentBlock.LOW, false)));
        }
        int ticks = Work.cfg().branchSeconds.get() * 20;
        HatsuLook.blow(p, ID).at(p.position()).reach(plan.size()).lasts(ticks).mode(1).send();
        new Build(p, plan, ticks, 1, false).start();
        return true;
    }

    /** Un rato, le crece madera bajo los pies por donde ande. */
    public static void walk(ServerPlayer p) {
        Walk walk = new Walk(p);
        HatsuLook.blow(p, ID).at(p.position()).lasts(walk.ticks).mode(2).send();
        walk.start();
    }

    private static final class Grab extends Work {
        private final LivingEntity t;
        private final int hold, hurtBefore;
        private final float damage;

        Grab(ServerPlayer p, LivingEntity t, int hold, float damage) {
            super(p);
            this.t = t;
            this.hold = hold;
            this.damage = damage;
            this.hurtBefore = p.getLastHurtByMobTimestamp();
        }

        @Override
        boolean go() {
            if (gone() || !t.isAlive() || t.level() != level) return false;
            if (p.getLastHurtByMobTimestamp() != hurtBefore) { // un golpe a quien las lleva y lo sueltan
                t.removeEffect(ModEffects.BOUND);
                return false;
            }
            if (age % 4 == 0) HatsuLook.sparks(ID, () -> {
                for (int i = 0; i < 3; i++) {
                    double turn = age * 0.5 + i * Math.TAU / 3, wide = t.getBbWidth() * 0.7 + 0.1;
                    level.sendParticles(bark(), t.getX() + Math.cos(turn) * wide, t.getY(age / (double) hold), t.getZ() + Math.sin(turn) * wide, 5, 0.05, 0.15, 0.05, 0);
                }
                if (age % 8 == 0) HatsuLook.sound(level, t.position(), SoundEvents.WOOD_HIT, 0.9F, 0.7F);
            });
            if (age++ < hold) return true;
            hit(ID, t, damage);
            if (!Ailment.isBoss(t)) {
                Vec3 out = Vec3.directionFromRotation(0, p.getYRot());
                t.removeEffect(ModEffects.BOUND);
                t.push(out.x * 0.9, 0.55, out.z * 0.9);
                t.hurtMarked = true;
            }
            HatsuLook.sparks(ID, () -> {
                level.sendParticles(bark(), t.getX(), t.getY(0.5), t.getZ(), 30, 0.4, 0.5, 0.4, 0.1);
                NenFlavor.shockwave(level, t.position(), 0x8A5A2C, 2.0F, true);
                HatsuLook.sound(level, t.position(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 0.6F, 1.1F);
            });
            return false;
        }

        @Override
        public void close() { HatsuLook.over(p, ID); }
    }

    private static final class Walk extends Work {
        /** Ticks que aguanta cada tabla después de pasar. */
        private static final int STAYS = 40;
        private record Plank(Loan loan, int until) {}

        private final int ticks = cfg().branchSeconds.get() * 20;
        private final Deque<Plank> planks = new ArrayDeque<>();
        private int floor;
        private Vec3 was;

        Walk(ServerPlayer p) {
            super(p);
            floor = p.blockPosition().getY();
            was = p.position();
            p.resetFallDistance();
        }

        @Override
        boolean go() {
            age++;
            while (!planks.isEmpty() && (planks.getFirst().until <= age || gone())) planks.removeFirst().loan.giveBack();
            if (gone()) return false;
            if (age > ticks) return !planks.isEmpty();
            if (p.onGround() || p.getY() < floor - 1) floor = Mth.floor(p.getY() + 0.01);
            // Agachado no crece: así se baja. Saltando, el suelo sigue a la altura de antes.
            if (!p.isShiftKeyDown()) lay();
            return true;
        }

        private void lay() {
            Loan loan = new Loan(level);
            BlockState wood = ModBlocks.LENT_WOOD.get().defaultBlockState();
            Vec3 step = p.position().subtract(was); // un poco por delante de donde va
            was = p.position();
            BlockPos at = BlockPos.containing(p.getX() + Mth.clamp(step.x * 3, -2, 2), floor - 1, p.getZ() + Mth.clamp(step.z * 3, -2, 2));
            for (BlockPos pos : BlockPos.betweenClosed(at.offset(-1, 0, -1), at.offset(1, 0, 1))) {
                if (p.getBoundingBox().intersects(new AABB(pos))) continue;
                loan.put(pos.immutable(), wood);
            }
            if (loan.size() == 0) return;
            planks.add(new Plank(loan, age + STAYS));
            HatsuLook.sparks(ID, () -> HatsuLook.sound(level, p.position(), SoundType.WOOD.getPlaceSound(), 0.4F, 1.1F));
        }

        @Override
        public void close() {
            planks.forEach(k -> k.loan.giveBack());
            planks.clear();
            HatsuLook.over(p, ID);
        }
    }
}
