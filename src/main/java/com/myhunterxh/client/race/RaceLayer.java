package com.myhunterxh.client.race;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.piece.Slot;
import com.myhunterxh.race.piece.Worn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RenderArmEvent;

import java.util.Collection;

/** Dibuja la raza de un jugador sobre él, en tercera persona, en las pantallas y en sus propios brazos. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class RaceLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    public RaceLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    private static boolean isSlim(AbstractClientPlayer p) { return p.getSkin().model() == PlayerSkin.Model.SLIM; }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float walk, float walkSpeed, float partial, float age,
                       float headYaw, float headPitch) {
        if (p.isInvisible() || p.isSpectator()) return;
        Race race = RaceLooks.seen(p);
        boolean slim = isSlim(p), dressed = RaceLooks.isDressed(p);
        Collection<Worn> worn = RaceLooks.pieces(p);
        if (race == null && worn.isEmpty()) return;
        int eyes = RaceLooks.eyes(p), overlay = LivingEntityRenderer.getOverlayCoords(p, 0);
        var body = getParentModel();
        if (race != null) {
            RaceLooks.Skin skin = RaceLooks.skin(race);
            RaceModel.SKIN.render(body, eyes, slim, dressed, pose, buffers.getBuffer(RenderType.entityTranslucent(skin.body())), light, overlay);
            RaceModel.SKIN.render(body, eyes, slim, dressed, pose, buffers.getBuffer(RenderType.eyes(skin.glow())), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        for (Worn w : worn) {
            Slot slot = w.piece().slot;
            RaceModel model = slot == Slot.CORAZON ? RaceModel.HEART : RaceModel.PIECES;
            model.render(slot, body, eyes, slim, dressed, pose, buffers.getBuffer(RenderType.entityTranslucent(RaceLooks.look(w.piece()))), light, overlay);
        }
        var detail = buffers.getBuffer(RaceDetails.TYPE);
        if (race != null) RaceDetails.render(race.id, body, eyes, slim, dressed, pose, detail, light, overlay);
        for (Worn w : worn) {
            RaceDetails.render(w.piece().id, body, eyes, slim, dressed, pose, detail, light, overlay);
        }
    }

    @SubscribeEvent
    public static void onLeave(final ClientPlayerNetworkEvent.LoggingOut event) { RaceLooks.tryOn((Race) null); RaceLooks.stopFitting(); }

    /** En primera persona, sobre el brazo. Con la túnica puesta lo tapa la manga. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRenderArm(final RenderArmEvent event) {
        AbstractClientPlayer p = event.getPlayer();
        Race race = RaceLooks.seen(p);
        Worn arms = RaceLooks.pieces(p).stream().filter(w -> w.piece().slot == Slot.BRAZOS).findFirst().orElse(null);
        if (race == null && arms == null || RaceLooks.isDressed(p)) return;
        PlayerRenderer renderer = (PlayerRenderer) Minecraft.getInstance().getEntityRenderDispatcher().<AbstractClientPlayer>getRenderer(p);
        boolean right = event.getArm() == HumanoidArm.RIGHT;
        ModelPart arm = right ? renderer.getModel().rightArm : renderer.getModel().leftArm;
        arm.resetPose(); // como lo va a dibujar el juego justo después
        arm.visible = true;
        arm.zRot = right ? 0.1F : -0.1F;
        PoseStack pose = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        int light = event.getPackedLight();
        // El brazo de siempre, antes: el juego lo dibuja después, y bajo un tinte que deja ver lo de detrás se vería el mundo en vez de la piel.
        ResourceLocation own = p.getSkin().texture();
        arm.render(pose, buffers.getBuffer(RenderType.entitySolid(own)), light, OverlayTexture.NO_OVERLAY);
        if (p.isModelPartShown(right ? PlayerModelPart.RIGHT_SLEEVE : PlayerModelPart.LEFT_SLEEVE)) {
            ModelPart sleeve = right ? renderer.getModel().rightSleeve : renderer.getModel().leftSleeve;
            sleeve.copyFrom(arm);
            sleeve.visible = true;
            sleeve.render(pose, buffers.getBuffer(RenderType.entityTranslucent(own)), light, OverlayTexture.NO_OVERLAY);
        }
        boolean slim = isSlim(p);
        if (race != null) {
            RaceLooks.Skin skin = RaceLooks.skin(race);
            RaceModel.SKIN.renderArm(event.getArm(), arm, slim, pose, buffers.getBuffer(RenderType.entityTranslucent(skin.body())), light, OverlayTexture.NO_OVERLAY);
            RaceModel.SKIN.renderArm(event.getArm(), arm, slim, pose, buffers.getBuffer(RenderType.eyes(skin.glow())), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        }
        if (arms != null) {
            RaceModel.PIECES.renderArm(event.getArm(), arm, slim, pose, buffers.getBuffer(RenderType.entityTranslucent(RaceLooks.look(arms.piece()))), light, OverlayTexture.NO_OVERLAY);
            RaceDetails.arm(arms.piece().id, event.getArm(), arm, slim, pose, buffers.getBuffer(RaceDetails.TYPE), light, OverlayTexture.NO_OVERLAY);
        }
    }
}
