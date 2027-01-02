package com.myhunterxh.worldgen.site;

import com.myhunterxh.dimension.continent.Brush.Paint;

import static com.myhunterxh.worldgen.site.SitePen.eave;
import static com.myhunterxh.worldgen.site.SitePen.of;
import static com.myhunterxh.worldgen.site.SitePen.stair;
import static com.myhunterxh.worldgen.site.SitePen.top;

/**
 * Las casas de los instructores que llegaron después. Lo que pide cada uno pasa en la suya, así que su encargo ({@code mentor/meet}) sabe las medidas: lo que se mueva
 * aquí se mueve allí.
 */
final class TeacherPlans {

    private TeacherPlans() {}

    private static final Paint LAWN = (x, y, z) -> SitePen.chance(x, y, z) < 0.2 ? "moss_block" : "grass_block";

    // ── Machi: la sastrería cerrada ───────────────────────────────────────────

    /** Un escaparate con las contraventanas echadas, telas hasta el techo y, detrás de la cortina, un cuarto muy limpio con una cama y mucha luz. */
    static void tailor(SitePen p) {
        Kit.Look look = new Kit.Look("stone_bricks", "stripped_dark_oak_log", "white_terracotta", "stripped_dark_oak_log", null, null, null);
        p.yard(-9, -11, 9, -6, 9, (x, y, z) -> Math.abs(x) <= 1 ? Kit.PATH.at(x, y, z) : LAWN.at(x, y, z));
        p.box(-8, 0, -6, 8, 0, 8, "stone_bricks");
        p.box(-7, 0, -5, 7, 0, 7, "spruce_planks");
        Kit.shell(p, look, -8, 1, -6, 8, 5, 8, 4);
        // La planta de arriba asoma un bloque sobre la calle.
        p.box(-8, 5, -7, 8, 5, 8, "dark_oak_planks");
        for (int x = -8; x <= 8; x += 4) p.set(x, 4, -7, eave("dark_oak_stairs", "south"));
        Kit.front(p, new Kit.Look("dark_oak_planks", "stripped_dark_oak_log", "white_terracotta", "stripped_dark_oak_log", "glass_pane", "dark_oak_trapdoor", null), "north", -8, 8, -7, 6, 9, 4);
        for (String side : new String[] {"west", "east"}) Kit.front(p, look, side, -7, 8, side.equals("west") ? -8 : 8, 6, 9, 5);
        Kit.front(p, look, "south", -8, 8, 8, 6, 9, 4);
        p.clear(-7, 6, -6, 7, 9, 7);
        p.gable(-9, -8, 9, 9, 9, 1, true, "deepslate_tile_stairs", "dark_oak_stairs", "deepslate_tile_slab", of("white_terracotta"));
        // El escaparate, con las contraventanas echadas: está cerrado.
        p.both(() -> {
            p.box(3, 2, -6, 6, 3, -6, "glass_pane");
            p.box(3, 2, -7, 6, 3, -7, "spruce_trapdoor[open=true,facing=north]");
            p.box(3, 1, -7, 6, 1, -7, top("dark_oak_slab"));
            p.set(2, 1, -7, "potted_red_tulip");
            p.set(2, 4, -7, "lantern[hanging=true]"); // del vuelo de la planta de arriba
        });
        p.door(0, 1, -6, "dark_oak_door", "south", "left");
        // El carrete del letrero, con su aguja.
        p.box(-1, 6, -8, 1, 6, -8, "dark_oak_planks");
        p.box(-1, 7, -8, 1, 8, -8, "red_wool");
        p.box(-1, 9, -8, 1, 9, -8, "dark_oak_planks");
        p.post(2, -8, 6, 9, "end_rod[facing=up]");
        // La tienda: mostrador, telas y maniquíes.
        p.box(-7, 1, 1, 7, 4, 1, (x, y, z) -> Math.abs(x) <= 1 ? y <= 3 ? SitePen.AIR : "stripped_dark_oak_log[axis=x]" : Math.abs(x) % 5 == 2 ? "stripped_dark_oak_log" : "white_terracotta");
        p.set(-1, 1, 1, "red_wool"); // la cortina, a medio correr
        p.set(-1, 2, 1, "red_wool");
        p.set(-1, 3, 1, "red_wool");
        String[] cloth = {"red_wool", "white_wool", "blue_wool", "yellow_wool", "black_wool", "pink_wool", "green_wool", "white_wool"};
        p.box(-7, 1, -5, -7, 4, 0, (x, y, z) -> cloth[Math.floorMod(y * 3 + z, cloth.length)]);
        p.box(3, 1, -2, 6, 1, -2, top("dark_oak_slab"));
        p.set(4, 2, -2, "red_carpet");
        p.set(5, 2, -2, "white_carpet");
        p.set(7, 1, -4, "loom[facing=west]");
        p.set(7, 1, -3, "loom[facing=west]");
        p.set(-4, 1, -4, "myhunterxh:training_dummy");
        p.set(4, 1, -4, "myhunterxh:training_dummy");
        p.hang(-3, 5, -2, 0, "lantern");
        p.hang(3, 5, -1, 0, "lantern");
        // El cuarto de detrás.
        p.box(-7, 0, 2, 7, 0, 7, "smooth_quartz");
        p.box(-7, 1, 7, 7, 1, 7, (x, y, z) -> x < -2 ? "smooth_quartz" : null);
        p.set(-6, 2, 7, "potted_azalea_bush");
        p.set(-4, 2, 7, "white_candle[candles=3,lit=true]");
        p.set(-7, 1, 3, "water_cauldron[level=3]");
        p.set(-7, 1, 4, "barrel[facing=east]");
        p.set(3, 1, 7, "white_bed[facing=south,part=head]");
        p.set(3, 1, 6, "white_bed[facing=south,part=foot]");
        p.set(5, 1, 7, "chiseled_bookshelf[facing=north]");
        p.set(6, 1, 7, "chiseled_bookshelf[facing=north]");
        p.set(7, 1, 3, stair("dark_oak_stairs", "east"));
        p.set(7, 1, 5, stair("dark_oak_stairs", "east"));
        p.hang(3, 5, 4, 0, "lantern");
        p.hang(-3, 5, 4, 0, "lantern");
        // La escala, al piso de arriba, donde duerme.
        p.box(7, 1, 2, 7, 5, 2, "ladder[facing=west]");
        p.box(-7, 5, 2, 6, 5, 7, "dark_oak_planks");
        p.set(-5, 6, 5, "red_bed[facing=west,part=foot]");
        p.set(-6, 6, 5, "red_bed[facing=west,part=head]");
        p.set(0, 6, 6, "barrel[facing=up]");
        p.set(0, 7, 6, "lantern");
        p.tree(-10, 3, 5, 0, "birch_log", "birch_leaves");
        Kit.hedge(p, -9, -7, -9, 8, 1, "azalea_leaves");
        Kit.hedge(p, 9, -7, 9, 8, 1, "azalea_leaves");
        Kit.lampPost(p, -3, -10, "stone_brick_wall", "dark_oak_fence", "lantern");
        p.npc(0, 1, 5, "machi", 180);
    }

    // ── Kalluto: el templete de papel ─────────────────────────────────────────

    /** Abierto por los cuatro lados y con el suelo lleno de papelitos. Nadie los barre. */
    static void paperShrine(SitePen p) {
        p.round.disc(0, 0, 0, 12.4, 0, 0, (x, y, z) -> Math.abs(x) <= 1 && z < -6 ? "polished_andesite" : SitePen.chance(x, y, z) < 0.35 ? "podzol" : LAWN.at(x, y, z));
        p.round.disc(0, 0, 0, 12.4, 1, 9, of(SitePen.AIR));
        // Dos arcos negros en el camino.
        for (int z : new int[] {-12, -9}) {
            for (int x = -3; x <= 3; x += 6) p.post(x, z, 1, 5, "stripped_dark_oak_log");
            p.box(-3, 4, z, 3, 4, z, "stripped_dark_oak_log[axis=x]");
            p.box(-4, 6, z, 4, 6, z, "deepslate_tile_slab");
        }
        // La tarima, de ocho lados.
        Paint plank = (x, y, z) -> Math.abs(x) + Math.abs(z) > 10 ? null : Math.abs(x) == 7 || Math.abs(z) == 7 || Math.abs(x) + Math.abs(z) == 10 ? "stripped_dark_oak_log[axis=x]" : "dark_oak_planks";
        p.box(-7, 1, -7, 7, 1, 7, plank);
        for (int x = -2; x <= 2; x++) p.set(x, 1, -8, stair("dark_oak_stairs", "south"));
        for (int x : new int[] {-6, -4, 4, 6}) for (int z : new int[] {-6, -4, 4, 6}) if (Math.abs(x) != Math.abs(z)) p.post(x, z, 2, 6, "stripped_dark_oak_log");
        // Biombos a los lados y detrás: por delante no hay nada.
        p.both(() -> p.box(6, 2, -2, 6, 4, 2, (x, y, z) -> y == 4 ? "stripped_dark_oak_log[axis=z]" : Math.abs(z) == 2 ? "dark_oak_fence" : "white_wool"));
        p.box(-2, 2, 6, 2, 4, 6, (x, y, z) -> y == 4 ? "stripped_dark_oak_log[axis=x]" : Math.abs(x) == 2 ? "dark_oak_fence" : "white_wool");
        p.box(-7, 7, -7, 7, 7, 7, (x, y, z) -> Math.abs(x) + Math.abs(z) > 11 ? null : "dark_oak_planks");
        p.hip(-9, -9, 9, 9, 7, "deepslate_tile_stairs", "deepslate_tiles", 5);
        p.box(-3, 12, -3, 3, 14, 3, (x, y, z) -> Math.max(Math.abs(x), Math.abs(z)) < 3 ? null : Math.abs(x) == Math.abs(z) ? "stripped_dark_oak_log" : "white_wool");
        p.hip(-5, -5, 5, 5, 15, "deepslate_tile_stairs", "deepslate_tiles", 99);
        p.set(0, 21, 0, "lightning_rod");
        // Papel por todas partes. Cada trocito escucha.
        p.box(-6, 2, -6, 6, 2, 6, (x, y, z) -> Math.abs(x) + Math.abs(z) < 10 && Math.abs(x) < 6 && Math.abs(z) < 6 && SitePen.chance(x, y, z) < 0.5 ? "white_carpet" : null);
        p.round.disc(0, 0, 8.5, 12, 1, 1, (x, y, z) -> Math.abs(x) > 1 && SitePen.chance(x, y, z) < 0.1 ? "white_carpet" : null);
        for (int x = -4; x <= 4; x += 8) for (int z = -6; z <= 6; z += 12) {
            p.set(x, 5, z + (z < 0 ? -1 : 1), "white_wall_banner[facing=" + (z < 0 ? "north" : "south") + "]");
            p.hang(x / 2, 7, z / 2, 0, "lantern");
        }
        // Su mesa, con las tijeras y un montón de hojas.
        p.box(-1, 2, 4, 1, 2, 4, top("dark_oak_slab"));
        p.set(-1, 3, 4, "white_carpet");
        p.set(0, 3, 4, "white_candle[candles=2,lit=true]");
        p.set(1, 3, 4, "white_carpet");
        p.tree(-10, 5, 7, 1, "dark_oak_log", "dark_oak_leaves");
        p.tree(10, 6, 6, -1, "dark_oak_log", "dark_oak_leaves");
        p.both(() -> {
            p.set(3, 1, -10, "stone_brick_wall");
            p.set(3, 2, -10, "lantern");
        });
        p.npc(0, 2, 1, "kalluto", 180);
    }

    // ── Nobunaga: la sala vacía ───────────────────────────────────────────────

    /** Hasta dónde llega su espada desde el centro. */
    static final int CIRCLE = 4;

    /** Una sala enorme sin un solo mueble. En la madera del suelo se ve hasta dónde llega. */
    static void emptyHall(SitePen p) {
        p.yard(-12, -13, 12, 12, 8, (x, y, z) -> Math.abs(x) <= 1 && z < -10 ? "polished_andesite" : Math.max(Math.abs(x), Math.abs(z)) == 11 ? "gravel" : LAWN.at(x, y, z));
        p.box(-10, 0, -10, 10, 0, 10, "stone_bricks");
        p.box(-10, 1, -10, 10, 1, 10, "spruce_planks");
        for (int x = -2; x <= 2; x++) p.set(x, 1, -11, stair("spruce_stairs", "south"));
        // Las paredes: madera negra y yeso, con una raja de luz arriba.
        p.walls(-9, 2, -9, 9, 7, 9, (x, y, z) -> {
            int along = Math.abs(x) == 9 ? z : x;
            return Math.abs(along) % 3 == 0 ? "stripped_dark_oak_log" : y == 2 ? "dark_oak_planks" : y == 6 ? "glass_pane" : y == 7 ? "stripped_dark_oak_log[axis=" + (Math.abs(x) == 9 ? "z" : "x") + "]" : "white_terracotta";
        });
        p.clear(-8, 2, -8, 8, 7, 8);
        p.clear(-2, 2, -9, 2, 5, -9);
        p.box(-3, 6, -9, 3, 6, -9, "stripped_dark_oak_log[axis=x]");
        for (int x = -10; x <= 10; x += 5) for (int z = -10; z <= 10; z += 20) p.post(x, z, 2, 7, "dark_oak_fence");
        for (int z = -5; z <= 5; z += 5) for (int x = -10; x <= 10; x += 20) p.post(x, z, 2, 7, "dark_oak_fence");
        p.box(-9, 8, -9, 9, 8, 9, "dark_oak_planks");
        p.hip(-11, -11, 11, 11, 8, "deepslate_tile_stairs", "deepslate_tiles", 7);
        p.box(-3, 15, -3, 3, 15, 3, "deepslate_tiles");
        p.box(-4, 16, 0, 4, 16, 0, (x, y, z) -> Math.abs(x) == 4 ? "gold_block" : "deepslate_tile_slab");
        // El suelo, pulido de no pisarlo.
        p.box(-8, 1, -8, 8, 1, 8, (x, y, z) -> {
            double far = Math.hypot(x, z);
            return far < 1.5 ? "dark_oak_planks" : Math.abs(far - CIRCLE) < 0.5 ? "stripped_dark_oak_log" : far < CIRCLE ? "stripped_spruce_wood" : "spruce_planks";
        });
        for (int x = -6; x <= 6; x += 12) for (int z = -6; z <= 6; z += 12) p.hang(x, 8, z, 0, "lantern");
        // Lo que ha ido cortando sin querer, fuera.
        p.set(7, 1, -12, "oak_log");
        p.set(5, 1, -12, "stripped_oak_log[axis=x]");
        p.set(-6, 1, -12, "hay_block[axis=x]");
        p.set(-8, 1, -12, "myhunterxh:training_dummy");
        p.npc(0, 2, 0, "nobunaga", 180);
    }

    // ── Komonrra: la casa de baños ────────────────────────────────────────────

    /** Agua caliente, una montaña pintada en la pared y dos camillas. Sale humo día y noche. */
    static void bathHouse(SitePen p) {
        p.yard(-11, -13, 11, -8, 9, (x, y, z) -> Math.abs(x) <= 1 ? "polished_andesite" : LAWN.at(x, y, z));
        p.box(-11, 0, -8, 11, 0, 10, "stone_bricks");
        p.box(-10, 0, -7, 10, 0, 9, "stripped_spruce_wood");
        Kit.shell(p, new Kit.Look("stone_bricks", "stripped_spruce_log", "calcite", "stripped_spruce_log", "green_stained_glass_pane", null, null), -11, 1, -8, 11, 6, 10, 5);
        p.gable(-12, -9, 12, 11, 7, 1, true, "waxed_weathered_cut_copper_stairs", "spruce_stairs", "waxed_weathered_cut_copper_slab", of("calcite"));
        p.box(-10, 7, -7, 10, 7, 9, (x, y, z) -> Math.floorMod(x, 5) == 0 ? "stripped_spruce_log[axis=z]" : null);
        // La entrada, con su alero y la cortina azul.
        p.clear(-1, 1, -8, 1, 3, -8);
        p.box(-3, 4, -10, 3, 4, -9, top("spruce_slab"));
        p.both(() -> {
            p.post(3, -10, 1, 3, "spruce_fence");
            p.set(2, 1, -9, "potted_bamboo");
            p.set(3, 5, -10, "lantern");
            p.set(1, 3, -9, "blue_wall_banner[facing=north]");
        });
        p.set(0, 3, -9, "blue_wall_banner[facing=north]");
        // Donde se deja la ropa.
        p.box(-10, 1, -3, 10, 6, -3, (x, y, z) -> Math.abs(x) <= 1 && y <= 3 ? SitePen.AIR : y == 1 ? "stone_bricks" : Math.abs(x) % 5 == 0 ? "stripped_spruce_log" : y == 6 ? "stripped_spruce_log[axis=x]" : "calcite");
        p.both(() -> {
            p.box(10, 1, -7, 10, 2, -4, (x, y, z) -> (y + z & 1) == 0 ? "barrel[facing=" + (x > 0 ? "west" : "east") + "]" : "spruce_planks");
            p.box(5, 1, -5, 7, 1, -5, top("spruce_slab"));
            p.hang(5, 7, -5, 0, "lantern"); // las vigas van de cinco en cinco
        });
        // La sala: baldosa clara y la alberca.
        p.box(-10, 0, -2, 10, 0, 9, (x, y, z) -> (x + z & 1) == 0 ? "smooth_quartz" : "prismarine_bricks");
        p.box(-9, -1, 1, -1, 0, 8, "dark_prismarine");
        p.box(-8, 0, 2, -2, 0, 7, "water");
        p.box(-9, 1, 1, -1, 1, 8, (x, y, z) -> (x == -9 || x == -1 || z == 1 || z == 8) && !(x == -1 && (z == 4 || z == 5)) ? "prismarine_brick_slab" : null);
        // El vapor: fuego bajo las rejillas de las cuatro esquinas.
        for (int x = -8; x <= -2; x += 6) for (int z = 2; z <= 7; z += 5) {
            p.set(x, -1, z, "campfire");
            p.set(x, 0, z, "waxed_oxidized_copper_grate");
        }
        // La montaña, en la pared del fondo.
        p.box(-9, 2, 10, 9, 6, 10, (x, y, z) -> {
            int high = 6 - Math.abs(x + 4) / 2;
            return x > 1 ? y == 2 ? "light_blue_terracotta" : null : y <= high ? y >= 5 ? "white_concrete" : "blue_terracotta" : "light_blue_terracotta";
        });
        // Las camillas.
        for (int z = 1; z <= 5; z += 4) {
            p.box(5, 1, z, 7, 1, z, "smooth_quartz_slab[type=top]");
            p.set(7, 2, z, "white_carpet");
        }
        p.set(9, 1, 8, "water_cauldron[level=3]");
        p.set(8, 1, 9, "barrel[facing=up]");
        p.set(8, 2, 9, "candle[candles=3,lit=true]");
        p.set(10, 1, 2, "potted_bamboo");
        for (int x = -5; x <= 5; x += 10) for (int z = 0; z <= 8; z += 8) p.hang(x, 7, z, 1, "lantern");
        // La caldera, fuera, con su chimenea.
        p.box(9, 1, 11, 11, 3, 12, "bricks");
        p.set(10, 1, 12, "blast_furnace[facing=south,lit=true]");
        Kit.chimney(p, 10, 11, 4, 15, "bricks");
        Kit.lampPost(p, -4, -12, "stone_brick_wall", "spruce_fence", "lantern");
        p.tree(-9, -11, 6, 1, "cherry_log", "cherry_leaves");
        p.npc(4, 1, 3, "komonrra", 90);
    }

    // ── Kuin Lila: el molino ──────────────────────────────────────────────────

    /** Por dónde se anda alrededor del molino, arriba: el suelo y lo que hay del centro al medio del balcón. */
    static final int STAGE = 13, ROUND = 7;

    /** Un molino alto con un balcón que da toda la vuelta. Se cruza por dentro: tiene una puerta a cada lado. */
    static void windmill(SitePen p) {
        p.round.disc(0, 0, 0, 12.4, 0, 0, (x, y, z) -> Math.abs(x) <= 1 && z < 0 ? Kit.PATH.at(x, y, z) : SitePen.chance(x, y, z) < 0.12 ? "coarse_dirt" : "grass_block");
        p.round.disc(0, 0, 0, 12.4, 1, 6, of(SitePen.AIR));
        Paint stone = of("stone_bricks", "cobblestone", "stone_bricks", "andesite");
        for (int y = 0; y <= 24; y++) {
            double r = y < STAGE ? 5.7 - y * 0.05 : 5 - (y - STAGE) * 0.06;
            p.round.disc(0, 0, r - 1.05, r, y, y, y <= 3 ? stone : y == STAGE || y == 24 ? of("stripped_spruce_log[axis=x]") : of("white_terracotta"));
            p.round.disc(0, 0, 0, r - 1.05, y, y, of(y == 0 ? "spruce_planks" : SitePen.AIR));
        }
        // La puerta de abajo y la escalera de caracol.
        p.clear(-1, 1, -6, 1, 3, -4);
        p.box(-1, 4, -6, 1, 4, -5, "stripped_spruce_log[axis=x]");
        p.round.disc(0, 0, 0, 4.1, STAGE, STAGE, of("spruce_planks"));
        p.round.disc(0, 0, 0, 3.9, 24, 24, of("spruce_planks"));
        p.clear(-3, 1, -3, 3, STAGE - 1, 3); // arriba, el muro se comería las esquinas de la escalera
        p.spiral(-3, -3, 7, 1, STAGE, "spruce_stairs", "spruce_planks");
        p.clear(3, STAGE, 3, 3, STAGE, 3); // y la cabeza, al doblar la última
        p.post(0, 0, 1, 27, "stripped_spruce_log");
        // El balcón, con su baranda.
        p.round.disc(0, 0, 5.0, 8.4, STAGE, STAGE, of("spruce_planks"));
        p.round.disc(0, 0, 7.6, 8.4, STAGE + 1, STAGE + 1, of("spruce_fence"));
        p.round.disc(0, 0, 5.0, 7.6, STAGE + 1, STAGE + 4, of(SitePen.AIR));
        for (int a = 0; a < 360; a += 45) {
            double cx = Math.cos(Math.toRadians(a + 22.5)), cz = Math.sin(Math.toRadians(a + 22.5));
            p.round.tube(cx * 5, STAGE - 4, cz * 5, 0.5, cx * 7.6, STAGE - 1, cz * 7.6, 0.5, of("stripped_spruce_log"));
        }
        // Las cuatro puertas del balcón.
        for (int[] d : new int[][] {{0, -1}, {1, 0}, {0, 1}, {-1, 0}}) {
            int wide = Math.abs(d[1]), deep = Math.abs(d[0]);
            for (int far = 4; far <= 5; far++) p.clear(d[0] * far - wide, STAGE + 1, d[1] * far - deep, d[0] * far + wide, STAGE + 2, d[1] * far + deep);
        }
        for (int a = 45; a < 360; a += 90) {
            int x = (int) Math.round(Math.cos(Math.toRadians(a)) * 2), z = (int) Math.round(Math.sin(Math.toRadians(a)) * 2);
            p.set(x, STAGE + 10, z, "lantern[hanging=true]");
        }
        // La caperuza, que gira con el viento, y las aspas.
        p.cone(0, 0, 5.6, 25, 7, (x, y, z) -> "spruce_planks");
        p.set(0, 32, 0, "lightning_rod");
        p.round.tube(0, 26, -7.4, 0.5, 0, 26, 0, 0.5, of("stripped_spruce_log[axis=z]"));
        for (int arm = 0; arm < 4; arm++) {
            double a = Math.PI / 5 + arm * Math.PI / 2, cx = Math.cos(a), cy = Math.sin(a);
            p.round.tube(0, 26, -8, 0.5, cx * 10, 26 + cy * 10, -8, 0.5, of("spruce_fence", "stripped_spruce_log"));
            for (double t = 3; t <= 10; t += 0.5) for (double w = 0.8; w <= 2.6; w += 0.5) p.set((int) Math.round(cx * t - cy * w), (int) Math.round(26 + cy * t + cx * w), -8, "white_wool");
        }
        // Abajo: la muela, los sacos y el pan de hoy. Su regalo favorito no es casualidad.
        p.both(() -> {
            p.set(2, 1, 2, "hay_block");
            p.set(3, 1, 1, "barrel[facing=up]");
        });
        p.set(0, 1, 3, "smoker[facing=north,lit=true]");
        p.set(1, 1, -1, "smooth_stone_slab");
        p.set(-1, 1, 1, "smooth_stone_slab");
        // El trigo.
        p.both(() -> p.box(6, 1, -6, 10, 1, 6, (x, y, z) -> Math.hypot(x, z) < 11.6 && Math.hypot(x, z) > 7.2 ? "wheat[age=7]" : null));
        p.both(() -> p.box(6, 0, -6, 10, 0, 6, (x, y, z) -> Math.hypot(x, z) < 11.6 && Math.hypot(x, z) > 7.2 ? z == 0 && x == 8 ? "water" : "farmland[moisture=7]" : null));
        p.both(() -> p.set(8, 1, 0, "lily_pad"));
        p.npc(0, STAGE + 1, -ROUND + 1, "kuin_lila", 180);
    }

    // ── Porporoncho: la casa dibujada ─────────────────────────────────────────

    /** Lo que hay pintado en las paredes, visto desde fuera: una «#» es tinta. Quince de ancho y seis de alto. */
    private static final String[] FISH = {
            "...............",
            "...####....#...",
            "..######..##...",
            ".##.#########..",
            "..######..##...",
            "...####....#..."};
    private static final String[] BIRDS = {
            "..#.#......#.#.",
            "...#...##...#..",
            "......#..#.....",
            ".#.#...........",
            "..#.....#...#..",
            ".........#.#..."};
    private static final String[] FACE = {
            "..###.....###..",
            ".#...#...#...#.",
            ".#.#.#...#.#.#.",
            ".#...#...#...#.",
            "..###.....###..",
            "......###......"};

    /** Blanca, y pintada por dentro y por fuera. Una de las puertas también es un dibujo. */
    static void paintedHouse(SitePen p) {
        p.yard(-10, -11, 10, 10, 9, (x, y, z) -> Math.abs(x) <= 1 && z < -6 ? SitePen.chance(x, y, z) < 0.35 ? "black_concrete" : "white_concrete" : LAWN.at(x, y, z));
        p.box(-8, 0, -7, 8, 0, 7, "white_concrete");
        p.box(-7, 0, -6, 7, 0, 6, (x, y, z) -> (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? "white_concrete" : SitePen.chance(x, y, z) < 0.5 ? "gray_concrete" : "light_gray_concrete");
        p.clear(-7, 1, -6, 7, 7, 6);
        p.walls(-8, 1, -7, 8, 7, 7, (x, y, z) -> {
            boolean side = Math.abs(x) == 8;
            int along = (side ? z : x) + 7;
            if (side && Math.abs(z) == 7 || y == 7) return "black_concrete";
            String[] art = z == -7 ? FACE : side ? x < 0 ? FISH : BIRDS : FISH;
            return art[6 - y].charAt(Math.min(14, along)) == '#' ? "black_concrete" : "white_concrete";
        });
        // La boca de la cara es la puerta de verdad; la del costado es mentira.
        p.clear(-1, 1, -7, 1, 3, -7);
        p.box(-2, 1, -7, 2, 4, -7, (x, y, z) -> Math.abs(x) == 2 || y == 4 ? "black_concrete" : SitePen.AIR);
        p.box(8, 1, 3, 8, 3, 5, (x, y, z) -> z != 4 || y == 3 ? "black_concrete" : "gray_concrete");
        // El tejado, con las tejas también pintadas.
        p.box(-8, 8, -7, 8, 8, 7, "white_concrete");
        Paint tile = (x, y, z) -> Math.floorMod(x + (z & 1) * 2, 4) == 0 ? "black_concrete" : "white_concrete";
        for (int i = 0; i < 4; i++) {
            p.box(-8 + i * 2, 9 + i, -7 + i * 2, 8 - i * 2, 9 + i, 7 - i * 2, tile);
            p.walls(-8 + i * 2, 9 + i, -7 + i * 2, 8 - i * 2, 9 + i, 7 - i * 2, of("black_concrete"));
        }
        // Dentro: por las paredes corren peces, y del techo cuelgan hojas a secar.
        p.both(() -> {
            p.box(7, 2, -4, 7, 2, 4, (x, y, z) -> Math.floorMod(z, 3) == 0 ? "black_wall_banner[facing=" + (x > 0 ? "west" : "east") + "]" : null);
            p.set(4, 8, -3, "white_concrete");
            p.hang(4, 8, 3, 0, "lantern");
            p.hang(4, 8, -3, 0, "lantern");
        });
        p.box(-5, 1, 5, -2, 1, 5, top("birch_slab"));
        p.set(-5, 2, 5, "black_candle[candles=4,lit=true]");
        p.set(-3, 2, 5, "white_carpet");
        p.set(-2, 2, 5, "flower_pot");
        p.set(3, 1, 5, "barrel[facing=up]");
        p.set(4, 1, 5, "barrel[facing=up]");
        p.set(4, 2, 5, "decorated_pot");
        p.set(5, 1, 5, "cauldron");
        p.set(0, 1, 5, "lectern[facing=north]");
        p.set(-6, 1, -4, "birch_planks");
        p.set(-6, 2, -4, "potted_fern");
        // Un árbol a tinta, para no olvidar cómo era el de verdad que tiene al lado.
        p.tree(-9, -10, 5, 0, "birch_log", "birch_leaves");
        p.post(9, -10, 1, 4, "black_concrete");
        p.round.ball(9, 5.5, -10, 1.6, 1.4, 1.6, 0, (x, y, z) -> SitePen.chance(x, y, z) < 0.7 ? "black_concrete" : "white_concrete");
        p.npc(0, 1, 2, "porporoncho_sharp", 180);
    }

    // ── Melody: el claro ──────────────────────────────────────────────────────

    /** Un claro redondo, con un tocón en medio y un tronco para quien quiera escuchar. Los árboles están cerca, pero no canta nada. */
    static void glade(SitePen p) {
        p.round.disc(0, 0, 0, 12.6, 0, 0, (x, y, z) -> Math.abs(x) <= 1 && z < -4 ? SitePen.chance(x, y, z) < 0.5 ? "dirt_path" : "coarse_dirt" : SitePen.chance(x, y, z) < 0.35 ? "moss_block" : "grass_block");
        p.round.disc(0, 0, 0, 12.6, 1, 11, of(SitePen.AIR));
        for (int a = 0; a < 360; a += 30) {
            if (a == 270) continue; // la entrada
            int x = (int) Math.round(Math.cos(Math.toRadians(a)) * 10), z = (int) Math.round(Math.sin(Math.toRadians(a)) * 10);
            p.tree(x, z, 7 + a / 30 % 3, 0, a % 60 == 0 ? "birch_log" : "dark_oak_log", a % 60 == 0 ? "birch_leaves" : "dark_oak_leaves");
        }
        p.round.disc(0, 0, 3.5, 9, 1, 1, (x, y, z) -> {
            if (Math.abs(x) <= 1 && z < 0) return null;
            double what = SitePen.chance(x, y, z);
            return what < 0.10 ? "lily_of_the_valley" : what < 0.18 ? "azure_bluet" : what < 0.24 ? "blue_orchid" : what < 0.3 ? "moss_carpet" : null;
        });
        // El tocón y el tronco caído.
        p.box(-1, 1, 1, 0, 1, 2, "stripped_dark_oak_log");
        p.box(-2, 1, -3, 2, 1, -3, (x, y, z) -> Math.abs(x) == 2 ? "dark_oak_log[axis=x]" : "stripped_dark_oak_log[axis=x]");
        // Un arroyo que no hace ruido.
        p.round.disc(6, 4, 0, 2.6, 0, 0, of("water"));
        p.round.disc(6, 4, 0, 2.6, -1, -1, of("clay", "gravel", "moss_block"));
        p.round.disc(6, 4, 0, 2.6, 1, 1, (x, y, z) -> SitePen.chance(x, y, z) < 0.2 ? "lily_pad" : SitePen.AIR);
        p.npc(0, 2, 1, "melody", 180);
    }
}
