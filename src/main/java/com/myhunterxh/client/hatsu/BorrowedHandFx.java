package com.myhunterxh.client.hatsu;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Mano ajena (Mau del Especialista). Lanzar: dos cintas dan la vuelta al brazo y se cierran en un guante de velo. Golpear: en la palma se abre un aro con el material del otro tipo ({@code mode}: 0 Potenciador, 1 Transmutador, 2 Emisor, 3 Conjurador y 4
 * Manipulador), y por ahí sale su ofensiva, que es otro dibujo aparte y va ribeteada con {@link VeilEdge}. Desaparecer: el guante se suelta por la muñeca y se va hacia arriba.
 */
public final class BorrowedHandFx extends HatsuFx {

    static final String MODEL = "borrowed_hand";
    private static final int[] TYPES = {0xFFD700, 0x1E90FF, 0xFF2020, 0x32CD32, 0x9B30FF};
    private static final double SHUT = 0.09, SEAL = 0.12, LEAVES = 0.50, GONE = 1.15;

    @Override public double ends(Cast c) { return GONE; }
    @Override public boolean busy(Cast c) { return c.t < LEAVES; }
    @Override public double hands() { return LEAVES + 0.12; }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "item.armor.equip_leather", 1.0F, 1.5F), new Cue(When.LOOSE, SHUT, "block.wool.place", 1.0F, 1.6F), new Cue(When.LOOSE, SEAL, "block.amethyst_block.chime", 0.8F, 1.5F), new Cue(When.LOOSE, LEAVES, "block.wool.break", 0.5F, 1.8F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, 0.16 * (1 - span(c.t, LEAVES, LEAVES + 0.2)))); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > GONE || c.body == null) return;
        if (!c.mine) { glove(s, c, c.body[2], 1); return; }
        double seen = smooth(c.t / 0.08) * (1 - smooth(span(c.t, LEAVES - 0.06, LEAVES + 0.12)));
        if (seen <= 0) return;
        s.held(true);
        double[] wrist = add(add(add(s.eye(), s.right(), 0.62 * c.side), s.up(), -1.05 + 0.50 * seen), s.ahead(), 1.35);
        glove(s, c, forearm(s, c, wrist, norm(add(add(s.ahead(), s.up(), 0.55), s.right(), -0.22 * c.side))), 0.8);
        s.held(false);
    }

    /** {@code m}: de los píxeles del brazo a su sitio. */
    private static void glove(Stage s, Cast c, double[] m, double big) {
        double[] own = mul(mul(worn(m), move(1, -7, 0)), scale(0.5));
        double off = c.t - LEAVES, on = snap(span(c.t, SHUT - 0.03, SHUT + 0.06)), rise = Math.max(0, off), left = 1 - span(off, 0, 0.16), beat = Math.exp(-Math.max(0, c.t - SEAL) * 7);
        // Las dos cintas que dan la vuelta al brazo antes de cerrarse
        double wrap = span(c.t, 0, SHUT + 0.02), slip = span(c.t, SHUT, SHUT + 0.12);
        if (slip < 1) for (int side = 0; side < 2; side++) spiral(s, c, own, side * 3.1416, 0, wrap, 11 - 4 * slip, 1 - slip);
        if (on > 0.02 && left > 0.02) {
            double puff = 1 + 0.10 * Math.exp(-Math.max(0, c.t - SHUT) * 14) * Math.cos(Math.max(0, c.t - SHUT) * 40);
            Gauze.bone(s, c, MODEL, "glove", mul(own, scale(on * puff * left, left, on * puff * left)), 0.25 + 0.5 * beat);
            float[] p = s.bones(MODEL).get("petal");
            for (int k = 0; k < 4; k++) { // el vuelo de la muñeca, abierto en cuatro picos que respiran
                double open = -0.55 * snap(span(c.t, SHUT + 0.02 * k, SHUT + 0.14 + 0.02 * k)) - 0.07 * Math.sin(c.t * 9 + k * 1.6) - 0.9 * span(off, 0, 0.16);
                Gauze.bone(s, c, MODEL, "petal", mul(own, mul(turn(0, k * Math.PI / 2, 0), mul(move(p[0], p[1] - 16, p[2]), mul(turn(-open, 0, 0), scale(on * left))))), 0.3 + 0.4 * beat);
            }
        }
        // Al irse, las mismas dos cintas se sueltan hacia arriba
        if (off > 0 && off < 0.45) for (int side = 0; side < 2; side++) spiral(s, c, own, side * 3.1416 + 2 * off, 10 * off, 1, 7 + 14 * off, 1 - span(off, 0.10, 0.45));
        seal(s, c, own, big, beat, left);
        Gauze.lint(s, c, at(own, new double[] {0, 2, 0}), 0.16, 7, 0.55 * big, 3, rise);
    }

    /** Una cinta en espiral alrededor del brazo. {@code from} y {@code to}: entre qué puntos de ella, de 0 a 1. */
    private static void spiral(Stage s, Cast c, double[] own, double a0, double lift, double to, double r, double left) {
        int many = (int) Math.round(14 * to);
        if (many < 2 || left <= 0.03) return;
        double[][] path = new double[many + 1][];
        for (int i = 0; i <= many; i++) {
            double u = i / 14.0, a = a0 + u * 7.5;
            path[i] = at(own, new double[] {Math.cos(a) * r, 11 - 17 * u + lift, Math.sin(a) * r});
        }
        Gauze.ribbon(s, c, path, u -> 0.15 * Math.sin(Math.PI * Math.min(1, 0.15 + u * 0.85)), u -> left, 0, 0.8);
    }

    /** El aro de la palma, y en medio el material del otro. Al salir su golpe, da un empujón hacia delante. */
    private static void seal(Stage s, Cast c, double[] own, double big, double beat, double left) {
        double on = snap(span(c.t, SEAL - 0.04, SEAL + 0.05)) * left;
        if (on <= 0.02) return;
        double ahead = 10 + 5 * beat, spin = c.t * 2.2 + 2 * beat;
        double[] m = mul(mul(own, move(0, -ahead, 0)), scale(on * (1 + 0.25 * beat)));
        for (int k = 0; k < 8; k++) {
            double[] turned = mul(m, turn(0, k * Math.PI / 4 + spin, 0));
            Gauze.bone(s, c, MODEL, "rim_ring", turned, 0.7 + 0.3 * beat);
            if (k % 2 == 0) Gauze.bone(s, c, MODEL, "bead", mul(turned, turn(0, Math.PI / 8, 0)), 1);
        }
        kind(s, c, mul(mul(m, turn(-Math.PI / 2, 0, 0)), scale(1)), beat);
    }

    /** Lo del otro, en pequeño: una placa dorada, su elemento, tres guiones de luz, un hierro o un nudo. Mira hacia fuera de la palma. */
    private static void kind(Stage s, Cast c, double[] m, double beat) {
        Cast own = c.dyed(TYPES[Math.floorMod(c.mode, TYPES.length)]);
        double lit = 0.5 + 0.5 * beat;
        switch (Math.floorMod(c.mode, TYPES.length)) {
            case 0 -> Gilt.plate(s, own, mul(m, turn(Math.PI / 2, 0, 0)), 9, lit);
            case 1 -> s.bone(MODEL, "gem", mul(m, turn(0, 0, Math.PI / 4)), own.vivid(), own.pale(), lit);
            case 2 -> { for (int k = -1; k <= 1; k++) for (String b : new String[] {"dash", "rim_dash"}) Gleam.bone(s, own, Gleam.MODEL, b, mul(mul(m, move(0, k * 3.2, 0)), mul(turn(0, Math.PI / 2, 0), scale(k == 0 ? 0.85 : 0.55))), lit); }
            case 3 -> { for (int k = 0; k < 4; k++) Forged.bone(s, own, MODEL, "rim_ring", mul(mul(m, turn(Math.PI / 2, 0, 0)), mul(turn(0, k * Math.PI / 2, 0), scale(0.62))), 0.25 * beat, 0.3); }
            default -> s.bone(Braid.MODEL, "knot", mul(m, scale(1.5)), Braid.tint(own), Braid.shine(own), lit);
        }
    }
}
