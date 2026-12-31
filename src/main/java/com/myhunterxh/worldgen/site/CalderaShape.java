package com.myhunterxh.worldgen.site;

import com.myhunterxh.dimension.ShapeNoise;

/**
 * La montaña de La Caldera, sin el pueblo: el anillo, el valle, el sendero que sube y baja, el túnel del tren y la cueva del río. Las
 * coordenadas son las del plano del pueblo, con {@code y = 0} en su suelo. No sabe cómo es el terreno de alrededor: se le dice columna a
 * columna y se une a él sin escalón. Sin clases de Minecraft.
 */
public final class CalderaShape {

    /** Hasta dónde llega. Una estructura no puede pasar de ocho trozos de terreno desde su centro. */
    public static final int REACH = 122;
    /** Dentro de este radio el suelo es siempre llano. */
    public static final int VALLEY = 56;
    /** Lo más alto y lo más hondo que puede haber, desde el suelo del pueblo. */
    public static final int HIGH = 96, DEEP = 30;
    /** Lo que baja el sótano de la fábrica, con su suelo. El pueblo no se pone más cerca del fondo del mundo. */
    public static final int CELLAR = 12;

    /** Hacia dónde está cada cosa, en grados: 0 es el este y 90 el sur. */
    private static final double TRAIL = 116, PASS = 231, CAVE = 338;
    /** Dónde acaba la bajada, y a cuántos grados del collado empieza a notarse el corte. */
    private static final double TRAIL_END = 122, NOTCH = 17;
    /** Medio ancho del sendero, y hasta dónde se nota el corte o el relleno. */
    private static final double PATH = 1.6, PATH_BLEND = 6.5;

    /** Dónde se mide el terreno de fuera: al pie del sendero, delante del túnel y a la salida de la cueva. */
    public static final int[][] MOUTHS = {polar(TRAIL, REACH - 5), {0, REACH - 5}, polar(CAVE, REACH - 6)};

    /** Dónde rompe la cascada, y lo que cae. */
    private static final int FALL_Z = -62, FALL = 27;
    /** El túnel: medio ancho por dentro, alto y dónde empieza la roca. */
    private static final int BORE = 2, BORE_HIGH = 5, BORE_FROM = 57;

    /** Una columna ya decidida. */
    public static final class Column {
        /** Último bloque de terreno. */
        public int top;
        /** Lo que cambia de altura por bloque: por encima de 1,7 es pared. */
        public double slope;
        /** Es sendero, y si lleva media losa encima para subir mejor. */
        public boolean path, step;
        /** El hueco que se vacía por dentro, sin contar los dos extremos: suelo y techo. Vacío si {@code roof <= floor}. */
        public int floor, roof;
        /** Lo que es ese hueco: {@code 't'} el túnel, {@code 'w'} su pared, {@code 'c'} la cueva, {@code 'r'} el río que entra en ella y 0 si no hay. */
        public char hollow;
        /** Agua desde el fondo, sin contarlo, hasta aquí. Vacía si {@code water <= bed}. */
        public int bed, water;
        /** El agua cae por delante de la pared. */
        public boolean falls;
        /** Dentro del valle: suelo del pueblo. */
        public boolean valley;
    }

    private final int seed;
    /** Altura del terreno en cada una de las {@link #MOUTHS}. */
    private final int[] mouths;
    private final double passRadius, passHeight;
    /** El sendero por fuera y por dentro: a qué radio y a qué altura va en cada grado. */
    private final double[] outRadius = new double[(int) (PASS - TRAIL) + 2], outHeight = new double[outRadius.length];
    private final double[] inRadius = new double[(int) (PASS - TRAIL_END) + 2], inHeight = new double[inRadius.length];

    public CalderaShape(int seed, int... mouths) {
        this.seed = seed;
        this.mouths = mouths;
        double[] pass = crestAt(PASS);
        passRadius = pass[0];
        passHeight = Math.floor(pass[1]);
        for (int i = 0; i < outRadius.length; i++) {
            double t = Math.min(1, i / (PASS - TRAIL)), a = TRAIL + i;
            outHeight[i] = ShapeNoise.lerp(t, mouths[0], passHeight);
            double solved = outer(a, outHeight[i]);
            // Al pie manda el terreno de fuera, y no la montaña.
            outRadius[i] = ShapeNoise.lerp(ShapeNoise.smooth(i / 24.0), REACH - 5, solved);
        }
        for (int i = 0; i < inRadius.length; i++) {
            double t = Math.min(1, i / (PASS - TRAIL_END)), a = TRAIL_END + i;
            inHeight[i] = passHeight * t;
            inRadius[i] = inner(a, inHeight[i]);
        }
        soften(outRadius);
        soften(inRadius);
    }

    private static int[] polar(double angle, double r) {
        return new int[] {(int) Math.round(Math.cos(Math.toRadians(angle)) * r), (int) Math.round(Math.sin(Math.toRadians(angle)) * r)};
    }

    private static double degrees(double x, double z) {
        double a = Math.toDegrees(Math.atan2(z, x));
        return a < 0 ? a + 360 : a;
    }

    private static void soften(double[] line) {
        double[] was = line.clone();
        for (int i = 2; i < line.length - 2; i++) line[i] = (was[i - 2] + was[i - 1] + was[i] + was[i + 1] + was[i + 2]) / 5;
    }

    // ── La montaña ────────────────────────────────────────────────────────────

    /** Altura del anillo por fuera, sin contar el valle. */
    private double ring(double x, double z) {
        double r = Math.hypot(x, z), rr = r + ShapeNoise.fbm(x / 34, z / 34, 2, seed) * 11 - 3;
        double up = Math.pow(Math.max(0, Math.min(1, (117 - rr) / 42)), 1.45);
        double peak = 61 + 24 * ShapeNoise.fbm(x / 48, z / 48, 2, seed + 7);
        peak *= 1 - 0.30 * ShapeNoise.smooth(1 - ShapeNoise.angleDist(degrees(x, z), PASS) / NOTCH);
        // Aristas que bajan desde la cumbre, y roca suelta.
        double rib = 1 - 2 * Math.abs(ShapeNoise.fbm(x / 17, z / 17, 2, seed + 13));
        return up * (peak + rib * 11 * Math.min(1, 1.5 - up) + ShapeNoise.noise(x / 5.5, z / 5.5, seed + 29) * 2.2);
    }

    /** De 0 en el valle a 1 en la cumbre. */
    private double wall(double x, double z) {
        return ShapeNoise.smooth((Math.hypot(x, z) + ShapeNoise.fbm(x / 26, z / 26, 2, seed + 41) * 4 - VALLEY - 4) / 17);
    }

    /** {@code ground}: la altura del terreno que había. */
    private double mountain(double x, double z, double ground) {
        double mine = ShapeNoise.smooth((REACH - Math.hypot(x, z)) / 24);
        return wall(x, z) * ShapeNoise.lerp(mine, ground, Math.max(ground, ring(x, z)));
    }

    private double at(double angle, double r) {
        double a = Math.toRadians(angle);
        return mountain(Math.cos(a) * r, Math.sin(a) * r, 0);
    }

    /** Dónde está la cumbre en esa dirección, y cuánto sube. */
    private double[] crestAt(double angle) {
        double best = 80, high = 0;
        for (double r = 66; r <= 100; r += 0.5) {
            double h = at(angle, r);
            if (h > high) {
                high = h;
                best = r;
            }
        }
        return new double[] {best, high};
    }

    /** A qué distancia del centro la ladera de fuera tiene esa altura. */
    private double outer(double angle, double height) {
        double from = crestAt(angle)[0];
        for (double r = from; r < REACH - 5; r += 0.25) if (at(angle, r) <= height) return r;
        return REACH - 5;
    }

    private double inner(double angle, double height) {
        double from = crestAt(angle)[0];
        for (double r = from; r > VALLEY; r -= 0.25) if (at(angle, r) <= height) return r;
        return VALLEY;
    }

    // ── Una columna ───────────────────────────────────────────────────────────

    /** {@code ground}: el último bloque del terreno que había ahí, contado desde el suelo del pueblo. */
    public Column column(int x, int z, int ground) {
        Column c = new Column();
        double h = shaped(x, z, ground, c);
        c.top = (int) Math.floor(h);
        c.step = c.path && h - c.top >= 0.5;
        c.slope = Math.max(Math.abs(shaped(x + 1, z, ground, null) - shaped(x - 1, z, ground, null)), Math.abs(shaped(x, z + 1, ground, null) - shaped(x, z - 1, ground, null))) / 2;
        c.valley = Math.hypot(x, z) <= VALLEY;
        fall(x, z, c);
        tunnel(x, z, c);
        cave(x, z, c);
        return c;
    }

    private double shaped(double x, double z, int ground, Column out) {
        double h = mountain(x, z, ground), r = Math.hypot(x, z);
        if (r <= VALLEY) return h;
        double a = degrees(x, z);
        double[] walk = null;
        if (a >= TRAIL && a <= PASS + 2) walk = nearest(a - TRAIL, r, outRadius, outHeight, walk);
        if (a >= TRAIL_END - 1 && a <= PASS + 2) walk = nearest(a - TRAIL_END, r, inRadius, inHeight, walk);
        if (walk == null) return h;
        if (walk[0] <= PATH) {
            if (out != null) out.path = true;
            return walk[1];
        }
        return ShapeNoise.lerp(ShapeNoise.smooth((walk[0] - PATH) / (PATH_BLEND - PATH)), walk[1], h);
    }

    /** El tramo de sendero más cercano: a qué distancia pasa y a qué altura. */
    private static double[] nearest(double i, double r, double[] radius, double[] height, double[] had) {
        int k = (int) Math.max(0, Math.min(radius.length - 2, Math.floor(i)));
        double t = Math.max(0, Math.min(1, i - k)), at = ShapeNoise.lerp(t, radius[k], radius[k + 1]);
        // Si el radio cambia deprisa, el camino va en diagonal y de verdad está más cerca.
        double lean = (radius[k + 1] - radius[k]) / (at * Math.PI / 180), far = Math.abs(r - at) / Math.sqrt(1 + lean * lean);
        return far > PATH_BLEND || had != null && had[0] <= far ? had : new double[] {far, ShapeNoise.lerp(t, height[k], height[k + 1])};
    }

    /** El río nace en una poza de la ladera, al norte, y cae al valle. */
    private void fall(int x, int z, Column c) {
        int wide = Math.abs(x);
        if (wide > 5 || z > -VALLEY || z < FALL_Z - 13) return;
        if (z > FALL_Z) {
            // El pie, llano hasta la pared.
            c.top = wide <= 4 ? 0 : Math.min(c.top, 2);
            c.slope = 0;
            if (wide > 3) return;
            c.bed = -3;
            c.water = 0;
            c.top = -3;
            c.falls = z == FALL_Z + 1 && wide <= 1;
            return;
        }
        c.top = Math.max(c.top, FALL + 1);
        c.slope = 9;
        if (wide > 2 || z < FALL_Z - 9 || z < FALL_Z - 5 && wide > 1) return;
        // Por encima de la poza, despejado: a lo hondo, una gruta de la que sale.
        c.bed = FALL - 3;
        c.water = FALL;
        if (z >= FALL_Z - 4) {
            c.top = FALL - 3;
            return;
        }
        c.floor = FALL;
        c.roof = Math.min(c.top - 1, FALL + 4);
        c.hollow = 'r';
    }

    /** ¿Cae dentro del túnel? {@code mouth}: a qué altura sale. */
    public static boolean isInTunnel(int x, int y, int z, int mouth) {
        int up = y - tunnelFloor(z, mouth);
        return Math.abs(x) <= BORE && z >= BORE_FROM && z <= REACH - 2 && up > 0 && up <= BORE_HIGH;
    }

    /** Por dónde va el suelo del túnel. */
    public int tunnelFloor(int z) { return tunnelFloor(z, mouths[1]); }

    private static int tunnelFloor(int z, int mouth) { return (int) Math.round(mouth * ShapeNoise.smooth((z - BORE_FROM - 6) / (double) (REACH - 12 - BORE_FROM - 6))); }

    private void tunnel(int x, int z, Column c) {
        int wide = Math.abs(x);
        if (z < BORE_FROM || z > REACH - 2 || wide > 9) return;
        int f = tunnelFloor(z);
        boolean open = !isBuried(z, f);
        if (open) {
            // La trinchera de fuera, con sus taludes.
            if (wide <= BORE + 1) c.top = f;
            else c.top = Math.min(c.top, f + (wide - BORE - 1) * 2);
            if (wide <= BORE + 1) c.slope = 0;
            c.path = false;
            c.step = false;
            return;
        }
        if (wide > BORE + 1) return;
        c.floor = f;
        c.roof = f + BORE_HIGH + 1;
        c.hollow = wide <= BORE ? 't' : 'w';
    }

    /** ¿Hay montaña de sobra encima del túnel? Lo que hay fuera se toma como a la altura de su boca. */
    private boolean isBuried(int z, int floor) {
        return Math.min(mountain(-BORE - 1, z, mouths[1]), mountain(BORE + 1, z, mouths[1])) >= floor + BORE_HIGH + 3;
    }

    /** Dónde está la boca de fuera: el último bloque con montaña encima. */
    public int portal() {
        for (int z = REACH - 2; z > BORE_FROM; z--) if (isBuried(z, tunnelFloor(z))) return z;
        return BORE_FROM;
    }

    /** La cueva por la que se marcha el río. El agua se pierde por una sima a mitad de camino, y lo demás se anda en seco. */
    private void cave(int x, int z, Column c) {
        double a = Math.toRadians(CAVE), ax = Math.cos(a), az = Math.sin(a), along = x * ax + z * az;
        if (along < VALLEY - 4 || along > REACH - 1) return;
        double side = z * ax - x * az - Math.sin((along - VALLEY) / 11) * 3.2 * ShapeNoise.smooth((along - VALLEY - 4) / 14);
        double wide = 3.6 + ShapeNoise.noise(along / 7, 3, seed + 53) * 1.1;
        if (Math.abs(side) > wide) return;
        double round = Math.sqrt(1 - side * side / (wide * wide));
        int f = (int) Math.round(mouths[2] * ShapeNoise.smooth((along - VALLEY - 22) / (REACH - 12 - VALLEY - 22)));
        boolean wet = along < VALLEY + 18 && Math.abs(side) < 1.6;
        int roof = f + 1 + (int) Math.round(2 + 3.4 * round);
        if (c.top < roof + 2) {
            // Al salir, el techo se abre.
            if (Math.hypot(x, z) > VALLEY + 1) {
                c.top = Math.min(c.top, f);
                c.slope = 1;
            }
        } else {
            c.floor = f;
            c.roof = roof;
            c.hollow = 'c';
        }
        if (!wet) return;
        c.bed = -3;
        c.water = 0;
        if (c.hollow == 'c') c.hollow = 'r';
        else c.top = -3;
    }

    // ── Preguntar ─────────────────────────────────────────────────────────────

    /** A qué altura rompe la cascada. */
    public int fall() { return FALL; }

    /** Dónde está el mirador: arriba del todo del sendero. */
    public int[] lookout() {
        int[] at = polar(PASS - 1, passRadius);
        return new int[] {at[0], (int) passHeight, at[1]};
    }

    /** Un punto del sendero, de 0 (al pie) a 1 (arriba), por fuera o por dentro: x, altura, z. */
    public int[] trail(boolean outside, double t) {
        double[] radius = outside ? outRadius : inRadius, height = outside ? outHeight : inHeight;
        double i = t * (radius.length - 2);
        int k = (int) i;
        int[] at = polar((outside ? TRAIL : TRAIL_END) + i, ShapeNoise.lerp(i - k, radius[k], radius[k + 1]));
        return new int[] {at[0], (int) Math.floor(ShapeNoise.lerp(i - k, height[k], height[k + 1])), at[1]};
    }
}
