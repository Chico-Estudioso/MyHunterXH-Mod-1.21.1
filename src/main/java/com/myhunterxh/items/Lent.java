package com.myhunterxh.items;

import com.myhunterxh.MyHunterXH;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Un objeto hecho de aura por un Hatsu: como una {@link ConjuredCopy}, y además no sale de quien lo hizo. Al soltarlo, morir o dejarlo en un cofre, una
 * mesa o un marco se deshace: ni se guarda, ni se vende, ni se pasa a otro, ni sirve para fabricar.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Lent {

    private static final String LENT = "myhunterxh_lent";

    private Lent() {}

    /** {@code made}, prestado hasta ese tick del mundo. {@code by}, el Hatsu del que sale. */
    public static ItemStack of(ItemStack made, String by, long until) {
        ItemStack lent = ConjuredCopy.of(made, until);
        CustomData.update(DataComponents.CUSTOM_DATA, lent, tag -> tag.putString(LENT, by));
        return lent;
    }

    public static boolean is(ItemStack stack) {
        CustomData data = stack.isEmpty() ? null : stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(LENT);
    }

    /** Se deshace lo que lleve encima de ese Hatsu: solo se sostiene uno. */
    public static void drop(ServerPlayer p, String by) {
        p.getInventory().clearOrCountMatchingItems(s -> is(s) && s.get(DataComponents.CUSTOM_DATA).copyTag().getString(LENT).equals(by), -1, p.inventoryMenu.getCraftSlots());
    }

    private static void gone(Entity who, ItemStack what) {
        if (who instanceof ServerPlayer p) p.displayClientMessage(Component.translatable("hatsu.myhunterxh.lent.let_go", what.getHoverName()), true);
    }

    @SubscribeEvent
    public static void onToss(final ItemTossEvent event) {
        if (!is(event.getEntity().getItem())) return;
        gone(event.getPlayer(), event.getEntity().getItem());
        event.setCanceled(true); // ya no está en la mochila: no aparece en ningún sitio
    }

    @SubscribeEvent
    public static void onDrops(final LivingDropsEvent event) { event.getDrops().removeIf(d -> is(d.getItem())); }

    /** Cada tick, y no de vez en cuando: una tolva o un horno no esperan. */
    @SubscribeEvent
    public static void onPlayerTick(final PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        for (Slot slot : p.containerMenu.slots) {
            if (slot.container instanceof Inventory || !is(slot.getItem())) continue;
            gone(p, slot.getItem());
            slot.set(ItemStack.EMPTY);
        }
    }

    @SubscribeEvent
    public static void onEntity(final PlayerInteractEvent.EntityInteractSpecific event) {
        if (!is(event.getItemStack()) || !keeps(event.getTarget())) return;
        event.setCancellationResult(InteractionResult.FAIL);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntity(final PlayerInteractEvent.EntityInteract event) {
        if (!is(event.getItemStack()) || !keeps(event.getTarget())) return;
        event.setCancellationResult(InteractionResult.FAIL);
        event.setCanceled(true);
    }

    /** Los que se quedan con lo que les das. */
    private static boolean keeps(Entity e) { return e instanceof ItemFrame || e instanceof ArmorStand || e instanceof Allay || e instanceof TamableAnimal; }

    @SubscribeEvent
    public static void onBlock(final PlayerInteractEvent.RightClickBlock event) {
        if (is(event.getItemStack()) && event.getLevel().getBlockEntity(event.getPos()) instanceof DecoratedPotBlockEntity) event.setUseBlock(TriState.FALSE);
    }
}
