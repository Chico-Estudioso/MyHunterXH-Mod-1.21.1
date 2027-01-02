package com.myhunterxh.race.birth;

import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.expedition.ExpeditionEvents;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.race.Race;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/** Burbuja, el de la aldea del agua. Una cúpula que se queda donde la hace: lo que se dispara desde fuera no entra, y a los suyos no les falta el aire dentro. */
final class Bubble extends VillageHatsu {

    private static final int WATER = 0x5CBEF0, SHINE = 0xE4F6FF;
    /** Con qué fuerza rebota una flecha. */
    private static final double BACK = 0.25;

    Bubble() { super("burbuja", Race.AGUA, NenType.CONJURER); }

    @Override
    public float baseNenCost() { return cfg().villageBubbleAura.get().floatValue(); }

    @Override
    int rest() { return cfg().villageBubbleRest.get(); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) {
        double radius = cfg().villageBubbleRange.get() * HatsuMastery.reach(p);
        int ticks = cfg().villageBubbleSeconds.get() * 20;
        HatsuLook.blow(p, id()).at(p.position()).reach(radius).lasts(ticks).send();
        HatsuLook.sparks(id(), () -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.7F, 1.4F));
        MauEffects.add(new Dome(p, radius, ticks));
        return true;
    }

    private static final class Dome implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final Vec3 center;
        private final double radius;
        private final int ticks;
        /** Las flechas que ya han rebotado una vez: no hacen ruido más veces. */
        private final Set<Integer> heard = new HashSet<>();
        private int age;

        Dome(ServerPlayer p, double radius, int ticks) {
            this.p = p;
            this.level = p.serverLevel();
            this.center = p.position();
            this.radius = radius;
            this.ticks = ticks;
        }

        @Override
        public boolean tick() {
            if (!p.isAlive() || p.hasDisconnected() || p.level() != level) return false;
            AABB box = new AABB(center, center).inflate(radius);
            // Lo que va a entrar en el tick que viene también: una flecha anda tres bloques de una vez.
            for (Projectile shot : level.getEntitiesOfClass(Projectile.class, box.inflate(4), this::isForeign)) {
                Vec3 door = door(shot.position(), shot.getDeltaMovement());
                if (door != null) stop(shot, door);
            }
            for (LivingEntity one : level.getEntitiesOfClass(LivingEntity.class, box, e -> e.isAlive() && holds(e) && Aim.friend(p, e))) {
                if (!(one instanceof Player who && ExpeditionEvents.isChoking(who))) one.setAirSupply(one.getMaxAirSupply());
            }
            if (age % 4 == 0) HatsuLook.sparks("burbuja", this::draw);
            if (++age < ticks) return true;
            HatsuLook.sparks("burbuja", () -> {
                level.sendParticles(ParticleTypes.SPLASH, center.x, center.y + radius * 0.5, center.z, 60, radius * 0.5, radius * 0.3, radius * 0.5, 0.1);
                HatsuLook.sound(level, center, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.5F, 1.8F);
            });
            return false;
        }

        private boolean holds(Entity e) { return e.position().distanceToSqr(center) <= radius * radius; }

        /** ¿Va por el aire y lo ha disparado alguien de fuera que no es de los suyos? */
        private boolean isForeign(Projectile shot) {
            Entity by = shot.getOwner();
            if (!shot.isAlive() || Aim.friend(p, by == null ? shot : by) || by != null && holds(by)) return false;
            if (shot instanceof NenProjectile ball && ball.isReturnable()) return false;
            return shot.tickCount <= 1 || shot.getX() != shot.xo || shot.getY() != shot.yo || shot.getZ() != shot.zo; // la que no se mueve está clavada
        }

        /** Por dónde entra en la cúpula con el paso que va a dar; donde está, si ya está dentro; null, si no entra. */
        private @Nullable Vec3 door(Vec3 at, Vec3 step) {
            Vec3 to = at.subtract(center);
            double out = to.lengthSqr() - radius * radius, pace = step.lengthSqr(), toward = -to.dot(step);
            if (out <= 0) return at;
            double under = toward * toward - pace * out;
            if (toward <= 0 || under < 0) return null;
            double when = (toward - Math.sqrt(under)) / pace;
            return when > 1 ? null : at.add(step.scale(when));
        }

        /** Una flecha o un tridente rebota y cae: pueden ser de alguien. Lo demás se deshace. */
        private void stop(Projectile shot, Vec3 at) {
            if (heard.add(shot.getId())) {
                HatsuLook.blow(p, "burbuja").at(at).again().send(); // para que tiemble ahí
                HatsuLook.sparks("burbuja", () -> {
                    level.sendParticles(ParticleTypes.SPLASH, at.x, at.y, at.z, 12, 0.2, 0.2, 0.2, 0.1);
                    level.sendParticles(Dust.of(SHINE, 1.4F), at.x, at.y, at.z, 6, 0.25, 0.25, 0.25, 0);
                    HatsuLook.sound(level, at, SoundEvents.SLIME_ATTACK, 0.6F, 1.6F);
                });
            }
            if (!(shot instanceof AbstractArrow)) {
                shot.discard();
                return;
            }
            shot.setPos(at);
            shot.setDeltaMovement(at.subtract(center).normalize().scale(BACK));
            shot.hasImpulse = true;
            shot.hurtMarked = true;
        }

        /** La media esfera, a anillos que giran. */
        private void draw() {
            for (int ring = 0; ring < 5; ring++) {
                double tilt = Math.PI / 2 * ring / 5, wide = Math.cos(tilt) * radius, tall = Math.sin(tilt) * radius;
                int many = Math.max(6, (int) (wide * 7));
                for (int i = 0; i < many; i++) {
                    double turn = Math.TAU * i / many + age * 0.02 * (ring % 2 == 0 ? 1 : -1);
                    level.sendParticles(Dust.of(i % 5 == 0 ? SHINE : WATER, 1.0F), center.x + Math.cos(turn) * wide, center.y + 0.1 + tall, center.z + Math.sin(turn) * wide, 1, 0, 0, 0, 0);
                }
            }
            level.sendParticles(ParticleTypes.BUBBLE_POP, center.x, center.y + radius * 0.5, center.z, 4, radius * 0.4, radius * 0.3, radius * 0.4, 0.01);
        }
    }
}
