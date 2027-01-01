package com.myhunterxh.items;

import com.myhunterxh.letter.Ink;
import com.myhunterxh.letter.Sealing;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

import java.util.List;

/** El pergamino de guardar ({@link Sealing}). Con clic derecho en un cofre se lleva lo que hay; en otro, lo deja. */
public class StorageScrollItem extends Item {

    private static final int SHOWN = 5;

    public StorageScrollItem(Properties properties) { super(properties); }

    /** Antes de que el cofre se abra. Agachado no hace nada. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isSecondaryUseActive() || Ink.on(stack) == null) return InteractionResult.PASS;
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof RandomizableContainerBlockEntity)) return InteractionResult.PASS;
        if (!(player instanceof ServerPlayer p) || !(context.getLevel() instanceof ServerLevel)) return InteractionResult.SUCCESS;
        Sealing.use(p, stack, context.getClickedPos());
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("letter.myhunterxh.store." + (Sealing.isFull(held) ? "how_out" : "how_in")), true);
        return InteractionResultHolder.pass(held);
    }

    // ── Que no se pierda nada ─────────────────────────────────────────────────

    /** Ni en una caja de shulker, ni en un saco, ni dentro de otro pergamino. */
    @Override
    public boolean canFitInsideContainerItems() { return false; }

    /** En el suelo, lleno, no desaparece con el tiempo. */
    @Override
    public int getEntityLifespan(ItemStack stack, Level level) { return Sealing.isFull(stack) ? Integer.MAX_VALUE : super.getEntityLifespan(stack, level); }

    /** Si algo lo rompe en el suelo, suelta lo que llevaba. */
    @Override
    public void onDestroyed(ItemEntity entity) {
        ItemContainerContents held = entity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        if (held != null) ItemUtils.onContainerDestroyed(entity, held.nonEmptyItemsCopy());
    }

    // ── Lo que se ve ──────────────────────────────────────────────────────────

    @Override
    public boolean isFoil(ItemStack stack) { return Sealing.isFull(stack); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Ink ink = Ink.on(stack);
        if (ink != null) lines.add(Component.translatable("letter.myhunterxh.store.size", Sealing.rows(ink.note()) * Sealing.ROW, ink.note()).withStyle(ChatFormatting.GOLD));
        List<ItemStack> inside = Sealing.inside(stack);
        for (int i = 0; i < Math.min(SHOWN, inside.size()); i++) lines.add(Component.literal(" ").append(inside.get(i).getHoverName()).append(" x" + inside.get(i).getCount()).withStyle(ChatFormatting.GRAY));
        if (inside.size() > SHOWN) lines.add(Component.translatable("letter.myhunterxh.store.more", inside.size() - SHOWN).withStyle(ChatFormatting.DARK_GRAY));
        Lore.add(lines, Component.translatable("item.myhunterxh.storage_scroll.tooltip"));
        if (ink != null && ink.isPerfect()) lines.add(Component.translatable("letter.myhunterxh.keeps").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
