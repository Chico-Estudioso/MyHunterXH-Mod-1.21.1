package com.myhunterxh.hatsu.trick;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.entity.ConjuredEntity.Kind;
import com.myhunterxh.entity.ConjuredEntity.Script;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.form.Forms;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/**
 * Tinta viva: lo que se dibuja sale del papel. Un tigre que caza a quien miras, un pájaro que te lleva, tres ratones que encuentran a quien se esconde y lo
 * que haya dibujado cada cual, que se queda contigo y te defiende. Todo es tinta: el agua la borra y la lluvia la gasta al doble.
 */
public final class Ink {

    public static final String ID = "living_ink";

    /** Zarpazos que da el tigre, o golpes el dibujo, antes de quedarse sin tinta. */
    private static final int BLOWS = 5, REST = 16;
    private static final double TIGER_HEALTH = 16, MOUSE_HEALTH = 2, BIRD_HEALTH = 20;
    /** Lo que se aleja de ti el dibujo, a quién deja acercarse y lo que aguanta: en blanco y con el cuadro lleno. */
    private static final double GUARD = 9, THIN = 12, THICK = 40, QUICK = 1.7, SLOW = 0.9;
    private static final double FLIGHT = 0.65;

    private Ink() {}

    /** Null si ha salido; si no, por qué no. */
    @Nullable
    public static String cast(ServerPlayer p, float power) {
        TrickState state = NenCapabilityProvider.get(p).tricks();
        String why = switch (state.drawn()) {
            case TIGER -> tiger(p, power);
            case BIRD -> bird(p);
            case MICE -> mice(p);
            case SKETCH -> sketch(p, state.sketch(), power);
        };
        if (why == null) {
            HatsuLook.blow(p, ID).out(ConjuredEntity.fresh(p)).lasts(state.drawn() == Pick.Drawn.BIRD ? cfg().trickInkFlight.get() : cfg().trickInkTicks.get()).mode(state.drawn().ordinal()).send();
            p.displayClientMessage(state.drawn().label(), true);
            Tricks.sound(p, "item.ink_sac.use", 1.0F, 0.8F);
        }
        return why;
    }

    private static NenConfig cfg() { return NenConfig.COMMON; }

    @Nullable
    private static String tiger(ServerPlayer p, float power) {
        LivingEntity prey = Aim.target(p, 24);
        if (prey == null) return "target";
        float damage = cfg().trickInkTiger.get().floatValue() * power;
        ConjuredEntity.summon(p, Kind.TIGER, Tricks.beside(p, 35, 1.8, 0.9F, 1.1F), TIGER_HEALTH, cfg().trickInkTicks.get(), new Hunter(prey, damage, 1.9));
        return null;
    }

    /** Va a por uno hasta que cae o se le acaba la tinta. Salta el último trecho, y en ese salto es cuando se le puede esquivar. */
    private static final class Hunter implements Script {

        private final LivingEntity prey;
        private final float damage;
        private final double speed;
        private int rest, blows = BLOWS;

        private Hunter(LivingEntity prey, float damage, double speed) {
            this.prey = prey;
            this.damage = damage;
            this.speed = speed;
        }

        @Override
        public boolean tick(ConjuredEntity body, ServerPlayer owner) {
            if (!prey.isAlive() || prey.level() != body.level()) return false;
            body.runTo(prey, speed);
            if (rest > 0) rest--;
            if (rest == 0 && body.onGround() && !body.reaches(prey, 0.6) && body.distanceTo(prey) < 5) {
                Vec3 way = prey.position().subtract(body.position()).normalize();
                body.setDeltaMovement(way.x * 0.7, 0.35, way.z * 0.7);
            }
            if (rest > 0 || !body.reaches(prey, 0.6)) return true;
            rest = REST;
            if (body.strike(prey, ID, damage)) blows--;
            return blows > 0;
        }
    }

    /** Tres, cada uno a por el enemigo que tenga más cerca sin repetir. Al llegar lo dejan marcado para que se le vea a través de todo. */
    @Nullable
    private static String mice(ServerPlayer p) {
        List<LivingEntity> found = Aim.near(p, cfg().trickInkSense.get()).stream().filter(e -> Aim.hostile(e) && !Tricks.isHidden(e))
                .sorted(Comparator.comparingDouble(p::distanceToSqr)).limit(3).toList();
        if (found.isEmpty()) return "no_scent";
        int ticks = cfg().trickInkTicks.get();
        for (int i = 0; i < found.size(); i++) {
            LivingEntity prey = found.get(i);
            ConjuredEntity.summon(p, Kind.MOUSE, Tricks.beside(p, i * 40 - 40, 1, 0.4F, 0.4F), MOUSE_HEALTH, ticks, (body, owner) -> {
                if (!prey.isAlive() || prey.level() != body.level()) return false;
                body.runTo(prey, 2.2);
                if (body.tickCount % 10 == 0 && body.distanceTo(prey) < 3) prey.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
                return true;
            });
        }
        return null;
    }

    /** Se queda a tu lado y va a por quien se acerque. Cuanta más tinta lleva, más aguanta y más pega, pero más despacio va. */
    @Nullable
    private static String sketch(ServerPlayer p, byte[] drawing, float power) {
        int inked = Sketch.inked(drawing);
        if (inked < Sketch.LEAST) return "no_sketch";
        double full = inked / (double) Sketch.SIZE;
        float damage = (float) (cfg().trickInkSketch.get() * (1 + full)) * power;
        ConjuredEntity body = ConjuredEntity.summon(p, Kind.SKETCH, Tricks.beside(p, -35, 1.6, 0.9F, 1.2F), THIN + (THICK - THIN) * full, cfg().trickInkTicks.get(),
                new Guard(damage, QUICK + (SLOW - QUICK) * full));
        if (body != null) body.setSketch(drawing);
        return null;
    }

    private static final class Guard implements Script {

        private final float damage;
        private final double speed;
        private int rest, blows = BLOWS;

        private Guard(float damage, double speed) {
            this.damage = damage;
            this.speed = speed;
        }

        @Override
        public boolean tick(ConjuredEntity body, ServerPlayer owner) {
            if (rest > 0) rest--;
            LivingEntity foe = Aim.near(owner, GUARD).stream().filter(Aim::hostile).min(Comparator.comparingDouble(owner::distanceToSqr)).orElse(null);
            if (foe == null) {
                if (body.distanceTo(owner) > 3) body.runTo(owner, speed);
                else body.getNavigation().stop();
                return true;
            }
            body.runTo(foe, speed);
            if (rest > 0 || !body.reaches(foe, 0.6)) return true;
            rest = REST;
            if (body.strike(foe, ID, damage)) blows--;
            draw(body, foe, owner);
            return blows > 0;
        }
    }

    /** Quien iba a por el dueño se vuelve contra quien le acaba de dar. A un jefe no se le distrae. */
    static void draw(ConjuredEntity body, LivingEntity foe, ServerPlayer owner) {
        if (foe instanceof Mob mob && !Boss.is(mob) && (mob.getTarget() == null || mob.getTarget() == owner)) mob.setTarget(body);
    }

    /** Te sube y vuela hacia donde miras. Agacharse es bajarse, y desde el aire se cae despacio. */
    @Nullable
    private static String bird(ServerPlayer p) {
        if (p.isPassenger() || p.isVehicle() || Forms.isBusy(p) || Forms.isBarred(p) || Forms.isWall(p)) return "no_flight";
        ConjuredEntity body = ConjuredEntity.summon(p, Kind.BIRD, p.position(), BIRD_HEALTH, cfg().trickInkFlight.get(), new Script() {
            @Override
            public boolean tick(ConjuredEntity bird, ServerPlayer owner) {
                if (owner.getVehicle() != bird || Forms.isWall(owner) || bird.tickCount % 10 == 0 && Forms.isBarred(owner)) return false;
                Vec3 look = owner.getLookAngle();
                // Nunca baja en picado: al suelo se llega deslizándose.
                bird.fly(bird.getDeltaMovement().lerp(new Vec3(look.x, Math.max(-0.5, look.y), look.z).scale(FLIGHT), 0.2));
                owner.resetFallDistance();
                return true;
            }

            @Override
            public void gone(ConjuredEntity bird) { if (bird.getOwner() instanceof ServerPlayer owner) soften(owner); }
        });
        if (body != null) {
            body.setDeltaMovement(0, 0.5, 0);
            p.startRiding(body, true);
        }
        return null;
    }

    /** Baja despacio lo que le quede hasta el suelo. Se lo quita {@link TrickEvents} en cuanto lo pisa. */
    static void soften(ServerPlayer p) {
        p.resetFallDistance();
        if (!p.isAlive() || p.onGround() || p.isInWater() || p.hasEffect(MobEffects.SLOW_FALLING)) return;
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0, true, false, false));
        p.getPersistentData().putBoolean(FALLING, true);
    }

    static final String FALLING = "myhunterxh_cae_despacio";

    static void calm(ServerPlayer p) {
        if (!p.getPersistentData().getBoolean(FALLING) || !p.onGround() && !p.isInWater()) return;
        p.getPersistentData().remove(FALLING);
        p.removeEffect(MobEffects.SLOW_FALLING);
    }
}
