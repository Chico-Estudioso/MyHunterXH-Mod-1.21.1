package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.guard.Guard;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

/**
 * Te para: ha visto que pegas siempre al mismo compás y levanta la guardia justo cuando toca el siguiente. Si llega, casi no le entra y quien se queda abierto
 * eres tú. Se le gana cambiando de compás: para al aire, y el que se queda vendido es él. No lee las teclas: cuenta los ticks de tus golpes de antes.
 */
final class Parry extends Move {

    /** Ticks que se adelanta al golpe que espera, y los que aguanta con la guardia en alto. */
    static final int AHEAD = 4;
    private static final int LASTS = 9;

    private final Tactics tactics;
    private boolean met;

    Parry(AbstractNenNpc foe, ServerPlayer p, Tactics tactics) {
        super(foe, p);
        this.tactics = tactics;
        foe.getNavigation().stop();
        foe.setDeltaMovement(Vec3.ZERO);
        foe.triggerAnim("wind_gather");
        tactics.stance(NenTechnique.KEN);
        ModSounds.play(foe, ModSounds.KEN, 0.8F, 1.3F);
        tactics.advise(p, "foe_parry");
    }

    @Override
    boolean tick() {
        face(p.getEyePosition());
        return !met && ++age < LASTS;
    }

    /** Le ha llegado un golpe con la guardia en alto. Solo se queda abierto quien se lo da de cerca. */
    void takes(boolean close) {
        if (met || !close) return;
        met = true;
        Guard.ring(foe, p);
        if (Guard.opens(p, foe, NenConfig.COMMON.guardOpenTicks.get())) p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_parry", foe.getDisplayName()), true);
    }

    @Override
    void end(boolean done) {
        if (!foe.isAlive()) return;
        tactics.stance(NenTechnique.TEN);
        if (done && !met) foe.mind().does(Open.reels(foe, p, tactics, NenConfig.COMMON.guardFeint.get()));
        else foe.triggerAnim("neutral");
    }
}
