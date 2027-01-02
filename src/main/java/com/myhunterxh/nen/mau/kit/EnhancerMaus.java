package com.myhunterxh.nen.mau.kit;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.mau.MauHits;
import com.myhunterxh.nen.mau.MauMarks;
import com.myhunterxh.nen.mau.MauMarks.Mark;
import com.myhunterxh.nen.mau.MauSparks;
import com.myhunterxh.nen.mau.MauTechnique.Result;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Las del Potenciador: placas de aura maciza, doradas. */
public final class EnhancerMaus {

    /** Lo más que se cuida una caída: si en diez segundos no ha tocado suelo, ya no es la del salto. */
    private static final int FLIGHT = 200;
    /** Ticks en el aire antes de mirar si ha caído: al saltar aún se está tocando el suelo. */
    private static final int RISE = 5;
    /** Lo que frena el aire cada tick, el suelo de donde se sale, y la gravedad. */
    private static final double AIR = 0.91, FLOOR = 0.546, FALL = 0.08, DRAG = 0.98;

    private EnhancerMaus() {}

    // ── Puño certero ──────────────────────────────────────────────────────────

    public static Result sureFist(ServerPlayer p, INenCapability cap) {
        MauMarks.put(p, Mark.FIST, NenConfig.COMMON.mauFistTicks.get(), p);
        MauSparks.sound(p.serverLevel(), p.position(), "item.armor.equip_gold", 1.0F, 0.8F);
        MauEffects.add(() -> {
            if (!p.isAlive() || !MauMarks.has(p, Mark.FIST)) return false;
            if (p.tickCount % 3 == 0) knuckles(p.serverLevel(), fist(p), MauSparks.side(p.getLookAngle()), 0.5F);
            return true;
        });
        return Result.DONE;
    }

    private static Vec3 fist(ServerPlayer p) {
        Vec3 look = p.getLookAngle().multiply(1, 0, 1);
        return p.position().add(0, p.getBbHeight() * 0.55, 0).add(look.scale(0.45)).add(MauSparks.side(look).scale(0.35));
    }

    /** Cuatro placas en fila. */
    private static void knuckles(ServerLevel level, Vec3 at, Vec3 side, float size) {
        for (int i = 0; i < 4; i++) MauSparks.dot(level, MauSparks.dust(MauSparks.GOLD, size), at.add(side.scale((i - 1.5) * 0.13)));
    }

    /** Ha dado un puñetazo con ella puesta: empuja más, y deja en el aire la marca de los nudillos. */
    public static void punches(ServerPlayer p, LivingEntity target) {
        Vec3 way = target.position().subtract(p.position()).multiply(1, 0, 1), at = target.position().add(0, target.getBbHeight() * 0.6, 0);
        if (way.lengthSqr() > 1.0E-4) MauHits.throwTo(target, way.normalize(), NenConfig.COMMON.mauFistPush.get(), 0.32);
        p.crit(target);
        knuckles(p.serverLevel(), at.subtract(way.normalize().scale(target.getBbWidth() / 2 + 0.1)), MauSparks.side(way), 1.2F);
    }

    // ── Los dos saltos ────────────────────────────────────────────────────────

    public static Result seismicLeap(ServerPlayer p, INenCapability cap) {
        NenConfig c = NenConfig.COMMON;
        leap(p, new Vec3(p.getDeltaMovement().x, c.mauLeapUp.get(), p.getDeltaMovement().z), () -> {
            ServerLevel level = p.serverLevel();
            double reach = c.mauLeapReach.get();
            Vec3 at = p.position();
            HatsuTechnique.asHatsu("seismic_leap", () -> MauHits.near(p, at.add(0, 0.5, 0), reach).forEach(e -> {
                MauHits.cut(p, e);
                MauHits.push(e, at, c.mauLeapPush.get(), 0.35);
            }));
            for (double r = 1; r <= reach; r += 1) {
                for (int i = 0; i < (int) (r * 4); i++) {
                    double a = 2 * Math.PI * i / (int) (r * 4) + r;
                    Vec3 dot = at.add(Math.cos(a) * r, 0.15, Math.sin(a) * r);
                    level.sendParticles(MauSparks.dust(MauSparks.GOLD, 1.3F), dot.x, dot.y, dot.z, 2, 0.1, 0.15 + 0.06 * (reach - r), 0.1, 0);
                }
            }
            MauSparks.sound(level, at, "item.mace.smash_ground", 1.0F, 0.9F);
        });
        return Result.DONE;
    }

    public static Result greatLeap(ServerPlayer p, INenCapability cap) {
        NenConfig c = NenConfig.COMMON;
        Vec3 look = p.getLookAngle(), flat = look.multiply(1, 0, 1);
        // Mirando hacia arriba, lo que no va hacia delante va hacia arriba.
        double up = c.mauGreatUp.get() + Math.max(0, look.y) * 1.05, speed = c.mauGreatRange.get() / stretch(up, p.onGround()) * flat.length();
        leap(p, (flat.lengthSqr() < 1.0E-4 ? Vec3.ZERO : flat.normalize()).scale(speed).add(0, up, 0), () -> MauSparks.ring(p.serverLevel(), MauSparks.dust(MauSparks.GOLD, 1.0F), p.position().add(0, 0.1, 0), 0.7, 12));
        for (int i = 0; i < 4; i++) MauSparks.ring(p.serverLevel(), MauSparks.dust(MauSparks.GOLD, 1.2F), p.position().add(0, 0.1 + 0.22 * i, 0), 0.55, 14);
        return Result.DONE;
    }

    /** Con un impulso de 1 hacia delante y {@code up} hacia arriba, cuántos bloques se avanza hasta volver a la misma altura. */
    static double stretch(double up, boolean onGround) {
        double x = 0, y = 0, vx = 1, vy = up;
        for (int t = 0; t < FLIGHT; t++) {
            x += vx;
            y += vy;
            if (y <= 0) break;
            vx *= t == 0 && onGround ? FLOOR : AIR;
            vy = (vy - FALL) * DRAG;
        }
        return Math.max(1, x);
    }

    /** Sale despedido, no se hace daño al caer y, cuando toca suelo, pasa {@code lands}. */
    private static void leap(ServerPlayer p, Vec3 going, Runnable lands) {
        ServerLevel level = p.serverLevel();
        p.setDeltaMovement(going);
        p.hurtMarked = true;
        p.resetFallDistance();
        MauMarks.put(p, Mark.SAFE, FLIGHT, p);
        MauSparks.sound(level, p.position(), "entity.iron_golem.attack", 1.0F, 1.3F);
        MauSparks.plate(level, MauSparks.dust(MauSparks.GOLD, 0.9F), p.position().add(0, 0.1, 0), MauSparks.side(p.getLookAngle()), 0.9, 0.1);
        MauEffects.add(new MauEffects.Active() {
            private int age;

            @Override
            public boolean tick() {
                if (!p.isAlive() || p.hasDisconnected() || p.level() != level || ++age > FLIGHT) return false;
                p.resetFallDistance();
                if (age % 2 == 0) level.sendParticles(ParticleTypes.CRIT, p.getX(), p.getY(), p.getZ(), 1, 0.1, 0, 0.1, 0);
                if (age <= RISE || !p.onGround() && !p.isInWater()) return true;
                lands.run();
                MauMarks.put(p, Mark.SAFE, 2, p); // el golpe de la caída puede llegar justo después
                return false;
            }
        });
    }

    // ── Encajar ───────────────────────────────────────────────────────────────

    public static Result brace(ServerPlayer p, INenCapability cap) {
        MauMarks.put(p, Mark.BRACE, NenConfig.COMMON.mauBraceTicks.get(), p);
        MauSparks.sound(p.serverLevel(), p.position(), "item.armor.equip_netherite", 1.0F, 0.9F);
        MauEffects.add(() -> {
            if (!p.isAlive() || !MauMarks.has(p, Mark.BRACE)) return false;
            if (p.tickCount % 3 == 0) cross(p, 0.9F);
            return true;
        });
        return Result.DONE;
    }

    /** Dos placas cruzadas delante del pecho. */
    private static void cross(ServerPlayer p, float size) {
        Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize(), side = MauSparks.side(look), at = p.position().add(0, p.getBbHeight() * 0.62, 0).add(look.scale(0.6));
        for (double d = -0.45; d <= 0.45; d += 0.15) {
            MauSparks.dot(p.serverLevel(), MauSparks.dust(MauSparks.GOLD, size), at.add(side.scale(d)).add(0, d, 0));
            MauSparks.dot(p.serverLevel(), MauSparks.dust(MauSparks.GOLD, size), at.add(side.scale(d)).add(0, -d, 0));
        }
    }

    /** Le ha llegado el golpe que esperaba. Devuelve lo que entra; quien lo ha dado se queda vendido. */
    public static float braces(ServerPlayer p, LivingEntity by, float amount) {
        MauMarks.take(p, Mark.BRACE);
        HatsuTechnique.asHatsu("brace", () -> MauHits.open(p, by, NenConfig.COMMON.mauBraceOpen.get()));
        cross(p, 1.8F);
        Vec3 at = by.position().add(0, by.getBbHeight() * 0.6, 0);
        MauSparks.burst(p.serverLevel(), MauSparks.spark(MauSparks.GOLD, 0.8F), at, 14, 0.25, 0.15);
        MauSparks.sound(p.serverLevel(), p.position(), "item.shield.block", 1.0F, 0.7F);
        return amount * NenConfig.COMMON.mauBraceShare.get().floatValue();
    }
}
