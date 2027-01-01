package com.myhunterxh.weapon;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hatsu.CastFocus;
import com.myhunterxh.hatsu.trick.Tricks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** El abanico de guerra: abierto frena la caída y, recién abierto, devuelve lo que te tiran; al cerrarlo suelta una ráfaga que aparta a los de delante. */
final class Fan {

    /** Con cuánto tiempo abierto la ráfaga sale entera, y el coseno de lo que abarca a cada lado. */
    private static final int FULL = 15;
    private static final double SIDE = 0.55;

    private Fan() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    /** Un tick abierto. {@code held}: los que lleva. */
    static void hold(Player p, int held) {
        Vec3 v = p.getDeltaMovement();
        double slow = -cfg().armFanFall.get();
        if (!p.onGround() && !p.isInWater() && !p.getAbilities().flying && !p.isFallFlying()) {
            if (v.y < slow) p.setDeltaMovement(v.x, slow, v.z);
            p.resetFallDistance(); // la velocidad solo la sabe la pantalla de quien cae; el servidor cuenta los bloques
        }
        if (!(p instanceof ServerPlayer sp) || held > cfg().armFanTurns.get()) return;
        for (Projectile shot : sp.serverLevel().getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(2.5))) {
            if (!ahead(p, shot, 3.5) || !turnBack(sp, shot)) continue;
            sp.getMainHandItem().hurtAndBreak(1, sp, EquipmentSlot.MAINHAND);
            ArmEvents.used(sp, Arm.ABANICO);
        }
    }

    /** Lo cierra de golpe. Cuanto más tiempo abierto, más empuja. */
    static void gust(ServerPlayer p, ItemStack fan, int held) {
        float power = Math.min(1, (held + 3F) / FULL);
        double range = cfg().armFanRange.get();
        p.getCooldowns().addCooldown(fan.getItem(), cfg().armFanWait.get());
        fan.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
        CastAnim.release(p, CastFocus.DRAW);
        boolean any = false;
        for (LivingEntity e : Aim.near(p, range)) {
            if (!ahead(p, e, range) || !p.hasLineOfSight(e) || !Tricks.mayTouch(p, e)) continue;
            any = true;
            ArmEvents.graze(p, e, cfg().armFanDamage.get() * power);
            if (Boss.is(e)) continue;
            Vec3 out = e.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(cfg().armFanPush.get() * (0.4 + 0.6 * power));
            e.setDeltaMovement(out.x, 0.2 + 0.25 * power, out.z);
            e.hurtMarked = true;
        }
        for (Projectile shot : p.serverLevel().getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(range))) any |= ahead(p, shot, range) && turnBack(p, shot);
        if (any) ArmEvents.used(p, Arm.ABANICO);
        Vec3 look = p.getLookAngle(), eye = p.getEyePosition().add(0, -0.3, 0);
        for (int i = 1; i <= 5; i++) {
            Vec3 at = eye.add(look.scale(i * range / 5));
            p.serverLevel().sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 3 + i * 2, i * 0.22, 0.15, i * 0.22, 0.03);
        }
        p.serverLevel().sendParticles(ParticleTypes.SWEEP_ATTACK, eye.x + look.x, eye.y, eye.z + look.z, 1, 0, 0, 0, 0);
        p.level().playSound(null, p.blockPosition(), ModSounds.vanilla("entity.breeze.shoot"), SoundSource.PLAYERS, 0.7F, 1.3F - 0.3F * power);
    }

    private static boolean ahead(Player p, Entity e, double range) {
        Vec3 to = e.getBoundingBox().getCenter().subtract(p.getEyePosition());
        return to.length() <= range + 1 && (to.length() < 1 || to.normalize().dot(p.getLookAngle()) > SIDE);
    }

    /** De vuelta a quien lo tiró. Lo que lleve algo más que daño, o no tenga dueño, se cae. */
    private static boolean turnBack(ServerPlayer p, Projectile shot) {
        Entity from = shot.getOwner();
        Vec3 v = shot.getDeltaMovement();
        if (!shot.isAlive() || from == p || from != null && Aim.friend(p, from) || v.lengthSqr() < 0.04) return false; // una flecha clavada en el suelo
        if (shot instanceof NenProjectile nen) {
            if (!nen.bounce(p)) return false;
        } else {
            Vec3 to = from == null ? p.getLookAngle() : from.getBoundingBox().getCenter().subtract(shot.position()).normalize();
            shot.setOwner(p);
            shot.setDeltaMovement(to.scale(Math.max(0.8, v.length())));
            shot.hasImpulse = shot.hurtMarked = true;
        }
        p.serverLevel().sendParticles(ParticleTypes.CRIT, shot.getX(), shot.getY(), shot.getZ(), 6, 0.1, 0.1, 0.1, 0.2);
        p.level().playSound(null, p.blockPosition(), ModSounds.vanilla("item.shield.block"), SoundSource.PLAYERS, 0.7F, 1.6F);
        return true;
    }
}
