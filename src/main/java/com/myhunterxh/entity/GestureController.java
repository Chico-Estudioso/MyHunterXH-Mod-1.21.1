package com.myhunterxh.entity;

import com.myhunterxh.entity.CalamityForm.Gesture;
import com.myhunterxh.entity.CalamityForm.Move;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/** Mueve a una Calamidad con el reloj del combate: cada gesto va por donde dice {@link Gestures#at}, y así el golpe cae justo cuando cae la marca del suelo. */
final class GestureController extends ClockController<CalamityEntity> {

    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), SLEEP = RawAnimation.begin().thenPlayAndHold("death");
    /** Lo que tarda en volver a mecerse. */
    private static final int SETTLE = 6;

    @Nullable private Move move;
    private boolean asleep;
    private int begun = Integer.MIN_VALUE;
    private RawAnimation now = IDLE;

    GestureController(CalamityEntity it) { super(it, "gestures", SETTLE); }

    @Nullable
    private Gesture gesture() { return move == null ? null : animatable.form().gesture(move); }

    @Override
    protected PlayState choose(AnimationState<CalamityEntity> state, double time) {
        CalamityEntity it = state.getAnimatable();
        Move want = it.isAsleep() ? null : it.move();
        Gesture g = want == null ? null : it.form().gesture(want);
        if (g != null && !g.isLoop() && Gestures.at(g, it.lead(), time - it.begun()) >= g.length()) want = null; // ya lo ha hecho
        if (want != move || want != null && begun != it.begun() || asleep != it.isAsleep()) {
            move = want;
            begun = it.begun();
            asleep = it.isAsleep();
            now = asleep ? SLEEP : want == null ? IDLE : RawAnimation.begin().thenPlay(g.clip());
            if (want != null && g.isLoop()) now = RawAnimation.begin().thenLoop(g.clip());
            transitionLength(want == null ? SETTLE : Gestures.BLEND);
            forceAnimationReset();
        }
        return state.setAndContinue(now);
    }

    @Override
    protected double clock(double time) {
        Gesture g = gesture();
        return g == null || g.isLoop() ? Double.NaN : Gestures.at(g, animatable.lead(), time - animatable.begun());
    }
}
