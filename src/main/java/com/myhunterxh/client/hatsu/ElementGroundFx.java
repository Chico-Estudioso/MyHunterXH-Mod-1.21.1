package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Essence.*;
import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/** Terreno elemental (Mau): una baldosa de ocho lados de lo suyo, con el borde levantado. Sube del suelo, trabaja por dentro cada medio segundo, que es cuando muerde, y se hunde. {@code mode}: qué elemento. {@code struck}: el centro. */
public final class ElementGroundFx extends HatsuFx {

    /** Lo que tarda en subir y en hundirse, y cada cuánto muerde: diez tics, desde el primero. */
    private static final double RISE = 0.32, SINK = 0.40, WORK = 0.5, FIRST = 0.05;
    /** Cuántas piezas lleva el borde de cada uno, y lo grandes que son. */
    private static final int[] MANY = {28, 24, 24, 20, 16, 14, 24};
    private static final double[] BIG = {0.40, 0.56, 0.36, 0.62, 0.46, 0.80, 0.46};

    @Override public double ends(Cast c) { return c.lasts + SINK; }
    @Override public boolean owns() { return true; }
    @Override public boolean stays() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.4; }
    @Override public double shock(Cast c) { return (which(c) == EARTH ? 0.25 : 0.12) * Math.max(0, 1 - c.t / 0.3); }
    @Override public List<Cue> cues() { return CUES; }
    @Override public boolean sounds(Cue cue, int mode) { return Essence.sounds(CUES, cue, mode); }

    private static final List<Cue> CUES = List.copyOf(Essence.cues(When.LOOSE, 0, 1, 0.8F, 0.9F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0, c.focus(1, 0.16 * Math.max(0, 1 - c.t / 0.25))); }

    /** Lo que hay del centro al borde hacia ese lado, si llegar a una esquina es 1. */
    private static double side(double a) { double b = Math.floorMod((int) Math.floor(a / 0.7854), 8) * 0.7854 + 0.3927; return Math.cos(0.3927) / Math.cos(Math.IEEEremainder(a - b, 6.2832)); }

    private static double[] on(Stage s, double[] mid, double a, double r) {
        double x = mid[0] + Math.cos(a) * r, z = mid[2] + Math.sin(a) * r, y = s.floor(x, z);
        return new double[] {x, Math.abs(y - mid[1]) > 1.5 ? mid[1] : y, z};
    }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c) || c.struck == null) return;
        Kind k = of(c);
        double t = c.t, over = t - c.lasts, sunk = over > 0 ? smooth(over / SINK) : 0, lag = (t - FIRST) % WORK, beat = t < FIRST ? 0 : Math.exp(-lag * 9);
        double[] mid = c.struck;
        int step = (int) Math.round(12 * smooth(span(t, 0, RISE)) * (1 - sunk));
        if (step > 0) s.decal(tile(k.is(), c.reach, step, c.beat / 2 % 8), mid[0], mid[2], 0.96);
        double from = Math.atan2(-mid[2], -mid[0]);
        int many = MANY[k.is()];
        for (int i = 0; i < many; i++) { // el borde: sale por el lado de quien lo lanza y da la vuelta
            double a = 6.2832 * (i + 0.5) / many + (k.is() == WIND ? t * 1.9 : 0), late = 0.16 * Math.abs(Math.IEEEremainder(a - from, 6.2832)) / Math.PI, up = snap(span(t, late, late + 0.16)) * (1 - sunk);
            if (up <= 0.02) continue;
            rim(s, c, k, on(s, mid, a, (c.reach - 0.14) * side(a)), a, i, up, beat, lag);
        }
        int turn = (int) Math.floor((t - FIRST) / WORK);
        for (int n = Math.max(0, turn - 1); n <= turn; n++) for (int i = 0; i < 5; i++) { // por dentro: cinco brotes en cada mordisco
            double ago = t - FIRST - WORK * n - 0.03 * i;
            if (ago < 0 || FIRST + WORK * n > c.lasts - 0.2) continue;
            int key = c.seed + n * 17 + i;
            double a = i * 1.2566 + n * 0.9 + 0.5 * AuraPainter.rnd(key, 1), r = (c.reach - 0.9) * (i == 0 ? 0.25 : 0.55 + 0.42 * AuraPainter.rnd(key, 2)) * side(a);
            pop(s, k, on(s, mid, a, r), a, key, ago, 1.5);
        }
        if (k.is() == BOLT && lag < 0.28 && over < 0) for (int n = 0; n < 3; n++) { // salta de un lado al otro
            double a = turn * 1.1 + n * 2.0944;
            bolt(s, k.dyed(), add(on(s, mid, a, c.reach * 0.9), new double[] {0, 0.25, 0}, 1), add(on(s, mid, a + 2.4, c.reach * 0.9), new double[] {0, 0.25, 0}, 1), 0.30, turn * 7 + n, (float) (1 - lag / 0.28));
        }
        if (t < 0.5) ring(s, mid, 12, c.reach * 0.9, 0.5, 0.35, k.is() == EARTH ? 0xA08A6C : k.is() == FIRE ? 0x4A3A34 : 0xC8C4BC, 5, t / 0.5);
    }

    /** Una pieza del borde, echada hacia fuera. */
    private static void rim(Stage s, Cast c, Kind k, double[] at, double a, int i, double up, double beat, double lag) {
        double t = c.t, big = BIG[k.is()], wave = Math.sin(t * 4 - i * 0.9);
        double[] out = out(a);
        switch (k.is()) {
            case FIRE -> {
                if (i % 2 == 0) flame(s, k.dyed(), add(at, out, -0.12), 0.24, 0.95 * up * (1 + 0.3 * beat), i, (float) Math.min(1, up));
                piece(s, k, mul(mul(facing(at, out, 0), turn(-0.22, 0, 0.18 * Math.sin(t * 19 + i * 2))), scale(PX * big, PX * big * up * (0.85 + 0.25 * ((i * 5) % 3) / 2.0 + 0.16 * Math.sin(t * 25 + i * 1.7) + 0.35 * beat), PX * big)), i);
            }
            case WATER -> piece(s, k, mul(facing(at, out, 0), scale(PX * big, PX * big * up * (0.72 + 0.14 * wave + 0.25 * beat), PX * big)));
            case ICE -> piece(s, k, mul(mul(facing(at, out, 0), turn(-0.20, 0, 0)), scale(PX * big * 1.05, PX * big * up * (i % 2 == 0 ? 1 : 0.72), PX * big * 1.3)));
            case POISON -> piece(s, k, mul(facing(at, out, 0), scale(PX * big * 1.25 * (1 - 0.10 * wave), PX * big * up * (1.1 + 0.18 * wave + 0.3 * beat), PX * big * 0.62)));
            case BOLT -> { // tumbado a lo largo del borde, a parpadeos
                if (((int) (t * 16) + i * 3) % 7 == 0 && beat < 0.5) return;
                double[] way = {-Math.sin(a), 0, Math.cos(a)};
                piece(s, k, mul(axes(out, way, new double[] {0, 1, 0}, add(add(at, way, -0.62), new double[] {0, 0.20 * up, 0}, 1)), mul(turn(0, 0.5 * Math.sin((int) (t * 16) + i), 0), scale(PX * big * up))));
            }
            case WIND -> piece(s, k, mul(facing(add(at, new double[] {0, (0.16 + 0.24 * (i % 2)) * up + 0.05 * wave, 0}, 1), scaled(out, -1), 0.20), scale(PX * big * up, PX * big, PX * big)));
            default -> piece(s, k, mul(mul(facing(add(at, new double[] {0, -0.9 * (1 - up) + 0.10 * beat * (i % 3 == 0 ? 1 : 0) - 0.22, 0}, 1), out, 0), turn(-0.30, 0.25 * Math.sin(i * 2), 0.10 * Math.sin(i * 3))), scale(PX * big * 1.25, PX * big * (i % 2 == 0 ? 1 : 0.8), PX * big)));
        }
    }

    /** La baldosa por dentro: una banda por el canto, una ranura y lo suyo, que se mueve. {@code open}: lo abierta que está, de 0 a 12. */
    private static Print tile(int is, double reach, int open, int roll) {
        int n = (int) Math.round(reach * 2 * 16);
        return new Print(List.of("element_tile", is, n, open, roll), n, n, p -> {
            double spin = roll / 8.0 * 6.2832;
            for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
                double u = (x + 0.5 - n / 2.0) / 16, v = (y + 0.5 - n / 2.0) / 16, d = Math.max(Math.max(Math.abs(u), Math.abs(v)), (Math.abs(u) + Math.abs(v)) * 0.7654 / 1.0824) / reach;
                if (d > open / 12.0) continue;
                p[y * n + x] = d > 0.95 ? BAND[is] : d > 0.90 ? GROOVE[is] : inside(is, u, v, Math.hypot(u, v), Math.atan2(v, u), spin);
            }
        });
    }

    private static final int[] BAND = {0xFFFF9A30, 0xFFBFE2FF, 0xFFFFFFFF, 0xFFB6F03A, 0xFFFFE24A, 0xE0DFFFEA, 0xFFB08A5E}, GROOVE = {0xFF3A1408, 0xFF123E86, 0xFF6FB6DE, 0xFF2A0C46, 0xFF2A2250, 0x705E9C78, 0xFF4A321C};

    private static int inside(int is, double u, double v, double r, double a, double spin) {
        switch (is) {
            case FIRE -> { // brasas: placas negras con la lumbre por las juntas
                double e = edges(u, v, 0.95), hot = 0.5 + 0.5 * Math.sin(u * 2.3 + v * 1.7 + spin);
                return e < 0.06 + 0.05 * hot ? 0xFFFFD76A : e < 0.13 + 0.06 * hot ? 0xFFFF7A1E : e < 0.20 ? 0xFF9A2C0E : ((int) Math.floor(u * 8) * 7 + (int) Math.floor(v * 8) * 13) % 5 == 0 ? 0xFF3E2620 : 0xFF2C1A16;
            }
            case WATER -> { // ondas que salen del centro
                double w = Math.sin(r * 6.2832 - spin + 0.5 * Math.sin(a * 3));
                return w > 0.86 ? 0xFFD8F0FF : w > 0.45 ? 0xE85AAEFF : w > -0.5 ? 0xE02E7EE8 : 0xE01F5FC4;
            }
            case ICE -> { // espejo partido en planos, con un brillo que lo recorre
                double e = edges(u, v, 1.35), g = Math.sin((u + v) * 1.6 - spin);
                return e < 0.045 ? 0xFFFFFFFF : e < 0.09 ? 0xFF7CC4E8 : g > 0.93 ? 0xFFFFFFFF : cell(u, v, 1.35) % 3 == 0 ? 0xE6A6DCF4 : cell(u, v, 1.35) % 3 == 1 ? 0xE6BFE9FA : 0xE694CFEC;
            }
            case POISON -> {
                double o = Math.sin(u * 2.6 + Math.sin(v * 1.9 + spin)) + Math.sin(v * 3.1 - u * 1.4 + Math.sin(spin));
                return o > 1.35 ? 0xFFA6E030 : o > 1.1 ? 0xFF7C38B4 : o > 0.1 ? 0xFF552080 : 0xFF38125A;
            }
            case BOLT -> { // un suelo cargado: las juntas en zigzag, y el chispazo que las recorre
                double z = Math.abs(((v + 0.28 * Math.abs(((u * 1.4) % 1 + 1) % 1 - 0.5) * 4) % 1.1 + 1.1) % 1.1 - 0.55), run = Math.sin(u * 2.2 - spin + Math.floor(v / 1.1) * 2);
                return z < 0.05 ? (run > 0.2 ? 0xFFFFFFFF : 0xFFFFD83A) : z < 0.11 ? 0xFFB08A1E : z > 0.45 ? 0xF0382E66 : 0xF02C2454;
            }
            case WIND -> { // una espiral de aire, que deja ver el suelo
                double w = Math.sin(a * 3 + r * 2.6 - spin);
                return w > 0.90 ? 0xF0FFFFFF : w > 0.55 ? 0xC0CFF8DC : w > 0.1 ? 0x78A8E4BE : 0x3C88C8A0;
            }
            default -> { // losas encajadas
                double e = edges(u, v, 1.05);
                int one = cell(u, v, 1.05), grain = ((int) Math.floor(u * 8) * 5 + (int) Math.floor(v * 8) * 11 + one) % 7;
                return e < 0.06 ? 0xFF3A2614 : e < 0.12 ? 0xFF6A4A2C : grain == 0 ? 0xFFB8946A : one % 3 == 0 ? 0xFF9A744A : one % 3 == 1 ? 0xFF8C6840 : 0xFFA68054;
            }
        }
    }

    /** El centro del trozo que cae más cerca, en un suelo partido en trozos de ese tamaño, y lo que falta hasta la junta. */
    private static double[] shards(double u, double v, double size) {
        int i = (int) Math.floor(u / size), j = (int) Math.floor(v / size);
        double best = 9, next = 9, who = 0;
        for (int x = i - 1; x <= i + 1; x++) for (int y = j - 1; y <= j + 1; y++) {
            int key = x * 31 + y * 57 + 400;
            double d = Math.hypot(u / size - x - 0.15 - 0.7 * AuraPainter.rnd(key, 1), v / size - y - 0.15 - 0.7 * AuraPainter.rnd(key, 2));
            if (d < best) { next = best; best = d; who = key; } else if (d < next) next = d;
        }
        return new double[] {who, (next - best) * size * 0.5};
    }

    private static double edges(double u, double v, double size) { return shards(u, v, size)[1]; }
    private static int cell(double u, double v, double size) { return Math.floorMod((int) shards(u, v, size)[0], 12); }
}
