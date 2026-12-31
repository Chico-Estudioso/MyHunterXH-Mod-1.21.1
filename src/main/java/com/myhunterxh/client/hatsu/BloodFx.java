package com.myhunterxh.client.hatsu;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

import com.myhunterxh.client.aura.AuraPainter;

/**
 * El Control de sangre. La sangre sale de los heridos en chorros que se arquean y le hace a quien la llama un aro de espinas que gira a su alrededor. Con el segundo toque se le va a la mano: hecha
 * una barrena que atraviesa a uno y le florece por la espalda, o un látigo que barre todo lo de delante.
 *
 * <p>{@link Cast#mode}: 0, la lanza; 1, el látigo.
 */
public final class BloodFx extends HatsuFx {

    static final String MODEL = "control_sangre";
    static final int BLOOD = AuraPainter.BLOOD;
    /** Lo que tarda la sangre en llegar, el aro en cerrarse, la mano en soltarla y el látigo en barrer. */
    static final double COME = 0.42, SHUT = 0.68, LEAVE = 0.07, SWEEP = 0.24, HALF = Math.toRadians(55), FAST = 40;
    private static final double R = 1.05;

    @Override public double ends(Cast c) { return c.again < 0 ? c.lasts : c.t - c.again + (c.mode == 1 ? 1.7 : fly(c) + 1.9); }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.7 || c.again >= 0 && c.again < 0.5; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.again - (c.mode == 1 ? 0.10 : fly(c)); return c.again < 0 || t < 0 ? 0 : 0.45 * Math.max(0, 1 - t / 0.35); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.honey_block.slide", 1.2F, 0.6F), new Cue(When.LOOSE, 0.05, "entity.warden.heartbeat", 1.1F, 0.8F), new Cue(When.LOOSE, 0.30, "item.bucket.empty", 0.8F, 0.6F),
            new Cue(When.LOOSE, 0.60, "item.trident.return", 0.9F, 0.7F), new Cue(When.AGAIN, 0, "item.bucket.fill", 0.9F, 0.7F), new Cue(When.AGAIN, 0.06, "item.trident.throw", 1.2F, 0.6F), new Cue(When.AGAIN, 0.10, "entity.player.attack.sweep", 1.2F, 0.6F),
            new Cue(When.AGAIN, 0.28, "entity.player.attack.crit", 1.1F, 0.6F), new Cue(When.AGAIN, 0.34, "block.honey_block.break", 1.2F, 0.6F));

    /** La lanza vuela; el látigo, no. */
    @Override public boolean throwsAgain(int mode) { return mode == 0; }

    /** Lo que tarda la lanza en llegar, desde el segundo toque. Mientras la de verdad va por el aire, no se sabe. */
    private static double fly(Cast c) {
        double tap = c.t - c.again;
        if (c.landed > tap) return c.landed - tap;
        if (c.flown != null) return 1e6;
        return LEAVE + (c.target == null ? 14 : Math.hypot(c.target[0] - c.feet[0], c.target[2] - c.feet[2])) / FAST;
    }

    @Override public Look aura(Cast c) {
        if (c.t < 0.5 || c.again >= 0 && c.again < 0.4) return new Look(c.feet, c.stance, 0, c.focus(1, 0.30), c.focus(-1, 0.22));
        return new Look(c.feet, c.stance, 0);
    }

    private static int tint(Cast c) { return AuraPainter.mix(BLOOD, c.vivid(), 0.08F); }
    private static int shine(Cast c) { return AuraPainter.mix(0xFF7468, c.vivid(), 0.12F); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        Cast red = c.dyed(BLOOD);
        // De los heridos. Si no hay ninguno cerca, el aro sale igual. Con el segundo toque, a quien le da ya es otro.
        if (c.again < 0) {
            if (c.struck != null && !c.wall && c.t < 0.95) pull(s, c, red, add(c.struck, new double[] {0, c.tall, 0}, 1), 0);
            for (int k = 0; k < c.others.length && c.t < 0.95; k++) pull(s, c, red, c.others[k], k + 1);
        }
        double shut = c.again < 0 ? 0 : span(c.again, 0, LEAVE);
        if (shut < 1) halo(s, c, red, shut);
        if (c.again < 0) return;
        if (c.mode == 1) whip(s, c, red); else lance(s, c, red);
    }

    /** Un tramo de chorro por un camino. {@code wide}: lo gordo en cada punto, en bloques. */
    private static void stream(Stage s, Cast c, double[][] path, java.util.function.DoubleUnaryOperator wide) { gum(s, MODEL, path, wide, tint(c), shine(c), 0.35); }

    /** El primer toque: tres chorros de cada herido, que suben, se arquean y caen al aro. */
    private static void pull(Stage s, Cast c, Cast red, double[] chest, int key) {
        double[] mid = add(c.feet, new double[] {0, c.mine ? 0.75 : 1.05, 0}, 1), side = norm(cross(new double[] {0, 1, 0}, norm(sub(mid, chest))));
        flash(s, red, chest, 0.9, 0.4, 60 + key, c.t);
        for (int n = 0; n < 3; n++) {
            double from = 0.05 * n, head = smooth((c.t - from) / COME), tail = smooth((c.t - from - 0.24) / (COME * 0.95));
            if (head <= 0 || tail >= 1) continue;
            double a = 2.1 * n + key * 1.3, lift = (1.1 + 0.55 * n) * (c.mine ? 0.55 : 1);
            double[] end = add(mid, new double[] {Math.cos(a) * R, 0, Math.sin(a) * R}, 1), b = add(add(chest, side, (n - 1) * 1.0), new double[] {0, lift, 0}, 1), d = add(add(mid, side, (n - 1) * 1.4), new double[] {0, lift * 1.1, 0}, 1);
            int many = 12;
            double[][] path = new double[many + 1][];
            for (int i = 0; i <= many; i++) { double u = tail + (head - tail) * i / many; path[i] = add(bend(chest, b, d, end, u), new double[] {0, 0.07 * Math.sin(u * 22 - c.t * 20 + n), 0}, 1); }
            // Por tus ojos, lo que te pasa rozando la cara se afina: si no, lo tapa todo.
            stream(s, c, path, u -> (0.05 + 0.15 * Math.sin(Math.PI * Math.min(1, 0.15 + u * 0.85))) * (c.mine ? clamp((length(sub(path[(int) Math.round(u * many)], s.eye())) - 0.6) / 2.6) : 1));
            s.bone(MODEL, "drop", mul(facing(path[many], sub(path[many], path[many - 1]), 0), scale(PX * 1.0)), tint(c), shine(c), 0.5);
            for (int k = 0; k < 3; k++) { // las que se escapan
                double u = head - 0.06 - 0.10 * k;
                if (u <= tail) continue;
                double[] p = add(bend(chest, b, d, end, u), new double[] {0.16 * Math.sin(k * 2.4 + n), 0.20 * Math.cos(k * 1.9 + n), 0.16 * Math.cos(k * 2.4)}, 1);
                s.bone(MODEL, "drop", mul(facing(p, sub(path[many], path[0]), k), scale(PX * (0.45 - 0.08 * k))), tint(c), shine(c), 0.5);
            }
        }
    }

    /** Un punto del aro, a {@code a} radianes: alabeado, y siempre girando. */
    private static double[] ring(Cast c, double a, double shut) {
        double r = R * (1 + 0.05 * Math.sin(3 * a + c.t * 6)) * (1 - 0.75 * shut), turn = a + c.t * 2.6;
        return add(c.feet, new double[] {Math.cos(turn) * r, 1.05 + 0.20 * Math.sin(turn + 0.8) + 0.05 * Math.sin(4 * a - c.t * 7), Math.sin(turn) * r}, 1);
    }

    /** Entre un toque y otro: el aro de espinas, y lo que gotea. */
    private static void halo(Stage s, Cast c, Cast red, double shut) {
        double in = smooth(span(c.t, COME * 0.7, SHUT));
        if (in <= 0) return;
        double[] hand = c.hand(s, 1);
        int many = 40, on = (int) Math.ceil(many * in);
        double[][] path = new double[on + 1][];
        for (int i = 0; i <= on; i++) path[i] = lerp(ring(c, i / (double) many * 6.2832, shut), hand, shut * 0.9 * (i / (double) many));
        stream(s, c, path, u -> (0.15 + 0.045 * Math.sin(u * 25 - c.t * 9)) * (in < 1 ? Math.min(1, (1 - u) * 5 + 0.2) : 1));
        double[][] edge = new double[on + 1][];
        for (int i = 0; i <= on; i++) edge[i] = add(path[i], new double[] {0, 0.13, 0}, 1);
        thread(s, c, edge, 0.018, 0.9);
        // Las espinas: hacia fuera y echadas hacia atrás, como las de una sierra.
        for (int k = 0; k < 10; k++) {
            double a = (k + 0.5) / 10 * 6.2832, grow = snap(span(c.t, SHUT - 0.16 + 0.022 * k, SHUT + 0.04 + 0.022 * k)) * (1 - shut);
            if (grow <= 0.02) continue;
            double[] p = ring(c, a, shut), next = ring(c, a + 0.05, shut), out = norm(sub(p, add(c.feet, new double[] {0, 1.05, 0}, 1))), along = norm(sub(next, p)), up = norm(add(out, along, 0.25));
            s.bone(MODEL, "thorn", mul(axes(norm(cross(along, up)), up, norm(cross(up, cross(along, up))), p), scale(PX * 0.92 * grow)), tint(c), shine(c), 0.35);
        }
        for (int k = 0; k < 5 && shut == 0; k++) { // gotea
            double u = (c.t * 1.3 + k * 0.2) % 1, a = Math.floor(c.t * 1.3 + k * 0.2) * 2.1 + k * 1.7;
            double[] p = ring(c, a, 0);
            double y = p[1] - 0.15 - 4.5 * u * u, low = s.floor(p[0], p[2]);
            if (c.t < SHUT + u) continue;
            if (y > low) s.bone(MODEL, "drop", mul(facing(new double[] {p[0], y, p[2]}, new double[] {0, -1, 0}, 0), scale(PX * 0.34)), tint(c), shine(c), 0.4);
        }
        if (c.t > SHUT) puddle(s, red, c.feet[0], c.feet[2], 1.5, span(c.t, SHUT, SHUT + 1.4), 0.75 * (1 - shut));
        if (c.t > SHUT - 0.1 && c.t < SHUT + 0.4) wave(s, c, c.feet, 2.0, c.t - SHUT + 0.1);
    }

    /** Tres chorros trenzados y una punta. */
    private static void drill(Stage s, Cast c, double[] tip, double[] way, double length, double size, double roll, double melt) {
        double[][] xy = sides(way);
        int many = 14;
        for (int k = 0; k < 3; k++) {
            double[][] path = new double[many + 1][];
            for (int i = 0; i <= many; i++) {
                double u = i / (double) many, a = roll + k * 2.0944 - u * 7.5, r = (0.05 + 0.17 * Math.sin(Math.PI * Math.min(1, u * 0.9 + 0.1))) * size;
                path[i] = add(add(add(tip, way, -(0.35 + u * length)), xy[0], r * Math.cos(a)), xy[1], r * Math.sin(a) - melt * u * 0.5);
            }
            stream(s, c, path, u -> 0.17 * size * (1 - 0.65 * u) * (1 - melt));
        }
        s.bone(MODEL, "point", mul(facing(add(tip, way, -0.40 * size), way, roll), scale(PX * 0.80 * size * (1 - melt))), tint(c), shine(c), 0.4);
    }

    private static void lance(Stage s, Cast c, Cast red) {
        double fly = fly(c), t = c.again, after = t - fly;
        double[] hand = c.hand(s, 1), goal = c.target == null || c.wall ? null : c.chest(), aim = norm(c.aim);
        // Dónde se para: en alguien, en un bloque, o donde se ha deshecho sin dar en nada.
        double[] stop = goal != null ? goal : c.wall ? c.struck : c.landed > c.t - c.again ? c.flown : null, way = stop == null || length(sub(stop, hand)) < 0.4 ? aim : norm(sub(stop, hand));
        double[] start = add(hand, way, 0.5), end = stop == null ? add(start, way, 14) : stop;
        if (t < LEAVE) { drill(s, c, add(hand, way, 0.4 + 0.9 * t / LEAVE), way, 1.2 * t / LEAVE, c.mine ? 0.5 : 0.9, t * 40, 0); return; }
        if (after < 0.10) {
            double u = clamp((t - LEAVE) / (fly - LEAVE));
            double[] tip = c.flown != null && fly > 1e5 ? c.flown : after < 0 ? lerp(start, end, u) : add(end, way, after * 16);
            drill(s, c, tip, way, 1.9, 1.15, t * 34, after < 0 ? 0 : after / 0.10 * 0.7);
            double run = length(sub(tip, start));
            trail(s, red, add(tip, way, -Math.min(run + 0.5, 5)), tip, 0.34, 1);
            double[][] xy = sides(way);
            for (int k = 0; k < 2; k++) { // el surco en el aire, de sangre y de aura
                double[][] path = new double[17][];
                double back = Math.min(run, 6);
                for (int i = 0; i <= 16; i++) { double d = back * i / 16, a = t * 34 - d * 3.2 + k * Math.PI, r = 0.30 + 0.05 * d; path[i] = add(add(add(tip, way, -d), xy[0], r * Math.cos(a)), xy[1], r * Math.sin(a)); }
                if (!c.mine || run > 3) thread(s, k == 0 ? red : c, path, 0.03, 0.9);
            }
        }
        if (after < 0 || goal == null) { if (after > 0) flecks(s, red, end, 8, 3, (float) (1 - span(after, 0, 0.5)), 1); return; }
        flash(s, red, goal, 1.7, 0.4, 5, after);
        double[][] xy = sides(way);
        wave(s, c, add(goal, way, 0.2), scaled(xy[0], 1.7), scaled(xy[1], 1.7), after, 0.9);
        // Le florece por la espalda: las espinas crecen de golpe, aguantan y se vuelven gotas.
        double melt = span(after, 0.55, 1.05);
        for (int k = 0; k < 11; k++) {
            double a = k * 2.399, open = k == 0 ? 0 : 0.35 + 0.95 * Math.sqrt(k / 11.0), grow = snap(span(after, 0.02 + 0.012 * k, 0.12 + 0.012 * k)), big = (1.75 - 0.75 * k / 11.0) * grow * (1 - melt);
            double[] out = norm(add(add(way, xy[0], open * Math.cos(a)), xy[1], open * Math.sin(a) + 0.12)), foot = add(goal, out, 0.10);
            if (big > 0.03) s.bone(MODEL, "thorn", mul(axes(norm(cross(out, xy[1])), out, norm(cross(norm(cross(out, xy[1])), out)), foot), scale(PX * big * 1.1, PX * big * 1.35, PX * big * 1.1)), tint(c), shine(c), 0.35);
            float drip = (float) (after - 0.60 - 0.02 * k);
            if (drip > 0 && drip < 1.0) shard(s, red, MODEL, "drop", add(goal, out, 1.0), new float[] {(float) out[0] * 0.7F, 1.0F, (float) out[2] * 0.7F}, 0.62, drip, 1 - (float) span(drip, 0.6, 1.0), tint(c), shine(c));
        }
        for (int k = 0; k < 16; k++) { // lo que salpica
            double u = after / 0.35, a = k * 2.399, open = 0.9 * AuraPainter.rnd(k, 2);
            double[] out = norm(add(add(way, xy[0], open * Math.cos(a)), xy[1], open * Math.sin(a)));
            if (u < 1) streak(s, add(goal, out, 0.3 + 2.4 * u), add(goal, out, 0.2 + 1.4 * u), 0.07 * (1 - u) + 0.02, k % 4 == 0 ? 0xFFB0A0 : 0xE8202C, 1 - u);
        }
        if (after > 0.5) puddle(s, red, c.target[0], c.target[2], 1.5, span(after, 0.7, 1.2), 1 - span(after, 1.4, 1.9));
    }

    /** El látigo: sale de la derecha y barre hasta la izquierda, con la punta siempre un poco por detrás de la mano. */
    private static void whip(Stage s, Cast c, Cast red) {
        double t = c.again, reach = c.reach, u = span(t, LEAVE, LEAVE + SWEEP), drop = t - LEAVE - SWEEP;
        double[] hand = c.hand(s, 1), aim = norm(c.aim), right = norm(cross(aim, new double[] {0, 1, 0})), up = cross(right, aim), mid = add(add(c.feet, new double[] {0, c.mine ? 1.15 : 1.25, 0}, 1), aim, 0.1);
        double turn = HALF * 1.12 * (1 - 2 * smooth(u)), melt = span(drop, 0.02, 0.30);
        if (melt < 1) {
            int many = 22;
            double[][] path = new double[many + 1][];
            for (int i = 0; i <= many; i++) {
                double x = i / (double) many, lag = turn + (1 - Math.abs(2 * u - 1)) * 0.85 * x * x + (drop < 0 ? 0 : 0.25 * Math.sin(x * 9) * x), r = reach * x * (0.25 + 0.75 * Math.min(1, u * 4 + 0.05));
                double[] out = add(scaled(aim, Math.cos(lag)), right, Math.sin(lag));
                path[i] = add(add(lerp(hand, add(mid, out, r), Math.min(1, x * 4)), up, 0.12 * Math.sin(x * 12 - t * 40) * x), new double[] {0, -1, 0}, melt * 1.1 * x);
            }
            stream(s, c, path, x -> (0.26 - 0.15 * x) * (1 - melt) * (c.mine ? Math.min(1, 0.25 + x * 3) : 1));
            thread(s, c, path, 0.022, 0.9 * (1 - melt));
            for (int k = 0; k < 9; k++) {
                int i = 4 + 2 * k;
                double[] along = norm(sub(path[i], path[i - 1])), out = norm(cross(up, along));
                if (k % 2 == 0) out = scaled(out, -1);
                s.bone(MODEL, "thorn", mul(axes(norm(cross(along, out)), out, along, path[i]), scale(PX * (0.85 - 0.04 * k) * (1 - melt))), tint(c), shine(c), 0.35);
            }
            s.bone(MODEL, "point", mul(facing(path[many], sub(path[many], path[many - 1]), 0), scale(PX * 0.95 * (1 - melt))), tint(c), shine(c), 0.4);
        }
        double big = reach + 0.35, left = 1 - span(t, LEAVE + SWEEP, LEAVE + SWEEP + 0.22);
        slash(s, red, mid, scaled(right, -big), scaled(aim, big), 3, HALF * 1.05, u, left, 0.42);
        slash(s, c, add(mid, up, 0.10), scaled(right, -big * 0.86), scaled(aim, big * 0.86), 4, HALF, u, left * 0.9, 0.14);
        // A quien pilla.
        if (c.target != null && t > LEAVE + SWEEP * 0.45) flash(s, red, c.chest(), 1.2, 0.4, 6, t - LEAVE - SWEEP * 0.5);
        for (int k = 0; k < c.others.length; k++) flash(s, red, c.others[k], 1.0, 0.4, 7 + k, t - LEAVE - SWEEP * 0.5);
        // Lo que salpica, por todo el arco: cae y mancha.
        for (int k = 0; k < 26; k++) {
            double x = (k + 0.5) / 26, a = HALF * (1 - 2 * x), r = reach * (0.55 + 0.45 * AuraPainter.rnd(k, 3));
            float ago = (float) (t - LEAVE - SWEEP * (0.15 + 0.7 * x)), gone = (float) span(ago, 0.75, 1.15);
            if (ago < 0 || gone >= 1) continue;
            double[] out = add(scaled(aim, Math.cos(a)), right, Math.sin(a)), from = add(mid, out, r), fling = add(scaled(out, 2.2), right, -2.4);
            shard(s, red, MODEL, "drop", from, new float[] {(float) fling[0], 1.4F + 2.2F * AuraPainter.rnd(k, 4), (float) fling[2]}, 0.40 + 0.35 * AuraPainter.rnd(k, 5), ago, 1 - gone, tint(c), shine(c));
        }
        for (int k = 0; k < 5; k++) { double a = HALF * (0.8 - 0.4 * k), r = reach * (0.70 + 0.12 * (k % 2)); double[] p = add(add(c.feet, aim, Math.cos(a) * r), right, Math.sin(a) * r); if (drop > 0.15) puddle(s, red, p[0], p[2], 0.75, span(drop, 0.15 + 0.03 * k, 0.45), 1 - span(drop, 0.8, 1.3)); }
    }
}
