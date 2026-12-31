package com.myhunterxh.race.birth;

import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.race.Race;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Brazo de cable, el de los autómatas. Sale disparado: a un bloque, lo lleva hasta él; a un enemigo, se lo trae. A quien pesa demasiado no lo mueve: va él. */
final class CableArm extends BirthHatsu {

    private static final int STEEL = 0x9FB4C8;
    /** Lo que tarda el cable en rendirse, y a qué distancia de un bloque o de alguien se suelta. */
    private static final int PATIENCE = 30;
    private static final double NEAR = 1.7;

    CableArm() { super("brazo_cable", Race.AUTOMATA, NenType.CONJURER); }

    @Override
    public float baseNenCost() { return cfg().birthCableAura.get().floatValue(); }

    @Override
    int rest() { return cfg().birthCableRest.get(); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) {
        double range = cfg().birthCableRange.get() * farther(cap);
        LivingEntity t = Aim.target(p, range);
        Vec3 spot = null;
        if (t == null) {
            Vec3 eye = p.getEyePosition();
            BlockHitResult hit = p.level().clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            if (hit.getType() == HitResult.Type.MISS) return fail(p, "cable");
            spot = hit.getLocation();
        } else {
            t.hurt(p.damageSources().playerAttack(p), scaled(cfg().birthCableDamage.get().floatValue()));
        }
        p.stopRiding();
        HatsuLook.Blow look = HatsuLook.blow(p, id()).reach(range).lasts(PATIENCE);
        (t == null ? look.at(spot) : look.on(t)).send();
        HatsuLook.before(() -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.CHAIN_PLACE, 1.0F, 0.8F));
        MauEffects.add(new Reel(p, t, spot, t == null || isAnchor(t)));
        return true;
    }

    /** ¿Pesa demasiado para traérselo? Los jefes, y todo lo que no se puede empujar. */
    private static boolean isAnchor(LivingEntity t) {
        return t instanceof NenMentor mentor && mentor.isBoss() || t.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1;
    }

    /** El cable recogiéndose. Con {@code goes}, quien se mueve es él. */
    private static final class Reel implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final LivingEntity t;
        private final Vec3 spot;
        private final boolean goes;
        private int left = PATIENCE;

        Reel(ServerPlayer p, LivingEntity t, Vec3 spot, boolean goes) {
            this.p = p;
            this.level = p.serverLevel();
            this.t = t;
            this.spot = spot;
            this.goes = goes;
        }

        @Override
        public boolean tick() {
            boolean on = reel();
            if (!on) HatsuLook.over(p, "brazo_cable");
            return on;
        }

        private boolean reel() {
            if (left-- <= 0 || !p.isAlive() || p.hasDisconnected() || p.level() != level || t != null && (!t.isAlive() || t.level() != level)) return false;
            Vec3 end = t != null ? t.getBoundingBox().getCenter() : spot;
            HatsuLook.before(() -> NenFlavor.tether(level, NenFlavor.handPos(p), end, Dust.of(STEEL, 0.7F), 0.35));
            LivingEntity moved = goes ? p : t;
            Vec3 way = goes ? end.subtract(p.getBoundingBox().getCenter()) : p.getBoundingBox().getCenter().subtract(end);
            double far = way.length(), stop = NEAR + (t == null ? 0 : t.getBbWidth() / 2);
            moved.fallDistance = 0;
            if (far <= stop) {
                // Junto a un bloque, un último tirón hacia arriba: así se sube a la cornisa y no se queda debajo.
                if (t == null) push(p, new Vec3(way.x / Math.max(0.1, far) * 0.3, 0.5, way.z / Math.max(0.1, far) * 0.3));
                HatsuLook.before(() -> level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 6, 0.2, 0.2, 0.2, 0.05));
                return false;
            }
            push(moved, way.scale(Math.min(cfg().birthCableSpeed.get(), (far - stop) * 0.6 + 0.2) / far));
            return true;
        }

        private static void push(LivingEntity who, Vec3 how) {
            who.setDeltaMovement(how);
            who.hasImpulse = true;
            who.hurtMarked = true;
        }
    }
}
