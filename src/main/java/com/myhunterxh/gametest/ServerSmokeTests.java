package com.myhunterxh.gametest;

import com.myhunterxh.dimension.Closing;
import com.myhunterxh.dimension.island.IslandSite;
import com.myhunterxh.dimension.continent.ContinentSite;
import com.myhunterxh.dimension.island.IslandShape;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.client.hatsu.HatsuFx;
import com.myhunterxh.client.hatsu.Looks;
import com.myhunterxh.common.registry.ModCapabilities;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.mission.MafiaMissions;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.story.underworld.UnderworldStory;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.site.CalderaShape;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Pruebas que la CI ejecuta en un servidor de Minecraft de verdad ({@code gradlew runGameTestServer}).
 * Que el servidor llegue a arrancar ya valida los JSON de dimensiones, biomas y estructuras, que la
 * compilación no mira. En una partida normal no se ejecutan.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ServerSmokeTests {

    private static final String FLOOR = "test_floor";

    private ServerSmokeTests() {}

    /** F1: los enemigos del Corazón Carmesí conservan su nivel al aparecer. */
    @GameTest(template = FLOOR)
    public static void enemyNenLevels(GameTestHelper helper) {
        checkLevel(helper, ModWorldNpcs.CARMESI_PURPURA, 8);
        checkLevel(helper, ModWorldNpcs.CARMESI_VERDUGO, 8);
        checkLevel(helper, ModWorldNpcs.CARMESI_ARTERIA, 23);
        checkLevel(helper, ModWorldNpcs.CARMESI_CORAZON, 39);
        checkLevel(helper, ModWorldNpcs.FORZADO, 5);
        checkLevel(helper, ModWorldNpcs.CARMESI_VENA, 20);
        checkLevel(helper, ModWorldNpcs.CARMESI_SANGRADOR, 22);
        helper.succeed();
    }

    /** Soltar terreno al cerrar no puede acaparar el hilo principal: un trozo a medio generar lo necesita para terminar ({@code ClosingMixin}). */
    @GameTest(template = FLOOR)
    public static void closingNeverSpins(GameTestHelper helper) {
        ChunkMap map = helper.getLevel().getChunkSource().chunkMap;
        long start = System.nanoTime();
        try {
            Field field = ChunkMap.class.getDeclaredField("unloadQueue");
            field.setAccessible(true);
            @SuppressWarnings("unchecked") Queue<Runnable> queue = (Queue<Runnable>) field.get(map);
            // Como un trozo que nunca está listo: cada vez que le toca, se pone otra vez a la cola. A los cinco segundos se rinde, para que la prueba acabe.
            queue.add(new Runnable() {
                @Override
                public void run() {
                    if (System.nanoTime() - start < 5_000_000_000L) queue.add(this);
                }
            });
            Method unloads = ChunkMap.class.getDeclaredMethod("processUnloads", BooleanSupplier.class);
            unloads.setAccessible(true);
            unloads.invoke(map, (BooleanSupplier) () -> true);
        } catch (ReflectiveOperationException e) {
            helper.fail("No se puede probar el cierre: " + e);
            return;
        }
        long ms = (System.nanoTime() - start) / 1_000_000;
        if (ms > 2_000) helper.fail("Soltando terreno se ha quedado " + ms + " ms sin dejar pasar a nadie");
        helper.succeed();
    }

    /**
     * Al cerrar, soltar terreno gasta su turno entero si algo no está listo, y Minecraft solo atiende el terreno a medias si le sobra tiempo. Aquí lo que se
     * suelta espera a una tarea del terreno: si nadie la atiende, no se cierra nunca ({@link Closing}).
     */
    @GameTest(template = FLOOR)
    public static void closingServesWhoWaits(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ChunkMap map = level.getChunkSource().chunkMap;
        boolean[] served = new boolean[1];
        int turns = 0;
        Closing.rehearsal = true;
        try {
            Field field = ChunkMap.class.getDeclaredField("unloadQueue"), main = ServerChunkCache.class.getDeclaredField("mainThreadProcessor");
            field.setAccessible(true);
            main.setAccessible(true);
            @SuppressWarnings("unchecked") Queue<Runnable> queue = (Queue<Runnable>) field.get(map);
            queue.add(new Runnable() {
                @Override
                public void run() {
                    if (!served[0]) queue.add(this);
                }
            });
            @SuppressWarnings("unchecked") BlockableEventLoop<Runnable> loop = (BlockableEventLoop<Runnable>) main.get(level.getChunkSource());
            loop.tell(() -> served[0] = true);
            Method unloads = ChunkMap.class.getDeclaredMethod("processUnloads", BooleanSupplier.class);
            unloads.setAccessible(true);
            for (; turns < 20 && !served[0]; turns++) unloads.invoke(map, (BooleanSupplier) () -> true);
        } catch (ReflectiveOperationException e) {
            helper.fail("No se puede probar el cierre: " + e);
            return;
        } finally {
            served[0] |= turns >= 20; // que no se quede dando vueltas en las demás pruebas
            Closing.rehearsal = false;
        }
        if (turns >= 20) helper.fail("En veinte vueltas nadie ha atendido lo que estaba esperando");
        helper.succeed();
    }

    private static void checkLevel(GameTestHelper helper, Supplier<EntityType<WorldNpcEntity>> type, int level) {
        WorldNpcEntity npc = type.get().spawn(helper.getLevel(), helper.absolutePos(new BlockPos(3, 2, 3)),
                MobSpawnType.EVENT);
        if (npc == null) {
            helper.fail("No aparece: " + type.get());
            return;
        }
        INenCapability cap = npc.getData(ModCapabilities.NEN);
        int got = cap.getHunterLevel();
        npc.discard();
        if (got != level) helper.fail(type.get() + ": nivel " + got + ", se esperaba " + level);
    }

    /** F2: al empezar el arco 2 las familias te dan trabajo con la reputación de partida; antes, no. */
    @GameTest(template = FLOOR)
    public static void mafiaJobsReachable(GameTestHelper helper) {
        INenCapability cap = new NenCapability();
        if (MafiaMissions.welcomes(cap)) helper.fail("La mafia da trabajo antes de empezar el arco 2");
        cap.setStoryStage(UnderworldStory.START_STAGE);
        if (!MafiaMissions.welcomes(cap)) helper.fail("La mafia no da trabajo al empezar el arco 2");
        helper.succeed();
    }

    /** Todas las técnicas tienen su icono en el jar. */
    @GameTest(template = FLOOR)
    public static void everyTechniqueHasIcon(GameTestHelper helper) {
        List<String> missing = new ArrayList<>();
        for (HatsuTechnique tech : HatsuRegistry.all()) {
            String path = "/assets/" + MyHunterXH.MOD_ID + "/textures/gui/hatsu/" + tech.id() + ".png";
            if (ServerSmokeTests.class.getResource(path) == null) missing.add(tech.id());
        }
        if (!missing.isEmpty()) helper.fail("Técnicas sin icono: " + missing);
        helper.succeed();
    }

    /** Los Hatsus con aspecto propio son los mismos para el servidor, que avisa de ellos, y para quien los dibuja; y los sonidos que piden existen. */
    @GameTest(template = FLOOR)
    public static void hatsuLooksMatch(GameTestHelper helper) {
        if (!HatsuLook.all().equals(Looks.all())) helper.fail("HatsuLook dice " + HatsuLook.all() + " y Looks " + Looks.all());
        for (String id : Looks.all()) {
            if (HatsuRegistry.get(id) == null) helper.fail("No hay técnica para el aspecto " + id);
            for (HatsuFx.Cue cue : Looks.of(id).cues()) {
                if (!BuiltInRegistries.SOUND_EVENT.containsKey(ResourceLocation.withDefaultNamespace(cue.sound()))) helper.fail(id + " pide un sonido que no existe: " + cue.sound());
            }
        }
        helper.succeed();
    }

    /** F4: cada estructura del mod se genera de verdad, sin errores. */
    @GameTest(template = FLOOR, timeoutTicks = 1200)
    public static void structuresGenerate(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<ResourceLocation> ids = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).listElements()
                .map(holder -> holder.key().location())
                .filter(id -> MyHunterXH.MOD_ID.equals(id.getNamespace()))
                .toList();
        if (ids.isEmpty()) helper.fail("No se ha registrado ninguna estructura del mod");

        List<String> failed = new ArrayList<>();
        int x = 4000;
        for (ResourceLocation id : ids) {
            switch (id.getPath()) {
                // Las de la isla de Pórpora solo se generan en su sitio.
                case "island_site" -> {
                    for (IslandSite site : IslandSite.values()) {
                        if (!place(level, id, site.x, site.floor, site.z)) failed.add(id.getPath() + " " + site.id);
                    }
                }
                // Las del Continente, también. Aquí, una de cada clase; todas, en ContinentCheck.
                case "continent" -> {
                    for (ContinentSite.Kind kind : ContinentSite.Kind.values()) {
                        if (kind == ContinentSite.Kind.WONDER) continue; // más anchas que el terreno que se carga
                        ContinentSite site = ContinentSite.all().stream().filter(s -> s.kind == kind).findFirst().orElseThrow();
                        if (!place(level, id, site.x, site.floor, site.z)) failed.add(id.getPath() + " " + site.id);
                    }
                }
                case "porpora_camp", "porpora_mine" -> {
                    BlockPos wild = wildSpot(id.getPath().equals("porpora_camp") ? 60 : 120);
                    if (!place(level, id, wild.getX(), wild.getY(), wild.getZ())) failed.add(id.getPath());
                }
                // El puente mide el río y aquí no lo hay: no puede salir en seco. Que salga donde sí lo hay lo mira SiteCheck.
                case "bridge" -> {
                    if (place(level, id, x, level.getSeaLevel(), 0)) failed.add("bridge, que ha salido sin río");
                    x += 512;
                }
                // De cada Caldera hay una, y solo en su sitio.
                case "caldera", "caldera_taken", "caldera_dark" -> {
                    Calderas.Spot spot = Calderas.spot(level, Calderas.Kind.byId(id.getPath()));
                    BlockPos there = spot.center();
                    if (!place(level, id, there.getX(), there.getY(), there.getZ(), (CalderaShape.REACH >> 4) + 2)) failed.add(id.getPath());
                    // La encendida, tal y como está en su plano, sótano incluido.
                    List<String> unlike = spot.kind() == Calderas.Kind.LIT ? Towns.unlike(level, spot) : List.of();
                    if (!unlike.isEmpty()) failed.add("la Caldera como en su plano: " + unlike.size() + " bloques, " + unlike.stream().limit(8).toList());
                }
                default -> {
                    if (!place(level, id, x, level.getSeaLevel(), 0)) failed.add(id.getPath());
                    x += 512;
                }
            }
        }
        if (!failed.isEmpty()) helper.fail("No se generan: " + failed);
        helper.succeed();
    }

    /** Coloca una estructura con el terreno ya cargado, como exige /place. */
    private static boolean place(ServerLevel level, ResourceLocation id, int x, int y, int z) { return place(level, id, x, y, z, 6); }

    static boolean place(ServerLevel level, ResourceLocation id, int x, int y, int z, int far) {
        for (int cx = -far; cx <= far; cx++) {
            for (int cz = -far; cz <= far; cz++) level.getChunk((x >> 4) + cx, (z >> 4) + cz);
        }
        boolean[] ok = {false};
        CommandSourceStack source = level.getServer().createCommandSourceStack().withLevel(level)
                .withCallback((success, result) -> ok[0] = success);
        level.getServer().getCommands().performPrefixedCommand(source,
                "place structure " + id + " " + x + " " + y + " " + z);
        return ok[0];
    }

    /** Un sitio salvaje de la isla en esa dirección, donde pueden salir campamentos y minas. */
    private static BlockPos wildSpot(int angle) {
        for (int r = 400; r < 900; r += 10) {
            int x = IslandShape.CENTER_X + (int) (Math.cos(Math.toRadians(angle)) * r);
            int z = IslandShape.CENTER_Z + (int) (Math.sin(Math.toRadians(angle)) * r);
            int mx = (x >> 4 << 4) + 8, mz = (z >> 4 << 4) + 8;
            if (IslandShape.isWild(mx, mz) && isLevel(mx, mz)) return new BlockPos(mx, (int) IslandShape.height(mx, mz), mz);
        }
        throw new IllegalStateException("No hay sitio salvaje a " + angle + " grados");
    }

    /** ¿Es lo bastante llano y seco para levantar algo? */
    private static boolean isLevel(int x, int z) {
        double low = Double.MAX_VALUE, high = -Double.MAX_VALUE;
        for (int[] at : new int[][] {{0, 0}, {12, 12}, {-12, 12}, {12, -12}, {-12, -12}}) {
            double y = IslandShape.height(x + at[0], z + at[1]);
            low = Math.min(low, y);
            high = Math.max(high, y);
        }
        return high - low <= 5 && low > 66;
    }
}
