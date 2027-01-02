package com.myhunterxh.caldera;

import com.myhunterxh.caldera.FurnadoomEntity.Act;
import com.myhunterxh.entity.ClockController;
import com.myhunterxh.entity.Gestures;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/** Mueve a Furnadoom: los gestos, con el reloj del combate; andando, con lo que lleva andado, y así no patina; sentada o de pie, a su paso. */
final class FurnadoomController extends ClockController<FurnadoomEntity> {

    /** Lo que tarda en pasar de un gesto a lo que hacía. */
    private static final int SETTLE = 5;
    /** Los bloques que anda en una vuelta de su animación: dos zancadas de sus piernas. */
    private static final double STRIDE = 1.7;

    private String clip = "";
    private int begun;
    private RawAnimation now = RawAnimation.begin().thenLoop("idle");
    /** Lo que llevaba andado al dar el primer paso. */
    private double from = Double.NaN;

    FurnadoomController(FurnadoomEntity it) { super(it, "body", SETTLE); }

    @Override
    protected PlayState choose(AnimationState<FurnadoomEntity> state, double time) {
        FurnadoomEntity it = state.getAnimatable();
        Act act = it.act();
        boolean busy = act != null && it.at(time) < act.length;
        String want = busy ? act.clip : it.still();
        if (!want.equals(clip) || busy && begun != it.begun()) {
            // Recién aparecida, o al levantarse de donde está sentada, no hay nada que mezclar: ya está en esa postura.
            transitionLength(clip.isEmpty() || busy && act == Act.WAKE ? 0 : busy ? Gestures.BLEND : SETTLE);
            clip = want;
            begun = it.begun();
            from = Double.NaN;
            now = busy ? RawAnimation.begin().thenPlayAndHold(want) : RawAnimation.begin().thenLoop(want);
            forceAnimationReset();
        }
        return state.setAndContinue(now);
    }

    @Override
    protected double clock(double time) {
        if (currentAnimation == null) return Double.NaN;
        if (clip.equals("walk")) {
            double gone = animatable.gone((float) (time - animatable.tickCount));
            if (Double.isNaN(from)) from = gone;
            double turns = (gone - from) / STRIDE;
            return (turns - Math.floor(turns)) * currentAnimation.animation().length();
        }
        Act act = animatable.act();
        return act != null && act.clip.equals(clip) ? animatable.at(time) : Double.NaN;
    }
}
