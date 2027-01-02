package com.myhunterxh.client.hatsu;

import java.util.List;
import java.util.Map;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Los Peldaños (Mau del Conjurador). Lanzar: un peldaño asoma bajo los pies y se vuelve a hundir. Cada uno que sale ({@code mode} 1, un dibujo aparte) se encaja en el aire: las dos mitades chocan desde los lados y la escuadra
 * sube de un golpe por debajo. Aguanta mientras se pisa; al dejarlo se suelta la escuadra y cae a trozos, encandecidos.
 * {@link Cast#struck} es el centro de su cara de arriba. La chapa va por encima del bloque que pone el juego, un pelo más grande.
 */
public final class FootholdFx extends HatsuFx {

    static final String MODEL = "foothold";
    /** Cuándo chocan las mitades, cuándo encaja la escuadra y lo que tarda en caerse. */
    static final double CLAPS = 0.06, LOCKS = 0.13, FALLS = 0.55;
    private static final double UNIT = 1.02 / 16;

    @Override public boolean springs(int mode) { return mode == 1; }
    @Override public boolean busy(Cast c) { return c.mode == 0 && c.t < 0.5; }
    @Override public double ends(Cast c) { return c.mode == 0 ? 0.55 : Math.max(c.lasts, 0.2) + FALLS; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return (cue.at() > 0.05) == (mode == 1); }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.anvil.place", 0.4F, 1.8F), new Cue(When.LOOSE, CLAPS, "block.anvil.land", 0.35F, 1.9F), new Cue(When.LOOSE, LOCKS, "block.iron_trapdoor.close", 0.6F, 1.6F));

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        if (c.mode == 0) { promise(s, c); return; }
        if (c.struck == null) return;
        double out = Math.max(c.lasts, 0.2), gone = c.t - out, heavy = c.t < LOCKS ? 0 : 0.06 * Math.exp(-(c.t - LOCKS) * 9) * Math.sin((c.t - LOCKS) * 30);
        double[] at = {c.struck[0], c.struck[1] - heavy, c.struck[2]}, m = mul(placed(c, at), scale(UNIT));
        double clap = span(c.t, 0, CLAPS), side = 1 - clap * clap, up = snap(span(c.t, CLAPS - 0.02, LOCKS)), hot = Forged.heat(c.t - LOCKS, 0.02 - gone), lit = gone > 0 ? 1 : 0.5 + 0.5 * Math.exp(-Math.max(0, c.t - CLAPS) * 5);
        for (Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            String bone = b.getKey();
            float[] p = b.getValue();
            int n = number(bone);
            boolean brace = n < 0;
            double[] off = {brace ? 0 : n < 3 ? -11 * side : 11 * side, 0, 0}, turn = {brace ? 1.5 * (1 - up) : 0, 0, 0};
            double size = brace ? 0.3 + 0.7 * span(c.t, 0.01, LOCKS) : 1;
            if (brace && c.t < 0.02) continue;
            if (gone > 0) { // cada trozo por su lado: primero la escuadra, y los cuartos detrás
                double late = brace ? 0 : 0.03 * n, ago = Math.max(0, gone - late), x = brace ? 0 : n < 3 ? -1 : 1, z = brace ? 0.4 : n % 2 == 0 ? 1 : -1;
                off = new double[] {x * 13 * ago, (brace ? 0 : 10 * ago) - 150 * ago * ago, z * 13 * ago};
                turn = new double[] {(brace ? -4 : 5 * z) * ago, 0, -5 * x * ago};
                size = 1 - smooth(span(ago, 0.18, FALLS - late));
            }
            if (size > 0.02) Forged.bone(s, c, MODEL, bone, mul(m, mul(move(p[0] + off[0], p[1] - 16 + off[1], p[2] + off[2]), mul(turn(turn[0], turn[1], turn[2]), scale(size)))), hot, lit);
        }
        if (c.t >= CLAPS && c.t < CLAPS + 0.3) { // chispas por la junta
            double ago = c.t - CLAPS;
            for (int k = -1; k <= 1; k++) Forged.sparks(s, c, at(placed(c, at), new double[] {0, 0.02, 0.32 * k}), 0.03, 5, 1.7, 61 + k, ago);
        }
        if (gone > 0) flecks(s, c, add(at, new double[] {0, -0.4 - gone, 0}, 1), 8, 71, (float) (1 - span(gone, 0.1, FALLS)), 1);
    }

    /** Con los lados del bloque, no con los de la mirada. */
    private static double[] placed(Cast c, double[] at) { double[] g = c.grid.clone(); g[3] = at[0]; g[7] = at[1]; g[11] = at[2]; return g; }

    /** El primero: asoma del suelo bajo los pies, con su filo encendido, y se hunde. */
    private static void promise(Stage s, Cast c) {
        double up = snap(span(c.t, 0, 0.10)) * (1 - smooth(span(c.t, 0.28, 0.5))), hot = Math.max(1 - smooth(c.t / 0.2), smooth(span(c.t, 0.3, 0.5)));
        if (up <= 0) return;
        double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]) - 0.30 + 0.38 * up, c.feet[2]}, m = mul(placed(c, foot), scale(UNIT * (0.7 + 0.3 * up)));
        for (Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            float[] p = b.getValue();
            if (number(b.getKey()) > 0) Forged.bone(s, c, MODEL, b.getKey(), mul(m, move(p[0], p[1] - 16, p[2])), hot, 1);
        }
        Forged.sparks(s, c, new double[] {foot[0], foot[1] + 0.05, foot[2]}, 0.5, 10, 1.6, 81, c.t - 0.06);
    }
}
