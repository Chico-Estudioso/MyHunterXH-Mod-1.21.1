package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.form.Form;
import com.myhunterxh.robe.RobeDesign;
import com.myhunterxh.robe.RobeState;
import com.myhunterxh.robe.Sticker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.village.Kin;
import com.myhunterxh.village.Round;
import com.myhunterxh.village.Villages;
import com.myhunterxh.village.tale.Beat;
import com.myhunterxh.village.tale.Elder;
import com.myhunterxh.village.tale.Tale;
import com.myhunterxh.village.tale.Tales;
import com.myhunterxh.worldgen.SitePiece;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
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
            NenCapabilityProvider.get(who.get()).innate().setRebirths(Math.max(1, NenCapabilityProvider.get(who.get()).innate().rebirths()));
            TaleTests.at(who.get(), home, Beat.TRAIL);
            turn(mine, true);
        }));
        steps.add(ExpeditionCheck.wait(40));
        steps.add(ExpeditionCheck.once(() -> {
            expect.accept(!Villages.sees(who.get(), home), "La entrada de " + home + " se ve sin que nadie le haya dicho dónde mirar");
            TaleTests.at(who.get(), home, Beat.DOOR);
            Tales.point(who.get());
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
        }));
        talk(steps, home);
        steps.add(ExpeditionCheck.once(() -> {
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

    // ── La conversación, de la puerta al medallón ─────────────────────────────

    private static Tale tale(Hollow home) { return NenCapabilityProvider.get(who.get()).village().tale(home); }

    /** Espera a que le pregunten y contesta eso. {@code -1} cierra sin contestar. */
    private static void answer(List<BooleanSupplier> steps, String what, int option) {
        steps.add(ExpeditionCheck.until("no le preguntan " + what, 1200, () -> {
            Speech.hurry(who.get());
            int ticket = StoryChoices.openTicket(who.get());
            if (ticket != 0) StoryChoices.answer(who.get(), ticket, option);
            return ticket != 0;
        }));
    }

    /** A cuánto está de quien manda en la aldea. */
    private static double gap(Hollow home) {
        CastEntity she = Villages.one(home, Kin.ELDER);
        return she == null ? Double.MAX_VALUE : she.distanceTo(who.get());
    }

    private static BooleanSupplier quiet(String what, BooleanSupplier done) {
        return ExpeditionCheck.until(what, 1200, () -> {
            Speech.hurry(who.get());
            return done.getAsBoolean() && !StoryDialogue.isPlaying(who.get());
        });
    }

    private static void talk(List<BooleanSupplier> steps, Hollow home) {
        steps.add(ExpeditionCheck.until("al entrar en " + home + " no le dan el alto", 60, () -> tale(home).is(Beat.TALK) && tale(home).isTold()));
        // Quien manda sale de lejos, llega andando y entonces habla.
        double[] far = new double[2];
        int[] walk = new int[1];
        steps.add(ExpeditionCheck.once(() -> far[0] = gap(home)));
        steps.add(ExpeditionCheck.until("no le preguntan de dónde viene", 1200, () -> {
            Speech.hurry(who.get());
            int ticket = StoryChoices.openTicket(who.get());
            if (ticket == 0) {
                walk[0]++;
                return false;
            }
            far[1] = gap(home);
            StoryChoices.answer(who.get(), ticket, -1);
            return true;
        }));
        steps.add(ExpeditionCheck.once(() -> {
            MyHunterXH.LOGGER.info("ALDEA {}: quien manda sale a {} bloques y habla a {}, {} ticks después", home.id(), String.format("%.1f", far[0]), String.format("%.1f", far[1]), walk[0]);
            expect.accept(far[0] > 15 && far[1] < Elder.NEAR + 1, "Quien manda en " + home + " no se acerca a hablar: sale a " + far[0] + " y habla a " + far[1]);
            expect.accept(walk[0] > 100, "Quien manda en " + home + " no llega andando: tarda " + walk[0] + " ticks");
            expect.accept(!tale(home).has(Tale.Once.MET), "Cerrar sin contestar cuenta como respuesta");
            Elder.talk(who.get(), home);
        }));
        answer(steps, "otra vez de dónde viene", 0);
        answer(steps, "qué quiere saber", 2);
        steps.add(ExpeditionCheck.once(() -> expect.accept(tale(home).questionsLeft() == Tale.QUESTIONS - 1 && tale(home).isAsked(2), "La pregunta que ha hecho no cuenta")));
        answer(steps, "si quiere saber algo más", Tale.QUESTIONS - 1);
        answer(steps, "a qué ha venido", 1);
        boolean[] worn = {false};
        steps.add(quiet("no se fijan en la ropa", () -> tale(home).has(Tale.Once.CAME)));
        steps.add(ExpeditionCheck.once(() -> {
            RobeState robe = NenCapabilityProvider.get(who.get()).robe();
            worn[0] = robe.isWorn();
            if (!worn[0]) {
                expect.accept(tale(home).is(Beat.TALK), "Sin túnica ya le dejan pelear");
                robe.earn(Sticker.UVOGIN);
                robe.setDraft(RobeDesign.BLANK.with(List.of(new RobeDesign.Placed(Sticker.UVOGIN, 4, 4))));
                robe.seal();
                robe.wear(true);
                Elder.talk(who.get(), home);
            }
        }));
        steps.add(quiet("con la túnica no le dejan pelear", () -> tale(home).is(Beat.STONE)));
        steps.add(ExpeditionCheck.once(() -> {
            expect.accept(NenCapabilityProvider.get(who.get()).race().isTaught(), "No le enseñan el Hatsu de " + home);
            // El torneo lo juega TourneyTests: aquí, lo que pasa al ganarlo.
            NenCapabilityProvider.get(who.get()).village().set(home, Round.values().length);
            Elder.talk(who.get(), home);
            expect.accept(tale(home).is(Beat.CHIEF) && who.get().getInventory().contains(new ItemStack(ModItems.RAVEN_MEDALLION.get())), "Al ganar el torneo no le dan el medallón");
            expect.accept(NenCapabilityProvider.get(who.get()).form().has(Form.of(Villages.race(home))), "El medallón no le da la forma de " + home);
        }));
        steps.add(ExpeditionCheck.until("nadie le pasa el medallón", 400, () -> StoryDialogue.isPlaying(who.get())));
        steps.add(quiet("la escena del medallón no acaba", () -> true));
        steps.add(ExpeditionCheck.once(() -> {
            CompoundTag tag = tale(home).save();
            tag.putLong("gift", -1000);
            tale(home).load(tag);
            who.get().getInventory().clearContent();
            Elder.talk(who.get(), home);
            expect.accept(who.get().getInventory().contains(new ItemStack(ModItems.RAVEN_MEDALLION.get())), "A quien pierde el medallón no se le da otro");
        }));
        answer(steps, "si recoge lo que le guardan", 0);
        steps.add(ExpeditionCheck.once(() -> expect.accept(who.get().getInventory().items.stream().filter(s -> !s.isEmpty()).count() > 1 && tale(home).gift() > -1000, "No le dan lo que le guardaban")));
        answer(steps, "si la deja salir", 0);
        steps.add(ExpeditionCheck.once(() -> {
            expect.accept(tale(home).has(Tale.Once.FREED), "Decir que sí no la deja salir");
            MyHunterXH.LOGGER.info("ALDEA {}: la conversación entera, hablada", home.id());
        }));
        steps.add(ExpeditionCheck.until("quien manda en " + home + " no vuelve a su sitio", 1600, () -> {
            CastEntity she = Villages.one(home, Kin.ELDER);
            return she != null && home.from(she.getX(), she.getZ()) < Hollow.PLAZA && she.blockPosition().closerThan(she.getRestrictCenter(), 1.5);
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
