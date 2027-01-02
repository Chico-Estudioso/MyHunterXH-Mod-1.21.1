package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.caldera.Folk;
import com.myhunterxh.caldera.Press;
import com.myhunterxh.caldera.PressLog;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.company.Clans;
import com.myhunterxh.company.Huntmaster;
import com.myhunterxh.entity.Citizen;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.hunt.PartKind;
import com.myhunterxh.items.BloodVialItem;
import com.myhunterxh.items.HuntGrade;
import com.myhunterxh.items.HuntPartItem;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.race.Flesh;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.piece.Need;
import com.myhunterxh.race.piece.Water;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.SiteDrawing;
import com.myhunterxh.worldgen.site.CalderaShape;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** La Caldera: que su montaña se pueda subir, que a su gente no le pase nada y que la Prensa haga lo que dice. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CalderaTests {

    private static final String FLOOR = "test_floor";

    private CalderaTests() {}

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        MockPlayers.ready(p);
        p.setGameMode(GameType.SURVIVAL);
        p.moveTo(helper.absoluteVec(new Vec3(2, 2, 2)));
        p.getInventory().clearContent();
        return p;
    }

    private static void bye(GameTestHelper helper, ServerPlayer p) {
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    // ── La montaña ────────────────────────────────────────────────────────────

    /** Con terreno llano, con lomas y con cuestas: se sube y se baja a pie, el borde casa con lo de fuera y el túnel no se rompe. */
    @GameTest(template = FLOOR)
    public static void theMountainIsClimbed(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        int far = CalderaShape.REACH;
        for (int seed : new int[] {5, 77, 4242, -910_442}) for (int[] mouths : new int[][] {{0, 0, 0}, {6, -4, 3}, {-8, 12, -2}, {20, 18, 16}}) {
            CalderaShape shape = new CalderaShape(seed, mouths);
            String name = seed + "/" + mouths[0] + "," + mouths[1] + "," + mouths[2];
            for (boolean outside : new boolean[] {true, false}) {
                Integer was = null;
                int worst = 0;
                for (double t = 0; t <= 1; t += 0.002) {
                    int[] at = shape.trail(outside, t);
                    int top = shape.column(at[0], at[2], outside ? mouths[0] : 0).top;
                    if (was != null) worst = Math.max(worst, Math.abs(top - was));
                    was = top;
                }
                if (worst > 1) wrong.add(name + (outside ? ": por fuera" : ": por dentro") + " hay un escalón de " + worst);
            }
            for (int i = -far; i <= far; i += 3) for (int[] c : new int[][] {{i, -far}, {i, far}, {-far, i}, {far, i}}) {
                if (shape.column(c[0], c[1], 3).top != 3) wrong.add(name + ": el borde no casa con el terreno en " + c[0] + ", " + c[1]);
            }
            for (int z = 66; z < far - 3; z++) if (Math.abs(shape.tunnelFloor(z + 1) - shape.tunnelFloor(z)) > 1) wrong.add(name + ": el túnel tiene un escalón en " + z);
        }
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong.subList(0, Math.min(6, wrong.size()))));
        helper.succeed();
    }

    /** Siempre hay sitio para las tres, y preguntarlo dos veces da lo mismo. Ninguna pisa a otra. */
    @GameTest(template = FLOOR)
    public static void thereIsRoomForThree(GameTestHelper helper) {
        List<Calderas.Spot> all = new ArrayList<>();
        for (Calderas.Kind kind : Calderas.Kind.values()) {
            Calderas.Spot spot = Calderas.spot(helper.getLevel(), kind);
            if (!spot.equals(Calderas.spot(helper.getLevel(), kind))) helper.fail(kind.id + " cambia de sitio");
            double far = spot.from(0, 0);
            if (far < kind.far - 1000 || far > kind.far + 1000) helper.fail(kind.id + " sale a " + (int) far + " bloques");
            if (spot.at(0, 1 - CalderaShape.CELLAR, 0).getY() <= helper.getLevel().getMinBuildHeight()) helper.fail("El sótano de " + kind.id + " se sale por debajo del mundo");
            for (Calderas.Spot other : all) if (spot.from(other.center().getX(), other.center().getZ()) < CalderaShape.REACH * 2.5) helper.fail(kind.id + " pisa a " + other.kind().id);
            all.add(spot);
        }
        helper.succeed();
    }

    /** Girada hacia cualquier lado, sabe lo que es el valle, el sótano y el túnel, y lo que ya no. */
    @GameTest(template = FLOOR)
    public static void theValleyKnowsItsEdges(GameTestHelper helper) {
        for (Rotation turn : Rotation.values()) {
            Calderas.Spot spot = new Calderas.Spot(Calderas.Kind.LIT, new BlockPos(500, 80, -700), turn, 9, new int[] {4, 10, 0});
            CalderaShape shape = new CalderaShape(9, 4, 10, 0);
            int floor = shape.tunnelFloor(95);
            boolean in = spot.isInside(spot.at(0, 1, 20)) && spot.isInside(spot.at(5, -8, -5)) && spot.isInside(spot.at(0, 40, 0)) && spot.isInside(spot.at(1, floor + 1, 95));
            boolean out = spot.isInside(spot.at(0, 1, -95)) || spot.isInside(spot.at(9, floor + 1, 95)) || spot.isInside(spot.at(0, floor - 4, 95)) || spot.isInside(spot.at(0, -60, 0)) || spot.isInside(spot.at(300, 1, 0));
            if (!in || out) helper.fail("Girada " + turn + ", confunde lo de dentro con lo de fuera");
        }
        helper.succeed();
    }

    // ── La gente ──────────────────────────────────────────────────────────────

    /** Nadie del pueblo muere, ni se marcha al clan, ni da carne o sangre, ni se queda en el mundo al cerrar. */
    @GameTest(template = FLOOR)
    public static void nobodyThereIsHarmed(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        List<String> wrong = new ArrayList<>();
        for (Folk folk : Folk.values()) {
            WorldNpcEntity who = Towns.place(helper.getLevel(), folk, helper.absolutePos(new BlockPos(3, 2, 3)), 0, 0);
            if (who == null) {
                wrong.add(folk.id() + " no existe");
                continue;
            }
            who.hurt(p.damageSources().playerAttack(p), 1000);
            if (!who.isAlive() || who.getHealth() < who.getMaxHealth()) wrong.add(folk.id() + " recibe golpes");
            if (who.shouldBeSaved()) wrong.add(folk.id() + " se guarda con el mundo");
            if (!who.isPersistenceRequired() || Clans.invite(p, who)) wrong.add(folk.id() + " se va al clan de cualquiera");
            if (Flesh.of(who) != null) wrong.add(folk.id() + " da carne");
            if (!who.isCivilian() || !Folk.isLocal(who.getType())) wrong.add(folk.id() + " no se cuenta como gente corriente");
            if (!Aim.friend(p, who)) wrong.add("A " + folk.id() + " le apuntan los Hatsus");
            who.discard();
        }
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        bye(helper, p);
    }

    /** En ninguna de las tres hay dos con la misma cara, y las quince de allí se ven ya en la encendida. */
    @GameTest(template = FLOOR)
    public static void everybodyHasAFace(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (Calderas.Kind kind : Calderas.Kind.values()) {
            List<SiteDrawing.Person> plan = SiteDrawing.of(kind.site(), 0, 0).people.stream().filter(p -> p.name().isEmpty() && Folk.byId(p.who()) != null).toList(); // sin los instructores que viven allí
            Map<ResourceLocation, String> seen = new HashMap<>();
            for (int i = 0; i < plan.size(); i++) {
                Folk folk = Folk.byId(plan.get(i).who());
                WorldNpcEntity who = Towns.place(helper.getLevel(), folk, helper.absolutePos(new BlockPos(3, 2, 3)), 0, Folk.face(plan, i));
                if (seen.put(who.getTextureLocation(), folk.id()) instanceof String other) wrong.add(kind.id + ": " + folk.id() + " lleva la cara de " + other);
                if (who.getCustomName() == null || !who.getCustomName().equals(folk.label(who.face()))) wrong.add(kind.id + ": " + folk.id() + " no tiene su nombre");
                who.discard();
            }
            if (kind == Calderas.Kind.LIT) for (Citizen one : Citizen.values()) if (one.isSteam() && !seen.containsKey(one.texture())) wrong.add("En la encendida no sale " + one.id());
        }
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong.subList(0, Math.min(8, wrong.size()))));
        helper.succeed();
    }

    /** Todo lo que pueden decir está escrito en los dos idiomas, y a quien es un autómata se le dice algo más. */
    @GameTest(template = FLOOR)
    public static void everybodyHasSomethingToSay(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        List<String> wrong = new ArrayList<>();
        Races.become(p, Race.HUMANA, HunterClan.NONE);
        int before = Towns.lines(p, Folk.PRESS, Calderas.Kind.LIT, false).size();
        Races.become(p, Race.AUTOMATA, HunterClan.NONE);
        if (Towns.lines(p, Folk.PRESS, Calderas.Kind.LIT, false).size() != before + 1) wrong.add("Al autómata no se le habla de su sello");
        for (String lang : new String[] {"es_es", "en_us"}) {
            JsonObject texts = json("lang/" + lang + ".json");
            for (String key : List.of("press.seal", "maker.workshop", "rumor", "told")) if (!texts.has("caldera.myhunterxh." + key)) wrong.add(lang + ": falta " + key);
            for (Calderas.Kind kind : Calderas.Kind.values()) for (boolean held : new boolean[] {false, true}) {
                if (held && kind != Calderas.Kind.TAKEN) continue;
                for (SiteDrawing.Person who : SiteDrawing.of(kind.site(), 0, 0).people) {
                    Folk folk = Folk.byId(who.who());
                    if (!who.name().isEmpty() || folk == null || held && !folk.stays()) continue;
                    List<String> keys = new ArrayList<>(folk.vendor.isEmpty() || held ? Towns.lines(p, folk, kind, held) : List.of());
                    if (keys.isEmpty() && (folk.vendor.isEmpty() || held)) wrong.add(folk.id() + " no dice nada en " + kind.id);
                    keys.add(folk.id());
                    for (String key : keys) if (!texts.has("caldera.myhunterxh." + key)) wrong.add(lang + ": falta caldera.myhunterxh." + key);
                }
            }
            for (int page = 1; page <= 4; page++) if (texts.get("caldera.myhunterxh.dark.notebook." + page).getAsString().length() > 250) wrong.add(lang + ": no cabe la página " + page + " del cuaderno");
        }
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong.subList(0, Math.min(8, wrong.size()))));
        bye(helper, p);
    }

    private static JsonObject json(String path) {
        try (var in = CalderaTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/" + path)) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            throw new IllegalStateException(path, e);
        }
    }

    /** Las dos puertas de hierro, la del túnel y la del sótano, se abren y se cierran con la palanca que tienen al lado. */
    @GameTest(template = FLOOR)
    public static void theLeversOpenTheirDoors(GameTestHelper helper) {
        for (int[] at : new int[][] {{-2, 2, 55, -1, 1, 56}, {-12, -8, -11, -11, -9, -10}}) {
            int x0 = Math.min(at[0], at[3]) - 1, y0 = at[4] - 1, z0 = Math.min(at[2], at[5]) - 1;
            SiteDrawing.of(Site.CALDERA, 0, 0).each((x, y, z, state) -> {
                if (x >= x0 && x <= x0 + 3 && y >= y0 && y <= y0 + 3 && z >= z0 && z <= z0 + 3) helper.getLevel().setBlock(helper.absolutePos(new BlockPos(x - x0 + 1, y - y0 + 1, z - z0 + 1)), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            });
            BlockPos lever = helper.absolutePos(new BlockPos(at[0] - x0 + 1, at[1] - y0 + 1, at[2] - z0 + 1)), door = new BlockPos(at[3] - x0 + 1, 2, at[5] - z0 + 1);
            for (boolean open : new boolean[] {true, false}) {
                BlockState state = helper.getLevel().getBlockState(lever);
                if (!(state.getBlock() instanceof LeverBlock block)) {
                    helper.fail("No hay palanca en " + at[0] + "," + at[1] + "," + at[2]);
                    return;
                }
                block.pull(state, helper.getLevel(), lever, null);
                helper.assertBlockProperty(door, DoorBlock.OPEN, open);
            }
        }
        helper.succeed();
    }

    // ── La Prensa ─────────────────────────────────────────────────────────────

    private static int count(ServerPlayer p, PartKind kind, Grade grade) {
        return Pouch.count(p, s -> s.getItem() instanceof HuntPartItem part && part.kind() == kind && HuntGrade.of(s) == grade);
    }

    /** Tres de una nota, una de la siguiente. Hasta la S, cinco veces al día y dos más con carbón. */
    @GameTest(template = FLOOR)
    public static void thePressTurnsThreeIntoOne(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        NenConfig c = NenConfig.COMMON;
        int each = c.pressEach.get(), daily = c.pressDaily.get(), extra = c.pressExtra.get();
        Pouch.give(p, HuntPartItem.create(PartKind.FANG, "minecraft:wolf", Grade.B, each * (daily + 4)));
        String fangs = Press.pileOf(HuntPartItem.create(PartKind.FANG, "minecraft:wolf", Grade.B, 1));
        if (Press.press(p, fangs)) helper.fail("Se prensa sin tener la Prensa delante");
        helper.setBlock(new BlockPos(3, 2, 3), ModBlocks.CALDERA_PRESS.get());
        if (Press.coal(p)) helper.fail("Se le echa carbón sin llevar carbón");
        for (int i = 1; i <= daily; i++) {
            if (!Press.press(p, fangs)) helper.fail("No prensa a la vez " + i + " del día");
            if (count(p, PartKind.FANG, Grade.A) != i || count(p, PartKind.FANG, Grade.B) != each * (daily + 4 - i)) helper.fail("No salen las cuentas a la vez " + i);
        }
        if (Press.press(p, fangs)) helper.fail("Prensa más de " + daily + " veces en un día");
        Pouch.give(p, new ItemStack(Items.COAL, c.pressCoal.get()));
        for (int i = 0; i < extra; i++) {
            Pouch.give(p, new ItemStack(Items.CHARCOAL, c.pressCoal.get()));
            if (!Press.coal(p) || !Press.press(p, fangs)) helper.fail("El carbón no da otra vez");
        }
        if (Press.coal(p)) helper.fail("El carbón da más de " + extra + " veces");
        if (Press.coalOf(p) != c.pressCoal.get()) helper.fail("Se come el carbón sin dar nada");
        // Lo gastado hoy se guarda con el mundo.
        PressLog log = PressLog.of(p.server), again = PressLog.load(log.save(new CompoundTag(), p.registryAccess()), p.registryAccess());
        if (again.left(p) != log.left(p) || again.extra(p) != 0) helper.fail("Al cerrar y abrir, la Prensa se olvida de lo gastado");
        bye(helper, p);
    }

    /** Vender la prensada no paga más que vender las tres, tenga Mauro el pabellón como lo tenga. */
    @GameTest(template = FLOOR)
    public static void nobodyLivesOffThePress(GameTestHelper helper) {
        int each = NenConfig.COMMON.pressEach.get();
        for (int lodge = 0; lodge <= 5; lodge++) for (Grade grade : Grade.values()) {
            if (grade.atLeast(Grade.S)) continue;
            int three = each * Huntmaster.price(grade, lodge), one = Huntmaster.price(Grade.values()[grade.ordinal() + 1], lodge);
            if (one > three * 1.1) helper.fail("Con el pabellón a " + lodge + ", tres de " + grade + " dan " + three + " y la prensada, " + one);
        }
        helper.succeed();
    }

    /** Lo que vale y lo que no, y lo que no se mezcla. */
    @GameTest(template = FLOOR)
    public static void thePressIsPicky(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (PartKind kind : ModItems.HUNT_PARTS.keySet()) for (Grade grade : Grade.values()) {
            boolean fits = !Press.pileOf(HuntPartItem.create(kind, "minecraft:wolf", grade, 1)).isEmpty();
            if (fits != (kind != PartKind.BADGE && !grade.atLeast(Grade.S))) wrong.add(kind + " " + grade + (fits ? " se prensa" : " no se prensa"));
        }
        for (Flesh flesh : Flesh.values()) {
            if (Press.pileOf(new Need.Blood(flesh).sample(Grade.C)).isEmpty()) wrong.add("La sangre de " + flesh + " no se prensa");
            if (Press.pileOf(new Need.Meat(flesh).sample(Grade.C)).isEmpty()) wrong.add("La carne de " + flesh + " no se prensa");
        }
        for (Water water : Water.values()) if (!Press.pileOf(water.bottle(Grade.C)).isEmpty()) wrong.add("El agua se prensa");
        for (ItemStack other : List.of(new ItemStack(Items.DIAMOND), new ItemStack(ModItems.CRYSTAL_VIAL.get()), new ItemStack(ModItems.NEN_GEM.get()))) {
            if (!Press.pileOf(other).isEmpty()) wrong.add(BuiltInRegistries.ITEM.getKey(other.getItem()) + " se prensa");
        }
        String weak = Press.pileOf(HuntPartItem.create(PartKind.HIDE, "minecraft:wolf", Grade.B, 1)), strong = Press.pileOf(HuntPartItem.create(PartKind.HIDE, "minecraft:ravager", Grade.B, 1));
        if (weak.equals(strong)) wrong.add("Mezcla lo de un lobo con un trofeo");
        if (weak.equals(Press.pileOf(HuntPartItem.create(PartKind.HIDE, "minecraft:wolf", Grade.C, 1)))) wrong.add("Mezcla notas");
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        helper.succeed();
    }

    /** La sangre devuelve los viales que sobran, y una pieza prensada sigue valiendo para lo mismo. */
    @GameTest(template = FLOOR)
    public static void whatComesOutIsStillUseful(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        helper.setBlock(new BlockPos(3, 2, 3), ModBlocks.CALDERA_PRESS.get());
        int each = NenConfig.COMMON.pressEach.get();
        Need.Blood blood = new Need.Blood(Flesh.PERSON);
        Pouch.give(p, blood.sample(Grade.D).copyWithCount(each));
        if (!Press.press(p, Press.pileOf(blood.sample(Grade.D)))) helper.fail("No prensa sangre");
        if (Pouch.count(p, s -> s.is(ModItems.CRYSTAL_VIAL.get())) != each - 1) helper.fail("No devuelve los viales");
        if (Pouch.count(p, s -> s.getItem() instanceof BloodVialItem && blood.accepts(s) && HuntGrade.of(s) == Grade.C) != 1) helper.fail("La sangre prensada ya no vale de sangre");
        // Entre varias presas, la que sale es de la más floja: no se convierte una de lobo en una de un fuerte.
        Pouch.give(p, HuntPartItem.create(PartKind.HORN, "minecraft:ravager", Grade.C, 1));
        Pouch.give(p, HuntPartItem.create(PartKind.HORN, "minecraft:goat", Grade.C, each - 1));
        for (Press.Pile pile : Press.piles(p)) if (pile.sample().is(ModItems.HUNT_PARTS.get(PartKind.HORN).get()) && pile.isEnough()) helper.fail("Junta cuernos de presas que no se pueden juntar");
        Need.Part trophy = new Need.Part(PartKind.HIDE, true);
        Pouch.give(p, HuntPartItem.create(PartKind.HIDE, "minecraft:ravager", Grade.B, each));
        if (!Press.press(p, Press.pileOf(HuntPartItem.create(PartKind.HIDE, "minecraft:ravager", Grade.B, 1)))) helper.fail("No prensa trofeos");
        if (Pouch.count(p, s -> trophy.accepts(s) && HuntGrade.of(s) == Grade.A) != 1) helper.fail("Un trofeo prensado deja de ser trofeo");
        bye(helper, p);
    }
}
