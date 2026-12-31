package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Gallery Fake. Cargar: entre las dos manos, un cubo de luz vacío que se va partiendo en cuadros: tantos como bloques va a sacar. Lanzar: salta al bloque de verdad, lo encierra, y al levantarse se lleva otro igual.
 * Golpear: se parte en ocho y luego en todos, con un golpe seco cada vez. Desaparecer: se le meten en la mano en fila, dando vueltas.
 */
public final class BlockFx extends HatsuFx {

    static final double TOUCH = 0.12, LIFT = 0.34, EIGHT = 0.50, ALL = 0.68, POUR = 0.90, TAKES = 0.75;

    /** Los que saca: de 16 a 64, según la carga. */
    private static int made(Cast c) { return Math.min(64, 16 + Math.round(c.charge * 48)); }

    @Override public double ends(Cast c) { return POUR + TAKES + 0.35; }
    @Override public boolean busy(Cast c) { return c.t < ALL; }
    @Override public double hands() { return 0.4; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return Math.max(knock(c.t - EIGHT), 1.3 * knock(c.t - ALL)); }
    private static double knock(double u) { return u < 0 ? 0 : 0.25 * Math.max(0, 1 - u / 0.2); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.05, "block.beacon.ambient", 0.8F, 1.6F), new Cue(When.CHARGE, 0.5, "block.amethyst_block.hit", 0.9F, 1.2F), new Cue(When.CHARGE, 1, "block.amethyst_block.hit", 1.0F, 1.6F), new Cue(When.LOOSE, 0, "entity.illusioner.cast_spell", 0.8F, 1.6F),
            new Cue(When.LOOSE, TOUCH, "block.amethyst_block.place", 1.4F, 0.8F), new Cue(When.LOOSE, EIGHT, "block.piston.extend", 0.9F, 1.4F), new Cue(When.LOOSE, ALL, "block.piston.extend", 1.1F, 1.8F), new Cue(When.LOOSE, ALL, "block.amethyst_block.break", 1.2F, 1.2F), new Cue(When.LOOSE, POUR + 0.05, "entity.item.pickup", 0.7F, 0.8F),
            new Cue(When.LOOSE, POUR + 0.25, "entity.item.pickup", 0.7F, 1.0F), new Cue(When.LOOSE, POUR + 0.45, "entity.item.pickup", 0.7F, 1.2F), new Cue(When.LOOSE, POUR + 0.65, "entity.item.pickup", 0.7F, 1.4F));

    @Override public Look aura(Cast c) {
        if (c.since < 0 || c.t > 0.3) return new Look(c.feet, c.stance, 0);
        double k = c.t < 0 ? 0.16 + 0.16 * c.charge : 0.32 * (1 - c.t / 0.3);
        return new Look(c.feet, c.t < 0 ? c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS) : c.stance, 0, c.focus(1, k), c.focus(-1, k));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] palm = lerp(c.hand(s, 1), c.hand(s, -1), 0.5);
        if (c.mine) palm = add(palm, s.ahead(), 0.35); else palm = add(palm, new double[] {0, 0.10, 0.28}, 1);
        double small = (c.mine ? 0.13 : 0.24) * (0.45 + 0.55 * c.charge);
        if (c.t < 0) { // el cubo vacío, que se va cuadriculando
            double grow = snap(c.since / 0.18);
            double[] m = mul(move(palm), mul(turn(0.5 + 0.12 * Math.sin(c.since * 3), c.since * 1.5, 0), scale(small * grow)));
            frame(s, c, m, c.mine ? 0.008 : 0.018, 1);
            grid(s, c, m, (int) (c.charge * 3.01), c.mine ? 0.004 : 0.009, 0.8);
            gather(s, c, palm, (float) (small * 1.6), c.mine ? 0.4 : 0.8);
            for (int k = 0; k < 3; k++) { double u = c.since - c.charge * 0; if (c.charge > (k + 1) / 3.0 - 0.02 && c.charge < (k + 1) / 3.0 + 0.05) flash(s, c, palm, small * 2.4, 0.2, k, 0.04); }
            return;
        }
        if (c.struck == null) return;
        double[] block = add(c.struck, new double[] {0, 0.5, 0}, 1), away = norm(new double[] {-c.struck[0], 0, -c.struck[2]}), air = add(add(block, new double[] {0, 1.75, 0}, 1), away, 0.9);
        double go = smooth(c.t / TOUCH), lift = smooth(span(c.t, TOUCH + 0.04, LIFT)), pour = c.t - POUR, turn = 0.9 * smooth(span(c.t, TOUCH, POUR)) + 0.5 * Math.max(0, pour);
        double[] at = c.t < TOUCH ? lerp(palm, block, go) : lerp(block, air, lift);
        double size = c.t < TOUCH ? small + (0.53 - small) * go : 0.53;
        int many = made(c);
        // El marco: encierra al de verdad y luego sube con la copia; el de verdad se queda con el suyo un momento.
        double hush = 1 - span(c.t, ALL + 0.05, ALL + 0.25);
        if (c.t < TOUCH + 0.35) frame(s, c, mul(move(block), scale(0.525)), 0.022, c.t < TOUCH ? 0 : 1 - span(c.t, TOUCH + 0.1, TOUCH + 0.35));
        flash(s, c, block, 1.6, 0.8, 1, c.t - TOUCH);
        double grown = c.t < EIGHT ? 1 : 1 + 0.35 * snap(span(c.t, EIGHT, EIGHT + 0.10)) + 0.55 * snap(span(c.t, ALL, ALL + 0.10));
        double[] whole = mul(move(at), mul(turn(0.30 * smooth(span(c.t, LIFT, ALL)), turn, 0), scale(size * grown)));
        if (hush > 0) { frame(s, c, whole, 0.026, hush); grid(s, c, whole, 1, 0.012, 0.6 * hush); }
        if (c.t < TOUCH) { trail(s, c, palm, at, 0.22, 1); return; }
        // Las copias: una, ocho y todas.
        int side = c.t < EIGHT ? 1 : c.t < ALL ? 2 : 4;
        double[] spin = {0.30 * smooth(span(c.t, LIFT, ALL)), turn, 0}, hand = c.hand(s, 1);
        if (side < 4) {
            double cube = side == 1 ? 1.0 * (0.94 + 0.06 * lift) : 0.5, gap = side == 1 ? 0 : 0.5 * 0.5 * grown + 0.06;
            for (int i = 0; i < side * side * side; i++) {
                double[] o = side == 1 ? new double[3] : new double[] {(i % 2 * 2 - 1) * gap, (i / 2 % 2 * 2 - 1) * gap, (i / 4 * 2 - 1) * gap};
                s.bit(add(at, way(turn(spin[0], spin[1], 0), o), 1), spin, cube * (side == 1 && lift < 1 ? 0.6 + 0.4 * lift : 1), Stage.Bit.COPY);
            }
        } else for (int i = 0; i < many; i++) {
            int n = (int) ((i * 37L) % 64); // para que con pocas no falte siempre el mismo lado
            if (many < 64) n = i;
            double[] o = {(n % 4 - 1.5) * 0.36, ((many < 64 ? n / 16 - (many / 16 - 1) / 2.0 : n / 16 - 1.5)) * 0.36, (n / 4 % 4 - 1.5) * 0.36};
            double leave = TAKES * 0.72 * i / many, u = span(pour, leave, leave + TAKES * 0.28);
            if (u >= 1) continue;
            double[] seat = add(at, way(turn(spin[0], spin[1], 0), o), 1), pos = seat;
            if (u > 0) { // en fila hasta la mano, dando vueltas
                double k = u * u * (3 - 2 * u), a = k * 9 + i * 0.4, r = 0.55 * Math.sin(Math.PI * k);
                double[][] x = sides(sub(hand, at));
                pos = add(add(lerp(seat, hand, k), x[0], Math.cos(a) * r), x[1], Math.sin(a) * r);
            }
            s.bit(pos, new double[] {spin[0] + u * 6, spin[1] + u * 8, 0}, 0.27 * (1 - 0.6 * u) * (0.7 + 0.3 * snap((c.t - ALL) / 0.08)), Stage.Bit.COPY);
            if (u > 0.05 && i % 3 == 0) fleck(s, c, pos, 0.28, (float) (1 - u));
        }
        for (double t0 : new double[] {EIGHT, ALL}) { // el golpe seco de cada vez
            double age = c.t - t0;
            flash(s, c, at, t0 == EIGHT ? 1.6 : 2.3, 1.0, t0 == EIGHT ? 4 : 5, age);
            if (age >= 0 && age < 0.3) for (int k = 0; k < 12; k++) { double a = k * 0.5236, r = 0.8 + 4 * age; double[] d = add(scaled(s.right(), Math.cos(a)), s.up(), Math.sin(a)); streak(s, add(at, d, r), add(at, d, r + 0.45), 0.05, k % 2 == 0 ? 0xFFFFFF : c.pale(), 1 - age / 0.3); }
        }
        double[] foot = {block[0], c.struck[1] + 0.05, block[2]};
        wave(s, c, foot, 2.6, c.t - TOUCH);
        if (pour > 0) { double lit = 1 - span(pour, TAKES, TAKES + 0.3); double r = c.mine ? 0.10 : 0.22; s.sprite(hand, r, r, DomeFx.core(c), 0xFFFFFF, lit); flash(s, c, hand, c.mine ? 0.5 : 1.1, -0.1, 7, pour - TAKES); }
    }

    /** Las rayas que parten las caras del cubo en cuadros: {@code cuts} por lado. */
    private static void grid(Stage s, Cast c, double[] m, int cuts, double wide, double alpha) {
        for (int n = 1; n <= cuts; n++) {
            double p = -1 + 2.0 * n / (cuts + 1);
            for (int a = 0; a < 3; a++) for (int e = -1; e <= 1; e += 2) for (int d = 1; d <= 2; d++) {
                double[] q0 = new double[3], q1 = new double[3];
                q0[a] = q1[a] = e;
                q0[(a + d) % 3] = q1[(a + d) % 3] = p;
                q0[(a + 3 - d) % 3] = -1;
                q1[(a + 3 - d) % 3] = 1;
                thread(s, c, new double[][] {at(m, q0), at(m, q1)}, wide, alpha);
            }
        }
    }
}
