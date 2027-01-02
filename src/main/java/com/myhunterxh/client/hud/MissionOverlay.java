package com.myhunterxh.client.hud;

import com.myhunterxh.client.ClientMissions;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.NenCombatBar;
import com.myhunterxh.client.party.ClientParty;
import com.myhunterxh.client.screen.ContractScreen;
import com.myhunterxh.client.speech.SpeechOverlay;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.MissionSide;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.custom.HatsuLookup;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.lost.Lost;
import com.myhunterxh.lost.LostState;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.NextTechnique;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.mission.Missions;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.system.StarTrials;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.network.AlarmPacket;
import com.myhunterxh.network.SignalPacket;
import com.myhunterxh.network.TombPacket;
import com.myhunterxh.story.ExamKit;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.story.StoryGuide;
import com.myhunterxh.tomb.Tombs;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * El panel de misiones: qué toca ahora, o la que se haya elegido seguir en el Teléfono, hacia dónde y el encargo que se lleva. La brújula va dentro. Nunca se pone arriba en el centro, que es donde otros
 * mods enseñan el bloque o la criatura que se mira, y se encoge si alguien habla o hay otro panel debajo. El rumbo lo guarda el servidor:
 * {@link com.myhunterxh.phone.Compass}.
 */
public final class MissionOverlay implements LayeredDraw.Layer {

    public static final int W = 142;
    /** A la derecha, por debajo de los efectos de Minecraft; a la izquierda, por debajo del rango y del entrenamiento. */
    private static final int RIGHT_TOP = 62, LEFT_TOP = 54, MARGIN = 6;
    /** Lo que ocupan la cabecera con su primera línea, la brújula, y lo que va debajo de cada uno. */
    private static final int HEAD = 29, NEEDLE = 17, SIGNAL = 15, LINE = 10, ROW = 11, PAD = 3, MOST_LINES = 3, MOST_NOTES = 2, WALL = 5;
    private static final int BACK = 0xB00C0A12, CYAN = 0xFF55CCFF, GOLD = 0xFFFFD23C, TEXT = 0xFFE4E4EE, DIM = 0xFF9A9AAC, GOOD = 0xFF8FE6A0, CALL = 0xFF9AD8C0, CALM = 0xFFB9A6D8, ALERT = 0xFFFF6B5E, STONE = 0xFFE0C48A;
    private static final double THERE = 6;
    private static final long CHEER = 3500;

    /** Hasta dónde ha llegado este fotograma, para lo que va debajo. Cero si no se ha dibujado. */
    private static int bottom;
    private static boolean onLeft;

    /** La primera misión que había, para notar que se ha cumplido. */
    private static @Nullable FirstStep last;
    private static @Nullable Component cheered;
    private static long cheeredAt;

    private record Row(Component what, String amount, boolean met) {}

    /** Lo que cuenta el panel, sin la brújula. {@code goal} es el nombre de una misión; si no hay, {@code lines} la explica. */
    private record View(int color, Component title, String count, @Nullable Component goal, String amount, List<FormattedText> lines, List<Row> rows) {}

    /** Por debajo del panel, si está en ese lado; si no, {@code y}. */
    public static int below(boolean left, int y) { return bottom > 0 && onLeft == left ? Math.max(y, bottom + 4) : y; }

    /** Hasta dónde llega ahora mismo; cero si no está. */
    public static int bottom() { return bottom; }

    public static void forget() {
        last = null;
        cheered = null;
        bottom = 0;
    }

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        bottom = 0;
        Minecraft mc = Minecraft.getInstance();
        INenCapability cap = ClientNenData.localPlayer();
        if (mc.player == null || mc.options.hideGui || cap == null || arrived(mc)) return;
        boolean chat = mc.screen instanceof ChatScreen;
        if (mc.screen != null && !chat || mc.getDebugOverlay().showDebugScreen()) return;
        cheer(mc, cap);

        MissionSide side = NenConfig.COMMON.missionPanel.get();
        onLeft = side == MissionSide.IZQUIERDA && !NamelessOverlay.isShown(mc);
        BlockPos goal = ClientNenData.gpsTarget();
        View view = NenConfig.COMMON.missionPanelOn.get() ? view(mc, cap) : null;
        SignalPacket signal = Lost.of(cap).is(LostState.Step.SEARCHING) ? ClientNenData.signal() : null;
        AlarmPacket alarm = signal == null ? ClientNenData.alarm() : null;
        TombPacket tomb = signal == null && alarm == null ? ClientNenData.tomb() : null;
        if (goal == null && view == null && signal == null && alarm == null && tomb == null) return;

        int x = onLeft ? MARGIN : g.guiWidth() - W - MARGIN, y = onLeft ? LEFT_TOP : RIGHT_TOP, room = floor(mc, g, delta, x) - y;
        if (TitleFit.covers(mc, g, x, x + W, delta.getGameTimeDeltaPartialTick(false))) return; // el cartel grande, un momento, va antes
        // Lo que se busca va lo primero: sin las rayas no se encuentra a nadie.
        List<FormattedText> notes = signal == null && tomb == null ? List.of() : mc.font.getSplitter().splitLines(tomb != null ? tomb.line() : Lost.notes(Lost.of(cap)), W - 14, Style.EMPTY);
        int told = signal == null && alarm == null && tomb == null || room < SIGNAL + PAD ? 0 : SIGNAL + LINE * Math.min(Math.min(tomb != null ? WALL : MOST_NOTES, notes.size()), (room - SIGNAL - PAD) / LINE);
        room -= told;
        boolean needle = goal != null && room >= NEEDLE + PAD, head = view != null && room >= HEAD + PAD + (needle ? NEEDLE : 0);
        if (!needle && !head && told == 0) return;
        int left = room - PAD - (head ? HEAD : 0) - (needle ? NEEDLE : 0);
        int more = head ? Math.max(0, Math.min(Math.min(MOST_LINES, view.lines.size()) - 1, left / LINE)) : 0;
        int rows = head ? Math.max(0, Math.min(view.rows.size(), (left - more * LINE) / ROW)) : 0;
        int h = (head ? HEAD + more * LINE + rows * ROW : 0) + (needle ? NEEDLE : 0) + told + PAD, color = head ? view.color : needle ? CYAN : signal != null ? CALL : tomb != null ? STONE : alarm != null && alarm.seen() ? ALERT : CALM;
        g.fill(x, y, x + W, y + h, BACK);
        g.fill(x, y, x + 2, y + h, color);
        bottom = y + h;
        if (head) y = head(g, mc.font, view, more + 1, x, y);
        if (needle) {
            needle(g, mc, goal, x, y + 1, delta);
            y += NEEDLE;
        }
        for (int i = 0; i < rows; i++, y += ROW) row(g, mc.font, view.rows.get(i), x, y + 2);
        if (told > 0 && tomb != null) tomb(g, mc.font, tomb, notes, (told - SIGNAL) / LINE, x, y);
        else if (told > 0 && signal == null) alarm(g, mc.font, alarm, x, y);
        else if (told > 0) signal(g, mc.font, Lost.of(cap).caller().label(), signal, notes, (told - SIGNAL) / LINE, x, y);
    }

    /** Hasta dónde puede bajar sin tapar a nadie. */
    private static int floor(Minecraft mc, GuiGraphics g, DeltaTracker delta, int x) {
        float partial = delta.getGameTimeDeltaPartialTick(false);
        int gyo = GyoReadingOverlay.isOver(mc, g, x, x + W, partial) ? GyoReadingOverlay.top(g) - 2 : g.guiHeight();
        if (onLeft) return Math.min(gyo, ClientParty.others().isEmpty() ? g.guiHeight() - 104 : LEFT_TOP + HEAD + NEEDLE + PAD); // el medallón, o el grupo
        int floor = Math.min(gyo, g.guiHeight() - 62), speech = SpeechOverlay.top(mc, g.guiHeight(), partial);
        if (TrackerOverlay.isShown(mc)) floor = Math.min(gyo, speech < floor ? RIGHT_TOP : RIGHT_TOP + HEAD + NEEDLE + PAD);
        return Math.min(floor, speech - 2);
    }

    // ── Qué cuenta ────────────────────────────────────────────────────────────

    private static Component tr(String key, Object... args) { return Component.translatable("mission.myhunterxh." + key, args); }

    private static @Nullable View view(Minecraft mc, INenCapability cap) {
        List<Row> rows = new ArrayList<>();
        Component job = cap.hasMission() ? Missions.describeActive(cap) : null;
        int have = job == null ? 0 : ContractScreen.progress(cap), need = job == null ? 0 : ContractScreen.need(cap);
        String amount = have + "/" + need;
        MissionLog.Entry pinned = ClientMissions.followed(cap);
        if (pinned != null) return followed(mc, cap, pinned, job == null || pinned.kind() == MissionLog.Kind.JOB ? null : new Row(job, amount, have >= need));
        boolean first = !FirstStep.isOver(cap);
        StoryGuide.Step story = first ? null : ClientNenData.story();
        // Quien va por su cuenta no ve las primeras misiones aquí: las tiene en la Solicitud, por si quiere. Con el Examen aprobado, sí: hay que saber a quién ir a ver.
        if (first ? cap.getStoryStage() < 1 && !cap.isNenUnlocked() : story == null) {
            return job == null ? null : new View(ContractScreen.color(cap.getMissionType()), tr("job"), "", job, amount, List.of(), rows);
        }
        if (first && FirstStep.current(cap) == FirstStep.EXAMINADOR) {
            for (ExamKit.Row r : ExamKit.of(mc.player)) rows.add(new Row(r.what(), r.amount(), r.isMet()));
        }
        if (first && FirstStep.isAt(cap, FirstStep.Stage.CAST)) keys(cap, rows);
        if (job != null) rows.add(new Row(job, amount, have >= need));
        if (!first) return new View(story.color(), Component.literal(story.title()), "", null, "",
                mc.font.getSplitter().splitLines(Component.literal(story.text()), W - 14, Style.EMPTY), rows);
        FirstStep now = FirstStep.current(cap);
        return new View(StoryGuide.EXAM, tr("first"), now.ordinal() + 1 + "/" + FirstStep.values().length, now.title(cap),
                now.need(cap) > 1 ? now.have(cap) + "/" + now.need(cap) : "", List.of(), rows);
    }

    /** Con qué teclas sale su primer Hatsu: la de la barra, que se marca al sacarla, y la de su ranura. */
    private static void keys(INenCapability cap, List<Row> rows) {
        String id = FirstStep.ready(cap);
        HatsuTechnique tech = HatsuLookup.resolve(cap, id);
        int slot = Loadout.slot(cap, id);
        if (tech == null) return;
        if (slot < 0) rows.add(new Row(tr("first.hatsu.key.equip"), Loadout.equipKey().getString(), false));
        else {
            rows.add(new Row(tr("first.hatsu.key.bar"), Loadout.barKey().getString(), NenCombatBar.isActive()));
            rows.add(new Row(Component.translatable(tech.nameKey()), Loadout.key(slot).getString(), false));
        }
    }

    /** La que ha elegido: la próxima estrella y la próxima técnica, con lo que piden; de las demás, qué hay que hacer. */
    private static View followed(Minecraft mc, INenCapability cap, MissionLog.Entry e, @Nullable Row job) {
        List<Row> rows = new ArrayList<>();
        HunterRank trial = e.kind() == MissionLog.Kind.STAR ? StarTrials.next(cap) : null;
        if (trial != null) for (StarTrials.Task t : StarTrials.tasks(cap, trial)) rows.add(new Row(t.goal().what(), t.goal().amount(), t.goal().met()));
        NextTechnique goal = e.kind() == MissionLog.Kind.TECHNIQUE ? NextTechnique.of(cap) : null;
        if (goal != null && goal.node() != null) for (Learning.Need need : Learning.needs(mc.player, cap, goal.branch(), goal.node())) rows.add(new Row(need.what(), need.amount(), need.met()));
        if (job != null) rows.add(job);
        return new View(e.color(), e.title(), e.amount(), null, "", mc.font.getSplitter().splitLines(e.text(), W - 14, Style.EMPTY), rows);
    }

    /** Al cumplir una de las primeras, sale tachada un momento donde va el título. */
    private static void cheer(Minecraft mc, INenCapability cap) {
        FirstStep now = FirstStep.isOver(cap) ? null : FirstStep.current(cap);
        if (last != null && now != null && now.ordinal() > last.ordinal() && cap.getStoryStage() >= 1) {
            cheered = last.title(cap);
            cheeredAt = Util.getMillis();
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.2F, 0.35F));
        }
        last = now;
    }

    // ── Dibujo ────────────────────────────────────────────────────────────────

    private static int head(GuiGraphics g, Font font, View v, int lines, int x, int y) {
        boolean cheers = cheered != null && Util.getMillis() - cheeredAt < CHEER;
        int right = font.width(v.count);
        NenUI.fitText(g, font, cheers ? Component.literal("✔ ").append(cheered) : v.title, x + 7, y + 4, W - 15 - right, cheers ? GOOD : v.color);
        g.drawString(font, v.count, x + W - 5 - right, y + 4, DIM, false);
        g.fill(x + 7, y + 14, x + W - 5, y + 15, 0xFF2C2838);
        y += 18;
        if (v.goal != null) {
            int amount = font.width(v.amount);
            NenUI.fitText(g, font, v.goal, x + 7, y, W - 14 - (amount == 0 ? 0 : amount + 4), GOLD);
            g.drawString(font, v.amount, x + W - 5 - amount, y, DIM, false);
            return y + LINE + 1;
        }
        for (int i = 0; i < lines; i++, y += LINE) {
            FormattedText line = v.lines.get(i);
            if (i == lines - 1 && lines < v.lines.size()) line = FormattedText.of(font.plainSubstrByWidth(line.getString().stripTrailing(), W - 20) + "…");
            g.drawString(font, Language.getInstance().getVisualOrder(line), x + 7, y, TEXT, false);
        }
        return y + 1;
    }

    private static void row(GuiGraphics g, Font font, Row r, int x, int y) {
        g.fill(x + 7, y + 1, x + 13, y + 7, r.met ? GOOD : 0xFF3A3450);
        int right = font.width(r.amount);
        NenUI.fitText(g, font, r.what, x + 17, y, W - 26 - right, r.met ? DIM : TEXT);
        g.drawString(font, r.amount, x + W - 5 - right, y, r.met ? GOOD : DIM, false);
    }

    /** La alarma de un golpe y, si ya ha sonado, lo que les queda a los que esperan. */
    private static void alarm(GuiGraphics g, Font font, AlarmPacket s, int x, int y) {
        int w = 54, bx = x + W - w - 6, full = s.left() >= 0 ? w : w * Math.clamp(s.level(), 0, 100) / 100, color = s.seen() || s.left() >= 0 ? ALERT : CALM;
        NenUI.fitText(g, font, s.left() >= 0 ? Heists.tr("bar.left", s.left()) : Heists.tr(s.seen() ? "bar.seen" : "bar"), x + 7, y + 4, W - w - 20, color);
        g.fill(bx, y + 5, bx + w, y + 11, 0xFF2C2838);
        g.fill(bx, y + 5, bx + full, y + 11, color);
        g.fill(bx + w / 2, y + 5, bx + w / 2 + 1, y + 11, 0x80FFFFFF); // la mitad: aquí canta Magna
    }

    /** Lo bien que se le oye a quien se busca, y lo que ha contado. */
    private static void signal(GuiGraphics g, Font font, Component who, SignalPacket s, List<FormattedText> notes, int lines, int x, int y) {
        NenUI.fitText(g, font, who, x + 7, y + 4, W - 48, CALL);
        NenUI.signal(g, x + W - 33, y + 2, s.strength(), s.dead());
        notes(g, font, notes, lines, x, y + SIGNAL);
    }

    private static void notes(GuiGraphics g, Font font, List<FormattedText> notes, int lines, int x, int y) {
        for (int i = 0; i < lines; i++) {
            FormattedText line = notes.get(i);
            if (i == lines - 1 && lines < notes.size()) line = FormattedText.of(font.plainSubstrByWidth(line.getString().stripTrailing(), W - 20) + "…");
            g.drawString(font, Language.getInstance().getVisualOrder(line), x + 7, y + i * LINE, DIM, false);
        }
    }

    /** En qué galería va, las vasijas que siguen enteras y lo que pone en la pared. */
    private static void tomb(GuiGraphics g, Font font, TombPacket s, List<FormattedText> wall, int lines, int x, int y) {
        NenUI.fitText(g, font, s.room() == 0 ? Tombs.tr("bar.in") : Tombs.tr("bar", s.room(), s.rooms()), x + 7, y + 4, W - 62, STONE);
        for (int i = 0; i < s.pots(); i++) {
            int px = x + W - 13 - i * 9;
            g.fill(px + 1, y + 4, px + 5, y + 5, STONE);
            g.fill(px, y + 6, px + 6, y + 11, STONE);
        }
        notes(g, font, wall, lines, x, y + SIGNAL);
    }

    /** Hacia dónde, cómo se llama y a cuánto está. */
    private static void needle(GuiGraphics g, Minecraft mc, BlockPos goal, int x, int y, DeltaTracker delta) {
        double dx = goal.getX() + 0.5 - mc.player.getX(), dz = goal.getZ() + 0.5 - mc.player.getZ();
        float angle = (float) (Math.atan2(dz, dx) - Math.toRadians(mc.player.getViewYRot(delta.getGameTimeDeltaPartialTick(false)) + 90));
        boolean ahead = Math.cos(angle) > 0.99;
        int color = ahead ? GOLD : CYAN;
        NenUI.disc(g, x + 14, y + 7, 7, 0xFF16202E);
        NenUI.ring(g, x + 14, y + 7, 7, 1, color);
        arrow(g, x + 14, y + 7, angle, color);
        String far = Math.round(Math.hypot(dx, dz)) + " m";
        int right = mc.font.width(far);
        NenUI.fitText(g, mc.font, Component.literal(ClientNenData.gpsLabel()), x + 25, y + 3, W - 34 - right, 0xFFFFFFFF);
        g.drawString(mc.font, far, x + W - 5 - right, y + 3, color, false);
    }

    /** Una flecha que gira: 0 es delante. */
    static void arrow(GuiGraphics g, int cx, int cy, float angle, int color) {
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotation(angle));
        for (int i = 0; i < 7; i++) g.fill(-1 - i / 2, -6 + i, 1 + i / 2, -5 + i, i < 2 ? 0xFFFFFFFF : color);
        g.fill(-1, 1, 1, 6, color);
        g.pose().popPose();
    }

    /** Ya está allí: lo dice, quita el rumbo y avisa al servidor para que no se lo vuelva a dar al entrar. */
    private static boolean arrived(Minecraft mc) {
        BlockPos goal = ClientNenData.gpsTarget();
        if (goal == null || Math.hypot(goal.getX() + 0.5 - mc.player.getX(), goal.getZ() + 0.5 - mc.player.getZ()) >= THERE) return false;
        mc.player.displayClientMessage(Component.translatable("phone.myhunterxh.gps.arrived", ClientNenData.gpsLabel()), true);
        ClientNenData.clearGpsTarget();
        PacketDistributor.sendToServer(new PhoneActionPacket("gps:here"));
        return true;
    }
}
