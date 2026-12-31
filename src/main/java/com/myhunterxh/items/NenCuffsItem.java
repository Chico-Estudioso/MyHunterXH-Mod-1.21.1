package com.myhunterxh.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Unas esposas que no dejan salir el aura. Se le ponen a quien está sin fuerzas con clic derecho; lo que pasa entonces es cosa de {@link com.myhunterxh.bounty.Pursuit}. */
public class NenCuffsItem extends Item {

    public NenCuffsItem(Properties properties) { super(properties); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) { Lore.add(lines, Component.translatable("item.myhunterxh.nen_cuffs.tooltip")); }
}
