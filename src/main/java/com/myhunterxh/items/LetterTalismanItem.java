package com.myhunterxh.items;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.letter.Ink;
import com.myhunterxh.shu.ShuTouch;
import net.minecraft.ChatFormatting;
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

/** Una letra escrita en un papel. Con clic derecho se pega al arma que se lleva en la otra mano, y los tres golpes cargados siguientes hacen lo que diga. */
public class LetterTalismanItem extends Item {

    public LetterTalismanItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand), weapon = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        Ink ink = Ink.on(held);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.success(held);
        String why = ink == null ? "faded" : !ShuTouch.suits(weapon) ? "no_weapon" : Ink.on(weapon) instanceof Ink on && on.glyph() == ink.glyph() && on.left() >= charges() && on.note() >= ink.note() ? "same" : null;
        if (why != null) {
            p.displayClientMessage(Component.translatable("letter.myhunterxh.why." + why), true);
            return InteractionResultHolder.fail(held);
        }
        new Ink(ink.glyph(), ink.note(), charges()).write(weapon);
        held.consume(1, p);
        p.getCooldowns().addCooldown(this, NenConfig.COMMON.letterTalismanRest.get());
        level.playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.2F);
        p.displayClientMessage(Component.translatable("letter.myhunterxh.stuck", Component.translatable(ink.glyph().key()), weapon.getHoverName(), charges()), true);
        return InteractionResultHolder.success(held);
    }

    private static int charges() { return NenConfig.COMMON.letterCharges.get(); }

    @Override
    public Component getName(ItemStack stack) {
        Ink ink = Ink.on(stack);
        return ink == null ? super.getName(stack) : Component.translatable("item.myhunterxh.letter_talisman.of", Component.translatable(ink.glyph().key()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Ink ink = Ink.on(stack);
        if (ink != null) {
            lines.add(Component.translatable("letter.myhunterxh.note", ink.note()).withStyle(ChatFormatting.GOLD));
            Lore.add(lines, Component.translatable(ink.glyph().key() + ".weapon"));
        }
        Lore.add(lines, Component.translatable("item.myhunterxh.letter_talisman.tooltip"));
    }
}
