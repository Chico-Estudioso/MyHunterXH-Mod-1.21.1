package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Descarga Eléctrica. Lanzar: el suelo salta donde estaba. Mientras corre: por donde han pasado los pies quedan dos raíles quebrados, y por el aire, puntas de flecha que le siguen. Desaparecer: los raíles se
 * apagan de atrás adelante. Lo que le dura la carrera se le ven chispas en los tobillos.
 */
public final class DashFx extends HatsuFx {

    /** Lo que tarda el rastro en empezar a apagarse y en irse del todo, y dónde pega la onda. */
    static final double HOLD = 0.45, FADE = 0.55, SLAM = 0.22;

    @Override public double ends(Cast c) { return Math.max(HOLD + FADE + 0.2, c.lasts); }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public double hands() { return 0.1; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.t < 0 ? 0 : 0.25 * Math.max(0, 1 - c.t / 0.25); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.lightning_bolt.impact", 0.8F, 1.7F), new Cue(When.LOOSE, 0.02, "item.trident.riptide_1", 0.8F, 1.5F), new Cue(When.LOOSE, 0.12, "entity.firework_rocket.twinkle", 0.6F, 1.8F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] flat = norm(new double[] {c.aim[0], 0, c.aim[2]});
        if (Math.abs(c.aim[1]) > 0.98) flat = new double[] {0, 0, 1};
        double[] start = {0, s.floor(0, 0) + 0.05, 0}, now = c.feet;
        if (c.t < HOLD + FADE) {
            // De dónde sale.
            flash(s, c, new double[] {0, start[1] + 0.35, 0}, c.mine ? 0.7 : 1.3, 0.5, 1, c.t);
            ring(s, start, 8, 0.3, 1.2, 0.30, 0xA8977F, 2, c.t / 0.55);
            cracks(s, c, 0, 0, 3, 5, (float) span(c.t, 0, 0.1), (float) Math.max(0, 1 - c.t / 0.5), 1 - span(c.t, HOLD, HOLD + FADE));
            double far = Math.hypot(now[0], now[2]), off = span(c.t, HOLD, HOLD + FADE);
            if (far > 0.4) {
                double[] way = norm(new double[] {now[0], 0, now[2]}), side = {-way[2], 0, way[0]};
                for (int foot = -1; foot <= 1; foot += 2) for (double d = off * far; d < far - 0.05; d += 0.9) rail(s, c, way, side, foot, d, Math.min(far, d + 0.9), off);
                // Las flechas, cada vez más juntas hacia donde está.
                double sharp = 1 - span(c.t, 0.18, 0.55);
                for (int k = 0; k < 6 && sharp > 0; k++) {
                    double d = far * (1 - Math.pow(0.80, k + 1.0)), u = d / far, y = now[1] * Math.sin(Math.PI * Math.min(1, u)) * 0.8 + 1.0;
                    if (c.mine && far - d < 2.0) continue;
                    double[] tip = add(add(new double[] {0, start[1], 0}, way, d), new double[] {0, y, 0}, 1);
                    for (int n = 0; n < 4; n++) { double a = n * 1.571 + 0.785, r = 0.30 + 0.12 * k; streak(s, add(add(add(tip, way, -0.55 - 0.05 * k), side, Math.cos(a) * r), new double[] {0, Math.sin(a) * r * 1.3, 0}, 1), tip, 0.055, n % 2 == 0 ? c.pale() : c.vivid(), sharp * (0.4 + 0.6 * u)); }
                }
            }
            if (c.spot != null) { double when = c.t - SLAM; wave(s, c, c.spot, 2.6, when); flash(s, c, add(c.spot, new double[] {0, 0.5, 0}, 1), 1.1, 0.6, 3, when); if (c.crater > 0) scuff(s, c, when); }
            if (c.struck != null) { flash(s, c, c.chest(), 0.9, 0.5, 4, c.t - 0.12); }
            for (int k = 0; k < c.others.length; k++) flash(s, c, c.others[k], 0.9, 0.5, 5 + k, c.t - 0.12);
            if (c.mine) for (int k = 0; k < 10 && c.t < 0.35; k++) { // las rayas que se quedan atrás
                double a = k * 2.399, r = 0.75 + 0.35 * AuraPainter.rnd(c.seed + k, 1), u = (c.t * 5 + AuraPainter.rnd(c.seed + k, 2)) % 1;
                double[] p = add(add(add(s.eye(), s.right(), Math.cos(a) * r), s.up(), Math.sin(a) * r * 0.75), s.ahead(), 2.6 - 2.0 * u);
                streak(s, add(p, s.ahead(), 0.7), p, 0.018, c.pale(), 0.9);
            }
        }
        // Los tobillos, mientras dura.
        if (!c.mine && c.body != null && c.t < c.lasts) for (int leg = 4; leg <= 5; leg++) {
            if ((c.beat + leg * 3) % 5 > (c.t < 0.6 ? 4 : 1)) continue;
            double[] a = at(c.body[leg], new double[] {2.6 * Math.sin(c.beat * 2.1 + leg), 11, 2.6 * Math.cos(c.beat * 2.1)}), b = at(c.body[leg], new double[] {2.6 * Math.sin(c.beat * 1.3 + 2), 4 + c.beat % 3, 2.6 * Math.cos(c.beat * 1.3 + 2)});
            bolt(s, c, a, b, c.t < 0.6 ? 0.24 : 0.14, 40 + leg, 0);
        }
    }

    /** Un tramo de raíl, pegado al suelo y con una chispa de pie encima. */
    private static void rail(Stage s, Cast c, double[] way, double[] side, int foot, double from, double to, double off) {
        double[][] p = new double[4][];
        for (int i = 0; i < 4; i++) {
            double d = from + (to - from) * i / 3, zig = foot * 0.17 + (i == 0 || i == 3 ? 0 : (AuraPainter.rnd(c.seed + foot * 7 + i + (int) (from * 10), 1) - 0.5) * 0.34);
            double x = way[0] * d + side[0] * zig, z = way[2] * d + side[2] * zig;
            p[i] = new double[] {x, s.floor(x, z) + 0.04, z};
        }
        double hot = 1 - 0.6 * smooth(c.t / HOLD);
        for (int i = 0; i < 3; i++) {
            double[] n = norm(cross(sub(p[i + 1], p[i]), new double[] {0, 1, 0}));
            s.glow(new double[][] {add(p[i], n, -0.07), add(p[i + 1], n, -0.07), add(p[i + 1], n, 0.07), add(p[i], n, 0.07)}, plain(c.vivid()), 0xFFFFFF, 1 - off);
            double[] up = {0, 0.01, 0};
            s.glow(new double[][] {add(add(p[i], n, -0.03), up, 1), add(add(p[i + 1], n, -0.03), up, 1), add(add(p[i + 1], n, 0.03), up, 1), add(add(p[i], n, 0.03), up, 1)}, plain(0xFFFFFF), 0xFFFFFF, hot);
        }
        int key = (int) (from * 10) + foot;
        if (!(c.mine && length(sub(p[1], s.eye())) < 2.4) && (key + c.beat) % 2 == 0) bolt(s, c, p[0], add(p[2], new double[] {0, 0.35 + 0.7 * AuraPainter.rnd(c.beat, key) * hot, 0}, 1), 0.26 * (1 - off), 50 + key % 20, (float) (0.4 * hot));
    }
}
