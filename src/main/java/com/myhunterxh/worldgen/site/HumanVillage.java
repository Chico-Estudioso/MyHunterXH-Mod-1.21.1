package com.myhunterxh.worldgen.site;

import com.myhunterxh.dimension.ShapeNoise;
import com.myhunterxh.dimension.continent.Brush.Paint;
import com.myhunterxh.dimension.continent.Hollow;

import static com.myhunterxh.worldgen.site.SitePen.of;
import static com.myhunterxh.worldgen.site.SitePen.stair;
import static com.myhunterxh.worldgen.site.SitePen.top;

/**
 * La aldea de los humanos: piedra y pizarra en el fondo de una hoya, con nidos en todas partes. Se entra por el norte, por un callejón entre peñas;
 * en medio, la piedra donde se pelea; alrededor, dos bancales con las casas, y al sur, la del Huésped. El terreno es de {@link Hollow}.
 */
final class HumanVillage {

    private static final Hollow LAND = Hollow.HUMANA;
    private static final int LOW = Hollow.LOW, HIGH = Hollow.HIGH;

    private static final Paint WALL = of("cobblestone", "andesite", "stone", "cobblestone", "stone_bricks", "mossy_cobblestone", "tuff");
    private static final Paint RUBBLE = of("cobblestone", "andesite", "cobblestone", "stone", "tuff", "cobblestone", "andesite");
    private static final Paint ROAD = of("cobblestone", "andesite", "gravel", "stone", "mossy_cobblestone", "cobblestone", "gravel");
    private static final Paint ROCK = of("stone", "andesite", "stone", "tuff", "cobblestone", "stone");
    private static final Paint TWIGS = of("mangrove_roots", "mangrove_roots", "muddy_mangrove_roots");
    private static final Paint BARK = of("dark_oak_wood", "dark_oak_wood", "dark_oak_wood", "stripped_dark_oak_wood");

    /** Una casa: planta baja, postes, planta alta, barandilla y canto del tejado. */
    private record Style(Paint low, String post, Paint high, String rail, String trim, String door, String shutter) {}

    private static final Style[] STYLES = {
            new Style(RUBBLE, "stripped_spruce_log", of("calcite", "calcite", "white_terracotta", "calcite"), "spruce_fence", "spruce_stairs", "spruce_door", "spruce_trapdoor"),
            new Style(of("stone_bricks", "cobblestone", "andesite", "stone_bricks", "cracked_stone_bricks"), "stripped_dark_oak_log", RUBBLE, "dark_oak_fence", "dark_oak_stairs", "dark_oak_door", "dark_oak_trapdoor"),
            new Style(of("tuff", "andesite", "cobblestone", "tuff_bricks", "tuff"), "stripped_spruce_log", of("spruce_planks"), "spruce_fence", "dark_oak_stairs", "spruce_door", "dark_oak_trapdoor")};

    private HumanVillage() {}

    static void draw(SitePen p) {
        ledges(p);
        ground(p);
        stone(p);
        steps(p);
        lane(p);
        stream(p);
        // El bancal de abajo.
        forge(p.turned(24, LOW, -13, 3));
        p.post(27, -17, LOW, HIGH, "cobblestone"); // la esquina del bancal que se llevaba
        house(p, 12, LOW, -24, 2, 0);
        house(p, -12, LOW, -24, 2, 1);
        house(p, -24, LOW, -13, 1, 2);
        granary(p.turned(-25, LOW, 13, 1));
        house(p, -12, LOW, 24, 0, 0);
        house(p, 12, LOW, 24, 0, 1);
        table(p.turned(24, LOW, 13, 3));
        // El de arriba, contra la pared.
        house(p, 39, HIGH, -13, 3, 1);
        house(p, 39, HIGH, 13, 3, 2);
        house(p, 28, HIGH, -30, 2, 2);
        house(p, 13, HIGH, -40, 2, 0);
        house(p, -39, HIGH, -13, 1, 0);
        house(p, -28, HIGH, -30, 2, 1);
        garden(p.turned(-14, HIGH, -40, 2));
        garden(p.turned(-39, HIGH, 11, 1));
        greatTree(p);
        for (int[] at : new int[][] {{26, 24, 6}, {31, 28, 5}, {24, 31, 7}, {16, 38, 5}, {-15, 39, 6}, {-41, -1, 5}}) dogwood(p, at[0], HIGH, at[1], at[2]);
        hall(p.turned(0, HIGH, 40, 0));
        lamps(p);
        people(p);
    }

    // ── El suelo ──────────────────────────────────────────────────────────────

    /** Cada columna, a su altura exacta: el generador solo las deja cerca. */
    private static void ground(SitePen p) {
        int far = Hollow.RIM + 9;
        for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) {
            int level = LAND.level(x, z), had = LAND.ground(x, z);
            boolean lane = z < 0 && z >= Hollow.GATE && Math.abs(x) <= Hollow.LANE;
            if (level == Hollow.WALL) {
                // A los lados del callejón, la roca sube a plomo.
                if (z < 0 && z >= Hollow.GATE - 4 && Math.abs(x) <= Hollow.LANE + 5) {
                    int high = 13 + (int) (4 * ShapeNoise.fbm(x / 5.0, z / 5.0, 2, 41)) + Math.abs(x);
                    for (int y = Math.min(had, 0) - 2; y <= high; y++) p.set(x, y, z, ROCK.at(x, y, z));
                }
                continue;
            }
            int lowest = level;
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) lowest = Math.min(lowest, LAND.level(x + d[0], z + d[1]));
            for (int y = level + 1; y <= Math.max(had, lane ? 60 : had); y++) p.set(x, y, z, SitePen.AIR);
            for (int y = Math.min(had, lowest) - 2; y < level; y++) p.set(x, y, z, lowest < level && y >= lowest ? WALL.at(x, y, z) : y > level - 4 ? "dirt" : ROCK.at(x, y, z));
            p.set(x, level, z, lowest < level ? "stone_bricks" : skin(x, z, level));
            // Un pretil bajo en el borde, para que nadie se caiga mirando la pelea.
            if (lowest < level && !gap(x, z)) p.set(x, level + 1, z, (x + z & 3) == 0 ? "cobblestone_wall" : SitePen.chance(x, 1, z) < 0.5 ? "stone_brick_wall" : "cobblestone_wall");
        }
    }

    /** Las repisas de la pared: hierba donde se sostiene, algún pino y nidos. Lo demás es la roca que deja el generador. */
    private static void ledges(SitePen p) {
        int far = 92;
        int[][] land = new int[2 * far + 1][2 * far + 1];
        for (int x = -far; x <= far; x++) for (int z = -far; z <= far; z++) land[x + far][z + far] = LAND.ground(x, z);
        // Los pinos y los nidos van primero: así no se comen la ladera.
        for (boolean trees : new boolean[] {true, false}) for (int x = 1 - far; x < far; x++) for (int z = 1 - far; z < far; z++) {
            if (Math.hypot(x, z) > far || LAND.level(x, z) != Hollow.WALL || z < 0 && Math.abs(x) <= 9 && z > Hollow.GATE - 6) continue;
            int y = land[x + far][z + far], steep = 0;
            for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) steep = Math.max(steep, Math.abs(land[x + d[0] + far][z + d[1] + far] - y));
            double luck = SitePen.chance(x, 7, z);
            if (steep > 1 || luck < 0.1) continue;
            double grows = SitePen.chance(z, 8, x);
            boolean tree = Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0 && grows < 0.16;
            boolean nest = !tree && Math.floorMod(x, 6) == 2 && Math.floorMod(z, 6) == 2 && grows < 0.14;
            if (trees) {
                if (tree) spruce(p, x, y, z, 5 + (int) (grows * 30));
                else if (nest) nest(p, x, y + 1, z);
                continue;
            }
            p.set(x, y, z, luck < 0.22 ? "moss_block" : luck < 0.28 ? "coarse_dirt" : "grass_block");
            if (!tree && !nest && grows < 0.2) p.set(x, y + 1, z, grows < 0.06 ? "fern" : "short_grass");
        }
    }

    private static void spruce(SitePen p, int x, int y, int z, int high) {
        for (int i = 2; i <= high + 1; i++) {
            double r = i > high ? 0.5 : (high - i) * 0.34 + (i % 2 == 0 ? 1.3 : 0.6);
            p.round.disc(x, z, 0, r, y + i, y + i, of("spruce_leaves[persistent=true]"));
        }
        p.post(x, z, y + 1, y + high, "spruce_log");
    }

    /** Por ahí se sube o pasa el agua. */
    private static boolean gap(int x, int z) { return Math.abs(x) <= 2 && z > 0 || Math.abs(z) <= 2 && Math.abs(x) > 12; }

    private static String skin(int x, int z, int level) {
        double r = Math.hypot(x, z), luck = SitePen.chance(x, level, z);
        if (level == 0) return ROAD.at(x, 0, z);
        double walk = level == LOW ? 19.4 : 33.4;
        if (r < walk + 1.1 * ShapeNoise.noise(x / 4.0, z / 4.0, 9) + 0.6 || Math.abs(x) <= 2 && z > 0 || Math.abs(z) <= 2 && x < 0) return luck < 0.85 ? ROAD.at(x, level, z) : "coarse_dirt";
        return luck < 0.06 ? "coarse_dirt" : luck < 0.12 ? "moss_block" : "grass_block";
    }

    /** La piedra: un redondel gastado de tanto pelear encima, y dos gradas para mirar. */
    private static void stone(SitePen p) {
        p.round.disc(0, 0, 0, 9.4, 0, 0, (x, y, z) -> {
            double r = Math.hypot(x, z), luck = SitePen.chance(x, 3, z);
            if (r > 8.5) return "polished_deepslate";
            if (r > 7.6) return luck < 0.3 ? "cracked_stone_bricks" : "stone_bricks";
            // Lo más gastado, en medio.
            return luck < 0.12 ? "cracked_stone_bricks" : r + luck * 3 < 5 ? "smooth_stone" : luck < 0.6 ? "polished_andesite" : "andesite";
        });
        // Un ala a cada lado, casi borrada.
        for (int i = 0; i < 5; i++) for (int j = 0; j <= 4 - i; j++) {
            if (SitePen.chance(i, 5, j) < 0.2) continue;
            p.set(2 + i, 0, -2 + j + i / 2, "deepslate_tiles");
            p.set(-2 - i, 0, -2 + j + i / 2, "deepslate_tiles");
        }
        for (int x = -13; x <= 13; x++) for (int z = -13; z <= 13; z++) {
            double r = Math.hypot(x, z);
            if (r < 10.5 || r > 12.6 || Math.abs(x) <= 2 || Math.abs(z) <= 2) continue;
            String up = Math.abs(x) > Math.abs(z) ? x > 0 ? "east" : "west" : z > 0 ? "south" : "north";
            p.set(x, 1, z, r < 11.5 ? stair("stone_brick_stairs", up) : "stone_bricks");
            if (r >= 11.5 && r < 12.6) p.set(x, 2, z, SitePen.chance(x, 2, z) < 0.7 ? "stone_brick_slab" : null);
        }
        // Cuatro estandartes de quien ha ganado más veces.
        for (int sx = -1; sx <= 1; sx += 2) for (int sz = -1; sz <= 1; sz += 2) {
            int x = sx * 10, z = sz * 10;
            p.set(x, 1, z, "polished_deepslate");
            p.post(x, z, 2, 6, "stripped_dark_oak_log");
            p.set(x, 7, z, "dark_oak_slab");
            p.box(x - sx, 6, z, x - sx, 6, z, "black_wall_banner[facing=" + (sx > 0 ? "west" : "east") + "]");
        }
    }

    /** Las escaleras del sur y del oeste, de la plaza a lo alto. */
    private static void steps(SitePen p) {
        for (int side = 0; side < 2; side++) {
            // Al sur y al oeste.
            SitePen s = p.turned(0, 0, 0, side);
            flight(s, 14, 0, LOW);
            flight(s, 27, LOW, HIGH);
        }
    }

    private static void flight(SitePen p, int z, int from, int to) {
        for (int i = 0; i < to - from; i++) {
            int y = from + 1 + i, at = z + i;
            p.clear(-2, y + 1, at, 2, y + 3, at);
            p.box(-2, y, at, 2, y, at, stair(SitePen.chance(at, y, 3) < 0.5 ? "cobblestone_stairs" : "stone_brick_stairs", "south"));
            if (y > from + 1) p.box(-2, from + 1, at, 2, y - 1, at, WALL);
            for (int x = -3; x <= 3; x += 6) {
                p.box(x, from + 1, at, x, y, at, WALL);
                p.set(x, y + 1, at, "cobblestone_wall");
            }
        }
        for (int x = -3; x <= 3; x += 6) {
            p.set(x, from + 1, z - 1, "stone_bricks");
            p.set(x, from + 2, z - 1, "lantern");
        }
    }

    // ── La entrada ────────────────────────────────────────────────────────────

    /** El callejón, el puente que lo cruza y la puerta enorme, que se cierra desde dentro. */
    private static void lane(SitePen p) {
        int z = Hollow.GATE;
        for (int x = -8; x <= 8; x++) for (int y = 0; y <= 15; y++) {
            int wide = Math.abs(x);
            if (y > 12 && wide > 6) continue;
            for (int d = 0; d <= 1; d++) p.set(x, y, z - d, wide == 4 || wide == 8 ? "deepslate_bricks" : y == 0 ? "polished_deepslate" : WALL.at(x, y, z - d));
        }
        // Las hojas: tablones, herrajes y la tranca.
        for (int x = -3; x <= 3; x++) for (int y = 1; y <= 9; y++) {
            int wide = Math.abs(x);
            if (wide == 3 && y == 9 || wide >= 2 && y > 9) continue;
            p.set(x, y, z, y == 2 || y == 7 ? "iron_block" : wide == 0 ? "dark_oak_log" : (x & 1) == 0 ? "dark_oak_planks" : "stripped_dark_oak_log");
        }
        p.box(-3, 5, z + 1, 3, 5, z + 1, "spruce_log[axis=x]");
        p.both(() -> {
            p.set(4, 5, z + 1, "polished_blackstone");
            p.set(4, 4, z + 1, "polished_blackstone");
            p.set(3, 1, z + 2, "barrel[facing=up]");
            p.hang(3, 9, z + 1, 1, "lantern");
            // Dos cuervos de piedra encima.
            p.box(6, 13, z, 6, 15, z, "polished_deepslate");
        });
        // La garita de quien vigila, en lo alto.
        p.box(-5, 13, z - 1, 5, 13, z + 1, "spruce_planks");
        p.both(() -> {
            p.post(5, z - 1, 14, 16, "stripped_spruce_log");
            p.post(5, z + 1, 14, 16, "stripped_spruce_log");
            p.box(1, 14, z + 1, 4, 14, z + 1, "spruce_fence");
            p.box(1, 14, z - 1, 4, 14, z - 1, "spruce_fence");
        });
        p.set(0, 14, z - 1, "spruce_fence");
        p.set(0, 14, z + 1, "spruce_fence");
        p.gable(-6, z - 2, 6, z + 2, 17, 1, true, "deepslate_tile_stairs", "spruce_stairs", "deepslate_tile_slab", of("spruce_planks"));
        p.set(-3, 14, z, "hay_block");
        p.set(3, 14, z, "barrel[facing=up]");
        nest(p, 0, 20, z);
        // Se sube desde el bancal de arriba.
        for (int y = HIGH + 1; y <= 13; y++) {
            p.box(6, y, z + 1, 6, y, z + 5, SitePen.AIR);
            p.set(6, y, z + 2, "ladder[facing=south]");
        }
        p.box(6, 0, z + 1, 6, 13, z + 1, WALL);
        p.box(5, HIGH, z + 2, 7, HIGH, z + 6, ROAD);
        p.clear(5, HIGH + 1, z + 3, 7, 16, z + 6);
        p.set(6, 14, z + 1, SitePen.AIR);
        p.set(5, 14, z, SitePen.AIR);
        // El puente.
        for (int x = -6; x <= 6; x++) {
            int under = Math.abs(x) >= 3 ? 7 : 8;
            p.box(x, under, -36, x, HIGH, -33, (a, y, b) -> y == HIGH ? ROAD.at(a, y, b) : WALL.at(a, y, b));
            p.clear(x, HIGH + 1, -36, x, HIGH + 3, -33);
            if (Math.abs(x) <= 4) for (int b = -36; b <= -33; b += 3) p.set(x, HIGH + 1, b, Math.abs(x) % 4 == 0 ? "stone_bricks" : "stone_brick_wall");
        }
        p.both(() -> {
            p.set(4, HIGH + 2, -36, "lantern");
            p.set(4, HIGH + 2, -33, "lantern");
            p.set(2, 6, -34, "black_wall_banner[facing=north]");
        });
        p.hang(0, 7, -34, 1, "lantern");
        for (int at = -46; at < -18; at += 7) p.both(new Lamp(p, at));
    }

    /** Una lámpara en la pared del callejón. */
    private record Lamp(SitePen p, int z) implements Runnable {
        @Override
        public void run() {
            p.set(4, 4, z, "polished_deepslate");
            p.set(3, 4, z, "spruce_fence[east=true]");
            p.set(3, 3, z, "lantern[hanging=true]");
        }
    }

    // ── El agua ───────────────────────────────────────────────────────────────

    /** Sale de la peña, al este, y baja de bancal en bancal hasta la plaza. */
    private static void stream(SitePen p) {
        p.round.disc(44, 0, 0, 3.4, HIGH, HIGH, of("water"));
        p.round.disc(44, 0, 0, 3.4, HIGH - 1, HIGH - 1, of("gravel", "clay", "stone"));
        p.round.disc(44, 0, 3.4, 4.6, HIGH, HIGH, (x, y, z) -> x < 42 && z == 0 ? null : of("mossy_cobblestone", "moss_block", "stone").at(x, y, z));
        p.round.disc(44, 0, 0, 4.6, HIGH + 1, HIGH + 20, of(SitePen.AIR));
        // La peña por la que cae.
        for (int y = HIGH; y <= HIGH + 24; y++) for (int z = -3; z <= 3; z++) for (int x = 48; x <= 53; x++) if (x > 48 || Math.abs(z) > 1) p.set(x, y, z, ROCK.at(x, y, z));
        for (int z = -1; z <= 1; z++) p.box(48, HIGH + 1, z, 48, HIGH + 23 - Math.abs(z), z, "water[level=8]");
        p.box(49, HIGH + 24, -1, 52, HIGH + 24, 1, "water");
        gutter(p, 32, 41, HIGH);
        p.box(31, LOW + 1, -1, 31, HIGH, 1, "water[level=8]");
        gutter(p, 18, 31, LOW);
        p.box(17, 1, -1, 17, LOW, 1, "water[level=8]");
        p.round.disc(16, 0, 0, 3.4, 0, 0, (x, y, z) -> x <= 17 ? "water" : null);
        p.round.disc(16, 0, 3.4, 4.4, 1, 1, (x, y, z) -> x <= 16 ? "stone_brick_slab" : null);
        // Pasarelas.
        for (int z = -2; z <= 2; z++) {
            p.box(24, LOW + 1, z, 26, LOW + 1, z, Math.abs(z) == 2 ? stair("spruce_stairs", z > 0 ? "north" : "south") : top("spruce_slab"));
            p.box(34, HIGH + 1, z, 36, HIGH + 1, z, Math.abs(z) == 2 ? stair("spruce_stairs", z > 0 ? "north" : "south") : top("spruce_slab"));
        }
    }

    private static void gutter(SitePen p, int x1, int x2, int y) {
        p.box(x1, y - 1, -1, x2, y - 1, 1, of("gravel", "stone", "clay"));
        p.box(x1, y, -1, x2, y, 1, "water");
        for (int z = -2; z <= 2; z += 4) p.box(x1, y, z, x2, y, z, of("stone_bricks", "mossy_stone_bricks", "stone_bricks", "cracked_stone_bricks"));
    }

    // ── Las casas ─────────────────────────────────────────────────────────────

    /** Planta baja de piedra, galería de madera en la de arriba y tejado de pizarra, con su nido. */
    private static void house(SitePen all, int cx, int cy, int cz, int quarter, int kind) {
        SitePen p = all.turned(cx, cy, cz, quarter);
        Style s = STYLES[kind];
        int w = 4, n = -4, b = 3;
        p.box(-w, 0, n, w, 0, b, "cobblestone");
        p.clear(-w, 1, n - 1, w, 9, b);
        p.box(-w + 1, 0, n + 1, w - 1, 0, b - 1, "spruce_planks");
        for (int y = 1; y <= 8; y++) {
            int h = y;
            p.walls(-w, y, n, w, y, b, (x, a, z) -> {
                boolean corner = Math.abs(x) == w && (z == n || z == b), side = Math.abs(x) == w;
                int along = side ? z : x;
                if (h == 4) return s.post + "[axis=" + (side ? "z" : "x") + "]";
                if (h > 4 && (corner || along % 4 == 0 && !side && z == n)) return s.post;
                if (corner) return "stone_bricks";
                boolean pane = side ? z == -1 || z == 0 : Math.abs(x) == 2;
                if (pane && (h == 2 || h == 6 || h == 7)) return z == n && h > 4 && Math.abs(x) == 2 ? "glass_pane" : "glass_pane";
                return (h < 4 ? s.low : s.high).at(x, a, z);
            });
        }
        p.box(-w + 1, 4, n + 1, w - 1, 4, b - 1, "spruce_planks");
        // Por abajo se entra; arriba se sale a la galería.
        p.door(0, 1, n, s.door, "south", "left");
        p.door(0, 5, n, s.door, "south", "left");
        p.box(-w, 4, n - 1, w, 4, n - 1, top("spruce_slab"));
        p.box(-w, 5, n - 1, w, 5, n - 1, s.rail);
        p.both(() -> {
            p.post(w, n - 1, 1, 3, s.rail);
            p.post(w, n - 1, 5, 8, s.rail);
            p.set(w - 1, 2, n - 1, null);
        });
        for (int z = -2; z <= 1; z += 3) for (int x = -w - 1; x <= w + 1; x += 2 * w + 2) p.set(x, 2, z, s.shutter + "[open=true,facing=" + (x < 0 ? "west" : "east") + "]");
        int ridge = p.gable(-w - 1, n - 2, w + 1, b + 1, 9, 1, false, "deepslate_tile_stairs", s.trim, "deepslate_tile_slab", kind == 0 ? of("calcite") : s.high);
        // La chimenea, por un lado.
        p.post(w - 1, b, 1, ridge + 1, "cobblestone");
        p.set(w - 1, 1, b - 1, "campfire[lit=true]");
        p.box(w - 2, 1, b - 1, w - 2, 2, b - 1, "cobblestone");
        p.box(w - 1, 3, b - 1, w - 1, ridge, b - 1, "cobblestone");
        p.set(w - 1, ridge + 2, b, "cobblestone_wall");
        if (SitePen.chance(cx, 2, cz) < 0.75) nest(p, 0, ridge, kind == 1 ? n : b - 2);
        p.set(-3, 1, b - 1, "barrel[facing=up]");
        p.set(-3, 1, b - 2, "crafting_table");
        p.set(-2, 1, 0, "spruce_fence");
        p.set(-2, 2, 0, "spruce_pressure_plate");
        p.set(-3, 1, 0, stair("spruce_stairs", "west"));
        p.set(-3, 5, b - 1, "gray_bed[facing=south,part=head]");
        p.set(-3, 5, b - 2, "gray_bed[facing=south,part=foot]");
        p.set(-2, 5, b - 1, "chest[facing=north]");
        p.box(3, 1, -2, 3, 4, -2, "ladder[facing=west]");
        p.set(3, 5, -2, SitePen.AIR);
        p.hang(0, 4, 0, 0, "lantern");
        p.box(-w, 9, 0, w, 9, 0, s.post + "[axis=x]"); // la viga de la que cuelga el de arriba
        p.hang(0, 9, 0, 0, "lantern");
        p.set(w - 1, 4, n - 1, "spruce_planks");
        p.set(w - 1, 3, n - 1, "lantern[hanging=true]");
        p.set(-w, 1, n - 1, SitePen.chance(cz, 1, cx) < 0.5 ? "potted_fern" : "composter");
    }

    /** La fragua: un tejadillo delante de la casa de la herrera, con el yunque que usa de taburete. */
    private static void forge(SitePen p) {
        p.box(-5, 0, -4, 5, 0, 4, of("polished_deepslate", "deepslate_bricks", "cobbled_deepslate"));
        p.clear(-5, 1, -4, 5, 8, 4);
        p.walls(-5, 1, 0, 5, 5, 4, (x, y, z) -> z == 0 && Math.abs(x) <= 2 && y <= 3 ? SitePen.AIR : Math.abs(x) == 5 && (z == 0 || z == 4) ? "deepslate_bricks" : y == 5 ? "stripped_dark_oak_log[axis=" + (Math.abs(x) == 5 ? "z" : "x") + "]" : y == 3 && (Math.abs(x) == 3 || Math.abs(x) == 5 && z == 2) ? "iron_bars" : RUBBLE.at(x, y, z));
        p.both(() -> p.post(5, -4, 1, 4, "stripped_dark_oak_log"));
        p.box(-5, 5, -4, 5, 5, -4, "stripped_dark_oak_log[axis=x]");
        p.gable(-6, -5, 6, 5, 6, 1, true, "deepslate_tile_stairs", "dark_oak_stairs", "deepslate_tile_slab", RUBBLE);
        // El hogar, con su campana.
        p.box(2, 1, 2, 4, 1, 3, "blackstone");
        p.set(3, 1, 2, "myhunterxh:nen_forge");
        p.box(2, 2, 3, 4, 3, 3, (x, y, z) -> x == 3 && y == 2 ? "magma_block" : "blackstone");
        p.post(3, 3, 4, 12, "cobbled_deepslate");
        p.set(3, 13, 3, "campfire[lit=true,signal_fire=true]");
        p.set(0, 1, -2, "anvil[facing=east]");
        p.set(-2, 1, -2, "anvil[facing=north]");
        p.set(-3, 1, -3, "water_cauldron[level=3]");
        p.set(3, 1, -2, "grindstone[face=floor,facing=north]");
        p.set(4, 1, -3, "barrel[facing=up]");
        p.box(-4, 1, 3, -3, 1, 3, "smithing_table");
        p.set(-4, 1, 1, "blast_furnace[facing=east,lit=true]");
        p.npc(1, 1, -3, "smith", 180);
        p.box(-5, 5, -2, 5, 5, -2, "stripped_dark_oak_log[axis=x]");
        p.hang(0, 5, -2, 1, "lantern");
        p.box(-4, 5, 2, 4, 5, 2, "stripped_dark_oak_log[axis=x]");
        p.hang(0, 5, 2, 0, "lantern");
    }

    /** El hórreo: en alto, sobre cuatro pilares con su losa, para que no suban los ratones. */
    private static void granary(SitePen p) {
        for (int x = -3; x <= 3; x += 3) for (int z = -3; z <= 3; z += 6) {
            p.post(x, z, 1, 2, "stone_brick_wall");
            p.set(x, 3, z, "smooth_stone_slab[type=top]");
        }
        p.box(-4, 4, -4, 4, 4, 4, "spruce_planks");
        p.clear(-4, 5, -4, 4, 8, 4);
        p.walls(-3, 5, -3, 3, 7, 3, (x, y, z) -> Math.abs(x) == 3 && Math.abs(z) == 3 ? "stripped_spruce_log" : y == 7 ? "stripped_spruce_log[axis=" + (Math.abs(x) == 3 ? "z" : "x") + "]" : (x + z & 1) == 0 ? "spruce_planks" : "stripped_spruce_wood");
        p.walls(-4, 5, -4, 4, 5, 4, (x, y, z) -> z == -4 && Math.abs(x) <= 1 ? null : "spruce_fence");
        p.door(0, 5, -3, "spruce_door", "south", "left");
        p.hip(-5, -5, 5, 5, 8, "deepslate_tile_stairs", "deepslate_tiles", 9);
        for (int i = 0; i < 4; i++) p.box(-1, 1 + i, -8 + i, 1, 1 + i, -8 + i, stair("cobblestone_stairs", "south"));
        for (int i = 1; i < 4; i++) p.box(-1, 1, -8 + i, 1, i, -8 + i, WALL);
        for (int[] at : new int[][] {{-2, 5, 2}, {-1, 5, 2}, {-2, 6, 2}, {2, 5, 2}, {2, 5, 1}}) p.set(at[0], at[1], at[2], "hay_block[axis=y]");
        p.set(1, 5, 2, "barrel[facing=up]");
        p.box(-3, 8, 0, 3, 8, 0, "stripped_spruce_log[axis=x]");
        p.hang(0, 8, 0, 0, "lantern");
        // Debajo, leña.
        p.box(-2, 1, 1, 2, 1, 2, "spruce_log[axis=x]");
        p.box(-1, 2, 2, 1, 2, 2, "spruce_log[axis=x]");
        nest(p, 0, 13, 0);
    }

    /** Donde cenan todos: dos mesas largas bajo un emparrado. */
    private static void table(SitePen p) {
        p.box(-5, 0, -4, 5, 0, 4, of("cobblestone", "andesite", "polished_andesite", "stone"));
        p.clear(-5, 1, -4, 5, 6, 4);
        for (int x = -5; x <= 5; x += 5) for (int z = -4; z <= 4; z += 8) p.post(x, z, 1, 4, "stripped_spruce_log");
        for (int x = -6; x <= 6; x++) for (int z = -5; z <= 5; z++) {
            if (x % 5 == 0 || z % 4 == 0) p.set(x, 5, z, "stripped_spruce_log[axis=" + (x % 5 == 0 ? "z" : "x") + "]");
            else if (SitePen.chance(x, 5, z) < 0.72) p.set(x, 5, z, SitePen.chance(z, 5, x) < 0.25 ? "flowering_azalea_leaves[persistent=true]" : "azalea_leaves[persistent=true]");
        }
        Kit.table(p, -4, 4, 1, -2, "spruce_slab", "spruce_stairs");
        Kit.table(p, -4, 4, 1, 2, "spruce_slab", "spruce_stairs");
        for (int x = -3; x <= 3; x += 3) {
            p.set(x, 2, -2, "candle[candles=3,lit=true]");
            p.set(x, 2, 2, x == 0 ? "cake" : "candle[candles=2,lit=true]");
        }
        for (int x = -3; x <= 3; x += 6) p.hang(x, 5, 0, 1, "lantern");
        // La olla.
        p.set(5, 1, 0, "campfire[lit=true]");
        p.set(5, 2, 0, "cauldron");
    }

    private static void garden(SitePen p) {
        p.box(-4, 0, -3, 4, 0, 3, (x, y, z) -> x == 0 ? "gravel" : Math.abs(x) == 4 || Math.abs(z) == 3 ? "cobblestone" : Math.abs(x) == 2 && z == 0 ? "water" : "farmland[moisture=7]");
        p.box(-3, 1, -2, 3, 1, 2, (x, y, z) -> x == 0 || Math.abs(x) == 2 && z == 0 ? null : x < 0 ? SitePen.chance(x, 1, z) < 0.9 ? "carrots[age=7]" : null : "wheat[age=" + (4 + (int) (SitePen.chance(x, 2, z) * 4)) + "]");
        p.walls(-4, 1, -3, 4, 1, 3, (x, y, z) -> x == 0 && z == -3 ? null : "spruce_fence");
        // Un espantapájaros, que aquí no asusta a nadie.
        p.set(3, 1, 2, "spruce_fence");
        p.set(3, 2, 2, "hay_block");
        p.set(3, 3, 2, "carved_pumpkin[facing=north]");
    }

    // ── La del Huésped ────────────────────────────────────────────────────────

    /** La más grande y la más triste: una cama sin deshacer, y una percha de la que cuelgan plumas. */
    private static void hall(SitePen p) {
        int w = 7, n = -5, b = 5;
        p.box(-w - 1, 0, n - 2, w + 1, 0, b + 1, of("polished_andesite", "andesite", "stone_bricks"));
        p.clear(-w - 1, 1, n - 2, w + 1, 16, b + 1);
        p.box(-w + 1, 0, n + 1, w - 1, 0, b - 1, "dark_oak_planks");
        p.walls(-w, 1, n, w, 6, b, (x, y, z) -> {
            boolean side = Math.abs(x) == w;
            int along = side ? Math.floorMod(z - n, 5) : Math.floorMod(x + w, 7);
            if (side && (z == n || z == b) || !side && along == 0) return "stripped_dark_oak_log";
            if (y == 6) return "stripped_dark_oak_log[axis=" + (side ? "z" : "x") + "]";
            if (y >= 3 && y <= 4 && (side ? along == 2 || along == 3 : along == 3 || along == 4) && z != b) return "glass_pane";
            return y == 1 ? "deepslate_bricks" : RUBBLE.at(x, y, z);
        });
        // La fachada es el hastial: dos alas abiertas.
        int top = p.gable(-w - 2, n - 3, w + 2, b + 2, 7, 2, false, "deepslate_tile_stairs", "dark_oak_stairs", "deepslate_tile_slab", RUBBLE);
        p.both(() -> {
            p.post(w + 1, n - 2, 1, 7, "stripped_dark_oak_log");
            p.post(3, n - 2, 1, 10, "stripped_dark_oak_log");
            p.set(3, 1, n - 2, "polished_deepslate");
            p.set(w + 1, 1, n - 2, "polished_deepslate");
        });
        p.box(-w - 1, 7, n - 2, w + 1, 7, n - 2, "stripped_dark_oak_log[axis=x]");
        String[] wing = {"......##", "...####.", "#######.", "#####.#.", "##.#....", "#......."};
        for (int y = 0; y < wing.length; y++) for (int x = 0; x < wing[y].length(); x++) if (wing[y].charAt(x) == '#') {
            int gx = x, gy = 13 - y;
            if (gx <= 13 - gy + 1) p.both(new Feather(p, gx, gy, n - 1));
        }
        p.set(0, 12, n - 1, "polished_deepslate");
        p.set(0, 13, n - 1, "gold_block");
        // La puerta.
        p.clear(-1, 1, n, 1, 3, n);
        p.door(-1, 1, n, "dark_oak_door", "south", "left");
        p.door(1, 1, n, "dark_oak_door", "south", "right");
        p.box(0, 1, n, 0, 2, n, SitePen.AIR);
        p.box(-1, 3, n, 1, 3, n, "stripped_dark_oak_log[axis=x]");
        p.both(() -> {
            p.hang(5, 7, n - 2, 1, "lantern");
            p.set(2, 3, n - 1, "black_wall_banner[facing=north]");
            p.set(6, 1, n - 1, "potted_wither_rose");
        });
        // Dentro: la mesa, el fuego al fondo y el sitio de quien manda.
        p.box(-1, 1, -3, 1, 1, 1, top("dark_oak_slab"));
        for (int z = -3; z <= 1; z++) p.both(new Seat(p, z));
        p.box(-2, 1, 4, 2, 5, 4, (x, y, z) -> Math.abs(x) <= 1 && y <= 2 ? SitePen.AIR : y == 3 && Math.abs(x) <= 1 ? "polished_deepslate" : "deepslate_bricks");
        p.box(-1, 1, 4, 1, 1, 4, "campfire[lit=true]");
        p.box(-1, 6, 4, 1, top + 1, 4, "cobbled_deepslate");
        p.set(0, 4, 4, "gold_block");
        p.set(0, 1, 2, stair("polished_deepslate_stairs", "south"));
        p.set(5, 1, 4, "black_bed[facing=east,part=foot]");
        p.set(6, 1, 4, "black_bed[facing=east,part=head]");
        p.set(6, 1, 3, "cobweb");
        // La percha.
        p.post(-5, 3, 1, 2, "dark_oak_fence");
        p.box(-6, 3, 3, -4, 3, 3, "dark_oak_fence");
        p.box(-6, 1, -2, -6, 3, 0, "chiseled_bookshelf[facing=east]");
        p.set(6, 1, -3, "barrel[facing=up]");
        for (int z = -3; z <= 3; z += 6) p.hang(0, 7, z == 3 ? 2 : z, 1, "lantern");
        nest(p, 0, top, -2);
        nest(p, 0, top, 4);
        p.npc(3, 1, 1, "host", 180);
    }

    private record Feather(SitePen p, int x, int y, int z) implements Runnable {
        @Override
        public void run() { p.set(x + 1, y, z, SitePen.chance(x, y, z) < 0.25 ? "polished_blackstone" : "black_concrete"); }
    }

    private record Seat(SitePen p, int z) implements Runnable {
        @Override
        public void run() { p.set(2, 1, z, stair("dark_oak_stairs", "east")); }
    }

    // ── Los árboles y los nidos ───────────────────────────────────────────────

    /** Ramas, barro y nada más. Los hay en los tejados, en los postes y en las repisas. */
    private static void nest(SitePen p, int x, int y, int z) {
        p.box(x - 1, y, z - 1, x + 1, y, z + 1, (a, b, c) -> a != x && c != z ? SitePen.chance(a, b, c) < 0.45 ? "mangrove_roots" : null : TWIGS.at(a, b, c));
        for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) if (SitePen.chance(x + d[0], y, z + d[1]) < 0.7) p.set(x + d[0], y + 1, z + d[1], "mangrove_roots");
        p.set(x, y + 1, z, "brown_carpet");
    }

    private static void dogwood(SitePen p, int x, int y, int z, int high) {
        p.turned(0, y, 0, 0).tree(x, z, high, (x & 1) == 0 ? 1 : -1, "stripped_mangrove_log", "cherry_leaves");
        p.box(x - 3, y + 1, z - 3, x + 3, y + 1, z + 3, (a, b, c) -> (a != x || c != z) && LAND.level(a, c) == y && SitePen.chance(a, b, c) < 0.3 ? "pink_petals[flower_amount=" + (1 + (int) (SitePen.chance(c, b, a) * 4)) + "]" : null);
    }

    /** El árbol grande: no echa una hoja desde hace años, y no cabe un nido más. */
    private static void greatTree(SitePen p) {
        int x = -27, z = 27, y = HIGH;
        p.round.tube(x, y - 1, z, 2.6, x + 2, y + 11, z - 2, 1.8, BARK);
        p.round.tube(x + 2, y + 11, z - 2, 1.8, x + 3, y + 21, z - 4, 1.1, BARK);
        for (int i = 0; i < 7; i++) {
            double a = i * 0.9 + 0.3;
            p.round.tube(x, y + 1, z, 1.2, x + Math.cos(a) * 5, y, z + Math.sin(a) * 5, 0.6, BARK);
        }
        double[][] limbs = {{9, 0.2, 11, 7}, {12, -1.1, 12, 6}, {13, 2.3, 9, 5}, {16, -0.5, 10, 6}, {17, 3.4, 8, 5}, {19, 1.2, 8, 6}, {20, -2.2, 7, 5}, {14, 4.2, 9, 3}};
        for (double[] l : limbs) {
            double t = l[0] / 21, sx = x + 3 * t, sz = z - 4 * t, sy = y + l[0];
            double mx = sx + Math.cos(l[1]) * l[2] * 0.55, mz = sz + Math.sin(l[1]) * l[2] * 0.55, my = sy + l[3] * 0.35;
            double ex = sx + Math.cos(l[1] + 0.25) * l[2], ez = sz + Math.sin(l[1] + 0.25) * l[2], ey = sy + l[3];
            p.round.tube(sx, sy, sz, 1.1, mx, my, mz, 0.8, BARK);
            p.round.tube(mx, my, mz, 0.8, ex, ey, ez, 0.5, BARK);
            p.round.tube(mx, my, mz, 0.6, mx + Math.cos(l[1] - 0.9) * 4, my + 4, mz + Math.sin(l[1] - 0.9) * 4, 0.45, BARK);
            nest(p, (int) Math.round(mx), (int) Math.round(my) + 1, (int) Math.round(mz));
            if (l[3] > 4) nest(p, (int) Math.round(ex), (int) Math.round(ey) + 1, (int) Math.round(ez));
        }
        for (int[] at : new int[][] {{-20, 24}, {-25, 20}, {-33, 24}}) p.hang(at[0], y + 9, at[1], 2, "lantern");
    }

    // ── Las luces y la gente ──────────────────────────────────────────────────

    private static void lamps(SitePen p) {
        for (int i = 0; i < 12; i++) {
            double a = Math.toRadians(15 + i * 30);
            lamp(p, (int) Math.round(Math.cos(a) * 15.2), 0, (int) Math.round(Math.sin(a) * 15.2), i % 3 == 0);
            lamp(p, (int) Math.round(Math.cos(a) * 33.5), HIGH, (int) Math.round(Math.sin(a) * 33.5), i % 3 == 1);
        }
    }

    private static void lamp(SitePen p, int x, int y, int z, boolean nested) {
        if (LAND.level(x, z) != y || Math.abs(x) <= 4 || Math.abs(z) <= 4) return;
        p.set(x, y + 1, z, "cobblestone");
        p.box(x, y + 2, z, x, y + 3, z, "cobblestone_wall");
        p.set(x, y + 4, z, "lantern");
        if (!nested) return;
        p.box(x, y + 4, z, x, y + 6, z, "stripped_spruce_log");
        p.set(x + 1, y + 5, z, "spruce_fence[west=true]");
        p.set(x + 1, y + 4, z, "lantern[hanging=true]");
        nest(p, x, y + 7, z);
    }

    /** Dónde anda cada uno, por lo que hace en la aldea. Quién es lo dice quien los pone. */
    private static void people(SitePen p) {
        p.npc(1, 1, -45, "guard", 0);
        p.npc(0, 1, 12, "elder", 180);
        p.npc(-19, LOW + 1, 4, "twin", -90);
        p.npc(-19, LOW + 1, -4, "other_twin", -90);
        p.npc(24, LOW + 1, 11, "neighbour", 90);
        p.npc(24, LOW + 1, 16, "neighbour", 180);
        p.npc(-12, LOW + 1, 17, "neighbour", 180);
        p.npc(11, LOW + 1, -17, "neighbour", 0);
        p.npc(-31, HIGH + 1, 12, "neighbour", -90);
        p.npc(22, HIGH + 1, 24, "neighbour", 135);
        p.npc(-10, HIGH + 1, -34, "kid", 0);
        p.npc(-6, LOW + 1, 20, "kid", 180);
    }

}
