package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.ArrayList;
import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Oro de araña. Cargando, el oro le gotea de la mano y le salen de la espalda, de dos en dos, ocho patas de araña de oro que lo amasan; con toda la carga se teje detrás una telaraña entera y las gotas se paran en el aire. Al soltar, el
 * oro sale en chorro y se queda quieto con la forma ya hecha, líquida todavía, hasta que las ocho patas golpean a la vez y se endurece. Entonces, la escena del final: las patas se abren como una corona, el arma baja a su mano, y la tela
 * y las patas se deshacen en lluvia de oro. Contra una pared, el chorro salpica en corona y cuaja en bloques.
 */
public final class GoldFx extends HatsuFx {

    static final String MODEL = "spider_gold";
    static final int GOLD = 0xFFC93C, SOLID = 0xFFC728, SHINE = 0xFFE27A;
    /** Cuándo está la forma entera, cuándo se endurece, cuándo baja a la mano y cuándo llega; y a qué carga teje la tela: como en el servidor (Gold.HARD). */
    static final double SHAPED = 0.46, HARD = 0.62, DOWN = 1.00, HELD = 1.22, WEB = 0.85;
    private static final double FAST = 0.07;

    @Override public double ends(Cast c) { return c.mode == 0 ? 2.7 : c.lasts + 1.5; }
    @Override public boolean busy(Cast c) { return c.t < 1.3; }
    @Override public double hands() { return HELD; }
    @Override public boolean lends(Cast c) { return c.mode == 0 && c.t >= 0 && c.t < HELD; }
    @Override public String makes() { return "golden_sword"; }
    @Override public boolean owns() { return true; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return cue.when() == When.CHARGE || cue.at() < 0.05 || (mode == 0) == cue.at() > 0.3; }
    @Override public double shock(Cast c) { double ago = c.t - (c.mode == 0 ? HARD : FAST); return ago < 0 ? 0 : (0.25 + 0.45 * c.charge) * Math.max(0, 1 - ago / 0.35); }

    private static final List<Cue> CUES = List.of(new Cue(When.CHARGE, 0.1, "item.bucket.fill_lava", 0.7F, 1.4F), new Cue(When.CHARGE, 0.35, "item.armor.equip_gold", 1.0F, 0.8F), new Cue(When.CHARGE, 0.6, "item.armor.equip_gold", 1.0F, 0.95F), new Cue(When.CHARGE, 0.98, "block.bell.resonate", 0.8F, 1.7F),
            new Cue(When.LOOSE, 0, "item.bucket.empty_lava", 1.0F, 1.3F), new Cue(When.LOOSE, 0.10, "block.anvil.place", 0.6F, 1.6F), new Cue(When.LOOSE, HARD, "block.anvil.land", 0.9F, 1.5F), new Cue(When.LOOSE, HARD + 0.02, "block.bell.use", 1.2F, 1.5F), new Cue(When.LOOSE, 1.3, "block.amethyst_block.chime", 1.4F, 0.7F));

    @Override public Look aura(Cast c) { return c.since < 0 || c.t > 0.9 ? new Look(c.feet, c.stance, 0) : c.t < 0 ? super.aura(c) : new Look(c.feet, c.stance, 0, c.focus(1, 0.40 * (1 - c.t / 0.9))); }

    @Override public void draw(Stage s, Cast real) {
        if (real.since < 0 || real.t > ends(real)) return;
        Cast c = real.dyed(GOLD);
        boolean early = c.t < 2.7;
        if (early) { back(s, c); pool(s, c); }
        if (c.t < 0) { ball(s, c); return; }
        if (c.mode == 0) tool(s, c);
        else if (c.struck != null) blocks(s, c);
    }

    private static double near(Cast c) { return c.mine ? 0.5 : 1; }

    /** Una gota o una lengua de oro: el hueso, puesto donde se diga. */
    private static void drop(Stage s, double[] at, double size, double tall) { if (size > 0.03) s.bone(MODEL, "gota", mul(move(at), scale(PX * size, PX * size * tall, PX * size)), SOLID, SHINE, 0.45); }

    // ── La espalda ───────────────────────────────────────────────────────────

    /** El momento en el que va todo lo de la espalda: con la carga llena, el tiempo se para para el oro. */
    private static double still(Cast c) { return c.t < 0 ? c.over > 0 ? c.since - c.over : c.since : c.since; }

    /** La tela y las patas. */
    private static void back(Stage s, Cast c) {
        double fall = c.t - (c.mode == 0 ? 1.20 : 0.55), strike = c.mode == 0 ? HARD : FAST, full = span(c.charge, WEB - 0.15, 1.0);
        double[] spine = norm(way(c.body[1], new double[] {0, 0, 1})), chest = at(c.body[1], new double[] {0, 3, 2.2});
        if (c.charge >= WEB - 0.14 && !c.mine && fall < 0.5) { // la tela, detrás de quien lo lanza
            double[] mid = add(add(chest, spine, 0.85), new double[] {0, 0.55, 0}, 1), side = norm(cross(spine, new double[] {0, 1, 0})), up = norm(cross(side, spine));
            double r = 2.15, lit = c.t < 0 ? 0.85 : 0.85 + 0.15 * Math.exp(-Math.abs(c.t - strike) * 8), left = 1 - span(fall, 0, 0.45);
            web(s, c, mid, scaled(side, r), scaled(up, r), 16, 0, 16, 8, full, 0.026, lit * left);
            if (full > 0.5) web(s, c, add(mid, spine, 0.12), scaled(side, r * 0.72), scaled(up, r * 0.72), 11, 0, 11, 5, 2 * full - 1, 0.016, 0.7 * left); // una segunda capa
            for (int k = 0; k < 16; k++) { // perlas de oro en los cruces
                double[] p = webbed(s, c, mid, scaled(side, r), scaled(up, r), 16, k, k % 2 == 0 ? 0.94 : 0.60);
                if (full > 0.6 && fall < 0) s.bone(MODEL, "gota", mul(move(p), mul(turn(0, c.clock * 2 + k, 0), scale(PX * 0.55 * (2.5 * full - 1.5)))), SOLID, SHINE, 0.6);
            }
            if (c.mode == 0 && c.t > HARD - 0.12 && c.t < HARD + 0.18) for (int k = 0; k < 8; k++) strand(s, c, new double[][] {webbed(s, c, mid, scaled(side, r), scaled(up, r), 16, k * 2, 0.55), shape(s, c)}, 0.030, 1 - Math.abs(c.t - HARD) / 0.2);
        }
        int legs = (int) Math.ceil(4 * clamp((c.charge - 0.08) / 0.62));
        if (!c.mine && legs > 0 && fall < 0.9) {
            double come = snap(span(c.charge, 0.08, 0.25)) * (1 - span(fall, 0.55, 0.85));
            if (come > 0.02) s.bone(MODEL, "escudo", mul(mul(c.body[1], move(0, 4.5, 2.2)), scale(-come, -come, come)), SOLID, SHINE, 0.35);
        }
        for (int j = 0; j < legs; j++) for (int side = -1; side <= 1; side += 2) leg(s, c, j, side, span(c.charge, 0.08 + 0.155 * j, 0.26 + 0.155 * j), fall - 0.07 * j, strike);
    }

    /** Una pata: sale del escudo, sube, dobla y baja por delante. {@code j}: de arriba abajo; {@code fall}: lo que lleva deshaciéndose. */
    private static void leg(Stage s, Cast c, int j, int side, double come, double fall, double strike) {
        if (come <= 0 || fall > 0.9) return;
        double out = snap(come), clock = still(c), knit = c.t < 0 ? 0.5 + 0.5 * Math.sin(clock * 9 + j * 1.7 + side) : c.t < strike ? 0.5 + 0.5 * Math.sin(c.t * 46 + j * 1.7 + side) : 0;
        double hit = c.t < 0 ? 0 : smooth(span(c.t, strike - 0.07, strike)), crown = c.t < 0 ? 0 : smooth(span(c.t, strike + 0.10, strike + 0.32));
        double[] up = {0, 1, 0}, root, knee, ankle, tip, work = c.t < 0 ? c.hand(s, 1) : c.mode == 0 ? shape(s, c) : add(c.hand(s, 1), c.aim, 0.5);
        if (c.mine) { // por sus ojos asoman por los lados y no llegan a la mira
            double[] e = s.eye(), r = scaled(s.right(), side), f = s.ahead();
            up = s.up();
            double high = 0.72 - 0.46 * j;
            root = add(add(add(e, r, 1.7), up, high + 0.5), f, 0.5);
            knee = add(add(add(e, r, 1.45), up, high + 0.35), f, 1.0);
            ankle = add(add(add(e, r, 1.25 + 0.2 * crown), up, high + 0.15 + 0.2 * crown), f, 1.5);
            tip = add(add(add(e, r, 0.80 - 0.10 * knit - 0.06 * hit + 0.5 * crown), up, high * 0.75 - 0.08 + 0.3 * crown), f, 1.75);
        } else {
            double[] sd = norm(way(c.body[1], new double[] {side, 0, 0})), bk = norm(way(c.body[1], new double[] {0, 0, 1}));
            root = at(c.body[1], new double[] {side * 2.6, 2.2 + 1.7 * j, 3.2});
            double a = Math.toRadians(82 - 34 * j);
            knee = add(add(add(root, sd, 0.28 + 0.75 * Math.cos(a)), up, 0.95 * Math.sin(a) + 0.12), bk, 0.40);
            double turn = Math.toRadians(70 - 42 * j), r = 0.34 + 0.16 * knit - 0.16 * hit;
            double[] reach = add(add(add(work, sd, r * Math.cos(turn)), up, r * Math.sin(turn)), bk, 0.10);
            double[] open = add(add(add(root, sd, 0.5 + 2.0 * Math.cos(a * 0.92)), up, 2.15 * Math.sin(a * 0.92) + 0.1), bk, 0.25);
            tip = lerp(reach, open, crown);
            ankle = lerp(add(add(lerp(knee, tip, 0.5), sd, 0.34 - 0.05 * j), up, 0.42 - 0.20 * j), add(add(lerp(knee, tip, 0.5), sd, 0.10), up, 0.20), crown);
        }
        double breath = c.t > strike + 0.3 ? 0.03 * Math.sin(c.t * 4 + j) : 0;
        tip = add(tip, up, breath);
        double[][] joint = {root, lerp(root, knee, out), lerp(root, ankle, out), lerp(root, tip, out)};
        String[] bones = {"muslo", "cana", "pincho"};
        for (int i = 0; i < 3; i++) {
            double melt = fall - 0.13 * (2 - i); // se deshacen desde la punta
            double[] a = joint[i], b = joint[i + 1], d = sub(b, a);
            if (melt > 0) {
                for (int k = 0; k < 3; k++) { int key = c.seed + j * 31 + i * 7 + k * 3 + side * 400; rain(s, c, add(lerp(a, b, (k + AuraPainter.rnd(key, 5)) / 3), new double[] {0.12 * (AuraPainter.rnd(key, 6) - 0.5), 0, 0.12 * (AuraPainter.rnd(key, 7) - 0.5)}, 1), key, melt - 0.14 * AuraPainter.rnd(key, 8), 0.45 + 0.35 * AuraPainter.rnd(key, 9)); }
                continue;
            }
            double w = (c.mine ? 0.55 : 0.92) * (0.35 + 0.65 * clamp(come * 2));
            if (length(d) > 0.02) s.bone(MODEL, bones[i], mul(facing(a, d, 0), scale(PX * w, PX * w, length(d) / 15.5)), SOLID, SHINE, 0.22 + 0.5 * Math.exp(-Math.abs(c.t - strike) * 7) + 0.25 * crown * Math.exp(-Math.max(0, c.t - strike - 0.3) * 3));
        }
    }

    /** Una gota que cae, rebota una vez en una salpicadura y se aplasta. */
    private static void rain(Stage s, Cast c, double[] from, int key, double ago, double size) {
        if (ago < 0 || ago > 1.1) return;
        double low = s.floor(from[0], from[2]) + 0.05, g = 11, h = Math.max(0.05, from[1] - low), land = Math.sqrt(2 * h / g) + 0.02 * AuraPainter.rnd(key, 3), x = from[0] + 0.3 * (AuraPainter.rnd(key, 1) - 0.5) * ago, z = from[2] + 0.3 * (AuraPainter.rnd(key, 2) - 0.5) * ago;
        if (c.mine && length(sub(new double[] {x, from[1], z}, s.eye())) < 1.2) return;
        if (ago < land) drop(s, new double[] {x, from[1] - g * ago * ago / 2, z}, size, 1.5);
        else { double flat = ago - land, left = 1 - span(flat, 0.15, 0.45); if (left > 0) s.bone(MODEL, "gota", mul(move(x, low, z), scale(PX * size * (1.2 + 2 * flat) * left, PX * size * 0.35 * left, PX * size * (1.2 + 2 * flat) * left)), SOLID, SHINE, 0.5); }
    }

    /** El charco de oro bajo sus pies: crece con la carga y, al final, vuelve a llenarse con lo que llueve. */
    private static void pool(Stage s, Cast c) {
        double come = c.t < 0 ? 0.25 + 0.75 * c.charge : 1, r = 0.9 + 1.1 * c.charge, left = c.mode == 0 ? 1 - span(c.t, 2.1, 2.6) : 1 - span(c.t, 1.2, 1.7), drawn = c.mode == 0 && c.t > 0 && c.t < 1.3 ? 1 - 0.45 * smooth(span(c.t, 0.05, 0.4)) * (1 - span(c.t, 1.25, 1.3)) : 1;
        puddle(s, c, c.feet[0], c.feet[2], r, come * drawn, left);
    }

    // ── Cargando ─────────────────────────────────────────────────────────────

    /** El oro de la mano: una masa que tiembla, hecha de tacos que dan vueltas, y las gotas que se le caen. Con la carga llena, todas quietas en el aire. */
    private static void ball(Stage s, Cast c) {
        double near = near(c), clock = still(c), size = (0.35 + 0.65 * c.charge) * near, halt = c.over > 0 ? Math.min(1, c.over * 8) : 0;
        double[] hand = add(c.hand(s, 1), new double[] {0, 1, 0}, 0.16 * near);
        for (int k = 0; k < 7; k++) {
            double a = clock * (3 + 0.4 * k) + k * 2.1, r = k == 0 ? 0 : 0.13 * size;
            double[] p = add(hand, new double[] {Math.cos(a) * r, 0.7 * r * Math.sin(a * 1.3 + k), Math.sin(a) * r}, 1);
            s.bone(MODEL, "cord", mul(move(p), mul(turn(a, a * 0.7, k), scale(PX * size * (k == 0 ? 1.05 : 0.62) * (1 + 0.10 * Math.sin(clock * 17 + k * 2)), PX * size * (k == 0 ? 1.05 : 0.62), PX * size * (k == 0 ? 0.8 : 0.5)))), SOLID, SHINE, 0.35 + 0.35 * halt);
        }
        int many = 3 + (int) (7 * c.charge);
        double low = s.floor(hand[0], hand[2]) + 0.05;
        for (int k = 0; k < many; k++) {
            double life = 0.55, u = ((clock + k * life / many) % life) / life, a = k * 2.4;
            double[] p = {hand[0] + Math.cos(a) * 0.14 * near, hand[1] - 0.12 * near - u * u * (c.mine ? 0.8 : hand[1] - low), hand[2] + Math.sin(a) * 0.14 * near};
            drop(s, p, near * (0.55 + 0.25 * AuraPainter.rnd(c.seed + k, 1)), 1 + 1.2 * u * (1 - halt));
            if (halt > 0 && !c.mine) bulb(s, add(p, new double[] {0.04, 0.05, 0}, 1), 0.02 + 0.015 * Math.sin(c.clock * 9 + k), SHINE, 0.9);
        }
        if (c.charge < 1) gather(s, c, hand, 0.2F, near * 0.8);
    }

    // ── La herramienta ───────────────────────────────────────────────────────

    /** Dónde se queda parada la forma: delante del pecho, o a un lado si se mira por sus ojos. */
    private static double[] shape(Stage s, Cast c) { return c.mine ? add(add(add(s.eye(), s.right(), 0.62 * c.side), s.up(), -0.05), s.ahead(), 1.6) : new double[] {c.feet[0], c.feet[1] + 1.50, c.feet[2] + 1.05}; }

    /** El arma: chorro, forma quieta, golpe, brillo y a la mano. */
    private static void tool(Stage s, Cast c) {
        double[] hand = c.hand(s, 1), mid = shape(s, c);
        double go = smooth(span(c.t, DOWN, HELD)), big = c.mine ? 0.85 : 1.55, size = big + (0.85 * near(c) - big) * go, ago = c.t - HARD, spin = ago < 0 ? 0 : -6.2832 * smooth(span(c.t, DOWN - 0.12, HELD));
        double[] at = lerp(mid, hand, go), ahead = c.mine ? norm(add(s.up(), s.ahead(), 0.15)) : norm(lerp(new double[] {0, 1, 0}, new double[] {0, 0.55, 1}, go));
        double[] m = mul(wield(at, ahead, c.mine ? 0 : 0, spin, size), new double[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0});
        if (c.t < HELD && ago >= 0) { // ya es de verdad
            s.item(m, 0xFFFFFF);
            double run = span(ago, 0.02, 0.30);
            if (run > 0 && run < 1) { // el brillo que la recorre de la empuñadura a la punta
                double[] p = at(m, new double[] {-7 + 14 * run, -7 + 14 * run, 0});
                bulb(s, p, 0.16 * big * Math.sin(Math.PI * run), SHINE, 1);
                for (int k = 0; k < 2; k++) streak(s, p, add(p, c.mine ? s.right() : new double[] {0, 0, 1}, (k == 0 ? 0.6 : -0.6) * big), 0.05 * big, 0xFFFFFF, Math.sin(Math.PI * run));
            }
        }
        if (ago < 0.05) { // líquida: cada cuadro de su dibujo llega por el chorro y se queda temblando en su sitio
            int[] icon = s.icon();
            double puff = ago > -0.07 ? 1 - 0.25 * span(ago, -0.07, 0) : 1.18, cell = size / 16 / (6 * 1.0);
            for (int i = 0; i < 256; i++) {
                if (icon[i] >>> 24 == 0) continue;
                double x = i % 16 - 7.5, y = 7.5 - i / 16, rank = (x + y + 15) / 30, leave = 0.02 + 0.26 * rank, u = span(c.t, leave, leave + 0.16);
                if (u <= 0) continue;
                double[] to = at(m, new double[] {x, y, 0}), arch = add(lerp(hand, to, 0.45), new double[] {0.35 * Math.sin(i), 0.45, 0}, near(c)), p = u >= 1 ? to : bend(hand, arch, arch, to, smooth(u));
                double w = 0.35 * (1 - span(c.t, 0.35, HARD)) * size / 16;
                p = add(p, new double[] {w * Math.sin(c.t * 31 + i), w * Math.cos(c.t * 27 + i * 2), w * Math.sin(c.t * 23 + i * 3)}, 1);
                s.bone(MODEL, "cord", mul(new double[] {m[0], m[1], m[2], p[0], m[4], m[5], m[6], p[1], m[8], m[9], m[10], p[2]}, scale(cell * 16 / size * puff * (u < 1 ? 1.3 : 1), cell * 16 / size * puff * (u < 1 ? 1.3 : 1), cell * 16 / size * puff * 0.75)), SOLID, SHINE, 0.55 + 0.25 * Math.sin(c.t * 20 + rank * 9));
            }
            if (c.t < 0.34) for (int k = 0; k < 2; k++) { // el chorro
                double[][] path = new double[9][];
                for (int i = 0; i < 9; i++) { double u = i / 8.0, a = u * 7 + c.t * 24 + k * Math.PI; path[i] = add(bend(hand, add(hand, new double[] {0, 0.5, 0}, near(c)), lerp(hand, mid, 0.7), mid, u), new double[] {Math.cos(a) * 0.10 * near(c), 0, Math.sin(a) * 0.10 * near(c)}, Math.sin(Math.PI * u)); }
                gum(s, MODEL, path, u -> near(c) * 0.13 * (1 - 0.5 * u) * (1 - span(c.t, 0.24, 0.34)), SOLID, SHINE, 0.55);
            }
        }
        if (ago >= 0) { // el golpe
            flash(s, c, mid, c.mine ? 0.8 : 1.5 + 0.6 * c.charge, 0.4, 7, ago);
            double[] foot = {c.feet[0], s.floor(c.feet[0], c.feet[2]), c.feet[2]};
            wave(s, c, foot, 2.2 + 1.6 * c.charge, ago);
            if (c.charge > 0.5) wave(s, c, foot, 1.6 + 1.0 * c.charge, ago - 0.10);
            for (int k = 0; k < 10 + (int) (14 * c.charge); k++) { // esquirlas de oro del golpe
                double a = k * 2.4, u = span(ago, 0, 0.45), r = (0.4 + 1.5 * AuraPainter.rnd(c.seed + k, 3)) * (c.mine ? 0.6 : 1);
                double[] out = {Math.cos(a), 0.9 * (AuraPainter.rnd(c.seed + k, 4) - 0.3), Math.sin(a) * 0.6};
                if (u < 1) streak(s, add(mid, out, r * u + 0.15), add(mid, out, r * u + 0.15 + 0.5 * (1 - u)), 0.040 * (1 - u), k % 2 == 0 ? SHINE : GOLD, 1 - u);
            }
            if (c.charge >= WEB && !c.mine) { // la corona: rayos de oro detrás de las patas abiertas
                double lit = smooth(span(c.t, HARD + 0.15, HARD + 0.35)) * (1 - span(c.t, 1.15, 1.45));
                if (lit > 0) for (int k = 0; k < 18; k++) {
                    double a = k * 6.2832 / 18 + c.t * 0.25, r0 = 1.0, r1 = (k % 2 == 0 ? 3.0 : 2.5) * (0.6 + 0.4 * lit);
                    double[] o = {c.feet[0], c.feet[1] + 1.7, c.feet[2] - 1.15}, dir = {Math.cos(a), Math.sin(a), 0}, far = add(o, dir, r1);
                    if (far[1] > foot[1] + 0.1) streak(s, add(o, dir, r0), far, 0.16, k % 2 == 0 ? SHINE : GOLD, 0.55 * lit);
                }
            }
        }
        if (c.t > HELD) flash(s, c, hand, 0.45 * near(c), 0.1, 11, c.t - HELD);
        if (c.t > 1.2 && c.charge > 0.3) for (int k = 0; k < (int) (34 * c.charge); k++) { // la lluvia de oro del final
            double a = k * 2.4, r = 0.5 + 2.0 * Math.sqrt(AuraPainter.rnd(c.seed + k, 5));
            rain(s, c, new double[] {c.feet[0] + Math.cos(a) * r, c.feet[1] + 2.0 + 1.6 * AuraPainter.rnd(c.seed + k, 6), c.feet[2] + Math.sin(a) * r}, 900 + k, c.t - 1.20 - 0.55 * AuraPainter.rnd(c.seed + k, 7), 0.45 + 0.4 * AuraPainter.rnd(c.seed + k, 8));
        }
    }

    // ── Los bloques ──────────────────────────────────────────────────────────

    /** La cara que miraba, en la rejilla: hacia dónde sale, y a lo ancho y a lo alto, como en el servidor (Gold.blocks). */
    private static double[][] face(Cast c) {
        double[] p = into(c.grid, c.struck), eye = into(c.grid, new double[] {0, 1.62, 0});
        double[] off = {Math.abs(p[0] - 0.5 - Math.rint(p[0] - 0.5)), Math.abs(p[1] - Math.rint(p[1])), Math.abs(p[2] - 0.5 - Math.rint(p[2] - 0.5))};
        int k = off[1] <= off[0] && off[1] <= off[2] ? 1 : off[2] <= off[0] ? 2 : 0;
        double[] n = {0, 0, 0};
        n[k] = eye[k] >= p[k] ? 1 : -1;
        return k == 1 ? new double[][] {n, {-1, 0, 0}, {0, 0, 1}, p} : new double[][] {n, {-n[2], 0, n[0]}, {0, 1, 0}, p};
    }

    /** Las casillas de los bloques, en el orden en que salen. */
    private static double[][] cells(Cast c) {
        double[][] f = face(c);
        int w = Math.max(1, (int) Math.round(c.reach));
        double[] first = add(f[3], f[0], 0.5);
        first = new double[] {Math.rint(first[0]), Math.floor(first[1]), Math.rint(first[2])};
        double[][] out = new double[w * w][];
        for (int b = 0; b < w; b++) for (int a = 0; a < w; a++) out[b * w + a] = add(add(first, f[1], a - (w - 1) / 2), f[2], b - (w == 3 && f[0][1] != 0 ? 1 : 0));
        return out;
    }

    @Override public double[][] built(Cast c) {
        if (c.mode != 1 || c.struck == null) return super.built(c);
        double[][] all = cells(c);
        for (int i = 0; i < all.length; i++) all[i] = new double[] {all[i][0], all[i][1], all[i][2], 0, 0.05 * (1 + i / 3), c.lasts + 0.05 * (1 + (all.length - 1 - i) / 3)};
        return all;
    }

    /** El chorro contra la pared: salpica en corona, cuaja bloque a bloque y, cuando se acaba, suda, se ablanda y se escurre. */
    private static void blocks(Stage s, Cast c) {
        double[][] cells = cells(c), f = face(c);
        double[] n = way(c.grid, f[0]), a = way(c.grid, f[1]), b = way(c.grid, f[2]), hand = c.hand(s, 1), sum = {0, 0, 0};
        for (double[] q : cells) sum = add(sum, q, 1.0 / cells.length);
        double[] mid = add(at(c.grid, new double[] {sum[0], sum[1] + 0.5, sum[2]}), n, -0.5);
        double w = Math.max(1, Math.round(c.reach)) / 2.0, end = c.t - c.lasts;
        if (c.t < 0.34) { // dos chorros trenzados
            double tail = span(c.t, 0.16, 0.34);
            for (int k = 0; k < 2; k++) {
                double[][] path = new double[13][];
                for (int i = 0; i < 13; i++) { double u = tail + (span(c.t, 0, FAST) - tail) * i / 12.0, t = u * 9 + c.t * 20 + k * Math.PI; path[i] = add(add(lerp(hand, mid, u), new double[] {0, 1, 0}, 0.5 * u * (1 - u) * 2), new double[] {Math.cos(t), Math.sin(t), 0}, 0.13 * Math.sin(Math.PI * u) * near(c)); }
                gum(s, MODEL, path, u -> (0.16 + 0.10 * c.charge) * (c.mine ? 0.4 + 0.6 * u : 1), SOLID, SHINE, 0.5);
            }
        }
        double ago = c.t - FAST;
        if (ago >= 0 && ago < 1.1) {
            flash(s, c, add(mid, n, 1.0), 0.9 + 0.7 * w, 0.3, 7, ago);
            double open = snap(span(ago, 0, 0.14)), sink = 1 - smooth(span(ago, 0.30, 0.75));
            int many = (int) (8 * w + 4);
            for (int k = 0; k < many; k++) { // la corona de lenguas, por el borde
                double t = k * 6.2832 / many, x = Math.cos(t), y = Math.sin(t), q = 1 / Math.max(Math.abs(x), Math.abs(y));
                double[] o = norm(add(scaled(a, x), b, y)), at = add(add(mid, scaled(add(scaled(a, x * q), b, y * q), w + 0.05), 1), n, 0.02);
                double big = (0.9 + 0.5 * AuraPainter.rnd(c.seed + k, 1)) * (0.6 + 0.5 * w) * open * sink;
                if (big > 0.05) s.bone(MODEL, "lengua", mul(axes(norm(cross(o, n)), n, o, at), scale(PX * big, PX * big * (0.5 + 0.5 * sink), PX * big)), SOLID, SHINE, 0.35);
                double u = span(ago, 0, 0.5);
                if (k % 2 == 0 && u < 1) { double[] d = add(add(at, o, 1.5 * u), n, 1.1 * u); drop(s, new double[] {d[0], d[1] - 2.2 * u * u, d[2]}, 0.9 * (1 - 0.5 * u), 1.2); }
            }
            if (n[1] > 0.5) wave(s, c, mid, w + 1.2, ago); else wave(s, c, add(mid, n, 0.06), scaled(a, (w + 1) * 1.1), scaled(b, (w + 1) * 1.1), ago, 1);
        }
        for (int i = 0; i < cells.length; i++) {
            double born = c.t - 0.05 * (1 + i / 3), gone = end - 0.05 * (1 + (cells.length - 1 - i) / 3);
            double[] box = at(c.grid, new double[] {cells[i][0], cells[i][1] + 0.5, cells[i][2]});
            double[] rot = {c.grid[0], c.grid[1], c.grid[2], box[0], c.grid[4], c.grid[5], c.grid[6], box[1], c.grid[8], c.grid[9], c.grid[10], box[2]};
            if (born >= -0.04 && born < 0.30) { // líquido por fuera hasta que cuaja
                double k = 1.06 - 0.10 * smooth(span(born, 0.10, 0.30)) + 0.05 * Math.sin(c.t * 50 + i) * Math.exp(-Math.max(0, born) * 10);
                s.bone(MODEL, "cord", mul(rot, scale(k / 6, k / 6, k / 8)), SOLID, SHINE, 0.55 * (1 - span(born, 0.05, 0.30)));
            }
            if (born >= 0.10 && born < 0.55) frame(s, c, mul(rot, scale(0.505)), 0.030, 1 - span(born, 0.15, 0.55)); // el brillo, por los cantos
            if (gone < 0 && end > -1.2 || gone >= 0 && gone < 0.7) for (int k = 0; k < 2; k++) { // suda oro
                double life = (c.t * 1.3 + k * 0.5 + i * 0.31) % 1;
                rain(s, c, at(rot, new double[] {0.5 * Math.cos(k * 3 + i), -0.2, 0.5 * Math.sin(k * 3 + i)}), i * 9 + k, life * 0.8, 0.6);
            }
            if (gone >= 0 && gone < 0.6) { // se ablanda: se aplasta y se ensancha
                double k = smooth(gone / 0.5), left = 1 - span(gone, 0.35, 0.6);
                s.bone(MODEL, "cord", mul(mul(rot, move(0, -0.5 * k - 0.35 * k * k, 0)), scale((1 + 0.25 * k) * left / 6, (1 - 0.85 * k) / 6, (1 + 0.25 * k) * left / 8)), SOLID, SHINE, 0.45);
            }
        }
        if (end > 0) { double[] foot = add(mid, n, 0.6); puddle(s, c, foot[0], foot[2], w + 0.7, smooth(end / 0.5), 1 - span(end, 0.8, 1.4)); flecks(s, c, add(mid, n, 0.6), 10, 300, (float) (1 - span(end, 0.3, 1.3)), 1); }
    }
}
