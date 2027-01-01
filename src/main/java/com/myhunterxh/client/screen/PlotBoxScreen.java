package com.myhunterxh.client.screen;

import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que hay en la caja: un nombre, una foto de dos que se ríen y una carta. Al cerrarla, hay que decidir qué se le dice. */
public class PlotBoxScreen extends NenScreen {

    private static final int W = 460, H = 252, PHOTO_W = 132, PHOTO_H = 124;
    private static final int WOOD = 0xFF3A2A1C, VELVET = 0xFF5A1F28, PAPER = 0xFFE9DEC4, INK = 0xFF2E2418, FADED = 0xFF7A6A50, SKY = 0xFFBFAE8A, GROUND = 0xFF6B543A, TICKET = 0xFFF3ECD8;

    private final GuiActor left = new GuiActor().greets("greet"), right = new GuiActor().greets("talk_left");
    private boolean sent;

    public PlotBoxScreen() { super(Plot.CAJA.tr("5.box")); }

    private int l() { return (this.width - W) / 2; }
    private int t() { return (this.height - H) / 2; }

    /** La cierre como la cierre, ya la ha leído. */
    @Override
    public void removed() {
        super.removed();
        if (!sent && this.minecraft != null && this.minecraft.getConnection() != null) PacketDistributor.sendToServer(new PhoneActionPacket("plot:read"));
        sent = true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        int l = l(), t = t();
        frame(g, l, t, W, H, this.title, closeLabel(), mouseX, mouseY);
        g.fill(l + 6, t + HEAD, l + W - 6, t + H - 6, WOOD);
        g.fill(l + 12, t + HEAD + 6, l + W - 12, t + H - 12, VELVET);
        photo(g, l + 24, t + HEAD + 16);
        name(g, l + 24, t + HEAD + PHOTO_H + 32);
        letter(g, l + PHOTO_W + 42, t + HEAD + 14, W - PHOTO_W - 66, H - HEAD - 38);
        super.render(g, mouseX, mouseY, partial);
    }

    private void photo(GuiGraphics g, int x, int y) {
        g.fill(x + 2, y + 2, x + PHOTO_W + 2, y + PHOTO_H + 2, 0x66000000);
        g.fill(x, y, x + PHOTO_W, y + PHOTO_H, PAPER);
        int x0 = x + 7, y0 = y + 7, x1 = x + PHOTO_W - 7, y1 = y + PHOTO_H - 20;
        g.fillGradient(x0, y0, x1, y1 - 14, SKY, 0xFF9A8460);
        g.fill(x0, y1 - 14, x1, y1, GROUND);
        // Detrás, la puerta de una tumba; delante, los dos.
        g.fill(x0 + 42, y0 + 20, x1 - 42, y1 - 14, 0xFF7A684A);
        g.fill(x0 + 50, y0 + 30, x1 - 50, y1 - 14, 0xFF2A2018);
        left.render(g, Cast.OSVALDO.actor(), x0 + 6, y0 + 8, x0 + 60, y1 - 4, x0 + 90, y0 + 40);
        right.render(g, Cast.SIMON.actor(), x1 - 60, y0 + 8, x1 - 6, y1 - 4, x1 - 90, y0 + 40);
        NenUI.fitText(g, this.font, Plot.CAJA.tr("5.box.photo"), x + 7, y + PHOTO_H - 14, PHOTO_W - 14, FADED);
    }

    private void name(GuiGraphics g, int x, int y) {
        g.fill(x + 2, y + 2, x + PHOTO_W + 2, y + 24, 0x66000000);
        g.fill(x, y, x + PHOTO_W, y + 22, TICKET);
        Component who = Plot.CAJA.tr("simon");
        g.drawString(this.font, who, x + (PHOTO_W - this.font.width(who)) / 2, y + 7, INK, false);
    }

    private void letter(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x66000000);
        g.fill(x, y, x + w, y + h, PAPER);
        int ly = y + 9;
        for (int i = 1; i <= 5; i++) ly = lines(g, Plot.CAJA.tr("5.box.letter." + i), x + 9, ly, w - 18, 6, i == 5 ? FADED : INK) + 5;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, l() + 6, t() + 3, closeLabel())) {
            onClose();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
}
