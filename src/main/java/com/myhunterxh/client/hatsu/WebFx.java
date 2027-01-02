package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La Telaraña de aura. De la muñeca sale un hilo, y por el hilo, una araña hecha de él: donde toca, se abre una tela entera, con sus radios desiguales y su vuelta larga. Las cuatro maneras son la misma tela y la misma araña:
 * atando, le da dos vueltas a quien ha cogido; de gancho, recoge el hilo desde la pared; tendida, vigila un hilo a ras de suelo; y cortando, es un abanico tirante que llega de golpe hasta donde corta.
 */
public final class WebFx extends HatsuFx {

    static final String MODEL = "aura_web";
    private static final int TIE = 0, HOOK = 1, TRAP = 2, CAUGHT = 4;
    /** Lo que tarda el hilo en llegar, la tela en abrirse y la araña en dar sus dos vueltas. */
    static final double FLY = 0.11, OPEN = 0.40, WRAP = 1.05;

    @Override public double ends(Cast c) { return c.mode <= HOOK || c.mode == CAUGHT ? c.lasts + 0.55 : c.mode == TRAP ? c.lasts + 0.6 : 1.15; }
    @Override public boolean springs(int mode) { return mode == CAUGHT; }
    @Override public boolean busy(Cast c) { return c.mode != CAUGHT && c.t < (c.mode <= HOOK ? c.lasts : 0.6); }
    @Override public double hands() { return 1.2; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return mode == CAUGHT ? cue.at() > 0.1 : cue.pitch() < 1.9F || mode > HOOK; }
    @Override public double shock(Cast c) { return c.mode == HOOK && c.t > c.lasts ? 0.25 * Math.max(0, 1 - (c.t - c.lasts) / 0.25) : 0; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.snowball.throw", 0.9F, 1.5F), new Cue(When.LOOSE, 0.12, "block.cobweb.place", 1.2F, 1.1F), new Cue(When.LOOSE, 0.30, "entity.spider.step", 0.8F, 1.4F), new Cue(When.LOOSE, 0.55, "block.tripwire.attach", 1.0F, 1.95F));

    @Override public void draw(Stage s, Cast c) {
        if (c.since < 0 || c.t > ends(c)) return;
        if (c.t < 0) { weave(s, c); return; }
        if (c.mode == CAUGHT) { if (c.struck != null) caught(s, c); }
        else if (c.mode > TRAP) cut(s, c);
        else if (c.struck != null) { if (c.mode == TIE) tie(s, c); else if (c.mode == HOOK) hook(s, c); else trap(s, c); }
    }

    private static int silk(Cast c) { return AuraPainter.mix(0xFFFFFF, c.vivid(), 0.28F); }

    /** La araña. {@code up}: hacia dónde tiene el lomo; {@code walk}: los pasos que lleva dados, en radianes. */
    private static void spider(Stage s, Cast c, double[] at, double[] ahead, double[] up, double size, double walk) {
        if (size <= 0.02) return;
        ahead = norm(ahead);
        double[] right = norm(cross(ahead, up));
        double[] m = mul(rim(at, right, ahead), scale(PX * size));
        for (var e : s.bones(MODEL).entrySet()) {
            String bone = e.getKey();
            if (bone.equals("nudo") || bone.equals("root")) continue;
            float[] p = e.getValue();
            int k = number(bone);
            double step = k < 0 ? 0 : Math.sin(walk + (k % 2) * Math.PI + (k > 4 ? 1.2 : 0)), side = k > 4 ? 1 : -1;
            s.bone(MODEL, bone, mul(mul(m, move(p[0], p[1] - 8, p[2])), turn(0, 0.30 * step, side * 0.16 * Math.max(0, step))), silk(c), c.pale(), 0.75);
        }
    }

    private static void knot(Stage s, Cast c, double[] at, double size, double spin) { s.bone(MODEL, "nudo", mul(move(at), mul(turn(spin, spin * 0.7, 0), scale(PX * size))), silk(c), c.pale(), 0.8); }

    /** Cargando: se teje una tela pequeña delante de la palma, vuelta a vuelta, y la araña la recorre. */
    private static void weave(Stage s, Cast c) {
        double[] hand = c.hand(s, 1), at = c.mine ? add(hand, s.up(), 0.10) : add(hand, c.aim, 0.22);
        double r = (0.22 + 0.26 * c.charge) * (c.mine ? 0.6 : 1), turn = c.since * 1.3;
        double[][] xy = sides(c.mine ? s.ahead() : c.aim);
        double[] x = add(scaled(xy[0], Math.cos(turn)), xy[1], Math.sin(turn)), y = add(scaled(xy[1], Math.cos(turn)), xy[0], -Math.sin(turn));
        web(s, c, at, scaled(x, r), scaled(y, r), 8, 0, 8, 4, 0.30 + 0.70 * c.charge, 0.010, 1);
        double a = c.since * 7, f = r * (0.25 + 0.55 * c.charge);
        spider(s, c, add(add(at, x, Math.cos(a) * f), y, Math.sin(a) * f), add(scaled(y, Math.cos(a)), x, -Math.sin(a)), scaled(c.mine ? s.ahead() : c.aim, c.mine ? -1 : 1), c.mine ? 0.16 : 0.28, c.since * 30);
        gather(s, c, at, 0.15F, c.mine ? 0.35 : 0.6);
    }

    /** Ata: el hilo le da, la tela se abre a su espalda y la araña le da dos vueltas y aprieta. Al romperse, los hilos saltan. */
    private static void tie(Stage s, Cast c) {
        double end = c.t - c.lasts, left = 1 - span(end, 0, 0.45);
        double[] hand = c.hand(s, 1), chest = c.chest(), way = norm(sub(chest, new double[] {0, chest[1], 0})), go = lerp(hand, chest, smooth(c.t / FLY));
        double[][] xy = sides(way);
        double tight = Math.max(0, Math.sin((c.t - WRAP) * 9) * Math.exp(-Math.max(0, c.t - WRAP) * 3));
        strand(s, c, rope(hand, end > 0 ? lerp(chest, hand, 0.6 * smooth(end / 0.3)) : go, c.t < FLY ? 0 : 0.10 + 0.5 * Math.max(0, end), c.t < FLY + 0.3 ? 0.16 * Math.max(0, 1 - c.t / (FLY + 0.3)) : 0.05 * tight, c.t, 14), 0.022, 0.95 * left);
        if (c.t < FLY) { spider(s, c, go, way, new double[] {0, 1, 0}, 0.45, c.t * 60); return; }
        flash(s, c, add(chest, way, -c.wide - 0.1), 0.8, 0.2, 3, c.t - FLY);
        double[] back = add(chest, way, c.wide + 0.30);
        double r = 1.55 * (0.5 + 0.5 * snap(span(c.t, FLY, OPEN)));
        if (left > 0) web(s, c, back, scaled(xy[0], r), scaled(xy[1], r), 13, 0, 13, 6, span(c.t, FLY - 0.04, OPEN), 0.020, 0.95 * left * left);
        // Dos vueltas de arriba abajo, apretadas al cuerpo, y cada una con su hilo que va a la tela.
        double go2 = span(c.t, 0.26, WRAP), girth = c.wide + 0.16 - 0.05 * span(c.t, WRAP, WRAP + 0.12) + 0.35 * smooth(end / 0.25);
        double[] feet = c.target;
        double high = c.tall * 1.28;
        double[][] coil = upto(coil(feet, girth, high, high * 0.30, 2.3, Math.atan2(-way[0], -way[2]), 34), go2);
        if (go2 > 0 && left > 0) {
            strand(s, c, coil, 0.034, left);
            for (int k = 6; k < coil.length; k += 5) strand(s, c, new double[][] {coil[k], webbed(s, c, back, scaled(xy[0], r), scaled(xy[1], r), 13, k, 0.55)}, 0.013, 0.8 * left);
        }
        if (go2 > 0 && go2 < 1) {
            double[] at = coil[coil.length - 1], from = coil[Math.max(0, coil.length - 2)], out = norm(new double[] {at[0] - feet[0], 0, at[2] - feet[2]});
            spider(s, c, add(at, out, 0.12), sub(at, from), out, 0.62, c.t * 55);
        } else { // en lo alto de la tela, mirando lo que ha cazado
            double up = smooth(span(c.t, WRAP, WRAP + 0.4)), x = Math.sin(c.t * 1.7) * 0.10;
            double[] top = go2 <= 0 ? back : add(add(add(back, xy[1], (0.15 + 0.75 * up) * 1.0), xy[0], x), way, -0.08);
            spider(s, c, end > 0 ? add(top, new double[] {0, -2.5 * end * end, 0}, 1) : top, scaled(xy[1], go2 <= 0 ? 1 : -1), scaled(way, -1), 0.62 * left, go2 <= 0 ? 0 : c.t * 6 * (up < 1 ? 6 : 1));
        }
        if (end > 0) torn(s, c, chest, xy, end, left);
    }

    /** Los hilos, cada uno por su lado. */
    private static void torn(Stage s, Cast c, double[] chest, double[][] xy, double end, double left) {
        for (int k = 0; k < 9; k++) {
            double a = k * 0.698, u = end / 0.5, l = 0.5 + 0.9 * AuraPainter.rnd(c.seed + k, 3);
            double[] out = add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a)), p = add(add(chest, out, 0.35 + 1.5 * u), new double[] {0, -1.6 * u * u, 0}, 1);
            streak(s, p, add(p, out, l * (1 - u)), 0.030, c.pale(), left);
            if (k % 3 == 0) flecks(s, c, p, 3, 40 + k, (float) left, 1);
        }
    }

    /** Quien cruza la trampa: las dos mitades del hilo le saltan a los tobillos, la tela se abre bajo sus pies y la araña sube liándolo, de abajo arriba. */
    private static void caught(Stage s, Cast c) {
        double end = c.t - c.lasts, left = 1 - span(end, 0, 0.45), go = span(c.t, 0.06, 0.75), girth = c.wide + 0.15 - 0.05 * span(c.t, 0.75, 0.87) + 0.35 * smooth(end / 0.25), high = c.tall * 1.52;
        double[] feet = c.target, chest = c.chest(), mid = {feet[0], s.floor(feet[0], feet[2]) + 0.05, feet[2]};
        double[][] flat = {{1, 0, 0}, {0, 0, 1}};
        double r = 1.35 * (0.4 + 0.6 * snap(span(c.t, 0, 0.22)));
        flash(s, c, add(mid, new double[] {0, 0.25, 0}, 1), 0.9, 0.2, 5, c.t);
        if (left > 0) web(s, c, mid, scaled(flat[0], r), scaled(flat[1], r), 12, 0, 12, 5, span(c.t, 0, 0.24), 0.020, 0.95 * left * left);
        for (int side = -1; side <= 1; side += 2) { // el latigazo de cada mitad
            double whip = smooth(c.t / 0.16), loose = 1 - whip;
            double[] far = add(mid, flat[0], side * (2.6 - 1.25 * whip)), leg = add(add(mid, flat[0], side * (0.4 + 0.9 * loose)), new double[] {0, 0.22 + 0.7 * Math.sin(Math.PI * whip), 0}, 1);
            strand(s, c, rope(far, leg, 0, 0.30 * loose, c.t * 2, 9), 0.026, left);
        }
        double[][] up = coil(feet, girth, high * 0.08, high, 3.1, 0.6, 40), coil = upto(up, go);
        if (go > 0 && left > 0) {
            strand(s, c, coil, 0.036, left);
            for (int k = 3; k < coil.length; k += 5) strand(s, c, new double[][] {coil[k], webbed(s, c, mid, scaled(flat[0], r), scaled(flat[1], r), 12, k, 0.85)}, 0.012, 0.8 * left);
        }
        if (go > 0) {
            double[] at = coil[coil.length - 1], from = coil[Math.max(0, coil.length - 2)], out = norm(new double[] {at[0] - feet[0], 0, at[2] - feet[2]});
            double fall = Math.max(0, end);
            spider(s, c, add(add(at, out, 0.12 + fall), new double[] {0, -2.5 * fall * fall, 0}, 1), go < 1 ? sub(at, from) : new double[] {0, -1, 0}, out, 0.60 * left, go < 1 ? c.t * 60 : c.t * 5);
        }
        if (end > 0) torn(s, c, chest, sides(new double[] {0, 0, 1}), end, left);
    }

    /** De gancho: la tela se pega donde da, el hilo se tensa y la araña lo va recogiendo a dos patas. Al llegar, la tela cede y se suelta. */
    private static void hook(Stage s, Cast c) {
        double end = c.t - c.lasts, left = 1 - span(end, 0, 0.45);
        double[] hand = c.hand(s, 1), to = c.struck, way = norm(sub(to, new double[] {0, 1.5, 0})), at = add(to, way, -0.07);
        double[][] xy = sides(way);
        double taut = span(c.t, FLY, FLY + 0.12), pull = 0.30 * smooth(taut) * (end > 0 ? Math.cos(end * 24) * Math.exp(-end * 7) : 1), r = 1.15 * (0.5 + 0.5 * snap(span(c.t, FLY, 0.32)));
        double[] tip = add(at, norm(sub(hand, at)), pull);
        if (c.t < FLY) {
            double[] go = lerp(hand, at, c.t / FLY);
            strand(s, c, rope(hand, go, 0, 0.25 * (1 - c.t / FLY), c.t, 16), 0.026, 1);
            spider(s, c, go, way, new double[] {0, 1, 0}, 0.5, c.t * 60);
            return;
        }
        flash(s, c, at, 0.9, 0.2, 3, c.t - FLY);
        web(s, c, at, scaled(xy[0], r), scaled(xy[1], r), 12, 0, 12, 5, span(c.t, FLY - 0.05, 0.34), 0.020, 0.95 * left);
        if (left > 0) for (int k = 0; k < 6; k++) strand(s, c, new double[][] {tip, webbed(s, c, at, scaled(xy[0], r), scaled(xy[1], r), 12, k * 2, 0.5)}, 0.018, left); // los tirantes
        double hum = 0.05 * Math.exp(-(c.t - FLY) * 5) + 0.008;
        if (end < 0.12) {
            strand(s, c, rope(hand, tip, 0, hum, c.t * 3, 18), 0.034, end < 0 ? 1 : 1 - end / 0.12);
            for (int k = 0; k < 4; k++) { // lo que recoge: nudos de luz que corren por el hilo hacia la tela
                double u = (c.t * 2.6 + k / 4.0) % 1;
                double[] p = lerp(hand, tip, u);
                if (!c.mine || length(sub(p, s.eye())) > 1.6) bulb(s, p, 0.045, c.vivid(), 0.9);
            }
        }
        spider(s, c, add(tip, scaled(way, -1), 0.05), add(scaled(xy[1], -1), way, -0.25), scaled(way, -1), 0.75 * left, c.t * 42);
        if (end > 0) flecks(s, c, at, 9, 60, (float) left, 1);
    }

    /** Tendida: un hilo a ras de suelo entre dos abanicos de tela, con sus tirantes, y la araña de guardia de punta a punta. */
    private static void trap(Stage s, Cast c) {
        double end = c.t - c.lasts, left = 1 - span(end, 0, 0.5), half = c.reach, go = smooth(span(c.t, FLY, 0.40));
        double[] mid = c.struck;
        double calm = 1 - 0.45 * span(c.t, 1.2, 2.5); // se queda quieta y se ve menos, pero se ve
        if (c.t < FLY + 0.10) strand(s, c, rope(c.hand(s, 1), lerp(c.hand(s, 1), mid, c.t / FLY), 0, 0.12, c.t, 12), 0.022, 1 - span(c.t, FLY, FLY + 0.10));
        if (c.t < FLY) return;
        double[] x = {1, 0, 0}, last = null;
        int many = 20;
        double[][] line = new double[many + 1][];
        for (int i = 0; i <= many; i++) { double u = (2.0 * i / many - 1) * go; line[i] = new double[] {mid[0] + u * half, mid[1] + 0.02 * Math.sin(u * 30 + c.t * 20) * Math.exp(-(c.t - FLY) * 4) - 0.03 * (1 - u * u), mid[2]}; }
        if (end <= 0) strand(s, c, line, 0.022, 0.95 * left * calm + 0.05 * left);
        else for (int side = -1; side <= 1; side += 2) { // se rompe por medio, y cada mitad se recoge hacia su punta
            double back = smooth(end / 0.22);
            strand(s, c, rope(new double[] {mid[0] + side * half, mid[1], mid[2]}, new double[] {mid[0] + side * half * (0.04 + 0.80 * back), mid[1] + 0.55 * Math.sin(Math.PI * back), mid[2]}, 0, 0.28 * (1 - back) + 0.05, c.t * 2, 10), 0.024, left);
        }
        for (int side = -1; side <= 1; side += 2) { // en cada punta, un abanico tumbado y su nudo
            double[] tip = {mid[0] + side * half * go, mid[1], mid[2]}, foot = {tip[0], s.floor(tip[0], tip[2]) + 0.04, tip[2]};
            knot(s, c, tip, 0.5 * left, 0.4 * side);
            web(s, c, foot, new double[] {-side * 1.25, 0, 0}, new double[] {0, 0, 1.25}, 12, -3, 7, 4, span(c.t, 0.34, 0.80), 0.018, 0.9 * left * calm);
            for (int k = -2; k <= 2; k++) { double a = k * 0.62; double px = tip[0] + side * 0.10 - side * Math.cos(a) * 0.55, pz = tip[2] + Math.sin(a) * 0.75; strand(s, c, new double[][] {tip, {px, s.floor(px, pz) + 0.03, pz}}, 0.013, 0.85 * left * calm * span(c.t, 0.30, 0.45)); }
        }
        for (int k = 0; k < many; k++) { // del hilo al suelo, en zigzag: así se ve que no es una raya suelta
            double[] a = line[k], b = line[k + 1], low = {(a[0] + b[0]) / 2, s.floor((a[0] + b[0]) / 2, mid[2]) + 0.03, mid[2] + 0.16 * (k % 2 == 0 ? 1 : -1)};
            if (end <= 0) strand(s, c, new double[][] {a, low, b}, 0.009, 0.75 * left * calm * span(c.t, 0.35, 0.60));
        }
        for (int k = 0; k < 7; k++) { double u = -0.9 + 0.3 * k, lit = Math.pow(Math.max(0, Math.sin(c.t * 1.9 + k * 1.3)), 6); if (go >= 1) bulb(s, new double[] {mid[0] + u * half, mid[1] - 0.03, mid[2]}, 0.030 * (0.5 + lit), c.vivid(), left * (0.45 + 0.55 * lit)); } // gotas de luz
        double walk = (c.t - 0.3) * 0.55, u = Math.sin(walk) * 0.86, dir = Math.cos(walk) >= 0 ? 1 : -1;
        if (c.t > 0.3) spider(s, c, new double[] {mid[0] + u * half * go, mid[1] + 0.13, mid[2]}, scaled(x, dir), new double[] {0, 1, 0}, 0.48 * left, c.t * 14);
        if (end > 0) for (int k = 0; k < 5; k++) flecks(s, c, new double[] {mid[0] + (k - 2) * half * 0.45, mid[1], mid[2]}, 4, 70 + k, (float) left, 1);
    }

    /** Corta: nueve hilos tirantes salen de golpe en abanico, y entre ellos, los arcos de la tela, que son los que cortan. Un parpadeo después, se ven las rayas del corte en quien haya cogido. */
    private static void cut(Stage s, Cast c) {
        double far = c.reach * smooth(span(c.t, 0, 0.13)), left = 1 - span(c.t, 0.30, 0.85), fray = span(c.t, 0.30, 0.9);
        double[] from = c.mine ? add(s.eye(), new double[] {0, -0.45, 0}, 1) : new double[] {0, 1.15, 0}, aim = norm(c.aim), side = norm(cross(aim, new double[] {0, 1, 0}));
        double flat = Math.hypot(aim[0], aim[2]);
        double[][] ways = new double[9][];
        for (int k = 0; k < 9; k++) { double a = Math.toRadians((k - 4) * 12); ways[k] = norm(new double[] {flat * Math.sin(a), aim[1], flat * Math.cos(a)}); }
        if (left > 0) for (int k = 0; k < 9; k++) {
            double near = 0.35 + 3.2 * fray * (0.6 + 0.8 * AuraPainter.rnd(c.seed + k, 5)), sag = -1.3 * fray * fray;
            double[] a = add(from, ways[k], Math.min(near, far)), b = add(add(from, ways[k], far * (1 - 0.10 * fray)), new double[] {0, sag, 0}, 1);
            strand(s, c, rope(a, b, 0.5 * fray, 0.10 * fray, c.t * 0.5 + k, 8), 0.026 + (k % 4 == 0 ? 0.008 : 0), left);
        }
        for (int j = 0; j < 8; j++) { // los arcos: el de la punta es el filo
            double r = 1 + (c.reach - 1) * (j + 1) / 8.0, ago = c.t - 0.13 * r / c.reach, a = ago < 0 ? 0 : (j == 7 ? 1 : 0.8) * (1 - span(ago, 0.16, 0.50));
            if (a <= 0) continue;
            for (int k = 0; k < 8; k++) {
                double[] p = add(from, ways[k], r), q = add(from, ways[k + 1], r), m = lerp(lerp(p, q, 0.5), from, 0.035);
                strand(s, c, new double[][] {p, m, q}, j == 7 ? 0.050 : 0.020, a);
            }
        }
        double lit = 1 - span(c.t, 0.02, 0.24);
        if (lit > 0) for (int k = 0; k < 9; k++) streak(s, add(from, ways[k], far), add(from, ways[k], far * 0.45), 0.055, 0xFFFFFF, lit);
        if (c.t < 0.55) spider(s, c, add(add(from, ways[4], Math.max(0.6, far * 0.9)), new double[] {0, 0.10, 0}, 1), aim, new double[] {0, 1, 0}, 0.7 * (1 - span(c.t, 0.35, 0.55)), c.t * 60);
        for (int n = -1; n < c.others.length; n++) {
            if (n < 0 && (c.target == null || c.wall)) continue;
            slashes(s, c, n < 0 ? c.chest() : c.others[n], from, n);
        }
    }

    /** El corte en alguien: una rejilla de rayas finas que se abre y se apaga. */
    private static void slashes(Stage s, Cast c, double[] chest, double[] from, int key) {
        double ago = c.t - 0.13, left = 1 - span(ago, 0.12, 0.42);
        if (ago < 0 || left <= 0) return;
        double[] way = norm(new double[] {chest[0] - from[0], 0, chest[2] - from[2]}), at = add(chest, way, -c.wide - 0.16);
        double[][] xy = sides(way);
        for (int k = 0; k < 6; k++) {
            double go = smooth(span(ago, 0.025 * k, 0.025 * k + 0.08)), off = (k % 3 - 1) * 0.30, tilt = k < 3 ? 0.42 : -0.52;
            double[] along = norm(add(xy[0], xy[1], tilt)), mid = add(at, xy[1], off), a = add(mid, along, -0.70), b = add(mid, along, 0.70);
            if (go <= 0) continue;
            double[] tip = lerp(a, b, go), half = lerp(a, tip, 0.5);
            streak(s, half, a, 0.045 * left, 0xFFFFFF, left);
            streak(s, half, tip, 0.045 * left, k % 2 == 0 ? 0xFFFFFF : c.pale(), left);
        }
        flecks(s, c, at, 5, 90 + key * 9, (float) left, 1);
    }
}
