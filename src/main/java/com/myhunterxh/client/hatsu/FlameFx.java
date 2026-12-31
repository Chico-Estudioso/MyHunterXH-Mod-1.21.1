package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Campo de Llamas. Cargar: las dos manos arden. Lanzar: las clava en el suelo y sale una mecha que corre hasta donde apunta. Golpear: el fuego da la vuelta al borde por los dos lados y se cierra; entonces
 * prende todo lo de dentro. Dura: cinco segundos, y a cada uno, un fogonazo, que es cuando quema. Desaparecer: las llamas se encogen hacia el centro y quedan las brasas.
 */
public final class FlameFx extends HatsuFx {

    /** Lo que tarda en cerrarse el borde, en prender lo de dentro, en encogerse y en apagarse las brasas. */
    static final double ROUND = 0.20, FILL = 0.28, CLOSE = 0.5, FADE = 1.0, SPEED = 60;

    /** Lo que tarda la mecha en llegar. */
    static double run(Cast c) { return c.struck == null ? 0.2 : Math.min(0.26, length(new double[] {c.struck[0] - c.feet[0], 0, c.struck[2] - c.feet[2]}) / SPEED + 0.06); }

    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - run(c) - ROUND; return t < 0 || c.t > c.lasts ? 0 : 0.45 * Math.max(0, 1 - t / 0.35) + 0.12 * Math.exp(-(c.t % 1) * 7); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.1, "block.fire.ambient", 1.0F, 1.0F), new Cue(When.CHARGE, 0.55, "item.firecharge.use", 0.6F, 0.7F), new Cue(When.LOOSE, 0, "item.firecharge.use", 1.2F, 0.6F),
            new Cue(When.HIT, 0.24, "entity.blaze.shoot", 1.2F, 0.6F), new Cue(When.HIT, 0.42, "entity.generic.explode", 0.9F, 1.3F), new Cue(When.HIT, 0.5, "block.fire.ambient", 1.5F, 0.7F), new Cue(When.HIT, 1, "entity.blaze.shoot", 0.7F, 0.5F),
            new Cue(When.HIT, 2, "entity.blaze.shoot", 0.7F, 0.5F), new Cue(When.HIT, 3, "entity.blaze.shoot", 0.7F, 0.5F), new Cue(When.HIT, 4, "entity.blaze.shoot", 0.7F, 0.5F), new Cue(When.HIT, 5, "block.fire.extinguish", 0.9F, 0.7F));

    @Override public Look aura(Cast c) { return c.t > 0.4 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, c.t < 0 ? 0.25F * c.charge : 0, c.focus(1, 0.12 + 0.14 * c.charge), c.focus(-1, 0.12 + 0.14 * c.charge)); }

    /** Arde: el rojo del tipo tira a naranja, que si no parece otra cosa. */
    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        int own = c.rgb;
        c.rgb = AuraPainter.mix(own, 0xFF9000, 0.62F);
        burn(s, c);
        c.rgb = own;
    }

    private void burn(Stage s, Cast c) {
        if (c.t < 0.10) for (int n = -1; n <= 1; n += 2) { // las manos ardiendo
            double[] hand = c.hand(s, n);
            double big = (0.25 + 0.75 * c.charge) * (c.mine ? 0.45 : 1);
            for (int k = 0; k < 3; k++) flame(s, c, add(hand, new double[] {0.10 * (k - 1), -0.14 * big, 0.06 * (k % 2)}, 1), 0.26 * big, (0.8 + 0.25 * k) * big, k + n + 1, 1);
            for (int k = 0; k < 5; k++) { double u = (c.since * 1.6 + k * 0.618) % 1; if (c.charge > 0.2 && !c.mine) fleck(s, c, add(hand, new double[] {0.25 * Math.sin(k * 2 + u * 4), 0.3 + 1.2 * u, 0.25 * Math.cos(k * 3)}, 1), 0.16, (float) (1 - u)); }
        }
        if (c.t < 0 || c.struck == null) return;
        double run = run(c), r = c.reach, close = span(c.t, c.lasts - CLOSE, c.lasts), ash = 1 - span(c.t, c.lasts + 0.2, ends(c));
        double[] mid = {c.struck[0], s.floor(c.struck[0], c.struck[2]), c.struck[2]}, foot = {c.feet[0], c.feet[1], c.feet[2]}, way = norm(new double[] {mid[0] - foot[0], 0, mid[2] - foot[2]}), side = {way[2], 0, -way[0]};
        double far = Math.max(0, length(new double[] {mid[0] - foot[0], 0, mid[2] - foot[2]}) - r);
        // La mecha: llamas que se levantan al pasar, y el borde encendido del surco.
        for (double d = 0.8; d < far; d += 0.42) {
            double age = c.t - run * d / Math.max(0.1, far);
            if (age < 0 || age > 0.75) continue;
            int k = (int) (d * 10);
            double tall = Math.sin(Math.PI * Math.min(1, age / 0.75 + 0.12)), wob = 0.16 * Math.sin(d * 3.1);
            double[] p = add(add(foot, way, d), side, wob);
            p[1] = s.floor(p[0], p[2]);
            if (c.mine && d < 2.2) tall *= 0.35;
            flame(s, c, p, 0.34, 0.5 + 1.0 * tall, k, (float) (1 - span(age, 0.4, 0.75)));
        }
        double age = c.t - run;
        if (age < 0) return;
        zone(s, c, mid[0], mid[2], r, (float) (span(age, 0, ROUND) * (1 - close)));
        cracks(s, c, mid[0], mid[2], r * 2.1, 5, (float) span(age, ROUND * 0.6, ROUND + 0.3), (float) (0.35 + 0.45 * Math.exp(-(c.t % 1) * 4)) * (float) ash, ash);
        double flare = c.t > c.lasts || c.t < 1 ? 0 : Math.exp(-(c.t % 1) * 4.5) * Math.min(1, (c.t % 1) / 0.04), start = Math.atan2(-way[0], -way[2]), full = span(age, 0, ROUND);
        // El borde, por los dos lados a la vez desde donde llega la mecha.
        int around = (int) (r * 6.2832 / 0.62);
        for (int k = 0; k < around; k++) {
            double u = k / (double) around, lead = Math.abs(u < 0.5 ? u : 1 - u) * 2, born = age - ROUND * lead;
            if (born < 0 || c.t > c.lasts) continue;
            double a = start + u * 6.2832, q = r * (1 - 0.92 * close * close) - 0.12, tall = (1.0 + 0.6 * AuraPainter.rnd(k, 3)) * (1 + 0.9 * Math.exp(-born * 7) + 0.45 * flare) * (0.85 + 0.15 * Math.sin(c.t * 5 + k));
            double x = mid[0] + Math.sin(a) * q, z = mid[2] + Math.cos(a) * q;
            flame(s, c, new double[] {x, s.floor(x, z), z}, 0.40, tall * smooth(born / 0.08), k, (float) (1 - 0.7 * close));
        }
        if (full < 1) return;
        // Lo de dentro prende de fuera adentro, y las del medio son las altas.
        double in = age - ROUND;
        int many = (int) (r * r * 1.45) + 5;
        for (int k = 0; k < many && c.t < c.lasts; k++) {
            double q = Math.sqrt((k + 0.4) / many), a = k * 2.39996, born = in - FILL * (1 - q);
            if (born < 0) continue;
            double x = mid[0] + Math.cos(a) * q * r * 0.86 * (1 - 0.9 * close), z = mid[2] + Math.sin(a) * q * r * 0.86 * (1 - 0.9 * close), heart = 1 - q;
            double tall = (1.1 + 2.2 * heart + 0.7 * AuraPainter.rnd(k, 5)) * (1 + 1.0 * Math.exp(-born * 6) + 0.55 * flare) * (0.82 + 0.18 * Math.sin(c.t * 4.2 + k * 1.3)) * (0.75 + 0.25 * r / 5);
            if (c.mine && Math.hypot(x - c.feet[0], z - c.feet[2]) < 1.2) continue;
            flame(s, c, new double[] {x, s.floor(x, z), z}, 0.42 + 0.30 * heart, tall * smooth(born / 0.10), k + 3, (float) (1 - 0.6 * close));
        }
        flash(s, c, add(mid, new double[] {0, 0.9, 0}, 1), 2.2 + 0.4 * r, 0.6, 6, in - FILL * 0.6);
        wave(s, c, mid, r, in);
        if (c.t < c.lasts && flare > 0.02 && c.t > 1) { hoop(s, c, add(mid, new double[] {0, 0.25 + 0.5 * (1 - flare), 0}, 1), r * (1.0 + 0.10 * (1 - flare)), 0.10, flare); pillar(s, c, mid, 0.8, 5.5, (int) c.t, (float) flare * 0.8F); }
        // Pavesas, y el humo que se junta por encima.
        double alive = 1 - span(c.t, c.lasts, c.lasts + 0.6);
        for (int k = 0; k < 30; k++) {
            double u = (c.t * (0.55 + 0.3 * AuraPainter.rnd(k, 1)) + k * 0.618) % 1, a = k * 2.399 + 0.8 * u, q = r * Math.sqrt(AuraPainter.rnd(k, 2)) * (1 - 0.35 * u);
            if (in < u || alive <= 0) continue;
            fleck(s, c, add(mid, new double[] {Math.cos(a) * q, 0.4 + 4.6 * u, Math.sin(a) * q}, 1), 0.26 * (1 - 0.5 * u), (float) ((1 - u) * alive));
        }
        for (int k = 0; k < 9; k++) {
            double u = (c.t * 0.45 + k / 9.0) % 1, a = k * 2.399, q = r * 0.5 * (1 - 0.3 * u);
            if (in < 0.3 || c.t > c.lasts + 0.5) continue;
            puff(s, add(mid, new double[] {Math.cos(a) * q, 2.4 + 2.6 * u, Math.sin(a) * q}, 1), 0.55 + 0.5 * u, 0x2C2526, k, (int) (u * FxPainter.PUFF_LIFE));
        }
        if (c.t > c.lasts) puff(s, add(mid, new double[] {0, 0.5 + 1.2 * (c.t - c.lasts), 0}, 1), 0.9, 0x3A3031, 4, (int) ((c.t - c.lasts) * AuraPainter.BEATS));
        for (int k = 0; k < c.others.length; k++) flame(s, c, new double[] {c.others[k][0], c.others[k][1] - 0.9, c.others[k][2]}, 0.4, 1.9, k, (float) alive);
    }
}
