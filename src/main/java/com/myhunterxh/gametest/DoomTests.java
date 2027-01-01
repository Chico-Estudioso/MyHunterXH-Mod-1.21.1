package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.BossDef;
import com.myhunterxh.boss.Bosses;
import com.myhunterxh.boss.fight.BossKit;
import com.myhunterxh.boss.fight.Doom;
import com.myhunterxh.boss.fight.Move;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CalamityForm;
import com.myhunterxh.giant.GiantKind;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.technique.Stances;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

import static com.myhunterxh.gametest.TrickTests.must;

/** Los golpes letales: tumban de verdad, se lleve lo que se lleve, y cada uno tiene su nombre, cómo librarse y tiempo de sobra. Que se puedan esquivar lo juegan {@link BossCheck}, {@link ExpeditionCheck} y {@link GiantTests}. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DoomTests {

    private static final String FLOOR = "test_floor";
    /** Lo menos que puede avisar uno, en ticks. */
    private static final int LEAST = 50;
    /** Lo que cabe en la pantalla debajo del nombre. */
    private static final int LONGEST = 36;

    private DoomTests() {}

    @GameTest(template = FLOOR, batch = "letal", timeoutTicks = 200)
    public static void nothingStopsIt(GameTestHelper helper) {
        ServerPlayer p = ready(helper);
        float had = p.getHealth();
        Doom.tumble(p, p.damageSources().magic());
        must(helper, p.isDeadOrDying(), "Con Ken, netherita, Resistancia y absorción, un golpe letal le deja " + p.getHealth() + " de " + had);
        helper.runAfterDelay(2, () -> {
            helper.getLevel().getServer().getPlayerList().remove(p);
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR, batch = "letal_totem", timeoutTicks = 200)
    public static void aTotemStillSaves(GameTestHelper helper) {
        ServerPlayer p = ready(helper);
        p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        Doom.tumble(p, p.damageSources().magic());
        must(helper, p.isAlive() && p.getOffhandItem().isEmpty(), "El Tótem de la Inmortalidad no salva de un golpe letal");
        helper.getLevel().getServer().getPlayerList().remove(p);
        helper.succeed();
    }

    @GameTest(template = FLOOR, batch = "letal_fichas")
    public static void everyOneIsExplained(GameTestHelper helper) {
        List<String> ids = new ArrayList<>(), wrong = new ArrayList<>();
        for (CalamityForm form : CalamityForm.values()) ids.add(form.id);
        for (GiantKind kind : GiantKind.values()) ids.add(kind.id);
        for (BossDef def : Bosses.ordered()) {
            ids.add(def.id());
            List<Move> kills = BossKit.of(def.id()).moves().stream().filter(Move::isDoom).toList();
            if (kills.size() != 1) wrong.add(def.id() + " tiene " + kills.size() + " golpes letales");
            for (Move m : kills) if (m.doom() < LEAST) wrong.add(def.id() + " avisa el suyo solo " + m.doom() + " ticks");
        }
        for (String id : ids) {
            String key = "doom.myhunterxh." + id, how = Language.getInstance().getOrDefault(key + ".how", "");
            if (!Language.getInstance().has(key) || how.isEmpty()) wrong.add(id + " no dice cómo se llama o cómo librarse");
            if (how.length() > LONGEST) wrong.add("«" + how + "» no cabe");
        }
        must(helper, wrong.isEmpty(), "Golpes letales: " + wrong);
        helper.succeed();
    }

    /** Alguien con todo lo que para golpes. */
    private static ServerPlayer ready(GameTestHelper helper) {
        ServerPlayer p = TrickTests.player(helper, 3.5, 3.5);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHunterXP(NenProgression.xpForLevel(100));
        NenProgression.recalculate(cap);
        cap.setCurrentAura(cap.getMaxAura());
        Stances.enter(p, cap, NenTechnique.KEN);
        Item[] gear = {Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < gear.length; i++) p.setItemSlot(slots[i], new ItemStack(gear[i]));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 3));
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 4));
        p.setHealth(p.getMaxHealth());
        must(helper, NenConfig.COMMON.doomShare.get() > 1, "La prueba de otro ha dejado los golpes letales sin fuerza: " + NenConfig.COMMON.doomShare.get());
        return p;
    }
}
