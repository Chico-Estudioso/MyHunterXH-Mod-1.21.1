package com.myhunterxh.client.screen;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.dossier.DossierState;
import com.myhunterxh.dossier.DossierState.Step;
import com.myhunterxh.dossier.Dossiers;
import com.myhunterxh.dossier.Rogue;
import com.myhunterxh.mission.Missions;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.FusionLookPacket.Act;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.profession.Professions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Los expedientes: a la izquierda, los seis; a la derecha, su ficha, con la regla tachada hasta que se encuentran sus pistas. Desde aquí se abre uno, se busca lo
 * que falta y se pone el cebo.
 */
public class DossierScreen extends PickScreen {

    private static final int FIGURE_W = 84, FIGURE_H = 92, RULE_H = 25;
    private static final int[][] BARS = {{70, 38, 92, 24}, {46, 84, 30, 56}, {96, 28, 62, 34}};

    private final @Nullable Screen in;
    private final GuiActor actor = new GuiActor();

    public DossierScreen(@Nullable Screen in) {
        super(Dossiers.tr("title"));
        this.in = in;
        INenCapability cap = ClientNenData.localPlayer();
        if (cap != null && Dossiers.of(cap).rogue() != null) sel = Dossiers.of(cap).rogue().ordinal();
    }

    /** Para las fotos: la ficha de ese. */
    public DossierScreen on(Rogue who) {
        sel = who.ordinal();
        return this;
    }

    private long day() { return this.minecraft == null || this.minecraft.level == null ? 0 : Bounties.day(this.minecraft.level); }

    @Override
    public void onClose() { if (this.minecraft != null) this.minecraft.setScreen(in); }

    private static void send(String action) { PacketDistributor.sendToServer(new PhoneActionPacket("dossier:" + action)); }

    @Override protected int count() { return ClientNenData.localPlayer() == null ? 0 : Rogue.values().length; }
    @Override protected int listW() { return 150; }
    @Override protected int rowH() { return 28; }

    // ── La lista ──────────────────────────────────────────────────────────────

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        INenCapability cap = ClientNenData.localPlayer();
        Rogue who = Rogue.values()[i];
        boolean open = Dossiers.of(cap).rogue() == who;
        Component why = open ? null : Dossiers.refusal(cap, who, day());
        cell(g, x, y, w, h, on, hover, open ? GOLD : why == null ? 0xFF000000 | who.type.getColor() : OFF);
        String grade = Professions.roman(who.grade);
        g.drawString(this.font, grade, x + w - 5 - this.font.width(grade), y + 4, open ? GOLD : OFF, false);
        NenUI.fitText(g, this.font, who.label(), x + 7, y + 4, w - 28, why == null ? TEXT : OFF);
        int times = Dossiers.of(cap).beaten(who);
        Component low = open ? Dossiers.tr("row.open") : why != null ? why : times > 0 ? Dossiers.tr("row.times", times) : Dossiers.tr("row.new");
        NenUI.fitText(g, this.font, low, x + 7, y + 14, w - 14, open ? GOLD : times > 0 && why == null ? GOOD : DIM);
    }

    // ── La ficha ──────────────────────────────────────────────────────────────

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        INenCapability cap = ClientNenData.localPlayer();
        DossierState s = Dossiers.of(cap);
        Rogue who = Rogue.values()[i];
        boolean open = s.rogue() == who;
        stage(g, x, y, FIGURE_W, FIGURE_H, who.type.getColor());
        actor.render(g, who.who.getFirst().actor(), x + 2, y + 6, x + FIGURE_W - 2, y + FIGURE_H - 4, mouseX, mouseY);

        int tx = x + FIGURE_W + 8, tw = w - FIGURE_W - 8;
        NenUI.fitText(g, this.font, Dossiers.name(cap, who), tx, y, tw, GOLD);
        g.drawString(this.font, Component.translatable("nen.type." + who.type.name().toLowerCase(java.util.Locale.ROOT)), tx, y + 11, 0xFF000000 | who.type.getColor(), false);
        int danger = Dossiers.danger(cap, who);
        for (int k = 0; k < 5; k++) g.drawString(this.font, k < danger ? "★" : "☆", x + w - 45 + k * 9, y + 11, k < danger ? BAD : OFF, false);
        lines(g, who.about(), tx, y + 24, tw, 7, DIM);

        int ry = y + FIGURE_H + 5;
        for (Rogue.Clue clue : Rogue.Clue.values()) {
            boolean known = open ? s.knows(clue) : s.beaten(who) > 0;
            cell(g, x, ry, w, RULE_H - 2, known, false, known ? GOOD : OFF);
            if (known) lines(g, who.rule(clue), x + 7, ry + 2, w - 12, 2, TEXT);
            else {
                int bx = x + 7;
                for (int bar : BARS[clue.ordinal()]) {
                    int end = Math.min(x + w - 6, bx + bar);
                    if (end > bx) g.fill(bx, ry + 3, end, ry + 10, 0xFF050507);
                    bx = end + 4;
                }
                NenUI.fitText(g, this.font, Dossiers.tr("clue." + clue.id()), x + 7, ry + 13, w - 12, DIM);
            }
            ry += RULE_H;
        }
        if (open) lines(g, Dossiers.tr("next." + s.step().id()), x, ry + 3, w, 2, GOLD);
        else {
            Missions.Pay pay = Dossiers.worth(cap, who);
            lines(g, Dossiers.tr("pays", pay.jenny(), pay.xp(), Dossiers.points(cap, who)), x, ry + 3, w, 2, DIM);
        }
    }

    // ── Botones ───────────────────────────────────────────────────────────────

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null) return List.of();
        DossierState s = Dossiers.of(cap);
        Rogue who = Rogue.values()[Math.clamp(sel, 0, Rogue.values().length - 1)];
        List<Act> out = new ArrayList<>();
        int x = detailX(), w = detailW(), y = listY() + bodyH() - 18;
        if (s.rogue() != who) {
            Component why = s.isOpen() ? Dossiers.tr("busy") : Dossiers.refusal(cap, who, day());
            out.add(new Act(why == null ? Dossiers.tr("open") : why, x, y, w, 18, why == null, () -> send("open:" + who.id())));
            return out;
        }
        List<String> can = new ArrayList<>();
        if (s.step() != Step.READY) can.add("point");
        if (who.hour != Rogue.Hour.NIGHT) can.add("bait:day");
        can.add("bait:night");
        can.add("drop");
        int each = (w - 4 * (can.size() - 1)) / can.size();
        for (int i = 0; i < can.size(); i++) {
            String act = can.get(i);
            out.add(new Act(Dossiers.tr("do." + act.replace(':', '.')), x + i * (each + 4), y, each, 18, true, () -> {
                send(act);
                if (!act.equals("drop")) this.minecraft.setScreen(null);
            }));
        }
        return out;
    }
}
