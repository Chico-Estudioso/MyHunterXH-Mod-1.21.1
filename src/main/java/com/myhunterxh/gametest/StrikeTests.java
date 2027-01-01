package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.clash.Rhythm;
import com.myhunterxh.hatsu.strike.AuraNodes;
import com.myhunterxh.hatsu.strike.Burrow;
import com.myhunterxh.hatsu.strike.EightNodes;
import com.myhunterxh.hatsu.strike.Embers;
import com.myhunterxh.hatsu.strike.Series;
import com.myhunterxh.hatsu.strike.Torn;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.party.Duels;
import com.myhunterxh.party.Parties;
import com.myhunterxh.race.Races;
import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.tomb.TombPlan;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/** Los Hatsus que se pelean con el cuerpo: cómo se paran, lo que cuestan y lo que no pueden hacer. Lo que hacen al lanzarlos lo mira {@code HatsuTests}. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class StrikeTests {

    private static final String FLOOR = "test_floor", BATCH = "strikes";
    private static final int FAR = -97_000, APART = 512;

    private StrikeTests() {}

    /** Una escena en un llano, tick a tick desde que el terreno está en marcha. */
    private static final class Scene extends Walker {
        private final Map<Integer, Runnable> plan = new TreeMap<>();
        private final List<ServerPlayer> others = new ArrayList<>();
        private final List<Mob> foes = new ArrayList<>();
        private Runnable always = () -> {};
        int t;

        Scene(GameTestHelper helper, int place) {
            super(helper, new BlockPos(FAR, 0, FAR + APART * place), 40, HunterRole.HUNTER);
            level.getServer().setPvpAllowed(true);
            p.getInventory().clearContent();
            cap().setHatsuTreeUnlocked(true); // si no, al primer segundo le cae en la mano una mesa de alquimia
            for (String id : List.of("whirl_kick", "ember_fists", "eight_nodes", "node_fist", "sixty_four", "aura_whirl", "aura_scalpel", "mole")) cap().learnHatsu(id);
            stand(0, 0);
        }

        Scene on(int tick, Runnable what) {
            plan.put(tick, what);
            return this;
        }

        @Override void begin() {}

        @Override
        void tick() {
            if (t == 0 && !level.isPositionEntityTicking(at)) return;
            t++;
            others.forEach(ServerPlayer::doTick);
            always.run();
            Runnable now = plan.remove(t);
            if (now != null) now.run();
            if (!plan.isEmpty()) return;
            foes.forEach(Mob::discard);
            others.forEach(o -> {
                Parties.of(o.server).leave(o);
                o.server.getPlayerList().remove(o);
            });
            finish();
        }

        Mob foe(double dx, double dy, double dz) {
            Mob mob = Objects.requireNonNull(EntityType.HUSK.create(level));
            mob.setPos(mid.add(dx, dy, dz));
            mob.setNoAi(true);
            mob.setNoGravity(true);
            mob.setPersistenceRequired();
            Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(1000);
            mob.setHealth(1000);
            level.addFreshEntity(mob);
            foes.add(mob);
            return mob;
        }

        ServerPlayer mate(double dx, double dz) {
            ServerPlayer o = HappeningTests.join(helper, 40);
            o.getInventory().clearContent();
            o.setPos(mid.add(dx, 0, dz));
            others.add(o);
            return o;
        }

        void look(Vec3 to) { p.lookAt(EntityAnchorArgument.Anchor.EYES, to); }
        void look(LivingEntity e) { look(e.getBoundingBox().getCenter()); }

        /** Lo pulsa con el aura entera y sin recarga. Devuelve si ha llegado a gastar algo. */
        boolean use(String id) {
            cap().setHatsuCooldown(id, 0);
            cap().setCurrentAura(cap().getMaxAura());
            HatsuTests.press(p, Objects.requireNonNull(HatsuRegistry.get(id)), false);
            return cap().getCurrentAura() < cap().getMaxAura() - 0.5F;
        }
    }

    private static INenCapability cap(ServerPlayer p) { return NenCapabilityProvider.get(p); }

    // ── A quién ───────────────────────────────────────────────────────────────

    /** Con alguien de tu grupo delante, los que apuntan no gastan nada y los que alcanzan a todos no le tocan. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void yourOwnAreLeftAlone(GameTestHelper helper) {
        Scene s = new Scene(helper, 0);
        ServerPlayer mate = s.mate(0, 2);
        float[] whole = new float[1];
        s.on(2, () -> {
            Parties.of(s.p.server).invite(s.p, mate);
            Parties.of(s.p.server).accept(mate);
            whole[0] = mate.getHealth();
            s.look(mate);
            for (String id : List.of("whirl_kick", "node_fist", "sixty_four", "aura_scalpel")) s.check(!s.use(id), id + " se gasta contra alguien del grupo");
            s.check(s.use("aura_whirl"), "aura_whirl no sale");
        }).on(50, () -> {
            s.check(mate.position().distanceTo(s.mid.add(0, 0, 2)) < 0.6, "El remolino aparta a alguien del grupo");
            s.check(s.use("mole"), "mole no sale");
        }).on(54, () -> s.p.setPos(mate.position().add(0, 0, 0.3))).on(56, () -> {
            s.use("mole");
            s.check(!Burrow.isUnder(s.p), "El segundo toque no lo saca");
            s.check(mate.getHealth() >= whole[0], "Le hace daño a alguien del grupo: " + mate.getHealth());
        });
        s.run();
    }

    // ── Patada de remolino ────────────────────────────────────────────────────

    /** Por encima de la patada se pasa saltando. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void theKickCanBeJumped(GameTestHelper helper) {
        Scene s = new Scene(helper, 1);
        Mob foe = s.foe(0, 1.3, 2);
        s.on(2, () -> {
            s.check(!s.use("whirl_kick") && foe.getHealth() == 1000, "Le da a quien está saltando");
            foe.setPos(s.mid.add(0, 0, 2));
            s.check(s.use("whirl_kick") && foe.getHealth() < 1000, "No le da a quien está en el suelo");
        });
        s.run();
    }

    // ── Puños de brasa ────────────────────────────────────────────────────────

    /** Sin pegar se enfrían, y en el agua se apagan. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 600)
    public static void fistsCoolDown(GameTestHelper helper) {
        Scene s = new Scene(helper, 2);
        Mob foe = s.foe(0, 0, 2);
        int cool = NenConfig.COMMON.strikeEmberCool.get();
        s.on(20, () -> {
            s.check(s.use("ember_fists"), "No se encienden");
            s.look(foe);
            s.swing(foe);
            s.check(Embers.heat(s.p) == 1, "Un puñetazo no calienta");
        }).on(25 + cool, () -> {
            s.check(Embers.heat(s.p) == 0, "No se enfrían");
            foe.hurt(s.level.damageSources().onFire(), 1.0F); // le acaba de quemar la llama: el puñetazo cuenta igual
            s.swing(foe);
            s.check(Embers.heat(s.p) == 1, "Después de enfriarse ya no calientan");
            s.level.setBlockAndUpdate(s.at, Blocks.WATER.defaultBlockState());
        }).on(35 + cool, () -> {
            s.check(Embers.heat(s.p) == 0, "El agua no los apaga");
            s.level.setBlockAndUpdate(s.at, Blocks.AIR.defaultBlockState());
        });
        s.run();
    }

    /** Lo que se funde cae fundido y una sola vez; lo demás, lo de otros y con algo en la mano, como siempre. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void oresComeOutSmelted(GameTestHelper helper) {
        Scene s = new Scene(helper, 3);
        BlockPos ore = s.at.offset(0, 0, 2);
        s.on(2, () -> {
            s.check(s.use("ember_fists"), "No se encienden");
            punch(s, ore, Blocks.IRON_ORE);
            s.check(s.level.getBlockState(ore).isAir(), "La mena de hierro no se rompe");
            int ingots = drops(s, ore, Items.IRON_INGOT), raw = drops(s, ore, Items.RAW_IRON);
            s.check(ingots == 1 && raw == 0, "De una mena de hierro salen " + ingots + " lingotes y " + raw + " en bruto");
            sweep(s, ore);
            for (Block no : new Block[] {Blocks.COAL_ORE, Blocks.DIAMOND_ORE, Blocks.STONE, Blocks.CHEST}) {
                punch(s, ore, no);
                s.check(s.level.getBlockState(ore).is(no), "Rompe de un puñetazo " + no);
            }
            s.p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
            punch(s, ore, Blocks.IRON_ORE);
            s.check(s.level.getBlockState(ore).is(Blocks.IRON_ORE), "Funde con algo en la mano");
            s.p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            s.p.setGameMode(GameType.ADVENTURE);
            punch(s, ore, Blocks.IRON_ORE);
            s.check(s.level.getBlockState(ore).is(Blocks.IRON_ORE), "Rompe donde no se puede romper nada");
            s.p.setGameMode(GameType.SURVIVAL);
            cap(s.p).setCurrentAura(0);
            punch(s, ore, Blocks.IRON_ORE);
            s.check(s.level.getBlockState(ore).is(Blocks.IRON_ORE), "Funde sin aura");
            s.level.setBlockAndUpdate(ore, Blocks.AIR.defaultBlockState());
            sweep(s, ore);
        });
        s.run();
    }

    private static void punch(Scene s, BlockPos at, Block what) {
        s.level.setBlockAndUpdate(at, what.defaultBlockState());
        s.p.gameMode.handleBlockBreakAction(at, ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, Direction.UP, s.level.getMaxBuildHeight(), 0);
    }

    private static List<ItemEntity> loose(Scene s, BlockPos at) { return s.level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(3)); }
    private static int drops(Scene s, BlockPos at, Item what) { return loose(s, at).stream().map(ItemEntity::getItem).filter(i -> i.is(what)).mapToInt(ItemStack::getCount).sum(); }
    private static void sweep(Scene s, BlockPos at) { loose(s, at).forEach(ItemEntity::discard); }

    // ── Ocho nodos ────────────────────────────────────────────────────────────

    /** El octavo avisa, hay que confirmarlo y cuesta días de Nen. La deuda espera donde sin Nen no se puede seguir, y dormir la acorta. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void theEighthHasAPrice(GameTestHelper helper) {
        Scene s = new Scene(helper, 4);
        ServerPlayer rival = s.mate(0, 6);
        int[] debt = new int[1];
        s.on(2, () -> {
            s.p.setHealth(s.p.getMaxHealth());
            for (int i = 1; i < EightNodes.ALL; i++) s.check(s.use("eight_nodes") && EightNodes.count(s.p) == i, "Con " + i + " pulsaciones van " + EightNodes.count(s.p));
            s.check(!s.use("eight_nodes") && EightNodes.count(s.p) == EightNodes.ALL - 1, "El octavo se abre sin avisar");
        }).on(5, () -> s.check(!s.use("eight_nodes"), "El octavo se abre de un doble toque")).on(20, () -> {
            s.check(s.use("eight_nodes") && EightNodes.count(s.p) == EightNodes.ALL, "El octavo no se abre al confirmarlo");
            s.check(EightNodes.owed(s.cap()) > 0, "No se apunta al abrirlo: saliendo de la partida saldría gratis");
            s.check(s.cap().getCollapseLockout() == 0, "Se queda sin Nen antes de usarlo");
        }).on(25, () -> {
            EightNodes.shut(s.p);
            debt[0] = EightNodes.owed(s.cap());
            s.check(debt[0] == NenConfig.COMMON.strikeEightDays.get() * EightNodes.DAY && s.cap().getCollapseLockout() >= debt[0], "Cerrarlos no lo cobra: " + debt[0]);
            s.check(!s.use("node_fist"), "Sin Nen sigue lanzando");
        }).on(30, () -> {
            NeoForge.EVENT_BUS.post(new PlayerWakeUpEvent(s.p, false, false));
            int now = EightNodes.owed(s.cap());
            s.check(Math.abs(debt[0] - EightNodes.DAY / 2 - now) < 20 && s.cap().getCollapseLockout() <= now + 1, "Una noche entera quita " + (debt[0] - now));
            Duels.challenge(s.p, rival);
            Duels.accept(rival);
            s.check(Duels.isDueling(s.p), "No empieza el duelo");
        }).on(35, () -> {
            debt[0] = EightNodes.owed(s.cap());
            s.check(EightNodes.isSpared(s.p) && s.cap().getCollapseLockout() == 0, "En un duelo no tiene su Nen");
        }).on(55, () -> {
            s.check(Math.abs(debt[0] - EightNodes.owed(s.cap())) <= 1, "Donde espera, se va pagando sola");
            rival.server.getPlayerList().remove(rival);
            s.others.remove(rival);
        }).on(65, () -> s.check(!Duels.isDueling(s.p) && s.cap().getCollapseLockout() > EightNodes.DAY, "Al salir, la deuda no vuelve"));
        s.run();
    }

    // ── Los nodos ─────────────────────────────────────────────────────────────

    /** Se ven con el Gyo y sabiendo qué hacer con ellos. Cerrar uno quita aura y lo abre en otro sitio. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void nodesAreSeenWithGyo(GameTestHelper helper) {
        Scene s = new Scene(helper, 5);
        ServerPlayer rival = s.mate(0, 2.5);
        s.on(2, () -> {
            s.check(!AuraNodes.sees(s.p), "Se ven sin Gyo");
            s.cap().setGyoActiveTicks(40);
            cap(rival).setGyoActiveTicks(40);
            s.check(AuraNodes.sees(s.p), "No se ven con Gyo");
            s.check(!AuraNodes.sees(rival), "Los ve quien no sabe qué hacer con ellos");
            for (int i = 0; i < AuraNodes.COUNT; i++) {
                s.look(AuraNodes.at(s.p, rival, i));
                s.check(AuraNodes.aimed(s.p, rival) >= 0, "Apuntando a uno no se le da");
            }
            s.look(rival.position().add(0.9, 0.1, 0));
            s.check(AuraNodes.aimed(s.p, rival) < 0, "Apuntando a los pies se da en uno");
            INenCapability his = cap(rival);
            his.setCurrentAura(his.getMaxAura());
            Vec3 was = AuraNodes.at(s.p, rival, 0);
            AuraNodes.close(s.p, rival, 0, 0.15);
            s.check(Math.abs(his.getCurrentAura() / his.getMaxAura() - 0.85F) < 0.01F, "Le deja " + his.getCurrentAura() / his.getMaxAura() + " de su aura");
            s.check(AuraNodes.at(s.p, rival, 0).distanceTo(was) > 1.0E-3, "El nodo cerrado sigue en su sitio");
        });
        s.run();
    }

    /** Con un fallo hace daño, pero no le quita el Nen. Y alejándose se corta. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 600)
    public static void aMissLeavesThemTheirNen(GameTestHelper helper) {
        Scene s = new Scene(helper, 6);
        Mob foe = s.foe(0, 0, 2.5);
        s.always = () -> {
            int beat = Series.beat(s.p);
            if (beat > 0 && beat != 3) Series.press(s.p, Rhythm.LEAD + (beat - 1) * NenConfig.COMMON.strikeSeriesEvery.get());
        };
        int over = Rhythm.LEAD + Series.BEATS * NenConfig.COMMON.strikeSeriesEvery.get() + 30;
        float[] left = new float[1];
        s.on(2, () -> {
            s.look(foe);
            s.check(s.use("sixty_four") && Series.holds(s.p), "No empieza");
            s.check(!s.use("whirl_kick"), "En mitad de la serie lanza otra cosa");
        }).on(over, () -> {
            left[0] = foe.getHealth();
            s.check(!Series.holds(s.p) && left[0] < 1000, "La serie no acaba o no hace daño");
            s.check(!foe.hasEffect(ModEffects.FORCED_ZETSU), "Con un fallo lo deja sin Nen");
            s.use("sixty_four");
            s.stand(0, -12);
        }).on(over + 25, () -> s.check(!Series.holds(s.p) && foe.getHealth() == left[0], "Lejos, la serie sigue"));
        s.run();
    }

    // ── Bisturí de aura ───────────────────────────────────────────────────────

    /** Los tres toques van al mismo cuerpo, y con su pausa. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void threeCutsOnOneBody(GameTestHelper helper) {
        Scene s = new Scene(helper, 7);
        Mob a = s.foe(0, 0, 2.5), b = s.foe(3, 0, 0);
        float[] left = new float[1];
        s.on(2, () -> {
            s.look(a);
            s.check(s.use("aura_scalpel") && a.getHealth() < 1000, "No corta");
            left[0] = a.getHealth();
        }).on(4, () -> {
            s.use("aura_scalpel");
            s.check(a.getHealth() == left[0], "Corta sin esperar a la hoja");
        }).on(20, () -> {
            s.look(b);
            s.use("aura_scalpel");
            s.check(b.getHealth() == 1000, "El segundo toque vale en otro cuerpo");
            s.look(a);
            s.use("aura_scalpel");
            s.check(a.getHealth() < left[0] && !a.hasEffect(ModEffects.TORN), "El segundo no corta, o con dos ya se rompe");
        }).on(35, () -> {
            s.use("aura_scalpel");
            s.check(a.hasEffect(ModEffects.TORN) && !b.hasEffect(ModEffects.TORN), "Con tres no se rompe por dentro");
        });
        s.run();
    }

    /** Lo roto por dentro lo cierra una cura o la leche; mientras, la vida no vuelve sola. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void anyCureClosesIt(GameTestHelper helper) {
        Scene s = new Scene(helper, 8);
        Mob healed = s.foe(0, 0, 3), milked = s.foe(2, 0, 3);
        ServerPlayer rival = s.mate(-3, 3);
        float[] left = new float[2];
        s.on(2, () -> {
            s.check(Races.healsAlone(rival), "Sin nada no se recupera");
            Torn.open(s.p, healed, 2);
            Torn.open(s.p, milked, 2);
            Torn.open(s.p, rival, 0.1F);
            s.check(!Races.healsAlone(rival), "Roto por dentro, la vida le vuelve sola");
        }).on(45, () -> {
            s.check(healed.getHealth() < 1000 && milked.getHealth() < 1000, "No pierden vida");
            healed.heal(1);
            milked.removeEffectsCuredBy(EffectCures.MILK);
            rival.heal(1);
            s.check(!healed.hasEffect(ModEffects.TORN) && Races.healsAlone(rival), "Una cura no lo cierra");
            s.check(!milked.hasEffect(ModEffects.TORN), "La leche no lo cierra");
            left[0] = healed.getHealth();
            left[1] = milked.getHealth();
        }).on(90, () -> s.check(healed.getHealth() >= left[0] && milked.getHealth() >= left[1], "Cerrado, sigue perdiendo vida"));
        s.run();
    }

    // ── Topo ──────────────────────────────────────────────────────────────────

    /** Pasa por debajo de una pared fina de las que se pican. De una gruesa o de las que no, no; y en un suelo que no se cava no se mete. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void theMoleAndTheWall(GameTestHelper helper) {
        Scene s = new Scene(helper, 9);
        s.on(2, () -> wall(s, Blocks.STONE, 1)).on(6, () -> s.use("mole")).on(8, () -> {
            s.check(s.p.getZ() > s.mid.z + 2.5, "No pasa por debajo de una pared fina");
            s.check(s.level.noCollision(s.p), "Acaba dentro de un bloque");
            wall(s, Blocks.BEDROCK, 1);
        }).on(12, () -> s.use("mole")).on(14, () -> {
            s.check(s.p.getZ() < s.mid.z + 1.5, "Pasa por debajo de una que no se puede picar");
            wall(s, Blocks.STONE, 6);
        }).on(18, () -> s.use("mole")).on(20, () -> {
            s.check(s.p.getZ() < s.mid.z + 1.5, "Pasa por debajo de una gruesa");
            wall(s, Blocks.AIR, 6);
            s.level.setBlockAndUpdate(s.at.below(), Blocks.BEDROCK.defaultBlockState());
            s.stand(0, 0);
            s.check(!s.use("mole") && !Burrow.isUnder(s.p), "Se mete bajo un suelo que no se cava");
            s.level.setBlockAndUpdate(s.at.below(), Blocks.GRASS_BLOCK.defaultBlockState());
        });
        s.run();
    }

    /** La levanta delante, se pone contra ella y se mete bajo tierra: falta salir. */
    private static void wall(Scene s, Block of, int thick) {
        for (int x = -2; x <= 2; x++) for (int y = 0; y < 4; y++) for (int z = 0; z < thick; z++) s.level.setBlockAndUpdate(s.at.offset(x, y, 2 + z), of.defaultBlockState());
        s.stand(0, 1.1);
        s.look(s.p.getEyePosition().add(0, 0, 5));
        if (of != Blocks.AIR) s.check(s.use("mole") && Burrow.isUnder(s.p), "No se mete bajo tierra");
    }

    /** En una tumba no se usa, y quien llega a una bajo tierra sale al entrar. */
    @GameTest(template = FLOOR, batch = BATCH, timeoutTicks = 400)
    public static void theMoleStaysOutOfTombs(GameTestHelper helper) {
        Scene s = new Scene(helper, 10);
        Tomb[] tomb = new Tomb[1];
        s.on(2, () -> {
            TombPlan plan = new TombPlan(7, TombPlan.pick(7, 3), Tomb.top(s.level, s.at), false);
            tomb[0] = new Tomb(s.p.getUUID(), s.level, s.at, Rotation.NONE, plan, new Tomb.Host() {
                @Override public boolean lets(ServerPlayer who) { return true; }
                @Override public void clean() { tomb[0].clean(); }
            });
            s.stand(40, 0);
            s.check(s.use("mole"), "Fuera no se mete bajo tierra");
        }).on(5, () -> {
            s.check(Burrow.isUnder(s.p), "Sale sola");
            s.p.setPos(tomb[0].world(2.5, 0, 3.2));
        }).on(9, () -> {
            s.check(!Burrow.isUnder(s.p), "Entra en una tumba bajo tierra");
            s.check(!s.use("mole") && Burrow.refusal(s.p) != null, "Dentro de una tumba se mete bajo tierra");
            tomb[0].clean();
        });
        s.run();
    }
}
