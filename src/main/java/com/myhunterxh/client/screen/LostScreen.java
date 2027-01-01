package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.lost.Caller;
import com.myhunterxh.lost.Lost;
import com.myhunterxh.lost.LostState;
import com.myhunterxh.lost.LostState.Step;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.voz.LaVoz;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * La centralita de Estrada: a la izquierda, quien llama; a la derecha, lo que se sabe de esa persona y, si es a quien se busca, lo que ha contado. Desde aquí se pide
 * una llamada, se gastan las preguntas que queden y se le pide a Estrada que diga dónde está.
 */
public class LostScreen extends PickScreen {

    private static final int FIGURE_W = 84, FIGURE_H = 92, VOICE = 0xFFB48CFF;

    private final @Nullable Screen in;
    private final GuiActor actor = new GuiActor();

    public LostScreen(@Nullable Screen in) {
        super(Lost.tr("title"));
        this.in = in;
        LostState s = state();
        if (s != null && s.isOpen()) sel = Math.max(0, callers().indexOf(s.caller()));
    }

    private static @Nullable LostState state() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? null : Lost.of(cap);
    }

    /** Las personas de siempre y, arriba, quien llame por la trama. */
    private static List<Caller> callers() {
        LostState s = state();
        if (s == null) return List.of();
        List<Caller> all = new ArrayList<>(Caller.USUAL);
        if (s.isOpen() && !all.contains(s.caller())) all.addFirst(s.caller());
        return all;
    }

    private long day() { return this.minecraft == null || this.minecraft.level == null ? 0 : Bounties.day(this.minecraft.level); }
    private static boolean isOn(LostState s, Caller who) { return s.isOpen() && s.caller() == who; }
    private static void send(String action) { PacketDistributor.sendToServer(new PhoneActionPacket("lost:" + action)); }

    @Override
    public void onClose() { if (this.minecraft != null) this.minecraft.setScreen(in); }

    @Override protected int count() { return callers().size(); }
    @Override protected int listW() { return 150; }
    @Override protected int rowH() { return 28; }

    // ── La lista ──────────────────────────────────────────────────────────────

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        Caller who = callers().get(i);
        LostState s = state();
        boolean open = isOn(s, who);
        int times = s.found(who);
        cell(g, x, y, w, h, on, hover, open ? GOLD : 0xFF000000 | HunterRole.SEEKER.getColor());
        NenUI.fitText(g, this.font, who.label(), x + 7, y + 4, w - 14, TEXT);
        NenUI.fitText(g, this.font, open ? Lost.tr("row.open") : times > 0 ? Lost.tr("row.times", times) : Lost.tr("row.new"), x + 7, y + 14, w - 14, open ? GOLD : times > 0 ? GOOD : DIM);
    }

    // ── La ficha ──────────────────────────────────────────────────────────────

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        LostState s = state();
        List<Caller> all = callers();
        if (s == null || i >= all.size()) return;
        Caller who = all.get(i);
        boolean voice = who.who == Cast.NORA, open = isOn(s, who);
        stage(g, x, y, FIGURE_W, FIGURE_H, voice ? VOICE & 0xFFFFFF : HunterRole.SEEKER.getColor());
        if (voice) wave(g, x + FIGURE_W / 2, y + FIGURE_H / 2);
        else actor.render(g, who.who.actor(), x + 2, y + 6, x + FIGURE_W - 2, y + FIGURE_H - 4, mouseX, mouseY);

        int tx = x + FIGURE_W + 8, tw = w - FIGURE_W - 8;
        NenUI.fitText(g, this.font, who.label(), tx, y, tw, GOLD);
        int ty = lines(g, who.tr("card"), tx, y + 13, tw, 4, DIM) + 4;
        // En qué no hay que hacerle caso se aprende encontrándole, o preguntándoselo.
        if (who.bad != null) {
            boolean known = s.found(who) > 0 || open && s.hasAsked(who.bad);
            lines(g, known ? Lost.tr("bad", Lost.tr("ask." + who.bad.id() + ".short")) : Lost.tr("bad.unknown"), tx, ty, tw, 2, known ? BAD : OFF);
        }

        int by = y + FIGURE_H + 6;
        cell(g, x, by, w, 62, open, false, open ? GOLD : OFF);
        if (!open) {
            lines(g, s.isOpen() ? Lost.tr("busy", s.caller().label()) : LaVoz.isOver(ClientNenData.localPlayer()) ? Lost.tr("idle.over") : Lost.tr("idle"), x + 8, by + 6, w - 16, 3, DIM);
            NenUI.fitText(g, this.font, Lost.tr("today", s.today(day()), Lost.daily()), x + 8, by + 48, w - 16, DIM);
            return;
        }
        NenUI.fitText(g, this.font, Lost.tr(s.is(Step.ASKING) ? "now.asking" : "now.searching"), x + 8, by + 6, w - 60, GOLD);
        if (ClientNenData.signal() != null) NenUI.signal(g, x + w - 34, by + 4, ClientNenData.signal().strength(), ClientNenData.signal().dead());
        Component notes = Lost.notes(s);
        lines(g, notes.getString().isEmpty() ? Lost.tr(voice && who != Caller.VOICE ? "notes.none" : "notes.ask") : notes, x + 8, by + 19, w - 16, 3, notes.getString().isEmpty() ? DIM : TEXT);
        if (Lost.canAsk(s)) NenUI.fitText(g, this.font, Lost.tr("questions", Lost.QUESTIONS - s.asked()), x + 8, by + 50, w - 16, DIM);
    }

    /** De la voz no hay cara: solo cómo suena. */
    private static void wave(GuiGraphics g, int cx, int cy) {
        double t = Util.getMillis() / 260.0;
        for (int i = -12; i <= 12; i++) {
            int tall = 2 + (int) Math.round((13 - Math.abs(i)) * (0.55 + 0.45 * Math.sin(t + i * 0.9) * Math.cos(t * 0.37 + i * 0.31)) * 1.7);
            g.fill(cx + i * 3 - 1, cy - tall, cx + i * 3 + 1, cy + tall, NenUI.withAlpha(VOICE & 0xFFFFFF, 0xFF - Math.abs(i) * 14));
        }
    }

    // ── Botones ───────────────────────────────────────────────────────────────

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        LostState s = state();
        if (cap == null) return List.of();
        List<Act> out = new ArrayList<>();
        List<String> can = new ArrayList<>();
        if (s.isOpen()) {
            if (Lost.canAsk(s)) can.add("ask");
            if (s.is(Step.SEARCHING) && !s.isAided()) can.add("aid");
            if (Lost.isAnyDay(s.caller())) can.add("drop");
        } else {
            can.add("call");
            if (Lost.canGift(cap, day())) can.add("gift");
        }
        int x = detailX(), w = detailW(), y = listY() + bodyH() - 18, each = can.isEmpty() ? w : (w - 4 * (can.size() - 1)) / can.size();
        for (int i = 0; i < can.size(); i++) {
            String act = can.get(i);
            boolean live = !act.equals("call") || Lost.canCall(cap, day());
            String key = act.equals("gift") ? LaVoz.hasMap(cap) ? "gift.map" : "gift.call" : act.equals("call") && !live ? LaVoz.hasStarted(cap) ? "call.done" : "call.soon" : act.equals("aid") && s.caller().who == Cast.NORA ? "aid.voice" : act;
            out.add(new Act(Lost.tr("do." + key), x + i * (each + 4), y, each, 18, live, () -> {
                send(act);
                if (!act.equals("drop")) this.minecraft.setScreen(null); // sigue al Teléfono
            }));
        }
        return out;
    }
}
