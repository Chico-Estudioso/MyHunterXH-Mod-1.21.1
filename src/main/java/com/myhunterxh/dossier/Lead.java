package com.myhunterxh.dossier;

import com.myhunterxh.dossier.DossierState.Step;
import com.myhunterxh.dossier.Rogue.Clue;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Donde está una de las tres pistas: el sitio donde peleó, que se lee pisando sus huellas; quien salió vivo, si se le pregunta bien; y su gente, que habla cuando
 * solo queda uno en pie.
 */
final class Lead extends Stage {

    private static final int TRACES = 3, GANG = 3;
    private static final double WAKES = 9, RING = 3.5, STEP = 1.4;
    /** Cuántos pelean a la vez: el otro espera su turno. */
    private static final int AT_ONCE = 2;

    private final Step step;
    private final Rogue who;
    /** Las huellas que faltan por pisar. */
    private final List<Vec3> traces = new ArrayList<>();
    private final List<CastEntity> foes = new ArrayList<>();
    private boolean awake;

    Lead(ServerPlayer p, DossierState s, ServerLevel level) {
        super(p, level, firm(p, level, s.spot()));
        step = s.step();
        who = s.rogue();
        s.moveTo(at);
        switch (step) {
            case FIELD -> {
                blocks.set(at, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
                blocks.set(at.offset(2, 0, 1), Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST));
                blocks.set(at.offset(-2, 0, 0), Blocks.COBWEB.defaultBlockState());
                for (int i = 0; i < TRACES; i++) {
                    double a = 0.6 + i * Math.PI * 2 / TRACES;
                    traces.add(ground(Math.cos(a) * 5, Math.sin(a) * 5));
                }
            }
            case SURVIVOR -> {
                blocks.set(at, Blocks.CAMPFIRE.defaultBlockState());
                place(Cast.TESTIGO, ground(1.8, 0.6), mid).setPosture(Posture.SIT);
            }
            default -> {
                blocks.set(at, Blocks.CAMPFIRE.defaultBlockState());
                for (int i = 0; i < GANG; i++) {
                    double a = 0.4 + i * Math.PI * 2 / GANG;
                    CastEntity f = place(Cast.MATON, ground(Math.cos(a) * RING, Math.sin(a) * RING), mid);
                    f.measure(p, Math.max(0, Happenings.tier(NenCapabilityProvider.get(p)) - 1), 1, NenType.ENHANCER, random);
                    f.focus();
                    foes.add(f);
                }
            }
        }
    }

    @Override
    public String phase() { return step.id() + (awake ? "/fight" : ""); }

    @Override
    public boolean isFighting() { return awake && !foes.isEmpty(); }

    /** Las que quedan. Para las pruebas. */
    public List<Vec3> traces() { return List.copyOf(traces); }

    void tick(ServerPlayer p, DossierState s) {
        if (step == Step.FIELD) read(p, s);
        else if (step == Step.CREW) fight(p);
        else if (p.tickCount % 5 == 0 && p.position().closerThan(mid, WAKES)) people().forEach(c -> c.face(p.position()));
    }

    // ── Donde peleó ───────────────────────────────────────────────────────────

    /** Con el Gyo se ven sus huellas; quien aún no sabe, las busca agachado. */
    private void read(ServerPlayer p, DossierState s) {
        boolean sees = canSee(p) ? sees(p) : p.isShiftKeyDown();
        if (p.tickCount % 40 == 0 && !sees && p.position().closerThan(mid, WAKES)) p.displayClientMessage(Dossiers.tr(canSee(p) ? "field.gyo" : "field.crouch"), true);
        if (!sees) return;
        if (p.tickCount % 4 == 0) for (Vec3 t : traces) level.sendParticles(p, Dust.of(who.type.getColor(), 1.2F), true, t.x, t.y + 0.15, t.z, 6, 0.3, 0.05, 0.3, 0);
        if (!traces.removeIf(t -> t.distanceTo(p.position()) < STEP)) return;
        sound(p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F + 0.2F * (TRACES - traces.size()));
        if (!traces.isEmpty()) p.displayClientMessage(Dossiers.tr("field.left", traces.size()), true);
        else learnt(p, Clue.FIELD);
    }

    // ── Quien salió vivo ──────────────────────────────────────────────────────

    @Override
    protected void spoken(ServerPlayer p, CastEntity c) {
        if (step != Step.SURVIVOR || Dossiers.of(p).step() != step) return;
        c.triggerAnim("talk_both");
        StoryChoices.ask(p, c.actor(), c.cast().label(), Component.empty().append(Dossiers.tr("survivor.hello")).append("\n\n").append(who.tr("survivor")), List.of(
                new StoryChoices.Option("scared", Dossiers.tr("survivor.ask.scared"), CommonComponents.EMPTY),
                new StoryChoices.Option("how", Dossiers.tr("survivor.ask.how"), CommonComponents.EMPTY),
                new StoryChoices.Option("why", Dossiers.tr("survivor.ask.why"), CommonComponents.EMPTY)), (q, pick) -> {
            if (Dossiers.scene(q) != this || Dossiers.of(q).step() != step) return;
            if (pick.equals("how")) learnt(q, Clue.SURVIVOR);
            else StoryDialogue.speak(q, List.of(Dossiers.tr("survivor." + pick)), null);
        }, null);
    }

    // ── Su gente ──────────────────────────────────────────────────────────────

    private void fight(ServerPlayer p) {
        foes.removeIf(f -> f.isRemoved() || f.isDeadOrDying());
        if (!awake) {
            if (!p.position().closerThan(mid, WAKES) || p.isCreative()) return;
            awake = true;
            p.sendSystemMessage(Dossiers.tr("shout", Cast.MATON.label(), Dossiers.tr("crew.hey")));
            foes.forEach(f -> f.setNoAi(false));
        }
        if (p.tickCount % 10 != 0 || p.isCreative()) return;
        for (int i = 0; i < foes.size(); i++) {
            CastEntity f = foes.get(i);
            if (i < AT_ONCE || f.getLastHurtByMob() == p) f.setTarget(p);
            else f.getLookControl().setLookAt(p);
        }
    }

    @Override
    public boolean struck(CastEntity c, DamageSource source) {
        if (step != Step.CREW || isLeaving() || source.getEntity() != player() || !foes.contains(c)) return false;
        if (!awake) foes.forEach(f -> f.setNoAi(false));
        awake = true;
        return true;
    }

    /** El último no cae: se rinde y lo cuenta. */
    @Override
    public boolean yields(CastEntity c) {
        ServerPlayer p = player();
        if (p == null || !foes.contains(c) || foes.stream().anyMatch(f -> f != c && f.isAlive())) return false;
        foes.clear();
        c.setTarget(null);
        c.setNoAi(true);
        c.glow(null);
        c.setPosture(Posture.KNEEL);
        c.face(p.position());
        learnt(p, Clue.CREW);
        return true;
    }

    private void learnt(ServerPlayer p, Clue clue) {
        Dossiers.learn(p, clue);
        String part = "clue." + clue.name().toLowerCase(Locale.ROOT);
        StoryDialogue.speak(p, List.of(clue == Clue.FIELD ? who.tr(part) : Dossiers.tr("says." + clue.id(), who.tr(part))), null);
    }

    void touch(ServerPlayer p, DossierState s) { if (step == Step.FIELD) p.displayClientMessage(Dossiers.tr("field.cold"), true); }

    @Override
    public BlockPos mark() { return at; }
}
