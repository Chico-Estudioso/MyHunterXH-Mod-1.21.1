package com.myhunterxh.client.fusion;

import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/** Un cuerpo de Blockbench que no es una criatura del mundo: lo mueve quien lo dibuja, y lleva su propio reloj. */
final class Puppet implements GeoAnimatable {

    /** El nombre de sus archivos. */
    final String id;
    final int color;
    /** Lo transparente que es, de 0 a 1 (1, nada). */
    float alpha = 1;
    /** Ticks que lleva, con decimales. */
    double age;
    private RawAnimation now;
    private int blend;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this, false);

    Puppet(String id, int color) {
        this.id = id;
        this.color = color;
    }

    /** {@code blend}: los ticks que tarda en pasar de lo que hacía a esto. */
    Puppet play(RawAnimation what, int blend) {
        now = what;
        this.blend = blend;
        return this;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "all", 0, state -> {
            if (!state.isCurrentAnimation(now)) state.getController().transitionLength(blend);
            return state.setAndContinue(now);
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override
    public double getTick(Object self) { return age; }
}
