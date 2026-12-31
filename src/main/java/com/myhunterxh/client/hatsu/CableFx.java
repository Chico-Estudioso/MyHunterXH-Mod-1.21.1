package com.myhunterxh.client.hatsu;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

import com.myhunterxh.client.aura.AuraPainter;

/**
 * El Brazo de cable. Se le abre la muñeca y la mano sale disparada, cada vez más grande, detrás de un cable trenzado. Agarra con un golpe de hierro, el cable se tensa y el carrete lo recoge a
 * chorro de chispas: se trae a quien ha cogido, o se lleva a quien lo ha lanzado.
 */
public final class CableFx extends HatsuFx {

    static final String MODEL = "brazo_cable";
    static final int STEEL = 0xAEBBC8;
    /** Cuándo sale la mano, cuándo agarra y lo que tarda en volver a encajar. */
    static final double LEAVE = 0.05, GRAB = 0.17, DOCK = 0.16, FADE = 0.75;

    /** Lo que dura fuera. Aunque acabe enseguida, a la mano le da tiempo a llegar. */
    private static double lasts(Cast c) { return Math.max(c.lasts, GRAB + 0.10); }

    @Override public boolean turns() { return true; }
    @Override public boolean follows() { return true; }
    @Override public double late() { return 0.15; }
    @Override public double ends(Cast c) { return lasts(c) + DOCK + FADE; }
    @Override public boolean busy(Cast c) { return c.t < lasts(c) + DOCK; }
    @Override public double hands() { return 0.8; }
    @Override public double holds() { return 0.2; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.t < GRAB ? 0 : Math.max(0.40 * Math.max(0, 1 - (c.t - GRAB) / 0.25), c.t < lasts(c) ? 0.08 : 0.35 * Math.max(0, 1 - (c.t - lasts(c)) / 0.25)); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.piston.extend", 1.2F, 1.5F), new Cue(When.LOOSE, 0.03, "item.crossbow.shoot", 1.2F, 0.6F), new Cue(When.LOOSE, 0.05, "block.chain.place", 1.2F, 0.7F),
            new Cue(When.LOOSE, GRAB, "block.anvil.land", 0.7F, 1.5F), new Cue(When.LOOSE, GRAB + 0.01, "block.iron_trapdoor.close", 1.3F, 0.7F), new Cue(When.LOOSE, GRAB + 0.08, "block.grindstone.use", 1.0F, 1.5F), new Cue(When.LOOSE, 0.45, "block.chain.step", 1.2F, 1.6F),
            new Cue(When.LOOSE, 0.60, "block.chain.step", 1.2F, 1.8F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > lasts(c) ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.26)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] hand = c.hand(s, 1), aim = norm(c.aim), end = c.wall ? c.struck : c.target != null ? c.chest() : add(hand, aim, c.reach);
        double over = c.t - lasts(c), back = smooth(span(over, 0, DOCK)), out = span(c.t, LEAVE, GRAB), held = c.t - GRAB;
        double[] way = length(sub(end, hand)) < 0.4 ? aim : norm(sub(end, hand));
        double[][] xy = sides(way);
        int tint = AuraPainter.mix(STEEL, c.rgb, 0.16F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.30F);
        double near = c.mine ? 0.50 : 1, open = snap(span(c.t, 0, LEAVE + 0.02)) * (1 - smooth(span(over, DOCK + 0.25, DOCK + 0.55)));
        // Lo que se le abre en la muñeca, con el carrete dando vueltas.
        double spin = held < 0 ? c.t * 30 : over > 0 ? 40 : held * 42;
        if (open > 0.02) {
            if (c.mine) s.held(true);
            double kick = 0.10 * Math.exp(-Math.max(0, c.t - LEAVE) * 16) * (c.t < LEAVE ? 0 : 1);
            double[] base = add(hand, way, (c.mine ? 0.02 : 0.05) - kick), m = mul(facing(base, way, 0), scale(PX * 0.98 * near * open));
            s.bone(MODEL, "muzzle", m, tint, shine, 0.6);
            float[] p = s.bones(MODEL).get("drum");
            s.bone(MODEL, "drum", mul(m, mul(move(0, p[1] - 16, p[2]), turn(-spin, 0, 0))), tint, shine, 0.8);
            if (c.mine) s.held(false);
            for (int k = 0; k < 9 && held > 0 && over < 0; k++) { // las chispas, siempre hacia atrás
                double u = (c.t * 5 + k * 0.618) % 1, a = 0.7 + 1.2 * AuraPainter.rnd(k, c.beat), side = AuraPainter.rnd(k, 5) - 0.5;
                double[] from = add(add(base, xy[1], 0.36 * near), way, 0.1 * near), fly = norm(add(add(scaled(way, -Math.cos(a)), xy[1], Math.sin(a)), xy[0], side));
                double[] q = add(add(from, fly, (0.15 + 0.95 * u) * near), new double[] {0, -1, 0}, 0.6 * u * u * near);
                streak(s, q, add(q, fly, -0.24 * near), 0.030 * near, k % 3 == 0 ? 0xFFFFFF : k % 3 == 1 ? 0xFFD27A : c.pale(), 1 - u);
            }
        }
        if (c.t < LEAVE) return;
        // La mano: sale, se abre, agarra y vuelve.
        double size = (1.15 + 0.95 * out) * (1 - 0.45 * back) * (1 - (1 - near) * (1 - Math.min(1, out * 1.5)) - (1 - near) * back * 0.8);
        double[] grip = add(end, way, -c.wide - 0.30), at = held < 0 ? lerp(hand, grip, out) : over > 0 ? lerp(grip, add(hand, way, 0.2), back) : grip;
        double gone = span(over, DOCK, DOCK + 0.20);
        if (held > 0 && over < 0) at = add(at, xy[1], 0.03 * Math.sin(c.t * 70));
        double spread = held < 0 ? 0.15 + 0.75 * smooth(out * 1.3) : -0.62 - 0.30 * Math.exp(-held * 20) + 0.7 * back, roll = held < 0 ? (1 - out) * -5 : 0;
        if (gone < 1) hand(s, facing(at, way, roll), size * (1 - gone), spread, tint, shine);
        // El cable: suelto al salir, un latigazo al agarrar y tenso después.
        double[] from = add(hand, way, c.mine ? 0.10 : 0.22), tail = add(at, way, -0.36 * size);
        double far = length(sub(tail, from));
        if (far > 0.25 && dot(sub(tail, from), way) > 0 && gone < 1) {
            double whip = held < 0 ? 0.10 * out : 0.34 * Math.exp(-held * 9), thick = 0.88;
            double[][] path = rope(from, tail, held < 0 ? 0.18 * out : 0.30 * Math.exp(-held * 12), whip, c.t, 26);
            java.util.List<double[][]> all = steps(path, 8 * PX * thick);
            for (int i = 0; i < all.size(); i++) {
                double[] p = all.get(i)[0], d = all.get(i)[1];
                double dist = length(sub(p, from)), k = c.mine ? Math.min(1, 0.40 + 0.30 * dist) : 1;
                if (length(d) == 0) d = way;
                // Al recogerse, los empalmes corren hacia la muñeca.
                boolean ring = Math.floorMod(i - (int) Math.floor(held > 0 ? held * 22 : 0), 7) == 3;
                double[] m = mul(facing(p, d, i * 1.0472 + spin * 0.35), scale(PX * thick * k));
                s.bone(MODEL, "cord", m, tint, shine, 0.55);
                if (ring) s.bone(MODEL, "ring", m, tint, shine, 0.9);
            }
            for (int k = 0; k < 4 && held > 0.05 && over < 0; k++) { // el tirón, que se ve venir por el cable
                double u = (held * 2.6 + k * 0.25) % 1;
                double[] p = lerp(tail, from, u);
                double r = (0.62 - 0.30 * u) * (c.mine ? Math.min(1, length(sub(p, from)) * 0.35) : 1);
                if (far > 1.6) ringed(s, c, p, xy, r, 0.8 * Math.sin(Math.PI * u));
            }
        }
        if (out < 1) { trail(s, c, from, at, 0.42 * Math.min(1, near + out * 0.5), 0.9F); return; }
        clank(s, c, end, way, xy, held);
        if (c.target != null) drag(s, c, held, over);
        if (over > 0) {
            if (!c.mine) flash(s, c, add(hand, way, 0.25), 0.9, 0.3, 9, over - DOCK * 0.7);
            for (int k = 0; k < 9; k++) { // y suelta el vapor
                double u = span(over, DOCK * 0.6 + 0.03 * k, DOCK + 0.42 + 0.03 * k), a = k * 2.399;
                if (u > 0 && u < 1) puff(s, add(add(add(hand, xy[0], (0.12 + 0.55 * u) * Math.cos(a) * near), xy[1], ((0.12 + 0.35 * u) * Math.sin(a) + 0.5 * u) * near), way, 0.05), (0.13 + 0.22 * u) * near, 0xEDF1F4, k, (int) (u * FxPainter.PUFF_LIFE), 0.3);
            }
        }
    }

    /** La mano, con los dedos abiertos o cerrados. {@code spread}: en radianes, hacia fuera. */
    private static void hand(Stage s, double[] at, double size, double spread, int tint, int shine) {
        double[] m = mul(at, scale(PX * size));
        java.util.Map<String, float[]> bones = s.bones(MODEL);
        s.bone(MODEL, "palm", m, tint, shine, 0.8);
        for (int k = 1; k <= 4; k++) {
            float[] p = bones.get("finger_" + k), q = bones.get("claw_" + k);
            double up = k == 4 ? -1 : 1, fan = k == 4 ? 0 : (k - 2) * -0.30 * Math.max(0, spread);
            double[] f = mul(m, mul(move(p[0], p[1] - 16, p[2]), turn(up * spread * 0.8, fan, 0)));
            s.bone(MODEL, "finger_" + k, f, tint, shine, 0.6);
            s.bone(MODEL, "claw_" + k, mul(f, mul(move(q[0] - p[0], q[1] - p[1], q[2] - p[2]), turn(up * (spread * 0.9 - 0.25), 0, 0))), tint, shine, 0.6);
        }
    }

    /** Un aro de luz atravesado en el cable. */
    private static void ringed(Stage s, Cast c, double[] mid, double[][] xy, double r, double alpha) {
        for (int k = 0; k < 14; k++) {
            double a = k * 6.2832 / 14, b = (k + 1) * 6.2832 / 14;
            double[] p = add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a)), q = add(scaled(xy[0], Math.cos(b)), xy[1], Math.sin(b));
            s.glow(new double[][] {add(mid, p, r), add(mid, q, r), add(mid, q, r * 0.80), add(mid, p, r * 0.80)}, plain(k % 2 == 0 ? c.pale() : c.vivid()), 0xFFFFFF, alpha);
        }
    }

    /** El golpe de hierro al agarrar. */
    private static void clank(Stage s, Cast c, double[] end, double[] way, double[][] xy, double t) {
        double[] face = add(end, way, -c.wide - 0.1);
        flash(s, c, face, 1.6, 0.4, 2, t);
        if (t < 0.5) for (int k = 0; k < 2; k++) wave(s, c, add(face, way, -0.2 - 0.4 * k), scaled(xy[0], 1.7 - 0.5 * k), scaled(xy[1], 1.7 - 0.5 * k), t - 0.05 * k, 0.9);
        for (int k = 0; k < 18; k++) {
            double u = t / (0.30 + 0.25 * AuraPainter.rnd(k, 1)), a = k * 2.399, open = 0.6 + 1.1 * AuraPainter.rnd(k, 2);
            if (u >= 1) continue;
            double[] fly = norm(add(add(scaled(way, -1), xy[0], open * Math.cos(a)), xy[1], open * Math.sin(a) + 0.3)), p = add(add(face, fly, 0.25 + 2.3 * u), new double[] {0, -1, 0}, 1.4 * u * u);
            streak(s, p, add(p, fly, -0.40 * (1 - u)), 0.05 * (1 - u) + 0.015, k % 3 == 0 ? 0xFFFFFF : k % 3 == 1 ? 0xFFD27A : c.pale(), 1 - u * u);
        }
    }

    /** Lo que deja quien va a rastras, sea quien sea: un surco, terrones y el aire peinado. */
    private static void drag(Stage s, Cast c, double held, double over) {
        double[] was = c.struck, now = c.target;
        double mine = Math.hypot(c.feet[0], c.feet[2]), his = Math.hypot(now[0] - was[0], now[2] - was[2]);
        if (mine > his) { was = new double[3]; now = c.feet; }
        double far = Math.max(mine, his), high = now[1] - s.floor(now[0], now[2]);
        if (far < 0.3) return;
        double[] way = norm(sub(new double[] {now[0], 0, now[2]}, new double[] {was[0], 0, was[2]})), side = {way[2], 0, -way[0]};
        double calm = over > 0 ? over : 0;
        for (int k = 0; k < Math.min(22, (int) (far * 4)); k++) {
            double d = (k + 0.5) / 4, ago = (far - d) / 20 + calm, x = was[0] + way[0] * d, z = was[2] + way[2] * d, lift = 2.4 + 2.2 * AuraPainter.rnd(k, 1), tilt = k % 2 == 0 ? 1 : -1;
            if (ago < 0 || ago > 0.6) continue;
            double low = s.floor(x, z);
            float[] f = fall((float) low + 0.1F, (float) lift, (float) low + 0.08F, (float) ago);
            double go = tilt * (0.22 + 1.3 * f[1]);
            s.bit(new double[] {x + side[0] * go, f[0], z + side[2] * go}, new double[] {f[1] * 9 * tilt, k, f[1] * 5}, (0.12 + 0.10 * AuraPainter.rnd(k, 2)) * (1 - span(ago, 0.35, 0.6)), k % 3 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
            if (k % 2 == 0) puff(s, new double[] {x + side[0] * go * 0.7, low + 0.18 + 0.5 * ago, z + side[2] * go * 0.7}, 0.20 + 0.45 * ago, 0xA8977F, k, (int) (ago / 0.6 * FxPainter.PUFF_LIFE));
        }
        if (over > 0) return;
        for (int k = 0; k < 10; k++) { // el aire
            double u = (held * 4 + k * 0.618) % 1, a = k * 2.399, r = 0.42 + 0.25 * AuraPainter.rnd(k, 3);
            double[] p = add(add(new double[] {now[0], now[1] + 0.95 + r * 1.5 * Math.sin(a), now[2]}, side, r * Math.cos(a)), way, 0.5 - 1.8 * u);
            streak(s, p, add(p, way, -0.9), 0.035, k % 2 == 0 ? 0xFFFFFF : c.pale(), 0.8 * (1 - u));
        }
    }
}
