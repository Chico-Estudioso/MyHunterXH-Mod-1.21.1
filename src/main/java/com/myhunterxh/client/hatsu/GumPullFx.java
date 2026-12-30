package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Tirón de Bungee. Primer toque: una bola se estampa contra el otro. Espera: cuelga entre los dos una red de chicle, cinco hebras gordas cosidas entre sí que gotean y dejan charcos; y él lleva chicle
 * hasta el suelo, que se estira si anda y se rompe si se aleja. Segundo toque: las hebras se trenzan en un cable, corren anillos por él, el suelo salta y lo trae. Desaparecer: al llegar, una corona de
 * chicle, y se escurre.
 */
public final class GumPullFx extends HatsuFx {

    static final String MODEL = "bungee";
    static final double STICK = 0.12, SNAP = 0.12, LET = 0.60, FADE = 0.55;
    private static final int STRANDS = 5, PARTS = 18;

    @Override public double ends(Cast c) { return (c.again >= 0 ? c.t - c.again + LET : Math.max(STICK, c.lasts)) + FADE; }
    @Override public boolean busy(Cast c) { return c.t < 0.4 || c.again >= 0 && c.again < LET; }
    @Override public double hands() { return 0.35; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.slime.squish", 0.8F, 1.4F), new Cue(When.HIT, STICK, "entity.slime.attack", 1.2F, 0.8F),
            new Cue(When.AGAIN, 0, "entity.slime.jump", 1.2F, 0.5F), new Cue(When.AGAIN, SNAP, "block.rooted_dirt.break", 1.0F, 0.7F), new Cue(When.AGAIN, LET, "entity.slime.squish", 1.2F, 0.6F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.4 && (c.again < 0 || c.again > LET) ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.26)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.target == null) return;
        double[] hand = c.hand(s, 1), chest = add(c.chest(), new double[] {0, 0.05, 0}, 1), way = norm(sub(chest, hand)), goal = add(chest, way, -c.wide - 0.04);
        double u = clamp(c.t / STICK), end = ends(c) - FADE, gone = span(c.t, end, ends(c)), taut = c.again < 0 ? 0 : smooth(c.again / SNAP) * (1 - gone), far = length(sub(goal, hand)), after = c.t - STICK, yank = c.again - SNAP;
        int tint = GumFx.tint(c), shine = GumFx.shine(c);
        double[] tip = lerp(hand, goal, u), side = norm(cross(way, new double[] {0, 1, 0})), up = cross(side, way);
        double[][][] strands = new double[STRANDS][][];
        // Flojas, cada una cuelga lo suyo; tensas, se trenzan en un solo cable.
        for (int k = 0; k < STRANDS && gone < 0.9; k++) {
            double loose = 1 - taut, sway = Math.sin(c.t * (1.3 + 0.25 * k) + k * 1.7), spread = (k - 2) * 0.24;
            double[] from = add(hand, side, spread * 0.22), to = add(add(tip, side, spread * (1.3 * u) * (0.4 + 0.6 * loose)), new double[] {0, (k % 2 == 0 ? 0.30 : -0.34) * u * (0.4 + 0.6 * loose), 0}, 1);
            double sag = (0.20 + 0.07 * k) * Math.min(4, far) * 0.42 * loose * u + 0.02 + 0.09 * Math.sin(c.again * 80) * taut * Math.exp(-Math.max(0, c.again) * 6);
            double[][] path = rope(from, to, sag, 0, 0, PARTS);
            for (int i = 0; i < path.length; i++) {
                double x = i / (double) PARTS, belly = Math.sin(Math.PI * x), a = k * 1.2566 + x * 9 + c.again * 20;
                path[i] = add(path[i], side, 0.14 * sway * loose * belly);
                if (taut > 0) path[i] = add(add(path[i], side, 0.12 * taut * belly * Math.cos(a)), up, 0.12 * taut * belly * Math.sin(a));
            }
            strands[k] = path;
            double wide = (0.10 + 0.034 * ((k * 3) % 4)) * (1 + 0.55 * taut) * (1 - gone);
            gum(s, MODEL, path, x -> (c.mine ? 0.32 + 0.68 * Math.min(1, x * 3) : 1) * wide * (1 + 0.9 * Math.pow(x, 5) + 0.6 * Math.pow(1 - x, 6)) * (1 - (0.35 + 0.15 * taut) * Math.sin(Math.PI * x)), tint, shine, 0.35 + 0.45 * taut);
            if (u < 1 || gone > 0 || taut > 0.5) continue;
            for (int n = 0; n < 2; n++) { // gotas que resbalan hasta lo más bajo, caen y dejan su charco
                double run = (c.t * 0.4 + AuraPainter.rnd(c.seed + n, k)) % 1, x = 0.18 + 0.64 * AuraPainter.rnd(c.seed + k, 7 + n), pool = 0.55 + 0.45 * AuraPainter.rnd(c.seed + k, 9 + n);
                double[] p = path[(int) (x * PARTS)];
                double low = s.floor(p[0], p[2]) + 0.03, y = run < 0.6 ? p[1] - 0.14 - 0.10 * run : p[1] - 0.2 - (p[1] - 0.2 - low) * Math.pow((run - 0.6) / 0.4, 2);
                if (c.mine && x < 0.45) continue;
                s.bone(MODEL, "drip", mul(move(p[0], y, p[2]), scale(PX * 0.8, PX * (0.8 + run * 0.7), PX * 0.8)), tint, shine, 0.35);
                s.bone(MODEL, "splat", mul(facing(new double[] {p[0], low, p[2]}, new double[] {0, -1, 0}, k * 1.3 + n), scale(PX * 0.62 * pool * smooth(after / 2.5), PX * 0.62 * pool * smooth(after / 2.5), PX * 0.35)), tint, shine, 0.3);
            }
        }
        // Los hilos que cosen una hebra con la siguiente.
        for (int k = 0; k + 1 < STRANDS && u >= 1 && gone <= 0 && taut < 0.9; k++) for (int i = 3 + k % 2; i < PARTS - 1; i += 3) {
            if (c.mine && i < 7 || strands[k] == null) continue;
            double w = 0.055 * (1 - taut);
            gum(s, MODEL, rope(strands[k][i], strands[k + 1][Math.min(PARTS, i + 1)], 0.05, 0, 0, 4), x -> w * (1.3 - 0.8 * Math.sin(Math.PI * x)), tint, shine, 0.35);
        }
        if (after < 0) { s.bone(MODEL, "knob", mul(facing(tip, way, c.t * 20), scale(PX * 1.35)), tint, shine, 0.45); return; }
        // El pegote: se aplasta y late. Al tirar se pone de punta hacia la mano.
        double left = 1 - gone, slide = 0.9 * gone * gone, k = PX * (1.12 + 0.05 * Math.sin(c.t * 4.5)) * snap(after / 0.14) * (0.3 + 0.7 * left) * GumFx.near(s, c, goal);
        double[] at = add(goal, new double[] {0, -slide, 0}, 1);
        if (left > 0) s.bone(MODEL, "splat", mul(facing(at, way, 0), scale(k, k * (1 + 0.5 * gone), PX * (0.9 + 2.2 * taut))), tint, shine, 0.35 + 0.45 * taut);
        if (gone > 0) flecks(s, c, at, 12, 60, (float) left, 1);
        GumFx.crown(s, c, goal, way, after, 0.10, 1.35);
        // El chicle que le cuelga hasta el suelo: no lo sujeta, se estira con él y se rompe.
        if (c.struck != null) {
            double[] ground = {c.struck[0], s.floor(c.struck[0], c.struck[2]), c.struck[2]}, low = {c.target[0], c.target[1] + 0.55, c.target[2]};
            double walked = Math.hypot(c.target[0] - c.struck[0], c.target[2] - c.struck[2]);
            if (yank >= 0) GumFx.roots(s, c, ground, low, yank, 0.06, 0.05, 1.25);
            else if (walked < 3 && c.t < c.lasts) GumFx.roots(s, c, ground, low, walked - 3 + 0.0001 * c.t, 0, 0, 1.25 * smooth(after / 0.35));
        }
        if (c.again >= LET) GumFx.crown(s, c, goal, way, c.again - LET, 0.10, 1.7);
        if (c.again < 0 || c.again > 1.1) return;
        GumFx.rings(s, c, hand, goal, way, c.again, 0.75);
        if (yank < 0) return;
        for (int n = 0; n < 12 && yank < 0.8; n++) {
            double[] p = add(add(c.target, new double[] {0, 0.1 + 0.16 * n, 0}, 1), side, 1.1 * (AuraPainter.rnd(c.seed + n, 6) - 0.5));
            streak(s, add(p, way, 0.4), add(p, way, 0.4 + (2.0 + 1.6 * AuraPainter.rnd(c.seed + n, 7)) * (1 - yank / 0.8)), 0.05, n % 3 == 0 ? c.vivid() : c.pale(), 0.85 * (1 - yank / 0.8));
        }
        if (c.struck == null) return;
        double[] was = {c.struck[0], s.floor(c.struck[0], c.struck[2]), c.struck[2]};
        quake(s, c, was, 0.9, 2.2, yank, 13, 4.6);
        ring(s, was, 14, 0.4, 2.2, 0.42, 0x9A8C78, 3, yank / 0.9);
    }
}
