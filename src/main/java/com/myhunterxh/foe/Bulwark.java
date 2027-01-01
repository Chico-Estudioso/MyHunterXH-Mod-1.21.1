package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.technique.KoHandler;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Krust Goldon, el del escudo. Conjura una plancha de aura delante que para todo lo que le llegue de frente, sea una espada o un Hatsu, hasta que aguanta lo suyo. Gira
 * despacio, así que se le puede rodear; se rompe a golpes o de uno solo con un Ko, y entonces se queda parado y al descubierto. Se ve dónde está y cómo de
 * rota va: se va quedando sin puntos y pasando de verde a rojo.
 */
public final class Bulwark extends Knack {

    private static final int DRAWS = 4, COLUMNS = 5, ROWS = 3, BROKEN = 0xFF5A3C;
    private static final double AHEAD = 1.0;

    /** Lo que le queda y lo que tenía al alzarlo; 0 si no lo lleva. */
    private float left, whole;
    private int ticks, reels;
    /** Hacia dónde mira el escudo, en grados. */
    private float facing;
    /** El golpe que viene es un Ko. */
    private boolean ko;

    Bulwark(WorldNpcEntity foe) { super(foe); }

    public boolean isUp() { return left > 0; }
    /** Parte que le queda al escudo. */
    public float left() { return whole > 0 ? left / whole : 0; }

    @Override
    public boolean holds() { return reels > 0; }

    @Override
    public boolean cast(int ticks) {
        if (!isUp()) raise(ticks); // con él puesto no se hace otro entero: si no, no se le acabaría nunca
        return true;
    }

    public void raise(int ticks) {
        whole = left = foe.getMaxHealth() * NenConfig.COMMON.knackGuardShare.get().floatValue();
        this.ticks = ticks;
        facing = wanted();
        foe.triggerAnim("cast");
        level().playSound(null, foe.blockPosition(), ModSounds.cast(NenType.CONJURER), SoundSource.HOSTILE, 1.0F, 0.9F);
        if (foe.getTarget() instanceof ServerPlayer p) Tutorial.once(p, "foe_guard", "tutorial.myhunterxh.foe_guard");
        draw();
    }

    /** Hacia quien pelea con él. */
    private float wanted() {
        LivingEntity at = foe.getTarget();
        return at == null ? foe.getYRot() : (float) (Mth.atan2(at.getZ() - foe.getZ(), at.getX() - foe.getX()) * Mth.RAD_TO_DEG) - 90;
    }

    @Override
    public void tick() {
        if (reels > 0) reels--;
        if (!isUp()) return;
        if (!foe.isAlive() || --ticks <= 0 || NenControl.isSilenced(foe) || !Minds.isAwake(foe)) {
            left = 0;
            return;
        }
        facing = Mth.approachDegrees(facing, wanted(), NenConfig.COMMON.knackGuardTurn.get().floatValue());
        if (ticks % DRAWS == 0) draw();
    }

    private void draw() {
        int color = Dust.mix(BROKEN, Minds.color(foe), left());
        double wide = NenConfig.COMMON.knackGuardArc.get();
        for (int i = 0; i < COLUMNS; i++) {
            Vec3 out = Vec3.directionFromRotation(0, (float) (facing + wide * (i / (COLUMNS - 1.0) - 0.5))).scale(AHEAD);
            for (int j = 0; j < ROWS; j++) {
                if (foe.getRandom().nextFloat() > 0.25F + 0.75F * left()) continue;
                level().sendParticles(Dust.of(color, 1.3F), foe.getX() + out.x, foe.getY() + foe.getBbHeight() * (0.2 + 0.35 * j), foe.getZ() + out.z, 1, 0, 0, 0, 0);
            }
        }
    }

    // ── Lo que le llega ───────────────────────────────────────────────────────

    /** Antes de contar nada: el Ko se gasta al dar, y al final ya no se sabría que lo era. */
    public void braces(DamageSource source) { ko = source.getEntity() instanceof LivingEntity who && KoHandler.isBlow(who, source); }

    private boolean covers(DamageSource source) {
        Vec3 from = source.getSourcePosition();
        if (from == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        Vec3 way = from.subtract(foe.position()).multiply(1, 0, 1);
        return way.lengthSqr() < 0.01 || way.normalize().dot(Vec3.directionFromRotation(0, facing)) >= Math.cos(Math.toRadians(NenConfig.COMMON.knackGuardArc.get() / 2));
    }

    /** Lo que iba a entrarle, ya con todas las cuentas hechas. De lo que no aguanta el escudo, pasa lo que sobra. */
    public void takes(LivingIncomingDamageEvent event) {
        if (!isUp() || event.getAmount() <= 0 || !covers(event.getSource())) return;
        // Como con su vida: dos golpes en el mismo medio segundo cuentan por uno.
        if (foe.invulnerableTime > 10 && !event.getSource().is(DamageTypeTags.BYPASSES_COOLDOWN)) {
            event.setCanceled(true);
            return;
        }
        float over = event.getAmount() - left;
        left -= event.getAmount();
        if (ko || left <= 0) shatter(event.getSource());
        else clang(event.getSource());
        if (over > 0) event.setAmount(over);
        else {
            event.setCanceled(true);
            foe.invulnerableTime = 20;
        }
    }

    private void clang(DamageSource source) {
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("item.shield.block"), SoundSource.HOSTILE, 1.0F, 0.8F + 0.5F * left());
        draw();
        if (source.getEntity() instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_guard", Math.max(1, Math.round(100 * left()))), true);
    }

    private void shatter(DamageSource source) {
        left = 0;
        ticks = 0;
        NenConfig c = NenConfig.COMMON;
        reels = c.knackGuardReel.get();
        foe.getNavigation().stop();
        foe.triggerAnim("stagger");
        foe.addEffect(new MobEffectInstance(ModEffects.EXPOSED, c.knackGuardOpen.get(), 1));
        Vec3 at = foe.position().add(Vec3.directionFromRotation(0, facing).scale(AHEAD)).add(0, foe.getBbHeight() * 0.55, 0);
        level().sendParticles(Dust.of(BROKEN, 1.4F), at.x, at.y, at.z, 24, 0.5, 0.6, 0.5, 0);
        level().sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 20, 0.4, 0.5, 0.4, 0.3);
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("item.shield.break"), SoundSource.HOSTILE, 1.2F, 0.8F);
        if (source.getEntity() instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_guard_broken", foe.getDisplayName()), true);
    }
}
