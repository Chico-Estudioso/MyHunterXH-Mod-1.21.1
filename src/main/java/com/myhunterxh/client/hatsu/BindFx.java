package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Cadena de Nen. Lanzar: la mano al suelo y una raja de luz que corre hasta el otro. Golpear: tres argollas brotan a su alrededor, de cada una sale una cadena y le cierra un grillete. Dura: tiran
 * de él hacia abajo, tensas, lo que esté clavado. Desaparecer: saltan una detrás de otra y caen.
 */
public final class BindFx extends HatsuFx {

    static final String MODEL = "nen_chain";
    /** Cuándo llega la raja, cuándo están fuera las argollas y cuándo se cierran los grilletes. */
    static final double RUN = 0.12, POP = 0.20, SHUT = 0.34, FADE = 0.8, STEP = 6.6, SIZE = 0.62;

    /** Cuándo se suelta: lo que lo tiene clavado cuenta desde que se lanza. */
    static double lets(Cast c) { return Math.max(SHUT + 0.1, c.lasts); }

    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public double ends(Cast c) { return lets(c) + FADE; }
    @Override public java.util.List<Cue> cues() { return CUES; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.grindstone.use", 0.6F, 1.5F), new Cue(When.HIT, RUN, "block.rooted_dirt.break", 1.0F, 0.7F), new Cue(When.HIT, POP, "block.chain.place", 1.2F, 0.8F),
            new Cue(When.HIT, SHUT, "block.iron_trapdoor.close", 0.8F, 1.3F), new Cue(When.HIT, SHUT + 0.04, "block.chain.hit", 1.0F, 0.6F));

    @Override public double shock(Cast c) { return c.struck == null || c.t < SHUT ? 0 : 0.2 * Math.max(0, 1 - (c.t - SHUT) / 0.2); }

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.3 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.28 * (1 - c.t / 0.3) + 0.05)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.struck == null) return;
        double end = lets(c);
        double[] at = c.target, hand = c.mine ? new double[] {-0.3 * c.side, c.feet[1], 0.9} : c.hand(s, 1);
        int tint = AuraPainter.mix(0xE6E9E6, c.rgb, 0.30F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F);
        // La raja de luz: quebrada, pegada al suelo, y se apaga por donde empezó.
        double run = span(c.t, 0, RUN), fade = span(c.t, RUN, RUN + 0.25);
        for (int k = 0; k < 14 && fade < 1; k++) {
            double a = k / 14.0, b = Math.min(run, (k + 1) / 14.0);
            if (b <= a || a < fade) continue;
            streak(s, crack(s, c, hand, at, a), crack(s, c, hand, at, b), 0.075, c.pale(), 1);
            streak(s, crack(s, c, hand, at, b), crack(s, c, hand, at, a), 0.13, c.vivid(), 0.6);
        }
        if (c.t < RUN) return;
        cracks(s, c, at[0], at[2], 5, 6, (float) span(c.t, RUN, SHUT), (float) (0.35 + 0.65 * Math.exp(-(c.t - RUN) * 5)) * (float) (1 - span(c.t, end, end + 0.3)), 1 - span(c.t, end, ends(c)));
        double yank = c.t < SHUT ? 0 : Math.exp(-(c.t - SHUT) * 9), strain = 0.02 * Math.sin(c.t * 47) * (0.4 + 0.6 * Math.max(0, Math.sin(c.t * 2.6)));
        for (int k = 0; k < 3; k++) {
            double turn = 0.5 + k * 2.0944, off = end + 0.16 * k, gone = c.t - off, pop = snap(span(c.t, RUN + 0.02 * k, POP + 0.02 * k)), left = 1 - span(gone, 0.25, FADE - 0.32);
            double[] way = {Math.sin(turn), 0, Math.cos(turn)}, stake = add(at, way, 1.35);
            stake[1] = s.floor(stake[0], stake[2]);
            // La argolla, que sale de la tierra.
            if (left > 0) s.bone(MODEL, "stake", mul(mul(move(stake[0], stake[1] - 0.32 * (1 - pop), stake[2]), turn(0, turn, 0)), scale(PX * 0.95 * (0.3 + 0.7 * left))), tint, shine, 0.35 + 0.65 * Math.exp(-(c.t - RUN) * 6));
            puff(s, add(stake, new double[] {0, 0.15, 0}, 1), 0.26, 0x9A8C78, k, (int) ((c.t - RUN) * AuraPainter.BEATS));
            if (c.t < POP) continue;
            double go = span(c.t, POP + 0.02 * k, SHUT), up = c.tall * new double[] {1.35, 0.92, 0.42}[k], r = c.wide + 0.10;
            double[] grip = {at[0] + way[0] * r, at[1] + up, at[2] + way[2] * r}, top = add(stake, new double[] {0, 0.34, 0}, 1);
            // Sube de más, por encima de él, y cae cerrándose.
            double[] tip = go < 1 ? bend(top, add(top, new double[] {0, 1, 0}, 1.6), add(grip, new double[] {way[0] * 0.5, 1.3, way[2] * 0.5}, 1), grip, go) : grip;
            if (gone < 0) {
                chain(s, c, MODEL, chained(top, tip, go < 1 ? 0.25 : 0.02 + 0.10 * yank * Math.sin(c.t * 90) + strain), STEP, SIZE, x -> 1, tint, shine, 0.30 + 0.7 * Math.exp(-(c.t - SHUT) * 5));
                if (go >= 1) for (int n = 0; n < 2; n++) ringed(s, c, at, up, r, turn, n, tint, shine);
            } else if (left > 0) { // suelta: los eslabones caen donde estaban
                for (double[][] p : steps(chained(top, tip, 0.05), STEP * PX * SIZE)) {
                    float[] f = fall((float) p[0][1], 0.6F, (float) stake[1] + 0.05F, (float) gone);
                    s.bone(MODEL, "link", mul(facing(new double[] {p[0][0] + way[0] * 0.4 * f[1], f[0], p[0][2] + way[2] * 0.4 * f[1]}, add(p[1], way, 3 * f[1]), p[0][1] * 9), scale(PX * SIZE * (0.4 + 0.6 * left))), tint, shine, 1 - 0.7 * left);
                }
                flecks(s, c, tip, 5, k * 9, (float) left, 1);
            }
            if (c.t >= SHUT) flash(s, c, grip, 0.42, 0.25, k, c.t - SHUT);
        }
        if (c.t > SHUT) ring(s, new double[] {at[0], s.floor(at[0], at[2]), at[2]}, 9, 0.4, 0.9, 0.28, 0x9A8C78, 5, (c.t - SHUT) / 0.6); // el tirón hacia abajo
    }

    /** Medio grillete, cerrado alrededor de él. */
    private static void ringed(Stage s, Cast c, double[] at, double up, double r, double turn, int half, int tint, int shine) {
        for (int i = 0; i < 6; i++) {
            double a = turn + (half * 6 + i + 0.5) / 12 * 6.2832;
            double[] p = {at[0] + Math.sin(a) * r, at[1] + up, at[2] + Math.cos(a) * r};
            s.bone(MODEL, "link", mul(facing(p, new double[] {Math.cos(a), 0, -Math.sin(a)}, Math.PI / 2), scale(PX * 0.62, PX * 0.8, PX * r * 1.18)), tint, shine, 0.35);
        }
    }

    private static double[][] chained(double[] a, double[] b, double sag) { return rope(a, b, sag, 0, 0, 10); }

    private static double[] crack(Stage s, Cast c, double[] from, double[] to, double u) {
        double[] p = lerp(from, to, u), side = norm(cross(sub(to, from), new double[] {0, 1, 0}));
        p = add(p, side, (AuraPainter.rnd(c.seed + (int) Math.round(u * 14), 4) - 0.5) * 0.7 * Math.sin(Math.PI * u));
        p[1] = s.floor(p[0], p[2]) + 0.05;
        return p;
    }
}
