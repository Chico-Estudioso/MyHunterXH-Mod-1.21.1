package com.myhunterxh.weapon;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.items.Lore;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Un frasco de veneno. Se unta en el arma de la otra mano, o soltándolo encima de ella en la mochila con el clic derecho. */
public class VenomItem extends Item {

    public final Venom venom;

    public VenomItem(Venom venom, Properties properties) {
        super(properties);
        this.venom = venom;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack flask = p.getItemInHand(hand), weapon = p.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!Venoms.takes(weapon)) {
            if (level.isClientSide()) p.displayClientMessage(Component.translatable("venom.myhunterxh.needs_weapon"), true);
            return InteractionResultHolder.fail(flask);
        }
        smear(p, weapon);
        return InteractionResultHolder.sidedSuccess(ItemUtils.createFilledResult(flask, p, new ItemStack(Items.GLASS_BOTTLE)), level.isClientSide());
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack flask, Slot slot, ClickAction action, Player p) {
        if (action != ClickAction.SECONDARY || !slot.allowModification(p) || !Venoms.takes(slot.getItem())) return false;
        smear(p, slot.getItem());
        slot.setChanged();
        flask.shrink(1);
        if (!p.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) p.drop(new ItemStack(Items.GLASS_BOTTLE), false);
        return true;
    }

    private void smear(Player p, ItemStack weapon) {
        Venoms.coat(weapon, venom);
        p.playSound(ModSounds.vanilla("item.honeycomb.wax_on"), 0.8F, 0.7F);
        if (p.level().isClientSide()) return;
        p.level().playSound(p, p.blockPosition(), ModSounds.vanilla("item.honeycomb.wax_on"), SoundSource.PLAYERS, 0.8F, 0.7F);
        p.displayClientMessage(Component.translatable("venom.myhunterxh.smeared", weapon.getHoverName(), venom.label()), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        Lore.add(tooltip, Component.translatable("venom.myhunterxh." + venom.id + ".desc").withStyle(ChatFormatting.GRAY));
        Lore.add(tooltip, Component.translatable("venom.myhunterxh.how", NenConfig.COMMON.venomHits.get()).withStyle(ChatFormatting.DARK_AQUA));
    }
}
