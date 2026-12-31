package com.myhunterxh.items;

import com.myhunterxh.client.ClientScreenOpener;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.Tutorial;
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

/**
 * La Solicitud del Examen: lo que se lleva encima quien empieza. Al abrirla salen las primeras misiones y la brújula hacia el Examinador. Al aprobar se
 * entrega, y esa misma lista sigue en el Teléfono, en Misiones.
 */
public class ExamSheetItem extends Item {

    public ExamSheetItem(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide()) ClientScreenOpener.openMissions();
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.myhunterxh.exam_sheet.use"));
        Lore.add(tooltip, Component.translatable("item.myhunterxh.exam_sheet.desc"));
    }

    /** Se la da a quien ya tiene personaje y no es Cazador. Una vez: si la pierde, se hace otra con papel y una pluma. */
    public static void grant(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!cap.isCharacterCreated() || cap.isExamCompleted() || cap.isNenUnlocked()) return;
        if (Tutorial.once(p, "exam_sheet", "tutorial.myhunterxh.exam_sheet")) p.getInventory().placeItemBackInInventory(new ItemStack(ModItems.EXAM_SHEET.get()));
    }

    /** Ya es Cazador: entrega las que lleve. */
    public static void collect(ServerPlayer p) {
        int had = p.getInventory().clearOrCountMatchingItems(s -> s.is(ModItems.EXAM_SHEET.get()), -1, p.inventoryMenu.getCraftSlots());
        if (had > 0) p.sendSystemMessage(Component.translatable("item.myhunterxh.exam_sheet.handed"));
    }
}
