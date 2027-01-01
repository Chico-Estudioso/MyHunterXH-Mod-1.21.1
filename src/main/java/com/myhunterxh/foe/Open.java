package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;

/**
 * Se queda abierto: ha fallado su golpe fuerte, le han roto la guardia o se ha quedado sin aura. Tambaleándose, ni anda ni pega, y todo le duele más. Es
 * cuando se le gana. Sigue en Ten por dentro: sin postura, a un nivel alto cualquier golpe lo mataría.
 */
final class Open extends Move {

    private final Tactics tactics;
    private final int ticks;
    /** Se ha quedado sin aura: al acabar recupera una parte. */
    private final boolean spent;

    private Open(AbstractNenNpc foe, ServerPlayer p, Tactics tactics, int ticks, int grade, boolean spent) {
        super(foe, p);
        this.tactics = tactics;
        this.ticks = ticks;
        this.spent = spent;
        foe.getNavigation().stop();
        foe.triggerAnim("stagger");
        if (grade > 0) foe.addEffect(new MobEffectInstance(ModEffects.EXPOSED, ticks, grade - 1));
    }

    /** Ha fallado, o le han roto la guardia. */
    static Open reels(AbstractNenNpc foe, ServerPlayer p, Tactics tactics, int ticks) { return new Open(foe, p, tactics, ticks, NenConfig.COMMON.tacticOpen.get(), false); }

    static Open spent(AbstractNenNpc foe, ServerPlayer p, Tactics tactics) {
        NenConfig c = NenConfig.COMMON;
        Open it = new Open(foe, p, tactics, c.tacticSpent.get(), c.tacticSpentOpen.get(), true);
        ModSounds.play(foe, ModSounds.COLLAPSE, 0.9F, 1.1F);
        p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_spent", foe.getDisplayName()), true);
        tactics.advise(p, "foe_spent");
        return it;
    }

    @Override
    boolean tick() {
        if (++age % 6 == 1) level.sendParticles(ParticleTypes.SMOKE, foe.getX(), foe.getY(0.6), foe.getZ(), spent ? 5 : 2, 0.25, 0.4, 0.25, 0.01);
        return age < ticks;
    }

    @Override
    void end(boolean done) {
        if (spent) tactics.gain(NenConfig.COMMON.tacticSpentBack.get());
        if (foe.isAlive()) foe.triggerAnim("neutral");
    }
}
