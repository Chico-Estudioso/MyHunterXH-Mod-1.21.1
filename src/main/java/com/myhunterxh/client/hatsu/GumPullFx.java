package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Tirón de Bungee. Primer toque: un pegote se aplasta contra el otro. Espera: queda unido a la mano por hebras flojas, que cuelgan y se mecen. Segundo toque: las hebras se juntan en una, se tensan y
 * lo traen. Desaparecer: al llegar, el pegote se despega y se escurre.
 */
public final class GumPullFx extends HatsuFx {

    static final String MODEL = "bungee";
    static final double STICK = 0.12, SNAP = 0.10, LET = 0.60, FADE = 0.45;

    @Override public double ends(Cast c) { return (c.again >= 0 ? c.t - c.again + LET : Math.max(STICK, c.lasts)) + FADE; }
    @Override public boolean busy(Cast c) { return c.t < 0.4 || c.again >= 0 && c.again < LET; }
    @Override public double hands() { return 0.35; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.slime.squish", 0.8F, 1.4F), new Cue(When.HIT, STICK, "entity.slime.attack", 1.0F, 0.9F),
            new Cue(When.AGAIN, 0, "entity.slime.jump", 1.0F, 0.5F), new Cue(When.AGAIN, SNAP, "entity.slime.squish_small", 1.2F, 0.6F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.4 && (c.again < 0 || c.again > LET) ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.18)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.target == null) return;
        double[] hand = c.hand(s, 1), chest = add(c.chest(), new double[] {0, 0.05, 0}, 1), way = norm(sub(chest, hand)), goal = add(chest, way, -c.wide - 0.04);
        double u = clamp(c.t / STICK), end = ends(c) - FADE, gone = span(c.t, end, ends(c)), taut = c.again < 0 ? 0 : smooth(c.again / SNAP) * (1 - gone), far = length(sub(goal, hand));
        int tint = GumFx.tint(c), shine = GumFx.shine(c);
        double[] tip = lerp(hand, goal, u), side = norm(cross(way, new double[] {0, 1, 0}));
        // Cinco hebras: flojas, cada una cuelga lo suyo; tensas, son una sola.
        for (int k = 0; k < 5 && gone < 0.9; k++) {
            int key = k;
            double loose = 1 - taut, sway = Math.sin(c.t * (1.3 + 0.25 * k) + k * 1.7), spread = (k - 2) * 0.11;
            double[] from = add(hand, side, spread * 0.25), to = add(add(tip, side, spread * (1.6 * u)), new double[] {0, (k % 2 == 0 ? 0.16 : -0.18) * u, 0}, 1);
            double sag = (0.16 + 0.05 * k) * Math.min(4, far) * 0.42 * loose * u + 0.02 + 0.05 * Math.sin(c.again * 80) * taut * Math.exp(-Math.max(0, c.again) * 7);
            double[][] path = rope(from, to, sag, 0, 0, 18);
            for (int i = 0; i < path.length; i++) path[i] = add(path[i], side, 0.10 * sway * loose * Math.sin(Math.PI * i / 18.0));
            double wide = (0.055 + 0.022 * ((k * 3) % 4)) * (1 + 1.5 * taut) * (1 - gone);
            gum(s, MODEL, path, x -> (c.mine ? 0.45 + 0.55 * Math.min(1, x * 3) : 1) * wide * (1 + 0.9 * Math.pow(x, 5) + 0.6 * Math.pow(1 - x, 6)) * (1 - (0.35 + 0.3 * taut) * Math.sin(Math.PI * x)), tint, shine, 0.35 + 0.4 * taut);
            if (u >= 1 && gone <= 0 && taut < 0.5) { // gotas que resbalan por las hebras hasta lo más bajo
                double run = (c.t * 0.35 + AuraPainter.rnd(c.seed, key)) % 1, x = 0.12 + 0.76 * run;
                double[] p = path[(int) (x * 18)];
                s.bone(MODEL, "drip", mul(move(p[0], p[1] - 0.10, p[2]), scale(PX * 0.55)), tint, shine, 0.35);
            }
        }
        // El pegote: vuela hecho una bola, se aplasta y late. Al tirar se pone de punta hacia la mano.
        double after = c.t - STICK, flat = after < 0 ? 0 : snap(after / 0.14), pulse = 0.04 * Math.sin(c.t * 4.5);
        if (after < 0) s.bone(MODEL, "knob", mul(facing(tip, way, c.t * 20), scale(PX * 0.9)), tint, shine, 0.4);
        else {
            double left = 1 - gone, slide = 0.9 * gone * gone, k = PX * (0.85 + pulse) * flat * (0.3 + 0.7 * left);
            double[] at = add(goal, new double[] {0, -slide, 0}, 1);
            if (left > 0) s.bone(MODEL, "splat", mul(facing(at, way, 0), scale(k, k * (1 + 0.5 * gone), PX * (0.7 + 1.6 * taut))), tint, shine, 0.35 + 0.4 * taut);
            if (gone > 0) flecks(s, c, at, 8, 60, (float) left, 1);
            flash(s, c, goal, 0.6, 0.3, 1, after);
        }
        if (c.again < SNAP || c.again > 0.9) return;
        // Donde estaba, polvo; y detrás de él, rayas.
        double ago = c.again - SNAP;
        for (int k = 0; k < 7; k++) {
            double[] p = add(add(c.target, new double[] {0, 0.25 + 0.24 * k, 0}, 1), side, 0.8 * (AuraPainter.rnd(c.seed + k, 6) - 0.5));
            streak(s, add(p, way, 0.4), add(p, way, 0.4 + 1.9 * (1 - ago / 0.8)), 0.035, c.pale(), 0.8 * (1 - ago / 0.8));
        }
        if (c.struck != null) ring(s, new double[] {c.struck[0], s.floor(c.struck[0], c.struck[2]), c.struck[2]}, 9, 0.3, 0.9, 0.30, 0x9A8C78, 3, ago / 0.6);
    }
}
