package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Salto sísmico (Mau del Potenciador). Dos placas le empujan los pies hacia arriba y suben con él. Al caer ({@link Cast#bites}: dónde, y cuándo) se clavan en el suelo, y las de alrededor botan en tres corros, de dentro afuera:
 * el último llega a donde aparta, {@link Cast#reach} bloques.
 */
public final class SeismicLeapFx extends HatsuFx {

    /** Cuándo empujan las placas, lo que tarda en saltar un corro después de otro, el bote y lo que tarda todo en irse. */
    static final double PUSH = 0.05, NEXT = 0.075, HOP = 0.34, GONE = 1.05;
    private static final int RINGS = 3;

    @Override public boolean parries() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public double ends(Cast c) { return c.bites.length > 0 ? c.bites[0][3] + GONE : Math.max(c.lasts, 0.6) + 0.25; }
    @Override public double shock(Cast c) { double ago = landed(c); return ago < 0 ? 0 : 0.5 * Math.max(0, 1 - ago / 0.35); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.iron_golem.attack", 0.9F, 1.3F), new Cue(When.LOOSE, PUSH, "block.copper.place", 0.9F, 0.8F),
            new Cue(When.AGAIN, 0, "item.mace.smash_ground", 1.0F, 0.9F), new Cue(When.AGAIN, NEXT, "block.copper.break", 0.9F, 0.8F), new Cue(When.AGAIN, HOP + NEXT, "block.copper.fall", 1.0F, 0.7F));

    private static double landed(Cast c) { return c.bites.length == 0 ? -1 : c.t - c.bites[0][3]; }

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double ago = landed(c);
        if (ago < 0) { rides(s, c); return; }
        double[] at = {c.bites[0][0], s.floor(c.bites[0][0], c.bites[0][2]), c.bites[0][2]};
        // Las dos de los pies, clavadas y torcidas.
        double left = 1 - smooth(span(ago, GONE - 0.35, GONE - 0.1)), sunk = 0.10 * Gilt.clack(ago);
        for (int k = -1; k <= 1; k += 2) Gilt.plate(s, c, mul(move(at[0] + 0.30 * k, at[1] + 0.02 - sunk - 0.15 * (1 - left), at[2] + 0.05 * k), turn(0.10 * k, 0.3 * k, -0.22 * k)), 0.62 * left, Math.max(0.34, 1 - ago * 3));
        Gilt.chips(s, c, add(at, new double[] {0, 0.1, 0}, 1), new double[] {0, 0.3, 0}, 9, 2.6, 0.9, 5, ago);
        wave(s, c, at, Math.max(2, c.reach), ago * 1.3);
        for (int ring = 0; ring < RINGS; ring++) {
            double r = c.reach * (ring + 0.95) / (RINGS + 0.2), size = 0.86 - 0.10 * ring, when = ago - NEXT * (ring + 0.35), full = HOP - 0.035 * ring, v = 4.4 - 0.55 * ring;
            int many = 6 + 4 * ring;
            if (when < 0) continue;
            for (int k = 0; k < many; k++) {
                double late = when - 0.02 * AuraPainter.rnd(c.seed + ring * 17 + k, 1), a = (k + 0.5 * (ring % 2)) / many * 6.2832 + 0.12 * (AuraPainter.rnd(c.seed + ring * 17 + k, 2) - 0.5), x = at[0] + Math.sin(a) * r, z = at[2] + Math.cos(a) * r;
                if (late < 0) continue;
                // Un bote alto, otro pequeño, y al suelo otra vez.
                double up = late < full ? v * late * (1 - late / full) : late < full * 1.6 ? 0.28 * v * (late - full) * (1 - (late - full) / (0.6 * full)) : 0;
                double lean = late < full ? 0.95 * Math.sin(Math.PI * late / full) : late < full * 1.6 ? -0.25 * Math.sin(Math.PI * (late - full) / (0.6 * full)) : 0, goes = smooth(span(late, full * 1.7, full * 1.7 + 0.22));
                double[] m = mul(move(x, s.floor(x, z) + 0.05 + up - 0.14 * goes, z), mul(turn(0, a, 0), turn(lean, 0, 0)));
                Gilt.plate(s, c, m, size * (0.55 + 0.45 * span(late, 0, 0.06)) * (1 - goes), Math.max(0.34, 1 - late * 4));
                if (k % 2 == 0) Gilt.chips(s, c, new double[] {x, s.floor(x, z) + 0.05, z}, new double[] {Math.sin(a) * 0.3, 0, Math.cos(a) * 0.3}, 2, 1.5, 0.6, 60 + ring * 20 + k, late - full);
            }
        }
    }

    /** Subiendo y bajando: una placa debajo de cada pie, y las esquirlas del empujón en el suelo. */
    private static void rides(Stage s, Cast c) {
        double born = snap(span(c.t, 0, PUSH)), push = Gilt.clack(c.t - PUSH), left = 1 - span(c.t, Math.max(c.lasts, 0.6), Math.max(c.lasts, 0.6) + 0.25);
        for (int k = 0; k < 2; k++) {
            double[] foot = c.mine || c.body == null ? add(c.feet, new double[] {k == 0 ? -0.13 : 0.13, 0, 0}, 1) : at(c.body[4 + k], new double[] {0, 12, 0});
            Gilt.plate(s, c, mul(move(foot[0], foot[1] - 0.07 - 0.10 * push, foot[2]), turn(0.06 * Math.sin(c.t * 17 + k), 0, 0.05 * Math.sin(c.t * 13 + 2 * k))), 0.44 * born * left, Math.max(0.45, 1 - c.t * 4));
        }
        double[] low = {0, s.floor(0, 0) + 0.05, 0};
        Gilt.chips(s, c, low, new double[] {0, 0.2, 0}, 9, 2.0, 0.8, 9, c.t - PUSH);
        Gilt.rush(s, c, c.t - PUSH);
        if (c.t > PUSH && c.t < PUSH + 0.3) for (int k = 0; k < 6; k++) { // el tirón hacia arriba
            double a = k * 1.0472 + 0.4, u = span(c.t, PUSH, PUSH + 0.3), from = u * u * Math.max(0.4, c.feet[1]), to = Math.max(from + 0.01, u * (c.feet[1] + 0.3));
            streak(s, new double[] {Math.cos(a) * 0.42, low[1] + from, Math.sin(a) * 0.42}, new double[] {Math.cos(a) * 0.42, low[1] + to, Math.sin(a) * 0.42}, 0.045 * (1 - u) + 0.01, Gilt.shine(c), 0.9 * (1 - u));
        }
    }
}
