package com.myhunterxh.client.nodes;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.clash.ClashOverlay;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.hatsu.clash.Rhythm;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.SeriesPacket;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Sesenta y cuatro golpes en pantalla: el aro del choque, los seis compases y cuántos golpes lleva el que toca. */
public final class SeriesOverlay implements LayeredDraw.Layer {

    private static final int GOOD = 0xFF7CFFB0, BAD = 0xFFFF5A4A;

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        INenCapability cap = ClientNenData.localPlayer();
        SeriesPacket now = ClientSeries.now();
        if (now == null || mc.player == null || mc.options.hideGui || cap == null) return;
        float part = delta.getGameTimeDeltaPartialTick(false);
        if (ClientSeries.isOn()) draw(g, mc, ClientSeries.rhythm(), now.every(), ClientSeries.time() + part, cap.auraColor(), ClientSeries.pressedFor(), ClientSeries.pressedWell());
        else over(g, mc.font, now.state(), cap.auraColor(), ClientSeries.endedFor() + part);
    }

    /** @param t ticks desde que empezó; {@code pressed}, los que hace que se ha pegado, o -1 */
    public static void draw(GuiGraphics g, Minecraft mc, Rhythm rhythm, int every, float t, int color, int pressed, boolean well) {
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2, beat = 1;
        while (beat < rhythm.beats() && t > rhythm.at(beat) + Rhythm.MARGIN) beat++;
        boolean onBeat = rhythm.isOnBeat(t);
        ClashOverlay.ring(g, cx, cy, Mth.clamp((rhythm.at(beat) - t) / (beat == 1 ? Rhythm.LEAD : every), 0, 1), onBeat, color);
        if (pressed >= 0 && pressed < 7) NenUI.ring(g, cx, cy, 15 + pressed * 2, 2, NenUI.withAlpha(well ? GOOD : BAD, 230 - pressed * 30));
        int gap = 15, x0 = cx - gap * (rhythm.beats() - 1) / 2, y = cy - 62;
        for (int i = 1; i <= rhythm.beats(); i++) {
            int x = x0 + gap * (i - 1);
            boolean gone = t > rhythm.at(i) + Rhythm.MARGIN;
            NenUI.disc(g, x, y, 5, 0xB0100E18);
            if (rhythm.wasHit(i)) NenUI.disc(g, x, y, 4, 0xFF000000 | color);
            else if (rhythm.wasMissed(i) || gone) NenUI.disc(g, x, y, 2, BAD);
            NenUI.ring(g, x, y, 5, 1, i == beat && !gone ? 0xFFFFFFFF : 0xFF6A6676);
            g.drawCenteredString(mc.font, String.valueOf(1 << i), x, y + 9, i == beat && !gone ? 0xFFFFFFFF : 0xFF9A9AAC);
        }
        if (t < rhythm.at(2)) g.drawCenteredString(mc.font, Component.translatable("hud.myhunterxh.clash.key", mc.options.keyAttack.getTranslatedKeyMessage()), cx, cy + 24, onBeat ? 0xFFFFFFFF : 0xFFFFE08A);
    }

    private static void over(GuiGraphics g, Font font, SeriesPacket.State how, int color, float age) {
        float show = Mth.clamp((ClientSeries.SHOWN - age) / 10, 0, 1);
        if (show <= 0.03F || how == SeriesPacket.State.OVER) return; // con fallos se acaba sin más: el daño ya se ha visto
        boolean perfect = how == SeriesPacket.State.PERFECT;
        g.pose().pushPose();
        g.pose().translate(g.guiWidth() / 2.0F, g.guiHeight() / 2.0F + 25, 0);
        g.pose().scale(1.5F, 1.5F, 1);
        g.drawCenteredString(font, Component.translatable("hud.myhunterxh.series." + (perfect ? "perfect" : "cut")), 0, 0, (int) (255 * show) << 24 | (perfect ? color : BAD) & 0xFFFFFF);
        g.pose().popPose();
    }
}
