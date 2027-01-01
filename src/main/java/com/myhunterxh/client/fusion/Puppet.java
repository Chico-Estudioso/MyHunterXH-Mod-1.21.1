package com.myhunterxh.client.fusion;

import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Un cuerpo de Blockbench que no es una criatura del mundo: lo mueve quien lo dibuja, y lleva su propio reloj. Quien necesite algo más que una
 * animación detrás de otra, hereda de él, como los cuerpos de las formas de raza.
 */
public class Puppet implements GeoAnimatable {

    /** El nombre de sus archivos. */
    final String id;
    final int color;
    /** Lo transparente que es, de 0 a 1 (1, nada). */
    float alpha = 1;
    /** Ticks que lleva, con decimales. */
    protected double age;
    private RawAnimation now;
    private int blend;
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this, false);

    protected Puppet(String id, int color) {
        this.id = id;
        this.color = color;
    }

    /** {@code blend}: los ticks que tarda en pasar de lo que hacía a esto. */
    protected final Puppet play(RawAnimation what, int blend) {
        now = what;
        this.blend = blend;
        return this;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "all", 0, state -> {
            boolean again = restarts();
            if (again || !state.isCurrentAnimation(now)) state.getController().transitionLength(blend);
            if (again) state.getController().forceAnimationReset();
            return state.setAndContinue(now);
        }));
    }

    /** ¿Hay que empezar desde el principio, aunque sea la misma de antes? Se pregunta una vez por cada vez que se dibuja. */
    protected boolean restarts() { return false; }

    /** Después de colocar los huesos y antes de dibujarlos: para girar una cabeza o esconder algo. */
    protected void pose(GeoModel<Puppet> model) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override
    public double getTick(Object self) { return age; }
}
