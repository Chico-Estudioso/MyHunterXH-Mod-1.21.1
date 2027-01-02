package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.race.Flesh;
import com.myhunterxh.race.FleshItem;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.Trait;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** Las razas: que lo mejor y lo peor de cada una pase de verdad, que ninguna pegue más que otra y que nadie se quede sin poder comer o curarse. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RaceTests {

    private static final String FLOOR = "test_floor";
    private static final long NOON = 6_000, FULL_MOON = 18_000, NEXT_NIGHT = 42_000;

    private RaceTests() {}

    private static ServerPlayer player(GameTestHelper helper, Race race) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        MockPlayers.ready(p);
        p.setGameMode(GameType.SURVIVAL);
        // Alto y a cielo abierto: así le da el sol sin que importe lo que haya alrededor.
        p.moveTo(helper.absoluteVec(new net.minecraft.world.phys.Vec3(2, 60, 2)));
        Races.become(p, race, HunterClan.NONE);
        return p;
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

    private static boolean near(double a, double b) { return Math.abs(a - b) < 0.01; }

    /** Elegir raza no toca nada de lo que se usa para pelear. Con el Nen abierto y entrenando, lo mide {@link GiftTests#whatTheRaceGivesHitsNoHarder}. */
    @GameTest(template = FLOOR)
    public static void noRaceHitsHarder(GameTestHelper helper) {
        // Siempre con la misma luna: a un hombre lobo le cambia lo que corre.
        at(helper.getLevel(), NOON, () -> noRaceHitsHarderToday(helper));
        helper.succeed();
    }

    private static void noRaceHitsHarderToday(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA);
        List<Holder<Attribute>> fight = List.of(Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED, Attributes.ATTACK_KNOCKBACK, Attributes.MAX_HEALTH, Attributes.ARMOR,
                Attributes.ARMOR_TOUGHNESS, Attributes.KNOCKBACK_RESISTANCE);
        List<Double> human = fight.stream().map(p::getAttributeValue).toList();
        double walk = p.getAttributeValue(Attributes.MOVEMENT_SPEED), swim = p.getAttributeValue(NeoForgeMod.SWIM_SPEED);
        for (Race race : Race.values()) {
            Races.become(p, race, HunterClan.NONE);
            if (!fight.stream().map(p::getAttributeValue).toList().equals(human)) helper.fail(race.id + " cambia algo de pelear");
            double stride = p.getAttributeValue(Attributes.MOVEMENT_SPEED) / walk, stroke = p.getAttributeValue(NeoForgeMod.SWIM_SPEED) / swim;
            if (!near(stride, race == Race.LOBO ? 1 + NenConfig.COMMON.raceStride.get() : 1)) helper.fail(race.id + " corre ×" + stride);
            if (!near(stroke, race == Race.AGUA ? 1 + NenConfig.COMMON.raceSwim.get() : 1)) helper.fail(race.id + " nada ×" + stroke);
            if (race.traits().stream().noneMatch(t -> t.good)) helper.fail(race.id + " no tiene nada bueno");
            if (race != Race.HUMANA && race.traits().stream().allMatch(t -> t.good)) helper.fail(race.id + " no tiene nada malo");
        }
        for (Trait t : Trait.values()) if (!t.race.traits().contains(t)) helper.fail(t + " no sale en su raza");
    }

    /** El linaje es de las personas; la raza es para siempre, y las partidas de antes siguen siendo humanas. */
    @GameTest(template = FLOOR)
    public static void raceIsForLife(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA);
        INenCapability cap = NenCapabilityProvider.get(p);
        HunterClan clan = HunterClan.values()[1];
        Races.become(p, Race.HUMANA, clan);
        if (cap.getHunterClan() != clan) helper.fail("Una persona se queda sin linaje");
        Races.become(p, Race.VAMPIRO, clan);
        if (cap.getHunterClan() != HunterClan.NONE) helper.fail("Un vampiro tiene linaje humano");

        var registries = helper.getLevel().registryAccess();
        NenCapability before = new NenCapability();
        before.race().setRace(Race.CANIBAL);
        before.race().setEyeOffset(-1);
        RaceState seen = new RaceState();
        seen.load(before.race().look());
        if (seen.eyeOffset() != -1) helper.fail("No se ve la altura de los ojos");
        seen.load(new CompoundTag());
        if (seen.eyeOffset() != 0) helper.fail("Una skin sin ajuste debería usar la quinta fila");
        seen.setEyeOffset(99);
        if (seen.eyeOffset() != 1) helper.fail("Se puede sacar el ojo de la cara");
        before.race().taste("minecraft:zombie");
        CompoundTag saved = before.serializeNBT(registries);
        NenCapability after = new NenCapability();
        after.deserializeNBT(registries, Rebirth.reborn(saved, Rebirth.survivor(before, ""), 0.5, registries));
        if (!after.race().is(Race.CANIBAL) || !after.race().tasted().contains("minecraft:zombie")) helper.fail("Al renacer se pierde la raza");
        NenCapability copy = new NenCapability();
        copy.copyFrom(before);
        if (copy.race().eyeOffset() != -1 || after.race().eyeOffset() != -1) helper.fail("Al morir o renacer se pierde la altura de los ojos");
        if (!copy.race().is(Race.CANIBAL) || copy.race().tasted().size() != 1) helper.fail("Al morir se pierde la raza");
        saved.remove("race");
        after.deserializeNBT(registries, saved);
        if (!after.race().is(Race.HUMANA) || !after.race().tasted().isEmpty()) helper.fail("Una partida de antes no es humana");
        if (Race.byId("lo que sea") != Race.HUMANA) helper.fail("Una raza que no existe no es humana");
        helper.succeed();
    }

    /** El sol apaga a un vampiro sin quitarle vida, y de noche sus golpes lo curan una vez por segundo. */
    @GameTest(template = FLOOR)
    public static void sunAndThirst(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, Race.VAMPIRO);
        INenCapability cap = NenCapabilityProvider.get(p);
        float sip = (float) (p.getMaxHealth() * NenConfig.COMMON.raceSip.get());
        at(level, NOON, () -> {
            if (!Races.isInSun(p)) helper.fail("A mediodía y a cielo abierto no le da el sol");
            if (Races.healsAlone(p) || !near(Races.auraFactor(p, cap), NenConfig.COMMON.raceSunAura.get())) helper.fail("El sol no lo apaga");
            p.setHealth(10);
            strike(helper, p);
            if (p.getHealth() != 10) helper.fail("Se cura al sol: " + p.getHealth());
        });
        at(level, FULL_MOON, () -> {
            if (Races.isInSun(p) || !Races.healsAlone(p) || Races.auraFactor(p, cap) != 1) helper.fail("De noche sigue apagado");
            p.setHealth(10);
            strike(helper, p);
            strike(helper, p);
            if (!near(p.getHealth(), 10 + sip)) helper.fail("Dos golpes seguidos de noche lo dejan en " + p.getHealth() + ", y tocaba " + (10 + sip));
            Races.become(p, Race.HUMANA, HunterClan.NONE);
            strike(helper, p);
            if (!near(p.getHealth(), 10 + sip)) helper.fail("Una persona se cura pegando");
        });
        helper.succeed();
    }

    private static void strike(GameTestHelper helper, ServerPlayer p) {
        Zombie foe = EntityType.ZOMBIE.create(helper.getLevel());
        foe.moveTo(p.position());
        foe.hurt(p.damageSources().playerAttack(p), 2);
    }

    /** Con luna llena, un hombre lobo no se esconde. Cualquier otra noche, y cualquier otra raza, sí. */
    @GameTest(template = FLOOR)
    public static void fullMoon(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer p = player(helper, Race.LOBO);
        INenCapability cap = NenCapabilityProvider.get(p);
        at(level, FULL_MOON, () -> {
            if (!Races.isFullMoon(level) || Races.nightsToFullMoon(level) != 0) helper.fail("La primera noche no hay luna llena");
            if (!Races.cannotHide(p, cap)) helper.fail("Con luna llena se esconde");
            Races.become(p, Race.HUMANA, HunterClan.NONE);
            if (Races.cannotHide(p, cap)) helper.fail("La luna afecta a una persona");
            Races.become(p, Race.LOBO, HunterClan.NONE);
        });
        at(level, NEXT_NIGHT, () -> {
            if (Races.cannotHide(p, cap) || Races.nightsToFullMoon(level) != 7) helper.fail("La noche siguiente sigue sin poder esconderse");
        });
        at(level, NOON, () -> { if (Races.cannotHide(p, cap)) helper.fail("De día no puede esconderse"); });
        helper.succeed();
    }

    private static int eat(ServerPlayer p, Item food) {
        p.getFoodData().setFoodLevel(5);
        ItemStack stack = new ItemStack(food);
        p.eat(p.level(), stack, stack.get(DataComponents.FOOD));
        return p.getFoodData().getFoodLevel() - 5;
    }

    /** Lo que alimenta cada cosa a cada cual. A nadie deja de alimentarle del todo, y un remedio lo es para cualquiera. */
    @GameTest(template = FLOOR)
    public static void everyoneCanEat(GameTestHelper helper) {
        for (Race race : Race.values()) {
            ServerPlayer p = player(helper, race);
            int bread = eat(p, Items.BREAD), beef = eat(p, Items.COOKED_BEEF), berries = eat(p, Items.SWEET_BERRIES), apple = eat(p, Items.GOLDEN_APPLE);
            int wantBread = race == Race.LOBO ? 3 : race == Race.CANIBAL ? 1 : 5, wantBeef = race == Race.CANIBAL ? 2 : 8;
            if (bread != wantBread || beef != wantBeef) helper.fail(race.id + ": el pan alimenta " + bread + " y el filete " + beef);
            if (berries < 1) helper.fail(race.id + ": hay comida que no alimenta nada");
            if (apple != 4) helper.fail(race.id + ": la manzana dorada alimenta " + apple);
            if (p.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) != (race == Race.CANIBAL)) helper.fail(race.id + ": la comida normal le sienta como no debe");
            FoodProperties rotten = Races.meal(p, new ItemStack(Items.ROTTEN_FLESH), Items.ROTTEN_FLESH.components().get(DataComponents.FOOD));
            if (rotten.effects().isEmpty() != (race == Race.CANIBAL)) helper.fail(race.id + ": la carne podrida le sienta como no debe");
        }
        helper.succeed();
    }

    /** Un autómata ni se envenena ni se cura solo, las pociones le hacen la mitad, y con hierro se repara. */
    @GameTest(template = FLOOR)
    public static void automatonsNeedRepairs(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.AUTOMATA), human = player(helper, Race.HUMANA);
        if (p.addEffect(new MobEffectInstance(MobEffects.POISON, 100)) || p.hasEffect(MobEffects.POISON)) helper.fail("El veneno le hace algo");
        if (!human.addEffect(new MobEffectInstance(MobEffects.POISON, 100))) helper.fail("El veneno ya no le hace nada a nadie");
        if (healedBy(p, () -> full(p)) != 0) helper.fail("Se cura solo con el estómago lleno");
        if (healedBy(human, () -> full(human)) <= 0) helper.fail("A una persona ya no le vuelve la vida sola");
        for (ServerPlayer who : List.of(p, human)) {
            float share = who == p ? NenConfig.COMMON.racePotions.get().floatValue() : 1;
            float sudden = healedBy(who, () -> MobEffects.HEAL.value().applyInstantenousEffect(null, null, who, 0, 1.0));
            float slow = healedBy(who, () -> MobEffects.REGENERATION.value().applyEffectTick(who, 0));
            if (!near(sudden, 4 * share) || !near(slow, share)) helper.fail("Las pociones curan " + sudden + " de golpe y " + slow + " poco a poco, por " + share);
        }
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_INGOT, 3));
        float repaired = healedBy(p, () -> {
            p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND);
            p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND);
        });
        if (!near(repaired, p.getMaxHealth() * NenConfig.COMMON.raceRepairIron.get()) || p.getMainHandItem().getCount() != 2) {
            helper.fail("Dos usos seguidos de hierro reparan " + repaired + " y dejan " + p.getMainHandItem().getCount() + " de 3 lingotes");
        }
        human.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_INGOT, 3));
        if (healedBy(human, () -> human.gameMode.useItem(human, human.level(), human.getMainHandItem(), InteractionHand.MAIN_HAND)) != 0) helper.fail("El hierro cura a una persona");
        helper.succeed();
    }

    private static float healedBy(ServerPlayer p, Runnable what) {
        p.setHealth(10);
        what.run();
        return p.getHealth() - 10;
    }

    /** Medio minuto con el estómago lleno, sin que pase nada más. */
    private static void full(ServerPlayer p) {
        FoodData food = p.getFoodData();
        for (int i = 0; i < 30; i++) {
            food.setFoodLevel(20);
            food.setSaturation(5);
            food.tick(p);
        }
    }

    /** Bajo el agua respiran las dos razas que dicen que respiran, y mojarse ayuda solo a una. */
    @GameTest(template = FLOOR)
    public static void breathing(GameTestHelper helper) {
        for (Race race : Race.values()) {
            ServerPlayer p = player(helper, race);
            boolean breathes = NeoForge.EVENT_BUS.post(new LivingBreatheEvent(p, false, 1, 4)).canBreathe();
            if (breathes != (race == Race.AGUA || race == Race.AUTOMATA)) helper.fail(race.id + (breathes ? " respira" : " no respira") + " bajo el agua");
        }
        ServerPlayer p = player(helper, Race.AGUA);
        INenCapability cap = NenCapabilityProvider.get(p);
        RaceState state = cap.race();
        if (Races.auraFactor(p, cap) != 1) helper.fail("Seco, y sin estar en un sitio seco, le cambia el aura: " + Races.auraFactor(p, cap));
        state.setWet(RaceState.SOAKED);
        if (!near(Races.auraFactor(p, cap), NenConfig.COMMON.raceWetAura.get())) helper.fail("Mojado no recupera antes");
        helper.succeed();
    }

    /** De quién sale carne, de quién no, y quién se la puede comer. */
    @GameTest(template = FLOOR)
    public static void cannibalsLiveOffTheBeaten(GameTestHelper helper) {
        for (String id : Flesh.all().keySet()) if (!BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(id))) helper.fail("No existe la criatura " + id);
        for (Flesh f : Flesh.values()) if (!Flesh.all().containsValue(f)) helper.fail("Nadie da " + f);
        ServerLevel level = helper.getLevel();
        LivingEntity zombie = EntityType.ZOMBIE.create(level), cow = EntityType.COW.create(level), villager = EntityType.VILLAGER.create(level), netero = ModEntities.NETERO.get().create(level);
        if (Flesh.of(zombie) != Flesh.MONSTER || Flesh.of(villager) != Flesh.PERSON || Flesh.of(cow) != null || Flesh.of(netero) != null) {
            helper.fail("Zombi " + Flesh.of(zombie) + ", aldeano " + Flesh.of(villager) + ", vaca " + Flesh.of(cow) + ", Netero " + Flesh.of(netero));
        }
        ServerPlayer p = player(helper, Race.CANIBAL);
        int mine = beat(p, 25);
        if (mine < 5 || mine > 24) helper.fail("De 25 zombis salen " + mine + " trozos");
        Races.become(p, Race.HUMANA, HunterClan.NONE);
        if (beat(p, 10) != 0) helper.fail("A una persona también le cae carne");

        ItemStack piece = Flesh.NEN.piece(EntityType.VILLAGER, Grade.B);
        p.getFoodData().setFoodLevel(5);
        if (piece.use(level, p, InteractionHand.MAIN_HAND).getResult().consumesAction()) helper.fail("Una persona se la puede comer");
        Races.become(p, Race.CANIBAL, HunterClan.NONE);
        p.setItemInHand(InteractionHand.MAIN_HAND, piece);
        if (!piece.use(level, p, InteractionHand.MAIN_HAND).getResult().consumesAction()) helper.fail("Un caníbal no se la puede comer");
        float healed = healedBy(p, () -> piece.finishUsingItem(level, p));
        if (!near(healed, p.getMaxHealth() * NenConfig.COMMON.raceFleshNen.get()) || p.getFoodData().getFoodLevel() != 14) {
            helper.fail("Comérsela cura " + healed + " y deja el hambre en " + p.getFoodData().getFoodLevel());
        }
        if (!NenCapabilityProvider.get(p).race().tasted().equals(java.util.Set.of("minecraft:villager"))) helper.fail("No se apunta lo que ha probado");
        helper.succeed();
    }

    /** Cuánta carne sueltan esos zombis al vencerlos. */
    private static int beat(ServerPlayer p, int many) {
        for (int i = 0; i < many; i++) {
            Zombie foe = EntityType.ZOMBIE.create(p.level());
            foe.moveTo(p.position());
            foe.hurt(p.damageSources().playerAttack(p), 1000);
        }
        int found = 0;
        for (ItemEntity e : p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(3))) {
            if (e.getItem().getItem() instanceof FleshItem) {
                if (!e.getItem().is(ModItems.FLESH_MONSTER.get()) || !FleshItem.from(e.getItem()).equals("minecraft:zombie")) return -1;
                found += e.getItem().getCount();
            }
            e.discard();
        }
        return found;
    }
}
