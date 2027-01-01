package com.myhunterxh.client.render.hatsu;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.hatsu.FakeDoubleFx;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.nen.in.Unseen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Los clones que no se distinguen de su dueño ({@code hatsu/trick/Clones}). No tienen dibujo propio: se le dibuja a él otra vez, entero, donde está cada uno. Así llevan su mismo gesto, su ropa, su arma,
 * su forma y su nombre, y lo que se le añada mañana. El aura y lo que esté cargando se repiten igual: {@code AuraRenderer} y {@link HatsuRenderer} preguntan a {@link #seen}.
 * Mientras salen y cuando se deshacen, y siempre para quien mire con Gyo, se ve lo que son: lo de {@link HatsuBodies}.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID, value = Dist.CLIENT)
public final class Lookalikes {

    private Lookalikes() {}

    /** Uno de ellos, en esta imagen. */
    public static final class Copy {
        public final SmokeSoldierEntity body;
        public final AbstractClientPlayer owner;
        /** La postura en la que se le ha visto y hacia dónde tiene el cuerpo, como las guarda {@link HatsuRenderer}. */
        double[][] pose;
        double yaw;

        Copy(SmokeSoldierEntity body, AbstractClientPlayer owner) {
            this.body = body;
            this.owner = owner;
        }

        /** Lo que hay que girar lo que le pasa a su dueño para que le pase a él, en radianes. */
        public double twist(float partial) { return Math.toRadians(turned(body, partial) - turned(owner, partial)); }

        /** Un punto de alrededor de su dueño, alrededor de él. */
        public Vec3 moved(Vec3 at, float partial) { return body.getPosition(partial).add(at.subtract(owner.getPosition(partial)).yRot((float) -twist(partial))); }
    }

    /** Hasta dónde se está dentro de uno: desde ahí no se ve. */
    private static final double INSIDE = 0.55;

    private static final Map<Integer, Copy> SEEN = new LinkedHashMap<>();
    /** El que se está dibujando ahora mismo, o null si es su dueño de verdad. */
    private static Copy now;

    private static float turned(LivingEntity e, float partial) { return Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot); }

    /** Los que se han dibujado en esta imagen, o en la última. */
    public static Collection<Copy> seen() { return SEEN.values(); }

    public static List<Copy> of(Entity owner) { return SEEN.isEmpty() ? List.of() : SEEN.values().stream().filter(k -> k.owner == owner).toList(); }

    @Nullable
    static Copy now() { return now; }

    /** De quién es el cuerpo que se acaba de dibujar: el de {@code p}, o el del clon que se le parece. */
    public static int drawn(Entity p) { return now == null ? p.getId() : now.body.getId(); }

    /** ¿Se ha encargado de él? Si no, se dibuja como lo que es. */
    public static boolean draw(SmokeSoldierEntity e, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Minecraft mc = Minecraft.getInstance();
        if (!e.isMirror() || mc.level == null || mc.player == null || mc.level.getEntity(e.getId()) != e) return false;
        double age = HatsuRenderer.age(e.age(partial)) - e.waits();
        if (age < 0 && (HatsuRenderer.isOn() || e.shape() != SmokeSoldierEntity.Shape.DOUBLE)) return true; // con lo 3D apagado no hay espejo del que salir
        AbstractClientPlayer p = owner(mc, e);
        if (p == null || HatsuRenderer.isOn() && (e.deathTime > 0 || age < (e.shape() == SmokeSoldierEntity.Shape.DOUBLE ? FakeDoubleFx.FILL : 0) || age > e.lasts() - e.waits() - HatsuBodies.FALL)) return false;
        Vec3 at = e.getPosition(partial), eye = mc.gameRenderer.getMainCamera().getPosition();
        if (eye.subtract(at).horizontalDistance() < INSIDE && eye.y > at.y && eye.y < at.y + 2) return true;
        SEEN.put(e.getId(), now = new Copy(e, p));
        float body = p.yBodyRot, bodyO = p.yBodyRotO, head = p.yHeadRot, headO = p.yHeadRotO, up = p.getXRot(), upO = p.xRotO;
        int hurt = p.hurtTime;
        pose.pushPose();
        try {
            p.yBodyRot = e.yBodyRot;
            p.yBodyRotO = e.yBodyRotO;
            p.yHeadRot = e.yHeadRot;
            p.yHeadRotO = e.yHeadRotO;
            p.setXRot(e.getXRot());
            p.xRotO = e.xRotO;
            p.hurtTime = e.hurtTime;
            EntityRenderer<? super AbstractClientPlayer> renderer = mc.getEntityRenderDispatcher().getRenderer(p);
            Vec3 off = renderer.getRenderOffset(p, partial);
            pose.translate(off.x, off.y, off.z);
            renderer.render(p, e.getViewYRot(partial), partial, pose, buffers, light);
        } finally {
            p.yBodyRot = body;
            p.yBodyRotO = bodyO;
            p.yHeadRot = head;
            p.yHeadRotO = headO;
            p.setXRot(up);
            p.xRotO = upO;
            p.hurtTime = hurt;
            pose.popPose();
            now = null;
        }
        return true;
    }

    /** A quién se parece, si está a la vista y quien mira no lo sabe ya. */
    @Nullable
    private static AbstractClientPlayer owner(Minecraft mc, SmokeSoldierEntity e) {
        if (e.ownerId() == null || !(mc.level.getPlayerByUUID(e.ownerId()) instanceof AbstractClientPlayer p) || !p.isAlive() || p.isSpectator()) return null;
        return p != mc.player && Unseen.looks(mc.player) ? null : p;
    }

    /** Se han cambiado de sitio: de golpe, sin que se vea a ninguno ir hacia el otro. */
    public static void swap(int owner, int clone) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(owner) instanceof LivingEntity a) || !(mc.level.getEntity(clone) instanceof LivingEntity b)) return;
        Vec3 mine = a.position(), his = b.position();
        float yaw = a.getYRot(), up = a.getXRot();
        if (a != mc.player) put(a, his, b.getYRot(), b.getXRot()); // a quien juega lo mueve el servidor
        put(b, mine, yaw, up);
    }

    private static void put(LivingEntity e, Vec3 at, float yaw, float up) {
        e.moveTo(at.x, at.y, at.z, yaw, up);
        e.lerpTo(at.x, at.y, at.z, yaw, up, 1);
        e.yHeadRot = e.yHeadRotO = e.yBodyRot = e.yBodyRotO = yaw;
    }

    @SubscribeEvent
    public static void onRenderLevelStage(final RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) SEEN.clear(); // las criaturas van después
    }
}
