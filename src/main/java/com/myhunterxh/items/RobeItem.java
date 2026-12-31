package com.myhunterxh.items;

import com.myhunterxh.robe.Robes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Una túnica sin pintar. Usarla abre el taller; se gasta, y se pone, al guardarla para siempre. Ver {@link Robes#save}. */
public class RobeItem extends DescribedItem {

    public RobeItem(Properties properties) {
        super(() -> Component.translatable("item.myhunterxh.hunter_robe.desc"), properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p) Robes.open(p);
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
}
