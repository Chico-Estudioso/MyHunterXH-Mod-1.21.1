package com.myhunterxh.village.bout;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

/** No para quieta: se esconde con In y tira piedras desde donde no se la ve. Con el Gyo se la encuentra, y del susto se queda un momento sin defensa. */
public final class HidesBout extends Bout {

    private static final int SHOWN = 50, HIDDEN = 160, THROW = 45, STUN = 60, SHY = 100, SLIP = 40;
    private static final double FIND = 14;

    private boolean hidden;
    private int since, open, brave, slipped;
    private double side = 1;

    public HidesBout(Call call) { super(call); }

    @Override
    protected void turn(ServerPlayer p) {
        CastEntity she = foe();
        if (isDown(she)) return;
        if (age == 1) hide(she); // empieza ya escondida
        if (open > 0) {
            if (--open == 0) {
                she.setPosture(Posture.NONE);
                brave = age + SHY; // no se vuelve a esconder enseguida
            }
            return;
        }
        if (hidden && sees(p) && she.distanceTo(p) < FIND && p.hasLineOfSight(she)) {
            show(she);
            open = STUN;
            she.getNavigation().stop();
            she.setPosture(Posture.KNEEL);
            sound(she.position(), SoundEvents.PLAYER_ATTACK_CRIT, 1.2F);
            p.displayClientMessage(com.myhunterxh.village.Tourney.tr("found"), true);
            return;
        }
        if (age - since > (hidden ? HIDDEN : SHOWN) && (hidden || age > brave)) {
            if (hidden) show(she);
            else hide(she);
        }
        // Da vueltas alrededor de quien juega, sin dejarse coger.
        if (random.nextInt(90) == 0) side = -side;
        if (age % 8 == 0) {
            Vec3 off = flat(she.position().subtract(p.position())), round = new Vec3(-off.z, 0, off.x).scale(side);
            Vec3 to = inside(p.position().add(off.scale(hidden ? 6.5 : 4.5)).add(round.scale(4)));
            she.getNavigation().moveTo(to.x, to.y, to.z, hidden ? 0.9 : 1.05);
        }
        she.getLookControl().setLookAt(p);
        if (hidden && age % 12 == 0) burst(ParticleTypes.POOF, she.position().add(0, 0.1, 0), 1, 0.1, 0.01); // el polvo que levanta
        if (age % THROW == 0) {
            she.triggerAnim("cast");
            sound(she.position(), SoundEvents.SNOWBALL_THROW, 0.6F);
            Vec3 from = she.position().add(0, 1.4, 0), to = feet(p);
            for (int i = 0; i <= 8; i++) burst(ParticleTypes.CRIT, from.lerp(to, i / 8.0).add(0, Math.sin(i * Math.PI / 8) * 1.5, 0), 1, 0.02, 0);
            mark(p, CueArea.circle(to, 1.9), 20, NenConfig.COMMON.tourneyStone.get());
        }
    }

    /** Sin que se la vea no se le dibuja el aura, pero sigue teniéndola: apagársela la dejaría sin defensa, y a ciegas se le haría más daño que de frente. */
    private void hide(CastEntity she) {
        hidden = true;
        since = age;
        smoke(she.position());
        she.setInvisible(true);
    }

    /** Le han dado a ciegas: se escurre hacia un lado, y hay que volver a buscarla. */
    private void slip(CastEntity she) {
        slipped = age;
        burst(ParticleTypes.POOF, she.position().add(0, 0.6, 0), 8, 0.3, 0.02);
        double a = random.nextDouble() * Math.PI * 2;
        Vec3 to = inside(she.position().add(Math.cos(a) * 5, 0, Math.sin(a) * 5));
        she.setPos(to.x, to.y, to.z);
        she.getNavigation().stop();
    }

    private void show(CastEntity she) {
        hidden = false;
        since = age;
        she.setInvisible(false);
        burst(ParticleTypes.CRIT, she.position().add(0, 1, 0), 12, 0.3, 0.1);
    }

    @Override
    protected float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        if (open > 0) return amount * NenConfig.COMMON.tourneyOpen.get().floatValue();
        if (!hidden) return amount;
        hint(p, who);
        if (age - slipped > SLIP) slip(who);
        return amount * NenConfig.COMMON.tourneyHidden.get().floatValue();
    }

    @Override
    protected String how() { return open > 0 ? "open" : hidden ? "hidden" : "shown"; }
}
