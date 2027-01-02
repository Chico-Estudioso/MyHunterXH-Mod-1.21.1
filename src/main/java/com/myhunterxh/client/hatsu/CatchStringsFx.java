package com.myhunterxh.client.hatsu;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Los Hilos (Mau del Manipulador): una cuna de gato. Lanzar: de un nudo entre las manos se abre la figura, con el rombo en medio. Dura: tensa, con un latido que la recorre. Golpear: cada aviso es algo que ha parado
 * ({@link Cast#bites}); cinco hilos van a por ello, la cuna se estira hacia atrás, aguanta un instante y lo suelta. Desaparecer: se cierra otra vez en un nudo.
 */
public final class CatchStringsFx extends HatsuFx {

    /** Cuándo está abierta, lo que tarda en coger lo que llega, cuándo lo suelta y lo que tarda en cerrarse. */
    static final double OPEN = 0.16, GRABS = 0.04, FREES = 0.15, SHUTS = 0.28, THIN = 0.034;

    @Override public boolean follows() { return true; }
    @Override public boolean faces() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean parries() { return true; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts; }
    @Override public double hands() { return 1e9; }
    @Override public double holds() { return 0.06; }
    @Override public double ends(Cast c) { return Math.max(c.lasts, 0.4) + SHUTS; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "item.crossbow.loading_middle", 0.9F, 1.5F), new Cue(When.LOOSE, OPEN, "block.tripwire.attach", 0.9F, 1.4F), new Cue(When.AGAIN, 0, "item.crossbow.loading_end", 1.0F, 1.3F), new Cue(When.AGAIN, FREES, "item.crossbow.shoot", 0.9F, 1.5F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.4 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.16 * (1 - c.t / 0.4) + 0.04), c.focus(-1, 0.16 * (1 - c.t / 0.4) + 0.04)); }

    /** La figura, de dedo a dedo: el marco, y dos pares que se cruzan y dejan el rombo en medio. */
    private static final int[][] LOOPS = {{0, 0}, {4, 4}, {0, 3}, {3, 0}, {1, 4}, {4, 1}};

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double shut = span(c.t, ends(c) - SHUTS, ends(c)), open = snap(span(c.t, 0.02, OPEN)) * (1 - smooth(shut / 0.7)), left = 1 - span(shut, 0.6, 1);
        double[] ahead = c.mine ? s.ahead() : norm(new double[] {c.aim[0], 0, c.aim[2]}), right = c.mine ? s.right() : new double[] {-ahead[2], 0, ahead[0]}, up = norm(cross(right, ahead));
        double[] r = c.hand(s, 1), l = c.hand(s, -1);
        if (dot(sub(r, l), right) < 0) right = scaled(right, -1);
        double k = c.mine ? 0.62 : 1;
        double[] mid = c.mine ? add(add(lerp(r, l, 0.5), ahead, 0.10), up, -0.02) : lerp(add(lerp(r, l, 0.5), ahead, 0.24), add(add(c.feet, new double[] {0, 1.22, 0}, 1), ahead, 0.95), 0.6);
        // Lo que ha cogido: hacia dónde se estira.
        double bow = 0, free = 9;
        double[] caught = null;
        for (double[] b : c.bites) { double ago = c.t - b[3]; if (ago >= 0 && ago < free) { free = ago; caught = b; } }
        double[] pull = {0, 0, 0};
        if (caught != null && free < 0.7) {
            bow = free < GRABS ? -0.10 * free / GRABS : free < FREES ? -0.10 - 0.34 * snap(span(free, GRABS, FREES - 0.03)) : 0.34 * Math.exp(-(free - FREES) * 9) * Math.cos((free - FREES) * 42);
            pull = norm(sub(new double[] {caught[0], caught[1], caught[2]}, mid));
        }
        double[][] a = new double[5][], b = new double[5][];
        for (int i = 0; i < 5; i++) { // los dedos: en arco, el de en medio el que más sale
            double high = (2 - i) * 0.155 * k, far = (0.50 + 0.07 * (2 - Math.abs(i - 2))) * k;
            a[i] = add(add(add(mid, right, far * open), up, high * open), ahead, -0.05 * Math.abs(i - 2) * k);
            b[i] = add(add(add(mid, right, -far * open), up, high * open), ahead, -0.05 * Math.abs(i - 2) * k);
        }
        double lit = Math.max(Math.exp(-c.t * 8), free < 0.7 ? Math.exp(-free * 5) : 0);
        for (int n = 0; n < LOOPS.length; n++) {
            double[] from = a[LOOPS[n][0]], to = b[LOOPS[n][1]], belly = add(lerp(from, to, 0.5), pull, bow * (n < 2 ? 0.5 : 1));
            double hum = Braid.hum(c.t - OPEN, 0.05) + 0.004 + (free > FREES && free < 0.7 ? Braid.hum(free - FREES, 0.07) : 0), beat = (c.t * 0.9 + n * 0.37) % 1.4;
            if (left <= 0) continue;
            Braid.cord(s, c, join(Braid.taut(from, belly, THIN * k, hum, c.t + n), Braid.taut(belly, to, THIN * k, hum, c.t + n + 0.5)), THIN * k, lit > 0.5 ? 0.5 : beat < 1 ? beat : -1, left, 0.6);
        }
        for (int i = 0; i < 2 && left > 0; i++) { // los dos de en medio tiran de las esquinas del rombo
            double[] from = i == 0 ? a[2] : b[2], to = add(lerp(a[2], b[2], i == 0 ? 0.34 : 0.66), pull, bow * 0.8);
            Braid.cord(s, c, Braid.taut(from, to, THIN * k, 0.004, c.t), THIN * k, lit > 0.5 ? 0.5 : -1, left, 0.6);
        }
        for (int i = 0; i < 5; i++) for (double[] f : new double[][] {a[i], b[i]}) { // los dedos, atados
            if (!c.mine) Braid.cord(s, c, new double[][] {f == a[i] ? r : l, f}, THIN * 0.9, -1, left * open);
            if (left > 0 && i % 2 == 0) Braid.knot(s, c, f, 0.085 * k, c.t - 0.04, left);
        }
        // Los que salen a por lo que llega.
        for (double[] g : c.bites) {
            double ago = c.t - g[3], keep = 1 - smooth(span(ago, FREES, FREES + 0.14));
            if (ago < 0 || keep <= 0) continue;
            double[] it = {g[0], g[1], g[2]};
            it = add(it, norm(sub(mid, it)), 0.30 * snap(span(ago, GRABS, FREES - 0.03)));
            for (int i = 0; i < 5; i++) {
                double[] from = i % 2 == 0 ? a[i] : b[i];
                Braid.cord(s, c, Braid.taut(from, lerp(from, it, span(ago, 0, GRABS)), THIN * k, Braid.hum(ago - GRABS, 0.08), c.t + i), THIN * k, span(ago, 0.02, FREES) % 1, keep, 0.6);
            }
            Braid.knot(s, c, it, 0.34, ago - GRABS, keep);
            if (ago > FREES) { // y lo suelta
                double[][] plane = sides(norm(sub(it, mid)));
                double u = span(ago, FREES, FREES + 0.25);
                if (u < 1) line(s, arc(it, plane[0], plane[1], 0.18 + 0.55 * (1 - Math.pow(1 - u, 3)), 0, 1, 16), 0.04 * (1 - u), c.pale(), 1);
                Braid.wisps(s, c, it, 9, 4, (int) (g[3] * 50), ago - FREES);
            }
        }
        if (shut > 0.3) { Braid.knot(s, c, mid, 0.16 * k, c.t, left); flecks(s, c, mid, 6, 44, (float) left, 1); }
    }
}
