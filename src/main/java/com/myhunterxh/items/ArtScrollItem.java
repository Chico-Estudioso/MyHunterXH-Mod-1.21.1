package com.myhunterxh.items;

import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.letter.Ink;
import com.myhunterxh.letter.Written;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** El pergamino de técnica ({@link Written}): un Hatsu ya pagado, para quien lo abra. */
public class ArtScrollItem extends Item {

    public ArtScrollItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(held);
        return Written.use(p, held) ? InteractionResultHolder.success(held) : InteractionResultHolder.fail(held);
    }

    @Override
    public Component getName(ItemStack stack) {
        HatsuTechnique tech = tech(stack);
        return tech == null ? super.getName(stack) : Component.translatable("item.myhunterxh.art_scroll.of", Component.translatable(tech.nameKey()));
    }

    /** La que lleva escrita, o null. */
    private static @Nullable HatsuTechnique tech(ItemStack stack) { return Written.Spell.on(stack) instanceof Written.Spell s ? Written.writable(s.technique()) : null; }

    @Override
    public boolean isFoil(ItemStack stack) { return Written.Spell.on(stack) instanceof Written.Spell s && s.full(); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Written.Spell spell = Written.Spell.on(stack);
        HatsuTechnique tech = tech(stack);
        if (spell != null && tech != null) {
            lines.add(Component.translatable("letter.myhunterxh.art.by", spell.by(), spell.note()).withStyle(ChatFormatting.GOLD));
            lines.add(Component.translatable("letter.myhunterxh.art.rank", tech.rank().getMinHunterRank().getDisplayName()).withStyle(ChatFormatting.GRAY));
            if (!spell.full()) lines.add(Component.translatable("letter.myhunterxh.art.empty").withStyle(ChatFormatting.RED));
        }
        Lore.add(lines, Component.translatable("item.myhunterxh.art_scroll.tooltip"));
        if (Ink.on(stack) instanceof Ink ink && ink.isPerfect()) lines.add(Component.translatable("letter.myhunterxh.keeps").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
