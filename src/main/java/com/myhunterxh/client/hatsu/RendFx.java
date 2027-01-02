package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Desgarro. Tres zarpazos de una garra que no se ve: solo las uñas. Cada uno abre en el aire un surco de cuatro cortes en diagonal, más alto que una persona, que se queda abierto un momento. Derecha, izquierda y, tras
 * una pausa con las uñas arriba, el tercero: cae de arriba abajo, el doble de grande, y sigue por el suelo.
 */
public final class RendFx extends HatsuFx {

    static final String MODEL = "desgarro";
    /** Cuándo cae cada uno: lo que dice el servidor. */
    static final double[] WHEN = {0.20, 0.45, 0.70};
    static final double RAISE = 0.13, IN = 0.07, OUT = 0.07, OPEN = 0.42, GONE = 1.75;
    static final int STEPS = 14;
    private static final int CLAW = 0xEEF1F6, RED = AuraPainter.BLOOD;

    @Override public double ends(Cast c) { return GONE; }
    @Override public boolean follows() { return true; }
    @Override public double[] swings() { return WHEN; }
    @Override public boolean busy(Cast c) { return c.t < 0.95; }
    @Override public double hands() { return 0.95; }
    @Override public double shock(Cast c) { double a = 0; for (int k = 0; k < 3; k++) if (c.t >= WHEN[k]) a = (k == 2 ? 0.75 : 0.22) * Math.max(0, 1 - (c.t - WHEN[k]) / (k == 2 ? 0.45 : 0.16)); return a; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.wolf.growl", 0.9F, 0.7F), new Cue(When.LOOSE, WHEN[0] - 0.05, "entity.player.attack.sweep", 1.0F, 0.8F), new Cue(When.LOOSE, WHEN[1] - 0.05, "entity.player.attack.sweep", 1.0F, 0.95F),
            new Cue(When.LOOSE, WHEN[2] - 0.06, "entity.player.attack.sweep", 1.2F, 0.5F), new Cue(When.HIT, WHEN[0], "entity.player.attack.strong", 0.9F, 0.9F), new Cue(When.HIT, WHEN[1], "entity.player.attack.strong", 0.9F, 1.0F),
            new Cue(When.HIT, WHEN[2], "entity.player.attack.crit", 1.1F, 0.6F), new Cue(When.LOOSE, WHEN[2], "block.deepslate.break", 1.2F, 0.6F), new Cue(When.LOOSE, WHEN[2] + 0.03, "entity.generic.explode", 0.5F, 1.5F));

    @Override public Look aura(Cast c) {
        double grip = 0.34 * (1 - span(c.t, 0.8, 1.2));
        return new Look(c.feet, c.stance, 0, c.focus(1, grip), c.focus(-1, grip));
    }

    /** Un punto del corte {@code i} del zarpazo {@code k}, con el cero en sus pies. {@code u}: de 0, donde empieza, a 1. Y detrás, hacia dónde va, hacia fuera y hacia el corte de al lado. */
    private static double[][] path(int k, int i, double u) {
        boolean last = k == 2;
        int side = k == 1 ? -1 : 1;
        // La derecha de quien lanza cae hacia -x.
        double a = last ? -0.34 + 0.50 * u : side * (-0.98 + 1.96 * u), r = last ? 2.0 + 1.5 * u : 2.1 + 1.15 * Math.sin(Math.PI * (0.12 + 0.8 * u)), y = last ? 3.55 - 3.5 * Math.pow(u, 0.85) : 2.75 - 2.35 * smooth(0.06 + 0.9 * u);
        double b = a + 0.01 * (last ? 0.5 : side * 1.96), du = 0.01, r2 = last ? r + 0.015 : 2.1 + 1.15 * Math.sin(Math.PI * (0.12 + 0.8 * (u + du))), y2 = last ? 3.55 - 3.5 * Math.pow(u + du, 0.85) : 2.75 - 2.35 * smooth(0.06 + 0.9 * (u + du));
        double[] p = {Math.sin(a) * r, y, Math.cos(a) * r}, q = {Math.sin(b) * r2, y2, Math.cos(b) * r2}, way = norm(sub(q, p)), out = {Math.sin(a), 0, Math.cos(a)}, across = norm(cross(way, out));
        double gap = (last ? 0.50 : 0.36) * (0.55 + 0.45 * Math.sin(Math.PI * Math.min(1, 0.15 + u)));
        return new double[][] {add(add(p, across, (i - 1.5) * gap), out, i == 1 || i == 2 ? 0.16 : 0), way, out, across};
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > GONE) return;
        Cast red = c.dyed(RED);
        for (int k = 0; k < 3; k++) {
            double ago = c.t - WHEN[k], start = WHEN[k] - IN, go = span(c.t, start, WHEN[k] + OUT), u = go * go * (1.9 - 0.9 * go);
            double[] m = c.swing(k, k == 2 ? 0 : 0.7);
            boolean last = k == 2;
            double left = 1 - span(ago, last ? 0.22 : 0.10, last ? OPEN + 0.22 : OPEN);
            if (u > 0 && left > 0) for (int i = 0; i < 4; i++) groove(s, c, red, m, k, i, u, left, ago);
            claws(s, c, m, k, u, start);
            if (ago < 0) continue;
            double[] heart = at(m, path(k, 1, 0.5)[0]);
            if (c.struck == null && !c.mine) flash(s, red, heart, last ? 1.0 : 0.6, 0.3, k * 9, ago);
        }
        // Las uñas arriba, quietas: lo que avisa del tercero.
        double glint = c.t - 0.575;
        if (glint >= 0 && !c.mine) flash(s, c, at(c.swing(2, 0), add(path(2, 1, 0)[0], new double[] {0, 0.5, 0.3}, 1)), 0.75, 0.2, 31, glint);
        ground(s, c, red);
        if (c.struck == null || c.wall) return;
        marks(s, c, red, c.chest(), 0);
        for (int n = 0; n < c.others.length; n++) marks(s, c, red, c.others[n], n + 1);
    }

    /** El surco: negro por dentro y con el filo encendido. Se abre al pasar la uña y se cierra por las puntas. */
    private static void groove(Stage s, Cast c, Cast red, double[] m, int k, int i, double u, double left, double ago) {
        boolean last = k == 2;
        double fat = (last ? 0.17 : 0.115) * (i == 1 || i == 2 ? 1.15 : 0.8) * (c.mine ? 0.55 : 1), wide = 1 + 0.55 * Math.exp(-Math.pow((ago - 0.05) / 0.06, 2)), from = 0.5 * (1 - left) * (1 - left);
        double[] was = null, side = null;
        double had = 0;
        for (int j = 0; j <= STEPS; j++) {
            double v = from + (Math.min(u, 1 - from) - from) * j / STEPS;
            if (u < from) return;
            double[][] p = path(k, i, v);
            double[] at = at(m, p[0]), n = way(m, p[3]);
            if (last) n = norm(add(n, cross(way(m, p[1]), norm(sub(s.eye(), at))), dot(n, cross(way(m, p[1]), sub(s.eye(), at))) < 0 ? -0.9 : 0.9)); // de lado también se le ve el ancho
            double jag = 1 + 0.30 * (AuraPainter.rnd(c.seed + k * 50 + i * 20 + j, 1) - 0.5), w = fat * wide * jag * Math.pow(Math.sin(Math.PI * Math.min(0.97, 0.05 + 0.92 * (v - from) / Math.max(0.05, 1 - 2 * from))), 0.7) * (0.25 + 0.75 * left);
            double away = c.mine ? clamp((length(sub(at, s.eye())) - 1.0) / 1.2) : 1;
            if (was != null && away > 0) {
                strip(s, was, at, side, n, had * 1.55, w * 1.55, 0, red.vivid(), 0.85 * away);
                strip(s, was, at, side, n, had * 1.05, w * 1.05, 0.02, 0xFFFFFF, away);
                strip(s, was, at, side, n, had * 0.78, w * 0.78, 0.04, 0x1A0308, away);
            }
            was = at;
            side = n;
            had = w;
        }
        if (ago > 0) for (int n = 0; n < 2; n++) flecks(s, red, at(m, path(k, i, 0.25 + 0.5 * n)[0]), 2, k * 40 + i * 8 + n, (float) left, 1);
    }

    /** {@code near}: lo que se acerca a quien mira, para que una capa no se pelee con la de debajo. */
    private static void strip(Stage s, double[] p, double[] q, double[] na, double[] nb, double wa, double wb, double near, int rgb, double alpha) {
        double[] a = add(p, norm(sub(s.eye(), p)), near), b = add(q, norm(sub(s.eye(), q)), near);
        s.glow(new double[][] {add(a, na, wa), add(b, nb, wb), add(b, nb, -wb), add(a, na, -wa)}, plain(rgb), 0xFFFFFF, alpha);
    }

    /** Las uñas: aparecen arriba, se abren, pasan y se van. */
    private static void claws(Stage s, Cast c, double[] m, int k, double u, double start) {
        boolean last = k == 2;
        double born = snap(span(c.t, start - (last ? 0.17 : RAISE), start - 0.03)), gone = span(c.t, WHEN[k] + OUT * 0.6, WHEN[k] + OUT + 0.09), big = (last ? 1.75 : 1.2) * born * (1 - gone);
        if (big <= 0.02) return;
        double wind = span(c.t, start - (last ? 0.17 : RAISE), start) * (1 - Math.min(1, u * 8)), spread = 0.16 * wind;
        int tint = AuraPainter.mix(CLAW, c.rgb, 0.10F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.55F);
        for (int i = 0; i < 4; i++) {
            double[][] p = path(k, i, u);
            double[] out = way(m, p[2]), go = way(m, p[1]), across = way(m, p[3]), at = add(add(at(m, p[0]), go, -0.35 * wind), out, last ? -0.95 : -0.72);
            if (c.mine && length(sub(at, s.eye())) < 0.9) continue;
            // La punta, hacia fuera; y se vence hacia donde va.
            double[] ahead = norm(add(out, go, 0.30)), up = norm(add(scaled(go, -1), ahead, dot(go, ahead)));
            double[] x = norm(cross(ahead, up));
            double[] own = mul(axes(x, up, ahead, at), mul(turn(0, (i - 1.5) * -spread * Math.signum(dot(x, across)), 0), scale(PX * big * (c.mine ? 0.7 : 1))));
            s.bone(MODEL, "garra_" + (i + 1), own, tint, shine, 0.75);
            s.bone(MODEL, "mechon_" + (i + 1), own, c.vivid(), 0xFFFFFF, 0.7);
        }
    }

    /** El tercero sigue por el suelo: cuatro zanjas que corren hacia delante y levantan la tierra a los lados. */
    private static void ground(Stage s, Cast c, Cast red) {
        double ago = c.t - WHEN[2];
        if (ago < 0) return;
        double[] m = c.swing(2, 0);
        double far = Math.max(2, c.reach) + 0.2, run = 1 - Math.pow(1 - span(ago, 0, 0.13), 2), left = 1 - smooth(span(ago, 0.62, GONE - WHEN[2]));
        for (int i = 0; i < 4; i++) {
            double turn = -0.20 + 0.135 * i, near = 1.15;
            for (double d = near; d < near + (far - near) * run; d += 0.42) {
                int key = c.seed + i * 71 + (int) (d * 100);
                double x = Math.sin(turn) * d * 1.25 + 0.10 * (AuraPainter.rnd(key, 1) - 0.5), z = d;
                double[] p = at(m, new double[] {x, 0, z});
                double y = s.floor(p[0], p[2]), old = ago - 0.13 * (d - near) / (far - near);
                if (Math.abs(y - m[7]) > 1.6) continue;
                double w = 0.15 * left * Math.sin(Math.PI * Math.min(0.96, 0.2 + 0.78 * (d - near) / (far - near)));
                double[] along = way(m, new double[] {Math.sin(turn) * 1.25, 0, 1}), over = way(m, new double[] {1, 0, 0});
                // La zanja: un tajo negro con el borde encendido que se enfría.
                s.sheet(new double[] {p[0], y + 0.045, p[2]}, scaled(over, w * 1.7), scaled(along, 0.25), plain(AuraPainter.mix(red.vivid(), 0x3A1016, (float) span(old, 0.1, 0.7))), 0xFFFFFF, 0.9 * left);
                s.sheet(new double[] {p[0], y + 0.06, p[2]}, scaled(over, w), scaled(along, 0.25), plain(0x0E0406), 0xFFFFFF, left);
                // Y la tierra, a los lados.
                for (int e = -1; e <= 1; e += 2) {
                    double v = 2.2 + 2.6 * AuraPainter.rnd(key, 4 + e), push = 0.7 * AuraPainter.rnd(key, 7 + e), size = (0.16 + 0.20 * AuraPainter.rnd(key, 10 + e)) * left * (c.mine ? 0.65 : 1);
                    float[] f = fall(0.05F, (float) v, 0.05F, (float) Math.max(0, old));
                    double[] q = add(add(p, over, e * (0.20 + push * f[1])), along, 0.4 * f[1]);
                    if (c.mine && f[0] > 0.9) continue;
                    s.bit(new double[] {q[0], y + f[0] - 0.02, q[2]}, new double[] {e * 0.5 + f[1] * 7, key % 6, e * f[1] * 5}, size, (int) (d * 10) % 3 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
                }
            }
        }
        double[] hit = at(m, new double[] {0, 0, 2.4});
        hit[1] = s.floor(hit[0], hit[2]);
        if (!c.mine) flash(s, red, add(hit, new double[] {0, 0.5, 0}, 1), 1.3, 0.5, 51, ago);
        wave(s, red, hit, 3.0, ago);
        cracks(s, red, hit[0], hit[2], 5, 7, (float) span(ago, 0, 0.12), (float) Math.max(0, 1 - ago / 0.5), left);
        if (!c.mine) dust(s, c, hit, 2.8, 8, 0xA8977F, ago, 0);
    }

    /** Lo que le queda a cada uno: los cortes de cada zarpazo, que van perdiendo luz. */
    private static void marks(Stage s, Cast c, Cast red, double[] at, int n) {
        for (int k = 0; k < 3; k++) {
            double ago = c.t - WHEN[k];
            if (ago < 0) continue;
            flash(s, k == 2 ? red : c, at, k == 2 ? 1.1 : 0.6, 0.6, 5 + k + n * 7, ago);
            double left = 1 - span(ago, 0.35, 0.85);
            if (left <= 0 || c.mine && length(sub(at, s.eye())) < 1.5) continue;
            double[] to = norm(sub(s.eye(), at)), mid = add(at, to, 0.42), x = s.right(), dir = norm(add(scaled(s.up(), -1), x, k == 1 ? 0.9 : k == 0 ? -0.9 : 0.15)), side = norm(cross(dir, to));
            for (int i = -1; i <= 1; i++) {
                double[] p = add(mid, side, 0.17 * i), a = add(p, dir, -0.42), b = add(p, dir, 0.42);
                streak(s, p, a, 0.045 * left, red.vivid(), left);
                streak(s, p, b, 0.045 * left, red.vivid(), left);
                streak(s, p, lerp(p, a, 0.8), 0.018 * left, 0xFFFFFF, left);
                streak(s, p, lerp(p, b, 0.8), 0.018 * left, 0xFFFFFF, left);
            }
        }
    }
}
