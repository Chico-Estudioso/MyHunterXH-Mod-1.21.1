package com.myhunterxh.hatsu.matter;

import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.items.Lent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/** Espinas: púas de hueso que crecen hacia donde mira, que lleva puestas o que usa de arma. */
public final class Thorns {

    public static final String ID = "bone_thorns";
    /** Parte de la carga con la que, agachado, la púa se queda en la mano. */
    public static final float BLADE = 0.6F;

    /** Sus maneras, para el dibujo: la que no se dice es la que crece. */
    private static final int COAT = 1, HAND = 2;

    private static final int BONE = 0xF1E8D2;

    private Thorns() {}

    /** Crecen y se abren en tres. Mientras crecen siguen su mirada. */
    public static void grow(ServerPlayer p, float damage, float pct) {
        double reach = Work.cfg().thornReach.get() + Work.cfg().thornReachMore.get() * pct;
        HatsuLook.blow(p, ID).reach(reach).charge(pct).lasts((int) Math.ceil(reach / Branch.PACE)).send();
        crack(p.serverLevel(), p.position(), 0.9F);
        new Branch(p, reach, damage).start();
    }

    /** Le salen del cuerpo: pinchan a quien esté pegado y, un rato, a quien lo golpee de cerca. */
    public static void wear(ServerPlayer p, float burst, float prick) {
        Coat coat = new Coat(p, prick);
        HatsuLook.blow(p, ID).reach(Coat.AROUND).lasts(coat.ticks).mode(COAT).send();
        crack(p.serverLevel(), p.position(), 1.2F);
        for (LivingEntity t : Aim.near(p, Coat.AROUND)) {
            if (!p.hasLineOfSight(t) || !t.hurt(p.damageSources().playerAttack(p), burst)) continue;
            pricked(p, t, COAT);
            Vec3 out = t.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            t.push(out.x * 0.7, 0.25, out.z * 0.7);
            t.hurtMarked = true;
        }
        coat.start();
    }

    /** La púa larga, para pelear con ella un rato. Solo se sostiene una. False si no le cabe. */
    public static boolean draw(ServerPlayer p) {
        Lent.drop(p, ID);
        ItemStack bone = new ItemStack(Items.BONE);
        bone.set(DataComponents.ITEM_NAME, Component.translatable("item.myhunterxh.bone_spike"));
        bone.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, 5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(ResourceLocation.fromNamespaceAndPath("myhunterxh", "bone_spike"), 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build());
        if (!Gold.hand(p, Lent.of(bone, ID, p.level().getGameTime() + Work.cfg().thornBladeSeconds.get() * 20L))) return false;
        HatsuLook.blow(p, ID).mode(HAND).send();
        crack(p.serverLevel(), p.position(), 0.7F);
        return true;
    }

    private static void crack(ServerLevel level, Vec3 at, float pitch) { HatsuLook.sparks(ID, () -> HatsuLook.sound(level, at, SoundType.BONE_BLOCK.getBreakSound(), 1.0F, pitch)); }

    /** A quién ha pinchado, para que se vea. */
    private static void pricked(ServerPlayer p, LivingEntity t, int mode) { HatsuLook.blow(p, ID).at(t.getBoundingBox().getCenter()).mode(mode).again().send(); }

    private static void chips(ServerLevel level, Vec3 at, int many, double wide) {
        HatsuLook.sparks(ID, () -> level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), at.x, at.y, at.z, many, wide, wide, wide, 0.02));
    }

    private static final class Branch extends Work {
        private static final double PACE = 1.5, WIDE = 0.45;
        /** Lo que se abren las de los lados, en grados. */
        private static final int OPEN = 25;
        private final double reach;
        private final float damage;
        private final Vec3[] tips = new Vec3[3];
        private final Set<Integer> hit = new HashSet<>();

        Branch(ServerPlayer p, double reach, float damage) {
            super(p);
            this.reach = reach;
            this.damage = damage;
            java.util.Arrays.fill(tips, p.position().add(0, p.getBbHeight() * 0.65, 0));
        }

        @Override
        boolean go() {
            if (gone() || age++ * PACE >= reach) return false;
            boolean any = false;
            for (int i = 0; i < tips.length; i++) {
                if (tips[i] == null) continue;
                Vec3 from = tips[i], way = Vec3.directionFromRotation(p.getXRot(), p.getYRot() + (i - 1) * OPEN);
                HitResult wall = level.clip(new ClipContext(from, from.add(way.scale(PACE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
                Vec3 to = wall.getLocation();
                grow(from, to);
                tips[i] = wall.getType() == HitResult.Type.MISS ? to : null;
                any |= tips[i] != null;
            }
            return any;
        }

        private void grow(Vec3 from, Vec3 to) {
            for (LivingEntity t : Aim.near(level, from, PACE + 2, p)) {
                AABB box = t.getBoundingBox().inflate(WIDE);
                if (!box.contains(from) && box.clip(from, to).isEmpty() || !hit.add(t.getId())) continue;
                if (hit(ID, t, damage)) {
                    Ailment.BLEEDING.add(t);
                    pricked(p, t, 0);
                }
                chips(level, t.getBoundingBox().getCenter(), 10, 0.2);
            }
            HatsuLook.sparks(ID, () -> {
                for (double d = 0; d < 1; d += 0.2) {
                    Vec3 at = from.lerp(to, d);
                    level.sendParticles(Dust.of(BONE, 1.3F), at.x, at.y, at.z, 1, 0.03, 0.03, 0.03, 0);
                }
            });
            chips(level, to, 2, 0.05);
        }
    }

    private static final class Coat extends Work {
        private static final double AROUND = 2.8, CLOSE = 4.5;
        private final float prick;
        private final int ticks = cfg().thornSeconds.get() * 20;
        private int last;

        Coat(ServerPlayer p, float prick) {
            super(p);
            this.prick = prick;
            this.last = p.getLastHurtByMobTimestamp();
        }

        @Override
        boolean go() {
            if (gone() || age++ >= ticks) return false;
            LivingEntity by = p.getLastHurtByMob();
            if (by != null && p.getLastHurtByMobTimestamp() != last) {
                last = p.getLastHurtByMobTimestamp();
                if (by.distanceTo(p) <= CLOSE + by.getBbWidth() / 2 && !Aim.friend(p, by)) {
                    if (hit(ID, by, prick)) {
                        Ailment.BLEEDING.add(by);
                        pricked(p, by, COAT);
                    }
                    chips(level, by.getBoundingBox().getCenter(), 8, 0.2);
                }
            }
            if (age % 4 == 0) HatsuLook.sparks(ID, () -> {
                for (int i = 0; i < 8; i++) {
                    Vec3 out = Vec3.directionFromRotation(-20 + 20 * (i % 3), i * 45 + p.yBodyRot), root = p.position().add(0, 0.5 + 0.35 * (i % 4), 0);
                    for (double d = 0.35; d < 0.9; d += 0.18) level.sendParticles(Dust.of(BONE, 0.7F), root.x + out.x * d, root.y + out.y * d, root.z + out.z * d, 1, 0, 0, 0, 0);
                }
            });
            return true;
        }

        @Override
        public void close() { HatsuLook.over(p, ID, COAT, null); }
    }
}
