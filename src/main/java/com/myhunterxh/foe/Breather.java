package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.nen.NenTechnique;
import net.minecraft.server.level.ServerPlayer;

/**
 * Le queda poca aura y nadie lo mira: se para y la apaga del todo para recuperarla deprisa. En Zetsu no tiene defensa, así que quien no le dé ese rato, y
 * aparezca donde está, se lo encuentra vendido.
 */
final class Breather extends Move {

    private static final int MOST = 100;

    private final Tactics tactics;
    private int seen;

    Breather(AbstractNenNpc foe, ServerPlayer p, Tactics tactics) {
        super(foe, p);
        this.tactics = tactics;
        foe.getNavigation().stop();
        foe.triggerAnim("neutral");
        tactics.stance(NenTechnique.ZETSU);
        ModSounds.play(foe, ModSounds.ZETSU, 1.0F, 1.0F);
        tactics.advise(p, "foe_zetsu");
    }

    @Override
    boolean tick() {
        tactics.gain(NenConfig.COMMON.tacticZetsuBack.get() / 20);
        seen = foe.distanceTo(p) < 16 && foe.hasLineOfSight(p) ? seen + 1 : 0;
        return ++age < MOST && tactics.left() < 0.8 && seen < Watch.delay(Minds.level(foe)); // tarda lo suyo en volver a cubrirse
    }

    @Override
    void end(boolean done) {
        if (!foe.isAlive()) return;
        tactics.stance(NenTechnique.TEN);
        ModSounds.play(foe, ModSounds.TEN, 0.8F, 1.0F);
    }

    @Override
    boolean breaks(double share) { return true; }
}
