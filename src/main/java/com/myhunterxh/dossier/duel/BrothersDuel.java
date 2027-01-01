package com.myhunterxh.dossier.duel;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.plot.Cast;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;

/** Los tres hermanos: lo que le haces a uno lo sufre el que esté más lejos, y le duele la mitad. Juntos, cada cual aguanta lo suyo. Pelea uno y los otros dan vueltas. */
public final class BrothersDuel extends Duel {

    private static final double RING = 8, STRAY = 24;
    private static final int TURN = 160;

    private int whose;
    private boolean passing;

    public BrothersDuel(Ambush in) { super(in); }

    @Override
    public void begin(ServerPlayer p, int danger) {
        for (Cast cast : rogue.who) {
            CastEntity c = enter(p, cast, Math.max(1, danger - 1));
            c.toughen(NenConfig.COMMON.dossierHealth.get() * NenConfig.COMMON.dossierBrothers.get(), NenConfig.COMMON.dossierDamage.get());
            c.setNoAi(false);
        }
    }

    @Override
    protected void turn(ServerPlayer p) {
        if (age % TURN == 0) whose++;
        for (int i = 0; i < foes.size(); i++) {
            CastEntity f = foes.get(i);
            if (i == whose % foes.size()) {
                chase(p, f);
                continue;
            }
            f.setTarget(null);
            if (age % 10 != 0) continue;
            if (f.distanceTo(p) > STRAY) { // se ha quedado atrás, y es quien se lleva los golpes: que se le pueda ver
                Vec3 back = in.room(p.position(), RING);
                f.moveTo(back.x, back.y, back.z);
                in.cloud(back);
                continue;
            }
            double a = age * 0.01 + i * Math.PI * 2 / 3;
            Vec3 to = in.fits(p.position().add(Math.cos(a) * RING, 0, Math.sin(a) * RING));
            if (to != null) f.getNavigation().moveTo(to.x, to.y, to.z, 1.1);
            f.getLookControl().setLookAt(p);
        }
    }

    @Override
    public float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        if (passing) return amount;
        CastEntity far = foes.stream().filter(f -> f != who && f.isAlive()).max(Comparator.comparingDouble(f -> f.distanceToSqr(who))).orElse(null);
        if (far == null || far.distanceTo(who) <= NenConfig.COMMON.dossierApart.get()) return amount;
        passing = true;
        far.hurt(source, amount * NenConfig.COMMON.dossierShared.get().floatValue());
        passing = false;
        Vec3 from = who.position().add(0, 1, 0), to = far.position().add(0, 1, 0);
        for (int i = 0; i <= 12; i++) in.puff(Dust.of(rogue.type.getColor(), 0.9F), from.lerp(to, i / 12.0), 1, 0.02);
        hint(p, who, "hint");
        return 0;
    }

    @Override
    public String phase() { return "left" + foes.size(); }
}
