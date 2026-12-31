package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Aguja de Alfileres. Lanzar: cuatro alfileres de cabeza redonda salen en abanico, cada uno por su lado. Golpear: se clavan uno por salto, en las manos y en los pies, y con el cuarto se cierra un marco a su
 * alrededor, como el de un insecto en su caja. Desaparecer: cuando se acaba, saltan de uno en uno.
 */
public final class PinFx extends HatsuFx {

    static final String MODEL = "pin_needle";
    static final double FIRST = 0.06, EVERY = 0.09, FLY = 0.17, SIZE = 0.62;
    /** Dónde se clava cada uno: a un lado, y a qué altura, en una persona. */
    private static final double[][] SPOT = {{0.40, 0.80}, {-0.40, 0.80}, {0.15, 0.10}, {-0.15, 0.10}};

    static double hit(int k) { return FIRST + EVERY * k + FLY; }

    @Override public double ends(Cast c) { return Math.max(1, c.lasts) + 0.9; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - hit(3); return u < 0 ? 0 : 0.2 * Math.max(0, 1 - u / 0.2); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.player.attack.sweep", 0.6F, 1.9F), new Cue(When.HIT, hit(0), "entity.arrow.hit", 0.8F, 1.4F), new Cue(When.HIT, hit(1), "entity.arrow.hit", 0.8F, 1.5F),
            new Cue(When.HIT, hit(2), "entity.arrow.hit", 0.8F, 1.6F), new Cue(When.HIT, hit(3), "entity.arrow.hit", 1.0F, 1.1F), new Cue(When.HIT, hit(3) + 0.03, "block.chain.place", 0.8F, 1.6F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.35 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.24 * (1 - c.t / 0.35))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.target == null) return;
        double k0 = c.tall / 1.05, wide = Math.max(1, c.wide / 0.3), stay = Math.max(1, c.lasts);
        double[] to = norm(new double[] {c.target[0], 0, c.target[2]}), side = {to[2], 0, -to[0]}, hand = c.hand(s, 1);
        int steel = AuraPainter.mix(0xFFFFFF, c.rgb, 0.10F), head = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F);
        double[][] at = new double[4][];
        for (int k = 0; k < 4; k++) {
            double x = SPOT[k][0], leave = FIRST + EVERY * k, after = c.t - hit(k), over = c.t - stay - 0.10 * k;
            double[] goal = at[k] = add(add(c.target, side, x * wide), new double[] {-to[0] * 0.20 * wide, SPOT[k][1] * k0, -to[2] * 0.20 * wide}, 1), out = {side[0] * x * 5, 1.4 + (k < 2 ? 1.2 : -0.6), side[2] * x * 5};
            double u = span(c.t, leave, hit(k)), v = Math.min(1, u + 0.02);
            double[] near = add(add(hand, to, 1.2), out, 0.5), far = add(add(goal, to, -1.6), out, 0.45), now = bend(hand, near, far, goal, u), way = u < 1 ? sub(bend(hand, near, far, goal, v), bend(hand, near, far, goal, v - 0.02)) : sub(goal, far);
            double grow = snap(span(c.t, 0, FIRST + 0.04 * k)), tail = 8 * PX * SIZE;
            if (over > 0) { // salta
                float left = (float) (1 - span(over, 0.35, 0.7));
                double[] from = add(goal, to, -0.35);
                float[] push = {(float) (-to[0] * 1.6 + side[0] * x * 3), 2.6F, (float) (-to[2] * 1.6 + side[2] * x * 3)};
                for (String bone : new String[] {"pin", "ball"}) if (left > 0) shard(s, c, MODEL, bone, from, push, SIZE, (float) over, left, bone.equals("pin") ? steel : head, shine);
                continue;
            }
            if (u <= 0) { now = add(add(hand, side, (k - 1.5) * 0.07), new double[] {0, 0.12, 0}, 1); way = add(to, side, (k - 1.5) * 0.35); }
            if (after > 0) way = way(turn(0.16 * Math.exp(-after * 9) * Math.sin(after * 95), 0, 0), way);
            double[] m = mul(facing(add(now, norm(way), -11 * PX * SIZE), way, 0), scale(PX * SIZE * grow, PX * SIZE * grow, PX * SIZE * grow * (u > 0 && u < 1 ? 1.3 : 1)));
            s.bone(MODEL, "pin", m, steel, shine, 0.5);
            s.bone(MODEL, "ball", mul(m, move(0, 0, 8 - 2 * Math.exp(-Math.max(0, after) * 12) * (after > 0 ? 1 : 0))), head, shine, 0.4 + 0.6 * (after > 0 ? Math.exp(-after * 3) : 1));
            if (u > 0 && after < 0.14) {
                double[][] path = new double[9][];
                for (int i = 0; i < 9; i++) path[i] = bend(hand, near, far, goal, Math.max(0, u - 0.55 * (8 - i) / 8.0));
                thread(s, c, path, 0.022, 1 - span(after, 0, 0.14));
            }
            flash(s, c, goal, k == 3 ? 0.8 : 0.5, 0.3, k, after);
            if (after > 0 && after < 0.3) for (int i = 0; i < 4; i++) { double a = i * 1.571 + 0.785, r = 0.12 + 1.1 * after; double[] d = add(scaled(side, Math.cos(a)), new double[] {0, 1, 0}, Math.sin(a)); streak(s, add(goal, d, r), add(goal, d, r + 0.16), 0.03, c.pale(), 1 - after / 0.3); }
        }
        // El marco: sale de los alfileres y se cierra a su alrededor.
        double shut = c.t - hit(3), in = snap(span(shut, 0.02, 0.16)), fade = 1 - span(shut, 0.75, 1.05);
        if (shut > 0.02 && fade > 0) {
            double w = 0.72 * wide * (1.5 - 0.5 * in), low = 0.02, high = 1.98 * k0 * (1.15 - 0.15 * in);
            double[] mid = add(c.target, to, 0.02);
            double[][] q = {add(add(mid, side, -w), new double[] {0, low, 0}, 1), add(add(mid, side, w), new double[] {0, low, 0}, 1), add(add(mid, side, w), new double[] {0, high, 0}, 1), add(add(mid, side, -w), new double[] {0, high, 0}, 1)};
            for (int i = 0; i < 4; i++) {
                thread(s, c, new double[][] {q[i], q[(i + 1) % 4]}, 0.028, in * fade);
                double[] a = lerp(q[i], add(mid, new double[] {0, high / 2, 0}, 1), 0.09), b = lerp(q[(i + 1) % 4], add(mid, new double[] {0, high / 2, 0}, 1), 0.09);
                thread(s, c, new double[][] {a, b}, 0.012, 0.8 * in * fade);
            }
            s.glow(new double[][] {q[3], q[2], q[1], q[0]}, plain(c.vivid()), 0xFFFFFF, 0.22 * fade * Math.exp(-shut * 3));
        }
        // Mientras dura, de cada cabeza cuelga un brillo que se va apagando.
        for (int k = 0; k < 4 && shut > 0.5 && c.t < stay; k++) if ((c.beat + k * 3) % 12 < 2) flash(s, c, add(at[k], to, -0.7), 0.22, 0.1, 20 + k, (c.beat + k * 3) % 12 / AuraPainter.BEATS);
    }
}
