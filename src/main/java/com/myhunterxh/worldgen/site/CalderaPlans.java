package com.myhunterxh.worldgen.site;

import com.myhunterxh.dimension.continent.Brush.Paint;
import com.myhunterxh.worldgen.site.Kit.Look;

import java.util.HashSet;
import java.util.Set;

import static com.myhunterxh.worldgen.site.SitePen.eave;
import static com.myhunterxh.worldgen.site.SitePen.of;
import static com.myhunterxh.worldgen.site.SitePen.stair;
import static com.myhunterxh.worldgen.site.SitePen.top;

/**
 * El pueblo de La Caldera, con su fábrica en medio. La montaña es de {@link CalderaShape}. El tren llega por el sur, el río baja por el
 * norte y pasa por detrás de la fábrica. A la gente se la nombra por su oficio; quién es cada cual lo decide quien la pone.
 */
public final class CalderaPlans {

    private static final Paint BRICK = of("bricks", "bricks", "bricks", "bricks", "bricks", "granite", "mud_bricks");
    private static final Paint FOOT = of("deepslate_bricks", "polished_deepslate", "deepslate_bricks", "cobbled_deepslate");
    private static final Paint COBBLE = of("cobblestone", "andesite", "stone_bricks", "cobblestone", "polished_andesite", "stone");
    private static final Paint YARD = of("gravel", "dirt_path", "packed_mud", "dirt_path", "gravel", "tuff", "packed_mud");
    private static final Paint BANK = of("stone_bricks", "stone_bricks", "stone_bricks", "mossy_stone_bricks", "cracked_stone_bricks");
    private static final Paint SOOT = of("deepslate_tiles", "deepslate_tiles", "cracked_deepslate_tiles", "polished_deepslate");
    private static final Paint BOILER = of("waxed_cut_copper", "waxed_exposed_cut_copper", "waxed_copper_block", "waxed_cut_copper");

    /** Una casa: fachada, tejado, canto del tejado y remate. */
    private record Style(Look look, String roof, String trim, String ridge, String gable) {}

    private static final Style[] STYLES = {
            new Style(new Look("deepslate_bricks", "stripped_dark_oak_log", "bricks", "stripped_dark_oak_log", "glass_pane", "dark_oak_trapdoor", "dark_oak_slab"), "deepslate_tile_stairs", "dark_oak_stairs", "deepslate_tile_slab", "bricks"),
            new Style(new Look("stone_bricks", "stripped_spruce_log", "mud_bricks", "stripped_spruce_log", "glass_pane", "spruce_trapdoor", "spruce_slab"), "waxed_weathered_cut_copper_stairs", "spruce_stairs", "waxed_weathered_cut_copper_slab", "mud_bricks"),
            new Style(new Look("cobbled_deepslate", "stripped_dark_oak_log", "granite", "stripped_dark_oak_log", "glass_pane", "dark_oak_trapdoor", "dark_oak_slab"), "brick_stairs", "dark_oak_stairs", "brick_slab", "granite")};

    static final String LAMP = "waxed_copper_bulb[lit=true]";

    /** El río: por el norte, de la cascada a la fábrica; luego, hacia el este por detrás de ella. */
    private static final int WET = 2, BEND = -21, CAVE = 48;
    /** Las dos calles redondas. */
    private static final int[] INNER = {29, 32}, OUTER = {44, 46};

    private CalderaPlans() {}

    /** La encendida. */
    static void lit(SitePen p) {
        whole(p, "press");
        p.npc(-21, 1, 19, "virsical", 0);
        p.npc(-3, 1, 18, "ronoban", 0);
    }

    // ── Los instructores ──────────────────────────────────────────────────────

    /** Dónde está Sosta en la celda de la tomada, y dónde Ínfernal: dentro del último horno o, con él encendido, delante. */
    public static final int[] CELL = {13, -9, -4}, OVEN = {12, 1, -11}, FREE = {12, 1, -6};
    /** Lo que ocupan la celda y ese horno: las de antes de que vivieran ahí no los tienen. */
    public static final int[] CELL_BOX = {11, -10, -7, 16, -4, -1}, OVEN_BOX = {11, 1, -12, 13, 3, -8};
    /** Dónde está sentada Furnadoom en la apagada: en mitad de la vía, delante de la Prensa. Se la ve desde el portón. */
    public static final int[] WATCH = {0, 1, 4};
    /** La casa que enterró Virsical: debajo mismo de la puerta de la fábrica. */
    public static final int[] BURIED = {2, 1, 17};

    private static void whole(SitePen out, String keeper) {
        ground(out);
        // Las matas, al final y donde no se haya puesto nada: si no, crecían dentro de las casas.
        Set<Integer> built = new HashSet<>();
        SitePen p = new SitePen(new SitePen.Canvas() {
            @Override
            public void set(int x, int y, int z, String block) {
                if (y == 0 || y == 1) built.add(x * 1000 + z);
                out.set(x, y, z, block);
            }

            @Override
            public void npc(int x, int y, int z, String entity, String name, int yaw) { out.npc(x, y, z, entity, name, yaw); }

            @Override
            public void chest(int x, int y, int z, String facing, SitePen.Loot loot) { out.chest(x, y, z, facing, loot); }
        });
        canal(p);
        railway(p);
        factory(p, keeper);
        cellar(p);
        square(p);
        town(p);
        for (int x = -56; x <= 56; x++) for (int z = -56; z <= 56; z++) {
            if (isGreen(x, z) && !road(x, z) && !built.contains(x * 1000 + z) && SitePen.chance(x, 2, z) < 0.3) out.set(x, 1, z, SitePen.chance(z, 3, x) < 0.8 ? "short_grass" : "fern");
        }
    }

    // ── La tomada ─────────────────────────────────────────────────────────────

    /**
     * Una familia la ha ocupado: barricadas, hogueras, la fachada tapada y las máquinas del sótano en marcha. Quien vive allí no lleva zona; quien la
     * ocupa, sí: es con quién se da la voz. Al liberarla, todo lo que no es como en la encendida se cambia por lo que hay en ella.
     */
    static void taken(SitePen p) {
        whole(p, "keeper");
        barricade(p.turned(-14, 0, 29, 0));
        barricade(p.turned(14, 0, 29, 0));
        barricade(p.turned(-38, 0, 0, 1));
        barricade(p.turned(38, 0, 0, 1));
        barricade(p.turned(4, 0, 47, 1));
        for (int[] at : new int[][] {{8, 27}, {-9, 27}, {8, 49}, {-24, -17}, {24, -17}}) brazier(p, at[0], at[1]);
        // Farolas rotas: de noche se ve por las hogueras.
        for (int[] at : new int[][] {{-5, 17}, {5, 26}, {-22, 12}, {20, -10}, {-28, 5}, {34, 3}, {27, 24}, {-13, -31}, {8, 46}}) p.set(at[0], 5, at[1], "waxed_oxidized_copper_bulb[lit=false]");
        drapes(p);
        machines(p);
        // El tren, descargado a medias.
        crates(p, 4, 37, 2);
        crates(p, 6, 41, 2);
        crates(p, -6, 12, 1);
        crates(p, 6, 8, 1);
        p.chest(0, -9, 3, "north", SitePen.Loot.CAMP);
        p.chest(22, 1, 4, "north", SitePen.Loot.VEILED);
        p.npc(-3, 1, 53, "post", "station", 0);
        p.npc(3, 1, 52, "post", "station", 0);
        p.npc(7, 1, 51, "fire", "station", 180);
        p.npc(-2, 1, 40, "walk", "station", 90);
        p.npc(-4, 1, 18, "post", "square", 0);
        p.npc(4, 1, 18, "post", "square", 0);
        p.npc(8, 1, 29, "fire", "square", 180);
        p.npc(10, 1, 27, "fire", "square", 90);
        p.npc(-9, 1, 29, "fire", "square", 180);
        p.npc(-24, 1, -19, "fire", "river", 0);
        p.npc(5, 1, -26, "walk", "river", 0);
        p.npc(24, 1, -15, "post", "river", -90);
        p.npc(-3, 1, 10, "post", "hall", 0);
        p.npc(11, 1, 9, "walk", "hall", 90);
        p.npc(15, 7, 1, "watch", "hall", 90);
        p.npc(-15, 7, 1, "watch", "hall", -90);
        p.npc(4, 1, -7, "post", "hall", 0);
        p.npc(-9, -9, -4, "post", "cellar", 90);
        p.npc(4, -9, 1, "post", "cellar", 90);
        p.npc(0, -9, -4, "lead", "cellar", 90);
        // La reja de la celda, con un hueco por el que se habla y se tiran las cartas.
        p.box(11, -9, -5, 11, -7, -3, (x, y, z) -> y == -8 && z == -4 ? null : "iron_bars");
        p.npc(CELL[0], CELL[1], CELL[2], "sosta", 90);
    }

    /** Lo que han encontrado por el pueblo, atravesado en la calle. Se pasa por un lado. */
    private static void barricade(SitePen p) {
        String[] low = {"spruce_log[axis=z]", "barrel[facing=up]", "spruce_planks", "barrel[facing=north]", "spruce_log[axis=x]"}, high = {"spruce_fence", null, "spruce_trapdoor[open=true,facing=south]", "spruce_fence", null};
        for (int i = 0; i < low.length; i++) {
            p.set(i - 3, 1, 0, low[i]);
            p.set(i - 3, 2, 0, high[i]);
        }
        p.set(-2, 1, -1, stair("spruce_stairs", "south"));
        p.set(1, 1, 1, stair("spruce_stairs", "north"));
    }

    private static void brazier(SitePen p, int x, int z) { p.set(x, 1, z, "campfire"); }

    private static void crates(SitePen p, int x, int z, int y) {
        p.set(x, y, z, "barrel[facing=up]");
        p.set(x + 1, y, z, "barrel[facing=north]");
        p.set(x, y + 1, z, "barrel[facing=west]");
    }

    /** Una tela negra con el corazón de la familia sobre el sello, y otras dos a los lados del portón. */
    private static void drapes(SitePen p) {
        String[] heart = {" # # ", "#####", "#####", " ### ", "  #  "};
        p.box(-5, 9, 16, 5, 19, 16, (x, y, z) -> {
            int row = 17 - y, col = x + 2;
            if (y == 9 && (x & 1) != 0) return null;
            return row >= 0 && row < heart.length && col >= 0 && col < 5 && heart[row].charAt(col) == '#' ? "red_wool" : "black_wool";
        });
        p.both(() -> p.box(8, 3, 16, 10, 10, 16, (x, y, z) -> y == 3 && x == 9 ? null : x == 9 ? "red_wool" : "black_wool"));
    }

    /** Las del sótano, destapadas: en medio, lo que saca el aura; encima, el frasco donde se junta. */
    private static void machines(SitePen p) {
        for (int x = -7; x <= 7; x += 14) for (int z = -8; z <= 0; z += 8) {
            int mx = x, mz = z;
            p.box(x - 1, -8, z - 1, x + 1, -6, z + 1, (a, y, b) -> a == mx && b == mz ? y == -8 ? MACHINE : y == -7 ? "red_stained_glass" : "waxed_copper_bulb[lit=true]"
                    : a != mx && b != mz ? "waxed_cut_copper" : SitePen.AIR);
            p.box(x - 1, -9, z - 1, x + 1, -9, z + 1, (a, y, b) -> (a == mx) != (b == mz) ? "polished_blackstone_slab" : "polished_blackstone");
        }
        for (int[] web : new int[][] {{-10, -5, -11}, {10, -5, 3}, {3, -5, -11}, {-9, -5, 3}, {5, -9, -4}}) p.set(web[0], web[1], web[2], SitePen.AIR);
        for (int x = -7; x <= 7; x += 14) p.box(x, -5, -6, x, -5, -2, "waxed_copper_block");
        p.box(-6, -5, -4, 6, -5, -4, (x, y, z) -> x == 0 ? null : "waxed_copper_block");
        for (int x = -3; x <= 3; x += 6) p.set(x, -6, -4, "soul_lantern[hanging=true]");
    }

    static final String MACHINE = "myhunterxh:aura_extractor";

    // ── La apagada ────────────────────────────────────────────────────────────

    /** La boca del río en el pueblo, donde está la compuerta, y la que da a la cueva. */
    static final int SLUICE = -48, DAM = 47;
    /** La palanca de la compuerta. */
    public static final int[] SLUICE_LEVER = {WET + 2, 2, SLUICE};
    /** Las tres llaves del vapor: las de los hornos y, la última, la de la Prensa. Su luz está encima de lo que las sujeta. */
    public static final int[][] VALVES = {{-8, 2, -12}, {8, 2, -12}, {3, 3, -1}}, VALVE_LAMPS = {{-8, 3, -13}, {8, 3, -13}, {3, 4, -2}};
    /** El centro de cada horno, de oeste a este; la boca está en {@code z = -8}. */
    public static final int[] FURNACES = {-12, -4, 4, 12};
    public static final int MOUTH = -8;
    /** Donde está la reja del túnel. De ahí hacia fuera, más. */
    public static final int GATE = 56;

    /** De la apagada, con qué vuelve lo que hay en ese punto: 0, con el agua; de 1 a 4, con su horno; 5, con el vapor. Negativo, no es cosa suya. */
    public static int wakes(int x, int y, int z) {
        for (int[] lamp : VALVE_LAMPS) if (x == lamp[0] && y == lamp[1] && z == lamp[2]) return -1; // va con su llave
        if (y >= -3 && y <= 1 && (wet(x, z) || bank(x, z))) return 0;
        if (y >= 1 && z >= -14 && z <= -6) for (int i = 0; i < FURNACES.length; i++) if (Math.abs(x - FURNACES[i]) <= 3) return i + 1;
        return FURNACES.length + 1;
    }

    /** Vacía y a oscuras: el río cortado, los hornos fríos, la Prensa quieta. Se vuelve a encender con lo que hay en la encendida. */
    static void dark(SitePen p) {
        SitePen bare = new SitePen(new SitePen.Canvas() {
            @Override
            public void set(int x, int y, int z, String block) { p.set(x, y, z, cold(x, y, z, block)); }

            /** No queda nadie. */
            @Override
            public void npc(int x, int y, int z, String entity, String name, int yaw) { }

            @Override
            public void chest(int x, int y, int z, String facing, SitePen.Loot loot) { p.chest(x, y, z, facing, loot); }
        });
        whole(bare, "");
        // La compuerta, echada, y otra donde el río sale a la cueva, para que no vuelva a entrar.
        p.box(-WET, -2, SLUICE, WET, 1, SLUICE, "waxed_weathered_cut_copper");
        p.box(DAM, -2, BEND - WET, DAM, 0, BEND + WET, "waxed_weathered_cut_copper");
        // Por el cauce se puede andar: hacen falta por dónde subir.
        p.box(WET, -2, -36, WET, 0, -36, "ladder[facing=west]");
        p.set(WET + 1, 1, -36, SitePen.AIR);
        p.box(20, -2, BEND + WET, 20, 0, BEND + WET, "ladder[facing=north]");
        p.set(20, 1, BEND + WET + 1, SitePen.AIR);
        p.chest(0, -9, 3, "north", SitePen.Loot.CAMP);
        // Alguien ha vaciado el último horno y se ha metido dentro. Se entra por la boca.
        p.clear(11, 1, -12, 13, 3, -9);
        p.clear(12, 1, MOUTH, 12, 2, MOUTH);
        p.npc(OVEN[0], OVEN[1], OVEN[2], "infernal", 0);
    }

    /** Cómo está eso cuando no hay fuego, ni agua, ni nadie. */
    private static String cold(int x, int y, int z, String block) {
        if (block == null) return null;
        if (block.equals("water") && y <= 0 && y >= -2 && (z > SLUICE || x > WET) && x < DAM) return y == -2 && SitePen.chance(x, 1, z) < 0.35 ? "mud" : SitePen.AIR;
        String id = block.contains("[") ? block.substring(0, block.indexOf('[')) : block;
        double luck = SitePen.chance(x, y + 3, z);
        return switch (id) {
            case "waxed_copper_bulb", "campfire", "furnace", "blast_furnace", "candle" -> block.contains("lit=") ? block.replace("lit=true", "lit=false") : id.equals("campfire") ? "campfire[lit=false]" : block;
            case "lantern", "soul_lantern" -> luck < 0.5 ? SitePen.AIR : "chain";
            case "shroomlight", "magma_block" -> "black_concrete_powder";
            case "wheat", "carrots", "short_grass" -> luck < 0.5 ? "dead_bush" : SitePen.AIR;
            case "farmland" -> "coarse_dirt";
            case "glass_pane" -> luck < 0.12 ? SitePen.AIR : block;
            default -> block;
        };
    }

    // ── El suelo ──────────────────────────────────────────────────────────────

    private static boolean ring(int[] road, double r) { return r >= road[0] && r <= road[1]; }

    /** Las calles que salen de la fábrica. La del norte es el río y la del sur, la vía. */
    private static boolean street(int x, int z, double r) {
        if (r < INNER[1] || r > OUTER[1]) return false;
        return Math.abs(z) <= 1 || Math.abs(Math.abs(x) - Math.abs(z)) <= 2 && (x < 0 || z > 0 || r > INNER[1] + 1);
    }

    private static boolean road(int x, int z) {
        double r = Math.hypot(x, z);
        return ring(INNER, r) || ring(OUTER, r) || street(x, z, r);
    }

    private static boolean wet(int x, int z) { return Math.abs(x) <= WET && z <= BEND + WET && z >= -56 || Math.abs(z - BEND) <= WET && x >= -WET && x <= CAVE; }

    private static boolean bank(int x, int z) {
        if (wet(x, z)) return false;
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) if (wet(x + dx, z + dz)) return true;
        return false;
    }

    private static void ground(SitePen p) {
        for (int x = -56; x <= 56; x++) for (int z = -56; z <= 56; z++) {
            double r = Math.hypot(x, z);
            if (r > 55.6 || wet(x, z)) continue;
            p.set(x, 0, z, road(x, z) ? COBBLE.at(x, 0, z) : r < INNER[0] ? (x + z) % 7 == 0 ? "gravel" : COBBLE.at(x, 1, z) : isGreen(x, z) ? "grass_block" : YARD.at(x, 0, z));
        }
    }

    /** Césped solo al pie de la montaña: donde hay tierra, salen árboles. */
    private static boolean isGreen(int x, int z) {
        double r = Math.hypot(x, z);
        return r > OUTER[1] && r <= 55.6 && !wet(x, z) && SitePen.chance(x / 3, 5, z / 3) < 0.35 + (r - OUTER[1]) * 0.09;
    }

    /** Un canal de piedra con barandilla. Donde lo cruza una calle, un puente llano. */
    private static void canal(SitePen p) {
        for (int x = -WET - 1; x <= CAVE; x++) for (int z = -56; z <= BEND + WET + 1; z++) {
            boolean road = road(x, z);
            if (wet(x, z)) {
                p.set(x, -3, z, "gravel");
                p.box(x, -2, z, x, road ? -1 : 0, z, "water");
                if (!road) continue;
                p.set(x, 0, z, "polished_andesite");
                if (!road(x + 1, z) || !road(x - 1, z) || !road(x, z + 1) || !road(x, z - 1)) p.set(x, 1, z, "stone_brick_wall");
            } else if (bank(x, z)) {
                for (int y = -3; y <= 0; y++) p.set(x, y, z, BANK.at(x, y, z));
                if (road) continue;
                boolean post = Math.floorMod(x + z, 6) == 0;
                p.set(x, 1, z, post ? "chiseled_stone_bricks" : "stone_brick_wall");
                if (post) p.set(x, 2, z, "lantern");
            }
        }
        // La compuerta, subida, con su palanca en la orilla.
        for (int x = -WET - 1; x <= WET + 1; x += 2 * WET + 2) p.box(x, 1, SLUICE, x, 3, SLUICE, "polished_deepslate");
        p.box(-WET, 3, SLUICE, WET, 3, SLUICE, "stripped_dark_oak_log[axis=x]");
        p.set(SLUICE_LEVER[0], SLUICE_LEVER[1], SLUICE_LEVER[2], "lever[face=wall,facing=east]");
        // Escalones para bajar a la barca.
        p.clear(30, 1, BEND + WET + 1, 30, 2, BEND + WET + 1);
        p.set(30, 0, BEND + WET + 1, stair("stone_brick_stairs", "south"));
    }

    // ── El tren ───────────────────────────────────────────────────────────────

    /** De la reja del túnel al fondo de la nave, con el tren parado en la estación. */
    private static void railway(SitePen p) {
        p.box(-1, 0, 4, 1, 0, 56, (x, y, z) -> z % 2 == 0 ? "spruce_planks" : "gravel");
        p.box(0, 1, 4, 0, 1, 56, "rail[shape=north_south]");
        // El andén, al este, con su marquesina.
        p.box(3, 1, 33, 8, 1, 43, (x, y, z) -> x == 3 ? "polished_andesite" : "stone_bricks");
        for (int x = 4; x <= 7; x++) for (int z : new int[] {32, 44}) p.set(x, 1, z, stair("stone_brick_stairs", z < 40 ? "south" : "north"));
        for (int z = 34; z <= 42; z += 4) {
            p.post(4, z, 2, 5, "waxed_cut_copper");
            p.set(3, 5, z, eave("waxed_cut_copper_stairs", "east"));
            p.set(5, 5, z, eave("waxed_cut_copper_stairs", "west"));
        }
        p.box(3, 6, 33, 9, 6, 43, (x, y, z) -> x == 3 || z == 33 || z == 43 ? "waxed_weathered_cut_copper" : "glass");
        for (int z = 36; z <= 40; z += 4) p.set(6, 5, z, "lantern[hanging=true]");
        for (int z = 35; z <= 41; z += 6) p.box(7, 2, z, 7, 2, z + 1, stair("dark_oak_stairs", "east"));
        station(p.turned(12, 1, 38, 3));
        engine(p, 34);
        // La reja, que cierra el túnel. Se abre con la palanca de dentro.
        p.box(-4, 0, 55, 4, 8, 56, (x, y, z) -> Math.abs(x) <= 2 && y >= 1 && y <= 5 ? null : BRICK.at(x, y, z));
        p.box(-2, 1, 56, 2, 5, 56, (x, y, z) -> Math.abs(x) == 2 || y >= 4 ? "waxed_cut_copper" : "iron_bars");
        p.door(-1, 1, 56, "iron_door", "south", "left");
        p.set(-2, 2, 55, "lever[face=wall,facing=north]");
        p.set(0, 7, 54, "waxed_copper_bulb[lit=true]");
        for (int x = -4; x <= 4; x += 8) p.set(x, 9, 55, "stone_brick_wall");
        p.box(-3, 9, 55, 3, 9, 56, "stone_brick_slab");
    }

    private static void station(SitePen p) {
        house(p, STYLES[2], 9, 5, 1);
        p.set(-3, 1, 1, "lectern[facing=north]");
        p.set(3, 1, 1, "barrel[facing=up]");
        p.set(3, 2, 1, "barrel[facing=north]");
        p.npc(0, 1, 1, "station", 180);
    }

    /** La máquina y dos vagones de carbón, parados. {@code z}: donde está el morro, mirando a la fábrica. */
    private static void engine(SitePen p, int z) {
        p.box(-1, 1, z, 1, 1, z + 9, (x, y, w) -> x == 0 ? "polished_blackstone" : (w - z) % 5 == 4 ? "polished_blackstone" : "blackstone_wall");
        p.box(-1, 2, z, 1, 3, z + 3, (x, y, w) -> w == z ? "polished_blackstone" : BOILER.at(x, y, w));
        p.set(0, 2, z - 1, "polished_blackstone");
        p.set(0, 3, z - 1, "lantern[hanging=false]");
        p.post(0, z + 1, 4, 5, "polished_blackstone_wall");
        p.set(0, 6, z + 1, "campfire");
        p.box(-1, 2, z + 4, 1, 4, z + 5, (x, y, w) -> x == 0 && w == z + 5 ? SitePen.AIR : y == 3 && x != 0 ? "glass" : "red_terracotta");
        p.box(-1, 5, z + 4, 1, 5, z + 5, "polished_blackstone_slab");
        p.box(-1, 2, z + 7, 1, 2, z + 9, (x, y, w) -> x == 0 && w == z + 8 ? "coal_block" : "dark_oak_planks");
        p.box(-1, 3, z + 7, 1, 3, z + 9, (x, y, w) -> x == 0 || w == z + 8 ? "coal_block" : null);
    }

    // ── La fábrica ────────────────────────────────────────────────────────────

    /** La nave con el tejado en sierra; detrás, la sala de hornos con sus cuatro chimeneas y la rueda en el río. */
    private static void factory(SitePen p, String keeper) {
        p.box(-19, 0, -15, 19, 0, 15, FOOT);
        nave(p);
        furnaces(p);
        for (int x = -12; x <= 12; x += 8) chimney(p, x, -10);
        wheel(p);
        press(p, keeper);
        limbs(p);
        coal(p);
    }

    private static final int SAW = 6, WALL = 11;

    private static void nave(SitePen p) {
        // Suelo de planchas y paredes de ladrillo con pilastras.
        p.box(-17, 0, -4, 17, 0, 13, (x, y, z) -> Math.floorMod(x, 6) == 0 || Math.floorMod(z, 6) == 0 ? "waxed_cut_copper" : "smooth_stone");
        p.clear(-17, 1, -4, 17, WALL + 6, 13);
        Paint wall = (x, y, z) -> {
            boolean side = Math.abs(x) == 18;
            int along = Math.floorMod(side ? z + 4 : x, 6);
            if (along == 0) return y % 5 == 0 ? "chiseled_deepslate" : "polished_deepslate";
            if (y <= 1) return "deepslate_bricks";
            if (y == WALL) return "deepslate_tiles";
            // Ventanales de medio punto.
            boolean window = along >= 2 && along <= 4 && y >= 3 && y <= (along == 3 ? 9 : 8);
            return window ? y == 6 ? "polished_blackstone" : "glass_pane" : BRICK.at(x, y, z);
        };
        p.walls(-18, 1, -5, 18, WALL, 14, wall);
        for (int x = -18; x <= 18; x += 6) {
            p.post(x, 15, 1, WALL - 1, "polished_deepslate");
            p.set(x, WALL, 15, stair("polished_deepslate_stairs", "north"));
        }
        p.box(0, 1, 4, 0, 1, 15, "rail[shape=north_south]");
        // El tejado: seis dientes que miran al oeste.
        for (int x = -18; x <= 18; x++) {
            int u = Math.floorMod(x + 18, SAW), y = WALL + 6 - u;
            for (int z = -5; z <= 14; z++) {
                if (u == 0) {
                    boolean end = z == -5 || z == 14;
                    for (int h = WALL + 1; h <= WALL + 5; h++) p.set(x, h, z, end || Math.floorMod(z, 5) == 0 ? "polished_deepslate" : "glass");
                    p.set(x, WALL + 6, z, x == 18 ? "deepslate_tile_slab" : "deepslate_tiles");
                } else {
                    p.set(x, y, z, stair("deepslate_tile_stairs", "west"));
                    if (z == -5 || z == 14) for (int h = WALL + 1; h < y; h++) p.set(x, h, z, BRICK.at(x, h, z));
                    else p.set(x, y - 1, z, u % 2 == 1 && Math.floorMod(z, 5) == 0 ? "stripped_dark_oak_log[axis=x]" : null);
                }
            }
        }
        // El portón, por donde entra el tren.
        p.box(-5, 1, 14, 5, 9, 15, (x, y, z) -> Math.abs(x) == 5 || y >= 8 ? "polished_deepslate" : FOOT.at(x, y, z));
        p.box(-3, 1, 13, 3, 6, 15, (x, y, z) -> y == 6 && Math.abs(x) == 3 ? null : SitePen.AIR);
        p.both(() -> {
            p.set(3, 6, 15, eave("polished_deepslate_stairs", "east"));
            p.set(3, 6, 14, eave("polished_deepslate_stairs", "east"));
            p.box(4, 2, 16, 4, 5, 16, "spruce_trapdoor[open=true,facing=south]");
            p.set(5, 4, 16, "waxed_copper_bulb[lit=true]");
        });
        seal(p);
        // Dentro: columnas de hierro, pasarelas a los lados y luces colgadas.
        p.both(() -> {
            for (int z = 0; z <= 12; z += 6) {
                p.post(9, z, 1, WALL + 1, "waxed_cut_copper");
                p.set(8, WALL, z, eave("waxed_cut_copper_stairs", "east"));
                p.set(10, WALL, z, eave("waxed_cut_copper_stairs", "west"));
            }
            p.box(14, 6, -4, 17, 6, 13, "waxed_copper_grate");
            p.box(14, 7, -4, 14, 7, 13, "iron_bars");
            p.box(17, 1, 13, 17, 6, 13, "ladder[facing=west]");
            p.set(17, 7, 13, SitePen.AIR);
            for (int z = 3; z <= 9; z += 6) p.hang(5, WALL + 3, z, 2, "lantern");
            // Bancos de trabajo bajo las pasarelas.
            p.box(16, 1, -3, 16, 1, 9, (x, y, z) -> switch (Math.floorMod(z, 7)) {
                case 0 -> "smithing_table";
                case 2 -> "stonecutter[facing=west]";
                case 4 -> "anvil[facing=north]";
                case 5 -> "crafting_table";
                default -> "smooth_stone_slab[type=top]";
            });
            p.box(17, 1, -3, 17, 3, 9, (x, y, z) -> z % 4 == 0 ? "barrel[facing=west]" : y == 1 ? "chiseled_bookshelf[facing=west]" : null);
        });
        p.npc(-12, 1, 1, "worker", 90);
        p.npc(13, 1, 4, "worker", -90);
        p.npc(-13, 1, 7, "smith", 90);
        p.npc(6, 1, 11, "walker", 180);
    }

    /** El sello, encima del portón: una rueda dentada con una mano abierta dentro. El mismo que llevan los autómatas. */
    private static void seal(SitePen p) {
        int cy = 14;
        p.box(-7, 10, 15, 7, 20, 15, (x, y, z) -> Math.abs(x) + Math.max(0, y - 15) * 1.6 <= 7.4 ? BRICK.at(x, y, z) : null);
        for (int x = -5; x <= 5; x++) for (int y = -4; y <= 5; y++) {
            double r = Math.hypot(x, y);
            if (r <= 3.3) p.set(x, cy + y, 15, "polished_blackstone");
            else if (r <= 4.5 || r <= 5.7 && (x == 0 || y == 0 || Math.abs(x) == Math.abs(y))) p.set(x, cy + y, 15, "waxed_copper_block");
        }
        // La muñeca, la palma, el pulgar y tres dedos.
        String[] hand = {" ### ", "#####", "#####", "#### ", "# # #", "# # #", "  #  "};
        for (int y = 0; y < hand.length; y++) for (int x = 0; x < 5; x++) if (hand[y].charAt(x) == '#') p.set(x - 2, cy + y - 3, 15, "raw_gold_block");
    }

    private static final int HALL = 9;

    /** Cuatro hornos al pie de cuatro chimeneas y, por encima, los tubos que llevan el vapor. */
    private static void furnaces(SitePen p) {
        p.box(-16, 0, -14, 16, 0, -6, "polished_deepslate");
        p.clear(-15, 1, -13, 15, HALL, -6);
        p.walls(-16, 1, -14, 16, HALL + 1, -5, (x, y, z) -> z == -5 ? null : Math.floorMod(x, 8) == 0 && z == -14 || Math.abs(x) == 16 && Math.floorMod(z, 4) == 2 ? "polished_deepslate"
                : y == HALL + 1 ? "deepslate_tiles" : y >= 5 && y <= 7 && (z == -14 ? Math.floorMod(x, 8) == 4 : Math.floorMod(z, 4) == 0) ? "orange_stained_glass_pane" : y <= 1 ? "deepslate_bricks" : BRICK.at(x, y, z));
        p.box(-16, HALL + 1, -14, 16, HALL + 1, -6, SOOT);
        p.walls(-16, HALL + 2, -14, 16, HALL + 2, -6, (x, y, z) -> z == -6 ? null : (x + z & 1) == 0 ? "deepslate_tile_wall" : "deepslate_tile_slab");
        // Se pasa a la nave por tres arcos.
        for (int x = -8; x <= 8; x += 8) {
            p.box(x - 2, 1, -5, x + 2, 5, -5, (a, y, z) -> SitePen.AIR);
            p.set(x - 2, 5, -5, eave("brick_stairs", "west"));
            p.set(x + 2, 5, -5, eave("brick_stairs", "east"));
        }
        for (int x = -12; x <= 12; x += 8) {
            // El horno: la boca mira a la nave.
            p.box(x - 2, 1, -13, x + 2, 5, -9, SOOT);
            p.box(x - 1, 1, -8, x + 1, 4, -8, (a, y, z) -> y == 4 ? "polished_blackstone" : y == 1 ? "blast_furnace[facing=south,lit=true]" : "polished_blackstone_bricks");
            p.set(x, 2, -8, "iron_bars");
            p.set(x, 3, -8, "iron_bars");
            p.box(x, 2, -9, x, 3, -9, "shroomlight");
            p.set(x, 2, -10, "magma_block");
            // Y la caldera de cobre, tumbada encima.
            p.box(x - 1, 6, -9, x + 1, 8, -7, BOILER);
            p.set(x, 7, -6, "lever[face=wall,facing=south]");
        }
        p.box(-15, 7, -8, 15, 7, -8, "waxed_copper_block");
        for (int x = -8; x <= 8; x += 8) p.hang(x, HALL + 1, -7, 1, "lantern");
        p.set(15, 1, -7, "water_cauldron[level=3]");
        // Dos de las tres llaves del vapor, entre horno y horno. La otra está en la Prensa.
        p.both(() -> valve(p, 8, 2, -13));
        // Salida al río.
        p.door(0, 1, -14, "spruce_door", "south", "left");
        p.npc(-8, 1, -7, "stoker", 0);
        p.npc(9, 1, -7, "stoker", 0);
    }

    /** Una llave: la palanca y, encima, la luz que dice si pasa el vapor. */
    private static void valve(SitePen p, int x, int y, int z) {
        for (int h = 1; h < y; h++) p.set(x, h, z, "polished_blackstone");
        p.set(x, y, z, "waxed_exposed_copper");
        p.set(x, y + 1, z, LAMP);
        p.set(x, y, z + 1, "lever[face=wall,facing=south]");
    }

    /** Redondas, con anillos de cobre; asoman por encima del pueblo, pero no de la montaña. Solo el humo. */
    private static void chimney(SitePen p, int x, int z) {
        int high = 44;
        p.round.disc(x, z, 0, 2.9, HALL + 2, HALL + 5, FOOT);
        p.round.disc(x, z, 1.4, 2.4, HALL + 6, high, (a, y, b) -> y % 9 == 0 ? "waxed_exposed_cut_copper" : y > high - 4 ? "deepslate_tiles" : BRICK.at(a, y, b));
        p.round.disc(x, z, 0, 1.3, HALL + 6, high, of(SitePen.AIR));
        p.round.disc(x, z, 1.4, 2.9, high + 1, high + 1, of("polished_deepslate"));
        p.round.disc(x, z, 0, 1.3, high - 1, high - 1, of("hay_block"));
        p.round.disc(x, z, 0, 1.3, high, high, of("campfire[lit=true,signal_fire=true]"));
    }

    /** La rueda que mueve el río. */
    private static void wheel(SitePen p) {
        int cx = 9, cy = 4;
        for (int z = BEND; z <= BEND + 1; z++) for (int x = -6; x <= 6; x++) for (int y = -6; y <= 6; y++) {
            double r = Math.hypot(x, y);
            if (r > 5.7) continue;
            boolean rim = r > 4.4 && r <= 5.4, spoke = x == 0 || y == 0 || Math.abs(x) == Math.abs(y);
            boolean paddle = r > 5.0 && spoke;
            if (rim || paddle) p.set(cx + x, cy + y, z, paddle ? "stripped_dark_oak_wood" : "dark_oak_planks");
            else if (spoke && r > 1.2) p.set(cx + x, cy + y, z, x == 0 ? "dark_oak_fence" : y == 0 ? "dark_oak_log[axis=x]" : "dark_oak_planks");
            else if (r <= 1.2) p.set(cx + x, cy + y, z, "waxed_copper_block");
        }
        p.box(cx, cy, BEND + 2, cx, cy, -15, "stripped_dark_oak_log[axis=z]");
        p.box(cx - 1, 1, BEND + 4, cx - 1, 4, BEND + 4, "polished_deepslate");
        p.box(cx + 1, 1, BEND + 4, cx + 1, 4, BEND + 4, "polished_deepslate");
        p.box(cx - 1, 5, BEND + 4, cx + 1, 5, BEND + 4, "polished_deepslate_slab");
        p.box(cx - 1, 3, -14, cx + 1, 5, -14, "waxed_cut_copper");
    }

    /** La Prensa, al fondo de la nave y delante de los hornos: dos columnas, la maza en medio y la bandeja. */
    private static void press(SitePen p, String keeper) {
        p.box(-4, 1, -4, 4, 1, 0, (x, y, z) -> z == 0 ? stair("polished_deepslate_stairs", "north") : "polished_deepslate");
        p.both(() -> {
            p.set(5, 1, 0, SitePen.AIR);
            p.box(3, 2, -3, 3, 9, -2, (x, y, z) -> y == 2 || y == 9 ? "chiseled_deepslate" : BOILER.at(x, y, z));
            p.box(4, 3, -3, 4, 3, -2, stair("waxed_cut_copper_stairs", "west"));
            p.set(4, 9, -2, "waxed_copper_bulb[lit=true]");
            p.post(2, -3, 5, 9, "chain");
        });
        p.box(-3, 10, -3, 3, 10, -2, "chiseled_deepslate");
        p.box(-1, 7, -3, 1, 9, -2, (x, y, z) -> y == 7 ? "polished_blackstone" : "iron_block");
        p.box(-1, 6, -3, 1, 6, -2, "polished_blackstone_bricks");
        p.box(-1, 2, -3, 1, 2, -2, "smooth_stone");
        p.set(0, 3, -2, "myhunterxh:caldera_press[facing=south]");
        p.set(-1, 3, -2, "heavy_core");
        p.box(-1, 2, -1, 1, 2, -1, stair("stone_stairs", "north"));
        p.set(3, 4, -2, LAMP);
        p.set(3, 3, -1, "lever[face=wall,facing=south]");
        // De los hornos bajan los tubos que la mueven.
        for (int x = -2; x <= 2; x += 4) p.box(x, 11, -7, x, 11, -3, "waxed_copper_block");
        p.box(-2, 8, -7, -2, 11, -7, "waxed_copper_block");
        p.box(2, 8, -7, 2, 11, -7, "waxed_copper_block");
        p.npc(3, 1, 2, keeper, 180);
    }

    /** Al este, el taller donde hacen brazos y piernas nuevos, con sus camas. */
    private static void limbs(SitePen p) {
        annex(p, 19, 27);
        p.clear(18, 1, 2, 19, 3, 4);
        p.set(18, 4, 3, "polished_deepslate");
        p.box(20, 0, -2, 26, 0, 8, (x, y, z) -> (x + z & 1) == 0 ? "smooth_quartz" : "light_gray_concrete");
        for (int z = -1; z <= 5; z += 3) {
            p.set(26, 1, z, "white_bed[facing=east,part=head]");
            p.set(25, 1, z, "white_bed[facing=east,part=foot]");
            p.set(26, 1, z + 1, "barrel[facing=up]");
            p.set(26, 2, z + 1, "potted_fern");
        }
        p.box(21, 1, -2, 23, 1, -2, "smithing_table");
        p.set(21, 2, -2, "lightning_rod[facing=up]");
        p.set(23, 2, -2, "lightning_rod[facing=east]");
        p.set(20, 1, 8, "brewing_stand");
        p.box(21, 1, 8, 22, 2, 8, "chiseled_bookshelf[facing=north]");
        p.box(24, 1, 8, 25, 1, 8, "smooth_quartz_slab[type=top]");
        p.set(24, 2, 8, "flower_pot");
        p.npc(22, 1, 0, "maker", 180);
        p.npc(24, 1, 2, "patient", 90);
        p.npc(22, 1, 7, "medic", 0);
    }

    /** Al oeste, el carbón. */
    private static void coal(SitePen p) {
        annex(p, -27, -19);
        p.clear(-19, 1, 2, -18, 3, 4);
        p.set(-18, 4, 3, "polished_deepslate");
        p.clear(-27, 1, 2, -27, 4, 4);
        for (int x = -26; x <= -20; x++) for (int z = -2; z <= 8; z++) {
            int high = (int) (3.4 - Math.hypot(x + 24, (z - (z > 3 ? 7 : -1)) * 0.8) + SitePen.chance(x, 7, z));
            if (z != 3 && z != 2 && z != 4) for (int y = 1; y <= high; y++) p.set(x, y, z, SitePen.chance(x, y, z) < 0.75 ? "coal_block" : "black_concrete_powder");
        }
        p.box(-26, 0, 3, -20, 0, 3, "gravel");
        p.box(-26, 1, 3, -20, 1, 3, "rail[shape=east_west]");
        p.npc(-21, 1, 4, "worker", -90);
    }

    private static void annex(SitePen p, int x1, int x2) {
        p.box(x1, 0, -3, x2, 0, 9, FOOT);
        p.clear(x1 + 1, 1, -2, x2 - 1, 6, 8);
        p.walls(x1, 1, -3, x2, 6, 9, (x, y, z) -> {
            boolean side = x == x1 || x == x2;
            int along = side ? Math.floorMod(z + 3, 4) : Math.floorMod(x - x1, 4);
            return along == 0 ? "polished_deepslate" : y == 6 ? "deepslate_tiles" : y == 1 ? "deepslate_bricks" : along == 2 && y >= 3 && y <= 4 ? "glass_pane" : BRICK.at(x, y, z);
        });
        // Tejado a un agua, pegado a la nave.
        int in = x1 > 0 ? x1 : x2, out = x1 > 0 ? x2 : x1, d = Integer.signum(out - in);
        for (int i = 0; i <= Math.abs(out - in) + 1; i++) {
            int x = in + i * d, y = 10 - i / 2;
            p.box(x, y, -4, x, y, 10, i % 2 == 0 ? top("waxed_weathered_cut_copper_slab") : "waxed_weathered_cut_copper_slab");
            for (int z = -3; z <= 9 && i <= Math.abs(out - in); z += 12) p.box(x, 7, z, x, y - 1, z, BRICK);
        }
        p.set((x1 + x2) / 2, 6, 3, "waxed_copper_bulb[lit=true]");
        p.box(x1 + 1, 6, 3, x2 - 1, 6, 3, (x, y, z) -> x == (x1 + x2) / 2 ? LAMP : "stripped_dark_oak_log[axis=x]");
    }

    // ── El sótano ─────────────────────────────────────────────────────────────

    /** Lo que nadie enseña: las máquinas viejas, paradas y tapadas. */
    private static void cellar(SitePen p) {
        p.room(-11, -10, -12, 11, -5, 4, (x, y, z) -> SOOT.at(x, y, z), of("deepslate_tiles", "cracked_deepslate_tiles", "cobbled_deepslate"));
        p.box(-11, -4, -12, 11, -4, 4, "deepslate_bricks");
        // Se baja por una escalera, al lado del último horno: hacia el norte, y al fondo, hacia el este.
        p.box(-16, -11, -14, -12, -1, -5, "deepslate_bricks");
        for (int i = 0; i <= 7; i++) {
            p.clear(-15, 1 - i, -6 - i, -15, 3 - i, -6 - i);
            p.set(-15, -i, -6 - i, i == 0 || i == 7 ? "polished_deepslate" : stair("deepslate_tile_stairs", "south"));
        }
        for (int i = 1; i <= 2; i++) {
            p.clear(-15 + i, -6 - i, -13, -15 + i, -4 - i, -13);
            p.set(-15 + i, -7 - i, -13, stair("deepslate_tile_stairs", "west"));
        }
        p.clear(-12, -9, -13, -12, -7, -10);
        p.box(-12, -10, -13, -12, -10, -10, "deepslate_tiles");
        for (int z = -8; z <= -7; z++) p.set(-14, 1, z, "iron_bars");
        p.set(-15, -3, -13, "soul_lantern[hanging=true]");
        p.door(-11, -9, -10, "iron_door", "east", "left");
        // Se abre desde fuera, con una palanca que nadie ha escondido muy bien.
        p.set(-12, -8, -11, "lever[face=wall,facing=west]");
        for (int x = -7; x <= 7; x += 14) for (int z = -8; z <= 0; z += 8) {
            int mx = x, mz = z;
            p.box(x - 1, -9, z - 1, x + 1, -9, z + 1, "polished_blackstone");
            p.box(x - 1, -8, z - 1, x + 1, -6, z + 1, (a, y, b) -> a == mx && b == mz ? "red_stained_glass" : SitePen.chance(a, y, b) < 0.5 ? "gray_wool" : "light_gray_wool");
            p.box(x - 1, -5, z - 1, x + 1, -5, z + 1, "chiseled_polished_blackstone");
        }
        for (int[] web : new int[][] {{-10, -5, -11}, {10, -5, 3}, {3, -5, -11}, {-9, -5, 3}, {5, -9, -4}}) p.set(web[0], web[1], web[2], "cobweb");
        p.set(0, -9, -8, "lectern[facing=south]");
        p.set(0, -5, -4, "soul_lantern[hanging=true]");
        cell(p);
    }

    /** Detrás de la pared del este. En la tomada es una celda; en las otras dos, un cuarto abierto con las mismas cosas. */
    private static void cell(SitePen p) {
        p.room(11, -10, -7, 16, -5, -1, SOOT, of("deepslate_tiles", "cracked_deepslate_tiles", "cobbled_deepslate"));
        p.box(12, -4, -7, 16, -4, -1, "deepslate_bricks");
        p.clear(11, -9, -5, 11, -7, -3);
        p.box(14, -9, -6, 15, -9, -6, "hay_block");
        p.set(15, -9, -2, "water_cauldron[level=2]");
        p.set(14, -9, -2, "barrel[facing=up]");
        p.set(14, -8, -2, "candle[candles=2,lit=true]");
        p.set(15, -5, -4, "chain");
    }

    // ── La plaza ──────────────────────────────────────────────────────────────

    /** Delante de la fábrica: la torre del reloj a un lado de la vía y el mercado al otro. */
    private static void square(SitePen p) {
        clock(p.turned(-12, 0, 21, 0));
        String[] cloths = {"orange", "red", "green"};
        int[] at = {9, 18, -21};
        for (int i = 0; i < 3; i++) stall(p.turned(at[i], 0, 20, 2), cloths[i]);
        holes(p);
        p.npc(9, 1, 19, "trader", 0);
        p.npc(18, 1, 19, "grocer", 0);
        p.npc(-4, 1, 22, "walker", 90);
        for (int[] post : new int[][] {{-5, 17}, {5, 17}, {-5, 26}, {5, 26}, {-22, 12}, {22, 12}, {-20, -10}, {20, -10}}) lamp(p, post[0], post[1]);
    }

    private static void lamp(SitePen p, int x, int z) {
        p.set(x, 1, z, "polished_deepslate");
        p.post(x, z, 2, 4, "deepslate_brick_wall");
        p.set(x, 5, z, LAMP);
        p.set(x, 6, z, "waxed_cut_copper_slab");
    }

    private static void stall(SitePen p, String cloth) {
        p.box(-2, 1, -1, 2, 1, -1, (x, y, z) -> x == 0 ? "barrel[facing=up]" : top("spruce_slab"));
        for (int x = -2; x <= 2; x += 4) for (int z = -1; z <= 1; z += 2) p.post(x, z, z < 0 ? 2 : 1, 3, "spruce_fence");
        p.box(-3, 4, -2, 3, 4, 2, (x, y, z) -> (x & 1) == 0 ? cloth + "_wool" : "white_wool");
        p.set(-1, 1, 1, "barrel[facing=up]");
        p.set(1, 1, 1, "composter");
    }

    /** El tercer puesto tiene más agujeros que mostrador, y los hay también por el suelo. */
    private static void holes(SitePen p) {
        for (int x = -22; x <= -20; x++) p.set(x, 1, 21, SitePen.AIR);
        for (int[] at : new int[][] {{-19, 16}, {-23, 15}, {-18, 24}}) {
            p.box(at[0] - 1, 0, at[1] - 1, at[0] + 1, 0, at[1] + 1, (x, y, z) -> SitePen.chance(x, 4, z) < 0.6 ? "coarse_dirt" : null);
            p.set(at[0], 0, at[1], SitePen.AIR);
            p.set(at[0], -1, at[1], "coarse_dirt");
        }
    }

    /** Se oye en todo el valle. */
    private static void clock(SitePen p) {
        int high = 21;
        p.box(-3, 0, -3, 3, 1, 3, FOOT);
        p.room(-3, 0, -3, 3, high, 3, (x, y, z) -> Math.abs(x) == 3 && Math.abs(z) == 3 ? "polished_deepslate" : y % 7 == 0 ? "deepslate_tiles" : (x == 0 || x < 0 && z == 0) && y % 7 >= 3 && y % 7 <= 5 && y < 14 ? "glass_pane" : BRICK.at(x, y, z), FOOT);
        p.door(0, 1, -3, "dark_oak_door", "south", "left");
        p.box(2, 1, 0, 2, high - 1, 0, "ladder[facing=west]");
        for (int y = 7; y <= 14; y += 7) p.box(-2, y, -2, 2, y, 2, (x, h, z) -> x == 2 && z == 0 ? null : "dark_oak_planks");
        // Las cuatro esferas.
        for (int side = 0; side < 4; side++) {
            SitePen face = p.turned(0, 0, 0, side);
            for (int x = -3; x <= 3; x++) for (int y = -3; y <= 3; y++) {
                double r = Math.hypot(x, y);
                if (r > 3.3) continue;
                boolean hand = x == 0 && y >= 0 && y <= 2 || y == 0 && x >= 0 && x <= 1;
                face.set(x, 17 + y, -4, r > 2.4 ? "waxed_cut_copper" : hand ? "black_concrete" : "smooth_quartz");
            }
            face.box(-3, high + 1, -4, 3, high + 1, -4, stair("deepslate_tile_stairs", "south"));
        }
        p.box(-3, high + 1, -3, 3, high + 1, 3, "polished_deepslate");
        for (int x = -3; x <= 3; x += 6) for (int z = -3; z <= 3; z += 6) p.post(x, z, high + 2, high + 4, "stripped_dark_oak_log");
        p.set(0, high + 4, 0, "bell[attachment=ceiling,facing=north]");
        p.box(-3, high + 5, -3, 3, high + 5, 3, "dark_oak_planks");
        p.spire(-4, -4, 4, 4, high + 5, "waxed_weathered_cut_copper_stairs", "waxed_weathered_cut_copper", "lightning_rod");
    }

    // ── Las casas ─────────────────────────────────────────────────────────────

    private static void town(SitePen p) {
        // Al este y al oeste, los tubos que llevan la luz y el calor a las casas.
        p.both(() -> {
            p.box(28, 7, 2, 44, 7, 2, "waxed_exposed_copper");
            for (int x = 30; x <= 44; x += 7) p.post(x, 2, 1, 6, "deepslate_brick_wall");
        });
        // Primera vuelta: miran a la fábrica.
        home(p, -9, 37, 0, 0);
        workshop(p.turned(-21, 0, 33, 0), 0);
        workshop(p.turned(21, 0, 33, 0), 1);
        tavern(p.turned(-37, 0, 10, 1));
        home(p, -33, 21, 1, 1);
        home(p, -37, -9, 1, 2);
        home(p, -33, -21, 1, 0);
        home(p, -10, -37, 2, 1);
        home(p, -21, -33, 2, 2);
        home(p, 10, -37, 2, 0);
        home(p, 21, -33, 2, 1);
        home(p, 37, -9, 3, 2);
        home(p, 37, 9, 3, 0);
        workshop(p.turned(33, 0, 21, 3), 2);
        // Segunda, al pie de la montaña: más pequeñas y con huerto.
        cottage(p, -51, 8, 1, 2);
        cottage(p, -43, -27, 1, 1);
        cottage(p, -27, -43, 2, 0);
        cottage(p, 27, -43, 2, 2);
        cottage(p, 43, 27, 3, 1);
        cottage(p, 51, 9, 3, 0);
        cottage(p, -10, 51, 0, 1);
        cottage(p, 27, 43, 0, 2);
        garden(p.turned(-51, 0, -8, 1));
        garden(p.turned(43, 0, 38, 3));
        garden(p.turned(12, 0, 51, 0));
        for (int[] at : new int[][] {{-28, 5}, {28, 5}, {-34, 3}, {34, 3}, {-27, 24}, {27, 24}, {-24, -27}, {29, -27}, {-13, -31}, {13, -31}, {-41, 3}, {41, 3}, {-7, 45}, {8, 46}, {-30, 36}, {33, 36}}) if (!wet(at[0], at[1])) lamp(p, at[0], at[1]);
        for (int[] at : new int[][] {{-50, -20}, {-20, -50}, {18, -50}, {46, -29}, {51, 20}, {-46, 22}, {36, 40}}) spruce(p, at[0], at[1], 6 + Math.floorMod(at[0], 4));
        p.npc(-25, 1, 18, "walker", 45);
        p.npc(-8, 1, -30, "walker", 0);
        p.npc(26, 1, 17, "kid", 90);
        p.npc(28, 1, 14, "kid", -90);
        p.npc(-44, 1, -8, "walker", 0);
    }

    private static void home(SitePen p, int x, int z, int quarter, int style) {
        SitePen h = p.turned(x, 0, z, quarter);
        house(h, STYLES[style], 9, 7, 2);
        h.set(-3, 1, 2, "furnace[facing=north]");
        h.set(-2, 1, 2, "crafting_table");
        h.box(2, 1, 1, 3, 1, 1, top("spruce_slab"));
        h.set(2, 1, 0, stair("spruce_stairs", "north"));
        h.set(3, 1, 2, stair("spruce_stairs", "south"));
        h.set(2, 2, 1, "candle[candles=2,lit=true]");
        h.set(3, 6, 2, "red_bed[facing=south,part=head]");
        h.set(3, 6, 1, "red_bed[facing=south,part=foot]");
        h.set(2, 6, 2, "bookshelf");
        h.set(-3, 6, -2, "barrel[facing=up]");
        // Se sube por una escala.
        h.box(-3, 1, 0, -3, 5, 0, "ladder[facing=east]");
        h.set(-3, 6, 0, SitePen.AIR);
    }

    private static void cottage(SitePen p, int x, int z, int quarter, int style) {
        SitePen h = p.turned(x, 0, z, quarter);
        house(h, STYLES[style], 7, 5, 1);
        h.set(-2, 1, 1, "furnace[facing=north]");
        h.set(2, 1, 1, "white_bed[facing=east,part=head]");
        h.set(1, 1, 1, "white_bed[facing=east,part=foot]");
        h.set(-2, 1, -1, "barrel[facing=up]");
        for (int i = -4; i <= 4; i += 8) h.set(i, 1, -1, "composter");
    }

    /** Una casa con su puerta al norte. {@code wide} y {@code deep}, impares. */
    private static void house(SitePen p, Style s, int wide, int deep, int floors) {
        int x = wide / 2, z = deep / 2, every = wide == 9 ? 4 : 3;
        p.box(-x - 1, 0, -z - 1, x + 1, 0, z + 1, "cobblestone");
        p.box(-x + 1, 0, -z + 1, x - 1, 0, z - 1, "spruce_planks");
        for (int f = 0; f < floors; f++) {
            int y = 1 + f * 5;
            Kit.shell(p, s.look, -x, y, -z, x, y + 4, z, every);
            if (f > 0) p.box(-x + 1, y - 1, -z + 1, x - 1, y - 1, z - 1, "spruce_planks");
        }
        int eaves = floors * 5;
        p.gable(-x - 1, -z - 1, x + 1, z + 1, eaves, 1, true, s.roof, s.trim, s.ridge, of(s.gable));
        p.door(0, 1, -z, "dark_oak_door", "south", "left");
        p.set(0, 3, -z, s.look.fill());
        p.set(1, 3, -z - 1, "lantern[hanging=true]");
        p.box(-1, 4, -z - 1, 1, 4, -z - 1, stair(s.trim, "south"));
        p.hang(0, eaves + z + 1, 0, z, "lantern");
        if (floors > 1) p.set(0, 4, 0, "lantern[hanging=true]");
        // Por una esquina sube el tubo que llega de la fábrica.
        p.post(x + 1, z, 1, floors * 5 - 1, "waxed_exposed_copper");
        Kit.chimney(p, -x + 1, z - 1, floors * 5 + 1, floors * 5 + 3 + deep / 3, "bricks");
    }

    private static void tavern(SitePen p) {
        house(p, STYLES[0], 13, 9, 2);
        p.box(-5, 1, 2, 1, 1, 2, (x, y, z) -> x == -5 ? "spruce_planks" : top("dark_oak_slab"));
        p.box(-5, 1, 3, 3, 2, 3, (x, y, z) -> "barrel[facing=north]");
        p.clear(-4, 1, 3, 2, 2, 3);
        p.box(-4, 3, 3, 1, 3, 3, "barrel[facing=north]");
        for (int x = 3; x <= 5; x += 2) p.set(x, 1, -1, x == 3 ? stair("dark_oak_stairs", "west") : stair("dark_oak_stairs", "east"));
        p.set(4, 1, -1, top("dark_oak_slab"));
        p.set(-4, 1, -2, top("dark_oak_slab"));
        p.set(-5, 1, -2, stair("dark_oak_stairs", "west"));
        p.set(-3, 1, -2, stair("dark_oak_stairs", "east"));
        for (int x = -4; x <= 4; x += 8) p.set(x, 4, -1, "lantern[hanging=true]");
        p.box(5, 1, 2, 5, 5, 2, "ladder[facing=west]");
        p.set(5, 6, 2, SitePen.AIR);
        for (int x = -4; x <= 0; x += 4) {
            p.set(x, 6, 3, "red_bed[facing=south,part=head]");
            p.set(x, 6, 2, "red_bed[facing=south,part=foot]");
        }
        p.set(-2, 5, -5, "orange_wall_banner[facing=north]");
        p.set(3, 5, -5, "orange_wall_banner[facing=north]");
        p.npc(-2, 1, 3, "innkeeper", 180);
        p.npc(2, 1, -1, "patron", -90);
    }

    /** Abierto por delante: se ve trabajar a quien esté dentro. */
    private static void workshop(SitePen p, int kind) {
        Style s = STYLES[kind];
        p.box(-5, 0, -4, 5, 0, 4, "cobblestone");
        p.box(-4, 0, -3, 4, 0, 3, "smooth_stone");
        Kit.shell(p, s.look, -4, 1, -3, 4, 5, 3, 4);
        p.gable(-5, -4, 5, 4, 5, 1, true, s.roof, s.trim, s.ridge, of(s.gable));
        p.clear(-3, 1, -4, 3, 3, -3);
        p.box(-3, 4, -3, 3, 4, -3, s.look.beam() + "[axis=x]");
        p.set(3, 1, 2, kind == 1 ? "blast_furnace[facing=north,lit=true]" : "furnace[facing=north,lit=true]");
        p.set(2, 1, 2, "coal_block");
        p.set(0, 1, 0, kind == 2 ? "stonecutter[facing=north]" : "anvil[facing=east]");
        p.set(-3, 1, 2, "smithing_table");
        p.set(-2, 1, 2, kind == 2 ? "loom[facing=north]" : "grindstone[face=floor,facing=north]");
        p.box(-3, 1, 0, -3, 2, 0, "barrel[facing=east]");
        p.hang(0, 9, 0, 4, "lantern");
        Kit.chimney(p, 3, 1, 6, 9, "bricks");
        p.npc(1, 1, 1, "smith", 180);
    }

    /** Un huerto con su valla. */
    private static void garden(SitePen p) {
        p.box(-3, 0, -2, 3, 0, 2, (x, y, z) -> z == 0 ? "water" : "farmland[moisture=7]");
        p.box(-3, 1, -2, 3, 1, 2, (x, y, z) -> z == 0 ? null : (x & 1) == 0 ? "carrots[age=7]" : "wheat[age=7]");
        p.walls(-4, 0, -3, 4, 0, 3, of("cobblestone"));
        p.walls(-4, 1, -3, 4, 1, 3, (x, y, z) -> x == 0 && z < 0 ? "spruce_fence_gate[facing=north]" : "spruce_fence");
    }

    private static void spruce(SitePen p, int x, int z, int high) {
        p.set(x, 0, z, "podzol");
        for (int y = 3; y <= high + 2; y++) {
            double r = y > high ? 0.5 : 1 + (high - y) * 0.42 + (y % 2) * 0.7;
            p.round.disc(x, z, 0, r, y, y, of("spruce_leaves[persistent=true]"));
        }
        p.post(x, z, 1, high, "spruce_log");
    }
}
