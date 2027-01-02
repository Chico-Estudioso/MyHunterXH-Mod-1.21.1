package com.myhunterxh.items;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.mau.MauHits;
import com.myhunterxh.nen.mau.MauSparks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * La pistola de la Mau del Conjurador: cinco balas de aura. Cada una atraviesa a todos los que pille y se para en el primer bloque. Está hecha de aura y prestada
 * ({@link Lent}): se deshace al gastarlas, a su hora o si se suelta.
 */
public class ConjuredNenPistolItem extends Item {

    private static final String TAG_AMMO = "NenAmmo";
    public static final String MAU = "nen_pistol";
    public static final int MAX_AMMO = 5;
    /** Entre una bala y otra. */
    private static final int REST = 6;

    public ConjuredNenPistolItem(Properties properties) {
        super(properties);
    }

    /** Cargada, y prestada hasta que se cumpla su hora. */
    public static ItemStack createLoaded(Level level) {
        ItemStack stack = new ItemStack(ModItems.NEN_PISTOL.get());
        setAmmo(stack, MAX_AMMO);
        return Lent.of(stack, MAU, level.getGameTime() + NenConfig.COMMON.mauPistolTicks.get());
    }

    public static int ammo(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? 0 : data.copyTag().getInt(TAG_AMMO);
    }

    private static void setAmmo(ItemStack stack, int ammo) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
        tag.putInt(TAG_AMMO, ammo);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        int left = ammo(stack);
        if (left <= 0) {
            stack.shrink(1);
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        fire(p);
        p.getCooldowns().addCooldown(this, REST);
        if (--left > 0) {
            setAmmo(stack, left);
            p.displayClientMessage(Component.translatable("item.myhunterxh.nen_pistol.left", left, MAX_AMMO), true);
        } else {
            stack.shrink(1);
            p.displayClientMessage(Component.translatable("item.myhunterxh.nen_pistol.gone"), true);
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    private static void fire(ServerPlayer p) {
        NenConfig c = NenConfig.COMMON;
        ServerLevel level = p.serverLevel();
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(c.mauPistolRange.get()));
        HitResult wall = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 stop = wall.getType() == HitResult.Type.MISS ? end : wall.getLocation();
        HatsuTechnique.asHatsu(MAU, () -> {
            for (LivingEntity e : Aim.row(p, stop, 0.3)) if (MauHits.may(p, e)) MauHits.hit(p, MAU, e, c.mauPistolHit.get());
        });
        Vec3 from = eye.add(0, -0.2, 0).add(p.getLookAngle().scale(0.9));
        MauSparks.line(level, MauSparks.dust(MauSparks.EDGE, 0.5F), from, stop, 0.9);
        MauSparks.burst(level, MauSparks.glow(MauSparks.EDGE, 0.5F), from, 3, 0.05, 0.02);
        MauSparks.burst(level, MauSparks.spark(MauSparks.EDGE, 0.6F), stop, 8, 0.08, 0.15);
        MauSparks.sound(level, from, "entity.firework_rocket.blast", 0.8F, 1.3F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.myhunterxh.nen_pistol.ammo", ammo(stack), MAX_AMMO));
    }
}
