package com.myhunterxh.client.screen;

import com.mojang.math.Axis;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.nombre.ElNombre;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** El cartel de broma que te hace la banda la noche del primer golpe: tu cara, tu firma pintada encima y lo que ofrecen, que es lo que haya en el sofá. */
public class PlotPosterScreen extends NenScreen {

    private static final int W = 176, H = 232, PHOTO_W = 104, PHOTO_H = 88, PHOTO_Y = 44, SCALE = 62;
    private static final int PAPER = 0xFFEFE0B8, AGED = 0xFFD3B77E, INK = 0xFF3A2A1C, RED = 0xFFA32B22, CRAYON = 0xFF2F5D8A, WALL = 0xFF8D7347, SHADE = 0xFF5C4628;

    public PlotPosterScreen() { super(Plot.NOMBRE.tr("poster.title")); }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        int l = left(), t = top(), cx = l + W / 2;
        g.fill(l + 4, t + 4, l + W + 4, t + H + 4, 0x77000000);
        g.fillGradient(l, t, l + W, t + H, PAPER, AGED);
        g.renderOutline(l + 5, t + 5, W - 10, H - 10, INK);
        for (int x : new int[] {l + 9, l + W - 12}) g.fill(x, t + 9, x + 3, t + 12, 0xFF6B6B74); // las chinchetas
        ink(g, this.title, cx, t + 15, Math.min(2.4F, (W - 30) / (float) this.font.width(this.title)), 0, RED);

        int px = cx - PHOTO_W / 2, py = t + PHOTO_Y;
        g.fill(px - 3, py - 3, px + PHOTO_W + 3, py + PHOTO_H + 3, INK);
        g.fillGradient(px, py, px + PHOTO_W, py + PHOTO_H, WALL, SHADE);
        g.enableScissor(px, py, px + PHOTO_W, py + PHOTO_H); // de cintura para arriba
        NenUI.playerIn(g, px, py - 16, px + PHOTO_W, py + PHOTO_H + 44, SCALE, mouseX, mouseY);
        g.disableScissor();

        INenCapability cap = ClientNenData.localPlayer();
        g.pose().pushPose();
        g.pose().translate(0, 0, 400); // por delante de la figura
        if (cap != null) ink(g, Component.literal(ElNombre.sign(cap).glyph), px + PHOTO_W - 6, py + PHOTO_H - 20, 4, -12, 0xFF000000 | cap.auraColor());
        g.pose().popPose();

        int y = lines(g, Plot.NOMBRE.tr("poster.reward"), l + 16, py + PHOTO_H + 12, W - 32, 2, INK) + 5;
        for (int i = 1; i <= 3; i++) {
            Component note = Plot.NOMBRE.tr("poster.note." + i);
            ink(g, note, cx, y, Math.min(1, (W - 26) / (float) this.font.width(note)), i % 2 == 0 ? 2 : -2, CRAYON);
            y += 14;
        }
        drawBackChip(g, cx - backChipWidth(closeLabel()) / 2, t + H - 19, mouseX, mouseY, closeLabel());
        super.render(g, mouseX, mouseY, partial);
    }

    /** Centrado, de ese tamaño y torcido esos grados. */
    private void ink(GuiGraphics g, Component text, int cx, int y, float size, float tilt, int color) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(tilt));
        g.pose().scale(size, size, 1);
        g.drawString(this.font, text, -this.font.width(text) / 2, 0, color, false);
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + (W - backChipWidth(closeLabel())) / 2, top() + H - 19, closeLabel())) {
            onClose();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
}
