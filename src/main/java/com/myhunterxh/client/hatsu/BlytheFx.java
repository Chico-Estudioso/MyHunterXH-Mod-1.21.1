package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Doctor Blythe. Cargar: detrás de ti, unos hilos que suben del suelo van tejiendo a una enfermera altísima y sin cara, y una línea de puntos dice hasta dónde llega. Lanzar: se inclina por encima de
 * ti y clava la aguja en el suelo. Golpear: la costura corre por el borde justo de lo que cura, se cierra al otro lado y se tensa; a cada uno de los tuyos le llega su hilo, con dos puntadas en el
 * pecho. Desaparecer: corta los hilos con las tijeras y ella misma se desteje.
 */
public final class BlytheFx extends HatsuFx {

    static final String MODEL = "doctor_blythe";
    /** Cuándo clava la aguja, cuándo se cierra la costura, cuándo corta y cuándo empieza a destejerse. */
    static final double STAB = 0.20, SEWN = 0.62, SNIP = 1.35, UNDO = 1.65, FADE = 0.85, SIZE = 1.42, BACK = 1.55;

    @Override public boolean busy(Cast c) { return c.t < SNIP; }
    @Override public double ends(Cast c) { return UNDO + FADE; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.CHARGE, 0.05, "block.wool.place", 0.8F, 0.6F), new Cue(When.CHARGE, 0.5, "block.wool.place", 0.9F, 0.8F), new Cue(When.CHARGE, 1, "entity.sheep.shear", 0.9F, 0.7F), new Cue(When.LOOSE, STAB, "item.trident.hit_ground", 0.7F, 1.6F),
            new Cue(When.LOOSE, STAB + 0.05, "entity.fishing_bobber.throw", 0.9F, 0.7F), new Cue(When.LOOSE, SEWN, "block.amethyst_block.chime", 1.3F, 0.8F), new Cue(When.LOOSE, SEWN + 0.1, "entity.player.levelup", 0.35F, 1.5F), new Cue(When.LOOSE, SNIP, "entity.sheep.shear", 1.2F, 1.2F));

    @Override public Look aura(Cast c) {
        if (c.since < 0 || c.t > SNIP) return new Look(c.feet, c.stance, 0);
        if (c.t < 0) return new Look(c.feet, c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS), 0, c.focus(1, 0.14 + 0.12 * c.charge));
        return new Look(c.feet, AuraPainter.Shape.REN, 0);
    }

    /** Hasta dónde cura con esa carga. */
    static double reach(Cast c) { return c.reach > 0 ? c.reach : 8 + 4 * c.charge; }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        boolean loose = c.t >= 0;
        double come = loose ? Math.max(c.charge, span(c.t, 0, 0.12)) : c.charge, undo = span(c.t, UNDO, UNDO + FADE), radius = loose ? reach(c) : 8 + 4 * c.charge;
        double[] feet = c.feet, foot = {feet[0], feet[1], feet[2] - BACK};
        foot[1] = s.floor(foot[0], foot[2]);
        double[] tip = c.mine ? stabbed(s, c) : nurse(s, c, foot, come, undo);
        if (!loose) { // hasta dónde llegará
            int many = 46;
            for (int k = 0; k < many; k++) if ((k + c.beat / 3) % 2 == 0) stitch(s, c, feet, radius, k / (double) many, (k + 0.55) / many, 0.02, 0.022, 0.35 + 0.3 * come);
            return;
        }
        // La costura: sale de la aguja, corre por los dos lados y se cierra enfrente.
        double[] hit = stabbed(s, c);
        double run = span(c.t, STAB, SEWN), tight = c.t < SEWN ? 0 : Math.exp(-(c.t - SEWN) * 6), cut = span(c.t, SNIP, SNIP + 0.5), stay = 1 - cut;
        if (c.t >= STAB) {
            flash(s, c, add(hit, new double[] {0, 0.2, 0}, 1), 1.1, 0.2, 2, c.t - STAB);
            cracks(s, c, hit[0], hit[2], 3, 4, (float) span(c.t, STAB, STAB + 0.12), (float) stay, stay);
            thread(s, c, rope(hit, ground(s, feet, radius, 0), -0.05, 0.10 * (1 - run), c.t, 14), 0.026, stay * span(c.t, STAB, STAB + 0.06));
            int many = (int) (radius * 7);
            for (int side = -1; side < 2; side += 2) for (int k = 0; k < many / 2; k++) {
                double u = (k + 0.5) / many;
                if (u * 2 > run) break;
                double jump = 0.10 + 0.22 * Math.exp(-Math.pow((run - u * 2) * 9, 2)) + 0.10 * tight, fade = k % 2 == 0 ? 1 : 0.8;
                stitch(s, c, feet, radius - 0.12 + 0.24 * (k % 2), side * k / (double) many, side * (k + 0.72) / many, jump, 0.034, fade * stay);
                if (k % 2 == 0) { // las cruces de la costura
                    double a = side * (k + 0.36) / many;
                    streak(s, ground(s, feet, radius - 0.42, a), ground(s, feet, radius + 0.42, a + 0.22 / many), 0.045, c.pale(), 0.9 * stay);
                }
            }
            if (run < 1) for (int side = -1; side < 2; side += 2) { double[] p = ground(s, feet, radius, side * run / 2); s.sprite(add(p, new double[] {0, 0.25, 0}, 1), 0.42, 0.42, DomeFx.core(c), 0xFFFFFF, 1); }
        }
        if (c.t >= SEWN) {
            double ago = c.t - SEWN;
            wave(s, c, feet, radius, ago);
            if (ago < 0.8) hoop(s, c, new double[] {feet[0], feet[1] + 0.15 + 0.5 * ago, feet[2]}, radius, 0.16 * (1 - ago / 0.8), 1 - ago / 0.8);
            flash(s, c, add(ground(s, feet, radius, 0.5), new double[] {0, 0.4, 0}, 1), 1.0, 0.2, 5, ago);
            for (int k = 0; k < 22 && ago < 1.2; k++) { double a = k * 2.399, d = radius * Math.sqrt((k + 0.5) / 22); flecks(s, c, new double[] {feet[0] + Math.sin(a) * d, feet[1] + 0.2, feet[2] + Math.cos(a) * d}, 2, k * 3, (float) (1 - ago / 1.2), 0.8F); }
        }
        // A cada uno, su hilo. El primero, quien lo lanza.
        double[][] all = new double[c.others.length + (c.target == null ? 1 : 2)][];
        System.arraycopy(c.others, 0, all, 0, c.others.length);
        if (c.target != null) all[c.others.length] = c.chest();
        all[all.length - 1] = add(feet, new double[] {0, 1.05, 0}, 1);
        for (int k = 0; k < all.length; k++) {
            double go = smooth(span(c.t, STAB + 0.12 + 0.05 * k, SEWN - 0.06 + 0.05 * k));
            boolean own = k == all.length - 1;
            if (go <= 0 || own && c.mine) continue;
            double[] from = c.t < SNIP ? tip : lerp(tip, all[k], 0.35 * cut), chest = add(all[k], norm(sub(from, all[k])), 0.32), end = lerp(from, chest, go);
            double sag = go < 1 ? -0.5 * (1 - go) : 0.12 + (c.t < SNIP ? 0 : 1.1 * cut);
            double[][] path = rope(from, end, sag, 0.25 * (1 - go), c.t, 16);
            if (cut < 1) thread(s, c, path, 0.020, c.t < SNIP ? 1 : 1 - cut);
            if (go >= 1 && c.t < SNIP) for (int n = 0; n < 2; n++) { // la cura corre por el hilo
                double u = (c.t * 2.6 + 0.5 * n + 0.2 * k) % 1;
                s.sprite(path[(int) (u * 15.99)], 0.17, 0.17, DomeFx.core(c), 0xFFFFFF, 1);
            }
            double sewn = c.t - (SEWN - 0.06 + 0.05 * k), still = 1 - span(c.t, UNDO, UNDO + 0.5);
            if (sewn < 0) continue;
            flash(s, c, chest, 0.75, 0.15, 20 + k, sewn);
            for (int n = 0; n < 2 && still > 0; n++) { // dos puntadas cruzadas
                double w = 0.17 * snap(span(sewn, 0.06 * n, 0.06 * n + 0.10)), v = n == 0 ? 1 : -1;
                double[] a = add(add(chest, s.right(), -w), s.up(), -w * v), b = add(add(chest, s.right(), w), s.up(), w * v);
                if (w > 0) thread(s, c, new double[][] {add(a, s.ahead(), -0.12), add(b, s.ahead(), -0.12)}, 0.026, still);
            }
            flecks(s, c, add(all[k], new double[] {0, -0.4, 0}, 1), 9, 60 + k * 9, (float) Math.max(0, 1 - sewn / 1.4), 0.7F);
        }
    }

    /** El suelo delante de quien lo lanza, donde se clava la aguja. */
    private static double[] stabbed(Stage s, Cast c) {
        double x = c.feet[0] - 0.55, z = c.feet[2] + 1.15;
        return new double[] {x, s.floor(x, z), z};
    }

    /** Un punto del borde, de 0 a 1: el 0 cae delante. */
    private static double[] ground(Stage s, double[] mid, double r, double u) {
        double x = mid[0] + Math.sin(u * 6.2832) * r, z = mid[2] + Math.cos(u * 6.2832) * r;
        return new double[] {x, s.floor(x, z) + 0.05, z};
    }

    /** Una puntada: sale del suelo, salta y vuelve a entrar. */
    private static void stitch(Stage s, Cast c, double[] mid, double r, double from, double to, double high, double wide, double alpha) {
        double[] a = ground(s, mid, r, from), b = ground(s, mid, r, to), m = add(lerp(a, b, 0.5), new double[] {0, high, 0}, 1);
        thread(s, c, new double[][] {a, m, b}, wide, alpha);
    }

    /**
     * Ella. Devuelve dónde está la punta de su aguja.
     *
     * @param come lo que lleva tejida, de 0 a 1, y {@code undo}, lo que lleva destejida
     */
    private static double[] nurse(Stage s, Cast c, double[] foot, double come, double undo) {
        boolean loose = c.t >= 0;
        double lean = !loose ? 0.05 * Math.sin(c.since * 1.6) : smooth(span(c.t, 0.02, STAB)) * (1 - 0.65 * smooth(span(c.t, SEWN, SNIP))), stab = !loose ? 0 : c.t < STAB * 0.55 ? -smooth(c.t / (STAB * 0.55)) : c.t < STAB ? -1 + 2 * Math.pow(span(c.t, STAB * 0.55, STAB), 1.5) : 1 - 0.75 * smooth(span(c.t, SEWN, SNIP - 0.1));
        double breathe = Math.sin(c.since * 1.9), up = 0.10 + 0.05 * breathe;
        Doll d = new Doll(s, MODEL, new double[] {foot[0], foot[1] + up, foot[2]}, new double[] {0, 0, 1}, 0, SIZE, AuraPainter.mix(0xEDEAE6, c.rgb, 0.07F), AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.35F), 0.75 + 0.25 * breathe);
        java.util.function.ToDoubleBiFunction<Double, Double> part = (from, gone) -> Math.min(snap(span(come, from, from + 0.20)), 1 - span(undo, gone, gone + 0.35));
        double[] skirt = d.set("skirt", d.root, null, -0.16 * lean, 0.03 * breathe, 0, part.applyAsDouble(0.04, 0.60));
        double[] torso = d.set("torso", d.root, null, -0.62 * lean - 0.04, -0.10 * stab, 0.02 * breathe, part.applyAsDouble(0.22, 0.42));
        double[] head = d.set("head", torso, "torso", -0.45 * lean - 0.10, 0, 0.16 * Math.sin(c.since * 0.8) * (1 - lean), part.applyAsDouble(0.55, 0.05));
        double[] armR = d.set("arm_r", torso, "torso", stab < 0 ? 0.5 - 1.7 * stab : 0.5 + 0.75 * stab, 0.25, 0.22, part.applyAsDouble(0.38, 0.30)), foreR = d.set("fore_r", armR, "arm_r", stab < 0 ? 1.0 : 1.0 - 0.75 * stab, 0, -0.1, part.applyAsDouble(0.46, 0.22));
        double[] armL = d.set("arm_l", torso, "torso", 0.55 + 0.25 * lean, -0.2, -0.30, part.applyAsDouble(0.38, 0.32)), foreL = d.set("fore_l", armL, "arm_l", 1.15 + 0.08 * breathe, 0, 0.15, part.applyAsDouble(0.46, 0.24));
        double tool = part.applyAsDouble(0.68, 0.15), extra = part.applyAsDouble(0.78, 0.12);
        double[] needle = d.put("needle", foreR, new double[] {0, -13, -1.5}, -1.25, 0, 0, tool);
        // Los dos brazos finos de la espalda: las tijeras y el carrete.
        double snip = !loose ? 0.30 + 0.25 * Math.max(0, Math.sin(c.since * 5)) : c.t < SNIP - 0.12 ? 0.55 : 0.55 * (1 - span(c.t, SNIP - 0.03, SNIP + 0.03)), reach = loose ? smooth(span(c.t, SNIP - 0.35, SNIP - 0.05)) : 0;
        for (int k = -1; k < 2; k += 2) {
            double[] a = d.put("bone", torso, new double[] {3.5 * k, 8, 3.5}, 1.05 - 0.4 * reach + 0.08 * breathe, 0, -0.75 * k, extra);
            double[] b = d.put("bone", a, new double[] {0, 0, -9}, -0.35 - 0.35 * reach, -0.5 * k, 0, extra), e = d.put("bone", b, new double[] {0, 0, -9}, -0.85 - 0.45 * reach, 0.2 * k, 0, extra);
            if (k > 0) for (int n = -1; n < 2; n += 2) d.put("blade", e, new double[] {0, 0, -9}, -0.2, 0, snip * n, extra);
            else d.put("spool", e, new double[] {0, 0, -10}, c.since * (loose && c.t > STAB && c.t < SEWN ? 22 : 2), 0, 0, extra);
        }
        double[] tip = at(needle, new double[] {0, 0, -14}), spool = at(torso, new double[] {-9, 24, 0});
        if (tool > 0.9 && extra > 0.9 && undo <= 0) thread(s, c, rope(spool, at(needle, new double[] {0, 0, 4}), 0.45, 0.02, c.since, 12), 0.013, 0.9); // del carrete a la aguja
        // Los hilos que la tejen, dando vueltas por donde va, y los que se la llevan.
        double busy = loose ? undo > 0 ? 1 - undo : 0 : 1 - span(come, 0.96, 1), line = loose ? 1 - undo : come, tall = 4.3 * line;
        if (busy > 0) for (int k = 0; k < 5; k++) {
            double a = k * 1.2566 + c.since * 5, w = 0.95 - 0.45 * line;
            thread(s, c, coil(foot, w, Math.max(0, tall - 1.1), tall + 0.1, 0.55, a, 9), 0.017, busy);
            thread(s, c, new double[][] {{foot[0] + Math.sin(a * 0.4 + k) * 1.1, foot[1], foot[2] + Math.cos(a * 0.4 + k) * 0.9}, {foot[0] + Math.sin(a) * w, foot[1] + Math.max(0, tall - 1.1), foot[2] + Math.cos(a) * w}}, 0.010, busy * 0.8);
        }
        if (undo > 0) for (int k = 0; k < 4; k++) flecks(s, c, add(foot, new double[] {0, 0.6 + k, 0}, 1), 6, 90 + k * 7, (float) (1 - undo), 0.8F);
        return tip;
    }
}
