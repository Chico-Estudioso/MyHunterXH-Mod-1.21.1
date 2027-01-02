package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.BossDef;
import com.myhunterxh.boss.BossMode;
import com.myhunterxh.boss.Bosses;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.gacha.Gacha;
import com.myhunterxh.gacha.GachaPrize;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.element.Element;
import com.myhunterxh.items.Lent;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.ElementAffinity;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.guard.Guard;
import com.myhunterxh.nen.mau.MauMarks;
import com.myhunterxh.nen.mau.MauMarks.Mark;
import com.myhunterxh.nen.mau.MauRegistry;
import com.myhunterxh.nen.mau.MauRole;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauTechnique.Result;
import com.myhunterxh.nen.mau.MauUnlocks;
import com.myhunterxh.nen.mau.MauUnlocks.Source;
import com.myhunterxh.nen.mau.kit.ConjurerMaus;
import com.myhunterxh.nen.mau.kit.EmitterMaus;
import com.myhunterxh.nen.mau.kit.LongHand;
import com.myhunterxh.nen.mau.kit.LooseEye;
import com.myhunterxh.nen.mau.kit.SpecialistMaus;
import com.myhunterxh.nen.system.NenAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.network.ActivateMauPacket;
import com.myhunterxh.network.CraftAlchemyPacket;
import com.myhunterxh.network.LooseEyePacket;
import com.myhunterxh.party.Parties;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/** Las veinticuatro Maus: qué hace cada una, a quién no toca, cuánto pegan al lado de un Hatsu y de dónde salen. Líneas {@code MAU} en el registro. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MauTests {

    private static final String FLOOR = "test_floor", BATCH = "maus";
    /** El Hatsu de Principiante que menos daño hace por segundo de los que están para hacer daño. */
    private static final String WEAKEST = "aura_sense";

    private MauTests() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    private static List<NenType> types() { return Arrays.stream(NenType.values()).filter(t -> t != NenType.UNKNOWN).toList(); }

    /** Alguien a nivel 40 con las cuatro Maus de su tipo, mirando hacia el fondo de la sala. */
    private static final class Room {
        final GameTestHelper helper;
        final ServerPlayer p;
        final INenCapability cap;
        final ServerLevel level;
        final Vec3 home;
        private final List<Entity> mine = new ArrayList<>();
        private final List<ServerPlayer> others = new ArrayList<>();

        Room(GameTestHelper helper, NenType type) {
            this.helper = helper;
            level = helper.getLevel();
            p = TrickTests.player(helper, 3.5, 1.5);
            cap = NenCapabilityProvider.get(p);
            home = p.position();
            cap.setHatsuTreeUnlocked(true); // si no, en el primer segundo le ponen una Mesa de Alquimia en la mano
            p.getFoodData().setFoodLevel(10); // con hambre no se cura solo
            p.setOnGround(true);
            is(type);
            look(at(0, 1.62, 4));
            p.getInventory().clearContent();
        }

        void is(NenType type) {
            cap.setNenType(type);
            MauRegistry.of(type).forEach(m -> cap.unlockMau(m.id()));
            NenProgression.recalculate(cap);
            Stances.enter(p, cap, NenTechnique.TEN);
            NenAttributes.update(p, cap);
            rest();
        }

        void rest() {
            cap.getHatsuCooldowns().clear();
            cap.setCurrentAura(cap.getMaxAura());
        }

        /** La lanza, sin esperar a la anterior. */
        Result cast(String id) {
            rest();
            return ActivateMauPacket.fire(p, MauRegistry.byId(id), false);
        }

        void goes(String id) { check(cast(id) == Result.DONE, id + " no sale"); }

        Vec3 at(double x, double y, double z) { return home.add(x, y, z); }
        BlockPos pos(double x, double y, double z) { return BlockPos.containing(at(x, y, z)); }

        void look(Vec3 at) { p.lookAt(EntityAnchorArgument.Anchor.EYES, at); }
        void look(Entity at) { look(at.getBoundingBox().getCenter()); }

        /** Quieto, sin armadura y con mucha vida. */
        <T extends Mob> T foe(EntityType<T> type, double x, double z) {
            T mob = TrickTests.mob(helper, type, 3.5 + x, 1.5 + z, 1000);
            Objects.requireNonNull(mob.getAttribute(Attributes.ARMOR)).setBaseValue(0);
            mine.add(mob);
            return mob;
        }

        /** Vivo de verdad: se le puede mover. Sin ganas de ir a ningún lado. */
        <T extends Mob> T loose(T mob) {
            mob.goalSelector.removeAllGoals(g -> true);
            mob.targetSelector.removeAllGoals(g -> true);
            mob.setNoAi(false);
            return mob;
        }

        ServerPlayer person(double x, double z) {
            ServerPlayer other = TrickTests.player(helper, 3.5 + x, 1.5 + z);
            NenCapabilityProvider.get(other).setHatsuTreeUnlocked(true);
            level.getServer().setPvpAllowed(true);
            others.add(other);
            return other;
        }

        /** Le pega de cerca. Devuelve lo que le ha quitado. */
        float struckBy(LivingEntity by, float amount) {
            p.setHealth(p.getMaxHealth());
            p.setAbsorptionAmount(0);
            p.invulnerableTime = 0;
            p.hurt(by instanceof ServerPlayer hand ? p.damageSources().playerAttack(hand) : p.damageSources().mobAttack(by), amount);
            return p.getMaxHealth() - p.getHealth();
        }

        void check(boolean ok, String wrong) { if (!ok) helper.fail(wrong); }

        void later(int ticks, Runnable what) { helper.runAfterDelay(ticks, what); }

        /** ¿Cuántos bloques prestados quedan por la sala? */
        long lent() {
            return BlockPos.betweenClosedStream(pos(-5, -3, -3), pos(5, 8, 8)).filter(at -> BuiltInRegistries.BLOCK.getKey(level.getBlockState(at).getBlock()).getPath().startsWith("lent_")).count();
        }

        void done() {
            mine.forEach(Entity::discard);
            for (ServerPlayer o : others) {
                Parties.of(o.server).leave(o);
                o.server.getPlayerList().remove(o);
            }
            p.getInventory().clearContent();
            p.server.getPlayerList().remove(p);
            helper.succeed();
        }
    }

    private static int lasts(LivingEntity e, Holder<MobEffect> what) { return e.getEffect(what) == null ? 0 : Objects.requireNonNull(e.getEffect(what)).getDuration(); }
    private static float lost(LivingEntity e) { return e.getMaxHealth() - e.getHealth(); }

    private static JsonObject lang(String code) {
        try (var in = MauTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + code + ".json")) {
            return JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(in), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            throw new IllegalStateException(code, e);
        }
    }

    // ── La lista ──────────────────────────────────────────────────────────────

    /** Cuatro por tipo, una de cada sitio y dos del Gacha, con su icono y sus textos. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void everyOneHasItsPlace(GameTestHelper helper) {
        JsonObject es = lang("es_es"), en = lang("en_us");
        List<String> wrong = new ArrayList<>();
        for (NenType type : types()) {
            List<MauTechnique> four = MauRegistry.of(type);
            if (four.size() != 4 || four.getFirst().role() != MauRole.OFFENSE || four.stream().filter(m -> m.role() == MauRole.OFFENSE).count() != 1) wrong.add(type + ": " + four.stream().map(MauTechnique::id).toList());
            for (Source from : Source.values()) {
                long n = four.stream().filter(m -> MauUnlocks.sourceOf(m) == from).count();
                if (n != (from == Source.GACHA ? 2 : 1)) wrong.add(type + ": " + n + " de " + from);
            }
            if (MauUnlocks.fromTable(type) == null || MauUnlocks.fromTable(type).role() != MauRole.EXPLORE) wrong.add(type + ": la Mesa no da la de explorar");
        }
        if (MauRegistry.allIds().size() != 24) wrong.add("Hay " + MauRegistry.allIds().size());
        for (String id : MauRegistry.allIds()) {
            for (String key : List.of("mau.myhunterxh." + id, "mau.myhunterxh." + id + ".desc")) if (!es.has(key) || !en.has(key)) wrong.add("Falta el texto " + key);
            if (MauTests.class.getResource("/assets/" + MyHunterXH.MOD_ID + "/textures/gui/mau/" + id + ".png") == null) wrong.add(id + " no tiene icono");
            if (HatsuRegistry.get(id) != null) wrong.add(id + " es también un Hatsu");
        }
        if (!(MauRole.OFFENSE.rest() > MauRole.GAP.rest() && MauRole.GAP.rest() > MauRole.EXPLORE.rest())) wrong.add("La que más hace tiene que hacer esperar más");
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        helper.succeed();
    }

    /** Una recarga para todas; sin aura, sin tenerla o sin a quién, no sale y no cuesta nada. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void oneRestForAll(GameTestHelper helper) {
        Room r = new Room(helper, NenType.ENHANCER);
        float full = r.cap.getCurrentAura();
        r.goes("brace");
        r.check(Math.abs(full - r.cap.getCurrentAura() - MauRole.GAP.aura()) < 0.01, "Cuesta " + (full - r.cap.getCurrentAura()));
        r.check(r.cap.getHatsuCooldown(ActivateMauPacket.MAU_COOLDOWN_KEY) == MauRole.GAP.rest(), "Hace esperar " + r.cap.getHatsuCooldown(ActivateMauPacket.MAU_COOLDOWN_KEY));
        full = r.cap.getCurrentAura();
        r.check(ActivateMauPacket.fire(r.p, MauRegistry.byId("sure_fist"), false) == Result.NO && r.cap.getCurrentAura() == full, "Con una recargando sale otra");
        r.check(r.cast("aura_ray") == Result.NO, "Sale la de otro tipo");
        r.cap.getUnlockedMaus().remove("great_leap");
        r.check(r.cast("great_leap") == Result.NO, "Sale una que no tiene");
        r.rest();
        r.cap.setCurrentAura(MauRole.OFFENSE.aura() - 1);
        r.check(ActivateMauPacket.fire(r.p, MauRegistry.byId("sure_fist"), false) == Result.NO, "Sale sin aura");
        MauMarks.put(r.p, Mark.BELL, 20, r.p);
        r.check(r.cast("sure_fist") == Result.NO, "Sale desde dentro de una Campana");
        MauMarks.take(r.p, Mark.BELL);
        // Sin nadie delante.
        r.is(NenType.MANIPULATOR);
        full = r.cap.getCurrentAura();
        r.check(r.cast("marionette") == Result.NO && r.cap.getCurrentAura() == full && r.cap.getHatsuCooldown(ActivateMauPacket.MAU_COOLDOWN_KEY) == 0, "Sin a quién levantar, se gasta");
        r.cap.setNenType(NenType.UNKNOWN);
        r.check(r.cast("marionette") == Result.NO && MauUnlocks.owned(r.cap).isEmpty() && MauUnlocks.quick(r.cap) == null, "Sin saber su tipo tiene Maus");
        r.done();
    }

    /** La rueda pasa por las que tiene y vuelve a empezar; el gesto es siempre para la de explorar. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void theWheelGoesAround(GameTestHelper helper) {
        NenCapability cap = new NenCapability();
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.SPECIALIST);
        helper.assertTrue(MauUnlocks.chosen(cap) == MauRegistry.byId("borrowed_hand") && MauUnlocks.quick(cap) == MauRegistry.byId("borrowed_hand"), "Recién sabido el tipo no tiene la ofensiva en los dos sitios");
        helper.assertTrue(!MauUnlocks.choose(cap, MauRegistry.byId("dominion")), "Elige una que no tiene");
        MauRegistry.of(NenType.SPECIALIST).forEach(m -> cap.unlockMau(m.id()));
        Set<MauTechnique> seen = new HashSet<>();
        for (int i = 0; i < 4; i++) {
            seen.add(MauUnlocks.chosen(cap));
            MauUnlocks.choose(cap, MauUnlocks.next(cap, 1));
        }
        helper.assertTrue(seen.size() == 4 && MauUnlocks.chosen(cap) == MauRegistry.byId("borrowed_hand"), "La rueda pasa por " + seen.size());
        MauUnlocks.choose(cap, MauRegistry.byId("return_mark"));
        MauUnlocks.choose(cap, MauRegistry.byId("borrowed_hand"));
        helper.assertTrue(MauUnlocks.quick(cap) == MauRegistry.byId("return_mark"), "Con dos de explorar, el gesto no es para la última elegida");
        NenCapability again = new NenCapability();
        again.deserializeNBT(helper.getLevel().registryAccess(), cap.serializeNBT(helper.getLevel().registryAccess()));
        helper.assertTrue(MauUnlocks.quick(again) == MauUnlocks.quick(cap) && MauUnlocks.chosen(again) == MauUnlocks.chosen(cap) && MauUnlocks.owned(again).size() == 4, "Al volver a entrar no están igual");
        helper.succeed();
    }

    // ── De dónde salen ────────────────────────────────────────────────────────

    /** Las que guardaban las partidas de antes de la 0.173: la de la Mesa y las dos del Gacha de cada tipo. */
    private static final Map<NenType, List<String>> BEFORE = Map.of(
            NenType.ENHANCER, List.of("enhancer_quimera", "enhancer_furia", "enhancer_puno_certero"), NenType.TRANSMUTER, List.of("transmuter_quimera", "transmuter_manto", "transmuter_terreno"),
            NenType.EMITTER, List.of("emitter_quimera", "emitter_granada", "emitter_perforante"), NenType.CONJURER, List.of("conjurer_quimera", "conjurer_muro", "conjurer_hoja"),
            NenType.MANIPULATOR, List.of("manipulator_quimera", "manipulator_aguja", "manipulator_fundir"), NenType.SPECIALIST, List.of("specialist_quimera", "specialist_cupula", "specialist_campo"));

    private static NenCapability load(GameTestHelper helper, NenType type, String worn, List<String> maus) {
        var registries = helper.getLevel().registryAccess();
        NenCapability then = new NenCapability(), now = new NenCapability();
        then.setNenUnlocked(true);
        then.setNenType(type);
        CompoundTag saved = then.serializeNBT(registries);
        ListTag list = new ListTag();
        maus.forEach(id -> list.add(StringTag.valueOf(id)));
        saved.put("unlockedMaus", list);
        saved.putString("equippedMau", worn);
        saved.remove("quickMau");
        now.deserializeNBT(registries, saved);
        return now;
    }

    /** Nadie pierde una: por cada una de antes, una de ahora que se pueda lanzar. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void oldSavesKeepTheirs(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (NenType type : types()) {
            List<String> had = BEFORE.get(type);
            NenCapability all = load(helper, type, had.getFirst(), had);
            if (MauUnlocks.owned(all).size() != 4) wrong.add(type + ": tenía las cuatro y ahora " + MauUnlocks.owned(all).stream().map(MauTechnique::id).toList());
            if (MauUnlocks.chosen(all) != MauUnlocks.fromTable(type)) wrong.add(type + ": llevaba la de la Mesa y ahora " + MauUnlocks.chosen(all));
            NenCapability table = load(helper, type, "", had.subList(0, 1));
            if (!MauUnlocks.has(table, MauUnlocks.fromTable(type)) || MauUnlocks.missing(table, Source.GACHA).size() != 2) wrong.add(type + ": la de la Mesa no es la de explorar");
            for (String one : had.subList(1, 3)) {
                NenCapability gacha = load(helper, type, one, List.of(one));
                if (MauUnlocks.missing(gacha, Source.GACHA).size() != 1 || MauUnlocks.chosen(gacha).role() == MauRole.OFFENSE) wrong.add(type + ": " + one + " se pierde");
                // Con una de cualquiera al lado: la que falte.
                if (!MauUnlocks.missing(load(helper, type, "", List.of("vacuum_step", one)), Source.GACHA).isEmpty()) wrong.add(type + ": " + one + " y Paso de vacío no son dos");
            }
            NenCapability anyones = load(helper, type, "aura_nova", List.of("vacuum_step", "aura_nova"));
            if (!MauUnlocks.missing(anyones, Source.GACHA).isEmpty() || MauUnlocks.sourceOf(MauUnlocks.chosen(anyones)) != Source.GACHA) wrong.add(type + ": las de cualquiera se pierden");
            for (NenCapability cap : List.of(all, table, anyones)) {
                if (!MauRegistry.allIds().containsAll(cap.getUnlockedMaus())) wrong.add(type + ": quedan de las viejas, " + cap.getUnlockedMaus());
                if (MauUnlocks.settle(cap)) wrong.add(type + ": pasarlas otra vez cambia algo");
            }
        }
        // Las de cualquiera esperan a que se sepa el tipo.
        NenCapability unknown = load(helper, NenType.UNKNOWN, "", List.of("vacuum_step"));
        unknown.setNenType(NenType.EMITTER);
        MauUnlocks.settle(unknown);
        if (MauUnlocks.owned(unknown).size() != 2) wrong.add("Quien aún no sabía su tipo pierde la suya");
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        helper.succeed();
    }

    /** El Gacha da las dos que no vienen de otro sitio y ninguna más; la Mesa, la de explorar, y una sola vez. Con las cuatro, la misión desaparece. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void gachaAndTable(GameTestHelper helper) {
        Room r = new Room(helper, NenType.ENHANCER);
        for (NenType type : types()) {
            r.cap.getUnlockedMaus().clear();
            r.cap.setNenType(type);
            for (int i = 0; i < 2; i++) {
                r.check(GachaPrize.table(r.cap).stream().anyMatch(x -> x.id().equals("mau")), type + ": el Gacha no ofrece Maus");
                MauTechnique won = Gacha.roll(r.cap);
                r.check(won != null && won.type() == type && MauUnlocks.sourceOf(won) == Source.GACHA && !MauUnlocks.has(r.cap, won), type + ": del Gacha sale " + won);
                r.cap.unlockMau(won.id());
            }
            r.check(Gacha.roll(r.cap) == null && GachaPrize.table(r.cap).stream().noneMatch(x -> x.id().equals("mau")), type + ": con las dos, el Gacha sigue");
            r.check(asks(r.cap), type + ": con la de la Mesa por hacer, nadie se lo dice");
            r.p.getInventory().clearContent();
            r.p.getInventory().add(new ItemStack(ModItems.AURA_MAX_VIAL.get(), 6));
            r.p.getInventory().add(new ItemStack(ModItems.NEN_GEM.get(), 4));
            r.p.getInventory().add(new ItemStack(ModItems.RAW_NEN_CRYSTAL.get(), 2));
            r.check(CraftAlchemyPacket.craft(r.p, "quimera_mau") && MauUnlocks.owned(r.cap).size() == 4, type + ": la Mesa no da la de explorar");
            r.check(!CraftAlchemyPacket.craft(r.p, "quimera_mau") && r.p.getInventory().countItem(ModItems.NEN_GEM.get()) == 2, type + ": hacerla dos veces gasta lo que lleva");
            r.check(!asks(r.cap), type + ": con las cuatro sigue la misión");
        }
        // La orden de probar: cada tipo, y cada elemento del Transmutador.
        for (String which : MauUnlocks.demos()) {
            r.cap.getUnlockedMaus().clear();
            ElementAffinity element = ElementAffinity.byName(which);
            r.check(MauUnlocks.demo(r.p, which) && MauUnlocks.owned(r.cap).size() == 4 && (element == ElementAffinity.NONE || r.cap.getElementAffinity() == element), "/hxh mau " + which + " no da las cuatro");
        }
        r.check(!MauUnlocks.demo(r.p, "nada"), "/hxh mau da las de un tipo que no existe");
        r.done();
    }

    private static boolean asks(INenCapability cap) { return MissionLog.of(cap, MissionLog.Live.NONE).stream().anyMatch(e -> e.kind() == MissionLog.Kind.MAUS); }

    // ── Cuánto pegan ──────────────────────────────────────────────────────────

    /** Una que hace daño: con qué elemento, si es del Transmutador, y qué hay que seguir haciendo cada tick. */
    private record Blow(String id, ElementAffinity element, Consumer<Room> during) {}

    /**
     * Lo que quita cada una a uno solo entre recarga y recarga, a nivel 40 y en Ten, al lado del Hatsu de Principiante más flojo sin cargar. Si alguna lo pasa, falla.
     */
    @GameTest(template = FLOOR, batch = "maus_medida", timeoutTicks = 8_000)
    public static void noneReplacesAHatsu(GameTestHelper helper) {
        Consumer<Room> still = r -> {}, punches = r -> { if (r.p.tickCount % 10 == 0) r.p.attack(near(r)); }, shoots = r -> {
            if (r.p.getMainHandItem().is(ModItems.NEN_PISTOL.get())) r.p.gameMode.useItem(r.p, r.level, r.p.getMainHandItem(), InteractionHand.MAIN_HAND);
        };
        List<Blow> all = new ArrayList<>(List.of(new Blow(WEAKEST, null, still), new Blow("", null, punches), new Blow("sure_fist", null, punches)));
        for (ElementAffinity e : ElementAffinity.values()) if (e != ElementAffinity.NONE) all.add(new Blow("own_element", e, still));
        for (String id : List.of("aura_ray", "nen_pistol", "marionette", "aura_grenade", "cut_shot")) all.add(new Blow(id, null, id.equals("nen_pistol") ? shoots : still));
        for (ElementAffinity e : List.of(ElementAffinity.FUEGO, ElementAffinity.VENENO, ElementAffinity.VIENTO)) all.add(new Blow("element_ground", e, still));
        Room r = new Room(helper, NenType.SPECIALIST);
        HatsuTechnique least = Objects.requireNonNull(HatsuRegistry.get(WEAKEST));
        r.cap.learnHatsu(WEAKEST);
        int window = 200, fist = cfg().mauFistTicks.get();
        int[] clock = {0};
        double[] of = new double[2]; // lo del Hatsu, por segundo, y los puñetazos de siempre
        List<String> wrong = new ArrayList<>();
        helper.onEachTick(() -> {
            int now = clock[0]++, tick = now % window, index = now / window;
            if (index >= all.size()) {
                if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
                r.done();
                return;
            }
            Blow blow = all.get(index);
            MauTechnique mau = MauRegistry.byId(blow.id);
            boolean fists = index == 1 || index == 2;
            if (tick == 0) {
                r.is(mau == null ? index == 1 ? NenType.ENHANCER : NenType.SPECIALIST : mau.type());
                r.cap.setElementAffinity(blow.element == null ? ElementAffinity.NONE : blow.element);
                r.p.setPos(r.home);
                r.p.getInventory().clearContent();
                // El veneno no le hace nada a un muerto viviente.
                if (blow.element == ElementAffinity.VENENO) r.foe(EntityType.COW, 0, fists ? 2 : 4);
                else r.foe(EntityType.HUSK, 0, fists ? 2 : 4);
            }
            r.look(near(r));
            if (tick == 10) {
                if (index == 0) HatsuTests.press(r.p, least, false);
                else if (mau != null) r.goes(blow.id);
            }
            if (tick > 10 && (!fists || tick <= 10 + fist)) blow.during.accept(r);
            if (tick < window - 1) return;
            double hit = lost(near(r));
            near(r).discard();
            if (index == 1) of[1] = hit;
            else if (index == 0) of[0] = hit / (least.cooldownTicks() / 20.0);
            if (index == 2) hit -= of[1]; // lo que pone ella
            if (mau == null) return;
            double rest = mau.role().rest() / 20.0, each = hit / rest;
            String name = blow.id + (blow.element == null ? "" : " de " + blow.element.getSerialName());
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "MAU %s | %s | aura %.0f | recarga %.0f s | daño %.1f | por segundo %.1f | %s sin cargar, %.1f", name, mau.role().id, mau.role().aura(), rest, hit, each, WEAKEST, of[0]));
            if (hit <= 0) wrong.add(name + " no hace daño");
            if (each >= of[0]) wrong.add(String.format(Locale.ROOT, "%s hace %.1f por segundo, y el Hatsu de Principiante más flojo, %.1f", name, each, of[0]));
        });
    }

    private static Mob near(Room r) { return (Mob) r.mine.getLast(); }

    /** Su daño es el de un Hatsu: con el Ko preparado, sigue preparado. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void theyKeepTheKo(GameTestHelper helper) {
        Room r = new Room(helper, NenType.EMITTER);
        Mob foe = r.foe(EntityType.HUSK, 0, 4);
        r.look(foe);
        r.cap.setKoArmed(true);
        r.goes("cut_shot");
        r.check(lost(foe) > 0 && r.cap.isKoArmed(), "Le quita " + lost(foe) + " y el Ko " + (r.cap.isKoArmed() ? "sigue" : "se gasta"));
        r.cap.setKoArmed(false);
        r.done();
    }

    // ── A quién no ────────────────────────────────────────────────────────────

    /** Ni a un aldeano, ni a tu lobo, ni a quien va contigo: no les quita nada, no les deja nada y no los mueve. */
    @GameTest(template = FLOOR, batch = "maus_tuyos", timeoutTicks = 400)
    public static void theySpareYourOwn(GameTestHelper helper) {
        Room r = new Room(helper, NenType.ENHANCER);
        Mob villager = r.foe(EntityType.VILLAGER, 0, 3);
        Wolf wolf = r.foe(EntityType.WOLF, -1, 3);
        wolf.tame(r.p);
        Objects.requireNonNull(wolf.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(1000);
        wolf.setHealth(1000);
        ServerPlayer friend = r.person(1, 3);
        Parties.of(r.p.server).invite(r.p, friend);
        Parties.of(r.p.server).accept(friend);
        List<LivingEntity> own = List.of(villager, wolf, friend);
        List<Vec3> stood = own.stream().map(Entity::position).toList();
        List<Float> had = own.stream().map(LivingEntity::getHealth).toList();
        r.cap.setElementAffinity(ElementAffinity.FUEGO);
        r.goes("seismic_leap");
        r.p.setOnGround(false);
        r.later(8, () -> r.p.setOnGround(true));
        List<String> all = List.of("own_element", "element_ground", "aura_ray", "aura_grenade", "cut_shot", "beacon", "snare", "marionette", "bell", "stray_needle", "dominion", "loose_eye");
        for (int i = 0; i < all.size(); i++) {
            String id = all.get(i);
            r.later(14 + i * 6, () -> {
                MauTechnique mau = Objects.requireNonNull(MauRegistry.byId(id));
                r.is(mau.type());
                r.look(id.equals("snare") ? villager.position() : villager.getBoundingBox().getCenter());
                boolean needs = Set.of("marionette", "bell", "stray_needle").contains(id);
                r.check(r.cast(id) == (needs ? Result.NO : Result.DONE), id + (needs ? " sale contra un aldeano" : " no sale"));
            });
        }
        for (int t = 1; t < 30; t++) {
            int when = t * 7;
            r.later(when, () -> {
                for (int i = 0; i < own.size(); i++) {
                    LivingEntity e = own.get(i);
                    r.check(e.getHealth() >= had.get(i) && !e.isOnFire() && e.getActiveEffects().isEmpty() && e.position().distanceTo(stood.get(i)) < 0.05 && e.getDeltaMovement().horizontalDistance() < 0.05,
                            "A los " + when + " ticks, a " + e.getType().toShortString() + " le quita " + (had.get(i) - e.getHealth()) + " y le deja " + e.getActiveEffects() + " y " + e.getDeltaMovement());
                }
            });
        }
        r.later(215, () -> {
            r.check(ConjurerMaus.hasSnare(r.p), "El cepo se cierra con un aldeano encima");
            r.done();
        });
    }

    /** A un jefe todo le dura un tercio, y ni se le levanta ni se le corta. */
    @GameTest(template = FLOOR, batch = "maus_jefe", timeoutTicks = 200)
    public static void bossesTakeAThird(GameTestHelper helper) {
        Room r = new Room(helper, NenType.CONJURER);
        BossDef def = Objects.requireNonNull(Bosses.byId("illumi"));
        MentorEntity boss = Objects.requireNonNull(def.type().get().spawn(r.level, helper.absolutePos(new BlockPos(3, 2, 4)), MobSpawnType.EVENT));
        r.mine.add(boss);
        boss.setNoAi(true);
        boss.startBossFight(r.p, def.hpMult(BossMode.NORMAL), def.atk(BossMode.NORMAL), 0.3, 1, def.level());
        double third = cfg().hatsuBossControl.get(), floor = boss.getY();
        r.look(boss.getBoundingBox().getCenter());
        r.goes("bell");
        r.check(within(MauMarks.left(boss, Mark.BELL), cfg().mauBellTicks.get() * third) && within(lasts(boss, ModEffects.BOUND), cfg().mauBellTicks.get() * third),
                "La Campana lo tiene " + MauMarks.left(boss, Mark.BELL) + " ticks y lo clava " + lasts(boss, ModEffects.BOUND));
        MauMarks.forget(boss);
        boss.removeAllEffects();
        r.is(NenType.MANIPULATOR);
        r.goes("stray_needle");
        r.check(within(MauMarks.left(boss, Mark.NEEDLE), cfg().mauNeedleTicks.get() * third), "La Aguja le dura " + MauMarks.left(boss, Mark.NEEDLE));
        MauMarks.forget(boss);
        r.goes("marionette");
        r.check(!boss.hasEffect(ModEffects.BOUND) && within(lasts(boss, MobEffects.MOVEMENT_SLOWDOWN), cfg().mauPuppetTicks.get() * third), "La Marioneta lo frena " + lasts(boss, MobEffects.MOVEMENT_SLOWDOWN));
        r.is(NenType.ENHANCER);
        r.goes("brace");
        r.struckBy(boss, 10);
        r.check(within(lasts(boss, ModEffects.BOUND), cfg().mauBraceOpen.get() * third), "Encajar lo deja vendido " + lasts(boss, ModEffects.BOUND));
        r.later(cfg().mauPuppetTicks.get() + 3, () -> {
            r.check(boss.getY() < floor + 0.1, "La Marioneta levanta a un jefe");
            boss.removeAllEffects();
            r.is(NenType.CONJURER);
            r.look(r.at(-1.5, 0, 1.5));
            r.goes("snare");
            r.later(10, () -> boss.setPos(r.at(-1.5, 0, 1.5)));
            r.later(12, () -> {
                r.check(boss.hasEffect(ModEffects.BOUND) && lasts(boss, ModEffects.BOUND) <= cfg().mauSnareHold.get() * third + 1, "El Cepo lo clava " + lasts(boss, ModEffects.BOUND));
                boss.removeAllEffects();
                r.is(NenType.SPECIALIST);
                r.goes("dominion");
            });
            r.later(20, () -> r.check(boss.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "El Dominio no lo frena"));
            r.later(12 + (int) (cfg().mauDominionTicks.get() * third) + 40, () -> {
                r.check(!boss.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && !boss.hasEffect(MobEffects.BLINDNESS), "El Dominio lo frena más de un tercio");
                r.done();
            });
        });
    }

    private static boolean within(int ticks, double most) { return ticks > 0 && ticks <= most + 1; }

    // ── Potenciador ───────────────────────────────────────────────────────────

    /** Tres segundos de puñetazos críticos que empujan más. Con un arma en la mano, nada. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 200)
    public static void sureFist(GameTestHelper helper) {
        Room r = new Room(helper, NenType.ENHANCER);
        Mob foe = r.foe(EntityType.HUSK, 0, 2);
        float[] was = new float[2];
        r.later(10, () -> {
            was[0] = punch(r, foe);
            was[1] = (float) foe.getDeltaMovement().horizontalDistance();
        });
        r.later(20, () -> {
            r.goes("sure_fist");
            foe.setDeltaMovement(Vec3.ZERO);
            float now = punch(r, foe), far = (float) foe.getDeltaMovement().horizontalDistance();
            r.check(now > was[0] * (cfg().mauFistCrit.get() - 0.1) && now < was[0] * (cfg().mauFistCrit.get() + 0.2), "Pasa de " + was[0] + " a " + now);
            r.check(far > was[1] + 0.2, "No empuja más: de " + was[1] + " a " + far);
            r.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        });
        r.later(40, () -> {
            foe.setDeltaMovement(Vec3.ZERO);
            punch(r, foe);
            r.check(foe.getDeltaMovement().horizontalDistance() < was[1] + 0.1, "Con un palo en la mano también empuja");
            r.p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        });
        r.later(20 + cfg().mauFistTicks.get() + 5, () -> {
            foe.setDeltaMovement(Vec3.ZERO);
            r.check(punch(r, foe) < was[0] * 1.2, "Pasados los tres segundos sigue");
            r.done();
        });
    }

    private static float punch(Room r, Mob foe) {
        r.look(foe);
        r.p.setOnGround(true);
        foe.invulnerableTime = 0;
        foe.setHealth(foe.getMaxHealth());
        r.p.attack(foe);
        return lost(foe);
    }

    /** Sube; al tocar suelo aparta a los de cerca y corta lo que hacen, y la caída no duele. */
    @GameTest(template = FLOOR, batch = BATCH, skyAccess = true, timeoutTicks = 100)
    public static void seismicLeap(GameTestHelper helper) {
        Room r = new Room(helper, NenType.ENHANCER);
        Mob foe = r.foe(EntityType.HUSK, 0, 3);
        Creeper creeper = r.foe(EntityType.CREEPER, -2, 1);
        r.goes("seismic_leap");
        r.check(r.p.getDeltaMovement().y > 0.7, "No sube: " + r.p.getDeltaMovement());
        r.p.setOnGround(false);
        r.p.setPos(r.at(0, 3, 0));
        r.later(8, () -> {
            r.check(foe.getDeltaMovement().horizontalDistance() < 0.05, "Aparta antes de caer");
            creeper.setSwellDir(1);
            r.p.setPos(r.home);
            r.p.setOnGround(true);
            r.check(!r.p.causeFallDamage(12, 1, r.p.damageSources().fall()), "La caída duele");
        });
        r.later(10, () -> {
            r.check(foe.getDeltaMovement().z > 0.3, "No aparta: " + foe.getDeltaMovement());
            r.check(creeper.getSwellDir() < 0, "No corta lo que hacían");
            r.check(lost(foe) == 0, "Hace daño: " + lost(foe));
        });
        r.later(20, () -> {
            r.p.setHealth(r.p.getMaxHealth());
            r.check(r.p.causeFallDamage(12, 1, r.p.damageSources().fall()), "La siguiente caída tampoco duele");
            r.done();
        });
    }

    /** El golpe que esperaba entra a la mitad y deja vendido a quien lo da. El siguiente entra entero. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void brace(GameTestHelper helper) {
        Room r = new Room(helper, NenType.ENHANCER);
        Mob foe = r.foe(EntityType.HUSK, 0, 2);
        ServerPlayer other = r.person(1.5, 1);
        float whole = r.struckBy(foe, 12);
        r.goes("brace");
        float half = r.struckBy(foe, 12), next = r.struckBy(foe, 12);
        r.check(half > 0 && half < whole * 0.65, "De " + whole + " entran " + half);
        r.check(next > whole * 0.9, "El siguiente también entra a medias: " + next);
        r.check(foe.hasEffect(ModEffects.BOUND), "Quien pega no se queda vendido");
        r.goes("brace");
        r.struckBy(other, 12);
        r.check(Guard.isOpen(other), "A otra persona no se le abre la guardia");
        r.goes("brace");
        r.p.invulnerableTime = 0;
        r.p.hurt(r.p.damageSources().magic(), 2);
        r.check(MauMarks.has(r.p, Mark.BRACE), "Se gasta con algo que no es un golpe");
        r.done();
    }

    /** Catorce bloques, salga del suelo o del aire, y sin daño al caer. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void greatLeap(GameTestHelper helper) {
        Room r = new Room(helper, NenType.ENHANCER);
        for (boolean ground : new boolean[] {true, false}) {
            r.look(r.at(0, 1.62, 4));
            r.p.setOnGround(ground);
            r.goes("great_leap");
            double far = flies(r.p.getDeltaMovement(), ground);
            r.check(Math.abs(far - cfg().mauGreatRange.get()) < 1.5, (ground ? "Del suelo" : "Del aire") + " avanza " + far);
        }
        r.check(!r.p.causeFallDamage(30, 1, r.p.damageSources().fall()), "La caída duele");
        // Mirando arriba, sube.
        double flat = r.p.getDeltaMovement().y;
        r.look(r.at(0, 20, 0.5));
        r.goes("great_leap");
        r.check(r.p.getDeltaMovement().y > flat + 0.6, "Mirando arriba no sube más: " + r.p.getDeltaMovement());
        r.done();
    }

    /** Lo que avanza alguien con ese impulso hasta volver a la altura de la que sale, con el rozamiento de Minecraft. */
    private static double flies(Vec3 going, boolean ground) {
        double x = 0, y = 0, vx = going.horizontalDistance(), vy = going.y;
        for (int t = 0; t < 200; t++) {
            x += vx;
            y += vy;
            if (y <= 0) return x;
            vx *= t == 0 && ground ? 0.6 * 0.91 : 0.91;
            vy = (vy - 0.08) * 0.98;
        }
        return x;
    }

    // ── Transmutador ──────────────────────────────────────────────────────────

    /** Los siete dejan lo suyo de verdad a todos los de alrededor, y lo que levanta la tierra se recoge. */
    @GameTest(template = FLOOR, batch = "maus_elementos", timeoutTicks = 500)
    public static void ownElement(GameTestHelper helper) {
        Room r = new Room(helper, NenType.TRANSMUTER);
        ElementAffinity[] all = {ElementAffinity.FUEGO, ElementAffinity.AGUA, ElementAffinity.HIELO, ElementAffinity.RAYO, ElementAffinity.VIENTO, ElementAffinity.VENENO, ElementAffinity.TIERRA};
        BlockPos fire = r.pos(-2, 0, 4);
        for (int i = 0; i < all.length; i++) {
            ElementAffinity element = all[i];
            r.later(5 + i * 30, () -> {
                r.mine.forEach(Entity::discard);
                EntityType<? extends Mob> who = element == ElementAffinity.VENENO ? EntityType.COW : EntityType.HUSK;
                Mob a = r.foe(who, 0, 4), b = r.foe(who, 2, 4);
                r.cap.setElementAffinity(element);
                if (element == ElementAffinity.AGUA) r.level.setBlockAndUpdate(fire, Blocks.FIRE.defaultBlockState());
                r.look(a);
                r.goes("own_element");
                r.later(6, () -> {
                    for (Mob e : List.of(a, b)) {
                        r.check(lost(e) > 0, element + " no hace daño");
                        r.check(!(Element.of(element) instanceof Element it && it.stays) || Element.of(element).isOn(e), element + " no se queda");
                        r.check(switch (element) {
                            case RAYO -> e.hasEffect(ModEffects.BOUND);
                            case TIERRA, HIELO -> e.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);
                            // Solo el golpe ya empuja un poco. Al del centro no hay hacia dónde apartarlo.
                            case VIENTO -> e == a || e.getDeltaMovement().horizontalDistance() > 0.8;
                            case AGUA -> e == a || e.getDeltaMovement().horizontalDistance() > 0.45;
                            default -> true;
                        }, element + " no se nota: " + e.getActiveEffects() + " " + e.getDeltaMovement());
                    }
                    if (element == ElementAffinity.AGUA) r.check(r.level.getBlockState(fire).isAir(), "El agua no apaga el fuego");
                    r.check(element == ElementAffinity.TIERRA == r.lent() > 0, element + " deja " + r.lent() + " bloques");
                });
            });
        }
        r.later(5 + all.length * 30 + cfg().mauElementMark.get(), () -> {
            r.check(r.lent() == 0, "Quedan " + r.lent() + " piedras");
            r.done();
        });
    }

    /** A quien te pega de cerca se le queda tu elemento; a quien te tira algo de lejos, no. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 260)
    public static void mantle(GameTestHelper helper) {
        Room r = new Room(helper, NenType.TRANSMUTER);
        r.cap.setElementAffinity(ElementAffinity.FUEGO);
        Mob close = r.foe(EntityType.HUSK, 0, 2), far = r.foe(EntityType.HUSK, 2, 2);
        r.goes("element_mantle");
        r.struckBy(close, 8);
        r.check(lost(close) > 0 && close.isOnFire(), "Al que pega de cerca no le llega nada");
        Arrow arrow = new Arrow(r.level, r.home.x, r.home.y + 1, r.home.z, new ItemStack(Items.ARROW), null);
        r.p.invulnerableTime = 0;
        r.p.hurt(r.p.damageSources().arrow(arrow, far), 8);
        r.check(lost(far) == 0 && !far.isOnFire(), "También a quien dispara de lejos");
        r.later(cfg().mauMantleTicks.get() + 5, () -> {
            r.struckBy(far, 8);
            r.check(lost(far) == 0, "Pasados los siete segundos sigue");
            r.done();
        });
    }

    /** Quien está en el suelo elegido lo paga mientras dura; quien está al lado, no. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 260)
    public static void ground(GameTestHelper helper) {
        Room r = new Room(helper, NenType.TRANSMUTER);
        r.cap.setElementAffinity(ElementAffinity.HIELO);
        Mob in = r.foe(EntityType.HUSK, 0, 4), out = r.foe(EntityType.HUSK, -2.8, 0);
        r.look(in);
        r.goes("element_ground");
        r.later(30, () -> {
            r.check(lost(in) > 0 && in.hasEffect(ModEffects.CHILLED), "No le hace nada a quien está dentro");
            r.check(lost(out) == 0 && out.getActiveEffects().isEmpty(), "Alcanza a quien está fuera");
            r.check(r.lent() == 0, "Pone bloques");
        });
        float[] left = {0};
        r.later(cfg().mauGroundTicks.get() + 5, () -> left[0] = in.getHealth());
        r.later(cfg().mauGroundTicks.get() + 50, () -> {
            r.check(in.getHealth() == left[0], "Pasados los seis segundos sigue");
            r.done();
        });
    }

    /** Cada elemento se mueve a su manera, y ni el hielo ni la luz se quedan. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 300)
    public static void stride(GameTestHelper helper) {
        Room r = new Room(helper, NenType.TRANSMUTER);
        Map<ElementAffinity, Holder<MobEffect>> gives = Map.of(ElementAffinity.RAYO, MobEffects.MOVEMENT_SPEED, ElementAffinity.VIENTO, MobEffects.SLOW_FALLING, ElementAffinity.AGUA, MobEffects.WATER_BREATHING,
                ElementAffinity.FUEGO, MobEffects.FIRE_RESISTANCE, ElementAffinity.TIERRA, ModEffects.STONE_STEP, ElementAffinity.VENENO, ModEffects.CLINGING);
        gives.forEach((element, effect) -> {
            r.p.removeAllEffects();
            MauMarks.forget(r.p);
            r.cap.setElementAffinity(element);
            r.goes("element_stride");
            r.check(r.p.hasEffect(effect), element + " no da lo suyo: " + r.p.getActiveEffects());
        });
        r.p.removeAllEffects();
        MauMarks.forget(r.p);
        BlockPos pool = r.pos(-1, -1, 0), floor = r.pos(1, -1, 0);
        r.level.setBlockAndUpdate(pool, Blocks.WATER.defaultBlockState());
        r.later(5, () -> {
            r.check(r.lent() == 0, "Al acabar el paso de fuego queda su luz");
            r.cap.setElementAffinity(ElementAffinity.HIELO);
            r.goes("element_stride");
        });
        r.later(10, () -> {
            r.check(r.level.getBlockState(pool.above()).is(ModBlocks.LENT_ICE.get()), "No hace suelo encima del agua");
            r.check(!r.level.getBlockState(floor.above()).is(ModBlocks.LENT_ICE.get()), "Hiela también el suelo");
            MauMarks.take(r.p, Mark.STRIDE);
        });
        r.later(15, () -> {
            r.check(r.lent() == 0 && r.level.getBlockState(pool).is(Blocks.WATER), "Queda hielo, o se lleva el agua");
            r.cap.setElementAffinity(ElementAffinity.FUEGO);
            r.goes("element_stride");
        });
        r.later(25, () -> {
            r.check(r.lent() == 1, "El paso de fuego no alumbra: " + r.lent());
            MauMarks.take(r.p, Mark.STRIDE);
        });
        r.later(30, () -> {
            r.check(r.lent() == 0, "Queda la luz");
            r.level.setBlockAndUpdate(pool, r.level.getBlockState(floor));
            r.done();
        });
    }

    // ── Emisor ────────────────────────────────────────────────────────────────

    /** Dos segundos sobre quien mires, y solo sobre quien mires. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void ray(GameTestHelper helper) {
        Room r = new Room(helper, NenType.EMITTER);
        Mob a = r.foe(EntityType.HUSK, -1.5, 4), b = r.foe(EntityType.HUSK, 1.5, 4);
        r.look(a);
        r.goes("aura_ray");
        float[] had = new float[2];
        r.later(18, () -> {
            r.check(lost(a) > 0 && lost(b) == 0, "A quien mira le quita " + lost(a) + " y al otro " + lost(b));
            r.look(b);
            had[0] = a.getHealth();
        });
        r.later(cfg().mauRayTicks.get() + 3, () -> {
            r.check(a.getHealth() == had[0] && lost(b) > 0, "No sigue a la mirada");
            had[1] = b.getHealth();
        });
        r.later(cfg().mauRayTicks.get() + 30, () -> {
            r.check(b.getHealth() == had[1], "Pasados los dos segundos sigue");
            r.done();
        });
    }

    /** Aparta a todos de donde cae y no rompe nada. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void grenade(GameTestHelper helper) {
        Room r = new Room(helper, NenType.EMITTER);
        Mob a = r.foe(EntityType.HUSK, -1, 4), b = r.foe(EntityType.HUSK, 1, 4);
        long solid = solid(r);
        r.look(r.at(0, 0, 4));
        r.goes("aura_grenade");
        double[] far = new double[2];
        helper.onEachTick(() -> {
            far[0] = Math.max(far[0], a.getDeltaMovement().horizontalDistance());
            far[1] = Math.max(far[1], b.getDeltaMovement().horizontalDistance());
        });
        r.later(60, () -> {
            r.check(far[0] > 0.5 && far[1] > 0.5, "No los aparta: " + far[0] + " y " + far[1]);
            r.check(lost(a) > 0 && lost(a) < 60, "Quita " + lost(a));
            r.check(solid(r) == solid, "Rompe el suelo");
            r.done();
        });
    }

    private static long solid(Room r) { return BlockPos.betweenClosedStream(r.pos(-3, -1, -1), r.pos(3, -1, 5)).filter(at -> !r.level.getBlockState(at).isAir()).count(); }

    /** Le corta la carga a quien la tenga, sea persona o creeper, y casi no hace daño. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void cutShot(GameTestHelper helper) {
        Room r = new Room(helper, NenType.EMITTER);
        Creeper creeper = r.foe(EntityType.CREEPER, -2, 4);
        creeper.setSwellDir(1);
        r.look(creeper);
        r.goes("cut_shot");
        r.check(creeper.getSwellDir() < 0 && lost(creeper) > 0, "No corta a un creeper que iba a estallar");
        ServerPlayer other = r.person(1.5, 4);
        CastAnim.beginCharge(other, Objects.requireNonNull(HatsuRegistry.get("nen_ball")));
        r.look(other);
        r.goes("cut_shot");
        r.check(CastAnim.charging(other).isEmpty(), "No le corta la carga a otra persona");
        r.done();
    }

    /** Se pega a lo que dé, enseña a quien pase cerca y hay tres como mucho. */
    @GameTest(template = FLOOR, batch = "maus_baliza", timeoutTicks = 200)
    public static void beacon(GameTestHelper helper) {
        Room r = new Room(helper, NenType.EMITTER);
        Mob foe = r.foe(EntityType.HUSK, 2, 5);
        for (int i = 0; i < 4; i++) {
            int x = i;
            r.later(1 + i * 8, () -> {
                r.look(r.at(x - 1.5, 0, 2));
                r.goes("beacon");
            });
            r.later(8 + i * 8, () -> r.check(EmitterMaus.beacons(r.p) == Math.min(x + 1, cfg().mauBeaconMost.get()), "Con " + (x + 1) + " lanzadas hay " + EmitterMaus.beacons(r.p)));
        }
        r.later(45, () -> {
            r.check(foe.hasEffect(MobEffects.GLOWING) && lost(foe) == 0, "No enseña a quien tiene cerca");
            r.p.disconnect();
            r.p.server.getPlayerList().remove(r.p);
        });
        r.later(50, () -> {
            r.check(EmitterMaus.beacons(r.p) == 0, "Se va quien las puso y siguen");
            r.mine.forEach(Entity::discard);
            helper.succeed();
        });
    }

    // ── Conjurador ────────────────────────────────────────────────────────────

    /** Cinco balas y se deshace; sin sitio donde ponerla, no sale; y a los doce segundos se va sola. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void pistol(GameTestHelper helper) {
        Room r = new Room(helper, NenType.CONJURER);
        Mob foe = r.foe(EntityType.HUSK, 0, 4);
        r.look(foe);
        r.goes("nen_pistol");
        r.check(r.p.getMainHandItem().is(ModItems.NEN_PISTOL.get()) && Lent.is(r.p.getMainHandItem()), "No la tiene en la mano");
        r.goes("nen_pistol");
        r.check(r.p.getInventory().countItem(ModItems.NEN_PISTOL.get()) == 1, "Tiene dos");
        int[] shots = {0};
        float[] had = {foe.getHealth()};
        helper.onEachTick(() -> {
            if (!r.p.getMainHandItem().is(ModItems.NEN_PISTOL.get()) || shots[0] >= 6) return;
            r.p.gameMode.useItem(r.p, r.level, r.p.getMainHandItem(), InteractionHand.MAIN_HAND);
            if (foe.getHealth() >= had[0]) return;
            had[0] = foe.getHealth();
            shots[0]++;
        });
        r.later(100, () -> {
            r.check(shots[0] == 5 && r.p.getInventory().countItem(ModItems.NEN_PISTOL.get()) == 0, "Ha dado " + shots[0] + " tiros y lleva " + r.p.getInventory().countItem(ModItems.NEN_PISTOL.get()));
            shots[0] = 6; // ya no dispara
            for (int i = 0; i < 36; i++) r.p.getInventory().setItem(i, new ItemStack(Items.STICK, 64));
            r.check(r.cast("nen_pistol") == Result.NO && r.cap.getHatsuCooldown(ActivateMauPacket.MAU_COOLDOWN_KEY) == 0, "Sin sitio, se gasta");
            r.p.getInventory().clearContent();
            r.goes("nen_pistol");
        });
        r.later(100 + cfg().mauPistolTicks.get() + 30, () -> {
            r.check(r.p.getInventory().countItem(ModItems.NEN_PISTOL.get()) == 0, "No se va sola");
            r.done();
        });
    }

    /** Dentro ni pega ni le pegan, y corta lo que estuviera haciendo. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void bell(GameTestHelper helper) {
        Room r = new Room(helper, NenType.CONJURER);
        Creeper foe = r.foe(EntityType.CREEPER, 0, 2);
        foe.setSwellDir(1);
        r.look(foe);
        r.goes("bell");
        r.check(foe.getSwellDir() < 0 && foe.hasEffect(ModEffects.BOUND), "No lo encierra");
        r.check(r.struckBy(foe, 10) == 0, "Desde dentro pega");
        foe.hurt(r.p.damageSources().playerAttack(r.p), 10);
        r.check(lost(foe) == 0, "Dentro le pegan");
        r.later(cfg().mauBellTicks.get() + 3, () -> {
            r.check(!foe.hasEffect(ModEffects.BOUND) && r.struckBy(foe, 10) > 0, "Pasado segundo y medio sigue encerrado");
            foe.invulnerableTime = 0;
            foe.hurt(r.p.damageSources().playerAttack(r.p), 10);
            r.check(lost(foe) > 0, "Fuera no le pegan");
            r.done();
        });
    }

    /** Espera en el suelo, clava a quien lo pisa y se gasta. Uno cada vez. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 200)
    public static void snare(GameTestHelper helper) {
        Room r = new Room(helper, NenType.CONJURER);
        Mob foe = r.foe(EntityType.HUSK, 2, 5);
        Vec3 first = r.at(-1, 0, 2), second = r.at(1, 0, 2);
        r.look(first);
        r.goes("snare");
        r.later(10, () -> {
            r.look(second);
            r.goes("snare");
        });
        r.later(22, () -> foe.setPos(first));
        r.later(25, () -> {
            r.check(!foe.hasEffect(ModEffects.BOUND) && ConjurerMaus.hasSnare(r.p), "El primero sigue puesto");
            foe.setPos(second);
        });
        r.later(28, () -> {
            r.check(within(lasts(foe, ModEffects.BOUND), cfg().mauSnareHold.get()) && lasts(foe, ModEffects.BOUND) > cfg().mauSnareHold.get() / 2, "Lo clava " + lasts(foe, ModEffects.BOUND) + " ticks");
            r.check(!ConjurerMaus.hasSnare(r.p) && lost(foe) == 0, "No se gasta, o hace daño");
            r.done();
        });
    }

    /** Al saltar sale un escalón donde caes, aguanta mientras lo pisas y se cae al dejarlo. Hasta cinco. */
    @GameTest(template = FLOOR, batch = BATCH, skyAccess = true, timeoutTicks = 300)
    public static void footholds(GameTestHelper helper) {
        Room r = new Room(helper, NenType.CONJURER);
        r.goes("footholds");
        double[] up = {0};
        int[] jumps = {0}, steps = {0}, rested = {0};
        helper.onEachTick(() -> {
            if (jumps[0] > cfg().mauStepsMost.get() + 1) return;
            if (!r.p.onGround()) { // como cae cualquiera, chocando con lo que haya debajo
                Vec3 want = new Vec3(0, up[0], 0), real = Entity.collideBoundingBox(r.p, want, r.p.getBoundingBox(), r.level, List.of());
                r.p.setPos(r.p.position().add(real));
                boolean lands = up[0] < 0 && real.y > want.y;
                up[0] = lands ? 0 : (up[0] - 0.08) * 0.98;
                r.p.setOnGround(lands);
                rested[0] = 0;
                return;
            }
            if (++rested[0] < 4) return;
            if (r.p.getY() > r.home.y + 0.9) { // ha caído en uno: se baja de él por un lado
                steps[0]++;
                r.check(Math.abs(r.p.getY() - r.home.y - 1) < 0.01 && r.lent() >= 1, "Está a " + (r.p.getY() - r.home.y) + " con " + r.lent() + " escalones");
                r.p.setPos(r.at(steps[0] % 2 == 0 ? 0 : 2, 0, 0));
                rested[0] = 0;
                return;
            }
            r.check(r.lent() == 0, "Deja atrás " + r.lent() + " escalones");
            if (++jumps[0] > cfg().mauStepsMost.get() + 1) return;
            up[0] = 0.42;
            r.p.setOnGround(false);
        });
        r.later(250, () -> {
            r.check(steps[0] == cfg().mauStepsMost.get(), "Salen " + steps[0] + " en " + jumps[0] + " saltos");
            r.check(r.lent() == 0, "Quedan " + r.lent());
            r.done();
        });
    }

    // ── Manipulador ───────────────────────────────────────────────────────────

    /** Lo sube, y al bajar la mano sale hacia donde mirabas. */
    @GameTest(template = FLOOR, batch = BATCH, skyAccess = true, timeoutTicks = 150)
    public static void marionette(GameTestHelper helper) {
        Room r = new Room(helper, NenType.MANIPULATOR);
        Mob foe = r.loose(r.foe(EntityType.HUSK, 0, 2));
        double[] top = {0, 0};
        r.later(5, () -> {
            r.look(foe);
            r.goes("marionette");
            r.look(r.at(3, 1, 0)); // aunque luego mire a otro lado
        });
        helper.onEachTick(() -> {
            top[0] = Math.max(top[0], foe.getY() - r.home.y);
            top[1] = Math.max(top[1], foe.getDeltaMovement().z);
        });
        r.later(5 + cfg().mauPuppetTicks.get() - 3, () -> r.check(lost(foe) == 0 && top[0] > 1, "Sube " + top[0] + " y antes de soltarlo le quita " + lost(foe)));
        r.later(5 + cfg().mauPuppetTicks.get() + 5, () -> {
            r.check(lost(foe) > 0, "No le hace daño");
            r.check(top[1] > 0.8, "No lo lanza hacia donde miraba: " + top[1]);
            r.done();
        });
    }

    /** El siguiente golpe se va al de al lado o al aire, y solo el siguiente. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void needle(GameTestHelper helper) {
        Room r = new Room(helper, NenType.MANIPULATOR);
        Mob foe = r.foe(EntityType.HUSK, 0, 2);
        r.look(foe);
        r.goes("stray_needle");
        r.check(r.struckBy(foe, 10) == 0, "Le da igual");
        r.check(r.struckBy(foe, 10) > 0, "El segundo también se desvía");
        Mob beside = r.foe(EntityType.HUSK, 1.5, 2);
        r.goes("stray_needle");
        r.check(r.struckBy(foe, 10) == 0 && lost(beside) > 0, "Teniendo a alguien al lado, no le da");
        r.goes("stray_needle");
        r.later(cfg().mauNeedleTicks.get() + 3, () -> {
            r.check(r.struckBy(foe, 10) > 0, "Pasados los cuatro segundos sigue clavada");
            r.done();
        });
    }

    /** La flecha vuelve a quien la tiró. Lo de los tuyos, no lo para. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void strings(GameTestHelper helper) {
        Room r = new Room(helper, NenType.MANIPULATOR);
        Mob foe = r.foe(EntityType.HUSK, 0, 5);
        float[] had = {r.p.getHealth()};
        r.goes("catch_strings");
        Arrow arrow = arrow(r, foe);
        r.later(15, () -> {
            r.check(r.p.getHealth() >= had[0], "La flecha llega");
            r.check(arrow.getOwner() == r.p && lost(foe) > 0, "No se la devuelve: " + arrow.getOwner() + ", le quita " + lost(foe));
        });
        r.later(cfg().mauThreadTicks.get() + 5, () -> {
            r.p.invulnerableTime = 0;
            had[0] = r.p.getHealth();
            arrow(r, foe);
        });
        r.later(cfg().mauThreadTicks.get() + 20, () -> {
            r.check(r.p.getHealth() < had[0], "Pasado segundo y medio las sigue parando");
            r.done();
        });
    }

    private static Arrow arrow(Room r, Mob by) {
        Vec3 from = by.position().add(0, 1.4, -0.8), to = r.p.position().add(0, 1.2, 0).subtract(from).normalize();
        Arrow arrow = new Arrow(r.level, from.x, from.y, from.z, new ItemStack(Items.ARROW), null);
        arrow.setOwner(by);
        arrow.shoot(to.x, to.y, to.z, 1.0F, 0);
        r.level.addFreshEntity(arrow);
        r.mine.addFirst(arrow);
        return arrow;
    }

    /** Tira de una palanca, trae lo del suelo y cambia un bloque de sitio. Ni cofres ni lo que alguien proteja. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 200)
    public static void longHand(GameTestHelper helper) {
        Room r = new Room(helper, NenType.MANIPULATOR);
        BlockPos lever = r.pos(-2, 0, 4), dirt = r.pos(2, 0, 4), chest = r.pos(0, 0, 4), goal = r.pos(1, 0, 2);
        r.level.setBlockAndUpdate(lever, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.FLOOR));
        r.level.setBlockAndUpdate(dirt, Blocks.DIRT.defaultBlockState());
        r.level.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
        r.look(Vec3.atBottomCenterOf(lever).add(0, 0.2, 0));
        r.goes("long_hand");
        r.check(r.level.getBlockState(lever).getValue(LeverBlock.POWERED), "No tira de la palanca");
        r.look(Vec3.atCenterOf(chest));
        r.check(r.cast("long_hand") == Result.NO && !LongHand.isHolding(r.p), "Se lleva un cofre");

        r.look(Vec3.atCenterOf(dirt));
        r.check(r.cast("long_hand") == Result.HALF && LongHand.isHolding(r.p) && r.cap.getHatsuCooldown(ActivateMauPacket.MAU_COOLDOWN_KEY) == 0, "No coge la tierra, o atarla ya cuesta");
        r.check(r.level.getBlockState(dirt).is(Blocks.DIRT), "La quita antes de saber dónde va");
        r.look(Vec3.atBottomCenterOf(goal));
        // Donde alguien protege sus bloques, no.
        Consumer<BlockEvent.BreakEvent> mine = e -> { if (e.getPos().equals(dirt)) e.setCanceled(true); };
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, BlockEvent.BreakEvent.class, mine);
        Result kept = r.cast("long_hand");
        NeoForge.EVENT_BUS.unregister(mine);
        r.check(kept == Result.NO && r.level.getBlockState(dirt).is(Blocks.DIRT) && r.level.getBlockState(goal).isAir(), "Mueve un bloque protegido");
        r.look(Vec3.atCenterOf(dirt));
        r.cast("long_hand");
        r.look(Vec3.atBottomCenterOf(goal));
        r.goes("long_hand");
        r.check(r.level.getBlockState(goal).is(Blocks.DIRT) && r.level.getBlockState(dirt).isAir() && !LongHand.isHolding(r.p), "No lo cambia de sitio");
        r.check(r.p.getInventory().countItem(Items.DIRT) == 0 && !LongHand.isMoving(), "Le da el bloque");

        ItemEntity gem = new ItemEntity(r.level, r.home.x - 1, r.home.y, r.home.z + 3, new ItemStack(Items.DIAMOND));
        gem.setNoPickUpDelay();
        gem.setDeltaMovement(Vec3.ZERO);
        r.level.addFreshEntity(gem);
        r.mine.add(gem);
        r.look(gem.position());
        r.goes("long_hand");
        r.later(40, () -> {
            r.check(r.p.getInventory().countItem(Items.DIAMOND) == 1, "No trae lo que hay en el suelo");
            for (BlockPos at : List.of(lever, chest, goal)) r.level.removeBlock(at, false);
            r.done();
        });
    }

    // ── Especialista ──────────────────────────────────────────────────────────

    /** Sale la ofensiva de quien te pegó con Nen; si no te ha pegado nadie, la de cualquiera. Siempre sale una. */
    @GameTest(template = FLOOR, batch = BATCH)
    public static void borrowedHand(GameTestHelper helper) {
        Room r = new Room(helper, NenType.SPECIALIST);
        Mob foe = r.foe(EntityType.HUSK, 0, 4);
        r.look(foe);
        ServerPlayer other = r.person(2, 1);
        INenCapability his = NenCapabilityProvider.get(other);
        his.setNenType(NenType.CONJURER);
        r.check(SpecialistMaus.lastType(r.p) == null, "Ya se acuerda de alguien");
        r.struckBy(other, 8);
        r.check(SpecialistMaus.lastType(r.p) == NenType.CONJURER, "No se queda con quien le ha pegado: " + SpecialistMaus.lastType(r.p));
        r.goes("borrowed_hand");
        r.check(r.p.getMainHandItem().is(ModItems.NEN_PISTOL.get()), "No le sale la pistola del Conjurador");
        r.check(r.cap.getHatsuCooldown(ActivateMauPacket.MAU_COOLDOWN_KEY) == MauRole.OFFENSE.rest(), "No cuesta lo que una ofensiva");
        r.p.getInventory().clearContent();
        his.setNenType(NenType.SPECIALIST);
        r.struckBy(other, 8);
        r.check(SpecialistMaus.lastType(r.p) == NenType.CONJURER, "Otro Especialista cuenta");
        his.setNenType(NenType.MANIPULATOR);
        r.struckBy(other, 8);
        r.goes("borrowed_hand");
        r.check(foe.hasEffect(ModEffects.BOUND), "No le sale la Marioneta");
        // Al azar, sin nadie delante: la Marioneta no tendría a quién, y tiene que salir otra.
        ServerPlayer fresh = r.person(-2, 0);
        INenCapability cap = NenCapabilityProvider.get(fresh);
        fresh.lookAt(EntityAnchorArgument.Anchor.EYES, fresh.getEyePosition().add(0, 10, 0));
        for (int i = 0; i < 30; i++) {
            cap.getHatsuCooldowns().clear();
            cap.setCurrentAura(cap.getMaxAura());
            fresh.getInventory().clearContent();
            r.check(ActivateMauPacket.fire(fresh, MauRegistry.byId("borrowed_hand"), false) == Result.DONE, "A la " + i + " no le sale ninguna");
        }
        r.done();
    }

    /** Frena y ciega a quien esté dentro y cura por cada uno. Se queda donde se abre. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 260)
    public static void dominion(GameTestHelper helper) {
        Room r = new Room(helper, NenType.SPECIALIST);
        Mob a = r.foe(EntityType.HUSK, 1, 3), b = r.foe(EntityType.HUSK, -1, 3);
        r.goes("dominion");
        r.p.setHealth(4);
        r.later(15, () -> {
            for (Mob e : List.of(a, b)) r.check(e.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && e.hasEffect(MobEffects.BLINDNESS) && lost(e) == 0, "No les pesa: " + e.getActiveEffects());
        });
        r.later(cfg().mauDominionTicks.get() + 3, () -> {
            double due = 2 * cfg().mauDominionHeal.get() * cfg().mauDominionTicks.get() / 20, got = r.p.getHealth() - 4;
            r.check(got > due * 0.8 && got < due * 1.4, "Por dos enemigos cura " + got + " y no " + due);
        });
        r.later(cfg().mauDominionTicks.get() + 40, () -> {
            r.check(a.getActiveEffects().isEmpty(), "Pasados los seis segundos sigue: " + a.getActiveEffects());
            r.done();
        });
    }

    /** El ojo enseña lo que ve, y vuelve si te pegan, si te mueves o si repites. */
    @GameTest(template = FLOOR, batch = "maus_ojo", timeoutTicks = 260)
    public static void looseEye(GameTestHelper helper) {
        Room r = new Room(helper, NenType.SPECIALIST);
        Mob foe = r.foe(EntityType.HUSK, 2.5, 3);
        // Una pared que tapa al enemigo desde el cuerpo, pero no desde el fondo.
        for (int x = 1; x <= 3; x++) for (int y = 0; y < 3; y++) r.level.setBlockAndUpdate(r.pos(x, y, 1), Blocks.STONE.defaultBlockState());
        r.look(r.at(0, 1.62, 5));
        r.goes("loose_eye");
        List<LooseEyePacket> told = MissionTests.sent(r.p, LooseEyePacket.class);
        r.check(LooseEye.isOut(r.p) && told.size() == 1 && told.getFirst().ticks() == cfg().mauEyeTicks.get() && told.getFirst().at().distanceTo(r.p.getEyePosition()) > 2, "El ojo no sale, o no se le dice a la pantalla");
        r.later(5, () -> {
            r.check(foe.hasEffect(MobEffects.GLOWING) && !r.p.hasLineOfSight(foe), "No enseña lo que ve el ojo");
            r.struckBy(foe, 8);
            r.check(!LooseEye.isOut(r.p) && MissionTests.sent(r.p, LooseEyePacket.class).getLast().equals(LooseEyePacket.BACK), "Le pegan y sigue fuera");
            r.goes("loose_eye");
            r.check(r.cast("loose_eye") == Result.HALF && !LooseEye.isOut(r.p), "Repetir no lo trae de vuelta");
            r.goes("loose_eye");
            r.p.setPos(r.at(0, 0, 3));
        });
        r.later(10, () -> {
            r.check(!LooseEye.isOut(r.p), "El cuerpo se va y el ojo sigue fuera");
            r.p.setPos(r.home);
            r.look(r.at(0, 1.62, 5));
            r.goes("loose_eye");
        });
        r.later(15 + cfg().mauEyeTicks.get(), () -> {
            r.check(!LooseEye.isOut(r.p), "Pasados los seis segundos sigue fuera");
            r.goes("loose_eye");
            r.p.disconnect();
            r.p.server.getPlayerList().remove(r.p);
        });
        r.later(20 + cfg().mauEyeTicks.get(), () -> {
            r.check(!LooseEye.isOut(r.p), "Se va de la partida y el ojo sigue");
            r.mine.forEach(Entity::discard);
            helper.succeed();
        });
    }

    /** Vuelve a donde la dejó, no si está tapada, y se rompe de lejos. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 100)
    public static void returnMark(GameTestHelper helper) {
        Room r = new Room(helper, NenType.SPECIALIST);
        r.goes("return_mark");
        r.check(SpecialistMaus.hasMark(r.p), "No deja marca");
        r.p.setPos(r.at(2, 0, 4));
        r.level.setBlockAndUpdate(r.pos(0, 1, 0), Blocks.STONE.defaultBlockState());
        r.check(r.cast("return_mark") == Result.NO && SpecialistMaus.hasMark(r.p), "Vuelve a meterse en una piedra, o pierde la marca");
        r.level.removeBlock(r.pos(0, 1, 0), false);
        r.goes("return_mark");
        r.check(r.p.position().distanceTo(r.home) < 0.1 && !SpecialistMaus.hasMark(r.p), "Vuelve a " + r.p.position().subtract(r.home));
        r.goes("return_mark");
        r.later(3, () -> {
            r.check(SpecialistMaus.hasMark(r.p), "No se puede dejar otra");
            r.p.setPos(r.at(0, cfg().mauMarkRange.get() + 5, 0));
        });
        r.later(6, () -> {
            r.check(!SpecialistMaus.hasMark(r.p), "De lejos no se rompe");
            r.done();
        });
    }
}
