package com.myhunterxh.client.hatsu;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

import com.myhunterxh.client.aura.AuraPainter;

/**
 * El Rayo vital: tu propia vida, a chorro. En el pecho te late un corazón como los de la barra, con las venas encendidas hasta la mano; el rayo sale liso, con dos hebras que lo rodean, y cada
 * segundo es más ancho y más blanco. Según lo pagas, al corazón se le caen trozos.
 *
 * <p>{@link Cast#charge} es lo caliente que está: de 0 a 1.
 */
public final class LifeRayFx extends HatsuFx {

    static final String MODEL = "rayo_vital";
    static final double COME = 0.12, CUT = 0.22, FADE = 1.0;
    static final int LIFE = 0xFF2840, LEVELS = 6;
    /** En qué orden se le caen los trozos: de fuera adentro. El último no se cae. */
    private static final int[] FALLS = {4, 3, 7, 1, 6, 2};

    @Override public boolean turns() { return true; }
    @Override public boolean bites() { return true; }
    @Override public double warms() { return 1.0 / LEVELS; }
    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts + 0.5; }
    @Override public double hands() { return 0.4; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.t < 0 || c.t > c.lasts ? 0 : 0.05 + 0.16 * c.charge * beat(c); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.warden.heartbeat", 1.2F, 0.8F), new Cue(When.LOOSE, 0.05, "block.beacon.activate", 0.8F, 1.5F), new Cue(When.AGAIN, 0, "entity.warden.heartbeat", 0.9F, 1.3F),
            new Cue(When.AGAIN, 0, "block.respawn_anchor.charge", 0.35F, 1.7F));

    /** Desde el último golpe. Si no se sabe, la cuenta de la técnica: en cada segundo, uno más que en el anterior. Sin nadie delante solo late al salir. */
    static double since(Cast c) {
        if (c.again >= 0) return c.again;
        if (c.struck == null) return c.t;
        double second = Math.floor(Math.max(0, c.t)), many = Math.min(second + 1, LEVELS), u = (c.t - second) * many;
        return (u - Math.floor(u)) / many;
    }

    static double beat(Cast c) { return c.t < 0 || c.t > c.lasts ? 0 : Math.exp(-since(c) * 10); }

    @Override public Look aura(Cast c) {
        if (c.t < 0 || c.t > c.lasts) return new Look(c.feet, c.stance, 0);
        return new Look(c.feet, c.charge > 0.5 ? AuraPainter.Shape.TEN : c.stance, 0, c.focus(1, 0.16 + 0.20 * c.charge + 0.08 * beat(c)));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        Cast red = c.dyed(AuraPainter.BLOOD);
        double heat = c.charge, beat = beat(c), cut = span(c.t, c.lasts, c.lasts + CUT), gone = span(c.t, c.lasts + 0.25, c.lasts + FADE);
        heart(s, c, red, heat, beat, gone);
        double[] hand = c.hand(s, 1), aim = norm(c.aim), goal = c.struck == null ? add(hand, aim, c.reach - 0.8) : add(c.chest(), aim, -c.wide * 0.6);
        double[] way = norm(sub(goal, hand));
        double[][] xy = sides(way);
        double far = length(sub(goal, hand)), wide = 0.055 + 0.150 * heat + 0.05 * beat;
        hand = add(hand, way, c.mine ? 0.05 : 0.12);
        if (cut < 1) {
            double[] from = lerp(hand, goal, cut), to = lerp(hand, goal, span(c.t, 0, COME));
            int hot = AuraPainter.mix(0xFF6A5C, 0xFFFFFF, (float) (0.25 + 0.75 * heat));
            beam(s, c, from, to, wide * 2.3, plain(0xFF7A3C), 0.24 + 0.10 * beat);
            beam(s, c, from, to, wide * 1.7, plain(LIFE), 0.80);
            beam(s, c, from, to, wide * 0.95, plain(hot), 1);
            if (heat > 0.15) beam(s, c, from, to, wide * (0.15 + 0.45 * heat), plain(0xFFFFFF), 1);
            // Las dos hebras: una es sangre y la otra, aura. Se aprietan y corren más cuanto más caliente.
            double span = length(sub(to, from));
            int many = (int) Math.max(8, span * 5);
            for (int k = 0; k < 2; k++) {
                double[][] path = new double[many + 1][];
                for (int i = 0; i <= many; i++) {
                    double u = i / (double) many, a = u * span * (1.5 + 0.9 * heat) - c.t * (9 + 13 * heat) + k * Math.PI, r = (wide * 1.9 + 0.10) * Math.min(1, u * 6 + 0.15) * Math.min(1, (1 - u) * 8 + 0.3) * (c.mine ? Math.min(1, 0.35 + u * span * 0.3) : 1);
                    path[i] = add(add(lerp(from, to, u), xy[0], r * Math.cos(a)), xy[1], r * Math.sin(a));
                }
                thread(s, k == 0 ? red : c, path, 0.020 + 0.022 * heat, 0.95);
            }
            // El latido, que corre por el rayo.
            double run = since(c) / 0.15;
            if (run < 1 && c.t > COME) {
                double[] p = lerp(hand, goal, run);
                double big = (0.22 + 0.32 * heat) * (c.mine ? 0.4 + 0.6 * run : 1);
                corona(s, red, p, big, 0.5F);
                s.sprite(p, big * 0.9, big * 0.9, DomeFx.core(red), 0xFFFFFF, 1);
            }
            // Cada segundo, un escalón: un aro que se abre en la boca del rayo.
            double level = heat * LEVELS, ago = level - Math.floor(level + 1e-6);
            if (level > 0.98 && heat < 0.999 && ago < 0.45) for (int k = 0; k < 2; k++) { double r = (0.9 + 0.22 * level) * (c.mine ? 0.5 : 1) * (1 - 0.35 * k); wave(s, k == 0 ? c : red, add(hand, way, 0.5 + 0.9 * k), scaled(xy[0], r), scaled(xy[1], r), ago - 0.05 * k, 0.9); }
            double big = (0.17 + 0.17 * heat + 0.07 * beat) * (c.mine ? 0.55 : 1);
            corona(s, red, hand, big, (float) (0.35 + 0.5 * heat));
            s.sprite(hand, big, big, DomeFx.core(red), 0xFFFFFF, 1 - cut);
            // El aire que se lleva: polvo a los dos lados, por el suelo.
            for (int k = 0; k < 14 && heat > 0.2; k++) {
                double u = (c.t * (1.6 + heat) + k * 0.618) % 1, d = far * (0.10 + 0.9 * ((k * 0.381) % 1)), side = k % 2 == 0 ? 1 : -1;
                double[] p = add(add(new double[] {hand[0], 0, hand[2]}, way, d + u), xy[0], side * (0.25 + 1.1 * u));
                p[1] = s.floor(p[0], p[2]) + 0.12 + 0.35 * u;
                if (cut == 0) puff(s, p, (0.16 + 0.26 * u) * (0.4 + 0.7 * heat), 0xA8977F, k, (int) (u * FxPainter.PUFF_LIFE));
            }
        }
        if (c.mine) price(s, heat, beat, 1 - cut);
        if (c.struck == null || c.t < COME) return;
        burn(s, c, red, goal, way, xy, heat, beat, cut);
        for (int k = 0; k < c.others.length && cut < 1; k++) flash(s, red, c.others[k], 0.6, 0.4, 41 + k, since(c));
    }

    /** Un tramo de rayo. Por tus ojos nace fino, que lo tienes delante de la cara. */
    private static void beam(Stage s, Cast c, double[] from, double[] to, double half, Print print, double alpha) {
        if (!c.mine) { ribbon(s, from, to, half, print, alpha); return; }
        double[] along = sub(to, from);
        double[][] at = new double[5][], high = new double[5][];
        for (int i = 0; i < 5; i++) { double u = i * i / 16.0; at[i] = add(from, along, u); high[i] = scaled(norm(cross(sub(s.eye(), at[i]), along)), half * Math.min(1, 0.22 + 0.16 * length(sub(at[i], from)))); }
        for (int i = 0; i < 4; i++) s.glow(new double[][] {add(at[i], high[i], 1), add(at[i + 1], high[i + 1], 1), add(at[i + 1], high[i + 1], -1), add(at[i], high[i], -1)}, print, 0xFFFFFF, alpha);
    }

    /** El corazón: se le caen los trozos según se calienta, y al soltar se queda gris. */
    private static void heart(Stage s, Cast c, Cast red, double heat, double beat, double gone) {
        double in = snap(span(c.t, 0, 0.14)), size = (c.mine ? 0.20 : 0.44) * (1 + 0.20 * beat) * in * (1 - 0.6 * gone);
        if (size < 0.02) return;
        double[] m;
        if (c.mine) {
            s.held(true);
            m = mul(facing(add(add(add(s.eye(), s.right(), -0.62 * c.side), s.up(), -0.40), s.ahead(), 1.0), scaled(s.ahead(), -1), 0), scale(PX * size));
        } else m = mul(worn(c.body[1]), mul(move(0, -3.6, -4.6), scale(size)));
        double pale = 0.02 + 0.16 * beat;
        int tint = AuraPainter.mix(AuraPainter.mix(LIFE, 0xFFFFFF, (float) pale), 0x4A3A40, (float) gone), shine = AuraPainter.mix(AuraPainter.mix(0xFF4430, 0xFFFFFF, (float) (0.10 + 0.60 * heat)), 0x382C30, (float) gone);
        for (int k = 1; k <= 7; k++) {
            float[] p = s.bones(MODEL).get("part_" + k);
            int order = -1;
            for (int i = 0; i < FALLS.length; i++) if (FALLS[i] == k) order = i;
            double off = order < 0 ? 0 : span(heat, 0.13 + 0.145 * order, 0.23 + 0.145 * order), left = 1 - Math.max(off, gone * 0.9);
            if (left <= 0.02) continue;
            double x = p[0], y = p[1] - 16, l = Math.max(1, Math.hypot(x, y));
            s.bone(MODEL, "part_" + k, mul(m, mul(move(x * (1 + 0.05 * beat) + x / l * 13 * off, y * (1 + 0.05 * beat) + y / l * 6 * off - 26 * off * off, -7 * off), mul(turn(off * 3, off * 2, off * 4), scale(0.35 + 0.65 * left)))), tint, shine, 0.25 + 0.35 * beat);
        }
        s.bone(MODEL, "ember", mul(m, scale(0.90 - 0.34 * heat + 0.12 * beat)), tint, shine, 1 - 0.8 * gone);
        for (int k = 1; k <= 2; k++) { // cada arteria se va con su trozo
            float[] p = s.bones(MODEL).get("pipe_" + k);
            double left = 1 - span(heat, k == 1 ? 0.55 : 0.82, k == 1 ? 0.65 : 0.92);
            if (left > 0.02) s.bone(MODEL, "pipe_" + k, mul(m, mul(mul(move(p[0], p[1] - 16, p[2]), turn(0, 0, k == 1 ? 0.31 : -0.31)), scale(left))), tint, shine, 0.6);
        }
        if (c.mine) { s.held(false); return; }
        double[] mid = at(m, new double[3]);
        if (gone == 0) corona(s, red, add(mid, norm(sub(s.eye(), mid)), -0.12), 0.30 + 0.08 * beat, (float) (0.15 + 0.55 * beat));
        if (gone > 0) { flecks(s, red, mid, 8, 3, (float) (1 - gone), 0.8F); return; }
        // Las venas: del corazón al hombro y, por el brazo, a la mano.
        for (int k = 0; k < 2; k++) {
            double side = k == 0 ? -0.9 : 0.8;
            double[][] vein = {at(c.body[1], new double[] {0, 5, -2.4}), at(c.body[1], new double[] {-2.2 * c.side, 3.6 + side, -2.5}), at(c.body[1], new double[] {-4 * c.side, 2.0 + side, -2.4}), at(c.body[2], new double[] {-1 + side, 1.5, -2.3}), at(c.body[2], new double[] {-1 - side, 4.5, -2.4}), at(c.body[2], new double[] {-1 + side * 0.6, 7.5, -2.3}), at(c.body[2], new double[] {-1, 10, -1})};
            thread(s, red, vein, 0.020 + 0.012 * beat, 0.95);
            double run = since(c) / 0.12;
            if (run < 1) { double w = run * (vein.length - 1); int i = (int) w; double[] p = lerp(vein[i], vein[i + 1], w - i); s.sprite(p, 0.11, 0.11, DomeFx.core(red), 0xFFFFFF, 1); }
        }
        for (int k = 0; k < 5; k++) { double a = 0.5 + k * 1.15; streak(s, at(c.body[1], new double[] {Math.cos(a) * 3, 5 + Math.sin(a) * 3, -2.4}), at(c.body[1], new double[] {Math.cos(a) * 3.9, 5 + Math.sin(a) * (5 + 2 * heat), -2.3}), 0.05, LIFE, 0.5 + 0.5 * beat); }
    }

    /** Por sus ojos: las venas asoman por las esquinas con cada latido, más cuanto más lleva pagado. */
    private static void price(Stage s, double heat, double beat, double left) {
        double seen = (0.12 + 0.75 * heat * beat + 0.25 * heat) * left;
        if (seen < 0.05) return;
        s.held(true);
        for (int k = 0; k < 4; k++) for (int n = 0; n < 4; n++) {
            double x = k % 2 == 0 ? 1 : -1, y = k < 2 ? 1 : -1, a = 0.25 + n * 0.36, l = (0.16 + 0.24 * heat) * (n % 2 == 0 ? 1 : 0.65);
            double[] from = {1.30 - 0.22 * n, 0.74 - 0.02 * n}, mid = {from[0] - Math.cos(a) * l * 0.55, from[1] - Math.sin(a) * l * 0.55 - 0.03}, tip = {from[0] - Math.cos(a) * l, from[1] - Math.sin(a) * l + 0.02};
            double[][] p = new double[3][];
            int i = 0;
            for (double[] q : new double[][] {from, mid, tip}) p[i++] = add(add(add(s.eye(), s.ahead(), 1), s.right(), q[0] * x), s.up(), q[1] * y);
            streak(s, p[1], p[0], 0.028, LIFE, seen);
            streak(s, p[2], p[1], 0.018, LIFE, seen);
        }
        s.held(false);
    }

    /** A quien lo recibe se le abre una brasa en el pecho, que le sale por la espalda. */
    private static void burn(Stage s, Cast c, Cast red, double[] goal, double[] way, double[][] xy, double heat, double beat, double cut) {
        double left = 1 - cut;
        if (left > 0) {
            corona(s, red, add(goal, way, 0.05), 0.30 + 0.45 * heat + 0.12 * beat, (float) (0.4 + 0.6 * heat));
            flash(s, red, goal, 0.65 + 0.85 * heat, 0.4, 7 * (int) Math.floor(c.t * 3), since(c));
            for (int k = 0; k < 6 + (int) (12 * heat); k++) {
                double u = (c.t * (2.2 + 0.8 * AuraPainter.rnd(k, 1)) + k * 0.618) % 1, a = k * 2.399, open = 0.35 + 0.55 * AuraPainter.rnd(k, 2);
                double[] out = norm(add(add(way, xy[0], open * Math.cos(a)), xy[1], open * Math.sin(a) + 0.15)), p = add(goal, out, 0.3 + (1.0 + 1.8 * heat) * u);
                streak(s, p, add(p, out, -0.45 * (1 - u * 0.5)), 0.05 * (1 - u) + 0.015, k % 3 == 0 ? 0xFFFFFF : k % 3 == 1 ? LIFE : c.vivid(), 1 - u);
            }
            for (int k = 0; k < 5; k++) { double a = k * 1.2566 + 0.4; if (heat > 0.15 * k) flame(s, red, add(c.target, new double[] {Math.cos(a) * 0.32, 0.5 + 0.22 * k, Math.sin(a) * 0.32}, 1), 0.20 + 0.10 * heat, 0.5 + 0.7 * heat, k, 0.9F); }
        }
        cracks(s, red, c.target[0], c.target[2], 2.0 + 2.4 * heat, 4, (float) Math.min(1, 0.2 + heat), (float) ((0.35 + 0.65 * beat) * left), 1 - span(c.t, c.lasts + 0.3, c.lasts + FADE));
        if (cut > 0) for (int k = 0; k < 6; k++) { double u = span(c.t, c.lasts + 0.05 * k, c.lasts + 0.05 * k + 0.75); if (u > 0 && u < 1) puff(s, add(goal, new double[] {0.15 * Math.sin(k * 2.4), 0.2 + 1.1 * u, 0.15 * Math.cos(k * 2.4)}, 1), 0.18 + 0.2 * u, 0x5A4A4C, k, (int) (u * FxPainter.PUFF_LIFE)); }
    }
}
