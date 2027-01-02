package com.myhunterxh.dossier.duel;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

/**
 * «La Estatua»: dentro de su círculo casi no le duele, pero un golpe a la carrera la mueve. Fuera, se cae al suelo un momento, y entonces duele el doble. Desde el
 * centro golpea el suelo donde estés.
 */
public final class StillDuel extends Duel {

    public static final double CIRCLE = 3.2;
    private static final int EVERY = 55, WARN = 22, CALM = 14, LOST = 160, SETTLES = 30;

    private Vec3 centre = Vec3.ZERO;
    private int open, struck = -CALM, out, home, blows;

    public StillDuel(Ambush in) { super(in); }

    @Override
    public void begin(ServerPlayer p, int danger) {
        super.begin(p, danger);
        foe().alone();
        foe().plant(); // el empujón de cualquier golpe la sacaría igual: a ella solo la mueve lo de abajo
        centre = foe().position();
    }

    @Override
    protected void turn(ServerPlayer p) {
        CastEntity she = foe();
        if (age % 6 == 0) circle();
        double off = she.position().subtract(centre).horizontalDistance();
        if (open > 0) {
            if (--open == 0) she.setPosture(Posture.NONE);
            return;
        }
        if (off > CIRCLE && out == 0 && age - struck > CALM) { // la ha movido otra cosa: de su círculo solo la saca un golpe a la carrera
            Vec3 edge = centre.add(flat(she.position().subtract(centre)).scale(CIRCLE - 0.1));
            she.setPos(edge.x, she.getY(), edge.z);
            she.setDeltaMovement(0, Math.min(0, she.getDeltaMovement().y), 0);
            she.hurtMarked = true;
            off = CIRCLE - 0.1;
        }
        if (off > CIRCLE) {
            home = 0;
            if (out++ == 0) { // la primera vez que se ve fuera
                open = NenConfig.COMMON.dossierOpenTicks.get();
                she.setPosture(Posture.KNEEL);
                in.ring(SoundEvents.SHIELD_BREAK, she.position(), 0.8F);
                p.displayClientMessage(rogue.tr("out"), true);
                return;
            }
            if (out > LOST) { // no encuentra el camino: pinta otro
                centre = she.position();
                out = 0;
                return;
            }
        } else if (out > 0 && (off < 0.8 || ++home > SETTLES)) out = 0; // vale con volver a pisarlo un momento: con alguien en medio no llegaría nunca
        if (off > 0.6 && age - struck > CALM && age % 10 == 0) she.getNavigation().moveTo(centre.x, centre.y, centre.z, 0.9);
        she.getLookControl().setLookAt(p);
        if (age % EVERY != 0 || off > CIRCLE) return;
        she.triggerAnim("attack");
        double share = NenConfig.COMMON.dossierStomp.get();
        if (++blows % 3 == 0) in.mark(p, CueArea.ring(centre, CIRCLE, CIRCLE + 3.5), WARN + 6, share);
        else in.mark(p, CueArea.circle(p.position(), 2.2), WARN, share);
    }

    private void circle() {
        for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            in.puff(Dust.of(rogue.type.getColor(), 1), centre.add(Math.cos(a) * CIRCLE, 0.1, Math.sin(a) * CIRCLE), 1, 0.02);
        }
    }

    @Override
    public float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        if (open > 0) return amount * NenConfig.COMMON.dossierOpen.get().floatValue();
        if (out > 0 && who.position().subtract(centre).horizontalDistance() > CIRCLE) return amount;
        // Lo que llega a la carrera la saca; a pie casi no la mueve, y vuelve a su sitio. Vale igual para un golpe, para un Hatsu y para algo lanzado: como los
        // Hatsus son lo que más se usa, si la sacaran solos no habría nada que descubrir.
        // Mientras vuelve de haberse caído no hay quien la pare: hasta que no se planta, no se la puede sacar otra vez.
        boolean runs = p.isSprinting();
        if (out == 0) {
            if (runs) {
                struck = age;
                who.getNavigation().stop();
            }
            Vec3 push = flat(who.position().subtract(p.position())).scale(NenConfig.COMMON.dossierPush.get() * (runs ? 1 : NenConfig.COMMON.dossierNudge.get()));
            who.setDeltaMovement(push.x, runs ? 0.1 : 0, push.z);
            who.hurtMarked = true;
        }
        hint(p, who, "hint");
        return amount * NenConfig.COMMON.dossierStill.get().floatValue();
    }

    @Override
    public String phase() { return open > 0 ? "open" : "shut"; }
}
