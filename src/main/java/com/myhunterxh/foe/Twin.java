package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Prick;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.particle.GlowParticleOptions;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

/** Engaña con un doble: de donde había uno salen dos, cada uno por un lado. El falso pega en el aire y se deshace al tocarlo, al mirarlo con Gyo o al rato. */
public final class Twin {

    private static final double APART = 2.2;

    private Twin() {}

    /** Se parte en dos. False si no hay sitio a los lados. */
    static boolean split(AbstractNenNpc foe, ServerPlayer p) {
        ServerLevel level = (ServerLevel) foe.level();
        Vec3 was = foe.position(), way = was.subtract(p.position()).multiply(1, 0, 1).normalize();
        Vec3 side = new Vec3(way.z, 0, -way.x).scale(foe.getRandom().nextBoolean() ? APART : -APART);
        if (way.lengthSqr() < 0.5 || !fits(foe, side) || !fits(foe, side.reverse())) return false;
        if (!(foe.getType().create(level) instanceof AbstractNenNpc twin)) return false;
        Prick.warn(p, foe);
        twin.moveTo(was.x - side.x, was.y, was.z - side.z, foe.getYRot(), foe.getXRot());
        twin.finalizeSpawn(level, level.getCurrentDifficultyAt(twin.blockPosition()), MobSpawnType.EVENT, null);
        twin.beTwinOf(foe);
        // Que no lo delaten ni la barra, ni la talla, ni el aura.
        Objects.requireNonNull(twin.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(foe.getMaxHealth());
        Objects.requireNonNull(twin.getAttribute(Attributes.MOVEMENT_SPEED)).setBaseValue(foe.getAttributeValue(Attributes.MOVEMENT_SPEED));
        Objects.requireNonNull(twin.getAttribute(Attributes.SCALE)).setBaseValue(foe.getAttributeValue(Attributes.SCALE));
        twin.setHealth(foe.getHealth());
        INenCapability his = NenCapabilityProvider.get(foe), its = NenCapabilityProvider.get(twin);
        its.setNenUnlocked(his.isNenUnlocked());
        its.setNenType(his.getNenType());
        its.setHunterXP(his.getHunterXP());
        NenProgression.recalculate(its);
        its.setCurrentAura(his.getCurrentAura());
        if (his.isNenActivated()) Stances.enter(twin, its, his.getActiveTechnique());
        level.addFreshEntity(twin);
        twin.setTarget(p);
        foe.teleportTo(was.x + side.x, was.y, was.z + side.z);
        level.sendParticles(ParticleTypes.POOF, was.x, was.y + 1, was.z, 24, 0.5, 0.6, 0.5, 0.03);
        level.playSound(null, foe.blockPosition(), ModSounds.vanilla("entity.illusioner.mirror_move"), SoundSource.HOSTILE, 1.0F, 1.0F);
        Tutorial.once(p, "foe_twin", "tutorial.myhunterxh.foe_twin");
        MauEffects.add(new MauEffects.Active() {
            private int age;

            @Override
            public boolean tick() {
                if (twin.isRemoved()) return false;
                boolean seen = ++age % 5 == 0 && level.players().stream().anyMatch(who -> Minds.spots(who, twin));
                if (foe.isAlive() && !seen && age < NenConfig.COMMON.mindTwin.get()) return true;
                vanish(twin);
                return false;
            }

            @Override
            public void close() { twin.discard(); }
        });
        return true;
    }

    /** Cabe ahí, y tiene suelo. */
    private static boolean fits(AbstractNenNpc foe, Vec3 by) {
        return foe.level().noCollision(foe, foe.getBoundingBox().move(by)) && !foe.level().noCollision(foe, foe.getBoundingBox().move(by.add(0, -0.6, 0)));
    }

    /** Lo que se le pega a un doble no le hace nada a nadie: se deshace. */
    public static void strike(AbstractNenNpc twin, Entity by) {
        vanish(twin);
        if (by instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_twin", twin.getDisplayName()), true);
    }

    private static void vanish(AbstractNenNpc twin) {
        if (twin.isRemoved()) return;
        if (twin.level() instanceof ServerLevel level) {
            level.sendParticles(new GlowParticleOptions(Prick.VEIL, 1.2F), twin.getX(), twin.getY(0.5), twin.getZ(), 1, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.POOF, twin.getX(), twin.getY(0.5), twin.getZ(), 16, 0.3, 0.6, 0.3, 0.02);
            level.playSound(null, twin.blockPosition(), ModSounds.VEIL_BREAK.get(), SoundSource.HOSTILE, 0.8F, 1.2F);
        }
        twin.discard();
    }
}
