package com.myhunterxh.entity;

import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationController;

/** Un controlador que puede cambiar de velocidad a media zancada sin dar un salto: GeckoLib vuelve a contar desde el principio. */
final class PacedController<T extends GeoAnimatable> extends AnimationController<T> {

    private double before = 1.0;

    PacedController(T animatable, String name, int transition, AnimationStateHandler<T> handler) { super(animatable, name, transition, handler); }

    @Override
    protected double adjustTick(double tick) {
        double now = animationSpeedModifier.apply(animatable);
        if (!shouldResetTick && now != before && now > 0) tickOffset = tick - before * Math.max(0, tick - tickOffset) / now;
        before = now;
        return super.adjustTick(tick);
    }
}
