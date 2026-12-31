package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Lanzamiento Guiado. Lanzar: lo que se empuña se despega de la mano, se afila y sale de punta, cada vez más grande, abriendo un pasillo de aros. Golpear: atraviesa al otro con un tajo en cruz y se para en el
 * aire, detrás de él. Desaparecer: vuelve por fuera hecho un disco de luz y se encaja otra vez en la mano.
 */
public final class GuidedFx extends HatsuFx {

    static final double LEAVE = 0.10, SPEED = 44, PAST = 2.6, HANG = 0.16, BACK = 0.42, GROW = 2.5, SIZE = 0.95;

    private static double hit(Cast c) { return LEAVE + (c.struck == null ? 10 : length(c.struck)) / SPEED; }
    private static double turnsBack(Cast c) { return hit(c) + (c.wall ? 0.42 : PAST / SPEED + HANG); }
    private static double caught(Cast c) { return turnsBack(c) + BACK; }

    @Override public double ends(Cast c) { return caught(c) + 0.45; }
    @Override public boolean turns() { return true; }
    @Override public double hands() { return LEAVE; }
    @Override public boolean lends(Cast c) { return c.t >= 0 && c.t < caught(c); }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - hit(c), v = c.t - caught(c); return u < 0 ? 0 : v >= 0 ? 0.3 * Math.max(0, 1 - v / 0.2) : 0.45 * Math.max(0, 1 - u / 0.25); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "item.trident.riptide_1", 0.6F, 1.5F), new Cue(When.LOOSE, LEAVE, "item.trident.throw", 1.2F, 0.9F), new Cue(When.HIT, 0.22, "item.trident.hit", 1.2F, 0.8F), new Cue(When.HIT, 0.24, "entity.player.attack.crit", 1.0F, 0.8F),
            new Cue(When.LOOSE, 0.48, "item.trident.return", 1.2F, 1.0F), new Cue(When.LOOSE, 0.90, "item.armor.equip_netherite", 1.0F, 1.2F));

    @Override public Look aura(Cast c) { double v = c.t - caught(c); return c.t < 0 || v > 0.3 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, c.t < LEAVE ? 0.42 : v > 0 ? 0.40 * (1 - v / 0.3) : 0.16)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.struck == null) return;
        double hit = hit(c), after = c.t - hit, back = turnsBack(c), caught = caught(c), u = span(c.t, back, caught), near = c.mine ? 0.7 : 1;
        double[] hand = c.hand(s, 1), goal = c.wall ? add(c.struck, new double[] {0, 0.5, 0}, 1) : add(new double[] {c.struck[0], c.struck[1] + c.tall, c.struck[2]}, new double[] {0, 0.1, 0}, 1), way = norm(sub(goal, hand)), side = norm(cross(new double[] {0, 1, 0}, way)), end = c.wall ? add(goal, way, -0.7) : add(goal, way, PAST);
        double[] at, aim = way;
        double spin = 0, size, roll = 0;
        if (c.t < LEAVE) { // se despega y se echa atrás
            double k = smooth(c.t / LEAVE);
            at = add(add(hand, new double[] {0, 0.30 * k, 0}, 1), way, 0.25 - 0.45 * k);
            size = SIZE * near * (1 + 0.15 * k);
        } else if (c.t < back) {
            double far = length(sub(end, hand)), run = Math.min(1, (c.t - LEAVE) * SPEED / Math.max(0.1, far));
            at = lerp(hand, end, run);
            size = SIZE * (near + (GROW - near) * smooth(run * 1.4));
            if (run >= 1) { // se para detrás y se da la vuelta; contra un bloque, taladra
                double hang = c.t - LEAVE - far / SPEED;
                if (c.wall) { spin = hang * 34; at = add(at, way, 0.25 * Math.sin(hang * 40)); } else spin = Math.PI * 1.0 * smooth(hang / HANG);
            }
        } else { // vuelve por fuera, dando vueltas
            double k = u * u * (3 - 2 * u);
            at = bend(end, add(add(end, side, 4.2), new double[] {0, 1.2, 0}, 1), add(add(hand, side, 2.6), new double[] {0, 0.8, 0}, 1), hand, k);
            aim = norm(sub(hand, end));
            spin = c.t * 38;
            roll = 1.25 * (1 - u);
            size = SIZE * (GROW + (near - GROW) * k);
        }
        double land = c.t - caught;
        if (land < 0) s.item(wield(at, aim, roll, spin, size), AuraPainter.mix(0xFFFFFF, c.vivid(), 0.25F));
        // El aura que lo envuelve: de ida, una lanza; de vuelta, un disco.
        if (c.t > LEAVE * 0.4 && after < PAST / SPEED + 0.05) {
            double lit = span(c.t, LEAVE * 0.4, LEAVE), half = 0.36 * size;
            trail(s, c, lerp(hand, at, c.t < LEAVE ? 0 : 0.25), add(at, way, 0.75 * size), half, (float) lit);
            for (int k = 0; k < 6; k++) { double a = k * 1.047 + c.t * 9; double[][] x = sides(way); double[] d = add(scaled(x[0], Math.cos(a)), x[1], Math.sin(a)); streak(s, add(add(at, d, 0.10), way, 0.85 * size), add(add(at, d, 0.42 * size), way, -0.9 * size), 0.035, k % 2 == 0 ? 0xFFFFFF : c.pale(), 0.9 * lit); }
        }
        double[][] x = sides(way);
        for (int k = 0; k < 5; k++) { // el pasillo de aros
            double d = 1.4 + k * (length(sub(goal, hand)) - 1.4) / 5, when = LEAVE + d / SPEED, age = c.t - when;
            if (age < 0 || age > 0.5 || c.mine && k == 0) continue;
            double r = 0.35 + 1.05 * (1 - Math.exp(-age * 7));
            double[][] ring = new double[25][];
            for (int i = 0; i <= 24; i++) ring[i] = add(add(add(hand, way, d), x[0], Math.cos(i * 0.2618) * r), x[1], Math.sin(i * 0.2618) * r);
            thread(s, c, ring, 0.045, 1 - age / 0.5);
            double[] foot = add(hand, way, d);
            puff(s, new double[] {foot[0], s.floor(foot[0], foot[2]) + 0.25 + 0.4 * age, foot[2]}, 0.42, 0xA8977F, k, (int) (age * 18));
        }
        // El golpe.
        if (after >= 0) {
            flash(s, c, goal, 1.7, 0.7, 1, after);
            double cut = span(after, 0, 0.07), left = 1 - span(after, 0.16, 0.42);
            if (!c.wall) for (int k = -1; k <= 1; k += 2) { double[] d = norm(add(s.right(), s.up(), k * 0.85)); double r = 1.75 * cut; streak(s, add(goal, d, -r * 0.2), add(goal, d, r), 0.16 * left, 0xFFFFFF, left); streak(s, add(goal, d, r * 0.2), add(goal, d, -r), 0.16 * left, c.pale(), left); }
            if (after < 0.5) wave(s, c, goal, scaled(x[0], 1.9), scaled(x[1], 1.9), after * 1.3, 0.9);
            for (int k = 0; k < 9 && after < 0.5; k++) { double a = k * 0.698, r = 0.3 + 3.2 * after; double[] d = add(add(scaled(x[0], Math.cos(a) * 0.8), x[1], Math.sin(a) * 0.8), way, 1.1); streak(s, add(goal, d, r), add(goal, d, r + 0.5), 0.05, k % 3 == 0 ? 0xFFFFFF : c.vivid(), 1 - after / 0.5); }
            if (c.wall) for (int k = 0; k < 16; k++) { float[] f = fall(0, 2 + 4 * AuraPainter.rnd(c.seed + k, 3), -0.4F, (float) after); double a = k * 2.399, gone = 1 - span(after, 0.7, 1.0); if (gone > 0) s.bit(add(goal, new double[] {Math.cos(a) * 2.2 * f[1], f[0], Math.sin(a) * 2.2 * f[1] - 0.6}, 1), new double[] {k + f[1] * 8, f[1] * 6, 0}, (0.14 + 0.16 * AuraPainter.rnd(c.seed + k, 4)) * gone, Stage.Bit.STONE); }
        }
        if (c.t >= back && land < 0.05) { // el disco
            double[] flat = wield(at, aim, roll, 0, 1), r = norm(new double[] {flat[0], flat[4], flat[8]}), y = norm(new double[] {flat[1], flat[5], flat[9]});
            double big = 0.95 * size * (1 - 0.3 * u);
            swirl(s, c, at, scaled(r, big), scaled(y, big), 0.35, 1 - 0.5 * span(land, 0, 0.05));
            double[] old = bend(end, add(add(end, side, 4.2), new double[] {0, 1.2, 0}, 1), add(add(hand, side, 2.6), new double[] {0, 0.8, 0}, 1), hand, Math.max(0, u - 0.18));
            if (u > 0.05) trail(s, c, old, at, 0.26 * size, (float) (0.9 * (1 - u * 0.4)));
        }
        if (land >= 0) {
            flash(s, c, hand, c.mine ? 0.5 : 1.1, -0.2, 5, land);
            if (!c.mine) { double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]}; wave(s, c, foot, 2.2, land); ring(s, foot, 8, 0.4, 1.2, 0.26, 0xA8977F, 2, land / 0.45); }
        }
    }
}
