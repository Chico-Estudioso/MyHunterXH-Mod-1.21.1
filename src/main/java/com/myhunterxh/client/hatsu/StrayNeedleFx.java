package com.myhunterxh.client.hatsu;

import java.util.List;
import java.util.Map;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Aguja (Mau del Manipulador): la de una brújula. Lanzar: sale del dedo con su hilo detrás. Golpear: se le clava en la muñeca, la pulsera se cierra y el hilo se suelta. Dura: tiembla buscando el norte, que es quien la
 * lanzó. Cuando va a pegar ({@code mode} 1, que sustituye al primero): da dos vueltas y media, se para de lado y le lleva el brazo; un hilo marca adónde se va el golpe. Desaparecer: la pulsera se desata.
 * {@link Cast#target} es quien la lleva. Con {@code mode} 1, {@link Cast#others} puede traer a quien se lleva el golpe.
 */
public final class StrayNeedleFx extends HatsuFx {

    static final String MODEL = "stray_needle";
    /** Cuándo llega, cuándo suelta el hilo, lo que tarda en girar y lo que tarda en irse. */
    static final double HITS = 0.13, CUT = 0.24, SPINS = 0.16, GONE = 0.40, THIN = 0.045;

    @Override public boolean turns() { return true; }
    @Override public boolean renews() { return true; }
    @Override public boolean springs(int mode) { return mode == 1; }
    @Override public boolean busy(Cast c) { return c.mode == 0 && c.t < 0.45; }
    @Override public double ends(Cast c) { return (c.mode == 1 ? 0.5 : Math.max(c.lasts, 0.5)) + GONE; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return (cue.when() == When.AGAIN || cue.at() == 0.004 || cue.at() == SPINS) == (mode == 1); }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.fishing_bobber.throw", 0.7F, 1.9F), new Cue(When.LOOSE, HITS, "entity.arrow.hit", 0.8F, 1.8F), new Cue(When.LOOSE, CUT, "block.tripwire.detach", 0.7F, 1.6F),
            new Cue(When.LOOSE, 0.004, "entity.fishing_bobber.retrieve", 1.0F, 1.8F), new Cue(When.LOOSE, SPINS, "entity.player.attack.sweep", 0.7F, 1.5F));

    @Override public Look aura(Cast c) { return c.mode != 0 || c.t < 0 || c.t > 0.35 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.16 * (1 - c.t / 0.35) + 0.03)); }

    private static boolean stuck(Cast c) { return c.mode == 1 || c.t >= HITS; }

    @Override public void draw(Stage s, Cast c) {
        if (c.target == null || c.t < 0 || c.t > ends(c)) return;
        boolean turned = c.mode == 1;
        double[] to = norm(new double[] {c.target[0] - c.feet[0], 0, c.target[2] - c.feet[2]}), right = {to[2], 0, -to[0]}; // le mira a él: su derecha
        double size = Math.max(0.9, c.wide / 0.3 * 0.9), spin = snap(span(c.t, 0.02, SPINS)), out = ends(c) - GONE, gone = c.t - out, left = 1 - smooth(span(gone, 0.05, GONE));
        double[] wrist = add(add(c.target, right, c.wide + 0.06), new double[] {0, c.tall * 0.80, 0}, 1), hand = c.hand(s, 1), up = {0, 1, 0};
        double point, k = c.tall / 1.05;
        // at: la muñeca; arm: hacia dónde va el brazo; face: hacia dónde mira la esfera; north: lo que es «arriba» en ella.
        double[] at, arm, face, north;
        if (turned) { // el brazo sube a pegar y ella se lo lleva de lado
            double a = 1.15 * spin;
            arm = add(scaled(to, -Math.cos(a)), right, Math.sin(a));
            at = add(add(add(c.target, right, c.wide + 0.06), up, 1.30 * k), arm, 0.50 * k);
            face = norm(add(scaled(to, -0.75), up, 0.66));
            north = norm(sub(right, scaled(face, dot(right, face))));
            point = Math.PI / 2 + 2.25 * 2 * Math.PI * (1 - spin) + 0.35 * Math.exp(-Math.max(0, c.t - SPINS) * 11) * Math.sin(Math.max(0, c.t - SPINS) * 48) * (c.t > SPINS ? 1 : 0) - Math.PI / 2;
        } else {
            double go = span(c.t, 0, HITS), after = c.t - HITS;
            at = lerp(hand, wrist, go * go * (3 - 2 * go));
            // Tiembla, y de vez en cuando da un respingo.
            double jerk = after < 0 ? 0 : Math.exp(-((c.t * 1.0) % 1.1) * 7) * Math.sin(c.t * 40) * 0.5;
            arm = scaled(up, -1);
            face = norm(add(add(scaled(to, -0.80), right, 0.50), up, 0.35));
            north = norm(sub(up, scaled(face, dot(up, face))));
            point = after < 0 ? 0 : 1.3 * Math.exp(-after * 7) * Math.cos(after * 34) + 0.16 * Math.sin(c.t * 8.6) + jerk * span(after, 0.3, 0.5);
            if (after < 0) { north = norm(sub(wrist, hand)); face = norm(cross(cross(north, up), north)); }
        }
        double drop = gone > 0 ? 3.2 * gone * gone : 0;
        double big = PX * size * left * (turned ? 1 : 0.5 + 0.5 * span(c.t, 0, HITS));
        double[] low = {at[0], at[1] - drop, at[2]}, side = cross(north, face), dial = add(low, face, stuck(c) ? 0.17 * size + 0.5 * Math.max(0, gone) : 0);
        double lit = turned ? Math.max(0.5, 1 - span(c.t, 0.2, 0.5)) : Math.max(Math.exp(-Math.max(0, c.t - HITS) * 6), 0.35 + 0.25 * Math.sin(c.clock * 8.6));
        boolean stuck = stuck(c);
        for (Map.Entry<String, float[]> b : s.bones(MODEL).entrySet()) {
            float[] p = b.getValue();
            boolean cuff = b.getKey().equals("cuff");
            if (left <= 0 || cuff && !stuck) continue;
            // La pulsera se queda con la muñeca: se cierra al llegar y al irse se abre.
            double shut = cuff ? (turned ? 1 : 1 + 0.9 * Math.exp(-(c.t - HITS) * 18)) * (1 + 0.8 * Math.max(0, gone)) : 1;
            double[] own = cuff ? mul(facing(low, arm, 0), scale(big * shut)) : mul(mul(axes(side, face, north, dial), scale(big * 1.12)), mul(turn(0, point, 0), move(0, p[1] - 17.5, 0)));
            Braid.bone(s, c, MODEL, b.getKey(), own, lit);
        }
        if (!turned) {
            // El hilo con el que sale: tenso, y al soltarse vuelve al dedo.
            double back = span(c.t, CUT, CUT + 0.12);
            if (back < 1) Braid.cord(s, c, Braid.taut(hand, lerp(at, hand, snap(back)), THIN, Braid.hum(c.t - HITS, 0.10), c.t), THIN, c.t < HITS ? -1 : 1 - span(c.t, HITS, CUT), 1 - 0.5 * back);
            Braid.wisps(s, c, wrist, 8, 3.2, 20, c.t - HITS);
            double ring = c.t - HITS;
            if (ring > 0 && ring < 0.25) hoop(s, c, wrist, 0.16 + 1.4 * ring, 0.025, 1 - ring / 0.25);
        } else {
            // El barrido que deja al girar, y el hilo hacia donde se va el golpe.
            double r = 0.56 * size, seen = 1 - span(c.t, SPINS, SPINS + 0.16);
            if (seen > 0) {
                double[] tip = way(axes(side, face, north, dial), new double[] {-Math.sin(point), 0, -Math.cos(point)}), back = cross(tip, face);
                line(s, arc(dial, tip, back, r, 0, 0.62 * spin, 18), 0.05 * seen, c.pale(), seen);
                line(s, arc(dial, tip, back, r * 0.94, 0.5, 0.5 + 0.62 * spin, 18), 0.03 * seen, c.vivid(), seen);
            }
            double go = span(c.t, SPINS, SPINS + 0.07), keep = 1 - smooth(span(c.t, 0.38, 0.6));
            if (go > 0 && keep > 0) {
                double[] end = c.others.length > 0 && c.others[0] != null ? c.others[0] : add(at, right, 1.9);
                Braid.cord(s, c, Braid.taut(at, lerp(at, end, go), THIN, Braid.hum(c.t - SPINS - 0.07, 0.16), c.t), THIN, span(c.t, SPINS, SPINS + 0.14) % 1, keep);
                Braid.wisps(s, c, end, 8, 3.6, 40, c.t - SPINS - 0.07);
            }
        }
        if (gone > 0) flecks(s, c, at, 6, 33, (float) left, 1);
    }
}
