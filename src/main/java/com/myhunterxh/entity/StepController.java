package com.myhunterxh.entity;

import com.myhunterxh.common.config.NenConfig;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;

/** Quien tiene su propio cuerpo anda al ritmo de lo que avanza, deprisa o despacio, y así no patina. Lo demás, a su paso. */
final class StepController extends ClockController<AbstractNenNpc> {

    /** Lo que llevaba andado al dar el primer paso. */
    private double from = Double.NaN;

    StepController(AbstractNenNpc it) { super(it, "move", 4); }

    @Override
    protected PlayState choose(AnimationState<AbstractNenNpc> state, double now) { return animatable.move(state); }

    @Override
    protected double clock(double now) {
        NpcBody body = animatable.body();
        if (body == null || !NenConfig.COMMON.enable3dModels.get() || currentAnimation == null || !currentAnimation.animation().name().equals("walk")) {
            from = Double.NaN;
            return Double.NaN;
        }
        double gone = animatable.walkAnimation.position((float) (now - animatable.tickCount)) / 4; // Minecraft cuenta cuatro por bloque
        if (Double.isNaN(from)) from = gone;
        double turns = (gone - from) / body.stride();
        return (turns - Math.floor(turns)) * currentAnimation.animation().length();
    }
}
