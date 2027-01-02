package com.myhunterxh.nen.mau;

import com.myhunterxh.boss.BossArena;
import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.foe.Minds;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.guard.Guard;
import com.myhunterxh.party.Parties;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Lo que una Mau le hace a alguien: a quién puede, cuánto le quita, y cortar, apartar o abrir. A un jefe, una parte. */
public final class MauHits {

    private MauHits() {}

    // ── A quién ───────────────────────────────────────────────────────────────

    /** Ni a los tuyos, ni a la gente de los pueblos, ni a quien no se puede tocar. */
    public static boolean may(ServerPlayer p, @Nullable Entity e) {
        return e instanceof LivingEntity who && who.isAlive() && !who.isSpectator() && !who.isInvulnerable() && !(who instanceof AbstractVillager) && !(who instanceof ArmorStand) && !Aim.friend(p, who)
                && !(who instanceof ServerPlayer other && (!p.canHarmPlayer(other) || !Parties.canFight(p, other)));
    }

    /** A quien mira, si se le puede hacer algo. */
    public static @Nullable LivingEntity target(ServerPlayer p, double range) { return Aim.target(p, range) instanceof LivingEntity e && may(p, e) ? e : null; }

    /** Los que hay a menos de {@code reach} de un punto. */
    public static List<LivingEntity> near(ServerPlayer p, Vec3 at, double reach) {
        return Aim.near(p.serverLevel(), at, reach, p).stream().filter(e -> may(p, e) && e.getBoundingBox().distanceToSqr(at) <= reach * reach).toList();
    }

    // ── Qué les hace ──────────────────────────────────────────────────────────

    /** Lo que quita {@code base} en manos de alguien: la misma cuenta que un Hatsu sin maestría. Después entran la postura, el nivel y la defensa, como siempre. */
    public static float worth(ServerPlayer p, double base) {
        return (float) (base * NenConfig.COMMON.hatsuDamageMultiplier.get() * HatsuTechnique.auraScale(NenCapabilityProvider.get(p).getMaxAura()));
    }

    /** Le pega. {@code id}, la Mau: cuenta como un Hatsu, así que no gasta el Ko. */
    public static boolean hit(ServerPlayer p, String id, LivingEntity e, double base) {
        if (base <= 0) return false;
        boolean[] in = {false};
        HatsuTechnique.asHatsu(id, () -> {
            e.invulnerableTime = 0;
            in[0] = e.hurt(p.damageSources().playerAttack(p), worth(p, base));
        });
        return in[0];
    }

    /** Lo que aguanta: a un jefe le llega la parte que dejan los jefes. */
    public static double share(LivingEntity e) { return Boss.is(e) ? NenConfig.COMMON.hatsuBossControl.get() : 1; }

    /** Quien lo mueve, si es un jefe en su sala. Sus copias y marionetas van como cualquiera. */
    private static @Nullable BossBrain brain(LivingEntity e) { return BossArena.brainOf(e) instanceof BossBrain boss && boss.boss == e ? boss : null; }

    /** Le corta lo que esté haciendo. A un jefe no: se queda un momento con la guardia baja. True si había algo que cortar. */
    public static boolean cut(ServerPlayer p, LivingEntity e) {
        if (Minds.slips(e)) return false;
        BossBrain boss = brain(e);
        if (boss != null) {
            int ticks = (int) Math.round(NenConfig.COMMON.mauLeapHush.get() * share(e));
            if (ticks > 0) boss.hush(ticks);
            return false;
        }
        if (e instanceof ServerPlayer other) return Minds.cut(other, p);
        if (e instanceof AbstractNenNpc foe) {
            boolean busy = foe.mind().isBusy() && !foe.mind().isOpen(); // si se está tambaleando, mejor que siga
            if (busy) foe.mind().stop(false);
            if (foe instanceof NenMentor mentor && mentor.isCharging()) {
                mentor.spill();
                busy = true;
            }
            return busy;
        }
        boolean busy = e.isUsingItem();
        e.stopUsingItem();
        if (e instanceof Creeper creeper && creeper.getSwellDir() > 0) {
            creeper.setSwellDir(-1);
            busy = true;
        }
        return busy;
    }

    /** Lo aparta de un punto. */
    public static void push(LivingEntity e, Vec3 from, double strength, double up) {
        Vec3 way = e.position().subtract(from).multiply(1, 0, 1);
        throwTo(e, way.lengthSqr() < 1.0E-4 ? Vec3.ZERO : way.normalize(), strength, up);
    }

    /** Lo lanza hacia un lado. Quien tiene los pies plantados no se mueve, y lo que resista a los empujones cuenta. */
    public static void throwTo(LivingEntity e, Vec3 way, double strength, double up) {
        if (Minds.slips(e) || e instanceof AbstractNenNpc foe && foe.mind().isPlanted()) return;
        double in = share(e) * (1 - Math.min(1, e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)));
        e.push(way.x * strength * in, up * in, way.z * strength * in);
        e.hurtMarked = true;
    }

    /** No puede cubrirse ni apartarse en un momento. */
    public static void open(ServerPlayer p, LivingEntity e, int ticks) {
        if (Minds.slips(e)) return;
        int real = (int) Math.round(ticks * share(e));
        if (brain(e) instanceof BossBrain boss && real > 0) boss.hush(real);
        Guard.opens(e, p, real);
        NenControl.bind(e, ticks);
    }
}
