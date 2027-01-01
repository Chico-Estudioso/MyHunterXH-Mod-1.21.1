package com.myhunterxh.plot.fase;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.boss.fight.CueField;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * El último fuego: Mateo, el 201 y las dos chapas. O se le quita la suya en un combate que no se gana bajándole la vida, o se cruza hasta él sin aura y con la
 * mano vacía. En ninguno de los dos se muere nadie, tampoco quien juega.
 */
public final class LastFire extends Scene {

    private enum Phase { TALK, COMES, CHOICE, DUEL, OPEN, WAITS, WALK, OVER }

    /** Los tirones que lleva. Se guardan. */
    public static final String TUGS = "tugs";
    private static final int COMES = 100, AFTER = 24, EVERY = 44, SHY = 14;
    /** Desde dónde se cruza, lo que hay que acercarse, lo que se aparta si se asusta y las veces que amaga. */
    private static final double FAR = 13, TOUCH = 2.8, BACKS = 3;
    private static final int FEINTS = 3;
    private static final int STEEL = 0xE8ECF4;

    private final CueField field = new CueField();
    private final CastEntity abel;
    /** Hacia quien llega. El 201 se queda al otro lado del fuego. */
    private final Vec3 to;
    private @Nullable CastEntity he;
    private Phase phase = Phase.TALK;
    private int timer, rest, age, feints, last = -1;
    private double best;
    private boolean falls;

    LastFire(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.FASE, level, LaFaseQueQuitaron.CORSO, LaFaseQueQuitaron.CHOICE, LaFaseQueQuitaron.DUEL, LaFaseQueQuitaron.WALK);
        Vec3 off = p.position().subtract(mid).multiply(1, 0, 1);
        to = off.lengthSqr() < 0.5 ? new Vec3(1, 0, 0) : off.normalize();
        blocks.set(at, Blocks.CAMPFIRE.defaultBlockState());
        blocks.set(at.relative(Direction.getNearest(-to.z, 0, to.x), 2), Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        // De espaldas al camino, por primera vez.
        abel = place(Cast.ABEL, ground(to.x * 1.9, to.z * 1.9), mid);
        abel.setPosture(Posture.SIT);
        if (s.is(LaFaseQueQuitaron.CORSO)) return;
        he = place(Cast.NADIR, ground(-to.x * 4.5, -to.z * 4.5), mid);
        phase = Phase.CHOICE;
        if (s.is(LaFaseQueQuitaron.DUEL)) duel();
        if (s.is(LaFaseQueQuitaron.WALK)) walk();
    }

    @Override
    public boolean isFighting() { return phase == Phase.DUEL || phase == Phase.OPEN || phase == Phase.WAITS; }

    @Override
    public String phase() { return phase.name().toLowerCase(Locale.ROOT); }

    public CueField field() { return field; }
    public int feints() { return feints; }

    // ── Hablar ────────────────────────────────────────────────────────────────

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        switch (phase) {
            case TALK -> LaFaseQueQuitaron.say(p, this::ask, "5.abel#4");
            case CHOICE -> choose(p);
            case OPEN -> { if (who == he) tug(p, s); }
            case DUEL -> { if (who == he) LaFaseQueQuitaron.hint(p, "5.not_yet"); }
            case WALK -> { if (who == he) give(p); }
            default -> { }
        }
    }

    private void ask(ServerPlayer p) {
        if (Plots.of(p) != this || phase != Phase.TALK) return;
        // Callarse también es una respuesta: que lo entiendes.
        LaFaseQueQuitaron.ask(p, Cast.ABEL, "5.ask", (q, pick) -> answered(q, pick.equals("why") ? "5.why" : "5.see"), () -> answered(p, "5.see"),
                LaFaseQueQuitaron.option("why", "5.ask.why"), LaFaseQueQuitaron.option("see", "5.ask.see"));
    }

    private void answered(ServerPlayer p, String line) {
        if (Plots.of(p) != this || phase != Phase.TALK) return;
        phase = Phase.COMES;
        timer = COMES;
        he = place(Cast.NADIR, Happening.ground(level, mid.add(to.scale(-13))), mid);
        he.alone();
        he.setNoAi(false);
        LaFaseQueQuitaron.say(p, q -> {
            if (Plots.of(q) != this || phase != Phase.COMES) return;
            settle();
            Plots.stay(q, plot, LaFaseQueQuitaron.CHOICE);
            phase = Phase.CHOICE;
            choose(q);
        }, line, "5.comes#3");
    }

    /** A su sitio, al otro lado del fuego. */
    private void settle() {
        Vec3 spot = ground(-to.x * 4.5, -to.z * 4.5);
        if (he.position().distanceTo(spot) > 2) he.moveTo(spot.x, spot.y, spot.z);
        he.getNavigation().stop();
        he.setNoAi(true);
        he.face(mid);
    }

    private void choose(ServerPlayer p) {
        he.triggerAnim("talk_both");
        LaFaseQueQuitaron.ask(p, Cast.NADIR, "5.choose", (q, pick) -> {
            if (Plots.of(q) != this || phase != Phase.CHOICE) return;
            boolean hunts = pick.equals("hunt");
            Plots.stay(q, plot, hunts ? LaFaseQueQuitaron.DUEL : LaFaseQueQuitaron.WALK);
            LaFaseQueQuitaron.say(q, r -> {
                if (Plots.of(r) != this || phase != Phase.CHOICE) return;
                if (hunts) duel();
                else walk();
            }, hunts ? "5.hunt#2" : "5.finish#3");
        }, null, LaFaseQueQuitaron.option("hunt", "5.choose.hunt"), LaFaseQueQuitaron.option("finish", "5.choose.finish"));
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        age++;
        for (CueField.Strike hit : field.tick()) if (phase == Phase.WALK) feinted(p, hit); else land(p, hit);
        if (he != null && he.isInWater()) he.setDeltaMovement(he.getDeltaMovement().add(0, 0.08, 0));
        switch (phase) {
            case COMES -> { if (age % 10 == 0) he.getNavigation().moveTo(mid.x - to.x * 4.5, mid.y, mid.z - to.z * 4.5, 0.7); }
            case DUEL -> fight(p, s);
            case OPEN -> {
                he.getLookControl().setLookAt(p);
                if (age % 3 == 0) burst(Dust.of(STEEL, 1.2F), he.position().add(he.getLookAngle().scale(0.4)).add(0, 1.3, 0), 3, 0.08, 0);
                if (age % 5 == 0) LaFaseQueQuitaron.hint(p, "5.open");
                if (--timer <= 0) back(AFTER);
            }
            case WAITS -> {
                if (age % 20 == 0) LaFaseQueQuitaron.hint(p, "5.waits");
                if (--timer > 0 && p.getHealth() < p.getMaxHealth() * 0.7) return;
                float want = p.getMaxHealth() * 0.6F;
                if (p.getHealth() < want) p.heal(want - p.getHealth()); // te tiende una venda
                back(AFTER * 2);
            }
            case WALK -> cross(p);
            default -> { }
        }
    }

    // ── Cazarlo ───────────────────────────────────────────────────────────────

    private void duel() {
        phase = Phase.DUEL;
        rest = AFTER * 2;
        he.alone();
        he.setNoAi(false);
        abel.setPosture(Posture.NONE);
        abel.face(he.position());
    }

    private void back(int wait) {
        phase = Phase.DUEL;
        rest = wait;
        falls = false;
    }

    private static int tugs(PlotState s) { return s.note(TUGS); }

    private void fight(ServerPlayer p, PlotState s) {
        if (p.getHealth() < p.getMaxHealth() * NenConfig.COMMON.faseSpares.get()) {
            spare(p, s);
            return;
        }
        he.getLookControl().setLookAt(p, 40, 40);
        if (falls) return; // ya ha avisado: se queda con el gesto
        double far = he.distanceTo(p);
        if (far > 40) return;
        if (far > 3) {
            if (age % 5 == 0) he.getNavigation().moveTo(p, 1.15 + 0.1 * tugs(s));
        } else he.getNavigation().stop();
        if (--rest > 0 || far > 8 || p.isCreative() || StoryDialogue.isPlaying(p)) return;
        strike(p, tugs(s), far);
    }

    /** Uno de tres, distinto del anterior, y siempre avisado. Con cada tirón avisa menos. */
    private void strike(ServerPlayer p, int tugs, double far) {
        int pick = random.nextInt(3);
        if (pick == last) pick = (pick + 1) % 3;
        if (far > 4.5 && pick == 2) pick = 0;
        last = pick;
        he.getNavigation().stop();
        he.face(p.position());
        float yaw = he.getYRot();
        CueArea area = switch (pick) {
            case 0 -> CueArea.line(he.position(), yaw, 8.5, 2.4);
            case 1 -> CueArea.circle(p.position(), 2.7);
            default -> CueArea.cone(he.position(), yaw, 5.2, 130);
        };
        int warns = (int) Math.round((pick == 1 ? 24 : 20) * NenConfig.COMMON.bossWindup.get() * Math.pow(0.9, tugs));
        falls = true;
        field.mark(p, area, Math.max(12, warns), NenConfig.COMMON.faseShare.get().floatValue(), Dust.of(STEEL, 1.4F));
        he.triggerAnim("attack");
        sound(he.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F);
    }

    private void land(ServerPlayer p, CueField.Strike hit) {
        if (!isFighting() || he == null) return;
        burst(ParticleTypes.SWEEP_ATTACK, he.position().add(he.getLookAngle().scale(1.5)).add(0, 1, 0), 4, 0.6, 0);
        if (phase != Phase.DUEL) return;
        if (hit.area().contains(p.position()) && !p.isCreative()) {
            // Nunca es el golpe que acaba contigo: no ha venido a eso.
            float takes = Math.min(p.getMaxHealth() * hit.share(), p.getHealth() - 1);
            if (takes > 0) p.hurt(level.damageSources().magic(), takes);
            back(AFTER);
            return;
        }
        phase = Phase.OPEN;
        timer = NenConfig.COMMON.faseOpen.get();
        he.getNavigation().stop();
        sound(he.position(), SoundEvents.CHAIN_STEP, 1.5F);
    }

    /** El tirón: con el clic derecho, mientras la chapa cuelga. */
    private void tug(ServerPlayer p, PlotState s) {
        int n = tugs(s) + 1, need = NenConfig.COMMON.faseTugs.get();
        s.note(TUGS, n);
        sound(he.position(), SoundEvents.CHAIN_BREAK, 0.8F + 0.2F * n);
        burst(ParticleTypes.CRIT, he.position().add(0, 1.3, 0), 20, 0.2, 0.2);
        if (n >= need) {
            over(p, false);
            return;
        }
        LaFaseQueQuitaron.hint(p, "5.tug", n, need);
        Vec3 off = he.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(0.9);
        he.setDeltaMovement(off.x, 0.25, off.z);
        back(AFTER + 10);
    }

    /** Vas mal: para, se da la vuelta y espera. Le cuesta un tirón a quien lo llevaba. */
    private void spare(ServerPlayer p, PlotState s) {
        phase = Phase.WAITS;
        timer = NenConfig.COMMON.faseWait.get() * 20;
        field.clear(p);
        s.note(TUGS, Math.max(0, tugs(s) - 1));
        he.getNavigation().stop();
        he.face(he.position().add(he.position().subtract(p.position())));
        p.sendSystemMessage(plot.tr("5.spares"));
    }

    // ── Terminar su Examen ────────────────────────────────────────────────────

    /** No se fía de nadie que no venga a quitarle algo: espera lejos del fuego, al otro lado. */
    private void walk() {
        phase = Phase.WALK;
        Vec3 spot = ground(-to.x * FAR, -to.z * FAR);
        he.setNoAi(true);
        he.moveTo(spot.x, spot.y, spot.z);
        he.face(mid);
        best = Double.MAX_VALUE;
        feints = 0;
        timer = EVERY;
        smoke(spot);
    }

    private static boolean isAuraShut(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        return !cap.isNenActivated() || cap.getActiveTechnique() == NenTechnique.ZETSU;
    }

    private double far(ServerPlayer p) { return he.position().subtract(p.position()).horizontalDistance(); }

    private void cross(ServerPlayer p) {
        double far = far(p);
        if (age % 10 == 0) he.face(p.position());
        String wrong = !isAuraShut(p) ? "5.walk.aura" : !p.getMainHandItem().isEmpty() ? "5.walk.hand" : null;
        if (wrong != null) {
            if (age % 5 == 0) LaFaseQueQuitaron.hint(p, wrong);
            if (far < 9 && age % 20 == 0) shy(p, null);
            best = far;
            timer = EVERY;
            return;
        }
        if (far > best + 2.5) shy(p, "5.walk.back");
        best = Math.min(best, far);
        if (age % 5 == 0) LaFaseQueQuitaron.hint(p, feints >= FEINTS && far < TOUCH ? "5.walk.hand_it" : "5.walk.on");
        if (falls || far > FAR + 2 || --timer > 0) return;
        timer = EVERY;
        falls = true;
        he.face(p.position());
        he.triggerAnim("attack");
        // Una raya de él a ti: andando hacia él no se sale de ella.
        field.mark(p, CueArea.line(he.position(), he.getYRot(), far + 4, 3.4), 24, 0, Dust.of(STEEL, 1.4F));
        sound(he.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F);
    }

    /** El golpe se queda a un dedo. Si te has apartado, no se fía. */
    private void feinted(ServerPlayer p, CueField.Strike hit) {
        falls = false;
        if (!hit.area().contains(p.position())) {
            shy(p, "5.walk.dodged");
            return;
        }
        feints++;
        p.playNotifySound(SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.2F, 1.6F);
        burst(ParticleTypes.SWEEP_ATTACK, p.getEyePosition().add(p.getLookAngle().scale(0.8)), 1, 0, 0);
    }

    /** Se aparta unos pasos. */
    private void shy(ServerPlayer p, @Nullable String why) {
        Vec3 off = he.position().subtract(p.position()).multiply(1, 0, 1);
        Vec3 spot = Happening.ground(level, he.position().add((off.lengthSqr() < 0.01 ? to.scale(-1) : off.normalize()).scale(BACKS)));
        if (spot.distanceTo(mid) < FAR + SHY) he.moveTo(spot.x, spot.y, spot.z);
        he.face(p.position());
        sound(he.position(), SoundEvents.GRAVEL_STEP, 0.8F);
        if (why != null) p.sendSystemMessage(plot.tr(why));
        best = far(p);
        timer = EVERY;
    }

    private void give(ServerPlayer p) {
        if (far(p) < TOUCH + 0.6 && feints >= FEINTS && isAuraShut(p) && p.getMainHandItem().isEmpty()) over(p, true);
        else LaFaseQueQuitaron.hint(p, "5.walk.not_yet");
    }

    // ── Cómo acaba ────────────────────────────────────────────────────────────

    private void over(ServerPlayer p, boolean passed) {
        phase = Phase.OVER;
        field.clear(p);
        he.getNavigation().stop();
        he.setDeltaMovement(Vec3.ZERO);
        he.setNoAi(true);
        he.setPosture(passed ? Posture.NONE : Posture.SIT);
        Vec3 side = he.position().subtract(mid).multiply(1, 0, 1).normalize().yRot(1.2F).scale(1.8);
        Vec3 spot = Happening.ground(level, he.position().add(side));
        abel.setPosture(Posture.NONE);
        abel.moveTo(spot.x, spot.y, spot.z);
        abel.face(he.position());
        he.face(passed ? abel.position() : p.position());
        LaFaseQueQuitaron.end(p, passed);
    }

    /** Los golpes no le hacen nada: tiene la chapa. */
    @Override
    public boolean struck(CastEntity who, DamageSource source) {
        if (who != he || !(source.getEntity() instanceof ServerPlayer p) || !p.getUUID().equals(owner)) return false;
        if (phase == Phase.WALK) shy(p, "5.walk.struck");
        else if (isFighting()) {
            sound(he.position(), SoundEvents.SHIELD_BLOCK, 1.4F);
            burst(ParticleTypes.ENCHANTED_HIT, he.position().add(0, 1.2, 0), 6, 0.3, 0.1);
            if (phase == Phase.DUEL && age % 3 == 0) LaFaseQueQuitaron.hint(p, "5.clink");
        }
        return false;
    }

    @Override
    public void clean() {
        ServerPlayer p = player();
        if (p != null) field.clear(p);
        super.clean();
    }
}
