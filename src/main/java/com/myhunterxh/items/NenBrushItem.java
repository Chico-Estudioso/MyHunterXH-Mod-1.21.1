package com.myhunterxh.items;

import com.myhunterxh.letter.Letters;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** El Pincel de Nen: con él se trazan las letras ({@link Letters}). Mirando al suelo se puede escribir además ahí. */
public class NenBrushItem extends Item {

    public NenBrushItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos on = context.getClickedPos();
        // La hierba que tapa el suelo cuenta como el hueco donde se escribe.
        BlockPos at = context.getLevel().getBlockState(on).getCollisionShape(context.getLevel(), on).isEmpty() ? on : context.getClickedFace() == Direction.UP ? on.above() : null;
        if (context.getPlayer() instanceof ServerPlayer p) open(p, at);
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer p) open(p, null);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    private static void open(ServerPlayer p, @Nullable BlockPos ground) {
        if (NenCapabilityProvider.get(p).isNenUnlocked()) Letters.open(p, ground);
        else p.displayClientMessage(Component.translatable("letter.myhunterxh.why.no_nen"), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) { Lore.add(lines, Component.translatable("item.myhunterxh.nen_brush.tooltip")); }
}
