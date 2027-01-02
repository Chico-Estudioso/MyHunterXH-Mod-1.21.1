package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.pose.PoseRig;

/** Cuentas de puntos y giros. Un punto son tres números; una matriz, doce, por filas: las tres columnas del giro y la del sitio. Sin clases de Minecraft. */
public final class Space {

    private Space() {}

    /** Un píxel de modelo, en bloques: lo que mide en el cuerpo de un jugador. */
    public static final double PX = 0.9375 / 16;

    /** Al revés que {@link #at}: de un punto de fuera a sus medidas dentro de {@code g}, que solo gira y mueve (la rejilla de los bloques). */
    public static double[] into(double[] g, double[] p) { double[] d = {p[0] - g[3], p[1] - g[7], p[2] - g[11]}; return new double[] {g[0] * d[0] + g[4] * d[1] + g[8] * d[2], g[1] * d[0] + g[5] * d[1] + g[9] * d[2], g[2] * d[0] + g[6] * d[1] + g[10] * d[2]}; }
    public static double[] sub(double[] a, double[] b) { return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]}; }
    public static double[] add(double[] a, double[] b, double k) { return new double[] {a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k}; }
    public static double[] lerp(double[] a, double[] b, double t) { return add(a, sub(b, a), t); }
    public static double[] scaled(double[] v, double k) { return new double[] {v[0] * k, v[1] * k, v[2] * k}; }
    public static double dot(double[] a, double[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
    public static double length(double[] a) { return Math.sqrt(dot(a, a)); }
    public static double[] cross(double[] a, double[] b) { return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]}; }
    public static double[] norm(double[] a) { double l = Math.sqrt(dot(a, a)); return l == 0 ? a : new double[] {a[0] / l, a[1] / l, a[2] / l}; }

    public static double[] move(double x, double y, double z) { return new double[] {1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z}; }
    public static double[] move(double[] at) { return move(at[0], at[1], at[2]); }
    public static double[] scale(double k) { return scale(k, k, k); }
    public static double[] scale(double x, double y, double z) { return new double[] {x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0}; }
    /** Primero alrededor de x, luego de y y luego de z. */
    public static double[] turn(double x, double y, double z) {
        float[] r = PoseRig.matrix((float) x, (float) y, (float) z);
        return new double[] {r[0], r[1], r[2], 0, r[3], r[4], r[5], 0, r[6], r[7], r[8], 0};
    }

    /** Primero {@code b} y después {@code a}. */
    public static double[] mul(double[] a, double[] b) {
        double[] o = new double[12];
        for (int r = 0; r < 3; r++) for (int c = 0; c < 4; c++) o[r * 4 + c] = a[r * 4] * b[c] + a[r * 4 + 1] * b[4 + c] + a[r * 4 + 2] * b[8 + c] + (c == 3 ? a[r * 4 + 3] : 0);
        return o;
    }
    /** Un punto, ya colocado. */
    public static double[] at(double[] m, double[] p) { return new double[] {m[0] * p[0] + m[1] * p[1] + m[2] * p[2] + m[3], m[4] * p[0] + m[5] * p[1] + m[6] * p[2] + m[7], m[8] * p[0] + m[9] * p[1] + m[10] * p[2] + m[11]}; }
    /** Una dirección: gira, pero no se mueve de sitio. */
    public static double[] way(double[] m, double[] p) { return new double[] {m[0] * p[0] + m[1] * p[1] + m[2] * p[2], m[4] * p[0] + m[5] * p[1] + m[6] * p[2], m[8] * p[0] + m[9] * p[1] + m[10] * p[2]}; }

    /** Los ejes de un modelo del taller, que mira a -z: su derecha, lo de arriba y lo de detrás. */
    public static double[] axes(double[] right, double[] up, double[] ahead, double[] at) {
        return new double[] {right[0], up[0], -ahead[0], at[0], right[1], up[1], -ahead[1], at[1], right[2], up[2], -ahead[2], at[2]};
    }

    /** Un modelo puesto en un sitio, mirando hacia {@code ahead} y ladeado {@code roll}. */
    public static double[] facing(double[] at, double[] ahead, double roll) {
        ahead = norm(ahead);
        double[] x = norm(cross(ahead, Math.abs(ahead[1]) > 0.98 ? new double[] {1, 0, 0} : new double[] {0, 1, 0})), y = cross(x, ahead);
        double c = Math.cos(roll), s = Math.sin(roll);
        return axes(add(scaled(x, c), y, s), add(scaled(y, c), x, -s), ahead, at);
    }

    /** Un trozo de algo que da vueltas: corre hacia {@code ahead} y lo que en el modelo cae en +x mira hacia {@code out}. */
    public static double[] rim(double[] at, double[] out, double[] ahead) { return axes(out, cross(out, ahead), ahead, at); }

    public static double clamp(double t) { return Math.max(0, Math.min(1, t)); }
    /** De 0 a 1 sin tirones. */
    public static double smooth(double t) { t = clamp(t); return t * t * (3 - 2 * t); }
    /** De 0 a 1 pasándose un poco: para lo que encaja de golpe. */
    public static double snap(double t) { double u = clamp(t) - 1; return 1 + 2.7 * u * u * u + 1.7 * u * u; }
    /** Cuánto lleva de {@code from} a {@code to}, de 0 a 1. */
    public static double span(double t, double from, double to) { return clamp((t - from) / (to - from)); }
}
