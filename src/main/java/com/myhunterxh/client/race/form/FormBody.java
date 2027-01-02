package com.myhunterxh.client.race.form;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.myhunterxh.client.fusion.Puppet;
import com.myhunterxh.client.fusion.PuppetRenderer;
import com.myhunterxh.client.race.form.FormLooks.Gesture;
import com.myhunterxh.network.FormLookPacket.Act;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.FormClip;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.model.GeoModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * El cuerpo de Blockbench de quien lleva otra forma. Elige él qué gesto toca, por cómo se mueve quien la lleva y por lo que avisa el servidor, y lleva
 * el reloj: andando, va más deprisa o más despacio para que los pies no patinen. Cómo es cada modelo: {@code docs/blockbench/FORMAS.md}.
 */
final class FormBody extends Puppet {

    /** Ticks sin tocar el suelo antes de contarlo como estar en el aire: un escalón no lo es. */
    private static final int GRACE = 3;
    /** Bloques por segundo desde los que se mueve, y desde los que sube. */
    private static final double MOVES = 0.4, RISES = 0.5;
    /** Lo más que se acelera o se frena un paso. */
    private static final float SLOW = 0.3F, FAST = 2.2F;
    /** Con cuáles mira de un lado a otro: en las demás, la cabeza ya la lleva la animación. */
    private static final Set<String> LOOKS = Set.of("idle", "stand", "hop", "walk", "run", "air");
    /** Las del cuervo y el murciélago con las alas abiertas. De abiertas a plegadas se pasa sin mezcla, o se verían los dos pares a medio tamaño. */
    private static final Set<String> OPEN = Set.of("fly", "glide", "flap");
    /** Lo que se dibuja del puño suelto. El primero es su centro. */
    private static final List<String> FIST = List.of("right_hand", "right_fist", "right_guard", "right_jet");

    final Form form;
    /** Los de la mitad de tamaño están hechos al doble, para que la textura tenga el doble de detalle. */
    private final float scale;
    private final Map<String, RawAnimation> clips = new HashMap<>();

    private double drawn;
    private FormClip clip;
    /** Cuándo empezó. */
    private double since;
    private boolean again;
    /** Lo que hace con la boca sin dejar lo demás: el graznido y el eco. */
    @Nullable private FormClip voice;
    private double spoke;
    private boolean loud;

    @Nullable private Gesture seen;
    private double flat, up;
    private boolean air, wet, fast, under, out;
    /** Cuándo pisó por última vez, cuándo dejó de pisar, cuándo volvió a pisar y cuándo se metió debajo del agua. */
    private double stood, took, landed = -100, dived;
    private float tilt, gaze, turn, nod;

    FormBody(Form form, Player p, double now) {
        super(form.model, 0xFFFFFF);
        this.form = form;
        this.scale = form.carries() ? 1 : 0.5F;
        drawn = since = stood = dived = now;
        wet = p.isInWater();
        set(FormClip.rest(form).name(), 0);
    }

    // ── Dibujarlo ─────────────────────────────────────────────────────────────

    /** {@code pose}: en sus pies, sin girar. */
    void draw(AbstractClientPlayer p, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Vec3 fist = form == Form.ARMAZON ? FormLooks.fist(p.getId(), partial) : null;
        out = fist != null;
        update(p, partial);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot)));
        if (Math.abs(tilt) > 0.1F) {
            float middle = form.size().height() / 2;
            pose.translate(0, middle, 0);
            pose.mulPose(Axis.XP.rotationDegrees(tilt));
            pose.translate(0, -middle, 0);
        }
        pose.scale(scale, scale, scale);
        PuppetRenderer.IT.whole(this, pose, buffers, light, LivingEntityRenderer.getOverlayCoords(p, 0), partial);
        pose.popPose();
        if (fist != null) fist(p, fist, partial, pose, buffers);
    }

    /** El puño, por libre: con los nudillos por delante, también cuando vuelve. */
    private void fist(AbstractClientPlayer p, Vec3 at, float partial, PoseStack pose, MultiBufferSource buffers) {
        Vec3 me = p.getPosition(partial), way = at.subtract(me.add(0, form.size().height() * 0.7, 0));
        double far = Math.max(way.length(), 0.01);
        pose.pushPose();
        pose.translate(at.x - me.x, at.y - me.y, at.z - me.z);
        pose.mulPose(Axis.YP.rotationDegrees((float) (180 + Math.toDegrees(Math.atan2(way.x, way.z)))));
        pose.mulPose(Axis.XP.rotationDegrees((float) (90 + Math.toDegrees(Math.asin(Mth.clamp(way.y / far, -1, 1))))));
        pose.scale(scale, scale, scale);
        PuppetRenderer.IT.only(this, FIST, pose, buffers, LevelRenderer.getLightColor(p.level(), BlockPos.containing(at)), partial);
        pose.popPose();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        if (form.flies()) controllers.add(new AnimationController<>(this, "voice", 0, state -> {
            if (voice == null) return PlayState.STOP;
            if (loud) state.getController().forceAnimationReset();
            loud = false;
            return state.setAndContinue(raw(voice));
        }));
    }

    @Override
    protected boolean restarts() {
        boolean was = again;
        again = false;
        return was;
    }

    /** La cabeza, hacia donde mira. El puño que va volando no está en el brazo. */
    @Override
    protected void pose(GeoModel<Puppet> model) {
        if (form == Form.ARMAZON) model.getBone("right_fist").ifPresent(b -> b.setHidden(out));
        if (gaze < 0.01F) return;
        List<String> neck = switch (form) {
            case ORCA -> List.of();
            case LOBO -> List.of("neck", "head");
            default -> List.of("head");
        };
        for (String name : neck) {
            model.getBone(name).ifPresent(b -> {
                b.setRotX(b.getRotX() + nod * gaze / neck.size());
                b.setRotY(b.getRotY() + turn * gaze / neck.size());
                b.resetStateChanges();
            });
        }
    }

    // ── Qué toca ──────────────────────────────────────────────────────────────

    private RawAnimation raw(FormClip what) {
        return clips.computeIfAbsent(what.name(), name -> what.loops() ? RawAnimation.begin().thenLoop(name) : RawAnimation.begin().thenPlayAndHold(name));
    }

    private void set(String name, int blend) {
        clip = FormClip.of(form, name);
        play(raw(clip), blend);
    }

    private void update(AbstractClientPlayer p, float partial) {
        double now = FormLooks.now(partial), passed = Mth.clamp(now - drawn, 0, 20);
        drawn = Math.max(drawn, now);
        sense(p, now);

        Gesture g = FormLooks.gesture(p);
        boolean fresh = g != seen;
        seen = g;
        float age = g == null ? 0 : FormLooks.age(g, partial);
        if (fresh && g != null && g.act() == Act.USE && form.flies()) {
            voice = FormClip.of(form, form == Form.CUERVO ? "caw" : "echo");
            spoke = now;
            loud = true;
        }
        if (voice != null && now - spoke >= voice.ticks()) voice = null;

        String next = pick(p, g == null ? null : g.act(), age, now), was = clip.name();
        boolean gesture = !FormClip.of(form, next).loops();
        if (!next.equals(was) || fresh && gesture) {
            set(next, blend(was, next));
            since = now;
            again = gesture;
        }
        this.age += passed * rate(p);

        float ease = 1 - (float) Math.exp(-0.25 * passed);
        gaze = Mth.lerp(ease, gaze, LOOKS.contains(next) ? 1 : 0);
        tilt = Mth.lerp(ease, tilt, lean());
        float body = Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot), head = Mth.rotLerp(partial, p.yHeadRotO, p.yHeadRot);
        turn = -Mth.clamp(Mth.wrapDegrees(head - body), -60, 60) * Mth.DEG_TO_RAD;
        nod = -Mth.clamp(p.getViewXRot(partial), -35, 35) * Mth.DEG_TO_RAD;
    }

    /** Cómo se mueve, mirando lo que ha avanzado en el último tick: de los demás no llega su velocidad. */
    private void sense(AbstractClientPlayer p, double now) {
        flat = Math.min(40, 20 * Math.hypot(p.getX() - p.xo, p.getZ() - p.zo));
        up = Mth.clamp(20 * (p.getY() - p.yo), -40, 40);
        wet = p.isInWater();
        if (p.onGround() || wet || p.isPassenger()) {
            if (air) landed = now;
            air = false;
            stood = now;
        } else if (!air && (now - stood >= GRACE || up > 2)) {
            air = true;
            took = stood;
        }
        if (!p.isUnderWater()) return;
        if (!under) dived = now;
        under = true;
    }

    private String pick(AbstractClientPlayer p, @Nullable Act act, float age, double now) {
        return switch (form) {
            case CUERVO -> crow(now);
            case MURCIELAGO -> air ? "fly" : now - landed < 8 && flat < 1 ? "land" : flat > MOVES ? "hop" : "stand";
            case ORCA -> orca(p, now);
            case LOBO -> wolf(p, act, age, now);
            case ARMAZON -> frame(act, age, now);
            case RAMPAGE -> rampage(p, act, age);
        };
    }

    /** Subiendo aletea; si no, planea. De planear a subir, un aletazo suelto primero. */
    private String crow(double now) {
        if (!air) return now - landed < 10 && flat < 1 ? "land" : flat > MOVES ? "hop" : "idle";
        String was = clip.name();
        if (was.equals("flap") && now - since < FormClip.of(form, "flap").ticks()) return "flap";
        return up <= RISES ? "glide" : was.equals("glide") ? "flap" : "fly";
    }

    private String orca(Player p, double now) {
        if (!wet) return !air ? "stranded" : now - took < FormClip.of(form, "leap").ticks() ? "leap" : "swim";
        double speed = Math.hypot(flat, up);
        if (clip.name().equals("blow") && now - since < FormClip.of(form, "blow").ticks()) return "blow";
        if (under && !p.isUnderWater()) { // sale a respirar
            under = false;
            if (now - dived > 40 && speed < 6) return "blow";
        }
        fast = speed > (fast ? 11 : 12.5);
        return fast ? "dash" : speed > 0.8 ? "swim" : "idle";
    }

    private String wolf(Player p, @Nullable Act act, float age, double now) {
        if (air) return "leap";
        if (now - landed < (flat > 3 ? 3 : 8) && landed - took > 6) return "land";
        if (act == Act.CHANGE && age < FormClip.of(form, "howl").ticks() && flat < MOVES && !wet) return "howl";
        return p.isShiftKeyDown() ? flat > 0.3 ? "sniff_walk" : "sniff" : legs(3.6);
    }

    private String frame(@Nullable Act act, float age, double now) {
        String does = act == null ? null : switch (act) {
            case STRIKE -> during("punch_left", age);
            case OTHER -> during("punch_right", age);
            case FIRST -> during("fist", age);
            case CATCH -> during("catch", age);
            case THIRD -> "shut";
            case FOURTH -> during("chest", age);
            // Se agacha y despega; arriba, las botas; y al caer, el puño por delante.
            case SECOND -> air ? "air" : now - landed < age - 6 ? during("slam", (float) (now - landed)) : age < 12 ? "launch" : null;
            default -> null;
        };
        return does != null ? does : air ? "air" : legs(2.9);
    }

    private String rampage(Player p, @Nullable Act act, float age) {
        String does = act == null ? null : switch (act) {
            case STRIKE -> during("claws", age);
            case FIRST -> during("grab", age);
            case THROW -> during("throw", age);
            case SECOND -> during("hook", age);
            case THIRD -> during("fan", age);
            case FOURTH -> during("bite", age);
            default -> null;
        };
        if (does != null) return does;
        boolean wall = air && up > -1 && !p.level().noCollision(p, p.getBoundingBox().inflate(0.1, 0, 0.1).move(0, 0.1, 0));
        return wall ? "climb" : legs(4.7);
    }

    @Nullable
    private String during(String name, float age) { return age < FormClip.of(form, name).ticks() ? name : null; }

    /** Andando o corriendo, según a lo que vaya. Con un poco de margen, para no cambiar a cada paso si va justo a esa. */
    private String legs(double most) {
        fast = flat > most * (fast ? 0.92 : 1.08);
        return flat <= MOVES ? "idle" : fast ? "run" : "walk";
    }

    private int blend(String was, String next) {
        if (form.flies() && (OPEN.contains(was) != OPEN.contains(next) || was.equals("land"))) return 0;
        return switch (next) {
            case "punch_left", "punch_right", "claws", "throw", "hook", "slam", "catch" -> 1;
            case "land" -> 0; // empieza donde acaba el salto
            default -> 3;
        };
    }

    /** A qué paso va el reloj. */
    private float rate(Player p) {
        if (clip.stride() <= 0) return 1;
        double speed = clip.name().equals("climb") ? Math.abs(up) : form == Form.ORCA ? Math.hypot(flat, up) : flat;
        return Mth.clamp((float) (speed / clip.pace() / p.getScale()), clip.name().equals("climb") ? 0.05F : SLOW, FAST);
    }

    /** Cuánto levanta el morro, en grados: el cuervo en el aire y la orca en el agua van hacia donde se mueven. El salto de la orca ya se inclina solo. */
    private float lean() {
        boolean dives = form == Form.CUERVO && air, swims = form == Form.ORCA && wet && Math.hypot(flat, up) > 0.8 && !clip.name().equals("blow");
        if (!dives && !swims) return 0;
        float way = (float) Math.toDegrees(Math.atan2(up, Math.max(flat, dives ? 4 : 0.1)));
        return dives ? Mth.clamp(way, -55, 35) : Mth.clamp(way, -75, 75);
    }
}
