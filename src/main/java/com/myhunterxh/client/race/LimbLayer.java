package com.myhunterxh.client.race;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.render.hatsu.HatsuRenderer;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.LimbStrikePacket;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.birth.HungerLimbs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * Los mollogones de un caníbal: cuatro brazos que le salen de la espalda, se mueven solos y se estiran hasta quien golpean. Cada uno es un tubo
 * que se afina hasta la garra, doblado punto a punto; no hay modelo ni animación grabada.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class LimbLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    /** Hacia quién ha salido uno y cuándo. */
    private record Strike(int target, long at) {}

    private static final ResourceLocation SKIN = MyHunterXH.id("textures/entity/race/mollogon.png"), GLOW = MyHunterXH.id("textures/entity/race/mollogon_glow.png");
    private static final int JOINTS = 10;
    /** Lo largo que es recogido, en bloques, y lo ancho en la raíz. */
    private static final float LENGTH = 1.9F, THICK = 0.085F;
    /** Ticks que tarda en salir y en guardarse, y en ir y volver al golpear. */
    private static final float GROW = 7, OUT = 3, BACK = 6;
    /** Lo que encoge Minecraft el modelo de un jugador. */
    private static final float PLAYER = 0.9375F;

    private static final Map<Integer, Strike[]> STRIKES = new HashMap<>();

    public LimbLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

    public static void strike(LimbStrikePacket s) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || s.limb() < 0 || s.limb() >= HungerLimbs.LIMBS) return;
        STRIKES.computeIfAbsent(s.entityId(), id -> new Strike[HungerLimbs.LIMBS])[s.limb()] = new Strike(s.targetId(), mc.level.getGameTime());
    }

    @SubscribeEvent
    public static void onLeave(final ClientPlayerNetworkEvent.LoggingOut event) { STRIKES.clear(); }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float walk, float walkSpeed, float partial, float age,
                       float headYaw, float headPitch) {
        if (p.isInvisible() || p.isSpectator() || HatsuRenderer.isOn()) return; // con lo 3D puesto los dibuja client/hatsu/LimbsFx
        RaceState s = NenCapabilityProvider.get(p).race();
        float left = s.limbsLeft(p.level().getGameTime()) - partial;
        if (left <= 0) {
            STRIKES.remove(p.getId());
            return;
        }
        float grown = Mth.clamp(Math.min(left, HungerLimbs.lasts(s) - left) / GROW, 0.05F, 1);
        Strike[] strikes = STRIKES.get(p.getId());
        Vector3f[][] limbs = new Vector3f[HungerLimbs.LIMBS][];
        for (int i = 0; i < limbs.length; i++) limbs[i] = shape(p, i, age, grown, strikes == null ? null : strikes[i], partial);
        int overlay = LivingEntityRenderer.getOverlayCoords(p, 0.0F);
        VertexConsumer skin = buffers.getBuffer(RenderType.entityCutoutNoCull(SKIN));
        for (Vector3f[] limb : limbs) tube(limb, grown, pose.last(), skin, light, overlay);
        VertexConsumer glow = buffers.getBuffer(RenderType.eyes(GLOW));
        for (Vector3f[] limb : limbs) tube(limb, grown, pose.last(), glow, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
    }

    /**
     * Por dónde pasa, de la espalda a la garra, en las medidas del modelo: bloques, con la y hacia abajo y la espalda hacia +z. En reposo sale hacia
     * atrás y se dobla hacia delante; al golpear se endereza hasta el blanco.
     */
    private Vector3f[] shape(AbstractClientPlayer p, int limb, float age, float grown, Strike strike, float partial) {
        float side = limb % 2 == 0 ? -1 : 1;
        boolean high = limb < 2;
        PlayerModel<AbstractClientPlayer> body = getParentModel();
        Vector3f root = new Vector3f(side * 0.13F, high ? 0.2F : 0.42F, 0.13F).rotateX(body.body.xRot).rotateY(body.body.yRot);
        root.add(body.body.x / 16, body.body.y / 16, body.body.z / 16);

        float step = LENGTH * grown / (JOINTS - 1), sway = age * 0.13F + limb * 1.7F;
        Vector3f back = new Vector3f(side * 0.75F, high ? -0.75F : 0.05F, 0.75F).normalize();
        Vector3f fore = new Vector3f(side * 0.35F, high ? 0.05F : 0.45F, -1).normalize();
        Vector3f[] at = new Vector3f[JOINTS];
        at[0] = root;
        for (int k = 1; k < JOINTS; k++) {
            float along = (float) k / (JOINTS - 1), bend = (float) Mth.smoothstep(Mth.clamp(along * 1.15F - 0.1F, 0, 1)), wave = 0.28F * along;
            Vector3f way = new Vector3f(back).lerp(fore, bend).add(Mth.sin(sway - along * 3) * wave, Mth.cos(sway * 0.8F - along * 2.5F) * wave, 0).normalize(step);
            at[k] = way.add(at[k - 1]);
        }
        float reach = strike == null ? 0 : reach(p.level().getGameTime() + partial - strike.at);
        Entity target = reach <= 0 ? null : p.level().getEntity(strike.target);
        if (target == null) return at;
        Vector3f end = inModel(p, target.getPosition(partial).add(0, target.getBbHeight() * 0.6, 0), partial);
        Vector3f arch = new Vector3f(back).mul(0.9F).add(root);
        for (int k = 1; k < JOINTS; k++) {
            float t = (float) k / (JOINTS - 1);
            Vector3f straight = new Vector3f(root).mul((1 - t) * (1 - t)).add(new Vector3f(arch).mul(2 * t * (1 - t))).add(new Vector3f(end).mul(t * t));
            at[k].lerp(straight, reach);
        }
        return at;
    }

    /** De 0 a 1 y de vuelta: sale de golpe y vuelve con más calma. */
    private static float reach(float since) {
        if (since < 0 || since > OUT + BACK) return 0;
        return since < OUT ? Mth.sin(since / OUT * Mth.HALF_PI) : Mth.cos((since - OUT) / BACK * Mth.HALF_PI);
    }

    /** Un punto del mundo, visto desde el modelo de ese jugador. */
    private static Vector3f inModel(AbstractClientPlayer p, Vec3 point, float partial) {
        Vec3 to = point.subtract(p.getPosition(partial));
        float turn = Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot) * Mth.DEG_TO_RAD;
        double ahead = -Mth.sin(turn) * to.x + Mth.cos(turn) * to.z, right = -Mth.cos(turn) * to.x - Mth.sin(turn) * to.z;
        return new Vector3f((float) -right / PLAYER, 1.501F - (float) to.y / PLAYER, (float) -ahead / PLAYER);
    }

    /** Cuatro caras de punta a punta. El dibujo va enrollado: cuatro columnas a lo ancho y la garra abajo del todo. */
    private static void tube(Vector3f[] at, float grown, PoseStack.Pose pose, VertexConsumer out, int light, int overlay) {
        Vector3f way = new Vector3f(), across = new Vector3f(0.3F, 1, 0.2F), up = new Vector3f();
        Vector3f[] ring = null;
        for (int k = 0; k < at.length; k++) {
            new Vector3f(at[Math.min(k + 1, at.length - 1)]).sub(at[Math.max(k - 1, 0)], way);
            if (way.lengthSquared() < 1.0E-8F) way.set(0, 0, 1);
            way.normalize();
            // El mismo costado que en el punto anterior: así el tubo no se retuerce.
            across.sub(new Vector3f(way).mul(across.dot(way)));
            if (across.lengthSquared() < 1.0E-6F) across.set(way.z, way.x, way.y);
            across.normalize();
            way.cross(across, up);
            float t = (float) k / (at.length - 1), wide = THICK * grown * (1 - 0.55F * t) * (k == at.length - 1 ? 0.12F : 1);
            Vector3f[] now = new Vector3f[4];
            for (int c = 0; c < 4; c++) {
                float a = Mth.HALF_PI * c + Mth.PI / 4;
                now[c] = new Vector3f(across).mul(Mth.cos(a) * wide * Mth.SQRT_OF_TWO).add(new Vector3f(up).mul(Mth.sin(a) * wide * Mth.SQRT_OF_TWO)).add(at[k]);
            }
            if (ring != null) {
                float v0 = (float) (k - 1) / (at.length - 1);
                for (int c = 0; c < 4; c++) {
                    int d = (c + 1) % 4;
                    Vector3f out1 = new Vector3f(now[c]).add(now[d]).mul(0.5F).sub(at[k]).normalize();
                    point(out, pose, ring[c], c / 4F, v0, out1, light, overlay);
                    point(out, pose, ring[d], (c + 1) / 4F, v0, out1, light, overlay);
                    point(out, pose, now[d], (c + 1) / 4F, t, out1, light, overlay);
                    point(out, pose, now[c], c / 4F, t, out1, light, overlay);
                }
            }
            ring = now;
        }
    }

    private static void point(VertexConsumer out, PoseStack.Pose pose, Vector3f at, float u, float v, Vector3f normal, int light, int overlay) {
        out.addVertex(pose, at.x, at.y, at.z).setColor(0xFFFFFFFF).setUv(u, v).setOverlay(overlay).setLight(light).setNormal(pose, normal.x, normal.y, normal.z);
    }
}
