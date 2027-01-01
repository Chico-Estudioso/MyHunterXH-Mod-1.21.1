package com.myhunterxh.clinic;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * El libro: doce males, cada uno con tres síntomas. Once tienen remedio y el último no, y nunca le toca a nadie en las consultas de cada día. Mirar no cuesta nada, y
 * deja tres; con cada tres, o basta el pulso, o solo sirve preguntar, o hacen falta los dos. Al cambiar uno, mirar las líneas {@code CONSULTA} de la CI.
 */
public enum Ill {
    HERVOR(Knot.HEAD, Pulse.FAST, Cause.FOOD, Dose.TE),
    MODORRA(Knot.HEAD, Pulse.SLOW, Cause.FOOD, Dose.TE),
    VELA(Knot.HEAD, Pulse.SKIP, Cause.FRIGHT, Dose.LENTE),
    CARBONILLA(Knot.CHEST, Pulse.DOUBLE, Cause.DUST, Dose.GOMINOLA),
    RANA(Knot.CHEST, Pulse.DOUBLE, Cause.WATER, Dose.TE),
    NUDO(Knot.CHEST, Pulse.DOUBLE, Cause.FRIGHT, Dose.ARROZ),
    RETORTIJON(Knot.BELLY, Pulse.FAST, Cause.FOOD, Dose.ARROZ),
    CHARCO(Knot.BELLY, Pulse.FAST, Cause.WATER, Dose.PAN),
    PIEDRA(Knot.BELLY, Pulse.SLOW, Cause.FOOD, Dose.GOMINOLA),
    TEMBLIQUE(Knot.HANDS, Pulse.SKIP, Cause.DUST, Dose.VENDA),
    TRAPO(Knot.HANDS, Pulse.SLOW, Cause.FRIGHT, Dose.PAN),
    INVIERNO(Knot.HANDS, Pulse.SKIP, Cause.FRIGHT, null);

    /** Dónde se atasca el aura. */
    public enum Knot {
        HEAD, CHEST, BELLY, HANDS;

        public String id() { return name().toLowerCase(Locale.ROOT); }
        public Component label() { return Clinic.tr("knot." + id()); }
    }

    /** De qué viene. */
    public enum Cause {
        FOOD, WATER, DUST, FRIGHT;

        public String id() { return name().toLowerCase(Locale.ROOT); }
        public Component label() { return Clinic.tr("cause." + id()); }
    }

    /** Los que tienen remedio. */
    public static final List<Ill> CURABLE = Arrays.stream(values()).filter(i -> i.dose != null).toList();

    public final Knot knot;
    public final Pulse pulse;
    public final Cause cause;
    public final @Nullable Dose dose;

    Ill(Knot knot, Pulse pulse, Cause cause, @Nullable Dose dose) {
        this.knot = knot;
        this.pulse = pulse;
        this.cause = cause;
        this.dose = dose;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public Component label() { return Clinic.tr("ill." + id()); }
    /** Lo que apuntó alguien al margen. */
    public Component text() { return Clinic.tr("ill." + id() + ".text"); }

    /** ¿Le pega eso? Lo que no se sepa todavía, null. */
    public boolean fits(@Nullable Knot knot, @Nullable Pulse pulse, @Nullable Cause cause) { return (knot == null || knot == this.knot) && (pulse == null || pulse == this.pulse) && (cause == null || cause == this.cause); }

    /** Los que le pegan, de entre los que tienen remedio. */
    public static List<Ill> fit(@Nullable Knot knot, @Nullable Pulse pulse, @Nullable Cause cause) { return CURABLE.stream().filter(i -> i.fits(knot, pulse, cause)).toList(); }

    /** ¿Hay algo que preguntarle, una sola cosa, con lo que siempre se sepa qué darle? Quien tiene prisa no aguanta dos. */
    public boolean isQuick() { return settles(i -> i.pulse) || settles(i -> i.cause); }

    private boolean settles(Function<Ill, Object> sign) {
        List<Ill> all = fit(knot, null, null);
        return all.stream().allMatch(a -> all.stream().allMatch(b -> sign.apply(a) != sign.apply(b) || a.dose == b.dose));
    }

    public static @Nullable Ill byId(String id) { return Arrays.stream(values()).filter(i -> i.id().equals(id)).findFirst().orElse(null); }
}
