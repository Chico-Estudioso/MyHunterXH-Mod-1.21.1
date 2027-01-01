package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.network.RecallPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * El eco: lo que se elige cada vez que se renace. A la izquierda, los Hatsus que se pueden recordar y los tipos a los que abrirse; a la derecha, qué da
 * cada uno. Como es para siempre, el botón pregunta dos veces. Si queda algo por elegir, el servidor la vuelve a abrir.
 */
public class RecallScreen extends PickScreen {

    private static final int ICON = 14;

    /** Una fila: el título de un apartado, un Hatsu o un tipo. */
    private record Row(String head, HatsuTechnique tech, NenType door) {}

    private final List<Row> rows = new ArrayList<>();
    private boolean sure, sent;

    /** Lo que se enseña al abrirla, o "". */
    private String first = "";

    public RecallScreen() { super(tr("title")); }

    /** Abierta por ese Hatsu o por ese tipo. */
    public RecallScreen at(String which) {
        first = which;
        return this;
    }

    private static Component tr(String key, Object... args) { return Component.translatable("screen.myhunterxh.recall." + key, args); }

    private static Component name(NenType type) { return Component.translatable(type.getTranslationKey()); }
    private static int color(NenType type) { return 0xFF000000 | type.getColor() & 0xFFFFFF; }

    private static String times(float mult) { return "×" + String.format(Locale.ROOT, "%.1f", mult).replace(".0", ""); }

    /** Lo que se puede elegir puede cambiar con la pantalla abierta: lo suyo llega del servidor. */
    @Override
    public void tick() {
        super.tick();
        gather();
    }

    @Override
    protected void init() {
        super.init();
        gather();
        for (int i = 0; i < rows.size() && !first.isEmpty(); i++) {
            Row row = rows.get(i);
            if (row.tech != null && row.tech.id().equals(first) || row.door != null && row.door.getSerialName().equals(first)) select(i);
        }
        first = "";
    }

    private void gather() {
        INenCapability cap = ClientNenData.localPlayer();
        rows.clear();
        if (cap == null) return;
        List<HatsuTechnique> known = Recall.memories(cap);
        if (!known.isEmpty()) rows.add(new Row("remember", null, null));
        for (HatsuTechnique tech : known) rows.add(new Row(null, tech, null));
        List<NenType> doors = Recall.doors(cap);
        if (!doors.isEmpty()) rows.add(new Row("open", null, null));
        for (NenType door : doors) rows.add(new Row(null, null, door));
    }

    @Override protected int count() { return rows.size(); }
    @Override protected boolean isHead(int i) { return rows.get(i).head != null; }
    @Override protected int headH() { return HEAD + 14; }
    @Override protected String backLabel() { return tr("later").getString(); }

    @Override
    protected void head(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
        INenCapability cap = ClientNenData.localPlayer();
        Component left = tr("left", cap == null ? 0 : Recall.pending(cap));
        int room = this.font.width(left);
        NenUI.fitText(g, this.font, tr("text"), x, y, w - room - 8, DIM);
        g.drawString(this.font, left, x + w - room, y, GOLD, false);
    }

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        Row row = rows.get(i);
        if (row.head != null) {
            g.drawString(this.font, tr(row.head + ".head"), x + 2, y + 6, GOLD, false);
            g.fill(x, y + h - 1, x + w, y + h, 0xFF46425C);
            return;
        }
        NenType type = row.door != null ? row.door : row.tech.type();
        cell(g, x, y, w, h, on, hover, color(type));
        if (row.door != null) {
            NenUI.disc(g, x + 11, y + h / 2, 5, color(type));
            g.drawString(this.font, name(type), x + 24, y + 5, on ? GOLD : TEXT, false);
            return;
        }
        INenCapability cap = ClientNenData.localPlayer();
        HatsuIcons.draw(g, row.tech, x + 4, y + 1, 15);
        int level = cap == null ? 0 : HatsuMastery.level(Recall.uses(cap, row.tech.id()));
        String stars = level > 0 ? "★" + level : "";
        int room = w - 30 - this.font.width(stars);
        NenUI.fitText(g, this.font, Component.translatable(row.tech.nameKey()), x + 24, y + 5, room, on ? GOLD : TEXT);
        g.drawString(this.font, stars, x + w - 4 - this.font.width(stars), y + 5, GOLD, false);
    }

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        Row row = rows.get(i);
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null || row.head != null) return;
        if (row.door != null) door(g, cap, row.door, x, y, w);
        else memory(g, cap, row.tech, x, y, w);
    }

    private void memory(GuiGraphics g, INenCapability cap, HatsuTechnique tech, int x, int y, int w) {
        int color = color(tech.type()), uses = Recall.uses(cap, tech.id());
        stage(g, x, y, 48, 48, color);
        HatsuIcons.draw(g, tech, x + 8, y + 8, 32);
        lines(g, Component.translatable(tech.nameKey()), x + 56, y + 1, w - 56, 2, color);
        g.drawString(this.font, name(tech.type()), x + 56, y + 24, DIM, false);
        NenUI.fitText(g, this.font, tr("uses", HatsuMastery.level(uses), uses), x + 56, y + 36, w - 56, GOLD);
        int at = lines(g, Component.translatable(tech.descKey()), x, y + 56, w, 5, TEXT) + 6;
        boolean now = tech.rank().canTrain(cap.getHunterRank());
        at = lines(g, now ? tr("now") : tr("waits", tech.rank().getMinHunterRank().getDisplayName()), x, at, w, 2, now ? GOOD : GOLD) + 2;
        lines(g, tr("kept"), x, at, w, 3, DIM);
    }

    private void door(GuiGraphics g, INenCapability cap, NenType door, int x, int y, int w) {
        NenType own = cap.getNenType();
        int cx = x + 40, cy = y + 42, r = 26;
        stage(g, x, y, 80, 84, color(door));
        NenUI.radarGrid(g, cx, cy, r, 1, 0xFF46425C, 0xFF322F44);
        List<NenType> ring = NenType.hexagon();
        for (int i = 0; i < ring.size(); i++) {
            NenType each = ring.get(i);
            boolean mine = each == own || cap.innate().opened().contains(each);
            int px = NenUI.radarVertexX(cx, i, r), py = NenUI.radarVertexY(cy, i, r);
            if (each == door) NenUI.glow(g, px, py, 9, door.getColor() & 0xFFFFFF, 130, 5);
            NenUI.disc(g, px, py, each == own ? 6 : mine || each == door ? 5 : 3, mine || each == door ? color(each) : NenUI.lerp(color(each), 0xFF0E1120, 0.6F));
        }
        g.drawString(this.font, name(door), x + 88, y + 3, color(door), false);
        lines(g, tr("door", times(own.costMultiplier(door))), x + 88, y + 17, w - 88, 5, TEXT);
        List<HatsuTechnique> all = HatsuRegistry.all().stream().filter(t -> t.hasType() && t.type() == door && !HatsuSheets.isWaiting(t.id())).toList();
        g.drawString(this.font, tr("count", all.size()), x, y + 92, DIM, false);
        int each = ICON + 3, fit = w / each;
        for (int i = 0; i < Math.min(all.size(), fit * 2); i++) HatsuIcons.draw(g, all.get(i), x + i % fit * each, y + 104 + i / fit * each, ICON);
        lines(g, tr("same"), x, y + 142, w, 2, DIM);
    }

    @Override
    protected void picked(int i, int button, boolean again) { if (!again) sure = false; }

    @Override
    protected List<Act> acts() {
        if (rows.isEmpty() || isHead(Math.min(sel, count() - 1))) return List.of();
        Row row = rows.get(Math.min(sel, count() - 1));
        return List.of(new Act(sure ? tr("sure") : tr(row.door != null ? "open" : "remember"), detailX(), listY() + bodyH() - 20, detailW(), 18, !sent, () -> {
            if (!sure) sure = true;
            else send(row.door != null ? new RecallPacket("", row.door.getSerialName()) : new RecallPacket(row.tech.id(), ""));
        }));
    }

    private void send(RecallPacket what) {
        if (sent) return;
        sent = true;
        PacketDistributor.sendToServer(what);
        super.onClose();
    }

    @Override
    public void onClose() { send(RecallPacket.LATER); }
}
