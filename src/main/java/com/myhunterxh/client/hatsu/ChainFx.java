package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Cadena de Rayo. Lanzar: una bola de chispas en la palma, y el rayo sale. Golpear: salta de uno a otro, en el orden en que los pilla y cada vez más fino, y cada salto se queda encendido detrás. Cuando ya no hay a
 * quién saltar, la red entera se descarga a la vez y se va al suelo por los pies de todos. Con uno solo, da la vuelta y le pega otra vez.
 */
public final class ChainFx extends HatsuFx {

    /** Cuándo sale, cada cuánto salta, y lo que aguanta encendida la red antes de descargarse. */
    static final double START = 0.04, HOP = 0.11, HOLD = 0.16;

    /** A cuántos ha dado: con uno solo, dos golpes. */
    private static int hits(Cast c) { return c.struck == null ? 1 : c.others.length == 0 ? 2 : 1 + c.others.length; }
    /** Cuándo se descarga la red. */
    private static double boom(Cast c) { return START + HOP * hits(c) + HOLD; }

    @Override public double ends(Cast c) { return boom(c) + 0.9; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public double hands() { return 0.3; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double ago = c.t - boom(c); return c.t < START ? 0 : ago < 0 ? 0.16 * Math.exp(-((c.t - START) % HOP) * 20) : 0.6 * Math.max(0, 1 - ago / 0.35); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.amethyst_block.resonate", 1.0F, 2.0F), new Cue(When.LOOSE, START, "entity.lightning_bolt.impact", 1.0F, 1.6F), new Cue(When.HIT, HOP, "entity.firework_rocket.twinkle", 0.9F, 1.6F), new Cue(When.HIT, 2 * HOP, "entity.firework_rocket.twinkle", 0.9F, 1.8F),
            new Cue(When.HIT, 0.42, "entity.lightning_bolt.impact", 1.3F, 1.1F), new Cue(When.HIT, 0.42, "entity.lightning_bolt.thunder", 0.5F, 1.8F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.5 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.34 * (1 - c.t / 0.5))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] hand = c.hand(s, 1);
        double end = boom(c), after = c.t - end;
        double ball = after < 0 ? 1 - 0.5 * span(c.t, START, end) : 0;
        if (ball > 0) {
            double r = (c.mine ? 0.14 : 0.30) * ball * (0.85 + 0.15 * (c.beat % 2));
            s.sprite(hand, r, r, DomeFx.core(c), 0xFFFFFF, 1);
            for (int k = 0; k < 4; k++) { double a = c.beat * 2.4 + k * 1.571; bolt(s, c, hand, add(add(hand, s.right(), Math.cos(a) * r * 1.9), s.up(), Math.sin(a) * r * 1.9), 0.4 * r, 60 + k, 0); }
        }
        if (c.t < START) return;
        double[] from = hand;
        int n = hits(c);
        for (int k = 0; k < n; k++) {
            boolean again = k == 1 && c.others.length == 0;
            double[] to = c.struck == null ? add(new double[] {0, 1.5, 0}, c.aim, c.reach) : k == 0 || again ? c.chest() : c.others[k - 1];
            double born = c.t - START - HOP * k, thin = Math.pow(0.88, k);
            if (born < 0) break;
            if (after < 0.30) link(s, c, from, to, k, born, after, thin, again);
            if (c.struck != null) {
                flash(s, c, to, (k == 0 ? 1.5 : 1.25) * thin, 0.6, 10 + k, born);
                cage(s, c, to, k, born, after, thin);
                if (after >= 0) ground(s, c, to, k, after);
            }
            from = to;
        }
    }

    /** Un salto: un arco quebrado que se queda encendido. Todos laten a la vez cuando salta el siguiente y, al final, se encienden enteros. */
    private static void link(Stage s, Cast c, double[] from, double[] to, int k, double born, double after, double thin, boolean again) {
        double far = length(sub(to, from)), beat = Math.exp(-((c.t - START) % HOP) * 14), blaze = after < 0 ? 0 : 1 - after / 0.30, strong = Math.max(Math.exp(-born * 14), Math.max(0.30 * beat, blaze)), half = (0.34 + 0.40 * strong + 0.35 * blaze) * thin;
        double[] a = from, mid, b = to;
        if (again) { // no hay más: sube, da la vuelta y vuelve a caerle
            double[] side = norm(cross(c.aim, new double[] {0, 1, 0}));
            mid = add(add(to, new double[] {0, 2.3, 0}, 1), side, 1.1);
            double[] low = add(add(to, new double[] {0, 1.3, 0}, 1), side, 1.7);
            bolt(s, c, to, low, half * 0.8, 20, (float) strong);
            bolt(s, c, low, mid, half * 0.8, 21, (float) strong);
            bolt(s, c, mid, to, half * 1.2, 22, (float) strong);
            return;
        }
        // Cuanto más lejos, más alto salta. El primero va casi recto: es el que se lanza.
        double lift = k == 0 ? 0.05 * far : 0.55 + 0.16 * far;
        double[] side = norm(cross(sub(to, from), new double[] {0, 1, 0}));
        double[] p = add(add(lerp(a, b, 0.34), new double[] {0, lift * 0.9, 0}, 1), side, 0.10 * far * (AuraPainter.rnd(c.seed + k, 1) - 0.5)), q = add(add(lerp(a, b, 0.70), new double[] {0, lift, 0}, 1), side, 0.10 * far * (AuraPainter.rnd(c.seed + k, 2) - 0.5));
        bolt(s, c, a, p, half, 30 + k * 4, (float) strong);
        bolt(s, c, p, q, half, 31 + k * 4, (float) strong);
        bolt(s, c, q, b, half, 32 + k * 4, (float) strong);
        if (strong > 0.25) { // y las ramas que se le escapan
            bolt(s, c, p, add(p, new double[] {(AuraPainter.rnd(c.beat + k, 3) - 0.5) * 2.4, 0.9, (AuraPainter.rnd(c.beat + k, 4) - 0.5) * 2.4}, thin), 0.22 * thin, 33 + k * 4, 0);
            bolt(s, c, q, add(q, new double[] {(AuraPainter.rnd(c.beat + k, 5) - 0.5) * 2.4, -0.8, (AuraPainter.rnd(c.beat + k, 6) - 0.5) * 2.4}, thin), 0.20 * thin, 34 + k * 4, 0);
        }
    }

    /** La jaula: chispas que le dan la vuelta al que ha pillado, mientras espera a los demás. */
    private static void cage(Stage s, Cast c, double[] chest, int k, double born, double after, double thin) {
        double left = after < 0 ? 1 : 1 - after / 0.45;
        if (left <= 0) return;
        double r = (0.55 + (c.wide - 0.3)) * (after < 0 ? 1.0 + 0.35 * Math.exp(-born * 9) : 1 + 0.6 * (1 - left));
        for (int n = 0; n < 5; n++) {
            double a = (c.beat * 0.9 + n * 1.2566 + k) % 6.2832, b = a + 1.5 + 0.8 * AuraPainter.rnd(c.beat + n, k), y = -0.75 + 0.42 * n;
            bolt(s, c, add(chest, new double[] {Math.cos(a) * r, y, Math.sin(a) * r}, 1), add(chest, new double[] {Math.cos(b) * r, y + 0.35, Math.sin(b) * r}, 1), 0.20 * thin * (0.6 + 0.4 * left), 70 + n + k * 6, after < 0 ? 0 : (float) left);
        }
    }

    /** La descarga, que se le va por los pies. */
    private static void ground(Stage s, Cast c, double[] chest, int k, double after) {
        double low = s.floor(chest[0], chest[2]);
        double[] foot = {chest[0], low + 0.05, chest[2]};
        flash(s, c, chest, 1.7, 0.7, 80 + k, after);
        flash(s, c, add(foot, new double[] {0, 0.15, 0}, 1), 1.0, 0.5, 90 + k, after - 0.03);
        cracks(s, c, foot[0], foot[2], 3.4, 40 + k, (float) span(after, 0, 0.12), (float) Math.max(0, 1 - after / 0.6), 1 - span(after, 0.5, 0.9));
        if (after < 0.34 && chest[1] - low < 4) for (int n = 0; n < 5; n++) {
            double a = n * 1.2566 + k + (c.beat % 3) * 0.3, d = 1.1 + 0.7 * AuraPainter.rnd(c.beat + n, k + 9), x = foot[0] + Math.cos(a) * d, z = foot[2] + Math.sin(a) * d;
            bolt(s, c, foot, new double[] {x, s.floor(x, z) + 0.06, z}, 0.30 * (1 - after / 0.34) + 0.06, 100 + n + k * 5, (float) (1 - after / 0.34));
            if (n < 2) bolt(s, c, chest, foot, 0.42 * (1 - after / 0.34) + 0.06, 130 + n + k * 5, (float) (1 - after / 0.34));
        }
        ring(s, foot, 6, 0.3, 0.9, 0.24, 0x9AA2AC, 5 + k, after / 0.7);
    }
}
