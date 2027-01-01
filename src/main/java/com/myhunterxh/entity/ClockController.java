package com.myhunterxh.entity;

import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.keyframe.BoneAnimation;
import software.bernie.geckolib.animation.keyframe.Keyframe;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.loading.math.MathValue;
import software.bernie.geckolib.model.GeoModel;

import java.util.List;
import java.util.Map;

/**
 * Mueve un modelo con un reloj que no es el de GeckoLib: el del combate, para que el golpe caiga justo cuando se llena la marca del suelo, o el de lo que lleva andado, para que no
 * patine. Quien hereda elige la animación ({@link #choose}) y dice por qué tick va ({@link #clock}).
 */
public abstract class ClockController<T extends Entity & GeoEntity> extends AnimationController<T> {

    /** Del reloj de GeckoLib a la edad de la criatura. */
    private double tick, shift;

    protected ClockController(T it, String name, int settle) { super(it, name, settle, state -> ((ClockController<T>) state.getController()).turn(state)); }

    /** Qué hace con esa edad, en ticks. */
    protected abstract PlayState choose(AnimationState<T> state, double now);

    /** Por qué tick de su animación va con esa edad. {@code NaN}: a su paso. */
    protected abstract double clock(double now);

    private PlayState turn(AnimationState<T> state) {
        double now = animatable.tickCount + state.getPartialTick();
        shift = now - tick;
        return choose(state, now);
    }

    @Override
    protected double adjustTick(double tick) {
        this.tick = tick;
        double own = super.adjustTick(tick), at = getAnimationState() == State.TRANSITIONING ? Double.NaN : clock(tick + shift);
        return Double.isNaN(at) ? own : at;
    }

    @Override
    public void process(GeoModel<T> model, AnimationState<T> state, Map<String, GeoBone> bones, Map<String, BoneSnapshot> snapshots, double seekTime, boolean strict) {
        double before = lastPollTime;
        super.process(model, state, bones, snapshots, seekTime, strict);
        if (lastPollTime != before && currentAnimation != null) for (BoneAnimation to : currentAnimation.animation().boneAnimations()) straighten(boneSnapshots.get(to.boneName()), bones.get(to.boneName()), to);
    }

    /**
     * Un mismo giro se puede escribir de dos maneras, y GeckoLib va de uno a otro número a número: si no coinciden, el brazo da una vuelta entera por el camino. Aquí se escribe el de salida como más
     * se parezca al de llegada.
     */
    private static void straighten(@Nullable BoneSnapshot from, @Nullable GeoBone bone, BoneAnimation to) {
        if (from == null || bone == null || to.rotationKeyFrames().xKeyframes().isEmpty()) return;
        double[] rest = {bone.getInitialSnapshot().getRotX(), bone.getInitialSnapshot().getRotY(), bone.getInitialSnapshot().getRotZ()};
        double[] aim = {first(to.rotationKeyFrames().xKeyframes()), first(to.rotationKeyFrames().yKeyframes()), first(to.rotationKeyFrames().zKeyframes())};
        double x = from.getRotX() - rest[0], y = from.getRotY() - rest[1], z = from.getRotZ() - rest[2];
        double[] same = near(aim, x, y, z), other = near(aim, x + Math.PI, Math.PI - y, z + Math.PI), best = far(aim, other) < far(aim, same) ? other : same;
        from.updateRotation((float) (best[0] + rest[0]), (float) (best[1] + rest[1]), (float) (best[2] + rest[2]));
    }

    private static double first(List<Keyframe<MathValue>> frames) { return frames.getFirst().startValue().get(); }

    /** Los mismos tres giros, quitándoles las vueltas enteras que sobren. */
    private static double[] near(double[] aim, double... turn) {
        for (int i = 0; i < 3; i++) turn[i] -= Math.PI * 2 * Math.round((turn[i] - aim[i]) / (Math.PI * 2));
        return turn;
    }

    private static double far(double[] aim, double[] turn) { return Math.abs(turn[0] - aim[0]) + Math.abs(turn[1] - aim[1]) + Math.abs(turn[2] - aim[2]); }
}
