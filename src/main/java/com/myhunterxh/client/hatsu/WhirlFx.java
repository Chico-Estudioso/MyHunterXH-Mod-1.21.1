package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Remolino. Gira sobre un pie y el aire gira con él: seis aspas en espiral, estrechas abajo, anchas a la altura del pecho y otra vez estrechas arriba, así que de lejos es una peonza más alta que una persona.
 * Medio segundo sí y medio no, empuja. Acaba en seco: todo se queda quieto un instante, las aspas salen despedidas por donde iban, y a quien giraba le queda una peonza pequeña dando tumbos encima de la cabeza.
 */
public final class WhirlFx extends HatsuFx {

    static final String MODEL = "aura_whirl";
    private static final int ARMS = 6, STEPS = 7, BAND = 26;
    /** Lo que tarda en coger velocidad, lo que se queda parado al acabar, lo que tardan las aspas en irse y lo que dura el mareo. */
    static final double SPIN = 0.34, STOP = 0.13, FLY = 0.55, DIZZY = 4.0, PUSH = 0.5;
    /** Lo que flota la peonza del mareo por encima de la cabeza: por encima del aura, que si no la tapa. */
    private static final double OVER = 0.52;
    /** Las vueltas que da un aspa de abajo arriba, y lo deprisa que gira todo, en radianes. */
    private static final double TWIST = 4.2, FAST = 13;

    @Override public double ends(Cast c) { return c.lasts + DIZZY + 0.35; }
    @Override public boolean follows() { return true; }
    @Override public boolean busy(Cast c) { return c.t < c.lasts + 1.6; }
    @Override public double hands() { return 3.3; }
    @Override public boolean parries() { return true; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) {
        double end = c.t - c.lasts - STOP;
        return end >= 0 ? 0.55 * Math.max(0, 1 - end / 0.4) : c.t > SPIN && c.t < c.lasts ? 0.16 * Math.max(0, 1 - (c.t % PUSH) / 0.2) : 0;
    }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.02, "entity.player.attack.sweep", 1.0F, 0.6F), new Cue(When.LOOSE, 0.15, "entity.breeze.charge", 1.2F, 0.8F), new Cue(When.LOOSE, 0.5, "entity.breeze.shoot", 1.0F, 0.8F),
            new Cue(When.LOOSE, 1.0, "entity.breeze.shoot", 1.0F, 0.9F), new Cue(When.LOOSE, 1.5, "entity.breeze.shoot", 1.0F, 1.0F), new Cue(When.LOOSE, 2.02, "entity.breeze.wind_burst", 1.3F, 0.7F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    /** Hasta dónde llega a esa altura, de 0 a 1 de lo alto: la silueta. */
    private static double wide(double u, double far) {
        return u < 0.60 ? 0.22 + (far - 0.22) * Math.pow(u / 0.60, 1.25) : u < 0.90 ? far - (far - 1.5) * Math.pow((u - 0.60) / 0.30, 1.5) : 1.5 - 1.1 * (u - 0.90) / 0.10;
    }

    /** Las vueltas que lleva, en radianes: coge velocidad, y al acabar se clava. */
    private static double turned(double t, double lasts) {
        double go = Math.min(t, lasts);
        return -FAST * (go < SPIN ? go * go / (2 * SPIN) : go - SPIN / 2);
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]};
        double far = Math.max(1.6, c.reach), high = 4.7, end = c.t - c.lasts, out = Math.max(0, end - STOP);
        if (out < FLY) {
            top(s, c, foot, far, high, out);
            if (end < 0) wind(s, c, foot, far, high);
        }
        for (int k = 0; k < c.bites.length; k++) parry(s, c, foot, c.bites[k], k);
        if (end > STOP) { // lo que empujaba sale todo de golpe
            wave(s, c, foot, far * 1.35, out);
            wave(s, c, foot, far * 0.8, out - 0.08);
            dust(s, c, foot, far * 1.2, 20, 0xC9D6DC, out, 0.7);
            for (int k = 0; k < 2; k++) { double go = (out - 0.07 * k) / 0.4; if (go > 0 && go < 1) hoop(s, c, add(foot, new double[] {0, 1.1, 0}, 1), 1 + (far * 1.25 - 1) * (1 - (1 - go) * (1 - go)), 0.07, 1 - go); }
            dizzy(s, c, foot, end - STOP);
        }
    }

    /** Un punto de un aspa. {@code v}: a qué altura, de 0 a 1. Devuelve el punto y hacia fuera. */
    private static double[][] spot(double[] foot, double far, double high, double v, double at, double big) {
        double a = at - TWIST * v, r = wide(v, far) * big;
        double[] o = {Math.sin(a), 0, Math.cos(a)};
        return new double[][] {{foot[0] + o[0] * r, foot[1] + 0.05 + high * v, foot[2] + o[2] * r}, o};
    }

    /** Las aspas: una cinta de viento cada una, que se ensancha con la panza, y por el filo de arriba, hojas que la van cortando. {@code out}: los segundos que lleva deshaciéndose. */
    private static void top(Stage s, Cast c, double[] foot, double far, double high, double out) {
        double come = span(c.t, 0.02, SPIN), turn = turned(c.t, c.lasts), left = 1 - smooth(out / FLY), pulse = c.t > SPIN && c.t < c.lasts ? Math.exp(-(c.t % PUSH) * 9) : 0, big = (0.35 + 0.65 * smooth(come)) * (1 + 0.06 * pulse);
        int pale = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.22F), deep = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.60F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.62F);
        for (int a = 0; a < ARMS; a++) {
            double at = a * 6.2832 / ARMS + turn, tall = smooth(come * 1.1);
            if (out <= 0) for (int k = 0; k < BAND; k++) { // la cinta: tres franjas, la de en medio blanca
                double v0 = k * tall / BAND, v1 = (k + 1) * tall / BAND, half = 0.07 + 0.30 * Math.sin(Math.PI * clamp(v0 * 0.94 + 0.03));
                double[][] p = spot(foot, far, high, v0, at, big), q = spot(foot, far, high, v1, at, big);
                if (c.mine && near(s, p[0])) continue;
                for (int j = 0; j < 3; j++) {
                    double lo = -1 + 2 * j / 3.0, hi = lo + 2 / 3.0;
                    s.glow(new double[][] {lift(p, hi * half), lift(q, hi * half), lift(q, lo * half), lift(p, lo * half)}, plain(j == 1 ? c.pale() : c.vivid()), 0xFFFFFF, (j == 1 ? 0.72 : 0.42) + 0.20 * pulse);
                }
            }
            for (int k = 0; k < STEPS; k++) {
                double v = (k + 0.5) / STEPS, on = snap(span(tall, v * 0.9, v * 0.9 + 0.1));
                if (on <= 0.02) continue;
                double[][] p = spot(foot, far, high, v, at, big), q = spot(foot, far, high, v + 0.02, at, big);
                double[] tangent = {-p[1][2], 0, p[1][0]}, along = norm(sub(q[0], p[0])), now = add(add(p[0], new double[] {0, 1, 0}, 0.24 * Math.sin(Math.PI * v)), scaled(tangent, -1), -out * (8 + 5 * AuraPainter.rnd(c.seed + a * 20 + k, 1)));
                now[1] += out * (1.5 - 2.5 * AuraPainter.rnd(c.seed + a * 20 + k, 2));
                if (c.mine && near(s, now)) continue;
                boolean thin = v < 0.30 || v > 0.86;
                double size = (0.70 + 0.45 * Math.sin(Math.PI * v)) * on * left * (1 + 0.12 * pulse);
                double[] face = norm(sub(p[1], scaled(along, dot(p[1], along))));
                s.bone(MODEL, thin ? "aspa_fina" : "aspa", mul(rim(now, face, along), scale(PX * size, PX * size * 0.85, PX * size * 1.15)), a % 2 == 0 ? pale : deep, shine, 0.55 + 0.35 * pulse);
            }
        }
    }

    private static double[] lift(double[][] p, double high) { return new double[] {p[0][0] - p[1][0] * high * 0.35, p[0][1] + high, p[0][2] - p[1][2] * high * 0.35}; }

    /** Por sus ojos, lo que se cruza con la mira no se dibuja. */
    private static boolean near(Stage s, double[] p) {
        double[] way = sub(p, s.eye());
        return length(way) < 0.9 || dot(norm(way), s.ahead()) > 0.84 && Math.abs(way[1]) < 1.15;
    }

    /** Lo que da vueltas con él: rayas de viento, aros que suben, hierba arrancada y el suelo marcado. */
    private static void wind(Stage s, Cast c, double[] foot, double far, double high) {
        double come = smooth(c.t / SPIN), ago = c.t - SPIN, turn = turned(c.t, c.lasts);
        spiral(s, c, foot[0], foot[2], far * 0.95, -turn / 6.2832, come, 0.55);
        if (ago > 0) { wave(s, c, foot, far, ago % PUSH); for (int k = 0; k < 3; k++) { // los aros, de abajo arriba, con la silueta de la peonza
            double u = ((c.t * 1.1 + k / 3.0) % 1);
            if (!c.mine || Math.abs(foot[1] + high * u - s.eye()[1]) > 0.6) hoop(s, c, add(foot, new double[] {0, 0.1 + high * u, 0}, 1), wide(u, far) * 1.03, 0.035, 0.75 * Math.sin(Math.PI * u) * come);
        } }
        for (int k = 0; k < 40; k++) { // rayas
            double u = AuraPainter.rnd(c.seed + k, 4), r = wide(u, far) * (0.72 + 0.34 * AuraPainter.rnd(c.seed + k, 5)), a = k * 2.4 + turn * (0.9 + 0.3 * AuraPainter.rnd(c.seed + k, 6)), b = a + 0.5;
            double[] p = {foot[0] + Math.sin(a) * r, foot[1] + 0.1 + high * u, foot[2] + Math.cos(a) * r}, q = {foot[0] + Math.sin(b) * r, p[1] - 0.10, foot[2] + Math.cos(b) * r};
            if (!c.mine || !near(s, p) && !near(s, q)) streak(s, p, q, 0.035, k % 3 == 0 ? 0xFFFFFF : c.pale(), 0.7 * come);
        }
        for (int k = 0; k < 22; k++) { // la hierba y la tierra que arranca, girando a ras de suelo y subiendo
            double born = 0.08 * k, old = c.t - born;
            if (old < 0) continue;
            double u = (old * 0.55) % 1 * 0.55, r = wide(u, far) * 1.02, a = k * 2.1 + turn * 0.8;
            double[] p = {foot[0] + Math.sin(a) * r, foot[1] + 0.15 + high * u, foot[2] + Math.cos(a) * r};
            if (!c.mine || !near(s, p)) s.bit(p, new double[] {c.t * 9 + k, k * 2, c.t * 7}, (0.10 + 0.13 * AuraPainter.rnd(c.seed + k, 8)) * Math.min(1, old * 5), k % 4 == 0 ? Stage.Bit.UNDER : Stage.Bit.TOP);
        }
        for (int k = 0; k < 10; k++) { // el polvo que escupe el pie
            double old = (c.t * 2.2 + k / 10.0) % 1, a = k * 0.628 + turn * 0.35, r = 0.5 + 1.5 * old;
            puff(s, new double[] {foot[0] + Math.sin(a) * r, foot[1] + 0.18 + 0.15 * old, foot[2] + Math.cos(a) * r}, 0.22 + 0.10 * old, 0xC9D6DC, k, (int) (old * FxPainter.PUFF_LIFE));
        }
    }

    /** Algo que venía y se va por otro lado: el aspa que lo coge, el golpe, y las rayas hacia donde lo manda, que es hacia fuera y girando con él (Whirl.turnAway). */
    private static void parry(Stage s, Cast c, double[] foot, double[] b, int key) {
        double ago = c.t - b[3], left = 1 - span(ago, 0.18, 0.55);
        if (ago < 0 || left <= 0) return;
        double[] at = {b[0], b[1], b[2]}, out = norm(sub(at, add(foot, new double[] {0, 0.9, 0}, 1))), side = cross(out, new double[] {0, 1, 0}), away = norm(add(out, side, 0.6));
        if (c.mine && length(sub(at, s.eye())) < 1.3) at = add(at, out, 1.3);
        flash(s, c, at, 0.95, 0.3, 90 + key, ago);
        double go = 1 - Math.pow(1 - clamp(ago / 0.4), 2);
        double[][] face = sides(away);
        NodeFistFx.round(s, c, add(at, away, 0.25 + 0.5 * go), face, 0.25 + 0.75 * go, 0.030, left);
        for (int k = 0; k < 5; k++) { // las rayas
            double a = k * 1.2566 + key, r = 0.10 + 0.22 * AuraPainter.rnd(c.seed + key * 7 + k, 3);
            double[] from = add(add(add(at, face[0], Math.cos(a) * r), face[1], Math.sin(a) * r), away, 2.2 * go * go);
            streak(s, add(from, away, 1.5 * go + 0.1), from, 0.045, k % 2 == 0 ? 0xFFFFFF : c.vivid(), 0.9 * left);
        }
        // El aspa: grande, de canto, y sigue girando con el golpe.
        double[] tip = norm(add(side, out, 0.25)), p = add(add(at, out, -0.20), tip, -0.7 + 1.5 * go);
        if (!c.mine) s.bone(MODEL, "aspa", mul(rim(p, norm(sub(out, scaled(tip, dot(out, tip)))), tip), scale(PX * 1.9 * left, PX * 1.5 * left, PX * 1.9)), AuraPainter.mix(0xFFFFFF, c.vivid(), 0.25F), 0xFFFFFF, 1);
    }

    /** El mareo: una peonza pequeña encima de la cabeza, que cada vez da más tumbos, y al final se cae. */
    private static void dizzy(Stage s, Cast c, double[] foot, double ago) {
        if (c.mine || c.body == null || ago > DIZZY + 0.2) return;
        double come = snap(span(ago, 0.10, 0.35)), fall = Math.max(0, ago - DIZZY + 0.45), worse = smooth(ago / DIZZY), lean = 0.16 + 0.42 * worse, round = ago * (7.5 - 3.5 * worse);
        if (come <= 0) return;
        int tint = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.40F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.7F);
        double[] head = at(c.body[0], new double[] {0, -8.5, 0}), p = add(head, new double[] {Math.sin(round) * (0.08 + 0.20 * worse), OVER, Math.cos(round) * (0.08 + 0.20 * worse)}, 1);
        if (fall > 0) { float[] f = Pieces.fall((float) p[1], 1.6F, (float) (foot[1] + 0.1), (float) fall); p = new double[] {p[0] + 0.9 * f[1], f[0], p[2] + 0.35 * f[1]}; }
        double left = 1 - span(ago, DIZZY - 0.05, DIZZY + 0.2), size = PX * 1.15 * come * (0.3 + 0.7 * left);
        double[] m = mul(move(p), mul(turn(0, round, 0), mul(turn(lean + 2.2 * fall, 0, 0), mul(turn(0, -ago * 17 * (1 - 0.55 * worse), 0), scale(size)))));
        s.bone(MODEL, "peonza", m, tint, shine, 0.9);
        if (left < 1) flecks(s, c, p, 8, 77, (float) left, 1);
        if (fall <= 0) for (int k = 0; k < 3; k++) { // las rayas que deja al girar
            double a = -ago * 9 + k * 2.094, r = 0.58;
            double[] mid = add(head, new double[] {0, OVER + 0.40, 0}, 1), q = add(mid, new double[] {Math.sin(a) * r, 0.04 * Math.sin(a * 2), Math.cos(a) * r}, 1), w = add(mid, new double[] {Math.sin(a + 0.9) * r, 0, Math.cos(a + 0.9) * r}, 1);
            streak(s, q, w, 0.030, c.pale(), 0.8 * come);
        }
    }
}
