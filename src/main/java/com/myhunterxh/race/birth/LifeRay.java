package com.myhunterxh.race.birth;

import com.myhunterxh.common.Decimals;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuCastMode;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuMastery;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Rayo vital, el de las personas. Mientras toca a alguien se va calentando: cada segundo da un golpe más que el anterior, y cada golpe pega más y
 * cuesta otro trozo de la vida de quien lo lanza. Se corta al quedarse en un corazón. Mientras dura y un momento después no se cura con nada.
 */
final class LifeRay extends BirthHatsu {

    private static final int RED = 0xFF3B52, WHITE = 0xFFE9D6;
    /** Cada cuántos ticks se cuenta a quién le está dando. */
    private static final int SEEN = 4;

    LifeRay() { super("rayo_vital", Race.HUMANA, NenType.EMITTER); }

    @Override
    int rest() { return cfg().birthRayRest.get(); }

    /** Cuanto más ha durado, más tarda en volver. */
    @Override
    public int restTicks(INenCapability cap) { return super.restTicks(cap) + (int) Math.round(cap.race().heat() * cfg().birthRayRestMore.get()); }

    @Override
    Object[] priceArgs(INenCapability cap) { return new Object[] {Decimals.of(cfg().birthRayLife.get() * 100)}; }

    @Override
    public String mark(INenCapability cap) { return "♥"; }

    @Override
    public boolean canPay(Player p, INenCapability cap) { return canBleed(p); }

    @Override
    public HatsuCastMode castMode() { return HatsuCastMode.CHANNELED; }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) { return onChannelTick(p, cap, 0); }

    @Override
    public boolean onChannelTick(ServerPlayer p, INenCapability cap, int elapsed) {
        RaceState s = cap.race();
        if (elapsed == 0) {
            if (!canBleed(p)) return fail(p, "no_life");
            s.setHeat(0);
        }
        s.dontHeal(p.level().getGameTime() + cfg().birthRayDry.get() * 20);
        LivingEntity t = Aim.target(p, cfg().birthRayRange.get());
        if (elapsed % 2 == 0) {
            Vec3 to = t != null ? t.getBoundingBox().getCenter() : Aim.point(p, cfg().birthRayRange.get());
            HatsuLook.before(() -> NenFlavor.tether(p.serverLevel(), NenFlavor.handPos(p), to, Dust.of(elapsed % 4 == 0 ? RED : WHITE, 1.1F), 0.45));
        }
        // Entre golpe y golpe, a quién le está dando: el rayo se para en él.
        if (elapsed % SEEN == 0) look(p, t, s).touch().send();
        if (t == null) return true;
        int heat = s.heat(), second = Math.min(heat / 20, cfg().birthRayTop.get() - 1);
        s.setHeat(heat + 1);
        if (!strikes(heat, second + 1)) return true;
        if (!canBleed(p)) return false;
        bleed(p, (float) (p.getMaxHealth() * cfg().birthRayLife.get()) * HatsuMastery.heldMult(cap, id(), elapsed));
        Vec3 still = t.getDeltaMovement(); // no empuja: si no, se iría él solo de quien lo recibe
        t.invulnerableTime = 0;
        t.hurt(p.damageSources().playerAttack(p), scaled((float) (cfg().birthRayDamage.get() * (1 + cfg().birthRayMore.get() * second))));
        t.setDeltaMovement(still);
        NenProjectile.visualBolt(p, type(), RED, t).drawnAmong(id()); // no se ve, pero toca
        look(p, t, s).pulse().send();
        HatsuLook.before(() -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.WARDEN_HEARTBEAT, 0.7F, 1.1F + second * 0.12F));
        return true;
    }

    /** Lo que se ve de él: lo caliente que está y a quién le da. */
    private HatsuLook.Blow look(ServerPlayer p, LivingEntity t, RaceState s) {
        HatsuLook.Blow blow = HatsuLook.blow(p, id()).reach(cfg().birthRayRange.get()).charge(Math.min(1, s.heat() / (20F * cfg().birthRayTop.get())));
        return t == null ? blow : blow.on(t);
    }

    /** ¿Toca golpe en este tick, si en este segundo da {@code many} repartidos por igual? */
    static boolean strikes(int heat, int many) {
        int at = heat % 20;
        return at == 0 || at * many / 20 != (at - 1) * many / 20;
    }
}
