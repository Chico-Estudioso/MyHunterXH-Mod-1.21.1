package com.myhunterxh.client.screen;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.mau.MauWheel;
import com.myhunterxh.client.ui.MauIcons;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.nen.QuickUse;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.mau.MauRegistry;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Tus Maus (触): las cuatro de tu tipo, para qué sirve cada una, cuáles tienes y de dónde sale la que falta. Se llevan todas; aquí se puede elegir la de la
 * novena ranura, que es lo mismo que hace la rueda con la barra de Nen abierta. Un autómata lleva ahí un Hatsu: la elegida le sale con el gesto.
 */
public class MauSelectScreen extends PickScreen {

    private static final int ICON = 32, TALL = 92;

    private final @Nullable Screen from;

    public MauSelectScreen() { this(null); }

    /** Al volver, a la pantalla de la que se venía. */
    public MauSelectScreen(@Nullable Screen from) {
        super(tr("title"));
        this.from = from;
    }

    private static Component tr(String key, Object... args) { return Component.translatable("screen.myhunterxh.mau_select" + (key.equals("title") ? "" : "." + key), args); }

    /** Con la 9 o, quien no la tiene para esto, con el gesto. */
    private static Component how(INenCapability cap, String key) { return tr(Loadout.mauKey(cap, key)); }

    private static List<MauTechnique> maus(INenCapability cap) { return cap == null ? List.of() : MauRegistry.of(cap.getNenType()); }

    @Override
    protected void init() {
        INenCapability cap = ClientNenData.localPlayer();
        if (cap != null) select(Math.max(0, maus(cap).indexOf(MauUnlocks.chosen(cap))));
    }

    @Override
    protected int count() { return maus(ClientNenData.localPlayer()).size(); }

    @Override
    protected int rowH() { return 50; }

    @Override
    protected QuickUse quick() { return QuickUse.MAU; }

    @Override
    protected String backLabel() { return Component.translatable("screen.myhunterxh.back").getString(); }

    @Override
    protected void back() { this.minecraft.setScreen(from == null ? new HatsuLoadoutScreen() : from); }

    @Override
    protected void row(GuiGraphics g, int i, int x, int y, int w, int h, boolean on, boolean hover) {
        INenCapability cap = ClientNenData.localPlayer();
        MauTechnique mau = maus(cap).get(i);
        boolean mine = MauUnlocks.has(cap, mau);
        int color = 0xFF000000 | mau.role().color;
        cell(g, x, y, w, h, on, hover, color);
        g.fill(x + 7, y + 6, x + 7 + ICON + 2, y + 6 + ICON + 2, 0xFF0B0B12);
        MauIcons.draw(g, mau, x + 8, y + 7, ICON, mine ? 0xFFFFFFFF : 0xFF3C3C48);
        int tx = x + ICON + 16, room = w - ICON - 20;
        NenUI.fitText(g, this.font, mau.title(), tx, y + 7, room, mine ? TEXT : OFF);
        NenUI.fitText(g, this.font, mau.role().title(), tx, y + 19, room, mine ? color : OFF);
        Component how = !mine ? tr("missing") : mau == MauUnlocks.chosen(cap) ? how(cap, "with_key") : mau == MauUnlocks.quick(cap) ? how(cap, "with_gesture") : null;
        if (how != null) NenUI.fitText(g, this.font, how, tx, y + 31, room, !mine ? DIM : mau == MauUnlocks.chosen(cap) ? GOLD : GOOD);
    }

    @Override
    protected void detail(GuiGraphics g, int i, int x, int y, int w, int h, int mouseX, int mouseY) {
        INenCapability cap = ClientNenData.localPlayer();
        MauTechnique mau = maus(cap).get(i);
        boolean mine = MauUnlocks.has(cap, mau), off = QuickUse.MAU.isOff(cap);
        int color = 0xFF000000 | mau.role().color, type = 0xFF000000 | mau.type().getColor();
        stage(g, x, y, w, TALL, type);
        NenUI.glow(g, x + w / 4, y + TALL / 2, 38, mau.type().getColor(), 60, 6);
        MauIcons.draw(g, mau, x + w / 4 - 32, y + TALL / 2 - 32, 64, mine ? 0xFFFFFFFF : 0xFF50505C);
        NenUI.playerIn(g, x + w / 2, y + 6, x + w - 10, y + TALL - 4, 38, mouseX, mouseY);

        int ty = y + TALL + 7;
        g.drawString(this.font, mau.title(), x, ty, type, false);
        g.drawString(this.font, mau.role().title(), x + w - this.font.width(mau.role().title()), ty, color, false);
        ty = lines(g, mau.text(), x, ty + 13, w, 4, TEXT) + 3;
        ty = lines(g, tr("cost", Math.round(mau.role().aura()), mau.role().rest() / 20), x, ty, w, 1, GOLD) + 2;
        if (!mine) lines(g, tr("from." + MauUnlocks.sourceOf(mau).id), x, ty, w, 2, BAD);
        else if ((mau == MauUnlocks.quick(cap) || Loadout.hasNinth(cap)) && off) lines(g, Component.translatable("quick.myhunterxh.is_off"), x, ty, w, 2, BAD);
        else lines(g, how(cap, mau == MauUnlocks.quick(cap) ? "use_both" : "use"), x, ty, w, 2, DIM);
    }

    @Override
    protected List<Act> acts() {
        INenCapability cap = ClientNenData.localPlayer();
        List<MauTechnique> all = maus(cap);
        if (all.isEmpty()) return List.of();
        MauTechnique mau = all.get(Math.min(sel, all.size() - 1));
        boolean mine = MauUnlocks.has(cap, mau), worn = mau == MauUnlocks.chosen(cap);
        return List.of(new Act(mine ? how(cap, worn ? "chosen" : "choose") : tr("locked"), detailX(), listY() + bodyH() - 18, detailW(), 18, mine && !worn,
                () -> MauWheel.choose(cap, mau)));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        super.render(g, mouseX, mouseY, partial);
        if (count() == 0) g.drawCenteredString(this.font, Component.translatable("mau.myhunterxh.no_type"), this.width / 2, this.height / 2, DIM);
    }
}
