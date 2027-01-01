package com.myhunterxh.plot.fase;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.skills.SkillTree;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * La noche en que te cazan. El 201 busca por el aura, por el rastro de quien corre y por los trapos con tu olor, y cada poco la Tarjeta late y le dice dónde
 * estás. Encontrarte no hace daño: da ventaja y vuelve a empezar. Pase lo que pase, la vela se apaga y el capítulo sigue.
 */
public final class LongNight extends Scene {

    private enum Phase { LOOKS, KNOCKS, FOLDS, GIVES, OVER }

    /** Una pisada de quien corría. */
    private record Print(Vec3 at, int when) {}

    private static final String BURNT = "burnt", FOUND = "found", RAGS = "rags";
    private static final int THINKS = 10, STUCK = 60, KNOCKS = 80, FOLDS = 100, FADES = 1200, MOST = 90, GOES = 200;
    /** Cuántas veces te encuentra antes de quitarte la Tarjeta. */
    public static final int CATCHES = 3;
    private static final double STARTS = 34, TOUCH = 2.6, NEAR = 14, HEARD = 28, FEELS = 60, TRACKS = 9;

    private final CastEntity who;
    private final List<Print> trail = new ArrayList<>();
    private final List<BlockPos> rags = new ArrayList<>();
    private Phase phase = Phase.LOOKS;
    private @Nullable Vec3 goal;
    private Vec3 blur = Vec3.ZERO, before;
    private boolean sure;
    private int timer, stuck, since;

    LongNight(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.FASE, level, LaFaseQueQuitaron.NIGHT);
        blocks.set(at, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
        who = place(Cast.NADIR, somewhere(p.position(), STARTS), p.position());
        who.alone();
        who.setNoAi(false);
        before = who.position();
        goal = p.position();
        int left = NenConfig.COMMON.faseRags.get() - s.note(RAGS) - count(p);
        if (left > 0) Pouch.give(p, new ItemStack(ModItems.SCENTED_RAG.get(), left));
    }

    static void forget(PlotState s) { for (String key : List.of(BURNT, FOUND, RAGS)) s.note(key, 0); }

    private static int count(ServerPlayer p) { return Pouch.count(p, i -> i.is(ModItems.SCENTED_RAG.get())); }

    /** Tierra firme a esa distancia, hacia cualquier lado. */
    private Vec3 somewhere(Vec3 from, double far) {
        double a = random.nextDouble() * Math.PI * 2;
        return Vec3.atBottomCenterOf(Happening.settle(level, BlockPos.containing(from.add(Math.cos(a) * far, 0, Math.sin(a) * far))));
    }

    // ── Dónde está ────────────────────────────────────────────────────────────

    @Override
    public BlockPos center() {
        ServerPlayer p = player();
        return p == null ? at : p.blockPosition();
    }

    /** Los demás enemigos no se meten: esta noche eres suyo. */
    @Override
    protected boolean isQuiet() { return phase != Phase.OVER; }

    @Override
    public String phase() { return phase.name().toLowerCase(Locale.ROOT); }

    public CastEntity hunter() { return who; }

    // ── La noche ──────────────────────────────────────────────────────────────

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        if (phase == Phase.OVER) return;
        int all = NenConfig.COMMON.faseNight.get() * 20, burnt = s.note(BURNT) + 1;
        s.note(BURNT, burnt);
        since++;
        if (burnt >= all) {
            finish(p, s, true);
            return;
        }
        if (since % 40 == 0) s.moveTo(p.blockPosition());
        tread(p);
        if (burnt % (NenConfig.COMMON.fasePulse.get() * 20) == 0 && phase != Phase.GIVES) pulse(p);
        cues(p);
        if (who.isInWater()) who.setDeltaMovement(who.getDeltaMovement().add(0, 0.08, 0));
        switch (phase) {
            case LOOKS -> look(p, s);
            case KNOCKS -> knock(p, s);
            case FOLDS -> { if (--timer <= 0) phase = Phase.LOOKS; }
            case GIVES -> give(p);
            default -> { }
        }
        if (since % THINKS == 0) p.displayClientMessage(plot.tr("4.bar", LaFaseQueQuitaron.bar(1 - (double) burnt / all), plot.tr("4.near." + hint(p))), true);
    }

    private String hint(ServerPlayer p) {
        double far = who.distanceTo(p);
        return phase == Phase.GIVES ? "gives" : phase == Phase.KNOCKS ? "knock" : phase == Phase.FOLDS ? "folds" : far < NEAR ? "close" : far < HEARD ? "stone" : "birds";
    }

    /** Correr deja rastro. Andar agachado, o andar sin más, no. */
    private void tread(ServerPlayer p) {
        trail.removeIf(t -> since - t.when > FADES);
        if (p.isSprinting() && p.onGround() && (trail.isEmpty() || trail.getLast().at.distanceTo(p.position()) > 2.5)) {
            trail.add(new Print(p.position(), since));
            if (trail.size() > MOST) trail.removeFirst();
        }
        if (since % 20 == 0) for (Print t : trail) level.sendParticles(p, Dust.of(0xE8D9A8, 0.8F), false, t.at.x, t.at.y + 0.08, t.at.z, 2, 0.12, 0, 0.12, 0);
    }

    /** La Tarjeta late: hasta aquí llega su número. */
    private void pulse(ServerPlayer p) {
        goal = p.position();
        sure = true;
        if (phase == Phase.KNOCKS) phase = Phase.LOOKS;
        p.playNotifySound(SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 0.7F, 1.4F);
        burst(Dust.of(0xFFE9B0, 1.6F), p.position().add(0, 1.1, 0), 30, 0.4, 0.05);
        if (!StoryDialogue.isPlaying(p)) p.sendSystemMessage(plot.tr("4.pulse"));
    }

    /** Lo que oye una presa: pájaros, una piedra que cae y, de pronto, nada. */
    private void cues(ServerPlayer p) {
        if (phase == Phase.GIVES || since % 70 != 0) return;
        double far = who.distanceTo(p);
        if (far < NEAR) p.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1, 0.8F);
        else if (far < HEARD) level.playSound(null, who.getX(), who.getY(), who.getZ(), SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.HOSTILE, 2.2F, 0.7F);
        else p.playNotifySound(SoundEvents.PARROT_AMBIENT, SoundSource.AMBIENT, 0.35F, 1.3F);
    }

    // ── Cómo busca ────────────────────────────────────────────────────────────

    /** ¿Le llega su aura? A quien aún no sabe cerrarla le vale con apagarla. */
    private static boolean leaks(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        return cap.getActiveTechnique() != NenTechnique.ZETSU && (cap.isNenActivated() || SkillTree.ZETSU.isUnlocked(cap));
    }

    private boolean spots(ServerPlayer p) {
        double sight = (leaks(p) ? 13 : 5) * (p.isShiftKeyDown() ? 0.6 : 1);
        return who.distanceTo(p) < sight && who.hasLineOfSight(p);
    }

    private void look(ServerPlayer p, PlotState s) {
        boolean seen = spots(p) && !p.isCreative();
        if (seen && who.distanceTo(p) < TOUCH) {
            found(p, s);
            return;
        }
        if (since % THINKS != 0) return;
        if (seen) {
            goal = p.position();
            sure = true;
        } else think(p);
        if (goal == null) goal = somewhere(who.position(), 6 + random.nextInt(12));
        double off = goal.subtract(who.position()).horizontalDistance();
        if (off < 2.2 || off < 5 && who.getNavigation().isDone()) {
            arrive(p);
            return;
        }
        who.getNavigation().moveTo(goal.x, goal.y, goal.z, NenConfig.COMMON.faseSpeed.get() * (seen ? 1.25 : 1));
        if (since % STUCK != 0) return;
        // No encuentra por dónde. Lleva veinte años en esto: aparece más allá.
        if (who.position().distanceTo(before) < 1 && ++stuck > 1) {
            stuck = 0;
            Vec3 past = goal.add(who.position().subtract(goal).multiply(1, 0, 1).normalize().scale(4));
            smoke(who.position());
            Vec3 to = Vec3.atBottomCenterOf(Happening.settle(level, BlockPos.containing(past)));
            who.moveTo(to.x, to.y, to.z);
        } else if (who.position().distanceTo(before) >= 1) stuck = 0;
        before = who.position();
    }

    /** Primero, los trapos; luego, el aura; luego, las pisadas; y si no hay nada, da vueltas por donde te perdió. */
    private void think(ServerPlayer p) {
        BlockPos rag = rags.stream().min(Comparator.comparingDouble(r -> r.distToCenterSqr(who.position()))).orElse(null);
        if (rag != null) {
            goal = Vec3.atBottomCenterOf(rag);
            sure = false;
            return;
        }
        double far = who.distanceTo(p);
        if (leaks(p) && far < FEELS) {
            if (since % 60 == 0) blur = new Vec3(random.nextGaussian(), 0, random.nextGaussian());
            double off = NenCapabilityProvider.get(p).isNenActivated() ? Math.max(0, far - 10) * 0.35 : 6 + far * 0.3;
            goal = p.position().add(blur.scale(off));
            sure = off < 1;
            return;
        }
        if (sure) return; // va adonde latió, y no se distrae
        Print next = trail.stream().filter(t -> t.at.closerThan(who.position(), TRACKS)).max(Comparator.comparingInt(Print::when)).orElse(null);
        if (next != null) goal = next.at;
    }

    /** Ha llegado adonde creía. */
    private void arrive(ServerPlayer p) {
        trail.removeIf(t -> t.at.closerThan(who.position(), 3));
        BlockPos rag = rags.stream().filter(r -> r.distToCenterSqr(who.position()) < 16).findFirst().orElse(null);
        who.getNavigation().stop();
        if (rag != null) {
            rags.remove(rag);
            blocks.set(rag, Blocks.AIR.defaultBlockState());
            phase = Phase.FOLDS; // lo dobla con mucho cuidado
            timer = FOLDS;
            sound(who.position(), SoundEvents.WOOL_PLACE, 0.8F);
        } else if (sure && !p.isCreative() && who.position().subtract(p.position()).horizontalDistance() < 6) { // está detrás de esa pared, o debajo
            phase = Phase.KNOCKS;
            timer = KNOCKS;
        }
        goal = null;
        sure = false;
    }

    /** Llama antes de entrar. */
    private void knock(ServerPlayer p, PlotState s) {
        if (timer % 25 == 0) level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.WOOD_HIT, SoundSource.HOSTILE, 1.4F, 0.6F);
        if (who.position().subtract(p.position()).horizontalDistance() > 9) phase = Phase.LOOKS;
        else if (spots(p) || --timer <= 0) found(p, s);
    }

    // ── Encontrarte ───────────────────────────────────────────────────────────

    private void found(ServerPlayer p, PlotState s) {
        int times = s.note(FOUND) + 1;
        s.note(FOUND, times);
        trail.clear();
        who.getNavigation().stop();
        if (!who.hasLineOfSight(p) || who.distanceTo(p) > 5) beside(p);
        who.face(p.position());
        who.triggerAnim("greet");
        p.playNotifySound(SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.6F, 0.8F);
        if (times >= CATCHES) {
            finish(p, s, false);
            return;
        }
        phase = Phase.GIVES;
        timer = NenConfig.COMMON.faseHead.get() * 20;
        goal = p.position();
        LaFaseQueQuitaron.say(p, null, "4.found." + times);
    }

    /** A su lado, donde quepa. */
    private void beside(ServerPlayer p) {
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            Vec3 to = p.position().add(Math.cos(a) * 1.8, 0, Math.sin(a) * 1.8);
            if (!level.noCollision(who, who.getDimensions(who.getPose()).makeBoundingBox(to))) continue;
            who.moveTo(to.x, to.y, to.z);
            return;
        }
    }

    /** Se da la vuelta y cuenta. */
    private void give(ServerPlayer p) {
        if (timer == NenConfig.COMMON.faseHead.get() * 20 - 60) who.face(who.position().add(who.position().subtract(p.position())));
        if (--timer > 0) return;
        phase = Phase.LOOKS;
        before = who.position();
        sound(who.position(), SoundEvents.BELL_BLOCK, 0.6F);
    }

    /** Cómo acaba: se apaga la vela o te ha quitado la Tarjeta. En los dos casos se le ve el número que le tocó. */
    private void finish(ServerPlayer p, PlotState s, boolean held) {
        phase = Phase.OVER;
        timer = GOES;
        blocks.set(at, Blocks.WHITE_CANDLE.defaultBlockState());
        rags.forEach(r -> blocks.set(r, Blocks.AIR.defaultBlockState()));
        rags.clear();
        Pouch.spend(p, i -> i.is(ModItems.SCENTED_RAG.get()), 64);
        if (held) {
            Vec3 ahead = p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(6));
            BlockPos to = Happening.settle(level, BlockPos.containing(ahead));
            who.moveTo(to.getX() + 0.5, to.getY(), to.getZ() + 0.5);
            who.face(who.position().add(who.position().subtract(p.position())));
            Happenings.pay(p, NenConfig.COMMON.faseHeld.get(), true);
        }
        Plots.rest(p, plot);
        LaFaseQueQuitaron.say(p, null, held ? "4.held#2" : "4.caught#3", "4.abel#3");
    }

    /** Se va andando, de espaldas. */
    @Override
    public boolean fades() {
        ServerPlayer p = player();
        if (phase != Phase.OVER || p == null || who.isRemoved()) return super.fades();
        if (timer == GOES - 60) {
            Vec3 away = who.position().add(who.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(24));
            who.getNavigation().moveTo(away.x, away.y, away.z, 0.8);
        }
        if (--timer > 0) return true;
        smoke(who.position());
        clean();
        return false;
    }

    // ── Mentirle ──────────────────────────────────────────────────────────────

    /** Deja un trapo con su olor. False si ahí no cabe. */
    public boolean drop(ServerPlayer p) {
        BlockPos pos = p.blockPosition();
        if (phase == Phase.OVER || !level.getBlockState(pos).canBeReplaced() || rags.contains(pos) || blocks.has(pos)) return false;
        blocks.set(pos, Blocks.RED_CARPET.defaultBlockState());
        rags.add(pos);
        PlotState s = state(p);
        s.note(RAGS, s.note(RAGS) + 1);
        LaFaseQueQuitaron.hint(p, "4.rag");
        return true;
    }

    /** No se le puede hacer nada, y pegarle es decirle dónde estás. */
    @Override
    public boolean struck(CastEntity hit, DamageSource source) {
        if (phase != Phase.LOOKS && phase != Phase.KNOCKS && phase != Phase.FOLDS || !(source.getEntity() instanceof ServerPlayer p) || !p.getUUID().equals(owner)) return false;
        burst(ParticleTypes.ENCHANTED_HIT, who.position().add(0, 1.2, 0), 8, 0.3, 0.1);
        found(p, state(p));
        return false;
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity to) { if (phase == Phase.LOOKS || phase == Phase.KNOCKS) found(p, s); }
}
