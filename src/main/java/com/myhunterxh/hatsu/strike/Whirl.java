package com.myhunterxh.hatsu.strike;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.party.Parties;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

/**
 * Remolino: gira dos segundos, aparta lo que le tiran hacia donde caiga y empuja fuera a quien tenga cerca. Al acabar se queda mareado, y ese es el
 * momento de ir a por él. A un jefe no lo mueve.
 */
public final class Whirl implements MauEffects.Active {

    private static final int TURN = 10, COLOR = NenType.TRANSMUTER.getColor();

    private final ServerPlayer p;
    private final ServerLevel level;
    private final float damage;
    private final double reach;
    private int age;

    public Whirl(ServerPlayer p, float damage) {
        this.p = p;
        this.level = p.serverLevel();
        this.damage = damage;
        this.reach = NenConfig.COMMON.strikeWhirlReach.get() * HatsuMastery.reach(p);
    }

    @Override
    public boolean tick() {
        if (!p.isAlive() || p.hasDisconnected() || p.level() != level) return false;
        if (age >= NenConfig.COMMON.strikeWhirlTicks.get()) {
            int dizzy = NenConfig.COMMON.strikeWhirlDizzy.get();
            p.addEffect(new MobEffectInstance(MobEffects.CONFUSION, dizzy + 20, 0, false, false)); // por debajo de un segundo no se ve
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, dizzy, 1, false, false));
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, dizzy, 0, false, false));
            return false;
        }
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 5, 2, false, false));
        for (Projectile shot : level.getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(reach), x -> x.isAlive() && !Aim.friend(p, x.getOwner() == null ? x : x.getOwner()))) turnAway(shot);
        boolean strikes = age % TURN == 0;
        for (LivingEntity t : Aim.near(level, p.position().add(0, 1, 0), reach, p)) {
            if (!p.hasLineOfSight(t) || t instanceof ServerPlayer other && !Parties.canFight(p, other)) continue;
            if (strikes) {
                t.invulnerableTime = 0;
                HatsuTechnique.asHatsu("aura_whirl", () -> t.hurt(p.damageSources().playerAttack(p), damage));
            }
            if (!Boss.is(t)) push(t);
        }
        HatsuLook.sparks("aura_whirl", this::draw);
        age++;
        return true;
    }

    /** Fuera, y con lo justo para que no se acerque: no lo lanza lejos. */
    private void push(LivingEntity t) {
        Vec3 out = t.position().subtract(p.position()).multiply(1, 0, 1);
        out = out.lengthSqr() < 1.0E-4 ? p.getLookAngle().multiply(1, 0, 1) : out.normalize();
        t.setDeltaMovement(out.x * 0.35, Math.min(0.1, t.getDeltaMovement().y), out.z * 0.35);
        t.hurtMarked = true;
    }

    /** No lo devuelve: lo desvía hacia fuera, girando con él, y desde entonces es suyo. */
    private void turnAway(Projectile shot) {
        Vec3 v = shot.getDeltaMovement();
        if (v.lengthSqr() < 0.04) return; // una flecha clavada en el suelo
        Vec3 out = shot.position().subtract(p.getBoundingBox().getCenter()).normalize(), side = out.cross(new Vec3(0, 1, 0));
        Vec3 away = out.add(side.scale(0.6)).normalize().scale(v.length());
        if (shot instanceof NenProjectile nen) {
            if (!nen.deflect(p, away)) return;
        } else {
            shot.setOwner(p);
            shot.setDeltaMovement(away);
            shot.hasImpulse = shot.hurtMarked = true;
        }
        HatsuLook.blow(p, "aura_whirl").at(shot.position()).again().send(); // dónde lo ha apartado, para que se vea
        HatsuLook.sparks("aura_whirl", () -> level.sendParticles(ParticleTypes.CRIT, shot.getX(), shot.getY(), shot.getZ(), 6, 0.1, 0.1, 0.1, 0.2));
        HatsuLook.sound(level, shot.position(), SoundEvents.SHIELD_BLOCK, 0.7F, 1.5F);
    }

    /** Tres brazos de viento que suben girando. */
    private void draw() {
        for (int arm = 0; arm < 3; arm++) for (int i = 0; i < 4; i++) {
            double a = age * 0.55 + arm * Math.PI * 2 / 3 + i * 0.22, r = 1.1 + i * (reach - 1.1) / 4, y = 0.3 + (age * 0.13 + i * 0.35 + arm * 0.5) % 1.7;
            level.sendParticles(i == 3 ? ParticleTypes.CLOUD : Dust.of(COLOR, 1.1F), p.getX() + Math.cos(a) * r, p.getY() + y, p.getZ() + Math.sin(a) * r, 1, 0.03, 0.03, 0.03, 0);
        }
        if (age % TURN == 0) HatsuLook.sound(level, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.9F, 0.7F + age * 0.012F);
    }
}
