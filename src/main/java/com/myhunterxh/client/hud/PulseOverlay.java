package com.myhunterxh.client.hud;

import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.inner.Pulse;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;

/** Pulso perfecto: un aro alrededor de la mira que se cierra en cada latido. Blanco, es ahora. */
public final class PulseOverlay implements LayeredDraw.Layer {

    private static final int AIM = 5, REACH = 13;

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null || mc.options.hideGui || mc.player.isSpectator() || !Pulse.isOpen(mc.player)) return;
        int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2, gold = 0xFF000000 | Pulse.COLOR, every = NenConfig.COMMON.pulseEvery.get();
        long time = mc.level.getGameTime();
        float phase = (Math.floorMod(time, (long) every) + delta.getGameTimeDeltaPartialTick(false)) / every;
        boolean now = Pulse.isBeat(time);
        NenUI.ring(g, cx, cy, AIM, 1, NenUI.withAlpha(gold, now ? 255 : 90));
        NenUI.ring(g, cx, cy, AIM + Math.round(REACH * (1 - phase)), 1, now ? 0xFFFFFFFF : NenUI.withAlpha(gold, 70 + Math.round(130 * phase)));
    }
}
