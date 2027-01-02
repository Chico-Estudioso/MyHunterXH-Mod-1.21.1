package com.myhunterxh.client.hud;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.mixin.TitleAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/**
 * El cartel grande del centro cabe siempre y el chat no lo tapa. Minecraft lo dibuja a cuatro veces el tamaño de la letra sin mirar el ancho, y los nombres largos,
 * como «Campamento de la expedición», salían cortados por los dos lados. Y como el chat va subido para dejar sitio al aura, caía encima de la segunda línea, que en un
 * golpe letal es la que dice cómo librarse.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class TitleFit {

    /** Aire que queda a cada lado. */
    private static final int MARGIN = 14;
    /** Lo que se sube: la segunda línea queda por encima de las cuatro últimas del chat. */
    private static final int RAISE = 34;
    private static boolean moved;
    private static float last = 1.0F;

    private TitleFit() {}

    /** A cuánto se ha dibujado el último cartel: 1 es el tamaño de siempre. */
    public static float last() { return last; }

    // El último en mirar: si otro mod quita el cartel, aquí ya no se llega y no hay nada que deshacer.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void before(final RenderGuiLayerEvent.Pre event) {
        if (!event.getName().equals(VanillaGuiLayers.TITLE)) return;
        Minecraft mc = Minecraft.getInstance();
        TitleAccess texts = (TitleAccess) mc.gui;
        GuiGraphics g = event.getGuiGraphics();
        float need = Math.max(width(mc, texts.myhunterxh$title()) * 4, width(mc, texts.myhunterxh$subtitle()) * 2);
        last = Math.min(1.0F, (g.guiWidth() - 2 * MARGIN) / Math.max(1.0F, need));
        moved = true;
        g.pose().pushPose();
        g.pose().translate(0, -RAISE, 0);
        g.pose().translate(g.guiWidth() / 2, g.guiHeight() / 2, 0);
        g.pose().scale(last, last, 1.0F);
        g.pose().translate(-g.guiWidth() / 2, -g.guiHeight() / 2, 0);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void after(final RenderGuiLayerEvent.Post event) {
        if (!moved || !event.getName().equals(VanillaGuiLayers.TITLE)) return;
        moved = false;
        event.getGuiGraphics().pose().popPose();
    }

    private static int width(Minecraft mc, Component text) { return text == null ? 0 : mc.font.width(text); }
}
