package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Cañón del núcleo. Cargar: el pecho se le abre por pasos, como una máquina: las puertas, las tapas, las seis hojas del aro, y dentro el núcleo, que se va poniendo blanco. Lanzar: por un momento se apaga.
 * Golpear: un chorro recto y macizo que sale del pecho, con aros que corren por él, atraviesa a todos los de la fila y deja el suelo quemado debajo. Desaparecer: seis segundos echando vapor con los radiadores al
 * rojo, hasta que se enfría y se cierra de un portazo.
 */
public final class CannonFx extends HatsuFx {

    static final String MODEL = "canon_nucleo";
    static final double FIRE = 0.10, ARRIVE = 0.16, WANE = 0.62, CUT = 0.86, HOT = 6, HALF = 0.6;
    private static final int CORE = 0xFF9A2E, METAL = 0xC9CDD6, EMBER = 0xFF5A1E, STEAM = 0xDDE2E8;

    /** Lo que tarda en enfriarse: lo dice el aviso. */
    private static double hot(Cast c) { return c.lasts > 0 ? c.lasts : HOT; }

    @Override public double ends(Cast c) { return hot(c) + 0.4; }
    @Override public boolean follows() { return true; }
    @Override public boolean owns() { return true; } // el calor es suyo: que caiga a quien le ha dado no lo enfría
    @Override public boolean busy(Cast c) { return c.t < CUT + 0.1; }
    @Override public double hands() { return 0.9; }
    @Override public double shock(Cast c) { return c.t < FIRE || c.t > CUT ? 0 : (0.25 + 0.45 * c.charge) * (c.t < ARRIVE + 0.1 ? 1 : 0.5); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.CHARGE, 0.06, "block.iron_door.open", 0.9F, 0.7F), new Cue(When.CHARGE, 0.32, "block.piston.extend", 0.8F, 1.1F), new Cue(When.CHARGE, 0.55, "block.iron_trapdoor.open", 0.9F, 1.3F),
            new Cue(When.CHARGE, 0.72, "block.beacon.activate", 0.8F, 1.5F), new Cue(When.CHARGE, 0.98, "block.beacon.power_select", 0.8F, 1.6F), new Cue(When.LOOSE, 0, "block.beacon.deactivate", 0.7F, 2.0F),
            new Cue(When.LOOSE, FIRE, "entity.warden.sonic_boom", 0.9F, 1.3F), new Cue(When.LOOSE, FIRE, "entity.generic.explode", 0.8F, 1.4F), new Cue(When.LOOSE, CUT, "block.fire.extinguish", 0.9F, 0.6F),
            new Cue(When.LOOSE, 2.4, "block.lava.extinguish", 0.5F, 0.8F), new Cue(When.LOOSE, 4.3, "block.fire.extinguish", 0.4F, 0.9F), new Cue(When.LOOSE, HOT - 0.20, "block.iron_door.close", 1.0F, 0.7F));

    @Override public Look aura(Cast c) {
        if (c.t >= 0 && c.t < FIRE) return new Look(c.feet, AuraPainter.Shape.NONE, 0);
        if (c.since < 0 || c.t > CUT || c.body == null) return new Look(c.feet, c.stance, 0);
        AuraPainter.Focus chest = c.focus(c.body[1], new double[] {0, 5, -3}, c.t < 0 ? 0.18 + 0.30 * c.charge : 0.5 * (1 - c.t / CUT));
        return new Look(c.feet, c.t < 0 ? c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS) : c.stance, 0, chest);
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        Cast fire = c.dyed(CORE);
        double hot = hot(c), cold = c.t < 0 ? 0 : span(c.t, CUT, hot), shut = span(c.t, hot - 0.9, hot - 0.16), heat = c.t < 0 ? 0.25 * c.charge : c.t < CUT ? 1 : Math.pow(1 - cold, 1.3);
        double kick = c.t < FIRE ? 0 : Math.exp(-(c.t - FIRE) * 6), pulse = c.t < 0 && c.charge >= 1 ? 0.5 + 0.5 * Math.sin(c.t * 30) : 0;
        double[] m = seat(s, c, kick);
        works(s, c, m, heat, shut, pulse);
        radiators(s, c, heat, shut);
        double[] mouth = at(m, new double[] {0, 0, -3});
        if (c.t < 0) {
            gather(s, fire, mouth, c.mine ? 0.15F : 0.45F, c.mine ? 0.4 : 1);
            stones(s, c);
            if (c.charge > 0.5) cracks(s, fire, c.feet[0], c.feet[2], 3.5, 3, (float) span(c.charge, 0.5, 1), c.charge >= 1 ? 0.8F : 0, 0.9);
            return;
        }
        double[] eye = add(c.feet, new double[] {0, 1.62, 0}, 1), way = norm(c.aim), goal = add(eye, way, Math.max(2, c.reach));
        beam(s, fire, c, mouth, goal);
        steam(s, c, m, hot, cold);
        // Cuando se cierra: un último resoplido.
        double slam = c.t - (hot - 0.16);
        if (slam >= 0 && !c.mine) ring(s, add(at(m, new double[3]), new double[] {0, -0.3, 0}, 1), 7, 0.25, 0.7, 0.20, STEAM, 3, slam / 0.45);
    }

    /** Dónde va el aro: delante del pecho, o abajo en la vista, sin llegar a la mira. */
    private static double[] seat(Stage s, Cast c, double kick) {
        if (c.mine) {
            double rise = c.t < 0 ? smooth(span(c.charge, 0, 0.25)) : 1 - smooth(span(c.t, CUT, CUT + 0.5));
            double[] at = add(add(add(s.eye(), s.up(), -1.02 + 0.34 * rise - 0.05 * kick), s.ahead(), 0.94 - 0.10 * kick), s.right(), 0.004 * Math.sin(c.t * 120) * (c.t < 0 ? c.charge : kick));
            return mul(axes(s.right(), s.up(), s.ahead(), at), scale(PX * 0.56));
        }
        double out = c.t < 0 ? smooth(span(c.charge, 0.1, 0.5)) : 1 - span(c.t, hot(c) - 0.5, hot(c) - 0.16);
        return mul(worn(c.body[1]), mul(move(0, -4.6, -2.1 - 1.9 * out + 1.6 * kick), scale(0.72 + 0.16 * out)));
    }

    /** El mecanismo: cada pieza se abre en su momento. */
    private static void works(Stage s, Cast c, double[] m, double heat, double shut, double pulse) {
        double u = c.t < 0 ? c.charge : 1, in = Math.min(span(u, 0, 0.05), 1 - span(c.t, hot(c) - 0.10, hot(c) + 0.06));
        if (in <= 0 || c.mine && c.t > CUT + 0.5) return;
        java.util.Map<String, float[]> p = s.bones(MODEL);
        double doors = snap(span(u, 0.08, 0.30)) * (1 - smooth(span(shut, 0.72, 1))), lids = snap(span(u, 0.32, 0.50)) * (1 - smooth(span(shut, 0.35, 0.65))), tremble = c.t >= FIRE && c.t < CUT ? 0.06 * Math.sin(c.t * 150) : 0;
        int metal = AuraPainter.mix(METAL, EMBER, (float) (0.40 * heat)), shine = AuraPainter.mix(CORE, 0xFFFFFF, 0.45F);
        double[] from = mul(m, scale(in, in, 1));
        put(s, p, from, "aro", new double[3], 1, AuraPainter.mix(METAL, EMBER, (float) (0.65 * heat)), shine, 0.25 + 0.75 * heat);
        put(s, p, from, "right_puerta", new double[] {0, -2.15 * doors + tremble, 0}, 1, metal, shine, 0.4);
        put(s, p, from, "left_puerta", new double[] {0, 2.15 * doors - tremble, 0}, 1, metal, shine, 0.4);
        put(s, p, from, "tapa_up", new double[] {-1.9 * lids + tremble, 0, 0}, 0.4 + 0.6 * lids, metal, shine, 0.4);
        put(s, p, from, "tapa_down", new double[] {1.9 * lids - tremble, 0, 0}, 0.4 + 0.6 * lids, metal, shine, 0.4);
        for (int k = 1; k <= 6; k++) { // las hojas, de una en una
            double open = snap(span(u, 0.50 + 0.04 * k, 0.60 + 0.04 * k)) * (1 - smooth(span(shut, 0.05 * k, 0.05 * k + 0.2)));
            float[] q = p.get("hoja_" + k);
            double r = Math.hypot(q[0], q[1] - 16), x = q[0] / r, y = (q[1] - 16) / r;
            // Se levanta hacia fuera por su enganche, como un pétalo.
            double[] lift = mul(move(q[0] + x * 1.6 * open, q[1] - 16 + y * 1.6 * open, q[2] - 0.8 * open), around(new double[] {-y, x, 0}, 1.75 * open));
            s.bone(MODEL, "hoja_" + k, mul(from, mul(lift, turn(0, 0, Math.atan2(y, x)))), metal, shine, 0.3);
        }
        double big = c.t < 0 ? 0.55 + 0.45 * u + 0.10 * pulse : c.t < FIRE ? 1.1 - 0.85 * smooth(c.t / FIRE) : c.t < CUT ? 1.25 : 0.75 - 0.35 * span(c.t, CUT, hot(c));
        int core = AuraPainter.mix(c.t > CUT ? AuraPainter.mix(CORE, 0x5A2010, (float) (1 - heat)) : CORE, 0xFFFFFF, (float) (c.t < 0 ? 0.65 * u * u : c.t < CUT ? 0.9 : 0.15 * heat));
        double spin = c.t < 0 ? c.since * (1 + 7 * u) : c.t * 9 * (0.15 + 0.85 * heat);
        s.bone(MODEL, "core", mul(from, mul(move(0, 0, -0.4), mul(turn(spin * 0.7, spin, spin * 0.4), scale(big)))), core, core, c.t >= 0 && c.t < FIRE ? 0.3 : Math.max(0.25, c.t < CUT ? 1 : heat));
    }

    private static void put(Stage s, java.util.Map<String, float[]> p, double[] m, String bone, double[] turn, double high, int tint, int shine, double glow) {
        float[] q = p.get(bone);
        s.bone(MODEL, bone, mul(m, mul(move(q[0], q[1] - 16, q[2]), mul(turn(turn[0], turn[1], turn[2]), scale(1, high, 1)))), tint, shine, Math.min(1, glow));
    }

    /** Un giro alrededor de un eje cualquiera. */
    private static double[] around(double[] n, double a) {
        double c = Math.cos(a), s = Math.sin(a), k = 1 - c;
        return new double[] {c + n[0] * n[0] * k, n[0] * n[1] * k - n[2] * s, n[0] * n[2] * k + n[1] * s, 0, n[1] * n[0] * k + n[2] * s, c + n[1] * n[1] * k, n[1] * n[2] * k - n[0] * s, 0, n[2] * n[0] * k - n[1] * s, n[2] * n[1] * k + n[0] * s, c + n[2] * n[2] * k, 0};
    }

    /** Los cuatro radiadores de la espalda: salen con la carga y se quedan al rojo. */
    private static void radiators(Stage s, Cast c, double heat, double shut) {
        if (c.mine) return;
        double up = (c.t < 0 ? snap(span(c.charge, 0.34, 0.60)) : 1) * (1 - smooth(span(shut, 0.5, 1)));
        if (up <= 0.02) return;
        int tint = AuraPainter.mix(0x8A8F9A, EMBER, (float) (0.9 * heat));
        for (int k = 0; k < 4; k++) s.bone(MODEL, "radiador", fin(c, k, up), tint, AuraPainter.mix(EMBER, 0xFFFFFF, 0.4F), Math.min(1, 1.1 * heat));
    }

    private static double[] fin(Cast c, int k, double up) {
        int side = k % 2 == 0 ? 1 : -1, low = k / 2;
        return mul(worn(c.body[1]), mul(move(side * (2.4 + 0.6 * low), low == 0 ? -1.6 : -5.6, 2), mul(turn(0.95 + 0.25 * low, 0, -side * (0.55 + 0.35 * low)), scale(0.9, 0.95 * up, 0.9))));
    }

    /** El chorro: un prisma de luz dentro de otro, con aros que corren. */
    private static void beam(Stage s, Cast f, Cast c, double[] mouth, double[] goal) {
        if (c.t < FIRE || c.t > CUT + 0.25) return;
        double run = span(c.t, FIRE, ARRIVE), left = 1 - smooth(span(c.t, WANE, CUT)), wide = HALF * left * (1 + 0.45 * Math.exp(-(c.t - FIRE) * 14)) * (1 + 0.04 * Math.sin(c.t * 90));
        double[] tip = lerp(mouth, goal, run), d = sub(tip, mouth), way = norm(sub(goal, mouth));
        double l = length(d), all = length(sub(goal, mouth)), spin = c.t * 5;
        double[][] side = sides(way);
        if (left > 0.01 && l > 0.1) {
            int many = Math.max(1, (int) Math.ceil(l / 2.5));
            Print out = jet(f, 1, (float) (0.45 * left)), in = jet(f, 9, 1);
            for (int i = 0; i < many; i++) for (int n = 0; n < 2; n++) {
                double a0 = l * i / many, a1 = l * (i + 1) / many, r0 = width(c, a0) * wide * (n == 0 ? 1 : 0.50), r1 = width(c, a1) * wide * (n == 0 ? 1 : 0.50), turn = n == 0 ? spin : -spin * 0.6;
                double[] p = add(mouth, way, a0), q = add(mouth, way, a1);
                for (int k = 0; k < 4; k++) {
                    double b0 = turn + k * 1.5708, b1 = b0 + 1.5708;
                    double[] u = add(scaled(side[0], Math.cos(b0)), side[1], Math.sin(b0)), v = add(scaled(side[0], Math.cos(b1)), side[1], Math.sin(b1));
                    s.glow(new double[][] {add(p, u, r0 * 1.2), add(q, u, r1 * 1.2), add(q, v, r1 * 1.2), add(p, v, r0 * 1.2)}, n == 0 ? out : in, 0xFFFFFF, n == 0 ? 0.62 : 1);
                }
            }
            int shine = AuraPainter.mix(CORE, 0xFFFFFF, 0.55F);
            for (int k = 0; k < 6; k++) { // los aros que corren
                double at = (c.t * 26 + k * all / 6) % all, r = width(c, at);
                if (at < l && (!c.mine || at > 2.5)) s.bone(MODEL, "anillo", mul(facing(add(mouth, way, at), way, c.t * 6 + k), scale(PX * 1.55 * wide / HALF * r * (1 + 0.12 * Math.sin(c.t * 40 + k)))), shine, shine, 1);
            }
            // Lo que se le escapa por los lados.
            for (int k = 0; k < 14; k++) {
                int key = c.seed + k * 17 + c.beat * 5;
                double at = l * AuraPainter.rnd(key, 1), a = AuraPainter.rnd(key, 2) * 6.2832;
                if (c.mine && at < 4) continue;
                double[] o = add(scaled(side[0], Math.cos(a)), side[1], Math.sin(a)), p = add(add(mouth, way, at), o, wide * 1.15);
                streak(s, p, add(add(p, way, 1.0), o, 0.35), 0.05 * left, k % 3 == 0 ? 0xFFFFFF : f.pale(), 0.9);
            }
        }
        // La boca, y el suelo que se quema debajo.
        if (!c.mine) { flash(s, f, mouth, 1.7, 0.5, 2, c.t - FIRE); corona(s, f, mouth, 0.55 * left + 0.01, (float) left); }
        ring(s, c.feet, 12, 0.5, 2.4, 0.42, 0xB0A48E, 4, (c.t - FIRE) / 0.6);
        for (double z = 1.6; z < all - 0.5; z += 2.2) {
            double[] p = add(mouth, way, z);
            double floor = s.floor(p[0], p[2]), ago = c.t - FIRE - 0.06 * z / all;
            if (p[1] - floor > 2.4 || p[1] < floor || ago < 0) continue;
            cracks(s, f, p[0], p[2], 3, (int) (z * 5), (float) span(ago, 0, 0.12), (float) Math.max(0, 1 - ago / 1.6), 0.9 * (1 - span(ago, 1.2, 2.6)));
            for (int k = -1; k <= 1; k += 2) puff(s, new double[] {p[0] + side[0][0] * k * (0.6 + 1.6 * ago), floor + 0.25 + 0.4 * ago, p[2] + side[0][2] * k * (0.6 + 1.6 * ago)}, 0.36, 0xB0A48E, (int) (z * 3) + k, (int) (ago * 15));
        }
        // A quien atraviesa, y donde se para.
        double since = c.t - ARRIVE;
        if (since < 0) return;
        if (c.struck != null && !c.wall) {
            flash(s, f, c.chest(), 1.3, 0.9, 3, since);
            for (double[] o : c.others) flash(s, f, o, 1.2, 0.9, 4, since - 0.02);
        }
        double big = 0.8 + 0.4 * c.charge;
        flash(s, f, goal, 2.3 * big, 0.5, 5, since);
        flash(s, f, goal, 1.5 * big, 0.5, 8, since - 0.25);
        wave(s, f, goal, scaled(side[0], 2.6 * big), scaled(side[1], 2.6 * big), since, 1);
        wave(s, f, goal, scaled(side[0], 1.7 * big), scaled(side[1], 1.7 * big), since - 0.16, 0.8);
        for (int k = 0; k < 9; k++) {
            double a = k * 0.698 + 0.3, r = 0.35 + 1.5 * (1 - Math.exp(-since * 5));
            puff(s, add(add(goal, side[0], Math.cos(a) * r), side[1], Math.sin(a) * r), 0.5 * big, 0xC08A50, k, (int) (since * 13), 0.5 * (1 - span(since, 0, 0.5)));
        }
        for (int k = 0; k < 10 && left > 0.1; k++) { // chispas que rebotan
            int key = c.seed + k * 29 + c.beat * 3;
            double a = AuraPainter.rnd(key, 1) * 6.2832, r = 0.4 + 1.5 * AuraPainter.rnd(key, 2);
            double[] o = add(add(scaled(side[0], Math.cos(a)), side[1], Math.sin(a)), way, -0.7);
            streak(s, add(goal, o, r), add(goal, o, r * 0.35), 0.06, k % 2 == 0 ? 0xFFFFFF : f.vivid(), 1);
        }
    }

    /** Lo gordo que es a cada distancia, de 0 a 1: por sus ojos sale fino, para no tapar la mira. */
    private static double width(Cast c, double at) { return c.mine ? 0.16 + 0.84 * smooth(at / 9) : 0.55 + 0.45 * Math.min(1, at / 0.9); }

    private static Print jet(Cast f, int key, float left) {
        float much = notch(left, 8);
        int seed = f.seed + key, beat = f.beat;
        return new Print(List.of("jet", f.rgb, seed, beat, much), FxPainter.JET, FxPainter.JET_HIGH, p -> FxPainter.jet(p, f.rgb, seed, beat, much));
    }

    /** El vapor: a chorros al principio y a golpes al final. */
    private static void steam(Stage s, Cast c, double[] m, double hot, double cold) {
        if (c.t < WANE || c.t > hot - 0.1) return;
        double ago = c.t - WANE;
        for (int j = 0; j < 6; j++) {
            boolean front = j >= 4;
            double[] from, way;
            int side = j % 2 == 0 ? 1 : -1;
            if (c.mine) {
                if (!front) continue;
                from = add(add(add(s.eye(), s.right(), 0.75 * side), s.up(), -0.62), s.ahead(), 1.0);
                way = add(scaled(s.up(), 0.55), s.right(), 0.35 * side);
            } else if (front) {
                from = at(m, new double[] {side * 5, 3, -2});
                way = add(way(c.body[1], new double[] {-side * 14, -1, -7}), new double[] {0, 0.12, 0}, 1);
            } else {
                double[] f = fin(c, j, 1);
                from = at(f, new double[] {0, 9, 0});
                way = norm(way(f, new double[] {0, 1, 0}));
                way[1] += 0.5;
            }
            double every = 0.085 + 0.05 * (j % 3) + 0.30 * cold * cold;
            for (int n = (int) Math.max(0, Math.floor((ago - 0.75) / every)); n * every <= ago; n++) {
                int key = c.seed + j * 31 + n * 7;
                double old = ago - n * every - 0.03 * AuraPainter.rnd(key, 1), u = old / 0.72;
                if (old < 0 || u >= 1 || AuraPainter.rnd(key, 2) < cold * 0.55) continue;
                double out = (c.mine ? 0.45 : 1.25) * (1 - Math.exp(-old * 3.4)) * (1 - 0.35 * cold);
                double[] at = add(add(from, way, out), new double[] {0.10 * Math.sin(key), 0.35 * old * old + 0.25 * old, 0.10 * Math.cos(key)}, c.mine ? 0.5 : 1);
                puff(s, at, (0.14 + 0.34 * u) * (1 - 0.3 * cold) * (c.mine ? 0.45 : 1), STEAM, key, (int) (u * FxPainter.PUFF_LIFE));
            }
        }
    }
}
