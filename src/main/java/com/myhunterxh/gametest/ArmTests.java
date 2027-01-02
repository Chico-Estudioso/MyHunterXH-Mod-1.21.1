package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.items.NenImbuedItem;
import com.myhunterxh.items.Origins;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.quimera.AlchemyRecipes;
import com.myhunterxh.weapon.Arm;
import com.myhunterxh.weapon.Bleeding;
import com.myhunterxh.weapon.Disarm;
import com.myhunterxh.weapon.Guard;
import com.myhunterxh.weapon.Venom;
import com.myhunterxh.weapon.Venoms;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static com.myhunterxh.gametest.TrickTests.look;
import static com.myhunterxh.gametest.TrickTests.mob;
import static com.myhunterxh.gametest.TrickTests.must;

/** Las cuatro armas y los cinco venenos: cada una hace lo suyo solo con el Shu puesto, lo que se quita vuelve, y ninguna pega más que una espada de las buenas. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ArmTests {

    private static final String FLOOR = "test_floor";
    /** Una espada de diamante: 7 de daño a 1,6 golpes por segundo. */
    private static final double DIAMOND = 7 * 1.6;
    /** Lo que tarda en estar entero el golpe de la más lenta, con margen. */
    private static final int READY = 30;

    private ArmTests() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    private static ServerPlayer player(GameTestHelper helper, double x, double z) {
        ServerPlayer p = TrickTests.player(helper, x, z);
        NenCapabilityProvider.get(p).setHatsuTreeUnlocked(true); // si no, en el primer segundo le ponen una Mesa de Alquimia en la mano
        return p;
    }

    /** Con el arma en la mano y, si acaso, el Shu puesto. El golpe hay que esperarlo: {@link #READY}. */
    private static ItemStack wield(ServerPlayer p, ItemStack arm, boolean coated) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setCurrentAura(cap.getMaxAura());
        if (coated && !NenImbuedItem.imbue(arm, cap, p.level().getGameTime())) throw new IllegalStateException("No se deja recubrir: " + arm);
        p.setItemInHand(InteractionHand.MAIN_HAND, arm);
        return p.getMainHandItem();
    }

    private static ItemStack wield(ServerPlayer p, Arm arm) { return wield(p, new ItemStack(arm.item()), true); }

    /** Un golpe entero, de los de verdad. Devuelve lo que le ha quitado. */
    private static float hit(ServerPlayer p, LivingEntity e) {
        look(p, e);
        e.invulnerableTime = 0;
        p.setOnGround(true); // sin nadie que mande sus pasos, el servidor no lo sabe
        float before = e.getHealth();
        p.attack(e);
        return before - e.getHealth();
    }

    private static void click(ServerPlayer p) { p.gameMode.useItem(p, p.level(), p.getMainHandItem(), InteractionHand.MAIN_HAND); }

    /** Vivo de verdad: se le puede empujar. Sin ganas de ir a ningún lado. */
    private static <T extends Mob> T loose(T mob) {
        mob.goalSelector.removeAllGoals(g -> true);
        mob.targetSelector.removeAllGoals(g -> true);
        mob.setNoAi(false);
        return mob;
    }

    private static void finish(GameTestHelper helper, ServerPlayer... who) {
        for (ServerPlayer p : who) p.server.getPlayerList().remove(p);
        helper.succeed();
    }

    // ── La lista ──────────────────────────────────────────────────────────────

    /** Ninguna pega más que una espada de diamante, ni contando lo que se sangra. Y todo se puede hacer y se sabe de dónde sale. */
    @GameTest(template = FLOOR, batch = "armas")
    public static void noneHitsHarder(GameTestHelper helper) {
        for (Arm arm : Arm.values()) {
            ItemStack stack = new ItemStack(arm.item());
            double[] of = {1, 4};
            stack.getAttributeModifiers().modifiers().forEach(m -> {
                if (m.attribute().is(Attributes.ATTACK_DAMAGE)) of[0] += m.modifier().amount();
                if (m.attribute().is(Attributes.ATTACK_SPEED)) of[1] += m.modifier().amount();
            });
            double extra = arm == Arm.GUADANA ? 1 + cfg().armBleedShare.get() : 1, all = of[0] * of[1] * extra;
            MyHunterXH.LOGGER.info(String.format(Locale.ROOT, "ARMA %s: %.0f de daño a %.2f por segundo; %.1f por segundo con lo suyo (espada de diamante, %.1f)", arm.id, of[0], of[1], all, DIAMOND));
            must(helper, Math.abs(of[0] - arm.damage) < 0.01 && Math.abs(of[1] - arm.speed) < 0.01, arm.id + " no pega lo que dice su ficha");
            must(helper, all <= DIAMOND * 1.02, arm.id + " pega " + all + " por segundo, más que una espada de diamante");
            must(helper, Origins.CRAFTED.contains(arm.id) && helper.getLevel().getRecipeManager().byKey(MyHunterXH.id(arm.id)).isPresent(), arm.id + " no se puede hacer");
        }
        for (Venom venom : Venom.values()) must(helper, AlchemyRecipes.byId("venom_" + venom.id) != null && AlchemyRecipes.byId("venom_" + venom.id).outputStack().is(venom.item()), "No hay receta de " + venom.id);
        helper.succeed();
    }

    // ── Guadaña ───────────────────────────────────────────────────────────────

    @GameTest(template = FLOOR, batch = "armas_guadana", timeoutTicks = 300)
    public static void theScytheBleeds(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1.5, 2.5);
        Mob foe = mob(helper, EntityType.HUSK, 4, 2.5, 1000), by = mob(helper, EntityType.HUSK, 4, 4, 1000), bones = mob(helper, EntityType.SKELETON, 1, 5.5, 1000);
        wield(p, new ItemStack(Arm.GUADANA.item()), false);
        float[] seen = new float[2];
        helper.runAfterDelay(READY, () -> {
            must(helper, hit(p, foe) > 0 && Bleeding.left(foe) == 0, "Sin Shu también sangra, o no llega");
            wield(p, p.getMainHandItem(), true);
        });
        helper.runAfterDelay(2 * READY, () -> {
            float dealt = hit(p, foe);
            seen[0] = Bleeding.left(foe);
            seen[1] = foe.getHealth();
            must(helper, Math.abs(seen[0] - dealt * cfg().armBleedShare.get()) < 0.1, "De " + dealt + " sangra " + seen[0]);
            must(helper, by.getHealth() < by.getMaxHealth() && Bleeding.left(by) > 0 && Bleeding.left(by) < seen[0], "No siega a quien está al lado: sangra " + Bleeding.left(by));
            must(helper, Arm.GUADANA.isUsed(NenCapabilityProvider.get(p)), "No se apunta que ya sabe usarla");
        });
        helper.runAfterDelay(3 * READY, () -> must(helper, hit(p, bones) > 0 && Bleeding.left(bones) == 0, "Los huesos sangran"));
        helper.runAfterDelay(2 * READY + cfg().armBleedSeconds.get() * 20 + 10, () -> {
            must(helper, Bleeding.left(foe) == 0 && Math.abs(seen[1] - foe.getHealth() - seen[0]) < 0.1, "Tenía que perder " + seen[0] + " y ha perdido " + (seen[1] - foe.getHealth()));
            // Por muchos cortes que lleve, no pasa de un tope.
            wield(p, Arm.GUADANA);
        });
        for (int k = 1; k <= 3; k++) helper.runAfterDelay(2 * READY + cfg().armBleedSeconds.get() * 20 + 10 + k * READY, () -> hit(p, foe));
        helper.runAfterDelay(2 * READY + cfg().armBleedSeconds.get() * 20 + 11 + 3 * READY, () -> {
            must(helper, Bleeding.left(foe) <= seen[0] * cfg().armBleedStacks.get() + 0.1, "Sangra sin tope: " + Bleeding.left(foe));
            finish(helper, p);
        });
    }

    // ── Katana ────────────────────────────────────────────────────────────────

    /** Parado a tiempo, no entra y el siguiente corte llega lejos. Tarde, por la espalda o sin Shu, entra entero. */
    @GameTest(template = FLOOR, batch = "armas_katana", timeoutTicks = 300)
    public static void theKatanaParries(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1.5, 2.5);
        Mob foe = mob(helper, EntityType.HUSK, 5.8, 2.5, 1000);
        wield(p, new ItemStack(Arm.KATANA.item()), false);
        click(p);
        must(helper, !p.isUsingItem(), "Sin Shu también se pone en guardia");
        wield(p, p.getMainHandItem(), true);
        look(p, foe);
        click(p);
        must(helper, p.isUsingItem(), "No se pone en guardia");
        helper.runAfterDelay(3, () -> {
            float mine = p.getHealth();
            p.hurt(p.damageSources().mobAttack(foe), 8);
            must(helper, p.getHealth() == mine && Guard.isReady(p) && !p.isUsingItem(), "No lo para");
            float theirs = foe.getHealth();
            p.swing(InteractionHand.MAIN_HAND);
            must(helper, foe.getHealth() < theirs && !Guard.isReady(p), "El corte no llega a cuatro bloques");
            float once = foe.getHealth();
            p.swing(InteractionHand.MAIN_HAND);
            must(helper, foe.getHealth() == once, "Sale un corte en cada golpe");
            must(helper, Arm.KATANA.isUsed(NenCapabilityProvider.get(p)), "No se apunta que ya sabe usarla");

            // Por la espalda.
            must(helper, p.getCooldowns().isOnCooldown(Arm.KATANA.item()), "Con el botón apretado volvería a subirla sola");
            p.getCooldowns().removeCooldown(Arm.KATANA.item());
            p.lookAt(EntityAnchorArgument.Anchor.EYES, p.getEyePosition().add(-5, 0, 0));
            click(p);
        });
        helper.runAfterDelay(6, () -> {
            float mine = p.getHealth();
            p.invulnerableTime = 0;
            p.hurt(p.damageSources().mobAttack(foe), 4);
            must(helper, p.getHealth() < mine && !Guard.isReady(p), "Para también lo que llega por detrás");
            p.releaseUsingItem();
            must(helper, p.getCooldowns().isOnCooldown(Arm.KATANA.item()), "Bajarla sin parar nada sale gratis");
        });
        helper.runAfterDelay(10 + cfg().armGuardWait.get(), () -> { look(p, foe); click(p); });
        helper.runAfterDelay(14 + cfg().armGuardWait.get() + cfg().armGuardWindow.get(), () -> {
            float mine = p.getHealth();
            p.invulnerableTime = 0;
            must(helper, p.isUsingItem(), "La guardia se baja sola");
            p.hurt(p.damageSources().mobAttack(foe), 4);
            must(helper, p.getHealth() < mine && !Guard.isReady(p), "Para por tenerla en alto, sin haberlo visto venir");
            finish(helper, p);
        });
    }

    // ── Cadena ────────────────────────────────────────────────────────────────

    @GameTest(template = FLOOR, batch = "armas_cadena", timeoutTicks = 400)
    public static void theChainBringsAndDisarms(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1, 2.5);
        Mob foe = loose(mob(helper, EntityType.HUSK, 6, 2.5, 1000));
        wield(p, Arm.CADENA);
        float[] life = new float[1];
        helper.runAfterDelay(5, () -> { look(p, foe); life[0] = foe.getHealth(); click(p); });
        helper.runAfterDelay(25, () -> {
            must(helper, foe.distanceTo(p) < 3.2 && foe.getHealth() < life[0], "No lo trae: está a " + foe.distanceTo(p));
            must(helper, Arm.CADENA.isUsed(NenCapabilityProvider.get(p)), "No se apunta que ya sabe usarla");
            foe.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            p.getCooldowns().removeCooldown(Arm.CADENA.item());
            p.setShiftKeyDown(true);
        });
        double[] hits = new double[1];
        helper.runAfterDelay(30, () -> { hits[0] = foe.getAttributeValue(Attributes.ATTACK_DAMAGE); look(p, foe); click(p); });
        helper.runAfterDelay(40, () -> {
            must(helper, foe.getMainHandItem().isEmpty() && Disarm.isDisarmed(foe) && foe.getAttributeValue(Attributes.ATTACK_DAMAGE) < hits[0], "No se la quita");
            p.setShiftKeyDown(false);
        });
        helper.runAfterDelay(45 + cfg().armDisarmTicks.get(), () -> {
            must(helper, foe.getMainHandItem().is(Items.IRON_SWORD) && !Disarm.isDisarmed(foe) && Math.abs(foe.getAttributeValue(Attributes.ATTACK_DAMAGE) - hits[0]) < 0.01, "No le vuelve lo suyo");
            finish(helper, p);
        });
    }

    /** A otra persona no se le cae nada: va a su mochila. Y quien muere sin lo suyo lo recupera antes de soltar lo que lleve. */
    @GameTest(template = FLOOR, batch = "armas_cadena_persona", timeoutTicks = 200)
    public static void nothingIsLost(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1, 2.5), other = player(helper, 5, 2.5);
        Mob foe = mob(helper, EntityType.HUSK, 5, 5.5, 20);
        foe.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
        foe.setDropChance(EquipmentSlot.MAINHAND, 2);
        other.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        wield(p, Arm.CADENA);
        p.setShiftKeyDown(true);
        helper.runAfterDelay(5, () -> { look(p, other); click(p); });
        helper.runAfterDelay(20, () -> {
            must(helper, other.getMainHandItem().isEmpty() && other.getInventory().countItem(Items.IRON_SWORD) == 1, "La espada de la otra persona no está en su mochila");
            p.getCooldowns().removeCooldown(Arm.CADENA.item());
            look(p, foe);
            click(p);
        });
        helper.runAfterDelay(35, () -> {
            must(helper, Disarm.isDisarmed(foe), "No desarma");
            foe.hurt(p.damageSources().playerAttack(p), 1000);
        });
        helper.runAfterDelay(40, () -> {
            must(helper, !helper.getLevel().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(12), i -> i.getItem().is(Items.DIAMOND_SWORD)).isEmpty(), "Lo que llevaba se pierde con quien muere desarmado");
            finish(helper, p, other);
        });
    }

    // ── Abanico ───────────────────────────────────────────────────────────────

    @GameTest(template = FLOOR, batch = "armas_abanico", timeoutTicks = 300)
    public static void theFanTurnsAndPushes(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1, 2.5);
        Mob foe = loose(mob(helper, EntityType.HUSK, 3, 2.5, 1000)), archer = mob(helper, EntityType.SKELETON, 6, 4.5, 1000);
        wield(p, Arm.ABANICO);
        p.fallDistance = 10;
        p.setOnGround(false);
        look(p, archer);
        click(p);
        must(helper, p.isUsingItem(), "No se abre");
        Arrow arrow = new Arrow(helper.getLevel(), archer, new ItemStack(Items.ARROW), null);
        arrow.setPos(p.getEyePosition().add(p.getLookAngle().scale(2.2)));
        arrow.setDeltaMovement(p.getLookAngle().scale(-0.4));
        helper.getLevel().addFreshEntity(arrow);
        helper.runAfterDelay(4, () -> {
            must(helper, arrow.getOwner() == p, "No devuelve la flecha");
            must(helper, p.fallDistance < 1, "No frena la caída: lleva " + p.fallDistance);
            must(helper, Arm.ABANICO.isUsed(NenCapabilityProvider.get(p)), "No se apunta que ya sabe usarlo");
        });
        float[] far = new float[1];
        helper.runAfterDelay(30, () -> {
            look(p, foe);
            far[0] = foe.distanceTo(p);
            p.releaseUsingItem();
        });
        helper.runAfterDelay(45, () -> {
            must(helper, foe.distanceTo(p) > far[0] + 1.5, "La ráfaga lo mueve de " + far[0] + " a " + foe.distanceTo(p));
            must(helper, p.getCooldowns().isOnCooldown(Arm.ABANICO.item()), "La ráfaga no tiene espera");
            finish(helper, p);
        });
    }

    // ── Venenos ───────────────────────────────────────────────────────────────

    /** Cada uno hace lo suyo, se gasta al entrar y no entra dos veces seguidas. El lento no se nota hasta que llega, y trae los otros cuatro. */
    @GameTest(template = FLOOR, batch = "armas_venenos", timeoutTicks = 600)
    public static void everyVenomBites(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1.5, 2.5);
        INenCapability cap = NenCapabilityProvider.get(p);
        Mob[] foes = new Mob[Venom.values().length];
        for (Venom venom : Venom.values()) helper.runAfterDelay(1 + venom.ordinal() * (READY + 5), () -> {
            foes[venom.ordinal()] = mob(helper, ModWorldNpcs.CAZADOR_RENEGADO.get(), 3.5, 2.5, 1000);
            FoeGrowth.meet((WorldNpcEntity) foes[venom.ordinal()], p); // que se mida ya con él: si no, lo hace al primer golpe y le cambia el aura
            INenCapability theirs = NenCapabilityProvider.get(foes[venom.ordinal()]);
            theirs.setNenUnlocked(true);
            theirs.setMaxAura(500);
            theirs.setCurrentAura(500);
            // Del frasco al arma: el frasco en una mano y el arma en la otra.
            p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.IRON_SWORD));
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(venom.item()));
            click(p);
            ItemStack blade = p.getOffhandItem();
            must(helper, Venoms.on(blade) == venom && Venoms.hitsLeft(blade) == cfg().venomHits.get() && p.getMainHandItem().is(Items.GLASS_BOTTLE), "El frasco de " + venom.id + " no impregna");
            p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            p.setItemInHand(InteractionHand.MAIN_HAND, blade);
        });
        for (Venom venom : Venom.values()) helper.runAfterDelay(1 + venom.ordinal() * (READY + 5) + READY, () -> {
            Mob foe = foes[venom.ordinal()];
            INenCapability theirs = NenCapabilityProvider.get(foe);
            float aura = theirs.getCurrentAura();
            hit(p, foe);
            must(helper, Venoms.hitsLeft(p.getMainHandItem()) == cfg().venomHits.get() - 1, venom.id + ": no se gasta");
            must(helper, venom.isUsed(cap), venom.id + ": no se apunta que lo ha probado");
            must(helper, !Venoms.enter(p, foe, venom), venom.id + ": entra dos veces seguidas");
            boolean slow = foe.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), blind = foe.hasEffect(MobEffects.BLINDNESS), hush = foe.hasEffect(ModEffects.FORCED_ZETSU), dry = aura - theirs.getCurrentAura() > theirs.getMaxAura() * 0.04;
            MyHunterXH.LOGGER.info("VENENO {}: frena {}, ciega {}, corta {}, aura de {} a {}", venom.id, slow, blind, hush, aura, theirs.getCurrentAura());
            must(helper, slow == (venom == Venom.ESPESO) && blind == (venom == Venom.TINTA) && hush == (venom == Venom.SILENCIO) && dry == (venom == Venom.SANGUIJUELA), venom.id + " no hace lo suyo, o hace lo de otro");
            must(helper, venom.isLate() == Venoms.isWaiting(foe), venom.id + ": mal esperado");
            if (!venom.isLate()) foe.discard();
        });
        int late = 1 + Venom.LENTO.ordinal() * (READY + 5) + READY;
        helper.runAfterDelay(late + cfg().venomWait.get() + 5, () -> {
            Mob foe = foes[Venom.LENTO.ordinal()];
            must(helper, foe.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) && foe.hasEffect(MobEffects.BLINDNESS) && foe.hasEffect(ModEffects.FORCED_ZETSU), "El lento no trae lo de los demás");
            must(helper, foe.getEffect(MobEffects.MOVEMENT_SLOWDOWN).getDuration() > cfg().venomSlow.get(), "El lento no dura más que los otros");
            finish(helper, p);
        });
    }

    /** A quien no tiene sangre no le hace nada, ni gasta el arma. El Ko no lo mete. Y a quien crece tomándolo le entra la mitad. */
    @GameTest(template = FLOOR, batch = "armas_venenos_no", timeoutTicks = 200)
    public static void someShrugItOff(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1.5, 2.5), zoldyck = player(helper, 5.5, 5.5);
        Mob bones = mob(helper, EntityType.SKELETON, 3.5, 2.5, 1000), foe = mob(helper, EntityType.PILLAGER, 1.5, 5, 1000);
        ItemStack blade = new ItemStack(Items.IRON_SWORD);
        Venoms.coat(blade, Venom.ESPESO);
        p.setItemInHand(InteractionHand.MAIN_HAND, blade);
        NenCapabilityProvider.get(zoldyck).setHunterClan(HunterClan.ZOLDYCK);
        must(helper, Math.abs(Venom.share(zoldyck) - cfg().venomUsedTo.get()) < 0.001 && Venom.share(foe) == 1, "El linaje Zoldyck no está hecho a los venenos");
        must(helper, !Venoms.takes(new ItemStack(Items.BREAD)) && !Venoms.takes(new ItemStack(Venom.TINTA.item())) && Arrays.stream(Arm.values()).allMatch(a -> Venoms.takes(new ItemStack(a.item()))), "Se unta lo que no es");
        helper.runAfterDelay(READY, () -> {
            hit(p, bones);
            must(helper, Venoms.hitsLeft(p.getMainHandItem()) == cfg().venomHits.get() && !bones.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Envenena a un esqueleto");
        });
        helper.runAfterDelay(2 * READY, () -> {
            NenCapabilityProvider.get(p).setKoArmed(true);
            hit(p, foe);
            must(helper, !foe.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Un Ko con el arma también envenena");
        });
        helper.runAfterDelay(3 * READY, () -> {
            hit(p, foe);
            must(helper, foe.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Sin Ko no envenena");
            finish(helper, p, zoldyck);
        });
    }

    /** La misión dice cuáles faltan y los venenos salen cuando ya sabe usar un arma. */
    @GameTest(template = FLOOR, batch = "armas")
    public static void theMissionFollows(GameTestHelper helper) {
        ServerPlayer p = player(helper, 3.5, 2.5);
        INenCapability cap = NenCapabilityProvider.get(p);
        must(helper, kinds(cap).stream().noneMatch(e -> e.kind() == MissionLog.Kind.VENOMS), "Habla de venenos a quien no ha usado un arma");
        cap.setArmsUsed(1 << Arm.KATANA.ordinal());
        MissionLog.Entry arms = kinds(cap).stream().filter(e -> e.kind() == MissionLog.Kind.ARMS).findFirst().orElse(null);
        must(helper, arms != null && arms.have() == 1 && arms.need() == 4, "La misión de las armas no cuenta: " + arms);
        must(helper, kinds(cap).stream().anyMatch(e -> e.kind() == MissionLog.Kind.VENOMS), "No dice nada de los venenos");
        must(helper, new ItemStack(Arm.ABANICO.item()).getHoverName().getString().length() > 2, "Sin nombre");
        finish(helper, p);
    }

    private static List<MissionLog.Entry> kinds(INenCapability cap) { return MissionLog.of(cap, MissionLog.Live.NONE); }
}
