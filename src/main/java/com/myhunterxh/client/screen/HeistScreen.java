package com.myhunterxh.client.screen;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.heist.Crew;
import com.myhunterxh.heist.HeistState;
import com.myhunterxh.heist.HeistState.Step;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.nombre.ElNombre;
import com.myhunterxh.squad.Place;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * El plano de un golpe: a la izquierda, adónde; a la derecha, tu propio cartel, lo que hay allí y los tres de la banda, que se pinchan para elegir a los dos que
 * van. Quien se queda fuera, se queda fuera.
 */
public class HeistScreen extends PickScreen {

    private static final int POSTER_W = 76, POSTER_H = 84, CREW_H = 92, GAPS = 4, FACE = 34;
    private static final int PAPER = 0xFFE6D3A6, AGED = 0xFFC8AC74, INK = 0xFF3A2A1C, RED = 0xFFA32B22;

    /** Los que fueron la última vez. */
    private static int picked = Crew.TINO.bit() | Crew.MAGDA.bit();

    private final @Nullable Screen in;
    private final List<GuiActor> actors = Arrays.stream(Crew.values()).map(c -> new GuiActor().greets("greet")).toList();

    public HeistScreen(@Nullable Screen in) {
        super(Heists.tr("title"));
        this.in = in;
        HeistState s = state();
        if (s != null && s.isOpen()) sel = s.isHard() ? Heists.PLACES.size() : Math.max(0, Heists.PLACES.indexOf(s.place()));
    }

    private static @Nullable HeistState state() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? null : Heists.of(cap);
    }

    private long day() { return this.minecraft == null || this.minecraft.level == null ? 0 : Bounties.day(this.minecraft.level); }
    private static boolean isHard(int i) { return i == Heists.PLACES.size(); }
    private static Place place(int i) { return isHard(i) ? Place.FORTRESS : Heists.PLACES.get(i); }
    private static boolean isOn(HeistState s, int i) { return s.isOpen() && s.isHard() == isHard(i) && s.place() == place(i); }

    @Override
    public void onClose() { if (this.minecraft != null) this.minecraft.setScreen(in); }

    /** Los tres sitios y, para quien lleva el nombre, el que no se puede dar. */
    @Override protected int count() { return Heists.PLACES.size() + (ClientNenData.localPlayer() != null && ElNombre.isNobody(ClientNenData.localPlayer()) ? 1 : 0); }
    @Override protected int listW() { return 128; }
    @Override protected int rowH() { return 32; }

    // ── La lista ──────────────────────────────────────────────────────────────

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        HeistState s = state();
        boolean open = isOn(s, i), left = isHard(i) ? s.hasHard(day()) : s.today(day()) < Heists.daily();
        cell(g, x, y, w, h, on, hover, open ? GOLD : isHard(i) ? BAD : 0xFF000000 | HunterRole.OUTLAW.getColor());
        NenUI.fitText(g, this.font, isHard(i) ? Heists.tr("hard") : place(i).label(), x + 7, y + 5, w - 14, TEXT);
        NenUI.fitText(g, this.font, Heists.tr(open ? "row.open" : left ? "row.ready" : "row.done"), x + 7, y + 16, w - 14, open ? GOLD : left ? GOOD : DIM);
    }

    // ── El plano ──────────────────────────────────────────────────────────────

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        HeistState s = state();
        INenCapability cap = ClientNenData.localPlayer();
        if (s == null || cap == null) return;
        poster(g, cap, s, x, y);
        int tx = x + POSTER_W + 8, tw = w - POSTER_W - 8;
        NenUI.fitText(g, this.font, isHard(i) ? Heists.tr("hard") : place(i).label(), tx, y, tw, GOLD);
        int ty = lines(g, Heists.tr("about." + (isHard(i) ? "hard" : place(i).id)), tx, y + 13, tw, 5, DIM) + 4;
        NenUI.fitText(g, this.font, Heists.tr("record", s.done(), s.clean()), tx, Math.max(ty, y + POSTER_H - 10), tw, DIM);

        int cy = crewY(y), each = crewW(w), crew = s.isOpen() ? s.crew() : Heists.crew(cap, picked);
        if (isHard(i)) {
            cell(g, x, cy, w, CREW_H, false, false, BAD);
            lines(g, Heists.tr(s.isOpen() && s.isHard() ? "open.hard" : "hard.how"), x + 8, cy + 8, w - 16, 7, TEXT);
            return;
        }
        for (Crew c : Crew.values()) {
            int cx = x + c.ordinal() * (each + GAPS);
            boolean goes = c.isIn(crew), hover = !s.isOpen() && !ElNombre.isFree(cap) && hit(mouseX, mouseY, cx, cy, each, CREW_H);
            cell(g, cx, cy, each, CREW_H, goes, hover, goes ? GOLD : OFF);
            actors.get(c.ordinal()).render(g, c.who.actor(), cx + 4, cy + 3, cx + 4 + FACE, cy + 46, mouseX, mouseY);
            NenUI.fitText(g, this.font, c.who.label(), cx + FACE + 8, cy + 10, each - FACE - 12, goes ? TEXT : DIM);
            NenUI.fitText(g, this.font, Heists.tr(goes ? "goes" : "stays"), cx + FACE + 8, cy + 22, each - FACE - 12, goes ? GOOD : OFF);
            lines(g, c.what(), cx + 6, cy + 49, each - 10, 4, goes ? TEXT : DIM);
        }
    }

    private static int crewY(int y) { return y + POSTER_H + 6; }
    private static int crewW(int w) { return (w - GAPS * (Crew.values().length - 1)) / Crew.values().length; }

    /** Tu propio cartel: la firma en grande, del color de tu aura, y lo que ofrecen. */
    private void poster(GuiGraphics g, INenCapability cap, HeistState s, int x, int y) {
        g.fill(x + 2, y + 2, x + POSTER_W + 2, y + POSTER_H + 2, 0x66000000);
        g.fillGradient(x, y, x + POSTER_W, y + POSTER_H, PAPER, AGED);
        ink(g, Bounties.tr("wanted"), x + POSTER_W / 2, y + 6, Math.min(1.5F, (POSTER_W - 8) / (float) this.font.width(Bounties.tr("wanted"))), RED);
        g.fill(x + 14, y + 21, x + POSTER_W - 14, y + 62, INK);
        ink(g, Component.literal(ElNombre.sign(cap).glyph), x + POSTER_W / 2, y + 28, 3.4F, 0xFF000000 | cap.auraColor());
        ink(g, Heists.tr("offer", Heists.price(s)), x + POSTER_W / 2, y + 68, Math.min(1, (POSTER_W - 8) / (float) this.font.width(Heists.tr("offer", Heists.price(s)))), INK);
    }

    private void ink(GuiGraphics g, Component text, int cx, int y, float size, int color) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(size, size, 1);
        g.drawString(this.font, text, -this.font.width(text) / 2, 0, color, false);
        g.pose().popPose();
    }

    // ── Elegir ────────────────────────────────────────────────────────────────

    /** Va o no va. Si con ese serían tres, se queda fuera el primero que se eligió. */
    @Override
    protected boolean headClick(double mx, double my) {
        HeistState s = state();
        INenCapability cap = ClientNenData.localPlayer();
        if (s == null || cap == null || s.isOpen() || ElNombre.isFree(cap) || isHard(sel)) return false;
        int each = crewW(detailW());
        for (Crew c : Crew.values()) {
            if (!hit(mx, my, detailX() + c.ordinal() * (each + GAPS), crewY(listY()), each, CREW_H)) continue;
            picked ^= c.bit();
            if (Integer.bitCount(picked) > Crew.GO) for (Crew o : Crew.values()) if (o != c && o.isIn(picked)) {
                picked ^= o.bit();
                break;
            }
            actors.get(c.ordinal()).play("greet");
            click();
            return true;
        }
        return false;
    }

    @Override
    protected List<Act> acts() {
        HeistState s = state();
        INenCapability cap = ClientNenData.localPlayer();
        if (s == null || cap == null) return List.of();
        int x = detailX(), w = detailW(), y = listY() + bodyH() - 18;
        if (s.isOpen()) return List.of(new Act(Heists.tr(s.is(Step.FLEEING) ? "do.run" : "do.drop"), x, y, w, 18, !s.is(Step.FLEEING), () -> send("drop")));
        boolean hard = isHard(sel), can = hard ? Heists.canDare(cap, day()) : Heists.canPlan(cap, day());
        String key = !can ? hard || s.today(day()) >= Heists.daily() && ElNombre.hasCrew(cap) ? "done" : "soon" : !hard && !Heists.isCrew(cap, picked) ? "two" : "go";
        return List.of(new Act(Heists.tr("do." + key), x, y, w, 18, key.equals("go"), () -> {
            send(hard ? "hard:" + place(sel).id : "go:" + place(sel).id + ":" + Heists.crew(cap, picked));
            this.minecraft.setScreen(null);
        }));
    }

    private static void send(String action) { PacketDistributor.sendToServer(new PhoneActionPacket("heist:" + action)); }
}
