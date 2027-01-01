package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Bisturí de aura. Una hoja de luz más fina que un dedo y tres toques limpios. Cada uno le deja en el pecho una raya con sus puntos, y las tres hacen un triángulo. Con el último se cierra, hay un instante de nada, tres
 * hojas grandes y finísimas lo atraviesan por las tres rayas a la vez, y por dentro se le encienden las venas. Sin sangre: todo es luz.
 */
public final class ScalpelFx extends HatsuFx {

    static final String MODEL = "aura_scalpel";
    static final int CUTS = 3, VEIN = 0xC2224A;
    /** Lo que tarda el corte, cuándo se cierra el triángulo, cuándo entran las tres hojas, cuándo salen, y cuánto se ve después. Y lo que se espera al toque siguiente. */
    static final double CUT = 0.10, CLOSE = 0.26, PIERCE = 0.46, LEAVE = 0.95, GONE = 3.4, WAIT = 5.2;
    /** Las esquinas del triángulo, de cara a quien lo corta: a la derecha y arriba, en bloques. */
    private static final double[][] CORNER = {{-0.34, 0.36}, {0.03, -0.42}, {0.36, 0.34}};

    private static double ago(Cast c) { return c.again >= 0 ? c.again : c.t; }

    @Override public double ends(Cast c) { return c.t - ago(c) + (c.mode >= CUTS ? GONE : c.mode <= 0 ? 0.5 : WAIT); }
    @Override public boolean bites() { return true; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return ago(c) < 0.45; }
    @Override public double hands() { return 0.55; }
    @Override public String gesture(int mode) { return "draw"; }
    @Override public double shock(Cast c) { return c.mode < CUTS || ago(c) < PIERCE ? 0 : 0.45 * Math.max(0, 1 - (ago(c) - PIERCE) / 0.35); }

    private static final List<Cue> LAST = List.of(new Cue(When.AGAIN, PIERCE, "item.trident.hit", 1.0F, 1.3F), new Cue(When.AGAIN, PIERCE, "block.amethyst_block.resonate", 1.2F, 0.6F), new Cue(When.AGAIN, LEAVE + 0.1, "entity.warden.heartbeat", 1.0F, 1.2F), new Cue(When.AGAIN, LEAVE + 0.9, "entity.warden.heartbeat", 0.8F, 1.1F)),
            CUES = List.of(new Cue(When.LOOSE, 0.01, "item.trident.throw", 0.5F, 1.9F), new Cue(When.HIT, 0.04, "entity.sheep.shear", 0.8F, 1.5F), new Cue(When.AGAIN, 0.01, "item.trident.throw", 0.5F, 2.0F), new Cue(When.AGAIN, 0.04, "entity.sheep.shear", 0.8F, 1.7F), LAST.get(0), LAST.get(1), LAST.get(2), LAST.get(3));
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return mode >= CUTS || !LAST.contains(cue); }

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, ago(c) < 0.45 ? 0.15 : 0)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double t = ago(c);
        int now = Math.min(CUTS, c.mode);
        boolean there = c.struck != null && !c.wall && now > 0;
        double[] chest = there ? c.chest() : null, way = there ? norm(new double[] {chest[0] - c.feet[0], 0, chest[2] - c.feet[2]}) : c.aim;
        double[][] xy = sides(way);
        double[] skin = there ? add(chest, way, -c.wide - 0.16) : null;
        scalpel(s, c, t, now, skin, xy);
        if (!there) return;
        Cast v = c.dyed(VEIN);
        double close = now < CUTS ? 0 : smooth(span(t, CLOSE, CLOSE + 0.14)), hush = now < CUTS ? 0 : span(t, CLOSE + 0.10, CLOSE + 0.16) * (1 - span(t, PIERCE, PIERCE + 0.03)), gone = now < CUTS ? span(t, WAIT - 0.5, WAIT) : span(t, GONE - 0.5, GONE);
        for (int k = 1; k <= now; k++) line(s, c, skin, way, xy, k, k < now ? 9 : t, close, hush, 1 - gone, now == CUTS && t > PIERCE ? Math.exp(-(t - PIERCE) * 3) : 0);
        if (now < CUTS) return;
        pierce(s, c, chest, way, xy, t);
        veins(s, v, c, chest, t - PIERCE, 1 - gone);
    }

    /** La hoja en la mano, y el trazo finísimo que va de ella al corte. */
    private static void scalpel(Stage s, Cast c, double t, int now, double[] skin, double[][] xy) {
        double left = 1 - span(t, 0.34, 0.48), come = snap(span(t, 0, 0.06));
        if (left <= 0) return;
        double[] hand = c.hand(s, 1), from = norm(c.aim), tip = skin == null ? add(hand, from, 2) : on(skin, xy, Math.max(1, now), smooth(t / CUT), 0);
        if (c.mine) { // por sus ojos cruza la imagen por abajo, siguiendo el corte
            double go = smooth(t / CUT), side = now == 2 ? 1 - go : go;
            hand = add(add(add(add(s.eye(), s.right(), (0.56 - 0.46 * side) * c.side), s.up(), -0.44 + 0.10 * Math.sin(Math.PI * go)), s.ahead(), 1.05), s.ahead(), 0.12 * go);
        }
        double[] ahead = norm(sub(tip, hand)), m = mul(facing(add(hand, ahead, c.mine ? 0 : 0.10), ahead, 0.5), scale(PX * (c.mine ? 0.62 : 1.05) * come * left));
        if (c.mine) s.held(true);
        s.bone(MODEL, "mango", m, 0xD8DCE4, c.pale(), 0.4);
        s.bone(MODEL, "hoja", mul(m, mul(move(0, 0, -1.5), scale(1, 1, 1 + 0.5 * Math.exp(-t * 14)))), AuraPainter.mix(0xFFFFFF, c.vivid(), 0.62F), 0xFFFFFF, 1);
        if (c.mine) s.held(false);
        if (skin == null || t > 0.20) return;
        double fine = 1 - span(t, CUT, 0.20);
        thread(s, c, new double[][] {add(hand, ahead, c.mine ? 0.7 : 0.75), tip}, 0.010, fine);
        streak(s, tip, add(hand, ahead, 1.0), 0.028, 0xFFFFFF, 0.8 * fine);
        if (t < CUT + 0.03) bulb(s, tip, 0.07, c.vivid(), 1);
    }

    /** Un punto de la raya {@code k}, de 0 a 1. {@code close}: lo que se ha encogido el triángulo hacia su centro. */
    private static double[] on(double[] skin, double[][] xy, int k, double u, double close) {
        double[] a = CORNER[k - 1], b = CORNER[k % 3];
        double big = 1 - 0.16 * close, over = 0.10 * (1 - close), v = -over + u * (1 + 2 * over);
        return add(add(skin, xy[0], -(a[0] + (b[0] - a[0]) * v) * big), xy[1], (a[1] + (b[1] - a[1]) * v) * big);
    }

    /** Un corte: una raya de luz con sus puntos. {@code kick}: lo que le queda del fogonazo del final. */
    private static void line(Stage s, Cast c, double[] skin, double[] way, double[][] xy, int k, double t, double close, double hush, double left, double kick) {
        double go = smooth(t / CUT), live = (0.82 + 0.18 * Math.sin(c.t * 6 + k)) * left * (1 - 0.75 * hush);
        double[] a = on(skin, xy, k, 0, close), b = on(skin, xy, k, go, close);
        double wide = 0.022 + 0.030 * Math.exp(-t * 9) + 0.03 * kick;
        streak(s, lerp(a, b, 0.5), a, wide * 2.1, c.vivid(), 0.55 * live);
        streak(s, lerp(a, b, 0.5), b, wide * 2.1, c.vivid(), 0.55 * live);
        double[] up = add(new double[3], way, -0.01);
        streak(s, add(lerp(a, b, 0.5), up, 1), add(a, up, 1), wide, 0xFFFFFF, live);
        streak(s, add(lerp(a, b, 0.5), up, 1), add(b, up, 1), wide, 0xFFFFFF, live);
        double[] along = norm(sub(on(skin, xy, k, 1, close), a)), out = scaled(way, -1), across = cross(along, out);
        int tint = AuraPainter.mix(0xFFFFFF, c.vivid(), 0.62F);
        for (int n = 0; n < 3; n++) { // los puntos, que se clavan uno detrás de otro
            double in = snap(span(t, CUT + 0.05 * n, CUT + 0.05 * n + 0.09));
            if (in <= 0) continue;
            double[] p = add(on(skin, xy, k, 0.22 + 0.28 * n, close), out, 0.02 + 0.25 * (1 - in));
            s.bone(MODEL, "grapa", mul(axes(across, along, scaled(out, -1), p), scale(PX * 0.62 * Math.max(0.2, in) * left)), tint, c.pale(), 0.5 + 0.5 * live);
        }
        if (t < 0.30) flecks(s, c, b, 5, 30 + k, (float) (1 - t / 0.30), 1);
    }

    /** Las tres hojas grandes: aparecen a los lados, lo cruzan de parte a parte y se van en luz. */
    private static void pierce(Stage s, Cast c, double[] chest, double[] way, double[][] xy, double t) {
        double come = span(t, CLOSE + 0.02, PIERCE - 0.06), in = span(t, PIERCE - 0.05, PIERCE), gone = span(t, LEAVE, LEAVE + 0.28), ago = t - PIERCE;
        if (come > 0 && gone < 1) for (int k = 0; k < 3; k++) {
            double a = Math.PI / 2 + k * 2.0944 + 0.52, near = c.mine ? 0.75 : 1;
            double[] out = add(scaled(xy[0], Math.cos(a)), xy[1], Math.sin(a)), dir = norm(add(scaled(out, -1), way, 0.95));
            // De fuera y de delante hacia el centro; al entrar, la punta asoma por la espalda.
            double[] tip = add(chest, dir, -1.55 * (1 - in * in) - 0.10 + 0.95 * in * in + 0.15 * (1 - smooth(come)));
            double size = (2.15 * smooth(come)) * near;
            double[] m = mul(facing(add(tip, dir, -11 * PX * size), dir, a), scale(PX * size * 0.28 * (1 - gone), PX * size * 0.46 * (1 - gone), PX * size * 1.25));
            s.bone(MODEL, "hoja", m, AuraPainter.mix(0xFFFFFF, c.vivid(), 0.68F), 0xFFFFFF, 1);
            if (in > 0 && ago < 0.25) streak(s, tip, add(tip, dir, -2.6), 0.06 * (1 - span(ago, 0, 0.25)), c.pale(), 0.9);
            if (gone > 0) flecks(s, c, add(tip, dir, -0.5), 6, 60 + k, (float) (1 - gone), 1);
        }
        if (ago < 0) return;
        flash(s, c, add(chest, way, -c.wide - 0.1), 1.5, 0.5, 21, ago);
        flash(s, c, add(chest, way, c.wide + 0.3), 0.9, 0.2, 22, ago - 0.03);
        for (int k = 0; k < 2; k++) { double go = span(ago, 0.06 * k, 0.06 * k + 0.35); if (go > 0 && go < 1) NodeFistFx.round(s, c, add(chest, way, -c.wide - 0.2 - 0.25 * k), xy, 0.4 + (1.3 - 0.3 * k) * smooth(go), 0.022, 1 - go); }
        wave(s, c, new double[] {c.target[0], s.floor(c.target[0], c.target[2]), c.target[2]}, 2.0, ago);
    }

    /** Por dónde van las venas: del corazón a la cabeza, a los brazos y a los pies. A la derecha y arriba, en partes de lo ancho y lo alto de su cuerpo. */
    private static final double[][][] VEINS = {
            {{0.0, 0.10}, {0.10, 0.30}, {0.0, 0.48}, {0.12, 0.66}, {0.02, 0.84}}, {{0.0, 0.10}, {0.45, 0.28}, {0.95, 0.20}, {1.10, -0.06}, {0.98, -0.30}}, {{0.0, 0.10}, {-0.45, 0.24}, {-0.98, 0.22}, {-1.08, -0.04}, {-1.0, -0.32}},
            {{0.0, 0.10}, {0.14, -0.14}, {0.34, -0.36}, {0.30, -0.64}, {0.42, -0.92}}, {{0.0, 0.10}, {-0.12, -0.10}, {-0.36, -0.34}, {-0.30, -0.62}, {-0.40, -0.90}}, {{0.45, 0.28}, {0.56, 0.06}, {0.44, -0.12}}, {{-0.45, 0.24}, {-0.58, 0.02}, {-0.44, -0.16}}, {{0.0, 0.48}, {-0.22, 0.62}, {-0.26, 0.78}}, {{0.34, -0.36}, {0.14, -0.52}, {0.16, -0.70}}};

    /** Las venas, que se ven por dentro se mire desde donde se mire, con un latido que les corre del corazón hacia fuera. */
    private static void veins(Stage s, Cast v, Cast c, double[] chest, double ago, double left) {
        if (ago < 0.03 || left <= 0) return;
        double[] eye = sub(s.eye(), chest), look = norm(new double[] {eye[0], 0, eye[2]}), side = {look[2], 0, -look[0]}, mid = add(add(chest, look, c.wide + 0.12), new double[] {0, -0.05, 0}, 1);
        double far = smooth(span(ago, 0.03, 0.55)), beat = (ago % 0.8) / 0.8;
        for (double[][] path : VEINS) {
            double near = length(new double[] {path[0][0], path[0][1], 0}) < 0.2 ? 0 : 0.35;
            for (int i = 0; i + 1 < path.length; i++) {
                double from = near + 0.18 * i, go = span(far, from, from + 0.2), pulse = Math.exp(-Math.pow((beat * 1.3 - from) / 0.14, 2));
                if (go <= 0) continue;
                double[] a = add(add(mid, side, path[i][0] * c.wide * 1.25), new double[] {0, path[i][1] * c.tall * 0.92, 0}, 1), b = add(add(mid, side, path[i + 1][0] * c.wide * 1.25), new double[] {0, path[i + 1][1] * c.tall * 0.92, 0}, 1);
                thread(s, pulse > 0.5 ? c : v, new double[][] {a, lerp(a, b, go)}, 0.013 + 0.016 * pulse, (0.55 + 0.45 * pulse) * left);
            }
        }
        double heart = 0.07 + 0.05 * Math.exp(-beat * 6);
        bulb(s, add(mid, new double[] {0, 0.10 * c.tall, 0}, 1), heart * left, c.vivid(), 1);
    }
}
