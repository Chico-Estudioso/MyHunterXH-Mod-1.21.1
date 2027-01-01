package com.myhunterxh.client.screen;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.caja.SiempreLlegaAntes;
import com.myhunterxh.tomb.TombState;
import com.myhunterxh.tomb.Tombs;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Random;

/** El mapa de una tumba, partido en tres tiras. Con dos se ve la zona; con la tercera, la cruz. Al lado, Osvaldo, que es quien los da. */
public class TombScreen extends NenScreen {

    private static final int W = 400, H = 246, MAP_W = 222, MAP_H = 150, TOOTH = 6, FACE_W = 64, FACE_H = 84;
    private static final int PAPER = 0xFFE9DEC4, AGED = 0xFFC8AC74, INK = 0xFF4A3520, TINT = 0xFFE0C48A, FADED = 0xFF8A765A, RED = 0xFFA32B22, DARK = 0xFF17120C, SEA = 0xFFAFC0B4;

    private final @Nullable Screen in;
    private final GuiActor osvaldo = new GuiActor().greets("greet");

    public TombScreen(@Nullable Screen in) {
        super(Tombs.tr("title"));
        this.in = in;
    }

    private static @Nullable TombState state() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? null : Tombs.of(cap);
    }

    private long day() { return this.minecraft == null || this.minecraft.level == null ? 0 : Bounties.day(this.minecraft.level); }
    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int mapX() { return left() + 12; }
    private int mapY() { return top() + HEAD + 6; }
    private int sideX() { return mapX() + MAP_W + 14; }
    private int sideW() { return W - MAP_W - 38; }

    @Override
    public void onClose() { if (this.minecraft != null) this.minecraft.setScreen(in); }

    // ── Dibujar ───────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        frame(g, left(), top(), W, H, this.title, closeLabel(), mouseX, mouseY);
        TombState s = state();
        INenCapability cap = ClientNenData.localPlayer();
        if (s != null && cap != null) {
            g.drawManaged(() -> map(g, s)); // de una vez: son muchos cuadros
            notes(g, s);
            side(g, cap, s, mouseX, mouseY);
            drawActs(g, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    /** Las tres tiras. La que falta deja el hueco, con los bordes rotos. */
    private void map(GuiGraphics g, TombState s) {
        int x0 = mapX(), y0 = mapY(), each = MAP_W / TombState.PIECES;
        g.fill(x0 - 3, y0 - 3, x0 + MAP_W + 3, y0 + MAP_H + 3, DARK);
        long seed = s.isOpen() ? s.seed() : 3;
        Random tear = new Random(11);
        int[][] bite = new int[TombState.PIECES + 1][MAP_H / TOOTH + 1];
        for (int c = 1; c < TombState.PIECES; c++) for (int i = 0; i < bite[c].length; i++) bite[c][i] = tear.nextInt(7) - 3;
        for (int c = 0; c < s.pieces(); c++) for (int i = 0; i * TOOTH < MAP_H; i++) {
            int l = x0 + c * each + (c == 0 ? 0 : bite[c][i] + 1), r = x0 + (c + 1) * each + (c == TombState.PIECES - 1 ? MAP_W - each * TombState.PIECES : bite[c + 1][i] - 1), y = y0 + i * TOOTH, b = Math.min(y0 + MAP_H, y + TOOTH);
            g.fill(l, y, r, b, i % 5 == 0 ? 0xFFE2D4B4 : PAPER);
            if (c > 0) g.fill(l, y, l + 1, b, AGED);
            if (c < TombState.PIECES - 1) g.fill(r - 1, y, r, b, AGED);
            hills(g, seed, l + 2, r - 2, y, x0, y0);
        }
        if (!s.isOpen()) return;
        // El camino, a rayas, hasta donde llegue el papel; y la cruz, en la tercera.
        int cx = x0 + MAP_W - each / 2, cy = y0 + MAP_H / 2 + Math.floorMod(seed / 3, 41) - 20;
        for (int i = 0; i < 26; i++) {
            double k = i / 26.0, px = x0 + 14 + (cx - 10 - x0 - 14) * k, py = y0 + MAP_H - 18 + (cy - y0 - MAP_H + 18) * k + Math.sin(k * 7 + seed % 7) * 12 * (1 - k);
            int piece = (int) ((px - x0) / each);
            if (piece < s.pieces() && Math.abs(px - x0 - Math.round((px - x0) / each) * each) > 5) g.fill((int) px, (int) py, (int) px + 4, (int) py + 2, INK);
        }
        if (s.isWhole()) for (int d = -6; d <= 6; d++) {
            g.fill(cx + d - 1, cy + d - 1, cx + d + 2, cy + d + 1, RED);
            g.fill(cx - d - 1, cy + d - 1, cx - d + 2, cy + d + 1, RED);
        }
    }

    /** Cuatro rayas de terreno, las mismas siempre para el mismo mapa. */
    private static void hills(GuiGraphics g, long seed, int l, int r, int y, int x0, int y0) {
        for (int x = l + Math.floorMod(-l + x0, 3); x < r - 2; x += 3) {
            double n = Math.sin((x - x0) * 0.055 + seed % 13) + Math.cos((y - y0) * 0.07 + seed % 11) + Math.sin((x - x0 + y - y0) * 0.03 + seed % 17);
            if (n < -1.35) g.fill(x, y, x + 3, y + TOOTH, SEA);
            else if (n > 1.5) g.fill(x, y + 2, x + 2, y + 3, AGED);
            else if (Math.abs(n - 0.55) < 0.09) g.fill(x, y + 2, x + 2, y + 3, FADED);
        }
    }

    private void notes(GuiGraphics g, TombState s) {
        int y = mapY() + MAP_H + 8;
        if (!s.isOpen()) {
            lines(g, Tombs.tr("none"), mapX() + 16, mapY() + MAP_H / 2 - 12, MAP_W - 32, 4, DIM);
            NenUI.fitText(g, this.font, Tombs.tr("spares", s.spare()), mapX(), y, MAP_W, s.spare() > 0 ? GOOD : DIM);
            return;
        }
        BlockPos at = s.isWhole() ? s.door() : s.zone();
        NenUI.fitText(g, this.font, Tombs.tr("pieces", s.pieces(), TombState.PIECES, s.rooms()), mapX(), y, MAP_W, GOLD);
        lines(g, Tombs.tr(s.hasBeen() ? "state.out" : s.isWhole() ? "state.door" : "state.zone", at.getX(), at.getZ()), mapX(), y + 12, MAP_W, 3, DIM);
    }

    private void side(GuiGraphics g, INenCapability cap, TombState s, int mouseX, int mouseY) {
        int x = sideX(), y = mapY() - 3, w = sideW();
        cell(g, x, y, w, FACE_H, false, false, TINT);
        osvaldo.render(g, (SiempreLlegaAntes.isOver(cap) ? Cast.OSVALDO_GAFAS : Cast.OSVALDO_HOY).actor(), x + 2, y + 4, x + FACE_W, y + FACE_H - 3, mouseX, mouseY);
        int tx = x + FACE_W + 2, tw = w - FACE_W - 6;
        NenUI.fitText(g, this.font, Cast.OSVALDO_HOY.label(), tx, y + 7, tw, TEXT);
        lines(g, Plot.CAJA.tr("locks", "●".repeat(locks(cap)) + "○".repeat(5 - locks(cap))), tx, y + 19, tw, 1, GOLD);
        lines(g, Tombs.tr("record", s.done(), s.clean()), tx, y + 33, tw, 4, DIM);
        int ly = lines(g, Tombs.tr("how.1"), x + 2, y + FACE_H + 7, w - 4, 4, TEXT) + 3;
        ly = lines(g, Tombs.tr("how.2"), x + 2, ly, w - 4, 3, TEXT) + 3;
        lines(g, Tombs.tr("how.3"), x + 2, ly, w - 4, 2, DIM);
    }

    /** Las cerraduras que lleva abiertas la caja. */
    private static int locks(INenCapability cap) { return SiempreLlegaAntes.isOver(cap) ? 5 : Math.clamp(Plot.CAJA.state(cap).chapter() - 1, 0, 4); }

    // ── Los botones ───────────────────────────────────────────────────────────

    @Override
    protected List<Act> acts() {
        TombState s = state();
        INenCapability cap = ClientNenData.localPlayer();
        if (s == null || cap == null) return List.of();
        int x = sideX(), y = top() + H - 24, w = sideW(), half = (w - 4) / 2;
        if (s.isOpen()) return List.of(new Act(Tombs.tr("do.point"), x, y, half, 18, true, () -> send("point")), new Act(Tombs.tr("do.drop"), x + half + 4, y, w - half - 4, 18, true, () -> send("drop")));
        boolean can = Tombs.canAsk(cap, day());
        String key = can ? "ask" : !SiempreLlegaAntes.hasKey(cap) ? "soon" : SiempreLlegaAntes.isBusy(cap) ? "busy" : "done";
        return List.of(new Act(Tombs.tr("do." + key), x, y, w, 18, can, () -> {
            send("ask");
            if (this.minecraft != null) this.minecraft.setScreen(null);
        }));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, closeLabel())) {
            onClose();
            return true;
        }
        return press(mx, my) || super.mouseClicked(mx, my, button);
    }

    private static void send(String action) { PacketDistributor.sendToServer(new PhoneActionPacket("tomb:" + action)); }
}
