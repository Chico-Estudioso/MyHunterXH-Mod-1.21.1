package com.myhunterxh.client.race.form;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.form.kit.Armazon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** El cuerpo de quien lleva otra forma, igual para todos los que lo miran: esconde el suyo y pone en su sitio el de Blockbench ({@link FormBody}). */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class FormBodies {

    private static final Map<Player, FormBody> BODIES = new WeakHashMap<>();
    /** A cuánto se va la cámara de las grandes, en tercera persona. */
    private static final float BACK = 1.7F;
    /** Hasta dónde se lee el nombre de alguien, y agachado. */
    private static final double NAME = 64, NAME_LOW = 32;

    private FormBodies() {}

    /** Antes que nadie: si se dibuja otro cuerpo, al suyo no hay nada que esconderle ni que ponerle. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onDraw(final RenderPlayerEvent.Pre event) {
        if (!(event.getEntity() instanceof AbstractClientPlayer p) || !(Forms.worn(p) instanceof Form form)) return;
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        if (!p.isInvisibleTo(Minecraft.getInstance().player)) {
            FormBody body = BODIES.get(p);
            if (body == null || body.form != form) BODIES.put(p, body = new FormBody(form, p, FormLooks.now(event.getPartialTick())));
            body.draw(p, event.getPartialTick(), pose, event.getMultiBufferSource(), event.getPackedLight());
        }
        name(p, pose, event.getMultiBufferSource(), event.getPackedLight());
    }

    /** Su nombre encima, con las reglas de siempre: el propio no, y de lejos tampoco. */
    public static void name(Player p, PoseStack pose, MultiBufferSource buffer, int light) {
        Minecraft mc = Minecraft.getInstance();
        double far = mc.getEntityRenderDispatcher().distanceToSqr(p), most = p.isDiscrete() ? NAME_LOW : NAME;
        if (!Minecraft.renderNames() || p == mc.getCameraEntity() || mc.player == null || p.isInvisibleTo(mc.player) || far > most * most) return;
        Component text = p.getDisplayName();
        float x = -mc.font.width(text) / 2.0F;
        int back = (int) (mc.options.getBackgroundOpacity(0.25F) * 255) << 24;
        pose.pushPose();
        pose.translate(0, p.getBbHeight() + 0.5, 0);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(0.025F, -0.025F, 0.025F);
        boolean through = !p.isDiscrete();
        mc.font.drawInBatch(text, x, 0, 0x20FFFFFF, false, pose.last().pose(), buffer, through ? Font.DisplayMode.SEE_THROUGH : Font.DisplayMode.NORMAL, back, light);
        if (through) mc.font.drawInBatch(text, x, 0, 0xFFFFFFFF, false, pose.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, light);
        pose.popPose();
    }

    /** En primera persona no hay manos. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHand(final RenderHandEvent event) { if (ClientForm.isWorn()) event.setCanceled(true); }

    @SubscribeEvent
    public static void onCamera(final CalculateDetachedCameraDistanceEvent event) {
        Form form = Forms.worn(event.getCamera().getEntity());
        if (form != null && !form.flies()) event.setDistance(event.getDistance() * BACK);
    }

    /** Encerrado en el Armazón no se anda, y Minecraft acercaría la vista como si llevara una lentitud encima. */
    @SubscribeEvent
    public static void onFov(final ComputeFovModifierEvent event) { if (ClientForm.worn() == Form.ARMAZON && ClientForm.held(Armazon.SHUT) > 0) event.setNewFovModifier(1.0F); }
}
