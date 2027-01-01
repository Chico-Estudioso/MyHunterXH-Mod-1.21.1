package com.myhunterxh.client.hud;

import com.myhunterxh.client.ui.NenUI;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Una casilla de la barra de quien pelea con otro cuerpo: su dibujo, su número, lo que le falta y lo que lleva cargado. */
public final class SkillCell {

    public static final int SIDE = 22, GAP = 4;
    /** Lo ancho que es lo que queda, en el sitio de la barra de experiencia. */
    public static final int WIDE = 182;

    private SkillCell() {}

    /**
     * @param edge     el color de su marco
     * @param lit      con un brillo de ese color detrás del dibujo
     * @param locked   lo que pone si aún no está abierta, o null
     * @param rest     ticks de recarga que le faltan, y {@code restPart} qué parte son
     * @param held     cuánto lleva cargada, de 0 a 1
     * @param open     cuánto le queda si sigue abierta: otra pulsación hace algo
     * @param clock    ticks, para parpadear
     */
    public static void draw(GuiGraphics g, Font font, ResourceLocation icon, int x, int y, int slot, int edge, boolean lit, @Nullable String locked, int rest, float restPart,
                            float held, float open, int clock) {
        g.fill(x, y, x + SIDE, y + SIDE, 0xCC0B0B12);
        if (locked == null && lit) g.fillGradient(x + 1, y + 1, x + SIDE - 1, y + SIDE - 1, NenUI.withAlpha(edge, 18), NenUI.withAlpha(edge, 70));
        NenUI.image(g, icon, x + 3, y + 3, 16, 16, 0, 0, 16, 16, 16, 16, 0xFFFFFFFF);
        if (locked != null) {
            g.fill(x, y, x + SIDE, y + SIDE, 0xC4000000);
            g.drawString(font, locked, x + SIDE / 2 - font.width(locked) / 2, y + 7, 0xFF8A8698, true);
        } else if (rest > 0) {
            g.fill(x + 1, y + 1, x + SIDE - 1, y + 1 + Math.round((SIDE - 2) * restPart), 0xB8000000);
            String secs = String.valueOf((rest + 19) / 20);
            g.drawString(font, secs, x + SIDE / 2 - font.width(secs) / 2, y + 7, 0xFFFFFFFF, true);
        }
        g.renderOutline(x, y, SIDE, SIDE, rest > 0 || locked != null ? 0xFF44444E : edge);
        if (held > 0) {
            int h = Math.round((SIDE - 2) * held);
            g.fill(x + 1, y + SIDE - 1 - h, x + SIDE - 1, y + SIDE - 1, 0x88FFD23C);
            g.renderOutline(x, y, SIDE, SIDE, held >= 1 ? 0xFFFFFFFF : NenUI.GOLD);
        } else if (open > 0) {
            int h = Math.round((SIDE - 2) * Math.min(1, open));
            g.fill(x + 1, y + SIDE - 1 - h, x + 3, y + SIDE - 1, 0xFFFFFFFF);
            g.renderOutline(x, y, SIDE, SIDE, clock / 4 % 2 == 0 ? 0xFFFFFFFF : edge);
        }
        g.drawString(font, String.valueOf(slot + 1), x + 2, y + 1, locked == null ? NenUI.GOLD : 0xFF555566, true);
    }

    /** Lo que queda, en el sitio de la barra de experiencia, con los segundos encima. */
    public static void left(GuiGraphics g, Font font, int ticks, float part, int fill) {
        int x = (g.guiWidth() - WIDE) / 2, y = g.guiHeight() - 29;
        g.fill(x - 1, y - 1, x + WIDE + 1, y + 5, 0xCC0B0B12);
        g.fill(x, y, x + Math.round(WIDE * part), y + 4, fill);
        g.fill(x, y, x + Math.round(WIDE * part), y + 1, NenUI.lerp(fill, 0xFFFFFFFF, 0.5F));
        String secs = String.valueOf((ticks + 19) / 20);
        g.drawString(font, secs, (g.guiWidth() - font.width(secs)) / 2, y - 10, 0xFFFFFFFF, true);
    }
}
