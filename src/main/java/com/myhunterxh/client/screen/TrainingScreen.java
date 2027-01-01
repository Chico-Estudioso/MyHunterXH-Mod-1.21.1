package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.HatsuIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas;
import com.myhunterxh.mentor.BondState;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.LearnUmbrellaNodePacket;
import com.myhunterxh.network.MentorActionPacket;
import com.myhunterxh.network.MentorActionPacket.Action;
import com.myhunterxh.weapon.Arm;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Hablar con un instructor. A la izquierda, él, vuestro vínculo y lo que da subirlo; en medio, sus técnicas y lo que queda por hacer hoy; a la
 * derecha, su prueba o la técnica elegida con lo que te falta. Con la rama cerrada, sus técnicas también se leen. Las reglas son las de
 * {@link Bonds} y {@link Learning}.
 */
public class TrainingScreen extends PickScreen {

    private static final int SIDE = 110;
    private static final int LOVE = 0xFFE08CFF;

    private final NenMentor mentor;
    private final Teacher teacher;
    private final HatsuUmbrellas.Umbrella umbrella;
    /** Con la rama cerrada: si se lee la técnica elegida, en vez de su prueba. */
    private boolean reading;

    public TrainingScreen(NenMentor mentor) {
        super(mentor.getDisplayName());
        this.mentor = mentor;
        this.teacher = Teacher.of(mentor);
        this.umbrella = teacher.umbrella();
    }

    /** Deja abierta la ficha de una técnica, esté la rama como esté. */
    public TrainingScreen read(int technique) {
        sel = technique;
        reading = true;
        return this;
    }

    private static Component tr(String key, Object... args) {
        return Component.translatable("screen.myhunterxh.mentor." + key, args);
    }

    private int color() { return 0xFF000000 | teacher.type().getColor(); }
    private LocalPlayer me() { return this.minecraft.player; }
    private Component refusal(INenCapability cap) { return Bonds.refusal(me(), cap, teacher); }
    private boolean isOpen(INenCapability cap) { return cap.hasUnlockedUmbrella(umbrella.id()); }
    /** Nobunaga no enseña ningún Hatsu: en su lista van las cuatro armas de Nen. */
    private boolean arms() { return umbrella.isBare(); }
    private void ask(Action what) { PacketDistributor.sendToServer(new MentorActionPacket(mentor.getId(), what)); }

    @Override
    protected int count() { return arms() ? Arm.values().length : umbrella.nodes().size(); }
    @Override
    protected int listX() { return left() + 8 + SIDE + 6; }
    @Override
    protected int listW() { return 128; }
    @Override
    protected int rowH() { return count() > 3 ? 21 : 24; } // con cuatro, para que quepa lo de hoy
    @Override
    protected int headH() { return HEAD + 18; }

    private int todayY() { return listY() + count() * rowH() + 6; }

    // ── Él y el vínculo ───────────────────────────────────────────────────────

    @Override
    protected void head(GuiGraphics g, int x, int y, int w, int mouseX, int mouseY) {
        int t = top(), color = color(), mid = x + SIDE / 2, foot = t + H - 8;
        INenCapability cap = ClientNenData.localPlayer();
        stage(g, x, y, SIDE, H - HEAD - 8, color);
        NenUI.entityModel(g, x + 2, y + 8, x + SIDE - 2, foot - 54, mouseX, mouseY, mentor);
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);
        g.fillGradient(x, foot - 68, x + SIDE, foot - 1, 0x000E1120, 0xF00E1120);
        Component rank = Component.translatable(teacher.rank().getTranslationKey());
        int wide = Math.min(SIDE - 8, this.font.width(rank));
        NenUI.fitText(g, this.font, rank, mid - wide / 2, foot - 56, wide, color);
        if (cap != null) {
            Bonds.Level level = Bonds.level(cap, teacher), next = level.next();
            int points = Bonds.points(cap, teacher);
            g.drawCenteredString(this.font, level.label(), mid, foot - 44, LOVE);
            bar(g, x + 8, foot - 33, SIDE - 16, 4, points / (float) Bonds.MAX, LOVE);
            for (Bonds.Level l : Bonds.Level.values()) {
                if (l.need() > 0) g.fill(x + 8 + (SIDE - 16) * l.need() / Bonds.MAX, foot - 34, x + 9 + (SIDE - 16) * l.need() / Bonds.MAX, foot - 28, 0xFF0E1120);
            }
            under(g, next == null ? tr("bond_top") : tr("bond_next", points, next.need(), next.label()), mid, foot - 24, DIM);
            under(g, tr("bond_gain", (next == null ? level : next).gain()), mid, foot - 13, TEXT);
        }
        g.pose().popPose();

        int tx = listX(), tw = left() + W - 8 - tx;
        NenUI.fitText(g, this.font, tr("umbrella", Component.translatable(umbrella.nameKey())), tx, y, tw, color);
        g.fill(tx, y + 12, tx + tw, y + 13, EDGE);
        if (cap != null && refusal(cap) == null) today(g, cap, tx, todayY());
        if (cap != null && !isOpen(cap)) tabs(g, List.of(tr(refusal(cap) == null ? "trial" : "refused"), tr(arms() ? "arm" : "technique")), reading ? 1 : 0, detailX(), listY(), detailW(), mouseX, mouseY);
    }

    private void under(GuiGraphics g, Component text, int mid, int y, int color) {
        int w = Math.min(SIDE - 8, this.font.width(text));
        NenUI.fitText(g, this.font, text, mid - w / 2, y, w, color);
    }

    /** Sobre el vínculo, para qué sirve cada nivel. */
    @Override
    protected void late(GuiGraphics g, int over, int mouseX, int mouseY) {
        INenCapability cap = ClientNenData.localPlayer();
        int foot = top() + H - 8;
        if (cap == null || !hit(mouseX, mouseY, left() + 8, foot - 46, SIDE, 46)) return;
        List<FormattedCharSequence> tip = new ArrayList<>();
        for (Bonds.Level l : Bonds.Level.values()) {
            if (l.need() <= 0) continue;
            boolean has = Bonds.is(cap, teacher, l);
            tip.add(Component.literal(has ? "✔ " : "• ").append(l.label()).append(" · " + l.need()).withStyle(has ? ChatFormatting.GREEN : ChatFormatting.LIGHT_PURPLE).getVisualOrderText());
            tip.addAll(this.font.split(l.perk(), 200));
        }
        g.renderTooltip(this.font, tip, mouseX, mouseY);
    }

    @Override
    protected boolean headClick(double mx, double my) {
        INenCapability cap = ClientNenData.localPlayer();
        int tab = cap == null || isOpen(cap) ? -1 : tabAt(2, detailX(), listY(), detailW(), mx, my);
        if (tab < 0) return false;
        click();
        reading = tab == 1;
        return true;
    }

    @Override
    protected void picked(int i, int button, boolean again) { reading = true; }

    /** Lo que queda por hacer hoy con él: el detalle de cada botón. */
    private void today(GuiGraphics g, INenCapability cap, int x, int y) {
        NenConfig cfg = NenConfig.COMMON;
        int w = listW();
        g.drawString(this.font, tr("today"), x, y, GOLD, false);
        boolean lesson = left(cap, BondState.Daily.LESSON), able = teacher.lesson.isWithin(cap), duel = left(cap, BondState.Daily.DUEL), gift = left(cap, BondState.Daily.GIFT);
        if (!able) NenUI.fitText(g, this.font, tr("lesson.locked", Component.translatable(teacher.lesson.skill.nameKey()), teacher.lesson.skill.getRequiredLevel()), x + 2, y + 31, w - 4, BAD);
        else note(g, lesson ? tr("lesson.gain", Component.translatable(teacher.lesson.attribute.key()), cfg.bondLesson[2].get()) : tr("tomorrow"), x, y + 31, w, lesson);
        int rest = cap.getSparCooldownTicks() / 20;
        note(g, rest > 0 ? tr("duel.rest", rest) : duel ? tr("duel.gain", cfg.bondDuelWin.get()) : tr("duel.done"), x, y + 61, w, rest <= 0 && duel);
        int value = Bonds.giftValue(teacher, me().getMainHandItem());
        note(g, !gift ? tr("tomorrow") : value > 0 ? tr("gift.gain", me().getMainHandItem().getHoverName(), value)
                : Bonds.is(cap, teacher, Bonds.Level.CONOCIDO) ? tr("gift.likes", new ItemStack(teacher.favourite()).getHoverName()) : tr("gift.hold"),
                x, y + 91, w, gift && value > 0);
    }

    private void note(GuiGraphics g, Component text, int x, int y, int w, boolean good) { NenUI.fitText(g, this.font, text, x + 2, y, w - 4, good ? GOOD : DIM); }

    private boolean left(INenCapability cap, BondState.Daily what) { return Bonds.left(me(), cap, teacher, what); }

    // ── Sus técnicas ──────────────────────────────────────────────────────────

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap != null && arms()) {
            arm(g, cap, Arm.values()[i], x, y, w, h, on, hover);
            return;
        }
        HatsuUmbrellas.Node node = umbrella.nodes().get(i);
        HatsuTechnique t = HatsuRegistry.get(node.techniqueId());
        if (cap == null || t == null) return;
        boolean learned = cap.hasLearnedHatsu(t.id()), ready = isOpen(cap) && Learning.ready(me(), cap, umbrella, node);
        cell(g, x, y, w, h, on && (reading || isOpen(cap)), hover, learned ? GOOD : ready ? GOLD : OFF);
        HatsuIcons.draw(g, t, x + 5, y + (h - 16) / 2, 16);
        NenUI.fitText(g, this.font, Component.translatable(t.nameKey()), x + 26, y + h / 2 - 4, w - (learned ? 42 : 30), learned ? GOOD : ready ? TEXT : DIM);
        if (learned) g.drawString(this.font, "✔", x + w - 12, y + h / 2 - 4, GOOD, false);
    }

    /** Una de las cuatro armas. Marcada, si ya ha sabido hacer lo suyo con ella. */
    private void arm(GuiGraphics g, INenCapability cap, Arm arm, int x, int y, int w, int h, boolean on, boolean hover) {
        boolean used = arm.isUsed(cap);
        cell(g, x, y, w, h, on && (reading || isOpen(cap)), hover, used ? GOOD : 0xFF000000 | arm.color);
        g.renderItem(new ItemStack(arm.item()), x + 5, y + (h - 16) / 2);
        NenUI.fitText(g, this.font, arm.label(), x + 26, y + h / 2 - 4, w - (used ? 42 : 30), used ? GOOD : TEXT);
        if (used) g.drawString(this.font, "✔", x + w - 12, y + h / 2 - 4, GOOD, false);
    }

    /** Lo que hace el arma con el Shu puesto y, debajo, lo que se gana aprendiendo con él. */
    private void armDetail(GuiGraphics g, INenCapability cap, Arm arm, int x, int y, int w, int limit) {
        int color = 0xFF000000 | arm.color;
        stage(g, x, y, w, 46, color);
        g.pose().pushPose();
        g.pose().translate(x + 7, y + 7, 0);
        g.pose().scale(2, 2, 1);
        g.renderItem(new ItemStack(arm.item()), 0, 0);
        g.pose().popPose();
        lines(g, arm.label(), x + 46, y + 9, w - 50, 3, color);
        y = lines(g, Component.translatable("arm.myhunterxh.with_shu", Component.translatable("arm.myhunterxh." + arm.id)), x, y + 53, w, 7, TEXT) + 6;
        lines(g, tr(isOpen(cap) ? "arm.has" : "arm.gives"), x, y, w, Math.max(0, (limit - y) / 10), isOpen(cap) ? GOOD : DIM);
    }

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null) return;
        Component no = refusal(cap);
        boolean open = isOpen(cap);
        int limit = top() + H - 30;
        if (!open) y += 20; // las pestañas
        if (!open && !reading) {
            if (no == null) trial(g, cap, x, y, w);
            else lines(g, teacher.where(), x, lines(g, no, x, y, w, 8, BAD) + 8, w, 3, DIM);
            return;
        }
        if (arms()) {
            armDetail(g, cap, Arm.values()[Math.min(i, count() - 1)], x, y, w, limit);
            return;
        }
        HatsuUmbrellas.Node node = umbrella.nodes().get(i);
        HatsuTechnique t = HatsuRegistry.get(node.techniqueId());
        if (t == null) return;
        int color = 0xFF000000 | t.type().getColor();
        stage(g, x, y, w, 46, color);
        HatsuIcons.draw(g, t, x + 7, y + 7, 32);
        lines(g, Component.translatable(t.nameKey()), x + 46, y + 9, w - 50, 3, color);
        y = lines(g, Component.translatable(t.descKey()), x, y + 53, w, 4, TEXT) + 5;
        if (cap.hasLearnedHatsu(t.id())) return;
        if (!open) { // sin la rama, las cuentas no dicen nada: solo qué pedirá
            lines(g, Learning.summary(umbrella, node), x, y, w, Math.max(0, (limit - y) / 10), DIM);
            return;
        }
        for (Learning.Need need : Learning.needs(me(), cap, umbrella, node)) y = need(g, need.what(), need.amount(), need.met(), x, y, w);
        if (Learning.lacksUses(cap, node)) lines(g, Component.translatable("screen.myhunterxh.tree.need.uses.tip"), x, y + 2, w, Math.max(0, (limit - y) / 10), DIM);
    }

    /** Lo que pide antes de abrir su rama, y cómo se hace. */
    private void trial(GuiGraphics g, INenCapability cap, int x, int y, int w) {
        boolean done = Bonds.passed(cap, teacher);
        int progress = Bonds.trialProgress(cap, teacher);
        y = lines(g, teacher.trialText(), x, y, w, 4, done ? GOOD : TEXT) + 6;
        bar(g, x, y, w, 6, progress / (float) teacher.times, done ? GOOD : GOLD);
        String count = done ? "✔" : progress + " / " + teacher.times;
        g.drawString(this.font, count, x + w - this.font.width(count), y + 10, done ? GOOD : GOLD, false);
        y += 26;
        if (Learning.isTooFar(cap, teacher)) lines(g, tr("too_far", HatsuTechnique.OPPOSITE_TYPE_MIN_LEVEL), x, y, w, 5, BAD);
        else if (done) lines(g, tr("earned"), x, y, w, 5, TEXT);
        else if (teacher.trial == Teacher.Trial.LESSONS) {
            g.drawString(this.font, teacher.lesson.label(), x, y, GOLD, false);
            lines(g, teacher.lesson.how(), x, y + 12, w, 6, DIM);
        } else lines(g, tr("how." + teacher.trial.name().toLowerCase(Locale.ROOT)), x, y, w, 6, DIM);
    }

    // ── Botones ───────────────────────────────────────────────────────────────

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        List<Act> out = new ArrayList<>();
        if (cap == null || refusal(cap) != null) return out;
        int lx = listX(), lw = listW(), ty = todayY() + 11;
        boolean met = teacher.trial != Teacher.Trial.ERRAND || Bonds.knows(cap, teacher); // a quien pide algo, primero se le conoce
        out.add(new Act(tr("lesson", teacher.lesson.label()), lx, ty, lw, 18, met && left(cap, BondState.Daily.LESSON) && teacher.lesson.isWithin(cap), () -> {
            ask(Action.LESSON);
            onClose();
        }));
        out.add(new Act(tr("duel"), lx, ty + 30, lw, 18, met && cap.getSparCooldownTicks() <= 0, () -> {
            ask(Action.DUEL);
            onClose();
        }));
        if (Meetings.owes(cap, teacher)) out.add(new Act(tr("pay", String.format("%,d", cap.meet().debt())), lx, ty + 60, lw, 18, cap.getJenny() >= cap.meet().debt(), () -> ask(Action.PAY)));
        else out.add(new Act(tr("gift"), lx, ty + 60, lw, 18, met && left(cap, BondState.Daily.GIFT) && Bonds.giftValue(teacher, me().getMainHandItem()) > 0, () -> ask(Action.GIFT)));

        int x = detailX(), w = detailW(), y = top() + H - 26;
        if (isOpen(cap) && arms()) return out; // ya lo sabe: lo demás es usarlas
        if (isOpen(cap)) {
            HatsuUmbrellas.Node node = umbrella.nodes().get(Math.min(sel, count() - 1));
            boolean known = cap.hasLearnedHatsu(node.techniqueId());
            out.add(new Act(tr(known ? "known" : "learn"), x, y, w, 18, Learning.ready(me(), cap, umbrella, node),
                    () -> PacketDistributor.sendToServer(new LearnUmbrellaNodePacket(umbrella.id(), node.techniqueId()))));
        } else if (Bonds.passed(cap, teacher)) {
            out.add(new Act(tr("begin"), x, y, w, 18, Learning.canOpen(me(), cap, teacher), () -> {
                ask(Action.OPEN);
                onClose();
            }));
        } else if (teacher.trial == Teacher.Trial.ERRAND) {
            out.add(new Act(tr("errand"), x, y, w, 18, true, () -> {
                ask(Action.ERRAND);
                onClose();
            }));
        }
        return out;
    }
}
