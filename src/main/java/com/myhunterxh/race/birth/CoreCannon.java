package com.myhunterxh.race.birth;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Cañón del núcleo, el de la aldea de los autómatas. Se carga y sale un rayo que atraviesa a todos los que haya en fila. Después se
 * queda demasiado caliente: unos segundos como si no llevara ninguna pieza, ni para bien ni para mal.
 */
final class CoreCannon extends VillageHatsu {

    private static final int CORE = 0xFFB347, HOT = 0xFFF3D6, EMBER = 0xE8531F;
    /** Lo ancho que es el rayo a cada lado. */
    private static final double WIDE = 0.6;

    CoreCannon() { super("canon_nucleo", Race.AUTOMATA, NenType.EMITTER); }

    @Override
    public float baseNenCost() { return cfg().villageCannonAura.get().floatValue(); }

    @Override
    int rest() { return cfg().villageCannonRest.get(); }

    @Override
    Object[] priceArgs(INenCapability cap) { return new Object[] {Math.round(usualCost(cap)), cfg().villageCannonHot.get()}; }

    @Override
    public int maxChargeTicks() { return cfg().hatsuChargeMaxTicks.get(); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) { return executeCharged(p, cap, 0F); }

    @Override
    public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) {
        ServerLevel level = p.serverLevel();
        double range = (cfg().villageCannonRange.get() + pct * cfg().villageCannonFar.get()) * HatsuMastery.reach(p);
        Vec3 eye = p.getEyePosition();
        Vec3 end = level.clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(range)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
        List<LivingEntity> row = Aim.near(level, eye, range + 1, p).stream().filter(t -> {
            AABB box = t.getBoundingBox().inflate(WIDE);
            return (box.contains(eye) || box.clip(eye, end).isPresent()) && p.hasLineOfSight(t);
        }).toList();
        float damage = scaledCharged(cfg().villageCannonDamage.get().floatValue(), pct);
        HatsuLook.Blow blow = HatsuLook.blow(p, id()).charge(pct).reach(eye.distanceTo(end));
        (row.isEmpty() ? blow.at(end) : blow.all(row)).send();
        for (LivingEntity t : row) t.hurt(p.damageSources().playerAttack(p), damage);
        HatsuLook.sparks(id(), () -> draw(p, level, eye.distanceTo(end), pct));
        cap.race().overheat(level.getGameTime() + cfg().villageCannonHot.get() * 20L);
        Races.refresh(p);
        return true;
    }

    private static void draw(ServerPlayer p, ServerLevel level, double far, float pct) {
        Vec3 from = NenFlavor.handPos(p), look = p.getLookAngle();
        for (double d = 0; d < far; d += 0.4) {
            Vec3 at = from.add(look.scale(d));
            level.sendParticles(Dust.of(HOT, 1.2F + pct), at.x, at.y, at.z, 1, 0.03, 0.03, 0.03, 0);
            level.sendParticles(Dust.of(CORE, 1.8F + pct * 1.5F), at.x, at.y, at.z, 2, 0.12 + pct * 0.15, 0.12 + pct * 0.15, 0.12 + pct * 0.15, 0);
            if ((int) (d / 0.4) % 5 == 0) level.sendParticles(Dust.of(EMBER, 1.4F), at.x, at.y, at.z, 2, 0.3, 0.3, 0.3, 0);
        }
        Vec3 end = from.add(look.scale(far));
        level.sendParticles(ParticleTypes.FLASH, from.x, from.y, from.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 14, 0.3, 0.3, 0.3, 0.15);
        // El vapor con el que se enfría.
        level.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY(0.7), p.getZ(), 10, 0.3, 0.3, 0.3, 0.03);
        HatsuLook.sound(level, p.position(), ModSounds.vanilla("entity.warden.sonic_boom"), 0.5F + pct * 0.5F, 1.5F - pct * 0.3F);
        HatsuLook.sound(level, p.position(), SoundEvents.FIRE_EXTINGUISH, 0.6F, 0.7F);
    }

    /** Ya está frío: vuelven las piezas. */
    static void cooled(ServerPlayer p) {
        Races.refresh(p);
        HatsuLook.sparks("canon_nucleo", () -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.BEACON_ACTIVATE, 0.5F, 1.6F));
    }
}
