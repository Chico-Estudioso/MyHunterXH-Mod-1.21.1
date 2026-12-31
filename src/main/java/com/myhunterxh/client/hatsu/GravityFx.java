package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Pozo de Gravedad. Lanzar: una gota negra sale de la mano, sube y cae del cielo. Golpear: al llegar se abre de golpe en una bola sin luz, el suelo se hunde y salta. Dura: un disco que cae en espiral,
 * y todo con él: la tierra, el polvo y la luz, desde los cinco bloques a los que llega de verdad. Desaparecer: se cierra en un punto, se calla y revienta.
 */
public final class GravityFx extends HatsuFx {

    /** Cuándo llega la gota, lo que tarda en cerrarse y cuándo acaba. */
    static final double DROP = 0.34, SHUT = 0.42, BURST = 1.1, HIGH = 2.7, HOLE = 1.05;

    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public double ends(Cast c) { return c.lasts + SHUT + BURST; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.portal.trigger", 0.4F, 1.9F), new Cue(When.HIT, DROP, "entity.generic.explode", 0.9F, 0.5F), new Cue(When.HIT, DROP, "block.end_portal.spawn", 0.5F, 0.6F),
            new Cue(When.HIT, DROP + 0.4, "block.beacon.ambient", 1.4F, 0.5F), new Cue(When.HIT, DROP + 2.4, "block.beacon.ambient", 1.4F, 0.5F));

    @Override public double shock(Cast c) {
        double out = c.t - c.lasts - SHUT;
        return c.t < DROP ? 0 : out >= 0 ? 0.6 * Math.max(0, 1 - out / 0.5) : 0.10 + 0.6 * Math.max(0, 1 - (c.t - DROP) / 0.5);
    }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.5 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0, c.focus(1, 0.34)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.struck == null) return;
        double[] at = {c.struck[0], c.struck[1], c.struck[2]}, mid = add(at, new double[] {0, HIGH, 0}, 1), hand = c.hand(s, 1);
        double age = c.t - DROP, end = c.t - c.lasts, shut = span(end, 0, SHUT), out = end - SHUT;
        if (age < 0) { // la gota
            double[] over = add(at, new double[] {0, 11, 0}, 1), up = add(hand, new double[] {0, 6.5, 0}, 1);
            for (int k = 0; k < 7; k++) {
                double u = clamp(c.t / DROP - 0.045 * k), w = clamp(u - 0.05);
                double[] p = bend(hand, up, over, mid, smooth(u)), q = bend(hand, up, over, mid, smooth(w));
                if (k == 0) hole(s, c, p, 0.16 + 0.34 * u, 1);
                if (length(sub(p, q)) > 0.02) streak(s, p, q, 0.22 * (1 - k / 7.0), k % 2 == 0 ? c.pale() : c.vivid(), 0.9 * (1 - k / 8.0));
            }
            zone(s, c, at[0], at[2], c.reach * (0.3 + 0.7 * smooth(c.t / DROP)), 0.5F);
            return;
        }
        double open = snap(span(age, 0, 0.30)), live = 1 - shut, r = HOLE * open * (out >= 0 ? 0 : 1 - Math.pow(shut, 2.5)) * (1 + 0.05 * Math.sin(c.t * 9));
        // Al llegar: la luz se va hacia dentro y el suelo salta.
        flash(s, c, mid, 3.4, 0.6, 1, age);
        if (age < 0.5) dome(s, c, mid, 0.6 + 5.2 * Math.pow(1 - span(age, 0, 0.5), 1.5), s.floor(at[0], at[2]) + 0.02, 0.5, 0);
        if (c.crater > 0 && c.spot != null) crater(s, c, age, 0.8);
        cracks(s, c, at[0], at[2], 11, 5, (float) span(age, 0, 0.35), (float) (0.55 + 0.45 * Math.sin(c.t * 5)) * (float) live, out < 0 ? 1 : 1 - span(out, 0.4, BURST));
        zone(s, c, at[0], at[2], c.reach, (float) (Math.min(1, age * 4) * live));
        if (out < 0) {
            pull(s, c, at, mid, age, live);
            // El disco, ladeado y bamboleándose, con otro más fino que lo cruza.
            double tip = 0.36 + 0.09 * Math.sin(c.t * 1.3), lean = 0.22 * Math.sin(c.t * 0.9), far = 3.9 * open * (0.15 + 0.85 * live) * (1 + 0.04 * Math.sin(c.t * 7));
            double[] m = turn(tip, 0, lean);
            swirl(s, c, mid, way(m, new double[] {far, 0, 0}), way(m, new double[] {0, 0, far}), HOLE * 0.98 / 3.9, (float) (0.35 + 0.65 * live));
            double[] n = turn(-1.15, 0.6 + c.t * 0.35, 0.4);
            swirl(s, c, mid, way(n, new double[] {far * 0.62, 0, 0}), way(n, new double[] {0, 0, far * 0.62}), 0.60, 0.55);
            if (r > 0.05) hole(s, c, mid, r, 1);
            // Rayos que se le escapan y no llegan a ninguna parte.
            for (int k = 0; k < 3; k++) {
                double a = AuraPainter.rnd(c.seed + k, c.beat / 3) * 6.2832, e = 0.5 + 1.0 * AuraPainter.rnd(c.seed + k, c.beat / 3 + 9);
                double[] p = add(mid, new double[] {Math.cos(a), -0.3, Math.sin(a)}, r), q = {at[0] + Math.cos(a) * (1.4 + 2.6 * e), s.floor(at[0], at[2]) + 0.1, at[2] + Math.sin(a) * (1.4 + 2.6 * e)};
                bolt(s, c, p, q, 0.45, 50 + k, 0.25F);
            }
            return;
        }
        // Y revienta.
        flash(s, c, mid, 4.6, 0.8, 9, out);
        pillar(s, c, at, 1.5, 15, 4, (float) (1 - span(out, 0.05, 0.75)));
        wave(s, c, at, c.reach, out);
        wave(s, c, add(mid, new double[] {0, 0, 0}, 1), scaled(s.right(), 5.4), scaled(s.up(), 5.4), out, 0.8);
        if (out < 0.55) dome(s, c, mid, 0.5 + 4.6 * (1 - Math.pow(1 - span(out, 0, 0.35), 2.5)), s.floor(at[0], at[2]) + 0.02, 0.75 * (1 - span(out, 0.15, 0.55)), 0);
        quake(s, c, at, 1.2, c.reach, out, 13, 6);
        dust(s, c, at, c.reach, 34, AuraPainter.mix(0xA8977F, c.rgb, 0.18F), out, 1);
        for (int k = 0; k < 30; k++) { // lo que se había tragado
            int key = c.seed + k * 13;
            double a = k * 2.399, v = 3 + 5 * AuraPainter.rnd(key, 1), big = (0.16 + 0.34 * AuraPainter.rnd(key, 2)) * (1 - span(out, 0.7, BURST));
            float[] f = fall((float) mid[1], (float) (3 + 8 * AuraPainter.rnd(key, 3)), (float) at[1] + 0.1F, (float) out);
            s.bit(new double[] {mid[0] + Math.sin(a) * v * f[1], f[0], mid[2] + Math.cos(a) * v * f[1]}, new double[] {k + out * 9, k * 2 + out * 7, 0}, big, k % 3 == 0 ? Stage.Bit.STONE : k % 3 == 1 ? Stage.Bit.TOP : Stage.Bit.UNDER);
        }
    }

    /** Todo lo que cae hacia él: terrones, polvo y rayas de luz, en espiral. */
    private static void pull(Stage s, Cast c, double[] at, double[] mid, double age, double live) {
        for (int k = 0; k < 46; k++) {
            int key = c.seed * 3 + k * 19;
            double lap = 1.1 + 1.0 * AuraPainter.rnd(key, 1), run = (age + 1.6) / lap + AuraPainter.rnd(key, 2), u = run % 1;
            if ((age - u * lap) < -0.05) u = Math.max(u, 0.02);
            double far = (c.reach - 0.2) * Math.pow(1 - u, 0.75), a = AuraPainter.rnd(key + (int) run, 3) * 6.2832 + 5.2 * u * u, high = Math.pow(u, 1.8), low = s.floor(at[0], at[2]) + 0.12;
            double[] p = {at[0] + Math.cos(a) * far, low + (mid[1] - low) * high + 0.5 * Math.sin(Math.PI * u) * AuraPainter.rnd(key, 4), at[2] + Math.sin(a) * far};
            if (k % 3 == 2) {
                double b = a - 0.16 - 0.2 * u, g = far + 0.35 + 0.5 * u;
                streak(s, p, new double[] {at[0] + Math.cos(b) * g, p[1] - 0.10 - 0.35 * u, at[2] + Math.sin(b) * g}, 0.05, k % 2 == 0 ? c.pale() : c.vivid(), live);
            } else if (k % 3 == 1) puff(s, p, 0.34 * (1 - 0.6 * u), 0x9A8C78, k, 1 + (int) (u * 6));
            else s.bit(p, new double[] {k + age * 5, k * 2 + age * 4, 0}, (0.18 + 0.40 * AuraPainter.rnd(key, 5)) * (1 - 0.85 * u) * live, k % 2 == 0 ? Stage.Bit.TOP : k % 4 == 1 ? Stage.Bit.STONE : Stage.Bit.UNDER);
        }
        for (int k = 0; k < 16; k++) { // y desde más lejos, la luz
            double u = (age * 1.7 + k * 0.618) % 1, a = k * 2.399 + (int) (age * 1.7 + k * 0.618), e = 0.9 * (AuraPainter.rnd(k, 8) - 0.25), far = 1.2 + 4.6 * (1 - u) * (1 - u);
            double[] dir = {Math.cos(a) * Math.cos(e), Math.sin(e), Math.sin(a) * Math.cos(e)}, p = add(mid, dir, far);
            if (p[1] > at[1] + 0.1) streak(s, p, add(mid, dir, far + 0.3 + 1.2 * (1 - u)), 0.035, 0xFFFFFF, 0.85 * live);
        }
    }
}
