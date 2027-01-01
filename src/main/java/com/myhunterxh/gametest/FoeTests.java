package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.BalanceUpdate;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.mission.Missions;
import com.myhunterxh.nen.HunterAttribute;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenTier;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.RivalSheet;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.nen.system.HunterAttributes;
import com.myhunterxh.nen.system.NenAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.system.NenXp;
import com.myhunterxh.nen.system.RivalSheets;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.phone.Bestiary;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/** Pruebas de los enemigos corrientes, que crecen con el jugador, y de que la experiencia no se pueda exprimir. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FoeTests {

    private static final String FLOOR = "test_floor";
    private static final Item[] IRON = {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS, Items.IRON_SWORD};
    private static final Item[] DIAMOND = {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS, Items.DIAMOND_SWORD};
    private static final Item[] NETHERITE = {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, Items.NETHERITE_SWORD};
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};

    private FoeTests() {}

    static ServerPlayer player(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true); // en Fácil quitarían la mitad
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        p.setPos(helper.absoluteVec(new Vec3(3.5, 2, 3.5)));
        p.setGameMode(GameType.SURVIVAL);
        MockPlayers.ready(p);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.ENHANCER);
        return p;
    }

    /** Como iría de verdad a ese nivel: equipo, atributos y en Ten. */
    static void at(ServerPlayer p, int level) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Item[] gear = level >= 62 ? NETHERITE : level >= 23 ? DIAMOND : IRON;
        for (int i = 0; i < gear.length; i++) p.setItemSlot(SLOTS[i], new ItemStack(gear[i]));
        p.doTick(); // para que cuente lo que lleva puesto
        cap.setHunterXP(NenProgression.xpForLevel(level));
        int attribute = Math.min(85, level);
        int trained = Math.min(attribute, NenConfig.COMMON.attrTrainedMax.get());
        for (HunterAttribute a : HunterAttribute.values()) {
            cap.setAttributeEffort(a, HunterAttributes.effortFor(trained));
            cap.setAttributePoints(a, attribute - trained);
        }
        NenProgression.recalculate(cap);
        cap.setCurrentAura(cap.getMaxAura());
        cap.setNenActivated(true);
        Stances.enter(p, cap, NenTechnique.TEN);
        // En el juego se recalculan cada medio segundo: sin esto se mediría con las del nivel anterior.
        NenAttributes.update(p, cap);
        HunterAttributes.apply(p, cap);
        p.setHealth(p.getMaxHealth());
    }

    /** Como el que sale suelto por el mundo. */
    private static WorldNpcEntity spawn(GameTestHelper helper, EntityType<? extends WorldNpcEntity> type) { return spawn(helper, type, MobSpawnType.COMMAND); }

    private static WorldNpcEntity spawn(GameTestHelper helper, EntityType<? extends WorldNpcEntity> type, MobSpawnType how) {
        WorldNpcEntity foe = type.spawn(helper.getLevel(), helper.absolutePos(new BlockPos(5, 2, 5)), how);
        if (foe == null) throw new IllegalStateException("No aparece " + type);
        foe.setNoAi(true);
        return foe;
    }

    private static void bye(GameTestHelper helper, ServerPlayer p) {
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Los espadazos enteros que aguanta, sin contar lo que pesa un arma ({@code Weight}): es una medida de su vida, no de lo que dura la pelea. */
    private static int blows(ServerPlayer p, WorldNpcEntity foe) {
        for (int n = 1; n <= 60; n++) {
            foe.invulnerableTime = 0;
            foe.hurt(p.damageSources().playerAttack(p), (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE));
            if (!foe.isAlive()) return n;
        }
        return 99;
    }

    /** Parte de la vida del jugador que quita uno de sus golpes. */
    private static double bite(ServerPlayer p, WorldNpcEntity foe) {
        p.setHealth(p.getMaxHealth());
        p.invulnerableTime = 0;
        p.hurt(p.damageSources().mobAttack(foe), (float) foe.getAttributeValue(Attributes.ATTACK_DAMAGE));
        double lost = (p.getMaxHealth() - p.getHealth()) / p.getMaxHealth();
        p.setHealth(p.getMaxHealth());
        return lost;
    }

    /**
     * Lo que se nota jugando, medido con espadazos enteros. Los del principio empiezan durando varios golpes y a nivel 100 caen
     * de uno; los que nacen con Nen, no. Ninguno deja de hacer daño ni mata de un par de golpes a quien lleva su nivel.
     */
    @GameTest(template = FLOOR)
    public static void weakFoesFallAndStrongOnesHold(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        int[] levels = {1, 12, 23, 39, 62, 100};
        // En qué nivel sale cada uno, y golpes que aguanta como poco y como mucho a nivel 100. Los que nacen con Nen, entre 5 y 10: es la curva D de
        // docs/PROPUESTA-DIFICULTAD.md, la que eligió el autor. Antes caían de uno a nueve.
        record Row(EntityType<? extends WorldNpcEntity> type, int from, int least, int most) {}
        List<Row> rows = List.of(new Row(ModWorldNpcs.MATON.get(), 1, 1, 1), new Row(ModWorldNpcs.MAFIOSO_ARMADO.get(), 1, 1, 1),
                new Row(ModWorldNpcs.MAFIA_GUARD.get(), 1, 1, 1), new Row(ModWorldNpcs.JEFE_MAFIOSO.get(), 1, 1, 3),
                new Row(ModWorldNpcs.DELINCUENTE_NEN.get(), 1, 5, 8), new Row(ModWorldNpcs.ASESINO_SUELDO.get(), 12, 5, 8),
                new Row(ModWorldNpcs.CARMESI_PURPURA.get(), 12, 5, 7), new Row(ModWorldNpcs.CAZADOR_RENEGADO.get(), 23, 6, 9),
                new Row(ModWorldNpcs.MERCENARIO_ELITE.get(), 23, 7, 10), new Row(ModWorldNpcs.GUARDIA_REAL.get(), 39, 8, 10),
                // Los cinco, con sus propios números. Al que te persigue le salen 11: aquí se pega sin contar la Fuerza, y en el juego son 9.
                new Row(ModWorldNpcs.DESPIERTA_CONTIGO.get(), 1, 2, 4), new Row(ModWorldNpcs.VETERANO_MAFIA.get(), 12, 5, 8),
                new Row(ModWorldNpcs.ESCUDO_NEN.get(), 23, 7, 10), new Row(ModWorldNpcs.PERSEGUIDOR_NEN.get(), 39, 9, 12),
                new Row(ModWorldNpcs.TIRADOR_NEN.get(), 39, 8, 10),
                // Los cazadores furtivos.
                new Row(ModWorldNpcs.FURTIVO_NOVATO.get(), 1, 5, 8), new Row(ModWorldNpcs.FURTIVO_TRAMPERO.get(), 12, 5, 8),
                new Row(ModWorldNpcs.FURTIVO_RASTREADOR.get(), 12, 5, 8), new Row(ModWorldNpcs.FURTIVO_TIRADOR.get(), 23, 5, 8),
                new Row(ModWorldNpcs.FURTIVO_MEDICO.get(), 23, 5, 9), new Row(ModWorldNpcs.FURTIVO_DUELISTA.get(), 23, 6, 9),
                new Row(ModWorldNpcs.FURTIVO_MANDO.get(), 39, 8, 12));
        List<String> wrong = new java.util.ArrayList<>(); // se miden todos antes de quejarse
        for (Row row : rows) {
            StringBuilder line = new StringBuilder();
            int first = 0, last = 0;
            for (int level : levels) {
                if (level < row.from) continue;
                at(p, level);
                WorldNpcEntity foe = spawn(helper, row.type);
                FoeGrowth.meet(foe, p);
                if (foe.knack() != null) foe.knack().hurry(); // el que despierta contigo, ya despierto
                double bite = bite(p, foe);
                int with = FoeGrowth.level(foe), blows = blows(p, foe);
                foe.discard();
                // Los refuerzos que llama el Jefe Mafioso.
                helper.getLevel().getEntitiesOfClass(WorldNpcEntity.class, foe.getBoundingBox().inflate(8),
                        e -> e.getType() == ModWorldNpcs.MAFIA_GUARD.get()).forEach(Entity::discard);
                line.append(String.format(Locale.ROOT, " | con %d: nivel %d, %d golpes, quita %.1f %%", level, with, blows, 100 * bite));
                if (first == 0) first = blows;
                last = blows;
                if (bite < 0.005) wrong.add(row.type + " no se nota a nivel " + level + ": " + bite);
                if (bite > 0.25) wrong.add(row.type + " pega demasiado a nivel " + level + ": " + bite);
            }
            MyHunterXH.LOGGER.info("ENEMIGO {}{}", row.type.toShortString(), line);
            if (first < 2) wrong.add(row.type + " cae de un golpe nada más salir");
            if (last < row.least || last > row.most) wrong.add(row.type + " aguanta a nivel 100 " + last + " golpes");
        }
        if (!wrong.isEmpty()) helper.fail(String.join("; ", wrong));
        bye(helper, p);
    }

    /** Se mide una vez por pelea, no se acumula, y a quien vuelve a empezar le toca otra vez el de siempre. */
    @GameTest(template = FLOOR)
    public static void foesFollowWhoFightsThem(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        at(p, 1);
        WorldNpcEntity foe = spawn(helper, ModWorldNpcs.MATON.get());
        INenCapability cap = NenCapabilityProvider.get(foe);
        FoeGrowth.meet(foe, p);
        float base = foe.getMaxHealth();
        if (FoeGrowth.level(foe) != 1 || cap.isNenUnlocked()) helper.fail("El Matón no empieza en nivel 1 y sin Nen");

        at(p, 40);
        FoeGrowth.meet(foe, p);
        float grown = foe.getMaxHealth();
        FoeGrowth.meet(foe, p);
        if (grown <= base || foe.getMaxHealth() != grown || foe.getHealth() != grown) helper.fail("La vida se acumula o no crece: " + grown);

        at(p, 90);
        FoeGrowth.meet(foe, p);
        if (!cap.isNenUnlocked() || !cap.isNenActivated() || cap.getActiveTechnique() != NenTechnique.TEN || cap.getNenType() == null) {
            helper.fail("El Matón no despierta el Nen");
        }
        // Herido no cambia: nadie le devuelve la vida a media pelea.
        foe.setHealth(1.0F);
        at(p, 91);
        FoeGrowth.meet(foe, p);
        if (foe.getHealth() != 1.0F) helper.fail("Se cura a media pelea");

        foe.setHealth(foe.getMaxHealth());
        at(p, 1);
        FoeGrowth.meet(foe, p);
        if (cap.isNenUnlocked() || foe.getMaxHealth() != base) helper.fail("No vuelve a ser el del principio");

        // Los de la historia no se tocan.
        WorldNpcEntity story = spawn(helper, ModWorldNpcs.CARMESI_PURPURA.get());
        float own = story.getMaxHealth();
        story.getPersistentData().putString("StoryOwner", p.getUUID().toString());
        at(p, 90);
        FoeGrowth.meet(story, p);
        if (story.getMaxHealth() != own || FoeGrowth.level(story) != 8) helper.fail("Crece uno de la historia");

        // Su técnica sube el golpe en proporción, no con un número fijo.
        double blow = story.getAttributeValue(Attributes.ATTACK_DAMAGE);
        story.addEffect(new MobEffectInstance(ModEffects.NEN_FURY, 100, 9, false, false));
        double fury = story.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (Math.abs(fury - blow * 2) > 0.01) helper.fail("La Furia de grado 10 no dobla el golpe: " + blow + " -> " + fury);
        foe.discard();
        story.discard();
        bye(helper, p);
    }

    /** El que sale suelto crece más que el mismo puesto por un campamento o un suceso, y vencerlo enseña más. Los de la calle, igual en los dos sitios. */
    @GameTest(template = FLOOR)
    public static void looseOnesGrowFaster(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        for (int level : new int[] {23, 62, 100}) {
            at(p, level);
            WorldNpcEntity loose = spawn(helper, ModWorldNpcs.CAZADOR_RENEGADO.get()), placed = spawn(helper, ModWorldNpcs.CAZADOR_RENEGADO.get(), MobSpawnType.EVENT);
            WorldNpcEntity street = spawn(helper, ModWorldNpcs.MATON.get()), guard = spawn(helper, ModWorldNpcs.MATON.get(), MobSpawnType.EVENT);
            for (WorldNpcEntity foe : List.of(loose, placed, street, guard)) FoeGrowth.meet(foe, p);
            if (!FoeGrowth.isLoose(loose) || FoeGrowth.isLoose(placed)) helper.fail("No se distingue a quien sale suelto");
            if (FoeGrowth.level(loose) < FoeGrowth.level(placed) || endures(loose) <= endures(placed)
                    || loose.getAttributeValue(Attributes.ATTACK_DAMAGE) <= placed.getAttributeValue(Attributes.ATTACK_DAMAGE)) {
                helper.fail("A nivel " + level + " el suelto no es más duro: " + endures(loose) + " y " + endures(placed));
            }
            if (street.getMaxHealth() != guard.getMaxHealth() || FoeGrowth.level(street) != FoeGrowth.level(guard)) helper.fail("Los de la calle también cambian a nivel " + level);
            if (FoeGrowth.xp(loose) <= FoeGrowth.xp(placed)) helper.fail("El suelto no da más experiencia a nivel " + level);
            List.of(loose, placed, street, guard).forEach(Entity::discard);
        }
        bye(helper, p);
    }

    /** Lo que aguanta en Ten. Su vida sola engaña: al subir de tramo se le baja, porque para mucho más. */
    private static double endures(WorldNpcEntity foe) { return foe.getMaxHealth() / (1 - NenTier.fromLevel(FoeGrowth.level(foe)).tenResistance()); }

    /** La ficha del Bestiario enseña al enemigo como es hoy, igual que si lo tuviera delante. */
    @GameTest(template = FLOOR)
    public static void bestiaryShowsThemAsTheyAre(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        for (int level : new int[] {1, 39, 100}) {
            at(p, level);
            WorldNpcEntity foe = spawn(helper, ModWorldNpcs.MERCENARIO_ELITE.get());
            RivalSheet seen = RivalSheets.read(p, foe), book = RivalSheets.read(p, Bestiary.byId("mercenario_elite"));
            if (Math.abs(seen.maxHealth() - book.maxHealth()) > 0.1F || seen.verdict() != book.verdict() || seen.tactics() != book.tactics() || seen.tactics() == 0) {
                helper.fail("A nivel " + level + " el Bestiario dice " + book + " y delante es " + seen);
            }
            foe.discard();
        }
        bye(helper, p);
    }

    /** Rematar con un golpe enorme no paga de más, y soltar Hatsus al aire no paga nada. */
    @GameTest(template = FLOOR)
    public static void experienceCannotBeSqueezed(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        at(p, 5);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.getHatsuCooldowns().clear();
        int before = cap.getHunterXP();
        NenXp.grantFromHatsu(cap);
        if (cap.getHunterXP() != before) helper.fail("Lanzar un Hatsu fuera de combate da experiencia");

        WorldNpcEntity foe = spawn(helper, ModWorldNpcs.MATON.get());
        foe.hurt(p.damageSources().playerAttack(p), 5000.0F);
        int got = cap.getHunterXP() - before;
        double most = foe.getMaxHealth() * NenConfig.COMMON.xpNenDamagePerPoint.get() + NenConfig.COMMON.xpKillRen.get() + 3;
        if (foe.isAlive() || got <= 0 || got > most) helper.fail("Un golpe de 5000 da " + got + " de experiencia y debería dar como mucho " + most);
        NenXp.grantFromHatsu(cap);
        if (cap.getHunterXP() - before <= got) helper.fail("Lanzar un Hatsu peleando no da experiencia");
        bye(helper, p);
    }

    /** Los encargos sin pelea descansan, y una estrella nunca regala un rango entero. */
    @GameTest(template = FLOOR)
    public static void easyJobsRest(GameTestHelper helper) {
        ServerPlayer p = player(helper);
        at(p, 5);
        INenCapability cap = NenCapabilityProvider.get(p);
        Vec3 home = p.position();
        Missions.handleAction(p, "accept:exploracion");
        if (!cap.hasMission()) helper.fail("No se acepta la exploración");
        p.setPos(home.add(300, 0, 0));
        Missions.handleAction(p, "submit");
        if (cap.hasMission() || Missions.resting(cap, "exploracion") <= 0) helper.fail("La exploración no descansa al entregarla");
        Missions.handleAction(p, "accept:exploracion");
        if (cap.hasMission()) helper.fail("Se puede repetir la exploración en el acto");
        Missions.handleAction(p, "accept:caza");
        if (!cap.hasMission()) helper.fail("El descanso de la exploración también para la caza");
        p.setPos(home);

        for (HunterRank rank : HunterRank.values()) {
            if (rank == HunterRank.NONE || rank == HunterRank.STAR_5) continue;
            cap.setHunterXP(rank.getXpThreshold());
            NenProgression.recalculate(cap);
            int next = HunterRank.values()[rank.ordinal() + 1].getXpThreshold();
            if (Missions.starBonus(cap) <= 0 || Missions.starBonus(cap) > (next - rank.getXpThreshold()) / 2) {
                helper.fail("La estrella da " + Missions.starBonus(cap) + " en " + rank);
            }
        }
        bye(helper, p);
    }

    /** Un número que sigue como lo trajo el mod se pone al día; el que alguien cambió a mano se queda. */
    @GameTest(template = FLOOR)
    public static void balanceReachesOldWorlds(GameTestHelper helper) {
        ModConfigSpec.IntValue number = NenConfig.COMMON.sparCooldownTicks;
        String path = String.join(".", number.getPath());
        if (BalanceUpdate.values().size() < 300 || !BalanceUpdate.values().containsKey(path)) helper.fail("Faltan números: " + BalanceUpdate.values().size());
        Map<String, ModConfigSpec.ConfigValue<?>> one = Map.of(path, number);
        int now = number.getDefault();
        Properties before = new Properties();
        before.setProperty(path, "600");
        try {
            number.set(600);
            if (BalanceUpdate.apply(one, before) != 1 || number.get() != now) helper.fail("El número viejo no se pone al día");
            number.set(700);
            if (BalanceUpdate.apply(one, before) != 0 || number.get() != 700) helper.fail("Se pisa un número cambiado a mano");
            if (BalanceUpdate.apply(one, new Properties()) != 1 || number.get() != now) helper.fail("La primera vez no se pone todo al día");
        } finally {
            number.set(now);
        }
        helper.succeed();
    }
}
