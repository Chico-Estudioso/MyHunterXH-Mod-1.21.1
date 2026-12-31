package com.myhunterxh.client.screen;

import com.myhunterxh.caldera.Press;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.network.OpenPressPacket;
import com.myhunterxh.network.PressActionPacket;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** La Prensa de La Caldera: a la izquierda, lo que se puede prensar de lo que llevas; a la derecha, la máquina y lo que sale de ella. */
public class PressScreen extends PickScreen {

    private static final int STAGE_H = 112, EMBER = 0xFF8A2A;
    /** Lo que tarda la plancha en caer y volver a subir, en milésimas. */
    private static final int BLOW = 900, DOWN = 180;

    private int left, extra, cost;
    private long struck;

    public PressScreen(OpenPressPacket said) {
        super(Press.tr("title"));
        left = said.left();
        extra = said.extra();
        cost = said.cost();
    }

    /** Lo que contesta el servidor después de cada cosa. */
    public void update(OpenPressPacket said) {
        if (said.worked() && said.left() < left) struck = Util.getMillis();
        left = said.left();
        extra = said.extra();
        cost = said.cost();
    }

    private static int each() { return NenConfig.COMMON.pressEach.get(); }

    private List<Press.Pile> piles() {
        LocalPlayer me = this.minecraft == null ? null : this.minecraft.player;
        return me == null ? List.of() : Press.piles(me);
    }

    private int coal() { return this.minecraft == null || this.minecraft.player == null ? 0 : Press.coalOf(this.minecraft.player); }

    @Override
    protected int count() { return piles().size(); }

    @Override
    protected int headH() { return HEAD + 19; }

    @Override
    protected int listW() { return 176; }

    @Override
    protected int rowH() { return 24; }

    // ── Dibujo ────────────────────────────────────────────────────────────────

    /** Lo que queda de hoy: una brasa por cada vez. */
    @Override
    protected void head(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
        Component today = Press.tr("today");
        g.drawString(this.font, today, x, y + 3, DIM, false);
        int at = x + this.font.width(today) + 6, all = Math.max(left, NenConfig.COMMON.pressDaily.get());
        if (all > 12) g.drawString(this.font, String.valueOf(left), at, y + 3, left > 0 ? GOLD : BAD, false);
        else for (int i = 0; i < all; i++) {
            boolean lit = i < left;
            if (lit) NenUI.glow(g, at + 4 + i * 12, y + 7, 7, EMBER, 60, 3);
            g.fill(at + i * 12, y + 3, at + 8 + i * 12, y + 11, lit ? 0xFF000000 | EMBER : 0xFF24202E);
            g.fill(at + 2 + i * 12, y + 5, at + 6 + i * 12, y + 9, lit ? 0xFFFFE29A : 0xFF17141F);
        }
        if (count() == 0) empty(g);
    }

    /** Sin nada que prensar: qué vale y cómo va. */
    private void empty(GuiGraphics g) {
        int x = left() + 8, y = listY(), w = W - 16, h = bodyH();
        stage(g, x, y, w, h, EMBER);
        showcase(g, new ItemStack(com.myhunterxh.common.registry.ModBlocks.CALDERA_PRESS.get()), x + w / 2, y + 58, 64, EMBER);
        g.drawCenteredString(this.font, Press.tr("empty"), x + w / 2, y + 106, GOLD);
        lines(g, Press.tr("what", each(), Grade.S.name(), Grade.SS.name()), x + 40, y + 121, w - 80, 4, DIM);
    }

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        Press.Pile pile = piles().get(i);
        int color = 0xFF000000 | pile.grade().color;
        cell(g, x, y, w, h, on, hover, color);
        item(g, pile.sample(), x + 6, y + 3, 16);
        String amount = pile.count() + "/" + each();
        int right = this.font.width(amount);
        NenUI.fitText(g, this.font, pile.label(), x + 27, y + 2, w - 34, on ? GOLD : TEXT);
        g.drawString(this.font, Press.tr("grade", pile.grade().name()), x + 27, y + 11, color, false);
        g.drawString(this.font, amount, x + w - 5 - right, y + 11, pile.isEnough() ? GOOD : OFF, false);
    }

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        Press.Pile pile = piles().get(i);
        machine(g, pile, x, y, w);
        int ty = y + STAGE_H + 6;
        Component from = Component.literal(pile.grade().name()).withColor(pile.grade().color), to = Component.literal(pile.next().name()).withColor(pile.next().color);
        ty = lines(g, Press.tr("turns", each(), pile.label(), from, to), x, ty, w, 2, TEXT) + 1;
        lines(g, note(pile), x, ty, w, 2, pile.isEnough() && left > 0 ? DIM : BAD);
    }

    private Component note(Press.Pile pile) {
        if (!pile.isEnough()) return Press.tr("short", each() - pile.count());
        if (left <= 0) return Press.tr(extra > 0 ? "tired.coal" : "tired");
        return Press.tr("best", Grade.S.name(), Grade.SS.name());
    }

    /** Las piezas en su bandeja, la plancha que les cae encima y la que sale. */
    private void machine(GuiGraphics g, Press.Pile pile, int x, int y, int w) {
        stage(g, x, y, w, STAGE_H, EMBER);
        long since = Util.getMillis() - struck;
        boolean hitting = since < BLOW;
        double fall = !hitting ? 0 : since < DOWN ? Math.pow(since / (double) DOWN, 2) : 1 - (since - DOWN) / (double) (BLOW - DOWN);
        int bed = y + STAGE_H - 26, cx = x + 78, rest = y + 16, plate = (int) (rest + (bed - 18 - rest) * fall);
        // Las columnas, el émbolo y la bandeja.
        for (int side : new int[] {cx - 58, cx + 52}) {
            g.fill(side, y + 6, side + 6, bed + 6, 0xFF8A4A2C);
            g.fill(side, y + 6, side + 2, bed + 6, 0xFFC87A4C);
        }
        g.fill(cx - 64, y + 4, cx + 64, y + 10, 0xFF4A505C);
        g.fill(cx - 64, y + 4, cx + 64, y + 5, 0xFF838C99);
        g.fill(cx - 7, y + 10, cx + 7, plate, 0xFF838C99);
        g.fill(cx - 4, y + 10, cx - 1, plate, 0xFFC4CAD4);
        g.fill(cx - 64, bed, cx + 64, bed + 14, 0xFF343943);
        g.fill(cx - 64, bed, cx + 64, bed + 1, 0xFF838C99);
        g.fillGradient(cx - 48, bed + 4, cx + 48, bed + 10, 0xFFFFC45A, 0xFFB63A10);
        // Lo que hay encima: con el golpe se aplasta.
        int n = Math.min(3, each());
        boolean shown = !hitting || since < DOWN;
        for (int k = 0; k < n; k++) {
            int px = cx + (int) ((k - (n - 1) / 2.0) * 30) - 11;
            NenUI.glow(g, px + 11, bed - 9, 13, pile.grade().color, k < pile.count() ? 55 : 0, 4);
            if (shown && k < pile.count()) item(g, pile.sample(), px, bed - 22, 22);
            else if (shown) g.renderOutline(px + 2, bed - 20, 18, 18, OFF);
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, 220);
        g.fill(cx - 48, plate, cx + 48, plate + 14, 0xFF4A505C);
        g.fill(cx - 48, plate, cx + 48, plate + 2, 0xFFA9B1BC);
        g.fill(cx - 48, plate + 12, cx + 48, plate + 14, 0xFF23262D);
        g.fill(cx - 48, plate + 5, cx + 48, plate + 7, 0xFFC89A3A);
        if (hitting && since > DOWN) sparks(g, cx, bed, (since - DOWN) / (float) (BLOW - DOWN));
        g.pose().popPose();
        // Y lo que sale.
        int ox = x + w - 40, glow = hitting ? 150 - (int) (90 * since / BLOW) : 60;
        g.drawString(this.font, "»", cx + 68, bed - 14, GOLD, false);
        NenUI.glow(g, ox, y + STAGE_H / 2 - 4, 24, pile.next().color, glow, 6);
        if (pile.isEnough() || hitting) showcase(g, pile.better(), ox, y + STAGE_H / 2 - 4, 36, pile.next().color);
        else item(g, pile.better(), ox - 12, y + STAGE_H / 2 - 16, 24);
        Component letter = Press.tr("grade", pile.next().name());
        g.drawString(this.font, letter, ox - this.font.width(letter) / 2, y + STAGE_H - 22, 0xFF000000 | pile.next().color, false);
    }

    private static void sparks(GuiGraphics g, int cx, int y, float t) {
        for (int i = 0; i < 18; i++) {
            double a = Math.PI * (0.08 + 0.84 * i / 17.0), far = (38 + i * 7 % 23) * Math.sqrt(t);
            int px = cx + (int) (Math.cos(a) * (40 + far)), py = y - (int) (Math.sin(a) * far * 0.7) + (int) (t * t * 22);
            g.fill(px, py, px + 2, py + 2, NenUI.withAlpha(i % 3 == 0 ? 0xFFF0B0 : EMBER, (int) (255 * (1 - t))));
        }
    }

    // ── Botones ───────────────────────────────────────────────────────────────

    @Override
    protected List<Act> acts() {
        List<Act> out = new ArrayList<>();
        if (extra > 0) {
            Component label = Press.tr("coal", new ItemStack(Items.COAL).getHoverName(), coal(), cost);
            int w = this.font.width(label) + 14;
            out.add(new Act(label, left() + W - 8 - w, top() + HEAD - 2, w, 16, coal() >= cost, () -> send("")));
        }
        List<Press.Pile> all = piles();
        if (sel < all.size()) {
            Press.Pile pile = all.get(sel);
            out.add(new Act(Press.tr("go"), detailX(), listY() + bodyH() - 20, detailW(), 18, pile.isEnough() && left > 0, () -> send(pile.id())));
        }
        return out;
    }

    private static void send(String pile) { PacketDistributor.sendToServer(new PressActionPacket(pile)); }
}
