package com.myhunterxh.race.form.kit;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.fusion.Brawl;
import com.myhunterxh.fusion.Job;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.network.FormFistPacket;
import com.myhunterxh.network.FormLookPacket.Act;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.form.FormKit;
import com.myhunterxh.race.form.FormMotion;
import com.myhunterxh.race.form.Shift;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** El autómata de casi tres bloques: nadie lo empuja, llega lejos con los puños, salta con propulsores, se cierra y pega con el núcleo. */
public final class Armazon extends FormKit {

    public static final int FIST = 0, LEAP = 1, SHUT = 2, CHEST = 3;
    private static final ResourceLocation ID = MyHunterXH.id("form_frame");

    // Los tiempos de sus gestos, en ticks: son los del modelo, así que no se ajustan desde fuera.
    private static final int PUNCH_LANDS = 5, FIST_LEAVES = 7, LIFTS = 6, OPENS = 12, CLOSES = 32, BEAM_EVERY = 2;
    /** Ticks entre dos puñetazos. Los pide la pantalla cada cuatro: uno menos, para que el que toca no llegue siempre tarde. */
    private static final int GAP = 11;

    private static final double FIST_SPEED = 1.2, FIST_WIDE = 0.9, PUNCH_WIDE = 0.5, BEAM_WIDE = 0.6, STEP = 0.5;
    /** Lo que sube como poco al saltar con los propulsores, y lo que se queda clavado quien estaba debajo. */
    private static final double HOP = 2.5;
    private static final int FLOORED = 15;

    private int ready;
    private boolean left;

    public Armazon(Shift s) { super(s); }

    @Override
    protected void begin() {
        set(Attributes.KNOCKBACK_RESISTANCE, 1, Operation.ADD_VALUE);
        set(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1, Operation.ADD_VALUE);
        set(Attributes.STEP_HEIGHT, STEP, Operation.ADD_VALUE);
    }

    @Override
    protected void end() {
        for (Holder<Attribute> what : List.of(Attributes.KNOCKBACK_RESISTANCE, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, Attributes.STEP_HEIGHT)) set(what, 0, Operation.ADD_VALUE);
        still(0);
    }

    private void set(Holder<Attribute> what, double amount, Operation how) { Races.set(p, what, ID, amount, how); }

    /** Cuánto pierde de andar y de saltar: 1 lo deja quieto, 0 lo suelta. */
    private void still(double part) {
        set(Attributes.MOVEMENT_SPEED, -part, Operation.ADD_MULTIPLIED_TOTAL);
        set(Attributes.JUMP_STRENGTH, -part, Operation.ADD_MULTIPLIED_TOTAL);
    }

    private static double hit(int which) { return cfg().formFrameDamage[which].get(); }

    /** El hombro del que sale el puño que toca. */
    private Vec3 shoulder(boolean left) {
        Vec3 side = ahead().cross(new Vec3(0, 1, 0)).scale(left ? -0.8 : 0.8);
        return p.position().add(0, p.getBbHeight() * 0.7, 0).add(side);
    }

    // ── El clic ───────────────────────────────────────────────────────────────

    @Override
    protected void strike() {
        if (s.age() < ready) return;
        ready = s.age() + GAP;
        left = !left;
        boolean hand = left;
        s.show(hand ? Act.STRIKE : Act.OTHER);
        s.after(PUNCH_LANDS, () -> punch(hand));
    }

    /** Un puñetazo largo: le da a todos los que pille en fila. */
    private void punch(boolean hand) {
        // Mira por encima de casi todos: el puño baja él solo hacia quien tenga delante.
        double reach = cfg().formFrameReach.get();
        LivingEntity aim = s.someone(reach);
        Vec3 eye = p.getEyePosition(), to = aim == null ? look() : aim.getBoundingBox().getCenter().subtract(eye).normalize(), end = wall(eye, eye.add(to.scale(reach)));
        List<LivingEntity> row = Aim.row(p, end, PUNCH_WIDE);
        for (LivingEntity e : row) {
            s.strike(e, hit(0));
            s.pushFrom(e, p.position(), 0.35, 0.1);
        }
        s.line(shoulder(hand), end, 0.3F);
        if (!row.isEmpty()) s.wave(row.getFirst().getBoundingBox().getCenter(), 1.4F);
        s.sound("entity.iron_golem.attack", 0.8F, 0.8F);
    }

    /** Hasta dónde llega sin atravesar una pared. */
    private Vec3 wall(Vec3 from, Vec3 to) { return level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation(); }

    // ── Las casillas ──────────────────────────────────────────────────────────

    @Override
    protected boolean press(int slot) {
        switch (slot) {
            case FIST -> {
                s.show(Act.FIRST);
                s.after(FIST_LEAVES, () -> s.run(new Flight(shoulder(false))));
                s.sound("block.piston.extend", 1.0F, 0.6F);
            }
            case LEAP -> {
                s.show(Act.SECOND);
                ready = s.age() + LIFTS + GAP;
                s.after(LIFTS, this::lift);
                s.sound("block.beacon.power_select", 0.8F, 1.6F);
            }
            case CHEST -> open();
            default -> { return false; }
        }
        return true;
    }

    // ── 1 · Puño suelto ───────────────────────────────────────────────────────

    /** El puño, por libre. Da al primero que encuentra, lo agarra si puede con él, y vuelve; de vuelta les da también a los que estén en medio. */
    private final class Flight implements Job {
        private final Vec3 heading;
        private final Set<LivingEntity> done = new HashSet<>();
        private Vec3 at;
        private boolean back;
        @Nullable private LivingEntity caught;

        Flight(Vec3 from) {
            this.at = from;
            this.heading = Aim.point(p, cfg().formFistRange.get()).subtract(from).normalize();
            s.sound("item.trident.throw", 1.0F, 0.6F);
        }

        @Override
        public boolean tick(int t) {
            s.show(ParticleTypes.CRIT, at, 3, 0.2, 0.05);
            boolean flies = back ? home(t) : out(t);
            if (flies) PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new FormFistPacket(p.getId(), at));
            else s.show(Act.CATCH);
            return flies;
        }

        private boolean out(int t) {
            Vec3 next = at.add(heading.scale(FIST_SPEED));
            BlockHitResult wall = level().clip(new ClipContext(at, next, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            at = wall.getLocation();
            LivingEntity e = s.near(at, FIST_WIDE).stream().findFirst().orElse(null);
            if (e != null) {
                done.add(e);
                s.hurt(e, hit(1));
                if (Brawl.isLight(e) && e.isAlive()) caught = e;
                else s.push(e, p.position().subtract(e.position()).normalize().scale(0.9).add(0, 0.25, 0));
                s.wave(at, 1.8F);
                s.sound("entity.iron_golem.attack", at, 1.0F, 0.6F);
            }
            back = e != null || wall.getType() != HitResult.Type.MISS || (t + 1) * FIST_SPEED >= cfg().formFistRange.get();
            return true;
        }

        private boolean home(int t) {
            Vec3 way = shoulder(false).subtract(at);
            double far = way.length();
            if (far <= FIST_SPEED || t > 80) {
                if (caught != null) s.hurt(caught, hit(2));
                s.sound("block.piston.contract", 1.0F, 0.6F);
                return false;
            }
            at = at.add(way.scale(FIST_SPEED / far));
            if (caught != null) drag(t);
            for (LivingEntity e : s.near(at, FIST_WIDE)) {
                if (e == caught || !done.add(e)) continue;
                s.hurt(e, hit(2));
            }
            return true;
        }

        /** Lo trae cogido, hasta dejarlo delante. Si por ahí no cabe, se le escapa. */
        private void drag(int t) {
            LivingEntity e = caught;
            Vec3 to = at.subtract(0, e.getBbHeight() / 2, 0);
            boolean near = to.distanceTo(p.position().add(0, p.getBbHeight() * 0.35, 0)) < 2.2;
            if (!e.isAlive() || near || !level().noCollision(e, e.getBoundingBox().move(to.subtract(e.position())))) {
                if (near) s.hurt(e, hit(2));
                caught = null;
                return;
            }
            if (t % 8 == 0) NenControl.stun(e, 12);
            e.teleportTo(to.x, to.y, to.z);
            e.setDeltaMovement(Vec3.ZERO);
            e.hurtMarked = true;
            e.resetFallDistance();
        }
    }

    // ── 2 · Propulsores ───────────────────────────────────────────────────────

    private void lift() {
        Vec3 to = Aim.ground(p, cfg().formFrameLeap.get());
        s.launch(FormMotion.leapTo(p, to, HOP));
        s.sound("item.firecharge.use", 1.0F, 0.6F);
        s.run(t -> {
            if (t < 12 && t % 2 == 0) s.show(ParticleTypes.FLAME, p.position(), 8, 0.25, 0.03);
            if (t > 4 && (p.onGround() || p.isInWater())) {
                land();
                return false;
            }
            return t < 80;
        });
    }

    /** Cae con todo su peso: quien esté cerca sale por los aires y tarda en levantarse. */
    private void land() {
        double radius = cfg().formFrameSlam.get();
        for (LivingEntity e : s.near(p.position(), radius)) {
            s.hurt(e, hit(3));
            NenControl.bind(e, FLOORED);
            s.pushFrom(e, p.position(), 0.6, 0.45);
        }
        s.wave(p.position().add(0, 0.1, 0), (float) radius);
        s.ring(p.position(), radius * 0.7, 20, 0.6F);
        s.sound("entity.generic.explode", 0.8F, 0.8F);
        s.sound("block.anvil.land", 0.6F, 0.5F);
    }

    // ── 3 · Cerrarse ──────────────────────────────────────────────────────────

    @Override
    protected boolean hold(int slot, int ticks) {
        if (ticks == 0) {
            still(1);
            s.show(Act.THIRD);
            s.sound("block.iron_door.close", 1.0F, 0.6F);
        }
        if (ticks % 6 == 0) s.ring(p.position(), 1.1, 10, 0.35F);
        return true;
    }

    @Override
    protected void release(int slot, int ticks) {
        still(0);
        s.show(Act.REST);
        s.sound("block.iron_door.open", 1.0F, 0.6F);
    }

    /** Cerrado le entra un tercio. De caerse del mundo no lo salva nada. */
    @Override
    protected float takes(DamageSource source, float amount) {
        return s.held() == SHUT && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? (float) (amount * cfg().formFrameShut.get()) : amount;
    }

    // ── 4 · Abrir el pecho ────────────────────────────────────────────────────

    /** El rayo del núcleo, que sigue a la mirada. Al cerrarse se cobra: si no le quedaba tanto, vuelve a su cuerpo. */
    private void open() {
        s.show(Act.FOURTH);
        ready = s.age() + CLOSES;
        s.sound("block.beacon.activate", 1.0F, 1.5F);
        s.run(t -> {
            if (t == OPENS) s.sound("entity.warden.sonic_boom", 0.7F, 1.4F);
            if (t < OPENS) s.sparks(chest(), 3, 0.3);
            else if (t % BEAM_EVERY == 0) beam();
            if (t + 1 < CLOSES) return true;
            s.spend(20 * cfg().formFrameCost.get());
            return false;
        });
    }

    /** Donde su modelo tiene el núcleo. */
    private Vec3 chest() { return p.position().add(0, 1.9, 0).add(ahead().scale(0.3)); }

    private void beam() {
        Vec3 eye = p.getEyePosition(), end = wall(eye, eye.add(look().scale(cfg().formFrameBeam.get()))), from = chest();
        for (LivingEntity e : Aim.row(p, end, BEAM_WIDE)) s.hurt(e, hit(4));
        double far = from.distanceTo(end);
        for (double d = 0; d < far; d++) s.glow(from.lerp(end, d / far), 1.2F);
        s.show(ParticleTypes.ELECTRIC_SPARK, end, 4, 0.3, 0.1);
    }
}
