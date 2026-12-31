package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CandidateEntity;
import com.myhunterxh.entity.NeteroEntity;
import com.myhunterxh.exam.ExamPhase;
import com.myhunterxh.exam.HunterExam;
import com.myhunterxh.exam.QuestionBank;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenExamQuizPacket;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import com.myhunterxh.story.ExamKit;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * El Examen entero, jugado con cada equipo: de aquí sale lo que aconsejan {@link ExamKit} y el Examinador. Quien lo juega pega cuando el arma está lista,
 * come entre oleadas o cuando le queda poca vida, y no esquiva: una persona lo hará algo mejor. Falla si el consejo deja de ser verdad. Mirar sus líneas {@code EXAMEN}.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ExamCheck {

    /** Lejos de las demás pruebas, y unos de otros: cada arena ocupa treinta bloques. */
    private static final int FAR = 12_000, APART = 128, TIMEOUT = 6_000;
    private static final int EAT = 32, INNER = 13;

    private static final Item[] LEATHER = {Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS},
            IRON = {Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS},
            DIAMOND = {Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS};

    /** Con qué se presenta: arma, armadura, escudo, manzanas doradas y raza. Lleva además la comida, o el hierro, que se aconseja. */
    private enum Kit {
        CUERO(Items.STONE_SWORD, LEATHER, true, 0, Race.HUMANA),
        HIERRO_ESCUDO(Items.IRON_SWORD, IRON, true, 0, Race.HUMANA),
        HIERRO_MANZANAS(Items.IRON_SWORD, IRON, false, 3, Race.HUMANA),
        HIERRO_COMPLETO(Items.IRON_SWORD, IRON, true, 3, Race.HUMANA),
        AUTOMATA_HIERRO(Items.IRON_SWORD, IRON, true, 3, Race.AUTOMATA),
        AUTOMATA_DIAMANTE(Items.IRON_SWORD, DIAMOND, false, 0, Race.AUTOMATA),
        DIAMANTE(Items.IRON_SWORD, DIAMOND, false, 0, Race.HUMANA),
        DIAMANTE_ESCUDO(Items.DIAMOND_SWORD, DIAMOND, true, 0, Race.HUMANA);

        final Item sword;
        final Item[] armor;
        final boolean shield;
        final int golden;
        final Race race;

        int food() { return race == Race.AUTOMATA ? NenConfig.COMMON.examKitIron.get() : NenConfig.COMMON.examKitFood.get(); }

        Kit(Item sword, Item[] armor, boolean shield, int golden, Race race) {
            this.sword = sword;
            this.armor = armor;
            this.shield = shield;
            this.golden = golden;
            this.race = race;
        }
    }

    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    /** Alguien que se presenta. */
    private static final class Try {
        final Kit kit;
        final ServerLevel level;
        final BlockPos at;
        final ServerPlayer p;
        final ExamKit.Verdict verdict;
        int food, golden, eating, swing, time, wave, fought;
        float lost, health;
        boolean asked, done, passed, clear = true;
        String where = "el test";

        Try(GameTestHelper helper, int place, Kit kit) {
            this.kit = kit;
            this.food = kit.food();
            this.golden = kit.golden;
            level = helper.getLevel();
            BlockPos flat = new BlockPos(FAR + place * APART, 0, FAR);
            hold(flat, true);
            level.getChunk(flat);
            at = flat.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, flat.getX(), flat.getZ()));
            p = MockPlayers.connect(level);
            p.setGameMode(GameType.SURVIVAL);
            p.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            level.getChunkSource().move(p);
            MockPlayers.ready(p);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(kit.sword));
            if (kit.shield) p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
            for (int i = 0; i < WORN.length; i++) p.setItemSlot(WORN[i], new ItemStack(kit.armor[i]));
            if (kit.race != Race.HUMANA) Races.become(p, kit.race, HunterClan.NONE);
            p.getInventory().add(new ItemStack(kit.race == Race.AUTOMATA ? Items.IRON_INGOT : Items.COOKED_BEEF, food));
            if (golden > 0) p.getInventory().add(new ItemStack(Items.GOLDEN_APPLE, golden));
            p.doTick(); // para que cuente lo que lleva puesto
            verdict = ExamKit.verdict(p);
            health = p.getHealth();
            HunterExam.get().begin(p);
        }

        void hold(BlockPos c, boolean on) {
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, on);
        }

        INenCapability cap() { return NenCapabilityProvider.get(p); }

        void tick() {
            if (done) return;
            time++;
            p.setOnGround(true);
            p.doTick();
            if (!asked) {
                quiz();
                return;
            }
            lost += Math.max(0, health - p.getHealth());
            health = p.getHealth();
            if (!HunterExam.get().isInExam(p.getUUID())) {
                done = true;
                passed = cap().isExamCompleted();
                return;
            }
            if (cap().getExamPhase() == ExamPhase.INGENUITY.getIndex()) {
                where = "el taller";
                for (Item made : List.of(Items.TORCH, Items.WOODEN_PICKAXE, Items.STONE_AXE, Items.LADDER, Items.CHEST, Items.SHIELD, Items.BOW, Items.BREAD, Items.STONE_SWORD)) {
                    p.getInventory().add(new ItemStack(made));
                }
                return;
            }
            fight();
        }

        /** El test llega cuando el Examinador acaba de hablar. Se lo sabe entero. */
        private void quiz() {
            for (Object sent : ((EmbeddedChannel) p.connection.getConnection().channel()).outboundMessages()) {
                if (!(sent instanceof ClientboundCustomPayloadPacket packet && packet.payload() instanceof OpenExamQuizPacket quiz)) continue;
                asked = true;
                HunterExam.get().receiveAnswers(p, quiz.questionIds().stream().map(id -> QuestionBank.get(id).answer()).toList());
                return;
            }
        }

        private void fight() {
            List<LivingEntity> foes = new ArrayList<>(level.getEntitiesOfClass(CandidateEntity.class, new AABB(at).inflate(18, 8, 18), LivingEntity::isAlive));
            boolean waves = !foes.isEmpty();
            if (waves && clear) where = "la oleada " + ++wave;
            clear = !waves;
            if (!waves) foes.addAll(level.getEntitiesOfClass(NeteroEntity.class, new AABB(at).inflate(18, 8, 18), LivingEntity::isAlive));
            if (!waves && !foes.isEmpty()) where = "el duelo con Netero";
            LivingEntity foe = foes.stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
            swing++;
            if (eating > 0) {
                if (--eating == 0) bite();
                return;
            }
            if (kit.race == Race.AUTOMATA) repair();
            boolean hungry = kit.race != Race.AUTOMATA && p.getFoodData().needsFood();
            if (golden > 0 && p.getHealth() < 10 && p.getAbsorptionAmount() <= 0 || food > 0 && hungry && (foe == null && p.getHealth() < p.getMaxHealth() || p.getHealth() < 9)) {
                p.stopUsingItem();
                eating = EAT;
                return;
            }
            // Con escudo se pone de espaldas a una esquina: así los tiene a todos delante.
            Vec3 want = kit.shield ? new Vec3(at.getX() + 0.5 + INNER, at.getY(), at.getZ() + 0.5 + INNER) : foe == null ? p.position() : foe.position();
            Vec3 to = want.subtract(p.position()).multiply(1, 0, 1);
            if (to.length() > (kit.shield ? 0.3 : 2.2)) {
                Vec3 next = p.position().add(to.normalize().scale(Math.min(0.25, to.length())));
                p.setPos(Mth.clamp(next.x, at.getX() - INNER, at.getX() + 1 + INNER), at.getY(), Mth.clamp(next.z, at.getZ() - INNER, at.getZ() + 1 + INNER));
            }
            if (foe == null) return;
            fought++;
            p.lookAt(EntityAnchorArgument.Anchor.EYES, foe.getEyePosition());
            if (p.getAttackStrengthScale(0.5F) >= 1 && p.distanceTo(foe) <= 3 && swing > 4) {
                p.stopUsingItem();
                p.attack(foe);
                swing = 0;
            } else if (kit.shield && !p.isUsingItem() && swing > 1) {
                p.startUsingItem(InteractionHand.OFF_HAND);
            }
        }

        /** Un autómata no come: se repara con hierro, que no le para. */
        private void repair() {
            if (food <= 0 || p.getHealth() > p.getMaxHealth() * 0.85F || p.getCooldowns().isOnCooldown(Items.IRON_INGOT)) return;
            ItemStack sword = p.getMainHandItem();
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_INGOT));
            CommonHooks.onItemRightClick(p, InteractionHand.MAIN_HAND);
            p.setItemInHand(InteractionHand.MAIN_HAND, sword);
            food--;
        }

        /** En apuros, una manzana dorada, si le queda; si no, un filete. */
        private void bite() {
            boolean apple = golden > 0 && p.getHealth() < 10;
            new ItemStack(apple ? Items.GOLDEN_APPLE : Items.COOKED_BEEF).finishUsingItem(level, p);
            if (apple) golden--;
            else food--;
        }

        String line() {
            return String.format(Locale.ROOT, "EXAMEN %s (%s): %s, %d s peleando, le quitan %d de vida y come %d veces y %d manzanas", kit.name().toLowerCase(Locale.ROOT).replace('_', ' '),
                    verdict, passed ? "aprueba" : "cae en " + where, fought / 20, Math.round(lost), kit.food() - food, kit.golden - golden);
        }

        void bye() {
            p.server.getPlayerList().remove(p); // al irse se devuelve el terreno
            hold(at, false);
        }
    }

    private static final int EACH = 6;

    /** Quien va como se aconseja aprueba casi siempre, y a quien se le dice que todavía no, no le engañan. */
    @GameTest(template = "test_floor", batch = "exam", timeoutTicks = TIMEOUT)
    public static void theAdviceIsTrue(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<Try> all = new ArrayList<>();
        for (Kit kit : Kit.values()) for (int i = 0; i < EACH; i++) all.add(new Try(helper, all.size(), kit));
        boolean[] told = {false};
        helper.onEachTick(() -> {
            if (told[0]) return;
            all.forEach(Try::tick);
            boolean late = helper.getTick() == TIMEOUT - 100;
            if (!late && !all.stream().allMatch(t -> t.done)) return;
            told[0] = true;
            all.forEach(t -> MyHunterXH.LOGGER.info("{}{}", t.line(), t.done ? "" : " SIN ACABAR"));
            all.forEach(Try::bye);
            List<String> wrong = new ArrayList<>();
            for (Kit kit : Kit.values()) {
                List<Try> with = all.stream().filter(t -> t.kit == kit).toList();
                long passed = with.stream().filter(t -> t.passed).count();
                ExamKit.Verdict said = with.getFirst().verdict;
                MyHunterXH.LOGGER.info("EXAMEN {} ({}): aprueba {} de {}", kit.name().toLowerCase(Locale.ROOT).replace('_', ' '), said, passed, EACH);
                if (said == ExamKit.Verdict.LISTO && passed * 2 < EACH || said == ExamKit.Verdict.VERDE && passed * 2 > EACH) wrong.add(kit + " va " + said + " y aprueba " + passed);
            }
            helper.assertFalse(late, "Algún examen no se acaba");
            helper.assertTrue(wrong.isEmpty(), "El consejo no es verdad: " + wrong);
            helper.succeed();
        });
    }
}
