package com.myhunterxh.dossier.duel;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.entity.CastEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** «Apagón»: a oscuras no se la ve y cuesta darle. Con luz es una persona normal. Mientras no le dé, va apagando las antorchas que tenga cerca, de una en una. */
public final class LanternDuel extends Duel {

    private static final int BRIGHT = 8, REACH = 4;

    private boolean lit = true;

    public LanternDuel(Ambush in) { super(in); }

    @Override
    protected void turn(ServerPlayer p) {
        CastEntity she = foe();
        chase(p, she);
        boolean now = level.getMaxLocalRawBrightness(she.blockPosition()) >= BRIGHT;
        if (now != lit || age == 1) {
            lit = now;
            she.setInvisible(!lit); // y con ella su aura, que sigue encendida por dentro
            in.puff(lit ? ParticleTypes.CRIT : ParticleTypes.LARGE_SMOKE, she.position().add(0, 1, 0), 12, 0.3);
        }
        if (age % NenConfig.COMMON.dossierSnuff.get() == 0) snuff(she);
    }

    /** Apaga la luz de mano que tenga más cerca. La que cuelga del techo o arde en el suelo, no. */
    private void snuff(CastEntity she) {
        BlockPos.findClosestMatch(she.blockPosition(), REACH, 2, pos -> isTorch(level.getBlockState(pos))).ifPresent(pos -> {
            in.out(pos.immutable());
            in.puff(ParticleTypes.SMOKE, pos.getCenter(), 10, 0.1);
            in.ring(SoundEvents.FIRE_EXTINGUISH, pos.getCenter(), 1.4F);
        });
    }

    private static boolean isTorch(BlockState s) {
        return s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.SOUL_WALL_TORCH);
    }

    @Override
    public float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        if (lit) return amount;
        hint(p, who, "hint");
        return amount * NenConfig.COMMON.dossierDark.get().floatValue();
    }

    @Override
    public String phase() { return lit ? "lit" : "dark"; }
}
