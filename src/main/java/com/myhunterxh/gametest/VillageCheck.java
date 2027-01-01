package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.Race;
import com.myhunterxh.village.Kin;
import com.myhunterxh.village.Villages;
import com.myhunterxh.worldgen.SitePiece;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Las aldeas en un servidor de verdad: que salgan como dice su plano, que su entrada solo la encuentre y la cruce quien tiene que hacerlo, que haya gente y que de
 * allí solo se salga por la puerta. Parte de {@link IslandCheck}.
 */
final class VillageCheck {

    /** Trozos de terreno que se hacen alrededor de la plaza. */
    private static final int AROUND = 5;

    private static Supplier<ServerPlayer> who;
    private static BiConsumer<Boolean, String> expect;
    private static ExpeditionCheck.Place place;

    private VillageCheck() {}

    static void plan(List<BooleanSupplier> steps, Supplier<ServerPlayer> player, BiConsumer<Boolean, String> check, ExpeditionCheck.Place put) {
        who = player;
        expect = check;
        place = put;
        for (Hollow home : Hollow.values()) visit(steps, home);
    }

    private static ServerLevel land() { return who.get().server.getLevel(Porpora.DIM); }

    private static void visit(List<BooleanSupplier> steps, Hollow home) {
        Race mine = Race.valueOf(home.name()), other = mine == Race.VAMPIRO ? Race.LOBO : Race.VAMPIRO;
        Set<ChunkPos> pending = new HashSet<>();
        long[] start = {0};
        steps.add(() -> {
            if (start[0] == 0) {
                start[0] = System.currentTimeMillis();
                hold(home.x, home.z, AROUND, true, pending);
                hold(home.doorX, home.doorZ, 2, true, pending);
            }
            pending.removeIf(c -> land().getChunkSource().getChunkNow(c.x, c.z) != null);
            long took = System.currentTimeMillis() - start[0];
            if (!pending.isEmpty() && took < 180_000) return false;
            expect.accept(pending.isEmpty(), "Aldea " + home + " sin generar: " + pending.size());
            MyHunterXH.LOGGER.info("ALDEA {}: terreno en {} ms", home.id(), took);
            return true;
        });
        steps.add(ExpeditionCheck.once(() -> built(home)));

        // Delante de la entrada, con todo el Continente abierto.
        BlockPos[] door = new BlockPos[1];
        steps.add(ExpeditionCheck.once(() -> {
            NenCapabilityProvider.get(who.get()).expedition().setGuest(false);
            door[0] = Villages.door(land(), home);
            expect.accept(Math.abs(door[0].getY() - land().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, home.doorX, home.doorZ - 5) + 1) <= 1, "El claro de " + home + " no está llano");
            turn(other, true);
            place.at(home.doorX + 0.5, door[0].getY() + 1, home.doorZ + 0.5);
        }));
        steps.add(ExpeditionCheck.wait(40));
        steps.add(ExpeditionCheck.once(() -> {
            expect.accept(!Villages.sees(who.get(), home) && Villages.where(who.get()) == null, "Quien no es de " + home + " da con su aldea");
            turn(mine, false);
        }));
        steps.add(ExpeditionCheck.wait(40));
        steps.add(ExpeditionCheck.once(() -> {
            expect.accept(!Villages.sees(who.get(), home) && Villages.where(who.get()) == null, "A la aldea de " + home + " se entra sin usar el Gyo");
            place.at(home.doorX + 0.5, door[0].getY() + 1, home.doorZ - 10.5);
            turn(mine, true);
        }));
        steps.add(ExpeditionCheck.until("con el Gyo no se ve la entrada de " + home, 60, () -> Villages.sees(who.get(), home)));
        steps.add(ExpeditionCheck.once(() -> place.at(home.doorX + 0.5, door[0].getY() + 1, home.doorZ + 0.5)));
        steps.add(ExpeditionCheck.until("no se entra en la aldea de " + home, 60, () -> Villages.where(who.get()) == home));
        steps.add(ExpeditionCheck.until("falta gente en la aldea de " + home, 400, () -> Villages.headcount(home)[1] > 0 && Villages.headcount(home)[0] == Villages.headcount(home)[1]));
        steps.add(ExpeditionCheck.once(() -> {
            ServerPlayer p = who.get();
            expect.accept(land().getBlockState(p.blockPosition()).getCollisionShape(land(), p.blockPosition()).isEmpty() && !p.isInWall(), "Se entra en " + home + " dentro de una pared");
            for (Kin kin : Kin.values()) expect.accept(Villages.one(home, kin) != null, "En " + home + " no hay " + kin);
            CastEntity host = Villages.one(home, Kin.HOST);
            if (host != null) {
                float was = host.getHealth();
                host.hurt(p.damageSources().playerAttack(p), 500);
                expect.accept(host.getHealth() == was, "A la gente de " + home + " se le puede pegar");
            }
            // Hasta la cresta se puede subir; más allá no hay nada.
            BlockPos far = Villages.at(home, 0, 60, 130);
            place.at(far.getX() + 0.5, far.getY(), far.getZ() + 0.5);
        }));
        steps.add(ExpeditionCheck.until("se sale de la hoya de " + home + " saltando la pared", 60, () -> home.from(who.get().getX(), who.get().getZ()) < 90));
        steps.add(ExpeditionCheck.once(() -> {
            BlockPos gate = Villages.at(home, 0, 2, Hollow.GATE), step = Villages.at(home, 0, 1, Hollow.GATE + 3);
            place.at(step.getX() + 0.5, step.getY(), step.getZ() + 0.5);
            CommonHooks.onRightClickBlock(who.get(), InteractionHand.MAIN_HAND, gate, new BlockHitResult(Vec3.atCenterOf(gate), Direction.SOUTH, gate, false));
            expect.accept(Villages.where(who.get()) == null && who.get().blockPosition().closerThan(door[0], 8), "Por la puerta de " + home + " no se vuelve al claro: " + who.get().blockPosition().toShortString());
            // Quien deja de ser de esa raza no se queda dentro.
            turn(other, false);
            place.at(step.getX() + 0.5, step.getY(), step.getZ() + 0.5);
        }));
        steps.add(ExpeditionCheck.until("quien no es de " + home + " se queda en su aldea", 60, () -> Villages.where(who.get()) == null));
        steps.add(ExpeditionCheck.once(() -> {
            turn(Race.HUMANA, false);
            hold(home.x, home.z, AROUND, false, new HashSet<>());
            hold(home.doorX, home.doorZ, 2, false, new HashSet<>());
            MyHunterXH.LOGGER.info("ALDEA {}: viven {} en {}, entrada en {}", home.id(), Villages.headcount(home)[1], Villages.at(home, 0, 0, 0).toShortString(), door[0].toShortString());
        }));
    }

    private static void turn(Race race, boolean gyo) {
        NenCapabilityProvider.get(who.get()).race().setRace(race);
        NenCapabilityProvider.get(who.get()).setGyoActiveTicks(gyo ? 60 : 0);
    }

    private static void hold(int x, int z, int radius, boolean on, Set<ChunkPos> pending) {
        for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
            land().setChunkForced((x >> 4) + dx, (z >> 4) + dz, on);
            pending.add(new ChunkPos((x >> 4) + dx, (z >> 4) + dz));
        }
    }

    /** Bloque a bloque, lo que ha salido contra su plano. */
    private static void built(Hollow home) {
        ServerLevel level = land();
        BlockPos square = Villages.at(home, 0, 0, 0);
        SitePiece piece = new SitePiece(Site.of(home), square, Rotation.NONE);
        int[] count = new int[2];
        String[] first = {""};
        piece.drawing().each((x, y, z, want) -> {
            BlockPos at = piece.at(x, y, z);
            if (Math.abs(x) > AROUND * 16 || Math.abs(z) > AROUND * 16) return;
            count[0]++;
            BlockState got = level.getBlockState(at);
            if (got.is(want.getBlock()) || want.isAir() && !got.blocksMotion()) return;
            if (count[1]++ == 0) first[0] = x + "," + y + "," + z + ": " + got + " en vez de " + want;
        });
        double bad = 100.0 * count[1] / Math.max(1, count[0]);
        expect.accept(count[0] > 10_000 && bad < 1, "La aldea de " + home + " no es la de su plano: " + String.format("%.2f", bad) + " % de " + count[0] + " (" + first[0] + ")");
        // Lo que se pisa es donde dice el plano, y debajo hay terreno.
        int hollow = 0;
        for (int x = -Hollow.RIM; x <= Hollow.RIM; x += 2) for (int z = -Hollow.RIM; z <= Hollow.RIM; z += 2) {
            int floor = home.level(x, z);
            if (floor == Hollow.WALL) continue;
            BlockPos at = Villages.at(home, x, floor, z);
            if (!level.getBlockState(at).blocksMotion() && level.getFluidState(at).isEmpty()) hollow++;
        }
        expect.accept(hollow < 12, "En " + home + " hay " + hollow + " sitios sin suelo");
        String biome = level.getBiome(square).unwrapKey().map(k -> k.location().getPath()).orElse("?");
        expect.accept(biome.equals(home.biome()), "El bioma de " + home + " es " + biome);
        MyHunterXH.LOGGER.info("ALDEA {}: {} bloques, {} % distintos, {} sin suelo", home.id(), count[0], String.format("%.2f", bad), hollow);
    }
}
