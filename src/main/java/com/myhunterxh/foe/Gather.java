package com.myhunterxh.foe;

import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NpcFeat;
import net.minecraft.server.level.ServerPlayer;

/** Avisa de lo que va a hacer, parado mientras dura el gesto: ni anda ni pega, y se le puede pegar. Lo que venga después lo pone su combate. */
final class Gather extends Move {

    private final NpcFeat feat;

    Gather(AbstractNenNpc foe, ServerPlayer p, NpcFeat feat) {
        super(foe, p);
        this.feat = feat;
        foe.getNavigation().stop();
        foe.perform(feat);
    }

    @Override
    boolean tick() {
        foe.getNavigation().stop();
        face(p.getEyePosition());
        return ++age < feat.ticks;
    }
}
