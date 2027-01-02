package com.myhunterxh.client.ui;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.mau.MauTechnique;
import net.minecraft.client.gui.GuiGraphics;

/** Los iconos de las Maus: {@code textures/gui/mau/<id>.png}, que salen de {@code art_templates/maus/iconos.py}. */
public final class MauIcons {

    private MauIcons() {}

    public static void draw(GuiGraphics g, MauTechnique mau, int x, int y, int size, int tint) {
        NenUI.image(g, MyHunterXH.id("textures/gui/mau/" + mau.id() + ".png"), x, y, size, size, 0, 0, size, size, size, size, tint);
    }
}
