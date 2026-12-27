package com.myhunterxh.race.piece;

import com.myhunterxh.items.HuntGrade;
import com.myhunterxh.items.Lore;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Agua de un sitio, en su frasco. Solo sabe usarla la gente del agua. */
public final class WaterItem extends Item {

    private final Water water;

    public WaterItem(Water water, Properties properties) {
        super(properties);
        this.water = water;
    }

    public Water water() { return water; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        HuntGrade.line(stack, tooltip);
        Lore.add(tooltip, Component.translatable("item.myhunterxh.water.desc"));
    }
}
