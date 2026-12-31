package com.myhunterxh.client.screen;

import com.myhunterxh.client.ui.NenUI;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;

/** La cara original, antes de pintar la raza, con dos marcas que señalan la fila elegida. */
final class EyeRow {
    static final int WIDTH = 126;

    static void draw(GuiGraphics g, LocalPlayer player, int x, int y, int offset) {
        if (player == null) return;
        NenUI.image(g, player.getSkin().texture(), x + 4, y, 24, 24, 8, 8, 8, 8, 64, 64, 0xFFFFFFFF);
        int row = y + (4 + offset) * 3;
        g.fill(x, row, x + 4, row + 3, NenScreen.GOLD);
        g.fill(x + 28, row, x + 32, row + 3, NenScreen.GOLD);
    }

    static NenScreen.Act button(int x, int y, int offset, Runnable onClick) {
        Component text = Component.translatable("screen.myhunterxh.race.eyes", 5 + offset);
        return new NenScreen.Act(text, x + 36, y + 3, WIDTH - 36, 18, true, onClick);
    }

    static int next(int offset) { return offset == 1 ? -1 : offset + 1; }
}
