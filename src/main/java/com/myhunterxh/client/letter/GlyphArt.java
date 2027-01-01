package com.myhunterxh.client.letter;

import com.myhunterxh.letter.Glyph;
import com.myhunterxh.letter.TraceGame;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Las letras en pantalla, con trazo de pincel: entra fino, se carga y sale en punta. Salen de los mismos puntos con los que se juzgan. */
public final class GlyphArt {

    /** Partes en que se divide el lado del dibujo: los cuadros van por debajo del píxel. */
    private static final int FINE = 256;
    /** Lo mismo para lo que pinta quien juega, por píxel. */
    private static final int SUB = 4;

    private GlyphArt() {}

    /** Entera. {@code thick}, el grueso del trazo sobre el lado. Solo colores opacos: las pinceladas se pisan. */
    public static void draw(GuiGraphics g, Glyph glyph, float x, float y, float size, int color, float thick) { draw(g, glyph, x, y, size, color, thick, 1); }

    /** Hasta esa parte, en el orden en que se escribe. */
    public static void draw(GuiGraphics g, Glyph glyph, float x, float y, float size, int color, float thick, float part) {
        double left = glyph.length() * part;
        for (int s = 0; s < glyph.strokes() && left > 0; s++) {
            double[][] line = glyph.stroke(s);
            int upTo = Math.min(line.length, (int) Math.ceil(left / Glyph.GAP) + 1);
            stroke(g, line, x, y, size, color, thick, 0, upTo);
            left -= (line.length - 1) * Glyph.GAP;
        }
    }

    /** Un trozo de un trazo, del punto {@code from} al {@code to} sin contarlo. */
    public static void stroke(GuiGraphics g, double[][] line, float x, float y, float size, int color, float thick, int from, int to) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / FINE, size / FINE, 1);
        g.drawManaged(() -> {
            for (int i = from; i < to; i++) dab(g, line[i][0] * FINE, line[i][1] * FINE, thick * FINE * press(i / (double) (line.length - 1)), color);
        });
        g.pose().popPose();
    }

    /** Lo que ha pintado quien juega, con la esquina del recuadro en (x, y). Lo que se ha salido queda de otro color. */
    public static void ink(GuiGraphics g, TraceGame game, int x, int y, double wide, int good, int off, int bad) {
        List<double[]> ink = game.ink();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(1.0F / SUB, 1.0F / SUB, 1);
        g.drawManaged(() -> {
            for (int i = 0; i < ink.size(); i++) {
                double[] to = ink.get(i), from = i > 0 && ink.get(i - 1)[2] == to[2] ? ink.get(i - 1) : to;
                int steps = Math.max(1, (int) Math.ceil(Math.hypot(to[0] - from[0], to[1] - from[1]) / 1.5));
                int color = to[3] < 3.5 ? good : to[3] < 7 ? off : bad;
                for (int k = 1; k <= steps; k++) dab(g, (from[0] + (to[0] - from[0]) * k / steps) * SUB, (from[1] + (to[1] - from[1]) * k / steps) * SUB, wide * SUB, color);
            }
        });
        g.pose().popPose();
    }

    private static double press(double t) { return (0.62 + 0.38 * Math.min(1, t * 5)) * (1 - 0.55 * Math.max(0, t - 0.72) / 0.28); }

    /** Una pincelada casi redonda. */
    private static void dab(GuiGraphics g, double cx, double cy, double wide, int color) {
        int x = (int) Math.round(cx), y = (int) Math.round(cy), r = Math.max(1, (int) Math.round(wide / 2)), in = Math.max(1, r / 3);
        g.fill(x - r, y - r + in, x + r, y + r - in, color);
        g.fill(x - r + in, y - r, x + r - in, y + r, color);
    }
}
