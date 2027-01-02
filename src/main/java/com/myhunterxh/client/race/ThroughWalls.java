package com.myhunterxh.client.race;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.myhunterxh.client.render.NenRenderTypes;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** El mismo dibujo en varios sitios, siempre de frente y también al otro lado de una pared. Lleva su propio búfer: el compartido lo pintan otros más tarde. */
final class ThroughWalls {

    private final RenderLevelStageEvent event;
    private final RenderType type;
    private final BufferBuilder buf;

    ThroughWalls(RenderLevelStageEvent event, ResourceLocation image) {
        this.event = event;
        this.type = NenRenderTypes.through(image);
        this.buf = Tesselator.getInstance().begin(type.mode(), type.format());
    }

    /** Uno en {@code at}, de {@code size} bloques. */
    void add(Vec3 at, float size, int argb) {
        Vec3 from = at.subtract(event.getCamera().getPosition());
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(from.x, from.y, from.z);
        pose.mulPose(event.getCamera().rotation());
        pose.scale(size, -size, size);
        Matrix4f mat = pose.last().pose();
        point(mat, -0.5F, -0.5F, argb, 0, 0);
        point(mat, -0.5F, 0.5F, argb, 0, 1);
        point(mat, 0.5F, 0.5F, argb, 1, 1);
        point(mat, 0.5F, -0.5F, argb, 1, 0);
        pose.popPose();
    }

    private void point(Matrix4f mat, float x, float y, int argb, float u, float v) { buf.addVertex(mat, x, y, 0).setColor(argb).setUv(u, v).setLight(LightTexture.FULL_BRIGHT); }

    void draw() {
        MeshData mesh = buf.build();
        if (mesh != null) type.draw(mesh);
    }
}
