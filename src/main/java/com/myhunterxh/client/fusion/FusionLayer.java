package com.myhunterxh.client.fusion;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.myhunterxh.MyHunterXH;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** Las piezas de la bestia sobre quien se ha fundido: en tercera persona, por encima de la túnica y la armadura, y en sus propios brazos. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class FusionLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public FusionLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float walk, float walkSpeed, float partial, float age,
                       float headYaw, float headPitch) {
        if (p.isInvisible() || p.isSpectator()) return;
        Puppet pieces = FusedLooks.pieces(p, partial);
        if (pieces != null) PuppetRenderer.IT.worn(pieces, getParentModel(), null, LivingEntityRenderer.getOverlayCoords(p, 0), pose, buffers, light, partial);
    }

    // ── En primera persona ────────────────────────────────────────────────────

    /** Cada vez que se dibuja un brazo tuyo, sea quien sea quien lo pida, lleva su pieza. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderArm(final RenderArmEvent event) {
        AbstractClientPlayer p = event.getPlayer();
        float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        Puppet pieces = FusedLooks.pieces(p, partial);
        if (pieces == null) return;
        PlayerModel<AbstractClientPlayer> model = renderer(p).getModel();
        boolean right = event.getArm() == HumanoidArm.RIGHT;
        ModelPart arm = right ? model.rightArm : model.leftArm;
        arm.resetPose(); // como lo va a dibujar el juego justo después
        arm.visible = true;
        arm.zRot = right ? 0.1F : -0.1F;
        PuppetRenderer.IT.worn(pieces, model, event.getArm(), OverlayTexture.NO_OVERLAY, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), partial);
    }

    /** Fundido se pelea con las dos manos: se ven las dos, y no lo que llevaras en ellas. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRenderHand(final RenderHandEvent event) {
        AbstractClientPlayer p = Minecraft.getInstance().player;
        if (p == null || p.isInvisible() || p.isScoping() || !FusedLooks.usesFists(p)) return;
        event.setCanceled(true);
        boolean main = event.getHand() == InteractionHand.MAIN_HAND;
        fist(p, main == (p.getMainArm() == HumanoidArm.RIGHT) ? HumanoidArm.RIGHT : HumanoidArm.LEFT, event.getSwingProgress(), event.getEquipProgress(),
                event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight());
    }

    /** Donde pone el juego la mano vacía, para los dos lados: él solo lo hace con la principal. */
    private static void fist(AbstractClientPlayer p, HumanoidArm side, float swing, float equip, PoseStack pose, MultiBufferSource buffers, int light) {
        boolean right = side == HumanoidArm.RIGHT;
        float s = right ? 1 : -1, root = Mth.sqrt(swing);
        pose.pushPose();
        pose.translate(s * (-0.3F * Mth.sin(root * Mth.PI) + 0.64F), 0.4F * Mth.sin(root * Mth.TWO_PI) - 0.6F - equip * 0.6F, -0.4F * Mth.sin(swing * Mth.PI) - 0.72F);
        pose.mulPose(Axis.YP.rotationDegrees(s * 45));
        pose.mulPose(Axis.YP.rotationDegrees(s * Mth.sin(root * Mth.PI) * 70));
        pose.mulPose(Axis.ZP.rotationDegrees(s * Mth.sin(swing * swing * Mth.PI) * -20));
        pose.translate(-s, 3.6F, 3.5F);
        pose.mulPose(Axis.ZP.rotationDegrees(s * 120));
        pose.mulPose(Axis.XP.rotationDegrees(200));
        pose.mulPose(Axis.YP.rotationDegrees(s * -135));
        pose.translate(s * 5.6F, 0, 0);
        if (right) renderer(p).renderRightHand(pose, buffers, light, p);
        else renderer(p).renderLeftHand(pose, buffers, light, p);
        pose.popPose();
    }

    private static PlayerRenderer renderer(AbstractClientPlayer p) {
        return (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().<AbstractClientPlayer>getRenderer(p);
    }
}
