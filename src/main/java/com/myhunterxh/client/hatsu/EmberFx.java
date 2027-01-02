package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Los Puños de brasa. Trozos de carbón suben del suelo y se le cierran en los puños, con la lumbre dentro. Cada puñetazo los enciende un grado más: del carbón a la brasa, de la brasa al blanco, y por cada grado un aro
 * de escamas más arriba. Al quinto arden los antebrazos enteros, el suelo humea debajo, y el golpe es otra cosa: un silencio, y una fragua que le revienta por la espalda. Al acabar se quedan grises, se rajan y caen.
 */
public final class EmberFx extends HatsuFx {

    static final String MODEL = "ember_fists";
    static final int FIRE = 0xFF6A1E, COAL = 0x6E605A, HOT = 0xE0662C, ASH = 0x8D8883;
    /** Cuándo se cierran, cuánto aguantan calientes sin pegar, lo que calla el quinto antes de reventar y lo que tarda en irse. */
    static final double SHUT = 0.34, COLD = 3.0, HUSH = 0.15, GONE = 1.25;

    @Override public double ends(Cast c) { return c.lasts + GONE; }
    @Override public boolean follows() { return true; }
    @Override public boolean bites() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.7; }
    @Override public double hands() { return 0.75; }
    @Override public boolean sleeves(Cast c) { return c.t > 0.75 && c.t < c.lasts; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public double shock(Cast c) {
        if (c.again < 0) return c.t < SHUT ? 0 : 0.25 * Math.max(0, 1 - (c.t - SHUT) / 0.3);
        return c.mode < 5 ? (0.06 + 0.05 * c.mode) * Math.max(0, 1 - c.again / 0.2) : c.again < HUSH ? 0 : 0.95 * Math.max(0, 1 - (c.again - HUSH) / 0.6);
    }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0.02, "block.gravel.break", 1.0F, 0.6F), new Cue(When.LOOSE, 0.20, "block.deepslate.place", 1.0F, 0.7F), new Cue(When.LOOSE, SHUT, "item.firecharge.use", 1.2F, 0.7F), new Cue(When.LOOSE, SHUT + 0.05, "block.lava.pop", 1.0F, 0.7F),
            new Cue(When.AGAIN, 0, "entity.player.attack.strong", 0.9F, 0.8F), new Cue(When.AGAIN, 0.03, "block.lava.pop", 1.0F, 1.0F));

    /** El calor, de 0 a 5: sube con cada golpe y se pierde si no pega. */
    static double heat(Cast c) { return c.again < 0 ? 0 : (c.mode - 1 + smooth(c.again / 0.12)) * (1 - span(c.again, COLD, COLD + 0.7)); }

    @Override public Look aura(Cast c) {
        double big = c.t > c.lasts ? 0 : 0.14 + 0.05 * heat(c);
        return new Look(c.feet, c.stance, 0, c.focus(1, big), c.focus(-1, big));
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.body == null) return;
        Cast f = c.dyed(FIRE);
        double heat = heat(c), end = c.t - c.lasts;
        if (!c.mine) for (int k = 0; k < 2; k++) glove(s, c, f, 2 + k, c.body[2 + k], heat, 1);
        else if (c.t < 0.75) for (int k = 0; k < 2; k++) { // al encenderse, se mira los puños
            double seen = smooth(c.t / 0.14) * (1 - smooth(span(c.t, 0.55, 0.75)));
            int side = k == 0 ? c.side : -c.side;
            s.held(true);
            double[] wrist = add(add(add(s.eye(), s.right(), 0.50 * side), s.up(), -1.05 + 0.62 * seen), s.ahead(), 1.25), m = mul(mul(facing(wrist, norm(add(add(s.ahead(), s.up(), 0.9), s.right(), -0.35 * side)), 0), scale(PX * 0.62)), mul(new double[] {-1, 0, 0, 0, 0, 0, -1, 0, 0, -1, 0, 0}, move(k == 0 ? 1 : -1, -10, 0)));
            if (k == 0) forearm(s, c, wrist, norm(add(add(s.ahead(), s.up(), 0.9), s.right(), -0.35 * side))); else s.arm(m);
            glove(s, c, f, 2 + k, m, heat, 0.62);
            s.held(false);
        }
        double low = s.floor(c.feet[0], c.feet[2]);
        double[] foot = {c.feet[0], low, c.feet[2]};
        rise(s, c, f, foot);
        if (end < 0) {
            drips(s, c, f, heat);
            if (heat > 4.2) smoulder(s, c, f, foot, clamp((heat - 4.2) / 0.6));
        }
        if (c.again >= 0 && c.struck != null) punch(s, c, f);
    }

    /** En primera persona, mientras arden: encima del brazo de Minecraft. */
    @Override public void sleeve(Stage s, Cast c, int arm, double[] m) { glove(s, c, c.dyed(FIRE), arm, m, heat(c), 0.6); }

    /** Un guante entero. {@code m}: de los píxeles del brazo a su sitio; {@code near}: lo que miden las llamas, 1 si no es en primera persona. */
    private static void glove(Stage s, Cast c, Cast f, int arm, double[] m, double heat, double near) {
        int side = arm == 2 ? 1 : -1;
        double[] own = mul(worn(m), move(side, -10, 0));
        double end = c.t - c.lasts, shut = snap(span(c.t, 0.12 + 0.04 * (arm - 2), SHUT)), flick = 0.07 * AuraPainter.rnd(c.seed + arm, c.beat), grey = span(end, 0, 0.22), lit = (0.50 + 0.10 * heat + flick) * (1 - grey);
        int tint = AuraPainter.mix(AuraPainter.mix(COAL, HOT, (float) clamp(heat / 5)), ASH, (float) grey), shine = AuraPainter.mix(0xFF5A1E, 0xFFEFC0, (float) clamp(heat / 5.5));
        if (shut <= 0) return;
        for (String bone : List.of("guante", "aro_1", "aro_2", "aro_3", "cresta")) {
            int ring = bone.startsWith("aro") ? number(bone) : bone.equals("cresta") ? 4 : 0;
            double in = ring == 0 ? shut : snap(span(heat, ring + 0.1, ring + 0.95));
            if (in <= 0.02) continue;
            float[] p = s.bones(MODEL).get(bone);
            double[] at = mul(own, move(p[0], p[1], p[2] * (ring == 4 ? 1 : 1)));
            if (end > 0.26) { // gris, se raja y cae a trozos
                if (near < 1) continue;
                double[] from = at(at, new double[] {0, 0, 0});
                float ago = (float) (end - 0.26), left = (float) (1 - span(end, 0.75, GONE));
                for (int n = 0; n < (ring == 0 ? 4 : 2); n++) {
                    int key = arm * 31 + ring * 7 + n;
                    shard(s, f.dyed(ASH), MODEL, n % 2 == 0 ? "trozo_1" : "trozo_2", add(from, new double[] {0.12 * (AuraPainter.rnd(key, 1) - 0.5), 0.2 * (AuraPainter.rnd(key, 2) - 0.5), 0.12 * (AuraPainter.rnd(key, 3) - 0.5)}, 1), new float[] {1.4F * (AuraPainter.rnd(key, 4) - 0.5F), 0.6F * AuraPainter.rnd(key, 5), 1.4F * (AuraPainter.rnd(key, 6) - 0.5F)}, 1.0, ago, left, ASH, 0x5A4A42);
                }
                continue;
            }
            double swell = 1 + 0.02 * heat * Math.sin(c.t * 9 + ring) + (c.again >= 0 && c.again < 0.25 ? 0.16 * (1 - c.again / 0.25) : 0);
            s.bone(MODEL, bone, mul(at, scale((0.4 + 0.6 * in) * swell, in, (0.4 + 0.6 * in) * swell)), tint, shine, lit);
        }
        if (end > 0.05 || c.t < SHUT - 0.05) return;
        // El fuego: del puño y, con más calor, de todo el antebrazo. Se queda atrás cuando corre.
        int many = heat > 4.2 ? 5 : heat > 2.5 ? 3 : heat > 0.8 ? 2 : 1;
        for (int k = 0; k < many; k++) {
            double y = 10.5 - 2.9 * k, high = (0.20 + 0.13 * heat - 0.03 * k) * near, sway = Math.sin(c.t * 7 + k * 2 + arm);
            double[] at = at(m, new double[] {-side + 1.1 * sway, y, 1.0 * Math.cos(c.t * 5 + k)});
            if (near == 1) at = add(at, c.run, -0.02);
            flame(s, f, at, 0.13 * near * (0.8 + 0.12 * heat), high, 5 + k + arm * 9, 1);
        }
    }

    /** Los trozos de carbón que suben del suelo hasta los puños, dando vueltas; y el golpe de calor al cerrarse. */
    private static void rise(Stage s, Cast c, Cast f, double[] foot) {
        if (c.t < SHUT + 0.02 && !c.mine) for (int k = 0; k < 22; k++) {
            int arm = 2 + k % 2;
            double go = span(c.t, 0.006 * k, 0.16 + 0.008 * k), a = k * 2.4 + 5 * go, r = 1.3 * (1 - go * go);
            if (go >= 1) continue;
            double[] hand = at(c.body[arm], new double[] {arm == 2 ? -1 : 1, 9, 0}), at = lerp(new double[] {foot[0] + Math.cos(a) * r, foot[1], foot[2] + Math.sin(a) * r}, new double[] {hand[0] + Math.cos(a) * r * 0.5, hand[1], hand[2] + Math.sin(a) * r * 0.5}, go);
            s.bone(MODEL, k % 3 == 0 ? "trozo_2" : "trozo_1", mul(move(at), mul(turn(k + 6 * go, k * 2, 4 * go), scale(PX * 1.1 * Math.min(1, go * 5)))), COAL, 0xFF7A2E, 0.5 + 0.5 * go);
        }
        double lit = c.t - SHUT;
        if (lit < 0 || lit > 0.9) return;
        if (!c.mine) for (int k = 0; k < 2; k++) flash(s, f, at(c.body[2 + k], new double[] {0, 9, 0}), 0.8, 0.3, 61 + k, lit);
        wave(s, f, foot, 2.6, lit);
        cracks(s, f, foot[0], foot[2], 4, 9, (float) span(lit, 0, 0.12), (float) Math.max(0, 1 - lit / 0.6), 1 - span(lit, 0.5, 0.9));
        ring(s, foot, 7, 0.4, 1.2, 0.26, 0x5B4E48, 3, lit / 0.6);
    }

    /** Gotea lumbre de los puños: cae, salpica y se apaga en el suelo. */
    private static void drips(Stage s, Cast c, Cast f, double heat) {
        if (c.mine || c.t < SHUT) return;
        double every = 0.95 - 0.13 * heat;
        for (int k = 0; k < 2; k++) for (int n = 0; n < 2; n++) {
            double u = ((c.t + k * 0.41 + n * every * 0.5) % every);
            int turn = (int) ((c.t + k * 0.41 + n * every * 0.5) / every), key = c.seed + k * 7 + n * 3 + turn * 13;
            double[] hand = at(c.body[2 + k], new double[] {(k == 0 ? -1 : 1) + 2 * (AuraPainter.rnd(key, 1) - 0.5), 12, 2 * (AuraPainter.rnd(key, 2) - 0.5)});
            double low = s.floor(hand[0], hand[2]), drop = Math.sqrt(2 * Math.max(0.1, hand[1] - low) / 20.0), hang = 0.12;
            if (u < hang) s.bone(MODEL, "gota", mul(move(hand), scale(PX * 0.6 * u / hang)), 0xFFA04A, 0xFFE2A0, 1);
            else if (u < hang + drop) s.bone(MODEL, "gota", mul(move(hand[0], hand[1] - 10 * (u - hang) * (u - hang), hand[2]), scale(PX * 0.6, PX * 0.85, PX * 0.6)), 0xFFA04A, 0xFFE2A0, 1);
            else {
                double ago = u - hang - drop, left = 1 - span(ago, 0, 0.45);
                if (left <= 0) continue;
                double r = 0.09 + 0.05 * (1 - left);
                s.sheet(new double[] {hand[0], low + 0.03, hand[2]}, new double[] {r, 0, 0}, new double[] {0, 0, r}, plain(AuraPainter.mix(0x3A1A10, 0xFFB04A, (float) left)), 0xFFFFFF, left);
                for (int i = 0; i < 3; i++) { double a = i * 2.1 + key, d = 0.9 * ago; streak(s, new double[] {hand[0] + Math.cos(a) * d, low + 0.05 + 1.3 * ago - 5 * ago * ago, hand[2] + Math.sin(a) * d}, new double[] {hand[0] + Math.cos(a) * d * 0.5, low + 0.04, hand[2] + Math.sin(a) * d * 0.5}, 0.02, 0xFFC060, left * left); }
            }
        }
    }

    /** Al quinto, el suelo que pisa se raja y humea. */
    private static void smoulder(Stage s, Cast c, Cast f, double[] foot, double much) {
        cracks(s, f, foot[0], foot[2], 4, 9, 1, (float) (0.55 + 0.35 * AuraPainter.rnd(c.seed, c.beat / 2)), much);
        if (!c.mine) for (int k = 0; k < 9; k++) {
            double u = (c.t * 0.75 + k * 0.111) % 1, a = k * 2.4, r = 0.45 + 0.65 * AuraPainter.rnd(k, 3);
            puff(s, new double[] {foot[0] + Math.cos(a) * r, foot[1] + 0.1 + 1.5 * u, foot[2] + Math.sin(a) * r}, (0.16 + 0.26 * u) * much, AuraPainter.mix(0x4A403C, 0x8A827C, (float) u), k, (int) (u * FxPainter.PUFF_LIFE), 0.25 * (1 - u));
        }
    }

    /** El puñetazo: cada grado, más fuego. El quinto calla un momento y le sale por la espalda. */
    private static void punch(Stage s, Cast c, Cast f) {
        double t = c.again;
        int grade = Math.max(1, c.mode);
        double[] chest = c.chest(), flat = norm(new double[] {c.target[0] - c.feet[0], 0, c.target[2] - c.feet[2]}), side = {-flat[2], 0, flat[0]}, up = {0, 1, 0}, hit = add(chest, flat, -c.wide - 0.1);
        if (t < 0.6) {
            flash(s, f, hit, 0.50 + 0.14 * grade, 0.3, 21 + grade, t);
            wave(s, f, hit, scaled(side, 0.7 + 0.28 * grade), scaled(up, 0.7 + 0.28 * grade), t * 1.5, 0.9);
            double left = 1 - span(t, 0.04, 0.34);
            for (int k = 0; k < 4 + 2 * grade && left > 0; k++) {
                int key = c.seed + k * 17 + grade;
                double a = 6.2832 * AuraPainter.rnd(key, 1), v = 2.0 + 0.7 * grade * AuraPainter.rnd(key, 2);
                double[] way = norm(add(add(scaled(side, Math.cos(a)), up, Math.sin(a)), flat, -0.35)), p = add(add(hit, way, 0.15 + v * t), up, -4 * t * t);
                streak(s, p, add(p, way, -0.22), 0.03, k % 3 == 0 ? 0xFFF0C0 : k % 3 == 1 ? 0xFFB04A : f.vivid(), left);
            }
        }
        // Lo que se le queda ardiendo encima.
        double burn = 1 - span(t, 0.9, 1.7);
        if (burn > 0 && t > 0.05) for (int k = 0; k < grade; k++) {
            double[] p = add(add(add(chest, side, 0.42 * (AuraPainter.rnd(k + c.seed, 5) - 0.5)), up, 0.9 * (AuraPainter.rnd(k + c.seed, 6) - 0.55)), flat, -c.wide);
            flame(s, f, p, 0.13, 0.28 + 0.06 * grade, 40 + k, (float) burn);
        }
        if (grade < 5) return;
        double ago = t - HUSH, left = 1 - span(ago, 0.45, 0.95);
        double[] back = add(chest, flat, c.wide + 0.1), low = {c.target[0], s.floor(c.target[0], c.target[2]), c.target[2]};
        if (ago < 0) { // el silencio: todo el calor se le mete dentro
            for (int k = 0; k < 14; k++) { double a = k * 2.4, b = Math.asin(1 - (2 * k + 1) / 14.0), r = 1.5 * (1 - t / HUSH); double[] d = {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}; streak(s, add(chest, d, r), add(chest, d, r + 0.5), 0.04, 0xFFD890, 0.9); }
            s.sprite(add(chest, norm(sub(s.eye(), chest)), 0.5), 0.16, 0.16, plain(0xFFFFFF), 0xFFFFFF, 1);
            return;
        }
        if (left <= 0) return;
        flash(s, f, add(back, flat, 0.3), 2.5, 0.6, 71, ago);
        flash(s, f.dyed(0xFFE0A0), chest, 1.4, 0.8, 72, ago - 0.04);
        for (int k = 0; k < 3; k++) { double d = 0.4 + 1.1 * k + 2.0 * ago, r = 0.7 + 0.55 * k + 1.5 * ago; wave(s, f, add(back, flat, d), scaled(side, r), scaled(up, r), ago * 1.2 + 0.05 * k, 0.9 * left); }
        // La fragua: un cono de lenguas que se abre hacia atrás, y carbones encendidos.
        double out = 1 - Math.pow(1 - span(ago, 0, 0.20), 3);
        for (int k = 0; k < 26; k++) {
            int key = c.seed + k * 23;
            double a = k * 2.4, open = 0.62 * Math.sqrt((k + 0.5) / 26), l = (2.4 + 1.9 * AuraPainter.rnd(key, 1)) * out;
            double[] way = norm(add(add(flat, side, Math.cos(a) * open), up, Math.sin(a) * open + 0.10)), tip = add(back, way, l), from = add(back, way, l * span(ago, 0.10, 0.55));
            if (length(sub(tip, from)) > 0.1) {
                streak(s, from, tip, (0.24 - 0.12 * open) * left, k % 2 == 0 ? f.vivid() : 0xFF9A3A, 0.85 * left);
                streak(s, from, lerp(from, tip, 0.75), 0.10 * left, 0xFFF2CC, left);
            }
            if (k % 2 == 0) shard(s, f, MODEL, k % 4 == 0 ? "trozo_1" : "trozo_2", add(back, way, 0.3), new float[] {(float) (way[0] * (4 + 4 * AuraPainter.rnd(key, 2))), (float) (way[1] * 4 + 2.2), (float) (way[2] * (4 + 4 * AuraPainter.rnd(key, 2)))}, 1.5, (float) ago, (float) left, 0xB0562E, 0xFFD080);
            if (k % 3 == 0) smoke(s, f.dyed(0x6B5A52), add(add(back, way, l * 0.9), up, 0.7 * ago), 0.45 + 0.9 * ago, k, left * 0.8);
        }
        double[] lava = {low[0] + flat[0] * 1.9, 0, low[2] + flat[2] * 1.9};
        cracks(s, f, lava[0], lava[2], 7, 77, (float) span(ago, 0, 0.14), (float) (0.4 + 0.6 * left), left);
        wave(s, f, low, 4.2, ago);
        dust(s, c, low, 3.2, 14, 0x6E5F56, ago, 0.5);
    }
}
