package com.myhunterxh.client.screen;

import com.mojang.math.Axis;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.caja.Hand;
import com.myhunterxh.plot.caja.SiempreLlegaAntes;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;

import java.util.List;

/**
 * La mesa de los papeles: arriba, la nota del tercer escalón; abajo, tres doblados, de los que solo asoma una frase. Hay que decir cuál es de la misma mano. Se mira
 * hacia dónde se inclina la letra, si baila en el renglón y en qué acaba. El que no es se desdobla y se ve qué era.
 */
public class PlotLetterScreen extends NenScreen {

    private static final int W = 400, H = 246, CARD_W = 118, CARD_H = 74, GAP = 9, LINE = 12, CREASE = 42, UNFOLDS = 58;
    private static final int WOOD = 0xFF4A3524, PLANK = 0xFF57402C, PAPER = 0xFFE9DEC4, FOLD = 0xFFC8B48C, INK = 0xFF2E2418, FADED = 0xFF7A6A50;
    private static final int OPENS = 260, SHOWN = 2600, SCRAPS = 3;
    private static final float LEAN = 0.32F, HOP = 1.6F, RISE = 0.28F;

    private int wrong = -1, round = -1;
    private long wrongAt, rightAt;

    public PlotLetterScreen() { super(Plot.CAJA.tr("4.letters")); }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int cardX(int i) { return left() + (W - Hand.CHOICES * CARD_W - (Hand.CHOICES - 1) * GAP) / 2 + i * (CARD_W + GAP); }
    private int cardY() { return top() + 116; }

    private static int note(String key) {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? 0 : Plot.CAJA.state(cap).note(key);
    }

    private static int seed() { return note("seed"); }

    /** Ya están los tres: lo que sigue lo cuenta Osvaldo. */
    @Override
    public void tick() {
        super.tick();
        int now = note(SiempreLlegaAntes.ROUND);
        if (round >= 0 && now > round) {
            rightAt = Util.getMillis();
            wrong = -1;
        }
        round = now;
        if (now >= Hand.ROUNDS) onClose();
    }

    // ── Dibujar ───────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        int l = left(), t = top(), now = Math.min(Hand.ROUNDS - 1, note(SiempreLlegaAntes.ROUND));
        frame(g, l, t, W, H, this.title, closeLabel(), mouseX, mouseY);
        g.fill(l + 6, t + HEAD, l + W - 6, t + H - 6, WOOD);
        for (int y = t + HEAD + 24; y < t + H - 8; y += 26) g.fill(l + 6, y, l + W - 6, y + 1, PLANK);
        // La de siempre, que es la que hay que mirar.
        int nx = l + 70, nw = W - 140;
        g.fill(nx + 2, t + HEAD + 8, nx + nw + 2, t + 92, 0x66000000);
        g.fill(nx, t + HEAD + 6, nx + nw, t + 90, PAPER);
        write(g, Plot.CAJA.tr("4.letters.his.1").getString(), nx + 14, t + HEAD + 20, nw - 28, Hand.HIS, INK);
        write(g, Plot.CAJA.tr("4.letters.his.2").getString(), nx + 14, t + HEAD + 20 + LINE * 2, nw - 28, Hand.HIS, INK);
        NenUI.fitText(g, this.font, Plot.CAJA.tr("4.letters.how", now + 1, Hand.ROUNDS), l + 16, t + 100, W - 32, TEXT);
        List<Hand> hands = Hand.of(seed(), now);
        for (int i = 0; i < hands.size(); i++) card(g, i, now, hands.get(i), hit(mouseX, mouseY, cardX(i), cardY(), CARD_W, CARD_H));
        boolean told = wrong >= 0 && Util.getMillis() - wrongAt < SHOWN;
        NenUI.fitText(g, this.font, told ? Plot.CAJA.tr("4.letters.wrong." + (1 + (now * Hand.CHOICES + wrong) % SCRAPS)) : Util.getMillis() - rightAt < SHOWN ? Plot.CAJA.tr("4.letters.right") : Plot.CAJA.tr("4.letters.tip"),
                l + 16, t + H - 20, W - 32, told ? 0xFFFFB0A0 : DIM);
        super.render(g, mouseX, mouseY, partial);
    }

    private void card(GuiGraphics g, int i, int now, Hand hand, boolean hover) {
        int x = cardX(i), y = cardY() - (hover ? 2 : 0), turn = (i - 1) * 2;
        boolean open = i == wrong && Util.getMillis() - wrongAt < SHOWN;
        g.pose().pushPose();
        g.pose().translate(x + CARD_W / 2F, y + CARD_H / 2F, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(turn));
        g.pose().translate(-CARD_W / 2F, -CARD_H / 2F, 0);
        // El resto va doblado. Al señalar el que no es, se abre hacia abajo.
        int fold = open ? Math.round(Math.min(1, (Util.getMillis() - wrongAt) / (float) OPENS) * UNFOLDS) : 0, high = Math.max(CARD_H, CREASE + fold);
        g.fill(2, 2, CARD_W + 2, high + 2, 0x66000000);
        g.fill(0, 0, CARD_W, high, PAPER);
        if (hover) g.renderOutline(0, 0, CARD_W, high, GOLD);
        write(g, Plot.CAJA.tr("4.letters.line." + (1 + now * Hand.CHOICES + i)).getString(), 9, 15, CARD_W - 18, hand, INK);
        if (fold >= 14) lines(g, Plot.CAJA.tr("4.letters.scrap." + (1 + (now * Hand.CHOICES + i) % SCRAPS)), 9, CREASE + 4, CARD_W - 16, (fold - 4) / 10, FADED);
        if (CREASE + fold < CARD_H) {
            g.fill(0, CREASE + fold, CARD_W, CARD_H, FOLD);
            g.fill(0, CREASE + fold, CARD_W, CREASE + fold + 1, 0xFFA8946C);
        }
        g.pose().popPose();
    }

    /** Escribe a mano: con su inclinación, su manera de ir por el renglón y su manera de acabar. Dos renglones como mucho. */
    private void write(GuiGraphics g, String text, int x, int y, int w, Hand hand, int color) {
        List<FormattedText> rows = this.font.getSplitter().splitLines(text, w, Style.EMPTY);
        for (int r = 0; r < Math.min(3, rows.size()); r++) {
            String row = rows.get(r).getString().stripTrailing();
            int px = 0;
            float up = 0;
            for (int i = 0; i < row.length(); i++) {
                String c = row.substring(i, i + 1);
                up = switch (hand.hop()) {
                    case 1 -> (float) Math.sin(i * 1.7) * HOP;
                    case 2 -> -i * RISE;
                    default -> 0;
                };
                g.pose().pushPose();
                g.pose().translate(x + px, y + r * LINE + up, 0);
                // Inclinar es mover cada punto tanto más cuanto más arriba esté del renglón.
                if (hand.slant() != 0) g.pose().mulPose(new Matrix4f().m10(-LEAN * hand.slant()).m30(LEAN * hand.slant() * 7));
                g.drawString(this.font, c, 0, 0, color, false);
                g.pose().popPose();
                px += this.font.width(c);
            }
            if (r == Math.min(3, rows.size()) - 1) tail(g, x + px + 2, Math.round(y + r * LINE + up) + 6, hand.tail(), color);
        }
    }

    private static void tail(GuiGraphics g, int x, int y, int tail, int color) {
        if (tail == 1) g.fill(x, y, x + 12, y + 1, color);
        if (tail != 2) return;
        // Un rizo: sale, sube, da la vuelta y vuelve a salir.
        int[][] curl = {{0, 0}, {1, 1}, {2, 1}, {3, 1}, {4, 0}, {5, -1}, {5, -2}, {4, -3}, {3, -3}, {2, -2}, {2, -1}, {3, 0}, {6, 1}, {7, 1}, {8, 1}, {9, 0}, {10, -1}};
        for (int[] dot : curl) g.fill(x + dot[0], y + dot[1], x + dot[0] + 1, y + dot[1] + 1, color);
    }

    // ── Señalar ───────────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, closeLabel())) {
            onClose();
            return true;
        }
        int now = note(SiempreLlegaAntes.ROUND);
        if (now < Hand.ROUNDS) for (int i = 0; i < Hand.CHOICES; i++) {
            if (!hit(mx, my, cardX(i), cardY(), CARD_W, CARD_H)) continue;
            if (Hand.right(seed(), now) != i) missed(i);
            PacketDistributor.sendToServer(new PhoneActionPacket("plot:letter:" + i));
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    /** Señala uno que no es. También para las fotos. */
    public PlotLetterScreen missed(int i) {
        wrong = i;
        wrongAt = Util.getMillis();
        if (this.minecraft != null) this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.6F));
        return this;
    }
}
