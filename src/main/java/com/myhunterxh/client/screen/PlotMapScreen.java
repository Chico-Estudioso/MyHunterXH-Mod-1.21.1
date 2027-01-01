package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.voz.LaVoz;
import com.myhunterxh.plot.voz.MapSheet;
import com.myhunterxh.plot.voz.TwoPlates;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** El mapa que Nora se dejó a medias: la voz cuenta un sitio y hay que decir en qué hueco cabe. Fallar solo cuesta otra pista. */
public class PlotMapScreen extends NenScreen {

    private static final int EACH = 3, W = MapSheet.W * EACH + 20, H = HEAD + MapSheet.H * EACH + 62;
    private static final int PAPER = 0xFFE9DEC4, INK = 0xFF2E2418, FADED = 0xFF7A6A50, EMPTY = 0xFF2A2018, VOICE = 0xFF7A4A9A;
    private static final int FLASH = 500, DRAWS = 900;

    private @Nullable MapSheet sheet;
    private int seed, wrong = -1, fresh = -1, drawn = -1;
    private long wrongAt, freshAt;

    public PlotMapScreen() { super(Plot.VOZ.tr("3.map")); }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int mapX() { return left() + 10; }
    private int mapY() { return top() + HEAD + 2; }

    private static int note(String key) {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? 0 : Plot.VOZ.state(cap).note(key);
    }

    private MapSheet sheet() {
        if (sheet == null || seed != note(LaVoz.SEED)) sheet = new MapSheet(seed = note(LaVoz.SEED));
        return sheet;
    }

    /** Ya están los tres: lo que sigue lo cuenta Elvira. */
    @Override
    public void tick() {
        super.tick();
        int now = note(TwoPlates.DRAWN);
        if (drawn >= 0 && now > drawn) {
            fresh = sheet().asked(now - 1);
            freshAt = Util.getMillis();
        }
        drawn = now;
        if (now >= MapSheet.CALLS && Util.getMillis() - freshAt > DRAWS) onClose();
    }

    /** ¿Está ya dibujado ese? */
    private boolean isDrawn(int hole) {
        for (int i = 0; i < Math.min(MapSheet.CALLS, note(TwoPlates.DRAWN)); i++) if (sheet().asked(i) == hole) return true;
        return false;
    }

    // ── Dibujar ───────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        frame(g, left(), top(), W, H, this.title, closeLabel(), mouseX, mouseY);
        g.fill(mapX() - 3, mapY() - 3, mapX() + MapSheet.W * EACH + 3, mapY() + MapSheet.H * EACH + 3, PAPER);
        g.drawManaged(() -> map(g)); // de una vez: son muchos cuadros
        holes(g, mouseX, mouseY);
        voice(g, mapX(), mapY() + MapSheet.H * EACH + 9, W - 20, 42);
        super.render(g, mouseX, mouseY, partial);
    }

    /** Por tiras del mismo color. */
    private void map(GuiGraphics g) {
        MapSheet s = sheet();
        for (int y = 0; y < MapSheet.H; y++) for (int x = 0, from = 0; x < MapSheet.W; x++) {
            if (x + 1 < MapSheet.W && s.at(x + 1, y) == s.at(from, y)) continue;
            g.fill(mapX() + from * EACH, mapY() + y * EACH, mapX() + (x + 1) * EACH, mapY() + (y + 1) * EACH, s.at(from, y).color);
            from = x + 1;
        }
    }

    private void holes(GuiGraphics g, int mouseX, int mouseY) {
        long now = Util.getMillis();
        int over = note(TwoPlates.DRAWN) < MapSheet.CALLS ? holeAt(mouseX, mouseY) : -1;
        for (int i = 0; i < MapSheet.HOLES; i++) {
            MapSheet.Hole h = sheet().holes().get(i);
            int x = mapX() + h.x() * EACH, y = mapY() + h.y() * EACH, size = MapSheet.HOLE * EACH;
            if (isDrawn(i)) {
                // Recién acertado, se va dibujando solo, de arriba abajo.
                double part = i == fresh ? Math.min(1, (now - freshAt) / (double) DRAWS) : 1;
                int line = (int) (size * part);
                if (line < size) {
                    g.fill(x, y + line, x + size, y + size, EMPTY);
                    g.fill(x, y + line, x + size, y + line + 1, VOICE);
                }
                continue;
            }
            g.fill(x, y, x + size, y + size, EMPTY);
            if (i == wrong && now - wrongAt < FLASH) g.fill(x, y, x + size, y + size, 0x90FF3A2A);
            g.renderOutline(x, y, size, size, i == over ? GOLD : 0xFF4A3A2A);
            g.drawCenteredString(this.font, "?", x + size / 2 + 1, y + size / 2 - 4, i == over ? GOLD : 0xFF8A765A);
        }
    }

    /** Lo que se oye por el Teléfono, y una pista más por cada vez que se falla. */
    private void voice(GuiGraphics g, int x, int y, int w, int h) {
        int call = Math.min(MapSheet.CALLS - 1, note(TwoPlates.DRAWN)), missed = note(TwoPlates.MISSES);
        MapSheet.Hole asked = sheet().holes().get(sheet().asked(call));
        g.fill(x - 3, y, x + w + 3, y + h, PAPER);
        g.fill(x - 3, y, x, y + h, VOICE);
        Component count = Plot.VOZ.tr("3.count", call + 1, MapSheet.CALLS);
        g.drawString(this.font, count, x + w - 3 - this.font.width(count), y + 4, FADED, false);
        lines(g, Plot.VOZ.tr("3.spot." + asked.spot().id()), x + 6, y + 4, w - 20 - this.font.width(count), 2, INK);
        Component low = missed == 0 ? Plot.VOZ.tr("3.how") : missed == 1 ? Plot.VOZ.tr("3.row." + asked.row()) : Plot.VOZ.tr("3.col." + asked.col() + asked.row());
        NenUI.fitText(g, this.font, low, x + 6, y + h - 12, w - 12, missed == 0 ? FADED : VOICE);
    }

    // ── Señalar ───────────────────────────────────────────────────────────────

    private int holeAt(double mx, double my) {
        int x = (int) Math.floor((mx - mapX()) / EACH), y = (int) Math.floor((my - mapY()) / EACH), hole = sheet().holeAt(x, y);
        return hole >= 0 && !isDrawn(hole) ? hole : -1;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, closeLabel())) {
            onClose();
            return true;
        }
        int call = note(TwoPlates.DRAWN), hole = call < MapSheet.CALLS ? holeAt(mx, my) : -1;
        if (hole < 0) return super.mouseClicked(mx, my, button);
        if (sheet().asked(call) != hole) {
            wrong = hole;
            wrongAt = Util.getMillis();
            if (this.minecraft != null) this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.6F));
        }
        PacketDistributor.sendToServer(new PhoneActionPacket("plot:hole:" + hole));
        return true;
    }
}
