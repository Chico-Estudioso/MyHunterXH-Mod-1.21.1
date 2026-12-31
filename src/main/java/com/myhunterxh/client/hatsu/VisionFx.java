package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Percepción de Minerales. Lanzar: un aro de luz se le cierra alrededor de los ojos. Golpear: de la mirada sale una línea que barre el suelo hasta donde alcanza, y lo que pisa se cuadricula. Desaparecer: la línea
 * se apaga al llegar, y el aro con ella.
 */
public final class VisionFx extends HatsuFx {

    static final double SHUT = 0.14, SWEEP = 0.24, TAKES = 0.75, GONE = 1.35;

    @Override public double ends(Cast c) { return GONE; }
    @Override public boolean follows() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.4; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.amethyst_block.resonate", 0.8F, 1.6F), new Cue(When.LOOSE, SHUT, "block.amethyst_block.hit", 1.0F, 1.8F), new Cue(When.LOOSE, SWEEP, "block.sculk_sensor.clicking", 0.8F, 1.6F), new Cue(When.LOOSE, SWEEP + 0.35, "block.amethyst_block.chime", 0.6F, 1.4F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > GONE) return;
        double left = 1 - span(c.t, 1.0, GONE), in = snap(c.t / SHUT);
        double[] head = c.mine ? s.eye() : at(c.body[0], new double[] {0, -4, 0});
        // El aro, y otro partido que gira al revés.
        if (!c.mine) {
            hoop(s, c, head, 0.40 + 0.55 * (1 - in), 0.045, left);
            for (int k = 0; k < 6; k++) { double a0 = k * 1.0472 - c.t * 2.6, r = 0.54 + 0.4 * (1 - in); double[][] arc = new double[5][]; for (int i = 0; i < 5; i++) { double a = a0 + i * 0.13; arc[i] = add(head, new double[] {Math.cos(a) * r, 0, Math.sin(a) * r}, 1); } thread(s, c, arc, 0.018, left); }
            double[] face = norm(way(c.body[0], new double[] {0, 0, -1})), x = norm(cross(face, new double[] {0, 1, 0}));
            for (int e = -1; e <= 1; e += 2) { flash(s, c, add(add(head, face, 0.32), x, e * 0.12), 0.42, 0.05, 2 + e, c.t - SHUT + 0.04); }
        } else {
            double[] mid = add(s.eye(), s.ahead(), 1.0);
            double r = 0.92 + 0.5 * (1 - in);
            for (int n = 0; n < 2; n++) for (int k = 0; k < 4; k++) { double[][] arc = new double[9][]; for (int i = 0; i < 9; i++) { double a = k * 1.5708 + 0.25 + i * 0.13 + (n == 0 ? 0 : 0.2); arc[i] = add(add(mid, s.right(), Math.cos(a) * (r + n * 0.10) * 1.35), s.up(), Math.sin(a) * (r + n * 0.10) * 0.80); } thread(s, c, arc, n == 0 ? 0.006 : 0.003, 0.85 * left); }
        }
        // La línea que barre.
        double u = span(c.t, SWEEP, SWEEP + TAKES);
        if (u <= 0 || u >= 1) return;
        double r = 0.6 + (c.reach - 0.6) * (1 - (1 - u) * (1 - u)), fade = 1 - span(u, 0.7, 1);
        int many = 72;
        for (int k = 0; k < many; k++) {
            double a = k * 6.2832 / many, b = (k + 1) * 6.2832 / many;
            double[] p = {c.feet[0] + Math.cos(a) * r, 0, c.feet[2] + Math.sin(a) * r}, q = {c.feet[0] + Math.cos(b) * r, 0, c.feet[2] + Math.sin(b) * r};
            p[1] = s.floor(p[0], p[2]) + 0.03;
            q[1] = s.floor(q[0], q[2]) + 0.03;
            double[] up = {0, 1, 0};
            s.glow(new double[][] {add(p, up, 0.09), add(q, up, 0.09), q, p}, plain(0xFFFFFF), 0xFFFFFF, fade);
            s.glow(new double[][] {add(p, up, 0.55), add(q, up, 0.55), add(q, up, 0.09), add(p, up, 0.09)}, plain(c.vivid()), 0xFFFFFF, 0.30 * fade);
            if (k % 3 == 0) s.glow(new double[][] {add(p, up, 0.95), add(add(p, sub(q, p), 0.12), up, 0.95), add(p, sub(q, p), 0.12), p}, plain(c.pale()), 0xFFFFFF, 0.8 * fade);
        }
        for (int k = 0; k < 40; k++) { // la cuadrícula que deja al pasar
            double a = k * 2.399, d = c.reach * Math.sqrt((k + 0.5) / 40.0), age = r - d;
            if (age < 0 || age > 3.2 || d < 0.8) continue;
            double x = Math.floor(c.feet[0] + Math.cos(a) * d) + 0.5, z = Math.floor(c.feet[2] + Math.sin(a) * d) + 0.5, y = s.floor(x, z) + 0.03, lit = 1 - age / 3.2;
            double[][] sq = {{x - 0.5, y, z - 0.5}, {x + 0.5, y, z - 0.5}, {x + 0.5, y, z + 0.5}, {x - 0.5, y, z + 0.5}};
            s.glow(sq, plain(c.vivid()), 0xFFFFFF, 0.28 * lit);
            for (int i = 0; i < 4; i++) thread(s, c, new double[][] {sq[i], sq[(i + 1) % 4]}, 0.018, 0.9 * lit);
        }
    }
}
