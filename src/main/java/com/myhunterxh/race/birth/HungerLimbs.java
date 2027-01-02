package com.myhunterxh.race.birth;

import com.myhunterxh.entity.Boss;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.network.LimbStrikePacket;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.race.form.Forms;
import com.myhunterxh.race.gift.Taste;
import com.myhunterxh.race.piece.Change;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Comparator;

/**
 * Mollogones del hambre, el de los caníbales. Cuatro brazos le salen de la espalda y durante un rato pelean solos: pegan a quien se acerque, paran
 * algún golpe y lo suben por las paredes. No gastan aura: gastan comida.
 */
public final class HungerLimbs extends BirthHatsu {

    public static final int LIMBS = 4;
    private static final int FLESH = 0x9E1238;
    /** Lo deprisa que se trepa, en bloques por tick. */
    private static final double CLIMB = 0.2;

    HungerLimbs() { super("mollogones", Race.CANIBAL, NenType.CONJURER); }

    @Override
    int rest() { return cfg().birthLimbsRest.get(); }

    private int food(INenCapability cap) {
        return (int) Math.ceil(cfg().birthLimbsFood.get() * (1 + cap.race().worth(Change.NATAL_GASTA)) * payment(cap));
    }

    @Override
    Object[] priceArgs(INenCapability cap) { return new Object[] {food(cap)}; }

    @Override
    public String mark(INenCapability cap) { return String.valueOf(food(cap)); }

    @Override
    public boolean canPay(Player p, INenCapability cap) { return p.getFoodData().getFoodLevel() >= food(cap); }

    /** Lo que duran fuera, en ticks. */
    public static int lasts(RaceState state) { return (int) Math.round(cfg().birthLimbsSeconds.get() * 20 * (1 + state.worth(Change.NATAL_DURA))); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) {
        if (!canPay(p, cap)) return fail(p, "hungry");
        p.getFoodData().setFoodLevel(p.getFoodData().getFoodLevel() - food(cap));
        cap.race().growLimbs(p.level().getGameTime() + lasts(cap.race()));
        Races.share(p);
        HatsuLook.blow(p, id()).lasts(lasts(cap.race())).send();
        HatsuLook.before(() -> {
            p.serverLevel().sendParticles(flesh(), p.getX(), p.getY(0.7), p.getZ(), 30, 0.4, 0.4, 0.4, 0.02);
            HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.WARDEN_EMERGE, 0.35F, 1.9F);
            HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.SLIME_ATTACK, 1.0F, 0.6F);
        });
        return true;
    }

    private static ParticleOptions flesh() { return Dust.of(FLESH, 1.2F); }

    // ── Mientras están fuera ──────────────────────────────────────────────────

    /** A cada tick, en el servidor. */
    static void tick(ServerPlayer p, INenCapability cap) {
        RaceState s = cap.race();
        long left = s.limbsLeft(p.level().getGameTime());
        if (left <= 0 || Forms.isWorn(p)) return; // con otra forma ya pega ella con los suyos
        if (left == 1) p.level().playSound(null, p.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 0.8F, 0.6F);
        if (left % cfg().birthLimbsEvery.get() != 0) return;
        LivingEntity t = Aim.near(p, cfg().birthLimbsRange.get()).stream()
                .filter(e -> (Aim.hostile(e) || e == p.getLastHurtMob()) && p.hasLineOfSight(e))
                .min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        if (t == null) return;
        HatsuTechnique own = Births.of(Race.CANIBAL);
        beginCast(powerOf(cap, own), own.id());
        try {
            t.invulnerableTime = 0;
            Vec3 still = t.getDeltaMovement(); // le pegan sin apartarlo de su alcance
            t.hurt(p.damageSources().playerAttack(p), scaled(cfg().birthLimbsDamage.get().floatValue()));
            t.setDeltaMovement(still);
        } finally {
            endCast();
        }
        strike(p, s, t);
        HatsuLook.before(() -> HatsuLook.sound(p.serverLevel(), t.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 0.7F));
    }

    /** Uno de los cuatro sale hacia ese. En primera persona se ve pasar por el hombro. */
    private static void strike(ServerPlayer p, RaceState s, LivingEntity t) {
        int limb = s.nextLimb(LIMBS);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new LimbStrikePacket(p.getId(), t.getId(), limb));
        HatsuLook.blow(p, "mollogones").on(t).again().mode(limb).lasts((int) s.limbsLeft(p.level().getGameTime())).send();
        double turn = Math.toRadians(p.yBodyRot), side = limb % 2 == 0 ? 0.55 : -0.55;
        Vec3 from = new Vec3(p.getX() - Math.cos(turn) * side, p.getY() + (limb < 2 ? 1.7 : 1.0), p.getZ() - Math.sin(turn) * side);
        HatsuLook.before(() -> {
            NenFlavor.tether(p.serverLevel(), from, t.getBoundingBox().getCenter(), flesh(), 0.4);
            p.serverLevel().sendParticles(ParticleTypes.CRIT, t.getX(), t.getY(0.6), t.getZ(), 5, 0.2, 0.2, 0.2, 0.1);
        });
    }

    /**
     * Se ponen por medio. De cada poco paran un golpe entero; el de un jefe, la mitad.
     *
     * @return por cuánto se multiplica lo que le iba a doler
     */
    static float parry(ServerPlayer p, INenCapability cap, LivingEntity by) {
        RaceState s = cap.race();
        long now = p.level().getGameTime();
        if (s.limbsLeft(now) <= 0 || !s.parry(now, cfg().birthLimbsParry.get())) return 1;
        strike(p, s, by);
        p.level().playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.8F, 0.7F);
        return Boss.is(by) ? 0.5F : 0;
    }

    /** Contra una pared, sube; agachado, se queda agarrado. Con la forma de Rampage, siempre. En su cliente es lo que lo mueve; en el servidor, lo que hace que no se caiga. */
    static void climb(Player p, RaceState s) {
        if (s.limbsLeft(p.level().getGameTime()) <= 0 && Forms.worn(p) != Form.RAMPAGE && !Taste.TREPAR.isOn(p) || !p.horizontalCollision || p.getAbilities().flying || p.isPassenger() || p.isInWater()) return;
        Vec3 v = p.getDeltaMovement();
        p.setDeltaMovement(v.x, p.isShiftKeyDown() ? 0 : Math.max(v.y, CLIMB), v.z);
        p.fallDistance = 0;
    }
}
