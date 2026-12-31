package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Ciclotrón. Cargar: el cubo se enciende sobre el puño y los dieciséis dientes encajan uno a uno mientras gira, cada vez más deprisa, hasta que echa chispas. Lanzar: sale a ras, y el aire se cierra
 * detrás en dos remolinos. Vuela: abre una zanja de lado a lado. Golpear: muerde, se frena un instante echando fuego y lo cruza, y sigue. Desaparecer: no puede más y sale cada diente por su lado.
 */
public final class DiscFx extends ShotFx {

    static final String MODEL = "ripper_cyclotron";
    /** Lo que se frena al morder, lo que sigue después y lo que tarda en irse todo. */
    static final double GRIND = 0.16, ON = 0.30, GONE = 1.35;

    public DiscFx() { super(0.10, 32, 12, 70); }

    @Override public double ends(Cast c) { return c.struck == null ? hit(c) + 0.8 : breaks(c) + GONE; }
    @Override public boolean pierces() { return true; }

    /** Cuándo no puede más: de verdad, cuando se acaba el proyectil; en el ensayo, un poco después de cruzarlo. */
    private double breaks(Cast c) {
        double hit = hit(c);
        return c.flown == null ? hit + GRIND + ON : goes(c, hit) ? c.gone < 0 ? hit + 4.5 : c.gone : hit + GRIND;
    }
    @Override public double hands() { return 0.5; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) {
        if (c.struck == null || c.t < hit(c)) return 0;
        double bite = c.t - hit(c), broke = c.t - breaks(c);
        for (double[] b : c.bites) if (c.t >= b[3]) bite = Math.min(bite, c.t - b[3]);
        return Math.max(broke < 0 ? 0 : 0.7 * Math.max(0, 1 - broke / 0.5), bite < GRIND ? 0.7 : 0.6 * Math.max(0, 1 - (bite - GRIND) / 0.4));
    }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.1, "block.grindstone.use", 0.6F, 0.7F), new Cue(When.CHARGE, 0.4, "block.grindstone.use", 0.7F, 1.0F), new Cue(When.CHARGE, 0.7, "block.grindstone.use", 0.8F, 1.4F),
            new Cue(When.CHARGE, 1, "block.beacon.power_select", 0.9F, 1.9F), new Cue(When.LOOSE, 0, "item.trident.riptide_2", 1.2F, 0.8F), new Cue(When.LOOSE, 0.05, "entity.breeze.wind_burst", 1.2F, 0.7F),
            new Cue(When.HIT, 0, "block.anvil.land", 1.0F, 1.5F), new Cue(When.HIT, 0.02, "block.grindstone.use", 1.5F, 1.8F), new Cue(When.HIT, GRIND, "entity.player.attack.sweep", 1.6F, 0.5F),
            new Cue(When.HIT, GRIND + 0.02, "entity.generic.explode", 1.2F, 1.2F), new Cue(When.HIT, GRIND + ON, "item.shield.break", 1.6F, 0.6F), new Cue(When.HIT, GRIND + ON, "entity.generic.explode", 1.4F, 0.8F));

    @Override public Look aura(Cast c) { return c.t > 0.3 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, c.t < 0 ? 0.3F * c.charge : 0, c.focus(1, 0.14 + 0.18 * c.charge)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, near = c.mine && c.t < leave ? 0.30 : 1, full = 0.72 * (0.9 + 0.7 * c.charge), size = full * near * (c.t < leave ? 0.62 : 0.62 + 0.38 * snap((c.t - leave) / 0.12)), r = 22 * PX * size, fast = speed + more * c.charge;
        double[] hand = c.hand(s, 1), aim = norm(c.aim), start = c.mine ? add(hand, s.up(), 0.10) : add(hand, new double[] {0, 1, 0}, 0.30 + 0.25 * c.charge), goal = goal(c, start, far, 0), way = norm(c.t < leave ? aim : sub(goal, start));
        // Muerde despacio y luego sigue de largo.
        double past = after < 0 ? 0 : after < GRIND ? 0.5 * after / GRIND : 0.5 + fast * 0.8 * Math.min(ON, after - GRIND);
        double[] at = c.t < leave ? add(start, way, -0.45 * smooth(Math.max(0, c.t) / leave)) : after < 0 ? at(c, start, goal) : c.struck == null ? goal : c.flown != null ? c.flown : add(goal, way, past);
        double broke = c.struck == null ? after : c.t - breaks(c), spin = turns(c, Math.min(c.t, hit)) + (after > 0 ? after * 30 : 0);
        double[] x = sides(way)[0], y = sides(way)[1], flat = norm(add(y, x, c.t < leave ? 0.25 : 0.22 * Math.sin(c.t * 9)));
        double[] side = norm(cross(way, flat)), up = cross(side, way);
        int tint = AuraPainter.mix(0xD9DEE6, c.rgb, 0.34F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.50F);
        double grown = c.t < 0 ? 0.06 + 0.94 * c.charge : 1;
        if (broke < 0) {
            disc(s, c, at, side, up, way, size, spin, grown, tint, shine, 1);
            if (grown > 0.55 && !c.mine) edge(s, c, at, side, way, up, r, span(grown, 0.55, 1), spin);
        }
        if (c.t < 0) {
            gather(s, c, at, (float) r, c.mine ? 0.4 : 1.2);
            if (!c.mine && c.charge > 0.3) { stones(s, c); ring(s, c.feet, 10, 1.0 + 0.6 * ((c.since * 1.6) % 1), 0.8, 0.26, 0xA8977F, c.beat / 8, (c.since * 1.6) % 1); }
            return;
        }
        flight(s, c, start, way, side, c.t < leave ? 0 : length(sub(at, start)), r, fast, hit, broke);
        if (after < 0 || c.struck == null) { if (broke > 0) shatter(s, c, at, broke, full, tint, shine, false); return; }
        bite(s, c, goal, way, side, up, after);
        for (double[] b : c.bites) bite(s, c, b, way, side, up, c.t - b[3]);
        if (broke > 0) shatter(s, c, at, broke, full, tint, shine, true);
    }

    /** Muerde a alguien, y lo cruza. */
    private static void bite(Stage s, Cast c, double[] goal, double[] way, double[] side, double[] up, double after) {
        if (after < 0 || after > 1.2) return;
        double[] low = {goal[0], s.floor(goal[0], goal[2]), goal[2]};
        if (after < GRIND + 0.05) { // las chispas de morder, a chorro hacia atrás
            flash(s, c, goal, 1.8 + 0.5 * Math.sin(after * 90), 0.8, 2 + (int) (after / 0.05), after % 0.05);
            for (int k = 0; k < 26; k++) {
                double u = (after * 9 + k * 0.618) % 1, a = (AuraPainter.rnd(c.seed + k, c.beat) - 0.5) * 1.5, b = AuraPainter.rnd(c.seed + k, c.beat + 3) * 1.1 - 0.2, d = 0.3 + 3.6 * u;
                double[] out = norm(add(add(scaled(way, -1), side, a), new double[] {0, 1, 0}, b)), p = add(goal, out, d);
                streak(s, p, add(p, out, -0.7 * (1 - u) - 0.1), 0.06 * (1 - u) + 0.02, k % 3 == 0 ? 0xFFFFFF : k % 3 == 1 ? c.pale() : c.vivid(), 1 - u * u);
            }
        }
        // Lo que deja al cruzarlo: dos tajos en aspa que se quedan en el aire.
        double cut = after - GRIND;
        if (cut > 0) {
            for (int k = 0; k < 3; k++) {
                double a = -0.55 + 0.55 * k, w = cut - 0.04 * k;
                double[] l = add(scaled(side, Math.cos(a)), up, Math.sin(a));
                if (w > 0) slash(s, c, goal, scaled(l, 3.6 + 0.4 * k), scaled(way, 3.6), 11 + k, 1.45, span(w, 0, 0.09), 1 - span(w, 0.16, 0.55), 0.30);
            }
            flash(s, c, goal, 2.6, 0.8, 20, cut);
            wave(s, c, goal, scaled(side, 3.4), scaled(up, 3.4), cut, 0.9);
            wave(s, c, low, 3.6, cut);
            quake(s, c, low, 0.8, 3.0, cut, 12, 4);
        }
    }

    /** Las vueltas que lleva: cada vez más deprisa mientras se carga. */
    private double turns(Cast c, double t) {
        double held = c.since - c.t, u = Math.min(c.since, held);
        return (c.t < 0 ? 5 * c.since + 9 * c.since * c.since : 5 * u + 9 * u * u) + Math.max(0, t) * 42;
    }

    private static void disc(Stage s, Cast c, double[] at, double[] side, double[] up, double[] way, double size, double spin, double grown, int tint, int shine, double glow) {
        double[] m = mul(axes(side, up, way, at), mul(turn(0, spin, 0), scale(PX * size)));
        s.bones(MODEL).forEach((bone, p) -> {
            int k = number(bone);
            boolean tooth = bone.startsWith("tooth");
            double when = k < 0 ? 0 : tooth ? 0.28 + 0.040 * ((k * 5) % 16) : 0.10 + 0.03 * k, in = span(grown, when, when + 0.08);
            if (in <= 0) return;
            double turn = k < 0 ? 0 : tooth ? -k * Math.PI / 8 : -k * Math.PI / 3;
            s.bone(MODEL, bone, mul(m, mul(seat(p, 16, tooth ? 1 + 1.1 * (1 - in) * (1 - in) : 1), mul(turn(0, turn, 0), scale(0.3 + 0.7 * snap(in))))), tint, shine, glow * (0.55 + 0.45 * Math.exp(-Math.pow((grown - when - 0.08) * 14, 2))));
        });
    }

    /** El filo: el dibujo del tajo, dando la vuelta entera, y las chispas que se le escapan. */
    private static void edge(Stage s, Cast c, double[] at, double[] side, double[] way, double[] up, double r, double much, double spin) {
        swirl(s, c, at, scaled(side, r * 1.30), scaled(way, r * 1.30), 0.62, 0.85 * much);
        for (int k = 0; k < 5; k++) {
            double a = -spin * 0.6 + k * 1.2566 + AuraPainter.rnd(c.seed + k, c.beat) * 0.6;
            double[] n = add(scaled(side, Math.cos(a)), way, Math.sin(a)), p = add(at, n, r), q = add(add(at, n, r + 0.7 * much), up, 0.5 * (AuraPainter.rnd(c.seed + k, c.beat + 7) - 0.5));
            bolt(s, c, p, q, 0.22 * much, 40 + k, 0.2F);
        }
    }

    /** La zanja y los dos remolinos que se cierran detrás. */
    private void flight(Stage s, Cast c, double[] from, double[] way, double[] side, double run, double r, double fast, double hit, double broke) {
        if (run <= 0.2) return;
        double[] at = add(from, way, run);
        boolean flying = broke < 0;
        if (flying) {
            for (int n = -1; n <= 1; n += 2) trail(s, c, add(add(at, side, 0.5 * r * n), way, -Math.min(run, 5.5)), add(at, side, 0.75 * r * n), r * 0.60, 1);
            for (int k = 1; k < 4; k++) if (run > k * 1.5) swirl(s, c, add(at, way, -1.5 * k), scaled(side, r * (1.25 - 0.18 * k)), scaled(way, r * (1.25 - 0.18 * k)), 0.66, 0.70 - 0.18 * k);
            for (int k = 0; k < 8; k++) { double o = (AuraPainter.rnd(c.seed + k, c.beat) - 0.5) * 2.6 * r, l = 1.2 + 2.6 * AuraPainter.rnd(c.seed + k, c.beat + 4); double[] p = add(add(at, side, o), way, -0.4 - AuraPainter.rnd(k, c.beat)); if (run > l) streak(s, p, add(p, way, -l), 0.05, c.pale(), 0.8); }
        }
        for (int k = 1; k * 0.75 < Math.min(run, 34); k++) {
            double d = k * 0.75, when = c.t - leave - d / fast - (d > run - 9 && c.t > hit ? 0 : 0);
            if (when < 0 || when > 1.0 || c.mine && d < 2.5) continue;
            double[] p = add(from, way, d);
            double low = s.floor(p[0], p[2]);
            if (p[1] - low > 3 || p[1] < low - 0.5) continue;
            double[] q = add(p, way, 0.75);
            if (when < 0.42) curtain(s, c, new double[] {p[0], low + 0.03, p[2]}, new double[] {q[0], low + 0.03, q[2]}, 1.7 * (1 - span(when, 0.05, 0.42)), k % 5, (float) (1 - span(when, 0.08, 0.42)));
            for (int n = -1; n <= 1; n += 2) {
                int key = c.seed + k * 13 + n;
                double out = 0.35 + 2.0 * when * (0.5 + AuraPainter.rnd(key, 1)), v = 4.5 + 4 * AuraPainter.rnd(key, 2), h = v * when - 10 * when * when, gx = p[0] + side[0] * out * n, gz = p[2] + side[2] * out * n;
                if (h > -0.15) s.bit(new double[] {gx, s.floor(gx, gz) + h, gz}, new double[] {when * 8, k, n * when * 7}, 0.18 + 0.26 * AuraPainter.rnd(key, 3), k % 3 == 0 ? Stage.Bit.STONE : k % 3 == 1 ? Stage.Bit.TOP : Stage.Bit.UNDER);
            }
            if (k % 2 == 0) puff(s, new double[] {p[0], low + 0.35 + 0.6 * when, p[2]}, 0.55, 0xA8977F, c.seed + k, (int) (when * AuraPainter.BEATS));
        }
    }

    private static void shatter(Stage s, Cast c, double[] at, double broke, double size, int tint, int shine, boolean big) {
        double left = 1 - span(broke, 0.7, GONE);
        flash(s, c, at, big ? 3.6 : 1.6, 0.8, 30, broke);
        if (big) {
            if (broke < 0.5) dome(s, c, at, 3.4 * snap(span(broke, 0, 0.2)), s.floor(at[0], at[2]) + 0.02, 0.8 * (1 - span(broke, 0.14, 0.5)), span(broke, 0.10, 0.5));
            swirl(s, c, at, new double[] {4.4 * span(broke, 0, 0.3), 0, 0}, new double[] {0, 0, 4.4 * span(broke, 0, 0.3)}, 0.4, 1 - span(broke, 0.1, 0.5));
            pillar(s, c, new double[] {at[0], s.floor(at[0], at[2]), at[2]}, 0.9, 11, 31, (float) (1 - span(broke, 0.08, 0.5)));
            dust(s, c, new double[] {at[0], s.floor(at[0], at[2]), at[2]}, 3.6, 22, 0xA8977F, broke, 0.7);
        }
        for (int k = 0; k < 16; k++) {
            double a = k * 0.3927 + 0.2, v = 6 + 6 * AuraPainter.rnd(c.seed + k, 1);
            shard(s, c, MODEL, "tooth_" + k, at, new float[] {(float) (Math.cos(a) * v), (float) (2 + 5 * AuraPainter.rnd(c.seed + k, 2)), (float) (Math.sin(a) * v)}, size, (float) broke, (float) left, tint, shine);
            double u = span(broke, 0, 0.22);
            double[] n = {Math.cos(a), 0.12, Math.sin(a)};
            if (u < 1) streak(s, add(at, n, 1 + 4.5 * u), add(at, n, 0.6 + 3 * u), 0.10 * (1 - u) + 0.02, k % 2 == 0 ? c.pale() : c.vivid(), 1 - u);
        }
    }
}
