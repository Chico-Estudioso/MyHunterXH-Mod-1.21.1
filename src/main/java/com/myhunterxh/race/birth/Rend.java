package com.myhunterxh.race.birth;

import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.hatsu.NenBeam;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.race.Race;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Desgarro, el de la aldea de los hombres lobo. Tres zarpazos seguidos a todos los que tenga delante. Cada uno deja un nivel más de
 * {@link Ailment#BLEEDING}: quien se desangra se cura menos, y con los tres, nada.
 */
final class Rend extends VillageHatsu {

    private static final int CLAW = 0xE9EEF5, RED = 0xB3122B;
    private static final double HALF = 60;
    /** En qué tick cae cada uno: el primero, cuando la mano llega delante. */
    private static final int FIRST = 4, EVERY = 5, CLAWS = 3;

    Rend() { super("desgarro", Race.LOBO, NenType.ENHANCER); }

    @Override
    public float baseNenCost() { return cfg().villageRendAura.get().floatValue(); }

    @Override
    int rest() { return cfg().villageRendRest.get(); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) {
        double range = cfg().villageRendRange.get() * HatsuMastery.reach(p);
        List<LivingEntity> ahead = NenBeam.inCone(p, range, HALF);
        if (ahead.isEmpty()) return fail(p, "nobody");
        HatsuLook.blow(p, id()).all(ahead).reach(range).lasts(FIRST + EVERY * (CLAWS - 1)).send();
        HatsuLook.sparks(id(), () -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.WOLF_GROWL, 1.0F, 0.7F));
        MauEffects.add(new Claws(p, range, scaled(cfg().villageRendDamage.get().floatValue())));
        return true;
    }

    private static final class Claws implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final double range;
        private final float damage;
        private int age, struck;

        Claws(ServerPlayer p, double range, float damage) {
            this.p = p;
            this.level = p.serverLevel();
            this.range = range;
            this.damage = damage;
        }

        @Override
        public boolean tick() {
            if (!p.isAlive() || p.hasDisconnected() || p.level() != level) return false;
            if (++age < FIRST + EVERY * struck) return true;
            List<LivingEntity> ahead = NenBeam.inCone(p, range, HALF);
            for (LivingEntity t : ahead) asHatsu("desgarro", () -> claw(t));
            HatsuLook.sparks("desgarro", () -> draw(ahead));
            return ++struck < CLAWS;
        }

        private void claw(LivingEntity t) {
            Vec3 still = t.getDeltaMovement(); // no empuja: si no, el primero se lo quitaría a los otros dos
            t.invulnerableTime = 0;
            boolean hurt = t.hurt(p.damageSources().playerAttack(p), damage);
            t.setDeltaMovement(still);
            if (hurt) Ailment.BLEEDING.add(t);
        }

        /** Tres rayas en diagonal, cada vez hacia un lado. */
        private void draw(List<LivingEntity> hit) {
            Vec3 look = p.getLookAngle(), side = look.cross(new Vec3(0, 1, 0)).normalize(), mid = p.getEyePosition().add(look.scale(1.8)).add(0, -0.3, 0);
            int way = struck % 2 == 0 ? 1 : -1;
            for (int line = -1; line <= 1; line++) for (int i = -6; i <= 6; i++) {
                Vec3 at = mid.add(side.scale(i * 0.16 * way + line * 0.28)).add(0, i * -0.13, 0).add(look.scale(0.5 - Math.abs(i) * 0.05));
                level.sendParticles(Dust.of(CLAW, 1.0F), at.x, at.y, at.z, 1, 0.01, 0.01, 0.01, 0);
            }
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, mid.x, mid.y, mid.z, 1, 0, 0, 0, 0);
            for (LivingEntity t : hit) level.sendParticles(Dust.of(RED, 1.1F), t.getX(), t.getY(0.6), t.getZ(), 8, 0.25, 0.3, 0.25, 0);
            HatsuLook.sound(level, p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F + struck * 0.2F);
        }
    }
}
