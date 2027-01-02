package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Las placas de aura maciza de las Maus del Potenciador: lo que comparten las cuatro. Pesan: llegan de golpe, encajan con un chasquido y, al irse, se parten en esquirlas que caen.
 * Los modelos llevan el material {@code gilt}, entero con luz, y lo que brilla siempre, en huesos que empiezan por {@code rim_}.
 */
final class Gilt {

    private Gilt() {}

    static final String MODEL = "gilt";
    /** Lo que mide el lado de la placa y el trozo de muelle, en píxeles, y lo encendidas que van sin que pase nada. */
    static final double SIDE = 12, LONG = 5, REST = 0.34;

    static int tint(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.16F); }
    static int shine(Cast c) { return AuraPainter.mix(c.rgb, 0xFFF6D8, 0.55F); }

    /** Una pieza. {@code lit}: lo encendida que va, de 0 a 1. */
    static void bone(Stage s, Cast c, String model, String bone, double[] m, double lit) { s.bone(model, bone, m, tint(c), shine(c), bone.startsWith("rim_") ? Math.max(0.8, lit) : Math.max(REST, lit)); }

    /** La placa suelta, tumbada, con la cara buena hacia arriba. {@code size}: su lado, en bloques. */
    static void plate(Stage s, Cast c, double[] m, double size, double lit) {
        if (size <= 0.01) return;
        double[] own = mul(m, scale(size / SIDE));
        bone(s, c, MODEL, "plate", own, lit);
        bone(s, c, MODEL, "rim_plate", own, lit);
    }

    /** El muelle, por un camino. {@code wide}: lo gordo que es, en bloques. */
    static void coil(Stage s, Cast c, double[][] path, double wide, double lit) {
        for (int i = 0; i + 1 < path.length; i++) {
            double[] d = sub(path[i + 1], path[i]);
            double l = length(d);
            if (l < 0.0005 || wide <= 0.005) continue;
            double[] m = mul(facing(lerp(path[i], path[i + 1], 0.5), d, 0), scale(wide / LONG, wide / LONG, l * 1.1 / LONG));
            bone(s, c, MODEL, "coil", m, lit);
            bone(s, c, MODEL, "rim_coil", m, lit);
        }
    }

    /** Esquirlas: saltan de {@code at} hacia {@code way} (ceros, en corro), caen y se apagan. {@code size}: lo que miden, 1 son tres décimas de bloque. */
    static void chips(Stage s, Cast c, double[] at, double[] way, int many, double fast, double size, int key, double ago) {
        double live = 0.5;
        if (ago < 0 || ago > live) return;
        for (int k = 0; k < many; k++) {
            int own = c.seed + key * 31 + k * 7;
            double a = 6.2832 * (k + AuraPainter.rnd(own, 1)) / many, v = fast * (0.55 + 0.7 * AuraPainter.rnd(own, 2)), up = fast * (0.25 + 0.6 * AuraPainter.rnd(own, 3)), u = ago / live;
            double[] p = add(add(at, new double[] {Math.cos(a), 0, Math.sin(a)}, 0.05 + v * ago), way, fast * ago);
            p[1] = Math.max(s.floor(p[0], p[2]) + 0.04, p[1] + up * ago - 9 * ago * ago);
            double big = size * PX * (0.7 + 0.6 * AuraPainter.rnd(own, 4)) * (1 - u * u);
            s.bone(MODEL, k % 2 == 0 ? "chip_1" : "chip_2", mul(move(p), mul(turn(own + 14 * ago, own * 2 + 9 * ago, 0), scale(big))), tint(c), shine(c), Math.max(0.5, u));
        }
    }

    /** Por sus ojos, al salir disparado hacia arriba: cuatro esquirlas de luz que se quedan atrás por los bordes, lejos de la mira. */
    static void rush(Stage s, Cast c, double ago) {
        if (!c.mine || ago < 0 || ago > 0.3) return;
        for (int k = 0; k < 6; k++) {
            double u = span(ago, 0.02 * k, 0.16 + 0.02 * k), side = (k % 2 == 0 ? 1 : -1) * (0.95 + 0.16 * (k / 2)), y = 0.95 - 2.3 * u;
            if (u <= 0 || u >= 1) continue;
            double[] at = add(add(add(s.eye(), s.ahead(), 1.25), s.right(), side), s.up(), y);
            streak(s, add(at, s.up(), 0.55 * (1 - u) + 0.15), at, 0.022 * (1 - u) + 0.010, shine(c), 0.9 * (1 - u * u));
        }
    }

    /** El chasquido de una placa al encajar: se pasa un poco y vuelve. {@code ago}: segundos desde que encaja. */
    static double clack(double ago) { return ago < 0 ? 0 : Math.exp(-ago * 22) * Math.cos(ago * 50); }
}
