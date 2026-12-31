package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Absorción de Nen. Lanzar: cinco garfios de luz salen de la mano. Golpear: se le clavan y tiran. Dura: su aura se le despega del cuerpo a tirones y viaja en bultos por un cable trenzado hasta un
 * remolino negro que crece en la palma. Desaparecer: el último tirón parte el cable, el remolino se cierra y todo lo que ha bebido le revienta encima a quien lo usa.
 */
public final class AbsorbFx extends HatsuFx {

    static final double GRAB = 0.13, FADE = 1.2;
    private static final int STRANDS = 5, PARTS = 26;

    @Override public boolean turns() { return true; }
    @Override public double ends(Cast c) { return c.lasts + FADE; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts + 0.6; }
    @Override public double hands() { return 1.6; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - c.lasts; return c.t < GRAB ? 0 : t < 0 ? 0.10 + 0.22 * tug(c) : 0.7 * Math.max(0, 1 - t / 0.5); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "item.trident.throw", 1.0F, 0.6F), new Cue(When.HIT, GRAB, "entity.fishing_bobber.retrieve", 1.2F, 0.5F), new Cue(When.HIT, GRAB, "item.trident.hit", 1.0F, 0.7F),
            new Cue(When.HIT, 0.25, "block.respawn_anchor.ambient", 1.3F, 1.6F), new Cue(When.HIT, 0.5, "entity.warden.heartbeat", 1.2F, 1.2F), new Cue(When.HIT, 0.95, "entity.warden.heartbeat", 1.3F, 1.4F), new Cue(When.HIT, 1.35, "entity.warden.heartbeat", 1.4F, 1.6F),
            new Cue(When.HIT, 1.5, "block.respawn_anchor.deplete", 1.6F, 1.2F), new Cue(When.HIT, 1.52, "entity.generic.explode", 0.9F, 1.4F), new Cue(When.HIT, 1.55, "block.beacon.activate", 1.0F, 1.7F));

    /** Los tirones: tres, cada vez más seguidos. */
    private static double tug(Cast c) { double b = 0; for (double when : new double[] {0.45, 0.90, 1.28}) if (c.t >= when) b = Math.max(b, Math.exp(-(c.t - when) * 8)); return b; }

    @Override public Look aura(Cast c) {
        if (c.t < 0 || c.t > c.lasts + 1.0) return new Look(c.feet, c.stance, 0);
        if (c.t < c.lasts) return new Look(c.feet, c.stance, 0, c.focus(1, 0.18 + 0.26 * c.t / c.lasts));
        return new Look(c.feet, AuraPainter.Shape.REN, 0.8 * (1 - span(c.t, c.lasts + 0.5, c.lasts + 1.0)));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.target == null) return;
        double[] palm = c.hand(s, 1), chest = add(c.chest(), new double[] {0, 0.05, 0}, 1), way = norm(sub(chest, palm)), hand = add(palm, way, c.mine ? 0.10 : 0.28);
        double[][] xy = sides(way);
        double u = clamp(c.t / GRAB), after = c.t - GRAB, drunk = span(c.t, GRAB, c.lasts), over = c.t - c.lasts, tug = tug(c), whip = span(over, 0, 0.16);
        double[] low = {c.target[0], s.floor(c.target[0], c.target[2]), c.target[2]};
        if (over < 0.18) {
            double[] end = lerp(add(chest, way, -c.wide * 0.6), hand, over > 0 ? whip : 0);
            for (int k = 0; k < STRANDS; k++) {
                double a = k * 1.2566, spread = 0.62;
                double[] n = add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a)), tip = over > 0 ? end : add(lerp(hand, chest, u), n, u < 1 ? spread * u : 0.34 * (1 - 0.3 * tug));
                double[][] path = new double[PARTS + 1][];
                for (int i = 0; i <= PARTS; i++) {
                    double x = i / (double) PARTS, belly = Math.sin(Math.PI * x), b = a + x * 10 - c.t * 9;
                    double braid = u < 1 ? 0.10 : (0.27 + 0.13 * Math.sin(x * 20 + c.t * 14) * (0.3 + tug)) * Math.pow(belly, 0.6);
                    path[i] = add(add(lerp(hand, tip, x), xy[0], braid * Math.cos(b)), xy[1], braid * Math.sin(b) + (over > 0 ? 0.5 * belly * Math.sin(x * 12 + k) * whip : 0));
                }
                thread(s, c, path, (c.mine ? 0.024 : 0.034) * (1 + 0.5 * drunk + 0.5 * tug), 1);
                // El garfio: tres uñas que se cierran al clavarse.
                double[] back = norm(sub(path[PARTS - 1], path[PARTS]));
                for (int n3 = -1; n3 <= 1 && over < 0; n3++) { double[] hook = add(add(tip, back, 0.34), add(scaled(n, 0.22), cross(n, way), n3 * 0.20), u < 1 ? 1.3 : 0.7); streak(s, tip, hook, 0.09, n3 == 0 ? 0xFFFFFF : c.pale(), 1); }
            }
            if (u >= 1) stream(s, c, hand, end, xy, after, drunk, tug);
        }
        if (u < 1) { trail(s, c, hand, lerp(hand, chest, u), 0.34, 0.8F); return; }
        flash(s, c, add(chest, way, -c.wide), 1.5, 0.4, 3, after);
        if (over < 0) rip(s, c, low, chest, way, after, drunk, tug);
        vortex(s, c, hand, way, xy, drunk, over, tug);
        if (over < 0) return;
        // El otro se queda seco: gris, humo y nada más.
        for (int k = 0; k < 10; k++) { double v = over / 0.9 - 0.05 * k, a = k * 2.399; if (v > 0 && v < 1) puff(s, add(low, new double[] {Math.cos(a) * 0.45, 0.4 + 0.16 * k + 0.6 * v, Math.sin(a) * 0.45}, 1), 0.34, 0x6B6468, k, (int) (v * FxPainter.PUFF_LIFE)); }
        double big = over - 0.14;
        if (big < 0) return;
        // Y quien lo usa, lleno.
        double[] own = c.feet, heart = add(own, new double[] {0, 1.1, 0}, 1);
        flash(s, c, c.mine ? hand : heart, c.mine ? 0.42 : 3.0, 0.5, 8, big);
        pillar(s, c, own, c.mine ? 0 : 1.3, 13, 9, c.mine ? 0 : (float) (1 - span(big, 0.10, 0.7)));
        wave(s, c, own, 5.0, big);
        wave(s, c, own, 3.2, big - 0.12);
        quake(s, c, own, 1.6, 4.6, big, 13, 4);
        cracks(s, c, own[0], own[2], 7, 5, (float) Math.min(1, big / 0.12), (float) Math.max(0, 1 - big / 0.8), 1 - span(big, 0.7, 1.05));
        dust(s, c, own, 4.2, 22, 0xA8977F, big, 0.8);
        if (big < 0.5 && !c.mine) dome(s, c, heart, 3.4 * snap(span(big, 0, 0.18)), own[1] + 0.02, 0.8 * (1 - span(big, 0.14, 0.45)), span(big, 0.12, 0.45));
        for (int k = 0; k < 22; k++) { double v = big / 0.95 - 0.25 * AuraPainter.rnd(k, 1), a = k * 2.399 + 3 * v, r = 0.7 + 0.5 * AuraPainter.rnd(k, 2); if (v > 0 && v < 1 && !c.mine) fleck(s, c, add(own, new double[] {Math.cos(a) * r, 0.2 + 2.6 * v, Math.sin(a) * r}, 1), 0.34, (float) (1 - v)); }
    }

    /** Los bultos que bajan por el cable: gordos, de luz, y más con cada tirón. */
    private static void stream(Stage s, Cast c, double[] hand, double[] end, double[][] xy, double after, double drunk, double tug) {
        double far = length(sub(end, hand));
        for (int k = 0; k < 9; k++) {
            double v = (after * 1.35 + k * 0.618) % 1, x = 1 - v * v * 0.4 - v * 0.6; // salen despacio y entran deprisa
            if (after * 1.35 < v || c.mine && x * far < 1.1) continue;
            double big = (0.15 + 0.13 * AuraPainter.rnd(k, 4) + 0.10 * drunk) * Math.min(1, x * 5) * Math.min(1, (1 - x) * 7 + 0.2);
            double[] p = lerp(hand, end, x);
            corona(s, c, p, big, 0.4F);
            s.sprite(p, big * 1.05, big * 1.05, plain(c.vivid()), 0xFFFFFF, 0.55);
            s.sprite(p, big * 0.70, big * 0.70, plain(0xFFFFFF), 0xFFFFFF, 0.95);
        }
        for (int k = 0; k < 40; k++) { // el chorro alrededor, en espiral
            double v = (after * (1.7 + 0.5 * AuraPainter.rnd(k, 1)) + k * 0.618) % 1, x = 1 - v, a = k * 2.399 + v * 9, r = (0.20 + 0.75 * AuraPainter.rnd(k, 2)) * Math.pow(x, 0.8) * (1 + 0.3 * tug);
            if (after < v || c.mine && x * far < 1.4) continue;
            double[] p = add(add(lerp(hand, end, x), xy[0], r * Math.cos(a)), xy[1], r * Math.sin(a)), q = add(add(lerp(hand, end, Math.min(1, x + 0.7 / far)), xy[0], r * 1.1 * Math.cos(a - 0.5)), xy[1], r * 1.1 * Math.sin(a - 0.5));
            streak(s, p, q, 0.045, k % 3 == 0 ? 0xFFFFFF : k % 3 == 1 ? c.pale() : c.vivid(), 0.9 * Math.sin(Math.PI * Math.min(1, v + 0.1)));
        }
    }

    /** El aura del otro, que se le despega: llamas que se estiran hacia la mano y cada vez son menos. */
    private static void rip(Stage s, Cast c, double[] low, double[] chest, double[] way, double after, double drunk, double tug) {
        int left = (int) Math.ceil(13 * (1 - 0.75 * drunk));
        for (int k = 0; k < left; k++) {
            double a = k * 2.399, r = c.wide + 0.22, pull = (0.10 + 0.55 * tug + 0.25 * drunk) * (0.5 + AuraPainter.rnd(k, 3));
            double[] p = add(add(low, new double[] {Math.cos(a) * r, 0.1 + 0.10 * (k % 5), Math.sin(a) * r}, 1), way, -pull);
            flame(s, c, p, 0.34, (1.2 + 0.9 * AuraPainter.rnd(k, 4)) * (1 - 0.35 * drunk) * smooth(after / 0.12), k, (float) (1 - 0.4 * drunk));
        }
        for (int k = 0; k < 12; k++) { // jirones, del cuerpo al cable
            double v = (after * 2.4 + k * 0.618) % 1, a = k * 2.399, h = -0.95 + 1.9 * AuraPainter.rnd(k, 6);
            double[] from = add(chest, new double[] {Math.cos(a) * 0.42, h, Math.sin(a) * 0.42}, 1), to = add(chest, way, -1.3), p = lerp(from, to, v), q = lerp(from, to, Math.max(0, v - 0.35));
            streak(s, p, q, 0.11 * (1 - v) + 0.03, k % 2 == 0 ? c.pale() : c.vivid(), 0.9 * (1 - v * 0.5));
        }
        zone(s, c, low[0], low[2], 1.3 + 0.2 * tug, (float) (0.8 * smooth(after / 0.15)));
        cracks(s, c, low[0], low[2], 4.5, 7, (float) span(after, 0, 0.3), (float) (0.3 + 0.7 * tug), 1);
        if (tug > 0.05) wave(s, c, chest, scaled(sides(way)[0], 1.5), scaled(sides(way)[1], 1.5), (1 - tug) * 0.4, tug);
    }

    /** El remolino de la palma: crece con lo que bebe y al acabar se cierra en un punto. */
    private static void vortex(Stage s, Cast c, double[] hand, double[] way, double[][] xy, double drunk, double over, double tug) {
        double shut = 1 - span(over, 0.02, 0.14), r = (0.26 + 0.50 * drunk + 0.12 * tug) * shut * (c.mine ? 0.40 : 1);
        if (r <= 0.02) return;
        swirl(s, c, hand, scaled(xy[0], r * 2.1), scaled(xy[1], r * 2.1), 0.28, 0.95);
        swirl(s, c, add(hand, way, 0.22 * r / 0.5), scaled(xy[1], r * 1.5), scaled(xy[0], -r * 1.5), 0.30, 0.7);
        hole(s, c, hand, r * 0.62, 1);
        for (int k = 0; k < 4 && !c.mine; k++) { double a = AuraPainter.rnd(c.seed + k, c.beat) * 6.2832; bolt(s, c, hand, add(add(hand, xy[0], Math.cos(a) * r * 2.3), xy[1], Math.sin(a) * r * 2.3), 0.16 * drunk + 0.05, 20 + k, 0.2F); }
    }
}
