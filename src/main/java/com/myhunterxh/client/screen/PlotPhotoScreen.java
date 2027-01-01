package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.fase.Archive;
import com.myhunterxh.plot.fase.Face;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** El archivo del Examen: una foto con siete caras y una ficha cada vez. Se pulsa en la cara de quien sea. Fallar no cuesta más que una mirada. */
public class PlotPhotoScreen extends NenScreen {

    private static final int W = 350, H = 246, EACH = 46, TALL = 108;
    private static final int SEPIA = 0xFF4A3826, WALL = 0xFF6B543A, PAPER = 0xFFE9DEC4, INK = 0xFF2E2418, FADED = 0xFF7A6A50, STAMP = 0xFFB0342C;
    private static final int FLASH = 500, SCOLDS = 3;

    private final List<GuiActor> people = new ArrayList<>();
    private int wrong = -1, misses, sent = -1;
    private long wrongAt;

    public PlotPhotoScreen() {
        super(Plot.FASE.tr("3.photo"));
        for (int i = 0; i < Face.values().length; i++) people.add(new GuiActor().greets("greet"));
    }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int photoX() { return left() + (W - EACH * Face.values().length) / 2; }
    private int photoY() { return top() + HEAD + 4; }

    private static int filed() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? 0 : Plot.FASE.state(cap).note(Archive.FILED);
    }

    /** Ya están todas: lo que sigue lo cuenta Odile. */
    @Override
    public void tick() {
        super.tick();
        if (filed() >= Face.FILES.size()) onClose();
    }

    // ── Dibujar ───────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        int l = left(), t = top(), filed = Math.min(filed(), Face.FILES.size() - 1);
        frame(g, l, t, W, H, this.title, closeLabel(), mouseX, mouseY);
        photo(g, mouseX, mouseY, filed);
        file(g, Face.FILES.get(filed), filed, l + 14, photoY() + TALL + 10, W - 28, H - HEAD - TALL - 24);
        super.render(g, mouseX, mouseY, partial);
    }

    private void photo(GuiGraphics g, int mouseX, int mouseY, int filed) {
        int x0 = photoX(), y0 = photoY(), w = EACH * Face.values().length;
        g.fill(x0 - 5, y0 - 5, x0 + w + 5, y0 + TALL + 5, PAPER);
        g.fillGradient(x0, y0, x0 + w, y0 + TALL - 16, WALL, SEPIA);
        g.fill(x0, y0 + TALL - 16, x0 + w, y0 + TALL, 0xFF33261A);
        boolean angry = Util.getMillis() - wrongAt < FLASH;
        for (Face f : Face.values()) {
            int i = f.ordinal(), x = x0 + i * EACH;
            boolean done = Face.FILES.indexOf(f) < filed, hover = !done && hit(mouseX, mouseY, x, y0, EACH, TALL);
            if (hover) g.fill(x + 1, y0 + 1, x + EACH - 1, y0 + TALL - 16, 0x30FFFFFF);
            if (angry && wrong == i) g.fill(x + 1, y0 + 1, x + EACH - 1, y0 + TALL - 16, 0x60FF3A2A);
            people.get(i).render(g, f.who.actor(), x, y0 + 4, x + EACH, y0 + TALL - 12, f.looks ? x + EACH / 2 : x + EACH / 2 + 60, y0 + (f.looks ? 34 : 18));
            String under = done ? String.format("%03d", f.number) : "·";
            g.drawString(this.font, under, x + (EACH - this.font.width(under)) / 2, y0 + TALL - 11, done ? GOLD : FADED, false);
        }
    }

    private void file(GuiGraphics g, Face f, int filed, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, PAPER);
        g.fill(x, y, x + w, y + 14, 0xFFD2C29E);
        g.drawString(this.font, f.title(), x + 6, y + 3, INK, false);
        Component count = Plot.FASE.tr("3.count", filed + 1, Face.FILES.size());
        g.drawString(this.font, count, x + w - 6 - this.font.width(count), y + 3, FADED, false);
        Component seal = Plot.FASE.tr(f.hasSeal() ? "3.seal" : "3.no_seal");
        int sw = this.font.width(seal) + 8, ink = f.hasSeal() ? STAMP : FADED;
        g.renderOutline(x + w - sw - 6, y + 19, sw, 14, ink);
        g.drawString(this.font, seal, x + w - sw - 2, y + 22, ink, false);
        int ly = y + 19;
        for (int i = 1; i <= 3; i++) ly = lines(g, f.line(i), x + 6, ly, i == 1 ? w - sw - 20 : w - 12, 2, INK) + 2;
        Component low = Util.getMillis() - wrongAt < 2500 ? Plot.FASE.tr("3.wrong." + (1 + misses % SCOLDS)) : Plot.FASE.tr("3.how");
        NenUI.fitText(g, this.font, low, x + 6, y + h - 11, w - 12, FADED);
    }

    // ── Señalar ───────────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int filed = filed();
        if (inFrameBack(mx, my)) {
            onClose();
            return true;
        }
        if (filed < Face.FILES.size() && sent != filed) for (Face f : Face.values()) {
            if (Face.FILES.indexOf(f) < filed || !hit(mx, my, photoX() + f.ordinal() * EACH, photoY(), EACH, TALL)) continue;
            point(f, filed);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void point(Face f, int filed) {
        if (Face.FILES.get(filed) == f) {
            sent = filed;
            wrongAt = 0;
            people.get(f.ordinal()).play("greet");
        } else {
            wrong = f.ordinal();
            wrongAt = Util.getMillis();
            misses++;
            if (this.minecraft != null) this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.VILLAGER_NO, 1.2F));
        }
        PacketDistributor.sendToServer(new PhoneActionPacket("plot:face:" + f.id()));
    }

    /** Para las fotos: señala a quien no es. */
    public PlotPhotoScreen missed(Face f) {
        wrong = f.ordinal();
        wrongAt = Util.getMillis();
        return this;
    }

    private boolean inFrameBack(double mx, double my) { return inBackChip(mx, my, left() + 6, top() + 3, closeLabel()); }
}
