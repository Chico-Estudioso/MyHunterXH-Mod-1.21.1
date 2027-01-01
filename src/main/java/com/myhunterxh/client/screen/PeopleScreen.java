package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import com.myhunterxh.village.Round;
import com.myhunterxh.village.VillageState;
import com.myhunterxh.village.Villages;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;

/** La pestaña de los suyos en el carnet: si ha encontrado la aldea de su raza y cómo lleva el torneo. De quien aún no ha vencido no se cuenta la regla. */
public class PeopleScreen extends NenScreen {

    private static final int W = 420, H = 250;
    private static final int BODY_W = 150, BODY_H = 142;
    private static final int LIST_X = 8 + BODY_W + 10, LIST_W = W - LIST_X - 8;
    private static final int TOP = HEAD + 22, ROW_H = 44, FACE = 34;

    private final Screen parent;
    /** Los que están en la ficha grande: uno o, si pelean juntos, dos. */
    private final List<GuiActor> big = List.of(new GuiActor().greets("greet"), new GuiActor().greets("greet"));
    private final List<GuiActor> faces = Arrays.stream(Round.values()).map(r -> new GuiActor().greets("greet")).toList();
    private int sel = -1;

    public PeopleScreen(Screen parent) {
        super(Component.translatable("screen.myhunterxh.race.title"));
        this.parent = parent;
    }

    private static Component tr(String key, Object... args) { return Component.translatable("village.myhunterxh.card." + key, args); }

    static Component tab() { return tr("tab"); }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int rowY(int i) { return top() + TOP + i * (ROW_H + 4); }
    private String back() { return parent == null ? closeLabel() : "« " + Component.translatable("gui.back").getString(); }
    private long day() { return this.minecraft == null || this.minecraft.level == null ? 0 : this.minecraft.level.getDayTime() / 24_000; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null) return;
        Race race = cap.race().race();
        Hollow home = Villages.of(race);
        VillageState mine = cap.village();
        int l = left(), t = top(), y = t + TOP, color = 0xFF000000 | race.color;
        frame(g, l, t, W, H, race.card(), back(), mouseX, mouseY);
        g.fill(l, t + HEAD - 5, l + W, t + HEAD - 4, color);
        tabs(g, RaceScreen.tabs(race), 3, l + 8, t + HEAD + 2, W - 16, mouseX, mouseY);

        boolean found = home != null && mine.isFound(home);
        int wins = found ? mine.wins(home) : 0;
        Round shown = Round.values()[sel >= 0 ? sel : Math.min(wins, Round.values().length - 1)];
        stage(g, l + 8, y, BODY_W, BODY_H, color);
        NenUI.glow(g, l + 8 + BODY_W / 2, y + BODY_H / 2, 40, race.color, found ? 70 : 25, 6);
        if (found) for (int i = 0; i < shown.who.size(); i++) {
            int each = BODY_W / shown.who.size(), x = l + 8 + i * each;
            big.get(i).render(g, shown.who.get(i).who(home, 0).actor(), x, y + 8, x + each, y + BODY_H - 4, mouseX, mouseY);
        }
        else ghost(g, l + 8 + BODY_W / 2, y + BODY_H / 2, 4);
        g.fill(l + 8, y + BODY_H + 5, l + 8 + BODY_W, t + H - 8, CELL);
        g.fill(l + 8, y + BODY_H + 5, l + 10, t + H - 8, color);
        int sx = l + 16, sy = y + BODY_H + 10, sw = BODY_W - 14;
        if (home == null) {
            g.drawString(this.font, tr("none"), sx, sy, DIM, false);
            lines(g, tr("none.text"), sx, sy + 12, sw, 3, DIM);
        } else if (!found) {
            g.drawString(this.font, tr("hidden"), sx, sy, DIM, false);
            lines(g, tr("hidden.text"), sx, sy + 12, sw, 3, TEXT);
        } else if (mine.isChief(home)) {
            g.drawString(this.font, tr("chief"), sx, sy, GOLD, false);
            lines(g, tr("chief.text"), sx, sy + 12, sw, 3, TEXT);
        } else {
            g.drawString(this.font, tr("wins", wins, Round.values().length), sx, sy, GOLD, false);
            lines(g, tr(mine.isSpent(home, day()) ? "spent" : "next"), sx, sy + 12, sw, 3, TEXT);
        }

        for (Round r : Round.values()) row(g, home, r, found, wins, l + LIST_X, rowY(r.ordinal()), shown == r, mouseX, mouseY, color);
        super.render(g, mouseX, mouseY, partial);
    }

    /** Uno de los cuatro: quién es y, si ya se le ha ganado, con qué. */
    private void row(GuiGraphics g, Hollow home, Round r, boolean found, int wins, int x, int y, boolean on, int mouseX, int mouseY, int color) {
        int i = r.ordinal();
        boolean beaten = i < wins, next = found && i == wins;
        cell(g, x, y, LIST_W, ROW_H, found && on, found && hit(mouseX, mouseY, x, y, LIST_W, ROW_H), beaten ? GOOD : next ? GOLD : OFF);
        stage(g, x + 6, y + 5, FACE, FACE, beaten || next ? color : OFF);
        if (found) faces.get(i).bust(g, r.who.getFirst().who(home, 0).actor(), x + 7, y + 6, x + 5 + FACE, y + 4 + FACE, -12, 0);
        else ghost(g, x + 6 + FACE / 2, y + 5 + FACE / 2, 2);
        int tx = x + FACE + 14, tw = LIST_W - FACE - 20;
        Component state = tr(beaten ? "beaten" : next ? "now" : "later");
        int room = tw - this.font.width(state) - 6;
        NenUI.fitText(g, this.font, found ? name(home, r) : Component.literal("???"), tx, y + 7, room, beaten || next ? TEXT : DIM);
        g.drawString(this.font, state, tx + tw - this.font.width(state), y + 7, beaten ? GOOD : next ? GOLD : OFF, false);
        lines(g, beaten ? tr("rule." + r.id()) : tr(next ? "unknown" : found ? "wait" : "ghost"), tx, y + 19, tw, 2, DIM);
    }

    private static Component name(Hollow home, Round r) {
        Component first = r.who.getFirst().who(home, 0).label();
        return r.who.size() == 1 ? first : tr("both", first, r.who.get(1).who(home, 0).label());
    }

    /** Alguien a quien aún no se conoce. */
    private void ghost(GuiGraphics g, int cx, int cy, float size) {
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(size, size, 1);
        g.drawString(this.font, "?", -this.font.width("?") / 2, -4, OFF, false);
        g.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, back())) {
            onClose();
            return true;
        }
        int at = RaceScreen.tabAt(left() + 8, top() + HEAD + 2, W - 16, mx, my);
        if (at >= 0 && at != 3) {
            click();
            this.minecraft.setScreen(RaceScreen.tab(at, parent));
            return true;
        }
        for (Round r : Round.values()) if (hit(mx, my, left() + LIST_X, rowY(r.ordinal()), LIST_W, ROW_H)) {
            click();
            sel = r.ordinal();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void onClose() { this.minecraft.setScreen(parent); }
}
