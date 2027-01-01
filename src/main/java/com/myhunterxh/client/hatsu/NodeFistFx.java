package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Puño de nodos. Una mano abierta con un punto de luz en la palma se posa en el pecho sin empujar. El punto entra y se apaga. Un momento de nada, y la mano le sale por la espalda: hecha de agujas de luz, grande,
 * con las ondas abriéndose detrás. Si ha dado en un nodo, seis pétalos se cierran sobre él, y sale otra, mayor.
 */
public final class NodeFistFx extends HatsuFx {

    static final String MODEL = "node_fist";
    /** Cuándo se posa, cuándo se apaga el punto, cuándo sale por detrás, cuándo se cierran los pétalos y cuándo sale la segunda. */
    static final double TOUCH = 0.07, OFF = 0.20, OUT = 0.32, LOCK = 0.50, MORE = 0.56, GONE = 1.5;

    @Override public double ends(Cast c) { return GONE; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public double shock(Cast c) { return Math.max(c.t < OUT ? 0 : 0.40 * Math.max(0, 1 - (c.t - OUT) / 0.3), c.mode == 0 || c.t < MORE ? 0 : 0.65 * Math.max(0, 1 - (c.t - MORE) / 0.4)); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.player.attack.weak", 0.9F, 1.4F), new Cue(When.HIT, TOUCH, "block.amethyst_block.hit", 1.0F, 0.6F), new Cue(When.HIT, OUT, "entity.warden.sonic_boom", 0.45F, 1.8F), new Cue(When.HIT, OUT, "entity.player.attack.knockback", 1.0F, 0.6F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, c.t < 0.4 ? 0.24 : 0)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > GONE) return;
        double[] hand = c.hand(s, 1);
        if (c.struck == null || c.wall) { // al aire: la palma sale, no encuentra nada y se deshace
            double gone = span(c.t, 0.16, 0.42);
            double[] at = add(hand, c.aim, 0.4 + 2.2 * smooth(c.t / 0.16));
            if (gone < 1) palm(s, mul(facing(at, c.aim, 0), scale(PX * 1.1 * (1 - gone))), 0.4, 1, tint(c), c.pale(), 0.8);
            if (gone > 0) flecks(s, c, at, 7, 5, (float) (1 - gone), 1);
            return;
        }
        double[] chest = c.chest(), way = norm(sub(chest, c.mine ? s.eye() : new double[] {hand[0], chest[1], hand[2]}));
        double[][] xy = sides(way);
        double[] skin = add(chest, way, -c.wide - 0.14);
        palmIn(s, c, hand, skin, way);
        if (c.t >= TOUCH && c.t < 0.4) { // se posa: un aro fino y quieto, sin empujar
            double u = span(c.t, TOUCH, 0.4);
            round(s, c, add(skin, way, -0.05), xy, 0.30 + 0.30 * smooth(u), 0.018, 0.9 * (1 - u));
        }
        out(s, c, add(chest, way, c.wide + 0.05), way, xy, c.t - OUT, 1, c.mode > 0 ? 1 - span(c.t, MORE - 0.06, MORE + 0.06) : 1); // si viene otra, le deja el sitio
        if (c.mode > 0) locked(s, c, skin, chest, way, xy);
    }

    private static int tint(Cast c) { return AuraPainter.mix(0xFFFFFF, c.vivid(), 0.30F); }

    /** La palma: de la mano al pecho; posada, el punto se hunde y ella se apaga con él. */
    private static void palmIn(Stage s, Cast c, double[] hand, double[] skin, double[] way) {
        double go = span(c.t, 0, TOUCH), gone = span(c.t, OFF + 0.02, OUT + 0.02);
        if (gone >= 1) return;
        double size = (0.55 + 0.45 * go) * (1 - 0.15 * gone) * (c.mine ? 0.8 : 1), light = 1 - span(c.t, 0.10, OFF);
        double[] m = mul(facing(lerp(add(hand, way, 0.2), skin, go * (2 - go)), way, 0), scale(PX * size));
        palm(s, m, go < 1 ? 0.10 : 0.55, 1 - gone, tint(c), c.pale(), 0.45 + 0.4 * light);
        double dot = light * (1 + 0.25 * Math.sin(c.t * 60));
        if (dot > 0.05) s.bone(MODEL, "punto", mul(m, mul(move(0, 0, -1.4 - 2.5 * span(c.t, 0.10, OFF)), scale(dot))), 0xFFFFFF, 0xFFFFFF, 1);
        if (go < 1) trail(s, c, hand, at(m, new double[] {0, 0, 2}), 0.30 * size, 0.8F);
    }

    /** Una mano abierta. {@code spread}: lo que separa los dedos; {@code left}: lo que le queda, de 1 a 0. */
    static void palm(Stage s, double[] m, double spread, double left, int tint, int shine, double glow) {
        if (left <= 0.03) return;
        for (var e : s.bones(MODEL).entrySet()) {
            String bone = e.getKey();
            if (bone.equals("punto") || bone.equals("petalo") || bone.equals("root")) continue;
            float[] p = e.getValue();
            int k = number(bone);
            double open = k > 0 ? (2.5 - k) * -0.16 * spread : bone.equals("pulgar") ? 0.35 * spread : 0;
            s.bone(MODEL, bone, mul(mul(m, move(p[0], p[1], p[2])), mul(turn(0, 0, open), scale(0.35 + 0.65 * left))), tint, shine, glow);
        }
    }

    /** Los puntos por los que se reconoce una mano: la palma y los cinco dedos, en palmos. */
    private static final double[][] HAND = hand();
    private static double[][] hand() {
        java.util.List<double[]> out = new java.util.ArrayList<>();
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) out.add(new double[] {-0.33 + 0.22 * i, -0.36 + 0.22 * j});
        double[][] f = {{0.36, 0.42, 0.10, 0.20, 3}, {0.13, 0.48, 0.03, 0.22, 4}, {-0.11, 0.47, -0.04, 0.22, 4}, {-0.34, 0.38, -0.12, 0.19, 3}, {0.52, -0.22, 0.15, 0.15, 3}};
        for (double[] d : f) for (int n = 0; n < d[4]; n++) out.add(new double[] {d[0] + d[2] * n, d[1] + d[3] * n});
        return out.toArray(new double[0][]);
    }

    /** Lo que sale por la espalda: la mano de agujas y los aros que se abren. {@code big}: 1 la primera. */
    private static void out(Stage s, Cast c, double[] back, double[] way, double[][] xy, double ago, double big, double stays) {
        if (ago < 0 || ago > 0.9) return;
        double go = 1 - Math.pow(1 - span(ago, 0, 0.26), 3), left = (1 - span(ago, 0.34, 0.80)) * stays, near = c.mine ? 0.8 : 1;
        flash(s, c, add(back, way, 0.1), 1.15 * big, 0.2, 17 + (int) (big * 10), ago);
        for (int k = 0; k < 6; k++) {
            double born = span(ago, 0.025 * k, 0.025 * k + 0.35), r = (0.25 + 0.24 * k) * big * (0.4 + 0.6 * smooth(born * 2)), thin = 0.030 - 0.002 * k;
            if (born > 0 && born < 1) round(s, c, add(back, way, (0.15 + 0.38 * k) * big * (0.5 + 0.5 * go)), xy, r, thin * big, (1 - born) * 0.95);
        }
        if (left <= 0) return;
        double size = (0.75 + 0.75 * go) * big * near;
        double[] mid = add(back, way, (0.3 + 1.6 * go) * big);
        for (int k = 0; k < HAND.length; k++) { // cada aguja, paralela: de frente es una mano; de lado, un haz
            double[] h = HAND[k], p = add(add(mid, xy[0], -h[0] * size), xy[1], h[1] * size);
            double l = (0.55 + 0.5 * AuraPainter.rnd(c.seed + k, 3)) * big * (1 - 0.5 * span(ago, 0.2, 0.6));
            streak(s, p, add(p, way, -l), 0.045 * big * left, c.vivid(), 0.8 * left);
            streak(s, add(p, way, 0.10), add(p, way, -l * 0.6), 0.020 * big * left, 0xFFFFFF, left);
            s.sheet(add(p, way, 0.10), scaled(xy[0], 0.055 * big * left), scaled(xy[1], 0.055 * big * left), plain(k % 3 == 0 ? 0xFFFFFF : c.pale()), 0xFFFFFF, left);
        }
        // Una silueta tenue de la misma mano, para que se lea también de lejos.
        palm(s, mul(facing(add(add(mid, way, 0.02), xy[1], 0.02 * size), way, 0), scale(PX * 1.7 * size)), 0.5, left, tint(c), c.pale(), 0.85);
    }

    /** Un aro fino, de pie, en el plano que se diga. */
    static void round(Stage s, Cast c, double[] mid, double[][] xy, double r, double half, double alpha) {
        if (alpha <= 0.02) return;
        int n = Math.max(12, (int) (r * 16));
        for (int k = 0; k < n; k++) {
            double a = k * 6.2832 / n, b = (k + 1) * 6.2832 / n;
            double[] p = add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a)), q = add(scaled(xy[0], Math.cos(b)), xy[1], Math.sin(b));
            s.glow(new double[][] {add(mid, p, r + half), add(mid, q, r + half), add(mid, q, r - half), add(mid, p, r - half)}, plain(c.pale()), 0xFFFFFF, alpha);
        }
    }

    /** Ha dado en un nodo: se cierra como una flor, y por dentro se le ve el camino del aura, cortado. */
    private static void locked(Stage s, Cast c, double[] skin, double[] chest, double[] way, double[][] xy) {
        double come = span(c.t, OUT, LOCK), ago = c.t - LOCK, gone = span(c.t, 1.15, GONE);
        if (come <= 0) return;
        double shut = come < 1 ? come * come : 1, size = PX * 0.95 * (1 - gone) * snap(span(c.t, OUT, OUT + 0.10)) * (ago > 0 ? 1 - 0.12 * Math.exp(-ago * 14) : 1);
        int tint = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.45F);
        double[] m = facing(add(skin, way, -0.10), scaled(way, -1), ago > 0 ? 0.5 * (1 - Math.exp(-ago * 12)) : 0);
        for (int k = 0; k < 6; k++) { // abiertos miran hacia fuera; cerrados, hacia el centro
            double turn = k * Math.PI / 3;
            s.bone(MODEL, "petalo", mul(mul(mul(m, turn(0, 0, turn)), scale(size)), mul(move(0, 8.2, -0.25 * (k % 2)), turn(Math.PI + 2.1 * (1 - shut), 0, 0))), tint, c.pale(), 0.5 + 0.5 * Math.exp(-Math.max(0, ago) * 6));
        }
        flash(s, c, add(skin, way, -0.1), 0.8, 0.3, 51, ago);
        double lit = span(c.t, OUT, OUT + 0.15) * (1 - span(c.t, 0.85, 1.2));
        if (lit > 0) for (int k = 0; k < 9; k++) { // las venas de luz, que se apagan del nodo hacia fuera
            double a = k * 0.698 + 0.3, l = 0.55 + 0.35 * AuraPainter.rnd(c.seed + k, 1), from = span(ago, 0, 0.35) * l;
            double[] dir = add(scaled(xy[0], Math.cos(a) * 0.55), xy[1], Math.sin(a)), p = add(skin, dir, from), q = add(skin, dir, l), mid = add(lerp(p, q, 0.5), xy[0], 0.08 * (k % 2 == 0 ? 1 : -1));
            if (l - from > 0.05) thread(s, c, new double[][] {p, mid, q}, 0.018, lit);
        }
        out(s, c, add(chest, way, c.wide + 0.05), way, xy, c.t - MORE, 1.45, 1);
        if (ago > 0 && gone < 1) for (int k = 0; k < 3; k++) { // el aura que le quedaba, que se escapa en un hilo y se corta
            double u = span(ago, 0.05 * k, 0.55 + 0.05 * k), a = k * 2.1 + 5 * u;
            if (u <= 0 || u >= 1) continue;
            double[] p = add(add(skin, new double[] {0, 1.3 * u, 0}, 1), xy[0], 0.35 * Math.sin(a) * u), q = add(add(skin, new double[] {0, Math.max(0, 1.3 * u - 0.35), 0}, 1), xy[0], 0.35 * Math.sin(a - 0.8) * u);
            streak(s, p, q, 0.045 * (1 - u), c.pale(), 1 - u);
        }
    }
}
