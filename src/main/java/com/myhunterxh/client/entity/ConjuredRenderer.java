package com.myhunterxh.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.entity.NenBeastEntity;
import com.myhunterxh.hatsu.trick.Sketch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Lo que sale de un dibujo, de un papel o de una flauta, cada cosa con su modelo ({@link ConjuredBody}). Con los modelos apagados son animales de Minecraft
 * teñidos de tinta, hojas de papel y los cuerpos de las bestias de Nen. El dibujo de cada cual no tiene modelo: es el suyo, punto por punto y con grosor.
 */
public class ConjuredRenderer extends EntityRenderer<ConjuredEntity> {

    private static final ResourceLocation WHITE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    private static final int INK = 0x45414F, PAPER = 0xFFFDF4;
    /** Lo que mide de alto el dibujo de cada cual, y su grosor. */
    private static final float TALL = 1.3F, THICK = 0.12F;

    private static final ItemStack SHEET = new ItemStack(Items.PAPER);

    private final ConjuredBody own;

    public ConjuredRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.3F;
        this.own = new ConjuredBody(context);
    }

    /** Lo que aún no ha salido no tiene sombra. */
    @Override
    protected float getShadowRadius(ConjuredEntity body) { return body.isOut(0) ? Math.max(0.15F, body.getBbWidth() * 0.45F) : 0; }

    @Override
    public ResourceLocation getTextureLocation(ConjuredEntity body) { return WHITE; }

    @Override
    public void render(ConjuredEntity body, float yaw, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        if (!body.isOut(partial)) return;
        if (ConjuredBody.has(body)) {
            own.render(body, yaw, partial, pose, buffer, light);
            return;
        }
        pose.pushPose();
        switch (body.kind()) {
            case TIGER -> animal(body, EntityType.OCELOT, 1.6F, INK, partial, pose, buffer, light);
            case BIRD -> animal(body, EntityType.PARROT, 1.8F, INK, partial, pose, buffer, light);
            case MOUSE -> animal(body, EntityType.RABBIT, 0.6F, INK, partial, pose, buffer, light);
            case CRANE -> animal(body, EntityType.PARROT, 0.6F, PAPER, partial, pose, buffer, light);
            case FROG -> animal(body, EntityType.FROG, 0.8F, PAPER, partial, pose, buffer, light);
            case PLANE -> sheet(body, 0.9F, 90, partial, pose, buffer, light);
            case DOLL -> sheet(body, 1.0F, 0, partial, pose, buffer, light);
            case SKETCH -> sketch(body, partial, pose, buffer, light);
            case CERBERUS, HYDRA, GRIFFIN -> beast(body, partial, pose, buffer, light);
        }
        pose.popPose();
        super.render(body, yaw, partial, pose, buffer, light);
    }

    private static void animal(ConjuredEntity body, EntityType<?> type, float scale, int tint, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        if (body.puppet == null) {
            CompoundTag look = new CompoundTag();
            if (type == EntityType.PARROT) look.putInt("Variant", 4); // el gris, que es el que mejor se tiñe
            if (type == EntityType.RABBIT) look.putInt("RabbitType", 1); // blanco
            if (type == EntityType.FROG) look.putString("variant", "minecraft:warm");
            body.puppet = Puppets.create(type, look);
            if (body.puppet == null) return;
        }
        Puppets.mimic(body, body.puppet, scale / 1.6F, partial);
        body.puppet.setOnGround(!body.kind().flies);
        if (body.puppet instanceof Parrot bird) {
            bird.flapSpeed = bird.oFlapSpeed = 1;
            bird.flap = bird.oFlap = (body.tickCount + partial) * 1.1F;
        }
        // Los conejos y las ranas van a saltitos.
        if (type == EntityType.RABBIT || type == EntityType.FROG) pose.translate(0, Math.abs(Mth.sin((body.tickCount + partial) * 0.5F)) * 0.25F * Math.min(1, body.walkAnimation.speed(partial)), 0);
        pose.scale(scale, scale, scale);
        Puppets.draw(body.puppet, partial, pose, Puppets.tinted(buffer, tint), light);
    }

    /** Una hoja, de pie o tumbada en la dirección en la que vuela. */
    private static void sheet(ConjuredEntity body, float scale, float lying, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        pose.translate(0, body.getBbHeight() / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, body.yBodyRotO, body.yBodyRot)));
        pose.mulPose(Axis.XP.rotationDegrees(lying));
        if (lying == 0) pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin((body.tickCount + partial) * 0.12F) * 5));
        pose.scale(scale, scale, scale);
        Minecraft.getInstance().getItemRenderer().renderStatic(SHEET, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffer, body.level(), body.getId());
    }

    private static void beast(ConjuredEntity body, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        if (body.puppet == null) {
            body.puppet = Puppets.create(ModEntities.NEN_BEAST.get(), new CompoundTag());
            if (!(body.puppet instanceof NenBeastEntity beast)) return;
            beast.setForm(body.kind().pair);
            beast.setAuraColor(body.color());
        }
        Puppets.mimic(body, body.puppet, 1, partial);
        Puppets.draw(body.puppet, partial, pose, buffer, light);
    }

    // ── El dibujo ─────────────────────────────────────────────────────────────

    /** Cada punto pintado es un cubito. Anda a saltitos y se inclina hacia donde va. */
    private static void sketch(ConjuredEntity body, float partial, PoseStack pose, MultiBufferSource buffer, int light) {
        byte[] dots = body.sketch();
        float stride = body.walkAnimation.position(partial), speed = Math.min(1, body.walkAnimation.speed(partial)), dot = TALL / Sketch.SIDE;
        pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, body.yBodyRotO, body.yBodyRot)));
        pose.translate(0, Math.abs(Mth.sin(stride * 0.8F)) * 0.18F * speed, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(stride * 0.8F) * 9 * speed));
        pose.mulPose(Axis.XP.rotationDegrees(-14 * speed));
        pose.translate(-TALL / 2, 0, -THICK / 2);
        VertexConsumer out = buffer.getBuffer(RenderType.entityCutoutNoCull(WHITE));
        int overlay = OverlayTexture.pack(0, OverlayTexture.v(body.hurtTime > 0 || body.deathTime > 0));
        for (int i = 0; i < Sketch.SIZE; i++) {
            if (dots[i] == 0) continue;
            int cx = i % Sketch.SIDE, cy = i / Sketch.SIDE, rgb = 0xFF000000 | Sketch.rgb(dots[i]);
            float x0 = cx * dot, x1 = x0 + dot, y1 = TALL - cy * dot, y0 = y1 - dot;
            quad(out, pose, rgb, light, overlay, 0, 0, 1, x0, y0, THICK, x1, y0, THICK, x1, y1, THICK, x0, y1, THICK);
            quad(out, pose, rgb, light, overlay, 0, 0, -1, x1, y0, 0, x0, y0, 0, x0, y1, 0, x1, y1, 0);
            if (isBare(dots, cx - 1, cy)) quad(out, pose, rgb, light, overlay, -1, 0, 0, x0, y0, 0, x0, y0, THICK, x0, y1, THICK, x0, y1, 0);
            if (isBare(dots, cx + 1, cy)) quad(out, pose, rgb, light, overlay, 1, 0, 0, x1, y0, THICK, x1, y0, 0, x1, y1, 0, x1, y1, THICK);
            if (isBare(dots, cx, cy - 1)) quad(out, pose, rgb, light, overlay, 0, 1, 0, x0, y1, THICK, x1, y1, THICK, x1, y1, 0, x0, y1, 0);
            if (isBare(dots, cx, cy + 1)) quad(out, pose, rgb, light, overlay, 0, -1, 0, x0, y0, 0, x1, y0, 0, x1, y0, THICK, x0, y0, THICK);
        }
    }

    private static boolean isBare(byte[] dots, int x, int y) { return x < 0 || y < 0 || x >= Sketch.SIDE || y >= Sketch.SIDE || dots[y * Sketch.SIDE + x] == 0; }

    private static void quad(VertexConsumer out, PoseStack pose, int rgb, int light, int overlay, float nx, float ny, float nz, float... at) {
        for (int k = 0; k < 4; k++) {
            out.addVertex(pose.last(), at[k * 3], at[k * 3 + 1], at[k * 3 + 2]).setColor(rgb).setUv(k == 1 || k == 2 ? 1 : 0, k > 1 ? 1 : 0).setOverlay(overlay).setLight(light).setNormal(pose.last(), nx, ny, nz);
        }
    }
}
