package com.myhunterxh.client.aura;

import com.myhunterxh.client.aura.AuraPainter.Focus;
import com.myhunterxh.client.aura.AuraPainter.Shape;
import com.myhunterxh.client.hatsu.HatsuFx;
import com.myhunterxh.client.pose.CastPoses;
import com.myhunterxh.client.render.hatsu.HatsuRenderer;
import com.myhunterxh.hatsu.CastFocus;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.CastPosePacket.Phase;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** El aura de alguien: en qué técnica está, cuánto hace que cambió y qué forma le toca en cada salto. Doce por segundo, como en el anime. */
final class AuraBody {

    private static final Focus[] NOWHERE = {};
    /** Lo que tarda en pasar de una técnica a otra, en saltos. */
    private static final float CHANGE = 4;
    /** Lo que se queda el Ryu en el brazo después de pegar. */
    private static final int HELD = 8;
    private static final int LONG_AGO = 10_000;

    final int seed;
    /** Donde se pinta: solo mientras hay algo que ver. */
    private AuraSheet sheet;
    /** La onda del suelo: solo mientras dura. */
    AuraSheet ground;

    /** Lo que toca pintar en este salto. */
    Shape shape = Shape.NONE;
    Focus[] focus = NOWHERE;
    /** Lo que brilla: con poca aura parpadea. */
    float alpha = 1;
    /** Cuánto se ha echado hacia atrás, en bloques, y hasta dónde puede acercarse a la cámara la lámina de delante. */
    double leanX, leanZ;
    double room;
    /** El salto en el que se encendió el Ren, y dónde: de ahí salen la onda y las piedras. */
    int lit = -LONG_AGO;
    Vec3 litAt;
    BlockState litOn;

    /** La lleva un Hatsu con aspecto propio: hacia dónde mira su dibujo, en radianes, y lo que abulta lo que hay donde se junta, en bloques. */
    boolean led;
    double yaw, bulk;

    int beat = Integer.MIN_VALUE;
    int seen;

    private NenTechnique was;
    private boolean fist, burst;
    private Shape from = Shape.NONE, calm = Shape.NONE;
    private int changed, struck = -LONG_AGO;
    private boolean struckRight;

    AuraBody(int entityId) { seed = entityId * 7919 % 10_007; }

    AuraSheet sheet() {
        if (sheet == null) sheet = AuraSheet.take();
        return sheet;
    }

    /** Apagada del todo: ya se ha recogido y no queda nada que pintar. */
    boolean isGone() { return was == NenTechnique.ZETSU && !fist && beat - changed > Shape.GATHER; }

    void free() {
        if (sheet != null) sheet.free();
        sheet = null;
        if (ground != null) ground.free();
        ground = null;
    }

    boolean isLit() { return was == NenTechnique.REN && !fist; }

    /**
     * @param left la que le queda, de 0 a 1: con 1 no se nota
     * @param size lo grande que se dibuja
     */
    void step(int beat, LivingEntity e, INenCapability cap, Limbs limbs, float left, float partial, float size) {
        this.beat = beat;
        boolean on = cap.isNenUnlocked() && cap.isNenActivated();
        NenTechnique now = on ? cap.getActiveTechnique() : NenTechnique.ZETSU;
        boolean armed = cap.isNenUnlocked() && e instanceof Player p && CastPoses.isArmed(p);
        if (now != was || armed != fist) {
            // Un enemigo revienta solo la primera vez; quien se acaba de ver ya lo llevaba puesto.
            if (now == NenTechnique.REN && now != was) lit = was != null && !(burst && !(e instanceof Player)) ? beat : beat - LONG_AGO;
            burst |= lit == beat;
            litAt = null;
            from = calm;
            changed = was == null ? beat - LONG_AGO : beat;
            was = now;
            fist = armed;
        }
        int age = beat - changed;
        focus = NOWHERE;
        if (now == NenTechnique.ZETSU) shape = Shape.gather(from, age);
        else if (fist) shape = limbs == null ? Shape.NONE : Shape.KO;
        else if (now == NenTechnique.REN && beat - lit <= Shape.BURST) shape = Shape.burst(beat - lit);
        else shape = Shape.mix(from, steady(now), (age + 1) / CHANGE);
        calm = fist ? Shape.NONE : shape;

        if (fist && limbs != null) focus = new Focus[] {limbs.arm(isRight(e)).sized(0.27F * Math.min(1, (age + 1) / 3.0F))};
        led = !fist && now != NenTechnique.ZETSU && e instanceof Player p && HatsuRenderer.isShowing(p);
        bulk = 0;
        if (led) lead((Player) e, partial, size);
        else if (!shape.bare() && now != NenTechnique.ZETSU) {
            if (now == NenTechnique.RYU) spread(e, limbs);
            if (e instanceof Player p) cast(p, limbs, partial);
        }
        alpha = 1;
        if (left < 1 && !shape.bare()) {
            shape = shape.weak(left);
            if (AuraPainter.rnd(seed + 77, beat) < 0.45F * (1 - left)) alpha = 0.35F;
        }
        Pose pose = e.getPose();
        if (pose == Pose.SWIMMING || pose == Pose.FALL_FLYING || pose == Pose.SPIN_ATTACK || pose == Pose.SLEEPING) {
            shape = shape.lying();
            focus = NOWHERE;
        }
        if (!(e instanceof Player)) shape = shape.girth(e.getBbWidth() / e.getBbHeight() * 3.0F);
        lean(e);
    }

    private static Shape steady(NenTechnique t) {
        return switch (t) {
            case TEN -> Shape.TEN;
            case REN -> Shape.REN;
            case KEN -> Shape.KEN;
            case RYU -> Shape.RYU;
            default -> Shape.LOOSE;
        };
    }

    private static boolean isRight(LivingEntity e) { return e.getMainArm() == HumanoidArm.RIGHT; }

    /** El Ryu corre a donde hace falta: al brazo que pega, a las piernas si corre o salta, y si no, repartida. */
    private void spread(LivingEntity e, Limbs limbs) {
        if (limbs == null) return;
        if (e.swinging) {
            struck = beat;
            struckRight = isRight(e) == (e.swingingArm != InteractionHand.OFF_HAND);
        }
        int ago = beat - struck;
        if (ago < HELD + 3) focus = new Focus[] {limbs.arm(struckRight).sized(0.40F * Math.min(1, (HELD + 3 - ago) / 3.0F))};
        else if (e.isSprinting() || !e.onGround() && !e.isPassenger()) focus = new Focus[] {limbs.rightLeg().sized(0.28F), limbs.leftLeg().sized(0.28F)};
        else focus = new Focus[] {limbs.arm(isRight(e)).sized(0.12F)};
    }

    /** Cargando un Hatsu crece y tira hacia donde se junta la energía; al soltarlo da un último golpe hacia fuera. */
    private void cast(Player p, Limbs limbs, float partial) {
        CastPoses.Frame f = CastPoses.frame(p, partial);
        if (f == null) return;
        if (f.phase() == Phase.CHARGE || f.phase() == Phase.CHANNEL) {
            shape = shape.charge(f.energy(), f.sinceFull() < 0 ? -1 : f.sinceFull() * AuraPainter.BEATS / 20.0F);
            if (limbs != null) focus = held(f.focus(), limbs, isRight(p), 0.16F + 0.22F * f.energy());
        } else if (f.phase() == Phase.RELEASE && !f.focus().isQuick() && f.flash() > 0 && beat - lit > Shape.BURST) {
            shape = Shape.mix(shape, Shape.burst(4), 0.7F * f.flash());
        }
    }

    /** Lo que diga el Hatsu. */
    private void lead(Player p, float partial, float size) {
        HatsuFx.Look look = HatsuRenderer.aura(p, shape, partial);
        yaw = HatsuRenderer.yaw(p);
        if (look == null) {
            shape = Shape.NONE;
            return;
        }
        shape = look.shape();
        bulk = look.bulk();
        focus = new Focus[look.focus().length];
        for (int i = 0; i < focus.length; i++) {
            Focus f = look.focus()[i];
            focus[i] = new Focus(f.x0() / size, f.y0() / size, f.z0() / size, f.x1() / size, f.y1() / size, f.z1() / size, f.size() / size);
        }
    }

    private static Focus[] held(CastFocus at, Limbs limbs, boolean right, float size) {
        return switch (at) {
            case BODY, HOWL, REVIVE -> NOWHERE;
            case PALMS, CLASP -> new Focus[] {limbs.right().with(limbs.left()).sized(size)};
            case LEAP, STRINGS, RAISE, GUARD -> new Focus[] {limbs.right().sized(size * 0.8F), limbs.left().sized(size * 0.8F)};
            default -> new Focus[] {limbs.arm(right).sized(size)};
        };
    }

    /** Al correr se echa hacia atrás. */
    private void lean(LivingEntity e) {
        double x = -(e.getX() - e.xo) * 2.8, z = -(e.getZ() - e.zo) * 2.8, far = Math.hypot(x, z), most = 1.15 / Math.max(1.15, far);
        leanX = Mth.lerp(0.4, leanX, x * most);
        leanZ = Mth.lerp(0.4, leanZ, z * most);
    }
}
