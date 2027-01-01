package com.myhunterxh.hatsu.strike;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.clash.Rhythm;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.network.SeriesPacket;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Sesenta y cuatro golpes. Seis compases, los del choque de Hatsus, y en cada uno el doble de golpes que en el de antes: dos, cuatro, ocho… Cada
 * compás a tiempo da si el otro sigue delante; si además se apunta a un nodo, le quita aura. Sin fallar ninguno, el otro se queda sin Nen un rato.
 * Se corta alejándose o poniendo una pared en medio.
 */
public final class Series implements MauEffects.Active {

    public static final int BEATS = 6;
    /** Qué parte del daño se lleva cada compás, de {@link #WHOLE}. */
    private static final int[] SHARE = {1, 1, 2, 3, 4, 7};
    private static final int WHOLE = 18;
    /** Ticks que se espera a lo que venga tarde por la red, y los que puede estar fuera de alcance. */
    private static final int LATE = 12, AWAY = 15;
    private static final Map<UUID, Series> BY = new HashMap<>();

    private final ServerPlayer p;
    private final ServerLevel level;
    private final LivingEntity foe;
    private final float damage;
    private final Rhythm rhythm = new Rhythm(Rhythm.LEAD, NenConfig.COMMON.strikeSeriesEvery.get(), BEATS);
    private int t, away, landed;

    private Series(ServerPlayer p, LivingEntity foe, float damage) {
        this.p = p;
        this.level = p.serverLevel();
        this.foe = foe;
        this.damage = damage;
    }

    /** @param damage el de la serie entera */
    public static void start(ServerPlayer p, LivingEntity foe, float damage) {
        Series s = new Series(p, foe, damage);
        BY.put(p.getUUID(), s);
        MauEffects.add(s);
        PacketDistributor.sendToPlayer(p, new SeriesPacket(SeriesPacket.State.START, foe.getId(), NenConfig.COMMON.strikeSeriesEvery.get(), BEATS));
    }

    /** ¿Está en mitad de una? */
    public static boolean holds(@Nullable Entity e) { return e != null && !BY.isEmpty() && BY.containsKey(e.getUUID()); }

    /** El compás que toca justo ahora, o 0. Para las pruebas. */
    public static int beat(ServerPlayer p) {
        Series s = BY.get(p.getUUID());
        if (s == null) return 0;
        for (int i = 1; i <= BEATS; i++) if (s.rhythm.at(i) == s.t) return i;
        return 0;
    }

    /** Pega. {@code at}: el tick de su pantalla, que se cree solo hasta donde puede tardar la red. */
    public static void press(ServerPlayer p, int at) {
        Series s = BY.get(p.getUUID());
        if (s == null) return;
        int when = Mth.clamp(at, s.t - LATE, s.t + 1);
        if (s.rhythm.press(when)) s.strike(s.rhythm.nearest(when));
        else HatsuLook.sound(s.level, p.position(), SoundEvents.PLAYER_ATTACK_WEAK, 0.8F, 0.8F);
    }

    private boolean reaches() {
        double reach = NenConfig.COMMON.strikeSeriesReach.get() + 1;
        return foe.isAlive() && foe.level() == level && foe.getBoundingBox().distanceToSqr(p.getEyePosition()) <= reach * reach && p.hasLineOfSight(foe);
    }

    private void strike(int beat) {
        if (!reaches()) return;
        Vec3 still = foe.getDeltaMovement(); // no empuja: si no, él solo lo sacaría de la serie
        foe.invulnerableTime = 0;
        boolean[] hurt = {false};
        HatsuTechnique.asHatsu("sixty_four", () -> hurt[0] = foe.hurt(p.damageSources().playerAttack(p), damage * SHARE[beat - 1] / WHOLE));
        foe.setDeltaMovement(still);
        if (!hurt[0]) return;
        landed++;
        foe.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 1, false, false));
        int node = AuraNodes.aimed(p, foe);
        if (node >= 0) AuraNodes.close(p, foe, node, NenConfig.COMMON.strikeSeriesDrain.get());
        HatsuLook.blow(p, "sixty_four").on(foe).mode(beat).again().send();
        HatsuLook.sparks("sixty_four", () -> draw(beat));
    }

    /** Un punto de luz por cada golpe del compás, repartidos por el cuerpo. */
    private void draw(int beat) {
        level.sendParticles(Dust.of(NenType.TRANSMUTER.getColor(), 1.0F), foe.getX(), foe.getY(0.55), foe.getZ(), 1 << beat, foe.getBbWidth() * 0.4, foe.getBbHeight() * 0.25, foe.getBbWidth() * 0.4, 0);
        level.sendParticles(ParticleTypes.CRIT, foe.getX(), foe.getY(0.6), foe.getZ(), 2 + beat * 2, 0.3, 0.4, 0.3, 0.2);
        HatsuLook.sound(level, foe.position(), SoundEvents.PLAYER_ATTACK_STRONG, 0.9F, 0.9F + beat * 0.12F);
    }

    @Override
    public boolean tick() {
        if (BY.get(p.getUUID()) != this) return false;
        if (!p.isAlive() || p.hasDisconnected() || p.level() != level || NenControl.isSilenced(p)) return end(SeriesPacket.State.CUT);
        t++;
        away = reaches() ? 0 : away + 1;
        if (!foe.isAlive()) return end(SeriesPacket.State.OVER);
        if (away > AWAY) return end(SeriesPacket.State.CUT);
        if (t <= rhythm.end() + LATE) return true;
        if (landed < BEATS || rhythm.score() < BEATS) return end(SeriesPacket.State.OVER);
        NenControl.silence(foe, NenConfig.COMMON.strikeSeriesSilence.get());
        NenControl.bind(foe, 20); // a un jefe no se le corta el Nen, pero un momento sí se queda
        HatsuLook.blow(p, "sixty_four").on(foe).mode(BEATS + 1).again().send(); // entera: se le cierra el Nen
        HatsuLook.sparks("sixty_four", () -> {
            level.sendParticles(ParticleTypes.FLASH, foe.getX(), foe.getY(0.6), foe.getZ(), 1, 0, 0, 0, 0);
            HatsuLook.sound(level, foe.position(), ModSounds.COLLAPSE.get(), 0.8F, 1.3F);
        });
        return end(SeriesPacket.State.PERFECT);
    }

    private boolean end(SeriesPacket.State how) {
        BY.remove(p.getUUID(), this);
        if (how != SeriesPacket.State.PERFECT) HatsuLook.over(p, "sixty_four");
        if (!p.hasDisconnected()) PacketDistributor.sendToPlayer(p, new SeriesPacket(how, foe.getId(), 0, 0));
        return false;
    }

    @Override
    public void close() { BY.remove(p.getUUID(), this); }
}
