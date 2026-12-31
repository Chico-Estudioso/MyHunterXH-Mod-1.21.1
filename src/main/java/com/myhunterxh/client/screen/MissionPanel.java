package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.MissionSide;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.mission.Missions;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.system.StarTrials;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.phone.Visits;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.story.StoryGuide;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** La lista de misiones, igual en la Solicitud del Examen que en el Teléfono: lo que toca, el encargo que se lleva y las primeras, hechas o por hacer. */
final class MissionPanel {

    private enum Kind { STORY, JOB, NO_JOB, STAR, STEP }
    private enum State { NOW, OPEN, DONE, LATER }

    /** Una fila. {@code step} solo lo tienen las primeras misiones. */
    private record Entry(Kind kind, @Nullable FirstStep step, State state, Component title, Component text, int have, int need, int color, boolean hidden) {
        String amount() { return !hidden && need > 1 || kind == Kind.JOB ? have + "/" + need : ""; }
    }

    /** El recuadro del retrato. Con la lista de lo que hay que llevar debajo, más bajo. */
    private static final int STAGE_H = 74, STAGE_LOW = 62, CYAN = 0xFF55CCFF;

    private final NenScreen in;
    /** Lo que se hace para ir a los contactos, o null si desde aquí no se puede. */
    private final @Nullable Runnable contacts;
    private final GuiActor actor = new GuiActor();
    private final ExamPanel exam;

    MissionPanel(NenScreen in, @Nullable Runnable contacts) {
        this.in = in;
        this.exam = new ExamPanel(in);
        this.contacts = contacts;
    }

    static Component tr(String key, Object... args) { return Component.translatable("mission.myhunterxh." + key, args); }

    // ── La lista ──────────────────────────────────────────────────────────────

    /** Se lee en vivo: con la pantalla abierta cambian los metros, la caza y lo que se lleva encima. */
    private static List<Entry> entries() {
        INenCapability cap = ClientNenData.localPlayer();
        List<Entry> out = new ArrayList<>();
        if (cap == null) return out;
        boolean over = FirstStep.isOver(cap);
        FirstStep now = over ? null : FirstStep.current(cap);
        StoryGuide.Step story = over ? ClientNenData.story() : null;
        if (story != null) out.add(new Entry(Kind.STORY, null, State.NOW, Component.literal(story.title()), Component.literal(story.text()), 0, 1, story.color(), false));
        if (cap.hasMission()) {
            out.add(new Entry(Kind.JOB, null, State.OPEN, tr("job"), Missions.describeActive(cap), ContractScreen.progress(cap), ContractScreen.need(cap), ContractScreen.color(cap.getMissionType()), false));
        } else if (cap.isNenUnlocked() && now != FirstStep.ENCARGO) {
            out.add(new Entry(Kind.NO_JOB, null, State.LATER, tr("no_job"), tr("no_job.text"), 0, 1, NenScreen.OFF, false));
        }
        HunterRank star = over ? StarTrials.next(cap) : null;
        if (star != null) out.add(new Entry(Kind.STAR, null, State.OPEN, tr("star", star.getDisplayName()), tr("star.text"), 0, 1, NenScreen.GOLD, false));
        for (FirstStep s : FirstStep.values()) {
            State state = s.isDone(cap) ? State.DONE : s == now ? State.NOW : State.LATER;
            // A quien no ha pasado el Examen no se le cuenta lo de después.
            boolean hidden = !cap.isNenUnlocked() && s.ordinal() > FirstStep.EXAMEN.ordinal();
            out.add(new Entry(Kind.STEP, s, state, hidden ? Component.literal("???") : s.title(), hidden ? tr("hidden") : s.text(cap), s.have(cap), s.need(),
                    state == State.DONE ? NenScreen.GOOD : state == State.NOW ? StoryGuide.EXAM : NenScreen.OFF, hidden));
        }
        return out;
    }

    int count() { return entries().size(); }

    /** La fila de lo que toca ahora. */
    int now() {
        List<Entry> all = entries();
        for (int i = 0; i < all.size(); i++) if (all.get(i).state == State.NOW) return i;
        return 0;
    }

    private static @Nullable Entry at(int i) {
        List<Entry> all = entries();
        return i < all.size() ? all.get(i) : null; // puede cumplirse con la pantalla abierta
    }

    void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        Entry e = at(i);
        if (e == null) return;
        var font = Minecraft.getInstance().font;
        int ty = y + h / 2 - 4, right = font.width(e.amount());
        NenScreen.cell(g, x, y, w, h, on, hover, e.color);
        g.drawString(font, switch (e.state) { case DONE -> "✔"; case NOW -> "▶"; case OPEN -> "!"; case LATER -> "•"; }, x + 7, ty, e.color, false);
        NenUI.fitText(g, font, e.title, x + 18, ty, w - 25 - right, on ? NenScreen.GOLD : e.state == State.LATER ? NenScreen.DIM : NenScreen.TEXT);
        g.drawString(font, e.amount(), x + w - 5 - right, ty, NenScreen.DIM, false);
    }

    // ── La ficha ──────────────────────────────────────────────────────────────

    void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        Entry e = at(i);
        INenCapability cap = ClientNenData.localPlayer();
        Minecraft mc = Minecraft.getInstance();
        if (e == null || cap == null || mc.player == null) return;
        if (e.step == FirstStep.EXAMEN && e.state != State.DONE) { // aquí cuentan más las pruebas que un retrato
            exam.trials(g, x, in.lines(g, e.title, x, y, w, 1, NenScreen.GOLD) + 3, w, 36);
            return;
        }
        boolean kit = e.step == FirstStep.EXAMINADOR && e.state == State.NOW;
        int tall = kit ? STAGE_LOW : STAGE_H;
        NenScreen.stage(g, x, y, w, tall, e.color);
        boolean guided = canGuide(e);
        int cx = guided ? x + w * 2 / 3 : x + w / 2;
        picture(g, e, cap, cx, y, tall, mouseX, mouseY);
        if (guided) compass(g, mc, x + w / 4, y + tall / 2, tall / 2 - 13);
        int ty = in.lines(g, e.title, x, y + tall + 6, w, 2, e.state == State.LATER ? NenScreen.TEXT : NenScreen.GOLD) + 3;
        if (e.kind == Kind.STAR) {
            HunterRank star = StarTrials.next(cap);
            if (star != null) for (StarTrials.Task t : StarTrials.tasks(cap, star)) ty = in.need(g, t.goal().what(), t.goal().amount(), t.goal().met(), x, ty, w);
            in.lines(g, e.text, x, ty + 3, w, 2, NenScreen.DIM);
            return;
        }
        ty = in.lines(g, e.text, x, ty, w, kit ? 3 : 6, NenScreen.TEXT) + 4;
        if (kit) exam.kit(g, mc.player, x, ty, w);
        else if (e.need > 1 && e.state != State.LATER) NenScreen.bar(g, x, ty, w, 6, e.have / (float) e.need, e.color);
        if (e.kind == Kind.JOB) in.lines(g, Component.translatable("screen.myhunterxh.phone.contract." + ("mafia_caza".equals(cap.getMissionType()) ? "mafia" : "back")), x, ty + 11, w, 2, NenScreen.DIM);
    }

    /** Quién o qué es: una persona, un enemigo o un objeto. */
    private void picture(GuiGraphics g, Entry e, INenCapability cap, int cx, int y, int tall, int mouseX, int mouseY) {
        String who = switch (e.kind) {
            case JOB -> ContractScreen.targets(cap).stream().findFirst().orElse("");
            case STEP -> e.hidden ? "" : face(e.step, cap);
            default -> "";
        };
        if (!who.isEmpty() && actor.render(g, who, cx - 40, y + 3, cx + 40, y + tall - 2, mouseX, mouseY)) return;
        NenScreen.showcase(g, icon(e, cap), cx, y + tall / 2, 40, e.color);
    }

    private static String face(FirstStep step, INenCapability cap) {
        return switch (step) {
            case EXAMINADOR -> "examiner";
            case EXAMEN, NETERO -> "netero";
            case GON -> "gon";
            case HATSU -> FirstStep.teacher(cap) == null ? "gon" : FirstStep.teacher(cap).id;
            default -> "";
        };
    }

    private static ItemStack icon(Entry e, INenCapability cap) {
        return switch (e.kind) {
            case JOB -> ContractScreen.icon(cap);
            case NO_JOB -> new ItemStack(Items.PAPER);
            case STAR -> new ItemStack(ModItems.STAR_FRAGMENT.get());
            case STORY -> new ItemStack(Items.WRITABLE_BOOK);
            case STEP -> new ItemStack(e.hidden ? ModItems.EXAM_SHEET.get() : switch (e.step) {
                case COPA -> ModItems.SILVER_CUP_LEAF.get();
                case ENCARGO -> ModBlocks.MISSION_BOARD.get().asItem();
                case NIVEL -> ModItems.NEN_BOOK.get();
                case ESTRELLA -> ModItems.STAR_FRAGMENT.get();
                default -> ModItems.EXAM_SHEET.get();
            });
        };
    }

    // ── La brújula ────────────────────────────────────────────────────────────

    private static boolean canGuide(Entry e) { return e.step == FirstStep.EXAMINADOR && e.state == State.NOW; }

    private static boolean isGoing() { return ClientNenData.gpsTarget() != null; }

    private static void compass(GuiGraphics g, Minecraft mc, int cx, int cy, int r) {
        BlockPos goal = ClientNenData.gpsTarget();
        NenUI.disc(g, cx, cy, r, 0xFF0B1422);
        NenUI.ring(g, cx, cy, r, 2, goal == null ? 0xFF2F4A60 : CYAN);
        if (goal == null) {
            g.drawCenteredString(mc.font, "?", cx, cy - 4, NenScreen.OFF);
            return;
        }
        double dx = goal.getX() + 0.5 - mc.player.getX(), dz = goal.getZ() + 0.5 - mc.player.getZ();
        double a = Math.atan2(dz, dx) - Math.toRadians(mc.player.getYRot()) - Math.PI;
        int ex = cx + (int) Math.round(Math.cos(a) * (r - 7)), ey = cy + (int) Math.round(Math.sin(a) * (r - 7));
        NenUI.line(g, cx, cy, ex, ey, NenScreen.GOLD);
        NenUI.line(g, cx + 1, cy, ex + 1, ey, NenScreen.GOLD);
        NenUI.disc(g, ex, ey, 3, NenScreen.GOLD);
        String far = Math.round(Math.hypot(dx, dz)) + " m";
        g.drawCenteredString(mc.font, far, cx, cy + r + 2, CYAN);
    }

    // ── Botones ───────────────────────────────────────────────────────────────

    List<NenScreen.Act> acts(int i, int x, int y, int w) {
        List<NenScreen.Act> out = new ArrayList<>();
        Entry e = at(i);
        Minecraft mc = Minecraft.getInstance();
        if (e == null || mc.level == null) return out;
        int half = (w - 4) / 2;
        boolean signal = Visits.hasSignal(mc.level), job = e.kind == Kind.NO_JOB || e.step == FirstStep.ENCARGO && e.state == State.NOW;
        if (canGuide(e) && isGoing()) {
            out.add(new NenScreen.Act(tr("unmark"), x, y, half, 18, true, () -> {
                ClientNenData.clearGpsTarget();
                send("gps:off");
            }));
        } else if (canGuide(e) || job) {
            out.add(new NenScreen.Act(tr(job ? "find_board" : "mark"), x, y, half, 18, signal, () -> send(job ? "gps:post" : "gps:examiner")));
        } else if (contacts != null && e.state == State.NOW && (e.kind == Kind.STORY || e.step == FirstStep.HATSU || e.step == FirstStep.GON || e.step == FirstStep.NETERO)) {
            out.add(new NenScreen.Act(tr("contacts"), x, y, half, 18, true, contacts));
        }
        MissionSide side = NenConfig.COMMON.missionPanel.get();
        out.add(new NenScreen.Act(tr("panel", side.getTranslatedName()), out.isEmpty() ? x : x + half + 4, y, out.isEmpty() ? w : half, 18, true, () -> {
            NenConfig.COMMON.missionPanel.set(side.next());
            NenConfig.COMMON.missionPanel.save();
        }));
        return out;
    }

    private static void send(String action) { PacketDistributor.sendToServer(new PhoneActionPacket(action)); }
}
