package com.myhunterxh.robe;

/**
 * Las dos piezas de la túnica que no son cajas pegadas a un hueso: la falda y el cuello alto. La falda es una sola tela alrededor de las dos piernas, no dos perneras: nace en el borde del torso, la empuja la pierna
 * que se adelanta y la otra parte cuelga y se queda atrás al andar. El cuello sale del torso y rodea la cabeza, mire adonde mire. Solo
 * números, en píxeles del modelo (+y hacia abajo, −z delante).
 */
public final class RobeCloth {

    /** Doce tiras de cuatro píxeles del dibujo: costado derecho, delante, costado izquierdo y espalda. Cada columna es donde empieza la suya. */
    public static final int COLUMNS = 12, ROWS = 5;
    public static final float LENGTH = 11;

    /** Lo que se separa del cuerpo a los lados y por delante, y cuánto más ancha es abajo. */
    private static final float WIDE = 4.6F, DEEP = 2.62F, FLARE_X = 0.08F, FLARE_Z = 0.2F;
    private static final float WAIST = 12, LEG = 1.9F, FLOOR = 23.9F;
    /** Lo que puede entrar la tela hacia la pierna por el costado, en radianes; en cuántos píxeles pasa de colgar a apoyarse, y lo que más la levanta el aire. */
    private static final float INWARD = 0.04F, SETTLE = 0.6F, MOST = 0.6F;
    private static final float[] SIDE = {-1, -1, -1, -0.5F, 0, 0.5F, 1, 1, 1, 0.5F, 0, -0.5F}; // −1 la derecha de quien la lleva
    private static final float[] FRONT = {1, 0, -1, -1, -1, -1, -1, 0, 1, 1, 1, 1};            // −1 delante

    private RobeCloth() {}

    /** Un hueso ya movido: dónde está su eje y su giro, por filas. */
    public record Joint(float x, float y, float z, float[] turn) {

        public float[] at(float px, float py, float pz) {
            return new float[] {x + turn[0] * px + turn[1] * py + turn[2] * pz, y + turn[3] * px + turn[4] * py + turn[5] * pz,
                    z + turn[6] * px + turn[7] * py + turn[8] * pz};
        }
    }

    /** Lo que la mueve el aire, en radianes: hacia atrás, hacia la izquierda de quien la lleva y hacia fuera por todos lados. */
    public record Wind(float back, float side, float open) {
        public static final Wind NONE = new Wind(0, 0, 0);
    }

    // ── El cuello ─────────────────────────────────────────────────────────────

    /** Media cara por columna, en el mismo orden que la falda. */
    public static final int COLLAR_COLUMNS = 8;
    private static final float[] COLLAR_SIDE = {-1, -1, -1, 0, 1, 1, 1, 0}, COLLAR_FRONT = {1, 0, -1, -1, -1, 0, 1, 1};
    /** Lo que se separa de la cabeza arriba y abajo: por fuera de la capucha y del casco. Y a qué altura queda cada borde. */
    private static final float RIM = 5.5F, FOOT = 5.15F, RIM_Y = -2.6F, FOOT_Y = 0.9F, NECK_Y = 1.2F;

    /**
     * El cuello alto, de arriba abajo: el borde, el pie y dónde se cose al torso. Los dos primeros giran con la cabeza, porque una cabeza
     * cuadrada dentro de un cuello cuadrado y quieto saca las esquinas en cuanto mira a un lado; el último se queda en los hombros.
     */
    public static float[][][] collar(Joint body, Joint head) {
        float[][][] out = new float[3][COLLAR_COLUMNS][];
        for (int c = 0; c < COLLAR_COLUMNS; c++) {
            float side = COLLAR_SIDE[c], front = COLLAR_FRONT[c];
            out[0][c] = head.at(side * RIM, RIM_Y, front * RIM);
            out[1][c] = head.at(side * FOOT, FOOT_Y, front * FOOT);
            // En los hombros, lo que le quede debajo: si cada punto bajara siempre al mismo sitio, con la cabeza girada la tela se retorcería.
            float dx = out[1][c][0] - body.x, dy = out[1][c][1] - body.y, dz = out[1][c][2] - body.z;
            float x = body.turn[0] * dx + body.turn[3] * dy + body.turn[6] * dz, z = body.turn[2] * dx + body.turn[5] * dy + body.turn[8] * dz;
            float k = Math.min(WIDE / Math.max(Math.abs(x), 1.0E-3F), DEEP / Math.max(Math.abs(z), 1.0E-3F));
            out[2][c] = body.at(x * k, NECK_Y, z * k);
        }
        return out;
    }

    // ── La falda ──────────────────────────────────────────────────────────────

    /** Los puntos de la tela: {@code [fila][columna]} con su x, y, z. La fila 0 es la cintura. */
    public static float[][][] hang(Joint body, Joint right, Joint left, Wind wind) {
        // La cadera: hacia dónde miran las piernas, sin contar cuánto se han balanceado. Lo que cuelga, cuelga recto hacia abajo.
        float[] x = unit(new float[] {right.turn[0] + left.turn[0], right.turn[3] + left.turn[3], right.turn[6] + left.turn[6]});
        float[] y = unit(new float[] {-x[1] * x[0], 1 - x[1] * x[1], -x[1] * x[2]});
        float[] z = {x[1] * y[2] - x[2] * y[1], x[2] * y[0] - x[0] * y[2], x[0] * y[1] - x[1] * y[0]};

        float[] middle = {(right.x + left.x) / 2, (right.y + left.y) / 2, (right.z + left.z) / 2};

        float[][][] out = new float[ROWS + 1][COLUMNS][];
        for (int c = 0; c < COLUMNS; c++) {
            if (FRONT[c] == 0) continue; // el centro del costado sale de sus dos esquinas
            float side = SIDE[c], front = FRONT[c], rx = side * WIDE, rz = front * DEEP;
            // Nace del borde del torso o, si el cuerpo se dobla y las piernas quedan por fuera, de la cadera.
            float[] top = body.at(rx, WAIST, rz), hip = new float[3];
            for (int i = 0; i < 3; i++) hip[i] = middle[i] + x[i] * rx + z[i] * rz;
            float ahead = settle(((hip[0] - top[0]) * z[0] + (hip[1] - top[1]) * z[1] + (hip[2] - top[2]) * z[2]) * front);
            for (int i = 0; i < 3; i++) top[i] += (hip[i] - top[i]) * ahead;
            float out0 = wind.side * side > 0 ? wind.side * (0.5F + 0.5F * Math.abs(side))
                    : wind.side * 0.5F * (1 - Math.abs(side)) + Math.clamp(wind.side, -INWARD, INWARD) * Math.abs(side);
            float pitch = Math.clamp(wind.back + wind.open * front, -MOST, MOST), roll = out0 + wind.open * side;
            float[][] free = new float[ROWS + 1][];
            float dx = 0, dy = 0, dz = 0;
            for (int r = 0; r <= ROWS; r++) {
                float t = r / (float) ROWS, fx = dx + rx * FLARE_X * t, fz = dz + rz * FLARE_Z * t;
                free[r] = new float[] {top[0] + x[0] * fx + y[0] * dy + z[0] * fz, top[1] + x[1] * fx + y[1] * dy + z[1] * fz,
                        top[2] + x[2] * fx + y[2] * dy + z[2] * fz};
                float bend = 0.55F + 0.9F * (r + 0.5F) / ROWS, step = LENGTH / ROWS; // abajo se levanta más que arriba
                dx += step * (float) Math.sin(roll * bend);
                dz += step * (float) Math.sin(pitch * bend);
                dy += step * (float) (Math.cos(pitch * bend) * Math.cos(roll * bend));
            }
            // Cada pierna se lleva por delante la tela de su lado, y tira de la del otro cada vez menos. Si empujan las dos, manda la que más.
            float byRight = push(right, -LEG, free, rx, rz, side, front), byLeft = push(left, LEG, free, rx, rz, side, front);
            float r = (side <= 0 ? 1 : 1 - side) * settle(byRight), l = (side >= 0 ? 1 : 1 + side) * settle(byLeft), most = Math.max(r, l);
            r *= (float) Math.pow(byRight, 4);
            l *= (float) Math.pow(byLeft, 4);
            for (int row = 0; row <= ROWS; row++) {
                float[] p = free[row];
                if (r + l > 0) {
                    float[] a = on(right, -LEG, rx, rz, row), b = on(left, LEG, rx, rz, row);
                    for (int i = 0; i < 3; i++) p[i] += (r * (a[i] - p[i]) + l * (b[i] - p[i])) / (r + l) * most;
                }
                p[1] = Math.min(p[1], FLOOR);
                out[row][c] = p;
            }
        }
        for (float[][] row : out) {
            row[1] = between(row[0], row[2]);
            row[7] = between(row[6], row[8]);
        }
        return out;
    }

    /** Ese punto de la tela si fuera pegado a la pierna. */
    private static float[] on(Joint leg, float pivot, float rx, float rz, int row) {
        float t = row / (float) ROWS;
        return leg.at(rx * (1 + FLARE_X * t) - pivot, LENGTH * t, rz * (1 + FLARE_Z * t));
    }

    /** Cuántos píxeles sobresale esa pierna, donde más, de una tira que cuelga así. Cero si no la toca. */
    private static float push(Joint leg, float pivot, float[][] free, float rx, float rz, float side, float front) {
        float[] m = leg.turn;
        float out = 0;
        for (int row = 1; row <= ROWS; row++) {
            float[] p = on(leg, pivot, rx, rz, row);
            float dx = p[0] - free[row][0], dy = p[1] - free[row][1], dz = p[2] - free[row][2];
            out = Math.max(out, (dx * m[2] + dy * m[5] + dz * m[8]) * front);
            if (Math.abs(side) == 1) out = Math.max(out, (dx * m[0] + dy * m[3] + dz * m[6]) * side);
        }
        return out;
    }

    /** De 0 a 1 sin tirones: a partir de {@link #SETTLE} píxeles, apoyada del todo. */
    private static float settle(float pixels) {
        float k = Math.clamp(pixels / SETTLE, 0, 1);
        return k * k * (3 - 2 * k);
    }

    private static float[] between(float[] a, float[] b) { return new float[] {(a[0] + b[0]) / 2, (a[1] + b[1]) / 2, (a[2] + b[2]) / 2}; }

    private static float[] unit(float[] v) {
        float n = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return n < 1.0E-4F ? new float[] {1, 0, 0} : new float[] {v[0] / n, v[1] / n, v[2] / n};
    }
}
