package com.myhunterxh.happening;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.boss.fight.CueField;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.story.Speech;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Alguien que vaga por los caminos y no puede soltar el Arma con voluntad. Pelea la espada, no la persona: para casi todo lo que le llega y va tirando del brazo.
 * De cerca barre a su alrededor. De lejos se lanza en línea recta y se lleva a la persona a rastras; si no le da a nadie se clava en el suelo, y entonces es
 * cuando se le puede quitar. Aquí no muere nadie: al ganarle, la espada le suelta la mano y elige a quien ha podido con ella ({@link Blades}).
 */
public final class Wanderer extends Happening implements CastEntity.Part {

    private enum Step { ROAMS, WARNS, FIGHTS, FREE }

    /** Con lo que pelea, como alguien de un cartel igual de peligroso. */
    private static final int DANGER = 3, COLOR = 0xFF37B8A6;
    /** Hasta dónde pasea mientras espera, desde dónde avisa y a quién tiene en cuenta una vez empezado. */
    private static final int ROAM = 10;
    private static final double HEARS = 10, SIGHT = 32;
    /** Desde ahí la espada se lanza; más cerca, barre, y más lejos no llega y se acerca andando. */
    public static final double LUNGES = 4.5, REACH = 11;
    /** Lo que barre; lo ancho de una estocada y lo que se pasa de quien tiene delante. */
    private static final double SWEEP = 3.4, WIDE = 2.2, PAST = 2.5;
    /** Ticks de cada cosa: lo que habla antes de empezar, lo que descansa, lo que avisa cada golpe, lo que tarda en cruzar y cada cuánto tira de la espada clavada. */
    private static final int TALKS = 70, REST = 30, LUNGE_WARN = 22, SWEEP_WARN = 26, SLIDE = 5, TUG = 12;
    /** Lo que se queda después, cada cuánto se repite un aviso y cuántos golpes parados hacen falta para que la persona diga cómo se hace. */
    private static final int STAYS = 20 * 60, SILENCE = 50, TELLS = 3;

    private final CueField field = new CueField();
    private @Nullable CastEntity who;
    private Step step = Step.ROAMS;
    private int age, left, beat, slide, open, hinted = -SILENCE, guarded;
    private boolean coming, lunge, missed;
    private Vec3 way = Vec3.ZERO;
    private @Nullable UUID last, chosen;

    Wanderer(ServerLevel level, BlockPos at, boolean exact, Collection<UUID> takers) { super(HappeningKind.WANDERER, level, at, exact, takers); }

    private static NenConfig cfg() { return NenConfig.COMMON; }

    // ── Para las pruebas y las fotos ──────────────────────────────────────────

    public @Nullable CastEntity who() { return who; }
    public CueField field() { return field; }
    public String phase() { return open > 0 ? "open" : step.name().toLowerCase(Locale.ROOT); }
    /** ¿Ha avisado de que se lanza? */
    public boolean isLunging() { return coming && lunge; }
    /** ¿Está peleando, o a punto? */
    public boolean isFighting() { return step == Step.WARNS || step == Step.FIGHTS; }

    // ── Vagar ─────────────────────────────────────────────────────────────────

    @Override
    protected void appear(ServerPlayer near) {
        who = place(ModWorldNpcs.PERSONAJE.get(), Vec3.atBottomCenterOf(at));
        if (who == null) return;
        who.dress(Cast.ERRANTE);
        who.setCustomNameVisible(true);
        who.setPart(this);
        who.carry(new ItemStack(ModItems.WILLFUL_BLADE.get()));
        who.measure(near, DANGER, NenType.MANIPULATOR, level.random);
        who.toughen(cfg().happenWandererHealth.get(), 1);
        who.plain();
        who.targetSelector.removeAllGoals(g -> true);
        who.restrictTo(at, ROAM);
        set(Attributes.KNOCKBACK_RESISTANCE, 1); // a la persona la sujeta la espada
        set(Attributes.STEP_HEIGHT, 1.1); // y la sube a rastras por una cuesta
    }

    private void set(Holder<Attribute> attribute, double value) {
        AttributeInstance it = who == null ? null : who.getAttribute(attribute);
        if (it != null) it.setBaseValue(value);
    }

    private void warn(List<ServerPlayer> all) {
        step = Step.WARNS;
        left = TALKS;
        who.alone();
        who.getNavigation().stop();
        for (ServerPlayer p : all) Speech.tell(p, HappeningKind.tr("wanderer.warn"));
    }

    @Override
    protected @Nullable Boolean check() {
        if (who == null || who.isDeadOrDying()) return false;
        if (who.isRemoved()) return null; // se recoge solo, y vuelve a salir
        if (step == Step.FREE) return true;
        age++;
        List<ServerPlayer> all = level.getPlayers(p -> p.isAlive() && !p.isSpectator() && p.position().closerThan(who.position(), SIGHT));
        ServerPlayer p = all.stream().min(Comparator.comparingDouble(o -> o.distanceToSqr(who))).orElse(null);
        switch (step) {
            case ROAMS -> { if (p != null && p.position().closerThan(who.position(), HEARS)) warn(all); }
            case WARNS -> {
                if (p != null) who.face(p.position());
                if (--left <= 0) step = Step.FIGHTS;
            }
            case FIGHTS -> turn(p, all);
            case FREE -> { }
        }
        return null;
    }

    // ── La pelea ──────────────────────────────────────────────────────────────

    private void turn(@Nullable ServerPlayer p, List<ServerPlayer> all) {
        if (age % 20 == 0) at = who.blockPosition(); // la pelea se va moviendo, y lo que se gane se reparte donde acabe
        for (CueField.Strike hit : field.tick()) land(hit, all);
        if (slide > 0) {
            drag(all);
            return;
        }
        if (open > 0) {
            tug();
            return;
        }
        if (beat > 0) beat--;
        if (coming || p == null) return;
        double far = p.position().subtract(who.position()).horizontalDistance();
        if (far > REACH) {
            if (age % 10 == 0) who.getNavigation().moveTo(p, 0.9);
            return;
        }
        who.getNavigation().stop();
        who.face(p.position());
        if (beat > 0) return;
        coming = true;
        lunge = far >= LUNGES;
        who.triggerAnim(lunge ? "wind_aim" : "wind_throw");
        if (!lunge) {
            sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.5F);
            mark(all, CueArea.circle(who.position(), SWEEP), SWEEP_WARN, cfg().happenWandererSweep.get());
            return;
        }
        sound(SoundEvents.TRIDENT_RETURN, 0.6F);
        Vec3 to = p.position().subtract(who.position()).multiply(1, 0, 1);
        way = to.normalize().scale((far + PAST - 1) / SLIDE);
        mark(all, CueArea.line(who.position(), (float) Math.toDegrees(Math.atan2(-to.x, to.z)), far + PAST, WIDE), LUNGE_WARN, cfg().happenWandererLunge.get());
    }

    private void mark(List<ServerPlayer> all, CueArea area, int delay, double share) { field.mark(all, area, delay, (float) share, Dust.of(COLOR, 1.4F)); }

    /** Cae lo que había avisado. */
    private void land(CueField.Strike hit, List<ServerPlayer> all) {
        coming = false;
        missed = true;
        for (ServerPlayer p : all) {
            if (p.isCreative() || !hit.area().contains(p.position())) continue;
            missed = false;
            p.hurt(level.damageSources().magic(), p.getMaxHealth() * hit.share());
        }
        who.triggerAnim(lunge ? "hit_aim" : "hit_throw");
        if (lunge) {
            slide = SLIDE + 1; // el último solo la para
            sound(SoundEvents.PLAYER_ATTACK_STRONG, 0.7F);
            return;
        }
        beat = REST;
        sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.8F);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            puff(ParticleTypes.SWEEP_ATTACK, who.position().add(Math.cos(a) * SWEEP * 0.7, 1, Math.sin(a) * SWEEP * 0.7), 1, 0);
        }
    }

    /** La espada cruza y se lleva a la persona detrás. */
    private void drag(List<ServerPlayer> all) {
        slide--;
        double fall = who.getDeltaMovement().y;
        who.setDeltaMovement(slide > 0 ? way.x : 0, fall, slide > 0 ? way.z : 0);
        who.hurtMarked = true;
        dirt(6);
        if (slide > 0) return;
        if (!missed) {
            beat = REST;
            return;
        }
        open = cfg().happenWandererOpenTicks.get();
        who.setPosture(Posture.KNEEL);
        sound(SoundEvents.TRIDENT_HIT_GROUND, 0.7F);
        dirt(30);
        for (ServerPlayer p : all) p.displayClientMessage(HappeningKind.tr("wanderer.stuck"), true);
    }

    /** Está clavada y la persona tira de ella, hasta que sale. */
    private void tug() {
        if (--open <= 0) {
            who.setPosture(Posture.NONE);
            sound(SoundEvents.TRIDENT_RETURN, 1.2F);
            beat = REST;
        } else if (open % TUG == 0) dirt(8);
    }

    // ── Lo que se ve y se oye ─────────────────────────────────────────────────

    private void sound(SoundEvent what, float pitch) { level.playSound(null, who.blockPosition(), what, SoundSource.HOSTILE, 1, pitch); }
    private void puff(ParticleOptions what, Vec3 where, int many, double wide) { level.sendParticles(what, where.x, where.y, where.z, many, wide, wide, wide, 0.02); }
    private void dirt(int many) { puff(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(who.blockPosition().below())), who.position().add(0, 0.15, 0), many, 0.3); }

    // ── Pegarle ───────────────────────────────────────────────────────────────

    @Override
    public float takes(CastEntity c, DamageSource source, float amount) {
        if (step == Step.FREE || !(source.getEntity() instanceof ServerPlayer p)) return 0;
        last = p.getUUID();
        if (step == Step.ROAMS) warn(List.of(p));
        if (open > 0) return amount * cfg().happenWandererOpen.get().floatValue();
        sound(SoundEvents.SHIELD_BLOCK, 1.3F);
        if (age - hinted >= SILENCE) {
            hinted = age;
            p.displayClientMessage(HappeningKind.tr("wanderer.guard"), true);
            // Si no se da cuenta, se lo dice quien lleva la espada: una vez, y otra bastante después.
            if (++guarded == TELLS || guarded == TELLS * 4) Speech.tell(p, HappeningKind.tr("wanderer.how"));
        }
        return amount * cfg().happenWandererGuard.get().floatValue();
    }

    @Override
    public void talk(ServerPlayer p, CastEntity c) {
        if (step == Step.ROAMS) warn(List.of(p));
        else if (step == Step.FREE && !Speech.isListening(p)) Speech.tell(p, HappeningKind.tr("wanderer.after"));
    }

    // ── Ganar ─────────────────────────────────────────────────────────────────

    /** No cae nadie: la espada le suelta la mano. */
    @Override
    public boolean yields(CastEntity c) {
        if (step == Step.FREE) return true;
        step = Step.FREE;
        at = c.blockPosition();
        quiet();
        c.setDeltaMovement(Vec3.ZERO);
        c.setPosture(Posture.KNEEL);
        c.carry(ItemStack.EMPTY);
        c.glow(null);
        chosen = choose(witnesses(), last, c.position(), Blades.of(level.getServer()));
        return true;
    }

    /** A quién elige: a quien le ha quitado lo último que le quedaba o, si ese ya tiene la suya, a quien esté más cerca y no. Null si la tienen todos. */
    public static @Nullable UUID choose(List<ServerPlayer> near, @Nullable UUID last, Vec3 from, Blades blades) {
        return near.stream().filter(p -> !blades.has(p))
                .min(Comparator.comparing((ServerPlayer p) -> !p.getUUID().equals(last)).thenComparingDouble(p -> p.distanceToSqr(from))).map(ServerPlayer::getUUID).orElse(null);
    }

    @Override
    protected void reward(ServerPlayer p) {
        Happenings.pay(p, cfg().happenWandererPay.get(), true);
        Happenings.say(p, Talk.Word.GOOD);
        ServerPlayer one = chosen == null ? null : level.getServer().getPlayerList().getPlayer(chosen);
        if (one == null) p.sendSystemMessage(HappeningKind.tr("wanderer.dust"));
        else if (one != p) p.sendSystemMessage(HappeningKind.tr("wanderer.other", one.getDisplayName()));
        else {
            Pouch.give(p, Blades.of(level.getServer()).forge(p));
            p.sendSystemMessage(HappeningKind.tr("wanderer.chosen"));
        }
        Speech.tell(p, HappeningKind.tr("wanderer.thanks"));
    }

    @Override
    protected int stay() { return STAYS; }

    // ── Recoger ───────────────────────────────────────────────────────────────

    /** Nada a medias ni pintado en el suelo. */
    private void quiet() {
        slide = open = beat = 0;
        coming = false;
        for (ServerPlayer p : level.players()) if (p.blockPosition().closerThan(at, SIGHT * 2)) field.clear(p);
    }

    @Override
    protected void vanish() {
        quiet();
        who = null;
        step = Step.ROAMS;
        guarded = 0;
    }
}
