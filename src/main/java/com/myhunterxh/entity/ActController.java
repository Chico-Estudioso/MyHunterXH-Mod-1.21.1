package com.myhunterxh.entity;

import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.Animation;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.keyframe.BoneAnimation;

/**
 * Los gestos de quien tiene su propio cuerpo. Van con la edad de la criatura, y no con el reloj de GeckoLib: así un aviso se estira o se encoge hasta acabar justo cuando cae el golpe
 * ({@link Act#at}), y un gesto con varios golpes los da en su tick. Al acabar vuelve a su sitio poco a poco. Con {@code visuals_3d} apagado, los de todos y como siempre.
 */
final class ActController extends ClockController<AbstractNenNpc> {

    /** Ticks que tarda en colocarse para un gesto, para el aviso de un ataque, y en volver a estar quieto: lo mismo que {@link StepController}. */
    private static final int LEAD = 2, WIND = 3;
    static final int BACK = 4;

    private final StepController steps;
    /** El que está haciendo, cómo se llama en el cuerpo que lleva y cuándo empezó. */
    @Nullable private Act act;
    private String clip = "";
    private RawAnimation raw = RawAnimation.begin();
    private int begun, lead;
    /** El que le acaban de pedir, y cuándo. */
    @Nullable private Act asked;
    private int since;
    private boolean back;

    ActController(AbstractNenNpc it, StepController steps) {
        super(it, "action", LEAD);
        this.steps = steps;
    }

    @Override
    public boolean tryTriggerAnimation(String wanted) {
        Act next = Act.read(wanted);
        boolean own = animatable.wearsOwn();
        if ((own ? next.own() : next.common()).isEmpty()) return false;
        if (!own && act != null && asked == null && next.common().equals(clip)) return true; // a medias del mismo: el cuerpo de todos no vuelve a empezar
        asked = next;
        since = animatable.tickCount;
        return true;
    }

    @Override
    protected PlayState choose(AnimationState<AbstractNenNpc> state, double now) {
        boolean own = animatable.wearsOwn();
        if (asked != null) {
            if (!own || !asked.own().equals("neutral")) begin(asked, own);
            else if (act != null) rest(true);
            asked = null;
        } else if (act != null && isOver(now)) rest(own);
        if (act != null) return state.setAndContinue(raw);
        // Ya está como lo tiene StepController, que ha vuelto a empezar a la vez: desde aquí sigue él.
        if (back && currentRawAnimation != raw && getAnimationState() == State.RUNNING) back = false;
        return back ? animatable.move(state) : PlayState.STOP;
    }

    private void begin(Act next, boolean own) {
        String was = act == null ? "" : clip;
        act = next;
        clip = own && lastModel != null && lastModel.getAnimation(animatable, next.own()) != null ? next.own() : next.common();
        begun = since;
        boolean follows = was.startsWith("wind_") && clip.startsWith("hit_" + was.substring(5)); // el golpe empieza donde acaba su aviso
        lead = !own ? LEAD : follows || isJustStarting ? 0 : clip.startsWith("hit_") ? 1 : next.beat() > 0 ? WIND : LEAD;
        raw = clip.startsWith("wind_") ? RawAnimation.begin().thenPlayAndHold(clip) : RawAnimation.begin().thenPlay(clip);
        back = false;
        transitionLength(lead);
        forceAnimationReset();
    }

    /** Se acabó. Si movía todo el cuerpo, vuelve a donde estaría quieto o andando; si era solo un brazo, las piernas ya van a lo suyo. */
    private void rest(boolean slowly) {
        back = slowly && act != null && isWhole();
        act = null;
        if (!back) return;
        transitionLength(BACK);
        steps.again();
    }

    private boolean isWhole() {
        if (currentAnimation == null) return false;
        for (BoneAnimation bone : currentAnimation.animation().boneAnimations()) if (bone.boneName().equals("right_leg")) return true;
        return false;
    }

    private boolean isOver(double now) {
        if (currentRawAnimation != raw) return false; // no ha empezado
        if (currentAnimation == null) return true; // ese cuerpo no lo tiene
        Animation it = currentAnimation.animation();
        boolean once = it.loopType() == Animation.LoopType.PLAY_ONCE && !clip.startsWith("wind_") || clip.equals("death"); // vencido, acaba de rodillas y ahí sigue
        return once && at(now) >= it.length();
    }

    private double at(double now) { return animatable.wearsOwn() ? act.at(now - begun, lead) : Math.max(0, now - begun - lead); }

    @Override
    protected double clock(double now) {
        if (act == null || currentAnimation == null || currentRawAnimation != raw) return Double.NaN;
        Animation it = currentAnimation.animation();
        double t = at(now);
        return it.loopType() == Animation.LoopType.LOOP && it.length() > 0 ? t % it.length() : Math.min(t, it.length());
    }
}
