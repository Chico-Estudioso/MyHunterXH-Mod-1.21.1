package com.myhunterxh.client.race;

import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Lo que el sitio o la hora le están haciendo a tu raza ahora mismo, encima del preparado. Si no pasa nada, no sale nada. */
public final class RaceOverlay implements LayeredDraw.Layer {

    private static final int R = 9;
    private static final int HARM = 0xFFFF7A4A, MOON = 0xFFDCE4FF;

    @Override
    public void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer me = mc.player;
        INenCapability cap = ClientNenData.localPlayer();
        if (me == null || mc.options.hideGui || me.isSpectator() || cap == null) return;
        Race race = cap.race().race();
        if (race == Race.VAMPIRO && Races.isInSun(me)) sign(g, Items.SUNFLOWER, 1, HARM);
        else if (race == Race.AGUA && cap.race().wet() > 0) sign(g, Items.WATER_BUCKET, (float) cap.race().wet() / RaceState.SOAKED, 0xFF000000 | race.color);
        else if (race == Race.AGUA && Races.isDry(me)) sign(g, Items.DEAD_BUSH, 1, HARM);
        else if (race == Race.LOBO && Races.isFullMoon(me.level())) sign(g, Items.SNOWBALL, 1, MOON);
    }

    private static void sign(GuiGraphics g, Item icon, float part, int color) {
        int cx = g.guiWidth() / 2 + 122, cy = g.guiHeight() - 60;
        NenUI.disc(g, cx, cy, R, 0xB0100E18);
        NenUI.ring(g, cx, cy, R, 2, 0xFF3A3648);
        NenUI.arc(g, cx, cy, R, 2, 0.0F, part, color);
        g.pose().pushPose();
        g.pose().translate(cx - 6, cy - 6, 0);
        g.pose().scale(0.75F, 0.75F, 1.0F);
        g.renderItem(new ItemStack(icon), 0, 0);
        g.pose().popPose();
    }
}
