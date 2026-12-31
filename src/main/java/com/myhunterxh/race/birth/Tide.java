package com.myhunterxh.race.birth;

import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/** Marea, el de la gente del agua. Una ola que avanza, empuja y deja mojado a quien pilla. Recién salido del agua cuesta la mitad. */
final class Tide extends BirthHatsu {

    private static final int WATER = 0x3FA7E8, FOAM = 0xE4F6FF;
    private static final double HALF = 50, TALL = 3, PACE = 0.9;
    /** Lo mojado que hay que estar para que cuente como estar en el agua: pocos segundos fuera de ella. */
    private static final double FRESH = RaceState.SOAKED * 0.94;

    Tide() { super("marea", Race.AGUA, NenType.TRANSMUTER); }

    @Override
    public float baseNenCost() { return cfg().birthTideAura.get().floatValue(); }

    @Override
    public float costNow(INenCapability cap) { return baseNenCost() * (cap.race().wet() >= FRESH ? cfg().birthTideWet.get().floatValue() : 1); }

    @Override
    int rest() { return cfg().birthTideRest.get(); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) {
        Vec3 look = p.getLookAngle();
        Vec3 way = Math.abs(look.y) > 0.98 ? Vec3.directionFromRotation(0, p.getYRot()) : new Vec3(look.x, 0, look.z).normalize();
        HatsuLook.before(() -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.0F, 0.8F));
        double range = cfg().birthTideRange.get() * farther(cap);
        // Para dibujarla se cuenta ya a quién tiene delante; a quién le da, lo dice la ola al llegar.
        HatsuLook.blow(p, id()).reach(range).all(Aim.near(p.serverLevel(), p.position(), range + 1, p).stream().filter(t -> isAhead(t, p.position(), way, range) && p.hasLineOfSight(t)).toList()).send();
        MauEffects.add(new Wave(p, way, range, scaled(cfg().birthTideDamage.get().floatValue())));
        return true;
    }

    /** ¿Lo pilla una ola que ha llegado hasta {@code at}? */
    private static boolean isAhead(LivingEntity t, Vec3 from, Vec3 way, double at) {
        Vec3 to = t.position().subtract(from);
        double flat = to.horizontalDistance();
        if (flat > at + t.getBbWidth() / 2 || Math.abs(to.y) > TALL) return false;
        return flat <= 1.2 || (to.x * way.x + to.z * way.z) / flat >= Math.cos(Math.toRadians(HALF));
    }

    /** La ola, que sale de sus pies y no se para hasta que se acaba. A cada cual le da una vez. */
    private static final class Wave implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final Vec3 from, way;
        private final double range;
        private final float damage;
        private final Set<Integer> hit = new HashSet<>();
        private double at;

        Wave(ServerPlayer p, Vec3 way, double range, float damage) {
            this.p = p;
            this.level = p.serverLevel();
            this.from = p.position();
            this.way = way;
            this.range = range;
            this.damage = damage;
        }

        @Override
        public boolean tick() {
            if (p.hasDisconnected() || p.level() != level) return false;
            at += PACE;
            for (LivingEntity t : Aim.near(level, from, at + 1, p)) {
                if (hit.contains(t.getId()) || !isAhead(t, from, way, at)) continue;
                hit.add(t.getId());
                if (!p.hasLineOfSight(t)) continue; // detrás de una pared no llega
                t.clearFire();
                asHatsu("marea", () -> t.hurt(p.damageSources().playerAttack(p), damage));
                t.push(way.x * cfg().birthTidePush.get(), 0.35, way.z * cfg().birthTidePush.get());
                t.hurtMarked = true;
            }
            HatsuLook.before(this::draw);
            return at < range;
        }

        private void draw() {
            double facing = Math.atan2(way.z, way.x), half = Math.toRadians(HALF);
            int many = 8 + (int) (at * 3);
            for (int i = 0; i <= many; i++) {
                double turn = facing + half * (2.0 * i / many - 1), x = from.x + Math.cos(turn) * at, z = from.z + Math.sin(turn) * at;
                double tall = 1.1 * Math.sin(Math.PI * Math.min(1, at / range * 0.8 + 0.2)) + 0.4;
                level.sendParticles(Dust.of(WATER, 1.7F), x, from.y + tall * 0.4, z, 2, 0.1, tall * 0.3, 0.1, 0);
                level.sendParticles(ParticleTypes.SPLASH, x, from.y + tall, z, 2, 0.15, 0.1, 0.15, 0.1);
                if (i % 2 == 0) level.sendParticles(Dust.of(FOAM, 1.1F), x, from.y + tall, z, 1, 0.1, 0.05, 0.1, 0);
            }
        }
    }
}
