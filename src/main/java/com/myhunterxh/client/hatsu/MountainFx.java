package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Quiebra Montañas. Cargar: detrás del codo se monta un martinete, una barra y tres anillos que retroceden a golpes, y por delante el suelo se va rajando en línea recta. Lanzar: los anillos se cierran de una
 * vez y sale un hilo de luz hasta donde llega. Un instante sin nada. Golpear: la raja revienta de aquí a allí y levanta a los lados una cordillera entera, partida por la mitad; al final, la montaña más
 * alta salta por los aires. Desaparecer: los picos se hunden uno detrás de otro.
 */
public final class MountainFx extends HatsuFx {

    static final String MODEL = "skin_fortification";
    /** Cuándo revienta la raja, lo deprisa que corre, y cuándo empiezan a hundirse los picos y acaban. */
    static final double BOOM = 0.20, FAST = 62, SINK = 1.9, GONE = 3.0;

    @Override public double ends(Cast c) { return GONE + 0.3; }
    @Override public boolean busy(Cast c) { return c.t < 0.9; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { return c.t < 0 ? c.since < 0 ? 0 : 0.08 * tug(c) : c.t < BOOM ? 0 : 1.15 * Math.pow(Math.max(0, 1 - (c.t - BOOM) / 1.1), 1.4); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.30, "block.piston.contract", 1.2F, 0.6F), new Cue(When.CHARGE, 0.62, "block.piston.contract", 1.3F, 0.5F), new Cue(When.CHARGE, 0.95, "block.piston.contract", 1.4F, 0.5F), new Cue(When.CHARGE, 0.10, "block.deepslate.break", 0.8F, 0.6F),
            new Cue(When.LOOSE, 0, "block.anvil.land", 0.7F, 0.5F), new Cue(When.LOOSE, 0.02, "entity.player.attack.strong", 1.4F, 0.5F), new Cue(When.LOOSE, BOOM, "entity.generic.explode", 2.6F, 0.5F), new Cue(When.LOOSE, BOOM + 0.06, "entity.warden.sonic_boom", 0.6F, 0.5F),
            new Cue(When.LOOSE, BOOM + 0.16, "entity.generic.explode", 2.2F, 0.4F), new Cue(When.LOOSE, SINK, "block.gravel.break", 1.4F, 0.5F), new Cue(When.LOOSE, SINK + 0.4, "block.deepslate.break", 1.4F, 0.5F));

    @Override public Look aura(Cast c) {
        if (c.since < 0 || c.t > 0.9) return new Look(c.feet, c.stance, 0);
        return new Look(c.feet, c.t < 0 ? c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS) : c.stance, 0, c.focus(1, c.t < 0 ? 0.20 + 0.30 * c.charge : 0.30 * (1 - span(c.t, 0.3, 0.9))));
    }

    /** El último tirón del martinete, de 1 a 0. */
    private static double tug(Cast c) {
        double last = 0;
        for (double at : new double[] {0.30, 0.62, 0.95}) if (c.charge >= at) last = Math.max(last, 1 - (c.charge - at) / 0.12 - Math.max(0, c.over) * 6);
        return Math.max(0, last);
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double[] aim = norm(c.aim), flat = norm(new double[] {aim[0], 0, aim[2]});
        if (Math.abs(aim[1]) > 0.98) flat = new double[] {0, 0, 1};
        double reach = c.t < 0 ? 9 + 3 * c.charge : c.reach; // cargando, aún no se sabe dónde acaba: lo que llegaría en llano
        double[] end = c.spot != null && c.t >= 0 ? new double[] {c.spot[0], c.spot[1], c.spot[2]} : add(new double[] {0, 1.62, 0}, aim, reach);
        double far = c.t < 0 ? reach : Math.max(2.5, Math.hypot(end[0], end[2])), ago = c.t - BOOM;
        ram(s, c, aim);
        if (c.t < 0) {
            stones(s, c);
            // La raja, que va buscando el camino.
            double go = 1.2 + (far - 1.2) * smooth(c.charge) * 0.75;
            rift(s, c, flat, 0.9, go, aim, 0.10 + 0.16 * c.charge + 0.30 * tug(c), 0.45 + 0.4 * c.charge, true);
            for (int k = 0; k < 16; k++) {
                double u = (c.since * 0.8 + k * 0.618) % 1, d = 1.0 + (go - 1.0) * AuraPainter.rnd(c.seed + k, 1), side = (AuraPainter.rnd(c.seed + k, 2) - 0.5) * 1.3;
                double[] p = ground(s, flat, d, side);
                if (c.charge > 0.15 && (!c.mine || d > 2.2)) s.bit(add(p, new double[] {0, 0.05 + (0.5 + 0.9 * c.charge) * u, 0}, 1), new double[] {k + c.since * 2, k * 2, 0}, (0.10 + 0.12 * AuraPainter.rnd(c.seed + k, 3)) * Math.min(1, (1 - u) * 4), k % 2 == 0 ? Stage.Bit.STONE : Stage.Bit.UNDER);
            }
            return;
        }
        double[] fist = c.hand(s, 1), eye = {0, 1.62, 0}, tip = add(eye, aim, Math.max(far, 3));
        // El hilo de luz, y el silencio: el aire se queda partido.
        double line = 1 - span(c.t, 0.10, BOOM + 0.10);
        if (line > 0) {
            streak(s, tip, c.mine ? add(fist, aim, 1.0) : fist, 0.16 * line + 0.02, 0xFFFFFF, 1);
            trail(s, c, c.mine ? add(fist, aim, 2.4) : fist, tip, 0.55 * line, (float) line);
        }
        if (c.t < 0.30) for (int k = 0; k < 3; k++) { double d = 0.8 + 1.5 * k + c.t * 14; double[] x = norm(cross(aim, new double[] {0.01, 1, 0})), y = cross(x, aim); if (d < far) wave(s, c, add(eye, aim, d + (c.mine ? 2 : 0)), scaled(x, 1.0 + 0.4 * k), scaled(y, 1.0 + 0.4 * k), c.t * 1.3, 0.9 - 0.2 * k); }
        double lit = Math.max(0, 1 - Math.max(0, ago) / 1.3);
        rift(s, c, flat, 0.9, 0.9 + (far - 0.9) * span(c.t, 0, 0.05), aim, ago < 0 ? 0.10 : 2.4 * Math.exp(-ago * 2.4) + 0.12, lit, ago < 0);
        if (ago < 0) return;
        range(s, c, flat, far, aim, ago);
        // El final: donde acaba el puñetazo.
        double last = ago - far / FAST;
        if (last < 0) return;
        double[] foot = c.spot != null ? new double[] {end[0], c.spot[1], end[2]} : end;
        flash(s, c, add(foot, new double[] {0, 1.2, 0}, 1), 4.2 + 1.2 * c.charge, 1.0, 5, last);
        flash(s, c, add(foot, new double[] {0, 2.2, 0}, 1), 3.0, 1.0, 6, last - 0.12);
        pillar(s, c, foot, 1.5 * (1 - 0.5 * span(last, 0.2, 0.9)), 18, 3, (float) (1 - span(last, 0.12, 0.8)));
        wave(s, c, foot, 7, last);
        wave(s, c, foot, 10, last - 0.12);
        if (c.spot != null) cracks(s, c, foot[0], foot[2], 13, 2, 1, (float) Math.max(0.2, 1 - last / 1.2), 1 - span(last, 1.8, 2.6));
        if (c.crater > 0 && c.spot != null) crater(s, c, last, 1); else if (c.spot != null) dust(s, c, foot, 5, 30, 0xA8977F, last, 1);
        if (c.spot != null) quake(s, c, foot, c.crater + 1.0, c.crater + 4, last, 15, 6.5);
        for (int k = 0; k < 9 && c.spot != null; k++) { // losas enteras por los aires
            double a = k * 2.399 + 0.4, d = 1.5 + 1.8 * AuraPainter.rnd(c.seed + k, 20);
            float[] f = fall(0.4F, 9 + 6 * AuraPainter.rnd(c.seed + k, 21), 0.2F, (float) last);
            double gone = 1 - span(last, 1.5, 2.0);
            if (gone > 0) slab(s, new double[] {foot[0] + Math.cos(a) * (d + 2.8 * f[1]), foot[1] + f[0], foot[2] + Math.sin(a) * (d + 2.8 * f[1])}, new double[] {f[1] * 4 + k, k * 1.7, f[1] * 3}, k % 3 == 0 ? 3 : 2, 0.55 * gone);
        }
    }

    // ── La cordillera ────────────────────────────────────────────────────────

    /** Los picos, a un lado y a otro, de menos a más. Se abren hacia fuera, como lo que se parte en dos. */
    private static void range(Stage s, Cast c, double[] flat, double far, double[] aim, double ago) {
        int many = (int) (far / 1.25);
        double yaw = Math.atan2(flat[0], flat[2]);
        for (int i = 0; i < many * 2; i++) {
            int key = c.seed * 3 + i * 7, side = i % 2 == 0 ? 1 : -1;
            double d = 2.0 + (i / 2) * 1.25 + 0.35 * AuraPainter.rnd(key, 1), u = d / far, born = ago - d / FAST, off = side * (1.35 + 0.45 * AuraPainter.rnd(key, 2) + 1.1 * u);
            if (born < 0 || d > far + 0.6) continue;
            double[] p = ground(s, flat, d, off);
            if (1.62 + aim[1] * d - p[1] > 4.5) continue; // va por el aire: aquí el suelo ni se entera
            double sink = span(c.t, SINK + 0.35 * (1 - u) + 0.15 * AuraPainter.rnd(key, 3), GONE), big = (0.85 + 1.35 * u + 0.45 * AuraPainter.rnd(key, 4)) * (0.8 + 0.3 * c.charge) * (c.mine ? 0.72 : 1), up = snap(born / 0.13), high = 2.4 * big;
            puff(s, add(p, new double[] {side * 0.3 * flat[2], 0.35 + 0.5 * born, -side * 0.3 * flat[0]}, 1), 0.55 + 0.35 * u, 0xA8977F, key, (int) (born * AuraPainter.BEATS));
            if (sink > 0 && sink < 1) puff(s, add(p, new double[] {0, 0.3, 0}, 1), 0.5, 0xA8977F, key + 1, (int) (sink * FxPainter.PUFF_LIFE));
            if (sink >= 1) continue;
            double shake = sink > 0 ? 0.04 * Math.sin(c.t * 70 + i) : 0;
            double[] m = mul(move(p[0] + shake, p[1] - high * (1 - up) - high * 1.1 * sink * sink - 0.1, p[2]), mul(turn(0, yaw, 0), mul(turn(0, 0, -side * (0.22 + 0.22 * AuraPainter.rnd(key, 5))), mul(turn(0, AuraPainter.rnd(key, 6) * 6.28, 0), scale(PX * 1.12 * big)))));
            s.bone(MODEL, "peak_" + (1 + (int) (AuraPainter.rnd(key, 7) * 5.99)), m, AuraPainter.mix(0xFFF6E6, 0xD6C2A6, AuraPainter.rnd(key, 8)), AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.25 + 0.5 * Math.exp(-born * 4))), 0.35 + 0.65 * Math.exp(-born * 1.2) * (1 - sink));
            for (int k = 0; k < 3; k++) { // lo que salta al salir
                float[] f = fall(0.3F, 5 + 6 * AuraPainter.rnd(key + k, 9), 0.1F, (float) born);
                double a = AuraPainter.rnd(key + k, 10) * 6.2832, left = 1 - span(born, 0.9, 1.3);
                if (left > 0) s.bit(new double[] {p[0] + Math.cos(a) * 2.2 * f[1] + side * flat[2] * f[1], p[1] + f[0], p[2] + Math.sin(a) * 2.2 * f[1] - side * flat[0] * f[1]}, new double[] {f[1] * 8 + k, f[1] * 5, k}, (0.18 + 0.30 * AuraPainter.rnd(key + k, 11)) * left, k == 0 ? Stage.Bit.TOP : Stage.Bit.STONE);
            }
        }
    }

    /** Un punto del suelo a {@code d} bloques y {@code side} hacia un lado. */
    private static double[] ground(Stage s, double[] flat, double d, double side) {
        double x = flat[0] * d + flat[2] * side, z = flat[2] * d - flat[0] * side;
        return new double[] {x, s.floor(x, z), z};
    }

    /** La raja: tramos torcidos, con la luz que sale por ellos. {@code high}: lo que sube. */
    private static void rift(Stage s, Cast c, double[] flat, double from, double to, double[] aim, double high, double lit, boolean thin) {
        double[] last = null;
        for (int k = 0; ; k++) {
            double d = Math.min(to, from + 0.85 * k);
            double[] p = ground(s, flat, d, d == from || !(d < to) ? 0 : (AuraPainter.rnd(c.seed + k, 30) - 0.5) * 0.5);
            p[1] += 0.03;
            if (last != null && 1.62 + aim[1] * d - p[1] < 4.5 && Math.abs(p[1] - last[1]) < 1.6) {
                double[] n = {flat[2], 0, -flat[0]};
                double w = thin ? 0.05 : 0.16;
                s.glow(new double[][] {add(last, n, -w), add(p, n, -w), add(p, n, w), add(last, n, w)}, plain(c.vivid()), 0xFFFFFF, lit);
                s.glow(new double[][] {add(add(last, n, -w * 0.45), new double[] {0, 0.01, 0}, 1), add(add(p, n, -w * 0.45), new double[] {0, 0.01, 0}, 1), add(add(p, n, w * 0.45), new double[] {0, 0.01, 0}, 1), add(add(last, n, w * 0.45), new double[] {0, 0.01, 0}, 1)}, plain(0xFFFFFF), 0xFFFFFF, lit);
                if (high > 0.06 && (!c.mine || d > 2)) curtain(s, c, last, p, high * (0.7 + 0.6 * AuraPainter.rnd(c.seed + k, 31)), k, (float) lit);
            }
            last = p;
            if (d >= to) return;
        }
    }

    // ── El martinete ─────────────────────────────────────────────────────────

    private static void ram(Stage s, Cast c, double[] aim) {
        double left = 1 - span(c.t, 0.32, 0.55);
        if (left <= 0) return;
        double near = c.mine ? 0.42 : 1, tug = tug(c), slam = c.t < 0 ? 0 : 1 - Math.pow(1 - span(c.t, 0, 0.05), 3), jerk = c.over > 0 && c.t < 0 ? 0.015 * Math.sin(c.since * 150) : 0;
        double[] hand, back;
        if (c.mine) {
            // Cargando, el brazo está echado atrás y no se ve: se le pone delante, a un lado.
            double[] cocked = add(add(add(s.eye(), s.ahead(), 1.45 - 0.12 * c.charge), s.right(), 0.50 * c.side), s.up(), -0.30);
            hand = c.t < 0 ? cocked : lerp(cocked, add(c.hand(s, 1), s.ahead(), 0.35), slam);
            back = norm(add(add(scaled(s.ahead(), -1), s.right(), 0.55 * c.side), s.up(), -0.30));
        } else {
            hand = c.hand(s, 1);
            // Cargando se abre hacia atrás y hacia fuera, para no taparle la cara; al soltar, va detrás del puño.
            double[] side = {-aim[2] * c.side, 0, aim[0] * c.side}, elbow = sub(at(c.body[2], new double[] {-1, 4, 0}), hand);
            back = norm(lerp(add(add(scaled(aim, -1), side, 0.55), new double[] {0, 0.12, 0}, 1), norm(elbow), slam));
            hand = lerp(add(at(c.body[2], new double[] {-1, 4, 0}), back, -0.30), hand, slam);
        }
        s.held(c.mine);
        int tint = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.30F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, (float) (0.35 + 0.4 * tug));
        double size = 0.72 * near * (0.35 + 0.65 * left), seen = snap(c.since / 0.18), pulled = 0.16 * snap(span(c.charge, 0.30, 0.38)) + 0.16 * snap(span(c.charge, 0.62, 0.70)) + 0.18 * snap(span(c.charge, 0.95, 1));
        double shift = (0.52 + pulled) * near * (1 - slam) + 0.10 * near * slam + jerk;
        double[] mid = add(hand, back, shift);
        s.bone(MODEL, "ram", mul(facing(add(mid, back, 0.34 * near), scaled(back, -1), 0), scale(PX * size * seen)), tint, shine, 0.8);
        for (int k = 1; k <= 3; k++) {
            double in = snap(span(c.charge, 0.30 * k - 0.24, 0.30 * k - 0.12)), spread = (0.02 + 0.36 * (k - 1)) * near * (1 - 0.8 * slam);
            if (in <= 0) continue;
            s.bone(MODEL, "ring_" + k, mul(facing(add(mid, back, spread + 0.05 * near), scaled(back, -1), c.since * (k % 2 == 0 ? -1.4 : 1.4) * (1 + 2 * c.charge) + 9 * slam), scale(PX * size * (0.6 + 0.4 * in) * (1 + 0.10 * tug))), tint, shine, 0.8);
        }
        s.held(false);
        if (c.t < 0) {
            gather(s, c, mid, (float) (0.35 * near), near);
            if (tug > 0.5) flash(s, c, add(mid, back, 0.5 * near), (0.5 + 0.5 * c.charge) * near, 0.3 * near, (int) (c.charge * 9), (1 - tug) * 0.4);
        } else if (c.t < 0.3) flash(s, c, hand, c.mine ? 0.5 : 1.5, 0.3, 1, c.t);
    }
}
