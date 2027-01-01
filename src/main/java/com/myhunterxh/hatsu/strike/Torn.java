package com.myhunterxh.hatsu.strike;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.mau.MauEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Lo que hace el Bisturí de aura: tres cortes en el mismo cuerpo lo rompen por dentro. Mientras está roto pierde vida y no la recupera solo. Lo
 * cierra cualquier cura, venga de donde venga ({@link StrikeEvents#onHeal}), y la leche, que quita el efecto como cualquier otro.
 */
public final class Torn implements MauEffects.Active {

    public static final int CUTS = 3;
    private static final int RED = 0xC2224A;

    /** A quién está cortando alguien, cuántos lleva y cuándo fue el último. */
    private record Cut(UUID who, int count, long at) {}

    private static final Map<UUID, Cut> CUTTING = new HashMap<>();
    /** Quién rompió a cada cual: si lo rompen otra vez, la cuenta es una sola. */
    private static final Map<LivingEntity, Torn> OPEN = new WeakHashMap<>();

    private final ServerPlayer p;
    private final ServerLevel level;
    private final LivingEntity foe;
    private final float damage;
    private int age;

    private Torn(ServerPlayer p, LivingEntity foe, float damage) {
        this.p = p;
        this.level = p.serverLevel();
        this.foe = foe;
        this.damage = damage;
    }

    /** ¿Ha pasado ya lo bastante desde el corte anterior? */
    public static boolean isReady(ServerPlayer p) {
        Cut last = CUTTING.get(p.getUUID());
        return last == null || p.level().getGameTime() - last.at >= NenConfig.COMMON.strikeCutEvery.get();
    }

    /** Un toque a {@code foe}. Devuelve cuántos lleva, con este si le ha llegado. */
    public static int cut(ServerPlayer p, LivingEntity foe, boolean first, boolean hit) {
        Cut last = CUTTING.get(p.getUUID());
        int count = (first || last == null || !last.who.equals(foe.getUUID()) ? 0 : last.count) + (hit ? 1 : 0);
        CUTTING.put(p.getUUID(), new Cut(foe.getUUID(), count, p.level().getGameTime()));
        return count;
    }

    /** Lo rompe por dentro. {@code damage}, por segundo. */
    public static void open(ServerPlayer p, LivingEntity foe, float damage) {
        CUTTING.remove(p.getUUID());
        if (!foe.isAlive() || !foe.addEffect(new MobEffectInstance(ModEffects.TORN, NenConfig.COMMON.strikeTornTicks.get(), 0))) return;
        Torn now = new Torn(p, foe, damage);
        OPEN.put(foe, now);
        MauEffects.add(now);
    }

    /** Lo han curado: se cierra. */
    static void heal(LivingEntity e) {
        if (!e.removeEffect(ModEffects.TORN) || !(e.level() instanceof ServerLevel level)) return;
        level.sendParticles(Dust.of(0x9CFFB8, 1.1F), e.getX(), e.getY(0.6), e.getZ(), 10, 0.25, 0.35, 0.25, 0);
        HatsuLook.sound(level, e.position(), ModSounds.vanilla("block.honey_block.place"), 0.8F, 1.3F);
    }

    @Override
    public boolean tick() {
        if (OPEN.get(foe) != this) return false;
        if (p.hasDisconnected() || !foe.isAlive() || foe.level() != level || !foe.hasEffect(ModEffects.TORN)) {
            OPEN.remove(foe);
            return false;
        }
        if (++age % 20 != 0) return true;
        Vec3 still = foe.getDeltaMovement();
        foe.invulnerableTime = 0;
        HatsuTechnique.asHatsu("aura_scalpel", () -> foe.hurt(p.damageSources().indirectMagic(p, p), damage)); // por dentro: la armadura no cuenta
        foe.setDeltaMovement(still);
        level.sendParticles(Dust.of(RED, 1.0F), foe.getX(), foe.getY(0.6), foe.getZ(), 6, 0.15, 0.25, 0.15, 0);
        return true;
    }

    static void forget(ServerPlayer p) { CUTTING.remove(p.getUUID()); }

    static void clear() {
        CUTTING.clear();
        OPEN.clear();
    }
}
