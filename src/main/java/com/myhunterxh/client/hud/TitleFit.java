package com.myhunterxh.client.hud;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.speech.SpeechOverlay;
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
 * El cartel grande del centro cabe siempre y nada lo tapa. Minecraft lo dibuja a cuatro veces el tamaño de la letra sin mirar el ancho, y los nombres largos,
 * como «Campamento de la expedición», salían cortados por los dos lados. Si a la derecha hay alguien hablando, se aparta: lo que pide una Calamidad no puede quedar debajo.
 * Y va más arriba de lo suyo: el chat está subido para dejar sitio al aura y caía encima de la segunda línea, que en un golpe letal es la que dice cómo librarse.
 * El panel de misiones, que queda a esa altura, se quita mientras tanto.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class TitleFit {

    /** Aire que queda a cada lado. */
    private static final int MARGIN = 14;
    /** Lo que se sube: la segunda línea queda por encima de las cuatro últimas del chat. */
    private static final int RAISE = 34;
    /** Lo que ocupa de alto, desde el medio de la pantalla: el nombre, por encima, y lo de debajo. */
    private static final int OVER = 40 + RAISE, UNDER = 28 - RAISE;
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
        GuiGraphics g = event.getGuiGraphics();
        Place it = place(mc, g, event.getPartialTick().getGameTimeDeltaPartialTick(false));
        last = it.scale;
        moved = true;
        g.pose().pushPose();
        g.pose().translate(it.at, g.guiHeight() / 2 - RAISE, 0);
        g.pose().scale(last, last, 1.0F);
        g.pose().translate(-g.guiWidth() / 2, -g.guiHeight() / 2, 0);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void after(final RenderGuiLayerEvent.Post event) {
        if (!moved || !event.getName().equals(VanillaGuiLayers.TITLE)) return;
        moved = false;
        event.getGuiGraphics().pose().popPose();
    }

    /** Hay uno puesto y llega hasta esa franja de la pantalla, entre esos dos lados. */
    public static boolean covers(Minecraft mc, GuiGraphics g, int from, int to, float partial) {
        TitleAccess texts = (TitleAccess) mc.gui;
        if (texts.myhunterxh$title() == null || texts.myhunterxh$time() <= 0) return false;
        Place it = place(mc, g, partial);
        return it.at - it.half < to + MARGIN && it.at + it.half > from - MARGIN;
    }

    /** Dónde queda su medio, a qué tamaño y cuánto ocupa a cada lado. */
    private record Place(float at, float scale, float half) {}

    private static Place place(Minecraft mc, GuiGraphics g, float partial) {
        TitleAccess texts = (TitleAccess) mc.gui;
        float need = Math.max(width(mc, texts.myhunterxh$title()) * 4, width(mc, texts.myhunterxh$subtitle()) * 2);
        int room = SpeechOverlay.left(mc, g.guiHeight() / 2 - OVER, g.guiHeight() / 2 + UNDER, partial);
        float scale = Math.min(1.0F, (room - 2 * MARGIN) / Math.max(1.0F, need)), half = need * scale / 2;
        return new Place(Math.min(g.guiWidth() / 2, room - MARGIN - half), scale, half);
    }

    private static int width(Minecraft mc, Component text) { return text == null ? 0 : mc.font.width(text); }
}
