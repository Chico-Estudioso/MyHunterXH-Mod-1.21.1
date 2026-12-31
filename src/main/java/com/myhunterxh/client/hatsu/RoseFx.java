package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Bomba Rosa. Cargar: el capullo se cierra en la mano, pétalo sobre pétalo, y le late una luz dentro. Lanzar: cae en arco, dando vueltas, con el rabo por detrás. Golpear: se clava de pie, todo se
 * calla un instante, y se abre: quince pétalos del tamaño de una casa que llegan justo hasta donde hace daño. Y revienta. Desaparecer: el humo sube y hace otra rosa, y los pétalos caen negros,
 * los cinco segundos que dura lo que deja.
 */
public final class RoseFx extends HatsuFx {

    static final String MODEL = "rose_bomb";
    static final double LEAVE = 0.08, HUSH = 0.06, BLOOM = 0.27, GONE = 3.6;
    /** Cuántos pétalos tiene cada vuelta. */
    private static final int[] TURNS = {3, 5, 7};
    private static final String[] PETALS = {"petal_a", "petal_b", "petal_c"};

    /** Lo que tarda en llegar, en el ensayo: la cuenta de verdad, que baja 0,03 cada tick. */
    static double hit(Cast c) {
        double takes = (c.struck == null ? 40 : length(c.struck)) / (26 + 10 * c.charge);
        return c.landed < 0 ? LEAVE + takes * 1.04 : c.struck == null ? c.landed : Math.max(c.landed, LEAVE + 0.75 * takes);
    }

    @Override public double lands(Cast c) { return hit(c); }
    @Override public double flies() { return 60; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.6; }
    @Override public double hands() { return 0.6; }
    @Override public double ends(Cast c) { return hit(c) + (c.struck == null ? 0.4 : HUSH + GONE); }
    @Override public java.util.List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) { double t = c.t - hit(c) - HUSH; return c.struck == null || t < 0 ? 0 : 1.3 * Math.pow(Math.max(0, 1 - t / 1.3), 1.4) + (t < BLOOM ? 0.4 : 0); }

    private static final java.util.List<Cue> CUES = java.util.List.of(new Cue(When.CHARGE, 0.1, "block.azalea_leaves.place", 1.0F, 0.6F), new Cue(When.CHARGE, 0.45, "block.azalea_leaves.place", 1.0F, 0.75F), new Cue(When.CHARGE, 0.75, "block.azalea_leaves.place", 1.0F, 0.9F),
            new Cue(When.CHARGE, 1, "entity.warden.heartbeat", 1.2F, 1.4F), new Cue(When.LOOSE, 0, "entity.snowball.throw", 1.0F, 0.5F), new Cue(When.HIT, 0, "block.amethyst_block.hit", 1.0F, 0.5F),
            new Cue(When.HIT, HUSH, "block.beacon.activate", 1.6F, 1.6F), new Cue(When.HIT, HUSH + 0.05, "entity.warden.sonic_charge", 1.0F, 1.7F), new Cue(When.HIT, HUSH + BLOOM, "entity.generic.explode", 2.5F, 0.5F),
            new Cue(When.HIT, HUSH + BLOOM + 0.05, "entity.dragon_fireball.explode", 2.0F, 0.5F), new Cue(When.HIT, HUSH + BLOOM + 0.6, "entity.wither.ambient", 0.6F, 0.6F));

    @Override public Look aura(Cast c) { return c.t > 0.35 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, c.stance, c.t < 0 ? 0.35F * c.charge : 0, c.focus(1, 0.16 + 0.20 * c.charge)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        double hit = hit(c), after = c.t - hit, near = c.mine && c.t < LEAVE ? 0.42 : 1, size = (0.9 + 0.8 * c.charge) * 0.62 * near;
        double[] hand = add(c.hand(s, 1), c.mine ? s.up() : new double[] {0, 1, 0}, c.mine ? 0.04 : 0.10), aim = norm(c.aim);
        double[] foot = c.struck == null ? null : new double[] {c.struck[0], Math.max(c.struck[1], s.floor(c.struck[0], c.struck[2]) > c.struck[1] - 0.5 ? s.floor(c.struck[0], c.struck[2]) : c.struck[1]), c.struck[2]};
        if (c.spot != null && foot != null) foot[1] = c.spot[1];
        if (after < 0 || c.struck == null) {
            double lost = c.struck == null && after > 0 ? 1 - span(after, 0, 0.35) : 1;
            if (lost <= 0) return;
            double[] at = c.t < LEAVE ? add(hand, aim, -0.25 * smooth(Math.max(0, c.t) / LEAVE)) : c.flown != null ? c.flown : arc(c, hand, foot, span(c.t, LEAVE, hit));
            double shut = c.t < 0 ? 0.05 + 0.95 * c.charge : 1, beat = 0.5 + 0.5 * Math.sin(c.since * (7 + 9 * shut));
            // En la mano, de pie; en el aire, con la flor por delante y dando vueltas.
            double[] m = c.t < LEAVE ? mul(move(at), turn(0.12 * Math.sin(c.since * 3), c.since * 1.4, 0.10)) : mul(facing(at, sub(arcNext(c, hand, foot, hit), at), c.t * 9), turn(Math.PI / 2 + 0.25 * Math.sin(c.t * 15), 0, 0));
            bud(s, c, mul(m, scale(PX * size * lost * (1 + 0.04 * beat * shut))), shut, 0, 1, 0.35 + 0.45 * beat * shut, true);
            if (c.t < 0) {
                gather(s, c, add(at, new double[] {0, 1, 0}, 7 * PX * size), (float) (0.30 * near), c.mine ? 0.4 : 1.1);
                if (c.charge > 0.3 && !c.mine) stones(s, c);
                if (!c.mine && c.charge > 0.5) for (int k = 0; k < 9; k++) petal(s, c, k, c.since, add(c.feet, new double[] {0, 1.0, 0}, 1), 1.0, 0.5);
            } else if (c.t > LEAVE) {
                double[] back = norm(sub(at, arcNext(c, hand, foot, hit)));
                trail(s, c, add(at, back, 2.6), at, 0.62 * size, 0.95F);
                for (int k = 0; k < 7; k++) { // deja pétalos por el camino
                    double ago = 0.03 + 0.045 * k;
                    if (c.t - ago > LEAVE) leaf(s, c, k + (int) (c.t / 0.045), add(c.flown != null ? add(at, back, ago * 28) : arc(c, hand, foot, span(c.t - ago, LEAVE, hit)), new double[] {0, -0.9 * ago, 0}, 1), 0.34, c.t * 8 + k, 1);
                }
            }
            return;
        }
        land(s, c, foot, after, size);
    }

    /** El arco: el de verdad es bajo, porque va deprisa. */
    private static double[] arc(Cast c, double[] hand, double[] foot, double u) {
        double[] goal = foot == null ? add(hand, norm(c.aim), 40) : add(foot, new double[] {0, 0.4, 0}, 1), p = lerp(hand, goal, u);
        p[1] += 0.085 * length(sub(goal, hand)) * 4 * u * (1 - u);
        return p;
    }
    private static double[] arcNext(Cast c, double[] hand, double[] foot, double hit) {
        double u = span(c.t, LEAVE, hit);
        double[] a = arc(c, hand, foot, u), b = arc(c, hand, foot, u + 0.02);
        return c.flown != null ? add(c.flown, sub(b, a), 1) : b;
    }

    /**
     * El capullo. {@code shut}: cuántas vueltas de pétalos se han cerrado ya; {@code open}: lo abierto que está, de 0 a 1.
     */
    private static void bud(Stage s, Cast c, double[] m, double shut, double open, double left, double glow, boolean stem) {
        int tint = AuraPainter.mix(AuraPainter.mix(c.rgb, 0xFF1493, 0.35F), 0xFFFFFF, 0.24F), shine = AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.45F), leaf = AuraPainter.mix(0x3F7A3A, c.rgb, 0.12F);
        float[] heart = s.bones(MODEL).get("heart");
        s.bone(MODEL, "heart", mul(m, mul(move(0, heart[1], 0), scale((0.55 + 0.45 * shut) * (1 - 0.3 * open)))), 0xFFFFFF, shine, 1);
        if (stem) {
            s.bone(MODEL, "stem", mul(m, scale(1, 1, 1)), leaf, shine, 0.3);
            for (int k = 0; k < 5; k++) s.bone(MODEL, "sepal", mul(m, turn(0, k * 1.2566, 0)), leaf, shine, 0.3);
        }
        for (int ring = 0; ring < 3; ring++) for (int k = 0; k < TURNS[ring]; k++) {
            double in = span(shut, 0.12 + 0.26 * ring + 0.05 * k, 0.24 + 0.26 * ring + 0.05 * k);
            if (in <= 0 || left <= 0) continue;
            // Cerrado se inclina hacia dentro; al abrirse caen primero los de fuera.
            double out = span(open * 1.5, 0.5 - 0.25 * ring, 1.1 - 0.25 * ring + 0.03 * k), lean = 0.9 * (1 - in) + (0.42 + 0.44 * ring) * snap(out);
            double[] own = mul(m, mul(turn(0, k * 6.2832 / TURNS[ring] + 0.5 * ring, 0), mul(move(0, 0, -(1.6 + 1.1 * ring)), turn(-lean, 0, 0))));
            s.bone(MODEL, PETALS[ring], mul(own, scale((0.5 + 0.5 * in) * (0.3 + 0.7 * left))), tint, shine, glow);
        }
    }

    private static void land(Stage s, Cast c, double[] foot, double after, double size) {
        double open = after - HUSH, boom = open - BLOOM, reach = c.reach;
        double[] up = {0, 1, 0};
        if (boom < 0) {
            double grow = open < 0 ? 0 : snap(span(open, 0, BLOOM * 0.9)), big = size + (reach / (17.5 * PX) - size) * 0.80 * grow;
            bud(s, c, mul(move(add(foot, up, 0.55 * (1 - grow) + 0.05)), mul(turn(0, open < 0 ? 0 : open * 2.2, 0), scale(PX * big))), 1, grow, 1, open < 0 ? 1 : 0.55 + 0.45 * Math.sin(open * 40), grow < 0.05);
            flash(s, c, add(foot, up, 0.8), 1.3, 0.4, 1, after);
            zone(s, c, foot[0], foot[2], reach, (float) span(after, 0, 0.08));
            for (int k = 0; k < 26 && open >= 0; k++) { // antes de reventar se lo traga todo
                double u = (open * 3.2 + k * 0.618) % 1, a = k * 2.399, e = 0.7 * AuraPainter.rnd(k, 4), far = 0.8 + reach * 1.1 * (1 - u);
                double[] dir = {Math.cos(a) * Math.cos(e), Math.sin(e), Math.sin(a) * Math.cos(e)}, p = add(add(foot, up, 1.2), dir, far);
                if (p[1] > foot[1] + 0.1) streak(s, p, add(p, dir, 0.3 + 1.1 * (1 - u)), 0.05, k % 2 == 0 ? c.pale() : c.vivid(), 0.9);
            }
            if (open > 0) pillar(s, c, foot, 0.5 + 0.7 * grow, 16, 3, (float) grow);
            cracks(s, c, foot[0], foot[2], reach * 2.4, 4, (float) span(after, 0, HUSH + BLOOM), 1, 1);
            return;
        }
        // Revienta.
        double huge = 1 + 0.55 * span(c.crater, 6, 12); // cuanto más suelo se lleva, más grande
        flash(s, c, add(foot, up, 2.2), 7.5 * huge, 2.0, 9, boom);
        flash(s, c, add(foot, up, 1.4), 5.0 * huge, 2.0, 10, boom - 0.10);
        double burst = 1 - Math.pow(1 - span(boom, 0, 0.32), 2.4);
        if (boom < 0.8) dome(s, c, add(foot, up, 0.4), reach * burst, foot[1] + 0.02, 0.95 * (1 - span(boom, 0.30, 0.75)), span(boom, 0.24, 0.75));
        for (int k = 0; k < 4; k++) wave(s, c, foot, Math.max(reach, c.crater + 1.5) * (1 + 0.12 * k), boom - 0.13 * k);
        wave(s, c, add(foot, up, 3.4), scaled(s.right(), 7.4 * huge), scaled(s.up(), 7.4 * huge), boom, 0.9);
        pillar(s, c, foot, 2.4 * huge * (1 - 0.5 * span(boom, 0.3, 1.0)), 30, 5, (float) (1 - span(boom, 0.25, 1.0)));
        for (int k = 0; k < 15; k++) { // los quince pétalos salen despedidos
            int ring = k < 3 ? 0 : k < 8 ? 1 : 2;
            double a = k * 2.399, v = 5 + 5 * AuraPainter.rnd(c.seed + k, 1);
            shard(s, c, MODEL, PETALS[ring], add(foot, up, 1.5), new float[] {(float) (Math.cos(a) * v), (float) (7 + 6 * AuraPainter.rnd(c.seed + k, 2)), (float) (Math.sin(a) * v)}, 2.6, (float) boom, (float) (1 - span(boom, 0.9, 1.7)), AuraPainter.mix(AuraPainter.mix(c.rgb, 0xFF1493, 0.35F), 0xFFFFFF, 0.24F), c.vivid());
        }
        cracks(s, c, foot[0], foot[2], reach * 2.4, 4, 1, (float) Math.max(0, 1 - boom / 1.6), 1 - span(boom, 2.0, 2.8));
        if (c.crater > 0 && c.spot != null) crater(s, c, boom, 1); else dust(s, c, foot, reach, 40, 0xA8977F, boom, 1);
        quake(s, c, foot, Math.max(2, c.crater), Math.max(2, c.crater) + 4, boom, 16, 6);
        rise(s, c, foot, boom, huge);
        // Y llueven pétalos negros, los cinco segundos que quema lo que deja.
        for (int k = 0; k < 46; k++) {
            int key = c.seed + k * 7;
            double wait = 0.5 + 0.9 * AuraPainter.rnd(key, 1), u = (boom - wait) / 2.0, a = AuraPainter.rnd(key, 2) * 6.2832 + u, d = reach * 1.15 * Math.sqrt(AuraPainter.rnd(key, 3));
            if (u <= 0 || u >= 1) continue;
            double y = (9 - 9 * u) * (0.5 + 0.5 * AuraPainter.rnd(key, 4)) + 0.1;
            leaf(s, c, k, add(foot, new double[] {Math.cos(a) * d + 0.4 * Math.sin(boom * 3 + k), y, Math.sin(a) * d + 0.4 * Math.cos(boom * 2.6 + k)}, 1), 0.5, boom * 4 + k, 1 - span(u, 0.8, 1));
        }
        zone(s, c, foot[0], foot[2], reach, (float) (0.8 * (1 - span(boom, 2.2, 3.0))));
    }

    /** El hongo de humo, que es otra rosa: un tallo y tres vueltas de pétalos que se abren al subir. */
    private static void rise(Stage s, Cast c, double[] foot, double boom, double huge) {
        double up = 1 - Math.pow(1 - span(boom, 0.02, 1.3), 2.2), high = (2 + 9.5 * up) * huge, left = 1 - span(boom, 1.7, 2.9);
        if (left <= 0) return;
        for (int k = 0; k < 10; k++) {
            double u = k / 10.0;
            smoke(s, c, add(foot, new double[] {0.5 * Math.sin(k * 1.9 + boom), high * u + 0.4, 0.5 * Math.cos(k * 2.3)}, 1), (1.0 + 0.7 * (1 - u)) * (0.5 + 0.5 * up) * huge, 60 + k, left * (1 - 0.5 * span(boom, 1.0, 2.0)));
        }
        // Cada pétalo, tres bocanadas que suben y se abren hacia fuera: de lado, una copa; desde arriba, una rosa.
        for (int ring = 0; ring < 3; ring++) {
            int many = 1 + 4 * ring - (ring == 2 ? 1 : 0);
            for (int k = 0; k < many; k++) {
                double a = k * 6.2832 / many + ring * 0.5 + 0.30 * boom, open = (0.35 + 0.65 * up) * (1 + 0.10 * Math.sin(boom * 2 + ring));
                for (int n = 0; n < 3; n++) {
                    double u = n / 2.0, far = (0.15 + 1.25 * ring + (0.30 + 0.42 * ring) * u * u * 1.6) * open * huge, tall = (1.9 - 0.25 * ring) * u * (0.5 + 0.5 * up) * huge;
                    double[] mid = add(foot, new double[] {Math.cos(a) * far, high - 0.35 * ring * huge + tall, Math.sin(a) * far}, 1);
                    smoke(s, c, mid, (1.35 - 0.38 * u) * (0.55 + 0.45 * up) * huge, 80 + ring * 40 + k * 3 + n, left);
                    if (n == 0 && ring < 2) flame(s, c, add(mid, new double[] {0, -0.8, 0}, 1), 0.6, 1.8, k + ring * 3, (float) (left * (1 - span(boom, 0.35, 0.9))));
                }
            }
        }
    }

    private static void petal(Stage s, Cast c, int k, double t, double[] mid, double r, double size) {
        double u = (t * 0.55 + k * 0.618) % 1, a = k * 2.399 + t * 2.4;
        leaf(s, c, k, add(mid, new double[] {Math.cos(a) * r * (0.7 + 0.4 * u), -0.9 + 2.2 * u, Math.sin(a) * r * (0.7 + 0.4 * u)}, 1), size, t * 6 + k, Math.sin(Math.PI * u));
    }

    /** Un pétalo suelto que revolotea. */
    private static void leaf(Stage s, Cast c, int k, double[] at, double size, double turn, double left) {
        if (left > 0.02) s.bone(MODEL, "petal_a", mul(move(at), mul(turn(turn * 0.7, turn, 0.5 * Math.sin(turn)), scale(PX * size * left))), AuraPainter.mix(k % 3 == 0 ? 0x2A1218 : c.rgb, k % 3 == 1 ? 0xFFFFFF : 0x2A1218, 0.25F), c.vivid(), 0.4);
    }
}
