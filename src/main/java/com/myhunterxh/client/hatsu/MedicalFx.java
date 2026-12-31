package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Nen Médico. Dura: una cinta doble y tranquila que va de la mano a quien peor está, le da una vuelta y se reparte por el suelo como agua; dos veces por segundo la recorre un latido, y él suelta una
 * cruz pequeña. Si el herido es quien lo usa, la cinta da la vuelta a su propio cuerpo. Desaparecer: se suelta de la mano y se posa. Es verde, no del color del tipo: cura.
 */
public final class MedicalFx extends HatsuFx {

    static final int GREEN = 0x55FF99, PALE = 0xD4FFE6, DEEP = 0x1FB866;
    static final double REACH = 0.35, FADE = 0.6;

    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts + 0.1; }
    @Override public double hands() { return 0.2; }
    @Override public boolean follows() { return true; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.amethyst_block.resonate", 0.7F, 1.4F), new Cue(When.HIT, REACH, "block.brewing_stand.brew", 0.5F, 1.8F), new Cue(When.HIT, 1.0, "block.amethyst_block.chime", 0.5F, 1.2F),
            new Cue(When.HIT, 2.0, "block.amethyst_block.chime", 0.5F, 1.35F), new Cue(When.HIT, 3.0, "block.amethyst_block.chime", 0.5F, 1.5F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] hand = c.mine ? add(c.hand(s, 1), s.right(), -0.42 * c.side) : lerp(c.hand(s, 1), c.hand(s, -1), 0.5), who = c.target != null ? c.target : c.struck != null ? c.struck : c.feet;
        boolean self = who == c.feet;
        double gone = span(c.t, c.lasts, ends(c)), left = 1 - gone, run = smooth(span(c.t, 0, REACH)), r = (self ? 0.62 : c.wide + 0.32), top = self ? 1.45 : c.tall * 1.45;
        for (int n = 0; n < 2; n++) {
            // De la mano a él, y alrededor de él de arriba abajo.
            double turn = c.t * 0.9 + n * Math.PI;
            double[][] wrap = coil(who, r, top, 0.12, 1.75, turn, 30);
            double[][] path = self ? wrap : join(line(hand, wrap[0], c.t, n), wrap);
            int many = path.length, shown = (int) (run * (many - 1)), lost = (int) (gone * (many - 1));
            for (int i = lost; i < shown; i++) {
                double u = i / (double) (many - 1), beat = Math.exp(-Math.pow((u - (c.t % 0.5) * 2.4) * 9, 2)), wide = (c.mine && u < 0.2 ? 0.4 + 3 * u : 1) * (0.050 + 0.055 * beat) * (0.7 + 0.3 * Math.sin(u * 18 - c.t * 4 + n * 2));
                if (c.mine && self && path[i][1] > c.feet[1] + 1.0) continue;
                double sink = 0.25 * gone * (1 - u);
                double[] a = add(path[i], new double[] {0, -sink, 0}, 1), b = add(path[i + 1], new double[] {0, -sink, 0}, 1);
                ribbon(s, a, b, wide * 1.9, plain(n == 0 ? GREEN : DEEP), 0.55 * left);
                ribbon(s, a, b, wide * 0.8, plain(PALE), 0.95 * left);
            }
        }
        if (run >= 1) { // el agua, a sus pies
            double low = s.floor(who[0], who[2]) + 0.03;
            for (int k = 0; k < 2; k++) {
                double u = (c.t * 0.9 + k * 0.5) % 1, q = 0.35 + 1.05 * u;
                circle(s, new double[] {who[0], low, who[2]}, q, 0.10 * (1 - u) + 0.03, k % 2 == 0 ? GREEN : PALE, 0.8 * (1 - u) * left);
            }
            for (int k = 0; k < 6; k++) { // crucecitas que suben, sin prisa
                double u = (c.t * 0.55 + k / 6.0) % 1, a = k * 2.399;
                if (c.t - REACH < u / 0.55) continue;
                double[] p = {who[0] + Math.cos(a) * (r + 0.12), who[1] + 0.35 + 1.7 * u, who[2] + Math.sin(a) * (r + 0.12)};
                if (!c.mine || !self) cross(s, p, 0.15 * Math.sin(Math.PI * Math.min(1, u * 1.6)) * left, 0.95);
            }
        }
        double pump = 0.16 + 0.03 * Math.sin(c.t * 6.2832 * 2);
        if (left > 0.4) for (int k = 0; k < 4; k++) { // una luz en la mano, de cuatro puntas
            double a = k * 1.5708 + 0.5 * c.t;
            double[] n = add(scaled(s.right(), Math.cos(a)), s.up(), Math.sin(a));
            streak(s, hand, add(hand, n, pump * run * (c.mine ? 0.55 : 2.0)), (c.mine ? 0.035 : 0.075) * run, k % 2 == 0 ? PALE : GREEN, 0.95);
        }
    }

    /** El tramo por el aire: ondea despacio, y las dos cintas se cruzan por el camino. */
    private static double[][] line(double[] from, double[] to, double t, int n) {
        double[][] out = new double[22][], xy = sides(norm(sub(to, from)));
        for (int i = 0; i < out.length; i++) {
            double u = i / (double) out.length, belly = Math.sin(Math.PI * u), a = u * 7 - t * 2.2 + n * Math.PI;
            out[i] = add(add(lerp(from, to, u), xy[0], 0.20 * belly * Math.cos(a)), new double[] {0, 1, 0}, 0.16 * belly * Math.sin(a) + 0.18 * belly);
        }
        return out;
    }

    static void circle(Stage s, double[] mid, double r, double wide, int rgb, double alpha) {
        for (int k = 0; k < 24; k++) {
            double a = k / 24.0 * 6.2832, b = (k + 1) / 24.0 * 6.2832;
            double[] n = {Math.cos(a), 0, Math.sin(a)}, m = {Math.cos(b), 0, Math.sin(b)};
            s.glow(new double[][] {add(mid, n, r), add(mid, m, r), add(mid, m, r - wide), add(mid, n, r - wide)}, plain(rgb), 0xFFFFFF, alpha);
        }
    }

    /** Una cruz, de cara a quien mira. */
    private static void cross(Stage s, double[] at, double half, double alpha) {
        if (half < 0.02) return;
        s.sprite(at, half, half * 0.36, plain(GREEN), 0xFFFFFF, alpha);
        s.sprite(at, half * 0.36, half, plain(GREEN), 0xFFFFFF, alpha);
        s.sprite(at, half * 0.62, half * 0.15, plain(0xFFFFFF), 0xFFFFFF, alpha);
        s.sprite(at, half * 0.15, half * 0.62, plain(0xFFFFFF), 0xFFFFFF, alpha);
    }
}
