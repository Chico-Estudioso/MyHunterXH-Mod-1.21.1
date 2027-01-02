package com.myhunterxh.hatsu.matter;

import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenBeam;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Telaraña: el mismo hilo ata, engancha, avisa y corta. */
public final class Web {

    public static final String ID = "aura_web";
    /** Parte de la carga con la que el hilo ya corta. */
    public static final float CUTS = 0.33F;

    /** Sus maneras, para el dibujo: la que no se dice es la que ata. */
    private static final int HOOK = 1, TRAP = 2, CUT = 3, CAUGHT = 4;

    private static final int SILK = 0xF2F6FF;
    /** El hilo tendido: a qué altura va y cuánto mide a cada lado como mucho. */
    private static final double LOW = 0.3, HALF = 3.5;

    private static final List<Line> LINES = new ArrayList<>();

    private Web() {}

    /** A quien mira lo ata; a un bloque, se engancha. False si no llega a nada. */
    public static boolean shoot(ServerPlayer p, float damage) {
        double reach = Work.cfg().webReach.get();
        LivingEntity t = Aim.target(p, reach);
        if (t != null) {
            HatsuLook.blow(p, ID).on(t).reach(reach).lasts(Work.cfg().webTie.get()).send();
            HatsuLook.sparks(ID, () -> {
                NenFlavor.tetherToEntity(p, t, Dust.of(SILK, 0.6F));
                HatsuLook.sound(p.serverLevel(), t.position(), SoundEvents.WOOL_PLACE, 1.0F, 1.6F);
            });
            t.hurt(p.damageSources().playerAttack(p), damage);
            tie(t, Work.cfg().webTie.get());
            return true;
        }
        Vec3 eye = p.getEyePosition();
        BlockHitResult hit = p.level().clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() == HitResult.Type.MISS) return false;
        HatsuLook.blow(p, ID).at(hit.getLocation()).reach(reach).lasts(Hook.PATIENCE).mode(HOOK).send();
        HatsuLook.sparks(ID, () -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.SNOWBALL_THROW, 0.8F, 1.5F));
        p.stopRiding();
        new Hook(p, hit.getLocation()).start();
        return true;
    }

    private static void tie(LivingEntity t, int ticks) {
        NenControl.bind(t, ticks);
        t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1, false, false));
    }

    /** Un latigazo de hilo en abanico. */
    public static void cut(ServerPlayer p, float damage, float pct) {
        double reach = Work.cfg().webCutReach.get();
        List<LivingEntity> hit = NenBeam.inCone(p, reach, 50);
        HatsuLook.blow(p, ID).all(hit).reach(reach).charge(pct).mode(CUT).send();
        HatsuLook.sparks(ID, () -> {
            Vec3 hand = NenFlavor.handPos(p);
            for (int i = -4; i <= 4; i++) NenFlavor.tether(p.serverLevel(), hand, hand.add(Vec3.directionFromRotation(p.getXRot(), p.getYRot() + i * 12).scale(reach)), Dust.of(SILK, 0.5F), 0.5);
            HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.5F);
        });
        for (LivingEntity t : hit) t.hurt(p.damageSources().playerAttack(p), damage);
    }

    /** Un hilo de lado a lado, a la altura del tobillo. */
    public static void trap(ServerPlayer p, float damage) {
        Vec3 at = Aim.ground(p, Work.cfg().webReach.get()).add(0, LOW, 0);
        Vec3 side = Vec3.directionFromRotation(0, p.getYRot() + 90);
        Line line = new Line(p, end(p, at, side), end(p, at, side.reverse()), damage);
        List<Line> mine = LINES.stream().filter(l -> l.p == p && !l.cut).toList();
        if (mine.size() >= Work.cfg().webTraps.get() && !mine.isEmpty()) mine.getFirst().cut = true;
        LINES.add(line);
        line.start();
        HatsuLook.blow(p, ID).at(line.middle()).reach(line.a.distanceTo(line.b) / 2).lasts(Work.cfg().webTrapSeconds.get() * 20).mode(TRAP).send();
    }

    private static Vec3 end(ServerPlayer p, Vec3 from, Vec3 way) {
        return p.level().clip(new ClipContext(from, from.add(way.scale(HALF)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
    }

    /** El hilo recogiéndose: tira de quien lo lanzó hasta donde se pegó. */
    private static final class Hook extends Work {
        private static final int PATIENCE = 30;
        private static final double NEAR = 1.7;
        private final Vec3 end;

        Hook(ServerPlayer p, Vec3 end) {
            super(p);
            this.end = end;
        }

        @Override
        boolean go() {
            if (age++ >= PATIENCE || gone()) return false;
            HatsuLook.sparks(ID, () -> NenFlavor.tether(level, NenFlavor.handPos(p), end, Dust.of(SILK, 0.5F), 0.4));
            Vec3 way = end.subtract(p.getBoundingBox().getCenter());
            double far = way.length();
            p.fallDistance = 0;
            // Al llegar, un último tirón hacia arriba: así se sube a la cornisa y no se queda debajo.
            if (far <= NEAR) push(p, new Vec3(way.x * 0.2, 0.5, way.z * 0.2));
            else push(p, way.scale(Math.min(cfg().webPull.get(), (far - NEAR) * 0.6 + 0.2) / far));
            return far > NEAR;
        }

        @Override
        public void close() { HatsuLook.over(p, ID, HOOK, end); }
    }

    /** El hilo tendido. Ata al primero que lo cruza y se rompe. Saltándolo no pasa nada. */
    private static final class Line extends Work {
        private final Vec3 a, b;
        private final float damage;
        private boolean cut;

        Line(ServerPlayer p, Vec3 a, Vec3 b, float damage) {
            super(p);
            this.a = a;
            this.b = b;
            this.damage = damage;
        }

        @Override
        boolean go() {
            if (cut || age++ >= cfg().webTrapSeconds.get() * 20 || gone()) return false;
            if (age % 10 == 1) HatsuLook.sparks(ID, () -> NenFlavor.tether(level, a, b, Dust.of(SILK, 0.4F), 0.4));
            for (LivingEntity t : Aim.near(level, middle(), HALF + 1, p)) {
                AABB box = t.getBoundingBox();
                if (!box.contains(a) && box.clip(a, b).isEmpty()) continue;
                caught(t);
                return false;
            }
            return true;
        }

        private Vec3 middle() { return a.lerp(b, 0.5); }

        private void caught(LivingEntity t) {
            // Quien tiene Nen y la ve venir se suelta en la mitad. Escondida con In no la ve venir nadie que no mire.
            INenCapability his = NenCapabilityProvider.getOrNull(t);
            boolean sees = his != null && his.isNenUnlocked() && !Unseen.surprises(t);
            int ticks = cfg().webTie.get() / (sees ? 2 : 1);
            tie(t, ticks);
            HatsuLook.blow(p, ID).on(t).lasts(ticks).mode(CAUGHT).send();
            t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
            hit(ID, t, damage);
            HatsuLook.sparks(ID, () -> level.sendParticles(ParticleTypes.ITEM_COBWEB, t.getX(), t.getY(0.3), t.getZ(), 14, 0.3, 0.3, 0.3, 0.05));
            HatsuLook.sound(level, t.position(), SoundEvents.WOOL_PLACE, 1.0F, 0.8F);
            p.displayClientMessage(Component.translatable("hatsu.myhunterxh.aura_web.caught", t.getDisplayName(), Math.round(t.distanceTo(p))), true);
            p.playNotifySound(SoundEvents.NOTE_BLOCK_HAT.value(), net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 1.6F);
        }

        @Override
        public void close() {
            LINES.remove(this);
            HatsuLook.over(p, ID, TRAP, middle()); // se ha roto: que no se quede pintado
        }
    }
}
