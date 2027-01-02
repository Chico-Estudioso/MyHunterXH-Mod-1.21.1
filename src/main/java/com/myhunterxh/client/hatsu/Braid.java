package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El hilo trenzado de las Maus del Manipulador: lo que comparten las cuatro. Siempre va tenso: no cuelga, vibra como una cuerda de guitarra, y las órdenes se ven correr por él como un latido de luz.
 * Los modelos llevan el material {@code twine}, entero con luz, y lo que brilla siempre, en huesos que empiezan por {@code rim_}.
 */
final class Braid {

    private Braid() {}

    static final String MODEL = "braid";
    /** Lo que mide el trozo del modelo, en píxeles, y lo encendido que va el hilo sin que pase nada por él. */
    private static final double LONG = 6, THICK = 2, REST = 0.30;

    static int tint(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.26F); }
    static int shine(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.40F); }

    /** Una pieza de sus modelos. {@code lit}: lo encendida que va, de 0 a 1. */
    static void bone(Stage s, Cast c, String model, String bone, double[] m, double lit) { s.bone(model, bone, m, tint(c), shine(c), bone.startsWith("rim_") ? Math.max(0.75, lit) : Math.max(REST, lit)); }

    /** El camino de un hilo tenso. {@code pluck}: lo que se aparta del medio al vibrar, en bloques. */
    static double[][] taut(double[] from, double[] to, double wide, double pluck, double time) {
        double[] along = sub(to, from);
        double[][] side = sides(length(along) < 0.001 ? new double[] {0, 0, 1} : norm(along));
        int many = (int) Math.max(2, Math.min(46, Math.round(length(along) / (wide * LONG / THICK))));
        double[][] out = new double[many + 1][];
        for (int i = 0; i <= many; i++) {
            double u = i / (double) many, w = pluck * (Math.sin(Math.PI * u) * Math.sin(time * 66) + 0.45 * Math.sin(2 * Math.PI * u) * Math.sin(time * 103));
            out[i] = add(add(lerp(from, to, u), side[0], w), side[1], w * 0.6);
        }
        return out;
    }

    /** Lo que le queda de vibrar a una cuerda {@code ago} segundos después del tirón. */
    static double hum(double ago, double much) { return ago < 0 ? 0 : much * Math.exp(-ago * 9); }

    /** El hilo por un camino. {@code wide}: lo gordo que es, en bloques; {@code beat}: por dónde va el latido de luz, de 0 a 1, o menos de cero; {@code left}: lo que le queda, de 1 a 0: se deshace desde la punta. */
    static void cord(Stage s, Cast c, double[][] path, double wide, double beat, double left) { cord(s, c, path, wide, beat, left, 0); }

    /** {@code floor}: lo que no adelgaza por cerca que se tenga de los ojos, de 0 a 1. */
    static void cord(Stage s, Cast c, double[][] path, double wide, double beat, double left, double floor) {
        for (int i = 0; i + 1 < path.length; i++) {
            double u = (i + 0.5) / (path.length - 1), keep = clamp(left * 1.5 - u * 0.5), near = 1;
            double[] mid = lerp(path[i], path[i + 1], 0.5), d = sub(path[i + 1], path[i]);
            if (c.mine) { double far = length(sub(mid, s.eye())); near = Math.max(floor, clamp((far - 0.55) / 2.4)); }
            double size = wide / (THICK * PX) * keep * near, l = length(d), pulse = beat < 0 ? 0 : Math.max(0, 1 - Math.abs(u - beat) * Math.max(4, path.length * 0.35));
            if (size <= 0.02 || l < 0.0005) continue;
            size *= 1 + 0.5 * pulse;
            s.bone(MODEL, "cord", mul(facing(mid, d, 0), scale(PX * size, PX * size, l * 1.08 / LONG)), tint(c), shine(c), Math.max(REST, Math.max(pulse, 1 - keep)));
        }
    }

    /** Un nudo, de {@code size} bloques, que se aprieta: {@code ago}, los segundos desde que se ata. */
    static void knot(Stage s, Cast c, double[] at, double size, double ago, double left) {
        if (ago < 0 || left <= 0) return;
        double tie = 1 + 0.9 * Math.exp(-ago * 16) * Math.cos(ago * 30);
        s.bone(MODEL, "knot", mul(mul(move(at), turn(ago < 0.2 ? 6 * (0.2 - ago) : 0, 0.5, 0.3)), scale(size / 5 * tie * left * Math.min(1, ago / 0.03 + 0.3))), tint(c), shine(c), Math.max(REST, Math.exp(-ago * 7)));
    }

    /** Hilachas que saltan al soltarse o al dar un tirón: salen en corro, de {@code at}, y se rizan. */
    static void wisps(Stage s, Cast c, double[] at, int many, double fast, int key, double ago) {
        double live = 0.34;
        if (ago < 0 || ago > live) return;
        for (int k = 0; k < many; k++) {
            double a = 6.2832 * (k + 0.7 * AuraPainter.rnd(c.seed + key + k, 1)) / many, tilt = 1.2 * (AuraPainter.rnd(c.seed + key + k, 2) - 0.3), far = fast * (1 - Math.exp(-ago * 9)) * (0.6 + 0.6 * AuraPainter.rnd(c.seed + key + k, 3)) / 9;
            double[] d = norm(new double[] {Math.cos(a), tilt, Math.sin(a)}), p = add(at, d, far), q = add(at, d, far * 0.35);
            p[1] -= 1.6 * ago * ago;
            streak(s, q, p, 0.045 * (1 - ago / live) + 0.01, c.pale(), 1 - ago / live);
        }
    }
}
