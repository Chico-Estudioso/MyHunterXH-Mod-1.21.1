package com.myhunterxh.client.robe;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.robe.RobeCloth.Wind;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;

/**
 * Cómo se mueve la tela con quien la lleva: lo que se queda atrás la falda de la túnica, y el cuerpo al que va cosida la capa de Minecraft.
 */
public final class Sway {

    private static final float RAD = Mth.DEG_TO_RAD;

    /** El cuerpo tal como lo deja el juego, antes de nuestra postura: x, y, z y su giro. El jugador que se está dibujando. */
    private static final float[] PLAIN = new float[6];

    private Sway() {}

    /** Usa el retraso que Minecraft ya lleva para la capa: así las dos se mueven a la vez. */
    static Wind of(AbstractClientPlayer p, float partial) {
        // En una pantalla el juego dibuja con 1 y gira el cuerpo por su cuenta: no es un giro de verdad, y la falda se abriría como una campana.
        if (partial == 1.0F) return Wind.NONE;
        if (p.isFallFlying() || p.getSwimAmount(partial) > 0.0F || p.hasPose(Pose.SLEEPING)) return Wind.NONE; // tumbado, cuelga a lo largo
        double x = Mth.lerp(partial, p.xCloakO, p.xCloak) - Mth.lerp(partial, p.xo, p.getX());
        double y = Mth.lerp(partial, p.yCloakO, p.yCloak) - Mth.lerp(partial, p.yo, p.getY());
        double z = Mth.lerp(partial, p.zCloakO, p.zCloak) - Mth.lerp(partial, p.zo, p.getZ());
        float yaw = Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot) * RAD, sin = Mth.sin(yaw), cos = Mth.cos(yaw);
        float step = Mth.sin(Mth.lerp(partial, p.walkDistO, p.walkDist) * 6.0F) * Mth.lerp(partial, p.oBob, p.bob);
        float back = Mth.clamp((float) (x * sin - z * cos) * 20.0F, -10.0F, 24.0F) + step * 24.0F;
        float side = Mth.clamp((float) (x * cos + z * sin) * 50.0F, -10.0F, 10.0F);
        float spin = Math.min(Math.abs(Mth.wrapDegrees(p.yBodyRot - p.yBodyRotO)) * 0.6F, 14.0F);
        return new Wind(back * RAD, side * RAD, Math.max(Mth.clamp((float) y * 9.0F, 0.0F, 28.0F), spin) * RAD);
    }

    /** La gente del clan no lleva la cuenta de su capa: con lo que anda, basta. */
    static Wind walking(LivingEntity who, float partial) { return new Wind(Math.min(who.walkAnimation.speed(partial), 1.0F) * 14.0F * RAD, 0, 0); }

    // ── La capa de Minecraft ──────────────────────────────────────────────────

    /** Al acabar la animación del juego y antes de la nuestra. El giro del pecho al golpear no se apunta: la capa tampoco lo seguía. */
    public static void plain(ModelPart body) {
        PLAIN[0] = body.x;
        PLAIN[1] = body.y;
        PLAIN[2] = body.z;
        PLAIN[3] = body.xRot;
        PLAIN[4] = 0;
        PLAIN[5] = body.zRot;
    }

    /** Lleva la capa de donde la pondría el juego a donde está de verdad la espalda. */
    public static void toBack(ModelPart body, PoseStack pose) {
        if (body.x == PLAIN[0] && body.y == PLAIN[1] && body.z == PLAIN[2] && body.xRot == PLAIN[3] && body.yRot == PLAIN[4] && body.zRot == PLAIN[5]) return;
        body.translateAndRotate(pose);
        pose.mulPose(new Quaternionf().rotationZYX(PLAIN[5], PLAIN[4], PLAIN[3]).invert());
        pose.translate(-PLAIN[0] / 16.0F, -PLAIN[1] / 16.0F, -PLAIN[2] / 16.0F);
    }
}
