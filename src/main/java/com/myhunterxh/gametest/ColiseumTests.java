package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.coliseum.ColiseumPass;
import com.myhunterxh.coliseum.ColiseumPlan;
import com.myhunterxh.coliseum.ColiseumTravel;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.entity.NpcBody;
import com.myhunterxh.nen.system.HeavensArena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** El plano del Coliseo y sus cuentas, sin mundo. Buscarle sitio, levantarlo y pelear dentro lo prueba {@link ColiseumCheck}. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ColiseumTests {

    private static final String FLOOR = "test_floor";

    private ColiseumTests() {}

    private static boolean isOpen(int x, int y, int z) {
        BlockState s = ColiseumPlan.at(x, y, z);
        return s == null || !s.blocksMotion();
    }

    /** Todo el aire al que se llega desde ahí, sin salir de la explanada ni pasar de esa altura. */
    private static Set<BlockPos> reach(BlockPos from, int top) {
        Set<BlockPos> seen = new HashSet<>(Set.of(from));
        ArrayDeque<BlockPos> todo = new ArrayDeque<>(seen);
        while (!todo.isEmpty()) {
            BlockPos at = todo.poll();
            for (Direction d : Direction.values()) {
                BlockPos next = at.relative(d);
                int x = next.getX(), y = next.getY(), z = next.getZ();
                if (y < 1 || y > top || x * x + z * z > ColiseumPlan.APRON * ColiseumPlan.APRON || !isOpen(x, y, z) || !seen.add(next)) continue;
                todo.add(next);
            }
        }
        return seen;
    }

    /** De una pista no se sale ni volando, y al vestíbulo se entra andando desde la calle sin poder colarse en las pistas. */
    @GameTest(template = FLOOR)
    public static void ringsAreClosed(GameTestHelper helper) {
        for (int ring = 0; ring < ColiseumPlan.RINGS; ring++) {
            int y = ColiseumPlan.ringY(ring);
            Set<BlockPos> air = reach(new BlockPos(0, y, 0), ColiseumPlan.TOP);
            for (BlockPos p : air) {
                if (Math.sqrt(p.getX() * p.getX() + p.getZ() * p.getZ()) > ColiseumPlan.RING + 1.6 || p.getY() < y || p.getY() > y + ColiseumPlan.STOREY) {
                    helper.fail("De la pista " + ring + " se puede salir por " + p);
                    return;
                }
            }
            if (air.size() < 2_500) helper.fail("La pista " + ring + " solo tiene " + air.size() + " huecos");
            for (int x = -5; x <= 5; x += 10) for (int up = 0; up < 3; up++) if (!isOpen(x, y + up, 0)) helper.fail("En la pista " + ring + " se empieza dentro de un bloque");
        }
        Set<BlockPos> hall = reach(BlockPos.containing(ColiseumPlan.ENTRY), ColiseumPlan.TOP);
        if (!hall.contains(BlockPos.containing(ColiseumPlan.DESK))) helper.fail("No se llega al mostrador");
        for (BlockPos door : new BlockPos[] {new BlockPos(0, 1, 20), new BlockPos(20, 1, 0), new BlockPos(-20, 1, 0)}) if (!hall.contains(door)) helper.fail("No se puede entrar por " + door);
        if (hall.stream().anyMatch(p -> p.getY() > ColiseumPlan.STOREY && p.getY() < ColiseumPlan.ringY(ColiseumPlan.RINGS) && p.getX() * p.getX() + p.getZ() * p.getZ() < ColiseumPlan.RING * ColiseumPlan.RING)) helper.fail("Desde el vestíbulo se llega a una pista");
        helper.succeed();
    }

    /** Cada victoria seguida quita espera, cuatro la quitan toda, y lo apuntado se guarda. */
    /** Lo que no se puede tocar es el Coliseo y nada más: ni al lado ni en la otra punta del mundo, donde un cuadrado ya no cabe en un entero. */
    @GameTest(template = FLOOR)
    public static void itEndsWhereItEnds(GameTestHelper helper) {
        if (!ColiseumPlan.covers(0, 0, 0) || !ColiseumPlan.covers(ColiseumPlan.APRON, 0, 0)) helper.fail("No protege ni su propio suelo");
        for (int far = ColiseumPlan.APRON + 1; far < 30_000_000; far = far * 21 / 20 + 1) for (int side = 0; side < 8; side++) {
            int x = (side & 1) == 0 ? far : -far, z = (side & 2) == 0 ? 0 : (side & 4) == 0 ? far : far / 3;
            if (ColiseumPlan.covers(x, 0, z)) helper.fail("A " + far + " bloques del Coliseo no se puede poner nada: en " + x + ", " + z);
        }
        helper.succeed();
    }

    @GameTest(template = FLOOR)
    public static void winningShortensTheWait(GameTestHelper helper) {
        if (ColiseumTravel.wait(0) != NenConfig.COMMON.arenaTripSeconds.get()) helper.fail("Sin ganar se esperan " + ColiseumTravel.wait(0) + " s");
        for (int i = 0; i < 6; i++) if (ColiseumTravel.wait(i + 1) > ColiseumTravel.wait(i) || ColiseumTravel.wait(i) < 0) helper.fail("La espera no baja al ganar");
        if (ColiseumTravel.wait(4) != 0 || ColiseumTravel.wait(3) == 0) helper.fail("La espera se acaba con otra racha que no es la de cuatro");
        ColiseumPass pass = new ColiseumPass(), back = new ColiseumPass();
        pass.visit();
        pass.setStreak(3);
        pass.setReady(24_000);
        pass.setBack(GlobalPos.of(Level.NETHER, new BlockPos(10, 70, -4)));
        back.load(pass.save());
        if (!back.hasVisited() || back.streak() != 3 || back.waitSeconds(23_980) != 1 || back.waitSeconds(24_000) != 0 || !pass.back().equals(back.back())) helper.fail("El viaje no se guarda");
        helper.succeed();
    }

    /** Quien espera en cada piso se sabe antes de pelear, existe y no es el mismo dos veces seguidas. */
    @GameTest(template = FLOOR)
    public static void rivalsAreKnown(GameTestHelper helper) {
        UUID who = new UUID(7, 11);
        String last = "";
        for (int floor = 1; floor <= NenConfig.COMMON.arenaMaxFloor.get(); floor++) {
            HeavensArena.Rival rival = HeavensArena.rival(who, floor);
            if (rival.face().equals(last)) helper.fail("En el piso " + floor + " repite " + last);
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(MyHunterXH.id(rival.face().split("#")[0]))) helper.fail("No existe " + rival.face());
            if (!rival.name().equals(HeavensArena.rival(who, floor).name())) helper.fail("El rival del piso " + floor + " cambia");
            last = rival.face();
        }
        // Los quince, cada uno con su nombre y su skin: que esté el archivo lo mira SkinTests.
        List<HeavensArena.Rival> all = HeavensArena.fighters();
        for (HeavensArena.Rival rival : all) {
            MentorEntity one = Objects.requireNonNull((MentorEntity) BuiltInRegistries.ENTITY_TYPE.get(MyHunterXH.id(rival.face().split("#")[0])).create(helper.getLevel()));
            one.disguise(rival.face().split("#")[1], rival.name());
            if (!NpcBody.isSided(one.getTextureLocation()) || one.body() != null) helper.fail(rival.face() + " no sale con su skin");
        }
        if (all.size() != 15 || all.stream().map(HeavensArena.Rival::name).distinct().count() != 15 || all.stream().map(r -> r.face().split("#")[1]).distinct().count() != 15) helper.fail("No son quince distintos: " + all);
        helper.succeed();
    }
}
