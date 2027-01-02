package com.myhunterxh.items;

import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;


/** El muñeco de papel de Kalluto: se lleva encima un día entero sin que se moje ({@code mentor/meet/KallutoErrand}). Cuando ya no hace falta, se deshace solo. */
public class PaperDollItem extends DescribedItem {

    /** Cada cuántos ticks mira si sigue haciendo falta. */
    private static final int LOOK = 40;

    public PaperDollItem(Properties properties) { super(() -> Component.translatable("item.myhunterxh.paper_doll.desc"), properties); }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (holder instanceof ServerPlayer p && p.tickCount % LOOK == 0 && !p.isCreative() && NenCapabilityProvider.get(p).meet().doll() < 0) stack.setCount(0);
    }
}
