package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Las Ramas. Una raíz corre por debajo del suelo, se le ve el lomo, y bajo los pies del otro sale una mano de ramas que trepa por él en espiral, dedo a dedo, echando hojas. Aprieta, se dobla por la muñeca y lo lanza. Con las otras dos, lo
 * mismo crece para él: un tronco que sube con sus raíces y su enredadera, o tablas que le salen bajo los pies con las hojas todavía puestas. Al acabar, todas las hojas se caen.
 */
public final class BranchesFx extends HatsuFx {

    static final String MODEL = "branches";
    private static final int TRUNK = 1, WALK = 2;
    /** Cuándo llega la raíz, cuándo está cerrada la mano, cuándo lanza y lo que tarda en marchitarse. */
    static final double RUN = 0.10, SHUT = 0.42, THROW = 1.2, WILT = 0.9;
    /** Cada cuánto se apunta por dónde va, y lo que aguanta cada tabla: como en el servidor (Branches.STAYS). */
    private static final double EVERY = 0.25, STAYS = 2;
    private static final double[] STEPS = java.util.stream.IntStream.rangeClosed(0, 40).mapToDouble(k -> k * EVERY).toArray();
    private static final int LEAF = 0x8FD35A, WOOD = 0xB98F5E, DIRT = 0x8A6B45;

    @Override public double ends(Cast c) { return c.mode == 0 ? Math.min(c.lasts, THROW) + 1.3 : c.mode == TRUNK ? c.lasts + 1.5 : c.lasts + STAYS + 1.0; }
    @Override public boolean busy(Cast c) { return c.t < (c.mode == 0 ? Math.min(c.lasts, THROW) : 0.7); }
    @Override public double[] swings() { return STEPS; }
    @Override public boolean owns() { return false; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return cue.at() < 0.5 || mode == 0; }
    @Override public double shock(Cast c) { double ago = c.t - THROW; return c.mode == 0 && c.struck != null && ago >= 0 && c.lasts > THROW - 0.06 ? 0.4 * Math.max(0, 1 - ago / 0.3) : c.mode == 0 && c.t < 0.3 ? 0.15 : 0; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.rooted_dirt.break", 1.3F, 0.6F), new Cue(When.LOOSE, 0.08, "block.wood.break", 1.1F, 0.6F), new Cue(When.LOOSE, 0.22, "block.azalea_leaves.place", 1.4F, 0.8F), new Cue(When.LOOSE, THROW - 0.05, "entity.player.attack.sweep", 1.2F, 0.5F), new Cue(When.LOOSE, THROW + 0.05, "block.wood.break", 1.2F, 0.8F));

    private static int wood(Cast c) { return AuraPainter.mix(WOOD, c.vivid(), 0.10F); }
    private static int leaf(Cast c) { return AuraPainter.mix(LEAF, c.vivid(), 0.30F); }

    /** La mano, abierta y cerrada: por dónde va cada dedo, del suelo a la punta. A lo ancho, en partes de la mano; a lo alto, en lo que mide a quien coge. El último es el pulgar. */
    private static final double[][][] OPEN = {{{0.80, -0.10, -1.15}, {0.72, 0.28, -0.84}, {1.00, 0.62, -0.92}, {1.55, 1.05, -1.12}, {1.95, 1.42, -1.05}, {2.20, 1.74, -0.80}, {2.30, 1.95, -0.50}}, {{0.50, -0.10, -0.60}, {0.55, 0.20, -0.52}, {1.00, 0.36, -0.42}, {1.55, 0.60, -0.36}, {1.90, 0.86, -0.16}}};
    private static final double[][][] FIST = {{{0.80, -0.10, -1.15}, {0.72, 0.28, -0.80}, {1.00, 0.66, -0.88}, {1.06, 1.10, -0.66}, {0.98, 1.20, 0.02}, {0.84, 0.90, 0.50}, {0.66, 0.58, 0.42}}, {{0.50, -0.10, -0.60}, {0.55, 0.20, -0.52}, {0.92, 0.34, -0.16}, {0.80, 0.46, 0.42}, {0.16, 0.48, 0.56}}};

    /** Un dedo, en la base de la mano ({@code m}: -z hacia delante). {@code k}: de 0 a 3, a lo ancho; 4, el pulgar. {@code shut}: de abierta a cerrada, y se cierra desde la punta. */
    private static double[][] finger(double[] m, int k, double tall, double wide, double shut) {
        int which = k == 4 ? 1 : 0;
        double[][] a = OPEN[which], b = FIST[which], knots = new double[a.length][];
        double x = k == 4 ? 1 : (k - 1.5) / 1.5, big = wide / 2 + 0.28, size = k == 4 || k == 1 || k == 2 ? 1.04 : 0.95;
        for (int i = 0; i < a.length; i++) { double[] q = lerp(a[i], b[i], shut); knots[i] = at(m, new double[] {q[0] * x * big, q[1] * tall * size, q[2] * (0.6 + 0.6 * big)}); }
        double[][] out = new double[(a.length - 1) * 2 + 1][];
        for (int i = 0; i < out.length; i++) out[i] = i % 2 == 0 ? knots[i / 2] : add(lerp(knots[i / 2], knots[i / 2 + 1], 0.5), sub(lerp(knots[i / 2], knots[i / 2 + 1], 0.5), lerp(knots[Math.max(0, i / 2 - 1)], knots[Math.min(knots.length - 1, i / 2 + 2)], 0.5)), 0.22); // entre nudillo y nudillo, un poco de curva
        return out;
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.mode == 0 && c.struck == null) return;
        if (c.mode == TRUNK) trunk(s, c);
        else if (c.mode == WALK) walk(s, c);
        else grab(s, c);
    }

    /** Un camino de rama, con su punta. */
    private static void branch(Stage s, Cast c, double[][] path, double thick, double thin, double lit) {
        grown(s, MODEL, "rama", 16, path, u -> thick + (thin - thick) * u, 1.1, wood(c), c.vivid(), lit);
        int n = path.length - 1;
        if (n > 0) s.bone(MODEL, "punta", mul(facing(path[n], sub(path[n], path[n - 1]), 0.4), scale(PX * thin * 1.15)), wood(c), c.vivid(), lit);
    }

    /** Un ramillete, que se abre al nacer y se mueve con el aire. */
    private static void tuft(Stage s, Cast c, double[] at, double[] out, double size, int key) {
        if (size <= 0.04) return;
        double[] d = norm(add(out, new double[] {0.10 * Math.sin(c.t * 2.3 + key), 0.10, 0.10 * Math.cos(c.t * 1.9 + key)}, 1));
        s.bone(MODEL, "hojas", mul(mul(facing(at, d, key), turn(-Math.PI / 2, 0, 0)), scale(PX * size)), leaf(c), c.pale(), 0.10);
    }

    /** Un ramillete que nace a su hora ({@code born}) y que se suelta en hojas cuando {@code off} pasa de cero. */
    private static void leaves(Stage s, Cast c, double[] on, double[] from, double born, double off, int key, double size, double sunk) {
        double[] o = norm(add(sub(on, from), new double[] {0, 0.25, 0}, 1)), p = add(on, o, 0.13);
        if (off <= 0) tuft(s, c, p, o, size * snap(span(c.t, born, born + 0.18)), key);
        else for (int q = 0; q < 2; q++) falling(s, c, add(p, new double[] {0, sunk, 0}, 1), key * 5 + q, off - 0.08 * q, 1.0);
    }

    /** Una hoja que cae meciéndose. */
    private static void falling(Stage s, Cast c, double[] from, int key, double ago, double size) {
        if (ago < 0 || ago > 1.3) return;
        double sway = 0.35 * Math.sin(ago * 6 + key), low = s.floor(from[0], from[2]) + 0.04, y = Math.max(low, from[1] - 1.5 * ago - 0.4 * ago * ago), left = 1 - span(ago, 0.9, 1.3);
        boolean down = y <= low;
        double[] p = {from[0] + (down ? 0 : sway * 0.6) + 0.5 * (AuraPainter.rnd(key, 1) - 0.5) * ago, y, from[2] + 0.5 * (AuraPainter.rnd(key, 2) - 0.5) * ago + (down ? 0 : 0.3 * Math.cos(ago * 5 + key))};
        if (c.mine && length(sub(p, s.eye())) < 0.8) return;
        s.bone(MODEL, "hoja", mul(move(p), mul(turn(down ? 0 : 0.9 * Math.sin(ago * 6 + key), key + ago * 2, down ? 0 : 0.7 * Math.cos(ago * 5 + key)), scale(PX * size * left))), key % 5 == 0 ? 0xD9B24A : leaf(c), c.pale(), 0.15);
    }

    /** Agarra. */
    private static void grab(Stage s, Cast c) {
        boolean whole = c.lasts > THROW - 0.06;
        double stop = Math.min(c.lasts, THROW), end = c.t - stop, wilt = span(end, 0.28, 0.28 + WILT), flick = whole ? span(c.t, THROW - 0.14, THROW) : 0;
        double[] prey = end < 0 ? c.target : c.struck, feet = {c.struck[0], 0, c.struck[2]}, to = norm(new double[] {feet[0], 0, feet[2]});
        double low = s.floor(feet[0], feet[2]), far = Math.hypot(feet[0], feet[2]), tall = c.tall, wide = c.wide;
        // La raíz que corre por debajo: lomos de tierra y de raíz, hasta sus pies.
        double run = span(c.t, 0, RUN), sink = span(c.t, 0.55, 1.0);
        for (int k = 0; k < (int) (far * 1.5); k++) {
            double d = 0.9 + k / 1.5, u = d / far;
            if (u > run || d > far - 0.6 || sink >= 1) continue;
            double x = to[0] * d + 0.22 * Math.sin(d * 2.3) * to[2], z = to[2] * d - 0.22 * Math.sin(d * 2.3) * to[0], up = snap((c.t - u * RUN) / 0.10) * (1 - sink);
            double[] p = {x, s.floor(x, z) - 0.22 + 0.24 * up, z};
            s.bone(MODEL, "raiz", mul(facing(p, add(to, new double[] {0, -0.10 + 0.25 * (k % 2), 0}, 1), k * 0.9), scale(PX * 1.15)), wood(c), c.vivid(), 0.05);
            if (k % 2 == 0 && c.t < 0.7) s.bit(add(p, new double[] {0.25 * (k % 4 - 1), 0.10 * up, 0}, 1), new double[] {k, k * 2, 0.4}, 0.22 * up, k % 4 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
            if (c.t - u * RUN < 0.35) puff(s, add(p, new double[] {0, 0.25, 0}, 1), 0.24, DIRT, k, (int) ((c.t - u * RUN) / 0.35 * FxPainter.PUFF_LIFE));
        }
        if (c.t < RUN * 0.8) return;
        cracks(s, c, feet[0], feet[2], 4, 3, (float) span(c.t, RUN, 0.3), 0, 1 - wilt);
        // La mano: sale detrás de él con los dedos abiertos, se le cierra por encima como un cepo y, al lanzarlo, se vuelca hacia delante y lo suelta.
        double shut = snap(span(c.t, 0.27, SHUT)) * (1 - smooth(span(end, -0.03, 0.10))), lean = 0.95 * flick * flick * (1 - 0.25 * smooth(span(end, 0.05, 0.4))) - (whole ? 0.13 * smooth(span(c.t, 0.80, THROW - 0.16)) * (1 - flick) : 0), down = 2.2 * wilt * wilt;
        if (c.t > SHUT && end < 0) shut -= 0.035 * (0.5 + 0.5 * Math.sin((c.t - SHUT) * 9)); // aprieta
        double[] prop = {end < 0 ? prey[0] : feet[0], low - down, end < 0 ? prey[2] : feet[2]}, hand = mul(facing(prop, to, 0), mul(move(0, 0, -0.95), mul(turn(-lean, 0, 0), move(0, 0, 0.95)))), heart = at(hand, new double[] {0, tall * 0.6, -0.2});
        double palm = snap(span(c.t, RUN, 0.26));
        for (int k = 0; k < 2; k++) s.bone(MODEL, "palma", mul(hand, mul(move(0, tall * (0.10 + 0.27 * k) * palm, -0.86 - 0.06 * k), mul(turn(0, Math.PI, 0.3 * k), scale(PX * (1.75 - 0.20 * k) * palm)))), wood(c), c.vivid(), 0.06);
        for (int k = 0; k < 6; k++) { // las raíces del brazo
            double a = k * 1.047 + 0.2;
            double[] o = {Math.cos(a), -0.28, Math.sin(a)};
            s.bone(MODEL, "raiz", mul(hand, mul(move(0.42 * o[0], 0.02, -0.95 + 0.42 * o[2]), mul(facing(new double[] {0, 0, 0}, o, a), scale(PX * 1.35 * palm)))), wood(c), c.vivid(), 0.04);
        }
        for (int k = 0; k < 5; k++) {
            double born = RUN + 0.015 * k;
            if (c.t < born) continue;
            double[][] all = finger(hand, k, tall, wide, shut), path = upto(all, smooth(span(c.t, born, born + 0.17)));
            branch(s, c, path, k == 4 ? 1.25 : 1.30, 0.66, 0.06 + 0.4 * Math.exp(-Math.abs(c.t - SHUT) * 10));
            for (int i = 4; i < path.length - 1; i += 4) leaves(s, c, add(path[i], sub(path[i], heart), 0.10), heart, 0.24 + 0.03 * i, end - 0.02 * i, 20 + k * 7 + i, 0.62, down);
        }
        double ago = c.t - RUN;
        if (ago >= 0) { dust(s, c, new double[] {feet[0], low - 0.25, feet[2]}, 1.9, 7, DIRT, ago, -1.5); }
        for (int k = 0; k < 9 && ago >= 0 && ago < 1.1; k++) { // los terrones que levanta
            double a = k * 0.698;
            float[] f = Pieces.fall((float) low + 0.1F, 3.0F + 1.5F * AuraPainter.rnd(c.seed + k, 1), (float) low + 0.08F, (float) ago);
            s.bit(new double[] {feet[0] + Math.sin(a) * (0.6 + 1.5 * f[1]), f[0], feet[2] + Math.cos(a) * (0.6 + 1.5 * f[1])}, new double[] {k + f[1] * 6, k * 2, f[1] * 5}, 0.24 * (1 - span(ago, 0.8, 1.1)), k % 3 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
        }
        flash(s, c, c.chest(), 0.9, 0.5, 5, c.t - SHUT);
        if (whole && end >= 0) { // el tirón: las rayas de la mano al soltarlo
            flash(s, c, new double[] {feet[0], low + tall * 0.9, feet[2] + 1.0}, 1.2, 0.3, 9, end);
            double left = 1 - span(end, 0.08, 0.35), go = smooth(end / 0.25);
            if (left > 0) for (int k = 0; k < 7; k++) { double y = low + 0.5 + 0.22 * k, x = feet[0] + 0.5 * Math.sin(k * 2.4); streak(s, new double[] {x, y + 0.5 * go, feet[2] + 0.6 + 2.6 * go}, new double[] {x, y, feet[2] + 0.2 + 1.2 * go}, 0.05, k % 2 == 0 ? 0xFFFFFF : c.pale(), 0.85 * left); }
        }
    }

    // ── El tronco ────────────────────────────────────────────────────────────

    @Override public double[][] built(Cast c) {
        List<double[]> out = new java.util.ArrayList<>();
        if (c.mode == TRUNK) {
            for (int k = 0; k < 7; k++) out.add(new double[] {0, k, 0, 0, 0.05 * (k + 1), c.lasts + 0.05 * (15 - k)});
            for (int k = 0; k < 9; k++) if (k != 4) out.add(new double[] {k % 3 - 1, 6, k / 3 - 1, 0, 0.05 * (out.size() + 1), c.lasts + 0.05 * (15 - out.size())});
        }
        if (c.mode == WALK) for (int k = 0; k < STEPS.length && STEPS[k] < c.lasts; k++) if (c.t >= STEPS[k]) for (int i = 0; i < 9; i++) { double[] on = into(c.grid, c.swings[k]); out.add(new double[] {Math.rint(on[0]) + i % 3 - 1, Math.floor(on[1] + 0.01) - 1, Math.rint(on[2]) + i / 3 - 1, 0, STEPS[k], STEPS[k] + STAYS}); }
        return out.toArray(double[][]::new);
    }

    /** El tronco: las raíces revientan el suelo, la enredadera sube en espiral a la vez que él, y arriba la tarima echa hojas por el borde. */
    private static void trunk(Stage s, Cast c) {
        double end = c.t - c.lasts, left = 1 - span(end, 0.6, 1.2);
        int logs = (int) Math.max(1, Math.min(7, c.reach - 8 > 0 ? c.reach - 8 : c.reach));
        double rise = clamp(c.t / (0.05 * logs)), high = logs * rise * (1 - 0.9 * smooth(span(end, 0.40, 0.85)));
        double[] base = at(c.grid, new double[] {0, 0, 0});
        double low = base[1];
        for (int k = 0; k < 8; k++) { // las raíces
            double a = k * 0.785 + 0.3, out = snap(span(c.t, 0.02 * k * 0.5, 0.20)) * left;
            if (out <= 0.03) continue;
            double[] dir = {Math.sin(a), 0, Math.cos(a)}, hip = add(add(base, dir, 0.52), new double[] {0, 0.55, 0}, 1), knee = add(add(base, dir, 0.52 + 0.65 * out), new double[] {0, 0.16, 0}, 1), toe = add(add(base, dir, 0.55 + 1.35 * out), new double[] {0, -0.08, 0}, 1);
            grown(s, MODEL, "rama", 16, new double[][] {hip, lerp(hip, knee, 0.55), knee, toe}, u -> (1.0 - 0.45 * u) * out, 0.8, wood(c), c.vivid(), 0.04);
            s.bone(MODEL, "raiz", mul(facing(toe, add(dir, new double[] {0, -0.22, 0}, 1), k), scale(PX * 0.75 * out)), wood(c), c.vivid(), 0.04);
        }
        for (int v = 0; v < 2; v++) { // dos enredaderas
            double[][] vine = coil(base, 0.74, 0.1, Math.max(0.2, high - 0.1), 1.6 * high / 7, v * Math.PI + 0.4, 6 + (int) (high * 4));
            if (left > 0) grown(s, MODEL, "rama", 16, vine, u -> (0.55 - 0.22 * u) * (0.3 + 0.7 * left), 0.7, wood(c), c.vivid(), 0.05 + 0.3 * (c.t < 0.5 ? 1 : 0));
            for (int i = 2; i < vine.length; i += 3) {
                double[] o = norm(new double[] {vine[i][0] - base[0], 0.3 * (vine.length > 0 ? 1 : 0), vine[i][2] - base[2]});
                if (end < 0.40 + 0.02 * (vine.length - i) / 2.0) tuft(s, c, vine[i], o, 0.62 * snap(span(c.t, 0.05 * i / 4.0 + 0.08, 0.05 * i / 4.0 + 0.26)), v * 50 + i);
            }
            if (end >= 0) for (int i = 0; i < 16; i++) { double a = i * 2.4 + v; falling(s, c, new double[] {base[0] + Math.sin(a) * 0.9, low + 0.5 + 0.42 * i, base[2] + Math.cos(a) * 0.9}, v * 100 + i, end - 0.40 - 0.02 * (16 - i), 1.1); }
        }
        double crown = c.t - 0.05 * logs;
        for (int k = 0; k < 16; k++) { // el borde de la tarima
            int side = k / 4, n = k % 4;
            double u = -1.25 + 0.83 * n, x = side == 0 ? u : side == 1 ? 1.5 : side == 2 ? -u : -1.5, z = side == 0 ? 1.5 : side == 1 ? -u : side == 2 ? -1.5 : u, y = logs - 0.12 - 0.35 * (k % 2);
            double[] p = at(c.grid, new double[] {x, y, z}), o = norm(way(c.grid, new double[] {side % 2 == 0 ? 0 : x, 0.15, side % 2 == 0 ? z : 0}));
            if (end < 0) {
                tuft(s, c, p, o, 0.85 * snap(span(crown, 0.02 * k, 0.02 * k + 0.2)), 200 + k);
                if (k % 3 == 0 && crown > 0.1) { double hang = (0.5 + 0.5 * AuraPainter.rnd(c.seed + k, 1)) * smooth((crown - 0.1) / 0.4); grown(s, MODEL, "rama", 16, new double[][] {add(p, o, 0.05), add(add(p, o, 0.12), new double[] {0, -hang, 0}, 1)}, q -> 0.24, 0.5, wood(c), c.vivid(), 0.04); tuft(s, c, add(add(p, o, 0.12), new double[] {0, -hang, 0}, 1), new double[] {0.1, -1, 0.1}, 0.42 * smooth((crown - 0.3) / 0.3), 300 + k); }
            } else for (int q = 0; q < 2; q++) falling(s, c, p, 400 + k * 3 + q, end - 0.02 * k - 0.05 * q, 1.2);
        }
        if (c.t < 0.8) { dust(s, c, add(base, new double[] {0, -0.25, 0}, 1), 2.2, 8, DIRT, c.t, -1); for (int k = 0; k < 8; k++) { double a = k * 0.785; float[] f = Pieces.fall((float) low + 0.1F, 3.4F, (float) low + 0.08F, (float) c.t); s.bit(new double[] {base[0] + Math.sin(a) * (0.7 + 1.6 * f[1]), f[0], base[2] + Math.cos(a) * (0.7 + 1.6 * f[1])}, new double[] {k + f[1] * 6, k * 2, f[1] * 5}, 0.26 * (1 - span(c.t, 0.6, 0.8)), k % 2 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER); } }
        cracks(s, c, base[0], base[2], 4, 3, (float) span(c.t, 0, 0.2), 0, left);
        if (c.t > 0.05 * logs) wave(s, c, at(c.grid, new double[] {0, logs - 0.1, 0}), 1.8, crown);
    }

    // ── El suelo ─────────────────────────────────────────────────────────────

    /** Las tablas que le siguen: por donde pasa, brotes en los cantos y ramas que las sujetan por debajo; cuando se le quitan, se caen las hojas. */
    private static void walk(Stage s, Cast c) {
        for (int k = 0; k < STEPS.length && k < c.swings.length; k++) {
            double born = c.t - STEPS[k];
            if (born < 0 || STEPS[k] >= c.lasts) break;
            double ago = born - STAYS;
            if (ago > 1.3) continue;
            double[] at = c.swings[k], old = k > 0 ? c.swings[k - 1] : null;
            boolean moved = old == null || Math.hypot(at[0] - old[0], at[2] - old[2]) > 0.35 || k % 6 == 0;
            if (!moved) continue;
            double[] way = old == null || Math.hypot(at[0] - old[0], at[2] - old[2]) < 0.1 ? new double[] {0, 0, 1} : norm(new double[] {at[0] - old[0], 0, at[2] - old[2]});
            double y = at[1];
            for (int side = -1; side <= 1; side += 2) {
                double[] sd = {way[2] * side, 0, -way[0] * side}, edge = {at[0] + sd[0] * 1.45, y, at[2] + sd[2] * 1.45};
                int key = k * 4 + side + 1;
                double come = snap(born / 0.18);
                if (ago < 0) {
                    tuft(s, c, add(edge, new double[] {0, 0.02, 0}, 1), add(new double[] {0, 0.8, 0}, sd, 0.7), 0.55 * come, key);
                    if (k % 2 == 0) tuft(s, c, add(add(edge, way, 0.5), new double[] {0, -0.35, 0}, 1), add(new double[] {0, -0.2, 0}, sd, 1), 0.70 * come, key + 1);
                    // La rama que la sujeta: del canto al centro, por debajo.
                    double[] a = add(edge, new double[] {0, -0.55, 0}, 1), m = {at[0] + sd[0] * 0.7, y - 1.35, at[2] + sd[2] * 0.7}, b = {at[0] - way[0] * 0.6, y - 1.15, at[2] - way[2] * 0.6};
                    grown(s, MODEL, "rama", 16, upto(new double[][] {b, lerp(b, m, 0.6), m, lerp(m, a, 0.6), a}, smooth(born / 0.22)), u -> 0.62 - 0.25 * u, 0.9, wood(c), c.vivid(), 0.05);
                } else for (int q = 0; q < 3; q++) falling(s, c, add(edge, way, 0.3 * q), key * 7 + q, ago - 0.05 * q, 1.0);
            }
            if (born < 0.35) puff(s, new double[] {at[0] - way[0], y + 0.1, at[2] - way[2]}, 0.2, 0x9CBF6A, k, (int) (born / 0.35 * FxPainter.PUFF_LIFE));
        }
        if (c.t < 0.5) hoop(s, c, new double[] {c.feet[0], c.feet[1] + 0.05, c.feet[2]}, 0.4 + 1.4 * smooth(c.t / 0.4), 0.05, 1 - c.t / 0.5);
    }
}
