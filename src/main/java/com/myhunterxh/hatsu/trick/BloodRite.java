package com.myhunterxh.hatsu.trick;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.AbstractGolem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Ritual de sangre: con sangre de alguien se dibuja un círculo, y dentro de él lo que te pasa a ti le pasa al otro. Se cuenta la vida que pierdes de verdad:
 * lo que no duele no sirve, y el golpe que te mate no le llega. Se rompe saliendo del círculo, o si el otro se aleja o te echa de él.
 */
public final class BloodRite extends Ongoing {

    public static final String ID = "blood_rite";

    /** Con qué hay que herir para quedarse con su sangre. Solo la guadaña; otra que valga se apunta en la etiqueta. */
    public static final TagKey<Item> BLADES = TagKey.create(Registries.ITEM, MyHunterXH.id("blood_rite_blades"));

    private static final double RADIUS = 2.5, FAR = 40;
    /** Ticks que se puede estar fuera sin que se borre, y los que hay que esperar entre dos cortes. */
    private static final int OUTSIDE = 60, BETWEEN = 15;
    private static final int RED = 0xB3121D;

    private record Sample(LivingEntity from, long until) {}

    /** La última sangre que se ha quedado cada cual. */
    private static final Map<UUID, Sample> SAMPLES = new HashMap<>();

    private final LivingEntity other;
    private final Vec3 center;
    private final float power;
    /** Lo que ya le ha hecho al otro, en daño base. */
    private double done;
    private int outside, rest;

    private BloodRite(ServerPlayer p, LivingEntity other, float power) {
        super(p, ID, NenConfig.COMMON.trickRiteTicks.get());
        this.other = other;
        this.center = p.position();
        this.power = power;
    }

    private static NenConfig cfg() { return NenConfig.COMMON; }

    // ── La sangre ─────────────────────────────────────────────────────────────

    /** Lo ha herido con un filo: si sabe el ritual, se queda con su sangre. */
    static void wounded(ServerPlayer p, LivingEntity other) {
        if (HatsuTechnique.isCasting() || !p.getMainHandItem().is(BLADES) || !NenCapabilityProvider.get(p).hasLearnedHatsu(ID)) return;
        sample(p, other);
    }

    /** Se queda con la sangre de ese, si tiene. */
    public static void sample(ServerPlayer p, LivingEntity other) {
        if (!bleeds(other) || Aim.friend(p, other)) return;
        Sample old = SAMPLES.put(p.getUUID(), new Sample(other, p.level().getGameTime() + cfg().trickRiteSample.get()));
        if (old == null || old.from != other) Tricks.say(p, "sample", other.getDisplayName());
    }

    /** Los huesos, el hierro, el humo y la tinta no tienen. */
    public static boolean bleeds(LivingEntity e) {
        return !(e.getType().is(EntityTypeTags.SKELETONS) || e instanceof AbstractGolem || e instanceof ArmorStand || e instanceof ConjuredEntity || e instanceof SmokeSoldierEntity);
    }

    static void forget(ServerPlayer p) { SAMPLES.remove(p.getUUID()); }
    static void clear() { SAMPLES.clear(); }

    // ── El círculo ────────────────────────────────────────────────────────────

    /** Dibuja el círculo. Null si ha salido; si no, por qué no. */
    @Nullable
    public static String draw(ServerPlayer p, float power) {
        if (p.getAbilities().invulnerable) return "rite_painless";
        Sample kept = SAMPLES.get(p.getUUID());
        if (kept == null || kept.until < p.level().getGameTime() || !kept.from.isAlive() || kept.from.level() != p.level()) return "no_sample";
        if (!Tricks.mayTouch(p, kept.from)) return "no_sample";
        if (kept.from.distanceTo(p) > FAR) return "rite_far";
        SAMPLES.remove(p.getUUID());
        new BloodRite(p, kept.from, power).begin();
        HatsuLook.blow(p, ID).on(kept.from).reach(RADIUS).lasts(cfg().trickRiteTicks.get()).send();
        Tricks.sound(p, "block.respawn_anchor.charge", 1.0F, 0.6F);
        Tricks.say(p, "rite", kept.from.getDisplayName());
        return null;
    }

    private boolean isInside() { return Math.abs(p.getY() - center.y) < 2 && p.position().subtract(center).horizontalDistance() <= RADIUS; }

    /** Dentro, un corte. Agachado, lo borra. */
    public void press() {
        if (p.isShiftKeyDown()) {
            end();
            return;
        }
        if (!isInside()) {
            Tricks.say(p, "rite_outside");
            return;
        }
        if (rest > 0) return;
        float cut = p.getMaxHealth() * cfg().trickRiteCut.get().floatValue();
        if (p.getHealth() - cut < 1) {
            Tricks.say(p, "rite_no_life");
            return;
        }
        rest = BETWEEN;
        p.setHealth(p.getHealth() - cut);
        Tricks.sound(p, "entity.player.hurt_sweet_berry_bush", 1.0F, 0.7F);
        reflect(cut, 0);
    }

    /** Ha perdido esa vida dentro del círculo, se la haya quitado quien se la haya quitado. */
    void suffered(float lost) { if (p.getHealth() > 0 && isInside()) reflect(lost, 1); }

    /** {@code how}: 0, se lo ha hecho él; 1, se lo han hecho. */
    private void reflect(float lost, int how) {
        double base = Math.min(cfg().trickRiteMost.get() - done, lost / p.getMaxHealth() * cfg().trickRitePower.get());
        if (base <= 0) return;
        done += base;
        float damage = (float) (base * (Boss.is(other) ? cfg().trickRiteBoss.get() : 1)) * power;
        HatsuTechnique.asHatsu(ID, () -> other.hurt(p.damageSources().playerAttack(p), damage));
        HatsuLook.blow(p, ID).on(other).reach(RADIUS).lasts(left).mode(how).again().send();
        HatsuLook.sparks(ID, this::thread);
    }

    /** Un hilo rojo de uno a otro: se ve de dónde le viene. */
    private void thread() {
        Vec3 from = p.getBoundingBox().getCenter(), way = other.getBoundingBox().getCenter().subtract(from);
        int many = Math.clamp((int) (way.length() * 2), 6, 60);
        for (int i = 0; i <= many; i++) {
            Vec3 at = from.add(way.scale(i / (double) many));
            p.serverLevel().sendParticles(Dust.of(RED, 1), at.x, at.y, at.z, 1, 0.03, 0.03, 0.03, 0);
        }
    }

    @Override
    protected boolean tick() {
        if (rest > 0) rest--;
        outside = isInside() ? 0 : outside + 1;
        if (outside > OUTSIDE || !other.isAlive() || other.level() != p.level() || other.distanceTo(p) > FAR || done >= cfg().trickRiteMost.get()) return false;
        if (left % 5 == 0) HatsuLook.sparks(ID, () -> ring(p.serverLevel()));
        return true;
    }

    /** El círculo y, dentro, dos más pequeños unidos por una línea: quien lo dibuja y el otro. Apunta hacia él. */
    private void ring(ServerLevel level) {
        Vec3 way = other.position().subtract(center).multiply(1, 0, 1).normalize();
        circle(level, 0, 0, RADIUS, 28);
        for (int side = -1; side <= 1; side += 2) circle(level, way.x * side * 1.5, way.z * side * 1.5, 0.5, 8);
        for (double t = -1; t <= 1; t += 0.25) dot(level, way.x * t, way.z * t);
    }

    private void circle(ServerLevel level, double x, double z, double radius, int dots) {
        for (int i = 0; i < dots; i++) {
            double a = Math.PI * 2 * i / dots;
            dot(level, x + Math.cos(a) * radius, z + Math.sin(a) * radius);
        }
    }

    private void dot(ServerLevel level, double x, double z) { level.sendParticles(Dust.of(RED, 0.9F), center.x + x, center.y + 0.06, center.z + z, 1, 0, 0, 0, 0); }

    @Override
    protected void close() {
        HatsuLook.over(p, ID);
        Tricks.say(p, "rite_over");
    }
}
