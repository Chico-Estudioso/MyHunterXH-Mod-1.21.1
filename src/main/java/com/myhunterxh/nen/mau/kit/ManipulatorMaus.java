package com.myhunterxh.nen.mau.kit;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.foe.Minds;
import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.mau.MauHits;
import com.myhunterxh.nen.mau.MauMarks;
import com.myhunterxh.nen.mau.MauMarks.Mark;
import com.myhunterxh.nen.mau.MauSparks;
import com.myhunterxh.nen.mau.MauTechnique.Result;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.phys.Vec3;

/** Las del Manipulador: hilo morado trenzado, siempre tenso. */
public final class ManipulatorMaus {

    /** Lo que sube la marioneta, a qué altura se queda y en cuánto tiempo. */
    private static final double HIGH = 2.2, LIFT = 0.25, FALL = 0.08;

    private ManipulatorMaus() {}

    // ── Marioneta ─────────────────────────────────────────────────────────────

    public static Result marionette(ServerPlayer p, INenCapability cap) {
        NenConfig c = NenConfig.COMMON;
        LivingEntity who = MauHits.target(p, c.mauPuppetRange.get());
        if (who == null) return ConjurerMaus.nobody(p);
        if (Minds.slips(who)) return Result.DONE;
        ServerLevel level = p.serverLevel();
        Vec3 way = p.getLookAngle();
        double floor = who.getY();
        // A un jefe, y a quien no hay quien lo mueva, solo lo frena: el latigazo le llega igual.
        boolean heavy = Ailment.isBoss(who) || who.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1 || who instanceof AbstractNenNpc foe && foe.mind().isPlanted();
        int ticks = c.mauPuppetTicks.get();
        if (heavy) who.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.max(1, Ailment.lasting(who, ticks)), 2));
        else {
            who.stopRiding();
            NenControl.bind(who, ticks);
        }
        MauSparks.sound(level, who.position(), "item.crossbow.loading_start", 1.0F, 0.8F);
        MauEffects.add(new MauEffects.Active() {
            private int age;

            @Override
            public boolean tick() {
                if (!who.isAlive() || who.isRemoved() || who.level() != level || !p.isAlive() || p.hasDisconnected() || p.level() != level) return false;
                if (++age >= ticks) {
                    HatsuTechnique.asHatsu("marionette", this::whips);
                    return false;
                }
                if (!heavy) {
                    double up = who.getY() < floor + HIGH ? LIFT : FALL; // arriba, lo justo para que no baje
                    who.setDeltaMovement(who.getDeltaMovement().x * 0.5, up, who.getDeltaMovement().z * 0.5);
                    who.resetFallDistance();
                    who.hurtMarked = true;
                }
                if (age % 2 == 0) strings(age * 0.02);
                return true;
            }

            private void whips() {
                strings(0.8);
                MauHits.hit(p, "marionette", who, c.mauPuppetHit.get());
                if (!heavy) MauHits.throwTo(who, way.multiply(1, 0, 1).normalize(), c.mauPuppetThrow.get(), 0.25 + Math.max(0, way.y) * 0.8);
                MauSparks.burst(level, MauSparks.spark(MauSparks.THREAD, 0.7F), who.getBoundingBox().getCenter(), 12, 0.25, 0.2);
                MauSparks.sound(level, who.position(), "entity.fishing_bobber.throw", 1.2F, 0.6F);
            }

            /** Dos palos en cruz encima, y cuatro hilos hasta él. */
            private void strings(double tilt) {
                Vec3 cross = who.position().add(0, who.getBbHeight() + 1.5, 0), a = MauSparks.side(way).scale(0.7).add(0, tilt * 0.4, 0), b = way.multiply(1, 0, 1).normalize().scale(0.7).add(0, -tilt * 0.4, 0);
                MauSparks.line(level, MauSparks.dust(MauSparks.THREAD, 1.1F), cross.subtract(a), cross.add(a), 0.2);
                MauSparks.line(level, MauSparks.dust(MauSparks.THREAD, 1.1F), cross.subtract(b), cross.add(b), 0.2);
                Vec3 body = who.position().add(0, who.getBbHeight() * 0.7, 0);
                for (Vec3 end : new Vec3[] {a, a.scale(-1), b, b.scale(-1)}) MauSparks.line(level, MauSparks.dust(MauSparks.THREAD, 0.45F), cross.add(end), body.add(end.scale(0.4)), 0.3);
            }
        });
        return Result.DONE;
    }

    // ── Aguja ─────────────────────────────────────────────────────────────────

    public static Result needle(ServerPlayer p, INenCapability cap) {
        NenConfig c = NenConfig.COMMON;
        LivingEntity who = MauHits.target(p, c.mauNeedleRange.get());
        if (who == null) return ConjurerMaus.nobody(p);
        if (Minds.slips(who)) return Result.DONE;
        ServerLevel level = p.serverLevel();
        MauMarks.put(who, Mark.NEEDLE, (int) Math.round(c.mauNeedleTicks.get() * MauHits.share(who)), p);
        MauSparks.line(level, MauSparks.dust(MauSparks.THREAD, 0.4F), EmitterMaus.hand(p), who.getBoundingBox().getCenter(), 0.5);
        MauSparks.sound(level, who.position(), "entity.arrow.hit", 0.8F, 1.8F);
        MauEffects.add(() -> {
            if (!who.isAlive() || who.isRemoved() || who.level() != level || !MauMarks.has(who, Mark.NEEDLE)) return false;
            if (who.tickCount % 4 == 0) points(who, Math.sin(who.tickCount * 0.9) * 0.25);
            return true;
        });
        return Result.DONE;
    }

    /** La aguja de una brújula clavada en la muñeca, apuntando a {@code turn} de donde mira. */
    private static void points(LivingEntity who, double turn) {
        Vec3 look = who.getLookAngle().multiply(1, 0, 1).normalize(), side = MauSparks.side(look);
        Vec3 wrist = who.position().add(0, who.getBbHeight() * 0.5, 0).add(side.scale(who.getBbWidth() * 0.7)).add(look.scale(0.3));
        Vec3 way = look.scale(Math.cos(turn)).add(side.scale(Math.sin(turn))).scale(0.45);
        MauSparks.line((ServerLevel) who.level(), MauSparks.dust(MauSparks.THREAD, 0.8F), wrist, wrist.add(way), 0.12);
        MauSparks.line((ServerLevel) who.level(), MauSparks.dust(MauSparks.WHITE, 0.6F), wrist, wrist.subtract(way), 0.12);
    }

    /** Iba a pegar y la aguja le lleva el brazo: a quien tenga al lado o, si no hay nadie, al aire. */
    public static void strays(LivingEntity by, LivingEntity meant, float amount) {
        ServerPlayer p = MauMarks.by(by, Mark.NEEDLE);
        MauMarks.take(by, Mark.NEEDLE);
        ServerLevel level = (ServerLevel) by.level();
        LivingEntity other = null;
        double reach = NenConfig.COMMON.mauNeedleReach.get();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, by.getBoundingBox().inflate(reach), e -> e != by && e != meant)) {
            if (p != null && MauHits.may(p, e) && !MauMarks.has(e, Mark.BELL) && by.hasLineOfSight(e) && (other == null || by.distanceToSqr(e) < by.distanceToSqr(other))) other = e;
        }
        points(by, Math.PI / 2);
        MauSparks.sound(level, by.position(), "entity.player.attack.nodamage", 1.0F, 0.8F);
        if (other == null) return;
        MauSparks.line(level, MauSparks.dust(MauSparks.THREAD, 0.7F), by.getBoundingBox().getCenter(), other.getBoundingBox().getCenter(), 0.2);
        other.hurt(by instanceof ServerPlayer hand ? by.damageSources().playerAttack(hand) : by.damageSources().mobAttack(by), amount);
    }

    // ── Hilos ─────────────────────────────────────────────────────────────────

    public static Result threads(ServerPlayer p, INenCapability cap) {
        MauMarks.put(p, Mark.THREADS, NenConfig.COMMON.mauThreadTicks.get(), p);
        MauSparks.sound(p.serverLevel(), p.position(), "item.crossbow.loading_middle", 1.0F, 1.5F);
        MauEffects.add(() -> {
            if (!p.isAlive() || !MauMarks.has(p, Mark.THREADS)) return false;
            Vec3 me = p.getBoundingBox().getCenter();
            for (Projectile shot : p.level().getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(NenConfig.COMMON.mauThreadReach.get()), Entity::isAlive)) {
                if (me.subtract(shot.position()).dot(shot.getDeltaMovement()) > 0) returns(p, shot);
            }
            if (p.tickCount % 3 == 0) cradle(p);
            return true;
        });
        return Result.DONE;
    }

    /** Una cuna de gato entre las dos manos. */
    private static void cradle(ServerPlayer p) {
        Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize(), side = MauSparks.side(look), at = p.position().add(0, p.getBbHeight() * 0.65, 0).add(look.scale(0.8));
        for (int i = 0; i < 4; i++) {
            double y = (i - 1.5) * 0.28;
            MauSparks.line(p.serverLevel(), MauSparks.dust(MauSparks.THREAD, 0.5F), at.add(side.scale(-0.7)).add(0, y, 0), at.add(side.scale(0.7)).add(0, -y, 0), 0.2);
        }
    }

    /** Lo para y se lo devuelve a quien lo tiró. True si era de los que se devuelven. */
    public static boolean returns(ServerPlayer p, Projectile shot) {
        Entity from = shot.getOwner();
        Vec3 going = shot.getDeltaMovement();
        // Ni lo de los suyos, ni una flecha clavada, ni lo que se llevaría a quien lo coge.
        if (!shot.isAlive() || from == p || from != null && Aim.friend(p, from) || going.lengthSqr() < 0.04 || shot instanceof ThrownEnderpearl || shot instanceof FishingHook) return false;
        if (shot instanceof NenProjectile nen) {
            if (!nen.bounce(p)) return false;
        } else {
            Vec3 to = from == null ? going.scale(-1).normalize() : from.getBoundingBox().getCenter().subtract(shot.position()).normalize();
            AbstractArrow.Pickup pickup = shot instanceof AbstractArrow arrow ? arrow.pickup : null;
            shot.setOwner(p);
            if (shot instanceof AbstractArrow arrow) arrow.pickup = pickup; // sigue siendo de quien era
            shot.setDeltaMovement(to.scale(Math.max(0.8, going.length())));
            shot.hasImpulse = shot.hurtMarked = true;
        }
        MauSparks.line(p.serverLevel(), MauSparks.dust(MauSparks.THREAD, 0.6F), EmitterMaus.hand(p), shot.position(), 0.2);
        MauSparks.sound(p.serverLevel(), shot.position(), "item.crossbow.shoot", 0.9F, 1.5F);
        return true;
    }

    // ── Mano larga ────────────────────────────────────────────────────────────

    public static Result longHand(ServerPlayer p, INenCapability cap) { return LongHand.reach(p); }
}
