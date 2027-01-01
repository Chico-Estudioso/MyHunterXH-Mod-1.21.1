package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Dentellada. Lanzar: de quien lanza sale una mandíbula, solo el hueso y los dientes, que crece por el camino y se abre de par en par delante del otro. Se queda quieta un instante. Golpear: se cierra de golpe, tira a un
 * lado y a otro y se suelta. Desaparecer: vuelve con quien la lanzó por un hilo rojo, más gordo cuanto más herido estaba, y lo que trae se le queda.
 */
public final class BiteFx extends HatsuFx {

    static final String MODEL = "dentellada";
    /** Cuándo está abierta, cuándo se cierra, cuándo suelta, cuándo ha vuelto y cuándo no queda nada. */
    static final double WIDE = 0.11, SNAP = 0.20, TEAR = 0.56, HOME = 0.92, GONE = 1.55;
    private static final int BONE = 0xFFF0D2, GUM = 0xD0283A, TOOTH = 0xFFFDF4, RED = AuraPainter.BLOOD;

    @Override public double ends(Cast c) { return GONE; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < HOME; }
    @Override public double hands() { return 0.6; }
    @Override public double shock(Cast c) { double u = c.t - SNAP; return u < 0 ? 0 : 0.55 * Math.max(0, 1 - u / 0.28); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.hoglin.angry", 0.6F, 0.7F), new Cue(When.LOOSE, WIDE, "block.bone_block.step", 1.2F, 0.5F), new Cue(When.LOOSE, SNAP, "entity.evoker_fangs.attack", 1.2F, 0.7F),
            new Cue(When.HIT, SNAP, "block.bone_block.break", 1.3F, 0.7F), new Cue(When.HIT, SNAP + 0.14, "entity.fox.bite", 1.2F, 0.6F), new Cue(When.HIT, SNAP + 0.27, "entity.fox.bite", 1.2F, 0.55F), new Cue(When.LOOSE, TEAR, "entity.player.attack.sweep", 0.7F, 0.6F),
            new Cue(When.LOOSE, HOME, "entity.generic.drink", 0.9F, 0.8F), new Cue(When.LOOSE, HOME + 0.06, "block.amethyst_block.chime", 0.8F, 0.7F));

    @Override public Look aura(Cast c) {
        double fed = c.t < HOME ? 0 : (0.20 + 0.35 * c.charge) * (1 - span(c.t, HOME, GONE));
        return fed <= 0 || c.body == null ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(c.body[1], new double[] {0, 5, -1}, fed));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > GONE) return;
        Cast red = c.dyed(RED);
        double[] way = norm(new double[] {c.aim[0], 0, c.aim[2]}), prey = c.struck == null || c.wall ? add(add(c.feet, new double[] {0, 1.3, 0}, 1), c.aim, Math.max(2, c.reach)) : add(c.chest(), new double[] {0, 0.10, 0}, 1);
        double[] mine = c.mine ? add(add(s.eye(), s.up(), -0.75), s.ahead(), 0.5) : add(c.feet, new double[] {0, 1.25, 0}, 1);
        if (c.struck != null && !c.wall) { double[] d = {prey[0] - c.feet[0], 0, prey[2] - c.feet[2]}; if (length(d) > 0.3) way = norm(d); }
        double full = 1.72 + 0.35 * clamp((c.tall - 1.05) / 1.5), out = smooth(c.t / WIDE), home = smooth(span(c.t, TEAR, HOME)), fed = c.t - HOME;
        // La boca se cierra con el otro dentro: la bisagra queda de este lado.
        double[] held = add(prey, way, 7.5 * PX * full * -1);
        double shake = c.t > SNAP && c.t < TEAR ? Math.sin((c.t - SNAP) * 24) * (1 - span(c.t, SNAP + 0.1, TEAR) * 0.6) : 0;
        double[] right = norm(cross(way, new double[] {0, 1, 0})), from = add(mine, way, 0.5);
        double[] at = c.t < WIDE ? lerp(from, add(held, way, -0.15), out) : add(c.t < TEAR ? held : lerp(held, mine, home), right, 0.16 * shake);
        if (c.t >= WIDE && c.t < SNAP) at = add(at, way, -0.15 + 0.02 * Math.sin(c.t * 160));
        if (home > 0 && home < 1) at[1] += 0.45 * Math.sin(Math.PI * home);
        double size = full * (c.t < WIDE ? 0.25 + 0.75 * out : 1 - 0.80 * home) * (1 - span(fed, 0, 0.10));
        double open = c.t < WIDE ? 0.25 + 0.75 * out : c.t < SNAP ? 1 + 0.10 * smooth((c.t - WIDE) / (SNAP - WIDE)) : Math.max(0, 1 - (c.t - SNAP) / 0.035) + 0.10 * Math.exp(-Math.pow((c.t - SNAP - 0.07) / 0.03, 2)) + 0.06 * Math.abs(shake);
        if (c.t > TEAR) open = 0.16 * Math.abs(Math.sin((c.t - TEAR) * 16)) * (1 - home);
        if (size > 0.03) jaw(s, c, at, way, size, open, 0.16 * shake, 0.30 * shake);

        thread(s, c, red, prey, mine, at, home);
        if (c.t < WIDE + 0.05 && !c.mine) flash(s, c, from, 0.7, 0.3, 2, c.t);
        ring(s, new double[] {held[0], s.floor(held[0], held[2]), held[2]}, 9, 0.3, 1.0, 0.26, 0xA8977F, 4, (c.t - WIDE) / 0.4);
        double bit = c.t - SNAP;
        if (bit >= 0) clash(s, c, red, prey, right, bit);
        if (fed < 0) return;
        // Lo que trae se le queda: más, cuanto más hondo ha mordido.
        flash(s, red, mine, 0.6 + 0.8 * c.charge, 0.5, 9, c.mine ? -1 : fed);
        int laps = 2 + Math.round(2 * c.charge);
        if (!c.mine) for (int k = 0; k < laps; k++) { double u = span(fed, 0.07 * k, 0.07 * k + 0.36); if (u > 0 && u < 1) hoop(s, red, add(c.feet, new double[] {0, 1.25 - 1.15 * u + 0.1 * k, 0}, 1), 0.44 + 0.10 * Math.sin(u * 3.1), 0.05 + 0.04 * c.charge, 1 - u * u); }
        if (!c.mine) for (int k = 0; k < 3; k++) flecks(s, red, add(c.feet, new double[] {0, 0.3 + 0.55 * k, 0}, 1), 3 + Math.round(5 * c.charge), 80 + k * 11, (float) (1 - span(fed, 0, GONE - HOME)), 1);
    }

    /** Las dos mitades, cada una con su hueso, su encía y sus dientes, abiertas lo mismo hacia arriba que hacia abajo. */
    private static void jaw(Stage s, Cast c, double[] at, double[] way, double size, double open, double yaw, double roll) {
        double k = c.mine ? 0.85 : 1;
        double[] m = mul(mul(facing(at, way, 0), turn(0, yaw, roll)), scale(PX * size * k));
        int glow = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.6F);
        double lit = 0.16 + 0.5 * Math.exp(-Math.abs(c.t - SNAP) * 18);
        for (int side = 0; side < 2; side++) {
            String half = side == 0 ? "arriba" : "abajo";
            double[] own = mul(m, turn(side == 0 ? 0.62 * open : -0.78 * open, 0, 0));
            s.bone(MODEL, half, own, BONE, glow, lit * 0.6);
            s.bone(MODEL, "encia_" + half, own, GUM, glow, lit * 0.5);
            s.bone(MODEL, "dientes_" + half, own, TOOTH, 0xFFFFFF, lit);
        }
    }

    /** El hilo: de lo mordido a quien muerde. Va creciendo mientras tira y se recoge al volver. */
    private static void thread(Stage s, Cast c, Cast red, double[] prey, double[] mine, double[] jaw, double home) {
        double grow = span(c.t, SNAP + 0.04, TEAR), left = 1 - span(c.t, HOME - 0.04, HOME + 0.14);
        if (grow <= 0 || left <= 0) return;
        double wide = (0.014 + 0.036 * c.charge) * left;
        double[] far = lerp(prey, mine, smooth(span(c.t, TEAR + 0.22, HOME + 0.1)));
        double[][] path = rope(mine, lerp(mine, far, smooth(grow)), 0.10 + 0.20 * (1 - grow), 0.10 + 0.08 * c.charge, c.t * 0.35, 18);
        strand(s, red, path, wide, 0.95);
        if (c.charge > 0.35) { // con mucha hambre, otro alrededor
            double[][] twin = new double[path.length][];
            double[][] side = sides(norm(sub(prey, mine)));
            for (int i = 0; i < path.length; i++) { double a = i * 0.9 - c.t * 14, r = 0.10 + 0.10 * c.charge; twin[i] = add(add(path[i], side[0], Math.cos(a) * r), side[1], Math.sin(a) * r); }
            strand(s, red, twin, wide * 0.45, 0.9);
        }
        int beads = 3 + Math.round(5 * c.charge); // los tragos que van llegando
        for (int k = 0; k < beads; k++) {
            double u = 1 - ((c.t * 2.3 + k / (double) beads) % 1);
            int i = Math.min(path.length - 2, (int) (u * (path.length - 1)));
            double[] p = lerp(path[i], path[i + 1], u * (path.length - 1) - i);
            double away = length(sub(p, s.eye())), half = (wide * 1.7 + 0.02) * (c.mine ? clamp(away / 4) : 1);
            if (c.mine && away < 0.9) continue;
            s.sprite(p, half, half, plain(k % 2 == 0 ? red.vivid() : red.pale()), 0xFFFFFF, left);
        }
    }

    /** El cierre: el chispazo de los dientes, dos medias lunas de marcas y algún diente que salta. */
    private static void clash(Stage s, Cast c, Cast red, double[] prey, double[] right, double ago) {
        flash(s, c, prey, 1.0, 1.2, 1, ago);
        flash(s, red, prey, 0.6, 1.2, 3, ago - 0.13);
        flash(s, red, prey, 0.6, 1.2, 6, ago - 0.27);
        for (int k = 0; k < 14 && ago < 0.16; k++) { // el chasquido: rayas que salen de entre los dientes
            double a = k * 0.4488 + 0.2, r = 0.9 + 5 * ago + 0.3 * (k % 3);
            double[] o = add(scaled(s.right(), Math.cos(a)), s.up(), Math.sin(a) * 0.55);
            streak(s, add(prey, o, r), add(prey, o, r + 0.9 * (1 - ago / 0.16)), 0.05, k % 2 == 0 ? 0xFFFFFF : red.vivid(), 1);
        }
        double[] face = norm(sub(s.eye(), prey));
        wave(s, c, prey, scaled(s.right(), 1.9), scaled(s.up(), 1.9), ago, 0.9);
        double left = 1 - span(ago, TEAR - SNAP + 0.25, TEAR - SNAP + 0.75);
        if (ago > 0.34 && left > 0 && !(c.mine && length(sub(prey, s.eye())) < 1.6)) for (int k = 0; k < 12; k++) { // la marca, cuando ya se ha ido
            double a = k * 0.5236 + 0.26, r = 0.40;
            double[] p = add(add(add(prey, s.right(), Math.cos(a) * r * 1.15), s.up(), Math.sin(a) * r * 0.85), face, 0.45), in = add(add(p, s.right(), -Math.cos(a) * 0.13), s.up(), -Math.sin(a) * 0.13);
            streak(s, p, in, 0.05 * left, red.vivid(), left);
            streak(s, p, lerp(p, in, 0.6), 0.02 * left, 0xFFFFFF, left);
        }
        if (ago < 0.95) for (int k = 0; k < 7; k++) {
            int key = c.seed + k * 23;
            double a = AuraPainter.rnd(key, 1) * 6.2832, v = 1.4 + 2.2 * AuraPainter.rnd(key, 2);
            shard(s, c, MODEL, "diente", prey, new float[] {(float) (Math.cos(a) * v), 2.4F + 2.6F * AuraPainter.rnd(key, 3), (float) (Math.sin(a) * v)}, 0.8, (float) ago, (float) (1 - span(ago, 0.5, 0.95)), TOOTH, 0xFFFFFF);
        }
    }
}
