package com.myhunterxh.client.screen;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.bounty.BountyState;
import com.myhunterxh.bounty.Look;
import com.myhunterxh.bounty.Poster;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.mission.Missions;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.FusionLookPacket.Act;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.cartel.CartelEnBlanco;
import com.myhunterxh.profession.Professions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Los carteles de «Se busca». Sin ninguno entre manos, los tres de hoy; con uno, lo que se sabe de esa persona, que se va dibujando según aparecen las
 * pistas, y qué toca hacer. Se lee en vivo: al cogerlo o dejarlo cambia sola.
 */
public class WantedScreen extends NenScreen {

    private static final int W = 440, H = 250, GAP = 8, SHEET = 132;
    private static final int PAPER = 0xFFE6D3A6, AGED = 0xFFC8AC74, INK = 0xFF3A2A1C, FADED = 0xFF7A6244, RED = 0xFFA32B22, SHADOW = 0xFF4A3828;
    private static final ResourceLocation NOBODY = MyHunterXH.id("textures/gui/bounty_nobody.png");

    private final @Nullable Screen in;

    public WantedScreen(@Nullable Screen in) {
        super(Bounties.tr("title"));
        this.in = in;
    }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    /** Cuántos papeles hay colgados: los de hoy y, en su trama, el que nadie coge. */
    private int hung() { return daily() + (hangs() ? 1 : 0); }
    private int daily() { return ClientNenData.localPlayer() == null ? Poster.DAILY : Bounties.daily(ClientNenData.localPlayer()); }
    private static boolean hangs() { return ClientNenData.localPlayer() != null && CartelEnBlanco.isHung(ClientNenData.localPlayer()); }
    private int cardW() { return (W - 16 - GAP * (hung() - 1)) / hung(); }
    private int cardX(int i) { return left() + 8 + i * (cardW() + GAP); }

    private long day() { return this.minecraft == null || this.minecraft.level == null ? 0 : Bounties.day(this.minecraft.level); }

    private List<Poster> today() { return this.minecraft == null || this.minecraft.player == null ? List.of() : Poster.today(this.minecraft.player.getUUID(), day(), daily()); }

    @Override
    public void onClose() { if (this.minecraft != null) this.minecraft.setScreen(in); }

    private static void send(String action) { PacketDistributor.sendToServer(new PhoneActionPacket("bounty:" + action)); }

    // ── Dibujo ────────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        int l = left(), t = top();
        frame(g, l, t, W, H, this.title, closeLabel(), mouseX, mouseY);
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null) return;
        BountyState s = Bounties.of(cap);
        Component who = cap.getHunterRole() == HunterRole.BOUNTY ? Bounties.tr("yours", Professions.roman(Professions.grade(cap))) : Bounties.tr("anyone", Bounties.most(cap));
        NenUI.fitText(g, this.font, who, l + 8, t + HEAD + 2, W - 110, DIM);
        Component caught = Bounties.tr("caught", s.caught());
        g.drawString(this.font, caught, l + W - 8 - this.font.width(caught), t + HEAD + 2, s.caught() > 0 ? GOLD : OFF, false);
        if (s.isOpen()) open(g, cap, s, l + 8, t + HEAD + 15);
        else {
            List<Poster> today = today();
            for (int i = 0; i < today.size(); i++) card(g, cap, today.get(i), i, cardX(i), t + HEAD + 15, cardW(), H - HEAD - 23);
            if (hangs()) blank(g, cap, cardX(today.size()), t + HEAD + 15, cardW(), H - HEAD - 23);
        }
        drawActs(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partial);
    }

    /** El papel: viejo por abajo, con los cuatro clavos y «Se busca» arriba. */
    private void paper(GuiGraphics g, int x, int y, int w, int h, boolean on) {
        g.fill(x + 2, y + 2, x + w + 1, y + h + 1, 0x66000000);
        g.fill(x, y, x + w, y + h, SHADOW);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, on ? PAPER : 0xFF9A9080, on ? AGED : 0xFF7C7466);
        for (int i = 0; i < 4; i++) {
            int nx = i % 2 == 0 ? x + 4 : x + w - 6, ny = i < 2 ? y + 4 : y + h - 6;
            g.fill(nx, ny, nx + 2, ny + 2, 0xFF55504A);
        }
        write(g, Bounties.tr("wanted"), x + w / 2, y + 7, 2, on ? RED : 0xFF5A4038);
    }

    /** Un texto centrado al tamaño que se quiera, sin sombra: es tinta. */
    private void write(GuiGraphics g, Component text, int cx, int y, float size, int color) {
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(size, size, 1);
        g.drawString(this.font, text, -this.font.width(text) / 2, 0, color, false);
        g.pose().popPose();
    }

    /** Lo mismo, encogido si no cabe. */
    private void fit(GuiGraphics g, Component text, int cx, int y, int room, int color) { write(g, text, cx, y, Math.min(1, room / (float) Math.max(1, this.font.width(text))), color); }

    private void danger(GuiGraphics g, int danger, int x, int y) {
        for (int i = 0; i < Poster.TOP; i++) g.drawString(this.font, i < danger ? "★" : "☆", x + i * 9, y, i < danger ? RED : FADED, false);
    }

    private void card(GuiGraphics g, INenCapability cap, Poster poster, int index, int x, int y, int w, int h) {
        Component why = Bounties.refusal(cap, index, poster, day());
        paper(g, x, y, w, h, why == null);
        int px = x + w / 2 - 24, py = y + 27;
        g.fill(px - 2, py - 2, px + 50, py + 50, INK);
        g.fillGradient(px - 1, py - 1, px + 49, py + 49, 0xFFD8C08C, 0xFFA88C5C);
        NenUI.image(g, NOBODY, px, py, 48, 48, 0, 0, 32, 32, 32, 32, 0xFFFFFFFF);
        fit(g, poster.name(), x + w / 2, y + 81, w - 12, INK);
        danger(g, poster.danger(), x + w / 2 - 22, y + 91);
        lines(g, poster.crime(), x + 8, y + 103, w - 16, 5, INK);
        if (Bounties.knowsInnocent(cap, poster)) { // un sello que cruza la foto: debajo del delito no cabe
            g.fill(x + 5, py + 34, x + w - 5, py + 47, 0xFF2E6B34);
            fit(g, Bounties.tr("innocent"), x + w / 2, py + 37, w - 16, 0xFFEFFFE8);
        }
        Missions.Pay pay = Bounties.worth(cap, poster.danger());
        fit(g, Bounties.tr("reward", pay.jenny()), x + w / 2, y + h - 47, w - 12, RED);
        fit(g, Bounties.tr(cap.getHunterRole() == HunterRole.BOUNTY ? "reward.more" : "reward.xp", pay.xp(), Bounties.points(poster.danger())), x + w / 2, y + h - 36, w - 12, FADED);
        if (why != null) fit(g, why, x + w / 2, y + h - 17, w - 10, INK);
    }

    /** El que nadie coge: sin nombre, sin cara y sin delito. */
    private void blank(GuiGraphics g, INenCapability cap, int x, int y, int w, int h) {
        paper(g, x, y, w, h, true);
        int px = x + w / 2 - 24, py = y + 27;
        g.fill(px - 2, py - 2, px + 50, py + 50, INK);
        g.fillGradient(px - 1, py - 1, px + 49, py + 49, 0xFFD8C08C, 0xFFA88C5C);
        fit(g, Plot.CARTEL.tr("2.card.name"), x + w / 2, y + 81, w - 12, FADED);
        lines(g, Plot.CARTEL.tr("2.card.crime"), x + 8, y + 103, w - 16, 3, FADED);
        fit(g, Bounties.tr("reward", CartelEnBlanco.pays(cap)), x + w / 2, y + h - 47, w - 12, RED);
    }

    // ── El que se lleva ───────────────────────────────────────────────────────

    private void open(GuiGraphics g, INenCapability cap, BountyState s, int x, int y) {
        Poster poster = s.poster();
        if (poster == null) return;
        Look wanted = poster.open().wanted();
        int h = H - HEAD - 23;
        paper(g, x, y, SHEET, h, true);
        person(g, s, wanted, x + SHEET / 2, y + 30);
        fit(g, poster.name(), x + SHEET / 2, y + h - 29, SHEET - 12, INK);
        danger(g, poster.danger(), x + SHEET / 2 - 22, y + h - 17);

        int cx = x + SHEET + 12, w = W - 16 - SHEET - 12;
        int ty = lines(g, poster.crime(), cx, y, w, 3, DIM) + 5;
        for (BountyState.Clue clue : BountyState.Clue.values()) {
            boolean known = s.knows(clue);
            Component what = !known ? Bounties.tr("clue." + clue.id() + ".how") : switch (clue) {
                case OUTFIT -> wanted.outfit().label();
                case TRINKET -> wanted.trinket().label();
                case AURA -> Bounties.colour(wanted.aura());
            };
            cell(g, cx, ty, w, 21, known, false, known ? GOOD : OFF);
            g.drawString(this.font, Bounties.tr("clue." + clue.id()), cx + 7, ty + 2, known ? GOLD : OFF, false);
            NenUI.fitText(g, this.font, what, cx + 7, ty + 11, w - 14, known ? TEXT : DIM);
            ty += 23;
        }
        ty += 3;
        g.drawString(this.font, Bounties.tr("now"), cx, ty, GOLD, false);
        ty = lines(g, Bounties.tr("next." + s.step().id()), cx, ty + 11, w, 4, TEXT) + 3;
        Missions.Pay pay = Bounties.worth(cap, poster.danger()), less = Bounties.less(cap, poster.danger());
        lines(g, Bounties.tr("pays", pay.jenny(), pay.xp(), less.jenny(), less.xp()), cx, ty, w, 2, DIM);
    }

    /** Quien se busca, de lo que se sabe: la silueta, su ropa, lo que lleva y su aura. La cara no la sabe nadie. */
    private void person(GuiGraphics g, BountyState s, Look wanted, int cx, int y) {
        boolean dressed = s.knows(BountyState.Clue.OUTFIT);
        if (s.knows(BountyState.Clue.AURA)) for (int i = 0; i < 3; i++) NenUI.glow(g, cx, y + 30 + i * 28, 40, wanted.aura().getColor(), 46, 6);
        int k = 4;
        part(g, wanted, dressed, cx - 4 * k, y, 8, 8, 8, 8, 40, 8, k); // la cabeza
        part(g, wanted, dressed, cx - 4 * k, y + 8 * k, 20, 20, 8, 12, 20, 36, k);
        part(g, wanted, dressed, cx - 8 * k, y + 8 * k, 44, 20, 4, 12, 44, 36, k);
        part(g, wanted, dressed, cx + 4 * k, y + 8 * k, 44, 20, 4, 12, 44, 36, k); // los dos brazos son el mismo dibujo, como en su modelo
        part(g, wanted, dressed, cx - 4 * k, y + 20 * k, 4, 20, 4, 12, 4, 36, k);
        part(g, wanted, dressed, cx, y + 20 * k, 4, 20, 4, 12, 4, 36, k);
        g.fill(cx - 4 * k + 2, y + 2, cx + 4 * k - 2, y + 8 * k - 1, dressed ? 0xD82A2018 : SHADOW);
        write(g, Component.literal("?"), cx + 1, y + 9, 2, AGED);
        if (s.knows(BountyState.Clue.TRINKET)) item(g, wanted.trinket().stack(), cx - 8 * k - 10, y + 17 * k, 28);
    }

    private static void part(GuiGraphics g, Look wanted, boolean dressed, int x, int y, int u, int v, int w, int h, int overU, int overV, int k) {
        if (!dressed) {
            g.fill(x, y, x + w * k, y + h * k, SHADOW);
            return;
        }
        NenUI.image(g, wanted.texture(), x, y, w * k, h * k, u, v, w, h, 64, 64, 0xFFFFFFFF);
        NenUI.image(g, wanted.texture(), x, y, w * k, h * k, overU, overV, w, h, 64, 64, 0xFFFFFFFF);
    }

    // ── Botones ───────────────────────────────────────────────────────────────

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null) return List.of();
        List<Act> out = new ArrayList<>();
        int y = top() + H - 28;
        if (Bounties.of(cap).isOpen()) {
            int x = left() + 8 + SHEET + 12, w = (W - 16 - SHEET - 12 - 6) / 2;
            out.add(new Act(Bounties.tr("point"), x, y, w, 18, true, () -> { send("point"); onClose(); }));
            out.add(new Act(Bounties.tr("drop"), x + w + 6, y, w, 18, true, () -> send("drop")));
            return out;
        }
        List<Poster> today = today();
        for (int i = 0; i < today.size(); i++) {
            String take = "take:" + i;
            if (Bounties.refusal(cap, i, today.get(i), day()) == null) out.add(new Act(Bounties.tr("take"), cardX(i) + 8, y + 1, cardW() - 16, 16, true, () -> send(take)));
        }
        if (hangs()) out.add(new Act(Plot.CARTEL.tr("2.card.take"), cardX(today.size()) + 8, y + 1, cardW() - 16, 16, true, () -> PacketDistributor.sendToServer(new PhoneActionPacket("plot:take"))));
        return out;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, closeLabel())) {
            onClose();
            return true;
        }
        return press(mx, my) || super.mouseClicked(mx, my, button);
    }
}
