package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;
import java.util.function.DoubleUnaryOperator;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El velo de las Maus del Especialista: lo que comparten las cuatro. Es una tela de aura que no pesa: se ve a través, ondea sola, y al acabar no cae, se va hacia arriba deshecha en hilachas.
 * La tela es una lámina translúcida, y lo macizo, el dobladillo y las borlas, sale del modelo {@code gauze}, con el material del mismo nombre.
 */
final class Gauze {

    private Gauze() {}

    static final String MODEL = "gauze";
    private static final double LONG = 6, THICK = 2;

    static int tint(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.14F); }
    static int shine(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.24F); }

    /** La trama: un hilo sí y otro no, más claros donde se cruzan. */
    private static Print weave(int rgb) {
        return new Print(List.of("gauze", rgb), 8, 8, p -> {
            for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) {
                boolean warp = x % 2 == 0, weft = y % 2 == 1;
                int color = warp && weft ? AuraPainter.mix(rgb, 0xFFFFFF, 0.55F) : warp || weft ? AuraPainter.mix(rgb, 0xFFFFFF, 0.22F) : rgb;
                p[y * 8 + x] = (warp && weft ? 235 : warp || weft ? 190 : 120) << 24 | color & 0xFFFFFF;
            }
        });
    }

    static void bone(Stage s, Cast c, String model, String bone, double[] m, double lit) { s.bone(model, bone, m, tint(c), shine(c), 0.35 + 0.65 * lit); }

    /** Un paño: una rejilla de puntos, por filas desde arriba. Donde se ve de canto es más espeso, y así se le notan los pliegues. Para quien lo lanza, lo que tiene pegado a los ojos no se pinta. */
    static void cloth(Stage s, Cast c, double[][][] at, double alpha) {
        if (alpha <= 0.02) return;
        Print weave = weave(shine(c));
        for (int i = 0; i + 1 < at.length; i++) for (int k = 0; k + 1 < at[i].length; k++) {
            double[] a = at[i][k], b = at[i][k + 1], d = at[i + 1][k + 1], e = at[i + 1][k], n = cross(sub(d, a), sub(b, e)), mid = lerp(a, d, 0.5), to = sub(s.eye(), mid);
            double far = length(to), near = c.mine ? clamp((far - 0.7) / 1.6) : 1;
            if (near <= 0 || length(n) < 1e-9) continue;
            double flat = Math.abs(dot(norm(n), scaled(to, 1 / Math.max(0.01, far))));
            s.glow(new double[][] {a, b, d, e}, weave, 0xFFFFFF, Math.min(0.95, alpha * near * (0.62 + 0.75 * (1 - flat) * (1 - flat))));
        }
    }

    /** El dobladillo, macizo, por un camino. {@code wide}: lo gordo que es, en bloques. */
    static void hem(Stage s, Cast c, double[][] path, double wide, double lit) {
        for (int i = 0; i + 1 < path.length; i++) {
            double[] d = sub(path[i + 1], path[i]), mid = lerp(path[i], path[i + 1], 0.5);
            double l = length(d), near = c.mine ? clamp((length(sub(mid, s.eye())) - 0.5) / 1.2) : 1, size = wide / (THICK * PX) * near;
            if (l < 0.002 || size < 0.05) continue;
            bone(s, c, MODEL, "hem", mul(facing(mid, d, 0), scale(PX * size, PX * size, l * 1.06 / LONG)), lit);
        }
    }

    /** Una cinta por un camino, con sus dos dobladillos. {@code wide} y {@code left}: lo ancha que es y lo que se ve, de 0 al principio a 1 al final; {@code roll}: lo que se retuerce a lo largo, en vueltas. */
    static void ribbon(Stage s, Cast c, double[][] path, DoubleUnaryOperator wide, DoubleUnaryOperator left, double roll, double lit) {
        double[][][] at = new double[path.length][2][];
        for (int i = 0; i < path.length; i++) {
            double u = i / (double) (path.length - 1), half = wide.applyAsDouble(u) * 0.5, a = roll * 6.2832 * u;
            double[] way = norm(sub(path[Math.min(path.length - 1, i + 1)], path[Math.max(0, i - 1)]));
            double[][] xy = Pieces.sides(way);
            double[] out = add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a));
            at[i][0] = add(path[i], out, half);
            at[i][1] = add(path[i], out, -half);
        }
        for (int i = 0; i + 1 < path.length; i++) {
            double much = left.applyAsDouble((i + 0.5) / (path.length - 1)), size = wide.applyAsDouble((i + 0.5) / (path.length - 1));
            if (much <= 0.02 || size <= 0.01) continue;
            cloth(s, c, new double[][][] {at[i], at[i + 1]}, 0.62 * much);
            for (int k = 0; k < 2; k++) hem(s, c, new double[][] {at[i][k], at[i + 1][k]}, Math.min(0.05, size * 0.2) * much, lit);
        }
    }

    /** Lo que queda al deshacerse: hilachas que suben despacio, meciéndose, y se apagan. */
    static void lint(Stage s, Cast c, double[] at, double wide, int many, double size, int key, double ago) {
        for (int k = 0; k < many; k++) {
            int own = c.seed + key * 37 + k * 11;
            double live = 0.55 + 0.35 * AuraPainter.rnd(own, 1), u = (ago - 0.10 * AuraPainter.rnd(own, 2)) / live, a = 6.2832 * (k + AuraPainter.rnd(own, 3)) / many, r = wide * (0.5 + 0.6 * AuraPainter.rnd(own, 4));
            if (u <= 0 || u >= 1) continue;
            double sway = 0.10 * Math.sin(u * 7 + k);
            double[] p = add(at, new double[] {Math.cos(a) * (r + 0.25 * u) + sway, 0.9 * u * (1.6 - u) * (0.7 + 0.6 * AuraPainter.rnd(own, 5)), Math.sin(a) * (r + 0.25 * u) - sway}, 1);
            bone(s, c, MODEL, "lint", mul(move(p), mul(turn(2 * u + k, 3 * u + k * 2, 1.4 * Math.sin(u * 5 + k)), scale(PX * size * (1 - u * u)))), 0.6 + 0.4 * (1 - u));
        }
    }
}
