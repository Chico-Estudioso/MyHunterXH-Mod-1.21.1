package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.expedition.Vow;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.custom.CustomHatsuCast;
import com.myhunterxh.hatsu.custom.CustomHatsuData;
import com.myhunterxh.hatsu.custom.CustomHatsuTechnique;
import com.myhunterxh.hatsu.custom.HatsuCreatorUnlock;
import com.myhunterxh.hatsu.custom.HatsuLookup;
import com.myhunterxh.items.NenImbuedItem;
import com.myhunterxh.nen.HunterAttribute;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.GearLimit;
import com.myhunterxh.nen.innate.InnateState;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.mau.MauRegistry;
import com.myhunterxh.nen.mau.MauTechnique;
import com.myhunterxh.nen.mau.MauUnlocks;
import com.myhunterxh.nen.system.HunterAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.network.PrestigeActionPacket;
import com.myhunterxh.network.SyncNenDataPacket;
import com.myhunterxh.prestige.Keepsake;
import com.myhunterxh.prestige.Keepsakes;
import com.myhunterxh.prestige.PrestigeGear;
import com.myhunterxh.quimera.Prep;
import com.myhunterxh.quimera.Preps;
import com.myhunterxh.shu.ShuApp;
import com.myhunterxh.shu.ShuCategory;
import com.myhunterxh.shu.ShuEffects;
import io.netty.buffer.Unpooled;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.connection.ConnectionType;

import java.util.List;
import java.util.Set;

/** Pruebas del renacer: qué se queda, qué se recuerda y a qué se abre uno (arco 4). */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RebirthTests {

    private static final String FLOOR = "test_floor";

    private RebirthTests() {}

    /** La tabla: lo que se queda, lo que se pierde y el Hatsu propio que sobrevive dormido. */
    @GameTest(template = FLOOR)
    public static void rebirthFollowsTheTable(GameTestHelper helper) {
        NenCapability cap = new NenCapability();
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.EMITTER);
        cap.setCharacterCreated(true);
        cap.setHunterClan(HunterClan.values()[1]);
        cap.setHunterXP(NenProgression.xpForLevel(70));
        NenProgression.recalculate(cap);
        cap.setJenny(901);
        cap.setAttributePoints(HunterAttribute.FUERZA, 20);
        cap.learnHatsu("nen_ball");
        cap.learnHatsu(HatsuLookup.slotId(2));
        cap.setCustomHatsu(HatsuLookup.slotId(1), CustomHatsuData.defaultFor(NenType.EMITTER));
        cap.setCustomHatsu(HatsuLookup.slotId(2), CustomHatsuData.defaultFor(NenType.CONJURER));
        cap.incrementAbilityUsage(HatsuLookup.slotId(2));
        cap.getBestiaryDiscovered().add("meruem");
        cap.getCompletedAchievements().add("prueba");
        cap.addCard("boss_illumi", 1);
        cap.markBossDefeated("illumi");
        cap.addMentorContact("gon");
        cap.addReputationMafia(40);
        cap.setIslandAnswer("nada");
        cap.setStoryChapter("fin");
        MauRegistry.of(NenType.EMITTER).forEach(m -> cap.unlockMau(m.id()));
        MauUnlocks.choose(cap, MauUnlocks.fromTable(NenType.EMITTER));

        var registries = helper.getLevel().registryAccess();
        CompoundTag before = cap.serializeNBT(registries);
        for (String key : Rebirth.kept()) {
            if (!before.contains(key)) helper.fail("Se quiere conservar «" + key + "», que no existe entre los datos del jugador");
        }
        String survivor = Rebirth.survivor(cap, "");
        if (!survivor.equals(HatsuLookup.slotId(2))) helper.fail("No sobrevive el Hatsu propio más usado: " + survivor);
        NenCapability after = new NenCapability();
        after.deserializeNBT(registries, Rebirth.reborn(before, survivor, 0.5, registries));

        if (!after.isNenUnlocked() || !after.isCharacterCreated() || after.getNenType() != NenType.EMITTER
                || after.getHunterClan() != cap.getHunterClan()) helper.fail("Se pierde quién es");
        if (MauUnlocks.owned(after).size() != 4 || MauUnlocks.chosen(after) != MauUnlocks.fromTable(NenType.EMITTER) || MauUnlocks.quick(after) != MauUnlocks.fromTable(NenType.EMITTER)) {
            helper.fail("Pierde sus Maus: se queda con " + MauUnlocks.owned(after).stream().map(MauTechnique::id).toList());
        }
        if (!after.getBestiaryDiscovered().contains("meruem") || !after.getCompletedAchievements().contains("prueba")
                || after.getOwnedCards().isEmpty()) helper.fail("Se pierde el Bestiario, un logro o una carta");
        if (com.myhunterxh.story.underworld.UnderworldChapter.of(after) != com.myhunterxh.story.underworld.UnderworldChapter.ENCARGO || !after.getIslandAnswer().isEmpty()) {
            helper.fail("La historia no vuelve a empezar por las mafias: " + after.getStoryChapter() + ", " + after.getIslandAnswer());
        }
        if (after.getJenny() != 450) helper.fail("Jenny después de renacer: " + after.getJenny());
        if (after.getHunterXP() != 0 || after.getHunterLevel() != 1) helper.fail("Se conserva el nivel");
        if (after.getAttributePoints(HunterAttribute.FUERZA) != 0) helper.fail("Se conservan los atributos");
        int freshMafia = new NenCapability().getReputationMafia(); // la mafia no empieza en cero: de entrada te miran mal
        if (!after.getDefeatedBosses().isEmpty() || !after.getMentorContacts().isEmpty() || after.getReputationMafia() != freshMafia) {
            helper.fail("Se conservan jefes " + after.getDefeatedBosses() + ", mentores " + after.getMentorContacts()
                    + " o reputación " + after.getReputationMafia());
        }
        String slot = HatsuLookup.slotId(0);
        if (!after.getLearnedHatsu().equals(Set.of(slot)) || !after.getCustomHatsus().keySet().equals(Set.of(slot))
                || after.getCustomHatsu(slot).type() != NenType.CONJURER || !after.innate().dormantHatsu().equals(slot)) {
            helper.fail("No queda solo el Hatsu propio, dormido: " + after.getLearnedHatsu());
        }
        if (after.innate().rebirths() != 1 || after.innate().formerLevel() != 70 || Recall.pending(after) != 1 || !Recall.mustChoose(after)) {
            helper.fail("No queda apuntado que ha renacido");
        }
        // Sin ningún Hatsu propio no sobrevive nada, y no debe fallar.
        NenCapability bare = new NenCapability();
        CompoundTag none = Rebirth.reborn(new NenCapability().serializeNBT(registries), Rebirth.survivor(bare, ""), 0.5, registries);
        bare.deserializeNBT(registries, none);
        if (!bare.innate().dormantHatsu().isEmpty() || !bare.getLearnedHatsu().isEmpty()) helper.fail("Aparece un Hatsu de la nada");
        helper.succeed();
    }

    /** El tercer acto empieza con un voto: solo lo propio, los tres huecos abiertos, y una sola vez. Se cumple con el fruto. */
    @GameTest(template = FLOOR)
    public static void thirdActStartsWithAVow(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        String slot = HatsuLookup.slotId(0);
        NenCapability cap = new NenCapability();
        cap.setCustomHatsu(slot, CustomHatsuData.defaultFor(NenType.EMITTER));
        cap.learnHatsu(slot);
        for (int times = 1; times <= 3; times++) {
            NenCapability after = new NenCapability();
            after.deserializeNBT(registries, Rebirth.reborn(cap.serializeNBT(registries), slot, 0.5, registries));
            boolean vow = times == 2;
            if (after.innate().rebirths() != times || after.expedition().vow().isSworn() != vow) {
                helper.fail("Al renacer por vez " + times + " el voto es " + after.expedition().vow());
            }
            if (Vow.sleeps(after, HatsuRegistry.get("nen_ball")) != vow || Vow.sleeps(after, HatsuLookup.resolve(after, slot))) {
                helper.fail("Con el voto duerme lo que no toca");
            }
            if (after.innate().dormantHatsu().isEmpty() != vow) helper.fail("En la vuelta " + times + " el Hatsu propio dormido es «" + after.innate().dormantHatsu() + "»");
            if (vow && HatsuCreatorUnlock.slotsFor(after) != 3) helper.fail("Con el voto el Creador tiene " + HatsuCreatorUnlock.slotsFor(after) + " huecos");
            if (vow) after.expedition().setVow(Vow.KEPT);
            cap = after;
        }
        if (!cap.expedition().vow().isKept() || HatsuCreatorUnlock.slotsFor(cap) != 3) helper.fail("Cumplir el voto no se recuerda en la siguiente vida");

        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        INenCapability own = NenCapabilityProvider.get(p);
        own.setNenUnlocked(true);
        own.expedition().setVow(Vow.SWORN);
        com.myhunterxh.expedition.BreathSeed.eat(p);
        if (!own.expedition().vow().isKept() || !own.nameless().owns(com.myhunterxh.nameless.Honor.PALABRA.id)
                || com.myhunterxh.hatsu.custom.Craft.of(own).gift() <= 0) helper.fail("Comer el fruto no cumple el voto");
        p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    /** Lo que recuerda y a lo que se abre sobrevive al guardado, a la muerte y a la red, y una copia no comparte datos con el original. */
    @GameTest(template = FLOOR)
    public static void whatIsChosenIsSaved(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        NenCapability cap = lived(registries, 2);
        InnateState state = cap.innate();
        state.setFormerLevel(48);
        state.setDormantHatsu("custom:0");
        state.see(InnateState.SEEN_DOOR);
        if (!Recall.remember(cap, MASTER) || !Recall.open(cap, Recall.doors(cap).getFirst())) helper.fail("No deja elegir");
        CompoundTag want = state.save();

        NenCapability loaded = new NenCapability();
        loaded.deserializeNBT(registries, cap.serializeNBT(registries));
        NenCapability copied = new NenCapability();
        copied.copyFrom(cap);
        NenCapability synced = new NenCapability();
        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries, ConnectionType.NEOFORGE);
        SyncNenDataPacket.CODEC.encode(buf, SyncNenDataPacket.of(1, cap));
        SyncNenDataPacket.CODEC.decode(buf).applyTo(synced);
        for (NenCapability each : List.of(loaded, copied, synced)) {
            if (!each.innate().save().equals(want)) helper.fail("Se pierde lo elegido: " + want + " -> " + each.innate().save());
            if (!each.innate().isAsleep(MASTER)) helper.fail("Se olvida de que duerme");
        }
        copied.innate().forgetChoices();
        if (!state.save().equals(want)) helper.fail("La copia al morir comparte datos con el original");

        // Una partida de cuando había habilidades natas: lo de entonces se va, y se puede elegir.
        CompoundTag old = new CompoundTag();
        old.putInt("rebirths", 1);
        old.put("build", new CompoundTag());
        NenCapability before = lived(registries, 1);
        before.innate().load(old);
        if (!Recall.mustChoose(before) || !before.innate().hasSeen(InnateState.AWAKENED)) helper.fail("Con una partida de antes no se puede elegir, o se repite el despertar");
        helper.succeed();
    }

    /** Uno de Principiante que ha usado mucho, uno de Maestro que ha usado poco y el que se hizo él. */
    private static final String NOVICE = "nen_punch_ranged", MASTER = "big_bang_impact";

    /** Quien tenía nivel 70 y esos tres Hatsus, después de renacer tantas veces sin elegir nada. */
    private static NenCapability lived(HolderLookup.Provider registries, int rebirths) {
        NenCapability cap = new NenCapability();
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.ENHANCER);
        String slot = HatsuLookup.slotId(0);
        cap.setCustomHatsu(slot, CustomHatsuData.defaultFor(NenType.ENHANCER));
        cap.learnHatsu(slot);
        for (int i = 0; i < rebirths; i++) {
            cap.setHunterXP(NenProgression.xpForLevel(70));
            NenProgression.recalculate(cap);
            cap.learnHatsu(NOVICE);
            cap.learnHatsu(MASTER);
            cap.getAbilityUsage().put(NOVICE, 300);
            cap.getAbilityUsage().put(MASTER, 40);
            NenCapability after = new NenCapability();
            after.deserializeNBT(registries, Rebirth.reborn(cap.serializeNBT(registries), slot, 0.5, registries));
            NenProgression.recalculate(after); // como al renacer en el juego
            cap = after;
        }
        return cap;
    }

    /** Recordar: se ofrece lo que sabía y nada más, vuelve con su maestría y no se pierde nunca más. El de Maestro duerme hasta su estrella. */
    @GameTest(template = FLOOR)
    public static void rememberedHatsusComeBack(GameTestHelper helper) {
        var registries = helper.getLevel().registryAccess();
        NenCapability cap = lived(registries, 1);
        HatsuTechnique novice = HatsuRegistry.get(NOVICE), master = HatsuRegistry.get(MASTER);
        if (!Recall.memories(cap).equals(List.of(novice, master))) helper.fail("No se ofrece lo que sabía, lo más usado primero: " + Recall.memories(cap));
        if (cap.hasLearnedHatsu(NOVICE)) helper.fail("Lo sabe sin haberlo elegido");
        if (Recall.remember(cap, "aura_burst") || Recall.remember(cap, HatsuLookup.slotId(0)) || Recall.remember(cap, "") || Recall.remember(cap, "no_existe")) helper.fail("Recuerda lo que no sabía");
        if (!Recall.remember(cap, NOVICE)) helper.fail("No deja recordar");
        if (Recall.mustChoose(cap) || Recall.remember(cap, MASTER) || Recall.open(cap, Recall.doors(cap).getFirst())) helper.fail("Con un renacer elige dos cosas");
        if (!cap.hasLearnedHatsu(NOVICE) || cap.getAbilityUsage(NOVICE) != 300 || !cap.getEquippedHatsus().contains(NOVICE)) helper.fail("No vuelve con su maestría y puesto en la barra");
        if (Recall.sleeps(cap, novice) || Vow.sleeps(cap, novice)) helper.fail("Uno de Principiante no responde desde el principio");

        // Otra vida: lo recordado sigue, con lo que lo haya usado, y ya no se ofrece. En esta hay un voto, y lo recordado responde.
        cap.getAbilityUsage().put(NOVICE, 500);
        cap.learnHatsu(MASTER);
        cap.getAbilityUsage().put(MASTER, 40);
        NenCapability next = new NenCapability();
        next.deserializeNBT(registries, Rebirth.reborn(cap.serializeNBT(registries), HatsuLookup.slotId(0), 0.5, registries));
        if (!next.hasLearnedHatsu(NOVICE) || next.getAbilityUsage(NOVICE) != 500) helper.fail("Lo recordado se pierde en la vida siguiente");
        if (Recall.pending(next) != 1 || !Recall.memories(next).equals(List.of(master))) helper.fail("En la segunda vez se ofrece " + Recall.memories(next));
        if (!next.expedition().vow().isSworn() || Vow.sleeps(next, novice)) helper.fail("El voto calla lo que recuerda");
        if (!Recall.remember(next, MASTER) || !next.hasLearnedHatsu(MASTER) || !Recall.sleeps(next, master) || !Vow.sleeps(next, master)) helper.fail("El de Maestro responde a nivel 1");
        next.expedition().setVow(Vow.KEPT);
        if (!Vow.sleeps(next, master)) helper.fail("Sin voto, el de Maestro despierta antes de su estrella");

        // Quien no sabía nada se puede abrir; quien ya lo tiene todo no se queda esperando.
        NenCapability bare = new NenCapability();
        bare.setNenType(NenType.EMITTER);
        bare.innate().setRebirths(1);
        if (!Recall.memories(bare).isEmpty() || !Recall.mustChoose(bare)) helper.fail("Quien no sabía nada no tiene qué elegir");
        bare.innate().setRebirths(3);
        for (NenType door : Recall.doors(bare)) Recall.open(bare, door);
        if (Recall.pending(bare) != 1 || Recall.mustChoose(bare)) helper.fail("Pide elegir entre nada");
        helper.succeed();
    }

    /** Lo que duerme se despierta al llegar a su estrella, y solo entonces. */
    @GameTest(template = FLOOR)
    public static void sleepingHatsusWakeWithTheirStar(GameTestHelper helper) {
        ServerPlayer p = reborn(helper, 1);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHunterXP(0);
        NenProgression.recalculate(cap);
        cap.learnHatsu(MASTER);
        HatsuTechnique master = HatsuRegistry.get(MASTER);
        if (!Recall.remember(cap, MASTER) || !Recall.sleeps(cap, master)) helper.fail("Recién renacido, el de Maestro no duerme");
        if (Recall.tickSecond(p, cap) || !Recall.sleeps(cap, master)) helper.fail("Se despierta sin su estrella");
        cap.setHunterXP(NenProgression.xpForLevel(90));
        NenProgression.recalculate(cap);
        if (!master.rank().canTrain(cap.getHunterRank())) helper.fail("La prueba no llega al rango que pide: " + cap.getHunterRank());
        if (!Recall.tickSecond(p, cap) || Recall.sleeps(cap, master)) helper.fail("No se despierta con su estrella");
        if (Recall.tickSecond(p, cap)) helper.fail("Se despierta dos veces");
        leave(helper, p);
        helper.succeed();
    }

    /** Abrirse: los dos vecinos y ninguno más, cuestan como el propio, y ni pega más ni abarata lo demás. */
    @GameTest(template = FLOOR)
    public static void openedTypesCostAsYourOwn(GameTestHelper helper) {
        ServerPlayer p = reborn(helper, 2);
        INenCapability cap = NenCapabilityProvider.get(p);
        if (Recall.doors(cap).size() != 2) helper.fail("No hay dos vecinos: " + Recall.doors(cap));
        for (NenType t : NenType.hexagon()) if (!cap.getNenType().isAdjacentTo(t) && Recall.open(cap, t)) helper.fail("Se abre a " + t);
        for (NenType door : Recall.doors(cap)) {
            HatsuTechnique tech = HatsuRegistry.all().stream().filter(h -> h.hasType() && h.type() == door && h.baseNenCost() > 0).findFirst().orElseThrow();
            float before = tech.realCost(cap), hits = HatsuTechnique.powerOf(cap, tech);
            if (!Recall.open(cap, door) || Recall.open(cap, door)) helper.fail("No se abre a " + door + ", o se abre dos veces");
            near(helper, door + " cuesta como el propio", tech.realCost(cap), before / cap.getNenType().costMultiplier(door));
            near(helper, door + " no pega más", HatsuTechnique.powerOf(cap, tech), hits);
            // Una venda de ese tipo ya no le quita nada más: por debajo de lo propio no baja.
            Preps.take(p, Prep.wrap(door));
            near(helper, door + " con una venda", tech.realCost(cap), before / cap.getNenType().costMultiplier(door));
        }
        for (HatsuTechnique tech : HatsuRegistry.all()) {
            if (tech.hasType() && !cap.innate().opened().contains(tech.type()) && Recall.costMult(cap, tech.type()) != 1.0F) helper.fail("Abarata " + tech.id() + ", que no es de un tipo abierto");
        }
        if (Recall.mustChoose(cap)) helper.fail("Le queda algo por elegir con las dos puertas abiertas");
        leave(helper, p);
        helper.succeed();
    }

    private static void near(GameTestHelper helper, String what, float got, float want) {
        if (Math.abs(got - want) > 0.01F) helper.fail(what + ": " + got + ", se esperaba " + want);
    }

    /** Un Hatsu propio que duerme no se deja lanzar, y despierta al llegar a dos estrellas. */
    @GameTest(template = FLOOR)
    public static void theSurvivorSleeps(GameTestHelper helper) {
        ServerPlayer p = reborn(helper, 1);
        INenCapability cap = NenCapabilityProvider.get(p);
        String slot = HatsuLookup.slotId(0);
        cap.setCustomHatsu(slot, CustomHatsuData.defaultFor(NenType.ENHANCER));
        if (HatsuLookup.resolve(cap, slot) instanceof CustomHatsuTechnique own) {
            if (CustomHatsuCast.canCast(p, cap, own) != null) helper.fail("Un Hatsu propio despierto no se deja lanzar");
            cap.innate().setDormantHatsu(slot);
            if (CustomHatsuCast.canCast(p, cap, own) == null) helper.fail("El Hatsu dormido se deja lanzar");
            if (cap.getHunterRank().ordinal() < HunterRank.STAR_2.ordinal()) helper.fail("La prueba no llega a dos estrellas");
            if (!Recall.tickSecond(p, cap) || CustomHatsuCast.canCast(p, cap, own) != null) helper.fail("No despierta con dos estrellas");
        } else helper.fail("No se encuentra el Hatsu propio");
        leave(helper, p);
        helper.succeed();
    }

    /** Quien ya renació tantas veces, a nivel 40, con el aura llena y sin haber elegido nada. */
    private static ServerPlayer reborn(GameTestHelper helper, int rebirths) {
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        Vec3 at = helper.absoluteVec(new Vec3(2.5, 2, 2.5));
        p.moveTo(at.x, at.y, at.z, 0, 0);
        p.setGameMode(GameType.SURVIVAL);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.ENHANCER);
        cap.setHunterXP(NenProgression.xpForLevel(40));
        NenProgression.recalculate(cap);
        cap.setCurrentAura(cap.getMaxAura());
        cap.innate().setRebirths(rebirths);
        HunterAttributes.apply(p, cap);
        return p;
    }

    private static void leave(GameTestHelper helper, ServerPlayer p) { helper.getLevel().getServer().getPlayerList().remove(p); }

    /** El espejo: cada renacer deja lo suyo una vez, y no se puede llevar lo que aún no toca. */
    @GameTest(template = FLOOR)
    public static void rebirthsLeaveKeepsakes(GameTestHelper helper) {
        ServerPlayer p = reborn(helper, 3);
        INenCapability cap = NenCapabilityProvider.get(p);
        Keepsakes.tickSecond(p, cap);
        if (cap.prestige().gifts() != 0) helper.fail("Se entrega antes de haber elegido");
        Recall.settle(cap);
        Keepsakes.tickSecond(p, cap);
        if (cap.prestige().gifts() != 3 || !cap.nameless().owns(Keepsake.VOLVIO.id) || cap.nameless().owns(Keepsake.CINCO_VIDAS.id)) helper.fail("No se entrega lo que toca");
        for (Keepsake k : Keepsake.values()) {
            PrestigeGear.act(p, PrestigeActionPacket.Kind.WEAR, k.id);
            if (k.isWorn(cap) != (k.rebirths <= 3)) helper.fail(k + ": " + (k.isWorn(cap) ? "se lleva sin haber renacido bastante" : "no se puede llevar"));
        }
        if (Keepsake.ESPALDA.isWorn(cap)) helper.fail("Se llevan dos posturas a la vez");
        PrestigeGear.act(p, PrestigeActionPacket.Kind.WEAR, Keepsake.SUELO.id);
        if (Keepsake.SUELO.isWorn(cap)) helper.fail("Lo puesto no se puede quitar");

        // El segundo uso de Shu, en las herramientas y no en las armas.
        ItemStack pick = new ItemStack(Items.IRON_PICKAXE), sword = new ItemStack(Items.IRON_SWORD);
        for (ItemStack s : List.of(pick, sword)) NenImbuedItem.imbuePermanent(s, NenType.ENHANCER);
        cap.setShuApp(ShuCategory.PICKAXE.key(), ShuApp.VEIN.id());
        cap.setShuApp(ShuCategory.PICKAXE.secondKey(), ShuApp.FORTUNE_PLUS.id());
        cap.setShuApp(ShuCategory.SWORD.key(), ShuApp.BLEED.id());
        cap.setShuApp(ShuCategory.SWORD.secondKey(), ShuApp.LIFESTEAL.id());
        if (ShuEffects.all(p, pick).size() != 1) helper.fail("El segundo uso llega antes del cuarto renacer");
        cap.innate().setRebirths(4);
        if (!ShuEffects.has(p, pick, ShuApp.VEIN) || !ShuEffects.has(p, pick, ShuApp.FORTUNE_PLUS)) helper.fail("El pico no lleva los dos usos");
        if (ShuEffects.all(p, sword).size() != 1) helper.fail("Una espada lleva dos usos");
        leave(helper, p);
        helper.succeed();
    }

    /** De vuelta arriba: el Hatsu dormido, la experiencia más rápida y los objetos que piden rango. */
    @GameTest(template = FLOOR)
    public static void climbingBack(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        INenCapability cap = NenCapabilityProvider.get(player);
        cap.setNenUnlocked(true);
        String slot = HatsuLookup.slotId(0);
        cap.setCustomHatsu(slot, CustomHatsuData.defaultFor(NenType.ENHANCER));
        ItemStack talisman = new ItemStack(ModItems.TALISMAN_ENHANCER.get()), apple = new ItemStack(Items.ENCHANTED_GOLDEN_APPLE);
        if (GearLimit.missing(player, talisman) != null) helper.fail("El límite de equipo afecta a quien no ha renacido");

        cap.innate().setRebirths(1);
        cap.innate().setFormerLevel(50);
        cap.setHunterXP(0);
        NenProgression.recalculate(cap);
        cap.addHunterXP(10);
        if (cap.getHunterXP() != (int) Math.round(10 * NenConfig.COMMON.rebirthXp.get())) helper.fail("No aprende más deprisa: " + cap.getHunterXP());
        if (GearLimit.missing(player, talisman) != HunterRank.STAR_2) helper.fail("Recién renacido puede usar un talismán");
        if (GearLimit.missing(player, apple) != null) helper.fail("Se limita un objeto de Minecraft");

        cap.setHunterXP(NenProgression.xpForLevel(50));
        NenProgression.recalculate(cap);
        int now = cap.getHunterXP();
        cap.addHunterXP(10);
        if (cap.getHunterXP() != now + 10) helper.fail("Sigue aprendiendo más deprisa por encima de su nivel de antes");
        if (GearLimit.missing(player, talisman) != null) helper.fail("Con rango de sobra no deja usar un talismán");
        helper.succeed();
    }
}
