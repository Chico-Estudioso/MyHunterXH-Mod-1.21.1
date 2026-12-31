package com.myhunterxh.client.dev;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.screen.NenScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Todos los objetos del mod en casillas de inventario, como los pinta el juego. Solo para la foto de la CI. */
final class IconWall extends NenScreen {

    private static final int CELL = 18, COLS = 26, ROWS = 14;

    private final List<ItemStack> items;

    IconWall(int page) {
        super(Component.empty());
        this.items = BuiltInRegistries.ITEM.stream().filter(i -> BuiltInRegistries.ITEM.getKey(i).getNamespace().equals(MyHunterXH.MOD_ID))
                .skip((long) page * COLS * ROWS).limit(COLS * ROWS).map(ItemStack::new).toList();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        int left = (this.width - COLS * CELL) / 2, top = (this.height - ROWS * CELL) / 2;
        for (int i = 0; i < this.items.size(); i++) {
            int x = left + i % COLS * CELL, y = top + i / COLS * CELL;
            g.fill(x, y, x + CELL - 1, y + CELL - 1, 0xFF8B8B8B);
            g.renderItem(this.items.get(i), x, y);
        }
        super.render(g, mouseX, mouseY, partial);
    }
}
