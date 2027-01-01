package com.myhunterxh.dossier.duel;

import com.myhunterxh.boss.fight.CueArea;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.system.Weight;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;

/** «La Segunda»: todo lo que le das vuelve un momento después al sitio desde el que se lo diste. Si aún estás ahí, te da a ti y a ella se le quita. */
public final class EchoDuel extends Duel {

    private static final int APART = 8;
    private static final double WIDE = 1.9;

    private int last = -APART;
    private float owes;

    public EchoDuel(Ambush in) { super(in); }

    @Override
    protected void turn(ServerPlayer p) { chase(p, foe()); }

    @Override
    public float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        if (age - last < APART) return amount;
        last = age;
        owes = amount * Weight.factor(Weight.of(p, source), who); // lo que le has quitado, no lo que le habría quitado esa espada a cualquiera
        in.mark(p, CueArea.circle(p.position(), WIDE), NenConfig.COMMON.dossierEcho.get(), NenConfig.COMMON.dossierEchoShare.get());
        return amount;
    }

    @Override
    public void fell(ServerPlayer p, boolean caught) {
        if (!caught || foes.isEmpty()) return;
        foe().heal((float) (owes * NenConfig.COMMON.dossierEchoHeals.get()));
        hint(p, foe(), "hint");
        in.ring(SoundEvents.AMETHYST_BLOCK_CHIME, p.position(), 0.5F);
    }
}
