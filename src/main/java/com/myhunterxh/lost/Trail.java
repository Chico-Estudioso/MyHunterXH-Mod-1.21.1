package com.myhunterxh.lost;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;
import java.util.function.Predicate;

/**
 * Lo que puede contar quien ha llegado andando hasta un sitio, y es verdad: sale del mundo, sin tener que cargarlo. Los biomas se miran por lo que son, no
 * por su nombre, y así valen también los de otros mods.
 *
 * @param sun    hacia dónde le quedaba la salida del sol: 0 de frente, y sigue como las agujas del reloj hasta 7
 * @param steps  lo que ha andado
 * @param ground qué pisa, uno de {@link #GROUNDS}
 * @param sound  qué se oye, uno de {@link #SOUNDS}
 * @param climb  1 si subió, -1 si bajó y 0 si ni una cosa ni la otra
 */
public record Trail(int sun, int steps, int ground, int sound, int climb) {

    private record Land(String id, Predicate<Holder<Biome>> is) {}

    /** Del más raro al más corriente: vale el primero que cuadre. */
    private static final List<Land> LANDS = List.of(
            land("mushroom", "is_mushroom"), new Land("badlands", b -> b.is(BiomeTags.IS_BADLANDS)), land("desert", "is_desert"), new Land("beach", b -> b.is(BiomeTags.IS_BEACH)),
            land("swamp", "is_swamp"), land("snow", "is_snowy"), new Land("jungle", b -> b.is(BiomeTags.IS_JUNGLE)), new Land("taiga", b -> b.is(BiomeTags.IS_TAIGA)),
            new Land("savanna", b -> b.is(BiomeTags.IS_SAVANNA)), land("flowers", "is_flower_forest"), land("birch", "is_birch_forest"), new Land("forest", b -> b.is(BiomeTags.IS_FOREST)),
            new Land("mountain", b -> b.is(BiomeTags.IS_MOUNTAIN)), new Land("hill", b -> b.is(BiomeTags.IS_HILL)), new Land("plains", b -> true));

    public static final List<String> GROUNDS = LANDS.stream().map(Land::id).toList();
    public static final List<String> SOUNDS = List.of("river", "sea", "birds", "parrots", "wolves", "frogs", "wind", "bees", "nothing");

    /** Lo que se redondea la cuenta de los pasos. */
    private static final int ROUND = 25;
    /** Desde cuánto se nota una cuesta, y hasta dónde se oye el agua. */
    private static final int SLOPE = 8, HEARS = 48;

    private static Land land(String id, String tag) {
        TagKey<Biome> key = TagKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath("c", tag));
        return new Land(id, b -> b.is(key));
    }

    public static Trail of(ServerLevel level, BlockPos from, BlockPos to) {
        double dx = to.getX() - from.getX(), dz = to.getZ() - from.getZ();
        Trail there = at(level, to);
        int rise = height(level, to) - height(level, from);
        return new Trail(sun(dx, dz), Math.max(ROUND, (int) Math.round(Math.hypot(dx, dz) / ROUND) * ROUND), there.ground, there.sound, rise > SLOPE ? 1 : rise < -SLOPE ? -1 : 0);
    }

    /** Solo cómo es el sitio, sin haber llegado andando. */
    public static Trail at(ServerLevel level, BlockPos to) {
        int ground = ground(biome(level, to.getX(), to.getZ()));
        return new Trail(0, ROUND, ground, SOUNDS.indexOf(sound(level, to, GROUNDS.get(ground))), 0);
    }

    /** El sol sale por el este: por qué lado le queda a quien anda hacia ahí. */
    static int sun(double dx, double dz) {
        double heading = Math.toDegrees(Math.atan2(dx, -dz)); // 0 = norte, 90 = este
        return Math.floorMod((int) Math.round((90 - heading) / 45), 8);
    }

    private static int ground(Holder<Biome> b) {
        for (int i = 0; i < LANDS.size(); i++) if (LANDS.get(i).is.test(b)) return i;
        return LANDS.size() - 1;
    }

    /** El agua que haya cerca se oye antes que nada. */
    private static String sound(ServerLevel level, BlockPos at, String ground) {
        for (int far = 16; far <= HEARS; far += 16) for (int i = 0; i < 8; i++) {
            Holder<Biome> b = biome(level, at.getX() + (int) (Math.cos(i * Math.PI / 4) * far), at.getZ() + (int) (Math.sin(i * Math.PI / 4) * far));
            if (b.is(BiomeTags.IS_RIVER)) return "river";
            if (b.is(BiomeTags.IS_OCEAN)) return "sea";
        }
        return switch (ground) {
            case "jungle" -> "parrots";
            case "taiga", "snow" -> "wolves";
            case "swamp" -> "frogs";
            case "mountain", "hill", "badlands" -> "wind";
            case "flowers", "plains" -> "bees";
            case "forest", "birch", "savanna" -> "birds";
            default -> "nothing";
        };
    }

    private static Holder<Biome> biome(ServerLevel level, int x, int z) { return level.getUncachedNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(level.getChunkSource().getGenerator().getSeaLevel()), QuartPos.fromBlock(z)); }

    /** Lo alto que está el terreno, esté o no cargado. */
    private static int height(ServerLevel level, BlockPos at) {
        if (level.isLoaded(at)) return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
        return level.getChunkSource().getGenerator().getBaseHeight(at.getX(), at.getZ(), Heightmap.Types.WORLD_SURFACE_WG, level, level.getChunkSource().randomState());
    }

    // ── Contarlo ──────────────────────────────────────────────────────────────

    private String which(Question q) {
        return switch (q) {
            case SUN -> String.valueOf(sun);
            case STEPS -> "n";
            case GROUND -> GROUNDS.get(ground);
            case SOUND -> SOUNDS.get(sound);
            case CLIMB -> climb > 0 ? "up" : climb < 0 ? "down" : "flat";
        };
    }

    /** Lo que contesta. */
    public Component answer(Question q) { return Lost.tr("says." + q.id() + "." + which(q), steps); }

    /** Lo mismo en dos palabras, para apuntarlo. */
    public Component note(Question q) { return Lost.tr("note." + q.id() + "." + which(q), steps); }

    // ── Guardarlo ─────────────────────────────────────────────────────────────

    int[] save() { return new int[] {sun, steps, ground, sound, climb}; }

    static Trail load(int[] from) {
        if (from.length < 5) return new Trail(0, ROUND, GROUNDS.size() - 1, SOUNDS.size() - 1, 0);
        return new Trail(Math.floorMod(from[0], 8), Math.max(1, from[1]), Math.clamp(from[2], 0, GROUNDS.size() - 1), Math.clamp(from[3], 0, SOUNDS.size() - 1), Integer.signum(from[4]));
    }
}
