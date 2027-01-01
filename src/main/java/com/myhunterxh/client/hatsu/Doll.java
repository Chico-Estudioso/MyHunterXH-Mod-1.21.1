package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.pose.PoseRig;

import java.util.Map;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Un modelo del taller con cuerpo, puesto en un sitio y movido hueso a hueso: cada uno cuelga de otro, como en Blockbench. Un giro positivo en x adelanta un brazo que cuelga; en z, lo echa hacia
 * la derecha del modelo (+x).
 */
final class Doll {

    private final Stage s;
    private final String model;
    private final Map<String, float[]> pivots;
    /** El suelo del modelo: de sus píxeles, con el cero en sus pies, al sitio. */
    final double[] root;
    int tint, shine;
    double glow;

    Doll(Stage s, String model, double[] at, double[] ahead, double roll, double size, int tint, int shine, double glow) {
        this.s = s;
        this.model = model;
        this.tint = tint;
        this.shine = shine;
        this.glow = glow;
        pivots = s.bones(model);
        root = mul(facing(at, ahead, roll), scale(PX * size));
    }

    /** Un hueso que sale del suelo del modelo. */
    double[] set(String bone, double x, double y, double z) { return set(bone, root, null, x, y, z, 1); }

    /** Un hueso que cuelga de otro: {@code from}, lo que devolvió ese. {@code size}: 0 y no se ve. */
    double[] set(String bone, double[] from, String of, double x, double y, double z, double size) {
        float[] p = pivots.get(bone), q = of == null ? new float[3] : pivots.get(of);
        return p == null ? from : put(bone, from, new double[] {p[0] - q[0], p[1] - q[1], p[2] - q[2]}, x, y, z, size);
    }

    /** Un hueso en otro sitio que el suyo: {@code off}, en píxeles desde el pivote del que lo lleva. */
    double[] put(String bone, double[] from, double[] off, double x, double y, double z, double size) {
        double[] m = mul(from, mul(move(off), turn(x, y, z)));
        if (size > 0.01) s.bone(model, bone, size == 1 ? m : mul(m, scale(size)), tint, shine, glow);
        return m;
    }

    /** Un hueso que primero gira sobre sí mismo, {@code roll}, a lo largo de su brazo (+x), y después se echa a un lado, {@code yaw}: el ala que se cierra por delante con las plumas colgando. */
    double[] fold(String bone, double[] from, String of, double yaw, double roll, double size) {
        float[] p = pivots.get(bone), q = pivots.get(of);
        return p == null ? from : put(bone, mul(from, mul(move(p[0] - q[0], p[1] - q[1], p[2] - q[2]), turn(0, yaw, 0))), new double[3], roll, 0, 0, size);
    }

    // ── Alguien con la piel de quien lanza ───────────────────────────────────

    /** De pie, como PoseRig: x, y, z y tres giros de cada pieza. */
    static float[][] stand() { return new float[][] {{0, 0, 0, 0, 0, 0}, {0, 0, 0, 0, 0, 0}, {-5, 2, 0, 0, 0, 0.05F}, {5, 2, 0, 0, 0, -0.05F}, {-1.9F, 12, 0, 0, 0, 0}, {1.9F, 12, 0, 0, 0, 0}}; }

    /** En guardia: las rodillas sueltas, los puños arriba y la respiración. {@code step}: lo que lleva andado, para mover las piernas; {@code go}: cuánto anda, de 0 a 1. */
    static float[][] guard(double time, double step, double go) {
        float[][] p = stand();
        float air = (float) (0.05 * Math.sin(time * 2.4)), leg = (float) (Math.sin(step) * 0.75 * go), set = (float) (1 - go);
        p[1][3] = 0.10F;
        p[0][3] = 0.06F;
        p[2][3] = -1.15F * set - leg + air;
        p[2][4] = -0.35F * set;
        p[3][3] = -0.85F * set + leg - air;
        p[3][4] = 0.45F * set;
        p[4][2] = 1.6F * set;
        p[4][3] = 0.28F * set + leg;
        p[5][2] = -2.2F * set;
        p[5][3] = -0.28F * set - leg;
        return p;
    }

    /** Las seis piezas puestas en un sitio. {@code yaw}: 0 mira a +z. */
    static double[][] person(double[] feet, double yaw, double size, float[][] parts) {
        double[] world = mul(mul(move(feet), turn(0, yaw, 0)), mul(scale(PX * size), mul(move(0, 24, 0), new double[] {1, 0, 0, 0, 0, -1, 0, 0, 0, 0, -1, 0})));
        double[][] out = new double[parts.length][];
        for (int i = 0; i < parts.length; i++) {
            float[] r = PoseRig.matrix(parts[i][3], parts[i][4], parts[i][5]);
            out[i] = mul(mul(world, move(parts[i][0], parts[i][1], parts[i][2])), new double[] {r[0], r[1], r[2], 0, r[3], r[4], r[5], 0, r[6], r[7], r[8], 0});
        }
        return out;
    }

    /** Lo que mide cada pieza, en sus píxeles: la esquina y el tamaño. */
    static final double[][] BOX = {{-4, -8, -4, 8, 8, 8}, {-4, 0, -2, 8, 12, 4}, {-3, -2, -2, 4, 12, 4}, {-1, -2, -2, 4, 12, 4}, {-2, 0, -2, 4, 12, 4}, {-2, 0, -2, 4, 12, 4}};

    /** Un punto de una pieza: {@code u}, de lado a lado; {@code v}, de arriba abajo; {@code w}, de delante atrás; todos de 0 a 1. */
    static double[] spot(double[][] body, int piece, double u, double v, double w) {
        double[] b = BOX[piece];
        return at(body[piece], new double[] {b[0] + b[3] * u, b[1] + b[4] * v, b[2] + b[5] * w});
    }
}
