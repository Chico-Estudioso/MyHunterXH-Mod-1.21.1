package com.myhunterxh.client.screen;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.GuiActor;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.client.ui.PulseStrip;
import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.clinic.ClinicState;
import com.myhunterxh.clinic.Dose;
import com.myhunterxh.clinic.Ill;
import com.myhunterxh.clinic.Patient;
import com.myhunterxh.clinic.Pulse;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.skills.SkillTree;
import com.myhunterxh.network.PhoneActionPacket;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import com.myhunterxh.prestige.Pouch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Un paciente y el libro. A la izquierda, lo que se sabe de él; a la derecha, los doce males, que se van apagando según se señalan síntomas. Sin nadie en la camilla, se
 * hojea el libro y se pide la consulta del día.
 */
public class ClinicScreen extends NenScreen {

    /** Sin nadie en la camilla. */
    public static final int NOBODY = -1;

    private static final int W = 464, H = 252, SIDE = 156, STAGE_H = 84, ROW = 17, STRIP_H = 34, CHIP_H = 13, ILL_H = 17, COLS = 2;
    private static final int ROSE = 0xFFFF9AA8, KNOT = 0xFFFF8A3C, PAGE = 0xFF211C18, PAGE_ON = 0xFF3A3024, FADED = 0xFF4A443E, INK = 0xFFE9DEC4;
    private static final int[] TINTS = {0xFFFFB070, 0xFF8FE6A0, 0xFF9AC8FF};
    /** Los pulsos que ya se han seguido, para no tener que hacerlo otra vez al volver a abrir. */
    private static final Set<Long> FOLLOWED = new HashSet<>();

    private final @Nullable Screen in;
    private final int bed;
    private final GuiActor actor = new GuiActor().greets("greet");
    private final PulseStrip strip = new PulseStrip();
    private @Nullable Ill.Knot knot;
    private @Nullable Pulse pulse;
    private @Nullable Ill.Cause cause;
    private @Nullable Ill chosen;
    /** Lo que ya se ha puesto solo en el libro, para no volver a ponerlo si se quita. */
    private boolean knotSet, pulseSet;

    public ClinicScreen(@Nullable Screen in, int bed) {
        super(Clinic.tr("title"));
        this.in = in;
        this.bed = bed;
        if (bed >= 0) actor.posed(Posture.SIT);
    }

    private static @Nullable ClinicState state() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? null : Clinic.of(cap);
    }

    private @Nullable Patient patient() {
        ClinicState s = state();
        return s == null || bed < 0 || bed >= s.size() ? null : s.patient(bed);
    }

    private long key() {
        ClinicState s = state();
        Patient it = patient();
        return s == null || it == null ? 0 : Objects.hash(s.spot(), bed, it.who()) * 31L + Bounties.day(Objects.requireNonNull(this.minecraft).level);
    }

    /** ¿Se sabe ya cuál es su pulso? Con el cuaderno de Lázaro, el que viene oído no hay que seguirlo. */
    private boolean isPulseKnown(Patient it) {
        INenCapability cap = ClientNenData.localPlayer();
        return it.isHeard() && (FOLLOWED.contains(key()) || cap != null && LaMismaCuenta.hasNotebook(cap) && !strip.isOn());
    }

    private int l() { return (this.width - W) / 2; }
    private int t() { return (this.height - H) / 2; }
    private int sideX() { return l() + 8; }
    private int rowsY() { return t() + HEAD + STAGE_H + 38; }
    private int stripY() { return rowsY() + ROW * 3 + 3; }
    private int bookX() { return l() + SIDE + 18; }
    private int bookW() { return W - SIDE - 26; }
    private int chipsY() { return t() + HEAD + 15; }
    private int illsY() { return chipsY() + (CHIP_H + 2) * 3 + 4; }
    private int noteY() { return illsY() + ILL_H * (Ill.values().length / COLS) + 3; }

    @Override
    public void onClose() { if (this.minecraft != null) this.minecraft.setScreen(in); }

    /** Lo que se averigua con las manos se señala solo en el libro. Lo que cuenta él, no: eso hay que creérselo. */
    @Override
    public void tick() {
        super.tick();
        Patient it = patient();
        if (it == null) return;
        if (it.isDone()) {
            onClose();
            return;
        }
        if (!it.isHeard()) FOLLOWED.remove(key());
        if (strip.isKnown()) {
            FOLLOWED.add(key());
            strip.stop();
        } else if (it.isHeard() && !strip.isOn() && !isPulseKnown(it)) strip.start(it.pulse());
        if (!knotSet && it.isLooked()) {
            knot = it.knot();
            knotSet = true;
        }
        if (!pulseSet && isPulseKnown(it)) {
            pulse = it.pulse();
            pulseSet = true;
        }
    }

    // ── Dibujar ───────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g, mouseX, mouseY, partial);
        frame(g, l(), t(), W, H, this.title, closeLabel(), mouseX, mouseY);
        ClinicState s = state();
        INenCapability cap = ClientNenData.localPlayer();
        if (s != null && cap != null) {
            Patient it = patient();
            if (it != null) someone(g, it, mouseX, mouseY);
            else nobody(g, cap, s, mouseX, mouseY);
            book(g, cap, s, it != null, mouseX, mouseY);
            drawActs(g, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, partial);
    }

    private void someone(GuiGraphics g, Patient it, int mouseX, int mouseY) {
        int x = sideX(), y = t() + HEAD + 2;
        stage(g, x, y, SIDE, STAGE_H, 0xBFE3FF);
        actor.render(g, it.who().actor(), x + 34, y + 4, x + SIDE - 34, y + STAGE_H - 2, mouseX, mouseY);
        if (it.isLooked()) knot(g, it.knot(), x + SIDE / 2, y);
        NenUI.fitText(g, this.font, it.who().label(), x + 4, y + 4, 60, TEXT);
        if (it.isUrgent()) NenUI.fitText(g, this.font, Clinic.tr("hurry", it.waits()), x + 4, y + STAGE_H - 12, SIDE - 8, 0xFFFFB070);
        lines(g, it.isAsked() ? it.answer() : it.hello(), x + 2, y + STAGE_H + 4, SIDE - 4, 3, it.isAsked() ? TEXT : DIM);
        int ry = rowsY();
        boolean known = isPulseKnown(it);
        found(g, "knot", it.isLooked() ? it.knot().label() : null, TINTS[0], x, ry);
        found(g, "pulse", known ? it.pulse().label() : it.isHeard() ? Clinic.tr("follow") : null, TINTS[1], x, ry + ROW);
        found(g, "cause", !it.isAsked() ? null : it.hides() ? Clinic.tr("hides") : it.says().label(), it.hides() ? BAD : TINTS[2], x, ry + ROW * 2);
        if (strip.isOn()) strip.render(g, x, stripY(), SIDE, STRIP_H);
        else if (!it.isLooked()) lines(g, Clinic.tr(canSee() ? "tip.gyo" : "tip.glass"), x + 2, stripY() + 3, SIDE - 4, 3, DIM);
        else if (!it.isHeard() && !it.isAsked()) lines(g, Clinic.tr("tip.hour"), x + 2, stripY() + 3, SIDE - 4, 3, DIM);
        else if (it.hides()) lines(g, Clinic.tr("tip.under"), x + 2, stripY() + 3, SIDE - 4, 3, 0xFFFFB0A0);
    }

    /** Una de las tres cosas que se pueden saber; si aún no se sabe, su sitio lo ocupa el botón. */
    private void found(GuiGraphics g, String what, @Nullable Component text, int color, int x, int y) {
        cell(g, x, y, SIDE, ROW - 2, false, false, color);
        if (text == null) return;
        NenUI.fitText(g, this.font, Clinic.tr(what), x + 6, y + 4, 42, DIM);
        NenUI.fitText(g, this.font, text, x + 50, y + 4, SIDE - 54, color);
    }

    /** Dónde se le atasca el aura, encima de su figura. */
    private void knot(GuiGraphics g, Ill.Knot where, int cx, int y) {
        int[][] at = switch (where) {
            case HEAD -> new int[][] {{0, 24}};
            case CHEST -> new int[][] {{0, 44}};
            case BELLY -> new int[][] {{0, 54}};
            case HANDS -> new int[][] {{-13, 56}, {13, 56}};
        };
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        for (int[] a : at) NenUI.glow(g, cx + a[0], y + a[1], 9, KNOT, 150, 5);
        g.pose().popPose();
    }

    private void nobody(GuiGraphics g, INenCapability cap, ClinicState s, int mouseX, int mouseY) {
        int x = sideX(), y = t() + HEAD + 2;
        stage(g, x, y, SIDE, STAGE_H, 0xFF9AA8);
        actor.render(g, "leorio", x + 34, y + 4, x + SIDE - 34, y + STAGE_H - 2, mouseX, mouseY);
        int ly = lines(g, Clinic.tr("record", s.healed(), s.perfect()), x + 2, y + STAGE_H + 5, SIDE - 4, 2, GOLD) + 3;
        if (s.isOpen()) {
            lines(g, Clinic.tr("open", s.patients().stream().filter(p -> !p.isDone()).count(), s.hours(), s.spot().getX(), s.spot().getZ()), x + 2, ly, SIDE - 4, 4, TEXT);
            return;
        }
        for (int i = 1; i <= 3; i++) ly = lines(g, Clinic.tr("how." + i), x + 2, ly, SIDE - 4, 4, i == 3 ? DIM : TEXT) + 2;
    }

    // ── El libro ──────────────────────────────────────────────────────────────

    private void book(GuiGraphics g, INenCapability cap, ClinicState s, boolean treats, int mouseX, int mouseY) {
        int x = bookX(), w = bookW();
        if (treats) NenUI.fitText(g, this.font, Clinic.tr("hours", s.hours()), x, t() + HEAD + 3, w, s.hours() > 1 ? GOLD : BAD);
        else NenUI.fitText(g, this.font, Clinic.tr("book"), x, t() + HEAD + 3, w, GOLD);
        for (int r = 0; r < 3; r++) for (int c = 0; c < 4; c++) {
            boolean on = isOn(r, c), hover = hit(mouseX, mouseY, chipX(c), chipY(r), chipW(), CHIP_H);
            g.fill(chipX(c), chipY(r), chipX(c) + chipW(), chipY(r) + CHIP_H, on ? TAB_ON : hover ? CELL_ON : CELL);
            g.fill(chipX(c), chipY(r) + CHIP_H - 1, chipX(c) + chipW(), chipY(r) + CHIP_H, on ? TINTS[r] : 0xFF34303E);
            NenUI.fitText(g, this.font, chip(r, c), chipX(c) + 4, chipY(r) + 3, chipW() - 8, on ? TINTS[r] : hover ? TEXT : DIM);
        }
        for (Ill ill : Ill.values()) {
            int ix = illX(ill), iy = illY(ill), iw = illW();
            boolean fits = ill.fits(knot, pulse, cause), on = ill == chosen;
            g.fill(ix, iy, ix + iw, iy + ILL_H - 2, on ? PAGE_ON : hit(mouseX, mouseY, ix, iy, iw, ILL_H - 2) ? 0xFF2C251E : PAGE);
            if (on) g.renderOutline(ix, iy, iw, ILL_H - 2, GOLD);
            NenUI.fitText(g, this.font, ill.label(), ix + 6, iy + 4, iw - 28, fits ? INK : FADED);
            if (ill.dose != null && fits) item(g, new ItemStack(ill.dose.item()), ix + iw - 17, iy + 1, 14);
        }
        if (chosen == null) {
            lines(g, Clinic.tr(treats ? "pick" : "read"), x, noteY() + 2, w, 3, DIM);
            return;
        }
        NenUI.fitText(g, this.font, Clinic.tr("signs", chosen.knot.label(), chosen.pulse.label(), chosen.cause.label()), x, noteY(), w, ROSE);
        lines(g, note(cap, chosen), x, noteY() + 11, w, treats && chosen.dose != null ? 2 : 4, TEXT);
    }

    /** Lo que pone al margen. En la última página, lo que se escribió. */
    private static Component note(INenCapability cap, Ill ill) {
        if (ill != Ill.INVIERNO) return ill.text();
        return LaMismaCuenta.hasNotebook(cap) ? Clinic.tr("last.stay") : LaMismaCuenta.hasWinter(cap) ? Clinic.tr("last.mine", player()) : ill.text();
    }

    private static Component player() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? Component.empty() : mc.player.getName();
    }

    private int chipW() { return (bookW() + 3) / 4 - 3; }
    private int chipX(int c) { return bookX() + c * (chipW() + 3); }
    private int chipY(int r) { return chipsY() + r * (CHIP_H + 2); }
    private int illW() { return (bookW() + 4) / COLS - 4; }
    private int illX(Ill ill) { return bookX() + ill.ordinal() / (Ill.values().length / COLS) * (illW() + 4); }
    private int illY(Ill ill) { return illsY() + ill.ordinal() % (Ill.values().length / COLS) * ILL_H; }

    private static Component chip(int r, int c) { return r == 0 ? Ill.Knot.values()[c].label() : r == 1 ? Pulse.BOOK.get(c).label() : Ill.Cause.values()[c].label(); }
    private boolean isOn(int r, int c) { return r == 0 ? knot == Ill.Knot.values()[c] : r == 1 ? pulse == Pulse.BOOK.get(c) : cause == Ill.Cause.values()[c]; }

    private void toggle(int r, int c) {
        boolean on = isOn(r, c);
        switch (r) {
            case 0 -> knot = on ? null : Ill.Knot.values()[c];
            case 1 -> pulse = on ? null : Pulse.BOOK.get(c);
            default -> cause = on ? null : Ill.Cause.values()[c];
        }
    }

    // ── Los botones ───────────────────────────────────────────────────────────

    private static boolean canSee() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap != null && SkillTree.GYO.isUnlocked(cap);
    }

    private int mine(Dose dose) { return this.minecraft == null || this.minecraft.player == null ? 0 : Pouch.count(this.minecraft.player, x -> x.is(dose.item())); }

    @Override
    protected List<Act> acts() {
        ClinicState s = state();
        INenCapability cap = ClientNenData.localPlayer();
        if (s == null || cap == null) return List.of();
        List<Act> out = new ArrayList<>();
        int x = sideX(), y = rowsY(), by = t() + H - 24;
        Patient it = patient();
        if (it == null) {
            if (s.isOpen()) {
                out.add(new Act(Clinic.tr("do.point"), x, by, SIDE / 2 - 2, 18, true, () -> send("point")));
                out.add(new Act(Clinic.tr("do.drop"), x + SIDE / 2 + 2, by, SIDE / 2 - 2, 18, true, () -> send("drop")));
                return out;
            }
            boolean can = this.minecraft != null && this.minecraft.level != null && Clinic.canAsk(cap, Bounties.day(this.minecraft.level));
            String key = can ? "ask" : !LaMismaCuenta.hasBag(cap) ? "soon" : LaMismaCuenta.isBusy(cap) ? "busy" : "done";
            out.add(new Act(Clinic.tr("do." + key), x, by, SIDE, 18, can, () -> {
                send("ask");
                if (this.minecraft != null) this.minecraft.setScreen(null);
            }));
            return out;
        }
        boolean time = s.hours() > 0;
        if (!it.isLooked()) out.add(new Act(Clinic.tr(canSee() ? "do.gyo" : "do.look"), x, y, SIDE, ROW - 2, !canSee(), () -> send("look:" + bed)));
        if (!it.isHeard()) out.add(new Act(Clinic.tr("do.hear"), x, y + ROW, SIDE, ROW - 2, time, () -> send("hear:" + bed)));
        if (!it.isAsked()) out.add(new Act(Clinic.tr("do.question"), x, y + ROW * 2, SIDE, ROW - 2, time, () -> send("ask:" + bed)));
        if (chosen == null || chosen.dose == null) return out;
        int have = mine(chosen.dose), half = bookW() / 2 - 2;
        out.add(new Act(Clinic.tr("do.give", chosen.dose.label()), bookX(), by, half, 18, true, () -> give(false)));
        out.add(new Act(Clinic.tr("do.own", have), bookX() + half + 4, by, half, 18, have > 0, () -> give(true)));
        return out;
    }

    private void give(boolean own) { if (chosen != null) send("give:" + bed + ":" + chosen.id() + (own ? ":own" : ":bag")); }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (inBackChip(mx, my, l() + 6, t() + 3, closeLabel())) {
            onClose();
            return true;
        }
        if (strip.isOn() && hit(mx, my, sideX(), stripY(), SIDE, STRIP_H)) {
            strip.tap();
            return true;
        }
        for (int r = 0; r < 3; r++) for (int c = 0; c < 4; c++) if (hit(mx, my, chipX(c), chipY(r), chipW(), CHIP_H)) {
            click();
            toggle(r, c);
            return true;
        }
        for (Ill ill : Ill.values()) if (hit(mx, my, illX(ill), illY(ill), illW(), ILL_H - 2)) {
            click();
            chosen = ill == chosen ? null : ill;
            return true;
        }
        return press(mx, my) || super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_SPACE && strip.isOn()) {
            strip.tap();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    /** Señala un mal, para las fotos. */
    public ClinicScreen showing(Ill ill) {
        chosen = ill;
        return this;
    }

    private static void send(String action) { PacketDistributor.sendToServer(new PhoneActionPacket("clinic:" + action)); }
}
