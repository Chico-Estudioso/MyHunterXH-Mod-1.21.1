package com.myhunterxh.race.form.kit;

import com.myhunterxh.fusion.Brawl;
import com.myhunterxh.fusion.Job;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.network.FormLookPacket.Act;
import com.myhunterxh.race.form.FormKit;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.form.Shift;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * El caníbal con los seis mollogones fuera: agarra y lanza, se engancha a las paredes, barre alrededor y muerde. Cada enemigo que tumba le da más
 * tiempo y, al acabarse, tiene hambre. Trepar, trepa como con los mollogones de siempre: {@code HungerLimbs}.
 */
public final class Rampage extends FormKit {

    public static final int GRAB = 0, HOOK = 1, FAN = 2, BITE = 3;

    // Los tiempos de sus gestos, en ticks: son los del modelo, así que no se ajustan desde fuera.
    private static final int CLAW_LANDS = 5, OTHER_SIDE = 3, GRABS = 6, THROWS = 18, HOOKS = 4, SWEEPS = 9, BITES = 8;
    /** Ticks entre dos clics: uno menos de tres veces lo que tarda la pantalla en repetirlo. */
    private static final int GAP = 11;

    private static final double PULL = 1.4, HURL = 1.7, WALL = 1.7;
    /** Lo que aguanta tirando antes de soltarse. */
    private static final int PATIENCE = 30;

    private int ready;
    /** Hasta cuándo le vale el segundo enganche, o 0 si no tiene ninguno a medias. */
    private int again;
    @Nullable private Job hauling;

    public Rampage(Shift s) { super(s); }

    private static double hit(int which) { return cfg().formRampageDamage[which].get(); }

    private Vec3 back() { return p.position().add(0, p.getBbHeight() * 0.75, 0); }

    // ── El clic ───────────────────────────────────────────────────────────────

    @Override
    protected void strike() {
        if (s.age() < ready) return;
        ready = s.age() + GAP;
        s.show(Act.STRIKE);
        s.after(CLAW_LANDS, () -> {
            LivingEntity first = s.someone(cfg().formRampageReach.get());
            claw(first);
            s.after(OTHER_SIDE, () -> claw(another(first)));
        });
    }

    /** El segundo busca a otro. Si no hay más que uno, se lleva los dos. */
    @Nullable
    private LivingEntity another(@Nullable LivingEntity first) {
        double reach = cfg().formRampageReach.get();
        for (LivingEntity e : s.cone(reach, 75)) if (e != first && Aim.hostile(e)) return e;
        return first != null && first.isAlive() && first.distanceTo(p) <= reach + 1 ? first : null;
    }

    private void claw(@Nullable LivingEntity e) {
        s.sound("entity.player.attack.sweep", 0.7F, 0.6F);
        if (e == null) return;
        s.strike(e, hit(0));
        s.line(back(), e.getBoundingBox().getCenter(), 0.3F);
    }

    // ── Las casillas ──────────────────────────────────────────────────────────

    @Override
    protected boolean press(int slot) {
        return switch (slot) {
            case GRAB -> grab();
            case HOOK -> hook();
            case FAN -> fan();
            case BITE -> bite();
            default -> false;
        };
    }

    // ── 1 · Agarrar ───────────────────────────────────────────────────────────

    private boolean grab() {
        LivingEntity e = s.someone(cfg().formGrabRange.get());
        if (e == null) {
            Forms.say(p, "nobody");
            return false;
        }
        s.show(Act.FIRST);
        ready = s.age() + THROWS + 2;
        s.sound("entity.slime.attack", 1.0F, 0.6F);
        s.after(GRABS, () -> {
            s.line(back(), e.getBoundingBox().getCenter(), 0.5F);
            if (Brawl.isLight(e)) carry(e);
            else haul(() -> e.getBoundingBox().getCenter(), 1.8 + e.getBbWidth() / 2, e, () -> {
                s.show(Act.THROW);
                s.hurt(e, hit(1));
                s.wave(e.getBoundingBox().getCenter(), 2.0F);
            });
        });
        return true;
    }

    /** Lo lleva delante hasta que toca, y entonces lo lanza hacia donde mira. */
    private void carry(LivingEntity e) {
        s.run(t -> {
            if (!e.isAlive()) return false;
            if (t < THROWS - GRABS) {
                s.clutch(e, t + 1);
                return true;
            }
            s.show(Act.THROW);
            s.hurl(e, look().scale(HURL).add(0, 0.15, 0), hit(1));
            return false;
        });
    }

    /** Tira de sí mismo hasta ese sitio. Si ya tiraba hacia otro, lo suelta. */
    private void haul(Supplier<Vec3> to, double stop, @Nullable LivingEntity who, Runnable there) {
        if (hauling != null) s.stop(hauling);
        hauling = t -> {
            Vec3 way = to.get().subtract(p.getBoundingBox().getCenter());
            double far = way.length();
            if (far <= stop) {
                there.run();
                return false;
            }
            if (t >= PATIENCE || who != null && !who.isAlive()) return false;
            if (t % 2 == 0) s.line(back(), to.get(), 0.25F);
            s.launch(way.scale(Math.min(PULL, (far - stop) * 0.6 + 0.2) / far));
            return true;
        };
        s.run(hauling);
    }

    // ── 2 · Engancharse ───────────────────────────────────────────────────────

    /** A una pared, a un techo o a una cornisa; al suelo que pisa, no. La casilla no se gasta hasta el segundo, o hasta que se le pasa. */
    private boolean hook() {
        Vec3 eye = p.getEyePosition();
        BlockHitResult hit = level().clip(new ClipContext(eye, eye.add(look().scale(cfg().formHookRange.get())), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 at = hit.getLocation();
        if (hit.getType() == HitResult.Type.MISS || hit.getDirection() == Direction.UP && at.y < eye.y) {
            Forms.say(p, "hook");
            return false;
        }
        s.show(Act.SECOND);
        s.sound("entity.slime.jump", 1.0F, 0.6F);
        s.after(HOOKS, () -> haul(() -> at, WALL, null, () -> {
            s.sparks(at, 8, 0.3);
            s.sound("entity.slime.squish", at, 1.0F, 0.7F);
            // Un último tirón hacia arriba, para subirse a la cornisa y no quedarse debajo. De un techo, no.
            if (hit.getDirection() == Direction.DOWN) return;
            Vec3 in = at.subtract(p.position()).multiply(1, 0, 1).normalize().scale(0.3);
            s.launch(new Vec3(in.x, 0.5, in.z));
        }));
        boolean second = again > 0;
        again = second ? 0 : s.age() + window();
        return second;
    }

    private static int window() { return 20 * cfg().formHookAgain.get(); }

    /** Lo que le queda para el segundo. */
    @Override
    protected float open(int slot) { return slot == HOOK && again > 0 ? Math.max(0, (float) (again - s.age()) / Math.max(1, window())) : 0; }

    @Override
    protected void tick() {
        if (again == 0) return;
        if (s.age() < again) {
            if (s.age() % 5 == 0) s.refresh();
            return;
        }
        again = 0;
        s.rest(HOOK, cfg().formRampageRest[HOOK].get());
    }

    // ── 3 · Abanico ───────────────────────────────────────────────────────────

    private boolean fan() {
        s.show(Act.THIRD);
        ready = s.age() + SWEEPS + 4;
        s.sound("entity.ravager.attack", 1.0F, 0.7F);
        s.after(SWEEPS, () -> {
            double radius = cfg().formFanRadius.get();
            Vec3 at = p.position().add(0, p.getBbHeight() / 2, 0);
            for (LivingEntity e : s.near(at, radius)) {
                if (!p.hasLineOfSight(e)) continue;
                s.hurt(e, hit(2));
                s.pushFrom(e, p.position(), 0.9, 0.35);
            }
            for (int i = 0; i < 6; i++) {
                double a = Math.PI / 3 * i;
                s.show(ParticleTypes.SWEEP_ATTACK, at.add(Math.cos(a) * radius * 0.6, 0, Math.sin(a) * radius * 0.6), 1, 0, 0);
            }
            s.ring(p.position(), radius, 24, 0.5F);
            s.sound("entity.player.attack.sweep", 1.0F, 0.5F);
        });
        return true;
    }

    // ── 4 · Atracón ───────────────────────────────────────────────────────────

    private boolean bite() {
        LivingEntity e = s.someone(cfg().formBiteRange.get());
        if (e == null) {
            Forms.say(p, "nobody");
            return false;
        }
        s.show(Act.FOURTH);
        ready = s.age() + BITES + 4;
        s.sound("entity.ravager.roar", 0.6F, 1.3F);
        s.after(BITES, () -> {
            if (!e.isAlive() || e.distanceTo(p) > cfg().formBiteRange.get() + 1.5) return;
            boolean weak = e.getHealth() < e.getMaxHealth() * cfg().formBiteLow.get();
            s.hurt(e, hit(3));
            s.sound("entity.phantom.bite", 1.0F, 0.6F);
            s.wave(e.getBoundingBox().getCenter(), 1.6F);
            if (!weak || !Aim.hostile(e)) return;
            p.heal((float) (p.getMaxHealth() * cfg().formBiteHeal.get()));
            more(cfg().formBiteSeconds.get());
            s.sound("entity.player.burp", 0.8F, 0.6F);
        });
        return true;
    }

    // ── El tiempo ─────────────────────────────────────────────────────────────

    private void more(int seconds) { s.gain(20 * seconds, 20 * cfg().formMost.get()); }

    /** Solo lo que peleaba: el ganado no le alarga nada. */
    @Override
    protected void felled(LivingEntity target) { if (Aim.hostile(target)) more(cfg().formKill.get()); }

    /** Se queda con hambre, le quedase la comida que le quedase. */
    @Override
    protected void end() {
        int most = cfg().formRampageHunger.get();
        p.getFoodData().setFoodLevel(Math.min(p.getFoodData().getFoodLevel(), most));
        p.getFoodData().setSaturation(0);
    }
}
