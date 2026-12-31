package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.system.NenAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.birth.BirthHatsu;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.race.birth.HungerLimbs;
import com.myhunterxh.race.piece.Piece;
import com.myhunterxh.race.piece.Worn;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/** Los seis Hatsus de nacimiento: cuándo se despiertan, que no se pierdan ni se copien, lo que cuestan y lo que hacen cuando no se está lanzando nada. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BirthTests {

    private static final String FLOOR = "test_floor";
    private static final int LEVEL = 40;

    private BirthTests() {}

    /** Alto y a cielo abierto, cada prueba a su altura: así no se cuela en una el enemigo de otra. */
    private static Vec3 sky(int floor) { return new Vec3(2.5, 80 + 25 * floor, 2.5); }

    private static ServerPlayer player(GameTestHelper helper, Race race, int level, Vec3 at) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        MockPlayers.ready(p);
        p.setGameMode(GameType.SURVIVAL);
        p.moveTo(helper.absoluteVec(at));
        p.setNoGravity(at.y > 10); // los de arriba no se caen
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.ENHANCER);
        cap.setNenActivated(true);
        level(cap, level);
        NenAttributes.update(p, cap); // la vida que da el Nen, antes de medir nada
        Races.become(p, race, HunterClan.NONE);
        p.setHealth(p.getMaxHealth());
        return p;
    }

    private static void level(INenCapability cap, int level) {
        cap.setHunterXP(NenProgression.xpForLevel(level));
        NenProgression.recalculate(cap);
        cap.setCurrentAura(cap.getMaxAura());
    }

    private static Mob mob(GameTestHelper helper, EntityType<? extends Mob> type, Vec3 at, double health, boolean still) {
        Mob mob = Objects.requireNonNull(type.create(helper.getLevel()));
        mob.setPos(at);
        mob.setNoGravity(true);
        mob.setNoAi(still);
        mob.setPersistenceRequired();
        Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(health);
        mob.setHealth((float) health);
        helper.getLevel().addFreshEntity(mob);
        return mob;
    }

    /**
     * ¿Está en marcha el terreno del enemigo? Hasta entonces ni se le puede apuntar ni se mueve. Aquí el tiempo corre más deprisa que el
     * terreno al cargar, así que las pruebas con alguien lejos lo preguntan antes de empezar. Y en las pruebas solo está en marcha el trozo de
     * terreno de quien juega: el del enemigo hay que pedirlo, o la prueba dependerá de dónde le toque ponerse. Al acabar la tanda se suelta solo.
     */
    private static boolean isLive(GameTestHelper helper, ServerPlayer p, Mob foe) {
        helper.getLevel().getChunkSource().move(p); // se carga alrededor de quien juega, y hay que decir dónde está
        helper.getLevel().setChunkForced(foe.chunkPosition().x, foe.chunkPosition().z, true);
        return helper.getLevel().isPositionEntityTicking(foe.blockPosition());
    }

    /** En cuanto se le pueda apuntar, lo mira y sigue. */
    private static void whenLive(GameTestHelper helper, ServerPlayer p, Mob foe, Runnable then) {
        boolean[] started = {false};
        helper.onEachTick(() -> {
            if (started[0] || !isLive(helper, p, foe)) return;
            started[0] = true;
            look(p, foe.getBoundingBox().getCenter());
            then.run();
        });
    }

    private static void look(ServerPlayer p, Vec3 at) { p.lookAt(EntityAnchorArgument.Anchor.EYES, at); }

    private static void leave(ServerPlayer p) { p.server.getPlayerList().remove(p); }

    private static BirthHatsu own(ServerPlayer p) { return Births.of(Races.of(p)); }

    /** Lo pulsa, sin recarga de por medio. */
    private static void use(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHatsuCooldown(own(p).id(), 0);
        HatsuTests.press(p, own(p), false);
    }

    private static JsonObject lang(String code) {
        try (var in = BirthTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + code + ".json")) {
            return JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(in), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            throw new IllegalStateException(code, e);
        }
    }

    // ── De quién es ───────────────────────────────────────────────────────────

    /** Uno por raza, con todos sus textos, y que nadie más puede aprender, copiar ni repetir. */
    @GameTest(template = FLOOR)
    public static void everyRaceIsBornWithOne(GameTestHelper helper) {
        JsonObject es = lang("es_es"), en = lang("en_us");
        List<String> wrong = new ArrayList<>();
        NenCapability cap = new NenCapability();
        cap.setLastHatsu("nen_ball");
        for (Race race : Race.values()) {
            BirthHatsu own = Births.of(race);
            if (own == null || own.race != race) {
                wrong.add(race.id + " no tiene Hatsu de nacimiento");
                continue;
            }
            for (String key : List.of("hatsu.myhunterxh.X", "hatsu.myhunterxh.X.desc", "hatsu.myhunterxh.X.use", "hatsu.myhunterxh.X.howto", "birth.myhunterxh.X.price")) {
                String k = key.replace("X", own.id());
                if (!es.has(k) || !en.has(k)) wrong.add("falta " + k);
            }
            HatsuTechnique.remember(cap, own);
            if (own.isCopyable() || own.hasType() || !cap.getLastHatsu().equals("nen_ball")) wrong.add(own.id() + " se puede copiar");
            for (NenType t : NenType.values()) if (own.costFor(t) != own.baseNenCost()) wrong.add(own.id() + " le cuesta distinto a " + t);
        }
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        helper.succeed();
    }

    /** Se despierta solo al llegar al nivel, ocupa una ranura, no cuenta como aprendido, vuelve tras renacer y se va con la raza. */
    @GameTest(template = FLOOR)
    public static void wakesUpOnItsOwn(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.LOBO, Births.level() - 1, sky(0));
        INenCapability cap = NenCapabilityProvider.get(p);
        Births.tick(p, cap);
        if (cap.race().isAwake() || cap.hasLearnedHatsu("aullido")) helper.fail("Se despierta antes de tiempo");
        level(cap, Births.level());
        cap.setNenUnlocked(false);
        Births.tick(p, cap);
        if (cap.race().isAwake()) helper.fail("Se despierta sin haber despertado el Nen");
        cap.setNenUnlocked(true);
        Births.tick(p, cap);
        if (!cap.race().isAwake() || !cap.hasLearnedHatsu("aullido") || !cap.getEquippedHatsus().contains("aullido")) helper.fail("No se despierta al llegar al nivel");
        if (Births.learned(cap) != 0) helper.fail("Cuenta como si lo hubiera aprendido de alguien");

        var registries = helper.getLevel().registryAccess();
        NenCapability before = new NenCapability(), reborn = new NenCapability();
        before.copyFrom(cap);
        reborn.deserializeNBT(registries, Rebirth.reborn(before.serializeNBT(registries), "", 0.5, registries));
        if (!reborn.race().isAwake()) helper.fail("Al renacer se le duerme");
        cap.copyFrom(reborn);
        Births.tick(p, cap);
        if (!cap.hasLearnedHatsu("aullido") || !cap.getEquippedHatsus().contains("aullido")) helper.fail("Después de renacer no lo recupera");

        Races.become(p, Race.AGUA, HunterClan.NONE);
        if (cap.race().isAwake() || cap.hasLearnedHatsu("aullido") || cap.getEquippedHatsus().contains("aullido")) helper.fail("Al cambiar de raza se queda el de la otra");
        leave(p);
        helper.succeed();
    }

    // ── Lo que cuestan ────────────────────────────────────────────────────────

    /** Aura y un vial por uso, uno de vuelta por cada vencido y, sin viales, algo de vida; pero nunca la última. */
    @GameTest(template = FLOOR)
    public static void bloodIsSpentAndComesBack(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.VAMPIRO, LEVEL, sky(1));
        INenCapability cap = NenCapabilityProvider.get(p);
        RaceState s = cap.race();
        Births.tick(p, cap);
        int all = NenConfig.COMMON.birthVials.get();
        if (s.blood() != all) helper.fail("Se despierta con " + s.blood() + " viales y no " + all);
        float aura = cap.getCurrentAura(), price = own(p).usualCost(cap);
        use(p);
        if (price <= 0 || Math.abs(aura - cap.getCurrentAura() - price) > 0.01) helper.fail("Gasta " + (aura - cap.getCurrentAura()) + " de aura y no " + price);
        if (s.blood() != all - 1 || !own(p).id().equals(cap.getPrimedHatsu())) helper.fail("El primer toque deja " + s.blood() + " viales");
        HatsuTests.press(p, own(p), false);
        if (s.blood() != all - 1 || cap.getHatsuCooldown(own(p).id()) <= 0) helper.fail("El segundo toque no lanza, o vuelve a cobrar");
        for (int i = 0; i < 2; i++) {
            Mob pig = mob(helper, EntityType.PIG, p.position().add(0, 0, 3), 10, true);
            pig.hurt(p.damageSources().playerAttack(p), 1000);
            if (s.blood() != all) helper.fail("Con " + (i + 1) + " vencidos tiene " + s.blood() + " viales de " + all);
        }
        s.setBlood(0);
        cap.setCurrentAura(cap.getMaxAura());
        float life = p.getHealth();
        aura = cap.getCurrentAura();
        use(p);
        float paid = life - p.getHealth();
        if (cap.getCurrentAura() >= aura) helper.fail("Sin viales no gasta aura");
        if (Math.abs(paid - p.getMaxHealth() * NenConfig.COMMON.birthBloodLife.get()) > 0.01) helper.fail("Sin viales cuesta " + paid + " de vida");
        HatsuTests.press(p, own(p), false);
        p.setHealth(2);
        aura = cap.getCurrentAura();
        use(p);
        if (cap.getCurrentAura() != aura) helper.fail("Cobra el aura aunque no salga");
        if (p.getHealth() != 2 || !cap.getPrimedHatsu().isEmpty()) helper.fail("Se puede pagar con la última vida");
        leave(p);
        helper.succeed();
    }

    /** Un golpe más cada segundo, cada uno más fuerte, y cada uno por un trozo de vida. Se para en un corazón y mientras tanto nada cura. */
    @GameTest(template = FLOOR, timeoutTicks = 600)
    public static void theRayBurnsItsOwner(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA, LEVEL, sky(2));
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.learnHatsu(own(p).id());
        Mob foe = mob(helper, EntityType.HUSK, p.position().add(0, 0, 6), 1024, true);
        whenLive(helper, p, foe, () -> {
            use(p);
            float each = (float) (p.getMaxHealth() * NenConfig.COMMON.birthRayLife.get()), last = 0;
            for (int second = 1; second <= 6; second++) {
                foe.setHealth(foe.getMaxHealth());
                float life = p.getHealth();
                for (int i = 0; i < 20; i++) p.doTick();
                float hit = foe.getMaxHealth() - foe.getHealth(), strikes = (life - p.getHealth()) / each;
                if (Math.abs(strikes - second) > 0.05) helper.fail("En el segundo " + second + " paga por " + strikes + " golpes");
                if (hit <= last) helper.fail("En el segundo " + second + " quita " + hit + ", no más que antes (" + last + ")");
                last = hit;
            }
            for (int i = 0; i < 200 && !cap.getCastingHatsu().isEmpty(); i++) {
                foe.setHealth(foe.getMaxHealth());
                p.doTick();
            }
            float left = p.getHealth();
            if (!cap.getCastingHatsu().isEmpty() || !p.isAlive() || left > 2 + each) helper.fail("No se corta solo: le queda " + left);
            p.heal(4);
            if (p.getHealth() != left) helper.fail("Se cura nada más soltarlo");
            cap.race().dontHeal(0);
            p.heal(4);
            if (p.getHealth() <= left) helper.fail("Ya no se cura nunca");
            if (cap.getHatsuCooldown(own(p).id()) <= (NenConfig.COMMON.birthRayRest.get() + 6 * NenConfig.COMMON.birthRayRestMore.get()) * 20) {
                helper.fail("Después de más de seis segundos vuelve en " + cap.getHatsuCooldown(own(p).id()) / 20 + " s");
            }
            foe.discard();
            leave(p);
            helper.succeed();
        });
    }

    /** Recién salido del agua, la mitad de aura. */
    @GameTest(template = FLOOR)
    public static void theTideIsCheaperWhenWet(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.AGUA, LEVEL, sky(3));
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.learnHatsu(own(p).id());
        float[] paid = new float[2];
        for (int i = 0; i < 2; i++) {
            cap.race().setWet(i * RaceState.SOAKED);
            cap.setCurrentAura(cap.getMaxAura());
            float had = cap.getCurrentAura(); // lanzar entrena, y con eso sube el aura máxima
            use(p);
            paid[i] = had - cap.getCurrentAura();
        }
        if (paid[0] <= 0 || Math.abs(paid[1] / paid[0] - NenConfig.COMMON.birthTideWet.get()) > 0.02) helper.fail("En seco cuesta " + paid[0] + " y mojado " + paid[1]);
        leave(p);
        helper.succeed();
    }

    // ── El brazo de cable ─────────────────────────────────────────────────────

    /** Deja correr el cable hasta que se cumpla. */
    private static void reel(GameTestHelper helper, ServerPlayer p, String wrong, BooleanSupplier done, Runnable clean) {
        reel(helper, p, null, wrong, done, clean);
    }

    /** Con {@code foe}, cuando se le pueda apuntar. */
    private static void reel(GameTestHelper helper, ServerPlayer p, @Nullable Mob foe, String wrong, BooleanSupplier done, Runnable clean) {
        NenCapabilityProvider.get(p).learnHatsu(own(p).id());
        if (foe == null) use(p);
        int[] ticks = {foe == null ? 0 : -1};
        helper.onEachTick(() -> {
            if (ticks[0] < 0) {
                if (!isLive(helper, p, foe)) return;
                look(p, foe.getBoundingBox().getCenter());
                use(p);
                ticks[0] = 0;
            }
            p.doTick();
            boolean there = done.getAsBoolean();
            if (!there && ++ticks[0] < 40) return;
            clean.run();
            leave(p);
            if (!there) helper.fail(wrong);
            helper.succeed();
        });
    }

    @GameTest(template = FLOOR)
    public static void theCableTakesYouToTheWall(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.AUTOMATA, LEVEL, sky(4));
        BlockPos wall = p.blockPosition().offset(0, 4, 12);
        helper.getLevel().setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
        look(p, Vec3.atCenterOf(wall));
        reel(helper, p, "No llega a la pared", () -> p.position().distanceTo(Vec3.atCenterOf(wall)) < 3.5, () -> helper.getLevel().removeBlock(wall, false));
    }

    @GameTest(template = FLOOR, timeoutTicks = 600)
    public static void theCableBringsAFoe(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.AUTOMATA, LEVEL, sky(5));
        Vec3 from = p.position();
        Mob foe = mob(helper, EntityType.HUSK, from.add(0, 0, 12), 1000, false);
        reel(helper, p, foe, "No trae al enemigo", () -> foe.distanceTo(p) < 4 && p.position().distanceTo(from) < 2, foe::discard);
    }

    @GameTest(template = FLOOR, timeoutTicks = 600)
    public static void theCableCannotMoveTheHeavy(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.AUTOMATA, LEVEL, sky(6));
        Mob foe = mob(helper, EntityType.HUSK, p.position().add(0, 0, 12), 1000, true);
        Objects.requireNonNull(foe.getAttribute(Attributes.KNOCKBACK_RESISTANCE)).setBaseValue(1);
        Vec3 stands = foe.position();
        reel(helper, p, foe, "No va hacia quien pesa demasiado", () -> p.distanceTo(foe) < 4 && foe.position().distanceTo(stands) < 0.5, foe::discard);
    }

    // ── Los mollogones ────────────────────────────────────────────────────────

    /** Cuestan comida, paran un golpe de cada poco, pegan solo a quien va a por ti y suben por las paredes. */
    @GameTest(template = FLOOR, timeoutTicks = 200)
    public static void theLimbsWorkOnTheirOwn(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.CANIBAL, LEVEL, new Vec3(3.5, 2, 1.5));
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.learnHatsu(own(p).id());
        long now = helper.getLevel().getGameTime();
        int price = NenConfig.COMMON.birthLimbsFood.get();
        p.getFoodData().setFoodLevel(price - 1);
        use(p);
        if (cap.race().limbsLeft(now) > 0) helper.fail("Salen sin comida con que pagarlos");
        p.getFoodData().setFoodLevel(price + 2);
        use(p);
        if (p.getFoodData().getFoodLevel() != 2 || cap.race().limbsLeft(now) != HungerLimbs.lasts(cap.race())) {
            helper.fail("Queda " + p.getFoodData().getFoodLevel() + " de comida y duran " + cap.race().limbsLeft(now));
        }
        Mob foe = mob(helper, EntityType.HUSK, p.position().add(1.5, 0, 2), 1000, true), cow = mob(helper, EntityType.COW, p.position().add(-1.5, 0, 0), 100, true);
        float life = p.getHealth();
        p.hurt(foe.damageSources().mobAttack(foe), 4);
        if (p.getHealth() != life) helper.fail("No paran el primer golpe");
        p.hurt(foe.damageSources().mobAttack(foe), 4);
        if (p.getHealth() >= life) helper.fail("Paran todos los golpes");

        BlockPos wall = helper.absolutePos(new BlockPos(3, 2, 4));
        int[] ticks = {0};
        double[] from = {0};
        helper.onEachTick(() -> {
            int tick = ticks[0]++;
            if (tick == 40) {
                if (foe.getHealth() >= foe.getMaxHealth()) helper.fail("No pegan a quien tiene delante");
                if (cow.getHealth() < cow.getMaxHealth()) helper.fail("Le pegan a una vaca");
                foe.discard();
                cow.discard();
                for (int y = 0; y < 3; y++) helper.getLevel().setBlockAndUpdate(wall.above(y), Blocks.STONE.defaultBlockState());
                p.moveTo(wall.getX() + 0.5, wall.getY(), wall.getZ() - 0.4);
                from[0] = p.getY();
            }
            if (tick >= 40) p.setDeltaMovement(0, p.getDeltaMovement().y, 0.2); // empuja contra la pared
            p.doTick();
            if (tick < 52) return;
            double up = p.getY() - from[0];
            leave(p);
            if (up < 1) helper.fail("Trepa " + up + " bloques en 12 ticks");
            helper.succeed();
        });
    }

    // ── Las piezas que lo mejoran ─────────────────────────────────────────────

    private static void wear(ServerPlayer p, Piece piece, Grade grade) {
        NenCapabilityProvider.get(p).race().wear(new Worn(piece, grade));
        Races.refresh(p);
    }

    /** Las cinco que tocan el Hatsu de nacimiento hacen lo que dicen, lo bueno y su pega. */
    @GameTest(template = FLOOR, timeoutTicks = 600)
    public static void birthPiecesHelp(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.AUTOMATA, LEVEL, sky(7));
        INenCapability cap = NenCapabilityProvider.get(p);
        RaceState s = cap.race();
        double far = NenConfig.COMMON.birthCableRange.get() * 1.3;
        Mob foe = mob(helper, EntityType.HUSK, p.position().add(0, 0, far), 1000, true);
        whenLive(helper, p, foe, () -> {
            cap.learnHatsu(own(p).id());
            use(p);
            if (foe.getHealth() < foe.getMaxHealth()) helper.fail("El cable llega a " + far + " bloques sin nada puesto");
            for (Piece piece : List.of(Piece.CABLE_LARGO, Piece.COAGULO, Piece.AGUA_MAR)) {
                Races.become(p, piece.race, HunterClan.NONE);
                int rest = own(p).restTicks(cap);
                wear(p, piece, Grade.D);
                int slow = own(p).restTicks(cap);
                wear(p, piece, Grade.SS);
                int fine = own(p).restTicks(cap);
                if (!(rest < fine && fine < slow)) helper.fail(piece + ": tarda " + rest + " sin ella, " + slow + " con una D y " + fine + " con una SS");
            }
            Races.become(p, Race.AUTOMATA, HunterClan.NONE);
            cap.learnHatsu(own(p).id());
            wear(p, Piece.CABLE_LARGO, Grade.SS);
            use(p);
            if (foe.getHealth() >= foe.getMaxHealth()) helper.fail("El cable largo no llega más lejos");
            foe.discard();

            Races.become(p, Race.VAMPIRO, HunterClan.NONE);
            int vials = Births.vials(s);
            wear(p, Piece.RESERVA_HONDA, Grade.SS);
            if (Births.vials(s) != vials + 6) helper.fail("La reserva honda guarda " + (Births.vials(s) - vials) + " viales más");

            Races.become(p, Race.CANIBAL, HunterClan.NONE);
            int lasts = HungerLimbs.lasts(s), price = NenConfig.COMMON.birthLimbsFood.get();
            wear(p, Piece.BRAZOS_LARGOS, Grade.D);
            if (HungerLimbs.lasts(s) <= lasts) helper.fail("Los brazos largos no duran más");
            p.getFoodData().setFoodLevel(price);
            if (own(p).canPay(p, cap)) helper.fail("Los brazos largos no gastan más comida");
            leave(p);
            helper.succeed();
        });
    }
}
