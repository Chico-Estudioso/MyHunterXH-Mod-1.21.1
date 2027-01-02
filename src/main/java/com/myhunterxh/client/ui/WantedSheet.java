package com.myhunterxh.client.ui;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.bounty.Look;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * El cartel de «Se busca» que pintó el autor: el papel en el idioma del juego, el retrato encima y, entre las dos estrellas, lo que se paga de verdad, con
 * cifras como las suyas. Las imágenes salen de {@code art_templates/bounty/carteles.py}, y los sitios de aquí son los mismos que los de allí.
 */
public final class WantedSheet {

    /** El papel, y el retrato dentro del papel. */
    private static final int W = 300, H = 450, PHOTO_X = 52, PHOTO_Y = 142, PHOTO_W = 196, PHOTO_H = 186;
    /** La cabeza, dentro del retrato. */
    private static final int HEAD_X = 50, HEAD_Y = 2, HEAD = 95;
    /** El hueco de la cifra, y lo más ancha que puede ser cada casilla: las cortas no se estiran más que en los del autor. */
    private static final float SUM_X = 56, SUM_Y = 374.5F, SUM_W = 188, SUM_H = 52.5F, WIDEST = 5.4F;
    /** La tira de las cifras: cada una en un hueco de ROOM casillas de ancho por TALL de alto. */
    private static final String GLYPHS = "0123456789.,J";
    private static final int CELL = 6, ROOM = 8, TALL = 12;
    private static final ResourceLocation FIGURES = MyHunterXH.id("textures/gui/bounty/figures.png");

    private WantedSheet() {}

    /** Lo alto que es un cartel de este ancho. */
    public static int tall(int w) { return w * H / W; }

    /**
     * El cartel entero, con su sombra.
     *
     * @param portrait el retrato, o -1 para el que no tiene a nadie
     * @param tint     blanco, o un gris para el que no se puede coger
     */
    public static void draw(GuiGraphics g, int x, int y, int w, int portrait, int jenny, int tint) {
        g.fill(x + 2, y + 2, x + w + 2, y + tall(w) + 2, 0x66000000);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(w / (float) W, w / (float) W, 1);
        NenUI.image(g, MyHunterXH.id("textures/gui/bounty/sheet_" + (spanish() ? "es" : "en") + ".png"), 0, 0, W, H, 0, 0, W, H, W, H, tint);
        if (portrait >= 0) NenUI.image(g, face(portrait), PHOTO_X, PHOTO_Y, PHOTO_W, PHOTO_H, 0, 0, PHOTO_W, PHOTO_H, PHOTO_W, PHOTO_H, tint);
        sum(g, money(jenny) + "J", tint);
        g.pose().popPose();
    }

    /** Dónde cae el retrato de un cartel de este ancho: por arriba y de alto. */
    public static int photoY(int w) { return PHOTO_Y * w / W; }
    public static int photoH(int w) { return PHOTO_H * w / W; }

    private static ResourceLocation face(int portrait) { return MyHunterXH.id("textures/gui/bounty/face_" + portrait + ".png"); }

    /** Solo la cabeza del retrato, en un cuadrado. */
    public static void head(GuiGraphics g, int portrait, int x, int y, int size) {
        NenUI.image(g, face(portrait), x, y, size, size, HEAD_X, HEAD_Y, HEAD, HEAD, PHOTO_W, PHOTO_H, 0xFFFFFFFF);
    }

    /** Una de las seis ropas sin nadie dentro, del color del cartel: una skin de 64x64. */
    public static ResourceLocation outfit(Look.Outfit outfit) { return MyHunterXH.id("textures/gui/bounty/outfit_" + outfit.id() + ".png"); }

    // ── La cifra ──────────────────────────────────────────────────────────────

    /** En qué idioma está el papel lo dice el propio idioma: es un dibujo, no un texto. */
    private static boolean spanish() { return Bounties.tr("sheet").getString().equals("es"); }

    private static String money(int jenny) { return String.format(java.util.Locale.ROOT, "%,d", jenny).replace(',', spanish() ? '.' : ','); }

    private static int wide(char c) { return c == '.' || c == ',' ? 2 : c == '1' ? 5 : 7; }

    /** De estrella a estrella, como en los del autor: cuantas más cifras, más estrechas. La J va un poco aparte. */
    private static void sum(GuiGraphics g, String text, int tint) {
        int cells = 2;
        for (char c : text.toCharArray()) cells += wide(c) + 1;
        float each = Math.min(WIDEST, SUM_W / (cells - 1));
        g.pose().pushPose();
        g.pose().translate(SUM_X + (SUM_W - (cells - 1) * each) / 2, SUM_Y, 0);
        g.pose().scale(each / CELL, SUM_H / TALL / CELL, 1);
        int at = 0;
        for (char c : text.toCharArray()) {
            if (c == 'J') at += 2;
            NenUI.image(g, FIGURES, at * CELL, 0, wide(c) * CELL, TALL * CELL, GLYPHS.indexOf(c) * ROOM * CELL, 0, wide(c) * CELL, TALL * CELL, GLYPHS.length() * ROOM * CELL, TALL * CELL, tint);
            at += wide(c) + 1;
        }
        g.pose().popPose();
    }
}
