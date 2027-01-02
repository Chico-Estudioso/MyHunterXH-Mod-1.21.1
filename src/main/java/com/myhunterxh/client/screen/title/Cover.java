package com.myhunterxh.client.screen.title;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.mixin.LoadAccess;
import com.myhunterxh.client.ui.NenUI;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.joml.Matrix4f;

/** Las fotos S06 y P12. Se encuadran sin deformarlas al cambiar la proporción de la ventana. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class Cover {
    private static final ResourceLocation GATES = MyHunterXH.id("textures/gui/title/p12.png");
    private static final ResourceLocation LOGO = MyHunterXH.id("textures/gui/title/nr.png");
    private Cover() {}

    static void photo(GuiGraphics g, ResourceLocation id, int w, int h, float focus) {
        int dw = Math.max(w, (h * 16 + 8) / 9), dh = Math.max(h, (w * 9 + 15) / 16);
        NenUI.image(g, id, Math.round((w - dw) * focus), (h - dh) / 2, dw, dh, 0, 0, 3840, 2160, 3840, 2160, -1);
    }

    static void brand(GuiGraphics g, int x, int y, boolean text) {
        NenUI.screenPanel(g, x, y, 46, 46, 0xFFB8860B);
        NenUI.image(g, LOGO, x + 1, y + 1, 44, 44, 0, 0, 1, 1, 1, 1, -1);
        if (!text) return;
        var font = Minecraft.getInstance().font;
        g.drawString(font, "HUNTER x HUNTER", x + 55, y + 8, 0xFFFFF2CD);
        var title = Component.literal("NEN REBORN").withStyle(net.minecraft.ChatFormatting.BOLD);
        g.pose().pushPose();
        g.pose().translate(x + 55, y + 21, 0);
        float s = Math.min(1.8f, 109f / font.width(title));
        g.pose().scale(s, s, 1);
        g.drawString(font, title, 0, 0, NenUI.GOLD);
        g.pose().popPose();
    }

    // NeoForge y la recarga normal usan proyecciones distintas. El cargador sigue a cargo
    // de la ventana, las excepciones y el fin de la carga. Aquí solo pintamos el último plano.
    @SubscribeEvent
    public static void afterFrame(RenderFrameEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.level != null || !(mc.getOverlay() instanceof LoadingOverlay overlay)) return;
        var reload = ((LoadAccess) overlay).myhunterxh$reload();
        int progress = reload.isDone() ? 100 : Math.clamp((int)(reload.getActualProgress() * 100), 0, 99);
        var window = mc.getWindow();
        int w = window.getGuiScaledWidth(), h = window.getGuiScaledHeight();
        if (w < 1 || h < 1) return;
        var model = RenderSystem.getModelViewStack();
        RenderSystem.backupProjectionMatrix();
        model.pushMatrix();
        try {
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, w, h, 0, 1000, 21000), VertexSorting.ORTHOGRAPHIC_Z);
            model.translation(0, 0, -11000);
            RenderSystem.applyModelViewMatrix();
            var g = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
            loading(g, w, h, progress);
            g.flush();
        } finally {
            model.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
        }
    }

    private static void loading(GuiGraphics g, int w, int h, int progress) {
        photo(g, GATES, w, h, .5f);
        g.fillGradient(0, h * 174 / 270, w, h, 0x00080611, 0xF0080611);
        var font = Minecraft.getInstance().font;
        // Hasta que se cargan las fuentes, todos los glifos son el mismo rectángulo.
        boolean ready = font.width("iii") != font.width("WWW");
        float scale = Math.min(w / 480f, h / 270f);
        int width = Math.round(w / scale);
        g.pose().pushPose();
        g.pose().translate(0, h, 0);
        g.pose().scale(scale, scale, 1);
        brand(g, 28, -61, ready);
        int x = ready ? 210 : 90, end = width - 28;
        if (ready) {
            g.drawString(font, Component.translatable("title.myhunterxh.loading"), x, -40, 0xFFFFF2CD);
            String percentage = progress + " %";
            g.drawString(font, percentage, end - font.width(percentage), -40, 0xFFFFD23C);
        }
        g.fill(x, -28, end, -21, 0xFF0C0A12);
        g.fill(x + 1, -27, end - 1, -22, 0xFF2C2838);
        g.fill(x + 1, -27, x + 1 + (end - x - 2) * progress / 100, -22, NenUI.GOLD);
        g.pose().popPose();
    }
}
