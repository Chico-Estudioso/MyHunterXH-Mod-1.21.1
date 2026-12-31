package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Lectura de Aura. Lanzar: le brilla la mirada y, encima del otro, se abre en el cielo un ojo enorme. Golpear: del ojo caen tres aros que giran cada uno por su lado, una línea le recorre de la cabeza a los pies y
 * los aros encajan de uno en uno, como una cerradura; con el tercero se le encienden los puntos flacos. Desaparecer: el ojo se cierra y se le queda el aro pequeño encima lo que dure.
 */
public final class ReadFx extends HatsuFx {

    static final String MODEL = "aura_reading";
    static final double LOOK = 0.10, WAKE = 0.34, FALL = 0.44, ALL = 1.20, CLOSE = 2.35, SIZE = 1.75;
    /** Cuándo encaja cada aro. */
    private static final double[] LOCK = {0.82, 0.98, 1.14};
    /** Dónde se le encienden los puntos flacos, en una persona. */
    private static final double[][] WEAK = {{0, 1.60}, {0.16, 1.25}, {-0.38, 1.05}, {0.10, 0.80}, {-0.14, 0.35}};

    @Override public double ends(Cast c) { return Math.max(CLOSE + 0.6, c.lasts) + 0.5; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.8; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - ALL; return u < 0 ? 0 : 0.5 * Math.max(0, 1 - u / 0.3); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.amethyst_block.resonate", 1.2F, 1.4F), new Cue(When.HIT, LOOK, "block.respawn_anchor.charge", 1.4F, 0.5F), new Cue(When.HIT, WAKE, "block.beacon.activate", 1.2F, 0.8F), new Cue(When.HIT, FALL, "block.beacon.ambient", 1.4F, 1.6F),
            new Cue(When.HIT, LOCK[0], "block.iron_door.close", 1.2F, 0.8F), new Cue(When.HIT, LOCK[1], "block.iron_door.close", 1.2F, 1.0F), new Cue(When.HIT, LOCK[2], "block.iron_door.close", 1.2F, 1.25F), new Cue(When.HIT, ALL, "block.anvil.land", 0.7F, 1.7F), new Cue(When.HIT, ALL, "entity.warden.sonic_boom", 0.5F, 1.7F),
            new Cue(When.HIT, CLOSE, "block.beacon.deactivate", 1.0F, 1.3F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.target == null) return;
        double k0 = c.tall / 1.05, wide = Math.max(1, c.wide / 0.3), stay = Math.max(CLOSE + 0.6, c.lasts), over = c.t - stay, all = c.t - ALL;
        double[] to = norm(new double[] {c.target[0], 0, c.target[2]}), chest = add(c.target, new double[] {0, 1.0 * k0, 0}, 1);
        int tint = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.22F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.55F);
        // Su mirada, y la raya hasta el otro.
        double[] eyes = c.mine ? add(add(s.eye(), s.ahead(), 1.0), s.up(), -0.25) : at(c.body[0], new double[] {0, -4, -4.4});
        if (!c.mine) flash(s, c, eyes, 0.7, 0.2, 1, c.t);
        double line = 1 - span(c.t, 0.10, 0.30);
        if (line > 0) streak(s, chest, lerp(eyes, chest, c.mine ? 0.3 : 0), 0.10 * line, c.pale(), 0.8 * line);
        // El ojo del cielo mira a quien mira: siempre de frente, algo echado hacia abajo.
        double open = snap(span(c.t, LOOK, WAKE)) * (1 - smooth(span(c.t, CLOSE, CLOSE + 0.28))), there = span(c.t, 0.04, 0.14) * (1 - span(c.t, CLOSE + 0.28, CLOSE + 0.5));
        double[] sky = add(c.target, new double[] {0, Math.max(3.9, Math.min(5.4, 2.9 + 0.22 * Math.hypot(c.target[0], c.target[2]))) * Math.max(1, k0 * 0.8), 0}, 1), face = norm(new double[] {s.eye()[0] - sky[0], 0, s.eye()[2] - sky[2]});
        double[] lid = mul(facing(sky, norm(add(face, new double[] {0, -1, 0}, 0.22)), 0), scale(PX * SIZE * (0.4 + 0.6 * there)));
        if (there > 0) {
            double blink = all > 0.45 && all < 0.62 ? 0.25 : 1, up = open * blink;
            for (int k = 0; k < 2; k++) { // lo blanco del ojo: una luz detrás, con forma de almendra
                double[] m = add(sky, face, -0.25);
                double[] r = scaled(norm(cross(face, new double[] {0, 1, 0})), -1);
                int many = 14;
                for (int i = 0; i < many; i++) { double x0 = -1 + 2.0 * i / many, x1 = -1 + 2.0 * (i + 1) / many, h0 = (1 - x0 * x0) * 1.35 * up * (1 - 0.35 * k), h1 = (1 - x1 * x1) * 1.35 * up * (1 - 0.35 * k), w = 3.0 * (1 - 0.35 * k); s.glow(new double[][] {{m[0] + r[0] * x0 * w, m[1] + h0, m[2] + r[2] * x0 * w}, {m[0] + r[0] * x1 * w, m[1] + h1, m[2] + r[2] * x1 * w}, {m[0] + r[0] * x1 * w, m[1] - h1 * 0.9, m[2] + r[2] * x1 * w}, {m[0] + r[0] * x0 * w, m[1] - h0 * 0.9, m[2] + r[2] * x0 * w}}, plain(k == 0 ? c.vivid() : 0xFFFFFF), 0xFFFFFF, (k == 0 ? 0.40 : 0.45) * there); }
            }
            double glow = 0.55 + 0.45 * Math.exp(-Math.abs(all) * 5);
            s.bone(MODEL, "lid_up", mul(lid, scale(1, 0.08 + 0.92 * up, 1)), tint, shine, glow);
            s.bone(MODEL, "lid_low", mul(lid, scale(1, 0.08 + 0.92 * up, 1)), tint, shine, glow);
            if (up > 0.2) {
                double focus = c.t < ALL ? 1.15 : 0.85 + 0.3 * smooth(span(all, 0.2, 0.7)), drop = -2.5;
                s.bone(MODEL, "iris", mul(lid, mul(move(0, drop, -1), mul(turn(0, 0, c.t * 1.2), scale(1.05 * up)))), AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F), 0xFFFFFF, 1);
                s.bone(MODEL, "pupil", mul(lid, mul(move(0, drop, -2.5), scale(focus * up, focus * 1.1 * up, 1))), AuraPainter.mix(c.rgb, 0, 0.8F), c.vivid(), 0.5);
            }
            double rays = snap(span(c.t, LOOK, WAKE)) * there;
            for (int k = 0; k < 13; k++) { double a = Math.PI * (k + 0.5) / 13, r0 = 3.0 + 0.5 * Math.sin(k * 2.4), r1 = r0 + (k % 2 == 0 ? 2.2 : 1.1) * rays; double[] r = norm(cross(face, new double[] {0, 1, 0})), d = {r[0] * Math.cos(a), Math.sin(a) * 0.85, r[2] * Math.cos(a)}; streak(s, add(sky, d, r0), add(sky, d, r1), 0.10 * open, k % 2 == 0 ? c.pale() : c.vivid(), 0.8 * open); }
            flash(s, c, sky, 3.4, 0.3, 2, c.t - WAKE + 0.05);
        }
        // Lo que ve: un cono de luz hasta los pies.
        double[] foot = {c.target[0], s.floor(c.target[0], c.target[2]) + 0.04, c.target[2]};
        double beam = span(c.t, WAKE, FALL) * (1 - span(c.t, CLOSE - 0.1, CLOSE + 0.2));
        if (beam > 0) { double[] r = s.right(); for (int k = 0; k < 2; k++) s.glow(new double[][] {add(sky, r, -0.22), add(sky, r, 0.22), add(foot, r, (1.75 - 0.7 * k) * wide), add(foot, r, (-1.75 + 0.7 * k) * wide)}, plain(k == 0 ? c.vivid() : c.pale()), 0xFFFFFF, 0.12 * beam); }
        // Los tres aros.
        double small = smooth(span(c.t, CLOSE, CLOSE + 0.4));
        for (int k = 0; k < 3; k++) {
            double come = smooth(span(c.t, FALL + 0.04 * k, FALL + 0.04 * k + 0.26)), in = smooth(span(c.t, LOCK[k] - 0.22, LOCK[k])), after = c.t - LOCK[k], end = k == 2 ? 1 - span(over, 0, 0.3) : 1 - small;
            if (come <= 0 || end <= 0) continue;
            double loose = 1 - in, spin = c.t * (k == 1 ? -7 : 6) * loose + (after > 0 ? (k == 1 ? -0.25 : 0.25) * after : 0), size = (k == 0 ? 0.95 : k == 1 ? 0.98 : 1.0) * wide * (0.2 + 0.8 * come) * (1 + 0.14 * Math.exp(-Math.max(0, after) * 12) * (after > 0 ? 1 : 0));
            double[] mid = lerp(sky, chest, come);
            if (k == 2 && small > 0) { mid = lerp(mid, add(c.target, new double[] {0, 2.55 * k0 + 0.06 * Math.sin(c.t * 2), 0}, 1), small); size *= 1 - 0.45 * small; }
            double[] plane = facing(mid, k == 2 && small > 0.5 ? norm(sub(s.eye(), mid)) : scaled(to, -1), 0);
            double tip = loose * (c.t * 5 + k * 2);
            s.bone(MODEL, "ring_" + (k + 1), mul(plane, mul(turn(k == 1 ? 0 : tip, k == 0 ? 0 : tip * 1.2, 0), mul(turn(0, 0, spin), scale(PX * size * end)))), tint, shine, 0.55 + 0.45 * Math.exp(-Math.max(0, after) * 4) * (after > 0 ? 1 : 0));
            if (after > 0 && after < 0.35) { double r = new double[] {1.75, 1.17, 0.64}[k] * wide; for (int i = 0; i < 4; i++) { double a = i * 1.571 + 0.785 * k; double[] x = norm(cross(to, new double[] {0, 1, 0})), d = add(scaled(x, Math.cos(a)), new double[] {0, 1, 0}, Math.sin(a)); flash(s, c, add(chest, d, r), 0.55, 0.3, 10 + k * 4 + i, after); } }
        }
        if (over > 0) flecks(s, c, add(c.target, new double[] {0, 2.5 * k0, 0}, 1), 12, 55, (float) (1 - span(over, 0, 0.45)), 1);
        // La línea que le recorre, y lo que va apuntando a los lados.
        double scan = span(c.t, 0.52, 1.06);
        if (scan > 0 && scan < 1) { double y = 2.05 * k0 * (1 - scan); double[] at = add(c.target, new double[] {0, y, 0}, 1); hoop(s, c, at, 0.62 * wide, 0.03, 1); for (int k = 0; k < 6; k++) { double a = k * 1.047 + c.t * 3; streak(s, add(at, new double[] {Math.cos(a), 0, Math.sin(a)}, 0.62 * wide), add(at, new double[] {Math.cos(a), 0, Math.sin(a)}, 1.1 * wide), 0.03, 0xFFFFFF, 0.9); } }
        double notes = span(c.t, 0.55, 0.60) * (1 - span(c.t, CLOSE - 0.15, CLOSE + 0.1));
        if (notes > 0) for (int e = -1; e <= 1; e += 2) for (int i = 0; i < 9; i++) { // renglones de luz
            double shown = span(scan, i / 9.0, i / 9.0 + 0.08);
            if (shown <= 0) continue;
            double w = (0.25 + 0.55 * AuraPainter.rnd(c.seed + i * 3 + e, 1)) * shown;
            double[] r = s.right(), at = add(add(c.target, r, e * (2.05 * wide + w / 2)), new double[] {0, (2.1 - 0.23 * i) * k0, 0}, 1);
            s.sheet(at, scaled(r, w / 2), new double[] {0, 0.045, 0}, plain(i % 4 == 0 ? 0xFFFFFF : c.pale()), 0xFFFFFF, 0.9 * notes);
            s.sheet(add(at, r, e * (-w / 2 - 0.10)), scaled(r, 0.045), new double[] {0, 0.045, 0}, plain(c.vivid()), 0xFFFFFF, notes);
        }
        // Encajan los tres: el golpe.
        if (all >= 0) {
            flash(s, c, chest, 2.6, 0.8, 30, all);
            wave(s, c, foot, 5.0, all);
            wave(s, c, foot, 3.2, all - 0.10);
            pillar(s, c, foot, 1.15 * wide, 12, 31, (float) (1 - span(all, 0.10, 0.6)));
            if (all < 0.4) for (int k = 0; k < 12; k++) { double a = k * 0.5236, r = 2.0 + 5 * all; double[] d = add(scaled(s.right(), Math.cos(a)), s.up(), Math.sin(a)); streak(s, add(chest, d, r), add(chest, d, r + 0.8), 0.07, k % 2 == 0 ? 0xFFFFFF : c.pale(), 1 - all / 0.4); }
            for (int k = 0; k < WEAK.length; k++) {
                double on = snap(span(all, 0.05 * k, 0.05 * k + 0.12)), fade = 1 - small;
                if (on <= 0 || fade <= 0) continue;
                double[] at = add(add(c.target, s.right(), WEAK[k][0] * wide), new double[] {0, WEAK[k][1] * k0, 0}, 1), near = norm(sub(s.eye(), at));
                s.bone(MODEL, "mark", mul(facing(add(at, near, 0.42 * wide), near, c.t * 2 + k), scale(PX * 1.15 * (1.5 - 0.5 * on) * fade)), 0xFFFFFF, 0xFFFFFF, 1);
                flash(s, c, add(at, near, 0.40 * wide), 0.40, 0.1, 40 + k, all - 0.05 * k);
            }
        }
    }
}
