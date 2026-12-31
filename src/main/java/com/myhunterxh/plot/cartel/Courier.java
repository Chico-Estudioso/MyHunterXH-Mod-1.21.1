package com.myhunterxh.plot.cartel;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.Vec3;

/**
 * Quien lleva el sobre: va andando, se para y mira atrás. Demasiado cerca, te ve; demasiado lejos, se te pierde. No se pierde nunca lo andado, y nunca se
 * queda sin salida: si no encuentra por dónde, tuerce, y el buzón está donde acabe.
 */
final class Courier extends Scene {

    private enum Phase { WALK, LOOK, SEEN, LOST, DROPS, GONE }

    /** Por dónde va y hacia dónde camina, para seguir igual al volver. */
    private static final String LEG = "leg", WAY = "way";
    private static final double LEG_LONG = 22, SPEED = 0.8, CLOSE_ENOUGH = 2.5;
    /** Lo que se para, lo que tarda en girarse, lo que hay que estar lejos para que siga y lo que aguanta teniéndote pegado. */
    private static final int LOOKS = 70, TURNS = 22, CALMS = 50, WARY = 16, LEAVES = 110;
    /** Quieto de verdad: menos de esto por tick. */
    private static final double STILL = 0.03;
    /** Lo que espera a avanzar antes de probar por otro lado. */
    private static final int STUCK = 60;

    private Phase phase;
    private CastEntity who;
    private Vec3 goal = Vec3.ZERO, before = Vec3.ZERO, stuckAt = Vec3.ZERO;
    private int timer, wary, stuck;
    private BlockPos box = BlockPos.ZERO;

    Courier(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.CARTEL, level, CartelEnBlanco.TAIL, CartelEnBlanco.MAILBOX);
        if (s.is(CartelEnBlanco.MAILBOX)) {
            phase = Phase.GONE;
            mailbox(at);
            return;
        }
        if (s.note(LEG) == 0) s.note(WAY, random.nextInt(360));
        who = place(Cast.MENSAJERO, mid, p.position());
        who.focus();
        who.carry(new ItemStack(Items.PAPER));
        before = p.position();
        step(s);
    }

    @Override
    public BlockPos center() { return who == null || who.isRemoved() ? at : who.blockPosition(); }

    @Override
    public BlockPos mark() { return box; }

    @Override
    public boolean isFighting() { return false; }

    @Override
    public String phase() { return phase.name().toLowerCase(java.util.Locale.ROOT); }

    int legs() { return NenConfig.COMMON.plotLegs.get(); }

    // ── Andar ─────────────────────────────────────────────────────────────────

    /** El siguiente tramo, más o menos hacia el mismo lado. */
    private void step(PlotState s) {
        phase = Phase.WALK;
        double a = Math.toRadians(s.note(WAY) + random.nextInt(31) - 15);
        goal = who.position().add(Math.cos(a) * LEG_LONG, 0, Math.sin(a) * LEG_LONG);
        timer = STUCK;
        stuckAt = who.position();
        who.setNoAi(false);
    }

    private void walk(ServerPlayer p, PlotState s) {
        if (who.position().multiply(1, 0, 1).closerThan(goal.multiply(1, 0, 1), CLOSE_ENOUGH)) {
            stuck = 0;
            stop(s);
            return;
        }
        if (p.tickCount % 10 == 0 && who.getNavigation().isDone()) {
            BlockPos to = Happening.settle(level, BlockPos.containing(goal));
            who.getNavigation().moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, SPEED);
        }
        if (--timer > 0) return;
        timer = STUCK;
        if (who.position().distanceTo(stuckAt) > 2) {
            stuckAt = who.position();
            return;
        }
        // Un río, un muro, un bosque: tuerce. A la tercera, da el tramo por andado.
        s.note(WAY, Math.floorMod(s.note(WAY) + 70, 360));
        if (++stuck < 3) step(s);
        else {
            stuck = 0;
            stop(s);
        }
    }

    /** Ha acabado un tramo: lo apunta, y se vuelve a mirar. */
    private void stop(PlotState s) {
        s.note(LEG, s.note(LEG) + 1);
        s.moveTo(who.blockPosition());
        halt();
        if (s.note(LEG) >= legs()) {
            drop(s);
            return;
        }
        phase = Phase.LOOK;
        timer = LOOKS;
        sound(who.position(), SoundEvents.GRAVEL_STEP, 0.8F);
    }

    private void halt() {
        who.getNavigation().stop();
        who.setNoAi(true);
    }

    // ── Mirar ─────────────────────────────────────────────────────────────────

    private static boolean isHidden(ServerPlayer p) { return NenCapabilityProvider.get(p).getActiveTechnique() == NenTechnique.ZETSU; }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        if (who == null) return;
        double far = who.position().subtract(p.position()).horizontalDistance(), near = NenConfig.COMMON.plotNear.get() * (isHidden(p) ? 0.5 : 1), lost = NenConfig.COMMON.plotFar.get();
        boolean moved = p.position().distanceTo(before) > STILL;
        before = p.position();
        switch (phase) {
            case WALK -> {
                wary = far < near ? wary + 1 : Math.max(0, wary - 1);
                if (wary > WARY) seen(p);
                else if (far > lost) lose(p, s);
                else {
                    hint(p, far < near ? "near" : far > lost * 0.75 ? "far" : "good");
                    walk(p, s);
                }
            }
            case LOOK -> {
                hint(p, "stops");
                if (timer == LOOKS - TURNS) who.face(p.position());
                // Se le da un momento a quien venía andando. Tapado o quieto, no te ve.
                if (timer < LOOKS - TURNS && who.hasLineOfSight(p) && (moved || far < near)) seen(p);
                else if (--timer <= 0) {
                    wary = 0;
                    step(s);
                }
            }
            case SEEN -> {
                if (p.tickCount % 10 == 0) who.face(p.position());
                hint(p, "seen");
                timer = far > near * 2 || !who.hasLineOfSight(p) ? timer - 1 : CALMS;
                if (timer <= 0) {
                    wary = 0;
                    step(s);
                }
            }
            case LOST -> {
                hint(p, "lost");
                if (far < lost * 0.7) step(s);
            }
            case DROPS -> {
                if (--timer > 0) return;
                remove(who);
                who = null;
                phase = Phase.GONE;
            }
            case GONE -> { }
        }
    }

    private void hint(ServerPlayer p, String how) { if (p.tickCount % 5 == 0) p.displayClientMessage(plot.tr("4.tail." + how), true); }

    private void seen(ServerPlayer p) {
        phase = Phase.SEEN;
        timer = CALMS;
        halt();
        who.face(p.position());
        burst(ParticleTypes.ANGRY_VILLAGER, who.position().add(0, 2.1, 0), 3, 0.2, 0);
        sound(who.position(), SoundEvents.VILLAGER_NO, 0.9F);
    }

    /** Se sienta a esperar, y la brújula dice dónde. */
    private void lose(ServerPlayer p, PlotState s) {
        phase = Phase.LOST;
        halt();
        s.moveTo(who.blockPosition());
        Plots.point(p, plot, s);
    }

    /** No se le puede hacer nada, pero pegarle no es la mejor manera de que no te vea. */
    @Override
    public boolean struck(CastEntity who, DamageSource source) {
        if (source.getEntity() instanceof ServerPlayer p && p.getUUID().equals(owner) && (phase == Phase.WALK || phase == Phase.LOOK)) seen(p);
        return false;
    }

    // ── El buzón ──────────────────────────────────────────────────────────────

    private void drop(PlotState s) {
        ServerPlayer p = player();
        double a = Math.toRadians(s.note(WAY));
        BlockPos tree = Happening.settle(level, BlockPos.containing(who.position().add(Math.cos(a) * 3, 0, Math.sin(a) * 3)));
        phase = Phase.DROPS;
        timer = LEAVES;
        mailbox(tree);
        s.moveTo(tree);
        if (p == null) return;
        Plots.stay(p, plot, CartelEnBlanco.MAILBOX);
        who.face(Vec3.atCenterOf(box));
        who.triggerAnim("greet");
        sound(Vec3.atCenterOf(box), SoundEvents.BARREL_CLOSE, 1.2F);
        Vec3 away = who.position().add(Math.cos(a + 1.2) * 30, 0, Math.sin(a + 1.2) * 30);
        who.setNoAi(false);
        who.getNavigation().moveTo(away.x, away.y, away.z, SPEED);
        Plots.say(p, plot, null, "4.drops");
    }

    /** Un árbol con un buzón. */
    private void mailbox(BlockPos tree) {
        for (int y = 0; y < 4; y++) blocks.set(tree.above(y), Blocks.OAK_LOG.defaultBlockState());
        for (int y = 3; y <= 5; y++) {
            int wide = y == 5 ? 1 : 2;
            for (int x = -wide; x <= wide; x++) for (int z = -wide; z <= wide; z++) {
                BlockPos leaf = tree.offset(x, y, z);
                if (Math.abs(x) + Math.abs(z) == wide * 2 || !level.getBlockState(leaf).isAir()) continue;
                blocks.set(leaf, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
            }
        }
        box = tree.above().south();
        blocks.set(box, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));
    }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        if (!s.is(CartelEnBlanco.MAILBOX) || !pos.equals(box)) return;
        if (phase == Phase.DROPS && who != null && who.distanceTo(p) < NenConfig.COMMON.plotNear.get()) {
            p.displayClientMessage(plot.tr("4.wait"), true);
            return;
        }
        sound(Vec3.atCenterOf(box), SoundEvents.BARREL_OPEN, 1);
        Plots.rest(p, plot);
        Plots.say(p, plot, null, "4.receipts#4");
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) { if (phase == Phase.WALK || phase == Phase.LOOK) seen(p); }
}
