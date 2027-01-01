package com.myhunterxh.weapon;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.trick.Tricks;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.system.Weight;
import com.myhunterxh.particle.GlowParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** La katana: el golpe parado a tiempo y el corte que sale después. */
public final class Guard {

    /** Hasta cuándo tiene cada cual un corte guardado. */
    private static final Map<UUID, Long> READY = new HashMap<>();
    private static final double WIDE = 0.9;

    private Guard() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    /** ¿Se ha puesto en guardia justo ahora, y viene de frente? Lo que atraviesa un escudo atraviesa esto. */
    static boolean parries(ServerPlayer p, DamageSource source) {
        if (!p.isUsingItem() || Arm.awake(p) != Arm.KATANA || p.getUseItem() != p.getMainHandItem() || p.getTicksUsingItem() > cfg().armGuardWindow.get()) return false;
        if (source.is(DamageTypeTags.BYPASSES_SHIELD) || source.getSourcePosition() == null || source.getEntity() == null || source.getEntity() == p) return false;
        Vec3 from = source.getSourcePosition().subtract(p.position()).multiply(1, 0, 1);
        return from.lengthSqr() < 1.0E-4 || from.normalize().dot(Vec3.directionFromRotation(0, p.getYRot())) > 0;
    }

    /** Lo ha parado. Devuelve la parte del golpe que le entra: nada o, si es de un jefe, algo. */
    static double parried(ServerPlayer p, DamageSource source) {
        ItemStack blade = p.getMainHandItem();
        p.stopUsingItem();
        p.getCooldowns().addCooldown(blade.getItem(), cfg().armGuardWait.get() / 2); // con el botón apretado volvería a subirla sola, y pararía sin mirar
        READY.put(p.getUUID(), p.level().getGameTime() + cfg().armCutLasts.get());
        blade.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
        Vec3 at = p.getEyePosition().add(p.getLookAngle().scale(0.8)).add(0, -0.3, 0);
        p.serverLevel().sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 14, 0.15, 0.15, 0.15, 0.4);
        p.level().playSound(null, p.blockPosition(), ModSounds.vanilla("block.anvil.place"), SoundSource.PLAYERS, 0.5F, 1.9F);
        p.displayClientMessage(Component.translatable("arm.myhunterxh.parried"), true);
        ArmEvents.used(p, Arm.KATANA);
        return source.getEntity() instanceof LivingEntity foe && Boss.is(foe) ? cfg().armGuardBoss.get() : 0;
    }

    public static boolean isReady(ServerPlayer p) { return READY.getOrDefault(p.getUUID(), 0L) >= p.level().getGameTime(); }

    /** El siguiente corte, dé a alguien o al aire, sale a distancia y les da a todos los que estén en fila. */
    static void swing(ServerPlayer p, ItemStack blade) {
        if (!isReady(p) || !ArmItem.isCoated(p, blade)) return;
        READY.remove(p.getUUID());
        Vec3 eye = p.getEyePosition(), far = eye.add(p.getLookAngle().scale(cfg().armCutRange.get()));
        Vec3 end = p.level().clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation();
        float damage = (float) (p.getAttributeValue(Attributes.ATTACK_DAMAGE) * cfg().armCutPower.get());
        for (LivingEntity e : Aim.row(p, end, WIDE)) {
            if (!Tricks.mayTouch(p, e)) continue;
            e.invulnerableTime = 0;
            // No es un golpe de cerca: no gasta el Ko. Pero es de la katana, y pesa como ella.
            HatsuTechnique.asHatsu(() -> Weight.with(blade, () -> e.hurt(p.damageSources().playerAttack(p), damage)));
        }
        MauEffects.add(new Cut(p.serverLevel(), eye.add(0, -0.35, 0), end));
        p.level().playSound(null, p.blockPosition(), ModSounds.vanilla("entity.player.attack.sweep"), SoundSource.PLAYERS, 1.0F, 1.5F);
    }

    static void forget(ServerPlayer p) { READY.remove(p.getUUID()); }
    static void clear() { READY.clear(); }

    /** Lo que se ve: una media luna que avanza tres bloques por tick. */
    private static final class Cut implements MauEffects.Active {
        private static final double FAST = 1.5;
        private final ServerLevel level;
        private final Vec3 from, way, side;
        private final double length;
        private double gone;

        Cut(ServerLevel level, Vec3 from, Vec3 to) {
            this.level = level;
            this.from = from;
            this.length = from.distanceTo(to);
            this.way = to.subtract(from).normalize();
            Vec3 across = way.cross(new Vec3(0, 1, 0));
            this.side = across.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : across.normalize();
        }

        @Override
        public boolean tick() {
            for (int step = 0; step < 2 && gone < length; step++, gone += FAST) {
                for (int i = -4; i <= 4; i++) {
                    Vec3 at = from.add(way.scale(gone - i * i * 0.06)).add(side.scale(i * 0.28)).add(0, i * 0.09, 0);
                    level.sendParticles(new GlowParticleOptions(Arm.KATANA.color, 0.5F - Math.abs(i) * 0.06F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
                }
            }
            return gone < length;
        }
    }
}
