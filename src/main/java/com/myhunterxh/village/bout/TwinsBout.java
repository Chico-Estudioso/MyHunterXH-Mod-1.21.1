package com.myhunterxh.village.bout;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

/**
 * Lo que le haces a uno cura al otro, un momento después. Si en ese momento también le das al otro, no se cura ninguno. Quien ha caído se vuelve a levantar si su
 * gemelo le cura lo bastante, pero solo una vez: sin saberlo cuesta el doble, y se acaba.
 */
public final class TwinsBout extends Bout {

    private static final int SWAP = 110, PINCER = 130;
    /** La parte de la vida con la que se vuelve a levantar. */
    private static final double RISES = 0.3;

    /** Lo que le van a curar a cada uno, y cuándo. */
    private final float[] owed = new float[2], banked = new float[2];
    private final int[] due = new int[2];
    /** Quién se ha levantado ya. */
    private final boolean[] risen = new boolean[2];
    /** La vida que tenía cada uno antes del golpe de este momento, o -1 si no le han dado. */
    private final float[] before = {-1, -1};
    private int front;

    public TwinsBout(Call call) { super(call); }

    @Override
    protected void turn(ServerPlayer p) {
        for (int i = 0; i < 2; i++) if (before[i] >= 0) struck(p, i);
        for (int i = 0; i < 2; i++) if (owed[i] > 0 && age >= due[i]) heal(i);
        if (age % SWAP == 0) front = 1 - front;
        if (isDown(foes.get(front))) front = 1 - front;
        for (int i = 0; i < 2; i++) {
            CastEntity f = foes.get(i);
            if (isDown(f)) continue;
            if (i == front) {
                chase(p, f);
                continue;
            }
            // El otro espera detrás, a unos pasos.
            f.setTarget(null);
            if (age % 10 != 0) continue;
            Vec3 to = inside(p.position().add(flat(f.position().subtract(p.position())).scale(3.5)));
            f.getNavigation().moveTo(to.x, to.y, to.z, 1);
            f.getLookControl().setLookAt(p);
        }
        // Los dos a la vez, en aspa.
        if (age % PINCER == 0 && foes.stream().noneMatch(Bout::isDown)) {
            sound(mid, SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F);
            for (CastEntity f : foes) {
                f.triggerAnim("attack");
                Vec3 way = flat(p.position().subtract(f.position()));
                float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
                mark(p, CueArea.line(feet(p).subtract(way.scale(4)), yaw, 8, 2.2), 24, NenConfig.COMMON.tourneyPincer.get());
            }
        }
    }

    /** Le llega lo que le han quitado al otro. */
    private void heal(int i) {
        CastEntity to = foes.get(i), from = foes.get(1 - i);
        float much = owed[i];
        owed[i] = 0;
        for (int s = 0; s <= 10; s++) burst(Dust.of(round.type.getColor(), 1), from.position().add(0, 1, 0).lerp(to.position().add(0, 1, 0), s / 10.0), 1, 0.03, 0);
        burst(ParticleTypes.HEART, to.position().add(0, 2.1, 0), 3, 0.3, 0);
        sound(to.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.1F);
        if (!isDown(to)) {
            to.heal(much);
            return;
        }
        banked[i] += much;
        if (risen[i] || banked[i] < to.getMaxHealth() * RISES) return;
        risen[i] = true;
        to.setPosture(Posture.NONE);
        to.setHealth(banked[i]);
        banked[i] = 0;
        sound(to.position(), SoundEvents.SHIELD_BLOCK, 0.7F);
    }

    @Override
    protected float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        int me = foes.indexOf(who);
        if (before[me] < 0) before[me] = who.getHealth();
        return amount;
    }

    /** Lo que de verdad le han quitado, ya contada su defensa: eso es lo que le llega al otro, y no el golpe entero. */
    private void struck(ServerPlayer p, int me) {
        CastEntity who = foes.get(me), twin = foes.get(1 - me);
        float lost = before[me] - who.getHealth();
        before[me] = -1;
        if (lost <= 0) return;
        if (owed[me] > 0) { // al otro le acaban de dar: esta vez, nadie cura a nadie
            owed[0] = owed[1] = 0;
            return;
        }
        if (owed[1 - me] == 0) due[1 - me] = age + NenConfig.COMMON.tourneyWindow.get();
        owed[1 - me] += lost * NenConfig.COMMON.tourneyHeal.get().floatValue();
        if (twin.getHealth() < twin.getMaxHealth()) hint(p, who);
    }

    @Override
    protected boolean falls(ServerPlayer p, CastEntity who) {
        banked[foes.indexOf(who)] = 0;
        return true;
    }

    /** A cuál hay que darle ahora para que no se cure nadie. Para quien lo juega en la CI. */
    public CastEntity owing() { return owed[0] > 0 ? foes.get(0) : owed[1] > 0 ? foes.get(1) : null; }

    @Override
    protected String how() { return owed[0] > 0 || owed[1] > 0 ? "owed" : "even"; }
}
