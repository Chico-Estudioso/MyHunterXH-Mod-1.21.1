package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.expedition.Vow;
import com.myhunterxh.fusion.Ailment;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.custom.CustomHatsuCast;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.nen.HunterClan;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.system.NenAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.race.birth.RedMist;
import com.myhunterxh.race.birth.VillageHatsu;
import com.myhunterxh.race.piece.Change;
import com.myhunterxh.race.piece.Piece;
import com.myhunterxh.race.piece.Worn;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.village.Passers;
import com.myhunterxh.village.Saying;
import com.myhunterxh.village.Sayings;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.SequencedSet;
import java.util.Set;
import java.util.function.IntPredicate;

/**
 * Los seis Hatsus de la aldea: que se enseñan una sola vez y para siempre, y que cada uno hace lo que dice y nada más. Lo que pegan, en {@link HatsuTests}. Y lo que
 * dice su gente: quién, cuándo y sin repetirse.
 */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class VillageTests {

    private static final String FLOOR = "test_floor";
    private static final int LEVEL = 40;

    private VillageTests() {}

    /** Cada prueba a su altura, entre las de {@link BirthTests}: la nube de cuervos no alcanza a las de al lado. */
    private static Vec3 sky(int floor) { return new Vec3(2.5, 92.5 + 25 * floor, 2.5); }

    private static ServerPlayer player(GameTestHelper helper, Race race, Vec3 at) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        MockPlayers.ready(p);
        p.setGameMode(GameType.SURVIVAL);
        p.moveTo(at.x, at.y, at.z, 0, 0); // mirando a +z
        p.setNoGravity(true);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.ENHANCER);
        cap.setNenActivated(true);
        cap.setHunterXP(NenProgression.xpForLevel(LEVEL));
        NenProgression.recalculate(cap);
        cap.setCurrentAura(cap.getMaxAura());
        NenAttributes.update(p, cap);
        Races.become(p, race, HunterClan.NONE);
        p.setHealth(p.getMaxHealth());
        return p;
    }

    private static <T extends Mob> T mob(GameTestHelper helper, EntityType<T> type, Vec3 at, double health) {
        T mob = Objects.requireNonNull(type.create(helper.getLevel()));
        mob.setPos(at);
        mob.setNoGravity(true);
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(health);
        mob.setHealth((float) health);
        helper.getLevel().addFreshEntity(mob);
        return mob;
    }

    private static Mob husk(GameTestHelper helper, Vec3 at) { return mob(helper, EntityType.HUSK, at, 1000); }

    private static Wolf pet(GameTestHelper helper, ServerPlayer p, Vec3 at) {
        Wolf pet = mob(helper, EntityType.WOLF, at, 500);
        pet.tame(p);
        return pet;
    }

    private static VillageHatsu own(ServerPlayer p) { return Births.villageOf(Races.of(p)); }

    /** Se lo enseña si no lo sabe, y lo lanza sin recarga y con toda el aura. Devuelve lo que ha gastado. */
    private static float use(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Births.teach(p);
        cap.setHatsuCooldown(own(p).id(), 0);
        cap.setCurrentAura(cap.getMaxAura());
        float had = cap.getCurrentAura();
        HatsuTests.press(p, own(p), false);
        return had - cap.getCurrentAura();
    }

    private static float lost(LivingEntity e) { return e.getMaxHealth() - e.getHealth(); }

    private static void leave(ServerPlayer p) { p.server.getPlayerList().remove(p); }

    /**
     * Cuando el terreno de {@code foe} ya está en marcha, va paso a paso, uno por tick, hasta que {@code step} diga que ha acabado. El de alrededor
     * se queda pedido: parte es de las pruebas de al lado.
     */
    private static void play(GameTestHelper helper, ServerPlayer p, Mob foe, IntPredicate step) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) helper.getLevel().setChunkForced((foe.getBlockX() >> 4) + x, (foe.getBlockZ() >> 4) + z, true);
        int[] at = {-1};
        helper.onEachTick(() -> {
            if (at[0] < 0 && !helper.getLevel().isPositionEntityTicking(foe.blockPosition())) return;
            if (!step.test(++at[0])) {
                p.doTick();
                return;
            }
            leave(p);
            helper.succeed();
        });
    }

    private static JsonObject lang(String code) {
        try (var in = VillageTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + code + ".json")) {
            return JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(in), StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            throw new IllegalStateException(code, e);
        }
    }

    // ── De quién es ───────────────────────────────────────────────────────────

    /** Uno por raza, distinto del de nacimiento, con todos sus textos, y que nadie más puede enseñar, copiar ni repetir. */
    @GameTest(template = FLOOR)
    public static void everyVillageTeachesOne(GameTestHelper helper) {
        JsonObject es = lang("es_es"), en = lang("en_us");
        List<String> wrong = new ArrayList<>();
        NenCapability cap = new NenCapability();
        cap.setLastHatsu("nen_ball");
        for (Race race : Race.values()) {
            VillageHatsu own = Births.villageOf(race);
            if (own == null || own.race != race || own == Births.of(race) || HatsuRegistry.get(own.id()) != own) {
                wrong.add(race.id + " no tiene Hatsu de la aldea");
                continue;
            }
            for (String key : List.of("hatsu.myhunterxh.X", "hatsu.myhunterxh.X.desc", "hatsu.myhunterxh.X.use", "hatsu.myhunterxh.X.howto", "birth.myhunterxh.X.price")) {
                String k = key.replace("X", own.id());
                if (!es.has(k) || !en.has(k)) wrong.add("falta " + k);
            }
            HatsuTechnique.remember(cap, own);
            if (own.isCopyable() || own.hasType() || !cap.getLastHatsu().equals("nen_ball")) wrong.add(own.id() + " se puede copiar");
            if (HatsuUmbrellas.forTechnique(own.id()) != null) wrong.add(own.id() + " lo enseña un instructor");
            for (NenType t : NenType.values()) if (own.costFor(t) != own.baseNenCost()) wrong.add(own.id() + " le cuesta distinto a " + t);
        }
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        helper.succeed();
    }

    private static boolean has(INenCapability cap, String id) { return cap.hasLearnedHatsu(id) && cap.getEquippedHatsus().contains(id); }

    /** Nadie lo tiene hasta que se lo enseñan, y se enseña una vez. Se guarda, vuelve tras renacer, duerme con el voto y se va con la raza. */
    @GameTest(template = FLOOR)
    public static void taughtOnceAndForLife(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.LOBO, helper.absoluteVec(sky(0)));
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setEquippedHatsus(new ArrayList<>(Collections.nCopies(8, "")));
        Births.tick(p, cap);
        if (cap.race().isTaught() || cap.hasLearnedHatsu("desgarro")) helper.fail("Lo sabe sin que se lo enseñen");
        if (!Births.teach(p) || !cap.race().isTaught() || !has(cap, "desgarro")) helper.fail("No se lo enseñan");
        if (Births.teach(p)) helper.fail("Se lo enseñan dos veces");
        if (!has(cap, "aullido")) helper.fail("Pierde el de nacimiento");
        if (Collections.frequency(cap.getEquippedHatsus(), "desgarro") != 1) helper.fail("Ocupa más de una ranura: " + cap.getEquippedHatsus());
        if (Births.learned(cap) != 0) helper.fail("Cuenta como si lo hubiera aprendido de un instructor");

        cap.expedition().setVow(Vow.SWORN);
        if (!Vow.sleeps(cap, own(p))) helper.fail("No duerme durante el voto");
        cap.expedition().setVow(Vow.NONE);

        var registries = helper.getLevel().registryAccess();
        NenCapability before = new NenCapability(), saved = new NenCapability(), reborn = new NenCapability();
        before.copyFrom(cap); // como al morir
        saved.deserializeNBT(registries, before.serializeNBT(registries));
        if (!saved.race().isTaught() || !has(saved, "desgarro")) helper.fail("No se guarda");
        reborn.deserializeNBT(registries, Rebirth.reborn(saved.serializeNBT(registries), "", 0.5, registries));
        if (!reborn.race().isTaught()) helper.fail("Al renacer se le olvida");
        cap.copyFrom(reborn);
        Births.tick(p, cap);
        if (!has(cap, "desgarro") || !has(cap, "aullido")) helper.fail("Después de renacer no recupera los dos: " + cap.getLearnedHatsu());

        Races.become(p, Race.AGUA, HunterClan.NONE);
        if (cap.race().isTaught() || cap.hasLearnedHatsu("desgarro") || cap.getEquippedHatsus().contains("desgarro")) helper.fail("Al cambiar de raza se queda el de la otra");
        Births.tick(p, cap);
        if (cap.hasLearnedHatsu("burbuja")) helper.fail("Al cambiar de raza sabe el de la nueva sin que se lo enseñen");
        cap.setEquippedHatsus(new ArrayList<>(Collections.nCopies(8, "nen_ball")));
        if (!Births.teach(p) || !cap.hasLearnedHatsu("burbuja") || cap.getEquippedHatsus().contains("burbuja")) helper.fail("Con la barra llena no se queda en la lista");
        leave(p);
        helper.succeed();
    }

    // ── Lo que hace cada uno ──────────────────────────────────────────────────

    /** Los de cerca no ven y se les ve; a otra persona la deja a oscuras poco tiempo. A los suyos y a los de lejos, nada. */
    @GameTest(template = FLOOR, timeoutTicks = 3600)
    public static void theFlockBlindsAndMarks(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA, helper.absoluteVec(sky(1))), other = player(helper, Race.HUMANA, p.position().add(3, 0, 0));
        double range = NenConfig.COMMON.villageFlockRange.get();
        Mob near = husk(helper, p.position().add(0, 0, 5)), far = husk(helper, p.position().add(0, 0, range + 3));
        Wolf pet = pet(helper, p, p.position().add(-2, 0, 2));
        play(helper, p, near, step -> {
            if (step == 0) {
                near.setTarget(p);
                if (use(p) <= 0) helper.fail("La Bandada no cuesta nada");
                if (near.getTarget() != null) helper.fail("No lo pierden de vista");
            }
            if (step < 3) return false;
            for (LivingEntity e : List.of(near, other)) if (!e.hasEffect(MobEffects.BLINDNESS) || !e.hasEffect(MobEffects.GLOWING)) helper.fail("No coge a " + e);
            int dark = Objects.requireNonNull(other.getEffect(MobEffects.BLINDNESS)).getDuration(), most = NenConfig.COMMON.villageFlockPeople.get();
            if (dark > most) helper.fail("Deja a otra persona sin ver " + dark + " ticks");
            if (Objects.requireNonNull(near.getEffect(MobEffects.BLINDNESS)).getDuration() <= most) helper.fail("A los enemigos les dura lo mismo que a las personas");
            for (LivingEntity e : List.of(p, pet, far)) if (e.hasEffect(MobEffects.BLINDNESS) || e.hasEffect(MobEffects.GLOWING)) helper.fail("Coge a " + e);
            near.setTarget(p);
            if (near.getTarget() != null) helper.fail("Lo vuelven a encontrar sin ver");
            List.of(near, far, pet).forEach(Mob::discard);
            leave(other);
            return true;
        });
    }

    /** ¿Se empujan los dos si están uno encima del otro? */
    private static boolean shoves(ServerPlayer p, Mob foe) {
        foe.setPos(p.position().add(0.2, 0, 0));
        foe.setDeltaMovement(Vec3.ZERO);
        p.setDeltaMovement(Vec3.ZERO);
        p.doTick();
        return foe.getDeltaMovement().horizontalDistance() > 0.001;
    }

    /** Ni daño, ni veneno, ni empujones; las cosas buenas sí entran. Golpear o lanzar otra cosa la corta, y caerse del mundo sigue matando. */
    @GameTest(template = FLOOR)
    public static void theMistCannotBeTouched(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.VAMPIRO, helper.absoluteVec(sky(2)));
        INenCapability cap = NenCapabilityProvider.get(p);
        Mob foe = husk(helper, p.position().add(0, 0, 2));
        if (use(p) <= 0) helper.fail("La Niebla roja no cuesta nada");
        long now = helper.getLevel().getGameTime();
        if (!RedMist.isMist(p) || cap.race().isMist(now + NenConfig.COMMON.villageMistTicks.get())) helper.fail("No dura lo que dice");
        RaceState seen = new RaceState();
        seen.load(cap.race().look());
        if (!seen.isMist(now)) helper.fail("Los demás no lo ven hecho niebla");
        float life = p.getHealth();
        if (p.hurt(foe.damageSources().mobAttack(foe), 8) || p.getHealth() < life) helper.fail("Lo golpean siendo niebla");
        p.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100));
        if (p.hasEffect(MobEffects.POISON)) helper.fail("Lo envenenan siendo niebla");
        if (!p.hasEffect(MobEffects.MOVEMENT_SPEED)) helper.fail("Lo bueno tampoco le entra");
        if (p.isPushable() || shoves(p, foe)) helper.fail("No pasa entre la gente");
        p.hurt(p.damageSources().fellOutOfWorld(), 1);
        if (p.getHealth() >= life) helper.fail("Ni cayéndose del mundo le pasa nada");

        p.attack(foe);
        if (RedMist.isMist(p)) helper.fail("Golpea sin dejar de ser niebla");
        if (!shoves(p, foe)) helper.fail("Sin ser niebla tampoco se empujan");
        use(p);
        if (!RedMist.isMist(p)) helper.fail("No puede volver a hacerse niebla");
        cap.learnHatsu("nen_ball");
        cap.setNenType(NenType.EMITTER);
        cap.setCurrentAura(cap.getMaxAura());
        HatsuTests.press(p, HatsuRegistry.get("nen_ball"), false);
        if (RedMist.isMist(p)) helper.fail("Lanza otro Hatsu sin dejar de ser niebla");
        foe.discard();
        leave(p);
        helper.succeed();
    }

    /** Da a todos los de la fila menos a los suyos, se para en la pared, y después las piezas no valen hasta que se enfría. */
    @GameTest(template = FLOOR, timeoutTicks = 3600)
    public static void theCannonCostsThePieces(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.AUTOMATA, helper.absoluteVec(sky(3)));
        RaceState s = NenCapabilityProvider.get(p).race();
        Mob first = husk(helper, p.position().add(0, 0, 3)), last = husk(helper, p.position().add(0, 0, 9)), beside = husk(helper, p.position().add(3, 0, 6));
        Wolf pet = pet(helper, p, p.position().add(0, 0.8, 5));
        double bare = p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER);
        s.wear(new Worn(Piece.BLINDAJE, Grade.SS));
        Races.refresh(p);
        double plated = p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER);
        int hot = NenConfig.COMMON.villageCannonHot.get() * 20;
        BlockPos wall = BlockPos.containing(p.getEyePosition().add(0, 0, 6));
        play(helper, p, last, step -> {
            if (step == 0) {
                if (plated >= bare) helper.fail("El blindaje no hace nada");
                if (use(p) <= 0) helper.fail("El Cañón no cuesta nada");
                if (lost(first) <= 0 || lost(last) <= 0) helper.fail("No atraviesa la fila: " + lost(first) + " y " + lost(last));
                if (lost(beside) > 0 || lost(pet) > 0) helper.fail("Da a quien no toca");
                if (!s.isHot() || s.worth(Change.AGUANTE) != 0 || p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER) != bare) helper.fail("Después le siguen valiendo las piezas");
                if (s.worn().size() != 1) helper.fail("Se le caen las piezas");
                helper.getLevel().setBlockAndUpdate(wall, Blocks.STONE.defaultBlockState());
                for (Mob each : List.of(first, last)) {
                    each.setHealth(each.getMaxHealth());
                    each.invulnerableTime = 0;
                }
                use(p);
                helper.getLevel().removeBlock(wall, false);
                if (lost(first) <= 0 || lost(last) > 0) helper.fail("No se para en la pared");
                List.of(first, last, beside, pet).forEach(Mob::discard);
            }
            if (step == hot / 2 && !s.isHot()) helper.fail("Se enfría antes de tiempo");
            if (step < hot + 3) return false;
            if (s.isHot() || p.getAttributeValue(Attributes.FALL_DAMAGE_MULTIPLIER) != plated) helper.fail("Ya frío, no le vuelven las piezas");
            return true;
        });
    }

    private static <T extends Projectile> T shoot(T shot, Vec3 from, Vec3 to, float speed) {
        shot.setPos(from);
        Vec3 way = to.subtract(from);
        shot.shoot(way.x, way.y, way.z, speed, 0);
        shot.level().addFreshEntity(shot);
        return shot;
    }

    private static Arrow arrow(LivingEntity by) { return new Arrow(by.level(), by, new ItemStack(Items.ARROW), null); }

    /** Lo de fuera no entra, lo suyo sale, quien está dentro puede disparar dentro, y a los suyos no les falta el aire. */
    @GameTest(template = FLOOR, timeoutTicks = 3600)
    public static void theBubbleStopsWhatIsShot(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.AGUA, helper.absoluteVec(sky(4)));
        Vec3 center = p.position(), chest = center.add(0, 1.2, 0);
        double radius = NenConfig.COMMON.villageBubbleRange.get();
        Mob out = husk(helper, center.add(0, 0, 9)), in = husk(helper, center.add(-2, 0, 0));
        Wolf pet = pet(helper, p, center.add(1.5, 0, -1));
        Projectile[] shots = new Projectile[4];
        float[] life = {0};
        play(helper, p, out, step -> {
            if (step == 0) {
                if (use(p) <= 0) helper.fail("La Burbuja no cuesta nada");
                life[0] = p.getHealth();
            }
            if (step == 2) {
                shots[0] = shoot(arrow(out), center.add(0, 1.4, 8), chest, 1.5F);
                shots[1] = shoot(new Snowball(helper.getLevel(), out), center.add(0, 1.4, 8), chest, 1.5F);
                shots[2] = shoot(arrow(p), chest.add(0, 0.3, -1), chest.add(0, 0.5, -9), 1.5F);
            }
            if (step == 5) for (LivingEntity e : List.of(p, pet, in)) e.setAirSupply(20);
            if (step == 7) {
                if (p.getAirSupply() < p.getMaxAirSupply() || pet.getAirSupply() < pet.getMaxAirSupply()) helper.fail("A los suyos les falta el aire");
                if (in.getAirSupply() >= in.getMaxAirSupply()) helper.fail("Le da aire a un enemigo");
            }
            if (step == 15) {
                if (p.getHealth() < life[0]) helper.fail("Una flecha de fuera le da");
                if (shots[0].position().distanceTo(center) < radius - 0.2) helper.fail("Una flecha de fuera se queda dentro");
                if (shots[0].isRemoved()) helper.fail("La flecha desaparece en vez de caer");
                if (!shots[1].isRemoved()) helper.fail("Una bola de nieve de fuera no se deshace");
                if (shots[2].position().distanceTo(center) < radius + 1) helper.fail("Lo que dispara él no sale");
                shots[3] = shoot(arrow(in), center.add(-1.4, 1.2, 0), chest, 1.5F);
            }
            if (step < 20) return false;
            if (p.getHealth() >= life[0] && !shots[3].isRemoved()) helper.fail("Para también lo que disparan desde dentro");
            for (Projectile each : shots) each.discard();
            List.of(out, in, pet).forEach(Mob::discard);
            return true;
        });
    }

    /** Uno detrás de otro, cada cual un nivel más; con los tres no se cura nada. A nadie que no tenga delante, y sin nadie no se gasta. */
    @GameTest(template = FLOOR, timeoutTicks = 3600)
    public static void theClawsLeaveThemBleeding(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.LOBO, helper.absoluteVec(sky(5)));
        Mob ahead = husk(helper, p.position().add(0, 0, 3)), behind = husk(helper, p.position().add(0, 0, -3));
        Wolf pet = pet(helper, p, p.position().add(1, 0, 2));
        Vec3 stood = ahead.position();
        float[] one = {0};
        play(helper, p, ahead, step -> {
            if (step == 0) {
                p.setXRot(-90); // al cielo: no hay nadie
                if (use(p) > 0 || NenCapabilityProvider.get(p).getHatsuCooldown("desgarro") > 0) helper.fail("Se gasta sin nadie delante");
                p.setXRot(0);
                if (use(p) <= 0) helper.fail("El Desgarro no cuesta nada");
            }
            if (step == 6) {
                one[0] = lost(ahead);
                if (one[0] <= 0 || Ailment.BLEEDING.level(ahead) != 1) helper.fail("El primer zarpazo quita " + one[0] + " y deja sangrando a " + Ailment.BLEEDING.level(ahead));
            }
            if (step < 18) return false;
            float all = lost(ahead);
            if (Math.abs(all - 3 * one[0]) > one[0] * 0.1F) helper.fail("Los tres quitan " + all + " y el primero " + one[0]);
            if (Ailment.BLEEDING.level(ahead) != 3) helper.fail("Con los tres sangra a nivel " + Ailment.BLEEDING.level(ahead));
            if (ahead.position().distanceTo(stood) > 0.5) helper.fail("Lo aparta de los otros zarpazos");
            ahead.heal(50);
            if (lost(ahead) < all) helper.fail("Se cura sangrando");
            if (lost(behind) > 0 || lost(pet) > 0) helper.fail("Da a quien no toca");
            List.of(ahead, behind, pet).forEach(Mob::discard);
            return true;
        });
    }

    /** Cura más cuanto más herido esté el otro, y nada si no le hace daño. Sin nadie a quien morder no se gasta. */
    @GameTest(template = FLOOR, timeoutTicks = 3600)
    public static void theBiteFeedsOnTheWounded(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.CANIBAL, helper.absoluteVec(sky(6)));
        Mob foe = husk(helper, p.position().add(0, 0, 2.5));
        play(helper, p, foe, step -> {
            p.setXRot(-90);
            if (use(p) > 0) helper.fail("Se gasta sin nadie a quien morder");
            p.setXRot(10);
            float[] fed = new float[3];
            for (int i = 0; i < 3; i++) {
                foe.setHealth(i == 1 ? 250 : 1000);
                foe.invulnerableTime = 0;
                foe.setInvulnerable(i == 2);
                p.setHealth(p.getMaxHealth() / 2);
                float had = p.getHealth();
                if (use(p) <= 0) helper.fail("La Dentellada no cuesta nada");
                fed[i] = p.getHealth() - had;
            }
            if (fed[0] <= 0 || fed[1] < fed[0] * 2) helper.fail("Cura " + fed[0] + " con uno entero y " + fed[1] + " con uno herido");
            if (fed[1] > p.getMaxHealth() * NenConfig.COMMON.villageBiteMost.get() + 0.01) helper.fail("Cura de más: " + fed[1]);
            if (fed[2] != 0) helper.fail("Cura aunque no le haga daño");
            foe.discard();
            return true;
        });
    }

    // ── Lo que dicen ──────────────────────────────────────────────────────────

    /** Cada frase tiene sus textos en los dos idiomas, sin las notas del autor, y no sobra ninguno. Las de los caníbales son quince, con lo suyo escrito en su idioma. */
    @GameTest(template = FLOOR)
    public static void everySayingHasItsTexts(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>(), keys = Arrays.stream(Saying.values()).map(Saying::key).toList();
        for (String code : List.of("es_es", "en_us")) {
            JsonObject texts = lang(code);
            for (String key : keys) {
                if (!texts.has(key) || texts.get(key).getAsString().isBlank()) wrong.add(code + ": falta " + key);
                else if (texts.get(key).getAsString().contains("(")) wrong.add(code + ": lleva una nota " + key);
            }
            texts.keySet().stream().filter(k -> k.startsWith("village.myhunterxh.saying.") && !keys.contains(k)).forEach(k -> wrong.add(code + ": sobra " + k));
            for (Cast who : Saying.people(Race.CANIBAL)) {
                if (!Speaker.isKnown(texts.get("plot.myhunterxh.cast." + who.id()).getAsString())) wrong.add(code + ": " + who + " no está en Speaker");
            }
        }
        if (Saying.people(Race.CANIBAL).size() != 2 || Arrays.stream(Saying.values()).filter(s -> s.race == Race.CANIBAL && !s.original.isBlank()).count() != 15) wrong.add("No están las quince, o quien las dice");
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        helper.succeed();
    }

    /** Las de hombre no las dice una mujer, ni al revés; las de acercarse no se dicen al hablar, ni al revés; y no queda ninguna que no diga nadie. */
    @GameTest(template = FLOOR)
    public static void eachOneSaysTheirOwn(GameTestHelper helper) {
        List<String> wrong = new ArrayList<>();
        for (Saying it : Saying.values()) {
            boolean said = false;
            for (Cast who : Saying.people(it.race)) {
                Saying.By by = Objects.requireNonNull(Saying.voice(who)).by();
                for (Saying.When now : List.of(Saying.When.NEAR, Saying.When.TALK)) {
                    boolean says = Saying.of(who, now).contains(it), should = (it.by == Saying.By.ANYONE || it.by == by) && (it.when == Saying.When.ANYTIME || it.when == now);
                    if (says != should) wrong.add(who + (says ? " dice " : " no dice ") + it + " en " + now);
                    said |= says;
                }
            }
            if (!said) wrong.add("Nadie dice " + it);
        }
        // Unas cuantas, una a una, por lo que pidió el autor para cada una.
        if (Saying.of(Cast.BOCA_VECINO, Saying.When.NEAR).contains(Saying.FATHER) || !Saying.of(Cast.BOCA_VECINA, Saying.When.NEAR).contains(Saying.FATHER)) wrong.add("«Papá» es de ella, al acercarse");
        if (Saying.of(Cast.BOCA_VECINA, Saying.When.TALK).contains(Saying.THOUSAND) || !Saying.of(Cast.BOCA_VECINO, Saying.When.TALK).contains(Saying.THOUSAND)) wrong.add("La cuenta es de él");
        if (Saying.of(Cast.BOCA_VECINO, Saying.When.TALK).contains(Saying.GHOUL) || Saying.of(Cast.BOCA_VECINO, Saying.When.NEAR).contains(Saying.SCENT)) wrong.add("Se dicen cuando no toca");
        if (!Saying.of(Cast.ALA_VECINO, Saying.When.NEAR).isEmpty() || !Saying.of(Cast.ALA_VECINO, Saying.When.TALK).isEmpty()) wrong.add("Un vecino de la aldea humana dice cosas de caníbal");
        if (!wrong.isEmpty()) helper.fail(String.join(" | ", wrong));
        helper.succeed();
    }

    /** Entre dos veces de la misma, se han oído todas las demás que podía decir quien la repite, se mezclen como se mezclen él y ella, pasar y hablar. */
    @GameTest(template = FLOOR)
    public static void noneIsRepeatedBeforeTheRest(GameTestHelper helper) {
        RandomSource random = RandomSource.create(15);
        List<Cast> people = Saying.people(Race.CANIBAL);
        for (int turn = 0; turn < 40; turn++) {
            SequencedSet<Saying> heard = new LinkedHashSet<>();
            List<Saying> said = new ArrayList<>();
            for (int i = 0; i < 200; i++) {
                List<Saying> fit = Saying.of(people.get(random.nextInt(people.size())), random.nextBoolean() ? Saying.When.NEAR : Saying.When.TALK);
                Saying it = Sayings.next(fit, heard, random);
                if (!fit.contains(it)) helper.fail("Dice una que no le toca: " + it);
                int last = said.lastIndexOf(it);
                if (last >= 0 && !said.subList(last, said.size()).containsAll(fit)) helper.fail("Repite " + it + " sin haber dicho antes " + fit.stream().filter(s -> !said.subList(last, said.size()).contains(s)).toList());
                said.add(it);
            }
            if (Set.copyOf(said).size() != 15) helper.fail("En doscientas no han salido las quince: " + Set.copyOf(said));
        }
        helper.succeed();
    }

    /** De lejos nadie dice nada; de cerca, tampoco en mitad de una pelea ni mientras se escucha otra cosa. En calma lo dice uno y no los dos, y al hablarle al otro contesta. */
    @GameTest(template = FLOOR, timeoutTicks = 3600)
    public static void onlyOneSpeaksAsYouPass(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.CANIBAL, helper.absoluteVec(sky(7)));
        INenCapability cap = NenCapabilityProvider.get(p);
        Vec3 spot = p.position(), away = spot.add(0, 0, -24);
        List<CastEntity> two = new ArrayList<>();
        for (Cast who : Saying.people(Race.CANIBAL)) {
            CastEntity one = Stage.stage(helper.getLevel(), who, spot.add(two.isEmpty() ? -1 : 1, 0, 2.5), spot, Sayings::talk);
            one.setNoGravity(true);
            two.add(one);
        }
        p.setPos(away);
        int[] said = {0, 0}; // cuándo la oye, y cuándo ha dejado de escucharla
        play(helper, p, two.getFirst(), step -> {
            int all = Sayings.heard(p).size();
            if (step < 45) {
                if (all > 0) helper.fail("Le hablan desde lejos");
                return false;
            }
            if (step < 90) {
                p.setPos(spot);
                CustomHatsuCast.markCombat(cap);
                if (all > 0) helper.fail("Le hablan en mitad de una pelea");
                return false;
            }
            if (step == 90) {
                Speech.tell(p, "§6[Netero] §fEsto es lo que estaba escuchando cuando ha pasado por delante de los dos.");
                cap.getHatsuCooldowns().clear(); // y la pelea se da por acabada
            }
            if (step < 90 + 3 * Sayings.LOOK) { // esa frase se tarda bastante más en leer
                if (all > 0) helper.fail("Le hablan encima de otra conversación");
                return false;
            }
            if (all == 0) return false;
            if (said[0] == 0) said[0] = step;
            if (all != 1) helper.fail("Al pasar por delante de los dos oye " + Sayings.heard(p));
            // Los dos han vuelto a mirar, y ya ha acabado de leerla: es cuando podría colarse la segunda.
            if (step < said[0] + 3 * Sayings.LOOK || Speech.isListening(p) || StoryDialogue.isPlaying(p)) {
                said[1] = step;
                return false;
            }
            if (step < said[1] + 3 * Sayings.LOOK) return false;
            Saying first = Sayings.heard(p).getFirst();
            if (first.when == Saying.When.TALK) helper.fail("Al acercarse oye una de hablar: " + first);
            CastEntity she = two.getLast();
            she.interact(p, InteractionHand.MAIN_HAND);
            List<Saying> now = Sayings.heard(p);
            if (now.size() != 2 || !Saying.of(she.cast(), Saying.When.TALK).contains(now.getLast())) helper.fail("Al hablarle contesta " + now);
            she.interact(p, InteractionHand.MAIN_HAND);
            if (Sayings.heard(p).size() != 2) helper.fail("Contesta otra vez sin haber acabado");
            two.forEach(CastEntity::discard);
            return true;
        });
    }

    /** Los que se ponen delante para probar están los dos, y se van en cuanto se les deja atrás. */
    @GameTest(template = FLOOR, timeoutTicks = 3600)
    public static void passersLeaveOnTheirOwn(GameTestHelper helper) {
        ServerPlayer p = player(helper, Race.HUMANA, helper.absoluteVec(sky(8)));
        if (Passers.call(p, Race.LOBO) || !Passers.of(p).isEmpty()) helper.fail("Salen lobos, que aún no tienen cara");
        if (!Passers.call(p, Race.CANIBAL)) helper.fail("No sale nadie");
        List<CastEntity> two = Passers.of(p);
        two.forEach(c -> c.setNoGravity(true));
        if (!two.stream().map(CastEntity::cast).toList().equals(Saying.people(Race.CANIBAL))) helper.fail("Salen " + two);
        play(helper, p, two.getFirst(), step -> {
            if (step == 30) {
                if (two.stream().anyMatch(CastEntity::isRemoved)) helper.fail("Se van teniéndolo delante");
                p.setPos(p.position().add(0, 0, -30));
            }
            if (step < 60) return false;
            if (!Passers.of(p).isEmpty() || !two.stream().allMatch(CastEntity::isRemoved)) helper.fail("No se van al quedarse atrás");
            return true;
        });
    }
}
