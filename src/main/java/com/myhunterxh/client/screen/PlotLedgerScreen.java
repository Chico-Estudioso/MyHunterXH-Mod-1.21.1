package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.clinic.Ill;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import com.myhunterxh.plot.cuenta.Ledger;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** La libreta abierta: a la izquierda, lo que contaron los que se curaron; a la derecha, los que han caído hoy. Se unen de dos en dos, y la raya solo se queda si es lo mismo. */
public class PlotLedgerScreen extends NenScreen {

    private static final int W = 440, H = 250, PAGE_W = 236, NAME_W = 132, ROW = 36, GAP = 48, MISSED = 700;
    private static final int PAPER = 0xFFE9DEC4, EDGES = 0xFFC8B48C, INK = 0xFF2E2418, FADED = 0xFF7A6A50, RED = 0xFFA32B22, DONE = 0xFF4E7A4A;

    private int picked = -1, wrong = -1;
    private long wrongAt;

    public PlotLedgerScreen() { super(Plot.CUENTA.tr("3.ledger")); }

    private int l() { return (this.width - W) / 2; }
    private int t() { return (this.height - H) / 2; }
    private int rowY(int i) { return t() + 46 + i * ROW; }
    private int leftX() { return l() + 12; }
    private int rightX() { return leftX() + PAGE_W + GAP; }

    private static int note(String key) {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? 0 : Plot.CUENTA.state(cap).note(key);
    }

    /** Con todos unidos, lo que sigue lo cuenta Leorio. */
    @Override
    public void tick() {
        super.tick();
        if (Ledger.isWhole(note(LaMismaCuenta.STEP))) onClose();
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        int l = l(), t = t(), pairs = note(LaMismaCuenta.STEP), seed = note(LaMismaCuenta.SEED);
        frame(g, l, t, W, H, this.title, closeLabel(), mouseX, mouseY);
        g.fill(l + 6, t + HEAD, l + W - 6, t + H - 6, PAPER);
        g.fill(leftX() + PAGE_W + GAP / 2, t + HEAD, leftX() + PAGE_W + GAP / 2 + 1, t + H - 6, EDGES);
        NenUI.fitText(g, this.font, Plot.CUENTA.tr("3.ledger.was"), leftX(), t + HEAD + 7, PAGE_W, FADED);
        NenUI.fitText(g, this.font, Plot.CUENTA.tr("3.ledger.now"), rightX(), t + HEAD + 7, NAME_W, FADED);
        List<Ill> right = Ledger.right(seed);
        for (int i = 0; i < Ledger.ROWS; i++) {
            boolean done = Ledger.has(pairs, i), hover = !done && hit(mouseX, mouseY, leftX(), rowY(i), PAGE_W, ROW - 4);
            g.fill(leftX(), rowY(i), leftX() + PAGE_W, rowY(i) + ROW - 4, i == picked ? 0xFFF6EBC8 : hover ? 0xFFF1E7CF : 0xFFE2D6B8);
            if (i == picked) g.renderOutline(leftX(), rowY(i), PAGE_W, ROW - 4, RED);
            lines(g, Plot.CUENTA.tr("3.was." + Ledger.LEFT.get(i).id()), leftX() + 5, rowY(i) + 2, PAGE_W - 10, 3, done ? DONE : INK);
            Ill ill = right.get(i);
            boolean taken = Ledger.has(pairs, Ledger.LEFT.indexOf(ill)), over = picked >= 0 && !taken && hit(mouseX, mouseY, rightX(), rowY(i), NAME_W, ROW - 4);
            g.fill(rightX(), rowY(i), rightX() + NAME_W, rowY(i) + ROW - 4, over ? 0xFFF6EBC8 : 0xFFE2D6B8);
            NenUI.fitText(g, this.font, Plot.CUENTA.tr("3.now." + ill.id()), rightX() + 5, rowY(i) + 3, NAME_W - 10, taken ? DONE : INK);
            NenUI.fitText(g, this.font, Clinic.tr("ledger", ill.label(), ill.knot.label(), ill.pulse.label()), rightX() + 5, rowY(i) + 14, NAME_W - 10, taken ? DONE : RED);
            if (done) NenUI.line(g, leftX() + PAGE_W, rowY(i) + ROW / 2 - 2, rightX(), rowY(right.indexOf(Ledger.LEFT.get(i))) + ROW / 2 - 2, DONE);
        }
        if (picked >= 0) {
            boolean missed = wrong >= 0 && Util.getMillis() - wrongAt < MISSED;
            NenUI.line(g, leftX() + PAGE_W, rowY(picked) + ROW / 2 - 2, missed ? rightX() : Math.clamp(mouseX, leftX() + PAGE_W, rightX()), missed ? rowY(wrong) + ROW / 2 - 2 : mouseY, missed ? RED : FADED);
        }
        NenUI.fitText(g, this.font, Plot.CUENTA.tr("3.ledger.count", Ledger.DONE + Integer.bitCount(pairs)), leftX(), t + H - 20, W - 24, FADED);
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, l() + 6, t() + 3, closeLabel())) {
            onClose();
            return true;
        }
        int pairs = note(LaMismaCuenta.STEP), seed = note(LaMismaCuenta.SEED);
        for (int i = 0; i < Ledger.ROWS; i++) {
            if (!Ledger.has(pairs, i) && hit(mx, my, leftX(), rowY(i), PAGE_W, ROW - 4)) {
                click();
                picked = i == picked ? -1 : i;
                wrong = -1;
                return true;
            }
            if (picked < 0 || !hit(mx, my, rightX(), rowY(i), NAME_W, ROW - 4) || Ledger.has(pairs, Ledger.LEFT.indexOf(Ledger.right(seed).get(i)))) continue;
            PacketDistributor.sendToServer(new PhoneActionPacket("plot:pair:" + picked + ":" + i));
            if (Ledger.isPair(seed, picked, i)) picked = -1;
            else missed(i);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void missed(int i) {
        wrong = i;
        wrongAt = Util.getMillis();
    }

    /** Con esa frase ya señalada, para las fotos. */
    public PlotLedgerScreen picking(int i) {
        picked = i;
        return this;
    }
}
