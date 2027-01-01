package com.myhunterxh.client.nodes;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.render.NenRenderTypes;
import com.myhunterxh.hatsu.strike.AuraNodes;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.NodesPacket.Node;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.List;

/** Los nodos que el servidor ha contado, encima de cada cuerpo. Sin el Gyo encendido no se ve ninguno, y al que se apunta se enciende. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class NodeSight {

    /** El servidor los cuenta cuatro veces por segundo: pasado esto, ya no valen. */
    private static final int STALE = 15, SIDES = 12;
    private static final int COLOR = 0x8FF7FF, AIMED = 0xFFF0A0;

    private static List<Node> nodes = List.of();
    private static long last;

    private NodeSight() {}

    public static void receive(List<Node> seen) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        nodes = seen;
        last = mc.level.getGameTime();
    }

    /** Los que se están viendo ahora. */
    public static List<Node> seen() {
        Minecraft mc = Minecraft.getInstance();
        INenCapability cap = ClientNenData.localPlayer();
        if (nodes.isEmpty() || mc.level == null || cap == null || cap.getGyoActiveTicks() <= 0) return List.of();
        long age = mc.level.getGameTime() - last;
        return age > STALE || age < 0 ? List.of() : nodes;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(final RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        List<Node> now = seen();
        if (now.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false), time = mc.level.getGameTime() % 24_000 + partial;
        Vec3 cam = event.getCamera().getPosition(), eye = mc.player.getEyePosition(partial), look = mc.player.getViewVector(partial);
        PoseStack pose = event.getPoseStack();
        BufferBuilder buf = Tesselator.getInstance().begin(NenRenderTypes.AURA_THROUGH.mode(), NenRenderTypes.AURA_THROUGH.format());
        for (Node n : now) {
            Entity e = mc.level.getEntity(n.body());
            if (e == null || !e.isAlive()) continue;
            Vec3 at = AuraNodes.at(e.getPosition(partial), e.getBbWidth(), e.getBbHeight(), eye, n.side(), n.high()), to = at.subtract(eye);
            double along = to.dot(look), size = AuraNodes.size(e.getBbWidth());
            boolean aimed = along > 0 && to.subtract(look.scale(along)).length() <= size;
            float r = (float) size * (0.55F + 0.08F * Mth.sin(time * 0.3F + n.high() * 20));
            pose.pushPose();
            pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
            pose.mulPose(event.getCamera().rotation());
            Matrix4f mat = pose.last().pose();
            int color = aimed ? AIMED : COLOR;
            disc(buf, mat, 0, r * 1.9F, color, aimed ? 120 : 70);
            disc(buf, mat, 0, r * 0.5F, 0xFFFFFF, 230);
            disc(buf, mat, r * 0.8F, r, color, 230);
            pose.popPose();
        }
        MeshData mesh = buf.build();
        if (mesh != null) NenRenderTypes.AURA_THROUGH.draw(mesh);
    }

    /** Un círculo que se apaga hacia fuera o, si {@code in} no es 0, un aro. */
    private static void disc(BufferBuilder buf, Matrix4f mat, float in, float out, int rgb, int alpha) {
        for (int i = 0; i < SIDES; i++) {
            float a = Mth.TWO_PI * i / SIDES, b = Mth.TWO_PI * (i + 1) / SIDES;
            point(buf, mat, Mth.cos(a) * in, Mth.sin(a) * in, rgb, alpha);
            point(buf, mat, Mth.cos(a) * out, Mth.sin(a) * out, rgb, in > 0 ? alpha : 0);
            point(buf, mat, Mth.cos(b) * out, Mth.sin(b) * out, rgb, in > 0 ? alpha : 0);
            point(buf, mat, Mth.cos(b) * in, Mth.sin(b) * in, rgb, alpha);
        }
    }

    private static void point(BufferBuilder buf, Matrix4f mat, float x, float y, int rgb, int alpha) {
        buf.addVertex(mat, x, y, 0).setColor(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha);
    }
}
