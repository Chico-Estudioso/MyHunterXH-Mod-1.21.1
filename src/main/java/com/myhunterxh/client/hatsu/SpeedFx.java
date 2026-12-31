package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Impulso de Velocidad. Cargar: el aire se le enrosca en los tobillos, cada vez más ancho y más deprisa. Lanzar: los dos remolinos se aprietan de golpe y sale el polvo. Mientras dura: le quedan puestos, uno en cada
 * pie, con dos cintas de viento que le van detrás. Desaparecer: se aflojan y se los lleva el aire.
 */
public final class SpeedFx extends HatsuFx {

    static final double FADE = 0.7;

    @Override public double ends(Cast c) { return c.lasts; }
    @Override public boolean follows() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "entity.breeze.inhale", 0.7F, 1.3F), new Cue(When.LOOSE, 0, "entity.breeze.jump", 1.1F, 1.2F), new Cue(When.LOOSE, 0.05, "entity.wind_charge.wind_burst", 0.7F, 1.4F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.since >= 0 && c.t < 0 ? c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS) : c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c) || c.body == null) return;
        if (c.mine && c.t < 0.6) { // por los ojos: el aire que le sube por los lados
            double seen = c.t < 0 ? 0.3 + 0.7 * c.charge : 1 - c.t / 0.6, rush = c.t < 0 ? c.since * (0.8 + 1.4 * c.charge) : 2 + c.t * 4;
            for (int k = 0; k < 12; k++) {
                double u = (rush + k * 0.382) % 1, side = k % 2 == 0 ? 1 : -1, x = side * (0.72 + 0.30 * AuraPainter.rnd(c.seed + k, 1) + 0.12 * Math.sin(u * 5 + k)), y = -0.75 + 1.25 * u;
                double[] p = add(add(add(s.eye(), s.ahead(), 1.0), s.right(), x), s.up(), y), q = add(add(p, s.up(), 0.16 + 0.12 * c.charge), s.right(), -side * 0.05);
                streak(s, p, q, 0.022, k % 3 == 0 ? 0xFFFFFF : c.pale(), seen * Math.sin(Math.PI * u));
            }
        }
        double low = s.floor(c.feet[0], c.feet[2]), left = c.t < 0 ? 1 : 1 - span(c.t, c.lasts - FADE, c.lasts), big = c.t < 0 ? 0.35 + 0.65 * c.charge : 0.78 + 0.65 * Math.exp(-c.t * 7), fast = c.t < 0 ? 5 + 9 * c.charge : 9;
        for (int leg = 4; leg <= 5; leg++) for (int n = 0; n < 3; n++) {
            // Tres vueltas, de abajo arriba y de ancha a estrecha.
            double[] at = at(c.body[leg], new double[] {0, 11.4 - 3.0 * n, 0});
            double r = (0.50 - 0.11 * n) * big * (0.4 + 0.6 * left) * snap(c.since / 0.2 - 0.25 * n), turn = c.since * fast * (leg == 4 ? 1 : -1) + n * 2.1;
            if (r <= 0.02 || c.mine && n > 0) continue;
            at[1] = Math.max(at[1], low + 0.06 + 0.02 * n);
            double[] x = {Math.cos(turn) * r, 0.10 * r, Math.sin(turn) * r}, y = {-Math.sin(turn) * r, 0, Math.cos(turn) * r};
            swirl(s, c, at, x, y, 0.30, (float) (left * (1 - 0.12 * n)));
        }
        if (c.t < 0) { if (c.charge > 0.3) stones(s, c); return; }
        double[] foot = {c.feet[0], low, c.feet[2]};
        wave(s, c, foot, 2.8, c.t);
        if (c.crater > 0 && c.spot != null) scuff(s, c, c.t);
        ring(s, foot, 9, 0.4, 1.7, 0.32, 0xA8977F, 2, c.t / 0.6);
        if (c.t < 0.35 && !c.mine) for (int k = 0; k < 10; k++) { double a = k * 0.6283, u = c.t / 0.35, r = 0.5 + 0.9 * u; double[] p = {foot[0] + Math.cos(a) * r, low + 0.15 + 1.6 * u, foot[2] + Math.sin(a) * r}; streak(s, add(p, new double[] {0, -0.5 * (1 - u), 0}, 1), p, 0.05 * (1 - u), c.pale(), 1 - u); }
        // Las cintas: salen de cada talón y ondean hacia atrás.
        double[] back = way(c.body[1], new double[] {0, 0, 1});
        back = norm(new double[] {back[0], 0, back[2]});
        double[] side = {-back[2], 0, back[0]};
        if (c.mine) return;
        for (int leg = 4; leg <= 5; leg++) for (int n = 0; n < 2; n++) {
            double[] heel = at(c.body[leg], new double[] {0, 10.5 - 3.5 * n, 2.2}), last = heel;
            double long_ = (0.95 - 0.25 * n) * left * (1 + 0.9 * Math.exp(-c.t * 4));
            for (int i = 1; i <= 8; i++) {
                double u = i / 8.0, w = 0.13 * u * Math.sin(c.t * 14 - u * 7 + leg * 2 + n);
                double[] p = add(add(add(heel, back, long_ * u), side, w), new double[] {0, 0.16 * u + 0.08 * u * Math.sin(c.t * 11 - u * 5 + n), 0}, 1);
                double wide = 0.075 * Math.sin(Math.PI * (0.15 + 0.85 * u)) + 0.01;
                ribbon(s, last, p, wide * 1.7, plain(c.vivid()), 0.6 * left * (1 - 0.6 * u));
                ribbon(s, last, p, wide * 0.7, plain(c.pale()), 0.95 * left * (1 - 0.7 * u));
                last = p;
            }
        }
    }
}
