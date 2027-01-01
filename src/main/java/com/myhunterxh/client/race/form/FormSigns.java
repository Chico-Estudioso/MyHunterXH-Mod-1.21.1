package com.myhunterxh.client.race.form;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.render.NenRenderTypes;
import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.network.FormSignPacket;
import com.myhunterxh.race.form.Form;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/** Lo que enseñan las dos que vuelan, también a través de la roca: el sitio que ha señalado un cuervo y a quién le ha llegado el eco de un murciélago. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class FormSigns {

    private static final ResourceLocation SIGN = FormBar.icon("sign"), ECHO = FormBar.icon("echo");
    /** Lo que mide una señal por cada bloque de distancia, para que se vea igual de lejos que de cerca. */
    private static final float SIZE = 0.045F;
    private static final double FARTHEST = 120;

    private record Sign(FormSignPacket what, int from) {}

    private static final List<Sign> SIGNS = new ArrayList<>();
    private static int ticks;

    private FormSigns() {}

    public static void receive(FormSignPacket p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        SIGNS.removeIf(s -> s.what.who().equals(p.who())); // uno por persona: el último
        SIGNS.add(new Sign(p, ticks));
        if (!p.who().equals(mc.player.getGameProfile().getName())) {
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(), SoundEvents.PARROT_HURT, SoundSource.PLAYERS, 0.5F, 0.62F, false);
            mc.player.displayClientMessage(Component.translatable("form.myhunterxh.sign", p.who(), far(mc, p.at())), true);
        }
    }

    private static int far(Minecraft mc, Vec3 at) { return (int) Math.round(mc.player.position().distanceTo(at)); }

    /** Cuántas señales se ven ahora. */
    public static int shown() { return SIGNS.size(); }

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.isPaused()) return;
        ticks++;
        SIGNS.removeIf(s -> mc.level == null || ticks - s.from >= s.what.ticks());
    }

    /** Lo señalado en un mundo no vale en otro. */
    @SubscribeEvent
    public static void onClone(final ClientPlayerNetworkEvent.Clone event) { SIGNS.clear(); }

    @SubscribeEvent
    public static void onRenderLevelStage(final RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        if (ClientForm.worn() == Form.MURCIELAGO) echo(mc, event, partial);
        if (!SIGNS.isEmpty()) signs(mc, event, partial);
    }

    // ── El eco ────────────────────────────────────────────────────────────────

    /** Un cuerpo claro donde está cada uno, que se apaga hasta el siguiente eco. El más lejano aparece un poco después: es lo que tarda en volver. */
    private static void echo(Minecraft mc, RenderLevelStageEvent event, float partial) {
        int[] heard = ClientForm.list("echo");
        float age = ClientForm.extra("echo_age") + ClientForm.since() + partial, whole = NenConfig.COMMON.formEchoEvery.get();
        if (heard.length == 0) return;
        Vec3 cam = event.getCamera().getPosition();
        RenderType type = NenRenderTypes.through(ECHO);
        BufferBuilder buf = Tesselator.getInstance().begin(type.mode(), type.format()); // búfer propio: el compartido lo pintan otros más tarde
        for (int id : heard) {
            Entity e = mc.level.getEntity(id);
            if (e == null || !e.isAlive()) continue;
            float late = (float) e.position().distanceTo(mc.player.position()) * 0.35F, t = (age - late) / Math.max(1, whole);
            if (t < 0 || t >= 1) continue;
            float fade = (1 - t) * (1 - t), grow = 1.15F + 0.25F * t;
            card(buf, event, e.getPosition(partial).add(0, e.getBbHeight() / 2, 0).subtract(cam), Math.max(0.5F, e.getBbWidth() * 1.5F) * grow, Math.max(0.5F, e.getBbHeight() * 1.1F) * grow,
                    NenUI.withAlpha(0xFFB4BE, Math.round(215 * fade)));
        }
        MeshData mesh = buf.build();
        if (mesh != null) type.draw(mesh);
    }

    // ── Lo que señala el cuervo ───────────────────────────────────────────────

    private static void signs(Minecraft mc, RenderLevelStageEvent event, float partial) {
        Camera camera = event.getCamera();
        RenderType type = NenRenderTypes.through(SIGN);
        BufferBuilder buf = Tesselator.getInstance().begin(type.mode(), type.format());
        for (Sign s : SIGNS) {
            float age = ticks - s.from + partial, left = s.what.ticks() - age, hit = Math.max(0, 1 - age / 8);
            float size = size(s, camera) * (1 + 0.8F * hit + 0.06F * Mth.sin(age * 0.2F));
            card(buf, event, at(s, camera, size), size, size, NenUI.withAlpha(NenUI.lerp(0xFF000000 | s.what.color(), 0xFFFFFFFF, 0.35F), Math.round(255 * Mth.clamp(left / 20, 0, 1))));
        }
        MeshData mesh = buf.build();
        if (mesh != null) type.draw(mesh);
        try (ByteBufferBuilder bytes = new ByteBufferBuilder(1536)) {
            MultiBufferSource.BufferSource text = MultiBufferSource.immediate(bytes);
            for (Sign s : SIGNS) label(mc, text, event.getPoseStack(), camera, s);
            text.endBatch();
        }
    }

    private static float size(Sign s, Camera camera) { return SIZE * (float) Mth.clamp(camera.getPosition().distanceTo(s.what.at()), 12, FARTHEST); }

    /** Clavada en el sitio por la punta. Muy lejos se acerca, para que no se la coma el horizonte. */
    private static Vec3 at(Sign s, Camera camera, float size) {
        Vec3 to = s.what.at().subtract(camera.getPosition());
        double far = to.length();
        return (far > FARTHEST ? to.scale(FARTHEST / far) : to).add(0, size / 2, 0);
    }

    private static void label(Minecraft mc, MultiBufferSource buffers, PoseStack pose, Camera camera, Sign s) {
        Component text = Component.translatable("form.myhunterxh.sign.label", s.what.who(), far(mc, s.what.at()));
        float size = size(s, camera), scale = size / 26;
        Vec3 at = at(s, camera, size).add(0, size * 0.85, 0);
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(camera.rotation());
        pose.scale(scale, -scale, scale);
        mc.font.drawInBatch(text, -mc.font.width(text) / 2.0F, 0, 0xFFFFFFFF, false, pose.last().pose(), buffers, Font.DisplayMode.SEE_THROUGH, 0x80000000, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    /** El dibujo, de cara a quien mira. */
    private static void card(BufferBuilder buf, RenderLevelStageEvent event, Vec3 at, float w, float h, int argb) {
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        pose.mulPose(event.getCamera().rotation());
        pose.scale(w, -h, w);
        Matrix4f mat = pose.last().pose();
        point(buf, mat, -0.5F, -0.5F, argb, 0, 0);
        point(buf, mat, -0.5F, 0.5F, argb, 0, 1);
        point(buf, mat, 0.5F, 0.5F, argb, 1, 1);
        point(buf, mat, 0.5F, -0.5F, argb, 1, 0);
        pose.popPose();
    }

    private static void point(BufferBuilder buf, Matrix4f mat, float x, float y, int argb, float u, float v) {
        buf.addVertex(mat, x, y, 0).setColor(argb).setUv(u, v).setLight(LightTexture.FULL_BRIGHT);
    }
}
