package com.myhunterxh.fusion;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.FusionFxPacket;
import com.myhunterxh.particle.GlowParticleOptions;
import com.myhunterxh.particle.SparkParticleOptions;
import com.myhunterxh.particle.WaveParticleOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/** Alguien que pelea con otro cuerpo, sea el de su bestia o el suyo cambiado: a quién da, cuánto, lo que suelta y lo que se ve. */
public abstract class Brawl {

    private record Working(Job job, int since) {}

    public final ServerPlayer p;
    public final INenCapability cap;
    private final int color;
    private final List<Working> jobs = new ArrayList<>();
    private int age, untouchable;
    @Nullable private LivingEntity last;

    protected Brawl(ServerPlayer p, int color) {
        this.p = p;
        this.cap = NenCapabilityProvider.get(p);
        this.color = color;
    }

    public ServerLevel level() { return p.serverLevel(); }
    public RandomSource random() { return p.getRandom(); }
    public int age() { return age; }

    /** Por cuánto se multiplica todo lo que pega. */
    protected abstract double scale();

    /** Con qué nombre cuentan sus golpes. */
    protected abstract String source();

    /** Ha dado a alguien con lo que sea. */
    protected void struck(LivingEntity target) {}

    /** Las caídas no le cuentan. */
    protected boolean fallsSoftly() { return true; }

    /** Un tick: lo que ya se ha soltado y sigue vivo. */
    protected void turn() {
        age++;
        if (untouchable > 0) untouchable--;
        if (last != null && (!last.isAlive() || last.distanceTo(p) > 48)) last = null;
        if (fallsSoftly()) p.resetFallDistance();
        for (Working w : List.copyOf(jobs)) {
            if (!jobs.contains(w) || w.job.tick(age - w.since - 1) || !jobs.remove(w)) continue;
            w.job.close();
        }
    }

    /** Se recoge todo lo que siga suelto. */
    protected void drop() {
        for (Working w : List.copyOf(jobs)) w.job.close();
        jobs.clear();
    }

    // ── Cosas que siguen ──────────────────────────────────────────────────────

    public void run(Job job) { jobs.add(new Working(job, age)); }

    /** Lo mismo cada tick, esas veces, contando desde 0. */
    public void repeat(int ticks, IntConsumer each) {
        run(t -> {
            each.accept(t);
            return t + 1 < ticks;
        });
    }

    public void after(int ticks, Runnable action) {
        run(t -> {
            if (t < ticks) return true;
            action.run();
            return false;
        });
    }

    public void stop(Job job) {
        for (Working w : List.copyOf(jobs)) {
            if (w.job == job && jobs.remove(w)) w.job.close();
        }
    }

    // ── A quién ───────────────────────────────────────────────────────────────

    /** El último al que ha dado y sigue cerca, o null. */
    @Nullable
    public LivingEntity last() { return last; }

    @Nullable
    public LivingEntity target(double range) { return Aim.target(p, range); }

    /** A quien mira o, si no mira a nadie, al último al que ha dado o al más cercano por delante. */
    @Nullable
    public LivingEntity someone(double range) {
        LivingEntity seen = target(range);
        if (seen != null) return seen;
        if (last != null && last.distanceTo(p) <= range && p.hasLineOfSight(last)) return last;
        LivingEntity best = null;
        for (LivingEntity e : cone(range, 60)) if (Aim.hostile(e) && (best == null || e.distanceToSqr(p) < best.distanceToSqr(p))) best = e;
        return best;
    }

    /** Los que tiene delante, a esa distancia y a esos grados como mucho del centro. */
    public List<LivingEntity> cone(double range, double half) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        double least = Math.cos(Math.toRadians(half));
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity e : Aim.near(p, range)) {
            AABB box = e.getBoundingBox();
            double d = Math.sqrt(box.distanceToSqr(eye));
            if (d > range || !p.hasLineOfSight(e)) continue;
            if (d < 1.0 || box.getCenter().subtract(eye).normalize().dot(look) >= least) out.add(e);
        }
        return out;
    }

    public List<LivingEntity> near(Vec3 at, double radius) {
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity e : Aim.near(level(), at, radius, p)) if (e.getBoundingBox().distanceToSqr(at) <= radius * radius) out.add(e);
        return out;
    }

    /** Lo más lejos que se puede empezar a caer hacia {@code at} desde {@code from} sin una pared o un techo en medio. */
    public Vec3 clear(Vec3 at, Vec3 from) {
        BlockHitResult hit = level().clip(new ClipContext(at, from, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return hit.getType() == HitResult.Type.MISS ? from : at.lerp(hit.getLocation(), 0.95);
    }

    // ── Pegar ─────────────────────────────────────────────────────────────────

    /** Un golpe suyo, en las mismas unidades que los Hatsus: crece con el aura, la postura y el nivel igual que ellos. */
    public void hurt(LivingEntity e, double base) {
        if (!e.isAlive()) return;
        float amount = (float) (base * scale() * NenConfig.COMMON.hatsuDamageMultiplier.get()) * HatsuTechnique.auraScale(cap.getMaxAura());
        e.invulnerableTime = 0;
        HatsuTechnique.asHatsu(source(), () -> e.hurt(p.damageSources().playerAttack(p), amount));
        last = e;
        struck(e);
    }

    public void hurtAll(Vec3 at, double radius, double base) {
        for (LivingEntity e : near(at, radius)) hurt(e, base);
    }

    /** Lo empuja con esa velocidad. A un jefe no lo mueve nadie. */
    public void push(LivingEntity e, Vec3 velocity) {
        if (Ailment.isBoss(e)) return;
        e.setDeltaMovement(velocity);
        e.hurtMarked = true;
    }

    /** Lo aparta de un punto. */
    public void pushFrom(LivingEntity e, Vec3 from, double strength, double up) {
        Vec3 d = e.position().subtract(from).multiply(1, 0, 1);
        d = d.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0, p.getYRot()) : d.normalize();
        push(e, new Vec3(d.x * strength, up, d.z * strength));
    }

    /** Sale disparado. */
    public void launch(Vec3 velocity) {
        p.setDeltaMovement(velocity);
        p.hurtMarked = true;
        p.resetFallDistance();
    }

    // ── Lo que le hacen ───────────────────────────────────────────────────────

    /** Durante esos ticks no le toca nada. */
    public void setUntouchable(int ticks) { untouchable = Math.max(untouchable, ticks); }
    public boolean isUntouchable() { return untouchable > 0; }

    // ── Lo que se ve ──────────────────────────────────────────────────────────

    public void show(ParticleOptions what, Vec3 at, int count, double spread, double speed) {
        level().sendParticles(what, at.x, at.y, at.z, count, spread, spread, spread, speed);
    }

    public void sparks(Vec3 at, int count, double spread) { show(new SparkParticleOptions(color, 0.45F), at, count, spread, 0.06); }
    public void glow(Vec3 at, float size) { show(new GlowParticleOptions(color, size), at, 1, 0, 0); }
    public void wave(Vec3 at, float size) { show(new WaveParticleOptions(color, size, true), at, 1, 0, 0); }

    /** Una línea de brillo entre dos puntos. */
    public void line(Vec3 from, Vec3 to, float size) {
        int n = Math.max(2, (int) (from.distanceTo(to) * 2));
        for (int i = 0; i <= n; i++) glow(from.lerp(to, (double) i / n), size);
    }

    /** Un aro en el suelo. */
    public void ring(Vec3 at, double radius, int points, float size) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            glow(at.add(Math.cos(a) * radius, 0.15, Math.sin(a) * radius), size);
        }
    }

    public void sound(String id, float volume, float pitch) { sound(id, p.position(), volume, pitch); }

    public void sound(String id, Vec3 at, float volume, float pitch) {
        level().playSound(null, BlockPos.containing(at), ModSounds.vanilla(id), SoundSource.PLAYERS, volume, pitch);
    }

    /** Lo mismo, con un sonido propio del mod. */
    public void sound(Supplier<SoundEvent> sound, float volume, float pitch) { ModSounds.play(p, sound, volume, pitch); }

    /** Un efecto de pantalla para quien esté cerca. */
    public void screen(FusionFxPacket.Kind kind, int ticks, double range) {
        PacketDistributor.sendToPlayersNear(level(), null, p.getX(), p.getY(), p.getZ(), range, FusionFxPacket.plain(kind, p, ticks));
    }
}
