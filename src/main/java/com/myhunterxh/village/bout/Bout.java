package com.myhunterxh.village.bout;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.boss.fight.CueField;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.system.Sparring;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.village.Kin;
import com.myhunterxh.village.Round;
import com.myhunterxh.village.Tourney;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;

/**
 * Un combate del torneo, en la piedra de la plaza. No muere nadie: quien cae hinca la rodilla, y quien juega se queda con un punto de vida. Cada uno tiene una
 * sola regla, que decide cuánto le quita cada golpe. Sin saberla se gana igual, y cuesta bastante más: lo mide {@code TourneyTests}.
 */
public abstract class Bout extends Stage {

    /**
     * Quién lo juega, cuál es, de qué aldea son y dónde está el centro de la piedra. {@code after}: qué pasa al acabar, con si se ha ganado, si es un encuentro
     * fuera de la aldea. Ahí no hay piedra: el suelo es el que haya, y el rival aguanta menos.
     */
    public record Call(ServerPlayer player, Round round, Hollow home, ServerLevel level, BlockPos at, @Nullable BiConsumer<ServerPlayer, Boolean> after) {
        public Call(ServerPlayer player, Round round, Hollow home, ServerLevel level, BlockPos at) { this(player, round, home, level, at, null); }
    }

    public enum Phase { COMING, FIGHT, WON, LOST, OVER }

    /** Hasta dónde llega la piedra. Fuera se avisa, y más lejos se da por perdido. */
    public static final double RING = 10;
    private static final double GONE = RING + 8;
    private static final int COMING = 60, BOW = 70;
    /** Lo que tarda en repetirse el mismo aviso. */
    private static final int SILENCE = 50;

    public final Round round;
    public final Hollow home;
    private final @Nullable BiConsumer<ServerPlayer, Boolean> after;
    protected final CueField field = new CueField();
    protected final List<CastEntity> foes = new ArrayList<>();
    protected int age;
    private Phase phase = Phase.COMING;
    private int left = COMING, hinted = -SILENCE;

    protected Bout(Call call) {
        super(call.player, call.level, call.at);
        round = call.round;
        home = call.home;
        after = call.after;
        begin(call.player);
        if (phase == Phase.COMING) Sparring.add(owner);
    }

    // ── Lo que cambia de uno a otro ───────────────────────────────────────────

    /** Salen a la piedra. Por defecto, cada cual enfrente. */
    protected void begin(ServerPlayer p) { for (int i = 0; i < round.who.size(); i++) enter(p, round.who.get(i), (i - (round.who.size() - 1) / 2.0) * 4); }

    protected abstract void turn(ServerPlayer p);

    /** Cuánto le quita ese golpe. */
    protected abstract float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount);

    /** Le habría tumbado. True si de verdad ha caído. */
    protected boolean falls(ServerPlayer p, CastEntity who) { return true; }

    /** En qué momento está, para las pruebas y las fotos. */
    protected String how() { return ""; }

    // ── El combate ────────────────────────────────────────────────────────────

    /** Un tick. False cuando ya se ha acabado del todo. */
    public final boolean tick(ServerPlayer p) {
        switch (phase) {
            case COMING -> {
                if (left % 20 == 0 && left > 0) sound(mid, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 0.7F);
                if (--left > 0) break;
                phase = Phase.FIGHT;
                sound(mid, SoundEvents.BELL_BLOCK, 0.7F);
                for (CastEntity f : foes) f.setNoAi(false);
            }
            case FIGHT -> fight(p);
            case WON, LOST -> {
                if (--left <= 0) phase = Phase.OVER;
            }
            case OVER -> { }
        }
        return phase != Phase.OVER;
    }

    private void fight(ServerPlayer p) {
        age++;
        for (CueField.Strike hit : field.tick()) {
            boolean caught = hit.area().contains(p.position()) && !p.isCreative();
            if (caught) p.hurt(level.damageSources().magic(), p.getMaxHealth() * hit.share());
            burst(hit.dust(), new Vec3(hit.area().x(), hit.area().y() + 0.3, hit.area().z()), 30, 0.8, 0.1);
            fell(p, hit, caught);
            if (phase != Phase.FIGHT) return;
        }
        turn(p);
        if (phase != Phase.FIGHT) return;
        for (CastEntity f : foes) keepIn(f);
        double off = p.position().subtract(mid).horizontalDistance();
        if (off > RING + 2 && age % 20 == 0) p.displayClientMessage(Tourney.tr(isOutside() ? "edge.outside" : "edge"), true);
        if (!p.isAlive() || p.level() != level || off > GONE || p.getHealth() <= Sparring.koThreshold(p)) end(p, false);
        else if (foes.stream().allMatch(f -> f.isRemoved() || isDown(f))) end(p, true);
    }

    /** Ha caído un golpe avisado en el suelo, y ha dado o no. */
    protected void fell(ServerPlayer p, CueField.Strike hit, boolean caught) {}

    private void end(ServerPlayer p, boolean won) {
        phase = won ? Phase.WON : Phase.LOST;
        left = BOW;
        Sparring.remove(owner);
        field.clear(p);
        for (CastEntity f : foes) {
            f.alone();
            f.getNavigation().stop();
            f.setInvisible(false);
            f.setPosture(won ? Posture.KNEEL : Posture.NONE);
            f.face(p.position());
        }
        if (p.isAlive()) p.setHealth(Math.max(p.getHealth(), p.getMaxHealth() * 0.5F));
        sound(mid, SoundEvents.BELL_BLOCK, won ? 1 : 0.5F);
        if (after != null) after.accept(p, won);
        else Tourney.ended(p, this, won);
    }

    /** ¿Es fuera de la aldea, sin piedra? */
    protected final boolean isOutside() { return after != null; }

    public final boolean isOver() { return phase == Phase.OVER; }
    public final boolean isWon() { return phase == Phase.WON; }
    public final CueField field() { return field; }
    public final List<CastEntity> foes() { return List.copyOf(foes); }
    /** Quien pelea ahora mismo: a quien todavía hay que tumbar. */
    public final List<CastEntity> standing() { return foes.stream().filter(f -> !f.isRemoved() && !isDown(f)).toList(); }

    @Override
    public final String phase() { return phase == Phase.FIGHT ? "fight/" + how() : phase.name().toLowerCase(Locale.ROOT); }

    @Override
    public final boolean isFighting() { return phase == Phase.FIGHT || phase == Phase.COMING; }

    // ── Lo que comparten ──────────────────────────────────────────────────────

    protected static boolean isDown(CastEntity c) { return c.getPosture() == Posture.KNEEL && c.getHealth() <= 1; }

    protected final CastEntity foe() { return foes.getFirst(); }

    protected final Cast cast(Kin kin) { return kin.who(home, 0); }

    /** Sale enfrente de quien juega, a esos bloques del centro hacia el lado y mirándole. */
    protected final CastEntity enter(ServerPlayer p, Kin kin, double side) {
        Vec3 to = mid.subtract(p.position()).multiply(1, 0, 1);
        Vec3 way = to.lengthSqr() < 1 ? new Vec3(0, 0, 1) : to.normalize(), flank = new Vec3(-way.z, 0, way.x);
        CastEntity c = place(cast(kin), onFloor(mid.add(way.scale(5)).add(flank.scale(side))), p.position());
        c.measure(p, round.danger, round.type, random);
        c.plain();
        c.calm();
        c.toughen(NenConfig.COMMON.tourneyHealth[round.ordinal()].get() * (isOutside() ? NenConfig.COMMON.taleRival.get() : 1), NenConfig.COMMON.tourneyDamage.get());
        firm(c, NenConfig.COMMON.tourneyFirm.get());
        foes.add(c);
        smoke(c.position());
        return c;
    }

    /** Lo que aguanta en su sitio cuando le empujan. */
    protected static void firm(CastEntity c, double how) {
        var stays = c.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
        if (stays != null) stays.setBaseValue(how);
    }

    /** A nadie se le saca de la piedra a empujones: quien le siguiera fuera daría el combate por perdido. */
    private void keepIn(CastEntity c) {
        Vec3 off = c.position().subtract(mid).multiply(1, 0, 1);
        if (off.length() <= RING - 1) return;
        Vec3 to = mid.add(off.normalize().scale(RING - 1));
        c.setPos(to.x, c.getY(), to.z);
        c.setDeltaMovement(0, Math.min(0, c.getDeltaMovement().y), 0);
    }

    /** Va a por quien juega. */
    protected final void chase(ServerPlayer p, CastEntity c) { if (age % 10 == 0 && !p.isCreative()) c.setTarget(p); }

    /** Avisa en el suelo de dónde va a caer algo. {@code share}: la parte de la vida máxima que quita. */
    protected final void mark(ServerPlayer p, CueArea area, int delay, double share) { field.mark(p, area, delay, (float) share, Dust.of(round.type.getColor(), 1.4F)); }

    /** Lo que se ve cuando un golpe no hace lo que debería. No dice la regla: la enseña. */
    protected final void hint(ServerPlayer p, CastEntity c) {
        sound(c.position(), SoundEvents.SHIELD_BLOCK, 1.3F);
        if (age - hinted < SILENCE) return;
        hinted = age;
        p.displayClientMessage(Tourney.tr("hint." + round.id()), true);
    }

    /** ¿Ha llegado de lejos, con un Hatsu o lanzado? */
    protected static boolean isFar(ServerPlayer p, CastEntity who, DamageSource source) {
        return source.getDirectEntity() != p || HatsuTechnique.isCasting() && p.distanceTo(who) > 4.5;
    }

    /** Donde está quien juega, a ras de la piedra. */
    protected final Vec3 feet(ServerPlayer p) { return onFloor(new Vec3(p.getX(), isOutside() ? p.getY() : mid.y, p.getZ())); }

    /** Ese punto, sin salirse de la piedra. */
    protected final Vec3 inside(Vec3 to) {
        Vec3 off = to.subtract(mid).multiply(1, 0, 1);
        return onFloor(off.length() <= RING - 1.5 ? new Vec3(to.x, isOutside() ? to.y : mid.y, to.z) : mid.add(off.normalize().scale(RING - 1.5)));
    }

    /** La piedra es llana. Fuera de ella, el suelo que haya en ese sitio. */
    private Vec3 onFloor(Vec3 to) { return isOutside() ? Happening.ground(level, to) : to; }

    protected static Vec3 flat(Vec3 v) {
        Vec3 f = v.multiply(1, 0, 1);
        return f.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : f.normalize();
    }

    // ── Lo que le pasa a su gente ─────────────────────────────────────────────

    @Override
    public final float takes(CastEntity c, DamageSource source, float amount) {
        ServerPlayer p = player();
        return phase != Phase.FIGHT || p == null || source.getEntity() != p || isDown(c) ? 0 : takes(p, c, source, amount);
    }

    @Override
    public final boolean yields(CastEntity c) {
        ServerPlayer p = player();
        if (phase != Phase.FIGHT || p == null || !falls(p, c)) return true;
        c.setTarget(null);
        c.getNavigation().stop();
        c.setPosture(Posture.KNEEL);
        burst(ParticleTypes.POOF, c.position().add(0, 0.4, 0), 10, 0.3, 0.02);
        return true;
    }

    @Override
    protected void spoken(ServerPlayer p, CastEntity c) {}

    @Override
    public void clean() {
        Sparring.remove(owner);
        ServerPlayer p = player();
        if (p != null) field.clear(p);
        super.clean();
    }
}
