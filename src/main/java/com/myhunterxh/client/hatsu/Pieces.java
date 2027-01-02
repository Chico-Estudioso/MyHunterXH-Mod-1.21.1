package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

import java.util.List;

import static com.myhunterxh.client.hatsu.Space.*;

/**
 * Las piezas que comparten los Hatsus, ya puestas en su sitio: fogonazo, estela, grietas, polvo, trozos, onda, cráter, cadena y rayo. Los dibujos los pinta {@link FxPainter}.
 * Comparten la pieza, nunca la silueta: cada Hatsu pone su tamaño, su ritmo y lo que lleva encima. Si se cambia una, {@code dibujar.py iguales} dice a cuáles les toca.
 */
public final class Pieces {

    private Pieces() {}

    public static final float GRAVITY = 22.0F;

    /** A saltos: así lo pintado cambia de golpe, como el aura, y el mismo dibujo vale para muchos. */
    static float notch(double v, int parts) { return Math.round(v * parts) / (float) parts; }

    // ── Luz ──────────────────────────────────────────────────────────────────

    /** El fogonazo de un golpe, de cara a quien mira y {@code near} bloques por delante de lo golpeado. {@code ago}: segundos desde el golpe. */
    public static void flash(Stage s, Cast c, double[] at, double size, double near, int key, double ago) {
        int age = (int) Math.floor(ago * AuraPainter.BEATS), seed = c.seed + key;
        if (age < 0 || age > 3) return;
        s.sprite(add(at, norm(sub(s.eye(), at)), near), size, size, new Print(List.of("star", c.rgb, seed, age), FxPainter.STAR, FxPainter.STAR, p -> FxPainter.star(p, c.rgb, seed, age)), 0xFFFFFF, 1);
    }

    /** La estela de lo que sale disparado. {@code half}: su medio alto; {@code left}: de 1, recién salida, a 0. */
    public static void trail(Stage s, Cast c, double[] from, double[] to, double half, float much) {
        float left = notch(much, 8);
        ribbon(s, from, to, half, new Print(List.of("trail", c.rgb, c.seed, c.beat, left), FxPainter.TRAIL, FxPainter.TRAIL_HIGH, p -> FxPainter.trail(p, c.rgb, c.seed, c.beat, left)), 1);
    }

    /** Un rayo quebrado de un punto a otro, que cambia en cada salto. {@code key}: con otro número, otro rayo. */
    public static void bolt(Stage s, Cast c, double[] from, double[] to, double half, int key, float strong) {
        int seed = c.seed * 31 + key;
        ribbon(s, from, to, half, new Print(List.of("bolt", c.rgb, seed, c.beat, strong), FxPainter.BOLT, FxPainter.BOLT_HIGH, p -> FxPainter.bolt(p, c.rgb, seed, c.beat, strong)), 1);
    }

    /** Un dibujo tendido entre dos puntos, girado hacia quien mira. */
    public static void ribbon(Stage s, double[] from, double[] to, double half, Print print, double alpha) {
        double[] along = sub(to, from), mid = lerp(from, to, 0.5), high = norm(cross(sub(s.eye(), mid), along));
        if (high[1] < 0) high = new double[] {-high[0], -high[1], -high[2]};
        s.glow(new double[][] {add(from, high, half), add(to, high, half), add(to, high, -half), add(from, high, -half)}, print, 0xFFFFFF, alpha);
    }

    /** Una lucecita que sube: lo que queda cuando algo de aura se deshace. */
    public static void fleck(Stage s, Cast c, double[] at, double high, float much) {
        if (much <= 0) return;
        float left = Math.max(1, Math.round(much * 8)) / 8.0F;
        s.sprite(at, high * 0.3, high * 0.5, new Print(List.of("fleck", c.rgb, left), 3, 5, p -> { for (int i = 0; i < 15; i++) p[i] = FxPainter.fleck(i % 3, i / 3, c.rgb, left); }), 0xFFFFFF, 1);
    }

    /** Un puñado de lucecitas alrededor de algo que se deshace. {@code left}: lo que le queda, de 1 a 0. */
    public static void flecks(Stage s, Cast c, double[] at, int many, int key, float left, float speed) {
        for (int n = 0; n < many; n++) {
            float r = AuraPainter.rnd(key + n, 21), up = (1 - left) * (0.5F + 0.9F * r);
            fleck(s, c, new double[] {at[0] + 0.5 * (AuraPainter.rnd(key + n, 22) - 0.5), at[1] + up, at[2] + 0.5 * (AuraPainter.rnd(key + n, 23) - 0.5)}, 0.30 * (0.6 + 0.6 * r), Math.max(0, 1 - (1 - left) * speed * (0.7F + 0.3F * r)));
        }
    }

    /** Una raya de luz, ancha por un lado y en punta por el otro. */
    public static void streak(Stage s, double[] a, double[] b, double wide, int rgb, double alpha) {
        double[] n = norm(cross(sub(b, a), sub(s.eye(), a)));
        s.glow(new double[][] {add(a, n, wide), add(b, n, 0.01), add(b, n, -0.01), add(a, n, -wide)}, plain(rgb), 0xFFFFFF, alpha);
    }

    /** Un aro de luz tumbado alrededor de algo. {@code high}: su medio alto. */
    public static void hoop(Stage s, Cast c, double[] mid, double r, double high, double alpha) {
        int many = r > 3 ? 56 : 20;
        for (int k = 0; k < many; k++) {
            double a = k / (double) many * 6.2832, b = (k + 1) / (double) many * 6.2832;
            double[] p = {mid[0] + Math.cos(a) * r, mid[1], mid[2] + Math.sin(a) * r}, q = {mid[0] + Math.cos(b) * r, mid[1], mid[2] + Math.sin(b) * r}, up = {0, high, 0};
            s.glow(new double[][] {add(p, up, 1), add(q, up, 1), add(q, up, 0.3), add(p, up, 0.3)}, plain(c.pale()), 0xFFFFFF, alpha);
            s.glow(new double[][] {add(p, up, 0.3), add(q, up, 0.3), add(q, up, -1), add(p, up, -1)}, plain(c.vivid()), 0xFFFFFF, alpha * 0.7);
        }
    }

    /** Una columna de luz que sube {@code high} bloques desde {@code foot}, de cara a quien mira. {@code half}: su medio ancho; {@code much}: lo que le queda, de 1 a 0. */
    public static void pillar(Stage s, Cast c, double[] foot, double half, double high, int key, float much) {
        float left = notch(much, 10);
        if (left <= 0) return;
        int seed = c.seed + key;
        double[] side = norm(cross(sub(s.eye(), foot), new double[] {0, 1, 0}));
        s.sheet(add(foot, new double[] {0, high / 2, 0}, 1), scaled(side, -half), new double[] {0, high / 2, 0}, new Print(List.of("pillar", c.rgb, seed, c.beat, left), FxPainter.PILLAR, FxPainter.PILLAR_HIGH, p -> FxPainter.pillar(p, c.rgb, seed, c.beat, left)), 0xFFFFFF, 1);
    }

    /** El fuego que rodea a algo que arde, de cara a quien mira y por detrás de ello. {@code r}: lo que mide lo que arde; {@code much}: lo largas que son las lenguas, de 0 a 1. */
    public static void corona(Stage s, Cast c, double[] mid, double r, float much) {
        float strong = notch(much, 6);
        double half = r / FxPainter.CORONA_HEART;
        s.sprite(add(mid, norm(sub(s.eye(), mid)), -r), half, half, new Print(List.of("corona", c.rgb, c.seed, c.beat, strong), FxPainter.CORONA, FxPainter.CORONA, p -> FxPainter.corona(p, c.rgb, c.seed, c.beat, strong)), 0xFFFFFF, 1);
    }

    /** Un punto negro que se traga la luz, de cara a quien mira. {@code r}: hasta dónde llega lo negro, en bloques. */
    public static void hole(Stage s, Cast c, double[] mid, double r, double alpha) {
        double half = r / FxPainter.HOLE_DARK;
        s.sprite(mid, half, half, new Print(List.of("hole", c.rgb, c.seed, c.beat), FxPainter.HOLE, FxPainter.HOLE, p -> FxPainter.hole(p, c.rgb, c.seed, c.beat)), 0xFFFFFF, alpha);
    }

    /** La luz que sale por una raja, de un punto del suelo a otro. {@code high}: lo que sube donde más. */
    public static void curtain(Stage s, Cast c, double[] from, double[] to, double high, int key, float much) {
        float left = notch(much, 8);
        if (left <= 0) return;
        int seed = c.seed + key;
        double[] up = {0, high, 0};
        s.glow(new double[][] {add(from, up, 1), add(to, up, 1), to, from}, new Print(List.of("curtain", c.rgb, seed, c.beat, left), FxPainter.CURTAIN, FxPainter.CURTAIN_HIGH, p -> FxPainter.curtain(p, c.rgb, seed, c.beat, left)), 0xFFFFFF, 1);
    }

    /** Una losa entera de suelo, arrancada: varios bloques juntos que giran como uno solo. {@code wide}: cuántos bloques de lado. */
    public static void slab(Stage s, double[] at, double[] turn, int wide, double size) {
        double[] m = turn(turn[0], turn[1], turn[2]);
        for (int i = 0; i < wide; i++) for (int j = 0; j < wide; j++) {
            if (wide > 2 && (i == 0 || i == wide - 1) && (j == 0 || j == wide - 1)) continue; // sin esquinas: no es un cuadrado
            double x = (i - (wide - 1) / 2.0) * size, z = (j - (wide - 1) / 2.0) * size;
            s.bit(add(at, way(m, new double[] {x, 0, z}), 1), turn, size, Stage.Bit.TOP);
            if ((i + j) % 2 == 0 || wide < 3) s.bit(add(at, way(m, new double[] {x, -size * 0.96, z}), 1), turn, size, (i * 3 + j) % 4 == 0 ? Stage.Bit.STONE : Stage.Bit.UNDER);
        }
    }

    /** Una llama que nace en {@code foot}, de cara a quien mira. {@code high}: lo que sube; {@code much}: lo que le queda, de 1 a 0. */
    public static void flame(Stage s, Cast c, double[] foot, double half, double high, int key, float much) {
        float left = notch(much, 6);
        if (left <= 0) return;
        int one = Math.floorMod(key, 7), beat = c.beat + key % 3;
        double[] side = norm(cross(sub(s.eye(), foot), new double[] {0, 1, 0}));
        s.sheet(add(foot, new double[] {0, high / 2, 0}, 1), scaled(side, -half), new double[] {0, high / 2, 0}, new Print(List.of("flame", c.rgb, one, beat, left), FxPainter.FLAME, FxPainter.FLAME_HIGH, p -> FxPainter.flame(p, c.rgb, one, beat, left)), 0xFFFFFF, 1);
    }

    /** Hacia dónde caen la derecha y lo de arriba de algo que va hacia {@code way}. */
    public static double[][] sides(double[] way) {
        double[] x = norm(cross(way, Math.abs(way[1]) > 0.98 ? new double[] {1, 0, 0} : new double[] {0, 1, 0}));
        return new double[][] {x, cross(x, way)};
    }

    /** Un solo color. */
    public static Print plain(int rgb) { return new Print(List.of("plain", rgb), 1, 1, p -> p[0] = 0xFF000000 | rgb); }

    /** Rayas que acuden a un punto mientras se carga. {@code near}: su tamaño, 1 si no es en primera persona. */
    public static void gather(Stage s, Cast c, double[] to, float r, double near) {
        for (int k = 0; k < 16; k++) {
            int key = c.seed * 53 + k * 131, life = 4 + (int) (AuraPainter.rnd(key, 1) * 3), when = c.beat + (int) (AuraPainter.rnd(key, 2) * life), turn = Math.floorDiv(when, life);
            double age = Math.floorMod(when, life) / (double) life, a = AuraPainter.rnd(key, turn + 3) * 6.2832, b = AuraPainter.rnd(key, turn + 4) * 2.6 - 1.0, far = r + 0.25 * near + near * (1.0 + 0.7 * AuraPainter.rnd(key, turn + 5)) * (1 - age) * (1 - age);
            double[] dir = norm(new double[] {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}), at = add(to, dir, far);
            if (at[1] < 0.1) continue;
            streak(s, at, add(at, dir, near * (0.12 + 0.34 * (1 - age))), 0.02 * near, c.pale(), 0.9);
        }
    }

    /** Una onda por el suelo que se abre hasta {@code radius} bloques justos. */
    public static void wave(Stage s, Cast c, double[] at, double radius, double ago) {
        double half = radius * 4.5 / 4.1; // el dibujo mide nueve bloques y su aro acaba a 4,1
        wave(s, c, add(at, new double[] {0, 0.2, 0}, 1), new double[] {half, 0, 0}, new double[] {0, 0, half}, ago, 1);
    }

    /** La onda del Ren: tumbada en el suelo, o de pie. {@code r} y {@code u}: hacia dónde y hasta dónde se abre. */
    public static void wave(Stage s, Cast c, double[] at, double[] r, double[] u, double ago, double alpha) {
        int age = (int) (ago * AuraPainter.BEATS);
        s.sheet(at, r, u, new Print(List.of("wave", c.rgb, c.seed, age), AuraPainter.GROUND, AuraPainter.GROUND, p -> AuraPainter.wave(p, c.rgb, c.seed, age)), 0xFFFFFF, alpha);
    }

    /** Una espiral que gira, de cara a quien mira o en el plano que se diga. {@code turn}: vueltas dadas; {@code much}: lo que lleva desenrollado, de 0 a 1. */
    public static void spiral(Stage s, Cast c, double[] mid, double[] r, double[] u, double turn, double much, double alpha) {
        float on = notch(much, 16), at = notch(turn - Math.floor(turn), 24);
        if (on > 0 && alpha > 0) s.sheet(mid, r, u, new Print(List.of("spiral", c.rgb, at, on), FxPainter.SPIRAL, FxPainter.SPIRAL, p -> FxPainter.spiral(p, FxPainter.SPIRAL, c.rgb, at, on)), 0xFFFFFF, alpha);
    }

    /** La misma, pintada en el suelo. */
    public static void spiral(Stage s, Cast c, double x, double z, double radius, double turn, double much, double alpha) {
        float on = notch(much, 16), at = notch(turn - Math.floor(turn), 24);
        int side = 2 * (int) Math.round(radius * 16);
        if (on > 0 && alpha > 0) s.decal(new Print(List.of("spiral", c.rgb, at, on, side), side, side, p -> FxPainter.spiral(p, side, c.rgb, at, on)), x, z, alpha);
    }

    /** Un charco de metal que se extiende, hasta {@code radius} bloques. {@code far}: hasta dónde ha llegado, y {@code much}, lo que le queda, de 0 a 1. */
    public static void puddle(Stage s, Cast c, double x, double z, double radius, double far, double much) {
        float reach = notch(far, 16), left = notch(much, 8);
        if (reach <= 0 || left <= 0) return;
        int side = 2 * (int) Math.ceil(radius * 16) + 4, seed = c.seed, beat = c.beat / 2;
        s.decal(new Print(List.of("puddle", c.rgb, seed, side, beat, reach, left), side, side, p -> FxPainter.puddle(p, side, c.rgb, seed, beat, reach, left)), x, z, 1);
    }

    /** Las doce aristas de un cubo. {@code m}: del cubo, de -1 a 1, a su sitio. */
    public static void frame(Stage s, Cast c, double[] m, double wide, double alpha) {
        for (int a = 0; a < 3; a++) for (int k = 0; k < 4; k++) {
            double[] p = new double[3], q = new double[3];
            p[a] = -1; q[a] = 1;
            p[(a + 1) % 3] = q[(a + 1) % 3] = k % 2 * 2 - 1;
            p[(a + 2) % 3] = q[(a + 2) % 3] = k / 2 * 2 - 1;
            thread(s, c, new double[][] {at(m, p), at(m, q)}, wide, alpha);
        }
    }

    /** Un hilo que, para quien lo lanza, se afina al pasarle cerca de los ojos: si no, le tapa la vista. */
    public static void strand(Stage s, Cast c, double[][] path, double wide, double alpha) {
        if (!c.mine) { thread(s, c, path, wide, alpha); return; }
        for (int i = 0; i + 1 < path.length; i++) {
            double far = length(sub(lerp(path[i], path[i + 1], 0.5), s.eye()));
            if (far > 0.7) thread(s, c, new double[][] {path[i], path[i + 1]}, wide * clamp(far / 4), alpha);
        }
    }

    /** Lo que se lleva en la mano, de punta hacia {@code ahead}: los objetos se dibujan en diagonal, con el mango abajo a la izquierda. {@code spin}: lo que gira en su propio plano; {@code size}: lo que mide de lado. */
    public static double[] wield(double[] at, double[] ahead, double roll, double spin, double size) {
        double k = Math.sqrt(0.5);
        return mul(mul(mul(facing(at, ahead, roll), turn(spin, 0, 0)), new double[] {0, 0, 1, 0, -k, k, 0, 0, -k, -k, 0, 0}), scale(size / 16));
    }

    // ── Humo ─────────────────────────────────────────────────────────────────

    /** Una bola de humo que se queda, de cara a quien mira. {@code key}: con otro número, otra; {@code much}: lo que le queda, de 1 a 0. */
    public static void smoke(Stage s, Cast c, double[] at, double half, int key, double much) {
        float left = notch(much, 6);
        if (left <= 0 || half <= 0.02 || length(sub(at, s.eye())) < half + 0.3) return; // metido en los ojos no deja ver nada
        int one = Math.floorMod(key, 6), step = Math.floorMod(c.beat / 2 + key * 3, 6);
        s.sprite(at, half, half, new Print(List.of("smoke", c.rgb, one, step, left), FxPainter.SMOKE, FxPainter.SMOKE, p -> FxPainter.smoke(p, c.rgb, one * 17 + 3, step, left)), AuraPainter.mix(0, 0xFFFFFF, (float) Math.max(0.62, s.light())), 1);
    }

    /** Un reguero de humo por un camino. {@code wide}: lo gordo que es en cada punto, de 0 al principio a 1 al final; {@code left}, lo que le queda. */
    public static void plume(Stage s, Cast c, double[][] path, double step, java.util.function.DoubleUnaryOperator wide, java.util.function.DoubleUnaryOperator left, int key) {
        List<double[][]> all = steps(path, step);
        for (int i = 0; i < all.size(); i++) {
            double u = 1 - i / (double) Math.max(1, all.size() - 1), w = wide.applyAsDouble(u);
            int k = key + i * 7;
            double[] off = {w * 0.5 * (AuraPainter.rnd(k, 1) - 0.5), w * 0.35 * Math.sin(c.beat * 0.5 + k), w * 0.5 * (AuraPainter.rnd(k, 2) - 0.5)};
            smoke(s, c, add(all.get(i)[0], off, 1), w * (0.8 + 0.4 * AuraPainter.rnd(k, 3)), k, left.applyAsDouble(u));
        }
    }

    // ── Hilos de luz ─────────────────────────────────────────────────────────

    /** Un hilo por un camino, igual de gordo de punta a punta, con un borde del color del aura. */
    public static void thread(Stage s, Cast c, double[][] path, double wide, double alpha) {
        if (alpha <= 0) return;
        for (int i = 0; i + 1 < path.length; i++) {
            double[] n = norm(cross(sub(path[i + 1], path[i]), sub(s.eye(), path[i])));
            for (int k = 0; k < 2; k++) {
                double w = k == 0 ? wide * 2.2 : wide;
                s.glow(new double[][] {add(path[i], n, w), add(path[i + 1], n, w), add(path[i + 1], n, -w), add(path[i], n, -w)}, plain(k == 0 ? c.vivid() : AuraPainter.mix(c.vivid(), 0xFFFFFF, 0.8F)), 0xFFFFFF, k == 0 ? alpha * 0.45 : alpha);
            }
        }
    }

    /** Un disco de luz que gira y cae hacia su centro. {@code r} y {@code u}: su plano, con el largo del radio. Va a gajos, para que lo de delante tape lo que haya en medio y lo de detrás no. */
    public static void swirl(Stage s, Cast c, double[] mid, double[] r, double[] u, double hole, double much) {
        float in = notch(hole, 16), left = notch(much, 8);
        if (left <= 0) return;
        Print print = new Print(List.of("swirl", c.rgb, c.seed, c.beat, in, left), FxPainter.SWIRL, FxPainter.SWIRL, p -> FxPainter.swirl(p, c.rgb, c.seed, c.beat, in, left));
        for (int i = 0; i < 4; i++) for (int j = 0; j < 4; j++) s.part(print, i / 4.0, j / 4.0, (i + 1) / 4.0, (j + 1) / 4.0, mid, r, u, 1);
    }

    // ── El cuerpo de quien lanza ─────────────────────────────────────────────

    /** De los píxeles de un modelo del taller a los de una pieza del cuerpo, que tiene lo de abajo hacia arriba y la derecha al revés. */
    public static double[] worn(double[] piece) { return mul(piece, scale(-1, -1, 1)); }

    /** El antebrazo en primera persona, con la muñeca en {@code wrist} y los nudillos hacia {@code way}. Devuelve sus píxeles, como los de {@link Cast#body}, para ponerle cosas encima. */
    public static double[] forearm(Stage s, Cast c, double[] wrist, double[] way) {
        double[] m = mul(mul(facing(wrist, way, 0), scale(PX * 0.62)), mul(new double[] {-1, 0, 0, 0, 0, 0, -1, 0, 0, -1, 0, 0}, move(c.side, -10, 0)));
        s.arm(m);
        return m;
    }

    // ── Suelo ────────────────────────────────────────────────────────────────

    /** Las grietas del suelo. {@code blocks}: lo que mide el dibujo de lado; {@code reach} y {@code glow}, como en el pintor. */
    public static void cracks(Stage s, Cast c, double x, double z, double blocks, int key, float far, float lit, double alpha) {
        float reach = notch(far, 24), glow = notch(lit, 8);
        int side = (int) Math.round(blocks * 16), seed = c.seed + key;
        s.decal(new Print(List.of("cracks", c.rgb, seed, side, reach, glow), side, side, p -> FxPainter.cracks(p, side, c.rgb, seed, reach, glow)), x, z, alpha);
    }

    /** El borde de una zona: el dibujo llega justo a {@code radius} bloques, que es donde hace algo. */
    public static void zone(Stage s, Cast c, double x, double z, double wide, float much) {
        float left = notch(much, 8);
        double radius = Math.round(wide * 16) / 16.0;
        if (left <= 0 || radius < 0.2) return;
        int side = 2 * (int) Math.ceil(radius * 16) + 6;
        s.decal(new Print(List.of("zone", c.rgb, c.seed, c.beat, radius, left), side, side, p -> FxPainter.zone(p, side, c.rgb, c.seed, c.beat, (float) (radius * 16), left)), x, z, 1);
    }

    /** El suelo helado, hasta {@code radius} bloques. {@code far}: hasta dónde ha llegado, y {@code much}, lo que le queda, de 0 a 1. */
    public static void ice(Stage s, Cast c, double x, double z, double radius, float far, float much) {
        float reach = notch(far, 12), left = notch(much, 6);
        if (reach <= 0 || left <= 0) return;
        int side = 2 * (int) Math.ceil(radius * 16) + 8, seed = c.seed;
        s.decal(new Print(List.of("ice", c.rgb, seed, side, reach, left), side, side, p -> FxPainter.ice(p, side, c.rgb, seed, reach, left)), x, z, 1);
    }

    /** Una nube de polvo, que no brilla. {@code age}, en saltos. */
    public static void puff(Stage s, double[] at, double half, int color, int any, int age) { puff(s, at, half, color, any, age, 0); }

    /** Y {@code lit}: lo que lleva encendido por dentro, de 0 a 1, que no se apaga de noche. */
    public static void puff(Stage s, double[] at, double half, int color, int any, int age, double lit) {
        if (age < 0 || age >= FxPainter.PUFF_LIFE) return;
        int key = Math.floorMod(any * 7, 16);
        s.sprite(at, half, half, new Print(List.of("puff", color, key, age), FxPainter.PUFF, FxPainter.PUFF, p -> FxPainter.puff(p, color, key, age)), AuraPainter.mix(0, 0xFFFFFF, (float) Math.max(lit, s.light())), 1);
    }

    /** Polvo que sale en corro del suelo. {@code ago}: de 0 a 1. */
    public static void ring(Stage s, double[] at, int many, double from, double grow, double half, int color, int key, double ago) {
        for (int k = 0; k < many; k++) { double a = k * 0.7 + key * 0.1, far = from + grow * ago; puff(s, new double[] {at[0] + Math.cos(a) * far, at[1] + 0.2, at[2] + Math.sin(a) * far}, half, color, k + key, (int) (ago * FxPainter.PUFF_LIFE)); }
    }

    /** Las piedrecitas que suben alrededor de los pies cuando hay mucha aura. */
    public static void stones(Stage s, Cast c) {
        for (int k = 0; k < 14; k++) {
            float[] p = AuraPainter.stone(c.seed, k, (int) (c.since * AuraPainter.BEATS));
            if (p != null) s.bit(new double[] {p[0], p[1], p[2]}, new double[] {k + c.since * 3, k * 2 + c.since * 4, 0}, p[3], k % 3 == 0 ? Stage.Bit.UNDER : Stage.Bit.STONE);
        }
    }

    /** El suelo salta por los aires: el borde se levanta y vuelve a caer, vuela la tierra y el polvo corre hacia fuera. {@code ago}: segundos desde que se abre; {@code full}: la carga. */
    public static void crater(Stage s, Cast c, double ago, double full) {
        int radius = c.crater, many = radius * 4, seed = c.seed;
        double x0 = c.spot[0], y0 = c.spot[1], z0 = c.spot[2];
        for (int k = 0; k < many; k++) {
            double a = (k + 0.6 * AuraPainter.rnd(seed + k, 60)) / many * 6.2832, d = radius + 0.1, wait = 0.05 + 0.08 * AuraPainter.rnd(seed + k, 61), rise = smooth((ago - wait) / 0.09) * (1 - smooth((ago - 0.95 - wait) / 0.3)), big = 0.75 + 0.5 * AuraPainter.rnd(seed + k, 62);
            if (Math.hypot(x0 + Math.cos(a) * d - c.feet[0], z0 + Math.sin(a) * d - c.feet[2]) < 1.3) continue; // ni encima de él ni en su cara
            if (rise > 0) s.bit(new double[] {x0 + Math.cos(a) * d, y0 - 0.65 + 0.85 * rise, z0 + Math.sin(a) * d}, new double[] {Math.sin(a) * 0.6, k, -Math.cos(a) * 0.6}, big, k % 3 == 0 ? Stage.Bit.TOP : Stage.Bit.UNDER);
        }
        clods(s, c, ago, full, 16 + radius * 5);
        dust(s, c, new double[] {x0, y0 - 1, z0}, radius, 18 + 5 * radius, 0xA8977F, ago, full);
    }

    /** Un agujero de poca cosa, para los más sencillos: saltan cuatro terrones y algo de polvo, sin levantar el borde. */
    public static void scuff(Stage s, Cast c, double ago) {
        clods(s, c, ago, 0, 5 + 3 * c.crater);
        dust(s, c, new double[] {c.spot[0], c.spot[1] - 1, c.spot[2]}, c.crater, 4 + 4 * c.crater, 0xA8977F, ago, 0);
    }

    /** La tierra que vuela al abrirse el suelo. */
    private static void clods(Stage s, Cast c, double ago, double full, int many) {
        int radius = c.crater;
        double x0 = c.spot[0], y0 = c.spot[1], z0 = c.spot[2], low = Math.min(-1, s.floor(x0, z0) - y0); // hay cráteres de varios bloques de hondo
        boolean inside = Math.hypot(x0 - c.feet[0], z0 - c.feet[2]) < 1; // se abre debajo de quien lo lanza
        for (int k = 0; k < many; k++) {
            int key = c.seed * 7 + k * 17;
            double a = AuraPainter.rnd(key, 1) * 6.2832, d = radius * 0.75 * Math.sqrt(AuraPainter.rnd(key, 2)), big = 0.10 + 0.26 * AuraPainter.rnd(key, 3) * AuraPainter.rnd(key, 4) + 0.05 * full;
            float v = (float) ((3.5 + 7.5 * AuraPainter.rnd(key, 5)) * (0.75 + 0.25 * full));
            double out = 1.0 + 3.0 * AuraPainter.rnd(key, 6), x = x0 + Math.cos(a) * d, z = z0 + Math.sin(a) * d;
            if (inside && c.mine && d < 1.8) continue;
            float[] f = fall(0, v, (float) (low + big / 2), (float) ago);
            double gone = 1 - smooth((ago - 0.9 - 0.4 * AuraPainter.rnd(key, 7)) / 0.2);
            if (gone > 0) s.bit(new double[] {x + Math.cos(a) * out * f[1], y0 + f[0], z + Math.sin(a) * out * f[1]}, new double[] {k + f[1] * 9, k * 2 + f[1] * 7, 0}, big * gone, k % 4 == 0 ? Stage.Bit.TOP : k % 4 == 1 ? Stage.Bit.STONE : Stage.Bit.UNDER);
        }
    }

    /** El polvo que corre por el suelo hacia fuera, hasta {@code radius}. */
    public static void dust(Stage s, Cast c, double[] at, double radius, int many, int color, double ago, double full) {
        int age = (int) (ago * AuraPainter.BEATS);
        for (int k = 0; k < many; k++) {
            int key = c.seed * 11 + k * 29, old = age - (int) (3 * AuraPainter.rnd(key, 1));
            double a = (k + AuraPainter.rnd(key, 2)) / many * 6.2832, d = 0.8 + (radius - 0.8) * (1 - Math.pow(1 - Math.min(1, (old + 1) / 9.0), 2)) * (0.7 + 0.35 * AuraPainter.rnd(key, 3));
            puff(s, new double[] {at[0] + Math.cos(a) * d, at[1] + 0.45 + 0.10 * old + 0.5 * AuraPainter.rnd(key, 4), at[2] + Math.sin(a) * d}, 0.32 + 0.34 * AuraPainter.rnd(key, 5) + 0.14 * full, color, key, old);
        }
    }

    // ── Trozos ───────────────────────────────────────────────────────────────

    /**
     * Algo que cae y da un bote.
     *
     * @return la altura, y hasta cuándo se ha movido, para que por el suelo no siga corriendo
     */
    public static float[] fall(float y, float up, float floor, float t) {
        float down = (up + (float) Math.sqrt(Math.max(0, up * up + 2 * GRAVITY * (y - floor)))) / GRAVITY;
        if (t < down) return new float[] {y + up * t - GRAVITY * t * t / 2, t};
        float hop = 0.28F * (GRAVITY * down - up), over = t - down, air = 2 * hop / GRAVITY;
        return new float[] {floor + (over < air ? hop * over - GRAVITY * over * over / 2 : 0), down + 0.4F * Math.min(over, air)};
    }

    /**
     * Un hueso de un modelo que ya se ha roto: vuela, da un bote y se deshace en lucecitas.
     *
     * @param from  de dónde sale; {@code speed}, hacia dónde, en bloques por segundo
     * @param size  el tamaño que tenía el modelo; {@code left}, lo que le queda, de 1 a 0
     */
    public static void shard(Stage s, Cast c, String model, String bone, double[] from, float[] speed, double size, float ago, float left, int tint, int shine) {
        float[] f = fall((float) from[1], speed[1], (float) s.floor(from[0], from[2]) + 0.12F, ago);
        double[] at = {from[0] + speed[0] * f[1], f[0], from[2] + speed[2] * f[1]};
        int key = bone.hashCode();
        double spin = f[1] * (3 + 7 * AuraPainter.rnd(key, 3));
        if (left > 0) s.bone(model, bone, mul(move(at), mul(turn(spin, Math.PI + spin * 0.6, spin * 0.3), scale(PX * size * (0.35 + 0.65 * left)))), tint, shine, Math.min(1, 1.3 - left * 0.8));
        if (left < 1) flecks(s, c, at, 5, key, left, 1);
    }

    // ── Tajos, cúpulas y suelo que salta ─────────────────────────────────────

    /** Un tajo en arco alrededor de {@code mid}. {@code left} y {@code front}: hacia dónde caen su izquierda y su frente, con el largo del radio. Lo demás, como en el pintor. */
    public static void slash(Stage s, Cast c, double[] mid, double[] left, double[] front, int key, double half, double come, double much, double fat) {
        float gone = notch(much, 12), on = notch(come, 12), wide = notch(fat, 32), open = notch(half, 64);
        if (gone <= 0 || on <= 0) return;
        int seed = c.seed + key;
        s.sheet(mid, scaled(left, -1), front, new Print(List.of("slash", c.rgb, seed, open, on, gone, wide), FxPainter.SLASH, FxPainter.SLASH, p -> FxPainter.slash(p, c.rgb, seed, open, on, gone, wide)), 0xFFFFFF, 1);
    }

    /**
     * Una bola de aura hueca, a facetas: se ve sobre todo el borde. Lo que caiga por debajo de {@code low} no se dibuja.
     *
     * @param strong lo que tapa, de 0 a 1
     * @param gone   de 0 a 1: las facetas que ya han saltado
     */
    public static void dome(Stage s, Cast c, double[] mid, double r, double low, double strong, double gone) {
        int around = 24, high = 12;
        for (int j = 0; j < high; j++) for (int i = 0; i < around; i++) {
            double b0 = Math.PI * (j / (double) high - 0.5), b1 = Math.PI * ((j + 1) / (double) high - 0.5), a0 = i * 6.2832 / around, a1 = (i + 1) * 6.2832 / around, b = (b0 + b1) / 2, a = (a0 + a1) / 2;
            if (mid[1] + r * Math.sin(b1) < low) continue;
            float any = AuraPainter.rnd(c.seed + i * 31 + j, 5), flick = AuraPainter.rnd(c.seed + i * 17 + j * 3, c.beat);
            double away = gone > 0 ? Math.max(0, gone * 1.4 - any * 0.4) : 0;
            if (away >= 1) continue;
            double[] n = {Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)}, at = add(mid, n, r), look = norm(sub(s.eye(), at));
            double rim = Math.pow(1 - Math.abs(dot(n, look)), 2.2), alpha = strong * (0.07 + 0.80 * rim + (flick > 0.9 ? 0.16 : 0)) * (1 - away);
            if (alpha < 0.02) continue;
            double out = r * (1 + 0.10 * away), k = 1 - 0.7 * away;
            double[][] q = new double[4][];
            double[][] ab = {{a0, b1}, {a1, b1}, {a1, b0}, {a0, b0}};
            double[] centre = add(mid, n, out);
            for (int v = 0; v < 4; v++) q[v] = lerp(centre, add(mid, new double[] {Math.cos(ab[v][0]) * Math.cos(ab[v][1]), Math.sin(ab[v][1]), Math.sin(ab[v][0]) * Math.cos(ab[v][1])}, out), k);
            for (double[] v : q) v[1] = Math.max(low, v[1]);
            s.glow(q, plain(rim > 0.45 ? c.pale() : c.vivid()), 0xFFFFFF, Math.min(1, alpha));
        }
    }

    /** El suelo salta en corros que corren hacia fuera, de {@code from} a {@code to} bloques. {@code ago}: segundos desde que empieza; {@code fast}: bloques por segundo. */
    public static void quake(Stage s, Cast c, double[] at, double from, double to, double ago, double fast, double high) {
        for (double r = from; r <= to; r += 1.15) {
            double when = ago - (r - from) / fast;
            if (when < 0 || when > 0.62) continue;
            int many = (int) (r * 4.2);
            for (int k = 0; k < many; k++) {
                int key = c.seed + (int) (r * 100) + k * 13;
                double a = (k + 0.7 * AuraPainter.rnd(key, 1)) / many * 6.2832, d = r + 0.5 * AuraPainter.rnd(key, 2), x = at[0] + Math.cos(a) * d, z = at[2] + Math.sin(a) * d, v = high * (0.55 + 0.7 * AuraPainter.rnd(key, 3)) * (1 - 0.35 * r / to);
                double y = v * when - GRAVITY * when * when / 2, big = 0.45 + 0.5 * AuraPainter.rnd(key, 4);
                if (y > -0.4) s.bit(new double[] {x, s.floor(x, z) + y - big * 0.3, z}, new double[] {when * 5 * Math.sin(a), k + when * 2, -when * 5 * Math.cos(a)}, big, k % 3 == 0 ? Stage.Bit.UNDER : Stage.Bit.TOP);
            }
        }
    }

    // ── Hilos y cadenas ──────────────────────────────────────────────────────

    /** Una cuerda entre dos puntos. {@code sag}: lo que cuelga en medio; {@code whip}: lo que culebrea, en bloques. */
    public static double[][] rope(double[] from, double[] to, double sag, double whip, double time, int many) {
        double[] along = sub(to, from), side = norm(cross(along, new double[] {0, 1, 0})), up = norm(cross(side, along));
        double[][] out = new double[many + 1][];
        for (int i = 0; i <= many; i++) {
            double u = i / (double) many, belly = 4 * u * (1 - u), a = u * 11 - time * 26;
            out[i] = add(add(add(lerp(from, to, u), new double[] {0, -1, 0}, sag * belly), side, whip * belly * Math.sin(a)), up, whip * 0.6 * belly * Math.cos(a * 0.8));
        }
        return out;
    }

    /** Vueltas alrededor de alguien, de {@code low} a {@code high}. {@code start}: por qué lado empieza, en radianes. */
    public static double[][] coil(double[] feet, double r, double low, double high, double turns, double start, int many) {
        double[][] out = new double[many + 1][];
        for (int i = 0; i <= many; i++) {
            double u = i / (double) many, a = start + u * turns * 6.2832;
            out[i] = new double[] {feet[0] + Math.sin(a) * r, feet[1] + low + (high - low) * u, feet[2] + Math.cos(a) * r};
        }
        return out;
    }

    /** Un camino detrás de otro. */
    public static double[][] join(double[][] a, double[][] b) {
        double[][] out = java.util.Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }

    /** El mismo camino, a pasos iguales de {@code step} bloques: el punto y, detrás, hacia dónde va. Empieza por el final, para que lo de la punta no salte al alargarse. */
    public static java.util.List<double[][]> steps(double[][] path, double step) {
        java.util.List<double[][]> out = new java.util.ArrayList<>();
        double left = 0;
        for (int i = path.length - 1; i > 0; i--) {
            double[] d = sub(path[i - 1], path[i]);
            double l = length(d);
            for (; left <= l; left += step) out.add(new double[][] {add(path[i], d, l == 0 ? 0 : left / l), scaled(d, l == 0 ? 0 : -1 / l)});
            left -= l;
        }
        return out;
    }

    /**
     * Una cadena por un camino, con la punta al final.
     *
     * @param model el modelo del taller: usa sus huesos {@code link} y {@code tip}
     * @param step  lo que ocupa cada eslabón, en píxeles
     * @param left  lo que le queda a cada punto del camino, de 1 a 0: 0 es la mano y 1, la punta
     */
    public static void chain(Stage s, Cast c, String model, double[][] path, double step, double size, java.util.function.DoubleUnaryOperator left, int tint, int shine, double glow) {
        java.util.List<double[][]> all = steps(path, step * PX * size);
        for (int i = 0; i < all.size(); i++) {
            double[] at = all.get(i)[0], way = all.get(i)[1];
            double k = left.applyAsDouble(1 - i / (double) Math.max(1, all.size() - 1));
            if (length(way) == 0) way = new double[] {0, 0, 1};
            if (k > 0) s.bone(model, i == 0 ? "tip" : "link", mul(facing(at, way, i % 2 * Math.PI / 2), scale(PX * size * (0.5 + 0.5 * k))), tint, shine, Math.min(1, glow + 1 - k));
            if (k < 1) flecks(s, c, at, 2, i * 7, (float) k, 1);
        }
    }

    /**
     * Una cuerda de chicle por un camino, sin juntas: un taco del modelo, estirado de punto a punto.
     *
     * @param wide lo gordo que es en cada punto, en bloques: 0 es la mano y 1, la otra punta
     */
    public static void gum(Stage s, String model, double[][] path, java.util.function.DoubleUnaryOperator wide, int tint, int shine, double glow) {
        for (int i = 0; i + 1 < path.length; i++) {
            double[] d = sub(path[i + 1], path[i]);
            double l = length(d), w = wide.applyAsDouble((i + 0.5) / (path.length - 1));
            if (l < 0.001 || w <= 0.004) continue;
            s.bone(model, "cord", mul(facing(lerp(path[i], path[i + 1], 0.5), d, 0), scale(w / 6, w / 6, (l + w * 0.35) / 8)), tint, shine, glow);
        }
    }

    /**
     * Un hueso repetido por un camino y estirado de punto a punto, para que no se vean las juntas: una rama, un espinazo, un brazo de limaduras. El hueso va hacia -z.
     *
     * @param px    lo que mide de largo
     * @param wide  lo gordo que es en cada punto, 1 como en el modelo: 0 es donde empieza y 1, donde acaba
     * @param twist lo que gira cada uno sobre sí mismo respecto al de antes
     */
    public static void grown(Stage s, String model, String bone, double px, double[][] path, java.util.function.DoubleUnaryOperator wide, double twist, int tint, int shine, double glow) {
        for (int i = 0; i + 1 < path.length; i++) {
            double[] d = sub(path[i + 1], path[i]);
            double l = length(d), w = wide.applyAsDouble((i + 0.5) / (path.length - 1));
            if (l < 0.001 || w <= 0.02) continue;
            s.bone(model, bone, mul(facing(lerp(path[i], path[i + 1], 0.5), d, i * twist), scale(PX * w, PX * w, l * 1.12 / px)), tint, shine, glow);
        }
    }

    /** Dónde estaba hace un rato una de las criaturas que ha sacado: {@code when}, en segundos desde que se suelta. El sitio más cercano que se recuerde, o null. */
    public static double[] was(Cast c, int which, double when) {
        double[] best = null;
        for (double[] p : c.tracks) if ((int) p[4] == which && (best == null || Math.abs(c.t - p[3] - when) < Math.abs(c.t - best[3] - when))) best = p;
        return best;
    }

    /** El principio de un camino, hasta {@code go} de 0 a 1. */
    public static double[][] upto(double[][] path, double go) {
        double far = clamp(go) * (path.length - 1);
        int whole = (int) far;
        if (whole >= path.length - 1) return path;
        double[][] out = java.util.Arrays.copyOf(path, whole + 2);
        out[whole + 1] = lerp(path[whole], path[whole + 1], far - whole);
        return out;
    }

    /**
     * Una telaraña: los radios, desiguales, y una sola vuelta larga de dentro afuera que cuelga un poco entre radio y radio. No se mete en el suelo.
     *
     * @param r    hacia dónde cae su derecha, con el largo del radio; {@code u}, lo de arriba
     * @param grow lo que lleva tejido, de 0 a 1: primero los radios y luego la vuelta
     * @param from el primer radio y {@code many}, cuántos se dibujan de los {@code spokes}: todos, o un abanico
     */
    public static void web(Stage s, Cast c, double[] mid, double[] r, double[] u, int spokes, int from, int many, int rings, double grow, double wide, double alpha) {
        if (alpha <= 0.02 || grow <= 0) return;
        double out = smooth(grow * 2.2), turn = clamp(grow * 1.6 - 0.5) * rings;
        boolean whole = many >= spokes;
        for (int i = from; i < from + many; i++) strand(s, c, new double[][] {mid, webbed(s, c, mid, r, u, spokes, i, out)}, wide * 1.25, alpha);
        for (int j = 0; j < rings; j++) for (int i = from; i < from + many - (whole ? 0 : 1); i++) {
            double f = (j + (i - from) / (double) many) / rings, go = whole ? turn - f * rings : turn - j;
            if (go <= 0) continue;
            double near = 0.14 + 0.80 * (whole ? f : j / (double) rings), next = near + (whole ? 0.80 / rings / many : 0);
            double[] a = webbed(s, c, mid, r, u, spokes, i, near), b = webbed(s, c, mid, r, u, spokes, i + 1, next), half = lerp(lerp(a, b, 0.5), mid, 0.085);
            strand(s, c, go >= 1 ? new double[][] {a, half, b} : new double[][] {a, lerp(a, half, go)}, wide * 0.8, alpha);
        }
    }

    /** Un punto del radio {@code i} de una telaraña, a {@code far} del centro. */
    public static double[] webbed(Stage s, Cast c, double[] mid, double[] r, double[] u, int spokes, int i, double far) {
        int k = Math.floorMod(i, spokes);
        double a = (i + 0.45 * (AuraPainter.rnd(c.seed + k, 31) - 0.5)) * 6.2832 / spokes, l = far * (0.86 + 0.28 * AuraPainter.rnd(c.seed + k, 37));
        double[] p = add(add(mid, r, Math.cos(a) * l), u, Math.sin(a) * l);
        double low = c.mine ? p[1] : s.floor(p[0], p[2]) + 0.03;
        return p[1] >= low || mid[1] <= low ? p : lerp(mid, p, (mid[1] - low) / (mid[1] - p[1]));
    }

    /** De los píxeles de un hueso a su sitio en el modelo entero. {@code mid}: la altura del centro del modelo; {@code out}: cuánto se separan los huesos del centro, 1 si nada. */
    public static double[] seat(float[] pivot, double mid, double out) { return move(pivot[0] * out, (pivot[1] - mid) * out, pivot[2] * out); }

    /** El número con el que acaba el nombre de un hueso, o -1. */
    public static int number(String bone) {
        int k = bone.lastIndexOf('_');
        return k < 0 || !Character.isDigit(bone.charAt(k + 1)) ? -1 : Integer.parseInt(bone.substring(k + 1));
    }

    /** Una curva suave por tres puntos de apoyo: sale de {@code a} hacia {@code b} y llega a {@code d} desde {@code c}. */
    public static double[] bend(double[] a, double[] b, double[] c, double[] d, double u) {
        double[] p = lerp(a, b, u), q = lerp(b, c, u), r = lerp(c, d, u);
        return lerp(lerp(p, q, u), lerp(q, r, u), u);
    }

    /** Un punto de luz, redondo a fuerza de cuadros: el halo, el color y el blanco de dentro, cada uno un poco más cerca de quien mira. */
    public static void bulb(Stage s, double[] at, double r, int rgb, double alpha) {
        if (r <= 0.004 || alpha <= 0.02) return;
        double[] near = norm(sub(s.eye(), at));
        double[][] sizes = {{1.9, 0.9, 0.30}, {1.15, 0.62, 0.95}, {0.62, 0.34, 1}};
        for (int k = 0; k < 3; k++) for (int e = 0; e < 2; e++) {
            double a = sizes[k][e] * r, b = sizes[k][1 - e] * r;
            s.sprite(add(at, near, 0.012 * k + 0.003 * e), a, b, plain(k == 2 ? 0xFFFFFF : rgb), 0xFFFFFF, alpha * sizes[k][2]);
        }
    }

    /** Un hilo de luz lisa por un camino: no cambia de grosor ni parpadea. */
    public static void line(Stage s, double[][] path, double wide, int rgb, double alpha) { for (int i = 0; i + 1 < path.length; i++) if (length(sub(path[i + 1], path[i])) > 0.001) ribbon(s, path[i], path[i + 1], wide, plain(rgb), alpha); }

    /** El punto de un camino, de 0 a 1. */
    public static double[] spot(double[][] path, double u) { double x = u * (path.length - 1); int i = Math.min(path.length - 2, (int) x); return lerp(path[i], path[i + 1], x - i); }

    /** Un arco, en el plano de {@code r} y {@code u}. De {@code a} a {@code b}, en vueltas. */
    public static double[][] arc(double[] mid, double[] r, double[] u, double radius, double a, double b, int many) {
        double[][] out = new double[many + 1][];
        for (int i = 0; i <= many; i++) { double t = (a + (b - a) * i / many) * 6.2832; out[i] = add(add(mid, r, radius * Math.cos(t)), u, radius * Math.sin(t)); }
        return out;
    }

    /** El cuerpo de quien lo lanza, de un solo color: cada pieza un poco más gorda que la suya, por encima de la ropa. */
    public static void coat(Stage s, Cast c, int tint) {
        for (int i = 0; i < 6; i++) {
            double[] b = Doll.BOX[i];
            double x = b[0] + b[3] / 2, y = b[1] + b[4] / 2, z = b[2] + b[5] / 2;
            s.limb(i, mul(c.body[i], mul(mul(move(x, y, z), scale(1.10, 1.03, 1.16)), move(-x, -y, -z))), tint);
        }
    }
}
