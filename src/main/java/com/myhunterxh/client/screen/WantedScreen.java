package com.myhunterxh.client.screen;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.bounty.BountyState;
import com.myhunterxh.bounty.Look;
import com.myhunterxh.bounty.Poster;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.client.ui.WantedSheet;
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
 * Los carteles de «Se busca». Sin ninguno entre manos, los de hoy colgados en fila y, debajo, lo que pone del que se haya elegido; con uno, el cartel en
 * grande, lo que se sabe de esa persona, que se va dibujando según aparecen las pistas, y qué toca hacer. Se lee en vivo: al cogerlo o dejarlo cambia sola.
 */
public class WantedScreen extends NenScreen {

    private static final int W = 440, H = 250, SHEET = 100, BIG = 132, NOTE = 50, SIDE = 124;
    /** Lo que ocupa la figura de quien se busca, a la izquierda de las pistas. */
    private static final int FIGURE = 46;
    private static final int SHADOW = 0xFF4A3828, CLOSED = 0xFF8E8A86;

    private final @Nullable Screen in;
    private int chosen = -1;

    public WantedScreen(@Nullable Screen in) {
        super(Bounties.tr("title"));
        this.in = in;
    }

    private int left() { return (this.width - W) / 2; }
    private int top() { return (this.height - H) / 2; }
    private int row() { return top() + HEAD + 15; }
    private int note() { return row() + WantedSheet.tall(SHEET) + 4; }
    /** Cuántos papeles hay colgados: los de hoy y, en su trama, el que nadie coge. */
    private int hung() { return daily() + (hangs() ? 1 : 0); }
    private int daily() { return ClientNenData.localPlayer() == null ? Poster.DAILY : Bounties.daily(ClientNenData.localPlayer()); }
    private static boolean hangs() { return ClientNenData.localPlayer() != null && CartelEnBlanco.isHung(ClientNenData.localPlayer()); }
    private int cardX(int i) {
        int gap = hung() > 3 ? 8 : 24;
        return left() + (W - hung() * SHEET - (hung() - 1) * gap) / 2 + i * (SHEET + gap);
    }

    private long day() { return this.minecraft == null || this.minecraft.level == null ? 0 : Bounties.day(this.minecraft.level); }

    private List<Poster> today() { return this.minecraft == null || this.minecraft.player == null ? List.of() : Poster.today(this.minecraft.player.getUUID(), day(), daily()); }

    @Override
    public void onClose() { if (this.minecraft != null) this.minecraft.setScreen(in); }

    /** El que se está leyendo: el que se haya tocado. Sin tocar ninguno, el que nadie coge, que cuelga al final y es lo que toca; y si no, el primero que se pueda coger. */
    private int chosen(INenCapability cap, List<Poster> today) {
        if (chosen >= 0 && chosen < hung()) return chosen;
        if (hangs()) return today.size();
        for (int i = 0; i < today.size(); i++) if (Bounties.refusal(cap, i, today.get(i), day()) == null) return i;
        return 0;
    }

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
        if (s.isOpen()) open(g, cap, s, l + 8, row());
        else board(g, cap, mouseX, mouseY);
        drawActs(g, mouseX, mouseY);
        super.render(g, mouseX, mouseY, partial);
    }

    private void danger(GuiGraphics g, int danger, int x, int y) {
        for (int i = 0; i < Poster.TOP; i++) g.drawString(this.font, i < danger ? "★" : "☆", x + i * 9, y, i < danger ? GOLD : OFF, false);
    }

    /** Los papeles, colgados. */
    private void board(GuiGraphics g, INenCapability cap, int mouseX, int mouseY) {
        List<Poster> today = today();
        int reading = chosen(cap, today), y = row(), h = WantedSheet.tall(SHEET);
        for (int i = 0; i < hung(); i++) {
            int x = cardX(i);
            Poster poster = i < today.size() ? today.get(i) : null;
            boolean open = poster == null || Bounties.refusal(cap, i, poster, day()) == null;
            WantedSheet.draw(g, x, y, SHEET, poster == null ? -1 : poster.portrait(), poster == null ? CartelEnBlanco.pays(cap) : Bounties.worth(cap, poster.danger()).jenny(), open ? 0xFFFFFFFF : CLOSED);
            if (poster != null && Bounties.knowsInnocent(cap, poster)) innocent(g, x, y, SHEET);
            if (i == reading) g.renderOutline(x - 2, y - 2, SHEET + 4, h + 4, GOLD);
            else if (hit(mouseX, mouseY, x, y, SHEET, h)) g.renderOutline(x - 2, y - 2, SHEET + 4, h + 4, EDGE);
        }
        if (hung() > 0) note(g, cap, today, reading);
    }

    /** Un sello que cruza la foto. */
    private void innocent(GuiGraphics g, int x, int y, int w) {
        int at = y + WantedSheet.photoY(w) + WantedSheet.photoH(w) * 2 / 3;
        g.fill(x + 5, at, x + w - 5, at + 13, 0xFF2E6B34);
        Component text = Bounties.tr("innocent");
        float size = Math.min(1, (w - 16) / (float) Math.max(1, this.font.width(text)));
        g.pose().pushPose();
        g.pose().translate(x + w / 2.0F, at + 3, 0);
        g.pose().scale(size, size, 1);
        g.drawString(this.font, text, -this.font.width(text) / 2, 0, 0xFFEFFFE8, false);
        g.pose().popPose();
    }

    /** Lo que pone en el que se está leyendo: quién es, qué ha hecho y qué se gana. El que nadie coge no tiene ni nombre ni delito. */
    private void note(GuiGraphics g, INenCapability cap, List<Poster> today, int reading) {
        int x = left() + 8, y = note(), w = W - 16, room = w - SIDE - 20;
        Poster poster = reading < today.size() ? today.get(reading) : null;
        cell(g, x, y, w, NOTE, true, false, GOLD);
        Component name = poster == null ? Plot.CARTEL.tr("2.card.name") : poster.name();
        NenUI.fitText(g, this.font, name, x + 9, y + 5, room - 50, GOLD);
        if (poster != null) danger(g, poster.danger(), x + 15 + Math.min(room - 50, this.font.width(name)), y + 5);
        lines(g, poster == null ? Plot.CARTEL.tr("2.card.crime") : poster.crime(), x + 9, y + 16, room, 2, TEXT);
        Component pays;
        if (poster == null) pays = Bounties.tr("reward", CartelEnBlanco.pays(cap));
        else {
            Missions.Pay pay = Bounties.worth(cap, poster.danger());
            pays = Bounties.tr(cap.getHunterRole() == HunterRole.BOUNTY ? "reward.more" : "reward.xp", pay.jenny(), pay.xp(), Bounties.points(poster.danger()));
        }
        NenUI.fitText(g, this.font, pays, x + 9, y + 38, room, DIM);
        Component why = poster == null ? null : Bounties.refusal(cap, reading, poster, day());
        if (why != null) lines(g, why, x + w - SIDE - 4, y + 16, SIDE, 2, BAD);
    }

    // ── El que se lleva ───────────────────────────────────────────────────────

    private void open(GuiGraphics g, INenCapability cap, BountyState s, int x, int y) {
        Poster poster = s.poster();
        if (poster == null) return;
        Look wanted = poster.open().wanted();
        Missions.Pay pay = Bounties.worth(cap, poster.danger()), less = Bounties.less(cap, poster.danger());
        WantedSheet.draw(g, x, y, BIG, poster.portrait(), pay.jenny(), 0xFFFFFFFF);
        if (Bounties.knowsInnocent(cap, poster)) innocent(g, x, y, BIG);

        int cx = x + BIG + 12, w = W - 16 - BIG - 12;
        NenUI.fitText(g, this.font, poster.name(), cx, y, w - 54, GOLD);
        danger(g, poster.danger(), cx + w - 45, y);
        int ty = lines(g, poster.crime(), cx, y + 11, w, 2, DIM) + 4;
        person(g, s, wanted, poster.portrait(), cx + 20, ty + 2);
        cx += FIGURE;
        w -= FIGURE;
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
        cx -= FIGURE;
        w += FIGURE;
        g.drawString(this.font, Bounties.tr("now"), cx, ty, GOLD, false);
        ty = lines(g, Bounties.tr("next." + s.step().id()), cx, ty + 11, w, 4, TEXT) + 3;
        lines(g, Bounties.tr("pays", pay.jenny(), pay.xp(), less.jenny(), less.xp()), cx, ty, w, 2, DIM);
    }

    /** Quien se busca, de lo que se sabe: la cara del cartel y, según las pistas, su ropa, lo que lleva y su aura. De qué color es el pelo, la piel y los ojos no lo dice nadie: aquí tampoco. */
    private void person(GuiGraphics g, BountyState s, Look wanted, int portrait, int cx, int y) {
        boolean dressed = s.knows(BountyState.Clue.OUTFIT);
        if (s.knows(BountyState.Clue.AURA)) for (int i = 0; i < 3; i++) NenUI.glow(g, cx, y + 14 + i * 16, 22, wanted.aura().getColor(), 46, 6);
        int k = 2;
        part(g, wanted, dressed, cx - 4 * k, y + 8 * k, 20, 20, 8, 12, 20, 36, k);
        part(g, wanted, dressed, cx - 8 * k, y + 8 * k, 44, 20, 4, 12, 44, 36, k);
        part(g, wanted, dressed, cx + 4 * k, y + 8 * k, 44, 20, 4, 12, 44, 36, k); // los dos brazos son el mismo dibujo, como en su modelo
        part(g, wanted, dressed, cx - 4 * k, y + 20 * k, 4, 20, 4, 12, 4, 36, k);
        part(g, wanted, dressed, cx, y + 20 * k, 4, 20, 4, 12, 4, 36, k);
        WantedSheet.head(g, portrait, cx - 4 * k, y, 8 * k);
        if (dressed) NenUI.image(g, WantedSheet.outfit(wanted.outfit()), cx - 4 * k, y, 8 * k, 8 * k, 40, 8, 8, 8, 64, 64, 0xFFFFFFFF); // el sombrero, las gafas
        if (s.knows(BountyState.Clue.TRINKET)) item(g, wanted.trinket().stack(), cx - 8 * k - 4, y + 17 * k, 14);
    }

    private static void part(GuiGraphics g, Look wanted, boolean dressed, int x, int y, int u, int v, int w, int h, int overU, int overV, int k) {
        if (!dressed) {
            g.fill(x, y, x + w * k, y + h * k, SHADOW);
            return;
        }
        ResourceLocation cloth = WantedSheet.outfit(wanted.outfit());
        NenUI.image(g, cloth, x, y, w * k, h * k, u, v, w, h, 64, 64, 0xFFFFFFFF);
        NenUI.image(g, cloth, x, y, w * k, h * k, overU, overV, w, h, 64, 64, 0xFFFFFFFF);
    }

    // ── Botones ───────────────────────────────────────────────────────────────

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null) return List.of();
        List<Act> out = new ArrayList<>();
        int y = top() + H - 28;
        if (Bounties.of(cap).isOpen()) {
            int x = left() + 8 + BIG + 12, w = (W - 16 - BIG - 12 - 6) / 2;
            out.add(new Act(Bounties.tr("point"), x, y, w, 18, true, () -> { send("point"); onClose(); }));
            out.add(new Act(Bounties.tr("drop"), x + w + 6, y, w, 18, true, () -> send("drop")));
            return out;
        }
        if (hung() == 0) return out;
        List<Poster> today = today();
        int i = chosen(cap, today), x = left() + W - 8 - SIDE - 4;
        if (i >= today.size()) out.add(new Act(Plot.CARTEL.tr("2.card.take"), x, note() + 16, SIDE, 18, true, () -> PacketDistributor.sendToServer(new PhoneActionPacket("plot:take"))));
        else if (Bounties.refusal(cap, i, today.get(i), day()) == null) out.add(new Act(Bounties.tr("take"), x, note() + 16, SIDE, 18, true, () -> send("take:" + i)));
        return out;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, left() + 6, top() + 3, closeLabel())) {
            onClose();
            return true;
        }
        if (press(mx, my)) return true;
        INenCapability cap = ClientNenData.localPlayer();
        if (cap != null && !Bounties.of(cap).isOpen()) for (int i = 0; i < hung(); i++) {
            if (!hit(mx, my, cardX(i), row(), SHEET, WantedSheet.tall(SHEET))) continue;
            chosen = i;
            click();
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }
}
