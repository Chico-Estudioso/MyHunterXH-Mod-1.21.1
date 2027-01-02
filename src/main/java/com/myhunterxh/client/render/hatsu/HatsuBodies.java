package com.myhunterxh.client.render.hatsu;

import com.myhunterxh.client.hatsu.Cast;
import com.myhunterxh.client.hatsu.CrystalFx;
import com.myhunterxh.client.hatsu.DeepPurpleFx;
import com.myhunterxh.client.hatsu.FakeDoubleFx;
import com.myhunterxh.client.hatsu.SmokeCloneFx;
import com.myhunterxh.entity.AuraCrystalEntity;
import com.myhunterxh.entity.SmokeSoldierEntity;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Lo que un Hatsu deja vivo: los soldados, el clon, el doble y el Cristal. Son criaturas de verdad y las dibuja su Hatsu, donde estén y haciendo lo que hagan. Su {@code EntityRenderer} pregunta a
 * {@link #take} y, si se las queda, no pinta nada.
 */
public final class HatsuBodies {

    private HatsuBodies() {}

    /** Lo que duran un puñetazo de un soldado y deshacerse cuando lo vencen, en segundos. */
    static final double PUNCH = 0.45, FALL = 0.6;

    /** Los que tocan en esta imagen, y su parte de tick. */
    private static final Map<Entity, Float> SEEN = new HashMap<>();

    /** ¿Lo dibuja su Hatsu? */
    public static boolean take(Entity e, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (!HatsuRenderer.isOn() || mc.level == null || mc.player == null || mc.level.getEntity(e.getId()) != e) return false;
        if (!e.isInvisibleTo(mc.player)) SEEN.put(e, partial);
        return true;
    }

    static boolean isEmpty() { return SEEN.isEmpty(); }

    static void draw(Minecraft mc, HatsuStage stage, Camera camera) {
        SEEN.forEach((e, partial) -> {
            if (e instanceof SmokeSoldierEntity s) soldier(mc, stage, camera, s, partial);
            else if (e instanceof AuraCrystalEntity k) crystal(mc, stage, camera, k, partial);
        });
        SEEN.clear();
    }

    private static Cast cast(Minecraft mc, Entity e, int color, double age, float partial) {
        Cast c = new Cast();
        c.t = age;
        c.rgb = color & 0xFFFFFF;
        c.seed = HatsuRenderer.seed(e.getId());
        c.beat = HatsuRenderer.beat(mc, partial);
        c.alive = true;
        return c;
    }

    private static void soldier(Minecraft mc, HatsuStage stage, Camera camera, SmokeSoldierEntity e, float partial) {
        double age = HatsuRenderer.age(e.age(partial)) - e.waits(), ends = e.lasts() - e.waits();
        if (age < 0) return;
        double left = 1 - Mth.clamp((age - ends + FALL) / FALL, 0, 1);
        Vec3 at = e.getPosition(partial), eye = camera.getPosition();
        if (e.shape() != SmokeSoldierEntity.Shape.SOLDIER && eye.subtract(at).horizontalDistance() < 0.55 && eye.y > at.y && eye.y < at.y + 2) return; // desde dentro no se ve
        if (e.deathTime > 0) left = Math.min(left, 1 - (e.deathTime + partial) / 20 / FALL);
        double yaw = Math.toRadians(Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot)), walk = Math.min(1, e.walkAnimation.speed(partial) * 1.4), step = e.walkAnimation.position(partial) * 0.6662;
        Cast c = cast(mc, e, e.getColor(), age, partial);
        stage.set(camera, at, yaw, null, 1, HatsuRenderer.STONE);
        stage.hurt(e.hurtTime > 0 || e.deathTime > 0);
        double[] here = {0, 0, 0};
        switch (e.shape()) {
            case SOLDIER -> {
                double punch = 0.35 + 0.65 * e.sincePunch(partial) / PUNCH;
                DeepPurpleFx.soldier(stage, c, here, new double[] {0, 0, 1}, e.getId(), Mth.clamp((age - 0.10) / DeepPurpleFx.BODY, 0, 1), left, age, walk, punch < 1 ? punch : 0);
            }
            case CLONE -> {
                stage.like(skin(mc, e.ownerId()));
                SmokeCloneFx.clone(stage, c, here, 0, 1, 0, 1, left, age + e.waits(), step, walk);
            }
            case DOUBLE -> {
                stage.like(skin(mc, e.ownerId()));
                FakeDoubleFx.twin(stage, c, here, 0, left, e.waits() > 0 ? age + FakeDoubleFx.FILL : age, step, walk); // si ha esperado, ya le han hecho el cuerpo (Espejismos)
            }
        }
        stage.hurt(false);
    }

    private static void crystal(Minecraft mc, HatsuStage stage, Camera camera, AuraCrystalEntity e, float partial) {
        double age = HatsuRenderer.age(e.age(partial)), left = 1 - Mth.clamp((age - e.lasts() + 0.5) / 0.5, 0, 1);
        stage.set(camera, e.getPosition(partial), 0, null, 1, HatsuRenderer.STONE);
        LivingEntity near = mc.level.getEntitiesOfClass(Mob.class, e.getBoundingBox().inflate(7), m -> m.isAlive() && !(m instanceof SmokeSoldierEntity)).stream().min(Comparator.comparingDouble(e::distanceToSqr)).orElse(null);
        CrystalFx.stand(stage, cast(mc, e, e.color(), age, partial), left, near == null ? null : stage.in(near.getPosition(partial)));
    }

    /** La piel de quien lo dejó, aunque ya no esté a la vista. */
    private static PlayerSkin skin(Minecraft mc, UUID owner) {
        PlayerInfo info = owner == null || mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(owner);
        return info != null ? info.getSkin() : DefaultPlayerSkin.get(owner == null ? new UUID(0, 0) : owner);
    }
}
