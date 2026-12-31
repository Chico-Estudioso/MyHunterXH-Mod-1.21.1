package com.myhunterxh.items;

import com.myhunterxh.company.Clan;
import com.myhunterxh.company.Clans;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** El plano de la Prensa: se lo queda el clan de quien lo use, y desde entonces puede levantar la suya. */
public class PressBlueprintItem extends Item {

    public PressBlueprintItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(stack);
        Clans clans = Clans.of(p.server);
        Clan clan = clans.owned(p);
        String said = clan == null ? "none" : clan.hasPress ? "had" : "learned";
        p.displayClientMessage(Component.translatable("item.myhunterxh.press_blueprint." + said), true);
        if (!said.equals("learned")) return InteractionResultHolder.fail(stack);
        clan.hasPress = true;
        clans.setDirty();
        stack.consume(1, p);
        level.playSound(null, p.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.0F, 0.9F);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) { Lore.add(lines, Component.translatable("item.myhunterxh.press_blueprint.tooltip")); }
}
