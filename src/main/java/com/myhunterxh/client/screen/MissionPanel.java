package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientMissions;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.MissionSide;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.lost.Lost;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.NextTechnique;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.MeetState;
import com.myhunterxh.mentor.post.Affair;
import com.myhunterxh.mentor.post.Post;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.mission.MissionLog.Entry;
import com.myhunterxh.mission.MissionLog.Group;
import com.myhunterxh.mission.MissionLog.Kind;
import com.myhunterxh.mission.MissionLog.State;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.system.StarTrials;
import com.myhunterxh.network.ClanActionPacket;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.phone.PhoneContacts;
import com.myhunterxh.phone.Visits;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.cartel.CartelEnBlanco;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.village.Kin;
import com.myhunterxh.village.tale.Beat;
import com.myhunterxh.village.tale.Tale;
import com.myhunterxh.village.tale.Tales;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Cómo se ve la lista de misiones, igual en la Solicitud del Examen que en el Teléfono. Qué hay en ella lo dice {@link MissionLog}. */
final class MissionPanel {

    /** Lo que solo se puede abrir desde el Teléfono. A los contactos se les dice a quién se busca, o "" si lo saben ellos. */
    record Doors(Consumer<String> contacts, Runnable coliseum) {}

    /** Una fila: el título de un apartado o una misión. */
    private record Line(Group group, @Nullable Entry entry) {}

    /** El recuadro del retrato, y más bajo si debajo va una lista. */
    private static final int STAGE_H = 74, STAGE_LOW = 62, STAGE_STAR = 48, CYAN = 0xFF55CCFF;
    /** Lo que ocupa, abajo, el interruptor del panel. */
    static final int FOOT = 28;
    private static final int SIDE_W = 104;
    /** Lo que vale la lista sin volver a mirarla: se pregunta por ella muchas veces en cada fotograma. */
    private static final long FRESH = 100;

    private final NenScreen in;
    /** Null en la Solicitud, que es papel. */
    private final @Nullable Doors doors;
    private final GuiActor actor = new GuiActor();
    private final ExamPanel exam;
    private List<Line> lines = List.of();
    private long read;

    MissionPanel(NenScreen in, @Nullable Doors doors) {
        this.in = in;
        this.exam = new ExamPanel(in);
        this.doors = doors;
    }

    static Component tr(String key, Object... args) { return MissionLog.tr(key, args); }

    // ── La lista ──────────────────────────────────────────────────────────────

    /** Se lee en vivo: con la pantalla abierta cambian los metros, la caza y lo que se lleva encima. */
    private List<Line> lines() {
        long now = Util.getMillis();
        if (now - read < FRESH && !lines.isEmpty()) return lines;
        read = now;
        List<Line> out = new ArrayList<>();
        Group last = null;
        for (Entry e : ClientMissions.all()) {
            if (e.group() != last) out.add(new Line(last = e.group(), null));
            out.add(new Line(last, e));
        }
        return lines = out;
    }

    int count() { return lines().size(); }

    boolean isHead(int i) { return i < count() && lines().get(i).entry == null; }

    /** La fila de lo que toca ahora. */
    int now() {
        List<Line> all = lines();
        for (int i = 0; i < all.size(); i++) if (all.get(i).entry != null && all.get(i).entry.state() == State.NOW) return i;
        return 0;
    }

    int find(Kind kind) {
        for (int i = 0; i < count(); i++) if (lines().get(i).entry != null && lines().get(i).entry.kind() == kind) return i;
        return now();
    }

    int find(FirstStep step) {
        for (int i = 0; i < count(); i++) if (lines().get(i).entry != null && lines().get(i).entry.step() == step) return i;
        return now();
    }

    private @Nullable Entry at(int i) { return i < count() ? lines().get(i).entry : null; }

    void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        if (i >= count()) return;
        Font font = Minecraft.getInstance().font;
        int ty = y + h / 2 - 4;
        Entry e = at(i);
        if (e == null) {
            Component name = tr("group." + lines().get(i).group.name().toLowerCase(java.util.Locale.ROOT));
            g.drawString(font, name, x + 2, ty + 2, NenScreen.EDGE, false);
            g.fill(x + 8 + font.width(name), ty + 6, x + w, ty + 7, 0xFF3A3450);
            return;
        }
        int right = font.width(e.amount());
        NenScreen.cell(g, x, y, w, h, on, hover, e.color());
        g.drawString(font, switch (e.state()) { case DONE -> "✔"; case NOW -> "▶"; case OPEN -> e.kind().group == Group.OPEN ? "!" : "•"; case LATER -> "•"; }, x + 7, ty, e.color(), false);
        NenUI.fitText(g, font, e.title(), x + 18, ty, w - 25 - right, on ? NenScreen.GOLD : e.state() == State.LATER || e.state() == State.DONE ? NenScreen.DIM : NenScreen.TEXT);
        g.drawString(font, e.amount(), x + w - 5 - right, ty, NenScreen.DIM, false);
    }

    // ── La ficha ──────────────────────────────────────────────────────────────

    void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        Entry e = at(i);
        INenCapability cap = ClientNenData.localPlayer();
        Minecraft mc = Minecraft.getInstance();
        if (e == null || cap == null || mc.player == null) return;
        if (e.step() == FirstStep.EXAMEN && e.state() != State.DONE) { // aquí cuentan más las pruebas que un retrato
            exam.trials(g, x, in.lines(g, e.title(), x, y, w, 1, NenScreen.GOLD) + 3, w, 36);
            return;
        }
        boolean kit = isExaminer(e);
        NextTechnique goal = e.kind() == Kind.TECHNIQUE ? NextTechnique.of(cap) : null;
        HatsuTechnique next = goal == null ? null : goal.technique();
        int tall = kit ? STAGE_LOW : e.kind() == Kind.STAR || next != null ? STAGE_STAR : STAGE_H;
        NenScreen.stage(g, x, y, w, tall, e.color());
        int cx = kit ? x + w * 2 / 3 : x + w / 2;
        if (next != null) HatsuIcons.draw(g, next, cx - 16, y + tall / 2 - 16, 32);
        else picture(g, e, cap, cx, y, tall, mouseX, mouseY);
        if (kit) compass(g, mc, x + w / 4, y + tall / 2, tall / 2 - 13);
        int ty = in.lines(g, next != null ? Component.translatable(next.nameKey()) : e.title(), x, y + tall + 6, w, 2, e.state() == State.LATER ? NenScreen.TEXT : NenScreen.GOLD) + 3;
        if (e.kind() == Kind.STAR) {
            star(g, e, cap, x, ty, w);
            return;
        }
        if (next != null) { // primero, lo que le falta; cómo se consigue, si cabe
            for (Learning.Need need : Learning.needs(mc.player, cap, goal.branch(), goal.node())) ty = in.need(g, need.what(), need.amount(), need.met(), x, ty, w);
            in.lines(g, e.text(), x, ty + 3, w, Math.max(0, (y + h - 23 - ty) / 10), NenScreen.DIM);
            return;
        }
        ty = in.lines(g, e.text(), x, ty, w, kit ? 3 : 5, NenScreen.TEXT) + 4;
        if (kit) exam.kit(g, mc.player, x, ty, w);
        else if (e.need() > 1 && e.state() != State.LATER) NenScreen.bar(g, x, ty, w, 6, e.have() / (float) e.need(), e.color());
        if (e.kind() == Kind.JOB) in.lines(g, Component.translatable("screen.myhunterxh.phone.contract." + ("mafia_caza".equals(cap.getMissionType()) ? "mafia" : "back")), x, ty + 11, w, 2, NenScreen.DIM);
    }

    /** La experiencia que pide y, si tiene prueba, cada cosa de la prueba. */
    private void star(GuiGraphics g, Entry e, INenCapability cap, int x, int y, int w) {
        HunterRank trial = StarTrials.next(cap);
        int xp = trial == null ? e.need() : trial.getXpThreshold(), have = Math.min(cap.getHunterXP(), xp);
        y = in.need(g, tr("xp"), have + "/" + xp, have >= xp, x, y, w);
        if (trial != null) for (StarTrials.Task t : StarTrials.tasks(cap, trial)) y = in.need(g, t.goal().what(), t.goal().amount(), t.goal().met(), x, y, w);
        in.lines(g, e.text(), x, y + 3, w, 2, NenScreen.DIM);
    }

    /** Quién o qué es: una persona, un enemigo o un objeto. */
    private void picture(GuiGraphics g, Entry e, INenCapability cap, int cx, int y, int tall, int mouseX, int mouseY) {
        String who = switch (e.kind()) {
            case JOB -> ContractScreen.targets(cap).stream().findFirst().orElse("");
            case STEP -> e.hidden() ? "" : face(e.step(), cap);
            case LESSONS -> java.util.Arrays.stream(MentorRank.values()).flatMap(r -> Bonds.known(cap, r)).findFirst().map(t -> t.id).orElse("");
            case TECHNIQUE -> caller(cap);
            case MEET, DEBT, FAVOUR -> e.who();
            case ORIGIN, PEOPLE -> kin(cap);
            default -> "";
        };
        if (!who.isEmpty() && actor.render(g, who, cx - 40, y + 3, cx + 40, y + tall - 2, mouseX, mouseY)) return;
        ItemStack icon = e.kind() == Kind.JOB ? ContractScreen.icon(cap) : e.icon().get();
        NenScreen.showcase(g, icon, cx, y + tall / 2, Math.min(40, tall - 12), e.color());
    }

    /** A quién hay que llamar para aprender algo más. */
    private static String caller(INenCapability cap) {
        NextTechnique goal = NextTechnique.of(cap);
        return goal == null ? "" : goal.teacher() == null ? PhoneContacts.Contact.NETERO.id : goal.teacher().id;
    }

    /** De quien se habla en «¿De dónde vengo?». A quien le sigue no se le enseña hasta que la ve. */
    private static String kin(INenCapability cap) {
        Tale t = Tales.of(cap);
        if (t == null || t.is(Beat.TRAIL)) return "";
        if (t.is(Beat.MARK)) return "gon";
        if (t.is(Beat.PAGE)) return "netero";
        return (t.is(Beat.DOOR) ? Kin.GUARD : Kin.ELDER).who(Tales.home(cap), 0).actor();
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

    // ── La brújula ────────────────────────────────────────────────────────────

    private static boolean isExaminer(Entry e) { return e.step() == FirstStep.EXAMINADOR && e.state() == State.NOW; }

    private static boolean isAt(Entry e, FirstStep.Stage stage) { return e.step() == FirstStep.HATSU && FirstStep.isAt(ClientNenData.localPlayer(), stage); }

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

    /** Lo que se puede hacer con la misión elegida: ir a donde se hace y llevarla en pantalla. */
    List<NenScreen.Act> acts(int i, int x, int y, int w) {
        List<NenScreen.Act> out = new ArrayList<>();
        Entry e = at(i);
        Minecraft mc = Minecraft.getInstance();
        INenCapability cap = ClientNenData.localPlayer();
        if (e == null || cap == null || mc.level == null) return out;
        int half = (w - 4) / 2;
        go(e, mc, x, y, half, out);
        if (doors == null) {
            out.add(side(out.isEmpty() ? x : x + half + 4, y, out.isEmpty() ? w : half));
            return out;
        }
        boolean story = e.kind() == Kind.STORY || e.kind() == Kind.STEP && e.state() == State.NOW;
        if (!story && !e.kind().canFollow() || e.state() == State.DONE) return out;
        // Si no se sigue ninguna, en pantalla va la historia.
        Entry pinned = ClientMissions.followed(cap);
        boolean shown = story ? pinned == null : pinned != null && pinned.kind() == e.kind();
        out.add(new NenScreen.Act(tr(shown ? "followed" : "follow"), out.isEmpty() ? x : x + half + 4, y, out.isEmpty() ? w : half, 18, !shown, () -> {
            cap.setFollowed(story ? "" : e.kind().id()); // el servidor lo repite enseguida
            send("follow:" + (story ? "none" : e.kind().id()));
        }));
        return out;
    }

    private void go(Entry e, Minecraft mc, int x, int y, int w, List<NenScreen.Act> out) {
        boolean signal = Visits.hasSignal(mc.level), now = e.state() == State.NOW;
        if (isExaminer(e) && isGoing()) {
            out.add(new NenScreen.Act(tr("unmark"), x, y, w, 18, true, () -> {
                ClientNenData.clearGpsTarget();
                send("gps:off");
            }));
        } else if (isExaminer(e)) out.add(new NenScreen.Act(tr("mark"), x, y, w, 18, signal, () -> send("gps:examiner")));
        else if (e.kind() == Kind.NO_JOB || now && e.step() == FirstStep.ENCARGO) out.add(new NenScreen.Act(tr("find_board"), x, y, w, 18, signal, () -> send("gps:post")));
        else if (now && isAt(e, FirstStep.Stage.CALL)) out.add(new NenScreen.Act(tr("pick_up"), x, y, w, 18, signal, () -> send("call:gon")));
        else if (now && isAt(e, FirstStep.Stage.GO)) meet(FirstStep.teacher(ClientNenData.localPlayer()), x, y, w, out);
        else if (e.kind() == Kind.MEET && e.state() == State.OPEN) meet(Teacher.byId(e.who()), x, y, w, out);
        else if (e.kind() == Kind.FAVOUR && e.state() == State.OPEN) favour(Affair.of(Teacher.byId(e.who())), x, y, w, out);
        else if (e.kind() == Kind.HAPPENING) out.add(new NenScreen.Act(tr("mark"), x, y, w, 18, true, () -> send("gps:happening")));
        else if (e.kind() == Kind.PLOT && hangs()) out.add(open(mc, "open.posters", x, y, w, new WantedScreen(in)));
        else if (e.kind() == Kind.LOST || e.kind() == Kind.CALLS || e.kind() == Kind.PLOT && isLooking()) out.add(open(mc, "open.calls", x, y, w, new LostScreen(in)));
        else if (e.kind() == Kind.HEIST || e.kind() == Kind.HEISTS) out.add(open(mc, "open.heists", x, y, w, new HeistScreen(in)));
        else if (e.kind() == Kind.TOMB || e.kind() == Kind.TOMBS) out.add(open(mc, "open.tombs", x, y, w, new TombScreen(in)));
        else if (e.kind() == Kind.CONSULT || e.kind() == Kind.CONSULTS) out.add(open(mc, "open.clinic", x, y, w, new ClinicScreen(in, ClinicScreen.NOBODY)));
        else if (e.kind() == Kind.PLOT && e.state() == State.OPEN && Plots.canPoint(ClientNenData.localPlayer())) out.add(new NenScreen.Act(tr("mark"), x, y, w, 18, true, () -> send("plot:point")));
        else if (e.kind() == Kind.ORIGIN || e.kind() == Kind.PEOPLE) origin(x, y, w, out);
        else if (e.kind() == Kind.MAUS) out.add(open(mc, "open.maus", x, y, w, new MauSelectScreen(in)));
        else if (e.kind() == Kind.BEASTS) out.add(open(mc, "open.beasts", x, y, w, new BeastScreen(in)));
        else if (e.kind() == Kind.CALDERA || e.kind() == Kind.FURNADOOM) out.add(new NenScreen.Act(tr("mark"), x, y, w, 18, signal, () -> send("gps:" + e.kind().id())));
        if (doors == null || !out.isEmpty()) return;
        if (now && isAt(e, FirstStep.Stage.CAST)) {
            out.add(open(mc, "open.hatsus", x, y, w, new HatsuLoadoutScreen()));
            return;
        }
        boolean call = now && (e.kind() == Kind.STORY || isAt(e, FirstStep.Stage.OPEN) || e.step() == FirstStep.GON || e.step() == FirstStep.NETERO);
        NextTechnique goal = e.kind() == Kind.TECHNIQUE ? NextTechnique.of(ClientNenData.localPlayer()) : null;
        if (goal != null && goal.node() != null) out.add(open(mc, "open.tree", x, y, w, new UmbrellaTreeScreen().open(goal.teacher().id, goal.node().techniqueId())));
        else if (call || goal != null || e.kind() == Kind.LESSONS || e.kind() == Kind.AFFAIRS || e.kind() == Kind.FAVOUR && e.state() == State.OPEN)
            out.add(new NenScreen.Act(tr("contacts"), x, y, w, 18, true, () -> doors.contacts.accept(goal != null ? caller(ClientNenData.localPlayer()) : e.who())));
        else if (e.kind() == Kind.COLISEUM) out.add(new NenScreen.Act(tr("open.coliseum"), x, y, w, 18, true, doors.coliseum));
        else if (e.kind() == Kind.CLAN) out.add(new NenScreen.Act(Component.translatable("screen.myhunterxh.phone.card.own_clan"), x, y, w, 18, true, () -> PacketDistributor.sendToServer(new ClanActionPacket("open"))));
        else if (e.kind() == Kind.POINTS) out.add(open(mc, "open.card", x, y, w, new HunterCardScreen()));
        else if (e.kind() == Kind.PROFESSION) out.add(open(mc, "open.profession", x, y, w, new RoleSelectScreen()));
        else if (e.kind() == Kind.BOUNTY) out.add(open(mc, "open.bounty", x, y, w, new WantedScreen(in)));
        else if (e.kind() == Kind.POSTERS) out.add(open(mc, "open.posters", x, y, w, new WantedScreen(in)));
        else if (e.kind() == Kind.DOSSIER || e.kind() == Kind.DOSSIERS) out.add(open(mc, "open.dossiers", x, y, w, new DossierScreen(in)));
        else if (e.kind() == Kind.HUNT) out.add(open(mc, "open.hunt", x, y, w, new HuntBookScreen()));
        else if (e.kind() == Kind.STAR && StarTrials.next(ClientNenData.localPlayer()) != null) out.add(open(mc, "open.star", x, y, w, new StarTrialScreen(in)));
    }

    /** La brújula hacia un instructor. A quien ya le ha pedido algo, o no para en ningún sitio, no hay que buscarle. */
    private static void meet(Teacher t, int x, int y, int w, List<NenScreen.Act> out) {
        MeetState s = ClientNenData.localPlayer().meet();
        if (t != null && !(s.is(t) && (s.isAsked() || s.spot() == null))) out.add(new NenScreen.Act(tr("mark"), x, y, w, 18, true, () -> send("meet:" + t.id)));
    }

    /** La brújula hacia quien espera un recado. A quien solo viene llamándole se le busca en los contactos. */
    private static void favour(Affair a, int x, int y, int w, List<NenScreen.Act> out) {
        if (a != null && Post.hasPlace(ClientNenData.localPlayer(), a)) out.add(new NenScreen.Act(tr("mark"), x, y, w, 18, true, () -> send("favor:" + a.to(ClientNenData.localPlayer().post().step(a)).id)));
    }

    /** A la Sede, a leer la hoja o a la entrada de la aldea, según por dónde vaya. */
    private static void origin(int x, int y, int w, List<NenScreen.Act> out) {
        INenCapability cap = ClientNenData.localPlayer();
        Tale t = Tales.of(cap);
        if (t == null || Tales.missing(cap, t) != null) return;
        if (t.is(Beat.PAGE) && t.isTold() && t.has(Tale.Once.COPY)) out.add(new NenScreen.Act(Tales.tr("mission.read"), x, y, w, 18, true, () -> send("origin:read")));
        else if (t.is(Beat.PAGE) && t.isTold() || t.isPast(Beat.TRAIL)) out.add(new NenScreen.Act(tr("mark"), x, y, w, 18, true, () -> send("origin:point")));
    }

    private static boolean hangs() { return ClientNenData.localPlayer() != null && CartelEnBlanco.isHung(ClientNenData.localPlayer()); }

    /** ¿Está buscando a alguien que se ha perdido? */
    private static boolean isLooking() { return ClientNenData.localPlayer() != null && Lost.of(ClientNenData.localPlayer()).isOpen(); }

    private static NenScreen.Act open(Minecraft mc, String key, int x, int y, int w, Screen screen) {
        return new NenScreen.Act(tr(key), x, y, w, 18, true, () -> mc.setScreen(screen));
    }

    private static void send(String action) { PacketDistributor.sendToServer(new PhoneActionPacket(action)); }

    // ── El panel de la pantalla ───────────────────────────────────────────────

    static boolean isPanelOff() { return !NenConfig.COMMON.missionPanelOn.get(); }

    static void flipPanel() {
        NenConfig.COMMON.missionPanelOn.set(isPanelOff());
        NenConfig.COMMON.missionPanelOn.save();
    }

    private static NenScreen.Act side(int x, int y, int w) {
        MissionSide side = NenConfig.COMMON.missionPanel.get();
        return new NenScreen.Act(tr("side", side.getTranslatedName()), x, y, w, 18, !isPanelOff(), () -> {
            NenConfig.COMMON.missionPanel.set(side.next());
            NenConfig.COMMON.missionPanel.save();
        });
    }

    /** Abajo, a todo lo ancho: encender o apagar el panel. El lado va al final, como botón. */
    void foot(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
        Font font = Minecraft.getInstance().font;
        boolean off = isPanelOff();
        g.fill(x, y + 3, x + w, y + 4, 0xFF3A3450);
        g.drawString(font, tr("panel"), x + 2, y + 13, NenScreen.TEXT, false);
        int px = pillX(x);
        PickScreen.pill(g, px, y + 12, off, overPill(x, y, mouseX, mouseY));
        g.drawString(font, tr(off ? "panel.off" : "panel.on"), px + PickScreen.PILL + 5, y + 13, off ? NenScreen.BAD : NenScreen.GOOD, false);
    }

    private static int pillX(int x) { return x + 8 + Minecraft.getInstance().font.width(tr("panel")); }

    /** Vale también pinchar en lo que pone al lado. */
    static boolean overPill(int x, int y, double mx, double my) {
        return mx >= x && mx < pillX(x) + PickScreen.PILL + 5 + Minecraft.getInstance().font.width(tr("panel.off")) + 4 && my >= y + 7 && my < y + 27;
    }

    static NenScreen.Act footSide(int x, int y, int w) { return side(x + w - SIDE_W, y + 7, SIDE_W); }
}
