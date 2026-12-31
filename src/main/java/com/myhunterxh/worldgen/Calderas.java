package com.myhunterxh.worldgen;

import com.mojang.datafixers.util.Pair;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.worldgen.site.CalderaShape;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.SpringFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;

/**
 * Dónde caen las tres Calderas de un mundo. De la semilla sale por dónde va cada una, repartidas alrededor del origen; ahí se busca el sitio más
 * llano y seco. Siempre hay una de cada, y siempre donde mismo: no se guarda nada, se vuelve a calcular.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Calderas {

    /** Cómo está cada una, y a qué distancia del origen se busca. */
    public enum Kind {
        LIT("caldera", 1700), TAKEN("caldera_taken", 2150), DARK("caldera_dark", 2600);

        public final String id;
        public final int far;

        Kind(String id, int far) {
            this.id = id;
            this.far = far;
        }

        public static @Nullable Kind byId(String id) {
            for (Kind k : values()) if (k.id.equals(id)) return k;
            return null;
        }

        /** Su pueblo, o null si todavía no se ha construido. */
        public @Nullable Site site() { return Site.byId(id); }
    }

    /**
     * @param center el suelo del pueblo, en el medio
     * @param seed   la de la forma de su montaña
     * @param mouths el terreno en cada una de {@link CalderaShape#MOUTHS}, contado desde ese suelo
     */
    public record Spot(Kind kind, BlockPos center, Rotation turn, int seed, int[] mouths) {
        public boolean isIn(int chunkX, int chunkZ) { return center.getX() >> 4 == chunkX && center.getZ() >> 4 == chunkZ; }

        /** A cuántos bloques del centro, sin contar la altura. */
        public double from(double x, double z) { return Math.hypot(x - center.getX(), z - center.getZ()); }

        public BlockPos at(int x, int y, int z) { return new BlockPos(x, y, z).rotate(turn).offset(center); }

        /** ¿Es el valle o su túnel, contando los sótanos? */
        public boolean isInside(BlockPos pos) {
            double far = from(pos.getX(), pos.getZ());
            return far <= CalderaShape.REACH && pos.getY() >= center.getY() - CalderaShape.DEEP && (far <= CalderaShape.VALLEY + 2 || isInTunnel(pos));
        }

        /** Al revés que {@link #at}: qué punto del plano es ese. */
        public BlockPos plan(BlockPos pos) {
            return pos.subtract(center).rotate(switch (turn) {
                case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
                case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
                default -> turn;
            });
        }

        private boolean isInTunnel(BlockPos pos) {
            BlockPos plan = plan(pos);
            return CalderaShape.isInTunnel(plan.getX(), plan.getY(), plan.getZ(), mouths[1]);
        }
    }

    /** Lo que hace falta saber del terreno, sin haberlo generado. */
    private record Land(ChunkGenerator generator, RandomState state, LevelHeightAccessor height, RegistryAccess registries, long seed) {
        /** El último bloque del suelo, sin contar el agua. */
        int ground(int x, int z) { return generator.getFirstFreeHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, height, state) - 1; }

        Holder<Biome> biome(int x, int z) { return generator.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(generator.getSeaLevel() + 20), QuartPos.fromBlock(z), state.sampler()); }
    }

    /** Donde una montaña así no pinta nada: mar, río, playa, selva, desierto, pantano. */
    private static final TagKey<Biome> UNFIT = TagKey.create(Registries.BIOME, MyHunterXH.id("no_caldera"));

    private static final long SALT = 0x6A09E667L;
    /** Cuánto se aparta del sitio que tocaba, en trozos de terreno, y de cuántos en cuántos se prueba. */
    private static final int SEARCH = 40, STEP = 4;
    /** Cuántos sitios se miden como mucho, y con qué desnivel ya no se busca más. */
    private static final int MEASURED = 110, FLAT = 13;
    /** Lo que se separa de una aldea, en trozos de terreno, y de los demás edificios del mod, en bloques. */
    private static final int FROM_VILLAGE = 13, FROM_SITES = CalderaShape.REACH + 40;
    /** Hasta dónde sube o baja el terreno de fuera respecto al pueblo sin que el sendero y el túnel queden raros. */
    private static final int LOWEST = -12, HIGHEST = 14;

    /** Por mundo: las tres, o el cálculo a medias. */
    private static final Map<RandomState, FutureTask<List<Spot>>> WORLDS = Collections.synchronizedMap(new WeakHashMap<>());
    /** El mundo normal de la partida, para cuando solo se sabe la semilla. */
    private static volatile Home home;
    /** Todos los centros que se saben, de cualquier mundo: descarta casi todo sin mirar más. */
    private static volatile int[][] centers = {};

    private record Home(long seed, FutureTask<List<Spot>> task) {}

    private Calderas() {}

    // ── Preguntar ─────────────────────────────────────────────────────────────

    /** Se calculan al arrancar, por detrás: cuando alguien pregunte ya están. */
    @SubscribeEvent
    public static void onStarted(final ServerStartedEvent event) {
        ServerLevel level = event.getServer().overworld();
        FutureTask<List<Spot>> task = task(land(level));
        home = new Home(level.getSeed(), task);
        Util.backgroundExecutor().execute(task);
    }

    public static Spot spot(ServerLevel level, Kind kind) { return get(task(land(level))).get(kind.ordinal()); }

    /** Lo mismo, pero sin esperar: null si todavía se está calculando. */
    public static @Nullable Spot known(ServerLevel level, Kind kind) {
        FutureTask<List<Spot>> task = WORLDS.get(level.getChunkSource().randomState());
        return task == null || task.state() != Future.State.SUCCESS ? null : task.resultNow().get(kind.ordinal());
    }

    static Spot spot(Structure.GenerationContext c, Kind kind) { return get(task(land(c))).get(kind.ordinal()); }

    /** En qué trozo de terreno está, sabiendo solo la semilla. Null si no es la de esta partida. */
    static @Nullable Spot spot(long seed, Kind kind) {
        Home h = home;
        return h == null || h.seed != seed ? null : get(h.task).get(kind.ordinal());
    }

    /** ¿Empieza ahí? Mientras no se sepa del todo dice que sí cerca de donde toca, y lo decide {@link CalderaStructure}. */
    static boolean mayStart(RandomState state, long seed, Kind kind, int chunkX, int chunkZ) {
        FutureTask<List<Spot>> task = WORLDS.get(state);
        if (task != null && task.state() == Future.State.SUCCESS) return task.resultNow().get(kind.ordinal()).isIn(chunkX, chunkZ);
        ChunkPos aim = aim(seed, kind);
        return Math.max(Math.abs(chunkX - aim.x), Math.abs(chunkZ - aim.z)) <= SEARCH;
    }

    /** ¿Está ahí una de verdad? En una partida de antes, ese terreno podía estar ya hecho. */
    public static @Nullable StructureStart standing(ServerLevel level, Spot spot) {
        Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceKey.create(Registries.STRUCTURE, MyHunterXH.id(spot.kind.id)));
        if (structure == null) return null;
        StructureStart start = level.getChunk(spot.center.getX() >> 4, spot.center.getZ() >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(structure);
        return start != null && start.isValid() ? start : null;
    }

    /** ¿Le pisaría el sitio a una Caldera? Para los demás edificios del mod. */
    static boolean isTaken(Structure.GenerationContext c, int x, int z) {
        for (Kind kind : Kind.values()) {
            ChunkPos aim = aim(c.seed(), kind);
            int most = (SEARCH + 1) * 16 + FROM_SITES;
            if (Math.abs(x - aim.getMiddleBlockX()) > most || Math.abs(z - aim.getMiddleBlockZ()) > most) continue;
            if (spot(c, kind).from(x, z) < FROM_SITES) return true;
        }
        return false;
    }

    /**
     * Lo que la naturaleza no pone: árboles y maleza en las calles del pueblo, ni manantiales de lava o de agua en toda la montaña. Se pregunta una
     * vez por cada árbol y cada mata del mundo, así que casi siempre acaba en la primera línea.
     */
    public static boolean keepsOut(WorldGenLevel level, BlockPos pos, Feature<?> feature) {
        int reach = feature instanceof SpringFeature ? CalderaShape.REACH : CalderaShape.VALLEY + 3;
        if (!isNear(pos, reach) || !(level instanceof WorldGenRegion region)) return false;
        FutureTask<List<Spot>> task = WORLDS.get(region.getLevel().getChunkSource().randomState());
        if (task == null || task.state() != Future.State.SUCCESS) return false;
        for (Spot s : task.resultNow()) if (s.kind.site() != null && s.from(pos.getX(), pos.getZ()) <= reach && pos.getY() > s.center.getY() - CalderaShape.DEEP / 2) return true;
        return false;
    }

    private static boolean isNear(BlockPos pos, int reach) {
        for (int[] c : centers) if (Math.abs(pos.getX() - c[0]) <= reach && Math.abs(pos.getZ() - c[1]) <= reach) return true;
        return false;
    }

    // ── Calcular ──────────────────────────────────────────────────────────────

    private static Land land(ServerLevel l) { return new Land(l.getChunkSource().getGenerator(), l.getChunkSource().randomState(), l, l.registryAccess(), l.getSeed()); }

    private static Land land(Structure.GenerationContext c) { return new Land(c.chunkGenerator(), c.randomState(), c.heightAccessor(), c.registryAccess(), c.seed()); }

    private static FutureTask<List<Spot>> task(Land land) { return WORLDS.computeIfAbsent(land.state, s -> new FutureTask<>(() -> find(land))); }

    /** Lo calcula quien llega primero; los demás esperan. No depende de nada que tenga que hacer otro hilo. */
    private static List<Spot> get(FutureTask<List<Spot>> task) {
        task.run();
        try {
            return task.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se ha cortado la búsqueda de las Calderas", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("No se ha podido buscar sitio a las Calderas", e.getCause());
        }
    }

    private static List<Spot> find(Land land) {
        long start = Util.getMillis();
        List<Spot> out = new ArrayList<>();
        for (Kind kind : Kind.values()) out.add(find(land, kind));
        synchronized (Calderas.class) {
            int[][] more = Arrays.copyOf(centers, centers.length + out.size());
            for (int i = 0; i < out.size(); i++) more[centers.length + i] = new int[] {out.get(i).center.getX(), out.get(i).center.getZ()};
            centers = more;
        }
        MyHunterXH.LOGGER.debug("Calderas en {} ms: {}", Util.getMillis() - start, out.stream().map(s -> s.kind.id + " " + s.center.toShortString()).toList());
        return List.copyOf(out);
    }

    /** Hacia dónde va cada una: a un tercio de vuelta de la anterior, y cada vez más lejos. */
    private static ChunkPos aim(long seed, Kind kind) {
        RandomSource random = RandomSource.create(seed ^ SALT);
        double angle = random.nextDouble() * 360;
        for (int i = 0; i < kind.ordinal(); i++) angle += 105 + random.nextDouble() * 30;
        return new ChunkPos((int) Math.round(Math.cos(Math.toRadians(angle)) * kind.far) >> 4, (int) Math.round(Math.sin(Math.toRadians(angle)) * kind.far) >> 4);
    }

    private static Spot find(Land land, Kind kind) {
        ChunkPos aim = aim(land.seed, kind);
        record Try(ChunkPos at, int unfit, int far) {}
        List<Try> tries = new ArrayList<>();
        for (int dx = -SEARCH; dx <= SEARCH; dx += STEP) for (int dz = -SEARCH; dz <= SEARCH; dz += STEP) {
            ChunkPos at = new ChunkPos(aim.x + dx, aim.z + dz);
            int x = at.getMiddleBlockX(), z = at.getMiddleBlockZ(), unfit = land.biome(x, z).is(UNFIT) ? 3 : 0;
            for (int i = 0; i < 4; i++) if (land.biome(x + (i < 2 ? 80 : -80), z + (i % 2 == 0 ? 80 : -80)).is(UNFIT)) unfit++;
            tries.add(new Try(at, unfit, dx * dx + dz * dz));
        }
        tries.sort(Comparator.comparingInt(Try::unfit).thenComparingInt(Try::far));
        List<Pair<RandomSpreadStructurePlacement, StructureSet>> villages = villages(land);
        int sea = land.generator.getSeaLevel(), bestScore = Integer.MAX_VALUE, bestFloor = sea + 1;
        ChunkPos best = tries.getFirst().at;
        for (Try t : tries.subList(0, Math.min(MEASURED, tries.size()))) {
            int score = t.unfit * 25 + (hasVillage(land, villages, t.at) ? 60 : 0);
            if (score >= bestScore) continue;
            int[] heights = new int[13];
            for (int i = 0; i < heights.length; i++) {
                double a = i * Math.PI / 4, r = i == 12 ? 0 : i >= 8 ? 60 : CalderaShape.REACH - 5;
                heights[i] = land.ground(t.at.getMiddleBlockX() + (int) (Math.cos(a) * r), t.at.getMiddleBlockZ() + (int) (Math.sin(a) * r));
                if (heights[i] < sea) score += 12;
            }
            Arrays.sort(heights);
            score += heights[12] - heights[0];
            if (score >= bestScore) continue;
            bestScore = score;
            best = t.at;
            bestFloor = Math.max(sea + 1, heights[6]);
            if (score <= FLAT) break;
        }
        RandomSource random = RandomSource.create(land.seed ^ SALT * 31 + kind.ordinal());
        Rotation turn = Rotation.getRandom(random);
        // Ni la cumbre se sale por arriba ni el sótano por abajo: en un mundo plano, el pueblo queda más alto que lo de fuera.
        int floor = Math.clamp(bestFloor, land.height.getMinBuildHeight() + CalderaShape.CELLAR, land.height.getMaxBuildHeight() - CalderaShape.HIGH - 4);
        BlockPos center = new BlockPos(best.getMiddleBlockX(), floor, best.getMiddleBlockZ());
        int[] mouths = new int[CalderaShape.MOUTHS.length];
        for (int i = 0; i < mouths.length; i++) {
            BlockPos at = new BlockPos(CalderaShape.MOUTHS[i][0], 0, CalderaShape.MOUTHS[i][1]).rotate(turn).offset(center);
            mouths[i] = Math.clamp(land.ground(at.getX(), at.getZ()) - center.getY(), Math.max(LOWEST, sea - center.getY()), HIGHEST);
        }
        return new Spot(kind, center, turn, random.nextInt(), mouths);
    }

    private static List<Pair<RandomSpreadStructurePlacement, StructureSet>> villages(Land land) {
        List<Pair<RandomSpreadStructurePlacement, StructureSet>> out = new ArrayList<>();
        for (StructureSet set : land.registries.registryOrThrow(Registries.STRUCTURE_SET)) {
            if (set.placement() instanceof RandomSpreadStructurePlacement p && !(p instanceof CalderaPlacement) && set.structures().stream().anyMatch(e -> e.structure().is(StructureTags.VILLAGE))) out.add(Pair.of(p, set));
        }
        return out;
    }

    /** ¿Tocaría una aldea debajo? */
    private static boolean hasVillage(Land land, List<Pair<RandomSpreadStructurePlacement, StructureSet>> villages, ChunkPos at) {
        for (var v : villages) for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) {
            int apart = v.getFirst().spacing();
            ChunkPos there = v.getFirst().getPotentialStructureChunk(land.seed, at.x + i * apart, at.z + j * apart);
            if (Math.max(Math.abs(there.x - at.x), Math.abs(there.z - at.z)) > FROM_VILLAGE) continue;
            Holder<Biome> biome = land.biome(there.getMiddleBlockX(), there.getMiddleBlockZ());
            if (v.getSecond().structures().stream().anyMatch(e -> e.structure().value().biomes().contains(biome))) return true;
        }
        return false;
    }
}
