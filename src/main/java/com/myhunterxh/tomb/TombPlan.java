package com.myhunterxh.tomb;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * El plano de una tumba: su forma, qué trampa hay en cada galería y por dónde se pasa. Sin clases de Minecraft y sin más azar que el de su semilla, así que se
 * puede recorrer fuera del juego y las notas no pueden mentir.
 *
 * <p>Se dibuja siempre igual y luego se gira: se entra hacia {@code +z} y la izquierda de quien entra es {@code +x}. La altura 0 es donde se pisa abajo, y
 * {@link #top}, donde se pisa fuera. Se baja, se va por un pasillo, se vuelve por el de al lado y una puerta escondida sale otra vez al principio.
 */
public final class TombPlan {

    /** Cómo se pasa una galería, y cuántas trampas tiene. */
    public enum Kind {
        /** Losas gastadas que se hunden. */
        SLABS(2),
        /** Agujeros en la pared: uno alto, agacharse; uno bajo, saltar. */
        DARTS(3),
        /** Suelo que no está. Solo se nota parándose. */
        AIR(2),
        /** Tres puertas, y dos son pared. */
        DOORS(1),
        /** La bola, que le salió cuadrada. */
        CUBE(1),
        /** Sin nada. Las trampas las pone otra persona. */
        BARE(0);

        public final int traps;

        Kind(int traps) { this.traps = traps; }

        public String id() { return name().toLowerCase(Locale.ROOT); }
    }

    /** Cómo se llega a un punto del camino. {@code HIDE}: ahí se espera a que pase la bola. */
    public enum Move { WALK, CROUCH, JUMP, DOOR, HIDE }

    public record Spot(double x, double z, Move move) {}

    /** En qué parte se está. */
    public enum Zone { OUT, STAIRS, HALL, GALLERY, TURN, CHAMBER, PASSAGE }

    /** De qué está hecha. {@code worn}: lo mismo, gastado. */
    public record Stone(String wall, String worn, String trim, String stairs, String old, String slab) {}

    public static final List<Stone> STONES = List.of(
            new Stone("stone_bricks", "cracked_stone_bricks", "chiseled_stone_bricks", "stone_brick_stairs", "mossy_stone_brick_stairs", "stone_brick_slab"),
            new Stone("deepslate_tiles", "cracked_deepslate_tiles", "chiseled_deepslate", "deepslate_tile_stairs", "cobbled_deepslate_stairs", "deepslate_tile_slab"),
            new Stone("polished_blackstone_bricks", "cracked_polished_blackstone_bricks", "chiseled_polished_blackstone", "polished_blackstone_brick_stairs", "blackstone_stairs", "polished_blackstone_brick_slab"));

    /** Lo ancho, largo y alto de una galería, y las vasijas del fondo. */
    public static final int WIDE = 5, LONG = 8, HIGH = 4, POTS = 5;
    /** Lo que se baja. Donde no hay hondura, se sube: la tumba va encima del suelo. */
    public static final int DEEP = 7, ABOVE = -5;
    /** El escalón que salta al salir, contando desde abajo. */
    public static final int THIRD = 3;
    /** Lo hondo del foso, y el fondo de todo. */
    private static final int PIT = 3, BASE = -5;
    private static final int TURN = 3, CELL = LONG + 1;

    /** Lo que tarda la bola en dar la vuelta, y cada cosa que hace. */
    public static final int CYCLE = 84, RUMBLE = 8, DROPS = 20, SLIDES = 30, SINKS = 60, GONE = 68;
    private static final double FROM = 6.5, TO = 1.5, HALF = 1.5, BODY = 0.3;

    /** Dónde van las vasijas, en ancho y largo de la cámara. La última no se rompe nunca. */
    private static final int[][] POT = {{0, 1}, {4, 2}, {0, 4}, {4, 5}, {0, 6}};

    public final class Gallery {
        public final int index;
        public final Kind kind;
        /** De vuelta: se anda hacia {@code -z}. */
        public final boolean back;
        final int z0;
        /** El número de la primera de sus trampas. */
        public final int first;
        /** Por dónde se pasa. Losas y aire, el lado de cada mitad; dardos, si va alto; puertas, cuál; la bola, a qué lado está cada hueco. */
        private final int[] answer;

        private Gallery(int index, Kind kind, boolean back, int z0, int first, Random random) {
            this.index = index;
            this.kind = kind;
            this.back = back;
            this.z0 = z0;
            this.first = first;
            answer = switch (kind) {
                case SLABS, AIR -> new int[] {random.nextInt(3), random.nextInt(3)};
                case DARTS -> new int[] {random.nextInt(2), random.nextInt(2), random.nextInt(2)};
                case DOORS -> new int[] {random.nextInt(3)};
                case CUBE -> new int[] {random.nextInt(2), random.nextInt(2), random.nextInt(2)};
                case BARE -> new int[0];
            };
        }

        public int answer(int i) { return answer[i]; }
        public int answers() { return answer.length; }

        /** De ancho y largo, contados por quien anda (0, a su izquierda), a los del plano, y al revés. */
        public double x(double c) { return back ? 6 + c : WIDE - c; }
        public double z(double r) { return back ? z0 + LONG - r : z0 + r; }
        public double c(double x) { return back ? x - 6 : WIDE - x; }
        public double r(double z) { return back ? z0 + LONG - z : z - z0; }
        public int cellX(int c) { return back ? 6 + c : WIDE - 1 - c; }
        public int cellZ(int r) { return back ? z0 + LONG - 1 - r : z0 + r; }

        /** La trampa que hay bajo ese punto, o -1. Solo losas y aire. */
        public int under(double c, double r) { return kind != Kind.SLABS && kind != Kind.AIR ? -1 : half((int) Math.floor(c), (int) Math.floor(r)); }

        /** A qué mitad pertenece esa losa, si es de las malas. */
        private int half(int c, int r) {
            int half = r >= 1 && r <= 3 ? 0 : r >= 5 && r < LONG ? 1 : -1;
            if (half < 0 || c < 0 || c >= WIDE) return -1;
            boolean safe = switch (answer[half]) {
                case 0 -> c <= 1;
                case 1 -> c == 2;
                default -> c >= 3;
            };
            return safe ? -1 : half;
        }

        /** Las losas de esa trampa. */
        public List<int[]> tiles(int half) {
            List<int[]> out = new ArrayList<>();
            for (int c = 0; c < WIDE; c++) for (int r = 0; r < LONG; r++) if (half(c, r) == half) out.add(new int[] {c, r});
            return out;
        }

        /** El dardo por delante del que se pasa al ir de un punto a otro, o -1. */
        public int crossed(double from, double to) {
            if (kind != Kind.DARTS) return -1;
            for (int i = 0; i < answer.length; i++) {
                double at = dart(i) + 0.5;
                if (from < at && to >= at) return i;
            }
            return -1;
        }

        public int dart(int i) { return 2 + 2 * i; }
        /** Lo mismo para los huecos donde meterse. */
        public int niche(int i) { return 2 + 2 * i; }
        /** La columna de cada puerta. */
        public int door(int i) { return 2 * i; }
        public static final int DOOR = 4;

        private double lane(int half) { return 1.5 + answer[half]; }

        /** El camino bueno, desde el arco de entrada hasta el de salida. */
        public List<Spot> way() {
            List<Spot> out = new ArrayList<>();
            go(out, 2.5, -0.5, kind == Kind.CUBE ? Move.HIDE : Move.WALK);
            switch (kind) {
                case SLABS, AIR -> {
                    go(out, lane(0), 0.5, Move.WALK);
                    go(out, lane(0), 4.5, Move.WALK);
                    go(out, lane(1), 4.5, Move.WALK);
                    go(out, lane(1), 7.6, Move.WALK);
                }
                case DARTS -> {
                    for (int i = 0; i < answer.length; i++) {
                        go(out, 2.5, dart(i) - 0.8, Move.WALK);
                        go(out, 2.5, dart(i) + 0.9, answer[i] == 1 ? Move.CROUCH : Move.JUMP);
                    }
                }
                case DOORS -> {
                    double c = door(answer[0]) + 0.5;
                    go(out, c, DOOR - 1.5, Move.WALK);
                    go(out, c, DOOR - 0.5, Move.DOOR);
                    go(out, c, DOOR + 1.5, Move.WALK);
                }
                case CUBE -> {
                    for (int i = 0; i < answer.length; i++) {
                        double side = answer[i] == 0 ? 1.5 : 3.5;
                        go(out, side, niche(i) + 0.5, Move.WALK);
                        go(out, answer[i] == 0 ? 0.5 : 4.5, niche(i) + 0.5, Move.HIDE);
                        go(out, side, niche(i) + 0.5, Move.WALK);
                    }
                }
                case BARE -> { }
            }
            go(out, 2.5, LONG + 0.5, Move.WALK);
            return out;
        }

        private void go(List<Spot> out, double c, double r, Move move) { out.add(new Spot(x(c), z(r), move)); }
    }

    public final List<Gallery> rooms;
    public final Stone stone;
    /** Lo que se pisa fuera, contado desde dentro. */
    public final int top;
    public final int steps;
    /** Sin nada que se note: ni gastado ni soplando. Solo queda fiarse de alguien. */
    public final boolean blind;
    private final int cells, end;
    private final Map<Long, String> blocks = new LinkedHashMap<>();

    /** Con esas galerías, que tienen que ser una, tres o cinco. */
    public TombPlan(long seed, List<Kind> kinds, int top, boolean blind) {
        if (kinds.size() % 2 == 0) throw new IllegalArgumentException("Las galerías van de ida y de vuelta: " + kinds);
        Random random = new Random(seed);
        this.top = top;
        this.blind = blind;
        steps = Math.abs(top);
        cells = (kinds.size() + 1) / 2;
        end = 6 + CELL * cells + TURN;
        stone = STONES.get(random.nextInt(STONES.size()));
        List<Gallery> all = new ArrayList<>();
        int first = 0;
        for (int i = 0; i < kinds.size(); i++) {
            boolean back = i >= cells;
            all.add(new Gallery(i, kinds.get(i), back, 6 + CELL * (back ? 2 * cells - 1 - i : i), first, random));
            first += kinds.get(i).traps;
        }
        rooms = List.copyOf(all);
        draw();
    }

    /** Las que tocan con esa semilla: ninguna se repite. */
    public static List<Kind> pick(long seed, int many) {
        List<Kind> all = new ArrayList<>(List.of(Kind.SLABS, Kind.DARTS, Kind.AIR, Kind.DOORS, Kind.CUBE));
        Collections.shuffle(all, new Random(seed * 31 + 7));
        return List.copyOf(all.subList(0, Math.min(many, all.size())));
    }

    /** Cuántas trampas tiene en total. */
    public int traps() { return rooms.stream().mapToInt(g -> g.kind.traps).sum(); }

    // ── Dónde está cada cosa ──────────────────────────────────────────────────

    /** Delante de la puerta. */
    public double outX() { return 2.5; }
    public double outZ() { return -steps - 1.5; }
    /** El bloque en el que está puesta: el primero de fuera. */
    public int doorX() { return 2; }
    public int doorZ() { return -steps - 2; }
    /** Hasta dónde llega por el fondo. */
    public int end() { return end; }

    public Zone zone(double x, double y, double z) {
        if (z < 0) return x >= 0 && x < WIDE && z >= -steps - 1 && y > Math.min(0, top) - 2 && y < Math.max(0, top) + 4 ? Zone.STAIRS : Zone.OUT;
        if (x < -1 || x > 12 || z > end + 1 || y < BASE || y >= HIGH + 1) return Zone.OUT;
        if (z < 6) return x < 5.5 ? Zone.HALL : Zone.PASSAGE;
        if (z >= 5 + CELL * cells) return Zone.TURN;
        return x >= 5.5 && z < 5 + CELL ? Zone.CHAMBER : Zone.GALLERY;
    }

    /** En qué galería cae ese punto, arcos aparte, o null. */
    public Gallery at(double x, double z) {
        for (Gallery g : rooms) {
            double c = g.c(x), r = g.r(z);
            if (c >= 0 && c < WIDE && r >= 0 && r < LONG) return g;
        }
        return null;
    }

    /** La galería en la que está o en cuyo arco de entrada se ha parado, o null. */
    public Gallery ahead(double x, double z) {
        Gallery in = at(x, z);
        if (in != null) return in;
        for (Gallery g : rooms) {
            double c = g.c(x), r = g.r(z);
            if (c >= 0 && c < WIDE && r >= -1 && r < 0) return g;
        }
        return null;
    }

    /** A qué altura se pisa ahí, sin contar los fosos. */
    public double floor(double x, double z) {
        if (z >= 0 || x < 0 || x >= WIDE) return z >= 0 ? 0 : top;
        if (-z >= steps) return top;
        double whole = Math.floor(-z);
        boolean far = -z - whole >= 0.5;
        // Cada escalón son dos mitades: al subir, media y entera; al bajar, al revés.
        return top > 0 ? whole + (far ? 1 : 0.5) : -whole - (far ? 0.5 : 0);
    }

    /** Lo mismo para todo lo que ocupa una persona: en una escalera se está de pie sobre lo más alto que se pisa. */
    public double stand(double x, double z) { return z > 1 ? 0 : Math.max(floor(x, z), Math.max(floor(x, z - BODY), floor(x, z + BODY))); }

    /** El escalón en el que se está, contado desde abajo, o 0. */
    public int step(double x, double z) { return z < 0 && x >= 1 && x < 4 && -z <= steps ? (int) Math.floor(-z) + 1 : 0; }

    private double chamberX(double c) { return 6 + c; }
    private double chamberZ(double r) { return 6 + LONG - r; }

    public int[] pot(int i) { return new int[] {6 + POT[i][0], 1, 6 + LONG - 1 - POT[i][1]}; }
    /** El pedestal de en medio, donde va lo que no es una vasija. */
    public int[] altar() { return new int[] {8, 0, 9}; }
    /** La puerta que se abre desde dentro, de dos tramos. */
    public List<int[]> secret() { return List.of(new int[] {8, 0, 5}, new int[] {8, 1, 5}, new int[] {5, 0, 2}, new int[] {5, 1, 2}); }

    // ── Por dónde se va ───────────────────────────────────────────────────────

    /** De la puerta al vestíbulo. */
    public List<Spot> down() { return List.of(new Spot(2.5, -steps - 0.5, Move.WALK), new Spot(2.5, 0.5, Move.WALK), new Spot(2.5, 3, Move.WALK)); }

    /** Lo que hay entre una galería y la siguiente, y de la última a la cámara. */
    public List<Spot> after(Gallery g) {
        if (g.index == cells - 1) return List.of(new Spot(2.5, end - 1.5, Move.WALK), new Spot(8.5, end - 1.5, Move.WALK));
        return List.of();
    }

    /** Dentro de la cámara, delante del pedestal. */
    public Spot front() { return new Spot(chamberX(2.5), chamberZ(2.5), Move.WALK); }

    /** De la cámara a la calle, por la puerta escondida. */
    public List<Spot> out() {
        return List.of(new Spot(chamberX(1.5), chamberZ(3), Move.WALK), new Spot(chamberX(1.5), chamberZ(6.2), Move.WALK), new Spot(8.5, 6.5, Move.WALK), new Spot(8.5, 2.5, Move.WALK),
                new Spot(2.5, 2.5, Move.WALK), new Spot(2.5, -steps - 1.5, Move.WALK));
    }

    // ── La bola ───────────────────────────────────────────────────────────────

    /** Dónde está a ese tick de su vuelta: lo largo de su centro y la altura de su base. Null, mientras no se la ve. */
    public static double[] cube(int tick) {
        int t = Math.floorMod(tick, CYCLE);
        if (t < DROPS || t >= GONE) return null;
        if (t < SLIDES) return new double[] {FROM, HIGH * (1 - (t - DROPS + 1) / (double) (SLIDES - DROPS))};
        if (t < SINKS) return new double[] {FROM + (TO - FROM) * (t - SLIDES + 1) / (SINKS - SLIDES), 0};
        return new double[] {TO, -3.2 * (t - SINKS + 1) / (GONE - SINKS)};
    }

    /** ¿Le da a quien esté ahí? */
    public static boolean hits(int tick, double c, double r, double y) {
        double[] at = cube(tick);
        return at != null && Math.abs(r - at[0]) < HALF + BODY && c > 1 - BODY && c < 4 + BODY && y < at[1] + 2 * HALF && y + 1.8 > at[1];
    }

    /** ¿Da tiempo a ir de un sitio a otro, a ese paso, sin que le dé? */
    public static boolean clear(int tick, double from, double to, double walked, double speed) {
        int takes = (int) Math.ceil(walked / speed) + 2;
        for (int t = 0; t <= takes; t++) {
            double r = from + (to - from) * Math.min(1, t / (double) Math.max(1, takes - 2));
            double[] at = cube(tick + t);
            if (at != null && Math.abs(r - at[0]) < HALF + 2 * BODY + 0.2) return false;
        }
        return true;
    }

    // ── El dibujo ─────────────────────────────────────────────────────────────

    public interface Visit { void at(int x, int y, int z, String block); }

    /** Cada bloque, sin girar. */
    public void each(Visit visit) { blocks.forEach((at, what) -> visit.at(x(at), y(at), z(at), what)); }

    public String block(int x, int y, int z) { return blocks.get(key(x, y, z)); }
    public int size() { return blocks.size(); }

    private static long key(int x, int y, int z) { return (x + 512L) << 20 | (y + 512L) << 10 | (z + 512L); }
    private static int x(long key) { return (int) (key >> 20) - 512; }
    private static int y(long key) { return (int) (key >> 10 & 1023) - 512; }
    private static int z(long key) { return (int) (key & 1023) - 512; }

    private void set(int x, int y, int z, String what) { blocks.put(key(x, y, z), what); }
    private void box(int x0, int y0, int z0, int x1, int y1, int z1, String what) { for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) set(x, y, z, what); }

    private void draw() {
        box(-1, top > 0 ? -2 : BASE, -1, 11, HIGH, end, stone.wall);
        stairs();
        room(0, 0, 4, 4);
        room(6, 0, 10, 4);
        room(0, end - TURN, 10, end - 1);
        for (int i = 0; i <= cells; i++) {
            arch(1, 5 + CELL * i);
            if (i > 0) arch(7, 5 + CELL * i);
        }
        room(6, 6, 10, 5 + LONG);
        for (Gallery g : rooms) gallery(g);
        for (int i = 0; i < POTS; i++) {
            int[] p = pot(i);
            set(p[0], 0, p[2], stone.trim);
            set(p[0], 1, p[2], "decorated_pot[facing=" + (p[0] == 6 ? "east" : "west") + "]");
        }
        lamp(2, 2);
        lamp(8, 2);
        lamp(8, 12);
        lamp(8, 7);
        lamp(5, end - 2);
    }

    private void room(int x0, int z0, int x1, int z1) { box(x0, 0, z0, x1, HIGH - 1, z1, "air"); }
    private void arch(int x, int z) { box(x, 0, z, x + 2, 2, z, "air"); }
    private void lamp(int x, int z) { set(x, HIGH - 1, z, "lantern[hanging=true]"); }

    /** La bajada, el arco de fuera y un trozo de suelo llano delante, caiga donde caiga. */
    private void stairs() {
        for (int k = 1; k <= steps + 1; k++) {
            int tread = tread(k);
            box(0, Math.min(top, 0) - 1, -k, 4, tread + 1 + HIGH, -k, stone.wall);
            box(1, tread + 1, -k, 3, tread + HIGH, -k, "air");
            if (k <= steps) tread(k, k == THIRD);
        }
        int z = -steps - 1;
        for (int x : new int[] {0, 4}) for (int y = top; y < top + HIGH; y++) set(x, y, z, stone.trim);
        box(-1, top - 2, z - 4, 5, top - 1, z - 1, stone.wall);
        box(-1, top, z - 4, 5, top + 3, z - 1, "air");
    }

    /** La altura del bloque de cada escalón. Uno más que el último es el umbral. */
    private int tread(int k) { return top > 0 ? Math.min(k, steps) - 1 : -k; }

    private void tread(int k, boolean old) { for (int x = 1; x <= 3; x++) set(x, tread(k), -k, (old ? stone.old : stone.stairs) + "[facing=" + (top > 0 ? "north" : "south") + "]"); }

    /** El escalón que salta es el siguiente. Solo en la tumba que le hacen a quien juega. */
    private boolean fourth;

    /** Pasa la trampa del último tramo al cuarto escalón, que también se ve gastado. */
    public TombPlan fourth() {
        fourth = true;
        tread(THIRD, false);
        tread(THIRD + 1, true);
        return this;
    }

    public int trick() { return fourth ? THIRD + 1 : THIRD; }

    private void gallery(Gallery g) {
        int x0 = g.back ? 6 : 0;
        room(x0, g.z0, x0 + WIDE - 1, g.z0 + LONG - 1);
        set(g.cellX(2), HIGH - 1, g.cellZ(g.kind == Kind.CUBE ? 1 : 0), "lantern[hanging=true]");
        set(g.cellX(2), HIGH - 1, g.cellZ(g.kind == Kind.CUBE ? 4 : LONG - 1), "lantern[hanging=true]");
        switch (g.kind) {
            case SLABS -> {
                for (int half = 0; half < 2; half++) for (int[] t : g.tiles(half)) set(g.cellX(t[0]), -1, g.cellZ(t[1]), blind && (t[0] + t[1]) % 2 == 0 ? stone.wall : stone.worn);
                if (blind) for (int c = 0; c < WIDE; c++) for (int r = 1; r < LONG; r++) if (r != 4 && g.half(c, r) < 0 && (c + r) % 2 != 0) set(g.cellX(c), -1, g.cellZ(r), stone.worn);
            }
            case AIR -> {
                box(x0 - 1, BASE, g.z0 - 1, x0 + WIDE, -2, g.z0 + LONG, stone.wall);
                for (int half = 0; half < 2; half++) for (int[] t : g.tiles(half)) {
                    box(g.cellX(t[0]), -PIT, g.cellZ(t[1]), g.cellX(t[0]), -2, g.cellZ(t[1]), "air");
                    set(g.cellX(t[0]), -PIT - 1, g.cellZ(t[1]), "hay_block");
                }
            }
            case DARTS -> {
                for (int i = 0; i < g.answers(); i++) for (int y = 0; y < 2; y++) {
                    if (!blind && y != g.answer(i)) continue;
                    // Por la izquierda de quien anda: el agujero mira hacia él.
                    set(g.cellX(-1), y, g.cellZ(g.dart(i)), "dispenser[facing=" + (g.back ? "east" : "west") + "]");
                }
            }
            case DOORS -> {
                for (int c = 0; c < WIDE; c++) for (int y = 0; y < HIGH; y++) set(g.cellX(c), y, g.cellZ(Gallery.DOOR), stone.wall);
                for (int i = 0; i < 3; i++) {
                    for (int y = 0; y < 2; y++) set(g.cellX(g.door(i)), y, g.cellZ(Gallery.DOOR), door(g, y, false));
                    set(g.cellX(g.door(i)), 2, g.cellZ(Gallery.DOOR), stone.trim);
                    if (blind || i == g.answer(0)) set(g.cellX(g.door(i)), -1, g.cellZ(Gallery.DOOR - 1), stone.slab + "[type=bottom]");
                }
            }
            case CUBE -> {
                for (int r = 0; r < LONG; r++) for (int side = 0; side < 2; side++) {
                    boolean open = false;
                    for (int i = 0; i < g.answers(); i++) open |= r == g.niche(i) && side == g.answer(i);
                    for (int y = 0; y < HIGH; y++) if (!open || y == HIGH - 1) set(g.cellX(side == 0 ? 0 : WIDE - 1), y, g.cellZ(r), y == 1 ? stone.trim : stone.wall);
                }
            }
            case BARE -> { }
        }
    }

    /** Media puerta de madera, cerrada o abierta. */
    public String door(Gallery g, int y, boolean open) { return "dark_oak_door[facing=" + (g.back ? "north" : "south") + ",half=" + (y == 0 ? "lower" : "upper") + ",hinge=left,open=" + open + "]"; }
}
