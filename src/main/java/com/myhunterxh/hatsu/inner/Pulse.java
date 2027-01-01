package com.myhunterxh.hatsu.inner;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenFlavor;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

/** Pulso perfecto: un rato con un aro que se cierra en la mira a cada latido ({@code client/hud/PulseOverlay}). El Hatsu que sale justo en uno no gasta aura y pega más. */
public final class Pulse {

    public static final String ID = "perfect_pulse";
    public static final int COLOR = 0xFFD23C;
    /** Lo más que se le perdona a quien va con retraso, en ticks. */
    private static final int LAG = 20;

    private Pulse() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    public static boolean isOpen(Player p) { return p.hasEffect(ModEffects.PERFECT_PULSE); }

    public static void open(ServerPlayer p) { p.addEffect(new MobEffectInstance(ModEffects.PERFECT_PULSE, cfg().pulseTicks.get(), 0, false, false, true)); }

    /** Ticks hasta el latido más cercano, antes o después. Van con el reloj del mundo, que es el mismo en los dos lados. */
    public static long distance(long gameTime) {
        int every = cfg().pulseEvery.get();
        long phase = Math.floorMod(gameTime, (long) every);
        return Math.min(phase, every - phase);
    }

    public static boolean isBeat(long gameTime) { return distance(gameTime) <= cfg().pulseMargin.get(); }

    /** ¿Sale esa técnica justo en un latido? Se juzga con el reloj de quien la lanza: el aviso tarda en llegar. */
    public static boolean isOnBeat(ServerPlayer p, HatsuTechnique tech) {
        return isOpen(p) && !tech.id().equals(ID) && isBeat(p.serverLevel().getGameTime() - Math.min(LAG, Math.round(p.connection.latency() / 50.0F)));
    }

    /** Lo que se multiplica su daño. */
    public static float power(boolean onBeat) { return onBeat ? 1 + cfg().pulseBonus.get().floatValue() : 1; }

    /** Ha salido en el latido: que se note. */
    public static void landed(ServerPlayer p) {
        HatsuLook.blow(p, ID).lasts(cfg().pulseEvery.get()).again().send();
        HatsuLook.sparks(ID, () -> NenFlavor.shockwave(p.serverLevel(), p.position().add(0, 0.1, 0), COLOR, 3.5F));
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.0F, 1.8F);
        p.displayClientMessage(Component.translatable("hatsu.myhunterxh.perfect_pulse.hit"), true);
    }
}
