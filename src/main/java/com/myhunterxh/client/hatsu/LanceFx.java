package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Lanza de Sangre. Cargar: se estira por encima del hombro, de la punta al cabo, y las espinas le salen en espiral. Lanzar: recta y sin ruido. Golpear: lo atraviesa y se queda clavada, temblando.
 * Y bebe: por un hilo le vuelven a quien la lanzó gotas gordas, una detrás de otra, y la lanza se consume desde el cabo mientras las da.
 */
public final class LanceFx extends ShotFx {

    static final String MODEL = "blood_lance";
    /** Cuánto tiempo bebe y lo que tarda cada gota en volver. */
    static final double DRINK = 1.05, BACK = 0.38, FADE = 0.35;

    public LanceFx() { super(0.06, 34, 12, 60); }

    @Override public double ends(Cast c) { return hit(c) + (c.struck == null || c.wall ? FADE : DRINK + BACK); }
    @Override public double hands() { return 0.4; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - hit(c); return c.struck == null || t < 0 ? 0 : 0.18 * Math.max(0, 1 - t / 0.2); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.1, "block.amethyst_block.step", 0.7F, 0.6F), new Cue(When.CHARGE, 1, "item.trident.return", 0.9F, 0.7F), new Cue(When.LOOSE, 0, "item.trident.throw", 1.2F, 0.8F),
            new Cue(When.HIT, 0, "item.trident.hit", 1.3F, 0.7F), new Cue(When.HIT, 0.02, "entity.player.attack.crit", 1.0F, 0.6F), new Cue(When.HIT, 0.35, "entity.generic.drink", 0.7F, 0.7F), new Cue(When.HIT, 0.75, "entity.generic.drink", 0.7F, 0.85F),
            new Cue(When.HIT, 1.15, "entity.warden.heartbeat", 1.0F, 1.2F));

    @Override public Look aura(Cast c) {
        double drink = c.struck == null || c.wall ? 0 : bump(c.t - hit(c) - BACK, 0, DRINK);
        return c.t > 0.25 ? new Look(c.feet, drink > 0 ? AuraPainter.Shape.REN : c.stance, (float) (0.25 * drink)) : new Look(c.feet, c.stance, 0, c.focus(1, 0.12 + 0.14 * c.charge));
    }

    private static double bump(double t, double a, double b) { return t < a || t > b ? 0 : Math.sin(Math.PI * (t - a) / (b - a)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, size = (0.62 + 0.42 * c.charge) * (c.mine && c.t < leave ? 0.62 : 1), half = 26 * PX * size;
        double[] hand = c.mine ? add(c.hand(s, 1), s.up(), 0.10) : c.hand(s, 1), start = add(hand, norm(c.aim), c.mine ? 0.5 : 0.25), goal = goal(c, start, far, 0), way = norm(c.t < leave ? c.aim : sub(goal, start));
        // Clavada: la punta sale por el otro lado.
        if (after > 0 && c.target != null && !c.wall) goal = add(goal, sub(c.target, c.struck), 1); // va con él
        double[] stuck = add(goal, way, 0.55 - half * 0.55), at = c.t < leave ? add(start, way, -0.30 * smooth(Math.max(0, c.t) / leave)) : after < 0 ? at(c, start, goal) : stuck;
        boolean lost = c.struck == null || c.wall;
        double grown = c.t < 0 ? 0.08 + 0.92 * c.charge : 1, gone = after < 0 ? 0 : lost ? span(after, 0.05, FADE) : span(after, 0.25, DRINK), roll = c.t < leave ? c.since * 1.2 : Math.min(c.t, hit) * 14;
        int tint = AuraPainter.mix(AuraPainter.mix(c.rgb, 0x000000, 0.42F), 0xFFFFFF, 0.10F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.30F);
        if (after >= 0) way = norm(add(way, sides(way)[1], 0.07 * Math.sin(after * 75) * Math.exp(-after * 7)));
        double[] m = mul(facing(at, way, roll), scale(PX * size));
        s.bones(MODEL).forEach((bone, p) -> {
            int barb = number(bone);
            // De delante (0) a atrás (1): así crece y así, al revés, se consume.
            double place = bone.equals("tip") ? 0 : bone.equals("shaft") ? 0.12 : bone.equals("butt") ? 0.9 : 0.25 + 0.07 * barb, in = snap(span(grown, place * 0.8, place * 0.8 + 0.2)) * (1 - span(gone * 1.25, 1 - place, 1.22 - place));
            if (in <= 0.01) return;
            double[] own = mul(m, mul(seat(p, 16, 1), barb >= 0 ? turn(0, 0, -0.9 * barb) : scale(1)));
            s.bone(MODEL, bone, mul(own, bone.equals("shaft") ? scale(1, 1, in) : scale(in)), tint, shine, 0.7);
        });
        if (c.t < 0) { gather(s, c, add(hand, way, half * 0.5), 0.14F, c.mine ? 0.35 : 0.9); return; }
        if (after < 0.08 && c.t > leave) {
            double run = length(sub(at, start));
            trail(s, c, add(at, way, -Math.min(run + half, 4.8)), at, 0.24, (float) (1 - span(after, 0, 0.08)));
            for (int k = -1; k <= 1; k += 2) { double[] side = add(at, sides(way)[0], 0.20 * k * size); if (!c.mine || run > 3) streak(s, side, add(side, way, -Math.min(run + half * 0.5, 3.4)), 0.035, c.pale(), 0.8); }
        }
        if (after < 0) return;
        double[] x = sides(way)[0], y = sides(way)[1];
        flash(s, c, add(goal, way, -0.35), 0.75 + 0.35 * c.charge, 0.4, 1, after);
        for (int k = 0; k < 9; k++) { // sale por la espalda en abanico
            double a = (AuraPainter.rnd(c.seed + k, 3) - 0.5) * 1.3, b = (AuraPainter.rnd(c.seed + k, 4) - 0.35) * 1.1, u = span(after, 0, 0.30), d = (1.0 + 1.6 * c.charge) * (1 - (1 - u) * (1 - u));
            double[] out = norm(add(add(way, x, a), y, b)), from = add(goal, way, 0.3);
            if (u < 1 && !lost) streak(s, add(from, out, d), add(from, out, Math.max(0, d - 0.9 * (1 - u))), 0.06 * (1 - u) + 0.02, k % 3 == 0 ? c.pale() : c.vivid(), 1 - u * u);
        }
        if (lost) { flecks(s, c, at, 6, 5, (float) (1 - gone), 1); return; }
        drink(s, c, after, half);
    }

    /** El hilo de vuelta y las gotas que van por él. */
    private static void drink(Stage s, Cast c, double after, double half) {
        double[] from = c.chest(), to = c.mine ? c.hand(s, 1) : c.hand(s, 1);
        double on = span(after, 0.10, 0.25) * (1 - span(after, DRINK + 0.1, DRINK + BACK));
        if (on <= 0) return;
        double[][] path = rope(from, to, 0.35, 0.10, c.t, 18);
        thread(s, c, path, (c.mine ? 0.018 : 0.026) * on, 0.85 * on);
        for (int k = 0; k < 8; k++) {
            double u = (after - 0.14 - 0.115 * k) / BACK;
            if (u <= 0 || u >= 1) continue;
            double w = smooth(u) * (path.length - 1), big = (0.15 + 0.05 * (k % 2)) * Math.sin(Math.PI * (0.18 + 0.82 * (1 - u))) * (c.mine ? Math.min(1, 1.2 - u) : 1);
            int i = Math.min(path.length - 2, (int) w);
            double[] p = lerp(path[i], path[i + 1], w - i), q = lerp(path[Math.max(0, i - 1)], path[i], w - i);
            s.sprite(p, big * 1.9, big * 1.9, DomeFx.core(c), 0xFFFFFF, 0.95);
            streak(s, p, add(p, norm(sub(q, p)), 0.6), big * 0.7, c.vivid(), 0.9);
        }
        // A quien la lanzó le sienta bien: un aro que sube cada vez que traga.
        for (int k = 0; k < 3 && !c.mine; k++) {
            double u = span(after, BACK + 0.14 + 0.30 * k, BACK + 0.55 + 0.30 * k);
            if (u > 0 && u < 1) hoop(s, c, add(c.feet, new double[] {0, 0.2 + 1.7 * u, 0}, 1), 0.62, 0.05, 0.9 * Math.sin(Math.PI * u));
        }
        zone(s, c, c.target[0], c.target[2], 0.9, (float) (0.8 * on));
    }
}
