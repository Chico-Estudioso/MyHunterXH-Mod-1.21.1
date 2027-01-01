package com.myhunterxh.plot.fase;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hunt.alpha.AlphaEntity;
import com.myhunterxh.hunt.alpha.AlphaKind;
import com.myhunterxh.hunt.alpha.AlphaMove;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.Locale;

/**
 * La primera presa: Mateo en su piedra y, más abajo, la bestia en el corral. Primero se la mira, y lo que se aprende se nota al pelear. Se puede ir a por ella sin
 * mirarla: es la misma, sin nada de lo que ya se sabría.
 */
public final class Corral extends Scene {

    private enum Phase { WATCH, WARNED, FIGHT, BADGE }

    /** Lo que hace, por turnos, y lo que se puede aprender de cada cosa. */
    public enum Habit {
        LIMP(140), ATTACK(120), REST(130);

        final int lasts;

        Habit(int lasts) { this.lasts = lasts; }

        String id() { return name().toLowerCase(Locale.ROOT); }
        public String note() { return "seen_" + id(); }
    }

    private static final String FELL = "beast_fell";
    /** Lo lejos que está el corral, lo grande que es, y a cuánto se la ve bien. */
    private static final double FAR = 24, WIDE = 6, SHARP = 44;
    /** Lo que tarda en olerte, lo lejos que hay que irse y cuánto rato para que lo deje, y a cuánto se da por perdida la pelea. */
    private static final int WARY = 12, CALMS = 40;
    private static final double AWAY = 21, WAKES = 11, LOST = 44;
    /** Lo centrada que tiene que estar en la vista. */
    private static final double AIM = Math.cos(Math.toRadians(11));

    private final BlockPos pen, bale;
    private final Vec3 yard;
    private AlphaEntity beast;
    private CastEntity abel;
    private Phase phase = Phase.WATCH;
    private int turn, clock, wary, timer;
    private double walks;
    private Vec3 last = Vec3.ZERO;

    Corral(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.FASE, level, LaFaseQueQuitaron.WATCH, LaFaseQueQuitaron.PREY);
        pen = findPen();
        yard = Vec3.atBottomCenterOf(pen);
        last = yard;
        double to = Math.atan2(yard.z - mid.z, yard.x - mid.x);
        blocks.set(at, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        blocks.set(BlockPos.containing(ground(Math.cos(to + 1.6) * 1.3, Math.sin(to + 1.6) * 1.3)), Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState());
        bale = fence(to + Math.PI);
        if (s.note(FELL) > 0) {
            phase = Phase.BADGE;
            timer = 30;
            return;
        }
        abel = place(Cast.ABEL, ground(Math.cos(to - 1.6) * 1.7, Math.sin(to - 1.6) * 1.7), yard);
        abel.setPosture(Posture.SIT);
        beast = ModEntities.ALPHAS.get(AlphaKind.WOLF).get().create(level);
        if (beast == null) throw new IllegalStateException("No se puede crear a la bestia del corral");
        beast.moveTo(yard.x, yard.y, yard.z, random.nextFloat() * 360, 0);
        beast.setCustomName(plot.tr("1.beast"));
        beast.stage(Math.max(1, NenCapabilityProvider.get(p).getHunterLevel() - NenConfig.COMMON.faseMargin.get()));
        beast.setPersistenceRequired();
        level.addFreshEntity(beast);
    }

    static void forget(PlotState s) {
        s.note(FELL, 0);
        for (Habit h : Habit.values()) s.note(h.note(), 0);
    }

    // ── El sitio ──────────────────────────────────────────────────────────────

    /** Hacia donde el suelo esté más a la misma altura y se vea desde la piedra. */
    private BlockPos findPen() {
        BlockPos best = at;
        double least = Double.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            BlockPos want = at.offset((int) Math.round(Math.cos(a) * FAR), 0, (int) Math.round(Math.sin(a) * FAR)), got = Happening.settle(level, want);
            double off = Math.abs(got.getY() - at.getY()) + Math.hypot(got.getX() - want.getX(), got.getZ() - want.getZ()) * 0.5;
            ClipContext line = new ClipContext(mid.add(0, 1.6, 0), Vec3.atBottomCenterOf(got).add(0, 1.4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
            if (level.clip(line).getType() != HitResult.Type.MISS) off += 12;
            if (off >= least) continue;
            least = off;
            best = got;
        }
        return best;
    }

    /** Lo que queda del corral, abierto hacia la piedra. Devuelve la paca con la que se ceba. */
    private BlockPos fence(double open) {
        for (int i = 0; i < 28; i++) {
            double a = i * Math.PI * 2 / 28, off = Math.abs(Math.atan2(Math.sin(a - open), Math.cos(a - open)));
            if (off < 0.8 || i % 5 == 3) continue;
            BlockPos post = BlockPos.containing(Happening.ground(level, yard.add(Math.cos(a) * WIDE, 0, Math.sin(a) * WIDE)));
            blocks.set(post, Blocks.OAK_FENCE.defaultBlockState());
        }
        blocks.settle();
        BlockPos hay = BlockPos.containing(Happening.ground(level, yard.add(-Math.cos(open) * 3.6, 0, -Math.sin(open) * 3.6)));
        blocks.set(hay, Blocks.HAY_BLOCK.defaultBlockState());
        BlockPos bones = BlockPos.containing(Happening.ground(level, yard.add(Math.cos(open + 1.4) * 4, 0, Math.sin(open + 1.4) * 4)));
        blocks.set(bones, Blocks.BONE_BLOCK.defaultBlockState());
        blocks.set(BlockPos.containing(Happening.ground(level, yard.add(Math.cos(open - 1.5) * 4.3, 0, Math.sin(open - 1.5) * 4.3))), Blocks.CAULDRON.defaultBlockState());
        return hay;
    }

    @Override
    public BlockPos mark() { return pen; }

    @Override
    public boolean isFighting() { return phase == Phase.FIGHT; }

    @Override
    public String phase() { return phase == Phase.WATCH ? "watch/" + habit().id() : phase.name().toLowerCase(Locale.ROOT); }

    public AlphaEntity beast() { return beast; }

    @Override
    public boolean isBroken() { return super.isBroken() || beast != null && phase != Phase.BADGE && beast.isRemoved() && beast.getRemovalReason() != Entity.RemovalReason.KILLED; }

    // ── Lo que hace ella ──────────────────────────────────────────────────────

    private Habit habit() { return Habit.values()[turn]; }

    /** Cojea de vuelta en vuelta, se ceba con la paca y se echa. Siempre igual: por eso se le aprende. */
    private void live() {
        Habit now = habit();
        if (++clock == 1) beast.setResting(now == Habit.REST);
        double open = Math.atan2(yard.z - Vec3.atCenterOf(bale).z, yard.x - Vec3.atCenterOf(bale).x);
        switch (now) {
            case LIMP -> {
                if (clock % 22 == 1) {
                    walks += 0.8;
                    Vec3 to = yard.add(Math.cos(walks) * 3.2, 0, Math.sin(walks) * 3.2);
                    beast.getNavigation().moveTo(to.x, to.y, to.z, 0.55);
                } else if (clock % 22 == 13) {
                    beast.getNavigation().stop();
                    Vec3 leg = beast.position().add(Vec3.directionFromRotation(0, beast.yBodyRot).yRot((float) Math.toRadians(-150)).scale(0.9));
                    burst(Dust.of(0xB02A22, 1.3F), leg.add(0, 0.3, 0), 8, 0.12, 0);
                    sound(leg, SoundEvents.WOLF_WHINE, 0.55F);
                }
            }
            case ATTACK -> {
                Vec3 back = yard.add(Math.cos(open) * 3, 0, Math.sin(open) * 3);
                if (clock == 2) beast.getNavigation().moveTo(back.x, back.y, back.z, 0.8);
                if (clock == 45) beast.show(level, AlphaMove.LEAP, Vec3.atBottomCenterOf(bale), 1);
                if (clock == 78) beast.show(level, AlphaMove.SWEEP, Vec3.atBottomCenterOf(bale), 1);
                if (clock == 66 || clock == 92) burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), Vec3.atCenterOf(bale), 30, 0.5, 0.1);
            }
            case REST -> {
                if (clock == 1) beast.getNavigation().stop();
                if (clock % 30 == 10) {
                    burst(ParticleTypes.CLOUD, beast.getEyePosition().add(beast.getLookAngle().scale(1.2)), 3, 0.1, 0.01);
                    sound(beast.position(), SoundEvents.FOX_SLEEP, 0.5F);
                }
            }
        }
        if (clock < now.lasts) return;
        clock = 0;
        turn = (turn + 1) % Habit.values().length;
    }

    // ── Mirarla ───────────────────────────────────────────────────────────────

    private static double smell(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        return NenConfig.COMMON.faseSmell.get() * (cap.getActiveTechnique() == NenTechnique.ZETSU ? 1 / 3.0 : p.isShiftKeyDown() ? 0.5 : 1);
    }

    /** ¿La tiene en el centro de la vista, y sin nada en medio? */
    private boolean looks(ServerPlayer p) {
        Vec3 to = beast.position().add(0, beast.getBbHeight() * 0.6, 0).subtract(p.getEyePosition());
        return to.length() < SHARP && p.getLookAngle().dot(to.normalize()) > AIM && p.hasLineOfSight(beast);
    }

    private double far(ServerPlayer p) { return beast.position().subtract(p.position()).horizontalDistance(); }

    private void watch(ServerPlayer p, PlotState s) {
        wary = far(p) < smell(p) ? wary + 1 : Math.max(0, wary - 1);
        if (wary > WARY) {
            warned(p);
            return;
        }
        Habit now = habit();
        int need = NenConfig.COMMON.faseWatch.get(), had = s.note(now.note());
        boolean looks = looks(p), known = had >= need;
        if (looks && !known) {
            s.note(now.note(), ++had);
            if (had == need) learnt(p, s, now);
        }
        if (p.tickCount % 5 != 0) return;
        if (!looks) LaFaseQueQuitaron.hint(p, "1.look");
        else if (known) LaFaseQueQuitaron.hint(p, "1.known." + now.id());
        else LaFaseQueQuitaron.hint(p, "1.watch." + now.id(), LaFaseQueQuitaron.bar((double) had / need));
    }

    private static boolean knows(PlotState s, Habit h) { return s.note(h.note()) >= NenConfig.COMMON.faseWatch.get(); }

    private void learnt(ServerPlayer p, PlotState s, Habit what) {
        p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, 1);
        LaFaseQueQuitaron.say(p, null, "1.seen." + what.id());
        for (Habit h : Habit.values()) if (!knows(s, h)) return;
        Plots.stay(p, plot, LaFaseQueQuitaron.PREY);
        LaFaseQueQuitaron.say(p, null, "1.known#2");
    }

    /** La ha olido: amaga hasta que se vaya. No pierde nada de lo que ya sabe. */
    private void warned(ServerPlayer p) {
        phase = Phase.WARNED;
        wary = timer = 0;
        clock = 0;
        beast.setResting(false);
        beast.getNavigation().stop();
        sound(beast.position(), SoundEvents.WOLF_GROWL, 0.5F);
    }

    private void warn(ServerPlayer p) {
        double far = far(p);
        if (p.tickCount % 5 == 0) LaFaseQueQuitaron.hint(p, "1.smelt");
        if (!beast.isStriking()) {
            beast.getLookControl().setLookAt(p, 30, 30);
            if (p.tickCount % 45 == 0 && far < 17 && !p.isCreative()) beast.show(level, AlphaMove.CHARGE, p.position(), 0.5);
            else if (p.tickCount % 20 == 0 && beast.position().distanceTo(yard) > 3) beast.getNavigation().moveTo(yard.x, yard.y, yard.z, 0.9);
        }
        timer = far > AWAY ? timer + 1 : 0;
        if (timer > CALMS) phase = Phase.WATCH;
    }

    // ── Pelear ────────────────────────────────────────────────────────────────

    private void fight(ServerPlayer p, PlotState s) {
        if (s.is(LaFaseQueQuitaron.WATCH)) { // sin acabar de mirarla
            Plots.stay(p, plot, LaFaseQueQuitaron.PREY);
            LaFaseQueQuitaron.say(p, null, "1.rush");
        }
        NenConfig c = NenConfig.COMMON;
        phase = Phase.FIGHT;
        beast.setResting(false);
        beast.study(knows(s, Habit.ATTACK) ? c.faseWarns.get() : 1, knows(s, Habit.LIMP) ? c.faseHurts.get() : 1, knows(s, Habit.REST) ? c.faseRests.get() : 1);
        beast.setTarget(p);
        sound(beast.position(), SoundEvents.RAVAGER_ROAR, 0.9F);
    }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        if (phase == Phase.BADGE) {
            if (timer > 0 && --timer == 0) badge(p);
            return;
        }
        if (beast.isDeadOrDying()) {
            s.note(FELL, 1);
            if (s.is(LaFaseQueQuitaron.WATCH)) Plots.stay(p, plot, LaFaseQueQuitaron.PREY); // de un golpe
            phase = Phase.BADGE;
            timer = 50;
            last = beast.position();
            return;
        }
        if (phase != Phase.FIGHT && (beast.getHealth() < beast.getMaxHealth() || s.is(LaFaseQueQuitaron.PREY) && far(p) < WAKES && !p.isCreative())) fight(p, s);
        switch (phase) {
            case WATCH -> {
                live();
                if (s.is(LaFaseQueQuitaron.WATCH)) watch(p, s);
            }
            case WARNED -> warn(p);
            case FIGHT -> {
                if (p.position().distanceTo(yard) > LOST) { // se vuelve a su corral y se lame las heridas
                    beast.setTarget(null);
                    beast.setHealth(beast.getMaxHealth());
                    beast.getNavigation().moveTo(yard.x, yard.y, yard.z, 1);
                    phase = Phase.WATCH;
                } else if (p.tickCount % 10 == 0 && !p.isCreative()) beast.setTarget(p);
            }
            default -> { }
        }
    }

    // ── La chapa ──────────────────────────────────────────────────────────────

    /** Mateo ha bajado sin hacer ruido. */
    private void badge(ServerPlayer p) {
        if (abel != null) remove(abel);
        Vec3 off = last.subtract(p.position()).multiply(1, 0, 1);
        off = off.lengthSqr() < 1 ? new Vec3(1, 0, 0) : off.normalize();
        abel = place(Cast.ABEL, Happening.ground(level, last.add(off.yRot(0.9F).scale(1.6))), p.position());
        LaFaseQueQuitaron.say(p, q -> { if (LaFaseQueQuitaron.state(q).is(LaFaseQueQuitaron.PREY)) Plots.rest(q, plot); }, "1.badge#4", "1.move#2");
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        if (phase == Phase.BADGE) return;
        if (s.is(LaFaseQueQuitaron.PREY)) {
            LaFaseQueQuitaron.say(p, null, "1.go");
            return;
        }
        boolean fresh = true;
        for (Habit h : Habit.values()) fresh &= s.note(h.note()) == 0;
        LaFaseQueQuitaron.say(p, null, fresh ? "1.sit#2" : "1.more");
    }

    @Override
    public void clean() {
        super.clean();
        if (beast != null && !beast.isRemoved()) beast.discard();
    }
}
