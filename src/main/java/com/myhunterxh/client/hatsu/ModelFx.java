package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Maqueta. Entre las manos se desenrolla un plano y de él se levanta, pieza a pieza, una miniatura de papel de lo que va a salir. Delante, en grande, un lápiz de aura va tirando las líneas del dibujo en el aire, y por donde pasan, el papel
 * se vuelve de verdad. Antes de acabarse, las líneas parpadean dos veces; y se recoge al revés: cada bloque vuelve a ser papel, se pliega hacia el centro y queda un rollo.
 */
public final class ModelFx extends HatsuFx {

    static final String MODEL = "scale_model";
    private static final int BRIDGE = 1, PATH = 2, STAIRS = 3, TOWER = 4, REFUGE = 5;
    /** Bloques por segundo, al salir y al recogerse: como en el servidor (Model.PACE). */
    private static final double PACE = 9 * 20.0;
    static final double ROLL = 0.10, SHOW = 1.05, FOLD = 0.34;
    private static final double[][][] PLANS = new double[6][][], LINES = new double[6][][];

    @Override public double ends(Cast c) { return c.lasts + 1.6; }
    @Override public boolean busy(Cast c) { return c.t < SHOW; }
    @Override public double hands() { return 0.9; }
    @Override public boolean owns() { return true; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "item.book.page_turn", 1.4F, 0.8F), new Cue(When.LOOSE, 0.08, "ui.cartography_table.take_result", 1.0F, 1.2F), new Cue(When.LOOSE, 0.22, "item.book.page_turn", 1.2F, 1.4F), new Cue(When.LOOSE, 0.5, "block.wood.place", 1.2F, 0.8F), new Cue(When.LOOSE, 0.95, "item.book.put", 1.0F, 1.1F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, c.t < SHOW ? 0.22 : 0), c.focus(-1, c.t < SHOW ? 0.22 : 0)); }

    // ── Los planos ───────────────────────────────────────────────────────────

    /** Las casillas de cada uno, en el orden en que salen: x, y, z y si es media losa. Los mismos que Blueprint, con la derecha en -x. */
    static double[][] plan(int mode) {
        if (PLANS[mode] != null) return PLANS[mode];
        List<double[]> p = new ArrayList<>();
        switch (mode) {
            case BRIDGE -> { for (int far = 0; far < 18; far++) { for (int r = -1; r <= 1; r++) put(p, r, -1, far, false); if (far > 0) for (int side = -2; side <= 2; side += 4) { put(p, side, -1, far, false); put(p, side, 0, far, true); } } }
            case PATH -> { for (int far = 1; far < 26; far++) for (int r = 0; r <= 1; r++) step(p, r, 1, far); }
            case STAIRS -> { for (int far = 1; far <= 20; far++) for (int r = 0; r <= 1; r++) step(p, r, far, far); }
            case TOWER -> {
                for (int up = 0; up < 6; up++) for (int r = -1; r <= 1; r++) for (int far = -1; far <= 1; far++) put(p, r, up, far, false);
                for (int r = -1; r <= 1; r += 2) for (int far = -1; far <= 1; far += 2) put(p, r, 6, far, true);
            }
            case REFUGE -> { for (int up = 0; up < 4; up++) for (int r = -2; r <= 2; r++) for (int far = -2; far <= 2; far++) if (Math.abs(r) == 2 || Math.abs(far) == 2 || up == 3) put(p, r, up, far, up == 1 && (r == 0 || far == 0)); }
            default -> { for (int up = 0; up < 4; up++) for (int i = 0; i < 7; i++) put(p, i % 2 == 0 ? i / 2 : -(i + 1) / 2, up, 2, false); }
        }
        return PLANS[mode] = p.toArray(double[][]::new);
    }

    private static void put(List<double[]> p, int right, int up, int far, boolean low) { p.add(new double[] {-right, up, far, low ? 1 : 0}); }
    private static void step(List<double[]> p, int right, int half, int far) { put(p, right, Math.floorDiv(half - 1, 2), far, (half & 1) != 0); }

    /** Las líneas del dibujo: solo los cantos de fuera, cada una entera. Ordenadas como sale el plano: de punta a punta o de abajo arriba. */
    private static double[][] lines(int mode) {
        if (LINES[mode] != null) return LINES[mode];
        Set<List<Integer>> full = new HashSet<>();
        for (double[] b : plan(mode)) for (int h = 0; h < (b[3] > 0 ? 1 : 2); h++) full.add(List.of((int) b[0], (int) (2 * b[1]) + h, (int) b[2]));
        Set<List<Integer>> edges = new HashSet<>();
        for (List<Integer> v : full) for (int a = 0; a < 3; a++) for (int k = 0; k < 4; k++) { // cada canto de cada casilla: eje y su esquina
            int[] at = {v.get(0), v.get(1), v.get(2)};
            int b = (a + 1) % 3, d = (a + 2) % 3;
            at[b] += k % 2;
            at[d] += k / 2;
            int mask = 0;
            for (int q = 0; q < 4; q++) { int[] n = at.clone(); n[b] -= q % 2; n[d] -= q / 2; if (full.contains(List.of(n[0], n[1], n[2]))) mask |= 1 << q; }
            int many = Integer.bitCount(mask);
            if (many == 1 || many == 3 || mask == 0b1001 || mask == 0b0110) edges.add(List.of(a, at[0], at[1], at[2]));
        }
        List<double[]> out = new ArrayList<>();
        for (List<Integer> e : edges) {
            int a = e.get(0);
            int[] at = {e.get(1), e.get(2), e.get(3)}, prev = at.clone();
            prev[a]--;
            if (edges.contains(List.of(a, prev[0], prev[1], prev[2]))) continue;
            int[] next = at.clone();
            do next[a]++; while (edges.contains(List.of(a, next[0], next[1], next[2])));
            out.add(new double[] {at[0] - 0.5, at[1] * 0.5, at[2] - 0.5, next[0] - 0.5, next[1] * 0.5, next[2] - 0.5});
        }
        boolean tall = mode == 0 || mode >= TOWER;
        out.sort(java.util.Comparator.<double[]>comparingDouble(l -> tall ? l[1] + l[4] : l[2] + l[5]).thenComparingDouble(l -> l[0] * 7 + l[1] * 3 + l[2]));
        return LINES[mode] = out.toArray(double[][]::new);
    }

    @Override public double[][] built(Cast c) {
        double[][] p = plan(c.mode), out = new double[p.length][];
        for (int i = 0; i < p.length; i++) out[i] = new double[] {p[i][0], p[i][1], p[i][2], p[i][3], i / PACE + 0.05, c.lasts + (p.length - 1 - i) / PACE + 0.05};
        return out;
    }

    // ── El dibujo ────────────────────────────────────────────────────────────

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double end = c.t - c.lasts, done = plan(c.mode).length / PACE;
        if (end < 0.05) for (double warn : new double[] {2, 1}) { // cruje
            double ago = c.t - (c.lasts - warn);
            if (ago >= 0 && ago < 0.45) sketch(s, c, 1, 0.95 * (1 - ago / 0.45) * (Math.floor(ago * 20) % 3 == 1 ? 0.4 : 1));
        }
        if (c.t < SHOW + 0.3) {
            double come = clamp(c.t / Math.max(0.10, done * 0.8));
            sketch(s, c, come, 1 - span(c.t, done + 0.30, done + 0.70));
            paper(s, c);
            mini(s, c, done);
        }
        if (end >= 0) fold(s, c, end);
    }

    /** Las líneas, hasta donde haya llegado el lápiz. */
    private static void sketch(Stage s, Cast c, double come, double alpha) {
        if (alpha <= 0.02) return;
        if (c.mode == PATH) { trackline(s, c, come, alpha); return; }
        double[][] all = lines(c.mode);
        double at = come * all.length;
        for (int i = 0; i < all.length && i < at; i++) {
            double go = Math.min(1, at - i);
            double[] a = at(c.grid, new double[] {all[i][0], all[i][1], all[i][2]}), b = at(c.grid, new double[] {all[i][3], all[i][4], all[i][5]}), to = lerp(a, b, go), d = norm(sub(b, a));
            strand(s, c, new double[][] {add(a, d, -0.16), go < 1 ? to : add(to, d, 0.16)}, 0.020, alpha); // se pasan un poco del canto, como en un plano
            if (go < 1 || i == all.length - 1 && come < 1) pencil(s, c, to);
        }
    }

    /** El camino sigue el terreno: sus líneas van por donde pise. */
    private static void trackline(Stage s, Cast c, double come, double alpha) {
        double far = 0.5 + 25 * come;
        double[][] rails = {null, null};
        for (int k = 1; k <= 26; k++) {
            if (k - 0.5 > far) break;
            double[][] now = new double[2][];
            for (int e = 0; e < 2; e++) { double[] p = at(c.grid, new double[] {0.5 - 2 * e, 0, k - 0.5}); p[1] = s.floor(p[0], p[2]) + 0.06; now[e] = p; if (rails[e] != null) strand(s, c, new double[][] {rails[e], p}, 0.020, alpha); rails[e] = p; }
            strand(s, c, new double[][] {now[0], now[1]}, 0.013, 0.7 * alpha);
        }
        if (come < 1 && rails[1] != null) pencil(s, c, rails[1]);
    }

    private static void pencil(Stage s, Cast c, double[] tip) {
        if (c.mine && length(sub(tip, s.eye())) < 1.5) return;
        double[] away = norm(add(norm(sub(s.eye(), tip)), new double[] {0.5 + 0.2 * Math.sin(c.t * 60), 1.1, 0.2 * Math.cos(c.t * 70)}, 1));
        s.bone(MODEL, "lapiz", mul(facing(tip, scaled(away, -1), 0), scale(PX * 1.25)), 0xFFFFFF, c.vivid(), 0.9);
        flash(s, c, tip, 0.30, 0.05, c.beat, 0.05);
    }

    /** Cada bloque, recién puesto, es de papel un instante: el papel se encoge y lo de dentro ya es de verdad. */
    private static void paper(Stage s, Cast c) {
        double[][] p = plan(c.mode);
        for (int i = 0; i < p.length; i++) {
            double ago = c.t - i / PACE, left = 1 - span(ago, 0.10, 0.34);
            if (ago < 0 || left <= 0) continue;
            double[] m = cell(s, c, p[i]);
            double big = ago < 0.10 ? 0.3 + 0.74 * snap(ago / 0.10) : 1.03 - 0.06 * (1 - left);
            if (c.mine && length(sub(at(m, new double[] {0, 0, 0}), s.eye())) < 1.3) continue;
            s.bone(MODEL, "cubo", mul(m, scale(big / 16, big / 16 * (p[i][3] > 0 ? 0.5 : 1), big / 16)), sheet(c), c.pale(), 0.5 * left);
        }
    }

    private static int sheet(Cast c) { return AuraPainter.mix(0xFFFDF4, c.vivid(), 0.10F); }

    /** El centro de una casilla, con la rejilla. */
    private static double[] cell(Stage s, Cast c, double[] b) {
        double[] m = mul(c.grid, move(b[0], b[1] + (b[3] > 0 ? 0.25 : 0.5), b[2]));
        if (c.mode == PATH) m[7] = s.floor(m[3], m[11]) + 0.20;
        return m;
    }

    /** La miniatura: el rollo se abre entre las manos, las piezas se levantan a la vez que las de verdad, y al terminar todo se pliega y se enrolla. */
    private static void mini(Stage s, Cast c, double done) {
        if (c.t > SHOW) return;
        double[][] p = plan(c.mode);
        double[] lo = {1e9, 1e9, 1e9}, hi = {-1e9, -1e9, -1e9};
        for (double[] b : p) for (int k = 0; k < 3; k++) { lo[k] = Math.min(lo[k], b[k]); hi[k] = Math.max(hi[k], b[k]); }
        double wide = Math.max(hi[0] - lo[0], hi[2] - lo[2]) + 1, k = Math.min((c.mine ? 0.46 : 0.66) / Math.max(wide, 4), (c.mine ? 0.27 : 0.9) / (hi[1] - lo[1] + 1)), shut = smooth(span(c.t, SHOW - 0.28, SHOW - 0.05)), open = smooth(c.t / ROLL) * (1 - shut);
        double[] mid = c.mine ? add(add(s.eye(), s.ahead(), 1.05), s.up(), -0.56) : add(add(lerp(c.hand(s, 1), c.hand(s, -1), 0.5), new double[] {0, 1, 0}, 0.12), c.aim, 0.16);
        double[] base = mul(move(mid), c.mine ? mul(facing(new double[] {0, 0, 0}, new double[] {s.ahead()[0], 0, s.ahead()[2]}, 0), turn(0.30, 0.5, 0)) : turn(0.10, 0.45 + 0.5 * c.t, 0));
        double size = PX * (c.mine ? 0.34 : 0.48);
        s.bone(MODEL, "hoja", mul(base, scale(size, size, size * Math.max(0.05, open))), sheet(c), c.pale(), 0.25);
        for (int e = -1; e <= 1; e += 2) s.bone(MODEL, "rollo", mul(mul(base, move(0, 0.02 * (c.mine ? 0.6 : 1), e * 12 * size * open)), mul(turn(e * 14 * open, 0, 0), scale(size))), sheet(c), c.pale(), 0.25);
        double[] m = mul(base, mul(move(0, 0.03, 0), mul(scale(c.mine ? 1 : 1, 1 - 0.97 * shut, 1), move(-(lo[0] + hi[0]) / 2 * k, -lo[1] * k, -(lo[2] + hi[2]) / 2 * k))));
        for (int i = 0; i < p.length; i++) {
            double up = snap(span(c.t, ROLL * 0.5 + i / PACE * 1.1, ROLL * 0.5 + i / PACE * 1.1 + 0.10)), low = p[i][3] > 0 ? 0.5 : 1;
            if (up > 0.02 && shut < 0.98) s.bone(MODEL, "cubo", mul(m, mul(move(p[i][0] * k, (p[i][1] + 0.5 * low * up) * k, p[i][2] * k), scale(0.97 * k / 16, 0.97 * k / 16 * low * up, 0.97 * k / 16))), (i % 2 == 0) ? sheet(c) : AuraPainter.mix(sheet(c), c.vivid(), 0.18F), c.pale(), 0.35);
        }
        double beam = span(c.t, 0.04, 0.12) * (1 - span(c.t, done + 0.10, done + 0.35));
        if (beam > 0 && c.mode != PATH) for (int q = 0; q < 4; q++) { // de la pequeña a la grande: las líneas de la proyección
            double x = q % 2 == 0 ? lo[0] - 0.5 : hi[0] + 0.5, z = q / 2 == 0 ? lo[2] - 0.5 : hi[2] + 0.5;
            strand(s, c, new double[][] {at(m, new double[] {x * k, lo[1] * k, z * k}), at(c.grid, new double[] {x, lo[1], z})}, 0.012, 0.75 * beam);
        }
        if (c.t > SHOW - 0.12) flecks(s, c, mid, 6, 20, (float) (1 - span(c.t, SHOW - 0.12, SHOW + 0.2)), 1);
    }

    /** Al revés: cada bloque vuelve a ser papel, se pliega y se va al centro; allí queda el rollo, da una vuelta y se deshace. */
    private static void fold(Stage s, Cast c, double end) {
        double[][] p = plan(c.mode);
        double all = p.length / PACE;
        double[] mid = {0, 0, 0};
        for (double[] b : p) mid = add(mid, cell(s, c, b).length > 0 ? at(cell(s, c, b), new double[] {0, 0, 0}) : mid, 1.0 / p.length);
        mid[1] = Math.max(mid[1], s.floor(mid[0], mid[2]) + 0.9);
        sketch(s, c, 1, 0.9 * (1 - span(end, all * 0.5, all + 0.25)));
        for (int i = 0; i < p.length; i++) {
            double ago = end - (p.length - 1 - i) / PACE, go = span(ago, 0.06, 0.06 + FOLD);
            if (ago < 0 || go >= 1) continue;
            double[] m = cell(s, c, p[i]), from = at(m, new double[] {0, 0, 0}), q = add(lerp(from, mid, go * go), new double[] {0, 1, 0}, 0.9 * go * (1 - go));
            double flat = 1 - 0.94 * smooth(span(ago, 0, 0.16)), left = 1 - 0.75 * go;
            double[] r = {m[0], m[1], m[2], q[0], m[4], m[5], m[6], q[1], m[8], m[9], m[10], q[2]};
            s.bone(MODEL, "cubo", mul(r, mul(turn(5 * go + i, 3 * go, 0), scale(left * 0.98 / 16, left * 0.98 / 16 * flat * (p[i][3] > 0 ? 0.5 : 1), left * 0.98 / 16))), sheet(c), c.pale(), 0.3);
        }
        double born = span(end, 0.15, all + 0.25), ago = end - all - FOLD - 0.10;
        if (born > 0 && ago < 0.45) {
            double left = 1 - span(ago, 0.25, 0.45);
            s.bone(MODEL, "rollo", mul(move(mid), mul(turn(0.3, end * 9 * (1 - 0.7 * span(ago, 0, 0.2)), 0.4), scale(PX * 1.25 * snap(born) * (0.2 + 0.8 * left)))), sheet(c), c.pale(), 0.3);
            flash(s, c, mid, 0.9, 0.2, 31, ago);
            if (left < 1) flecks(s, c, mid, 12, 60, (float) left, 1);
        }
    }
}
