package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Mar abierto. El agua la pone el juego; esto es lo que pasa con ella. Le nace a los pies y corre hacia fuera empujando un muro en corro que al llegar a la orilla se queda colgado, alto y callado, con las gotas paradas en el aire… y entonces
 * rompe, de una punta a otra, como una cremallera. Las olas son murallas con sus almenas, rectas, que cruzan de lado a lado. La columna es una trenza de agua que lo levanta. Y al acabar se quita el tapón: el mar entero gira y se va por un remolino
 * a sus pies, hasta la última gota.
 */
public final class OpenSeaFx extends HatsuFx {

    static final String MODEL = "open_sea";
    private static final int WAVE = 1, RAISE = 2, COLUMN = 3;
    static final int WATER = 0x2E86DC, FOAM = 0xF2FAFF;
    /** Lo que corre el agua al llenarse (bloques cuadrados por segundo, lo mismo que en el servidor), cuándo cuelga el muro, cuándo rompe y lo que tarda en dar la vuelta. */
    private static final double FILL = 477, HANG = 0.34, BREAK = 0.86, ZIP = 0.34, FALL = 0.42;
    /** Lo que corre una ola, en bloques por segundo, y lo que se abre a cada lado: como en Sea.Wave. */
    private static final double PACE = 22, HALF = 3.5;
    /** El remolino: cuándo se ha ido el agua, cuándo salta la última gota y cuándo cae. */
    private static final double DRAIN = 1.5, LAST = 2.25, DONE = 2.9;
    private static final int WALL = 40;

    @Override public double ends(Cast c) { return c.mode == WAVE ? c.reach / PACE + 0.9 : c.mode == RAISE ? 1.4 : c.mode == COLUMN ? 1.9 : c.lasts + DONE; }
    @Override public boolean busy(Cast c) { return c.t < (c.mode == 0 ? 0.9 : 0.5); }
    @Override public boolean springs(int mode) { return mode != 0; }
    @Override public boolean stays() { return true; }
    @Override public boolean owns() { return true; }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return mode == 0 || cue.at() < 0.2; }
    @Override public double shock(Cast c) { double ago = c.t - BREAK; return c.mode == 0 ? ago < 0 ? 0.25 * Math.max(0, 1 - c.t / 0.4) : 0.7 * Math.max(0, 1 - ago / 0.9) : c.mode == WAVE ? 0.15 * Math.max(0, 1 - c.t) : 0.3 * Math.max(0, 1 - c.t / 0.5); }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "entity.player.splash.high_speed", 1.5F, 0.5F), new Cue(When.LOOSE, 0.05, "item.trident.riptide_3", 1.0F, 0.6F), new Cue(When.LOOSE, 0.5, "block.pointed_dripstone.drip_water", 1.6F, 0.7F),
            new Cue(When.LOOSE, 0.68, "block.pointed_dripstone.drip_water", 1.6F, 0.9F), new Cue(When.LOOSE, BREAK, "entity.generic.splash", 1.8F, 0.5F), new Cue(When.LOOSE, BREAK + 0.05, "entity.generic.explode", 0.7F, 0.5F), new Cue(When.LOOSE, BREAK + ZIP, "entity.elder_guardian.flop", 1.3F, 0.5F));

    @Override public Look aura(Cast c) { return c.t < 0 || c.t > 0.9 || c.mode != 0 ? new Look(c.feet, c.stance, 0) : new Look(c.feet, AuraPainter.Shape.REN, 0.5 * (1 - c.t / 0.9)); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        Cast wet = c.dyed(WATER);
        int tint = AuraPainter.mix(WATER, c.vivid(), 0.10F), foam = AuraPainter.mix(FOAM, c.vivid(), 0.08F);
        double[] mid = c.struck != null ? c.struck : new double[] {0, 0, 0};
        if (c.mode == WAVE) rampart(s, c, wet, tint, foam);
        else if (c.mode == RAISE) swell(s, c, wet, mid, tint, foam);
        else if (c.mode == COLUMN) column(s, c, wet, mid, tint, foam);
        else {
            open(s, c, wet, mid, tint, foam);
            shore(s, c, mid, foam);
            if (c.t > c.lasts) drain(s, c, wet, mid, c.t - c.lasts, tint, foam);
        }
    }

    /** A qué altura está el agua ahí, mirando de arriba abajo. NaN si no hay. */
    private static double level(Stage s, double x, double low, double z) {
        for (int k = 5; k >= -2; k--) if (s.isWet(new double[] {x, low + k + 0.5, z})) return low + k + 0.9;
        return Double.NaN;
    }

    private static double level(Stage s, double x, double low, double z, double or) { double y = level(s, x, low, z); return Double.isNaN(y) ? or : y; }

    // ── Cómo se abre ─────────────────────────────────────────────────────────

    private static void open(Stage s, Cast c, Cast wet, double[] mid, int tint, int foam) {
        double r = Math.min(c.reach, Math.sqrt(FILL * c.t)), u = r / c.reach;
        if (c.t < 0.5) { wave(s, wet, mid, c.reach, c.t); flash(s, wet, add(mid, new double[] {0, 0.8, 0}, 1), c.mine ? 1.2 : 2.6, 0.6, 1, c.t); }
        if (c.t < BREAK + ZIP + FALL + 0.1) for (int k = 0; k < WALL; k++) {
            // Rompe primero a su espalda, y las dos puntas se encuentran delante.
            double a = (k + 0.5) / WALL * 6.2832, far = Math.abs(Math.atan2(Math.cos(a), -Math.sin(a))) / Math.PI, own = span(c.t, BREAK + ZIP * far, BREAK + ZIP * far + FALL), sway = Math.sin(k * 1.9 + c.t * 5);
            if (own >= 1) continue;
            double high = (0.25 + 0.75 * smooth(u)) * (1 + 0.10 * span(c.t, HANG, BREAK)) * (1 + 0.07 * Math.sin(k * 2.3)) * (c.mine ? 0.72 : 1), wide = 6.2832 * r / WALL / (16 * PX) * 1.12;
            double[] out = {Math.cos(a), 0, Math.sin(a)}, at = add(mid, out, r - 0.55 - 1.6 * own * own);
            at[1] = s.floor(at[0], at[2]);
            if (Math.abs(at[1] - mid[1]) > 4) at[1] = mid[1];
            // Se dobla hacia dentro y cae sobre el propio mar.
            double[] m = mul(mul(facing(at, out, 0), turn(-0.08 + 1.15 * own * own, 0, 0.02 * sway)), scale(PX * wide, PX * 1.62 * high * (1 - 0.55 * own * own), PX * (1.3 + 0.5 * own)));
            s.bone(MODEL, "muro", m, tint, wet.pale(), 0.22);
            s.bone(MODEL, "cresta", mul(m, mul(move(0, 46, 0), mul(turn(-0.10 * sway + 0.5 * own, 0, 0), scale(1, 1 + 0.25 * Math.sin(k * 1.3), 1 + 0.35 * ((k * 7) % 3) / 2.0)))), foam, 0xFFFFFF, 0.3);
            if (own > 0.35) { // donde cae
                double v = span(own, 0.35, 1);
                double[] hit = add(mid, out, r - 2.6 - 1.5 * v);
                hit[1] = level(s, hit[0], mid[1], hit[2], mid[1]) + 0.2;
                puff(s, add(hit, new double[] {0, 1.5 * v, 0}, 1), 0.9 + 0.7 * v, FOAM, k, (int) (v * 8), 0.35);
                for (int n = 0; n < 3; n++) { double w = 1.1 * AuraPainter.rnd(k, n + 30) - 0.5; streak(s, add(hit, new double[] {-out[2] * w, 0.1, out[0] * w}, 1), add(hit, new double[] {-out[2] * w * 2 - out[0] * v, (2.2 + 1.8 * AuraPainter.rnd(k, n + 33)) * Math.sin(Math.PI * Math.min(1, 0.2 + v * 0.8)), out[0] * w * 2 - out[2] * v}, 1), 0.13, n == 0 ? 0xFFFFFF : 0xCFEBFF, 0.85 * (1 - v)); }
            }
        }
        // El silencio: las gotas se quedan paradas en el aire. Caen cuando rompe.
        double hang = span(c.t, 0.16, HANG), drop = c.t - BREAK - 0.12;
        for (int k = 0; k < 46 && drop < 0.8; k++) {
            int key = c.seed + k * 17;
            double a = k * 2.399, far = c.reach * (0.22 + 0.68 * AuraPainter.rnd(key, 1)), high = 0.9 + 4.2 * AuraPainter.rnd(key, 2), y = mid[1] + high * (1 - Math.pow(1 - hang, 2)) + 0.06 * Math.sin(c.t * 3 + k) - (drop > 0 ? GRAVITY * drop * drop / 2 : 0);
            double[] at = {mid[0] + Math.cos(a) * far, y, mid[2] + Math.sin(a) * far};
            if (hang <= 0 || y < mid[1] + 1.6 && drop > 0 || c.mine && Math.abs(Math.atan2(at[0], at[2])) < 0.16) continue;
            s.bone(MODEL, "gota", mul(move(at), mul(turn(0, k + c.t * 0.6, 0), scale(PX * (0.45 + 0.55 * AuraPainter.rnd(key, 3)) * hang, PX * (0.45 + 0.55 * AuraPainter.rnd(key, 3)) * hang * (drop > 0 ? 1.5 : 1), PX * (0.45 + 0.55 * AuraPainter.rnd(key, 3)) * hang))), AuraPainter.mix(tint, 0xFFFFFF, 0.35F), 0xBFE4FF, 0.75);
        }
        double rain = c.t - BREAK - 0.25;
        if (rain > 0 && rain < 1.6) for (int k = 0; k < 40; k++) { // y llueve
            double a = k * 2.399, far = c.reach * Math.sqrt(AuraPainter.rnd(k, 5)), u2 = (rain * 1.9 + AuraPainter.rnd(k, 6)) % 1, y = mid[1] + 2 + 4.5 * (1 - u2);
            streak(s, new double[] {mid[0] + Math.cos(a) * far, y, mid[2] + Math.sin(a) * far}, new double[] {mid[0] + Math.cos(a) * far, y + 0.7, mid[2] + Math.sin(a) * far}, 0.035, 0xCFEBFF, 0.7 * Math.min(1, (1.6 - rain) * 2));
        }
    }

    /** Mientras dura, la espuma de la orilla, que sube y baja con el agua que haya, y las ondas que se van hacia ella. */
    private static void shore(Stage s, Cast c, double[] mid, int foam) {
        double much = span(c.t, 0.5, 1.1) * (1 - span(c.t, c.lasts, c.lasts + 0.25));
        if (much <= 0) return;
        for (int k = 0; k < 38; k++) {
            double a = k / 38.0 * 6.2832 + 0.03 * Math.sin(c.t * 0.7 + k), r = c.reach - 0.75 + 0.35 * Math.sin(c.t * 1.3 + k * 1.9), x = mid[0] + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r, y = level(s, x, mid[1], z);
            if (!Double.isNaN(y)) s.bone(MODEL, "espuma", mul(move(x, y + 0.03 + 0.05 * Math.sin(c.t * 2 + k), z), mul(turn(0.06 * Math.sin(c.t * 2.2 + k), a * 2 + k, 0.06 * Math.cos(c.t * 1.9 + k)), scale(PX * (0.9 + 0.5 * AuraPainter.rnd(k, 7)) * much))), foam, 0xFFFFFF, 0.25);
        }
        for (int n = 0; n < 3; n++) {
            double u = (c.t * 0.22 + n / 3.0) % 1, r = 1.5 + (c.reach - 2) * u;
            for (int k = 0; k < 36; k++) {
                if (AuraPainter.rnd(k + n * 40, 8) < 0.42) continue;
                double a = k / 36.0 * 6.2832, b = (k + 0.9) / 36 * 6.2832, x = mid[0] + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r, y = level(s, x, mid[1], z);
                if (Double.isNaN(y)) continue;
                double w = 0.06 + 0.06 * AuraPainter.rnd(k, n + 9);
                s.glow(new double[][] {flat(mid, a, r + w, y), flat(mid, b, r + w, y), flat(mid, b, r - w, y), flat(mid, a, r - w, y)}, plain(FOAM), 0xFFFFFF, 0.55 * much * Math.sin(Math.PI * u));
            }
        }
    }

    private static double[] flat(double[] mid, double a, double r, double y) { return new double[] {mid[0] + Math.cos(a) * r, y + 0.03, mid[2] + Math.sin(a) * r}; }

    // ── La ola: una muralla ──────────────────────────────────────────────────

    private static void rampart(Stage s, Cast c, Cast wet, int tint, int foam) {
        double[] way = c.struck != null && Math.hypot(c.struck[0], c.struck[2]) > 0.5 ? norm(new double[] {c.struck[0], 0, c.struck[2]}) : norm(new double[] {c.aim[0], 0, c.aim[2]}), side = {-way[2], 0, way[0]};
        double far = 0, go = PACE * c.t;
        for (double d = 1; d <= c.reach; d += 0.5) if (!Double.isNaN(level(s, way[0] * d, 0, way[2] * d))) far = d;
        if (far < 2) far = c.reach / 2;
        double at = Math.min(go, far), over = (go - far) / PACE, fall = span(over, 0, 0.34), grow = snap(span(c.t, 0, 0.14)), tall = grow * (c.mine ? 0.62 : 1);
        for (int k = 0; k < 7 && fall < 1; k++) {
            double x = (k - 3) * 1.0;
            double[] p = add(scaled(way, at + 0.5 + 1.1 * fall), side, x);
            p[1] = level(s, p[0], 0, p[2], 0.9) - 1.0 - 0.9 * (1 - grow);
            double[] m = mul(mul(facing(p, way, 0), turn(-0.06 - 1.2 * fall * fall, 0, 0)), scale(PX * 1.07, PX * tall * (1.18 + 0.03 * Math.sin(c.t * 22 + k * 2)) * (1 - 0.4 * fall), PX * 1.1));
            s.bone(MODEL, "almena", m, AuraPainter.mix(tint, 0xFFFFFF, 0.06F * (k % 2)), wet.pale(), 0.22);
            if (k % 2 == 0) s.bone(MODEL, "remate", mul(m, move(0, 32, 0)), AuraPainter.mix(tint, foam, 0.35F), 0xFFFFFF, 0.3);
            else s.bone(MODEL, "espuma", mul(m, mul(move(0, 33, -2), scale(1.5))), foam, 0xFFFFFF, 0.3);
            if (fall > 0) puff(s, add(p, new double[] {way[0] * 1.5 * fall, 1.4, way[2] * 1.5 * fall}, 1), 0.9 + 0.5 * fall, FOAM, k, (int) (fall * 7), 0.35);
            // Lo que levanta por delante, y lo que le vuela de las almenas.
            if (fall <= 0) {
                double[] toe = add(p, way, 0.75);
                toe[1] = p[1] + 1.15;
                s.bone(MODEL, "espuma", mul(move(toe), mul(turn(c.t * 7 + k, k, 0), scale(PX * 1.25 * grow))), foam, 0xFFFFFF, 0.3);
                double u = (c.t * 3.1 + k * 0.618) % 1;
                double[] top = add(add(p, way, -0.4 - 1.9 * u), new double[] {0, 2.3 * tall + 0.5 * Math.sin(Math.PI * u), 0}, 1);
                if (!c.mine || at > 4) puff(s, top, 0.30 + 0.35 * u, FOAM, k + 20, (int) (u * 9), 0.35);
                streak(s, top, add(add(top, way, -1.0), new double[] {0, 0.15, 0}, 1), 0.05, 0xFFFFFF, 0.8 * (1 - u));
            }
        }
        // La estela: dos raudales de espuma a los lados y el agua peinada en medio.
        double left = 1 - span(over, 0.1, 0.8);
        for (int k = 0; k < 24 && left > 0; k++) {
            double back = at - 0.55 * k - 0.4, much = (1 - k / 24.0) * left;
            if (back < 0.6) break;
            for (int e = -1; e <= 1; e += 2) {
                double[] p = add(scaled(way, back), side, e * (HALF - 0.1 + 0.06 * k));
                p[1] = level(s, p[0], 0, p[2]);
                if (!Double.isNaN(p[1]) && k % 2 == 0) s.bone(MODEL, "espuma", mul(move(p), mul(turn(0, k * 1.7, 0), scale(PX * 1.1 * much))), foam, 0xFFFFFF, 0.25);
            }
            for (int j = 0; j < 5; j++) {
                double x = (j - 2) * 1.25 + 0.3 * Math.sin(k + j * 2);
                double[] p = add(scaled(way, back), side, x);
                double y = level(s, p[0], 0, p[2]);
                if (Double.isNaN(y)) continue;
                p[1] = y + 0.04;
                s.glow(new double[][] {add(add(p, side, -0.05), way, 0.26), add(add(p, side, 0.05), way, 0.26), add(add(p, side, 0.05), way, -0.26), add(add(p, side, -0.05), way, -0.26)}, plain(FOAM), 0xFFFFFF, 0.55 * much);
            }
        }
    }

    // ── Subir un bloque, y la columna ────────────────────────────────────────

    private static void swell(Stage s, Cast c, Cast wet, double[] mid, int tint, int foam) {
        double go = span(c.t, 0, 0.5), r = 0.8 + (c.reach - 1.2) * smooth(go), left = 1 - span(c.t, 0.45, 0.8);
        wave(s, wet, new double[] {mid[0], level(s, mid[0] + 1, mid[1], mid[2], mid[1] + 1), mid[2]}, c.reach, c.t);
        for (int k = 0; k < 34 && left > 0; k++) { // un corro de agua que corre hacia la orilla y deja el mar más alto
            double a = k / 34.0 * 6.2832, x = mid[0] + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r, y = level(s, x, mid[1], z, mid[1] + 1);
            double[] out = {Math.cos(a), 0, Math.sin(a)}, m = mul(mul(facing(new double[] {x, y - 0.7, z}, out, 0), turn(-0.25, 0, 0)), scale(PX * 6.2832 * r / 34 / (16 * PX) * 1.1, PX * 0.72 * left * Math.sin(Math.PI * Math.min(1, 0.25 + go * 0.6)), PX * 0.9));
            s.bone(MODEL, "muro", m, tint, wet.pale(), 0.2);
            s.bone(MODEL, "cresta", mul(m, move(0, 46, 0)), foam, 0xFFFFFF, 0.3);
        }
        for (int k = 0; k < 26; k++) { // y las gotas que saltan con el empujón
            double wait = 0.30 * AuraPainter.rnd(k, 1), ago = c.t - wait, a = k * 2.399, d = c.reach * (0.15 + 0.75 * AuraPainter.rnd(k, 2));
            if (ago < 0) continue;
            double x = mid[0] + Math.cos(a) * d, z = mid[2] + Math.sin(a) * d, y = 6.5 * ago - GRAVITY * ago * ago / 2;
            if (y > 0) s.bone(MODEL, "gota", mul(move(x, level(s, x, mid[1], z, mid[1] + 1) + y, z), mul(turn(0, k, 0), scale(PX * (0.5 + 0.5 * AuraPainter.rnd(k, 3))))), AuraPainter.mix(tint, 0xFFFFFF, 0.35F), 0xBFE4FF, 0.75);
        }
    }

    private static void column(Stage s, Cast c, Cast wet, double[] mid, int tint, int foam) {
        double base = level(s, mid[0], mid[1] - 1, mid[2], mid[1]), up = span(c.t, 0, 0.30), high = c.reach * (1 - Math.pow(1 - up, 2)), cut = span(c.t, 0.75, 1.25), foot = c.reach * cut * cut, r = c.mine ? 1.7 : 0.80;
        if (cut < 1) {
            for (int e = 0; e < 3; e++) { // tres cordones que se trenzan; se estrechan en medio y se abren arriba
                int many = 26;
                double[][] path = new double[many + 1][];
                for (int i = 0; i <= many; i++) {
                    double y = foot + (high - foot) * i / many, u = y / c.reach, a = e * 2.0944 + u * 7.5 - c.t * 11, w = r * (1 - 0.35 * Math.sin(Math.PI * u) + 0.75 * Math.pow(u, 5));
                    path[i] = new double[] {mid[0] + Math.cos(a) * w, base + y, mid[2] + Math.sin(a) * w};
                }
                grown(s, MODEL, "trenza", 16, path, u -> (c.mine ? 0.5 : 1.05) * (0.75 + 0.35 * u), 0.5, AuraPainter.mix(tint, 0xFFFFFF, 0.08F * e), wet.pale(), 0.25);
            }
            if (!c.mine) for (int k = 0; k < 14; k++) for (int j = 0; j < 6; j++) { // el agua de dentro
                double a = k / 14.0 * 6.2832, b = (k + 1) / 14.0 * 6.2832, y0 = foot + (high - foot) * j / 6, y1 = foot + (high - foot) * (j + 1) / 6, w = 0.62;
                s.glow(new double[][] {{mid[0] + Math.cos(a) * w, base + y1, mid[2] + Math.sin(a) * w}, {mid[0] + Math.cos(b) * w, base + y1, mid[2] + Math.sin(b) * w}, {mid[0] + Math.cos(b) * w, base + y0, mid[2] + Math.sin(b) * w}, {mid[0] + Math.cos(a) * w, base + y0, mid[2] + Math.sin(a) * w}}, plain(wet.vivid()), 0xFFFFFF, 0.16);
            }
            for (int k = 0; k < 9; k++) { // la copa de arriba
                double a = k * 0.698 - c.t * 5, w = r * 1.5 * snap(up);
                s.bone(MODEL, "espuma", mul(move(mid[0] + Math.cos(a) * w, base + high + 0.05 * Math.sin(c.t * 9 + k), mid[2] + Math.sin(a) * w), mul(turn(0, -a, 0.5), scale(PX * (c.mine ? 0.6 : 1.5)))), foam, 0xFFFFFF, 0.3);
            }
        }
        for (int k = 0; k < 14; k++) { // y el corro de abajo
            double a = k * 0.4488 + c.t, w = 1.1 + 1.6 * span(c.t, 0, 0.5), much = 1 - span(c.t, 0.6, 1.1);
            if (much > 0) s.bone(MODEL, "espuma", mul(move(mid[0] + Math.cos(a) * w, base + 0.05, mid[2] + Math.sin(a) * w), mul(turn(0, a * 3, 0), scale(PX * 1.3 * much))), foam, 0xFFFFFF, 0.3);
        }
        double burst = c.t - 0.34;
        if (burst > 0) for (int k = 0; k < 24; k++) { // por arriba revienta y cae como de una fuente
            double a = k * 2.399, v = 1.6 + 1.8 * AuraPainter.rnd(k, 1), ago = burst - 0.25 * AuraPainter.rnd(k, 2), y = base + c.reach + 3.2 * ago - 9 * ago * ago;
            if (ago > 0 && y > base) s.bone(MODEL, "gota", mul(move(mid[0] + Math.cos(a) * (0.5 + v * ago), y, mid[2] + Math.sin(a) * (0.5 + v * ago)), mul(turn(0, k, 0), scale(PX * 0.75, PX * 1.0, PX * 0.75))), AuraPainter.mix(tint, 0xFFFFFF, 0.35F), 0xBFE4FF, 0.75);
        }
        wave(s, wet, new double[] {mid[0], base, mid[2]}, 3, c.t);
    }

    // ── Cómo se va ───────────────────────────────────────────────────────────

    private static void drain(Stage s, Cast c, Cast wet, double[] mid, double over, int tint, int foam) {
        double u = span(over, 0, DRAIN), r = c.reach * (1 - 0.93 * smooth(u * 1.15)) * (1 - 0.6 * span(u, 0.86, 1)), high = (1.9 + (c.mine ? -0.5 : 2.9) * smooth(u / 0.7)) * (1 - Math.pow(span(u, 0.72, 1), 1.5)), spin = 1.6 * over + 3.4 * over * over;
        if (u < 1) {
            int around = 32, rows = 8;
            Print print = new Print(List.of("sea_drain", c.beat % FxPainter.WATER_TURN), FxPainter.WATER, FxPainter.WATER, p -> FxPainter.water(p, WATER, c.beat % FxPainter.WATER_TURN, 0.6F));
            for (int k = 0; k < around; k++) for (int j = 0; j < rows; j++) {
                double a = k * 6.2832 / around, b = (k + 1) * 6.2832 / around, v0 = j / (double) rows, v1 = (j + 1) / (double) rows;
                s.glow(new double[][] {bowl(mid, a, v1, r, high, spin), bowl(mid, b, v1, r, high, spin), bowl(mid, b, v0, r, high, spin), bowl(mid, a, v0, r, high, spin)}, print, j % 2 == k % 2 ? 0xFFFFFF : 0xE4F2FF, 0.95);
                s.glow(new double[][] {bowl(mid, a, v1, r * 0.995, high, spin), bowl(mid, b, v1, r * 0.995, high, spin), bowl(mid, b, v0, r * 0.995, high, spin), bowl(mid, a, v0, r * 0.995, high, spin)}, plain(WATER), 0xFFFFFF, 0.35 + 0.25 * v1);
            }
            for (int e = 0; e < 5; e++) for (int i = 0; i < 26; i++) { // los brazos de espuma
                double v0 = 0.05 + 0.95 * i / 26, v1 = 0.05 + 0.95 * (i + 1) / 26, a = e * 1.2566 + 2.4 * Math.log(v0 + 0.06), b = e * 1.2566 + 2.4 * Math.log(v1 + 0.06), w = 0.05 + 0.10 * v0 * (0.6 + 0.4 * Math.sin(i * 2.1 + e));
                double[] p = up(bowl(mid, a, v0, r, high, spin)), q = up(bowl(mid, b, v1, r, high, spin)), n = scaled(norm(cross(sub(q, p), new double[] {0, 1, 0})), w * 2);
                s.glow(new double[][] {add(p, n, 1), add(q, n, 1), add(q, n, -1), add(p, n, -1)}, plain(FOAM), 0xFFFFFF, 0.85);
            }
            for (int k = 0; k < 26; k++) { // el canto, que es lo que se levanta
                double[] p = bowl(mid, k * 6.2832 / 26, 1, r, high, spin);
                s.bone(MODEL, "espuma", mul(move(p), mul(turn(0, k * 2 + spin, 0.2 * Math.sin(k)), scale(PX * (c.mine ? 0.45 : 1) * (0.7 + 0.5 * AuraPainter.rnd(k, 3)) * (0.45 + 0.55 * r / c.reach)))), foam, 0xFFFFFF, 0.3);
            }
            for (int k = 0; k < 22; k++) { // lo que arrastra
                double v = Math.pow(1 - ((over * 0.55 + AuraPainter.rnd(k, 1)) % 1), 0.8);
                double[] p = bowl(mid, k * 2.399 + 2.4 * Math.log(v + 0.06), v, r, high, spin);
                s.bone(MODEL, k % 3 == 0 ? "gota" : "espuma", mul(move(p), mul(turn(0, k + spin * 1.5, 0), scale(PX * (0.9 + 0.6 * AuraPainter.rnd(k, 2)) * (0.4 + 0.6 * v)))), k % 3 == 0 ? tint : foam, 0xFFFFFF, 0.3);
            }
        }
        // El último trago, y la última gota: sube, se queda y cae.
        double gulp = over - DRAIN + 0.05;
        if (gulp > 0) {
            wave(s, wet, mid, 2.6, gulp);
            double go = span(gulp, 0, LAST - DRAIN), y = 4.4 * 4 * go * (1 - go);
            if (go < 1) {
                double long1 = 1 + 0.5 * Math.abs(1 - 2 * go);
                s.bone(MODEL, "gota", mul(move(mid[0], mid[1] + 0.25 + y, mid[2]), mul(turn(0, gulp * 2, 0), scale(PX * 3.0 / long1, PX * 3.0 * long1, PX * 3.0 / long1))), AuraPainter.mix(tint, 0xFFFFFF, 0.35F), 0xBFE4FF, 0.75);
                for (int k = 1; k < 5; k++) { double g = Math.max(0, go - 0.05 * k); s.bone(MODEL, "gota", mul(move(mid[0], mid[1] + 0.2 + 4.4 * 4 * g * (1 - g), mid[2]), scale(PX * (1.7 - 0.3 * k))), AuraPainter.mix(tint, 0xFFFFFF, 0.35F), 0xBFE4FF, 0.75); }
            }
        }
        double end = over - LAST;
        if (end > 0) {
            wave(s, wet, mid, 1.8, end);
            for (int k = 0; k < 10; k++) { double a = k * 0.6283; shard(s, wet, MODEL, "gota", add(mid, new double[] {0, 0.25, 0}, 1), new float[] {(float) (Math.cos(a) * 1.7), 3.2F + k % 3, (float) (Math.sin(a) * 1.7)}, 0.55, (float) end, (float) (1 - span(end, 0.25, 0.6)), tint, 0xFFFFFF); }
        }
    }

    /** Un punto de la superficie del remolino. {@code v}: de 0, en el agujero, a 1, en la orilla. */
    private static double[] bowl(double[] mid, double a, double v, double r, double high, double spin) {
        double turn = a + spin * (0.45 + 0.55 * (1 - v));
        return new double[] {mid[0] + Math.cos(turn) * r * v, mid[1] + 0.06 + high * (0.25 * v + 0.75 * Math.pow(v, 2.6)), mid[2] + Math.sin(turn) * r * v};
    }

    private static double[] up(double[] p) { return new double[] {p[0], p[1] + 0.03, p[2]}; }
}
