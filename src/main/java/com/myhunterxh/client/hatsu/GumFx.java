package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Bungee Gum. Lanzar: una bola de chicle sale de la mano y deja detrás un cordón. Golpear: se pega, y el cordón se estira hasta casi romperse por en medio. Tirón: se encoge de golpe y te lleva.
 * Desaparecer: se despega, vuelve como un látigo y se deshace en gotas.
 */
public final class GumFx extends HatsuFx {

    static final String MODEL = "bungee";
    /** Cuándo se pega, cuándo empieza a tirar, y cuándo se suelta si nadie llega antes. */
    static final double STICK = 0.10, PULL = 0.20, LET = 0.95, FADE = 0.45;

    @Override public double ends(Cast c) { return LET + FADE; }
    @Override public double hands() { return LET; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(true, 0, false, "entity.slime.squish", 0.8F, 1.3F), new Cue(true, STICK, false, "entity.slime.attack", 1.0F, 0.8F), new Cue(true, PULL, false, "entity.slime.jump", 1.0F, 0.6F));

    static int tint(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.34F); }
    static int shine(Cast c) { return AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > LET ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.20)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double[] hand = c.hand(s, 1), goal = c.target == null ? add(hand, norm(c.aim), c.reach) : add(c.chest(), norm(sub(c.chest(), hand)), -c.wide - 0.05);
        double whole = c.struck == null ? c.reach : length(c.struck), now = length(sub(goal, hand)), u = Math.min(1, c.t / STICK), let = c.t - LET, gone = span(let, 0, FADE);
        double[] tip = lerp(hand, goal, u * (2 - u));
        // Cuanto más lejos, más fino por en medio. Al encogerse engorda, y tiembla.
        double strain = c.t < STICK ? 0.45 : c.t < PULL ? 0.45 + 0.47 * smooth((c.t - STICK) / (PULL - STICK)) : 0.92 * clamp(now / Math.max(1, whole)), shake = c.t < PULL ? 0 : 0.05 * Math.sin(c.t * 60) * Math.exp(-(c.t - PULL) * 4);
        int tint = tint(c), shine = shine(c);
        if (gone < 1) {
            // Suelto, vuelve hacia la mano y cuelga.
            double[] end = let < 0 ? tip : lerp(goal, hand, smooth(gone * 1.2));
            double[][] path = rope(hand, end, (let < 0 ? 0.02 + 0.10 * (1 - strain) : 0.8 * gone) + shake, let < 0 ? 0.10 * (1 - u) : 0.35 * gone, c.t, 26);
            double fat = (0.27 + 0.10 * (1 - strain)) * (1 - gone * 0.8);
            gum(s, MODEL, path, k -> (c.mine ? 0.35 + 0.65 * Math.min(1, k * 3) : 1) * fat * (1 - strain * Math.pow(Math.sin(Math.PI * k), 1.5)) * (1 + 0.10 * Math.sin(k * 23 + c.t * 18)), tint, shine, 0.35 + 0.4 * strain);
            for (int k = 1; k < 6 && let < 0 && c.t > STICK; k++) { // lo que gotea
                double[] p = path[k * 4];
                double drop = (c.t * 1.7 + AuraPainter.rnd(c.seed, k)) % 1;
                s.bone(MODEL, "drip", mul(move(p[0], p[1] - 0.10 - 0.25 * drop, p[2]), scale(PX * 0.7, PX * (0.5 + 0.9 * drop), PX * 0.7)), tint, shine, 0.35);
            }
        }
        double knob = 1 - gone;
        s.held(c.mine);
        if (knob > 0) s.bone(MODEL, "knob", mul(facing(hand, sub(goal, hand), c.t * 2), scale(PX * (c.mine ? 0.30 : 0.75) * (0.4 + 0.6 * knob) * (1 + 0.12 * Math.sin(c.t * 30) * Math.exp(-c.t * 5)))), tint, shine, 0.45);
        s.held(false);
        double stuck = c.t - STICK, squash = stuck < 0 ? 0 : snap(stuck / 0.10);
        if (let < 0) s.bone(MODEL, "knob", mul(facing(tip, sub(goal, hand), 0), scale(PX * (0.95 + 0.55 * squash), PX * (0.95 + 0.55 * squash), PX * (stuck < 0 ? 1.4 : 0.55))), tint, shine, 0.45);
        else if (gone < 0.6) flecks(s, c, goal, 6, 3, (float) (1 - gone / 0.6), 1);
        if (stuck < 0) return;
        // Salpica al pegarse.
        for (int k = 0; k < 9; k++) {
            double a = k * 0.7 + AuraPainter.rnd(c.seed + k, 1), v = 1.6 + 1.6 * AuraPainter.rnd(c.seed + k, 2);
            float[] f = fall((float) goal[1], (float) (Math.sin(a) * v + 1.2), (float) s.floor(goal[0], goal[2]) + 0.06F, (float) stuck);
            double left = 1 - span(stuck, 0.45, 0.75);
            double[] side = norm(cross(sub(goal, hand), new double[] {0, 1, 0}));
            double[] p = add(new double[] {goal[0], f[0], goal[2]}, side, Math.cos(a) * v * f[1]);
            if (left > 0) s.bone(MODEL, "drip", mul(mul(move(p), turn(k, f[1] * 6, 0)), scale(PX * 0.75 * left)), tint, shine, 0.4);
        }
        flash(s, c, goal, 0.6, 0.35, 1, stuck);
        // El tirón: rayas detrás de quien sale volando, y el polvo de donde estaba.
        double ago = c.t - PULL;
        if (ago < 0 || ago > 0.7) return;
        if (!c.mine) for (int k = 0; k < 7; k++) {
            double[] back = norm(sub(hand, goal)), p = add(add(c.feet, new double[] {0, 0.3 + 0.24 * k, 0}, 1), norm(cross(back, new double[] {0, 1, 0})), 0.8 * (AuraPainter.rnd(c.seed + k, 6) - 0.5));
            streak(s, add(p, back, 0.4), add(p, back, 0.4 + 1.8 * (1 - ago / 0.7)), 0.035, c.pale(), 0.8 * (1 - ago / 0.7));
        }
        ring(s, new double[] {0, s.floor(0, 0), 0}, 9, 0.3, 0.8, 0.30, 0x9A8C78, 3, ago / 0.6);
    }
}
