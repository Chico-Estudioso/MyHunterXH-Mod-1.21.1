package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CandidateEntity;
import com.myhunterxh.entity.NeteroEntity;
import com.myhunterxh.exam.ExamPhase;
import com.myhunterxh.exam.HunterExam;
import com.myhunterxh.exam.QuestionBank;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenExamQuizPacket;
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
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * El Examen entero, jugado con cada equipo: de aquí sale lo que aconsejan {@link ExamKit} y el Examinador. Quien lo juega pega cuando el arma está lista,
 * come entre oleadas o cuando le queda poca vida, y no esquiva: una persona lo hará algo mejor. Mirar sus líneas {@code EXAMEN}.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ExamCheck {

    /** Lejos de las demás pruebas, y unos de otros: cada arena ocupa treinta bloques. */
    private static final int FAR = 12_000, APART = 128, TIMEOUT = 6_000;
    private static final int EAT = 32, INNER = 13;

    private enum Kit {
        CUERO(Items.STONE_SWORD, false, 8, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS),
        HIERRO(Items.IRON_SWORD, false, 8, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS),
        HIERRO_MANZANAS(Items.IRON_SWORD, true, 8, 3, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS),
        HIERRO_ESCUDO(Items.IRON_SWORD, true, 8, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS),
        DIAMANTE(Items.DIAMOND_SWORD, false, 8, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS),
        DIAMANTE_ESCUDO(Items.DIAMOND_SWORD, true, 8, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);

        final Item sword;
        final boolean shield;
        final int food, golden;
        final Item[] armor;

        Kit(Item sword, boolean shield, int food, Item... armor) { this(sword, shield, food, 0, armor); }

        Kit(Item sword, boolean shield, int food, int golden, Item... armor) {
            this.sword = sword;
            this.shield = shield;
            this.food = food;
            this.golden = golden;
            this.armor = armor;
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
            this.food = kit.food;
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
            p.getInventory().add(new ItemStack(Items.COOKED_BEEF, food));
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
            boolean hungry = p.getFoodData().needsFood();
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

        /** En apuros, una manzana dorada, si le queda; si no, un filete. */
        private void bite() {
            boolean apple = golden > 0 && p.getHealth() < 10;
            new ItemStack(apple ? Items.GOLDEN_APPLE : Items.COOKED_BEEF).finishUsingItem(level, p);
            if (apple) golden--;
            else food--;
        }

        String line() {
            return String.format(Locale.ROOT, "EXAMEN %s (%s): %s, %d s peleando, le quitan %d de vida y come %d veces y %d manzanas", kit.name().toLowerCase(Locale.ROOT).replace('_', ' '),
                    verdict, passed ? "aprueba" : "cae en " + where, fought / 20, Math.round(lost), kit.food - food, kit.golden - golden);
        }

        void bye() {
            p.server.getPlayerList().remove(p); // al irse se devuelve el terreno
            hold(at, false);
        }
    }

    private static final int EACH = 3;

    /** Una arena distinta, para comparar: descanso entre oleadas, rivales de más en cada una y cuánto más pega cada una. */
    private enum Arena {
        AHORA(3, 2, 1.0), DESCANSO(10, 2, 1.0), MENOS_RIVALES(10, 1, 1.0), MENOS_GOLPE(10, 2, 0.6), SUAVE(10, 1, 0.6);

        final int rest, base;
        final double more;

        Arena(int rest, int base, double more) {
            this.rest = rest;
            this.base = base;
            this.more = more;
        }

        void set() {
            NenConfig.COMMON.examWaveRestSeconds.set(rest);
            NenConfig.COMMON.examArenaBaseMobsPerWave.set(base);
            NenConfig.COMMON.examMobAttackPerWave.set(more);
        }
    }

    /** Mide el Examen con cada equipo en cada arena. */
    @GameTest(template = "test_floor", batch = "exam", timeoutTicks = TIMEOUT * 5)
    public static void theAdviceIsTrue(GameTestHelper helper) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        List<Try> all = new ArrayList<>();
        int[] round = {0, 0};
        helper.onEachTick(() -> {
            if (round[0] >= Arena.values().length) return;
            Arena arena = Arena.values()[round[0]];
            if (all.isEmpty()) {
                arena.set();
                for (Kit kit : Kit.values()) for (int i = 0; i < EACH; i++) all.add(new Try(helper, all.size(), kit));
            }
            all.forEach(Try::tick);
            if (!all.stream().allMatch(t -> t.done) && ++round[1] < TIMEOUT - 100) return;
            all.forEach(t -> MyHunterXH.LOGGER.info("{} [{}]{}", t.line(), arena, t.done ? "" : " SIN ACABAR"));
            all.forEach(Try::bye);
            all.clear();
            round[0]++;
            round[1] = 0;
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(round[0] >= Arena.values().length, "Faltan arenas por medir");
            Arena.AHORA.set();
        });
    }
}
