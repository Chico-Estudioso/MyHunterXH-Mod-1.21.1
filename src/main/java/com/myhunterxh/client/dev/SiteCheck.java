package com.myhunterxh.client.dev;

import com.mojang.datafixers.util.Pair;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.caldera.FurnadoomEntity;
import com.myhunterxh.caldera.FurnadoomFight;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.Race;
import com.myhunterxh.squad.Garrison;
import com.myhunterxh.squad.Ground;
import com.myhunterxh.squad.Grounds;
import com.myhunterxh.squad.Layout;
import com.myhunterxh.story.StoryEncounters;
import com.myhunterxh.village.Villages;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.SitePiece;
import com.myhunterxh.worldgen.site.BridgePlan;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Los edificios del mundo en un mundo normal, con sus montes y sus árboles: busca cada {@link Site}, va hasta él y le hace una foto por fuera
 * y, si se puede entrar, otra por dentro. Parte {@code edificios} de {@link ClientCheck}. Deja una línea {@code EDIFICIO} por cada uno.
 */
final class SiteCheck {

    /** A cuántos trozos de terreno se busca, y desde dónde. */
    private static final int SEARCH = 100;

    private static volatile SitePiece found;
    /** El que lo guarda, si lo guarda alguien. */
    private static volatile Ground ground;
    private static volatile boolean lost;

    private SiteCheck() {}

    static void plan(Minecraft mc) {
        ClientCheck.then(20, () -> {
            ClientCheck.see(mc, 7);
            ClientCheck.server(p -> {
                p.server.setDifficulty(Difficulty.NORMAL, true); // en pacífico, media casa se queda vacía
                p.server.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server);
                p.server.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server);
                p.setGameMode(GameType.SPECTATOR);
            });
        });
        for (Site site : Site.values()) if (!site.isPart() && !site.isTown() && !site.isVillage()) visit(mc, site);
        town(mc);
        other(mc, Calderas.Kind.TAKEN, "tomada", "liberada");
        other(mc, Calderas.Kind.DARK, "apagada", "encendida");
        for (Hollow home : Hollow.values()) village(mc, home);
    }

    // ── La Caldera ────────────────────────────────────────────────────────────

    /** Desde fuera, desde la cumbre, en la plaza y delante de la Prensa. */
    private static final Map<String, Vec3[]> TOWN = new LinkedHashMap<>();
    static {
        TOWN.put("", new Vec3[] {new Vec3(-70, 112, -128), new Vec3(0, 35, 0)});
        TOWN.put("-valle", new Vec3[] {new Vec3(30, 55, 40), new Vec3(-4, 4, -4)});
        TOWN.put("-plaza", new Vec3[] {new Vec3(11.5, 8, 31.5), new Vec3(-3, 6, 14)});
        TOWN.put("-prensa", new Vec3[] {new Vec3(-6, 6, 8), new Vec3(0.5, 4, -2)});
        TOWN.put("-puesto", new Vec3[] {new Vec3(-16.5, 3.2, 25), new Vec3(-20.5, 1, 19)}); // Virsical y sus agujeros
        TOWN.put("-puerta", new Vec3[] {new Vec3(-6, 2.8, 23), new Vec3(-2.5, 1.4, 18.5)}); // Ronoban, barriendo encima de la casa de Virsical
    }

    private static void town(Minecraft mc) {
        ClientCheck.then(1, () -> {
            found = null;
            lost = false;
            // Al cambiar la distancia el juego vuelve a repartir el terreno alrededor de la cámara: si sigue en el sitio de antes, aquí no se dibuja nada.
            mc.setCameraEntity(mc.player);
            ClientCheck.see(mc, 12);
            ClientCheck.server(p -> goToTown(p, Calderas.Kind.LIT));
        });
        ClientCheck.when(() -> lost || found != null && here(mc) && ClientCheck.isGroundLoaded(mc), ClientCheck.SITE_WAIT, () -> {
            if (lost) return;
            if (found == null || !here(mc) || !ClientCheck.isGroundLoaded(mc)) ClientCheck.error("No llega el terreno de La Caldera");
            ClientCheck.standIn(mc);
        });
        TOWN.forEach((name, view) -> {
            ClientCheck.then(1, () -> { if (found != null) aim(mc, view[0], view[1]); });
            ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> { if (found != null) photo(mc, "edificio-caldera" + name); });
        });
        // Desde fuera otra vez, sin que Minecraft se salte los trozos que cree tapados. Un hueco que salga también aquí son bloques que faltan.
        ClientCheck.then(1, () -> {
            mc.smartCull = false;
            if (found != null) aim(mc, TOWN.get("")[0], TOWN.get("")[1]);
        });
        ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> {
            if (found != null) photo(mc, "edificio-caldera-entera");
            mc.smartCull = true;
        });
        ClientCheck.then(1, () -> {
            ClientCheck.see(mc, 7);
            ClientCheck.server(p -> {
                int[] folk = Towns.headcount(Calderas.Kind.LIT);
                MyHunterXH.LOGGER.info("CALDERA: viven {} de {}", folk[0], folk[1]);
                if (folk[0] < folk[1] || folk[1] == 0) ClientCheck.error("En La Caldera falta gente: " + folk[0] + " de " + folk[1]);
                if (!Towns.isTold(p)) ClientCheck.error("Estar en La Caldera no la apunta en el GPS");
                p.setGameMode(GameType.SPECTATOR);
            });
        });
    }

    /** Una de las otras dos, tal como se la encuentra uno, y la plaza cuando ya está arreglada. */
    private static void other(Minecraft mc, Calderas.Kind kind, String now, String later) {
        ClientCheck.then(1, () -> {
            found = null;
            lost = false;
            mc.setCameraEntity(mc.player);
            ClientCheck.server(p -> {
                NenCapabilityProvider.get(p).setExamCompleted(true);
                NenCapabilityProvider.get(p).stars().setEnrolled(true);
                goToTown(p, kind);
            });
        });
        ClientCheck.when(() -> lost || found != null && here(mc) && ClientCheck.isGroundLoaded(mc), ClientCheck.SITE_WAIT, () -> {
            if (lost) return;
            if (found == null || !here(mc) || !ClientCheck.isGroundLoaded(mc)) ClientCheck.error("No llega el terreno de La Caldera " + now);
            ClientCheck.standIn(mc);
        });
        Map<String, Vec3[]> views = new LinkedHashMap<>();
        views.put("-plaza", TOWN.get("-plaza"));
        if (kind == Calderas.Kind.TAKEN) {
            views.put("-sotano", new Vec3[] {new Vec3(9.5, -5.6, 3.4), new Vec3(-3, -8, -6)});
            views.put("-celda", new Vec3[] {new Vec3(8.6, -7.2, -2.4), new Vec3(13.5, -7.9, -3.5)});
        } else {
            views.put("-prensa", TOWN.get("-prensa"));
            views.put("-horno", new Vec3[] {new Vec3(10.4, 2.6, -3.4), new Vec3(12.5, 1.5, -9.5)});
        }
        views.forEach((name, view) -> {
            ClientCheck.then(1, () -> { if (found != null) aim(mc, view[0], view[1]); });
            ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> { if (found != null) photo(mc, "edificio-caldera-" + now + name); });
        });
        if (kind == Calderas.Kind.DARK) furnadoom(mc);
        ClientCheck.then(1, () -> {
            if (found == null) return;
            aim(mc, TOWN.get("-plaza")[0], TOWN.get("-plaza")[1]);
            ClientCheck.server(p -> {
                MyHunterXH.LOGGER.info("CALDERA {}: {}", now, Towns.state(p.serverLevel(), kind));
                if (!Towns.settle(p.serverLevel(), kind, true)) ClientCheck.error("La Caldera " + now + " no se arregla");
            });
        });
        ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> { if (found != null) photo(mc, "edificio-caldera-" + later + "-plaza"); }, 60);
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.setGameMode(GameType.SPECTATOR)));
    }

    /** Dónde se le pone delante quien juega, y desde dónde se la mira: de tres cuartos, a la altura de los ojos. */
    private static final Vec3 BEFORE = new Vec3(0, 1, 8), FROM = new Vec3(5.5, 2.9, 10), ON = new Vec3(0, 1.7, 5);
    private static volatile FurnadoomFight fight;

    /**
     * Furnadoom: dormida, levantándose, sus dos golpes en el tick en que caen, con el horno abierto, vencida y de aliada. Menos la primera, todas con visión nocturna: la nave está a
     * oscuras y lo que hay que mirar es el cuerpo.
     */
    private static void furnadoom(Minecraft mc) {
        ClientCheck.then(1, () -> {
            fight = null;
            if (found == null) return;
            ClientCheck.server(p -> {
                Towns.watch(p.serverLevel(), false);
                Vec3 at = world(BEFORE), to = world(ON).subtract(at);
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
                p.connection.teleport(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-to.x, to.z)), 0);
            });
        });
        ClientCheck.then(30, () -> { if (found != null) aim(mc, FROM, ON); });
        ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> {
            if (found == null) return;
            photo(mc, "furnadoom-dormida");
            ClientCheck.server(p -> {
                p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 600, 0, false, false));
                FurnadoomEntity it = Towns.furnadoom();
                if (it != null) p.interactOn(it, InteractionHand.MAIN_HAND);
                fight = StoryEncounters.current(p) instanceof FurnadoomFight f ? f : null;
                if (fight == null) ClientCheck.error("Furnadoom no se despierta: " + (it == null ? "no está" : it.mood()));
            });
        });
        ClientCheck.when(() -> found == null || fight != null, 100, () -> { if (found != null) aim(mc, FROM, ON); }, 1);
        shot(mc, "se-levanta", () -> fight.age() >= 30, 1);
        shot(mc, "alto", () -> fight.age() >= FurnadoomEntity.Act.WAKE.length + 14, 1);
        shot(mc, "palazo", () -> fight.blows() >= 1, 19);
        shot(mc, "llamarada-aviso", () -> fight.blows() >= 3, 14);
        shot(mc, "llamarada", () -> fight.isOpen(), 1);
        shot(mc, "horno-abierto", () -> fight.isOpen(), 16);
        ClientCheck.then(1, () -> ClientCheck.server(p -> { if (fight != null) fight.machine().setHealth(1); }));
        shot(mc, "rodilla", () -> fight.isWon(), 60);
        shot(mc, "aliada", () -> fight.machine().mood() == FurnadoomEntity.Mood.FRIEND, 70);
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            if (found != null && !Towns.isFriend(p.serverLevel())) ClientCheck.error("Vencida, Furnadoom no se queda de aliada");
            p.removeEffect(MobEffects.NIGHT_VISION);
            StoryEncounters.forget(p);
        }));
    }

    /** Una suya, cuando pase eso y unos ticks después. */
    private static void shot(Minecraft mc, String name, BooleanSupplier ready, int after) {
        ClientCheck.when(() -> fight == null || ready.getAsBoolean(), 1200, () -> {
            if (fight != null && !ready.getAsBoolean()) ClientCheck.error("Furnadoom no llega a hacer lo de la foto " + name);
        }, 1);
        ClientCheck.then(after, () -> { if (fight != null) photo(mc, "furnadoom-" + name); });
    }

    // ── Las aldeas ────────────────────────────────────────────────────────────

    /** Desde la pared del norte, desde la casa del Huésped, el callejón desde encima de la plaza (desde dentro, el puente lo tapa), y en la piedra con los suyos. */
    private static final Map<String, Vec3[]> VILLAGE = new LinkedHashMap<>();
    static {
        VILLAGE.put("", new Vec3[] {new Vec3(14, 44, -62), new Vec3(0, 2, 6)});
        VILLAGE.put("-desde-arriba", new Vec3[] {new Vec3(0, 24, 30), new Vec3(0, 3, -12)});
        VILLAGE.put("-callejon", new Vec3[] {new Vec3(1.5, 14.5, -9), new Vec3(0, 4, -44)});
        VILLAGE.put("-plaza", new Vec3[] {new Vec3(-7, 3.4, -8), new Vec3(2, 3, 12)});
    }

    private static void village(Minecraft mc, Hollow home) {
        ClientCheck.then(1, () -> {
            lost = false;
            found = new SitePiece(Site.of(home), Villages.at(home, 0, 0, 0), Rotation.NONE);
            mc.setCameraEntity(mc.player);
            ClientCheck.see(mc, 9);
            ClientCheck.server(p -> {
                p.setGameMode(GameType.CREATIVE); // a quien mira de espectador no le sale nadie
                p.server.getLevel(Porpora.DIM).setDayTime(4000);
                NenCapabilityProvider.get(p).race().setRace(Race.valueOf(home.name()));
                Villages.visit(p, home, true);
            });
        });
        ClientCheck.when(() -> here(mc) && ClientCheck.isGroundLoaded(mc), ClientCheck.SITE_WAIT, () -> {
            if (!here(mc) || !ClientCheck.isGroundLoaded(mc)) ClientCheck.error("No llega el terreno de la aldea " + home);
            ClientCheck.standIn(mc);
        });
        VILLAGE.forEach((name, view) -> {
            ClientCheck.then(1, () -> aim(mc, view[0], view[1]));
            ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> photo(mc, "aldea-" + home.id() + name));
        });
        // La entrada, sin el Gyo y con él, desde el mismo sitio.
        ClientCheck.then(1, () -> {
            mc.setCameraEntity(mc.player);
            ClientCheck.server(p -> {
                int[] here = Villages.headcount(home);
                MyHunterXH.LOGGER.info("ALDEA {}: viven {} de {}", home.id(), here[0], here[1]);
                if (here[0] < here[1] || here[1] == 0) ClientCheck.error("En la aldea " + home + " falta gente: " + here[0] + " de " + here[1]);
                Villages.visit(p, home, false);
            });
        });
        ClientCheck.when(() -> Math.hypot(mc.player.getX() - home.doorX, mc.player.getZ() - home.doorZ) < 40 && ClientCheck.isGroundLoaded(mc), ClientCheck.SITE_WAIT, () -> ClientCheck.standIn(mc));
        for (boolean gyo : new boolean[] {false, true}) {
            ClientCheck.then(1, () -> {
                Vec3 me = mc.player.position();
                ClientCheck.look(mc, new Vec3(-5, 3.2, 4.5), new Vec3(home.doorX + 0.5, me.y + 2.4, home.doorZ + 0.5).subtract(me));
                if (gyo) ClientCheck.server(p -> NenCapabilityProvider.get(p).setGyoActiveTicks(200));
            });
            ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> photo(mc, "aldea-" + home.id() + "-entrada" + (gyo ? "-gyo" : "")), 30);
        }
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            if (!Villages.sees(p, home)) ClientCheck.error("Con el Gyo no se ve la entrada de la aldea " + home);
            p.setGameMode(GameType.SPECTATOR);
        }));
    }

    private static void goToTown(ServerPlayer p, Calderas.Kind kind) {
        long start = Util.getMillis();
        Calderas.Spot spot = Calderas.spot(p.server.overworld(), kind);
        long took = Util.getMillis() - start;
        StructureStart built = Calderas.standing(p.server.overworld(), spot);
        p.setGameMode(GameType.CREATIVE); // a quien mira de espectador no le sale nadie
        if (built == null || !Towns.visit(p, kind)) {
            ClientCheck.error(kind.id + " no está donde dice que está, en " + spot.center().toShortString());
            lost = true;
            return;
        }
        MyHunterXH.LOGGER.info("EDIFICIO {}: en {}, a {} bloques, {} ms en encontrarlo", kind.id, spot.center().toShortString(), (int) spot.from(0, 0), took);
        found = built.getPieces().stream().filter(SitePiece.class::isInstance).map(SitePiece.class::cast).findFirst().orElse(null);
        lost = found == null;
    }

    private static void visit(Minecraft mc, Site site) {
        ClientCheck.then(1, () -> {
            found = null;
            lost = false;
            ClientCheck.server(p -> go(p, site));
        });
        ClientCheck.when(() -> lost || found != null && here(mc) && ClientCheck.isGroundLoaded(mc), ClientCheck.SITE_WAIT, () -> {
            if (found == null) {
                if (!lost) ClientCheck.error("No se encuentra " + site.id);
                return;
            }
            if (!here(mc) || !ClientCheck.isGroundLoaded(mc)) ClientCheck.error("No llega el terreno de " + site.id);
            ClientCheck.standIn(mc);
            if (site.buried) aim(mc, new Vec3(0, 1.5, 5), new Vec3(0, 0.5, -4));
            else outside(mc, site);
        });
        ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> {
            if (found == null) return;
            photo(mc, "edificio-" + site.id);
            ClientCheck.server(p -> people(p, site));
        });
        posters(mc, site);
        if (site == Site.BRIDGE || site == Site.FORTRESS || site == Site.BARRACKS || site == Site.BEAST_FOREST) inside(mc, site);
        if (site.hall == null) return;
        ClientCheck.then(1, () -> {
            if (found == null) return;
            int[] h = site.hall;
            double x = (h[0] + h[3]) / 2.0, y = h[1] + 1;
            aim(mc, new Vec3(h[0] + 2, y + 4.5, h[2] + 2), new Vec3(x + 2, y + 0.5, (h[2] + h[5]) / 2.0 + 2));
        });
        ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> { if (found != null) photo(mc, "edificio-" + site.id + "-sala"); });
    }

    /** Los carteles de «Se busca» que hay colgados, de cerca: en el porche y dentro del Puesto, y a los dos lados de la Sede. */
    private static void posters(Minecraft mc, Site site) {
        if (site == Site.HUNTER_POST) {
            wall(mc, "cartel-puesto-porche", new Vec3(-0.5, 4.2, -7), new Vec3(-0.5, 4.3, -2));
            wall(mc, "cartel-puesto", new Vec3(-0.5, 4.6, 3.4), new Vec3(-1.5, 4.3, 0));
        } else if (site == Site.ASSOCIATION_HQ) {
            wall(mc, "cartel-sede", new Vec3(0, 5, -2), new Vec3(0, 5, 10));
            wall(mc, "cartel-sede-entrada", new Vec3(0, 5, 7), new Vec3(-5, 5, -7));
        }
    }

    private static void wall(Minecraft mc, String name, Vec3 from, Vec3 to) {
        ClientCheck.then(1, () -> { if (found != null) aim(mc, from, to); });
        ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> {
            if (found == null) return;
            SitePiece here = found;
            ClientCheck.server(p -> {
                int hung = p.serverLevel().getEntitiesOfClass(Painting.class, AABB.of(here.getBoundingBox())).size(), plan = here.drawing().pictures.size();
                if (hung != plan) ClientCheck.error(name + ": hay " + hung + " carteles colgados y el plano tiene " + plan);
            });
            photo(mc, name);
        });
    }

    private static void photo(Minecraft mc, String name) {
        if (!ClientCheck.isGroundDrawn(mc)) ClientCheck.error("La foto " + name + " sale sin terreno");
        ClientCheck.photo(mc, name);
    }

    private static boolean here(Minecraft mc) { return mc.player.blockPosition().closerThan(found.at(0, 0, 0), 64); }

    /** Busca el más cercano desde donde esté y se va con él. */
    private static void go(ServerPlayer p, Site site) {
        ServerLevel level = p.server.getLevel(site.id.startsWith("porpora") ? Porpora.DIM : Level.OVERWORLD);
        Holder<Structure> structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, MyHunterXH.id(site.id)));
        BlockPos from = level == p.level() ? p.blockPosition() : BlockPos.ZERO;
        long start = Util.getMillis();
        Pair<BlockPos, Holder<Structure>> near = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure), from, SEARCH, false);
        long took = Util.getMillis() - start;
        if (near == null) {
            ClientCheck.error("No hay ningún " + site.id + " a " + SEARCH + " trozos (" + took + " ms)");
            lost = true;
            return;
        }
        BlockPos at = near.getFirst();
        StructureStart built = level.getChunk(at.getX() >> 4, at.getZ() >> 4, ChunkStatus.STRUCTURE_STARTS).getStartForStructure(structure.value());
        if (built == null || built.getPieces().isEmpty() || !(built.getPieces().getFirst() instanceof SitePiece piece)) {
            ClientCheck.error("Donde dice que está " + site.id + " no hay nada");
            lost = true;
            return;
        }
        // Con la cabeza dentro de un bloque la foto sale negra: en el puente, encima del paso.
        BlockPos center = piece.at(0, site.buried ? 1 : piece.half() > 0 ? BridgePlan.crest(piece.half()) + 2 : 2, 0);
        MyHunterXH.LOGGER.info("EDIFICIO {}: en {}, a {} bloques, {} ms en encontrarlo", site.id, center.toShortString(), (int) Math.sqrt(from.distSqr(center.atY(from.getY()))), took);
        Landing.to(p, level, center.getX() + 0.5, center.getY(), center.getZ() + 0.5, 0.0F, 0.0F);
        ground = null;
        Layout layout = Grounds.layout(built);
        if (layout != null) {
            NenCapabilityProvider.get(p).setExamCompleted(true);
            p.setGameMode(GameType.CREATIVE); // de espectador no hay nadie que se acerque
            ground = Grounds.open(level, layout, null, p);
        }
        found = piece;
    }

    /** De los sitios grandes, otra desde dentro, que es donde se pelea. */
    private static void inside(Minecraft mc, Site site) {
        ClientCheck.then(1, () -> {
            if (found == null) return;
            switch (site) {
                case BRIDGE -> aim(mc, new Vec3(0, 7, -found.half() - 20), new Vec3(0, 2, 0));
                case FORTRESS -> aim(mc, new Vec3(-20, 14, -20), new Vec3(2, 2, 4));
                case BARRACKS -> aim(mc, new Vec3(-18, 12, -20), new Vec3(2, 1, 4));
                default -> den(mc);
            }
        });
        ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> { if (found != null) photo(mc, "edificio-" + site.id + "-dentro"); });
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            if (ground != null) Grounds.drop(p.serverLevel(), ground.layout());
            p.setGameMode(GameType.SPECTATOR);
            ground = null;
        }));
    }

    /** La madriguera, desde donde no la tapen los árboles. */
    private static void den(Minecraft mc) {
        Vec3 to = new Vec3(0, 2, 0), best = null;
        int bestSeen = -1;
        for (double far : new double[] {22, 16, 11}) for (double up : new double[] {5, 9}) for (int turn = 0; turn < 360; turn += 30) {
            double a = Math.toRadians(turn);
            Vec3 from = new Vec3(Math.sin(a) * far, up, -Math.cos(a) * far);
            int seen = 0;
            for (double y : new double[] {1.5, 4}) for (double side : new double[] {-4, 0, 4}) {
                Vec3 end = world(new Vec3(Math.cos(a) * side, y, Math.sin(a) * side));
                HitResult hit = mc.level.clip(new ClipContext(world(from), end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
                if (hit.getType() == HitResult.Type.MISS || hit.getLocation().distanceTo(world(to)) < 8) seen++;
            }
            if (seen > bestSeen) {
                bestSeen = seen;
                best = from;
            }
        }
        aim(mc, best, to);
    }

    /** ¿Están los suyos? */
    private static void people(ServerPlayer p, Site site) {
        int living = p.serverLevel().getEntitiesOfClass(Mob.class, AABB.of(found.getBoundingBox()).inflate(8), Mob::isPersistenceRequired).size();
        MyHunterXH.LOGGER.info("EDIFICIO {}: viven {}", site.id, living);
        if (ground != null) {
            if (living == 0) ClientCheck.error("En " + site.id + " no hay nadie que lo guarde");
            MyHunterXH.LOGGER.info("LUGAR {}: ocupa {}, puestos {}, guarda {}", site.id, ground.layout().box(), ground.layout().posts().size(), ground instanceof Garrison g ? g.holder().id() + " " + g.verdict(p) : "bestias");
        } else if (living == 0 && !site.buried) ClientCheck.error("En " + site.id + " no hay nadie");
    }

    /** Desde delante de la puerta y en alto, o desde donde menos tapen los árboles y los montes. */
    private static void outside(Minecraft mc, Site site) {
        boolean bridge = found.half() > 0;
        int reach = bridge ? found.half() + 6 : site.reach, height = bridge ? 18 : site.height;
        double far = reach * 1.9 + height * 0.55;
        Vec3 to = new Vec3(0, height * 0.36, 0), best = null;
        int bestSeen = -1;
        for (double up : new double[] {0.34, 0.6}) for (int turn : bridge ? new int[] {-62, 62, -80, 80, -118, 118} : new int[] {-35, 35, -70, 70, 0, -120, 120, 180}) {
            double a = Math.toRadians(turn);
            Vec3 from = new Vec3(Math.sin(a) * far, to.y + far * up, -Math.cos(a) * far);
            int seen = 0;
            for (double y : new double[] {0.1, 0.35, 0.7}) for (double side : new double[] {-0.6, 0, 0.6}) {
                Vec3 edge = new Vec3(Math.cos(a) * side * reach, height * y, Math.sin(a) * side * reach);
                Vec3 eye = world(from), end = world(edge);
                HitResult hit = mc.level.clip(new ClipContext(eye, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
                // Lo primero que se ve tiene que ser ya el edificio.
                if (hit.getType() == HitResult.Type.MISS || found.getBoundingBox().inflatedBy(1).isInside(BlockPos.containing(hit.getLocation()))) seen++;
            }
            if (seen > bestSeen) {
                bestSeen = seen;
                best = from;
            }
        }
        aim(mc, best, to);
    }

    private static Vec3 world(Vec3 plan) {
        BlockPos o = found.at(0, 0, 0), x = found.at(1, 0, 0).subtract(o), z = found.at(0, 0, 1).subtract(o);
        return new Vec3(o.getX() + 0.5 + plan.x * x.getX() + plan.z * z.getX(), o.getY() + plan.y, o.getZ() + 0.5 + plan.x * x.getZ() + plan.z * z.getZ());
    }

    /** La cámara, con los dos puntos contados en el plano del edificio. */
    private static void aim(Minecraft mc, Vec3 from, Vec3 to) {
        Vec3 me = mc.player.position();
        ClientCheck.look(mc, world(from).subtract(me), world(to).subtract(me));
    }
}
