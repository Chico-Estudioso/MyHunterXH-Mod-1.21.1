package com.myhunterxh.entity;

import com.myhunterxh.entity.CalamityForm.Gesture;
import com.myhunterxh.entity.CalamityForm.Move;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.keyframe.BoneAnimation;
import software.bernie.geckolib.animation.keyframe.Keyframe;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.loading.math.MathValue;
import software.bernie.geckolib.model.GeoModel;

import java.util.List;
import java.util.Map;

/**
 * Mueve a una Calamidad con el reloj del combate en vez de con el suyo: cada gesto va por donde dice {@link Gestures#at}, y así el golpe cae justo cuando cae la marca del suelo.
 */
final class GestureController extends AnimationController<CalamityEntity> {

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), SLEEP = RawAnimation.begin().thenPlayAndHold("death");
    /** Lo que tarda en volver a mecerse. */
    private static final int SETTLE = 6;

    @Nullable private Move move;
    private boolean asleep;
    private int begun = Integer.MIN_VALUE;
    private RawAnimation now = IDLE;
    /** Del reloj de GeckoLib al de este gesto. */
    private double tick, shift;

    GestureController(CalamityEntity it) { super(it, "gestures", SETTLE, state -> ((GestureController) state.getController()).choose(state)); }

    @Nullable
    private Gesture gesture() { return move == null ? null : animatable.form().gesture(move); }

    private PlayState choose(AnimationState<CalamityEntity> state) {
        CalamityEntity it = state.getAnimatable();
        double elapsed = it.tickCount + state.getPartialTick() - it.begun();
        Move want = it.isAsleep() ? null : it.move();
        Gesture g = want == null ? null : it.form().gesture(want);
        if (g != null && !g.isLoop() && Gestures.at(g, it.lead(), elapsed) >= g.length()) want = null; // ya lo ha hecho
        if (want != move || want != null && begun != it.begun() || asleep != it.isAsleep()) {
            move = want;
            begun = it.begun();
            asleep = it.isAsleep();
            now = asleep ? SLEEP : want == null ? IDLE : RawAnimation.begin().thenPlay(g.clip());
            if (want != null && g.isLoop()) now = RawAnimation.begin().thenLoop(g.clip());
            transitionLength(want == null ? SETTLE : Gestures.BLEND);
            forceAnimationReset();
        }
        shift = elapsed - tick;
        return state.setAndContinue(now);
    }

    @Override
    protected double adjustTick(double tick) {
        this.tick = tick;
        double t = super.adjustTick(tick);
        Gesture g = gesture();
        return g == null || g.isLoop() || getAnimationState() == State.TRANSITIONING ? t : Gestures.at(g, animatable.lead(), tick + shift);
    }

    @Override
    public void process(GeoModel<CalamityEntity> model, AnimationState<CalamityEntity> state, Map<String, GeoBone> bones, Map<String, BoneSnapshot> snapshots, double seekTime, boolean strict) {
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
