package com.myhunterxh.hunt.alpha;

import com.myhunterxh.entity.ClockController;
import com.myhunterxh.entity.Gestures;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * Mueve a una alfa: los golpes, con el reloj del combate; andando, con lo que lleva andado, y así no patina; lo demás, a su paso. Un golpe se deja a medias si ya lo ha dado y echa a
 * correr.
 */
final class AlphaController extends ClockController<AlphaEntity> {

    /** Lo que tarda en pasar de un paso a otro, o en volver a lo suyo. */
    private static final int SETTLE = 5;
    /** Lo que tarda en caer: lo mismo que Minecraft en quitarla de en medio. */
    private static final int FALL = 20;

    private String clip = "";
    private int begun, over = Integer.MIN_VALUE;
    private RawAnimation now = RawAnimation.begin().thenLoop("idle");
    /** Lo que llevaba andado al dar el primer paso. */
    private double from = Double.NaN;

    AlphaController(AlphaEntity it) { super(it, "body", SETTLE); }

    @Override
    protected PlayState choose(AnimationState<AlphaEntity> state, double time) {
        AlphaEntity it = state.getAnimatable();
        if (it.laid) return PlayState.STOP; // un cuerpo tumbado: lo coloca quien lo dibuja
        String gesture = gesture(it, time), want = it.isDeadOrDying() ? "death" : gesture != null ? gesture : it.isResting() ? "rest" : it.gait();
        boolean again = want.equals(gesture) && begun != it.begun();
        if (!want.equals(clip) || again) {
            clip = want;
            begun = it.begun();
            from = Double.NaN;
            boolean once = want.equals(gesture) || want.equals("death");
            now = once ? RawAnimation.begin().thenPlayAndHold(want) : RawAnimation.begin().thenLoop(want);
            transitionLength(once ? Gestures.BLEND : SETTLE);
            forceAnimationReset();
        }
        return state.setAndContinue(now);
    }

    /** El que le toca, si no lo ha acabado ya. */
    @Nullable
    private String gesture(AlphaEntity it, double time) {
        String want = it.gesture();
        if (want == null || over == it.begun()) return null;
        if (!want.equals(clip) || begun != it.begun() || currentAnimation == null || !currentAnimation.animation().name().equals(want) || it.at(time) < currentAnimation.animation().length()) return want;
        over = begun;
        return null;
    }

    @Override
    protected double clock(double time) {
        if (currentAnimation == null) return Double.NaN;
        float partial = (float) (time - animatable.tickCount);
        switch (clip) {
            case "death" -> { return Gestures.at(FALL, 0, FALL, animatable.deathTime + partial); }
            case "walk", "run" -> {
                double gone = animatable.gone(partial);
                if (Double.isNaN(from)) from = gone;
                double turns = (gone - from) / animatable.form.stride(clip.equals("run"));
                return (turns - Math.floor(turns)) * currentAnimation.animation().length();
            }
            default -> { return clip.equals(animatable.gesture()) ? animatable.at(time) : Double.NaN; }
        }
    }
}
