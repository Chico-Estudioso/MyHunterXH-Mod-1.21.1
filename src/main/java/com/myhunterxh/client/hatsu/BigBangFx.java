package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Big Bang Impact. Cargar: el puño, liso y pequeño, se traga el aura entera; cuanta más, más prieto. Lanzar: un puñetazo al suelo. Golpear: silencio, no se mueve nada, solo una línea que corre
 * hasta donde va a llegar. Y entonces salta el suelo. Desaparecer: llueven piedras y el polvo se lo lleva todo.
 */
public final class BigBangFx extends HatsuFx {

    static final String MODEL = "big_bang_impact";
    /** Cuándo toca el suelo y cuándo revienta. */
    public static final double LAND = 0.13, BOOM = 0.45;

    @Override public double ends(Cast c) { return BOOM + 1.9; }
    @Override public double hands() { return 0.9; }
    @Override public double shock(Cast c) { return c.t < BOOM ? 0 : (0.7 + 0.3 * c.charge) * Math.max(0, 1 - (c.t - BOOM) / 0.9); }
    @Override public java.util.List<Cue> cues() { return CUES; }

    // Entre el puñetazo y el estallido no suena nada.
    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(false, 0.33, false, "block.iron_door.close", 0.6F, 0.6F), new Cue(false, 0.66, false, "block.iron_door.close", 0.7F, 0.5F), new Cue(false, 0.99, false, "block.iron_door.close", 0.8F, 0.4F),
            new Cue(true, LAND, false, "entity.player.attack.strong", 0.8F, 0.5F), new Cue(true, BOOM, false, "entity.generic.explode", 2.0F, 0.5F), new Cue(true, BOOM + 0.05, false, "entity.lightning_bolt.impact", 1.0F, 0.5F));

    @Override public Look aura(Cast c) {
        if (c.since < 0) return new Look(c.feet, c.stance, 0);
        if (c.t >= 0) return c.t < BOOM + 0.6 ? null : new Look(c.feet, AuraPainter.Shape.mix(AuraPainter.Shape.NONE, c.stance, (float) span(c.t, BOOM + 0.6, BOOM + 1.1)), 0);
        return new Look(c.feet, AuraPainter.Shape.mix(c.stance.charge(c.charge, -1), AuraPainter.Shape.NONE, (float) smooth(c.charge * 1.15)), 0, c.focus(1, 0.34 - 0.16 * c.charge));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double ago = c.t - BOOM, full = c.charge, near = c.mine ? 0.55 : 1;
        double[] at = c.spot == null ? c.feet : new double[] {c.feet[0], c.spot[1], c.feet[2]};
        // El puño: tres apretones, uno en cada tercio de la carga.
        if (c.t < BOOM) {
            int steps = (int) Math.min(3, full * 3.001);
            double jolt = c.t < 0 ? Math.max(0, 1 - (full * 3 - steps) / 0.35) * (steps > 0 ? 1 : 0) : 0, size = (0.86 - 0.05 * steps + 0.12 * jolt) * near, tight = c.t < 0 ? 3.4 - 1.0 * steps + 0.7 * (1 - snap(full * 3 - steps)) : 0.2;
            double[] m;
            if (c.mine) {
                double go = span(c.t, 0, LAND), wind = smooth(c.since / 0.3);
                double[] p = add(add(add(s.eye(), s.right(), 0.44 * c.side * (1 - 0.6 * go)), s.up(), (-0.9 + 0.55 * wind) * (1 - go) - 1.0 * go), s.ahead(), 1.0 + 0.1 * go);
                m = facing(p, add(s.ahead(), s.up(), 0.35 - 1.6 * go), 0);
                s.held(true);
                s.arm(mul(mul(m, scale(PX * 0.62)), mul(new double[] {-1, 0, 0, 0, 0, 0, -1, 0, 0, -1, 0, 0}, move(c.side, -12, 0))));
            } else {
                double[] fist = c.hand(s, 1), shoulder = at(c.body[2], new double[] {-1, 0, 0});
                m = facing(fist, sub(fist, shoulder), 0);
            }
            m = mul(m, scale(PX * size));
            int tint = AuraPainter.mix(0xF4EEDC, c.rgb, 0.60F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.20 + 0.65 * full));
            double seen = Math.min(1, c.since / 0.15);
            s.bone(MODEL, "fist", mul(m, scale(seen)), tint, shine, 0.7 + 0.3 * full);
            for (int k = 1; k <= 4; k++) {
                double a = (k - 1) * Math.PI / 2;
                float[] p = s.bones(MODEL).get("shell_" + k);
                s.bone(MODEL, "shell_" + k, mul(m, mul(move(p[0] + Math.sin(a) * tight, p[1] - 8 + Math.cos(a) * tight, 0), scale(seen))), tint, shine, 0.8);
            }
            double[] mid = {m[3], m[7], m[11]};
            if (c.t < 0) gather(s, c, mid, (float) (0.3 * near), near);
            s.held(false);
            if (c.t < 0) stones(s, c);
        }
        if (c.t < LAND) return;
        // El silencio: las grietas y una línea fina que llega justo al borde. Las piedras se quedan quietas en el aire.
        double hush = span(c.t, LAND, BOOM);
        if (c.spot != null) cracks(s, c, at[0], at[2], Math.min(24, c.reach * 1.5), 0, (float) Math.pow(hush, 0.6), (float) (ago < 0 ? 0.5 + 0.5 * hush : Math.max(0, 1 - ago / 0.5)), 1 - smooth((ago - 0.6) / 0.6));
        if (ago < 0) {
            hoop(s, c, add(at, new double[] {0, 0.06, 0}, 1), c.reach * (1 - Math.pow(1 - Math.min(1, hush / 0.6), 2)), 0.05 + 0.03 * hush, 0.9);
            for (int k = 0; k < 26; k++) {
                int key = c.seed + k * 41;
                double a = AuraPainter.rnd(key, 1) * 6.2832, d = 1.1 + 0.75 * c.reach * AuraPainter.rnd(key, 2), x = at[0] + Math.cos(a) * d, z = at[2] + Math.sin(a) * d;
                s.bit(new double[] {x, s.floor(x, z) + (0.5 + 1.1 * AuraPainter.rnd(key, 3)) * Math.min(1, hush * 3), z}, new double[] {k, k * 2, 0}, 0.10 + 0.16 * AuraPainter.rnd(key, 4), k % 3 == 0 ? Stage.Bit.TOP : Stage.Bit.STONE);
            }
            if (c.t - LAND < 0.10) flash(s, c, add(at, new double[] {0, 0.3, 0.6}, 1), 0.6, 0.2, 3, c.t - LAND);
            return;
        }
        // Y salta todo: del centro hacia fuera, hasta donde pega.
        double reach = c.reach;
        if (!c.mine) flash(s, c, add(at, new double[] {0, 1.6, 0}, 1), 5.5 + 1.5 * full, 0, 1, ago);
        else flash(s, c, add(at, s.ahead(), 7), 4.5, 0, 1, ago); // por sus ojos, delante: encima le taparía la pantalla
        wave(s, c, at, reach, ago);
        dome(s, c, at, reach * 0.62 * (1 - Math.pow(1 - span(ago, 0, 0.30), 2.4)), at[1], 0.9 * (1 - span(ago, 0.22, 0.45)), span(ago, 0.12, 0.45));
        quake(s, c, at, c.crater + 0.6, reach, ago, 26, 8.5 + 2 * full);
        if (c.crater > 0 && c.spot != null) crater(s, c, ago, full);
        dust(s, c, at, reach, 44, 0xA8977F, ago, 0.8 + 0.6 * full);
        dust(s, c, add(at, new double[] {0, 0.6, 0}, 1), reach * 0.7, 26, 0x8E8070, ago - 0.12, 1.4 + 0.6 * full);
        // La columna de tierra: rocas grandes que suben mucho y caen por todas partes.
        for (int k = 0; k < 26 + 14 * full; k++) {
            int key = c.seed * 3 + k * 23;
            double a = AuraPainter.rnd(key, 1) * 6.2832, out = 1.5 + reach * 0.75 * AuraPainter.rnd(key, 2), big = 0.45 + 0.75 * AuraPainter.rnd(key, 3), v = 11 + 9 * AuraPainter.rnd(key, 4), d = (c.mine ? 2.6 : 0.8) + 2.5 * AuraPainter.rnd(key, 5), land = d + out * v * 0.0625 * 0.75;
            float[] f = fall(0, (float) v, (float) (big / 2 + Math.min(0, s.floor(at[0] + Math.cos(a) * land, at[2] + Math.sin(a) * land) - at[1])), (float) ago);
            double x = at[0] + Math.cos(a) * (d + out * f[1] * 0.75), z = at[2] + Math.sin(a) * (d + out * f[1] * 0.75), left = 1 - span(ago, 1.45 + 0.3 * AuraPainter.rnd(key, 6), 1.9);
            if (left > 0) s.bit(new double[] {x, at[1] + f[0], z}, new double[] {k + f[1] * 4, k * 2 + f[1] * 3, 0}, big * left, k % 4 == 0 ? Stage.Bit.TOP : k % 4 == 1 ? Stage.Bit.STONE : Stage.Bit.UNDER);
        }
        for (int k = 0; k < 18; k++) { // rayas de luz hacia arriba
            double a = (k + AuraPainter.rnd(c.seed + k, 8)) / 18 * 6.2832, b = 0.35 + 0.9 * AuraPainter.rnd(c.seed + k, 9), u = span(ago, 0, 0.35), far = reach * 0.8 * (1 - (1 - u) * (1 - u));
            double[] way = {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}, tip = add(at, way, far);
            if (u < 1 && (!c.mine || far > 4.5)) streak(s, tip, add(tip, way, -Math.min(far, 3.2 * (1 - u) + 0.2)), 0.16 * (1 - u) + 0.02, k % 3 == 0 ? c.vivid() : c.pale(), 0.95 * (1 - u * u));
        }
    }
}
