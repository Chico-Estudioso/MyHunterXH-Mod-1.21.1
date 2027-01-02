package com.myhunterxh.client.aura;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.render.NenRenderTypes;
import com.myhunterxh.client.render.hatsu.HatsuRenderer;
import com.myhunterxh.client.render.hatsu.Lookalikes;
import com.myhunterxh.common.config.AuraDetail;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.AuraLook;
import com.myhunterxh.network.AuraTypePacket;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * El aura de todos los que la llevan encendida y se tienen a la vista: jugadores y enemigos. Son dos láminas que miran a la cámara, una delante del cuerpo y
 * otra detrás, con lo que pinta {@link AuraPainter}. En Zetsu no hay nada que ver, y la de un enemigo solo la ve quien ya tiene el Nen despierto.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class AuraRenderer {

    /** Lo que se guarda un aura que ha dejado de verse, en ticks. */
    private static final int KEEP = 60;
    /** Más lejos que esto no se ven las piedras. */
    private static final double STONES = 24;
    private static final int STONE_COUNT = 14;
    /** Desde aquí, la ligera es más ligera todavía. */
    private static final double AWAY = 28;
    /** Lo que se acerca a la cámara la lámina de delante, y se aleja la de detrás, en bloques. */
    private static final float NEAR = 1.6F, FAR = 0.35F;

    private static final Map<Integer, AuraBody> BODIES = new HashMap<>();
    private static final Map<Integer, Limbs> LIMBS = new HashMap<>();
    /** Lo que ha contado el servidor de cada uno: lo grande que es y la que le queda. */
    private static final Map<Integer, int[]> TOLD = new HashMap<>();
    /** De quiénes se sabe ya de qué color la tienen. */
    private static final Map<Integer, AuraTypePacket> READ = new HashMap<>();
    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediate(new ByteBufferBuilder(16 * 1024));
    private static int ticks;
    /** Lo que tarda el juego en colocarlas en cada imagen, en nanosegundos: lo que de verdad puede quitar fluidez. */
    private static long placing, frames;

    private AuraRenderer() {}

    /** ¿Se dibuja? Si no, quien quiera algo tendrá que ponerlo por su cuenta. */
    public static boolean isOn() { return NenConfig.COMMON.enable3dModels.get() && NenConfig.COMMON.enable3dAura.get(); }

    static boolean isLight() { return NenConfig.COMMON.auraDetail.get() == AuraDetail.LIGERA; }

    public static void learnt(AuraTypePacket type) { READ.put(type.entityId(), type); }
    public static AuraTypePacket read(int entityId) { return READ.get(entityId); }

    public static void told(int entityId, int power, int fill) { TOLD.put(entityId, new int[] {power, fill}); }

    /** Cuántas auras se están siguiendo, y lo que han costado desde la última vez que se preguntó. Para la prueba del cliente. */
    public static int count() { return BODIES.size(); }
    public static String cost() {
        String text = String.format(java.util.Locale.ROOT, "%d auras; en cada imagen %.3f ms; cada dibujo, en otro hilo, %.2f ms (%d hechos)", BODIES.size(), placing / 1e6 / Math.max(1, frames),
                AuraSheet.SPENT.get() / 1e6 / Math.max(1, AuraSheet.PAINTED.get()), AuraSheet.PAINTED.get());
        placing = frames = 0;
        AuraSheet.SPENT.set(0);
        AuraSheet.PAINTED.set(0);
        return text;
    }

    // ── Seguirlas ─────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(final ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        ticks++;
        if (mc.level == null) {
            TOLD.clear();
            READ.clear();
            LIMBS.clear();
        } else if (ticks % 20 == 0) {
            TOLD.keySet().removeIf(id -> mc.level.getEntity(id) == null);
            READ.keySet().removeIf(id -> mc.level.getEntity(id) == null);
            LIMBS.keySet().removeIf(id -> mc.level.getEntity(id) == null);
        }
        BODIES.values().removeIf(b -> {
            if (mc.level != null && ticks - b.seen < KEEP) return false;
            b.free();
            return true;
        });
    }

    /** Después de dibujar a un jugador, su modelo se queda en la postura en la que se le ha visto. */
    @SubscribeEvent
    public static void onDrawn(final RenderPlayerEvent.Post event) {
        if (isOn()) LIMBS.put(Lookalikes.drawn(event.getEntity()), Limbs.of(event.getRenderer().getModel(), event.getEntity().isCrouching()));
    }

    /** El salto que toca. La ligera se salta la mitad, y de lejos, tres de cada cuatro. */
    private static int beat(Minecraft mc, float partial, double far) {
        int beat = (int) Math.floor((mc.level.getGameTime() % 1_000_000_000L + (double) partial) * AuraPainter.BEATS / 20.0);
        return !isLight() ? beat : far > AWAY * AWAY ? beat & ~3 : beat & ~1;
    }

    /** El aura de {@code e}, puesta al día. */
    static AuraBody follow(Minecraft mc, LivingEntity e, INenCapability cap, float partial, double far) { return follow(mc, e, e, cap, partial, far); }

    /** @param body dónde se ve: en él, o en uno de sus clones */
    private static AuraBody follow(Minecraft mc, LivingEntity e, LivingEntity body, INenCapability cap, float partial, double far) {
        AuraBody b = BODIES.computeIfAbsent(body.getId(), AuraBody::new);
        b.seen = ticks;
        int beat = beat(mc, partial, far);
        if (b.beat != beat) b.step(beat, e, cap, LIMBS.get(body.getId()), left(mc, e, cap), partial, size(mc, e, cap));
        return b;
    }

    /** ¿Se le está viendo el aura a {@code e}? Entonces no hace falta señalarlo de otra manera. */
    public static boolean shows(LivingEntity e) {
        INenCapability cap = NenCapabilityProvider.getOrNull(e);
        return isOn() && cap != null && cap.isNenUnlocked() && cap.isNenActivated() && cap.getActiveTechnique() != NenTechnique.ZETSU && !e.isInvisible();
    }

    private static float left(Minecraft mc, LivingEntity e, INenCapability cap) {
        int[] told = TOLD.get(e.getId());
        return Math.min(1, (e == mc.player ? AuraLook.fill(e, cap) : told == null ? AuraLook.PLENTY : told[1]) / (float) AuraLook.PLENTY);
    }

    private static int power(Minecraft mc, LivingEntity e, INenCapability cap) {
        int[] told = TOLD.get(e.getId());
        return e == mc.player ? AuraLook.power(cap.getHunterLevel()) : told == null ? 0 : told[0];
    }

    /** Lo grande que se le dibuja, para alguien de la altura de un jugador. */
    private static float size(Minecraft mc, LivingEntity e, INenCapability cap) { return (e instanceof Player ? e.getScale() : e.getBbHeight() / 1.95F) * (1 + 0.014F * power(mc, e, cap)); }

    // ── En el mundo ───────────────────────────────────────────────────────────

    /** @param copy el clon que la lleva, o null si es él */
    private record Seen(LivingEntity who, Lookalikes.Copy copy, INenCapability cap, AuraBody aura, Vec3 at, double far) {
        LivingEntity body() { return copy == null ? who : copy.body; }
    }

    @SubscribeEvent
    public static void onRenderLevelStage(final RenderLevelStageEvent event) {
        // Detrás de todo lo transparente, para que el mar o un cristal no la borren. Quien bucea va antes: lo tapa el agua, como a su cuerpo.
        boolean under = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES;
        if (!under && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || !isOn()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        Camera camera = event.getCamera();
        boolean dry = camera.getFluidInCamera() == FogType.NONE && !Minecraft.useShaderTransparency();
        if (under && !dry) return;
        long from = System.nanoTime();
        INenCapability own = ClientNenData.localPlayer();
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        List<Seen> seen = new ArrayList<>();
        for (Player p : mc.level.players()) look(mc, p, own, camera, event.getFrustum(), partial, dry, under, seen);
        for (int id : List.copyOf(TOLD.keySet())) {
            if (mc.level.getEntity(id) instanceof LivingEntity e && !(e instanceof Player)) look(mc, e, own, camera, event.getFrustum(), partial, dry, under, seen);
        }
        for (Lookalikes.Copy k : Lookalikes.seen()) copy(mc, k, camera, partial, dry, under, seen);
        if (seen.isEmpty()) return;
        seen.sort(Comparator.comparingDouble(Seen::far).reversed());
        for (Seen s : seen) draw(mc, s, camera, partial);
        BUFFERS.endBatch();
        placing += System.nanoTime() - from;
        if (!under) frames++;
    }

    /** Apunta a {@code e} si se le ve el aura desde aquí. */
    private static void look(Minecraft mc, LivingEntity e, INenCapability own, Camera camera, Frustum frustum, float partial, boolean dry, boolean under, List<Seen> out) {
        INenCapability cap = NenCapabilityProvider.getOrNull(e);
        if (cap == null || !cap.isNenUnlocked() && !BODIES.containsKey(e.getId())) return;
        if (!e.isAlive() || e.isSpectator() || e.isInvisibleTo(mc.player) || (dry && e.isUnderWater()) != under) return;
        if (!(e instanceof Player) && (own == null || !own.isNenUnlocked())) return;
        Vec3 cam = camera.getPosition();
        if (!e.shouldRender(cam.x, cam.y, cam.z)) return;
        double far = e.distanceToSqr(cam);
        // También a quien la lleva apagada o queda a la espalda: si no, no se sabría si el Ren lo acaba de encender o lo trae de antes.
        AuraBody aura = follow(mc, e, cap, partial, far);
        if (aura.isGone()) {
            aura.free();
            return;
        }
        if (e == camera.getEntity() && !camera.isDetached() || !frustum.isVisible(e.getBoundingBoxForCulling().inflate(2.5))) return;
        out.add(new Seen(e, null, cap, aura, e.getPosition(partial), far));
    }

    /** La de quien se ha sacado un clon, también en él. Ya se sabe que se le ve: se acaba de dibujar. */
    private static void copy(Minecraft mc, Lookalikes.Copy k, Camera camera, float partial, boolean dry, boolean under, List<Seen> out) {
        INenCapability cap = NenCapabilityProvider.getOrNull(k.owner);
        if (cap == null || !cap.isNenUnlocked() || k.owner.isInvisibleTo(mc.player) || (dry && k.body.isUnderWater()) != under) return;
        double far = k.body.distanceToSqr(camera.getPosition());
        AuraBody aura = follow(mc, k.owner, k.body, cap, partial, far);
        if (aura.isGone()) aura.free();
        else out.add(new Seen(k.owner, k, cap, aura, k.body.getPosition(partial), far));
    }

    private static void draw(Minecraft mc, Seen s, Camera camera, float partial) {
        AuraBody a = s.aura;
        LivingEntity e = s.who;
        float size = size(mc, e, s.cap);
        Vec3 cam = camera.getPosition(), feet = s.at.subtract(cam), mid = feet.add(0, 1.2 * size, 0), to = mid.scale(-1);
        double flat = Math.hypot(to.x, to.z), dist = Math.max(0.1, to.length());
        double turn = a.led ? a.yaw + (s.copy == null ? 0 : s.copy.twist(partial)) : Math.toRadians(Mth.rotLerp(partial, s.body().yBodyRotO, s.body().yBodyRot)), cos = Math.cos(turn), sin = Math.sin(turn);
        Vec3 right = flat < 0.02 ? new Vec3(camera.getLeftVector()).scale(-1) : new Vec3(to.z / flat, 0, -to.x / flat), away = mid.scale(1 / dist), up = right.cross(away);
        int rgb = s.cap.auraColor() & 0xFFFFFF;

        ground(mc, s, cam, size, rgb);
        AuraSheet sheet = a.sheet();
        AuraSheet.Drawn now = sheet.now();
        if ((now == null || now.beat() != a.beat) && sheet.isFree()) {
            sheet.body(a.shape, rgb, a.seed, a.beat, (float) Math.max(0, Math.atan2(to.y, flat)), (float) (Math.atan2(to.x, to.z) + turn), a.focus);
            a.room = room(mc, e, s.at, cam, size, NEAR * size + (a.bulk > 0 ? a.bulk + 1.3 : 0));
        }
        if (now == null || now.w() == 0) return;

        Vec3 from = feet;
        // Si lo que lleva en la mano abulta, la de delante tiene que pasar por delante de ello.
        double front = Math.min(Math.max(NEAR * size, a.bulk > 0 ? now.ahead() * size + 0.3 + a.bulk : 0), a.room), back = FAR;
        if (now.bare() && a.led) {
            Vec3 heart = HatsuRenderer.heart((Player) e, partial);
            if (heart == null) return;
            from = (s.copy == null ? heart : s.copy.moved(heart, partial)).subtract(cam);
            dist = Math.max(0.1, from.length());
            front = Math.min(0.4 * size + a.bulk, a.room);
            back = 0.3 * size + a.bulk;
        } else if (now.bare()) {
            // Todo en el puño: la lámina va pegada a la mano, esté donde esté ahora.
            Limbs limbs = LIMBS.get(s.body().getId());
            if (limbs == null) return;
            Focus3 hand = Focus3.of(limbs.arm(e.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT), cos, sin, size);
            from = feet.add(hand.x, hand.y, hand.z);
            dist = Math.max(0.1, from.length());
            front = Math.min(0.4 * size, a.room);
            back = 0.3 * size;
        }
        VertexConsumer vc = BUFFERS.getBuffer(NenRenderTypes.aura(sheet.id));
        if (!isLight()) card(vc, now, false, from, right, up, a, size, (dist + back) / dist);
        card(vc, now, true, from, right, up, a, size, Math.max(0.25, (dist - front) / dist));
    }

    /** Un punto del cuerpo puesto en el mundo, desde los pies. */
    private record Focus3(double x, double y, double z) {
        static Focus3 of(AuraPainter.Focus f, double cos, double sin, double size) {
            return new Focus3((f.x1() * cos - f.z1() * sin) * size, f.y1() * size, (f.x1() * sin + f.z1() * cos) * size);
        }
    }

    /** Hasta dónde puede acercarse a la cámara la lámina de delante sin pasar al otro lado de una pared: si no, delataría a quien se esconde detrás. */
    private static double room(Minecraft mc, LivingEntity e, Vec3 at, Vec3 cam, float size, double reach) {
        double most = reach;
        for (double h : new double[] {0.35, 1.3}) {
            Vec3 from = at.add(0, h * size, 0), to = cam.subtract(from);
            double far = to.length();
            if (far < 0.1) return most;
            BlockHitResult hit = mc.level.clip(new ClipContext(from, from.add(to.scale(Math.min(1, reach / far))), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, e));
            if (hit.getType() != HitResult.Type.MISS) most = Math.min(most, Math.max(0, hit.getLocation().distanceTo(from) - 0.06));
        }
        return most;
    }

    /** Trozos en los que se parte la lámina a lo alto, para poder doblarla al correr. */
    private static final int FOLDS = 6;

    /** @param near cuánto se acerca o se aleja de la cámara. A la vista ocupa lo mismo. */
    private static void card(VertexConsumer vc, AuraSheet.Drawn d, boolean front, Vec3 from, Vec3 right, Vec3 up, AuraBody a, float size, double near) {
        double px = size / AuraPainter.DENSITY, midX = d.bare() ? d.hotX() : AuraPainter.WIDTH / 2.0, midY = d.bare() ? d.hotY() : AuraPainter.FEET;
        double x0 = (d.x() - midX) * px, x1 = x0 + d.w() * px;
        float u0 = (front ? 0 : d.w()) / (float) AuraSheet.WIDE, u1 = u0 + d.w() / (float) AuraSheet.WIDE;
        for (int i = 0; i < FOLDS; i++) {
            float low = d.h() * i / (float) FOLDS, high = d.h() * (i + 1) / (float) FOLDS;
            double y0 = (d.y() + low - midY) * px, y1 = (d.y() + high - midY) * px, b0 = bend(y0, size), b1 = bend(y1, size);
            float v0 = low / AuraSheet.HIGH, v1 = high / AuraSheet.HIGH;
            corner(vc, from, right, up, a, x0, y0, b0, near, u0, v0);
            corner(vc, from, right, up, a, x1, y0, b0, near, u1, v0);
            corner(vc, from, right, up, a, x1, y1, b1, near, u1, v1);
            corner(vc, from, right, up, a, x0, y1, b1, near, u0, v1);
        }
    }

    /** Cuanto más arriba, más se la lleva el aire. */
    private static double bend(double y, float size) { return y <= 0 ? 0 : Math.pow(Math.min(1.6, y / (3 * size)), 1.4) * size; }

    private static void corner(VertexConsumer vc, Vec3 from, Vec3 right, Vec3 up, AuraBody a, double x, double y, double bend, double near, float u, float v) {
        vertex(vc, (from.x + right.x * x + up.x * y + a.leanX * bend) * near, (from.y + right.y * x + up.y * y) * near, (from.z + right.z * x + up.z * y + a.leanZ * bend) * near, u, v, a.alpha);
    }

    static void vertex(VertexConsumer vc, double x, double y, double z, float u, float v, float alpha) {
        vc.addVertex((float) x, (float) y, (float) z).setColor(255, 255, 255, (int) (255 * alpha)).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }

    // ── El suelo ──────────────────────────────────────────────────────────────

    /** Al encender el Ren, una onda por el suelo y las piedras que levanta. */
    private static void ground(Minecraft mc, Seen s, Vec3 cam, float size, int rgb) {
        AuraBody a = s.aura;
        if (!a.isLit()) return;
        int age = a.beat - a.lit;
        if (a.litAt == null) {
            BlockPos under = s.body().getOnPos();
            BlockHitResult hit = mc.level.clip(new ClipContext(s.at.add(0, 0.5, 0), s.at.add(0, -2.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, s.who));
            a.litAt = hit.getType() == HitResult.Type.MISS ? null : hit.getLocation();
            a.litOn = mc.level.getBlockState(under);
            if (a.litAt == null) return;
        }
        if (age <= AuraPainter.WAVE) {
            if (a.ground == null) a.ground = AuraSheet.take();
            AuraSheet.Drawn now = a.ground.now();
            if ((now == null || now.beat() != age) && a.ground.isFree()) a.ground.wave(rgb, a.seed, age);
            if (now != null) {
                double r = AuraPainter.GROUND / 32.0 * size, y = a.litAt.y - cam.y + 0.03, x = a.litAt.x - cam.x, z = a.litAt.z - cam.z;
                float u = AuraPainter.GROUND / (float) AuraSheet.WIDE, v = AuraPainter.GROUND / (float) AuraSheet.HIGH;
                VertexConsumer vc = BUFFERS.getBuffer(NenRenderTypes.aura(a.ground.id));
                vertex(vc, x - r, y, z - r, 0, 0, 1);
                vertex(vc, x - r, y, z + r, 0, v, 1);
                vertex(vc, x + r, y, z + r, u, v, 1);
                vertex(vc, x + r, y, z - r, u, 0, 1);
            }
        } else if (a.ground != null) {
            a.ground.free();
            a.ground = null;
        }
        if (isLight() || s.far > STONES * STONES || !s.who.onGround() || a.litOn == null || a.litOn.getRenderShape() != RenderShape.MODEL) return;
        int light = LevelRenderer.getLightColor(mc.level, s.who.blockPosition());
        for (int k = 0; k < STONE_COUNT; k++) {
            float[] stone = AuraPainter.stone(a.seed, k, age);
            if (stone == null) continue;
            PoseStack pose = new PoseStack();
            // Las del estallido salen de donde se encendió; las de luego lo siguen.
            Vec3 at = age < AuraPainter.Shape.BURST ? a.litAt : s.at;
            pose.translate(at.x - cam.x + stone[0] * size, at.y - cam.y + stone[1] * size, at.z - cam.z + stone[2] * size);
            pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(k * 47));
            pose.scale(stone[3] * size, stone[3] * size, stone[3] * size);
            pose.translate(-0.5, -0.5, -0.5);
            mc.getBlockRenderer().renderSingleBlock(a.litOn, pose, BUFFERS, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        }
    }
}
