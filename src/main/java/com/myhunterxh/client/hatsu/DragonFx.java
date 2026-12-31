package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Dragón Dive. Lanzar: la cabeza revienta entre las manos y en tres bloques ya es más grande que una persona. Vuela: recta, con el cuerpo detrás en espiral y el suelo saltando a su paso. Golpear:
 * abre la boca al llegar, muerde, se para un instante y revienta. Desaparecer: del cráter sale otra vez el dragón entero, que sube dando la vuelta hasta el cielo y se deshace en escamas de luz.
 */
public final class DragonFx extends HatsuFx {

    static final String MODEL = "rhythm_echo";
    /** La velocidad del proyectil de verdad, en bloques por segundo, y lo largo que es el cuerpo. */
    static final double LEAVE = 0.10, SPEED = 23, LONG = 15, SIZE = 1.62, BITE = 0.05, BREAK = 0.17;
    /** Lo que sube después de reventar, lo deprisa que sale y lo que tarda en deshacerse. */
    private static final double CLIMB = 17, RISE = 21, GONE = 2.1;

    /** Cuándo llega: lo que tarda en volver a cruzar lo que hay hasta allí, o cuando se ha sabido, si ha sido más tarde. */
    static double hit(Cast c) {
        double takes = (c.struck == null ? 92 : length(c.struck)) / SPEED;
        return c.landed < 0 ? LEAVE + takes : c.struck == null ? c.landed : Math.max(c.landed, LEAVE + 0.75 * takes);
    }

    @Override public double lands(Cast c) { return hit(c); }
    @Override public double flies() { return 92; }
    @Override public double ends(Cast c) { return c.struck == null && c.landed >= 0 ? c.landed + 0.5 : hit(c) + BREAK + GONE; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public double hands() { return 0.6; }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - hit(c) - BREAK; return c.struck == null || t < 0 ? 0 : 1.0 * Math.pow(Math.max(0, 1 - t / 0.9), 1.4); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.LOOSE, 0, "entity.ender_dragon.flap", 1.0F, 0.7F), new Cue(When.LOOSE, LEAVE, "entity.ender_dragon.growl", 0.7F, 1.5F),
            new Cue(When.HIT, BITE, "entity.evoker_fangs.attack", 1.2F, 0.6F), new Cue(When.HIT, BREAK, "entity.generic.explode", 2.0F, 0.7F), new Cue(When.HIT, BREAK + 0.05, "entity.lightning_bolt.impact", 1.0F, 0.6F),
            new Cue(When.HIT, BREAK + 0.30, "entity.ender_dragon.growl", 1.2F, 1.2F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.45 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, 0, c.focus(1, 0.34 * (1 - c.t / 0.45) + 0.05)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, broke = after - BREAK;
        double[] hand = c.mine ? add(add(s.eye(), s.up(), -0.75), s.ahead(), 1.1) : lerp(c.hand(s, 1), c.hand(s, -1), 0.5), aim = c.flown == null || length(sub(c.flown, hand)) < 3 ? norm(c.aim) : norm(sub(c.flown, hand));
        double lost = c.struck == null && c.landed >= 0 ? Math.max(0.4, 0.35 + (c.landed - LEAVE) * SPEED) : 92;
        double[] goal = c.struck == null ? add(hand, aim, lost) : add(new double[] {c.struck[0], c.struck[1] + c.tall, c.struck[2]}, norm(sub(new double[] {c.struck[0], c.struck[1] + c.tall, c.struck[2]}, hand)), -0.75);
        Way way = new Way(hand, goal);
        double head = c.t < LEAVE ? 0.35 * c.t / LEAVE : Math.min(way.whole, 0.35 + Math.max((c.t - LEAVE) * SPEED, c.struck == null ? 0 : way.whole * span(c.t, LEAVE, hit))), run = head;
        if (c.struck != null && broke > 0) run = way.whole + CLIMB * 1.25 * (1 - Math.pow(1 - Math.min(1, broke * RISE / CLIMB / 2.2), 2.2));
        int tint = AuraPainter.mix(c.rgb, 0xFFFFFF, 0.24F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.40F);
        float ghost = (float) (c.struck != null ? 1 - span(broke, 1.25, 1.95) : c.landed >= 0 ? 1 - span(c.t - c.landed, 0, 0.45) : 1);
        flight(s, c, way, head, broke);
        body(s, c, way, run, broke, ghost, tint, shine);
        head(s, c, way, run, after, broke, ghost, tint, shine);

        // Sale de las manos: el fogonazo y dos aros de aire de pie, uno detrás de otro.
        flash(s, c, hand, c.mine ? 0.5 : 1.7, 0.2, 9, c.t - LEAVE * 0.5);
        for (int k = c.mine ? 1 : 0; k < 2; k++) if (c.t > LEAVE + 0.07 * k && c.t < LEAVE + 0.07 * k + (c.mine ? 0.16 : 0.45)) wave(s, c, add(hand, way.way, 1.0 + 2.6 * k), scaled(way.side, 2.6 - 0.6 * k), scaled(way.up, 2.6 - 0.6 * k), c.t - LEAVE - 0.07 * k, 0.9);
        if (c.t > LEAVE && c.t < LEAVE + 0.8) ring(s, c.feet, 14, 0.5, 2.4, 0.38, 0xA8977F, 3, (c.t - LEAVE) / 0.8);
        if (c.struck == null || after < BITE) return;
        flash(s, c, goal, 2.0, 1.2, 1, after - BITE);
        if (broke >= 0) burst(s, c, goal, broke);
    }

    /** Lo que deja al pasar: el suelo salta a los dos lados, si va cerca. */
    private static void flight(Stage s, Cast c, Way way, double head, double broke) {
        if (broke > 0.7) return;
        for (int k = 1; k * 0.8 < Math.min(way.whole, 40); k++) {
            double d = k * 0.8, when = c.t - LEAVE - (d - 0.35) / SPEED;
            if (when < 0 || when > 0.75) continue;
            double[] at = add(way.from, way.way, d);
            for (int n = -1; n <= 1; n += 2) {
                int key = c.seed + k * 17 + n;
                double out = 0.5 + 0.7 * AuraPainter.rnd(key, 1) + 1.4 * when, x = at[0] + way.side[0] * out * n, z = at[2] + way.side[2] * out * n, y = s.floor(x, z), v = 4.5 + 3.5 * AuraPainter.rnd(key, 2), big = 0.24 + 0.30 * AuraPainter.rnd(key, 3), up = v * when - GRAVITY * when * when / 2;
                if (at[1] - y > 3.2 || at[1] < y || c.mine && d < 2.5) continue;
                if (up > -0.2) s.bit(new double[] {x, y + up, z}, new double[] {when * 6, k + when * 4, 0}, big, k % 3 == 0 ? Stage.Bit.UNDER : Stage.Bit.TOP);
                if (k % 2 == 0) puff(s, new double[] {x, y + 0.3 + when * 0.6, z}, 0.42 + 0.3 * AuraPainter.rnd(key, 4), 0xA8977F, key, (int) (when * AuraPainter.BEATS));
            }
        }
    }

    /** El cuerpo: tramos a pasos iguales por donde ha pasado la cabeza, cada vez más finos, y sobre el lomo, su fuego. */
    private static void body(Stage s, Cast c, Way way, double run, double broke, float ghost, int tint, int shine) {
        double pace = 8.6 * PX * SIZE;
        double[] before = null;
        for (int k = 1; k * pace < LONG; k++) {
            double back = k * pace + 0.55, along = run - back;
            if (along < 0.05) break;
            double taper = Math.min(1, (LONG - back + 0.9) / 7.0), out = Math.min(1, along / (c.mine ? 5.0 : 2.6)), left = clamp(ghost * 1.8 - 0.8 * back / LONG), size = SIZE * (0.34 + 0.66 * taper) * (0.25 + 0.75 * out) * (0.4 + 0.6 * left);
            double[] at = way.at(along, back, c.t), next = way.at(along + 0.2, back - 0.2, c.t);
            boolean last = (k + 1) * pace >= LONG;
            if (left > 0) s.bone(MODEL, last ? "tail" : "seg", mul(facing(at, sub(next, at), 0.35 * Math.sin(back * 0.6 - c.t * 9)), scale(PX * size)), tint, shine, 0.72 + 0.28 * Math.sin(back * 1.3 - c.t * 18));
            if (left < 1) flecks(s, c, at, 3, c.seed + k * 7, (float) left, 0.8F);
            if (before != null && left > 0.3 && k % 2 == 0 && !(c.mine && along < 3)) trail(s, c, at, before, 1.15 * size / SIZE, (float) (0.75 * left));
            if (k % 2 == 0 || before == null) before = at;
        }
    }

    private static void head(Stage s, Cast c, Way way, double run, double after, double broke, float ghost, int tint, int shine) {
        double[] at = way.at(run, 0, c.t), next = broke > 0 ? way.at(run + 0.25, 0, c.t) : add(at, way.way, 0.25); // hasta que revienta mira a quien muerde
        double left = clamp(ghost * 1.8), grown = smooth(0.22 + run / (c.mine ? 6.5 : 3.4));
        if (left <= 0) return;
        if (after > 0 && broke < 0) at = add(at, way.way, 0.07 * Math.sin(c.t * 170));
        // La boca se abre los tres últimos bloques y se cierra de golpe. Al subir, ruge.
        double open = c.t < LEAVE ? 0.15 : broke > 0 ? 0.30 + 0.60 * smooth((broke - 0.15) / 0.25) * (1 - smooth((broke - 1.0) / 0.3)) : after < 0 ? 0.25 + 0.10 * Math.sin(c.t * 14) + 0.75 * smooth(1 - (way.whole - run) / 3.6) : 1.0 * (1 - Math.pow(clamp(after / BITE), 2)) + 0.08, nod = 0.35 * open;
        double[] m = mul(mul(facing(at, sub(next, at), 0.08 * Math.sin(c.t * 9)), turn(nod * 0.55, 0, 0)), scale(PX * SIZE * 1.12 * grown * (0.5 + 0.5 * left) * (after > BITE && broke < 0 ? 1 + 0.12 * (after - BITE) / (BREAK - BITE) : 1)));
        // La melena: fuego que se echa hacia atrás desde la nuca.
        double[] ahead = norm(sub(next, at));
        double mane = 1.5 * grown * left;
        if (run > 1.5) for (int k = 0; k < 3; k++) {
            double a = 0.9 * (k - 1);
            double[] lift = add(scaled(way.up, Math.cos(a)), way.side, Math.sin(a)), root = add(at, lift, 0.35 * mane);
            trail(s, c, add(add(root, ahead, -2.6 * mane), lift, 0.55 * mane), root, 0.55 * mane, 0.85F);
        }
        s.bone(MODEL, "head", m, tint, shine, 1);
        float[] p = s.bones(MODEL).get("jaw");
        s.bone(MODEL, "jaw", mul(m, mul(move(p[0], p[1] - 16, p[2]), turn(-open, 0, 0))), tint, shine, 1);
        if (left < 1) flecks(s, c, at, 8, c.seed, (float) left, 0.8F);
    }

    /** Revienta: hasta cuatro bloques, que es a quien alcanza. */
    private static void burst(Stage s, Cast c, double[] goal, double broke) {
        flash(s, c, goal, 5.0, 1.0, 51, broke);
        flash(s, c, goal, 3.2, 1.2, 52, broke - 0.10);
        dome(s, c, goal, c.reach * (1 - Math.pow(1 - span(broke, 0, 0.22), 2.4)), -99, 0.95 * (1 - span(broke, 0.18, 0.46)), span(broke, 0.10, 0.46));
        for (int k = 0; k < 18; k++) {
            double a = (k + AuraPainter.rnd(c.seed + k, 8)) / 18 * 6.2832, b = 1.2 * AuraPainter.rnd(c.seed + k, 9), u = span(broke, 0, 0.32), far = c.reach * 1.7 * (1 - (1 - u) * (1 - u));
            double[] way = {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}, tip = add(goal, way, far);
            if (u < 1) streak(s, tip, add(tip, way, -Math.min(far, 2.6 * (1 - u) + 0.2)), 0.13 * (1 - u) + 0.02, k % 3 == 0 ? c.vivid() : c.pale(), 0.95 * (1 - u * u));
        }
        if (c.spot != null) {
            cracks(s, c, c.spot[0], c.spot[2], Math.min(22, 2.6 * Math.max(3, c.crater)), 0, (float) Math.min(1, broke / 0.12), (float) Math.max(0, 1 - broke / 1.1), 1 - smooth((broke - 1.2) / 0.6));
            double[] low = {goal[0], c.spot[1], goal[2]};
            wave(s, c, low, c.reach, broke);
            wave(s, c, low, c.reach * 0.75, broke - 0.18);
            if (c.crater > 0) crater(s, c, broke, 1.0); else dust(s, c, c.spot, c.reach, 30, 0xA8977F, broke, 0.6);
            dust(s, c, add(low, new double[] {0, 0.5, 0}, 1), Math.max(c.crater, c.reach) * 1.15, 26, 0x8E8070, broke - 0.08, 1.2);
        }
        for (int k = 0; k < 34; k++) { // las escamas, que caen hechas luz por donde ha subido
            int key = c.seed + k * 5;
            double wait = 0.25 + 0.8 * AuraPainter.rnd(key, 4), u = (broke - wait) / (GONE - wait), a = AuraPainter.rnd(key, 1) * 6.2832, d = 0.6 + 2.8 * AuraPainter.rnd(key, 2);
            if (u > 0 && u < 1) fleck(s, c, add(goal, new double[] {Math.cos(a) * d, (2 + 9 * AuraPainter.rnd(key, 3)) * (1 - 0.6 * u), Math.sin(a) * d}, 1), 0.46, (float) Math.min(1, 2 * (1 - u)));
        }
    }

    /** Por dónde pasa: derecho hasta quien lo recibe, y desde ahí hacia arriba, dando la vuelta. */
    private static final class Way {
        final double[] from, goal, way, side, up;
        final double whole;

        Way(double[] from, double[] goal) {
            this.from = from;
            this.goal = goal;
            whole = length(sub(goal, from));
            way = norm(sub(goal, from));
            double[] x = cross(way, new double[] {0, 1, 0});
            side = length(x) < 0.05 ? new double[] {1, 0, 0} : norm(x);
            up = cross(side, way);
        }

        /** La cabeza casi no se aparta de la línea, que es por donde da; cuanto más atrás, más abierta es la espiral. */
        double[] at(double along, double back, double t) {
            if (along > whole) {
                double u = along - whole, r = 2.0 * smooth(u / 5) + 0.06 * u, a = 0.52 * u;
                double[] flat = norm(new double[] {way[0], 0, way[2]}), across = {-flat[2], 0, flat[0]};
                if (length(flat) < 0.5) { flat = new double[] {1, 0, 0}; across = new double[] {0, 0, 1}; }
                return add(add(add(goal, flat, r * Math.sin(a)), across, r * (1 - Math.cos(a)) - 0.5 * r), new double[] {0, 1, 0}, 0.62 * u * smooth(u / 3));
            }
            double much = 0.08 + 0.80 * Math.min(1, back / 6), near = Math.min(1, along / 3) * Math.min(1, (whole - along) / 2 + (back < 0.6 ? 0 : 0.15)), a = back * 0.75 - t * 11;
            return add(add(add(from, way, along), side, much * near * Math.sin(a)), up, much * near * Math.cos(a) + 0.05);
        }
    }
}
