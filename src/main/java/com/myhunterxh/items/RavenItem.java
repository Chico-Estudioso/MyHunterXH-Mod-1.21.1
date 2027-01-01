package com.myhunterxh.items;

import com.myhunterxh.network.OpenTalePacket;
import com.myhunterxh.village.tale.Tales;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Lo que lleva alguien de la aldea de los humanos: la pluma, que señala la entrada, y el medallón de quien manda, que además enseña a los suyos. No se gastan. */
public class RavenItem extends Item {

    private final boolean chief;

    public RavenItem(boolean chief, Properties properties) {
        super(properties);
        this.chief = chief;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p) {
            if (chief && !p.isShiftKeyDown()) PacketDistributor.sendToPlayer(p, new OpenTalePacket("people"));
            else Tales.point(p);
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Lore.add(tooltip, Component.translatable(getDescriptionId() + ".tooltip"));
    }
}
