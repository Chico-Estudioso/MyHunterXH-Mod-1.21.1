package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import static com.myhunterxh.client.hatsu.Pieces.sides;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * La luz maciza de las Maus del Emisor: lo que comparten las cuatro. Roja, con un punto blanco dentro, y siempre a trozos: nunca es una raya entera, son guiones sueltos que corren. Al irse se parte en astillas.
 * Los modelos llevan el material {@code gleam}, entero con luz, y el punto blanco, {@code core}, en huesos que empiezan por {@code rim_}.
 */
final class Gleam {

    private Gleam() {}

    static final String MODEL = "dash";
    /** Lo que miden el guión de punta a punta y de lado, en píxeles. */
    private static final double LONG = 9, WIDE = 3;

    static int tint(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.05F); }
    static int shine(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.14F); }
    static int heart(Cast c) { return AuraPainter.mix(c.rgb, 0xFFFFFF, 0.94F); }

    /** Una pieza. {@code lit}: lo encendida que va, de 0 a 1. */
    static void bone(Stage s, Cast c, String model, String bone, double[] m, double lit) {
        boolean heart = bone.startsWith("rim_");
        s.bone(model, bone, m, heart ? heart(c) : tint(c), heart ? heart(c) : shine(c), heart ? 0.5 + 0.5 * lit : 0.35 + 0.65 * lit);
    }

    /** Un guión, con la punta hacia {@code way}. {@code longs} y {@code wide}: lo que mide, en bloques. */
    static void dash(Stage s, Cast c, double[] at, double[] way, double longs, double wide, double lit) {
        if (longs < 0.02 || wide < 0.008 || c.mine && length(sub(at, s.eye())) < 0.45) return;
        double[] m = mul(facing(at, way, 0), scale(wide / WIDE, wide / WIDE, longs / LONG));
        bone(s, c, MODEL, "dash", m, lit);
        bone(s, c, MODEL, "rim_dash", m, lit);
        halo(s, c, add(at, norm(way), longs * 0.62), add(at, norm(way), -longs * 0.62), wide * 1.5, 0.34 * lit);
    }

    /** La luz que deja alrededor: una lámina de cara a quien mira. */
    static void halo(Stage s, Cast c, double[] a, double[] b, double half, double alpha) {
        double[] n = cross(sub(b, a), sub(s.eye(), a));
        if (alpha <= 0.02 || length(n) < 1e-6) return;
        n = norm(n);
        s.glow(new double[][] {add(a, n, half), add(b, n, half), add(b, n, -half), add(a, n, -half)}, Pieces.plain(shine(c)), 0xFFFFFF, alpha);
    }

    /** Un aro de guiones, cada uno a lo largo del aro. {@code r} y {@code u}: su plano, de un bloque. */
    static void hoop(Stage s, Cast c, double[] mid, double[] r, double[] u, double radius, int many, double longs, double wide, double spin, double lit) {
        for (int k = 0; k < many; k++) {
            double a = 6.2832 * k / many + spin;
            double[] at = add(add(mid, r, Math.cos(a) * radius), u, Math.sin(a) * radius);
            if (length(sub(at, s.eye())) > 1.2) dash(s, c, at, add(scaled(r, -Math.sin(a)), u, Math.cos(a)), longs, wide, lit); // por delante de los ojos no se pinta
        }
    }

    /** Astillas: saltan de {@code at} hacia {@code way} (ceros, en corro), caen y se apagan. {@code size}: 1 son algo más de una décima de bloque. */
    static void bits(Stage s, Cast c, double[] at, double[] way, int many, double fast, double size, int key, double ago) {
        double live = 0.42;
        if (ago < 0 || ago > live) return;
        for (int k = 0; k < many; k++) {
            int own = c.seed + key * 31 + k * 7;
            double a = 6.2832 * (k + AuraPainter.rnd(own, 1)) / many, v = fast * (0.55 + 0.7 * AuraPainter.rnd(own, 2)), up = fast * (0.3 + 0.6 * AuraPainter.rnd(own, 3)), u = ago / live;
            double[] p = add(add(at, new double[] {Math.cos(a), 0, Math.sin(a)}, v * ago), way, fast * ago);
            p[1] = Math.max(s.floor(p[0], p[2]) + 0.03, p[1] + up * ago - 8 * ago * ago);
            bone(s, c, MODEL, "bit", mul(move(p), mul(turn(own + 15 * ago, own * 2 + 9 * ago, 0), scale(size * PX * (0.7 + 0.7 * AuraPainter.rnd(own, 4)) * (1 - u * u)))), 1 - u * 0.4);
        }
    }

    // ── Lo que vuela ─────────────────────────────────────────────────────────

    /** @param at dónde va @param way hacia dónde @param bounced los segundos desde que botó, o -1 @param done los segundos desde que se paró, o -1 */
    record Flight(double[] at, double[] way, double bounced, double done) {}

    /** El mismo vuelo que lleva en el servidor ({@code MauBolt}): sale de los ojos, cae un poco más cada tick y bota esas veces. {@code speed}: bloques por tick. */
    static Flight fly(Stage s, Cast c, double speed, double falls, int bounces, double range) {
        double[] look = norm(c.aim), at = add(new double[] {0, 1.62, 0}, look, 0.4), going = scaled(look, speed), last = at;
        double time = c.t * 20, left = range, bounced = -1;
        for (int k = 0; ; k++) {
            double far = Math.min(left, length(going)), part = Math.min(1, time - k);
            double[] to = add(at, norm(going), far), stop = s.stop(at, to), up = null;
            double ground = s.floor(to[0], to[2]);
            if (to[1] < ground && going[1] < 0 && at[1] >= ground - 0.3) {
                stop = lerp(at, to, clamp((at[1] - ground) / Math.max(0.001, at[1] - to[1])));
                up = new double[] {0, 1, 0};
            } else if (length(sub(stop, to)) > 0.001) up = face(s, at, stop, norm(going));
            if (part < 1) {
                double went = length(sub(stop, at)), now = Math.min(far * part, went);
                return new Flight(add(at, norm(going), now), norm(going), bounced, -1);
            }
            left -= length(sub(stop, at));
            last = at;
            at = stop;
            if (up != null) {
                if (bounces-- <= 0) return new Flight(at, norm(sub(at, last)), bounced, (time - k - 1) / 20);
                bounced = (time - k - 1) / 20;
                at = add(at, up, 0.05);
                going = scaled(add(going, up, -2 * dot(going, up)), 0.45);
            }
            if (left <= 0.05 || k > 120) return new Flight(at, norm(going), bounced, (time - k - 1) / 20);
            going = add(going, new double[] {0, -falls, 0}, 1);
        }
    }

    private static double dot(double[] a, double[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }

    /** Hacia dónde mira el bloque en el que ha dado: lo dicen otros dos puntos de la misma cara. */
    private static double[] face(Stage s, double[] from, double[] hit, double[] way) {
        double[][] xy = sides(way);
        double far = length(sub(hit, from)) + 0.3;
        double[][] near = new double[2][];
        for (int k = 0; k < 2; k++) {
            double[] a = add(from, xy[k], 0.04);
            near[k] = sub(s.stop(a, add(a, way, far)), hit);
        }
        double[] n = cross(near[0], near[1]);
        if (length(n) < 1e-7) return scaled(way, -1);
        n = norm(n);
        return dot(n, way) > 0 ? scaled(n, -1) : n;
    }
}
