package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.technique.KoHandler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * El duelista. Espera tu fallo: se pone en guardia un momento y, si le pegas con el puño o con un arma, lo para y te la devuelve. Lo devuelto también avisa: un paso atrás y
 * falla. Si no caes, al bajar la guardia se queda al descubierto. Ni un Hatsu ni un Ko se paran.
 */
public final class Riposte extends Poacher {

    private static final double REACH = 3.2;
    private static final int DRAWS = 4, POINTS = 7;

    /** Ticks que le quedan de guardia, y para devolver el golpe. */
    private int up, answers;
    /** Una vez se pone en guardia, y la siguiente usa su técnica. */
    private boolean turn;
    /** El golpe que viene es un Ko. */
    private boolean ko;

    Riposte(WorldNpcEntity foe) { super(foe); }

    public boolean isUp() { return up > 0; }
    public boolean isAnswering() { return answers > 0; }

    @Override
    public boolean holds() { return up > 0 || answers > 0; }

    @Override
    public boolean cast(int ticks) {
        turn = !turn;
        if (turn) raise();
        return turn;
    }

    public void raise() {
        up = NenConfig.COMMON.poachGuardTicks.get();
        answers = 0;
        foe.getNavigation().stop();
        foe.triggerAnim("wind_gather");
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("item.armor.equip_chain"), SoundSource.HOSTILE, 1.4F, 0.8F);
        if (prey() != null) tell(prey(), "foe_waits");
    }

    @Override
    void act() {
        ServerPlayer p = prey();
        if (p != null && holds()) foe.getLookControl().setLookAt(p, 30, 30);
        if (answers > 0) {
            if (!isFree()) answers = 0;
            else if (--answers == 0) strikes(p);
            return;
        }
        if (up == 0) return;
        if (!isFree() || p == null) {
            up = 0;
            foe.triggerAnim("neutral");
            return;
        }
        if (up % DRAWS == 0) draw();
        if (--up == 0) opens();
    }

    private void draw() {
        for (int i = 0; i < POINTS; i++) {
            Vec3 out = Vec3.directionFromRotation(0, foe.getYHeadRot() + 90F * (i / (POINTS - 1F) - 0.5F)).scale(0.9);
            level().sendParticles(Dust.of(Minds.color(foe), 1.0F), foe.getX() + out.x, foe.getY(0.35 + 0.05 * i), foe.getZ() + out.z, 1, 0, 0, 0, 0);
        }
    }

    /** Baja la guardia sin haber parado nada, o se la han roto. */
    private void opens() {
        up = answers = 0;
        foe.triggerAnim("stagger");
        foe.addEffect(new MobEffectInstance(ModEffects.EXPOSED, NenConfig.COMMON.poachGuardOpen.get(), 1));
        if (prey() != null) prey().displayClientMessage(Component.translatable("combat.myhunterxh.foe_open", foe.getDisplayName()), true);
    }

    private void strikes(ServerPlayer p) {
        foe.swing(InteractionHand.MAIN_HAND);
        foe.triggerAnim("attack");
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("entity.player.attack.sweep"), SoundSource.HOSTILE, 1.0F, 0.8F);
        level().sendParticles(ParticleTypes.SWEEP_ATTACK, foe.getX() + foe.getLookAngle().x, foe.getY(0.6), foe.getZ() + foe.getLookAngle().z, 1, 0, 0, 0, 0);
        if (p != null && foe.distanceTo(p) <= REACH && foe.hasLineOfSight(p)) p.hurt(foe.damageSources().mobAttack(foe), blow() * NenConfig.COMMON.poachAnswerHit.get().floatValue());
    }

    // ── Lo que le llega ───────────────────────────────────────────────────────

    /** Antes de contar nada: el Ko se gasta al dar, y al final ya no se sabría que lo era. */
    public void braces(DamageSource source) { ko = source.getEntity() instanceof ServerPlayer p && KoHandler.isBlow(p, source); }

    /** Lo que iba a entrarle, ya con todas las cuentas hechas. */
    public void takes(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        if (up <= 0 || event.getAmount() <= 0 || HatsuTechnique.isCasting() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || !(source.getEntity() instanceof ServerPlayer p) || source.getDirectEntity() != p) return;
        if (ko) {
            opens();
            return;
        }
        event.setCanceled(true);
        up = 0;
        answers = NenConfig.COMMON.poachAnswerTicks.get();
        foe.triggerAnim("wind_jab");
        level().playSound(null, foe.blockPosition(), ModSounds.vanilla("item.shield.block"), SoundSource.HOSTILE, 1.0F, 1.3F);
        level().sendParticles(ParticleTypes.CRIT, foe.getX() + foe.getLookAngle().x * 0.8, foe.getY(0.65), foe.getZ() + foe.getLookAngle().z * 0.8, 10, 0.2, 0.2, 0.2, 0.2);
        p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_parried", foe.getDisplayName()), true);
    }
}
