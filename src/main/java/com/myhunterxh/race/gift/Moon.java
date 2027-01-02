package com.myhunterxh.race.gift;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * La luna manda, de los hombres lobo: cada fase les da una cosa, de un amanecer al siguiente. Donde no hay luna, nada. Lo que quita la luna llena, que
 * esa noche no dejen de verles el aura, está en {@link Races#cannotHide}.
 */
public enum Moon {
    /** Luna llena: los golpes le quitan menos. */
    AGUANTE,
    /** Casi llena: corre más. */
    VELOCIDAD,
    /** Media luna: huele más lejos. */
    OLFATO,
    /** Fina o nueva: lo notan desde más cerca. */
    SIGILO;

    /** La de hoy, o null donde no hay. */
    public static @Nullable Moon of(Level level) {
        return level.dimensionType().hasSkyLight() && !level.dimensionType().hasFixedTime() ? ofPhase(level.getMoonPhase()) : null;
    }

    public static Moon ofPhase(int phase) {
        return switch (phase) {
            case 0 -> AGUANTE;
            case 1, 7 -> VELOCIDAD;
            case 2, 6 -> OLFATO;
            default -> SIGILO;
        };
    }

    /** ¿Es lo que le toca hoy a ese? */
    public boolean rules(LivingEntity who) { return Races.of(who) == Race.LOBO && of(who.level()) == this; }

    private String key() { return "race.myhunterxh.moon." + name().toLowerCase(Locale.ROOT); }

    public Component label() { return Component.translatable(key()); }

    /** Lo que da, con su cifra. */
    public Component text() {
        NenConfig c = NenConfig.COMMON;
        return Component.translatable(key() + ".desc", switch (this) {
            case AGUANTE -> percent(c.raceMoonHurt.get());
            case VELOCIDAD -> percent(c.raceMoonStride.get() + c.raceStride.get());
            case OLFATO -> Math.round(c.raceSmell.get() * c.raceMoonSmell.get());
            case SIGILO -> percent(c.raceMoonHush.get());
        });
    }

    private static long percent(double part) { return Math.round(part * 100); }

    /** Cada segundo: si ha cambiado, se lo cuenta. */
    public static void tick(ServerPlayer p, RaceState s) {
        Moon now = of(p.level());
        if (now == null) return;
        s.tryOut(1 << now.ordinal());
        if (s.turns(now)) p.displayClientMessage(Component.translatable("race.myhunterxh.moon.now", now.label(), now.text()), false);
    }

    /** Parte que le quitan los golpes. */
    static double hurt(LivingEntity who) { return AGUANTE.rules(who) ? 1 - NenConfig.COMMON.raceMoonHurt.get() : 1; }

    /** Lo que corre de más, además de su zancada. */
    public static double stride(Player p) { return VELOCIDAD.rules(p) ? NenConfig.COMMON.raceMoonStride.get() : 0; }

    /** Por cuánto se multiplica lo lejos que huele. */
    public static double smell(Player p) { return OLFATO.rules(p) ? NenConfig.COMMON.raceMoonSmell.get() : 1; }

    /** Por cuánto se multiplica la distancia a la que lo notan. */
    public static double presence(LivingEntity who) { return SIGILO.rules(who) ? 1 - NenConfig.COMMON.raceMoonHush.get() : 1; }
}
