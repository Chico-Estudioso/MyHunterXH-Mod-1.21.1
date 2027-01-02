package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Las Espinas de hueso. De la palma sale un espinazo que crece tramo a tramo hacia donde mira quien lo lanza, se abre en tres y va echando costillas: lo que queda es un costillar tumbado. Cada punta avanza justo lo que avanza de
 * verdad, así que si giras la cabeza, se tuerce. De abrigo, le salen de la espalda, los hombros y los brazos, y se disparan cuando le pegan. Y en la mano, los trozos acuden y se sueldan en una púa.
 */
public final class ThornsFx extends HatsuFx {

    static final String MODEL = "bone_thorns";
    private static final int COAT = 1;
    /** Lo que avanza en cada tic y lo que se abren las de los lados: como en el servidor (Thorns.Branch). */
    private static final double PACE = 1.5, SIDE = Math.toRadians(25), STAY = 0.45, FALL = 1.0;
    /** Lo que mide una púa del modelo, en píxeles. */
    private static final double LONG = 16;
    private static final double[] TICKS = {0, 0.05, 0.10, 0.15, 0.20, 0.25, 0.30, 0.35, 0.40};
    private static final int DUST = 0xE9DEC4;

    @Override public double ends(Cast c) { return c.mode == 0 ? c.lasts + STAY + FALL : c.mode == COAT ? c.lasts + 0.9 : 0.8; }
    @Override public boolean busy(Cast c) { return c.t < (c.mode == COAT ? 0.6 : c.mode == 0 ? c.lasts + 0.3 : 0.6); }
    @Override public double[] swings() { return TICKS; }
    @Override public boolean sleeves(Cast c) { return c.mode == COAT; }
    @Override public boolean owns() { return true; }
    @Override public boolean parries() { return true; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.mode == 0 && c.t < c.lasts + 0.1 ? 0.22 : c.mode == COAT && c.t < 0.2 ? 0.3 * (1 - c.t / 0.2) : 0; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.bone_block.break", 1.2F, 0.7F), new Cue(When.LOOSE, 0.10, "block.bone_block.place", 1.1F, 0.9F), new Cue(When.LOOSE, 0.20, "block.bone_block.place", 1.1F, 1.1F), new Cue(When.LOOSE, 0.30, "entity.skeleton.hurt", 0.9F, 0.6F));

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        if (c.t < 0) sprout(s, c);
        else if (c.mode == 0) grow(s, c);
        else if (c.mode == COAT) coat(s, c);
        else forge(s, c);
    }

    private static int bone(Cast c) { return AuraPainter.mix(0xF4EBD6, c.vivid(), 0.06F); }
    private static int tip(Cast c) { return AuraPainter.mix(0xFFF7E4, c.vivid(), 0.30F); }

    /** Cargando: púas que le asoman del antebrazo, cada vez más largas, y esquirlas que dan vueltas. */
    private static void sprout(Stage s, Cast c) {
        double[] hand = c.hand(s, 1);
        double near = c.mine ? 0.5 : 1;
        for (int k = 0; k < 9; k++) {
            double come = snap(span(c.charge, 0.08 * k, 0.08 * k + 0.25)), a = k * 2.4, shake = 0.03 * Math.sin(c.since * 50 + k * 3) * c.charge;
            if (come <= 0) continue;
            double[][] xy = sides(c.aim);
            double[] out = norm(add(add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a)), c.aim, 0.55)), at = add(add(hand, c.aim, (-0.35 + 0.05 * k) * near), out, 0.05 * near + shake);
            s.bone(MODEL, "pua", mul(facing(at, out, a), scale(PX * near * 0.75, PX * near * 0.75, PX * near * (0.3 + 0.7 * come))), bone(c), tip(c), 0.25 * c.charge);
        }
        for (int k = 0; k < 7; k++) {
            double a = k * 0.9 + c.since * (4 + 3 * c.charge), r = (0.55 - 0.15 * c.charge) * near;
            double[] p = add(hand, new double[] {Math.cos(a) * r, 0.18 * near * Math.sin(a * 2 + k), Math.sin(a) * r}, 1);
            s.bone(MODEL, "esquirla", mul(move(p), mul(turn(a * 2, a, 0), scale(PX * near * 0.8 * c.charge))), bone(c), tip(c), 0.2);
        }
    }

    /** Por dónde ha ido cada punta hasta ahora, tic a tic, siguiendo la mirada de entonces; donde hay pared, se para. */
    static double[][] path(Stage s, Cast c, int arm) {
        List<double[]> out = new java.util.ArrayList<>();
        double grown = Math.min(c.t, c.lasts) * 20, far = 0;
        double[] at = {c.swings[0][0], c.swings[0][1] + 1.17, c.swings[0][2]};
        out.add(at);
        for (int k = 0; k < TICKS.length && k < grown && far < c.reach - 0.01; k++) {
            double step = Math.min(PACE, c.reach - far);
            double[] w = c.swings[k], way = way(turn(-w[4], w[3] + (arm - 1) * SIDE, 0), new double[] {0, 0, 1}), to = add(at, way, step * Math.min(1, grown - k)), end = s.stop(at, to);
            out.add(end);
            if (length(sub(end, to)) > 0.02) break;
            at = to;
            far += step;
        }
        out.set(0, c.mine ? add(c.feet, new double[] {0, 0.95, 0}, 1) : c.hand(s, 1)); // sale de la palma, y en medio bloque ya va por donde va de verdad
        return curve(out, 3);
    }

    /** Un camino más suave por los mismos puntos. */
    private static double[][] curve(List<double[]> p, int parts) {
        if (p.size() < 3) return p.toArray(double[][]::new);
        double[][] out = new double[(p.size() - 1) * parts + 1][];
        for (int i = 0; i + 1 < p.size(); i++) {
            double[] a = p.get(i), b = p.get(i + 1), ta = scaled(sub(b, p.get(Math.max(0, i - 1))), 1 / 6.0), tb = scaled(sub(p.get(Math.min(p.size() - 1, i + 2)), a), 1 / 6.0);
            for (int j = 0; j < parts; j++) out[i * parts + j] = bend(a, add(a, ta, 1), add(b, tb, -1), b, j / (double) parts);
        }
        out[out.length - 1] = p.get(p.size() - 1);
        return out;
    }

    /** El costillar: crece, cruje y se queda; luego se viene abajo, de las puntas a la mano. */
    private static void grow(Stage s, Cast c) {
        double fall = c.t - c.lasts - STAY, rattle = c.t > c.lasts ? 0.05 * Math.exp(-(c.t - c.lasts) * 9) * Math.sin(c.t * 90) : 0;
        for (int arm : new int[] {1, 0, 2}) {
            double[][] path = path(s, c, arm);
            int n = path.length - 1;
            if (n < 1) continue;
            boolean middle = arm == 1;
            double big = middle ? 1.25 : 1.05;
            java.util.function.DoubleUnaryOperator wide = u -> big * (0.55 + 0.55 * Math.min(1, u * 3)) * (1 - 0.35 * u);
            for (int i = middle ? 0 : 1; i < n; i++) { // las de los lados nacen de la de en medio
                double u = (i + 0.5) / n, w = wide.applyAsDouble(u) * (c.mine ? clamp(0.35 + i * 0.16) : 1), gone = span(fall, 0.35 * (1 - u), 0.35 * (1 - u) + 0.05);
                double[] d = sub(path[i + 1], path[i]), mid = add(lerp(path[i], path[i + 1], 0.5), new double[] {0, 1, 0}, rattle * (i % 2 == 0 ? 1 : -1));
                double l = length(d);
                if (l < 0.02) continue;
                if (gone > 0) { // el tramo, suelto: cae, rebota y se deshace
                    float ago = (float) (fall - 0.35 * (1 - u));
                    float[] speed = {(AuraPainter.rnd(c.seed + i + arm * 40, 1) - 0.5F) * 2.2F, 1.4F * AuraPainter.rnd(c.seed + i + arm * 40, 2), (AuraPainter.rnd(c.seed + i + arm * 40, 3) - 0.5F) * 2.2F};
                    float left = (float) (1 - span(ago, 0.30, 0.62));
                    if (ago < 0.9 && i % 2 == 0) shard(s, c, MODEL, "tramo", mid, speed, 0.72 * w, ago, left, bone(c), tip(c));
                    if (ago < 0.9 && i % 2 == 1) shard(s, c, MODEL, "esquirla", mid, speed, 1.3 * w, ago, left, bone(c), tip(c));
                    continue;
                }
                double born = span(c.t, 0, 0.001) * (1 - Math.exp(-Math.max(0, Math.min(c.t, c.lasts) * 20 - i / 3.0) * 1.6));
                double[] at = facing(mid, d, 0);
                s.bone(MODEL, "tramo", mul(at, scale(PX * w, PX * w, l * 1.12 / 12)), bone(c), tip(c), 0.35 * Math.exp(-Math.max(0, c.t - c.lasts) * 5));
                boolean ribs = c.mine ? i > 5 : i > 1;
                if (ribs && (i % 2 == 0 || middle)) for (int side = 0; side < 2; side++) { // las costillas se abren al nacer
                    double open = snap(born * 1.1), x = side == 0 ? -1 : 1, size = PX * w * (middle ? 1.20 : 0.85) * (0.25 + 0.75 * open) * (1.15 - 0.45 * u);
                    s.bone(MODEL, "costilla_" + (side + 1), mul(at, mul(turn(0.15 * (i % 3 - 1), x * 1.1 * (1 - open), 0), scale(size))), bone(c), tip(c), 0.20);
                }
            }
            if (fall < 0.02) {
                double[] end = path[n], d = sub(end, path[n - 1]);
                double size = PX * big * 0.95 * (c.mine && n < 4 ? 0.6 : 1);
                s.bone(MODEL, "punta", mul(facing(add(end, norm(d), -0.15), d, 0), scale(size)), bone(c), tip(c), 0.6 * Math.exp(-Math.max(0, c.t - c.lasts) * 4));
                if (c.t < c.lasts) { trail(s, c, path[Math.max(0, n - 4)], end, 0.30, 0.5F); }
                if (c.t < c.lasts + 0.35) for (int k = c.mine ? 1 : 0; k < 3; k++) { double old = span(c.t, c.lasts * k / 3, c.lasts * k / 3 + 0.35); puff(s, add(path[n * (k + 1) / 4], new double[] {0, 0.15 - 0.3 * old, 0}, 1), 0.16 + 0.10 * old, DUST, k + arm * 5, (int) (old * FxPainter.PUFF_LIFE)); }
            }
        }
        if (c.t > c.lasts) flash(s, c, lastOf(path(s, c, 1)), 0.8, 0.2, 9, c.t - c.lasts);
        for (int k = 0; k < c.bites.length; k++) crown(s, c, c.bites[k], k, fall);
    }

    /** A quien ha cogido de paso: le brota alrededor una corona de púas que se cierra sobre él, y se queda hasta que se viene abajo todo. */
    private static void crown(Stage s, Cast c, double[] b, int key, double fall) {
        double ago = c.t - b[3], left = 1 - span(fall, 0.05, 0.25);
        if (ago < 0) return;
        double[] at = {b[0], b[1], b[2]}, way = norm(new double[] {at[0] - c.feet[0], 0, at[2] - c.feet[2]});
        double[][] face = sides(way);
        flash(s, c, add(at, way, -0.35), 0.9, 0.2, 60 + key, ago);
        if (left > 0) for (int k = 0; k < 8; k++) {
            double a = k * 0.7854 + 0.3 * key, come = snap(span(ago, 0.012 * k, 0.012 * k + 0.10)), r = 1.05 - 0.15 * (k % 2);
            if (come <= 0) continue;
            double[] out = add(scaled(face[0], Math.cos(a)), face[1], Math.sin(a) * 0.9), foot = add(add(at, out, r), way, -0.30), in = norm(add(scaled(out, -1), way, 0.35));
            s.bone(MODEL, "pua", mul(facing(foot, in, a), scale(PX * 0.95, PX * 0.95, PX * 0.95 * come * left)), bone(c), tip(c), 0.15 + 0.7 * Math.exp(-ago * 7));
        }
        chipped(s, c, at, way, key, ago);
    }

    /** Las esquirlas que saltan de un pinchazo. */
    private static void chipped(Stage s, Cast c, double[] at, double[] way, int key, double ago) {
        float left = (float) (1 - span(ago, 0.25, 0.60));
        if (left <= 0) return;
        for (int k = 0; k < 7; k++) {
            float a = 6.2832F * AuraPainter.rnd(c.seed + key * 11 + k, 41), up = 1.2F + 1.6F * AuraPainter.rnd(c.seed + key * 11 + k, 42);
            shard(s, c, MODEL, "esquirla", at, new float[] {(float) (-way[0] * 1.2 + Math.cos(a) * 1.5), up, (float) (-way[2] * 1.2 + Math.sin(a) * 1.5)}, 0.9, (float) ago, left, bone(c), tip(c));
        }
    }

    /** Del abrigo a quien se ha pinchado: una púa larga que sale de golpe, lo toca y vuelve. */
    private static void lunge(Stage s, Cast c, double[] b, int key) {
        double ago = c.t - b[3], go = ago < 0 ? 0 : ago < 0.05 ? ago / 0.05 : 1 - span(ago, 0.16, 0.40);
        if (ago < 0) return;
        double[] at = {b[0], b[1], b[2]}, root = add(c.feet, new double[] {0, c.mine ? 0.75 : 1.05, 0}, 1), way = norm(sub(at, root));
        double far = length(sub(at, root)), from = c.mine ? 0.9 : 0.20;
        double[][] face = sides(way);
        if (go > 0) for (int k = 0; k < 3; k++) { // la de en medio llega; las otras dos la acompañan
            double a = k * 2.0944 + key, l = Math.max(0.1, (far - from) * (k == 0 ? 1.02 : 0.68)) * go, w = PX * (k == 0 ? 1.5 : 1.05);
            double[] foot = add(add(add(root, way, from), face[0], k == 0 ? 0 : 0.16 * Math.cos(a)), face[1], k == 0 ? 0 : 0.16 * Math.sin(a));
            s.bone(MODEL, "pua", mul(facing(foot, k == 0 ? way : norm(add(add(way, face[0], 0.14 * Math.cos(a)), face[1], 0.14 * Math.sin(a))), a), scale(w, w, l / LONG)), bone(c), tip(c), 0.2 + 0.6 * Math.exp(-ago * 8));
        }
        flash(s, c, add(at, way, -0.3), c.mine ? 0.45 : 0.75, 0.2, 80 + key, ago - 0.04);
        chipped(s, c, add(at, way, -0.3), way, key + 20, ago - 0.04);
    }

    private static double[] lastOf(double[][] path) { return path[path.length - 1]; }

    /** Las púas del abrigo: en qué pieza del cuerpo, dónde en sus píxeles, hacia dónde y lo largas que son. En esa pieza, abajo es +y y la espalda, +z. */
    private static final double[][] COATED = {
            {1, 0, 1.5, 2, 0, -0.9, 1, 1.25}, {1, 0, 5, 2, 0, -0.35, 1, 1.45}, {1, 0, 8.5, 2, 0, 0.1, 1, 1.15}, {1, -3, 3, 2, -0.7, -0.5, 1, 1.0}, {1, 3, 3, 2, 0.7, -0.5, 1, 1.0}, {1, -3, 7, 2, -0.8, 0, 1, 0.85}, {1, 3, 7, 2, 0.8, 0, 1, 0.85},
            {2, -2.5, -1.5, 0, -0.9, -1, 0.3, 1.1}, {2, -3, 2, 0, -1, -0.35, 0.4, 0.8}, {2, -2.5, 6, 1.5, -0.7, 0.1, 1, 0.65}, {3, 2.5, -1.5, 0, 0.9, -1, 0.3, 1.1}, {3, 3, 2, 0, 1, -0.35, 0.4, 0.8}, {3, 2.5, 6, 1.5, 0.7, 0.1, 1, 0.65},
            {4, -2, 4, 0, -1, 0.1, 0.5, 0.6}, {5, 2, 4, 0, 1, 0.1, 0.5, 0.6}};

    /** De abrigo: salen de golpe, se quedan, se mueven al respirar y se disparan cuando le pegan. */
    private static void coat(Stage s, Cast c) {
        double come = snap(span(c.t, 0.02, 0.16)), end = c.t - c.lasts, burst = Math.max(Math.exp(-Math.max(0, c.t - 0.06) * 6) * (c.t > 0.02 ? 1 : 0), c.hurt < 0 ? 0 : Math.exp(-c.hurt * 7));
        if (end > 0) { loose(s, c, end); return; }
        for (int k = 0; k < COATED.length; k++) {
            double[] d = COATED[k];
            if (c.mine && d[0] != 1 || c.mine) continue;
            spike(s, c, mul(c.body[(int) d[0]], move(d[1], d[2], d[3])), new double[] {d[4], d[5], d[6]}, d[7], k, come, burst);
        }
        if (!c.mine) for (int k = 0; k < 4; k++) { // el espinazo, por encima de la ropa
            double[] m = mul(c.body[1], move(0, 1 + 3 * k, 2.4));
            s.bone(MODEL, "tramo", mul(m, mul(turn(Math.PI / 2, 0, 0), scale(0.62 * come, 0.55 * come, 0.30))), bone(c), tip(c), 0.15 + 0.4 * burst);
        }
        for (int k = 0; k < c.bites.length; k++) lunge(s, c, c.bites[k], k);
        double ago = c.t - 0.04;
        if (ago >= 0 && ago < 0.5) { // hasta donde pincha de verdad
            double u = span(ago, 0, 0.16), left = 1 - span(ago, 0.10, 0.42);
            for (int k = 0; k < 22; k++) {
                double a = k * 2.4 + 0.3, b = -0.25 + 0.75 * AuraPainter.rnd(c.seed + k, 7), r = c.reach * (0.72 + 0.28 * AuraPainter.rnd(c.seed + k, 8)) * u;
                double[] out = norm(new double[] {Math.sin(a), b, Math.cos(a)}), mid = add(c.feet, new double[] {0, 1.05, 0}, 1);
                if (c.mine && Math.abs(out[1]) < 0.3 && dot(out, s.ahead()) > 0.55) continue;
                streak(s, add(mid, out, 0.45), add(mid, out, 0.45 + r), 0.045 * left, k % 3 == 0 ? c.pale() : 0xFFF7E4, 0.9 * left);
            }
            wave(s, c, new double[] {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]}, c.reach, ago);
        }
        if (c.t < 0.5) ring(s, c.feet, 9, 0.5, 1.0, 0.24, DUST, 3, c.t / 0.5);
    }

    private static void spike(Stage s, Cast c, double[] m, double[] out, double big, int k, double come, double burst) {
        double breath = 1 + 0.06 * Math.sin(c.t * 2.6 + k), far = come * breath * (1 + 0.75 * burst), lean = 0.06 * Math.sin(c.t * 3.1 + k * 2);
        s.bone(MODEL, "pua", mul(m, mul(facing(new double[] {0, 0, 0}, add(out, new double[] {lean, lean, 0}, 1), k * 1.3), scale(0.72 * big * come, 0.72 * big * come, 0.82 * big * far))), bone(c), tip(c), 0.12 + 0.6 * burst);
    }

    /** En primera persona, las del antebrazo. */
    @Override public void sleeve(Stage s, Cast c, int arm, double[] m) {
        if (c.mode != COAT || c.t > c.lasts) return;
        double come = snap(span(c.t, 0.02, 0.16)), burst = Math.max(c.t > 0.02 ? Math.exp(-(c.t - 0.06) * 6) : 0, c.hurt < 0 ? 0 : Math.exp(-c.hurt * 7));
        double x = arm == 2 ? -1 : 1;
        for (int k = 0; k < 4; k++) spike(s, c, mul(m, move(x * (2 - (k % 2)), 3.5 + 1.6 * k, k % 2 == 0 ? 1.0 : -1.6)), new double[] {x * 0.9, -0.55, k % 2 == 0 ? 0.6 : -0.8}, 0.55, k, come, 0.6 * burst);
    }

    /** Se le caen: saltan todas hacia fuera. */
    private static void loose(Stage s, Cast c, double end) {
        for (int k = 0; k < COATED.length; k++) {
            double[] d = COATED[k], from = at(c.body[(int) d[0]], new double[] {d[1] * 1.6, d[2], d[3] * 1.8}), out = norm(way(c.body[(int) d[0]], new double[] {d[4], d[5], d[6]}));
            shard(s, c, MODEL, k % 3 == 2 ? "esquirla" : "pua", from, new float[] {(float) (out[0] * 2.6), (float) (1.6 + out[1] * 2), (float) (out[2] * 2.6)}, 0.75 * d[7], (float) end, (float) (1 - span(end, 0.40, 0.85)), bone(c), tip(c));
        }
    }

    /** A la mano: las esquirlas acuden, se sueldan de la empuñadura a la punta y un brillo la recorre. */
    private static void forge(Stage s, Cast c) {
        double[] hand = c.hand(s, 1), up = norm(add(c.aim, new double[] {0, 1, 0}, 1.1));
        double near = c.mine ? 0.55 : 1, left = 1 - span(c.t, 0.55, 0.8);
        for (int k = 0; k < 14; k++) {
            double go = smooth(span(c.t, 0.02 * k, 0.02 * k + 0.20)), a = k * 2.4 + 5 * go, r = (1 - go) * 1.1 * near;
            if (go <= 0 || go >= 1) continue;
            double[] p = add(add(hand, up, 0.08 * k * near * go), new double[] {Math.cos(a) * r, 0.5 * near * (1 - go) * Math.sin(k * 3), Math.sin(a) * r}, 1);
            s.bone(MODEL, "esquirla", mul(move(p), mul(turn(a, a * 2, 0), scale(PX * near))), bone(c), tip(c), 0.5);
        }
        double tall = smooth(span(c.t, 0.10, 0.46));
        if (tall > 0) {
            double[][] path = {add(hand, up, -0.20 * near), add(hand, up, 0.15 * near), add(hand, up, 0.50 * near), add(hand, up, 0.85 * near)};
            grown(s, MODEL, "tramo", 12, upto(path, tall), u -> (0.62 - 0.30 * u) * near * (0.4 + 0.6 * left), 0.5, bone(c), tip(c), 0.5 * left);
            double[] tip = add(hand, up, (-0.20 + 1.05 * tall) * near);
            s.bone(MODEL, "punta", mul(facing(tip, up, 0), scale(PX * 0.62 * near * (0.4 + 0.6 * left))), bone(c), tip(c), 0.3 + 0.7 * left);
        }
        if (c.t > 0.46) { flash(s, c, add(hand, up, 0.9 * near), 0.55 * near, 0.1, 4, c.t - 0.46); flecks(s, c, add(hand, up, 0.5 * near), 5, 30, (float) left, 1); }
    }
}
