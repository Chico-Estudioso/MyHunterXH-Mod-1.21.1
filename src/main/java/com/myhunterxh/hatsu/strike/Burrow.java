package com.myhunterxh.hatsu.strike;

import com.myhunterxh.boss.fight.ArenaGuard;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.dimension.ArenaProtection;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.TwoStep;
import com.myhunterxh.hatsu.custom.HatsuLookup;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.tomb.Tomb;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Topo: bajo tierra no se le ve ni se le da, y avanza deprisa. Se mueve él, por donde ya podría andar; lo único que se salta es la pared que tenga
 * delante al salir, si es fina, se podría picar y al otro lado cabe. Una pared de un sitio protegido, no. La tierra se mueve por donde va.
 */
public final class Burrow implements MauEffects.Active {

    private static final String ID = "mole";
    /** Cómo sale si lo sacan de un golpe: el suelo lo escupe, y no levanta a nadie. */
    public static final int DUG = 1;

    /** Donde no hay nada que respetar. */
    private static final Object FREE = new Object();
    /** Ticks que aguanta sin suelo debajo: lo que dura bajar un escalón. */
    private static final int FALL = 6;
    private static final double UNDER_FOOT = 2.2;
    private static final Map<UUID, Burrow> UNDER = new HashMap<>();

    private final ServerPlayer p;
    private final ServerLevel level;
    private final float damage;
    private final Object from;
    /** Con qué id lo ha lanzado: puede ser el de otra técnica que lo copie. */
    private @Nullable String id;
    private int age, loose;

    private Burrow(ServerPlayer p, float damage) {
        this.p = p;
        this.level = p.serverLevel();
        this.damage = damage;
        this.from = place(level, p.blockPosition());
    }

    public static boolean isUnder(@Nullable Entity e) { return e != null && !UNDER.isEmpty() && UNDER.containsKey(e.getUUID()); }

    /** Por qué no se puede meter bajo tierra, o null. */
    public static @Nullable String refusal(ServerPlayer p) {
        if (p.isPassenger() || p.isInWater() || floor(p) == null) return "no_ground";
        return place(p.serverLevel(), p.blockPosition()) instanceof Tomb ? "protected" : null;
    }

    public static void start(ServerPlayer p, float damage) {
        Burrow b = new Burrow(p, damage);
        UNDER.put(p.getUUID(), b);
        MauEffects.add(b);
        b.hide();
        HatsuLook.sparks(ID, () -> b.sound("block.rooted_dirt.break", 0.7F));
    }

    /** El segundo toque. */
    public static void surface(ServerPlayer p) {
        Burrow b = UNDER.get(p.getUUID());
        if (b != null) b.out(true);
    }

    // ── Por dónde ─────────────────────────────────────────────────────────────

    /** El suelo que pisa, si es de los que se cavan. */
    private static @Nullable BlockState floor(ServerPlayer p) {
        BlockPos at = BlockPos.containing(p.getX(), p.getY() - 0.2, p.getZ());
        BlockState s = p.level().getBlockState(at);
        return s.getCollisionShape(p.level(), at).isEmpty() || !isSoft(p.serverLevel(), at, s) ? null : s;
    }

    private static boolean isSoft(ServerLevel level, BlockPos at, BlockState s) {
        float hard = s.getDestroySpeed(level, at);
        return hard >= 0 && hard <= NenConfig.COMMON.impactMaxBlockHardness.get();
    }

    /** En qué sitio de los que se guardan cae un bloque. Bajo tierra no se entra ni se sale de ninguno. */
    private static Object place(ServerLevel level, BlockPos at) {
        Tomb tomb = Tomb.at(level, at);
        if (tomb != null) return tomb;
        if (ArenaGuard.isArena(level, at) || ArenaGuard.inRoom(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5)) return "arena";
        Hollow village = level.dimension() == Porpora.DIM ? Hollow.at(at.getX(), at.getZ()) : null;
        return village != null ? village : ArenaProtection.isProtected(level, at) ? "protegido" : FREE;
    }

    /** El otro lado de la pared que tiene delante, o null si no hay, es gruesa, no se puede picar o no cabe. */
    private @Nullable Vec3 across() {
        double thick = NenConfig.COMMON.strikeMoleWall.get();
        Vec3 look = p.getLookAngle().multiply(1, 0, 1);
        if (thick <= 0 || look.lengthSqr() < 1.0E-4 || from != FREE || Forms.isBarred(p)) return null;
        Vec3 way = look.normalize();
        AABB body = p.getBoundingBox().deflate(1.0E-5);
        if (level.noCollision(p, body.move(way.scale(0.8)))) return null;
        for (double d = 0.8; d <= thick + 1.6; d += 0.2) {
            BlockPos feet = BlockPos.containing(p.position().add(way.scale(d)).add(0, 0.1, 0));
            for (int y = -1; y <= 1; y++) {
                BlockPos at = feet.above(y);
                BlockState s = level.getBlockState(at);
                if (place(level, at) != FREE || !level.mayInteract(p, at) || !s.isAir() && !isSoft(level, at, s)) return null;
            }
            if (level.noCollision(p, body.move(way.scale(d))) && !level.getBlockState(feet.below()).getCollisionShape(level, feet.below()).isEmpty()) return p.position().add(way.scale(d));
        }
        return null;
    }

    // ── Mientras dura ─────────────────────────────────────────────────────────

    @Override
    public boolean tick() {
        if (UNDER.get(p.getUUID()) != this) return false;
        if (!p.isAlive() || p.hasDisconnected() || p.level() != level) {
            UNDER.remove(p.getUUID(), this);
            return false;
        }
        INenCapability cap = NenCapabilityProvider.get(p);
        if (id == null) id = cap.getPrimedHatsu();
        BlockState floor = floor(p);
        loose = floor == null ? loose + 1 : 0;
        // Se acaba el aire, el suelo o el sitio, o ha preparado otra cosa: sale donde esté.
        if (++age >= NenConfig.COMMON.strikeMoleTicks.get() || loose > FALL || p.isInWater() || !TwoStep.isArmed(p, cap, id) || !place(level, p.blockPosition()).equals(from)) {
            out(false);
            return false;
        }
        hide();
        if (floor != null) HatsuLook.sparks(ID, () -> level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, floor), p.getX(), p.getY() + 0.1, p.getZ(), 8, 0.35, 0.05, 0.35, 0.05));
        if (age % 6 == 0) sound("block.rooted_dirt.step", 0.6F);
        return true;
    }

    /** Dura poco y se renueva: si se corta de golpe, se le ve en seguida. */
    private void hide() {
        if (age % 4 != 0) return;
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 6, 0, false, false));
        p.addEffect(new MobEffectInstance(ModEffects.TRUE_INVISIBILITY, 6, 0, false, false)); // ni la armadura
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 6, 2, false, false));
    }

    /** Sale. Si lo ha elegido él, puede ser al otro lado de una pared. */
    private void out(boolean chosen) {
        if (!UNDER.remove(p.getUUID(), this)) return;
        Vec3 other = chosen ? across() : null;
        if (other != null) p.teleportTo(other.x, other.y, other.z);
        List<LivingEntity> above = Aim.near(level, p.position(), UNDER_FOOT, p);
        HatsuTechnique.asHatsu(ID, () -> {
            for (LivingEntity t : above) {
                t.invulnerableTime = 0;
                if (!t.hurt(p.damageSources().playerAttack(p), damage) || Boss.is(t)) continue;
                t.setDeltaMovement(t.getDeltaMovement().x, 0.6, t.getDeltaMovement().z);
                t.hurtMarked = true;
            }
        });
        HatsuLook.blow(p, ID).all(above).again().send();
        if (!chosen) spend(); // después del aviso: al gastarse se da por acabado
        BlockState dirt = floor(p);
        HatsuLook.sparks(ID, () -> {
            if (dirt != null) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, dirt), p.getX(), p.getY() + 0.3, p.getZ(), 50, 0.6, 0.4, 0.6, 0.2);
            sound("block.rooted_dirt.break", 0.9F);
            sound("entity.warden.emerge", 0.4F, 1.8F);
        });
    }

    /** Ha salido sin pulsar: la recarga empieza ahora, y no cuando caduque el segundo toque. */
    private void spend() {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!TwoStep.isArmed(p, cap, id)) return;
        HatsuTechnique tech = HatsuLookup.resolve(cap, id);
        TwoStep.disarm(p, cap);
        if (tech != null) HatsuTechnique.applyCooldown(cap, tech);
        NenCapabilityProvider.sync(p);
    }

    private void sound(String what, float pitch) { sound(what, 1, pitch); }
    private void sound(String what, float volume, float pitch) { HatsuLook.sound(level, p.position(), ModSounds.vanilla(what), volume, pitch); }

    // ── Lo que le llega ───────────────────────────────────────────────────────

    /** True si ese golpe no le llega. Lo que revienta el suelo y los golpes de un jefe, sí, y además lo sacan. */
    static boolean dodges(LivingEntity e, DamageSource source) {
        if (!isUnder(e) || source.getEntity() == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (!source.is(DamageTypeTags.IS_EXPLOSION) && !Boss.is(source.getEntity())) return true;
        UNDER.get(e.getUUID()).dig();
        return false;
    }

    /** Lo sacan de un golpe: sale sin dar a nadie. */
    private void dig() {
        if (!UNDER.remove(p.getUUID(), this)) return;
        HatsuLook.blow(p, ID).mode(DUG).again().send();
        spend();
        HatsuLook.sparks(ID, () -> sound("block.rooted_dirt.break", 1.2F));
    }

    /** Bajo tierra no se pelea: si algo suyo hace daño a alguien, ya está fuera. */
    static void struck(DamageSource source) {
        if (source.getEntity() instanceof ServerPlayer by && isUnder(by) && HatsuTechnique.isCasting() && !HatsuTechnique.casting().equals(ID)) UNDER.get(by.getUUID()).dig();
    }

    static void clear() { UNDER.clear(); }
}
