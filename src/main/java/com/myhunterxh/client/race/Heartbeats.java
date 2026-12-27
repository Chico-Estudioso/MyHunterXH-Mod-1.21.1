package com.myhunterxh.client.race;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.render.NenRenderTypes;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.piece.Change;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.List;

/** Un corazón que late sobre cada herido de alrededor, también al otro lado de una pared. Solo lo ve quien lleva una pieza para notarlos. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class Heartbeats {

    private static final ResourceLocation HEART = MyHunterXH.id("textures/gui/nen/heartbeat.png");
    private static final float SIZE = 0.5F;
    /** Lo que tarda en latir quien está a medias, y quien está en las últimas. */
    private static final float SLOW = 24, FAST = 8;

    private Heartbeats() {}

    @SubscribeEvent
    public static void onRenderLevelStage(final RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        INenCapability cap = ClientNenData.localPlayer();
        double reach = cap == null || mc.player == null ? 0 : cap.race().worth(Change.LATIDO);
        if (reach <= 0 || mc.level == null) return;
        double low = NenConfig.COMMON.racePieceHurt.get();
        List<LivingEntity> hurt = mc.level.getEntitiesOfClass(LivingEntity.class, mc.player.getBoundingBox().inflate(reach),
                e -> e != mc.player && e.isAlive() && !e.isInvisible() && e.getHealth() < e.getMaxHealth() * low && e.distanceToSqr(mc.player) < reach * reach);
        if (hurt.isEmpty()) return;
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false), now = mc.level.getGameTime() + partial;
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        RenderType type = NenRenderTypes.through(HEART);
        BufferBuilder buf = Tesselator.getInstance().begin(type.mode(), type.format()); // búfer propio: el compartido lo pintan otros más tarde
        for (LivingEntity e : hurt) {
            float left = (float) (e.getHealth() / (e.getMaxHealth() * low));
            float beat = 1 - (now + e.getId() * 7) % Mth.lerp(left, FAST, SLOW) / Mth.lerp(left, FAST, SLOW);
            float size = SIZE * (1 + 0.35F * beat * beat);
            Vec3 at = e.getPosition(partial).add(0, e.getBbHeight() * 0.65, 0).subtract(cam);
            pose.pushPose();
            pose.translate(at.x, at.y, at.z);
            pose.mulPose(event.getCamera().rotation());
            pose.scale(size, -size, size);
            Matrix4f mat = pose.last().pose();
            int argb = NenUI.withAlpha(0xFFFFFF, 120 + Math.round(135 * beat));
            point(buf, mat, -0.5F, -0.5F, argb, 0, 0);
            point(buf, mat, -0.5F, 0.5F, argb, 0, 1);
            point(buf, mat, 0.5F, 0.5F, argb, 1, 1);
            point(buf, mat, 0.5F, -0.5F, argb, 1, 0);
            pose.popPose();
        }
        MeshData mesh = buf.build();
        if (mesh != null) type.draw(mesh);
    }

    private static void point(VertexConsumer buf, Matrix4f mat, float x, float y, int argb, float u, float v) {
        buf.addVertex(mat, x, y, 0).setColor(argb).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
    }
}
