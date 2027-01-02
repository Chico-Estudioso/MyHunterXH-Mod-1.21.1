package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.BossDef;
import com.myhunterxh.boss.BossMode;
import com.myhunterxh.boss.Bosses;
import com.myhunterxh.card.CardUse;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.NenProgression;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Objects;

/** Que con buen equipo de Minecraft y sin progresar no se llegue a los jefes, y cuánto pesa ese equipo para quien sí ha progresado. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BossLevelTests {

    private static final String FLOOR = "test_floor";
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
    private static final Item[] BEST = {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS, Items.NETHERITE_SWORD};

    private BossLevelTests() {}

    /** Recién aprobado el Examen la carta no contesta y no se gasta. Con ★3 o con la isla ganada, sí. */
    @GameTest(template = FLOOR)
    public static void theFirstCardWaits(GameTestHelper helper) {
        ServerPlayer p = FoeTests.player(helper);
        FoeTests.at(p, 5);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.addCard("boss_illumi", 1);
        boolean used = CardUse.use(p, "boss_illumi");
        boolean kept = cap.getCardCount("boss_illumi") == 1, soon = Bosses.tooSoon(cap) != null;
        cap.setHunterXP(HunterRank.STAR_3.getXpThreshold());
        NenProgression.recalculate(cap);
        boolean star = Bosses.tooSoon(cap) == null;
        cap.setHunterXP(0);
        NenProgression.recalculate(cap);
        cap.markBossDefeated("illumi");
        boolean isle = Bosses.tooSoon(cap) == null;
        boolean text = Language.getInstance().has("card.myhunterxh.too_soon");
        p.server.getPlayerList().remove(p);
        if (used || !kept || !soon) helper.fail("A nivel 5 la carta de Illumi: " + (used ? "contesta" : kept ? "no dice que es pronto" : "se gasta"));
        if (!star || !isle || !text) helper.fail("No contesta a quien ya puede: ★3 " + star + ", con la isla " + isle + ", texto " + text);
        helper.succeed();
    }

    private static void dress(ServerPlayer p) {
        var all = p.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (int i = 0; i < BEST.length; i++) {
            ItemStack it = new ItemStack(BEST[i]);
            ResourceKey<Enchantment> best = SLOTS[i] == EquipmentSlot.MAINHAND ? Enchantments.SHARPNESS : Enchantments.PROTECTION;
            it.enchant(all.getOrThrow(best), SLOTS[i] == EquipmentSlot.MAINHAND ? 5 : 4);
            p.setItemSlot(SLOTS[i], it);
        }
        p.doTick();
        p.setHealth(p.getMaxHealth());
    }

    /** Espadazos enteros que aguanta, peleando con toda su guardia. */
    private static int blows(ServerPlayer p, MentorEntity boss) {
        boss.setHealth(boss.getMaxHealth());
        boss.invulnerableTime = 0;
        DamageSource by = p.damageSources().playerAttack(p);
        boss.hurt(by, EnchantmentHelper.modifyDamage(p.serverLevel(), p.getMainHandItem(), boss, by, (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE)));
        float lost = boss.getMaxHealth() - boss.getHealth();
        boss.setHealth(boss.getMaxHealth());
        return lost <= 0 ? 9_999 : (int) Math.ceil(boss.getMaxHealth() * boss.toughness() / lost);
    }

    /** Parte de la vida que quita un golpe normal suyo. */
    private static double bite(ServerPlayer p, MentorEntity boss) {
        p.setHealth(p.getMaxHealth());
        p.invulnerableTime = 0;
        p.hurt(p.damageSources().mobAttack(boss), (float) boss.getAttributeValue(Attributes.ATTACK_DAMAGE));
        double lost = 1 - p.getHealth() / p.getMaxHealth();
        p.setHealth(p.getMaxHealth());
        return lost;
    }

    private static MentorEntity meet(GameTestHelper helper, ServerPlayer p, BossDef def) {
        MentorEntity boss = Objects.requireNonNull(def.type().get().spawn(helper.getLevel(), helper.absolutePos(new BlockPos(5, 2, 5)), MobSpawnType.EVENT));
        boss.setNoAi(true);
        boss.startBossFight(p, def.hpMult(BossMode.NORMAL), def.atk(BossMode.NORMAL), 0.3, 1, def.level());
        return boss;
    }

    /** Ninguno baja de su nivel aunque le rete alguien de nivel 5, y el mejor equipo de Minecraft acorta la pelea sin regalarla. */
    @GameTest(template = FLOOR)
    public static void bossesKeepTheirLevel(GameTestHelper helper) {
        ServerPlayer p = FoeTests.player(helper);
        StringBuilder wrong = new StringBuilder();
        int last = 0;
        for (BossDef def : Bosses.ordered()) {
            int usual = BossCheck.level(def, BossMode.NORMAL);
            if (def.level() > usual || def.level() < last) wrong.append(def.id()).append(" es de nivel ").append(def.level()).append(" y se llega con ").append(usual).append("; ");
            last = def.level();

            FoeTests.at(p, 5);
            dress(p);
            MentorEntity boss = meet(helper, p, def);
            int early = blows(p, boss), level = NenCapabilityProvider.get(boss).getHunterLevel();
            double earlyBite = bite(p, boss);
            boss.discard();
            if (level != def.level()) wrong.append(def.id()).append(" baja al nivel ").append(level).append("; ");

            FoeTests.at(p, usual);
            boss = meet(helper, p, def);
            int plain = blows(p, boss);
            double plainBite = bite(p, boss);
            dress(p);
            int best = blows(p, boss);
            double bestBite = bite(p, boss);
            if (NenCapabilityProvider.get(boss).getHunterLevel() != usual) wrong.append(def.id()).append(" no crece con quien llega a su hora; ");
            boss.discard();
            MyHunterXH.LOGGER.info("EQUIPO {}: a nivel {} con diamante, {} golpes y cada uno suyo quita el {} %; con netherita encantada, {} y {} %; a nivel 5 con netherita encantada, {} y {} %",
                    def.id(), usual, plain, Math.round(100 * plainBite), best, Math.round(100 * bestBite), early, Math.round(100 * earlyBite));
            if (best < 40 || early < best) wrong.append(def.id()).append(" cae de ").append(best).append(" golpes, y a nivel 5 de ").append(early).append("; ");
        }
        p.server.getPlayerList().remove(p);
        if (!wrong.isEmpty()) helper.fail(wrong.toString());
        helper.succeed();
    }
}
