package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Topo. Se hunde girando como una barrena, y a partir de ahí no se le ve: se ve la tierra. Un lomo que corre levantando el suelo por delante y una zanja revuelta detrás, que se va cerrando. Cuando sale, el lomo se para, el suelo se hincha… y
 * revienta hacia arriba con quien tuviera encima. Todo está hecho con el propio suelo que pisa.
 */
public final class MoleFx extends HatsuFx {

    /** Lo que tarda en hundirse, lo que aguanta la zanja antes de cerrarse, lo que tarda en reventar al salir y en caer todo. */
    static final double SINK = 0.26, HEALS = 1.7, SWELL = 0.07, SETTLE = 1.5;
    /** Lo que se abre al salir. */
    private static final double WIDE = 2.2;
    /** Lo han sacado de un golpe: el suelo lo escupe, y no levanta a nadie. */
    private static final int DUG = 1;

    @Override public double ends(Cast c) { return c.again >= 0 ? c.t - c.again + SETTLE : c.lasts + HEALS; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public boolean bites() { return true; }
    @Override public boolean follows() { return true; }
    @Override public boolean stays() { return true; }
    @Override public boolean hides(Cast c) { return c.t > SINK && (c.again < 0 ? c.t < c.lasts : c.again < SWELL); }
    @Override public double treads() { return HEALS; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return mode != DUG || !cue.sound().endsWith("explode"); }
    @Override public double shock(Cast c) { return c.again >= 0 ? (c.mode == DUG ? 0.3 : 0.55) * Math.max(0, 1 - c.again / 0.4) : 0.22 * Math.max(0, 1 - c.t / 0.5); }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.rooted_dirt.break", 1.4F, 0.6F), new Cue(When.LOOSE, 0.08, "block.gravel.break", 1.3F, 0.6F), new Cue(When.LOOSE, 0.20, "entity.warden.dig", 0.5F, 1.8F),
            new Cue(When.AGAIN, 0, "block.rooted_dirt.break", 1.5F, 0.5F), new Cue(When.AGAIN, 0.02, "entity.generic.explode", 0.6F, 0.8F), new Cue(When.AGAIN, 0.06, "block.gravel.break", 1.5F, 0.6F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.t < SINK ? c.stance : AuraPainter.Shape.NONE, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        if (c.t < 1.2) sink(s, c);
        furrow(s, c);
        if (c.again < 0 && c.t > SINK * 0.6 && c.t < c.lasts) hump(s, c, 1 - 0.4 * (1 - span(c.t, SINK * 0.6, SINK + 0.2)));
        if (c.again >= 0) burst(s, c);
    }

    private static double ground(Stage s, Cast c, double x, double z) { double y = s.floor(x, z); return Math.abs(y - c.feet[1]) > 2.5 ? c.feet[1] : y; }

    /** Cómo se hunde: el suelo gira a su alrededor hacia dentro y la tierra sale despedida por arriba, en espiral. */
    private static void sink(Stage s, Cast c) {
        // Va con quien lo lanza: el agujero se queda en el primer sitio que pisó.
        double[] at = c.trod.length > 0 && c.t < HEALS - 0.1 ? c.trod[c.trod.length - 1] : c.feet;
        double low = ground(s, c, at[0], at[2]), in = span(c.t, 0, SINK), left = 1 - span(c.t, 0.7, 1.2);
        for (int k = 0; k < 15; k++) {
            double a = k * 0.4189 + 7 * in * in, r = 1.05 - 0.42 * in + 0.15 * AuraPainter.rnd(k, 1);
            s.bit(new double[] {at[0] + Math.cos(a) * r, low + (0.10 + 0.22 * Math.sin(Math.PI * in)) * left - 0.12 * (1 - left), at[2] + Math.sin(a) * r}, new double[] {0.55 * Math.sin(a), a, -0.55 * Math.cos(a)}, (0.40 + 0.16 * AuraPainter.rnd(k, 2)) * Math.max(0.01, left), k % 3 == 0 ? Stage.Bit.UNDER : Stage.Bit.TOP);
        }
        for (int k = 0; k < 30; k++) {
            double wait = 0.24 * k / 30, ago = c.t - wait, a = k * 1.05 + 8 * wait, v = 1.1 + 1.2 * AuraPainter.rnd(k, 3);
            if (ago < 0 || left <= 0 || c.mine && k % 2 == 0) continue;
            float[] f = fall(0.1F, 3.4F + 2.6F * AuraPainter.rnd(k, 4), 0.06F, (float) ago);
            double d = 0.35 + v * f[1], b = a + 1.4 * f[1]; // salen en espiral: los lanza la barrena
            s.bit(new double[] {at[0] + Math.cos(b) * d, low + f[0], at[2] + Math.sin(b) * d}, new double[] {f[1] * 9 + k, f[1] * 7, k}, (0.13 + 0.15 * AuraPainter.rnd(k, 5)) * left, k % 4 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
        }
        ring(s, new double[] {at[0], low, at[2]}, 10, 0.5, 1.5, 0.42, 0x9C8466, 2, span(c.t, 0.02, 0.6));
    }

    /** Hacia dónde va, según lo último que ha pisado. Si está parado, null. */
    private static double[] heading(Cast c) {
        for (double[] p : c.trod) if (p[3] > 0.08 && Math.hypot(c.feet[0] - p[0], c.feet[2] - p[2]) > 0.18) return norm(new double[] {c.feet[0] - p[0], 0, c.feet[2] - p[2]});
        return null;
    }

    /** El lomo: trozos del suelo montados unos sobre otros, que suben por delante y caen por detrás. */
    private static void hump(Stage s, Cast c, double much) {
        double[] way = heading(c), to = way != null ? way : new double[] {Math.sin(c.t * 1.3), 0, Math.cos(c.t * 1.3)}, side = {-to[2], 0, to[0]};
        double run = way != null ? 1 : 0;
        if (c.mine) for (int k = 0; k < 9; k++) { // en sus ojos, la tierra que aparta: salta por abajo, a los lados de la mira
            double now = c.t / 0.40 + k * 0.37, u = now % 1, e = k % 2 == 0 ? 1 : -1, x = e * (0.16 + 0.10 * (k / 2) + 0.18 * u), y = -0.62 + (0.85 - 0.05 * k) * u - 1.0 * u * u;
            s.bit(add(add(add(s.eye(), s.ahead(), 0.80), s.right(), x), s.up(), y), new double[] {u * 8 + k, u * 6, k}, (0.07 + 0.05 * AuraPainter.rnd((int) now * 13 + k, 8)) * much, k % 3 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
        }
        for (int row = 0; row < 5; row++) for (int k = -2; k <= 2; k++) {
            double u = ((row + (run > 0 ? c.t * 7 : 0)) % 5) / 5, along = 0.62 - 1.35 * u, across = k * 0.33 * (0.75 + 0.5 * u), shape = Math.sin(Math.PI * Math.min(1, 0.22 + 0.86 * u)) * (1 - 0.20 * k * k);
            if (Math.abs(k) == 2 && (row + k) % 2 == 0) continue;
            double x = c.feet[0] + to[0] * along + side[0] * across, z = c.feet[2] + to[2] * along + side[2] * across, shake = 0.05 * Math.sin(c.t * 31 + row * 2 + k * 3), high = (0.55 * Math.max(0, shape) + shake) * much;
            double tip = 0.75 - 1.5 * u;
            s.bit(new double[] {x, ground(s, c, x, z) - 0.06 + high, z}, new double[] {-to[2] * tip + 0.15 * k * to[0], Math.atan2(to[0], to[2]) + 0.25 * Math.sin(row * 5 + k), to[0] * tip * -1}, 0.40 + 0.06 * ((row + k + 7) % 3), (row * 3 + k + 9) % 4 == 0 ? Stage.Bit.UNDER : Stage.Bit.TOP);
        }
        for (int k = 0; k < 9; k++) { // los terrones que le saltan de la proa
            double life = 0.45, now = c.t / life + k * 0.37, u = now % 1, e = k % 2 == 0 ? 1 : -1;
            int turn = (int) now * 13 + k;
            double lx = 0.45 + 0.3 * u * (run > 0 ? -1.5 : 1), lz = e * (0.30 + 0.75 * u * (0.5 + AuraPainter.rnd(turn, 6))), y = 0.35 + 1.9 * u - 2.6 * u * u;
            if (y > 0) s.bit(new double[] {c.feet[0] + to[0] * lx + side[0] * lz, ground(s, c, c.feet[0], c.feet[2]) + y * much, c.feet[2] + to[2] * lx + side[2] * lz}, new double[] {u * 9 + k, u * 7, k}, 0.13 + 0.10 * AuraPainter.rnd(turn, 7), k % 3 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
        }
        if (run > 0) for (int k = 0; k < 3; k++) { double u = (c.t * 2.2 + k / 3.0) % 1; puff(s, new double[] {c.feet[0] - to[0] * (0.3 + u), ground(s, c, c.feet[0], c.feet[2]) + 0.3 + 0.3 * u, c.feet[2] - to[2] * (0.3 + u)}, 0.28 + 0.25 * u, 0x9C8466, k, (int) (u * 9)); }
    }

    /** La zanja: la tierra echada a los dos lados y una raya oscura en medio, que se cierra por donde empezó. */
    private static void furrow(Stage s, Cast c) {
        double[] last = null;
        int n = 0;
        double skip = c.again >= 0 ? c.again : 0;
        for (double[] p : c.trod) {
            if (last == null) { last = p; continue; }
            double d = Math.hypot(p[0] - last[0], p[2] - last[2]);
            if (d < 0.42) continue;
            double[] way = norm(new double[] {last[0] - p[0], 0, last[2] - p[2]}), side = {-way[2], 0, way[0]};
            double age = p[3] + 0 * skip, heal = 1 - smooth(span(age, HEALS * 0.35, HEALS)), y = ground(s, c, p[0], p[2]);
            int key = (int) Math.round(Math.hypot(p[0], p[2]) * 2.4) * 7; // el mismo terrón, fotograma a fotograma
            n++;
            if (heal <= 0) break;
            for (int e = -1; e <= 1; e += 2) {
                double out = 0.52 + 0.10 * AuraPainter.rnd(key, e + 2), size = (0.30 + 0.14 * AuraPainter.rnd(key, e + 4)) * (0.35 + 0.65 * heal);
                s.bit(new double[] {p[0] + side[0] * out * e, y + 0.13 * heal - 0.10, p[2] + side[2] * out * e}, new double[] {-way[0] * 0.55 * e + 0.2, Math.atan2(way[0], way[2]) + key, -way[2] * 0.55 * e}, size, (key + e) % 3 == 0 ? Stage.Bit.UNDER : Stage.Bit.TOP);
                if (key % 2 == 0) s.bit(new double[] {p[0] + side[0] * (out - 0.24) * e, y + 0.04 * heal - 0.10, p[2] + side[2] * (out - 0.24) * e}, new double[] {0.5, key, 0.4 * e}, size * 0.7, Stage.Bit.UNDER);
            }
            double[] a = {last[0], ground(s, c, last[0], last[2]) + 0.03, last[2]}, b = {p[0], y + 0.03, p[2]};
            double w = 0.30 * heal;
            s.glow(new double[][] {add(a, side, -w), add(a, side, w), add(b, side, w), add(b, side, -w)}, plain(0x2A1C10), 0xFFFFFF, 0.72 * heal);
            last = p;
        }
    }

    /** Cómo sale: el suelo se hincha un instante y revienta hacia arriba. */
    private static void burst(Stage s, Cast c) {
        double ago = c.again - SWELL, left = 1 - span(ago, 1.0, 1.4), wide = c.mode == DUG ? WIDE * 0.62 : WIDE;
        float much = c.mode == DUG ? 0.55F : 1;
        double[] at = {c.feet[0], ground(s, c, c.feet[0], c.feet[2]), c.feet[2]};
        if (c.trod.length > 0) { // donde salió, aunque ya se haya ido de ahí
            double[] p = c.trod[c.trod.length - 1];
            for (double[] q : c.trod) if (q[3] >= c.again) { p = q; break; }
            at = new double[] {p[0], ground(s, c, p[0], p[2]), p[2]};
        }
        if (ago < 0) { for (int k = 0; k < 14; k++) { double a = k * 2.399, r = 0.15 + 0.11 * k; s.bit(new double[] {at[0] + Math.cos(a) * r, at[1] + 0.55 * (1 - r / 1.9) * (1 + ago / SWELL), at[2] + Math.sin(a) * r}, new double[] {0.3 * Math.sin(a), a, -0.3 * Math.cos(a)}, 0.55, Stage.Bit.TOP); } return; }
        // La corona: losas enteras que se levantan de canto y vuelven a caer.
        for (int k = 0; k < 9 && left > 0; k++) {
            double a = k * 0.698 + 0.2, go = span(ago, 0, 0.16), back = smooth(span(ago, 0.55, 1.15)), r = wide * (0.42 + 0.44 * snap(go)), tip = 1.15 * snap(go) * (1 - 0.72 * back);
            slab(s, new double[] {at[0] + Math.cos(a) * r, at[1] + (0.42 * snap(go) + 0.2 * Math.sin(Math.PI * go)) * (1 - back) - 0.1 * (1 - left), at[2] + Math.sin(a) * r}, new double[] {Math.sin(a) * tip, 0, -Math.cos(a) * tip}, 2, (c.mine ? 0.30 : 0.42) * (wide / WIDE) * (0.3 + 0.7 * left));
        }
        // El surtidor: una columna de tierra que sube con quien estuviera encima.
        for (int k = 0; k < 44 * much; k++) {
            double wait = 0.10 * AuraPainter.rnd(k, 1), t = ago - wait, a = k * 2.399, out = 0.25 + 1.9 * AuraPainter.rnd(k, 2) * AuraPainter.rnd(k, 3);
            if (t < 0 || left <= 0 || c.mine && out < 0.7) continue;
            float[] f = fall(0.2F, much * (6.0F + 6.0F * AuraPainter.rnd(k, 4) - (float) out * 1.3F), 0.10F, (float) t);
            s.bit(new double[] {at[0] + Math.cos(a) * (0.2 + out * f[1]), at[1] + f[0], at[2] + Math.sin(a) * (0.2 + out * f[1])}, new double[] {f[1] * 8 + k, f[1] * 6, k}, (0.18 + 0.34 * AuraPainter.rnd(k, 5)) * left, k % 3 == 0 ? Stage.Bit.TOP : k % 7 == 0 ? Stage.Bit.STONE : Stage.Bit.UNDER);
        }
        cracks(s, c.dyed(0x3A2716), at[0], at[2], 2 * wide, 5, (float) span(ago, 0, 0.12), 0, left);
        for (int k = 0; k < 5; k++) { double u = span(ago, 0.02 * k, 0.6 + 0.05 * k); if (u > 0 && u < 1 && !c.mine) puff(s, new double[] {at[0] + 0.3 * Math.sin(k * 2), at[1] + 0.5 + 0.55 * k + 0.7 * u, at[2] + 0.3 * Math.cos(k * 2)}, 0.7 + 0.3 * u, 0x9C8466, k, (int) (u * 9)); }
        dust(s, c, at, wide + 0.4, 16, 0x9C8466, ago, 0.5);
        for (int k = 0; k < c.others.length; k++) flash(s, c, c.others[k], 1.0, 0.5, k, ago);
        if (c.target != null && c.mode != DUG) flash(s, c, c.chest(), 1.2, 0.5, 20, ago);
    }
}
