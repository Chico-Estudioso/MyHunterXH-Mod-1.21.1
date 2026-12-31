package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Doble Orbe. Cargar: uno en cada mano, girando al revés, y entre los dos, un arco que no para. Lanzar: salen a la vez. Vuelan: se dan vueltas el uno al otro sin tocarse, cada vez más cerca.
 * Golpear: se tocan. La luz se va, se quedan un instante clavados en un punto negro, y revientan en cruz con dos anillos, uno de cada uno. Desaparecer: los anillos se siguen abriendo hasta romperse.
 */
public final class OrbsFx extends ShotFx {

    static final String MODEL = "double_orb";
    /** Lo que dura el choque antes de reventar, y lo que queda después. */
    static final double PRESS = 0.13, GONE = 1.5;

    public OrbsFx() { super(0.08, 28, 12, 60); }

    @Override public double ends(Cast c) { return hit(c) + (c.struck == null && c.landed >= 0 ? 0.5 : PRESS + GONE); }
    @Override public double hands() { return 0.5; }
    @Override public double merges() { return 4; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - hit(c) - PRESS; return t < 0 ? 0 : 0.9 * Math.pow(Math.max(0, 1 - t / 0.7), 1.4); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "block.beacon.ambient", 0.8F, 1.7F), new Cue(When.CHARGE, 0.5, "block.amethyst_block.resonate", 0.9F, 0.9F), new Cue(When.CHARGE, 1, "block.beacon.power_select", 0.9F, 1.4F),
            new Cue(When.LOOSE, 0, "entity.breeze.shoot", 1.1F, 0.7F), new Cue(When.LOOSE, 0.05, "entity.illusioner.cast_spell", 0.8F, 1.6F), new Cue(When.HIT, 0, "block.respawn_anchor.deplete", 1.2F, 1.8F),
            new Cue(When.HIT, PRESS, "entity.generic.explode", 1.8F, 0.7F), new Cue(When.HIT, PRESS + 0.02, "entity.lightning_bolt.impact", 1.4F, 0.8F), new Cue(When.HIT, PRESS + 0.35, "block.amethyst_block.resonate", 1.4F, 0.6F));

    @Override public Look aura(Cast c) { return c.t > 0.3 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, c.t < 0 ? 0.3F * c.charge : 0, c.focus(1, 0.14 + 0.16 * c.charge), c.focus(-1, 0.14 + 0.16 * c.charge)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, near = c.mine && c.t < leave ? 0.40 : 1, size = 0.60 * (0.9 + 0.6 * c.charge) * near, grown = c.t < 0 ? 0.06 + 0.94 * c.charge : 1;
        double[][] hand = {hold(s, c, 1), hold(s, c, -1)};
        double[] mid = lerp(hand[0], hand[1], 0.5), goal = goal(c, mid, far, 0.15), way = norm(c.t < leave ? c.aim : sub(goal, mid));
        int tint = AuraPainter.mix(0xDCE4EE, c.rgb, 0.32F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.50F);
        if (after < PRESS) {
            double[][] at = new double[2][];
            for (int k = 0; k < 2; k++) at[k] = after >= 0 ? add(goal, twist(c, way, k, hit), 0.32 * (1 - after / PRESS)) : c.t < leave ? add(hand[k], way, -0.20 * smooth(Math.max(0, c.t) / leave)) : where(c, hand[k], goal, way, k, c.t, hit);
            for (int k = 0; k < 2; k++) orb(s, c, at[k], size * (after < 0 ? 1 : 1 - 0.5 * after / PRESS), grown, c.since * (k == 0 ? 1 : -1), tint, shine);
            // El arco que los une: en las manos, gordo; en el aire, cada vez que se acercan.
            double apart = length(sub(at[0], at[1]));
            if (grown > 0.25) for (int k = 0; k < (c.t < 0 && c.charge > 0.6 ? 3 : 2); k++) bolt(s, c, at[0], at[1], (0.20 + 0.10 * k) * near * grown, 3 + k, (float) (0.25 * grown));
            if (c.t < 0) {
                for (int k = 0; k < 2; k++) gather(s, c, at[k], (float) (13 * PX * size), c.mine ? 0.3 : 0.8);
                if (!c.mine && c.charge > 0.3) stones(s, c);
                return;
            }
            if (after < 0) for (int k = 0; k < 2; k++) { // la doble hélice
                for (int n = 0; n < 16; n++) {
                    double a = c.t - 0.011 * n, b = a - 0.011;
                    if (b < leave || c.mine && length(sub(where(c, hand[k], goal, way, k, b, hit), hand[k])) < 1.5) break;
                    streak(s, where(c, hand[k], goal, way, k, a, hit), where(c, hand[k], goal, way, k, b, hit), 0.34 * size / 0.6 * (1 - n / 17.0), n < 4 ? 0xFFFFFF : n < 9 ? c.pale() : c.vivid(), 0.95 * (1 - n / 17.0));
                }
                corona(s, c, at[k], 9 * PX * size, 0.5F);
            }
            if (after < 0 && apart < 0) return;
            if (c.t < 0.4) for (int k = 0; k < 2 && !c.mine; k++) flash(s, c, hand[k], 0.9, 0.2, 5 + k, c.t - leave);
            if (after >= 0) press(s, c, goal, after / PRESS);
            return;
        }
        if (c.struck == null && c.landed >= 0) { flash(s, c, goal, 1.4, 0.4, 7, after - PRESS); return; }
        burst(s, c, goal, way, after - PRESS, size / near, tint, shine);
    }

    /** Dónde los lleva: en el juego, por sus ojos, uno a cada lado de la mira. */
    private static double[] hold(Stage s, Cast c, int side) {
        double[] p = c.hand(s, side);
        return c.mine ? add(p, s.right(), 0.12 * side * c.side) : add(add(p, norm(cross(c.aim, new double[] {0, 1, 0})), 0.30 * side), norm(c.aim), 0.18);
    }

    private static double[] twist(Cast c, double[] way, int k, double t) {
        double a = t * 17 + k * Math.PI;
        double[][] xy = sides(way);
        return add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a));
    }

    /** Se cruzan tres o cuatro veces por el camino, y cada vuelta es más cerrada. */
    private double[] where(Cast c, double[] from, double[] goal, double[] way, int k, double t, double hit) {
        double u = span(t, leave, hit), wide = 0.75 * Math.sqrt(Math.max(0, u)) * (1 - u) * 1.9 + 0.30 * u;
        double[] line = lerp(from, goal, u);
        return add(line, twist(c, way, k, t), wide * smooth(u * 5));
    }

    private static void orb(Stage s, Cast c, double[] at, double size, double grown, double t, int tint, int shine) {
        double[] m = mul(move(at), scale(PX * size));
        s.bone(MODEL, "core", mul(m, mul(turn(t * 3, t * 4, 0), scale(0.35 + 0.65 * snap(grown * 1.4)))), 0xFFFFFF, shine, 1);
        double a = span(grown, 0.30, 0.55), b = span(grown, 0.60, 0.85);
        if (a > 0) s.bone(MODEL, "ring_a", mul(m, mul(turn(0.5 + t * 2.2, t * 3.1, 0.4), scale(1 + 0.8 * (1 - a) * (1 - a)))), tint, shine, 0.5);
        if (b > 0) s.bone(MODEL, "ring_b", mul(m, mul(turn(1.7 - t * 1.7, 0.3, t * 2.6), scale(1 + 0.8 * (1 - b) * (1 - b)))), tint, shine, 0.5);
        s.bones(MODEL).forEach((bone, p) -> {
            int k = number(bone);
            double in = k < 0 ? 0 : span(grown, 0.12 + 0.05 * k, 0.24 + 0.05 * k);
            if (in > 0) s.bone(MODEL, bone, mul(m, mul(turn(0, t * 1.6, 0.2), mul(seat(p, 16, 1.5 - 0.5 * snap(in)), turn(0, -k * Math.PI / 2, 0)))), tint, shine, 0.4);
        });
    }

    /** Se tocan: todo se va hacia dentro. */
    private static void press(Stage s, Cast c, double[] goal, double u) {
        hole(s, c, goal, 0.25 + 0.55 * u, 1);
        for (int k = 0; k < 22; k++) {
            double a = k * 2.399, e = 1.3 * (AuraPainter.rnd(k, 8) - 0.5), far = 0.7 + 4.2 * (1 - (u + 0.3 * AuraPainter.rnd(k, 9)) % 1);
            double[] dir = {Math.cos(a) * Math.cos(e), Math.sin(e), Math.sin(a) * Math.cos(e)}, p = add(goal, dir, far);
            streak(s, p, add(p, dir, 0.9), 0.05, k % 2 == 0 ? 0xFFFFFF : c.pale(), 0.9);
        }
        dome(s, c, goal, 3.2 * (1 - u) + 0.6, -99, 0.8, 0);
    }

    private static void burst(Stage s, Cast c, double[] goal, double[] way, double out, double size, int tint, int shine) {
        double power = 0.7 + 0.3 * c.charge, reach = c.reach * (1.15 + 0.25 * c.charge);
        double[] low = {goal[0], s.floor(goal[0], goal[2]), goal[2]};
        flash(s, c, goal, 4.4 * power, 1.0, 9, out);
        flash(s, c, goal, 2.8 * power, 1.2, 10, out - 0.09);
        // La cruz: arriba y abajo, y a los lados.
        double cross = 1 - span(out, 0.10, 0.45), grow = snap(span(out, 0, 0.10));
        if (cross > 0) for (int k = 0; k < 4; k++) {
            double[] d = k < 2 ? scaled(s.up(), k == 0 ? 1 : -1) : scaled(s.right(), k == 2 ? 1 : -1);
            double long_ = (k == 0 ? 7.5 : k == 1 ? 3 : 5.5) * grow * power;
            streak(s, goal, add(goal, d, long_), 0.62 * cross * power, c.vivid(), cross);
            streak(s, goal, add(goal, d, long_ * 0.85), 0.30 * cross * power, 0xFFFFFF, cross);
        }
        // Los dos anillos, cada uno en su plano, que se abren hasta romperse.
        for (int k = 0; k < 2; k++) {
            double u = span(out, 0.02 + 0.06 * k, 0.75 + 0.06 * k), r = 1.9 * reach * (1 - (1 - u) * (1 - u));
            if (u <= 0 || u >= 1) continue;
            double[] m = turn(k == 0 ? 0.42 : -0.95, 0.5 * k, k == 0 ? 0.25 : -0.5);
            swirl(s, c, goal, way(m, new double[] {r, 0, 0}), way(m, new double[] {0, 0, r}), 0.55 + 0.35 * u, 1 - span(u, 0.45, 1));
        }
        if (out < 0.6) dome(s, c, goal, reach * (1 - Math.pow(1 - span(out, 0, 0.22), 2.4)), goal[1] - low[1] < 3 ? low[1] + 0.02 : -99, 0.9 * (1 - span(out, 0.16, 0.5)), span(out, 0.14, 0.5));
        for (int k = 0; k < 9; k++) { // rayos que se quedan bailando
            double left = 1 - span(out, 0.15, 0.85), a = AuraPainter.rnd(c.seed + k, c.beat / 2) * 6.2832, e = AuraPainter.rnd(c.seed + k, c.beat / 2 + 5) * 1.6 - 0.5, d = reach * (0.6 + 0.6 * AuraPainter.rnd(k, c.beat / 2));
            if (left <= 0 || k / 9.0 > left) continue;
            double[] tip = add(goal, new double[] {Math.cos(a) * Math.cos(e), Math.sin(e), Math.sin(a) * Math.cos(e)}, d);
            tip[1] = Math.max(tip[1], low[1] + 0.05);
            bolt(s, c, goal, tip, 0.40 * left, 60 + k, (float) (0.5 * left));
        }
        for (int k = 0; k < 8; k++) {
            double a = k * 0.785 + 0.3, v = 5 + 4 * AuraPainter.rnd(c.seed + k, 1);
            shard(s, c, MODEL, "claw_" + k % 4, goal, new float[] {(float) (Math.cos(a) * v), (float) (4 + 4 * AuraPainter.rnd(c.seed + k, 2)), (float) (Math.sin(a) * v)}, size * 1.2, (float) out, (float) (1 - span(out, 0.7, 1.3)), tint, shine);
        }
        for (int k = 0; k < 24; k++) {
            int key = c.seed + k * 9;
            double u = (out - 0.2 * AuraPainter.rnd(key, 1)) / 1.2, a = AuraPainter.rnd(key, 2) * 6.2832, d = reach * 1.2 * Math.sqrt(AuraPainter.rnd(key, 3));
            if (u > 0 && u < 1) fleck(s, c, add(low, new double[] {Math.cos(a) * d, 0.3 + 3.4 * u * AuraPainter.rnd(key, 4) + 0.4, Math.sin(a) * d}, 1), 0.38, (float) (1 - u));
        }
        if (goal[1] - low[1] > 3) return;
        cracks(s, c, low[0], low[2], 8, 5, (float) Math.min(1, out / 0.12), (float) Math.max(0, 1 - out / 1.0), 1 - span(out, 0.9, GONE));
        wave(s, c, low, reach, out);
        wave(s, c, low, reach * 1.35, out - 0.12);
        quake(s, c, low, 0.6, reach, out, 13, 5);
        pillar(s, c, low, 1.0 * power, 13, 12, (float) (1 - span(out, 0.08, 0.6)));
        dust(s, c, low, reach * 1.2, 26, 0xA8977F, out, 0.9);
    }
}
