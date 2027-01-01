package com.myhunterxh.items;

import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.fase.LongNight;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Un trapo con tu olor. La noche en que te cazan, quien te busca irá primero adonde lo dejes ({@link LongNight}). Fuera de esa noche no sirve. */
public class ScentedRagItem extends Item {

    public ScentedRagItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(held);
        if (!(Plots.of(p) instanceof LongNight night)) {
            p.displayClientMessage(Component.translatable("item.myhunterxh.scented_rag.not_now"), true);
            return InteractionResultHolder.fail(held);
        }
        if (!night.drop(p)) return InteractionResultHolder.fail(held);
        held.shrink(1);
        p.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.success(held);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) { Lore.add(lines, Component.translatable("item.myhunterxh.scented_rag.tooltip")); }
}
