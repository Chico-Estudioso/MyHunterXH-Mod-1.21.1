package com.myhunterxh.race;

import com.myhunterxh.hunt.Grade;
import com.myhunterxh.items.HuntGrade;
import com.myhunterxh.items.Lore;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.gift.Taste;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

/** Un trozo de carne de alguien. Solo se la come un caníbal; a los demás ni se les pasa por la cabeza. */
public final class FleshItem extends Item {

    private static final String FROM = "MobId";

    private final Flesh kind;

    public FleshItem(Flesh kind, Properties properties) {
        super(properties.food(new FoodProperties.Builder()
                .nutrition(kind == Flesh.MONSTER ? 5 : kind == Flesh.PERSON ? 7 : 9)
                .saturationModifier(kind == Flesh.MONSTER ? 0.5F : 0.8F).build()));
        this.kind = kind;
    }

    public Flesh kind() { return kind; }

    static void setFrom(ItemStack stack, String who) { CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(FROM, who)); }

    /** De quién era, por su nombre de registro, o "". */
    public static String from(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? "" : data.copyTag().getString(FROM);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        if (Races.of(p) == Race.CANIBAL) return super.use(level, p, hand);
        if (level.isClientSide()) p.displayClientMessage(Component.translatable("race.myhunterxh.not_yours"), true);
        return InteractionResultHolder.fail(p.getItemInHand(hand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity who) {
        String from = from(stack);
        Grade grade = HuntGrade.of(stack);
        ItemStack left = super.finishUsingItem(stack, level, who);
        if (!level.isClientSide() && who instanceof Player p) {
            p.heal((float) (p.getMaxHealth() * kind.heal()));
            if (!from.isEmpty()) NenCapabilityProvider.get(p).race().taste(from);
            Taste.eat(p, from, kind, grade);
        }
        return left;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String from = from(stack);
        if (!from.isEmpty()) tooltip.add(Component.translatable("race.myhunterxh.flesh.from", Flesh.nameOf(from)).withStyle(ChatFormatting.DARK_RED));
        HuntGrade.line(stack, tooltip);
        int seconds = Taste.ticks(HuntGrade.of(stack)) / 20;
        tooltip.add(Component.translatable("race.myhunterxh.taste.line", Taste.of(from, kind).text(), String.format("%d:%02d", seconds / 60, seconds % 60)).withStyle(ChatFormatting.GOLD));
        Lore.add(tooltip, Component.translatable(getDescriptionId() + ".desc"));
    }
}
