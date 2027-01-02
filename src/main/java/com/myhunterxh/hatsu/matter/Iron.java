package com.myhunterxh.hatsu.matter;

import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.NenFlavor;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;

/** Polvo de hierro: pesa. Agarra y aprieta, sale del suelo en púas, para lo que te lanzan y, con arena, entierra hasta las rodillas. */
public final class Iron {

    public static final String ID = "iron_dust";
    /** Parte de la carga con la que pasa de brazo a púas y de escudo a cárcel. */
    public static final float HEAVY = 0.35F;

    /** Sus maneras, para el dibujo: la que no se dice es el brazo. */
    private static final int SPIKES = 1, SHIELD = 2, JAIL = 3;

    private static final int IRON = 0x4A4F57, SAND = 0xD9C48C;

    private Iron() {}

    /** Un brazo que lo agarra y aprieta tres veces. Se corta quitándose de su vista. */
    public static void arm(ServerPlayer p, LivingEntity t, float press) {
        HatsuLook.blow(p, ID).on(t).lasts(Arm.EVERY * Arm.PRESSES).send();
        NenControl.bind(t, Arm.EVERY * Arm.PRESSES);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
        new Arm(p, t, press).start();
    }

    /** Púas que salen del suelo donde mira, un momento después de que tiemble. */
    public static void spikes(ServerPlayer p, float damage, float pct) {
        Vec3 at = Aim.ground(p, Work.cfg().ironReach.get());
        double radius = Work.cfg().ironRadius.get();
        HatsuLook.blow(p, ID).at(at).reach(radius).charge(pct).lasts(Burst.WARN).mode(SPIKES).send();
        new Burst(p, at, radius, damage, false).start();
    }

    /** La arena se abre bajo los pies y se cierra: no hace daño, sujeta. */
    public static void jail(ServerPlayer p) {
        Vec3 at = Aim.ground(p, Work.cfg().ironReach.get());
        double radius = Work.cfg().ironRadius.get();
        HatsuLook.blow(p, ID).at(at).reach(radius).lasts(Burst.WARN + Work.cfg().ironJail.get()).mode(JAIL).send();
        new Burst(p, at, radius, 0, true).start();
    }

    /** Placas que giran alrededor: paran lo que le lancen y parte de los golpes, y pesan. */
    public static void shield(ServerPlayer p) {
        Shield shield = new Shield(p);
        HatsuLook.blow(p, ID).lasts(shield.ticks).mode(SHIELD).send();
        HatsuLook.sparks(ID, () -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.0F, 0.6F));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, shield.ticks, 0));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, shield.ticks, 0));
        shield.start();
    }

    private static final class Arm extends Work {
        private static final int EVERY = 12, PRESSES = 3;
        private final LivingEntity t;
        private final float press;

        Arm(ServerPlayer p, LivingEntity t, float press) {
            super(p);
            this.t = t;
            this.press = press;
        }

        @Override
        boolean go() {
            if (gone() || !t.isAlive() || t.level() != level || !p.hasLineOfSight(t) || t.distanceTo(p) > cfg().ironReach.get() * 1.6) {
                t.removeEffect(ModEffects.BOUND);
                return false;
            }
            if (age % 3 == 0) HatsuLook.sparks(ID, () -> {
                NenFlavor.tether(level, NenFlavor.handPos(p), t.getBoundingBox().getCenter(), Dust.of(IRON, 1.6F), 0.35);
                NenFlavor.ring(level, t.position().add(0, t.getBbHeight() * (0.3 + 0.2 * (age % 9) / 3), 0), t.getBbWidth() * 0.75, Dust.of(IRON, 1.4F), 12);
            });
            if (age++ % EVERY == 0) {
                hit(ID, t, press);
                HatsuLook.sparks(ID, () -> HatsuLook.sound(level, t.position(), SoundEvents.ANVIL_LAND, 0.25F, 0.7F));
            }
            return age <= EVERY * (PRESSES - 1);
        }

        @Override
        public void close() { HatsuLook.over(p, ID, 0, null); }
    }

    /** El suelo avisa y luego salen las púas, o se cierra la arena. Quien se aparta a tiempo se libra. */
    private static final class Burst extends Work {
        private static final int WARN = 10;
        private final Vec3 at;
        private final double radius;
        private final float damage;
        private final boolean sand;

        Burst(ServerPlayer p, Vec3 at, double radius, float damage, boolean sand) {
            super(p);
            this.at = at;
            this.radius = radius;
            this.damage = damage;
            this.sand = sand;
        }

        @Override
        boolean go() {
            if (gone()) return false;
            if (age % 3 == 0) HatsuLook.sparks(ID, () -> {
                NenFlavor.ring(level, at.add(0, 0.15, 0), radius, Dust.of(sand ? SAND : IRON, 1.5F), 28);
                HatsuLook.sound(level, at, sand ? SoundType.SAND.getBreakSound() : SoundEvents.GRAVEL_HIT, 0.9F, 0.6F);
            });
            if (age++ < WARN) return true;
            for (LivingEntity t : within(at, radius, 2.5)) {
                if (sand) {
                    NenControl.bind(t, cfg().ironJail.get());
                    t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, Ailment.lasting(t, cfg().ironJail.get()), 0));
                } else if (hit(ID, t, damage)) {
                    t.push(0, Ailment.isBoss(t) ? 0 : 0.5, 0);
                    t.hurtMarked = true;
                }
            }
            HatsuLook.sparks(ID, this::burst);
            return false;
        }

        private void burst() {
            for (int i = 0; i < 14; i++) {
                double turn = i * 2.4, far = radius * Math.sqrt((i + 0.5) / 14), tall = sand ? 0.5 : 1.8 - far * 0.3;
                double x = at.x + Math.cos(turn) * far, z = at.z + Math.sin(turn) * far;
                if (sand) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), x, at.y + 0.2, z, 12, 0.4, 0.15, 0.4, 0.02);
                else for (double up = 0; up < tall; up += 0.2) level.sendParticles(Dust.of(IRON, (float) (1.9 - up / tall)), x, at.y + up, z, 1, 0.02, 0, 0.02, 0);
            }
            HatsuLook.sound(level, at, sand ? SoundType.SAND.getPlaceSound() : SoundEvents.POINTED_DRIPSTONE_LAND, 1.2F, sand ? 0.5F : 0.7F);
        }
    }

    private static final class Shield extends Work {
        private static final double AROUND = 2.2;
        private final int ticks = cfg().ironShieldSeconds.get() * 20;
        private int shots = cfg().ironShieldShots.get();

        Shield(ServerPlayer p) { super(p); }

        @Override
        boolean go() {
            if (gone() || age++ >= ticks || shots <= 0) return false;
            // Lo que va a llegar en el tick que viene también: una flecha anda tres bloques de una vez.
            for (Projectile shot : level.getEntitiesOfClass(Projectile.class, p.getBoundingBox().inflate(AROUND + 4), this::comes)) {
                if (shots-- <= 0) break;
                Vec3 at = shot.position();
                HatsuLook.blow(p, ID).at(at).mode(SHIELD).again().send(); // dónde lo ha parado, para que se vea
                HatsuLook.sparks(ID, () -> {
                    level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.15, 0.15, 0.15, 0.1);
                    HatsuLook.sound(level, at, SoundEvents.SHIELD_BLOCK, 0.8F, 0.7F);
                });
                if (!(shot instanceof AbstractArrow)) shot.discard();
                else { // puede ser de alguien: cae al suelo
                    shot.setDeltaMovement(0, -0.1, 0);
                    shot.hasImpulse = true;
                    shot.hurtMarked = true;
                }
            }
            if (age % 2 == 0) HatsuLook.sparks(ID, () -> {
                for (int i = 0; i < 4; i++) {
                    double turn = age * 0.12 + i * Math.PI / 2;
                    for (double up = 0.3; up < 1.9; up += 0.4) level.sendParticles(Dust.of(IRON, 1.8F), p.getX() + Math.cos(turn) * 1.1, p.getY() + up, p.getZ() + Math.sin(turn) * 1.1, 1, 0.08, 0, 0.08, 0);
                }
            });
            return true;
        }

        private boolean comes(Projectile shot) {
            Entity by = shot.getOwner();
            if (!shot.isAlive() || Aim.friend(p, by == null ? shot : by) || shot instanceof NenProjectile ball && ball.isReturnable()) return false;
            Vec3 now = shot.position(), step = shot.getDeltaMovement(), me = p.getBoundingBox().getCenter();
            if (step.lengthSqr() < 0.05) return false; // clavada o cayendo
            return now.distanceTo(me) <= AROUND || p.getBoundingBox().inflate(AROUND - 1).clip(now, now.add(step)).isPresent();
        }

        @Override
        public void close() {
            HatsuLook.over(p, ID, SHIELD, null);
            if (age < ticks && p.isAlive()) { // se ha caído antes de tiempo: ya no protege ni pesa
                p.removeEffect(MobEffects.DAMAGE_RESISTANCE);
                p.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
        }
    }
}
