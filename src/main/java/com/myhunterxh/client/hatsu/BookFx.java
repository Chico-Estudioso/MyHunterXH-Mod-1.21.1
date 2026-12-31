package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Copia de Nen. Lanzar: a su espalda se abre de golpe un libro más grande que él, que ya va pasando hojas; una se enciende, se arranca y se le deshace en la mano: es su última técnica, que sale a la vez. Mientras
 * tanto las demás se sueltan y dan vueltas a su alrededor como un remolino. Desaparecer: vuelven todas al libro, que se cierra de un portazo.
 */
public final class BookFx extends HatsuFx {

    static final String MODEL = "nen_copy";
    static final double OPEN = 0.10, TORN = 0.07, GIVEN = 0.20, STORM = 1.55, SHUT = 2.05, GONE = 2.9, SIZE = 2.1;
    static final int LOOSE = 26;

    @Override public double ends(Cast c) { return GONE; }
    @Override public boolean busy(Cast c) { return false; }
    @Override public boolean follows() { return true; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double u = c.t - SHUT; return u >= 0 ? 0.6 * Math.max(0, 1 - u / 0.35) : c.t >= 0 && c.t < 0.3 ? 0.4 * (1 - c.t / 0.3) : 0; }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "block.ender_chest.open", 1.2F, 0.7F), new Cue(When.LOOSE, 0, "item.book.page_turn", 1.6F, 0.7F), new Cue(When.LOOSE, 0.08, "item.book.page_turn", 1.6F, 1.2F), new Cue(When.LOOSE, GIVEN, "block.enchantment_table.use", 1.2F, 1.4F),
            new Cue(When.LOOSE, 0.35, "item.book.page_turn", 1.4F, 0.9F), new Cue(When.LOOSE, 0.55, "item.book.page_turn", 1.4F, 1.1F), new Cue(When.LOOSE, 0.80, "item.book.page_turn", 1.4F, 0.8F), new Cue(When.LOOSE, 1.1, "item.book.page_turn", 1.4F, 1.2F), new Cue(When.LOOSE, SHUT, "block.ender_chest.close", 1.6F, 0.6F),
            new Cue(When.LOOSE, SHUT, "entity.generic.explode", 0.5F, 1.6F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > GONE) return;
        double away = smooth(span(c.t, STORM, SHUT)), yaw = Math.atan2(c.aim[0], c.aim[2]), shut = c.t - SHUT, melt = span(c.t, SHUT + 0.35, GONE), open = c.t < SHUT ? snap(c.t / OPEN) * (1 - smooth(span(c.t, SHUT - 0.14, SHUT))) : 0, born = snap(c.t / 0.08);
        double[] ahead = {Math.sin(yaw), 0, Math.cos(yaw)}, side = {ahead[2], 0, -ahead[0]}, spine = add(add(c.feet, ahead, -3.0 - 0.3 * away), new double[] {0, 2.35 + 0.35 * away + 0.08 * Math.sin(c.t * 3) - (shut > 0 ? 0.05 * Math.exp(-shut * 8) * Math.sin(shut * 60) : 0), 0}, 1);
        int skin = AuraPainter.mix(c.vivid(), 0x2A0A1E, 0.35F), metal = AuraPainter.mix(0xFFE7A8, c.rgb, 0.15F), paper = AuraPainter.mix(0xFFFFFF, c.rgb, 0.05F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.5F);
        double[] root = mul(facing(spine, ahead, 0), mul(turn(-0.10, 0, 0), scale(PX * SIZE * born * (1 - 0.42 * away) * (1 - 0.9 * smooth(melt)))));
        double lit = 0.35 + 0.65 * Math.exp(-c.t * 5) + (shut > 0 ? 0.65 * Math.exp(-shut * 5) : 0);
        // Las tapas, con sus hojas: cerradas miran una a otra, abiertas al frente.
        double fold = 1.45 * (1 - open) + 0.20 * open;
        if (melt < 1) {
            s.bone(MODEL, "spine", mul(root, move(0, 0, 0)), skin, shine, lit);
            for (int k = -1; k <= 1; k += 2) {
                double[] half = mul(mul(root, turn(0, k * fold, 0)), k < 0 ? turn(0, 0, Math.PI) : scale(1));
                s.bone(MODEL, "cover", half, skin, shine, lit);
                s.bone(MODEL, "trim", half, metal, shine, lit);
                s.bone(MODEL, "paper", half, paper, 0xFFF6FB, 0.55);
            }
            // Las que van pasando, de derecha a izquierda; al final se para en una.
            for (int k = 0; k < 9 && open > 0.4 && c.t < STORM; k++) {
                double v = (c.t * 2.3 + k / 9.0) % 1, a = fold + smooth(v) * (Math.PI - 2 * fold);
                s.bone(MODEL, "leaf", mul(mul(root, turn(0, a, 0)), mul(turn(0, 0, 0.05 * Math.sin(v * 6 + k)), move(0, 0, -2.6))), paper, 0xFFF6FB, 0.55);
            }
        } 
        if (melt > 0) flecks(s, c, spine, 40, 77, (float) (1 - melt), 1);
        flash(s, c, add(spine, ahead, 0.4), 3.0, 0.2, 1, c.t - 0.03);
        // El dibujo encendido en medio del libro, y las letras que se le escapan hacia arriba.
        if (open > 0.5) for (int k = 0; k < 2; k++) {
            double[] mid = add(add(spine, side, k == 0 ? 1.45 : -1.45), ahead, 1.0);
            double r = 0.95 + 0.06 * Math.sin(c.t * 9 + k);
            double[][] ring = new double[7][];
            for (int n = 0; n < 2; n++) { for (int i = 0; i < 7; i++) { double a = i * 2.0944 + (k == 0 ? 1 : -1) * c.t * 1.4 + n * 1.0472; ring[i] = add(add(mid, side, Math.cos(a) * r), new double[] {0, 1, 0}, Math.sin(a) * r); } thread(s, c, ring, 0.028, 0.9 * open); }
            double[][] round = new double[25][];
            for (int i = 0; i <= 24; i++) round[i] = add(add(mid, side, Math.cos(i * 0.2618) * r * 1.08), new double[] {0, 1, 0}, Math.sin(i * 0.2618) * r * 1.08);
            thread(s, c, round, 0.035, 0.9 * open);
        }
        for (int k = 0; k < 5; k++) pillar(s, c, add(add(spine, side, (k - 2) * 1.35), new double[] {0, -2.3, 0}, 1), 0.42, 6.0 + 1.6 * AuraPainter.rnd(c.seed, k), 7 + k, (float) (c.t < 0.3 ? 1 - 0.3 * c.t : (0.9 - span(c.t, 0.3, 1.1))));
        // La hoja que se arranca: por encima del hombro, hasta la mano.
        double u = smooth(span(c.t, TORN, GIVEN)), burn = c.t - GIVEN;
        double[] hand = c.hand(s, 1), from = add(add(spine, side, -1.2), ahead, 0.8), over = add(add(c.feet, side, -1.3), new double[] {0, 3.4, 0}, 1);
        if (c.t > TORN - 0.03 && burn < 0.10) {
            double[] at = bend(from, over, add(hand, new double[] {0, 1.2, 0}, 1), hand, u), was = bend(from, over, add(hand, new double[] {0, 1.2, 0}, 1), hand, Math.max(0, u - 0.4));
            trail(s, c, was, at, (c.mine ? 0.16 : 0.42) * (1 - 0.5 * u), 1);
            if (!c.mine || u < 0.5) s.bone(MODEL, "leaf", mul(facing(at, ahead, u * 4), mul(turn(u * 7, u * 3, 0), mul(scale(PX * (1.5 - 1.1 * u) * (1 - span(burn, 0, 0.10))), move(-10, 0, 0)))), 0xFFFFFF, shine, 1);
        }
        flash(s, c, hand, c.mine ? 0.5 : 1.9, 0.1, 3, burn);
        if (!c.mine) for (int k = 0; k < 2; k++) pillar(s, c, new double[] {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]}, 0.95 - 0.4 * k, 7 + 3 * k, 20 + k, (float) (burn < 0 ? 0 : 0.8 * (1 - span(burn, 0.02, 0.30))));
        // El remolino de hojas.
        double[] mid = add(c.feet, new double[] {0, 1.4, 0}, 1);
        for (int k = 0; k < LOOSE; k++) {
            int key = c.seed + k * 19;
            double leave = 0.12 + 0.55 * k / LOOSE, back = STORM - 0.10 + 0.32 * k / LOOSE, out = smooth(span(c.t, leave, leave + 0.35)), home = smooth(span(c.t, back, back + 0.28));
            if (out <= 0 || home >= 1) continue;
            double a = yaw + Math.PI + 0.6 * (k % 2 * 2 - 1) + (c.t - leave) * (3.6 + 1.4 * AuraPainter.rnd(key, 1)), r = 2.0 + 1.1 * AuraPainter.rnd(key, 2), y = c.feet[1] + 0.35 + 3.9 * ((k * 0.382 + 0.12 * c.t) % 1);
            double[] orbit = {mid[0] + Math.sin(a) * r, y, mid[2] + Math.cos(a) * r}, start = add(add(spine, side, k % 2 == 0 ? 1.2 : -1.2), ahead, 0.4), at = lerp(lerp(start, orbit, out), start, home);
            if (length(sub(at, s.eye())) < 1.1) continue;
            double[] way = norm(new double[] {Math.cos(a), 0.15 * Math.sin(c.t * 5 + k), -Math.sin(a)}), face = norm(new double[] {Math.sin(a), 0, Math.cos(a)});
            double[] m = mul(facing(at, lerp(face, way, 0.35 + 0.35 * Math.sin(c.t * 6 + k)), 0.4 * Math.sin(c.t * 4 + k * 2)), mul(scale(PX * 0.52 * (0.3 + 0.7 * out) * (1 - 0.5 * home)), move(-10, 0, 0)));
            s.bone(MODEL, "leaf", m, paper, shine, k % 4 == 0 ? 0.95 : 0.55);
        }
        double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]};
        // El círculo del suelo: el mismo dibujo de las hojas, en grande y dando vueltas.
        double drawn = snap(span(c.t, 0.04, 0.30)) * (1 - span(c.t, STORM + 0.2, SHUT));
        if (drawn > 0) {
            for (int n = 0; n < 2; n++) hoop(s, c, add(foot, new double[] {0, 0.05, 0}, 1), (3.5 - 0.45 * n) * drawn, 0.05 - 0.02 * n, 0.95 * drawn);
            for (int n = 0; n < 2; n++) { double[][] star = new double[4][]; for (int i = 0; i < 4; i++) { double a = i * 2.0944 + n * 1.0472 + c.t * 0.8; star[i] = new double[] {foot[0] + Math.sin(a) * 3.05 * drawn, foot[1] + 0.05, foot[2] + Math.cos(a) * 3.05 * drawn}; } thread(s, c, star, 0.045, 0.9 * drawn); }
            for (int k = 0; k < 12; k++) { double a = k * 0.5236 - c.t * 1.2, r = 3.5 * drawn, h = 0.55 + 0.35 * Math.sin(c.t * 9 + k * 2.1); streak(s, new double[] {foot[0] + Math.sin(a) * r, foot[1] + 0.04, foot[2] + Math.cos(a) * r}, new double[] {foot[0] + Math.sin(a) * r, foot[1] + h, foot[2] + Math.cos(a) * r}, 0.07, k % 2 == 0 ? 0xFFFFFF : c.vivid(), 0.8 * drawn); }
        }
        double wind = span(c.t, 0.15, 0.4) * (1 - span(c.t, STORM, SHUT));
        if (wind > 0) for (int k = 0; k < 10; k++) { double a = c.t * 5 + k * 0.628, r = 2.3 + 0.7 * Math.sin(k * 2.0); puff(s, new double[] {foot[0] + Math.sin(a) * r, foot[1] + 0.25, foot[2] + Math.cos(a) * r}, 0.30 * wind, 0xA8977F, k, (int) ((c.t * 8 + k * 2) % FxPainter.PUFF_LIFE)); }
        wave(s, c, foot, 4.2, c.t - 0.04);
        // El portazo.
        if (shut >= 0) {
            flash(s, c, add(spine, ahead, 1.2), 2.4, 0.2, 9, shut);
            wave(s, c, foot, 5.0, shut);
            if (shut < 0.5) for (int k = 0; k < 16; k++) { double a = k * 0.3927, r = 0.6 + 6.0 * shut; double[] d = add(scaled(side, Math.cos(a)), new double[] {0, 1, 0}, Math.sin(a)); streak(s, add(add(spine, ahead, 1.4), d, r), add(add(spine, ahead, 1.4), d, r + 0.7), 0.06, k % 2 == 0 ? 0xFFFFFF : c.pale(), 1 - shut / 0.5); }
            ring(s, foot, 12, 0.8, 3.0, 0.32, 0xA8977F, 5, shut / 0.5);
        }
    }
}
