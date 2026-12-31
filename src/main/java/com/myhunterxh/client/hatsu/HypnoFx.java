package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Aguja Hipnótica. Lanzar: una aguja con un aro detrás y una bola colgando, que ya va dando vueltas. Golpear: se clava en la coronilla y todo se para un instante; entonces se abre sobre su cabeza una espiral más
 * grande que él, otra en el suelo, y las dos giran despacio al compás de la bola. Desaparecer: se queda una pequeña mientras dura, y se enrolla.
 */
public final class HypnoFx extends HatsuFx {

    static final String MODEL = "hypnotic_needle";
    static final double LEAVE = 0.10, HIT = 0.34, OPEN = 0.46, SMALL = 2.3, SIZE = 0.80, GROUND = 2.5;

    @Override public double ends(Cast c) { return Math.max(SMALL + 0.5, c.lasts) + 0.7; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - OPEN; return u < 0 ? 0 : 0.25 * Math.max(0, 1 - u / 0.3); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0.05, "item.trident.throw", 0.8F, 1.6F), new Cue(When.HIT, HIT, "item.trident.hit", 1.0F, 1.5F), new Cue(When.HIT, OPEN, "block.bell.resonate", 1.2F, 1.5F), new Cue(When.HIT, OPEN, "block.respawn_anchor.charge", 0.9F, 0.6F),
            new Cue(When.HIT, OPEN + 0.5, "block.note_block.chime", 0.8F, 0.6F), new Cue(When.HIT, OPEN + 1.0, "block.note_block.chime", 0.8F, 0.8F), new Cue(When.HIT, OPEN + 1.5, "block.note_block.chime", 0.8F, 0.6F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.5 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.34 * (1 - c.t / 0.5))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.target == null) return;
        double stay = Math.max(SMALL + 0.5, c.lasts), k0 = c.tall / 1.05, after = c.t - HIT, open = c.t - OPEN, over = c.t - stay, u = smooth(span(c.t, LEAVE, HIT));
        double[] to = norm(new double[] {c.target[0], 0, c.target[2]}), hand = c.hand(s, 1), top = add(c.target, new double[] {0, 1.80 * k0, 0}, 1), goal = add(top, new double[] {0, 1, 0}, 0.62);
        double[] up = add(lerp(hand, top, 0.4), new double[] {0, 2.2, 0}, 1), high = add(top, new double[] {0, 1, 0}, 2.8), now = bend(hand, up, high, goal, u), way = u >= 1 ? new double[] {0, -1, 0} : u <= 0 ? add(to, new double[] {0, 1, 0}, 0.4) : sub(bend(hand, up, high, goal, Math.min(1, u + 0.03)), bend(hand, up, high, goal, Math.max(0, u - 0.03)));
        int steel = AuraPainter.mix(0xEDEAF0, c.rgb, 0.18F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.5F);
        double swing = open > 0 ? 0.95 * Math.sin(open * Math.PI * 2) * (over > 0 ? Math.exp(-over * 4) : 1) : c.t * 16;
        // La aguja, con su bola: mientras vuela da vueltas y, clavada, es un péndulo.
        double left = 1 - span(over, 0.3, 0.65);
        if (after > 0) way = way(turn(0.14 * Math.exp(-after * 9) * Math.sin(after * 85), 0, 0), way);
        double[] m = mul(facing(now, way, 0), scale(PX * SIZE * snap(c.t / 0.09) * (0.3 + 0.7 * left)));
        if (left > 0) for (var b : s.bones(MODEL).entrySet()) {
            double[] at = mul(m, seat(b.getValue(), 16, 1));
            if (b.getKey().equals("orb")) at = mul(mul(m, move(0, 0, 11)), mul(turn(swing, 0, 0), move(0, 0, -1.0)));
            if (b.getKey().equals("hoop")) at = mul(at, turn(0, 0, u < 1 ? c.t * 16 : 0));
            s.bone(MODEL, b.getKey(), at, b.getKey().equals("needle") ? steel : AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.25F), shine, b.getKey().equals("orb") ? 1 : 0.55);
        }
        if (left < 1) flecks(s, c, now, 12, 40, (float) left, 1);
        // Volando, la espiral ya va detrás, enrollada.
        if (u > 0 && after < 0.1) {
            double[][] path = new double[31][];
            for (int i = 0; i <= 30; i++) { double v = Math.max(0, u - 0.6 * (30 - i) / 30.0), a = i * 0.9 - c.t * 30, r = 0.05 + 0.26 * (30 - i) / 30.0; double[] mid = bend(hand, up, high, goal, v), d = norm(sub(bend(hand, up, high, goal, Math.min(1, v + 0.03)), mid)); double[][] x = sides(length(d) == 0 ? to : d); path[i] = add(add(mid, x[0], Math.cos(a) * r), x[1], Math.sin(a) * r); }
            strand(s, c, path, 0.024, 1 - span(after, 0, 0.1));
        }
        flash(s, c, top, 0.9, 0.4, 1, after);
        if (open < 0) return;
        // La espiral grande, y la del suelo.
        double shrink = smooth(span(c.t, SMALL, SMALL + 0.45)), roll = 1 - span(over, 0, 0.45), on = snap(open / 0.28), big = (1.62 - 1.02 * shrink) * (1 + 0.04 * Math.sin(open * Math.PI * 2)), turn = open * 0.42;
        double[] heart = add(top, new double[] {0, 1.35 - 0.35 * shrink, 0}, 1), look = norm(sub(s.eye(), heart)), back = add(heart, look, -0.45);
        if (roll > 0) spiral(s, c, back, scaled(s.right(), big), scaled(s.up(), big), turn, Math.min(1, on) * roll, 0.96);
        double low = 1 - span(c.t, SMALL, SMALL + 0.4);
        if (low > 0) spiral(s, c, c.target[0], c.target[2], GROUND, -turn, Math.min(1, snap((open - 0.05) / 0.35)), 0.85 * low);
        if (open < 0.4) { flash(s, c, back, 2.2, 0.2, 2, open); wave(s, c, c.target, GROUND + 0.6, open); }
        // Y aros que le van cayendo encima, uno por compás.
        for (int k = 0; k < 4; k++) {
            double v = (open - 0.25 - 0.5 * k) / 0.75;
            if (v > 0 && v < 1) hoop(s, c, add(c.target, new double[] {0, (3.4 - 3.3 * smooth(v)) * k0, 0}, 1), 1.25 - 0.70 * smooth(v), 0.035, Math.min(1, 4 * (1 - v)));
        }
        if (over < 0) for (int k = 0; k < 5; k++) { // el sueño que se le escapa
            double v = (c.t * 0.45 + k * 0.2) % 1, a = k * 1.2566 + c.t * 1.4;
            fleck(s, c, add(top, new double[] {Math.cos(a) * 0.45, 0.1 + 1.2 * v, Math.sin(a) * 0.45}, 1), 0.26, (float) (1 - v));
        }
    }
}
