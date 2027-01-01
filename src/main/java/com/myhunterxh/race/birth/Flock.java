package com.myhunterxh.race.birth;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.system.MobMinds;
import com.myhunterxh.race.Race;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/** Bandada, el de la aldea humana. Una nube de cuervos va con él: quien se mete en ella no ve, y a él se le marca dónde está cada uno. */
final class Flock extends VillageHatsu {

    private static final int FEATHER = 0x17171F, SHEEN = 0x3C4468;
    private static final int CROWS = 8;

    Flock() { super("bandada", Race.HUMANA, NenType.MANIPULATOR); }

    @Override
    public float baseNenCost() { return cfg().villageFlockAura.get().floatValue(); }

    @Override
    int rest() { return cfg().villageFlockRest.get(); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) {
        double range = cfg().villageFlockRange.get() * HatsuMastery.reach(p);
        int ticks = cfg().villageFlockSeconds.get() * 20;
        HatsuLook.blow(p, id()).all(Aim.near(p.serverLevel(), p.position(), range, p)).reach(range).lasts(ticks).send();
        HatsuLook.sparks(id(), () -> {
            HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.PARROT_AMBIENT, 1.6F, 0.5F);
            HatsuLook.sound(p.serverLevel(), p.position(), ModSounds.vanilla("entity.phantom.flap"), 1.2F, 1.3F);
        });
        MobMinds.shakeOff(p, cfg().villageFlockRange.get()); // quien ya lo tenía fichado, también
        MauEffects.add(new Cloud(p, range, ticks));
        return true;
    }

    /** La nube. Lo sigue, y a cada uno lo coge una sola vez. */
    private static final class Cloud implements MauEffects.Active {
        private final ServerPlayer p;
        private final ServerLevel level;
        private final double range;
        private final int ticks;
        private final Set<Integer> caught = new HashSet<>();
        private int age;

        Cloud(ServerPlayer p, double range, int ticks) {
            this.p = p;
            this.level = p.serverLevel();
            this.range = range;
            this.ticks = ticks;
        }

        @Override
        public boolean tick() {
            if (!p.isAlive() || p.hasDisconnected() || p.level() != level) return false;
            for (LivingEntity t : Aim.near(level, p.position(), range, p)) if (caught.add(t.getId())) wrap(t);
            if (age % 2 == 0) HatsuLook.sparks("bandada", this::draw);
            return ++age < ticks;
        }

        private void wrap(LivingEntity t) {
            int left = ticks - age;
            t.addEffect(new MobEffectInstance(MobEffects.GLOWING, left, 0, false, false));
            // A una persona, menos: quedarse a oscuras toda la nube sería no dejarla jugar.
            t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, t instanceof Player ? Math.min(left, cfg().villageFlockPeople.get()) : left, 0));
        }

        /** Cada cuervo da vueltas a su altura, aleteando. */
        private void draw() {
            for (int i = 0; i < CROWS; i++) {
                double turn = age * (0.11 + i * 0.008) * (i % 2 == 0 ? 1 : -1) + i * 2.4, far = range * (0.3 + 0.65 * i / CROWS);
                Vec3 at = p.position().add(Math.cos(turn) * far, 1.2 + i % 4 * 0.8 + Math.sin(age * 0.12 + i) * 0.5, Math.sin(turn) * far);
                double wing = Math.sin(age * 0.9 + i) * 0.28;
                level.sendParticles(Dust.of(FEATHER, 1.5F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
                for (int side = -1; side <= 1; side += 2) {
                    level.sendParticles(Dust.of(SHEEN, 1.0F), at.x + Math.cos(turn) * 0.45 * side, at.y + wing, at.z + Math.sin(turn) * 0.45 * side, 1, 0.05, 0.03, 0.05, 0);
                }
            }
            level.sendParticles(ParticleTypes.ASH, p.getX(), p.getY(0.8), p.getZ(), 6, range * 0.4, 1.2, range * 0.4, 0);
            if (age % 30 == 0) HatsuLook.sound(level, p.position(), SoundEvents.PARROT_AMBIENT, 1.0F, 0.45F + level.random.nextFloat() * 0.15F);
        }
    }
}
