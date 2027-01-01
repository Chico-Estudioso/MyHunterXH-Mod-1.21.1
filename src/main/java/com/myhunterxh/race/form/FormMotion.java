package com.myhunterxh.race.form;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Cómo se mueve quien va de viaje con otra forma. Es lo mismo en los dos lados, como el movimiento de siempre: en la partida lo lleva quien juega, y
 * en las pruebas, el servidor. Lo que corre cada una se lo dice el servidor ({@link FormState#speed}).
 */
public final class FormMotion {

    /** Lo que se frena el aire en cada tick, al caer. */
    private static final double DRAG = 0.98;
    /** Lo que se frena de lado en cada tick: en el aire, y de más en el primero, si se sale del suelo. */
    private static final double AIR = 0.91, FLOOR = 0.6 * AIR;
    /** Bloques por tick a los que se arrastra una orca en tierra. */
    private static final double CRAWL = 0.06;
    /** Agachado, las que vuelan bajan así de más rápido. */
    private static final double PLUNGE = 3.0;

    private FormMotion() {}

    /**
     * Un tick de moverse. False: no le toca y se mueve como siempre, sea porque está en su cuerpo o porque esa forma ahí no hace nada especial.
     *
     * @param input lo que pulsa: {@code x} de lado, {@code z} adelante
     */
    public static boolean travel(Player p, Vec3 input, boolean jumping) {
        INenCapability cap = NenCapabilityProvider.getOrNull(p);
        Form form = cap == null ? null : cap.form().worn();
        if (form == null || !form.travels || !p.isControlledByLocalInstance() || p.isPassenger() || p.isSpectator() || p.getAbilities().flying || p.isInLava()) return false;
        double top = cap.form().speed() * slowed(p);
        boolean done = switch (form) {
            case CUERVO, MURCIELAGO -> fly(p, form, input, jumping, top);
            case ORCA -> swim(p, input, jumping, top);
            case LOBO -> run(p, input, top);
            default -> false;
        };
        if (done) p.calculateEntityAnimation(false);
        return done;
    }

    /** Lo que frena con lentitud encima, igual que a cualquiera. */
    private static double slowed(Player p) {
        MobEffectInstance slow = p.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        return slow == null ? 1 : Math.max(0, 1 - 0.15 * (slow.getAmplifier() + 1));
    }

    /** Hacia dónde quiere ir, en el plano y como mucho de largo uno. */
    private static Vec3 wish(Player p, Vec3 input) {
        double yaw = Math.toRadians(p.getYRot()), sin = Math.sin(yaw), cos = Math.cos(yaw), x = input.x / 0.98, z = input.z / 0.98;
        Vec3 way = new Vec3(x * cos - z * sin, 0, z * cos + x * sin);
        return way.lengthSqr() > 1 ? way.normalize() : way;
    }

    // ── El cuervo y el murciélago ─────────────────────────────────────────────

    /** Con la tecla de saltar bate las alas y sube; sin ella planea y va bajando. Mirando hacia abajo, se lanza. En el suelo anda. */
    private static boolean fly(Player p, Form form, Vec3 input, boolean jumping, double top) {
        if (p.isInWater() || p.onGround() && !jumping) return false;
        NenConfig cfg = NenConfig.COMMON;
        boolean crow = form == Form.CUERVO;
        Vec3 wish = wish(p, input);
        double dive = !jumping && input.z > 0 ? Math.max(0, Math.sin(Math.toRadians(p.getXRot()))) : 0;
        double rise = (crow ? cfg.formCrowRise : cfg.formBatRise).get() / 20, sink = (crow ? cfg.formCrowSink : cfg.formBatSink).get() / 20;
        if (crow && p.level().isRainingAt(p.blockPosition())) rise *= cfg.formCrowRain.get();
        double up = jumping ? rise : -sink * (p.isShiftKeyDown() ? PLUNGE : 1) - top * dive;
        Vec3 flat = wish.scale(top * Math.sqrt(1 - dive * dive)), v = p.getDeltaMovement();
        double steer = wish.lengthSqr() > 0 ? 0.16 : 0.03;
        v = new Vec3(Mth.lerp(steer, v.x, flat.x), Mth.lerp(0.2, v.y, up), Mth.lerp(steer, v.z, flat.z));
        if (!Forms.isWall(p) && Forms.isWall(p, p.getX() + v.x * 2, p.getZ() + v.z * 2)) v = new Vec3(-v.x * 0.5, v.y, -v.z * 0.5); // las murallas no se cruzan por arriba
        p.setDeltaMovement(v);
        p.move(MoverType.SELF, crow ? v : v.add(shake(p, cfg.formBatShake.get() / 20)));
        p.resetFallDistance();
        return true;
    }

    /** Los bandazos del murciélago: a un lado y a otro, sin llevarlo a ninguna parte. */
    private static Vec3 shake(Player p, double most) {
        double t = p.tickCount, side = Math.sin(t * 0.9) * most, yaw = Math.toRadians(p.getYRot());
        return new Vec3(Math.cos(yaw) * side, Math.cos(t * 1.3) * most, Math.sin(yaw) * side);
    }

    // ── La orca ───────────────────────────────────────────────────────────────

    /** En el agua va hacia donde mira, también hacia arriba: con la carrera que lleve, salta fuera. En tierra apenas se arrastra. */
    private static boolean swim(Player p, Vec3 input, boolean jumping, double top) {
        Vec3 v = p.getDeltaMovement();
        if (!p.isInWater()) {
            Vec3 flat = wish(p, input).scale(p.onGround() ? CRAWL : top);
            double steer = p.onGround() ? 0.3 : 0.02;
            p.setDeltaMovement(Mth.lerp(steer, v.x, flat.x), v.y, Mth.lerp(steer, v.z, flat.z));
            fall(p);
            return true;
        }
        Vec3 side = Vec3.directionFromRotation(0, p.getYRot() - 90);
        Vec3 wish = p.getLookAngle().scale(input.z / 0.98).add(side.scale(input.x / 0.98)).add(0, jumping ? 1 : p.isShiftKeyDown() ? -1 : 0, 0);
        if (wish.lengthSqr() > 1) wish = wish.normalize();
        v = v.lerp(wish.scale(top), wish.lengthSqr() > 0 ? 0.18 : 0.06);
        if (p.getFluidHeight(FluidTags.WATER) < p.getBbHeight() * 0.6 && wish.y < 0.3) v = v.add(0, -0.04, 0); // no flota con medio cuerpo fuera
        p.setDeltaMovement(v);
        p.move(MoverType.SELF, v);
        p.resetFallDistance();
        return true;
    }

    // ── El lobo ───────────────────────────────────────────────────────────────

    /** Corre siempre, sin tener que esprintar. En el agua y en una escalera es como cualquiera. */
    private static boolean run(Player p, Vec3 input, double top) {
        if (p.isInWater() || p.onClimbable()) return false;
        Vec3 wish = wish(p, input), v = p.getDeltaMovement();
        double steer = p.onGround() ? 0.35 : wish.lengthSqr() > 0 ? 0.12 : 0.02;
        p.setDeltaMovement(Mth.lerp(steer, v.x, wish.x * top), v.y, Mth.lerp(steer, v.z, wish.z * top));
        fall(p);
        return true;
    }

    /** Se mueve con la velocidad que lleva y cae, como cualquiera. */
    private static void fall(Player p) {
        p.move(MoverType.SELF, p.getDeltaMovement());
        Vec3 v = p.getDeltaMovement();
        double pull = v.y <= 0 && p.hasEffect(MobEffects.SLOW_FALLING) ? Math.min(0.01, p.getGravity()) : p.getGravity();
        p.setDeltaMovement(v.x, (v.y - pull) * DRAG, v.z);
    }

    /**
     * Con qué velocidad hay que salir para caer en ese sitio, subiendo {@code least} bloques como poco. Cuenta el roce del aire y, si sale del
     * suelo, el del primer paso.
     */
    public static Vec3 leapTo(LivingEntity e, Vec3 to, double least) {
        double gravity = e.getGravity(), rise = to.y - e.getY(), up = jumpFor(Math.max(least, rise + 1.2), gravity);
        int n = 0;
        double y = 0;
        for (double u = up; (u > 0 || y > rise) && n < 80; u = (u - gravity) * DRAG, n++) y += u;
        double slid = e.onGround() ? 1 + FLOOR * (1 - Math.pow(AIR, n - 1)) / (1 - AIR) : (1 - Math.pow(AIR, n)) / (1 - AIR);
        return new Vec3((to.x - e.getX()) / slid, up, (to.z - e.getZ()) / slid);
    }

    /** Con qué impulso hay que salir del suelo para subir esos bloques. */
    public static double jumpFor(double blocks, double gravity) {
        for (double v = 0; v < 4; v += 0.005) {
            double y = 0;
            for (double u = v; u > 0; u = (u - gravity) * DRAG) y += u;
            if (y >= blocks) return v;
        }
        return 4;
    }
}
