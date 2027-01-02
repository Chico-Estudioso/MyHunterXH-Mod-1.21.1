package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Granada (Mau del Emisor). Lanzar: la piña vuela dando vueltas. Dura: bota una vez, y del golpe se le abren una rendija los gajos y el punto blanco empieza a latir. Golpear (el segundo aviso, que dice dónde): se abre
 * como una flor, se para un instante, y los seis gajos salen barriendo un aro plano que llega justo a donde aparta. Desaparecer: el aro se queda a trozos y se apaga.
 */
public final class GrenadeFx extends HatsuFx {

    static final String MODEL = "aura_grenade";
    /** Lo que tarda en abrirse, cuándo sale el aro, cuándo llega y cuándo se ha ido. */
    private static final double BLOOM = 0.05, SWEEP = 0.07, FULL = 0.20, GONE = 0.70, SIZE = PX * 0.86;

    @Override public boolean bites() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean stays() { return true; }
    @Override public double ends(Cast c) { return c.again < 0 ? c.lasts : c.t - c.again + GONE; }
    @Override public boolean busy(Cast c) { return c.t < 0.4; }
    @Override public double shock(Cast c) { return c.again < SWEEP ? 0 : 0.30 * Math.max(0, 1 - (c.again - SWEEP) / 0.3); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.snowball.throw", 0.8F, 0.7F), new Cue(When.AGAIN, 0, "block.amethyst_cluster.break", 1.0F, 0.7F), new Cue(When.AGAIN, SWEEP, "entity.generic.explode", 0.8F, 1.5F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, 0.20 * Math.max(0, 1 - c.t / 0.25))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        if (c.again >= 0 && c.struck != null) {
            blows(s, c, c.again);
            return;
        }
        Gleam.Flight f = Gleam.fly(s, c, 1.15, 0.05, 1, 40);
        double[] at = f.at();
        if (c.body != null && !c.mine) at = lerp(c.hand(s, 1), at, smooth(c.t / 0.14));
        double crack = f.bounced() < 0 ? 0 : 0.16 + 0.10 * Math.exp(-f.bounced() * 12), beat = f.bounced() < 0 ? 0.3 : 0.5 + 0.5 * Math.cos(f.bounced() * 40), squash = f.bounced() < 0 ? 0 : 0.35 * Math.exp(-f.bounced() * 16);
        if (c.mine && length(sub(at, s.eye())) < 0.9) return;
        cone(s, c, mul(mul(move(at), turn(c.t * 13, 0.5, 0)), scale(SIZE * (1 + squash * 0.5), SIZE * (1 - squash), SIZE * (1 + squash * 0.5))), crack, 1 + 0.25 * beat, beat);
        double[] back = scaled(f.way(), -1); // lo que deja detrás: dos guiones, no una estela
        for (int k = 1; k <= 2; k++) Gleam.dash(s, c, add(at, back, 0.42 * k), f.way(), 0.24 - 0.06 * k, 0.05 - 0.012 * k, 0.9);
        if (f.bounced() >= 0) Gleam.bits(s, c, new double[] {at[0], s.floor(at[0], at[2]) + 0.05, at[2]}, new double[3], 5, 2.0, 1, 3, f.bounced());
    }

    /** La piña. {@code open}: lo que se abren los gajos, en radianes; {@code heart}: lo gordo que va el punto blanco. */
    private static void cone(Stage s, Cast c, double[] m, double open, double heart, double lit) {
        float[] p = s.bones(MODEL).get("gajo");
        for (int k = 0; k < 6; k++) Gleam.bone(s, c, MODEL, "gajo", mul(mul(mul(m, turn(0, k * Math.PI / 3, 0)), move(p[0], p[1] - 16, p[2])), turn(-open, 0, 0)), lit);
        Gleam.bone(s, c, MODEL, "rim_seed", mul(m, scale(heart)), 1);
    }

    private static void blows(Stage s, Cast c, double ago) {
        double ground = s.floor(c.struck[0], c.struck[2]), y = Math.max(c.struck[1], ground + 0.12) + 0.10, left = 1 - smooth(span(ago, 0.36, GONE));
        double[] at = {c.struck[0], y, c.struck[2]}, x = {1, 0, 0}, z = {0, 0, 1};
        if (ago < SWEEP) { // se abre como una flor, tumbada
            double open = snap(span(ago, 0, BLOOM));
            cone(s, c, mul(move(add(at, new double[] {0, 0.30, 0}, 1)), scale(SIZE * 1.9)), 0.95 * open, 1, 1);
            return;
        }
        double far = c.reach * (1 - Math.pow(1 - span(ago, SWEEP, FULL), 2.2)), u = far / c.reach;
        flash(s, c, add(at, new double[] {0, 0.25, 0}, 1), 1.1, 0.2, 1, ago - SWEEP);
        double over = Math.max(0, ago - FULL - 0.08); // un instante parado en el borde
        int many = 42;
        for (int k = 0; k < many; k++) {
            double a = 6.2832 * k / many + 0.9 * u, drop = AuraPainter.rnd(c.seed + k, 7), mine = clamp(left * 1.5 - 0.5 * drop);
            double[] out = {Math.cos(a), 0, Math.sin(a)}, p = add(at, out, far);
            p[1] = Math.max(p[1] - 1.6 * over * over * drop, s.floor(p[0], p[2]) + 0.06);
            if (Math.abs(p[1] - at[1]) > 1.6) continue;
            if (k % 7 == 0) { // los gajos, abriendo camino
                double[] m = mul(mul(facing(p, out, 0), turn(-1.35, 0, 0)), scale(SIZE * 1.6 * (0.6 + 0.4 * u) * mine));
                if (mine > 0.05) Gleam.bone(s, c, MODEL, "gajo", m, left);
                continue;
            }
            Gleam.dash(s, c, p, new double[] {-Math.sin(a), 0, Math.cos(a)}, (0.16 + 0.42 * u) * mine, 0.13 * mine, left);
        }
        // Lo que barre por detrás: una fila por gajo, que se estira y desaparece de dentro afuera
        for (int k = 0; k < 6; k++) for (int i = 1; i <= 4; i++) {
            double a = 6.2832 * k / 6 + 0.9 * u, d = far - 0.62 * i, thin = (1 - i / 5.0) * (1 - span(ago, FULL - 0.02, FULL + 0.16));
            if (d < 0.3 || thin <= 0.02) continue;
            double[] out = {Math.cos(a), 0, Math.sin(a)};
            Gleam.dash(s, c, add(at, out, d), out, 0.42 * thin, 0.09 * thin, 1);
        }
        Gleam.bits(s, c, at, new double[3], 10, 4.5, 1.3, 5, ago - SWEEP);
    }
}
