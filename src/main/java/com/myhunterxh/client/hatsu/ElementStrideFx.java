package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Essence.*;
import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/** Paso elemental (Mau): unas sandalias de lo suyo, con una pieza a cada lado del talón, y la huella que deja cada pisada un momento. {@code mode}: qué elemento. */
public final class ElementStrideFx extends HatsuFx {

    private static final String MODEL = "element_sandal";
    /** Lo que tardan en calzarse y en irse, lo que se queda cada huella, y cada cuántos tics pisa. */
    private static final double ON = 0.22, GONE = 0.30, STAYS = 1.0;
    private static final int STEP = 5;

    @Override public double ends(Cast c) { return c.lasts + STAYS; }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.4; }
    @Override public double treads() { return STAYS + 0.5; }
    @Override public double hands() { return 0; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return Essence.sounds(CUES, cue, mode); }

    private static final List<Cue> CUES = List.copyOf(Essence.cues(When.LOOSE, 0, -1, 0.9F, 1.5F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        Kind k = of(c);
        double over = c.t - c.lasts, on = snap(span(c.t, 0.02, ON)) * (over > 0 ? 1 - smooth(over / GONE) : 1);
        if (!c.mine && c.body != null && on > 0.03) for (int side = -1; side <= 1; side += 2) sandal(s, c, k, mul(worn(c.body[side > 0 ? 4 : 5]), move(0, -12.3, 0)), side, on);
        if (c.t < POP + 0.1) for (int n = 0; n < 6; n++) { double a = n * 1.0472; pop(s, k, under(s, c, add(c.feet, out(a), 0.55)), a, n, c.t - 0.04, 0.8); }
        prints(s, c, k);
    }

    private static double[] under(Stage s, Cast c, double[] p) { double y = s.floor(p[0], p[2]); return new double[] {p[0], Math.abs(y - p[1]) > 1.2 ? p[1] : y, p[2]}; }

    /** Dentro de {@code m} se mide en píxeles del cuerpo, con el cero en la planta y -z hacia la punta. */
    private static void sandal(Stage s, Cast c, Kind k, double[] m, int side, double on) {
        int dark = AuraPainter.mix(k.tint(), k.is() == EARTH ? 0x4A321C : k.dyed().rgb, 0.45F), lit = AuraPainter.mix(k.shine(), 0xFFFFFF, 0.25F);
        double[] sole = mul(m, scale(0.5 * on, 0.5, 0.5 * on));
        s.bone(MODEL, "sole", sole, dark, k.shine(), 0.35);
        if (on > 0.5) s.bone(MODEL, "rim_straps", sole, k.tint(), lit, 0.8);
        double t = c.t, fast = Math.min(1, length(c.run) / 5);
        for (int n = -1; n <= 1; n += 2) { // una a cada lado del talón, echada hacia atrás
            double flap = Math.sin(t * 9 + n + side), lean = 0.75 + 0.35 * fast;
            double[] at = {n * 2.9, 3.2, 1.6}, up = norm(new double[] {n * 0.45, Math.cos(lean), Math.sin(lean)}), skin = norm(new double[] {n, 0, -0.35}), right = norm(cross(skin, up));
            skin = cross(up, right);
            double[] w = mul(m, axes(right, up, skin, at));
            switch (k.is()) {
                case FIRE -> piece(s, k, mul(mul(w, turn(0.14 * Math.sin(t * 23 + n * 2), 0, 0.14 * flap)), scale(0.20 * on, 0.22 * on * (1 + 0.18 * Math.sin(t * 29 + n)), 0.20 * on)));
                case WATER -> piece(s, k, mul(mul(w, turn(0.08 * flap, 0, 0)), scale(0.26 * on, 0.30 * on * (1 + 0.08 * flap), 0.26 * on)));
                case ICE -> piece(s, k, mul(w, scale(0.17 * on, 0.21 * on, 0.24 * on)));
                case POISON -> piece(s, k, mul(mul(m, axes(new double[] {1, 0, 0}, new double[] {0, 1, 0}, new double[] {n * 0.5, 0, -0.866}, new double[] {n * 2.2, 0.2, 1.2})), scale(0.20 * on * (1 + 0.1 * flap), 0.34 * on * (1 - 0.1 * flap), 0.24 * on)));
                case BOLT -> { if (((int) (t * 15) + n + side) % 6 != 0) piece(s, k, mul(mul(w, turn(0, ((int) (t * 15) % 3 - 1) * 0.5, 0)), scale(0.19 * n * on, 0.20 * on, 0.24 * on))); }
                case WIND -> { // alas: tres hojas por lado, que baten
                    for (int i = 0; i < 2; i++) { double a = 0.35 + 0.5 * i + 0.28 * flap; double[] wing = norm(new double[] {n * Math.cos(a), Math.sin(a) * 0.9, 0.75}); piece(s, k, mul(mul(m, axes(wing, norm(cross(wing, new double[] {0, 0, -1})), norm(cross(norm(cross(wing, new double[] {0, 0, -1})), wing)), add(new double[] {n * 2.6, 3.0 + 1.6 * i, 1.4}, wing, 3.2))), scale(0.22 * on, 0.3 * on, 0.26 * on))); }
                }
                default -> piece(s, k, mul(mul(w, turn(0, 0, 0.05 * flap)), scale(0.24 * on, 0.19 * on, 0.24 * on)));
            }
        }
    }

    /** Las huellas: cada cinco tics, una de cada pie. Van con el reloj del lanzamiento, así que no se mueven de donde se pisó. */
    private static void prints(Stage s, Cast c, Kind k) {
        for (int i = 0; i + 1 < c.trod.length; i++) {
            double[] p = c.trod[i], q = c.trod[Math.min(c.trod.length - 1, i + 2)];
            long tick = Math.round((c.t - p[3]) * 20);
            if (tick % STEP != 0 || tick > c.lasts * 20 || p[3] > STAYS) continue;
            double[] way = {p[0] - q[0], 0, p[2] - q[2]};
            if (length(way) < 0.10) continue; // parado no deja otra
            way = norm(way);
            int side = tick / STEP % 2 == 0 ? 1 : -1;
            double[] right = cross(way, new double[] {0, 1, 0}), at = under(s, c, new double[] {p[0] + right[0] * 0.14 * side, p[1], p[2] + right[2] * 0.14 * side});
            double left = 1 - smooth(span(p[3], STAYS * 0.45, STAYS)), wide = 0.20 * (1 + 0.5 * Math.exp(-p[3] * 16)), high = wide * 1.75;
            double[] up = add(at, new double[] {0, 0.03, 0}, 1);
            if (Math.abs(at[1] - p[1]) < 0.35) s.glow(new double[][] {add(add(up, way, high), right, -wide), add(add(up, way, high), right, wide), add(add(up, way, -high), right, wide), add(add(up, way, -high), right, -wide)}, print(side), k.is() == EARTH ? 0xC89A64 : k.is() == ICE ? 0xD8F4FF : k.tint(), left);
            pop(s, k, add(at, way, -0.05), Math.atan2(way[2], way[0]) + 1.5708 * side, (int) tick, p[3], 0.62);
        }
    }

    /** La planta de una sandalia: con su borde, y el hueco del puente. */
    private static Print print(int side) {
        String[] foot = {"..####..", ".######.", ".#oooo#.", ".#oooo#.", ".##ooo#.", "..##o##.", "...####.", "........", "..####..", "..#oo##.", "..#oo##.", "..####.."};
        return new Print(List.of("element_step", side), 8, 12, p -> {
            for (int y = 0; y < 12; y++) for (int x = 0; x < 8; x++) { char ch = foot[y].charAt(side > 0 ? x : 7 - x); if (ch != '.') p[y * 8 + x] = ch == '#' ? 0xFFFFFFFF : 0xB0FFFFFF; }
        });
    }
}
