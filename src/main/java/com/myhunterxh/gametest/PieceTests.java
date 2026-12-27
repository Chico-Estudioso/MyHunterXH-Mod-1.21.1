package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.items.BloodVialItem;
import com.myhunterxh.items.HuntGrade;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.piece.Change;
import com.myhunterxh.race.piece.Need;
import com.myhunterxh.race.piece.Piece;
import com.myhunterxh.race.piece.Pieces;
import com.myhunterxh.race.piece.Slot;
import com.myhunterxh.race.piece.Water;
import com.myhunterxh.race.piece.Worn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Las sesenta piezas: que estén todas, que se puedan hacer, que hagan lo que dicen con su pega y que ninguna pegue más. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PieceTests {

    private static final String FLOOR = "test_floor";
    private static final long NOON = 6_000, FULL_MOON = 18_000;

    private PieceTests() {}

    private static ServerPlayer player(GameTestHelper helper, Race race, Vec3 at) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        MockPlayers.ready(p);
        p.setGameMode(GameType.SURVIVAL);
        p.moveTo(helper.absoluteVec(at));
        p.tickCount = 1_000;
        Races.become(p, race, HunterClan.NONE);
        return p;
    }

    /** Alto y a cielo abierto, donde no estorba nada. */
    private static ServerPlayer player(GameTestHelper helper, Race race) { return player(helper, race, new Vec3(2, 60, 2)); }

    private static RaceState state(ServerPlayer p) { return NenCapabilityProvider.get(p).race(); }

    /** Solo esa, con esa nota. */
    private static void only(ServerPlayer p, Piece piece, Grade grade) {
        RaceState s = state(p);
        for (Slot slot : Slot.values()) s.takeOff(slot);
        s.wear(new Worn(piece, grade));
        Races.refresh(p);
    }

    private static void bare(ServerPlayer p) {
        for (Slot slot : Slot.values()) state(p).takeOff(slot);
        Races.refresh(p);
    }

    private static boolean near(double a, double b) { return Math.abs(a - b) < 0.01; }

    private static void same(GameTestHelper helper, String what, double got, double want) {
        if (!near(got, want)) helper.fail(what + ": sale " + got + " y tocaba " + want);
    }

    /** Hace algo a esa hora y deja el reloj como estaba. */
    private static void at(ServerLevel level, long time, Runnable what) {
        long was = level.getDayTime();
        level.setDayTime(time);
        try {
            what.run();
        } finally {
            level.setDayTime(was);
        }
    }

    // ── Que estén todas ───────────────────────────────────────────────────────

    private static JsonObject json(String path) {
        try (var in = PieceTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/" + path)) {
            return in == null ? null : JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            throw new IllegalStateException(path, e);
        }
    }

    private static boolean art(String path) { return PieceTests.class.getResource("/assets/" + MyHunterXH.MOD_ID + "/textures/" + path + ".png") != null; }

    /** Dos por sitio y por raza, con algo bueno y su pega, con dibujo, con textos y con algo con lo que hacerlas hasta la mejor nota. */
    @GameTest(template = FLOOR)
    public static void sixtyPieces(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        JsonObject es = json("lang/es_es.json"), en = json("lang/en_us.json");
        for (Race race : Race.values()) {
            Map<Slot, Integer> per = new EnumMap<>(Slot.class);
            for (Piece piece : Piece.of(race)) per.merge(piece.slot, 1, Integer::sum);
            for (Slot slot : Slot.values()) if (per.getOrDefault(slot, 0) != 2) wrong.add(race.id + " tiene " + per.get(slot) + " en " + slot);
            if (!ModBlocks.RACE_TABLES.containsKey(race)) wrong.add(race.id + " no tiene mesa");
            else if (json("blockstates/table_" + race.id + ".json") == null || json("models/block/table_" + race.id + ".json") == null) wrong.add("la mesa de " + race.id + " no tiene modelo");
        }
        for (Piece piece : Piece.values()) {
            if (!piece.good.good || piece.bad.good) wrong.add(piece.id + " tiene lo bueno y la pega cambiados");
            if (!art("entity/race/piece/" + piece.id)) wrong.add(piece.id + " no se ve en el cuerpo");
            for (JsonObject lang : List.of(es, en)) if (!lang.has("piece.myhunterxh." + piece.id)) wrong.add(piece.id + " no tiene nombre");
            for (Grade g : Grade.values()) {
                ItemStack sample = Pieces.sample(piece, g);
                if (sample.isEmpty() || !piece.need.accepts(sample) || Need.gradeOf(sample) != g) wrong.add(piece.id + " no se puede hacer con nota " + g);
            }
            if (piece.need.accepts(new ItemStack(Items.STICK)) || piece.need.accepts(new ItemStack(ModItems.BLOOD_VIAL.get()))) wrong.add(piece.id + " se hace con cualquier cosa");
        }
        for (Change c : Change.values()) {
            for (JsonObject lang : List.of(es, en)) if (!lang.has("piece.myhunterxh.change." + c.id())) wrong.add(c.id() + " no tiene texto");
            if (java.util.Arrays.stream(Piece.values()).noneMatch(p -> p.good == c || p.bad == c)) wrong.add(c.id() + " no lo da ninguna pieza");
            // Lo de ver y lo de planear mejoran bajando: con menos aura, y más despacio.
            boolean falls = !c.good || c == Change.VER || c == Change.PLANEAR;
            for (int g = 1; g < Grade.values().length; g++) {
                double step = c.at(Grade.values()[g]) - c.at(Grade.values()[g - 1]);
                if (falls ? step >= 0 : step <= 0) wrong.add(c.id() + " no mejora con la nota");
            }
        }
        for (Water w : Water.values()) if (!art("item/water_" + w.id)) wrong.add("el agua " + w.id + " no tiene dibujo");
        if (!wrong.isEmpty()) helper.fail(wrong.size() + ": " + String.join(" | ", wrong));
        helper.succeed();
    }

    /** Lo que toca del cuerpo es lo que dice, se va al quitársela, y nadie sale pegando más ni con más vida. */
    @GameTest(template = FLOOR)
    public static void noPieceHitsHarder(GameTestHelper helper) {
        List<Holder<Attribute>> fight = List.of(Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED, Attributes.ATTACK_KNOCKBACK, Attributes.MAX_HEALTH, Attributes.ARMOR,
                Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE);
        for (Race race : Race.values()) {
            ServerPlayer p = player(helper, race);
            List<Double> before = fight.stream().map(p::getAttributeValue).toList();
            for (Piece piece : Piece.of(race)) {
                for (Grade g : List.of(Grade.D, Grade.SS)) {
                    only(p, piece, g);
                    for (int i = 0; i < fight.size(); i++) {
                        if (p.getAttributeValue(fight.get(i)) > before.get(i) + 0.001) helper.fail(piece.id + " sube " + fight.get(i).getRegisteredName());
                    }
                    for (Pieces.Body b : Pieces.BODY) {
                        AttributeModifier on = p.getAttribute(b.what()).getModifier(b.id());
                        double want = b.change() == piece.good || b.change() == piece.bad ? b.change().at(g) * b.factor() : 0;
                        same(helper, piece.id + " en " + b.id().getPath(), on == null ? 0 : on.amount(), want);
                    }
                }
            }
            bare(p);
            for (Pieces.Body b : Pieces.BODY) if (p.getAttribute(b.what()).getModifier(b.id()) != null) helper.fail(race.id + ": al quitárselas queda " + b.id());
            if (p.getAttribute(Attributes.STEP_HEIGHT).getModifier(Pieces.STEP) != null) helper.fail(race.id + ": al quitárselas sigue subiendo bloques");
        }
        helper.succeed();
    }

    /** Lo peor que salta alguien con una pieza sigue pasando de un bloque. */
    @GameTest(template = FLOOR)
    public static void everyoneClimbsABlock(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA);
        only(p, Piece.ALMOHADILLAS, Grade.D);
        double up = p.getAttributeValue(Attributes.JUMP_STRENGTH), high = 0;
        for (; up > 0; up = (up - p.getAttributeValue(Attributes.GRAVITY)) * 0.98) high += up;
        if (high <= 1.0) helper.fail("Con la peor nota salta " + high + " bloques");
        helper.succeed();
    }

    // ── Hacérselas ────────────────────────────────────────────────────────────

    /** En su mesa, con lo suyo y sin estar peleando. La que se quita se pierde. */
    @GameTest(template = FLOOR)
    public static void madeAtTheTable(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA, new Vec3(2, 2, 2));
        RaceState s = state(p);
        int cost = NenConfig.COMMON.racePieceCost.get();
        p.getInventory().add(Pieces.sample(Piece.GARRAS, Grade.B));
        if (Pieces.make(p, Piece.GARRAS, Grade.B) == null || s.worn(Slot.BRAZOS) != null) helper.fail("Se la hace sin mesa");
        helper.setBlock(new BlockPos(3, 2, 2), ModBlocks.RACE_TABLES.get(Race.VAMPIRO).get());
        if (Pieces.make(p, Piece.GARRAS, Grade.B) == null) helper.fail("Le sirve la mesa de otra raza");
        helper.setBlock(new BlockPos(3, 2, 2), ModBlocks.RACE_TABLES.get(Race.HUMANA).get());

        Zombie foe = EntityType.ZOMBIE.create(helper.getLevel());
        p.setLastHurtByMob(foe);
        if (Pieces.isCalm(p) || Pieces.make(p, Piece.GARRAS, Grade.B) == null) helper.fail("Se la hace en mitad de una pelea");
        p.tickCount += NenConfig.COMMON.racePieceCalm.get() * 20 + 1;
        if (!Pieces.isCalm(p)) helper.fail("La pelea no se acaba nunca");

        if (Pieces.best(p, Piece.GARRAS) != Grade.B) helper.fail("Con partes de B puede hacerla de " + Pieces.best(p, Piece.GARRAS));
        Pieces.make(p, Piece.GARRAS, Grade.A);
        if (s.worn(Slot.BRAZOS) != null) helper.fail("Con partes de B se hace una de A");
        if (Pieces.make(p, Piece.GARRAS, Grade.B) != null || !new Worn(Piece.GARRAS, Grade.B).equals(s.worn(Slot.BRAZOS))) helper.fail("No se la hace: lleva " + s.worn(Slot.BRAZOS));
        if (Pieces.count(p, Piece.GARRAS, Grade.D) != 0) helper.fail("No gasta las partes");

        // Con partes de dos notas gasta primero las peores, y por una igual no se gasta nada.
        ItemStack good = Pieces.sample(Piece.TENDONES, Grade.S), poor = Pieces.sample(Piece.TENDONES, Grade.C);
        p.getInventory().add(good.copy());
        p.getInventory().add(poor.copy());
        Pieces.make(p, Piece.TENDONES, Grade.C);
        if (Pieces.count(p, Piece.TENDONES, Grade.S) != cost || Pieces.count(p, Piece.TENDONES, Grade.D) != cost) helper.fail("Gasta las buenas para una de C");
        if (s.spare(Piece.GARRAS) != null) helper.fail("Una persona guarda la que se quita");
        Pieces.make(p, Piece.TENDONES, Grade.S);
        p.getInventory().add(good.copy());
        if (Pieces.make(p, Piece.TENDONES, Grade.S) == null || Pieces.count(p, Piece.TENDONES, Grade.S) != cost) helper.fail("Gasta partes para quedarse igual");

        // Ni la de otra raza ni quitársela lejos de la mesa.
        p.getInventory().add(Pieces.sample(Piece.VISOR, Grade.B));
        p.getInventory().add(new ItemStack(Items.IRON_INGOT, 64));
        Pieces.make(p, Piece.VISOR, Grade.B);
        if (s.worn(Slot.CABEZA) != null) helper.fail("Se pone una de otra raza");
        helper.setBlock(new BlockPos(3, 2, 2), Blocks.AIR);
        if (Pieces.takeOff(p, Slot.BRAZOS) == null || s.worn(Slot.BRAZOS) == null) helper.fail("Se la quita lejos de su mesa");
        helper.setBlock(new BlockPos(3, 2, 2), ModBlocks.RACE_TABLES.get(Race.HUMANA).get());
        Pieces.takeOff(p, Slot.BRAZOS);
        if (s.worn(Slot.BRAZOS) != null) helper.fail("No se la puede quitar");
        helper.succeed();
    }

    /** Un autómata gasta hierro, guarda lo que se quita, lo cambia donde quiera y no pierde lo que lleva en la bodega. */
    @GameTest(template = FLOOR)
    public static void automatonsSwapAnywhere(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.AUTOMATA, new Vec3(2, 2, 2));
        RaceState s = state(p);
        helper.setBlock(new BlockPos(3, 2, 2), ModBlocks.RACE_TABLES.get(Race.AUTOMATA).get());
        p.getInventory().add(Pieces.sample(Piece.BODEGA_TORSO, Grade.SS));
        if (Pieces.canMake(p, Piece.BODEGA_TORSO, Grade.SS)) helper.fail("La monta sin hierro");
        p.getInventory().add(new ItemStack(Items.IRON_INGOT, NenConfig.COMMON.racePieceIron.get() * 2));
        Pieces.make(p, Piece.BODEGA_TORSO, Grade.SS);
        if (Pieces.holdRows(s) != 3 || Pieces.ironOf(p) != NenConfig.COMMON.racePieceIron.get()) helper.fail("Bodega de " + Pieces.holdRows(s) + " filas y queda hierro " + Pieces.ironOf(p));
        Pieces.act(p, com.myhunterxh.network.PieceActionPacket.Kind.HOLD, "");
        if (!(p.containerMenu instanceof ChestMenu hold) || hold.getRowCount() != 3) helper.fail("La bodega no se abre");
        p.closeContainer();

        p.moveTo(helper.absoluteVec(new Vec3(2, 60, 2)));
        s.hold().setItem(4, new ItemStack(Items.DIAMOND, 3));
        if (Pieces.takeOff(p, Slot.PECHO) == null || s.worn(Slot.PECHO) == null) helper.fail("Se quita la bodega llena");
        NenCapability after = new NenCapability();
        after.deserializeNBT(p.registryAccess(), ((NenCapability) NenCapabilityProvider.get(p)).serializeNBT(p.registryAccess()));
        if (after.race().hold().getItem(4).getCount() != 3) helper.fail("La bodega se vacía al guardar la partida");
        s.hold().clearContent();
        if (Pieces.takeOff(p, Slot.PECHO) != null || s.spare(Piece.BODEGA_TORSO) == null) helper.fail("No guarda la que se quita");
        if (Pieces.swap(p, Piece.BODEGA_TORSO) != null || s.worn(Slot.PECHO) == null || s.spare(Piece.BODEGA_TORSO) != null) helper.fail("No se la vuelve a poner lejos de la mesa");
        s.keep(new Worn(Piece.BLINDAJE, Grade.B));
        s.keep(new Worn(Piece.BLINDAJE, Grade.D));
        if (s.spare(Piece.BLINDAJE).grade() != Grade.B) helper.fail("Guarda la peor de dos iguales");
        Pieces.swap(p, Piece.BLINDAJE);
        if (s.spare(Piece.BODEGA_TORSO) == null || s.worn(Slot.PECHO).piece() != Piece.BLINDAJE) helper.fail("Al cambiarla no guarda la otra");
        helper.succeed();
    }

    /** Es su cuerpo: ni morir ni renacer se lo quitan. Cambiar de raza, sí. */
    @GameTest(template = FLOOR)
    public static void piecesStayWithTheBody(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        NenCapability before = new NenCapability();
        before.race().setRace(Race.AUTOMATA);
        Worn on = new Worn(Piece.VISOR, Grade.A), kept = new Worn(Piece.MUELLES, Grade.S);
        before.race().wear(on);
        before.race().keep(kept);
        NenCapability reborn = new NenCapability(), dead = new NenCapability();
        reborn.deserializeNBT(registries, Rebirth.reborn(before.serializeNBT(registries), Rebirth.survivor(before, ""), 0.5, registries));
        dead.copyFrom(before);
        for (NenCapability after : List.of(reborn, dead)) {
            if (!on.equals(after.race().worn(Slot.CABEZA)) || !kept.equals(after.race().spare(Piece.MUELLES))) helper.fail("Se pierden al " + (after == dead ? "morir" : "renacer"));
        }
        // Una partida tocada a mano no le pone las de otra raza.
        CompoundTag odd = before.serializeNBT(registries);
        odd.getCompound("race").putString("race", Race.LOBO.id);
        reborn.deserializeNBT(registries, odd);
        if (!reborn.race().worn().isEmpty()) helper.fail("Un hombre lobo lleva un visor");
        before.race().setRace(Race.HUMANA);
        if (!before.race().worn().isEmpty() || before.race().spare(Piece.MUELLES) != null) helper.fail("Al cambiar de cuerpo se queda las piezas");
        helper.succeed();
    }

    // ── Lo que hacen ──────────────────────────────────────────────────────────

    private static float hurt(ServerPlayer p, DamageSource source, float amount) {
        p.setHealth(p.getMaxHealth());
        p.invulnerableTime = 0;
        p.hurt(source, amount);
        float lost = p.getMaxHealth() - p.getHealth();
        p.setHealth(p.getMaxHealth());
        return lost;
    }

    private static int lasts(ServerPlayer p, Holder<MobEffect> what) {
        p.removeEffect(what);
        p.addEffect(new MobEffectInstance(what, 1000));
        return p.hasEffect(what) ? p.getEffect(what).getDuration() : 0;
    }

    /** Lo que duele y lo que dura: explosiones, fuego, rayos, veneno y pociones. */
    @GameTest(template = FLOOR)
    public static void whatHurtsAndLasts(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.LOBO);
        var sources = p.damageSources();
        float blast = hurt(p, sources.explosion(null, null), 8), fire = hurt(p, sources.onFire(), 4);
        if (blast <= 0 || fire <= 0) helper.fail("La prueba no hace daño: " + blast + " y " + fire);
        only(p, Piece.OREJAS, Grade.D);
        same(helper, "Orejas, explosión", hurt(p, sources.explosion(null, null), 8) / blast, 1 + Change.ESTALLIDO.at(Grade.D));
        only(p, Piece.PELAJE, Grade.D);
        same(helper, "Pelaje, fuego", hurt(p, sources.onFire(), 4) / fire, 1 + Change.ARDE.at(Grade.D));
        only(p, Piece.CICATRICES, Grade.SS);
        same(helper, "Cicatrices, explosión", hurt(p, sources.explosion(null, null), 8) / blast, 1 - Change.AGUANTE.at(Grade.SS));

        ServerPlayer rod = player(helper, Race.AUTOMATA);
        if (hurt(rod, sources.lightningBolt(), 5) <= 0) helper.fail("Un rayo no le hace nada a nadie");
        only(rod, Piece.PARARRAYOS_NUCLEO, Grade.D);
        if (hurt(rod, sources.lightningBolt(), 5) != 0) helper.fail("El Pararrayos no para un rayo");

        ServerPlayer human = player(helper, Race.HUMANA);
        only(human, Piece.GLANDULA, Grade.D);
        same(helper, "Glándula, veneno", lasts(human, MobEffects.POISON) / 1000.0, 1 - Change.ANTIDOTO.at(Grade.D));
        same(helper, "Glándula, lo que no se bebe", lasts(human, MobEffects.MOVEMENT_SPEED), 1000);
        human.setItemInHand(InteractionHand.MAIN_HAND, PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS));
        human.startUsingItem(InteractionHand.MAIN_HAND);
        same(helper, "Glándula, lo bueno que se bebe", lasts(human, MobEffects.MOVEMENT_SPEED) / 1000.0, 1 - Change.POCIONES.at(Grade.D));
        same(helper, "Glándula, lo malo que se bebe", lasts(human, MobEffects.WEAKNESS), 1000);
        helper.succeed();
    }

    /** Que lo noten antes o después, y hasta dónde nota. */
    @GameTest(template = FLOOR)
    public static void whoNoticesWhom(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.VAMPIRO);
        INenCapability cap = NenCapabilityProvider.get(p);
        double seen = p.getVisibilityPercent(null);
        only(p, Piece.PIE_NIEBLA, Grade.SS);
        same(helper, "Pie de niebla", p.getVisibilityPercent(null) / seen, 1 - Change.SIGILO.at(Grade.SS));
        only(p, Piece.SUSURRO, Grade.D);
        same(helper, "Susurro, su aura", p.getVisibilityPercent(null) / seen, 1 + Change.AURA_LEJOS.at(Grade.D));
        same(helper, "Susurro, su En", Pieces.enFactor(cap), 1 + Change.EN.at(Grade.D));
        cap.setActiveTechnique(NenTechnique.ZETSU);
        same(helper, "Susurro, en Zetsu", Pieces.presence(p), 1);
        ServerPlayer human = player(helper, Race.HUMANA);
        only(human, Piece.OJO_RAPAZ, Grade.D);
        same(helper, "Ojo de rapaz, su En", Pieces.enFactor(NenCapabilityProvider.get(human)), 1 - Change.EN_CORTO.at(Grade.D));
        helper.succeed();
    }

    private static float tires(ServerPlayer p) {
        p.getFoodData().setExhaustion(0);
        p.causeFoodExhaustion(1);
        float now = p.getFoodData().getExhaustionLevel();
        p.getFoodData().setExhaustion(0);
        return now;
    }

    private static int feeds(ServerPlayer p, Item food) { return Races.meal(p, new ItemStack(food), new ItemStack(food).get(DataComponents.FOOD)).nutrition(); }

    /** El hambre y lo que alimenta cada cosa. A nadie deja de alimentarle nada del todo. */
    @GameTest(template = FLOOR)
    public static void hungerAndMeals(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA);
        same(helper, "Sin piezas", tires(p), 1);
        only(p, Piece.CORAZON_ALFA, Grade.D);
        same(helper, "Corazón de alfa", tires(p), 1 + Change.HAMBRE.at(Grade.D));

        ServerPlayer wolf = player(helper, Race.LOBO);
        int bread = feeds(wolf, Items.BREAD), beef = feeds(wolf, Items.COOKED_BEEF);
        only(wolf, Piece.COLMILLO, Grade.SS);
        if (feeds(wolf, Items.COOKED_BEEF) <= beef || feeds(wolf, Items.BREAD) > bread) helper.fail("Colmillo: filete " + feeds(wolf, Items.COOKED_BEEF) + " y pan " + feeds(wolf, Items.BREAD));
        only(wolf, Piece.COLMILLO, Grade.D);
        if (feeds(wolf, Items.SWEET_BERRIES) < 1) helper.fail("Con Colmillo hay comida que no alimenta nada");
        only(wolf, Piece.MANADA_COLGANTE, Grade.D);
        same(helper, "Manada, a solas", tires(wolf), 1 + Change.SOLO.at(Grade.D));

        ServerPlayer cannibal = player(helper, Race.CANIBAL);
        int plain = feeds(cannibal, Items.COOKED_BEEF), flesh = feeds(cannibal, ModItems.FLESH_NEN.get());
        only(cannibal, Piece.SEGUNDO_ESTOMAGO, Grade.SS);
        if (feeds(cannibal, Items.COOKED_BEEF) <= plain || feeds(cannibal, ModItems.FLESH_NEN.get()) > flesh) helper.fail("Estómago: filete " + feeds(cannibal, Items.COOKED_BEEF) + " y carne " + feeds(cannibal, ModItems.FLESH_NEN.get()));
        if (feeds(cannibal, Items.COOKED_BEEF) >= feeds(player(helper, Race.HUMANA), Items.COOKED_BEEF)) helper.fail("Con Estómago la comida normal le sienta como a una persona");
        helper.succeed();
    }

    /** Trabajar con las manos: lo que pide una pala o un hacha, sí; lo que pide un pico, no. */
    @GameTest(template = FLOOR)
    public static void clawsDig(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA);
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        BlockState snow = Blocks.SNOW_BLOCK.defaultBlockState(), log = Blocks.OAK_LOG.defaultBlockState(), stone = Blocks.STONE.defaultBlockState();
        ServerLevel level = helper.getLevel();
        if (snow.canHarvestBlock(level, pos, p)) helper.fail("Cualquiera saca nieve con las manos");
        float slow = p.getDigSpeed(log, pos), hard = p.getDigSpeed(stone, pos);
        only(p, Piece.GARRAS, Grade.B);
        same(helper, "Garras, talar", p.getDigSpeed(log, pos) / slow, Change.CAVAR.at(Grade.B));
        same(helper, "Garras, picar", p.getDigSpeed(stone, pos) / hard, 1);
        if (!snow.canHarvestBlock(level, pos, p) || stone.canHarvestBlock(level, pos, p)) helper.fail("Garras: saca nieve " + snow.canHarvestBlock(level, pos, p) + ", saca piedra " + stone.canHarvestBlock(level, pos, p));
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        if (snow.canHarvestBlock(level, pos, p)) helper.fail("Cava con lo que lleve en la mano");
        helper.succeed();
    }

    /** La vida que vuelve sola: cada pieza en lo suyo, y nunca más que una comida. */
    @GameTest(template = FLOOR)
    public static void lifeComesBack(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA);
        only(p, Piece.CORAZON_ALFA, Grade.SS);
        p.setHealth(p.getMaxHealth());
        if (Pieces.mends(p, state(p)) != 0) helper.fail("Corazón de alfa cura con la vida llena");
        p.setHealth(1);
        same(helper, "Corazón de alfa", Pieces.mends(p, state(p)), Change.ULTIMO.at(Grade.SS));

        ServerPlayer wet = player(helper, Race.AGUA);
        only(wet, Piece.AGUA_TERMAL, Grade.SS);
        if (Pieces.mends(wet, state(wet)) != 0) helper.fail("Agua termal cura en seco");
        same(helper, "Agua termal, el hambre en seco", tires(wet), 1 + Change.SECO_HAMBRE.at(Grade.SS));
        state(wet).setWet(RaceState.SOAKED);
        same(helper, "Agua termal", Pieces.mends(wet, state(wet)), Change.TERMAL.at(Grade.SS));

        ServerPlayer bat = player(helper, Race.VAMPIRO);
        only(bat, Piece.SANGRE_ESPESA, Grade.SS);
        at(helper.getLevel(), NOON, () -> { if (Pieces.mends(bat, state(bat)) != 0) helper.fail("Sangre espesa cura al sol"); });
        at(helper.getLevel(), FULL_MOON, () -> {
            same(helper, "Sangre espesa", Pieces.mends(bat, state(bat)), Change.REPOSO.at(Grade.SS));
            bat.setLastHurtByMob(EntityType.ZOMBIE.create(helper.getLevel()));
            if (Pieces.mends(bat, state(bat)) != 0) helper.fail("Sangre espesa cura en mitad de una pelea");
        });

        // Se nota de verdad: en un minuto, la mejor nota no llega a devolver toda la vida.
        ServerPlayer robot = player(helper, Race.AUTOMATA);
        only(robot, Piece.DINAMO_NUCLEO, Grade.SS);
        Vec3 still = robot.position();
        robot.setHealth(1);
        for (int t = 1; t <= 60; t++) {
            robot.tickCount = 2_000 + t * 20;
            robot.moveTo(still);
            robot.setDeltaMovement(Vec3.ZERO);
            robot.fallDistance = 0;
            robot.doTick();
        }
        float healed = robot.getHealth() - 1;
        if (healed < 4 || healed > robot.getMaxHealth() * 0.75) helper.fail("La Dinamo devuelve " + healed + " de vida en un minuto");
        helper.succeed();
    }

    /** De noche y de día, quieto y en marcha, el aura vuelve como dice la pieza. */
    @GameTest(template = FLOOR)
    public static void auraComesBack(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.VAMPIRO);
        only(p, Piece.SANGRE_FRIA, Grade.A);
        at(helper.getLevel(), FULL_MOON, () -> same(helper, "Sangre fría de noche", Pieces.auraFactor(p, state(p)), 1 + Change.NOCHE.at(Grade.A)));
        at(helper.getLevel(), NOON, () -> {
            same(helper, "Sangre fría de día", Pieces.auraFactor(p, state(p)), 1 - Change.DIA.at(Grade.A));
            float bare = NenConfig.COMMON.raceSunAura.get().floatValue();
            only(p, Piece.PIEL_CURTIDA, Grade.SS);
            float skin = Races.auraFactor(p, NenCapabilityProvider.get(p));
            if (skin <= bare || skin >= 1) helper.fail("Al sol, con Piel recupera ×" + skin + " y sin ella ×" + bare);
        });
        helper.succeed();
    }

    /** Con luna llena, su pieza le deja esconderse unos segundos y luego lo hace esperar. */
    @GameTest(template = FLOOR)
    public static void hidingFromTheMoon(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.LOBO);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenUnlocked(true);
        at(helper.getLevel(), FULL_MOON, () -> {
            only(p, Piece.LUNA_COLGANTE, Grade.D);
            if (Races.cannotHide(p, cap)) helper.fail("Con la Luna no puede esconderse");
            cap.setActiveTechnique(NenTechnique.ZETSU);
            int lasted = 0;
            while (ZetsuHandler.isSuppressed(cap) && lasted < 100) {
                p.tickCount = 2_000 + ++lasted * 20;
                p.doTick();
            }
            int want = (int) Math.round(Change.LUNA.at(Grade.D));
            if (lasted != want + 1) helper.fail("Aguanta " + (lasted - 1) + " segundos escondido y tocaban " + want);
            if (!Races.cannotHide(p, cap)) helper.fail("Puede volver a esconderse sin esperar");
        });
        helper.succeed();
    }

    /** Planea despacio, aterriza sin daño, y agachado cae como cualquiera. */
    @GameTest(template = FLOOR)
    public static void wingsGlide(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.VAMPIRO);
        only(p, Piece.ALAS, Grade.SS);
        p.setDeltaMovement(0, -1.5, 0);
        p.fallDistance = 30;
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        same(helper, "Alas, caída", -p.getDeltaMovement().y * 20, Change.PLANEAR.at(Grade.SS));
        if (p.fallDistance > p.getAttributeValue(Attributes.SAFE_FALL_DISTANCE)) helper.fail("Planeando aterriza con daño: " + p.fallDistance);
        p.setShiftKeyDown(true);
        p.setDeltaMovement(0, -1.5, 0);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
        same(helper, "Alas, agachado", p.getDeltaMovement().y, -1.5);
        helper.succeed();
    }

    // ── De dónde sale cada cosa ───────────────────────────────────────────────

    /** Un vampiro llena sus viales vacíos con la de quien vence, y ni uno más. */
    @GameTest(template = FLOOR)
    public static void bloodFillsVials(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.VAMPIRO);
        p.getInventory().add(new ItemStack(ModItems.CRYSTAL_VIAL.get(), 2));
        int full = 0;
        for (int i = 0; i < 3; i++) {
            Zombie foe = EntityType.ZOMBIE.create(p.level());
            foe.moveTo(p.position());
            foe.hurt(p.damageSources().playerAttack(p), 1000);
        }
        for (ItemEntity e : p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(3))) {
            if (e.getItem().getItem() instanceof BloodVialItem) {
                full += e.getItem().getCount();
                if (!BloodVialItem.mob(e.getItem()).equals("minecraft:zombie") || HuntGrade.of(e.getItem()) == null) helper.fail("El vial no dice de quién es o qué nota tiene");
                if (!Piece.ALAS.need.accepts(e.getItem()) || Piece.SUSURRO.need.accepts(e.getItem())) helper.fail("La de un zombi no vale para lo que tiene que valer");
            }
            e.discard();
        }
        if (full != 2 || p.getInventory().countItem(ModItems.CRYSTAL_VIAL.get()) != 0) helper.fail("De dos viales y tres zombis salen " + full);
        helper.succeed();
    }

    /** Un frasco agachado se lleva la de ese sitio; de pie llena una botella corriente. Y el mismo sitio da siempre la misma nota. */
    @GameTest(template = FLOOR)
    public static void watersOfThePlace(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, Race.AGUA, new Vec3(2.5, 2, 2.5));
        BlockPos rel = new BlockPos(2, 1, 2), at = helper.absolutePos(rel);
        helper.setBlock(rel, Blocks.WATER);
        helper.setBlock(new BlockPos(3, 1, 2), Blocks.MAGMA_BLOCK);
        if (Water.at(level, at) != Water.TERMAL) helper.fail("Junto al magma nace " + Water.at(level, at));
        p.setXRot(90);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE, 2));
        p.setShiftKeyDown(true);
        p.gameMode.useItem(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND);
        ItemStack got = p.getInventory().items.stream().filter(s -> s.is(Water.TERMAL.item())).findFirst().orElse(ItemStack.EMPTY);
        if (got.isEmpty() || HuntGrade.of(got) != Water.TERMAL.grade(level, at)) helper.fail("Agachado se lleva " + got);
        if (!Piece.AGUA_TERMAL.need.accepts(got) || Piece.AGUA_RIO.need.accepts(got)) helper.fail("El agua termal no vale para lo que tiene que valer");
        p.setShiftKeyDown(false);
        p.gameMode.useItem(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND);
        if (p.getInventory().countItem(Items.POTION) != 1) helper.fail("De pie no llena una botella corriente");

        BlockPos start = level.getSharedSpawnPos();
        int[] near = new int[Grade.values().length], far = new int[Grade.values().length];
        int step = NenConfig.COMMON.raceWaterFar.get() * 2;
        for (Water w : Water.values()) {
            for (int i = 0; i < 400; i++) {
                BlockPos here = start.offset(i % 20 * 128 - 1280, 0, i / 20 * 128 - 1280);
                near[w.grade(level, here).ordinal()]++;
                far[w.grade(level, here.offset(step * 2, 0, 0)).ordinal()]++;
                if (w.grade(level, here) != w.grade(level, here)) helper.fail("La nota de un sitio cambia sola");
            }
        }
        MyHunterXH.LOGGER.info("AGUA de 4000 sitios: cerca del principio D a SS {} | lejos {}", java.util.Arrays.toString(near), java.util.Arrays.toString(far));
        if (near[0] == 0 || near[4] == 0 || far[0] != 0 || far[1] != 0 || far[5] <= near[5]) helper.fail("Las notas del agua no salen como se esperaba");

        var biomes = level.registryAccess().registryOrThrow(Registries.BIOME);
        if (!biomes.getHolderOrThrow(Biomes.SWAMP).is(TagKey.create(Registries.BIOME, MyHunterXH.id("swampy")))) helper.fail("Un pantano no es un pantano");
        helper.succeed();
    }

    /** Solo esperan las que mejoran el Hatsu de nacimiento, y mientras tanto no se dejan hacer. */
    @GameTest(template = FLOOR)
    public static void onlyBirthPiecesWait(GameTestHelper helper) {
        Set<Piece> waits = EnumSet.noneOf(Piece.class);
        for (Piece piece : Piece.values()) if (piece.waits()) waits.add(piece);
        if (!waits.equals(EnumSet.of(Piece.COAGULO, Piece.RESERVA_HONDA, Piece.CABLE_LARGO, Piece.AGUA_MAR, Piece.BRAZOS_LARGOS))) helper.fail("Esperan " + waits);
        ServerPlayer p = player(helper, Race.VAMPIRO, new Vec3(2, 2, 2));
        helper.setBlock(new BlockPos(3, 2, 2), ModBlocks.RACE_TABLES.get(Race.VAMPIRO).get());
        p.getInventory().add(Pieces.sample(Piece.COAGULO, Grade.SS));
        Pieces.make(p, Piece.COAGULO, Grade.SS);
        if (state(p).worn(Slot.BRAZOS) != null) helper.fail("Se hace una que todavía no sirve para nada");
        helper.succeed();
    }
}
