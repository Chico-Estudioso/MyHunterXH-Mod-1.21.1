package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.FusionLookPacket.Act;
import com.myhunterxh.network.SelectRolePacket;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.prestige.PrestigeTool;
import com.myhunterxh.profession.Professions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** Las seis profesiones: con qué sube cada una, lo que da y cómo se lleva. Elegir pide confirmarlo, porque es para toda la vida. */
public class RoleSelectScreen extends PickScreen {

    private static final HunterRole[] ROLES = HunterRole.selectable();
    private static final int STAGE = 54;

    /** La que ya se ha pulsado una vez, a falta de confirmarlo. */
    private HunterRole sure;

    public RoleSelectScreen() {
        super(Component.translatable("role.myhunterxh.select_title"));
        INenCapability cap = ClientNenData.localPlayer();
        for (int i = 0; i < ROLES.length; i++) if (cap != null && cap.getHunterRole() == ROLES[i]) sel = i;
    }

    private static Component tr(String key, Object... args) { return Component.translatable("screen.myhunterxh.role." + key, args); }

    private static int color(HunterRole r) { return 0xFF000000 | r.getColor(); }

    private static boolean isMine(HunterRole r) {
        INenCapability cap = ClientNenData.localPlayer();
        return cap != null && cap.getHunterRole() == r;
    }

    private static int points(HunterRole r) {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? 0 : cap.getRolePrestige(r);
    }

    /** El grado en el que está, o 0 si nunca ha empezado con ella. */
    private static int grade(HunterRole r) { return isMine(r) || points(r) > 0 ? Professions.gradeOf(points(r)) : 0; }

    /** «7/15», o solo los puntos si ya no hay más grados. */
    private static String progress(HunterRole r) {
        int grade = grade(r);
        return grade == Professions.TOP ? String.valueOf(points(r)) : points(r) + "/" + Professions.pointsFor(Math.max(1, grade) + 1);
    }

    @Override
    protected int count() { return ROLES.length; }

    @Override
    protected int rowH() { return 35; }

    @Override
    protected void picked(int i, int button, boolean again) { if (!again) sure = null; }

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        HunterRole r = ROLES[i];
        cell(g, x, y, w, h, on, hover, color(r));
        NenUI.disc(g, x + 18, y + h / 2, 10, NenUI.withAlpha(color(r), 0x40));
        emblem(g, r, x + 18, y + h / 2, 1.5F);
        NenUI.fitText(g, this.font, Component.translatable(r.getTranslationKey()), x + 34, y + 7, w - 40, on ? color(r) : TEXT);
        int grade = grade(r);
        NenUI.fitText(g, this.font, grade == 0 ? tr("new") : tr(isMine(r) ? "yours" : "grade", Professions.roman(grade), progress(r)), x + 34, y + 18, w - 40, isMine(r) ? GOLD : DIM);
    }

    private void emblem(GuiGraphics g, HunterRole r, int cx, int cy, float scale) {
        g.pose().pushPose();
        g.pose().translate(cx - this.font.width(r.getPrestigeIcon()) * scale / 2, cy - 4 * scale, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(this.font, r.getPrestigeIcon(), 0, 0, color(r), false);
        g.pose().popPose();
    }

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        HunterRole r = ROLES[i];
        int grade = grade(r);
        stage(g, x, y, w, STAGE, r.getColor());
        NenUI.glow(g, x + w / 2, y + STAGE / 2, 28, r.getColor(), 50, 6);
        emblem(g, r, x + 34, y + STAGE / 2, 3);
        emblem(g, r, x + w - 34, y + STAGE / 2, 3);
        NenUI.playerIn(g, x + 60, y + 3, x + w - 60, y + STAGE - 2, 23, mouseX, mouseY);
        int ty = y + STAGE + 6;
        g.drawString(this.font, Component.translatable(r.getTranslationKey()), x, ty, color(r), false);
        steps(g, r, grade, x + w, ty);
        ty = part(g, tr("earns"), Component.translatable(r.getTranslationKey() + ".earns"), x, ty + 14, w);
        ty = part(g, tr("at", Professions.roman(Math.max(1, grade))), Professions.perk(r, Math.max(1, grade)), x, ty, w);
        if (grade < Professions.TOP) ty = part(g, tr("at", Professions.roman(Professions.TOP)), Professions.perk(r, Professions.TOP), x, ty, w);
        Plot plot = Plot.of(r);
        if (plot != null) part(g, tr("plot"), plot.tr("hook"), x, ty, w);
        if (!acts().isEmpty()) g.drawString(this.font, tr(owned() ? "again" : "final"), x, y + h - 29, sure == r ? BAD : DIM, false);
    }

    /** Los cinco grados, uno por casilla, pegados a la derecha. */
    private void steps(GuiGraphics g, HunterRole r, int grade, int right, int y) {
        for (int i = Professions.TOP; i >= 1; i--) {
            String roman = Professions.roman(i);
            right -= 17;
            g.fill(right, y - 2, right + 15, y + 9, i <= grade ? NenUI.withAlpha(color(r), 0xB0) : 0xFF24202E);
            g.drawString(this.font, roman, right + (16 - this.font.width(roman)) / 2, y, i <= grade ? 0xFFFFFFFF : OFF, false);
        }
    }

    /** «Cómo sube: …», todo seguido: con su trama son cuatro, y en renglones aparte no caben encima del botón. */
    private int part(GuiGraphics g, Component title, Component text, int x, int y, int w) {
        return lines(g, Component.empty().append(title.copy().append(": ").withColor(DIM & 0xFFFFFF)).append(text), x, y, w, 2, TEXT) + 4;
    }

    /** Con la Mano del origen se cambia cuando se quiera. */
    private static boolean owned() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap != null && cap.prestige().owns(PrestigeTool.MANO);
    }

    @Override
    protected List<Act> acts() {
        HunterRole r = ROLES[sel];
        INenCapability cap = ClientNenData.localPlayer();
        if (cap == null || isMine(r) || !Professions.canChoose(cap)) return List.of();
        return List.of(new Act(tr(sure == r ? "sure" : "choose", Component.translatable(r.getTranslationKey())), detailX(), listY() + bodyH() - 18, detailW(), 18, true, () -> {
            if (sure != r) {
                sure = r;
                return;
            }
            PacketDistributor.sendToServer(new SelectRolePacket(r.getSerialName()));
            onClose();
        }));
    }
}
