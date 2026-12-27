package com.myhunterxh.race.piece;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hunt.Grade;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Algo que cambia en el cuerpo por llevar una pieza: lo bueno y su pega. Cada una es un solo número, que mejora con la nota: lo bueno crece y la
 * pega se queda en casi nada. Una raza nueva se monta combinando estas mismas.
 *
 * <p>Ninguna sube el daño. Lo que hacen, en {@link Pieces} y {@link PieceEvents}.
 */
public enum Change {
    // ── Lo bueno ──
    /** Ve a oscuras mientras le quede más aura que esta parte. */
    VER(true, Unit.PART, 0.75, 0.05),
    HUELLAS(true, Unit.PART, 0.30, 2.00),
    CAVAR(true, Unit.TIMES, 3.0, 9.0),
    ALCANCE(true, Unit.BLOCKS, 0.5, 2.5),
    AGUANTE(true, Unit.PART, 0.12, 0.40),
    IGNIFUGO(true, Unit.PART, 0.25, 0.80),
    SALTO(true, Unit.PART, 0.15, 0.45),
    SIGILO(true, Unit.PART, 0.20, 0.60),
    ULTIMO(true, Unit.MEND, 0.005, 0.020),
    ANTIDOTO(true, Unit.PART, 0.25, 0.80),
    LATIDO(true, Unit.BLOCKS, 8, 24),
    EN(true, Unit.PART, 0.10, 0.50),
    SED(true, Unit.PART, 0.50, 2.00),
    NATAL_LEJOS(true, Unit.PART, 0.10, 0.50),
    NATAL_DURA(true, Unit.PART, 0.15, 0.75),
    PIEL(true, Unit.PART, 0.20, 0.75),
    RESERVA(true, Unit.COUNT, 1, 6),
    PLANEAR(true, Unit.SPEED, 8, 3),
    NOCHE(true, Unit.PART, 0.10, 0.40),
    REPOSO(true, Unit.MEND, 0.005, 0.020),
    TALADRO(true, Unit.PART, 0.15, 0.60),
    BODEGA(true, Unit.ROWS, 1, 3),
    ORUGAS(true, Unit.PART, 0.25, 0.90),
    DINAMO(true, Unit.MEND, 0.005, 0.020),
    PARARRAYOS(true, Unit.PART, 0.15, 0.60),
    CLARO(true, Unit.PART, 0.40, 1.00),
    HUMEDAD(true, Unit.PART, 0.20, 0.75),
    NADO(true, Unit.PART, 0.15, 0.60),
    LIBRE(true, Unit.PART, 0.25, 0.90),
    TERMAL(true, Unit.MEND, 0.005, 0.020),
    OLFATO(true, Unit.PART, 0.20, 1.00),
    CARNIVORO(true, Unit.PART, 0.20, 0.80),
    LUNA(true, Unit.SECONDS, 5, 30),
    MANADA(true, Unit.PART, 0.15, 0.60),
    MANDIBULA(true, Unit.PART, 0.15, 0.75),
    COSTRA(true, Unit.MEND, 0.005, 0.020),
    ESTOMAGO(true, Unit.PART, 0.15, 0.60),
    // ── La pega ──
    EN_CORTO(false, Unit.PART, 0.40, 0.05),
    HAMBRE(false, Unit.PART, 0.60, 0.08),
    HAMBRE_PEGAR(false, Unit.PART, 1.00, 0.10),
    HERRAMIENTAS(false, Unit.PART, 0.50, 0.05),
    LENTO(false, Unit.PART, 0.10, 0.01),
    NADO_LENTO(false, Unit.PART, 0.35, 0.04),
    CAIDA(false, Unit.PART, 0.60, 0.06),
    /** Hasta aquí se sigue subiendo un bloque de un salto. */
    BRINCO(false, Unit.PART, 0.08, 0.01),
    POCIONES(false, Unit.PART, 0.50, 0.05),
    ARDE(false, Unit.PART, 0.40, 0.05),
    AURA_LEJOS(false, Unit.PART, 0.60, 0.06),
    NATAL_TARDA(false, Unit.PART, 0.50, 0.05),
    NATAL_GASTA(false, Unit.PART, 0.60, 0.08),
    SED_MENOS(false, Unit.PART, 0.60, 0.08),
    DIA(false, Unit.PART, 0.35, 0.04),
    PEGA_LENTO(false, Unit.PART, 0.12, 0.01),
    MOVER(false, Unit.PART, 0.35, 0.04),
    AGUA_MUERTA(false, Unit.PART, 1.00, 0.20),
    EMPUJE(false, Unit.PART, 0.60, 0.06),
    SECO_HAMBRE(false, Unit.PART, 0.80, 0.10),
    ESTALLIDO(false, Unit.PART, 0.50, 0.05),
    RESTO(false, Unit.PART, 0.50, 0.05),
    SOLO(false, Unit.PART, 0.50, 0.05),
    CARNE_MENOS(false, Unit.PART, 0.40, 0.05);

    /** Cómo se escribe su número. */
    private enum Unit {
        /** Una parte de cien. */
        PART,
        /** Vida que vuelve cada dos segundos, en partes de cien con un decimal. */
        MEND,
        TIMES, BLOCKS, SECONDS, COUNT, SPEED,
        /** Filas de nueve huecos. */
        ROWS
    }

    public final boolean good;
    /** Lo que vale con una D y con una SS si nadie lo cambia en la configuración. */
    public final double worst, best;
    private final Unit unit;

    Change(boolean good, Unit unit, double worst, double best) {
        this.good = good;
        this.unit = unit;
        this.worst = worst;
        this.best = best;
    }

    /** Falso para lo que mejora el Hatsu de nacimiento, que aún no ha llegado. */
    public boolean isReady() { return this != NATAL_LEJOS && this != NATAL_DURA && this != RESERVA; }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    /** Lo que vale con esa nota. Entre la D y la SS sube a pasos iguales. */
    public double at(Grade grade) {
        double from = NenConfig.COMMON.racePieceWorst[ordinal()].get(), to = NenConfig.COMMON.racePieceBest[ordinal()].get();
        return from + (to - from) * grade.ordinal() / (Grade.values().length - 1);
    }

    /** Qué hace con esa nota, con su cifra. */
    public Component text(Grade grade) {
        double v = at(grade);
        return Component.translatable("piece.myhunterxh.change." + id(), switch (unit) {
            case PART -> String.valueOf(Math.round(v * 100));
            case MEND -> decimal(v * 100);
            case TIMES -> decimal(v);
            case BLOCKS -> v < 10 ? decimal(v) : String.valueOf(Math.round(v));
            case SECONDS, COUNT, SPEED -> String.valueOf(Math.round(v));
            case ROWS -> String.valueOf(Math.round(v) * 9);
        });
    }

    private static String decimal(double v) {
        String s = String.format(Locale.ROOT, "%.1f", v);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }
}
