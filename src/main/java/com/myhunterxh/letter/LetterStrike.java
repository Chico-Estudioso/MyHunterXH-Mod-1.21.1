package com.myhunterxh.letter;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.strike.EightNodes;
import com.myhunterxh.hatsu.trick.Tricks;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Lo que le hace una letra a quien le toca, venga de un arma o del suelo. Estallar pega; las demás, no. */
public final class LetterStrike {

    /** La marca de alguien: su siguiente puñetazo cargado a ese entra más. */
    private record Mark(UUID by, long until, float more) {}

    private static final Map<UUID, Mark> MARKS = new HashMap<>();
    /** A quién se le ha cortado el Nen hace nada, y hasta cuándo no se le puede volver a cortar. */
    private static final Map<UUID, Long> CUT = new HashMap<>();

    private LetterStrike() {}

    static void clear() {
        MARKS.clear();
        CUT.clear();
    }

    /** ¿Le haría algo? Si no, ni gasta la carga ni salta la trampa. */
    public static boolean works(ServerPlayer p, Glyph g, LivingEntity t) {
        if (!t.isAlive() || t.isSpectator() || Aim.friend(p, t) || !Tricks.mayTouch(p, t)) return false;
        if (g != Glyph.CUT) return true;
        INenCapability his = NenCapabilityProvider.getOrNull(t);
        return his != null && his.isNenUnlocked() && CUT.getOrDefault(t.getUUID(), 0L) <= t.level().getGameTime() && !(t instanceof ServerPlayer o && EightNodes.isSpared(o));
    }

    /** Un golpe de talismán. */
    public static void blow(ServerPlayer p, Glyph g, int note, LivingEntity t) { land(p, g, note, t, 1, false); }

    /** Ha pisado una trampa. Quien tiene Nen y la ve venir se lleva la mitad. */
    static void sprung(ServerPlayer p, Glyph g, int note, LivingEntity t, boolean sees) {
        land(p, g, note, t, NenConfig.COMMON.letterTrapPower.get().floatValue() * (sees ? 0.5F : 1), true);
    }

    private static void land(ServerPlayer p, Glyph g, int note, LivingEntity t, float power, boolean trap) {
        NenConfig cfg = NenConfig.COMMON;
        ServerLevel level = p.serverLevel();
        INenCapability mine = NenCapabilityProvider.get(p);
        float much = Letters.quality(note) * power;
        Vec3 at = t.getBoundingBox().getCenter();
        show(level, g, p, t, mine.auraColor());
        switch (g) {
            case BURST -> {
                float damage = cfg.letterBurst.get().floatValue() * cfg.hatsuDamageMultiplier.get().floatValue() * HatsuTechnique.auraScale(mine.getMaxAura()) * much;
                float splash = damage * cfg.letterBurstSplash.get().floatValue();
                level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0, 0, 0, 0);
                HatsuLook.sound(level, at, SoundEvents.GENERIC_EXPLODE.value(), 0.6F, 1.5F);
                for (LivingEntity e : Aim.near(level, at, cfg.letterBurstRadius.get(), p)) if (e != t && Aim.hostile(e) && Tricks.mayTouch(p, e)) hurt(p, e, splash);
                hurt(p, t, damage);
            }
            case SLOW -> {
                int ticks = Math.round(cfg.letterSlowTicks.get() * much * (Boss.is(t) ? cfg.hatsuBossControl.get().floatValue() : 1));
                if (trap) NenControl.bind(t, Math.round(cfg.letterBindTicks.get() * much / cfg.letterTrapPower.get().floatValue()));
                if (ticks > 0) t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 2), p);
                HatsuLook.sound(level, at, SoundEvents.PLAYER_HURT_FREEZE, 0.7F, 0.8F);
            }
            case MARK -> {
                int ticks = Math.round(cfg.letterMarkTicks.get() * much);
                t.removeEffect(MobEffects.INVISIBILITY);
                t.removeEffect(ModEffects.TRUE_INVISIBILITY);
                t.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false), p);
                MARKS.values().removeIf(m -> m.until < level.getGameTime());
                MARKS.put(t.getUUID(), new Mark(p.getUUID(), level.getGameTime() + ticks, cfg.letterMarkFist.get().floatValue() * Letters.quality(note)));
                HatsuLook.sound(level, at, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.4F);
            }
            case CUT -> {
                INenCapability his = NenCapabilityProvider.getOrNull(t);
                if (his == null) return;
                float part = Boss.is(t) ? cfg.hatsuBossControl.get().floatValue() : 1;
                his.consumeAura(Math.min(his.getCurrentAura(), cfg.letterCutAura.get().floatValue() * much * part), false);
                NenControl.silence(t, Math.round(cfg.letterCutTicks.get() * much));
                if (t instanceof ServerPlayer o) NenCapabilityProvider.sync(o);
                CUT.values().removeIf(until -> until < level.getGameTime());
                CUT.put(t.getUUID(), level.getGameTime() + cfg.letterCutRest.get());
                HatsuLook.sound(level, at, SoundEvents.SHEEP_SHEAR, 1.0F, 0.7F);
            }
            default -> { }
        }
    }

    /** Un golpe de aura de verdad, aunque acabe de llevarse otro. */
    private static void hurt(ServerPlayer p, LivingEntity t, float damage) {
        if (damage <= 0) return;
        t.invulnerableTime = 0;
        HatsuTechnique.asHatsu(() -> t.hurt(p.damageSources().indirectMagic(p, p), damage));
    }

    /** Lo que suma la marca a este puñetazo, y se gasta. Cero si no la lleva, o si la puso otro. */
    static float spendMark(ServerPlayer p, LivingEntity t) {
        Mark m = MARKS.get(t.getUUID());
        if (m == null || !m.by.equals(p.getUUID())) return 0;
        MARKS.remove(t.getUUID());
        if (m.until < t.level().getGameTime()) return 0;
        Vec3 at = t.getBoundingBox().getCenter();
        p.serverLevel().sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 14, 0.3, 0.3, 0.3, 0.3);
        HatsuLook.sound(p.serverLevel(), at, SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.9F);
        t.removeEffect(MobEffects.GLOWING);
        return m.more;
    }

    /** ¿Lleva la marca de alguien? */
    public static boolean isMarked(ServerPlayer p, LivingEntity t) { return MARKS.get(t.getUUID()) instanceof Mark m && m.by.equals(p.getUUID()) && m.until >= t.level().getGameTime(); }

    // ── Dibujarla ─────────────────────────────────────────────────────────────

    /** La letra, un momento, entre quien la puso y a quien le ha tocado. */
    private static void show(ServerLevel level, Glyph g, ServerPlayer p, LivingEntity t, int color) {
        Vec3 way = p.getEyePosition().subtract(t.getBoundingBox().getCenter()).multiply(1, 0, 1);
        way = way.lengthSqr() < 1.0E-4 ? new Vec3(0, 0, 1) : way.normalize();
        Vec3 at = t.getBoundingBox().getCenter().add(way.scale(t.getBbWidth() / 2 + 0.35));
        draw(level, g, at, new Vec3(way.z, 0, -way.x), new Vec3(0, 1, 0), Math.clamp(t.getBbHeight() * 0.7, 0.9, 2.4), color, 0.7F, 3, 0);
    }

    /** Con polvo de ese color, por sus trazos. {@code right} y {@code up} dicen cómo está puesta. De cada {@code every} puntos, uno, empezando por {@code from}. */
    static void draw(ServerLevel level, Glyph g, Vec3 center, Vec3 right, Vec3 up, double size, int color, float dust, int every, int from) {
        int n = from;
        for (int s = 0; s < g.strokes(); s++) {
            for (double[] point : g.stroke(s)) {
                if (n++ % every != 0) continue;
                Vec3 at = center.add(right.scale((point[0] - 0.5) * size)).add(up.scale((0.5 - point[1]) * size));
                level.sendParticles(Dust.of(color, dust), at.x, at.y, at.z, 1, 0, 0, 0, 0);
            }
        }
    }
}
