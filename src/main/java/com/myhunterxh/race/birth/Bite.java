package com.myhunterxh.race.birth;

import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Dentellada, el de la aldea de los caníbales. Un mordisco a uno solo, que lo cura más cuanto más herido estuviera el otro. */
final class Bite extends VillageHatsu {

    private static final int TOOTH = 0xF2E9DC, RED = 0x8E1022;

    Bite() { super("dentellada", Race.CANIBAL, NenType.TRANSMUTER); }

    @Override
    public float baseNenCost() { return cfg().villageBiteAura.get().floatValue(); }

    @Override
    int rest() { return cfg().villageBiteRest.get(); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) {
        double range = cfg().villageBiteRange.get();
        LivingEntity t = Aim.target(p, range);
        if (t == null) return fail(p, "target");
        double heal = heals(t); // antes de morder: lo que cuenta es cómo lo ha encontrado
        HatsuLook.blow(p, id()).on(t).reach(range).charge((float) (1 - t.getHealth() / t.getMaxHealth())).send();
        ServerLevel level = p.serverLevel();
        Vec3 at = t.getBoundingBox().getCenter();
        boolean hurt = t.hurt(p.damageSources().playerAttack(p), scaled(cfg().villageBiteDamage.get().floatValue()));
        if (hurt) p.heal((float) (p.getMaxHealth() * heal));
        HatsuLook.sparks(id(), () -> {
            jaws(level, p, at);
            if (hurt) NenFlavor.tether(level, at, p.getEyePosition().add(0, -0.4, 0), Dust.of(RED, 0.9F), 0.35);
            HatsuLook.sound(level, at, SoundEvents.WARDEN_ATTACK_IMPACT, 0.7F, 1.5F);
            HatsuLook.sound(level, at, SoundEvents.GENERIC_EAT, 1.0F, 0.6F);
        });
        return true;
    }

    /** Parte de su vida que recupera quien muerde a ese: la menor si está entero, la mayor si está en las últimas. */
    static double heals(LivingEntity t) {
        double gone = 1 - Math.clamp(t.getHealth() / (double) t.getMaxHealth(), 0, 1), least = cfg().villageBiteLeast.get();
        return least + (cfg().villageBiteMost.get() - least) * gone;
    }

    /** Dos filas de dientes que se cierran sobre él. */
    private static void jaws(ServerLevel level, ServerPlayer p, Vec3 at) {
        Vec3 look = p.getLookAngle(), side = new Vec3(-look.z, 0, look.x).normalize();
        for (int i = -4; i <= 4; i++) {
            double curve = 0.55 - i * i * 0.025;
            for (int row = -1; row <= 1; row += 2) {
                Vec3 tooth = at.add(side.scale(i * 0.15)).add(0, row * curve, 0);
                level.sendParticles(Dust.of(TOOTH, 1.1F), tooth.x, tooth.y, tooth.z, 1, 0, 0, 0, 0);
                level.sendParticles(Dust.of(TOOTH, 0.8F), tooth.x, tooth.y - row * 0.18, tooth.z, 1, 0, 0, 0, 0);
            }
        }
        level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, at.x, at.y, at.z, 4, 0.2, 0.2, 0.2, 0.1);
        level.sendParticles(Dust.of(RED, 1.3F), at.x, at.y, at.z, 14, 0.25, 0.25, 0.25, 0);
    }
}
