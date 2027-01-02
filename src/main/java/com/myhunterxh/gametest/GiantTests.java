package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.expedition.Districts.Answer;
import com.myhunterxh.giant.GiantEntity;
import com.myhunterxh.giant.GiantFight;
import com.myhunterxh.giant.GiantFight.Guard;
import com.myhunterxh.giant.GiantKind;
import com.myhunterxh.giant.RootEntity;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.MobMinds;
import com.myhunterxh.nen.system.RivalSheets;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

/** Kolumflower y PilarDeath: que cada golpe caiga cuando lo da su animación, que quien se queda quieto pierda y que quien reacciona a tiempo gane. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GiantTests {

    private static final String FLOOR = "test_floor";
    /** Lejos de las demás pruebas, y uno del otro. */
    private static final int FAR = -9000, APART = 512;
    /** Lo que se tarda en ver algo y moverse, y lo que se anda por tick. Igual que en {@link BossCheck}. */
    private static final int REACT = 7;
    private static final double RUN = 0.25;
    /** Los golpes que se le perdonan a quien lo hace bien. */
    private static final int DODGED = 2;
    /** Lo que se tarda en reconocer una postura en el cuerpo de otro. */
    private static final int READ = 20;
    /** Entre qué segundos tiene que quedar. */
    private static final int SHORT = 45, LONG = 240;

    private GiantTests() {}

    private static void check(GameTestHelper helper, boolean right, String wrong) { if (!right) helper.fail(wrong); }

    /** Lo que dice {@link GiantKind} de cada gesto es lo que dura en su animación, y están el modelo, la textura y lo que brilla. */
    @GameTest(template = FLOOR)
    public static void gesturesMatchTheModel(GameTestHelper helper) throws Exception {
        for (GiantKind kind : GiantKind.values()) {
            JsonObject clips = clips(helper, kind.id);
            check(helper, clips.has("idle"), kind.id + " no respira");
            for (GiantKind.Act act : kind.acts()) {
                JsonObject clip = clips.getAsJsonObject(act.gesture().clip);
                check(helper, clip != null, kind.id + " no sabe hacer " + act.gesture());
                long ticks = ticks(clip);
                check(helper, act.length() == ticks && act.hit() < ticks, kind.id + ": " + act + " y en su animación dura " + ticks);
            }
        }
        JsonObject root = clips(helper, RootEntity.ID);
        check(helper, root.has("rise") && ticks(root.getAsJsonObject("rise")) == RootEntity.RISE && root.has("sink") && ticks(root.getAsJsonObject("sink")) == RootEntity.SINK, "La raíz no sale o no se mete en lo que dice");
        helper.succeed();
    }

    private static long ticks(JsonObject clip) { return Math.round(clip.get("animation_length").getAsDouble() * 20); }

    /** Las animaciones de un modelo, que tiene que estar entero. */
    private static JsonObject clips(GameTestHelper helper, String id) throws Exception {
        for (String file : new String[] {"geo/entity/" + id + ".geo.json", "textures/entity/" + id + ".png", "textures/entity/" + id + "_glowmask.png"}) {
            check(helper, GiantTests.class.getResource("/assets/" + MyHunterXH.MOD_ID + "/" + file) != null, "Falta " + file);
        }
        try (var in = GiantTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/animations/entity/" + id + ".animation.json")) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("animations");
        }
    }

    @GameTest(template = FLOOR, batch = "gigante_flor", timeoutTicks = 12_000)
    public static void kolumflower(GameTestHelper helper) { new Bout(helper, GiantKind.KOLUMFLOWER, 60).run(); }

    @GameTest(template = FLOOR, batch = "gigante_pilar", timeoutTicks = 12_000)
    public static void pilarDeath(GameTestHelper helper) { new Bout(helper, GiantKind.PILARDEATH, 75).run(); }

    /** El mismo combate dos veces: con alguien que no se mueve y con alguien que reacciona. */
    private static final class Bout {
        final GameTestHelper helper;
        final GiantKind kind;
        final int hunter;
        final ServerLevel level;
        final ServerPlayer p;
        final BlockPos at;
        final Vec3 middle;
        GiantFight fight;
        boolean good, done;
        int ticks, hits, opened, roots;
        float last, low, life, left;
        Hand hand;
        Guard was = Guard.SHUT;
        double hard;
        Guard before = Guard.SHUT;
        final StringBuilder blows = new StringBuilder();

        Bout(GameTestHelper helper, GiantKind kind, int hunter) {
            this.helper = helper;
            this.kind = kind;
            this.hunter = hunter;
            level = helper.getLevel();
            BlockPos flat = new BlockPos(FAR, 0, FAR + kind.ordinal() * APART);
            hold(flat, true);
            level.getChunk(flat);
            at = flat.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, flat.getX(), flat.getZ()));
            middle = Vec3.atBottomCenterOf(at);
            p = HappeningTests.join(helper, hunter);
        }

        INenCapability cap() { return NenCapabilityProvider.get(p); }

        void hold(BlockPos c, boolean on) {
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) level.setChunkForced((c.getX() >> 4) + x, (c.getZ() >> 4) + z, on);
        }

        void run() {
            begin(false);
            helper.onEachTick(this::tick);
        }

        void begin(boolean good) {
            this.good = good;
            ticks = hits = opened = roots = 0;
            left = GiantEntity.HEALTH;
            hard = 0;
            blows.setLength(0);
            p.removeAllEffects();
            p.setHealth(p.getMaxHealth());
            cap().setCurrentAura(cap().getMaxAura());
            Stances.enter(p, cap(), NenTechnique.TEN);
            p.setPos(middle.x, middle.y, middle.z + 7);
            last = low = p.getHealth();
            life = 1;
            Component why = GiantFight.start(p, kind, at);
            check(helper, why == null, kind.id + " no empieza: " + (why == null ? "" : why.getString()));
            fight = (GiantFight) StoryEncounters.current(p);
        }

        void tick() {
            if (done) return;
            ticks++;
            p.doTick(); // sin conexión real nadie le hace avanzar
            p.getFoodData().setFoodLevel(18);
            for (EquipmentSlot slot : EquipmentSlot.values()) p.getItemBySlot(slot).setDamageValue(0);
            float now = p.getHealth();
            if (now < last - 0.5F) {
                hits++;
                blows.append(String.format(Locale.ROOT, " [t%d: %.0f %% a %.1f del centro, %s]", ticks, (last - now) * 100 / p.getMaxHealth(), p.position().distanceTo(middle), cap().getActiveTechnique()));
            }
            last = now;
            low = Math.min(low, now);
            GiantEntity giant = fight.giant();
            if (StoryEncounters.current(p) != fight) {
                end(giant);
                return;
            }
            for (RootEntity root : roots()) {
                if (root.tickCount != RootEntity.PEEKS) continue;
                roots++;
                check(helper, fight.field().isDanger(root.position(), REACT), "Sale una raíz donde no cae ningún golpe, o a destiempo");
            }
            life = giant.getHealth() / GiantEntity.HEALTH;
            if (ticks == 5 && !good) rules(giant);
            if (before == Guard.SHUT && fight.guard() != Guard.SHUT) opened++;
            before = fight.guard();
            if (!good) {
                p.setPos(p.getX(), middle.y, p.getZ());
                return;
            }
            hold();
            walk();
            strike(giant);
        }

        List<RootEntity> roots() { return level.getEntitiesOfClass(RootEntity.class, AABB.ofSize(middle, GiantFight.REACH * 4, 20, GiantFight.REACH * 4)); }

        /** Lo que no se le puede hacer a quien pelea como un jefe. */
        void rules(GiantEntity giant) {
            check(helper, Boss.is(giant) && Aim.hostile(giant) && !giant.shouldBeSaved(), kind.id + " no cuenta como jefe, o se guarda con el mundo");
            check(helper, !MobMinds.puppet(p, giant, 100, 5000), "Se puede dominar a " + kind.id);
            NenControl.silence(giant, 100);
            check(helper, !NenControl.isSilenced(giant), "Se le puede cortar el Nen a " + kind.id);
            check(helper, RivalSheets.read(p, giant).type() == null, "Con el Gyo se le ve el tipo a " + kind.id);
        }

        /** La postura que pide, cuando ya ha dado tiempo a verla. Mientras está abierto, Ren para pegar; si no, Ten. */
        void hold() {
            Answer want = fight.asking(fight.isLate() && kind == GiantKind.PILARDEATH ? READ : REACT * 2);
            NenTechnique next = want != null ? NenTechnique.valueOf(want.name()) : fight.guard() != Guard.SHUT ? NenTechnique.REN : NenTechnique.TEN;
            if (want == null && fight.asking(0) != null || cap().getActiveTechnique() == next) return;
            Stances.enter(p, cap(), next);
        }

        /** Sale de lo que duele por el camino más corto que no cruce nada a punto de caer; si no hay nada, se arrima. */
        void walk() {
            // Primero el tirón, que en un cliente lo suma él con lo que frena el suelo, y luego sus pasos: quien se queda en el borde tiene que seguir andando.
            Vec3 from = new Vec3(p.getX(), middle.y, p.getZ()).add(fight.pulling().scale(2)), to = from;
            if (!p.hasEffect(ModEffects.BOUND)) {
                if (fight.isDanger(from, REACT)) to = way(from);
                else {
                    Vec3 in = middle.subtract(from);
                    double far = in.length() - 4.2;
                    if (far > 0.1) {
                        Vec3 near = from.add(in.normalize().scale(Math.min(RUN, far)));
                        if (!fight.isDanger(near, REACT)) to = near;
                    }
                }
            }
            p.setPos(to.x, middle.y, to.z);
            p.setDeltaMovement(Vec3.ZERO);
        }

        Vec3 way(Vec3 from) {
            Vec3 best = null;
            for (int i = 0; i < 32; i++) {
                Vec3 step = new Vec3(Math.cos(i * Math.PI / 16), 0, Math.sin(i * Math.PI / 16));
                for (double d = 0.5; d < 12; d += 0.5) {
                    Vec3 to = from.add(step.scale(d));
                    if (to.distanceTo(middle) > GiantFight.REACH - 0.5) break;
                    if (fight.isDanger(to, REACT) || !fight.isSafeWalk(from, step, d, RUN, REACT) || best != null && best.distanceTo(from) <= d) continue;
                    best = to;
                    break;
                }
            }
            return best == null ? from : from.add(best.subtract(from).normalize().scale(Math.min(RUN, best.distanceTo(from))));
        }

        /** Le pega siempre que llega, y los Hatsus los guarda para cuando se abre. */
        void strike(GiantEntity giant) {
            if (was != Guard.SHUT) hard += Math.max(0, left - giant.getHealth());
            left = giant.getHealth();
            was = fight.guard();
            if (fight.isWaiting()) return;
            if (hand == null) hand = Hand.fighting(p);
            hand.strike(giant);
            if (was != Guard.SHUT) hand.shoot(giant);
        }

        void end(GiantEntity giant) {
            boolean won = fight.isWon();
            check(helper, giant.isLeaving() && giant.isInvulnerable(), kind.id + " se queda ahí al acabar");
            check(helper, (roots > 0) == (kind == GiantKind.KOLUMFLOWER) && roots().stream().allMatch(RootEntity::isSinking), kind.id + ": " + roots + " raíces, o alguna se queda fuera al acabar");
            MyHunterXH.LOGGER.info("GIGANTE {} nivel {} {}: {} en {} s, {} golpes, baja a {} % de vida; se abre {} veces, {} golpes y {} Hatsus suyos, {} % de su vida se la quita abierto", kind.id, hunter,
                    good ? "jugando" : "quieto", won ? "gana" : "pierde", ticks / 20, hits, Math.round(low * 100 / p.getMaxHealth()), opened, hand == null ? 0 : hand.blows, hand == null ? 0 : hand.casts, Math.round(hard * 100 / GiantEntity.HEALTH));
            if (good && hits > 0) MyHunterXH.LOGGER.info("GIGANTE {} golpes:{}", kind.id, blows);
            if (!good) {
                check(helper, !won && hits > 2, kind.id + " no puede con quien se queda quieto");
                begin(true);
                return;
            }
            done = true;
            check(helper, won, kind.id + ": no se le gana reaccionando a tiempo (le queda un " + Math.round(life * 100) + " %)");
            check(helper, hits <= DODGED, kind.id + " da " + hits + " golpes a quien los esquiva todos:" + blows);
            check(helper, ticks / 20 >= SHORT && ticks / 20 <= LONG, kind.id + " dura " + ticks / 20 + " s");
            MyHunterXH.LOGGER.info("GIGANTE {} golpes letales: {} avisados, {} le dan", kind.id, fight.doom().warned(), fight.doom().taken());
            check(helper, fight.doom().warned() > 0 && fight.doom().taken() == 0, kind.id + ": " + fight.doom().taken() + " de " + fight.doom().warned() + " golpes letales le dan a quien reacciona a tiempo");
            hold(at, false);
            p.server.getPlayerList().remove(p);
            helper.succeed();
        }
    }
}
