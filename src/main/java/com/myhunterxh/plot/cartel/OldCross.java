package com.myhunterxh.plot.cartel;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** El cruce viejo: el primer cartel que se clavó, los tres de la Imprenta y lo que hay escrito por detrás. */
final class OldCross extends Scene {

    private enum Phase { QUIET, SPEAK, FIGHT, CLEAR }

    private static final double WAKES = 6.5, RING = 4.5;
    /** Cuántos pelean a la vez: el otro espera su turno. */
    private static final int AT_ONCE = 2;

    private final List<CastEntity> foes = new ArrayList<>();
    private final BlockPos sign;
    private Phase phase;

    OldCross(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.CARTEL, level, CartelEnBlanco.CROSS, CartelEnBlanco.PAPER);
        phase = s.is(CartelEnBlanco.CROSS) ? Phase.QUIET : Phase.CLEAR;
        blocks.set(at, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        blocks.set(at.above(), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        blocks.set(at.above(2), Blocks.SPRUCE_FENCE.defaultBlockState());
        Vec3 to = p.position().subtract(mid);
        Direction faces = Direction.getNearest(to.x, 0, to.z);
        sign = at.above().relative(faces);
        blocks.set(sign, Blocks.BIRCH_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, faces));
        if (level.getBlockEntity(sign) instanceof SignBlockEntity paper) { // lo demás, en blanco
            paper.setText(paper.getFrontText().setMessage(0, plot.tr("2.sign")), true);
            paper.setWaxed(true);
        }
    }

    @Override
    public BlockPos mark() { return sign; }

    @Override
    public boolean isFighting() { return phase == Phase.FIGHT || phase == Phase.SPEAK; }

    @Override
    public String phase() { return phase.name().toLowerCase(java.util.Locale.ROOT); }

    List<CastEntity> foes() { return List.copyOf(foes); }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        if (phase == Phase.QUIET && p.position().closerThan(mid, WAKES)) appear(p);
        if (phase != Phase.FIGHT) return;
        foes.removeIf(f -> f.isRemoved() || f.isDeadOrDying());
        if (foes.isEmpty()) {
            phase = Phase.CLEAR;
            Plots.stay(p, plot, CartelEnBlanco.PAPER);
            Plots.say(p, plot, null, "2.clear");
            return;
        }
        if (p.tickCount % 10 != 0 || p.isCreative()) return;
        for (int i = 0; i < foes.size(); i++) {
            CastEntity f = foes.get(i);
            if (i < AT_ONCE || f.getLastHurtByMob() == p) f.setTarget(p);
            else f.getLookControl().setLookAt(p);
        }
    }

    /** Salen de la nada, dicen lo suyo y van a por ti. */
    private void appear(ServerPlayer p) {
        phase = Phase.SPEAK;
        double a = Math.atan2(p.getZ() - mid.z, p.getX() - mid.x) + Math.PI;
        for (int i = 0; i < 3; i++) {
            double b = a + (i - 1) * 0.9;
            Vec3 pos = ground(Math.cos(b) * RING, Math.sin(b) * RING);
            CastEntity f = place(i == 1 ? Cast.TINTA : Cast.IMPRESOR, pos, p.position());
            if (i == 1) f.measure(p, 2, NenType.CONJURER, random);
            else f.measure(p, Math.max(0, Happenings.tier(NenCapabilityProvider.get(p)) - 1), 1, NenType.ENHANCER, random);
            f.focus();
            foes.add(f);
            smoke(pos);
        }
        sound(mid, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.7F);
        Plots.say(p, plot, q -> fight(), "2.ink#2");
    }

    private void fight() {
        if (phase != Phase.SPEAK) return;
        phase = Phase.FIGHT;
        foes.forEach(f -> f.setNoAi(false));
    }

    @Override
    public boolean struck(CastEntity who, DamageSource source) {
        if (isLeaving() || source.getEntity() != player()) return false;
        fight(); // quien no espera a que acaben de hablar, empieza
        if (who.cast() != Cast.TINTA || who.getHealth() > who.getMaxHealth() * NenConfig.COMMON.plotInkLeaves.get()) return true;
        vanish(who);
        return false;
    }

    /** Tinta no cae: se va. */
    @Override
    public boolean yields(CastEntity who) {
        if (who.cast() != Cast.TINTA) return false;
        vanish(who);
        return true;
    }

    private void vanish(CastEntity ink) {
        ServerPlayer p = player();
        if (!foes.remove(ink)) return;
        smoke(ink.position());
        sound(ink.position(), SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.7F);
        remove(ink);
        if (p != null) Plots.say(p, plot, null, "2.gone");
    }

    /** Quien acaba con los tres es quien puede leer el papel. */
    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        if (!s.is(CartelEnBlanco.PAPER)) return;
        sound(mid, SoundEvents.BOOK_PAGE_TURN, 0.9F);
        if (canSee(p) && !sees(p)) {
            Plots.say(p, plot, null, "2.blank");
            return;
        }
        Plots.stay(p, plot, CartelEnBlanco.REPORT);
        Plots.say(p, plot, null, sees(p) ? "2.paper.gyo" : "2.paper.light", "2.paper#2");
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {}
}
