package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El hierro forjado de las Maus del Conjurador: lo que comparten las cuatro. Sale encandecido, con el verde de quien lo conjura, y se enfría de golpe. Al irse se calienta otra vez y se consume.
 * Los modelos llevan el material {@code forged}, entero con luz, y su filo, {@code core}, en huesos que empiezan por {@code rim_}.
 */
final class Forged {

    private Forged() {}

    /** Lo que tarda en enfriarse, en segundos. */
    static final double COOLS = 0.22;

    /** El color del hierro. {@code hot}: lo encandecido que está, de 0 a 1. */
    static int tint(Cast c, double hot) { return AuraPainter.mix(AuraPainter.mix(0xB9BECB, c.rgb, 0.10F), AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.55F), (float) clamp(hot)); }

    /** El del filo. */
    static int shine(Cast c) { return AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.28F); }

    /** Lo caliente que está: {@code age}, los segundos desde que sale; {@code left}, los que le quedan para empezar a irse, que puede estar por debajo de cero. */
    static double heat(double age, double left) { return Math.max(1 - smooth(age / COOLS), smooth(-left / COOLS)); }

    /** Una pieza. {@code lit}: lo que brilla si es del filo, de 0 a 1. */
    static void bone(Stage s, Cast c, String model, String bone, double[] m, double hot, double lit) { s.bone(model, bone, m, tint(c, hot), hot > 0.5 ? c.pale() : shine(c), bone.startsWith("rim_") ? Math.max(lit, hot) : hot); }

    /** Chispas del martillo: salen en corro, a {@code from} bloques de {@code at}, saltan y caen. {@code ago}: segundos desde el golpe. */
    static void sparks(Stage s, Cast c, double[] at, double from, int many, double fast, int key, double ago) {
        if (ago < 0 || ago > 0.5) return;
        for (int k = 0; k < many; k++) {
            double a = 6.2832 * (k + AuraPainter.rnd(c.seed + key + k, 1)) / many, v = fast * (0.6 + 0.6 * AuraPainter.rnd(c.seed + key + k, 2)), up = 1.2 + 2.6 * AuraPainter.rnd(c.seed + key + k, 3), live = 0.28 + 0.2 * AuraPainter.rnd(c.seed + key + k, 4);
            if (ago > live) continue;
            double[] p = spark(at, a, from, v, up, ago), q = spark(at, a, from, v, up, Math.max(0, ago - 0.045));
            streak(s, q, p, 0.05 * (1 - ago / live) + 0.016, c.pale(), 1 - ago / live);
        }
    }

    private static double[] spark(double[] at, double a, double from, double v, double up, double t) { return new double[] {at[0] + Math.cos(a) * (from + v * t), at[1] + Math.max(0.02, 0.05 + up * t - 9 * t * t), at[2] + Math.sin(a) * (from + v * t)}; }
}
