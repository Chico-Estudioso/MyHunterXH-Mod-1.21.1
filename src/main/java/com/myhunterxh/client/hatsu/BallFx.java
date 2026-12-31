package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Bola de Nen. Cargar: un corazón entre las dos palmas, y los ocho cascos que le van cayendo encima hasta cerrarlo; el aro, al final. Lanzar: pesa, así que te echa atrás y levanta polvo. Vuela: ruge,
 * hunde el suelo por donde pasa y deja un surco. Golpear: se aplasta, los cascos saltan y lo de dentro revienta. Con poca carga, solo golpea.
 */
public final class BallFx extends ShotFx {

    static final String MODEL = "nen_ball";
    static final double CRUSH = 0.09, GONE = 1.15;

    public BallFx() { super(0.10, 28, 18, 60); }

    @Override public double ends(Cast c) { return c.struck == null && c.landed >= 0 ? c.landed + 0.4 : hit(c) + CRUSH + GONE; }
    @Override public double hands() { return 0.5; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - hit(c) - CRUSH; return c.struck == null || t < 0 ? 0 : (0.25 + 0.45 * c.charge) * Math.pow(Math.max(0, 1 - t / 0.55), 1.4); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "block.beacon.ambient", 0.7F, 1.5F), new Cue(When.CHARGE, 0.4, "block.heavy_core.place", 0.9F, 0.9F), new Cue(When.CHARGE, 0.75, "block.heavy_core.place", 1.0F, 0.75F),
            new Cue(When.CHARGE, 1, "block.anvil.land", 0.4F, 0.7F), new Cue(When.LOOSE, 0, "entity.iron_golem.attack", 1.2F, 0.6F), new Cue(When.LOOSE, 0.08, "entity.breeze.shoot", 1.0F, 0.5F),
            new Cue(When.HIT, 0, "block.heavy_core.break", 1.4F, 0.6F), new Cue(When.HIT, CRUSH, "entity.generic.explode", 1.1F, 0.9F));

    @Override public Look aura(Cast c) { return c.t > 0.3 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, c.t < 0 ? 0.3F * c.charge : 0, c.focus(1, 0.16 + 0.12 * c.charge), c.focus(-1, 0.16 + 0.12 * c.charge)); }

    /** Lo grande que va: lo mismo que el proyectil de verdad. */
    private static double size(Cast c) { return 0.62 * (0.85 + 0.7 * c.charge); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, broke = after - CRUSH, near = c.mine && c.t < leave ? 0.40 : 1, size = size(c) * near, r = 11.4 * PX * size;
        double[] hand = c.mine ? add(c.hand(s, 1), s.right(), -0.18) : lerp(c.hand(s, 1), c.hand(s, -1), 0.5), start = add(hand, norm(c.aim), c.mine ? 0 : 0.30 + r * 0.5), goal = goal(c, start, far, 0.45), way = norm(c.t < leave ? c.aim : sub(goal, start));
        double[] at = c.t < leave ? add(start, way, -0.22 * smooth(Math.max(0, c.t) / leave)) : after < 0 ? at(c, start, goal) : goal;
        double lost = c.struck == null && c.landed >= 0 ? 1 - span(c.t - c.landed, 0, 0.35) : 1;
        if (c.t < 0) {
            gather(s, c, at, (float) (r * 1.1), c.mine ? 0.4 : 1);
            if (c.charge > 0.35 && !c.mine) stones(s, c);
        }
        if (broke < 0 && lost > 0) ball(s, c, at, way, size * lost, c.t < 0 ? 0.10 + 0.90 * c.charge : 1, after < 0 ? 0 : Math.min(1, after / CRUSH));
        if (c.t >= 0 && c.t < 0.5) ring(s, c.feet, 12, 0.4, 1.8 + c.charge, 0.34, 0xA8977F, 3, c.t / 0.5);
        flight(s, c, start, goal, way, r, hit);
        if (c.struck == null || after < 0) return;
        flash(s, c, goal, 0.9 + 0.6 * c.charge, 0.6, 1, after);
        if (broke >= 0) burst(s, c, goal, way, broke, r);
    }

    /** La bola: el corazón late dentro y los cascos respiran. {@code grown}: hasta dónde está hecha; {@code flat}: lo aplastada que va, de 0 a 1. */
    static void ball(Stage s, Cast c, double[] at, double[] way, double size, double grown, double flat) {
        int tint = AuraPainter.mix(0xD8D0CC, c.rgb, 0.26F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.42F);
        double spin = c.since * 5.5, beat = 0.5 + 0.5 * Math.sin(c.since * 11);
        double[] sit = mul(facing(at, way, 0), scale(PX * size * (1 + 0.35 * flat), PX * size * (1 + 0.35 * flat), PX * size * (1 - 0.55 * flat))), m = mul(sit, turn(-spin, 0, 0));
        s.bone(MODEL, "core", mul(m, scale((0.42 + 0.58 * snap(span(grown, 0, 0.5))) * (1 + 0.06 * beat))), 0xFFFFFF, shine, 1);
        s.bones(MODEL).forEach((bone, p) -> {
            int k = number(bone);
            if (k < 0) return;
            boolean shell = bone.startsWith("shell");
            double when = shell ? 0.22 + 0.07 * k : 0.80 + 0.012 * k, in = span(grown, when, when + 0.10);
            if (in <= 0) return;
            double out = 1 + 1.6 * Math.pow(1 - in, 2) + (shell ? 0.03 * beat + 0.10 * flat : 0);
            // El aro va por su cuenta, tumbado y al revés.
            double[] own = shell ? mul(m, seat(p, 16, out)) : mul(sit, mul(turn(0.30, spin * 0.6, 0.12), mul(seat(p, 16, out), turn(0, -k * Math.PI / 6, 0))));
            s.bone(MODEL, bone, mul(own, scale(0.4 + 0.6 * snap(in))), tint, shine, 0.30 + 0.30 * beat);
        });
    }

    /** Lo que hace al pasar: el aire se le pega delante y el suelo se hunde debajo. */
    private void flight(Stage s, Cast c, double[] from, double[] goal, double[] way, double r, double hit) {
        double u = span(c.t, leave, hit), whole = length(sub(goal, from)), run = whole * u, since = c.t - hit;
        double[] x = norm(cross(way, new double[] {0.01, 1, 0})), y = cross(x, way);
        if (u > 0 && since < 0) {
            double[] at = at(c, from, goal);
            trail(s, c, add(at, way, -Math.min(run, 3.4)), at, r * 1.5, 1);
            wave(s, c, add(at, way, r * 0.9), scaled(x, r * 2.1), scaled(y, r * 2.1), 0.10 + (c.t * 3) % 0.16, 0.75);
            for (int k = 0; k < 5; k++) { double a = AuraPainter.rnd(c.seed + k, c.beat) * 6.2832; double[] p = add(add(at, x, r * 1.1 * Math.cos(a)), y, r * 1.1 * Math.sin(a)); streak(s, p, add(p, way, -Math.min(run, 0.8 + 1.4 * AuraPainter.rnd(c.seed + k, c.beat + 5))), 0.05, c.pale(), 0.8); }
        }
        if (since > 0.7 || c.t < leave) return;
        for (int k = 1; k * 0.7 < Math.min(run, 30); k++) {
            double d = k * 0.7, when = c.t - leave - d / (speed + more * c.charge);
            if (when < 0 || when > 0.7 || c.mine && d < 2) continue;
            double[] p = add(from, way, d);
            double low = s.floor(p[0], p[2]);
            if (p[1] - low > 2.2 + c.charge || p[1] < low) continue;
            for (int n = -1; n <= 1; n += 2) {
                int key = c.seed + k * 13 + n;
                double out = 0.28 + 0.9 * when + 0.25 * AuraPainter.rnd(key, 1), gx = p[0] + x[0] * out * n, gz = p[2] + x[2] * out * n, up = (3.2 + 2.2 * AuraPainter.rnd(key, 2)) * when - 11 * when * when;
                if (up > -0.1) s.bit(new double[] {gx, s.floor(gx, gz) + up, gz}, new double[] {when * 7, k, when * 5}, 0.13 + 0.14 * AuraPainter.rnd(key, 3) + 0.06 * c.charge, k % 2 == 0 ? Stage.Bit.UNDER : Stage.Bit.TOP);
            }
            if (k % 2 == 0) puff(s, new double[] {p[0], low + 0.22 + 0.4 * when, p[2]}, 0.32 + 0.2 * c.charge, 0xA8977F, c.seed + k, (int) (when * AuraPainter.BEATS));
        }
    }

    private static void burst(Stage s, Cast c, double[] goal, double[] way, double broke, double r) {
        double power = 0.45 + 0.55 * c.charge, wide = 1.2 + 2.0 * c.charge;
        int tint = AuraPainter.mix(0xD8D0CC, c.rgb, 0.26F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.42F);
        flash(s, c, goal, 1.3 + 1.9 * c.charge, 1.0, 5, broke);
        if (broke < 0.34) dome(s, c, goal, wide * snap(span(broke, 0, 0.16)), -99, 0.85 * (1 - span(broke, 0.14, 0.34)), span(broke, 0.10, 0.34));
        for (int k = 0; k < 8; k++) { // los cascos, por los aires
            double a = (k + 0.5) * 0.785 + 0.3 * AuraPainter.rnd(c.seed, k), v = 3.0 + 3.2 * power * AuraPainter.rnd(c.seed + k, 4);
            shard(s, c, MODEL, "shell_" + k, goal, new float[] {(float) (Math.cos(a) * v), (float) (2.6 + 3.4 * AuraPainter.rnd(c.seed + k, 6)), (float) (Math.sin(a) * v)}, size(c) * 0.9, (float) broke, (float) (1 - span(broke, 0.6, GONE)), tint, shine);
        }
        for (int k = 0; k < 12; k++) {
            double a = k * 0.5236 + 0.2, b = 0.9 * (AuraPainter.rnd(c.seed + k, 9) - 0.3), u = span(broke, 0, 0.26), far = wide * 1.6 * (1 - (1 - u) * (1 - u));
            double[] out = {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}, tip = add(goal, out, far);
            if (u < 1) streak(s, tip, add(tip, out, -Math.min(far, 1.3 * (1 - u) + 0.1)), 0.09 * (1 - u) + 0.02, k % 2 == 0 ? c.vivid() : c.pale(), 1 - u * u);
        }
        double[] low = {goal[0], s.floor(goal[0], goal[2]), goal[2]};
        if (goal[1] - low[1] > 3) return;
        cracks(s, c, low[0], low[2], 3 + 4 * c.charge, 2, (float) Math.min(1, broke / 0.12), (float) Math.max(0, 1 - broke / 0.8), 1 - span(broke, 0.75, GONE));
        wave(s, c, low, wide, broke);
        if (c.crater > 0 && c.spot != null) crater(s, c, broke, 0.8);
        ring(s, low, 14, 0.4, wide, 0.40, 0x9A8C78, 6, broke / 0.7);
    }
}
