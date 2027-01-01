package com.myhunterxh.entity;

import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;

/** Quien tiene su propio cuerpo anda al ritmo de lo que avanza, deprisa o despacio, y así no patina. Lo demás, a su paso. */
final class StepController extends ClockController<AbstractNenNpc> {

    /** Lo que llevaba andado al dar el primer paso. */
    private double from = Double.NaN;
    /** Lo que estaba haciendo la última vez: al cambiar de andares se empieza a contar de nuevo. */
    private String last = "";

    StepController(AbstractNenNpc it) { super(it, "move", ActController.BACK); }

    /** Vuelve a empezar, desde como esté: lo pide {@link ActController} al acabar un gesto, para que los dos lleguen al mismo sitio a la vez. */
    void again() {
        from = Double.NaN;
        forceAnimationReset();
    }

    @Override
    protected PlayState choose(AnimationState<AbstractNenNpc> state, double now) { return animatable.move(state); }

    @Override
    protected double clock(double now) {
        String clip = currentAnimation == null ? "" : currentAnimation.animation().name();
        boolean walks = animatable.wearsOwn() && clip.startsWith("walk");
        if (!walks || !clip.equals(last)) from = Double.NaN;
        last = clip;
        if (!walks) return Double.NaN;
        double gone = animatable.walkAnimation.position((float) (now - animatable.tickCount)) / 4; // Minecraft cuenta cuatro por bloque
        if (Double.isNaN(from)) from = gone;
        double turns = (gone - from) / animatable.body().stride(clip);
        return (turns - Math.floor(turns)) * currentAnimation.animation().length();
    }
}
