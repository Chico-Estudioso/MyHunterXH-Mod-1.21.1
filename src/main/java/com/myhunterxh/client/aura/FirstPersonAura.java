package com.myhunterxh.client.aura;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.aura.AuraPainter.Focus;
import com.myhunterxh.client.aura.AuraPainter.Shape;
import com.myhunterxh.client.pose.CastPoses;
import com.myhunterxh.client.pose.EnergyRenderer;
import com.myhunterxh.client.render.NenRenderTypes;
import com.myhunterxh.client.render.hatsu.HatsuRenderer;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** La propia aura desde los ojos: llamas por los bordes de la pantalla y alrededor de las manos. El centro, para apuntar, se queda libre. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class FirstPersonAura {

    private static final float EDGE = 0.62F, CALM_EDGE = 0.5F;
    /** Lo que se hincha en la mano, en bloques, y lo pequeña que se ve desde tan cerca. */
    private static final float SCALE = 0.75F;

    private static AuraSheet edges, hand;
    /** Mientras se vuelve a pedir el brazo a quien lo dibuja. */
    private static boolean again;

    private FirstPersonAura() {}

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Post event) {
        if (Minecraft.getInstance().level != null) return;
        if (edges != null) edges.free();
        if (hand != null) hand.free();
        edges = hand = null;
    }

    /** La propia, si se está mirando desde los ojos. */
    private static AuraBody own(Minecraft mc, float partial) {
        if (!AuraRenderer.isOn() || mc.player == null || mc.getCameraEntity() != mc.player || !mc.options.getCameraType().isFirstPerson() || mc.player.isSpectator()) return null;
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null || !cap.isNenUnlocked() ? null : AuraRenderer.follow(mc, mc.player, cap, partial, 0);
    }

    // ── Los bordes ────────────────────────────────────────────────────────────

    public static void edges(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        AuraBody a = own(mc, delta.getGameTimeDeltaPartialTick(false));
        if (a == null) return;
        if (a.isGone()) {
            if (edges != null) edges.free();
            edges = null;
            return;
        }
        if (edges == null) edges = AuraSheet.take();
        AuraSheet.Drawn now = edges.now();
        if ((now == null || now.beat() != a.beat) && edges.isFree()) edges.edges(a.shape, ClientNenData.localPlayer().auraColor() & 0xFFFFFF, a.seed + 211, a.beat);
        if (now == null || now.w() == 0) return;
        // El alto de la pantalla es siempre el mismo número de píxeles del dibujo, así que se ve igual con cualquier escala de la interfaz.
        float px = g.guiHeight() / (float) (AuraPainter.HEIGHT - AuraPainter.RIM);
        int x = Math.round((now.x() - AuraPainter.RIM) * px), w = Math.round(now.w() * px), h = Math.round(now.h() * px), y = g.guiHeight() - Math.round((now.y() - AuraPainter.RIM) * px) - h;
        RenderSystem.enableBlend();
        g.setColor(1, 1, 1, (a.shape.spikes() == 0 ? CALM_EDGE : EDGE) * a.alpha);
        g.blit(edges.id, x, y, w, h, 0, now.h(), now.w(), -now.h(), AuraSheet.WIDE, AuraSheet.HIGH);
        g.blit(edges.id, g.guiWidth() - x - w, y, w, h, 2 * now.w(), now.h(), -now.w(), -now.h(), AuraSheet.WIDE, AuraSheet.HIGH);
        g.setColor(1, 1, 1, 1);
    }

    // ── Las manos ─────────────────────────────────────────────────────────────

    /** Lo que se hincha en esa mano, o 0 si ahí no hay nada que ver. */
    private static float size(Minecraft mc, AuraBody a, INenCapability cap, boolean main, float partial) {
        AbstractClientPlayer p = mc.player;
        if (CastPoses.isArmed(p)) return main ? 0.27F : 0;
        if (!cap.isNenActivated() || cap.getActiveTechnique() == NenTechnique.ZETSU) return 0;
        CastPoses.Frame f = CastPoses.frame(p, partial);
        if (f != null && f.energy() > 0) {
            boolean both = switch (f.focus()) { case PALMS, CLASP, BODY, LEAP, STRINGS, RAISE, GUARD, HOWL, WHIRL, FLURRY, REVIVE -> true; default -> false; };
            if (main || both) return 0.15F + 0.14F * f.energy();
        }
        return switch (cap.getActiveTechnique()) {
            case REN -> 0.18F;
            case KEN -> 0.17F;
            case RYU -> main && p.getAttackAnim(partial) > 0 ? 0.26F : 0.15F;
            default -> 0;
        };
    }

    /**
     * El brazo desnudo: la lámina de detrás, el brazo y la de delante. Va el primero y vuelve a pedir el brazo él mismo, para que la túnica y las razas pongan
     * lo suyo en medio.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderArm(final RenderArmEvent event) {
        if (again) return;
        Minecraft mc = Minecraft.getInstance();
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        AuraBody a = own(mc, partial);
        INenCapability cap = ClientNenData.localPlayer();
        if (a == null || event.getPlayer() != mc.player || HatsuRenderer.hidesHands(mc.player)) return;
        boolean right = event.getArm() == HumanoidArm.RIGHT;
        float size = size(mc, a, cap, event.getArm() == mc.player.getMainArm(), partial);
        if (size <= 0) return;
        Vector3f fist = EnergyRenderer.point(event.getPoseStack(), right ? -6.0F : 6.0F, 11.0F, 0.0F);
        event.setCanceled(true);
        again = true;
        try {
            hold(mc, event.getMultiBufferSource(), a, cap, size, fist, 0.16F, false);
            PlayerRenderer renderer = (PlayerRenderer) mc.getEntityRenderDispatcher().<AbstractClientPlayer>getRenderer(mc.player);
            if (right) renderer.renderRightHand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), mc.player);
            else renderer.renderLeftHand(event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), mc.player);
            hold(mc, event.getMultiBufferSource(), a, cap, size, fist, -0.2F, true);
        } finally {
            again = false;
        }
    }

    /** Con algo en la mano: en el puño que lo sujeta, por detrás de lo que lleva. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderHand(final RenderHandEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getHand() != InteractionHand.MAIN_HAND || event.getItemStack().isEmpty() || mc.player == null || mc.player.isUsingItem() || mc.player.isInvisible()) return;
        AuraBody a = own(mc, event.getPartialTick());
        if (a == null) return;
        INenCapability cap = ClientNenData.localPlayer();
        float size = size(mc, a, cap, true, event.getPartialTick()), side = mc.player.getMainArm() == HumanoidArm.RIGHT ? 1 : -1, swing = event.getSwingProgress(), root = Mth.sqrt(swing);
        if (size <= 0) return;
        PoseStack pose = event.getPoseStack();
        // Donde Minecraft pone lo que se lleva, también a medio golpe.
        Vector3f fist = EnergyRenderer.point(pose, 16 * side * (0.56F - 0.4F * Mth.sin(root * Mth.PI)), 16 * (-0.62F - 0.6F * event.getEquipProgress() + 0.2F * Mth.sin(root * Mth.TWO_PI)),
                16 * (-0.72F - 0.2F * Mth.sin(swing * Mth.PI)));
        hold(mc, event.getMultiBufferSource(), a, cap, size, fist, 0.05F, false);
        hold(mc, event.getMultiBufferSource(), a, cap, size, fist, 0, true);
    }

    /** @param back lo que se aleja de los ojos, en bloques */
    private static void hold(Minecraft mc, MultiBufferSource buffers, AuraBody a, INenCapability cap, float size, Vector3f fist, float back, boolean front) {
        if (hand == null) hand = AuraSheet.take();
        AuraSheet.Drawn now = hand.now();
        if ((now == null || now.beat() != a.beat) && hand.isFree()) {
            hand.body(CastPoses.isArmed(mc.player) ? Shape.KO : Shape.HAND, cap.auraColor() & 0xFFFFFF, a.seed + 401, a.beat, 0, 0, new Focus(0, 0, 0, 0, 1.5F, 0, size));
        }
        if (now == null || now.w() == 0) return;
        float dist = Math.max(0.1F, fist.length()), near = (dist + back) / dist, px = SCALE / AuraPainter.DENSITY;
        Quaternionf camera = mc.getEntityRenderDispatcher().cameraOrientation();
        Vector3f right = new Vector3f(1, 0, 0).rotate(camera), up = new Vector3f(0, 1, 0).rotate(camera);
        float x0 = (now.x() - now.hotX()) * px, x1 = x0 + now.w() * px, y0 = (now.y() - now.hotY()) * px, y1 = y0 + now.h() * px;
        float u0 = (front ? 0 : now.w()) / (float) AuraSheet.WIDE, u1 = u0 + now.w() / (float) AuraSheet.WIDE, v1 = now.h() / (float) AuraSheet.HIGH;
        VertexConsumer vc = buffers.getBuffer(NenRenderTypes.auraHand(hand.id));
        corner(vc, fist, right, up, x0, y0, near, u0, 0, a.alpha);
        corner(vc, fist, right, up, x1, y0, near, u1, 0, a.alpha);
        corner(vc, fist, right, up, x1, y1, near, u1, v1, a.alpha);
        corner(vc, fist, right, up, x0, y1, near, u0, v1, a.alpha);
    }

    private static void corner(VertexConsumer vc, Vector3f at, Vector3f right, Vector3f up, float x, float y, float near, float u, float v, float alpha) {
        AuraRenderer.vertex(vc, (at.x + right.x * x + up.x * y) * near, (at.y + right.y * x + up.y * y) * near, (at.z + right.z * x + up.z * y) * near, u, v, alpha);
    }
}
