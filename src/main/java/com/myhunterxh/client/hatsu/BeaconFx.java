package com.myhunterxh.client.hatsu;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Baliza (Mau del Emisor). Lanzar ({@code mode} 0): vuela plegada, con las patas recogidas. Golpear ({@code mode} 1, 2 o 3, el número de la baliza; un dibujo aparte): se clava, abre las patas de una en una, se enciende y
 * un aro de guiones corre hasta donde ve. Dura: la pantalla gira despacio y por los lados salen guiones de luz. Cada aviso con el mismo número es que pasa alguien: parpadea. Desaparecer: se apaga, suelta las patas y cae.
 * {@link Cast#struck} es el centro del farol, a un tercio de bloque de la pared.
 */
public final class BeaconFx extends HatsuFx {

    static final String MODEL = "beacon";
    /** Cuándo agarra la última pata, cuándo se enciende, lo que tarda el aro en llegar, lo que parpadea y lo que tarda en irse. */
    private static final double GRIPS = 0.17, LIGHTS = 0.24, SPREAD = 0.50, WINK = 0.55, LEAVES = 0.55;

    @Override public boolean parries() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean stays() { return true; }
    @Override public double ends(Cast c) { return c.mode == 0 ? c.lasts : c.lasts + LEAVES; }
    @Override public boolean busy(Cast c) { return c.mode == 0 && c.t < 0.4; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return cue.sound().startsWith("entity") == (mode == 0); }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.ender_pearl.throw", 0.7F, 1.4F), new Cue(When.LOOSE, 0.02, "block.lantern.place", 1.0F, 1.2F), new Cue(When.LOOSE, GRIPS, "block.chain.place", 0.6F, 1.6F), new Cue(When.LOOSE, LIGHTS, "block.beacon.activate", 0.5F, 1.9F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.mode == 0 ? new com.myhunterxh.client.aura.AuraPainter.Focus[] {c.focus(1, 0.16 * Math.max(0, 1 - c.t / 0.25))} : new com.myhunterxh.client.aura.AuraPainter.Focus[0]); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        if (c.mode == 0) {
            Gleam.Flight f = Gleam.fly(s, c, 1.6, 0.03, 0, 48);
            if (f.done() >= 0) return;
            double[] at = c.body == null || c.mine ? f.at() : lerp(c.hand(s, 1), f.at(), smooth(c.t / 0.12));
            if (c.mine && length(sub(at, s.eye())) < 1.1) return;
            lamp(s, c, mul(mul(move(at), turn(c.t * 11, 0.4, 0)), scale(PX * (0.35 + 0.65 * span(c.t, 0, 0.12)))), new double[] {1, 1, 1}, 0, 0.3, 0);
            for (int k = 1; k <= 3; k++) Gleam.dash(s, c, add(at, f.way(), -0.5 * k), f.way(), 0.30 - 0.06 * k, 0.055 - 0.010 * k, 0.9);
            return;
        }
        if (c.struck == null) return;
        double over = c.t - c.lasts, left = 1 - smooth(span(over, 0.38, LEAVES));
        double[] out = wall(s, c), at = c.struck;
        // Llega de golpe, se aplasta contra la pared y vuelve
        double sink = c.t < 0.05 ? -0.10 : -0.10 * Math.exp(-(c.t - 0.05) * 16) * Math.cos((c.t - 0.05) * 34), fall = Math.max(0, over - 0.16);
        at = add(at, out, sink + 0.25 * fall);
        at[1] = Math.max(at[1] - 5.5 * fall * fall, Math.min(at[1], s.floor(at[0], at[2]) + 0.14));
        double[] fold = new double[3];
        for (int k = 0; k < 3; k++) { double own = span(c.t, 0.02 + 0.045 * k, 0.07 + 0.045 * k); fold[k] = (1 - snap(own)) + snap(span(over, 0.03 * k, 0.03 * k + 0.10)); }
        // Lo encendida que está: arranca con un fogonazo, late despacio, y cuando pasa alguien parpadea
        double lit = c.t < LIGHTS ? 0.12 : 0.55 + 0.10 * Math.sin(c.clock * 3) + 0.45 * Math.exp(-(c.t - LIGHTS) * 7), seen = WINK;
        for (double[] b : c.bites) seen = Math.min(seen, c.t - b[3]);
        boolean wink = seen >= 0 && seen < WINK;
        if (wink) lit = (int) (seen * 18) % 2 == 0 ? 1 : 0.15;
        lit *= 1 - span(over, 0, 0.10);
        double[] m = mul(mul(facing(at, out, 0), turn(-Math.PI / 2, 0, 0)), scale(PX * left));
        if (over > 0.16) m = mul(m, turn(5 * fall, 0, 3 * fall));
        if (left > 0.02) lamp(s, c, m, fold, c.clock * 1.3, lit, wink ? 0.55 : 0);
        if (over < 0.05 && c.t > LIGHTS) beams(s, c, at, m, lit, wink);
        flash(s, c, add(at, out, 0.2), 0.45, 0.2, 2, c.t - LIGHTS);
        if (wink) for (int k = 0; k < 2; k++) { // dos aros cortos, como un aviso
            double u = span(seen, 0.20 * k, 0.20 * k + 0.28);
            if (u <= 0 || u >= 1) continue;
            double[][] xy = sides(out);
            Gleam.hoop(s, c, add(at, out, 0.10), xy[0], xy[1], 0.45 + 0.75 * u, 8, 0.20 * (1 - u), 0.05 * (1 - u), 0.4 * k, 1);
        }
        // Hasta dónde ve: un aro de guiones que corre y se apaga al llegar
        double run = span(c.t, LIGHTS, LIGHTS + SPREAD);
        if (run > 0 && run < 1) Gleam.hoop(s, c, at, new double[] {1, 0, 0}, new double[] {0, 0, 1}, c.reach * (1 - (1 - run) * (1 - run)), 40, 0.50 * (1 - run * run) + 0.05, 0.05 * (1 - run * run), run, 0.8);
        Gleam.bits(s, c, at, scaled(out, 0.5), 5, 1.6, 0.8, 1, c.t);
        if (over > 0.16) Gleam.bits(s, c, at, new double[3], 6, 1.4, 1, 7, over - 0.40);
    }

    /** Hacia dónde se sale de la pared en la que está: la cara de bloque que tenga más cerca. */
    private static double[] wall(Stage s, Cast c) {
        double[] best = {0, 1, 0};
        double near = 0.49;
        for (int k = 0; k < 6; k++) {
            double[] to = new double[3];
            to[k / 2] = k % 2 == 0 ? -1 : 1;
            to = norm(way(c.grid, to));
            double far = length(sub(s.stop(c.struck, add(c.struck, to, 0.5)), c.struck));
            if (far >= near) continue;
            near = far;
            best = scaled(to, -1);
        }
        return best;
    }

    /** El farol, con la pared por debajo. {@code fold}: lo recogida que lleva cada pata, de 0 a 1; {@code swell}: lo que se le hincha la luz. */
    private static void lamp(Stage s, Cast c, double[] m, double[] fold, double spin, double lit, double swell) {
        Gleam.halo(s, c, at(m, new double[] {0, -1, 0}), at(m, new double[] {0, 8, 0}), 0.34 + 0.15 * swell, 0.26 * lit);
        var bones = s.bones(MODEL);
        for (String b : bones.keySet()) {
            float[] p = bones.get(b);
            double[] own = mul(m, move(p[0], p[1] - 16, p[2]));
            switch (b) {
                case "leg" -> { for (int k = 0; k < 3; k++) Gleam.bone(s, c, MODEL, b, mul(mul(mul(m, turn(0, k * 2.0944, 0)), move(p[0], p[1] - 16, p[2])), turn(1.25 * fold[k], 0, 0)), 0.5 + 0.3 * lit); }
                case "shade" -> Gleam.bone(s, c, MODEL, b, mul(own, turn(0, spin, 0)), lit);
                case "rim_core" -> Gleam.bone(s, c, MODEL, b, mul(own, scale(1 + swell, 1, 1 + swell)), lit);
                default -> Gleam.bone(s, c, MODEL, b, own, 0.4 + 0.5 * lit);
            }
        }
    }

    /** Por los dos lados que deja abiertos la pantalla salen guiones de luz, cada vez más cortos. */
    private static void beams(Stage s, Cast c, double[] at, double[] m, double lit, boolean wink) {
        double spin = c.clock * 1.3, far = wink ? 1.9 : 1.05;
        double[] mid = at(m, new double[] {0, 3.5, 0});
        for (int side = -1; side <= 1; side += 2) {
            double[] to = norm(way(m, new double[] {side * Math.cos(spin), 0, -side * Math.sin(spin)}));
            for (int k = 0; k < 3; k++) {
                double u = ((c.clock * 1.6 + k) / 3) % 1, thin = Math.sin(Math.PI * u) * lit;
                Gleam.dash(s, c, add(mid, to, 0.26 + far * u), to, 0.22 * thin, 0.06 * thin, 1);
            }
        }
    }
}
