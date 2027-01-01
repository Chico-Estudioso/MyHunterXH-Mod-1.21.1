package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.nen.NenTechnique;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/**
 * Se cubre: planta los pies y se pone en Ken. Casi no le entra nada y no se le empuja, pero se le va el aura, y con cada golpe más. Si le pegas, devuelve uno
 * al momento. Se le gana dejándolo, que no le dura, o rompiéndosela con un Ko.
 */
final class Cover extends Move {

    /** Ticks que pasan desde que le das hasta que te la devuelve. */
    static final int ANSWERS = 8;
    private static final double REACH = 3.2;

    private final Tactics tactics;
    /** Se cubre de algo que se está cargando: aguanta hasta que salga. */
    private final boolean waiting;
    private int back = -1, after;
    private boolean told;

    Cover(AbstractNenNpc foe, ServerPlayer p, Tactics tactics, boolean waiting) {
        super(foe, p);
        this.tactics = tactics;
        this.waiting = waiting;
        foe.getNavigation().stop();
        foe.setDeltaMovement(Vec3.ZERO);
        foe.triggerAnim("wind_gather");
        tactics.stance(NenTechnique.KEN);
        ModSounds.play(foe, ModSounds.KEN, 0.9F, 1.0F);
        tactics.advise(p, "foe_ken");
    }

    @Override
    boolean tick() {
        NenConfig c = NenConfig.COMMON;
        age++;
        face(p.getEyePosition());
        tactics.spend(c.tacticKenCost.get() / 20);
        if (back > 0 && --back == 0) {
            strikes();
            return false;
        }
        if (tactics.isOut()) return false;
        if (waiting && back < 0 && !Minds.isCharging(p, foe) && ++after > 10) return false;
        return age < c.tacticKenTicks.get() || back > 0;
    }

    /** Le han dado mientras se cubría. */
    void takes(ServerPlayer by, boolean close) {
        tactics.spend(NenConfig.COMMON.tacticKenBlow.get());
        if (!told) {
            told = true;
            by.displayClientMessage(Component.translatable("combat.myhunterxh.foe_ken", foe.getDisplayName()), true);
        }
        if (!close || back >= 0 || by != p) return;
        back = ANSWERS;
        foe.triggerAnim("wind_jab");
    }

    /** El golpe de vuelta ya no lo da cubierto: así pega lo de siempre. */
    private void strikes() {
        tactics.stance(NenTechnique.TEN);
        tactics.strikes();
        foe.swing(InteractionHand.MAIN_HAND);
        if (foe.distanceTo(p) <= REACH && foe.hasLineOfSight(p)) p.hurt(foe.damageSources().mobAttack(foe), bite(NenConfig.COMMON.tacticKenHit.get()));
    }

    @Override
    void end(boolean done) {
        if (!foe.isAlive()) return;
        tactics.stance(NenTechnique.TEN);
        if (back != 0) foe.triggerAnim("neutral"); // si ha devuelto el golpe, que se le vea
        ModSounds.play(foe, ModSounds.STANCE_OFF, 0.6F, 1.0F);
    }
}
