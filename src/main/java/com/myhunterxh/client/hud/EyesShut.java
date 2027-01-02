package com.myhunterxh.client.hud;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.world.effect.MobEffects;

/** Los ojos cerrados, al cruzar el jardín de Pairo ({@link com.myhunterxh.mentor.meet.PairoErrand}). Lo de cerca apenas se adivina: hay que acordarse, y escuchar. */
public final class EyesShut implements LayeredDraw.Layer {

    private static final int DARK = 0xE6060408;

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        INenCapability cap = ClientNenData.localPlayer();
        if (mc.player == null || cap == null || !cap.meet().isAsked() || !cap.meet().goal().equals("cross") || !mc.player.hasEffect(MobEffects.BLINDNESS)) return;
        g.fill(0, 0, g.guiWidth(), g.guiHeight(), DARK);
    }
}
