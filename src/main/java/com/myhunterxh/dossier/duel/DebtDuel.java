package com.myhunterxh.dossier.duel;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;

/** «El Usurero»: cada golpe que falla se lo guarda para el siguiente. Cuando acierta cobra lo que haya, y se queda sin nada un momento: es mejor dejarle cobrar pronto. */
public final class DebtDuel extends Duel {

    private static final int EVERY = 46, WARN = 16;
    private static final double REACH = 5, CLOSE = 2.4;

    private int debt, open;

    public DebtDuel(Ambush in) { super(in); }

    @Override
    public void begin(ServerPlayer p, int danger) {
        super.begin(p, danger);
        foe().alone();
    }

    @Override
    protected void turn(ServerPlayer p) {
        CastEntity he = foe();
        if (open > 0) {
            if (--open == 0) he.setPosture(Posture.NONE);
            return;
        }
        he.getLookControl().setLookAt(p);
        double far = he.distanceTo(p);
        if (age % 10 == 0) {
            if (far > CLOSE) he.getNavigation().moveTo(p, 1.15);
            else he.getNavigation().stop();
        }
        if (debt > 0 && age % 5 == 0) in.puff(ParticleTypes.ENCHANTED_HIT, he.position().add(0, 1.2, 0), debt * 2, 0.45);
        if (age % EVERY != 0 || far > REACH || p.isCreative()) return;
        he.triggerAnim("attack");
        in.mark(p, CueArea.circle(p.position(), 1.9), WARN, owed());
    }

    /** La parte de la vida que quita el siguiente. */
    public double owed() { return NenConfig.COMMON.dossierDebtFirst.get() + debt * NenConfig.COMMON.dossierDebtEach.get(); }

    @Override
    public void fell(ServerPlayer p, boolean caught) {
        if (foes.isEmpty()) return;
        CastEntity he = foe();
        if (!caught) {
            debt = Math.min(NenConfig.COMMON.dossierDebtMost.get(), debt + 1);
            in.ring(SoundEvents.NOTE_BLOCK_BELL.value(), he.position(), 0.6F + 0.15F * debt);
            p.displayClientMessage(rogue.tr("owes", debt), true);
            return;
        }
        debt = 0;
        open = NenConfig.COMMON.dossierOpenTicks.get();
        he.getNavigation().stop();
        he.setPosture(Posture.KNEEL);
        p.displayClientMessage(rogue.tr("paid"), true);
    }

    @Override
    public float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        if (open > 0) return amount * NenConfig.COMMON.dossierOpen.get().floatValue();
        hint(p, who, "hint");
        return amount * NenConfig.COMMON.dossierGuard.get().floatValue();
    }

    public int debt() { return debt; }

    @Override
    public String phase() { return open > 0 ? "open" : "debt" + debt; }
}
