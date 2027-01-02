package com.myhunterxh.gametest;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.ConjuredEntity;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.trick.BloodRite;
import com.myhunterxh.hatsu.trick.Flute;
import com.myhunterxh.hatsu.trick.Heart;
import com.myhunterxh.hatsu.trick.Hearts;
import com.myhunterxh.hatsu.trick.Ink;
import com.myhunterxh.hatsu.trick.Mirages;
import com.myhunterxh.hatsu.trick.Paper;
import com.myhunterxh.hatsu.trick.Pick;
import com.myhunterxh.hatsu.trick.Sketch;
import com.myhunterxh.hatsu.trick.TrickState;
import com.myhunterxh.hatsu.trick.Tricks;
import com.myhunterxh.hatsu.trick.Vessel;
import com.myhunterxh.items.WillfulBladeItem;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.NenAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.technique.GyoHandler;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.network.HeartsLookPacket;
import com.myhunterxh.network.PickTrickPacket;
import com.myhunterxh.weapon.Arm;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/** Los Hatsus que engañan, invocan o piden un precio, y el Arma con voluntad: lo que se pone se recoge, lo prestado vuelve, y nada de eso sale gratis. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TrickTests {

    private static final String FLOOR = "test_floor";

    private TrickTests() {}

    // ── La sala ───────────────────────────────────────────────────────────────

    static ServerPlayer player(GameTestHelper helper, double x, double z) {
        helper.getLevel().getServer().setDifficulty(Difficulty.NORMAL, true);
        ServerPlayer p = MockPlayers.connect(helper.getLevel());
        MockPlayers.ready(p);
        p.setGameMode(GameType.SURVIVAL);
        p.moveTo(helper.absoluteVec(new Vec3(x, 2, z)));
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setNenUnlocked(true);
        cap.setNenType(NenType.SPECIALIST);
        cap.setHunterXP(NenProgression.xpForLevel(40));
        NenProgression.recalculate(cap);
        cap.setNenActivated(true);
        cap.setCurrentAura(cap.getMaxAura());
        NenAttributes.update(p, cap);
        p.setHealth(p.getMaxHealth());
        for (String id : List.of(Ink.ID, Paper.ID, Mirages.ID, Flute.ID, Vessel.ID, BloodRite.ID, Hearts.ID)) cap.learnHatsu(id);
        helper.onEachTick(p::doTick); // sin conexión real nadie le hace avanzar
        return p;
    }

    static <T extends Mob> T mob(GameTestHelper helper, EntityType<T> type, double x, double z, double health) {
        T mob = Objects.requireNonNull(type.create(helper.getLevel()));
        mob.setPos(helper.absoluteVec(new Vec3(x, 2, z)));
        mob.setNoAi(true);
        mob.setPersistenceRequired();
        Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(health);
        mob.setHealth((float) health);
        helper.getLevel().addFreshEntity(mob);
        return mob;
    }

    /** La sala y lo de alrededor. */
    private static AABB room(GameTestHelper helper) { return new AABB(helper.absolutePos(new BlockPos(3, 2, 3))).inflate(40); }

    private static INenCapability cap(LivingEntity e) { return NenCapabilityProvider.get(e); }
    private static TrickState state(ServerPlayer p) { return cap(p).tricks(); }

    /** Lo lanza sin recarga ni falta de aura de por medio: de un toque, o con lo que lleve cargado. Devuelve si ha salido: si ha gastado algo. */
    static boolean use(ServerPlayer p, String id, boolean charged) {
        INenCapability cap = cap(p);
        cap.getHatsuCooldowns().clear();
        cap.setCurrentAura(cap.getMaxAura());
        HatsuTests.press(p, HatsuRegistry.get(id), charged);
        return cap.getCurrentAura() < cap.getMaxAura();
    }

    static boolean use(ServerPlayer p, String id) { return use(p, id, false); }

    static void look(ServerPlayer p, Entity at) { p.lookAt(EntityAnchorArgument.Anchor.EYES, at.getBoundingBox().getCenter()); }

    static void must(GameTestHelper helper, boolean ok, String what) { if (!ok) helper.fail(what); }

    static void finish(GameTestHelper helper, ServerPlayer... players) {
        for (ServerPlayer p : players) {
            Tricks.stop(p);
            p.getInventory().clearContent();
            p.server.getPlayerList().remove(p);
        }
        for (Entity e : helper.getLevel().getEntities((Entity) null, room(helper), e -> !(e instanceof Player))) e.discard();
        helper.succeed();
    }

    private static byte[] scrawl(int dots) {
        byte[] out = new byte[Sketch.SIZE];
        Arrays.fill(out, 0, dots, (byte) 2);
        return out;
    }

    // ── Los textos ────────────────────────────────────────────────────────────

    /** Todo lo que se puede elegir tiene su nombre y su explicación en los dos idiomas. */
    @GameTest(template = FLOOR)
    public static void everyChoiceIsExplained(GameTestHelper helper) {
        List<Pick> all = new ArrayList<>();
        all.addAll(List.of(Pick.Drawn.values()));
        all.addAll(List.of(Pick.Figure.values()));
        all.addAll(List.of(Pick.Use.values()));
        all.addAll(List.of(Pick.Mirage.values()));
        for (String code : List.of("es_es", "en_us")) {
            JsonObject lang;
            try (var in = TrickTests.class.getResourceAsStream("/assets/" + MyHunterXH.MOD_ID + "/lang/" + code + ".json")) {
                lang = JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(in), StandardCharsets.UTF_8)).getAsJsonObject();
            } catch (java.io.IOException e) {
                throw new IllegalStateException(code, e);
            }
            for (Pick pick : all) must(helper, lang.has(pick.key()) && lang.has(pick.key() + ".text"), code + " no explica " + pick.key());
        }
        helper.succeed();
    }

    // ── Tinta viva ────────────────────────────────────────────────────────────

    @GameTest(template = FLOOR, batch = "trucos_tinta", skyAccess = true, timeoutTicks = 200)
    public static void inkIsOnlyInk(GameTestHelper helper) {
        ServerPlayer p = player(helper, 2.5, 2.5);

        // Lo que llega de la pantalla: un dibujo que no mida lo que tiene que medir se queda en blanco, y una tinta que no existe, también.
        CompoundTag extra = new CompoundTag();
        extra.putByteArray("sketch", new byte[300]);
        Tricks.pick(p, new PickTrickPacket(Ink.ID, 99, 0, extra));
        must(helper, state(p).drawn() == Pick.Drawn.TIGER && state(p).sketch().length == Sketch.SIZE, "Se traga un dibujo de otro tamaño");
        byte[] odd = scrawl(40);
        odd[0] = 77;
        odd[1] = -3;
        extra.putByteArray("sketch", odd);
        Tricks.pick(p, new PickTrickPacket(Ink.ID, Pick.Drawn.SKETCH.ordinal(), 0, extra));
        must(helper, Sketch.inked(state(p).sketch()) == 38, "Guarda tintas que no existen: " + Sketch.inked(state(p).sketch()));

        // Casi en blanco no sale nada, y no cuesta nada.
        state(p).setSketch(scrawl(Sketch.LEAST - 1));
        must(helper, !use(p, Ink.ID) && cap(p).getHatsuCooldown(Ink.ID) == 0, "Sale una criatura de un papel en blanco");
        state(p).setSketch(scrawl(120));
        must(helper, use(p, Ink.ID) && ConjuredEntity.of(p).size() == 1, "El dibujo no sale");
        ConjuredEntity drawn = ConjuredEntity.of(p).getFirst();
        must(helper, drawn.kind() == ConjuredEntity.Kind.SKETCH && Sketch.inked(drawn.sketch()) == 120, "No es su dibujo");
        must(helper, !drawn.hurt(p.damageSources().playerAttack(p), 5), "Rompes tu propio dibujo sin querer");

        // El agua lo borra.
        helper.getLevel().setBlockAndUpdate(drawn.blockPosition(), Blocks.WATER.defaultBlockState());
        BlockPos wet = drawn.blockPosition();
        helper.runAfterDelay(20, () -> {
            must(helper, drawn.isRemoved(), "La tinta aguanta en el agua");
            helper.getLevel().setBlockAndUpdate(wet, Blocks.AIR.defaultBlockState());
            for (BlockPos pos : BlockPos.betweenClosed(wet.offset(-8, -1, -8), wet.offset(8, 2, 8))) if (helper.getLevel().getBlockState(pos).is(Blocks.WATER)) helper.getLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());

            state(p).draw(Pick.Drawn.BIRD);
            p.setXRot(-90); // hacia arriba, para no salirse del terreno que está en marcha
            must(helper, use(p, Ink.ID) && p.getVehicle() instanceof ConjuredEntity, "El pájaro no te sube");
        });
        helper.runAfterDelay(45, () -> {
            must(helper, p.getVehicle() != null && p.getY() > helper.absoluteVec(Vec3.ZERO).y + 6, "El pájaro no vuela: va por " + p.getY());
            p.setOnGround(false); // quien no tiene pantalla no lo cuenta
            p.stopRiding();
        });
        helper.runAfterDelay(50, () -> {
            must(helper, ConjuredEntity.of(p).isEmpty(), "El pájaro se queda sin nadie encima");
            must(helper, p.hasEffect(MobEffects.SLOW_FALLING), "Desde ahí arriba se mata");
            finish(helper, p);
        });
    }

    // ── Papel ─────────────────────────────────────────────────────────────────

    private static int diamonds(GameTestHelper helper, ServerPlayer... who) {
        int n = 0;
        for (ServerPlayer p : who) n += p.getInventory().countItem(Items.DIAMOND);
        for (ItemEntity e : helper.getLevel().getEntitiesOfClass(ItemEntity.class, room(helper))) if (e.getItem().is(Items.DIAMOND)) n += e.getItem().getCount();
        return n;
    }

    /** Lo que lleva un papel está siempre en un solo sitio: en camino, en manos de quien lo recibe o de vuelta con su dueño. */
    @GameTest(template = FLOOR, batch = "trucos_papel", timeoutTicks = 300)
    public static void paperNeverLosesItsLoad(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1.5, 1.5), friend = player(helper, 5.5, 5.5);
        state(p).fold(Pick.Figure.CRANE, Pick.Use.CARRY);
        look(p, friend);
        must(helper, !use(p, Paper.ID), "Lanza un papel vacío");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 3));
        must(helper, use(p, Paper.ID) && diamonds(helper, p, friend) == 0, "El papel no se lo lleva");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        must(helper, !use(p, Paper.ID) && p.getMainHandItem().is(Items.STICK), "Lleva dos cosas a la vez");
        // Lo que va de camino se guarda con quien lo manda: si se corta la partida, no se pierde.
        TrickState copy = new TrickState();
        copy.load(state(p).save());
        must(helper, copy.save().getCompound("parcel").getCompound("item").getInt("count") == 3, "Lo que va de camino no se guarda");

        // Lo rompen a medio camino.
        ConjuredEntity crane = ConjuredEntity.of(p).getFirst();
        crane.hurt(p.damageSources().generic(), 50);
        helper.runAfterDelay(25, () -> {
            must(helper, p.getInventory().countItem(Items.DIAMOND) == 3 && diamonds(helper, p, friend) == 3, "Roto el papel, tiene " + p.getInventory().countItem(Items.DIAMOND) + " de " + diamonds(helper, p, friend));
            p.getInventory().clearContent();

            // Llega.
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 5));
            look(p, friend);
            must(helper, use(p, Paper.ID), "No sale el segundo");
        });
        helper.runAfterDelay(70, () -> {
            must(helper, friend.getInventory().countItem(Items.DIAMOND) == 5 && diamonds(helper, p, friend) == 5, "Le llegan " + friend.getInventory().countItem(Items.DIAMOND) + " de " + diamonds(helper, p, friend));
            friend.getInventory().clearContent();

            // Quien lo manda se va: vuelve con él antes de que se guarde.
            p.getInventory().clearContent();
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 7));
            look(p, friend);
            must(helper, use(p, Paper.ID), "No sale el tercero");
            Tricks.stop(p);
            must(helper, p.getInventory().countItem(Items.DIAMOND) == 7 && ConjuredEntity.of(p).isEmpty(), "Al irse no recupera lo suyo");
        });
        helper.runAfterDelay(100, () -> {
            must(helper, diamonds(helper, p, friend) == 7, "Hay " + diamonds(helper, p, friend) + " y tenía siete");
            finish(helper, p, friend);
        });
    }

    // ── Espejismos ────────────────────────────────────────────────────────────

    /** Un golpe despierta a quien sueña, y los tres que se te parecen se deshacen en cuanto te dan. */
    @GameTest(template = FLOOR, batch = "trucos_espejismos", timeoutTicks = 200)
    public static void miragesBreakAtTheFirstBlow(GameTestHelper helper) {
        ServerPlayer p = player(helper, 2.5, 1.5);
        Mob foe = mob(helper, EntityType.HUSK, 3.5, 5.5, 100);
        foe.setTarget(p);
        look(p, foe);
        must(helper, use(p, Mirages.ID) && foe.hasEffect(ModEffects.BOUND) && foe.getTarget() == null, "El suelo que no es no lo para");
        foe.setTarget(p);
        must(helper, foe.getTarget() == null, "Engañado, te vuelve a encontrar");
        foe.hurt(p.damageSources().playerAttack(p), 2);
        must(helper, !foe.hasEffect(ModEffects.BOUND), "Ni a golpes despierta");
        foe.setTarget(p);
        must(helper, foe.getTarget() == p, "Despierto, sigue sin verte");

        state(p).setMirage(Pick.Mirage.LIFE);
        must(helper, use(p, Mirages.ID) && foe.getTarget() == null, "No cree que se muere");

        state(p).setMirage(Pick.Mirage.TWINS);
        Vec3 before = p.position();
        must(helper, use(p, Mirages.ID), "No salen los tres");
        List<SmokeSoldierEntity> twins = helper.getLevel().getEntitiesOfClass(SmokeSoldierEntity.class, p.getBoundingBox().inflate(10), LivingEntity::isAlive);
        must(helper, twins.size() == 3 && p.position().distanceTo(before) > 1, "Salen " + twins.size() + " y te mueves " + p.position().distanceTo(before));
        helper.runAfterDelay(5, () -> {
            p.hurt(p.damageSources().generic(), 1);
            must(helper, twins.stream().allMatch(Entity::isRemoved), "Te dan, y los otros tres siguen ahí");
            finish(helper, p);
        });
    }

    /** A una persona, igual: con un segundo de Zetsu se le pasa, y con Gyo no se lo cree. */
    @GameTest(template = FLOOR, batch = "trucos_espejismos_personas", timeoutTicks = 200)
    public static void aPersonCanSeeThroughAMirage(GameTestHelper helper) {
        ServerPlayer p = player(helper, 2.5, 1.5), other = player(helper, 2.5, 5.5);
        look(p, other);
        must(helper, use(p, Mirages.ID) && other.hasEffect(ModEffects.BOUND), "No engaña a otra persona");
        Stances.enter(other, cap(other), NenTechnique.ZETSU);
        helper.runAfterDelay(10, () -> must(helper, other.hasEffect(ModEffects.BOUND), "Con medio segundo de Zetsu ya despierta"));
        helper.runAfterDelay(30, () -> {
            must(helper, !other.hasEffect(ModEffects.BOUND), "Ni con Zetsu despierta");
            Stances.enter(other, cap(other), NenTechnique.TEN);
            GyoHandler.activate(other, cap(other));
            must(helper, !use(p, Mirages.ID) && !other.hasEffect(ModEffects.BOUND), "Con Gyo también se lo cree");
            finish(helper, p, other);
        });
    }

    // ── Flauta ────────────────────────────────────────────────────────────────

    /** Las tres salen juntas y se van juntas; cortarle el Nen a quien toca las apaga. Y mientras duran, la misma tecla no cuesta aura. */
    @GameTest(template = FLOOR, batch = "trucos_flauta", timeoutTicks = 200)
    public static void silenceEndsTheFlute(GameTestHelper helper) {
        ServerPlayer p = player(helper, 3.5, 3.5);
        must(helper, use(p, Flute.ID) && ConjuredEntity.of(p).size() == 3, "No salen tres: " + ConjuredEntity.of(p).size());
        must(helper, cap(p).getHatsuCooldown(Flute.ID) == 0, "La recarga empieza con las bestias fuera");
        must(helper, !use(p, Flute.ID) && ConjuredEntity.of(p).size() == 3, "Dar una orden cuesta aura");
        p.addEffect(new MobEffectInstance(ModEffects.FORCED_ZETSU, 60));
        helper.runAfterDelay(3, () -> {
            must(helper, ConjuredEntity.of(p).isEmpty(), "Sin Nen, siguen ahí");
            must(helper, cap(p).getHatsuCooldown(Flute.ID) > 0, "Se acaba y no hay que esperar");
            finish(helper, p);
        });
    }

    // ── Dos en uno ────────────────────────────────────────────────────────────

    /** La criatura no está en el mundo mientras vas dentro, vuelve siempre, y vuelve la misma. Salvo que muera contigo: entonces, ni ella ni gratis. */
    @GameTest(template = FLOOR, batch = "trucos_cuerpo", timeoutTicks = 200)
    public static void theBorrowedBodyComesBack(GameTestHelper helper) {
        ServerPlayer p = player(helper, 2.5, 2.5);
        Mob villager = mob(helper, EntityType.VILLAGER, 2.5, 5.5, 10);
        look(p, villager);
        must(helper, !use(p, Vessel.ID) && villager.isAlive(), "Se mete en un aldeano");
        villager.discard();
        Wolf pet = mob(helper, EntityType.WOLF, 2.5, 5.5, 8);
        pet.setTame(true, false);
        pet.setOwnerUUID(UUID.randomUUID());
        look(p, pet);
        must(helper, !use(p, Vessel.ID) && pet.isAlive(), "Se mete en la mascota de otra persona");
        pet.discard();
        Cow strong = mob(helper, EntityType.COW, 2.5, 5.5, 500);
        look(p, strong);
        must(helper, !use(p, Vessel.ID) && strong.isAlive(), "Se mete en quien puede más que tú");
        strong.discard();

        Cow cow = mob(helper, EntityType.COW, 2.5, 5.5, 10);
        cow.setCustomName(Component.literal("Manchas"));
        UUID id = cow.getUUID();
        look(p, cow);
        float own = p.getBbWidth(), life = p.getHealth();
        must(helper, use(p, Vessel.ID) && Vessel.isInside(p) && cow.isRemoved(), "No se mete en la vaca");
        must(helper, p.getBbWidth() > own, "No tiene su tamaño");
        p.hurt(p.damageSources().magic(), 6);
        float mine = life - p.getHealth();
        helper.runAfterDelay(3, () -> {
            must(helper, !use(p, Vessel.ID) && !Vessel.isInside(p) && p.getBbWidth() == own, "No sale");
            List<Cow> back = herd(helper);
            must(helper, back.size() == 1 && back.getFirst().getUUID().equals(id) && "Manchas".equals(back.getFirst().getName().getString()), "No vuelve la misma: " + back);
            float hers = 10 - back.getFirst().getHealth();
            must(helper, mine > 0 && hers > 0 && Math.abs(mine - hers) < 0.1, "El golpe no va a medias: " + mine + " y " + hers);

            // Se va de la partida con ella dentro.
            look(p, back.getFirst());
            p.teleportTo(p.getX(), p.getY(), p.getZ() - 2);
            look(p, back.getFirst());
            must(helper, use(p, Vessel.ID) && herd(helper).isEmpty(), "No vuelve a entrar");
            TrickState saved = new TrickState();
            saved.load(state(p).save());
            Tricks.stop(p);
            must(helper, herd(helper).size() == 1, "Al irse se la lleva");

            // Y si la partida se cortó sin despedirse, al volver la suelta.
            herd(helper).forEach(Entity::discard);
            state(p).load(saved.save());
        });
        helper.runAfterDelay(30, () -> {
            must(helper, herd(helper).size() == 1 && state(p).save().getCompound("host").isEmpty(), "Se corta la partida y se pierde: " + herd(helper).size());
            Cow last = herd(helper).getFirst();
            p.teleportTo(last.getX(), last.getY(), last.getZ() - 2);
            look(p, last);
            p.setHealth(p.getMaxHealth());
            last.setHealth(2);
            must(helper, use(p, Vessel.ID), "No entra la última vez");
            p.hurt(p.damageSources().magic(), 8);
        });
        helper.runAfterDelay(34, () -> {
            must(helper, !Vessel.isInside(p) && herd(helper).isEmpty(), "Muerta, sigue ahí");
            must(helper, p.isAlive() && p.hasEffect(MobEffects.BLINDNESS) && cap(p).getHatsuCooldown(Vessel.ID) > 0, "Que muera contigo dentro sale gratis");
            finish(helper, p);
        });
    }

    private static List<Cow> herd(GameTestHelper helper) { return helper.getLevel().getEntitiesOfClass(Cow.class, room(helper), Entity::isAlive); }

    // ── Ritual de sangre ──────────────────────────────────────────────────────

    /** Hace falta sangre, tiene que doler, dentro del círculo, y nunca llega a matar a quien se corta. */
    @GameTest(template = FLOOR, batch = "trucos_sangre", timeoutTicks = 300)
    public static void theRiteIsPaidInBlood(GameTestHelper helper) {
        ServerPlayer p = player(helper, 1.5, 1.5);
        Mob foe = mob(helper, EntityType.HUSK, 5.5, 5.5, 1000), bones = mob(helper, EntityType.SKELETON, 5.5, 1.5, 100);
        must(helper, !use(p, BloodRite.ID), "Hay ritual sin sangre");
        BloodRite.sample(p, bones);
        must(helper, !use(p, BloodRite.ID), "Unos huesos tienen sangre");
        foe.hurt(p.damageSources().playerAttack(p), 1);
        must(helper, !use(p, BloodRite.ID), "A puñetazos también se saca sangre");
        foe.invulnerableTime = 0;
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        foe.hurt(p.damageSources().playerAttack(p), 1);
        must(helper, !use(p, BloodRite.ID), "Vale cualquier filo");
        foe.invulnerableTime = 0;
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Arm.GUADANA.item()));
        foe.hurt(p.damageSources().playerAttack(p), 1);
        p.setGameMode(GameType.CREATIVE);
        must(helper, !use(p, BloodRite.ID), "En creativo no duele, y vale");
        p.setGameMode(GameType.SURVIVAL);
        must(helper, use(p, BloodRite.ID), "Con su sangre, no hay círculo");

        helper.runAfterDelay(25, () -> {
            float mine = p.getHealth(), theirs = foe.getHealth();
            use(p, BloodRite.ID);
            must(helper, p.getHealth() < mine && foe.getHealth() < theirs, "Un corte: yo " + (mine - p.getHealth()) + ", el otro " + (theirs - foe.getHealth()));
            use(p, BloodRite.ID);
            must(helper, p.getHealth() >= mine * 0.8, "Dos cortes de una vez");
        });
        helper.runAfterDelay(50, () -> {
            // Un golpe que no duele no le llega. Uno que duele, sí, venga de donde venga.
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 5, 4));
            float theirs = foe.getHealth();
            p.hurt(p.damageSources().generic(), 5);
            must(helper, foe.getHealth() == theirs, "Le llega un golpe que no te ha dolido");
            p.removeEffect(MobEffects.DAMAGE_RESISTANCE);
            p.invulnerableTime = 0;
            p.hurt(p.damageSources().generic(), 5);
            must(helper, foe.getHealth() < theirs, "No le llega el golpe de otro");

            // En las últimas, ni un corte más.
            p.setHealth(1.5F);
            use(p, BloodRite.ID);
            must(helper, p.getHealth() == 1.5F, "Se corta en las últimas");
            p.setHealth(p.getMaxHealth());

            // Fuera del círculo no pasa nada.
            p.teleportTo(p.getX() + 4, p.getY(), p.getZ());
        });
        helper.runAfterDelay(75, () -> {
            float theirs = foe.getHealth();
            use(p, BloodRite.ID);
            p.hurt(p.damageSources().generic(), 5);
            must(helper, foe.getHealth() == theirs, "Fuera del círculo también le llega");
        });
        helper.runAfterDelay(150, () -> {
            must(helper, !state(p).isOut(BloodRite.ID) && cap(p).getHatsuCooldown(BloodRite.ID) > 0, "El círculo no se borra al salir");
            finish(helper, p);
        });
    }

    // ── Cinco corazones ───────────────────────────────────────────────────────

    /** Cada criatura de Tinta, Papel y Flauta tiene su modelo, lo que brilla y los movimientos que se le piden. */
    @GameTest(template = FLOOR, batch = "trucos_cuerpos")
    public static void everyCreatureHasItsBody(GameTestHelper helper) throws Exception {
        for (ConjuredEntity.Kind kind : ConjuredEntity.Kind.values()) {
            if (kind == ConjuredEntity.Kind.SKETCH) {
                must(helper, kind.body == null, "El dibujo de cada jugador sale con relieve, no con un modelo");
                continue;
            }
            String id = kind.body.model();
            must(helper, !BodyTests.bones(id).isEmpty(), "Sin huesos " + id);
            for (String file : new String[] {id, id + "_glowmask"}) must(helper, TrickTests.class.getResource("/assets/myhunterxh/textures/entity/" + file + ".png") != null, "Falta la textura " + file);
            Set<String> has = BodyTests.clips(id).keySet();
            must(helper, has.containsAll(List.of("born", "gone")) && (has.contains("idle") || has.contains("fly")), id + " no sabe salir, estarse o irse: " + has);
            must(helper, kind.body.walk() == 0 || has.contains("walk"), id + " no sabe andar");
            must(helper, kind.body.run() == 0 || has.contains("run") || has.contains("go"), id + " no sabe correr");
            must(helper, !List.of(ConjuredEntity.Kind.CERBERUS, ConjuredEntity.Kind.HYDRA, ConjuredEntity.Kind.GRIFFIN).contains(kind) || has.containsAll(List.of("attack", "nip")), id + " no sabe pegar: " + has);
        }
        helper.succeed();
    }

    /** Solo de alguien fuerte, solo si cae, uno de cada cual y cinco como mucho. Cada uno da una vida o un Hatsu, y se acaba. */
    @GameTest(template = FLOOR, batch = "trucos_corazones", timeoutTicks = 200)
    public static void everyHeartIsSpentOnce(GameTestHelper helper) {
        ServerPlayer p = player(helper, 2.5, 2.5);
        Mob weak = mob(helper, EntityType.HUSK, 2.5, 5.5, 500);
        look(p, weak);
        must(helper, use(p, Hearts.ID), "No le mete la mano");
        weak.setHealth(0.1F);
        weak.invulnerableTime = 0;
        weak.hurt(p.damageSources().playerAttack(p), 100);
        must(helper, state(p).hearts().isEmpty(), "Se queda el corazón de cualquiera");
        weak.discard();

        for (int i = 0; i < 2; i++) { // el segundo es igual que el primero: ya lo tiene
            Mob strong = mob(helper, ModWorldNpcs.CAZADOR_RENEGADO.get(), 2.5, 5.5, 500);
            cap(strong).setNenUnlocked(true);
            cap(strong).setNenType(NenType.EMITTER);
            cap(strong).setHunterXP(NenProgression.xpForLevel(NenConfig.COMMON.trickHeartLevel.get() + 10));
            look(p, strong);
            must(helper, use(p, Hearts.ID) && state(p).hearts().size() == (i == 0 ? 0 : 1), "Se lo arranca sin vencerle");
            strong.setHealth(0.1F);
            strong.invulnerableTime = 0;
            strong.hurt(p.damageSources().playerAttack(p), 100);
            must(helper, state(p).hearts().size() == 1, "Vencido, lleva " + state(p).hearts().size());
            strong.discard();
        }
        Heart first = state(p).worn();
        must(helper, first != null && first.hatsu() != null && first.hatsu().type() == NenType.EMITTER, "El corazón no guarda un Hatsu suyo: " + first);

        // Con cinco no cabe otro, y todo eso se guarda.
        for (int i = 0; i < 9; i++) state(p).addHeart(new Heart("entity.minecraft.husk", "aura_burst"));
        must(helper, state(p).hearts().size() == TrickState.MOST_HEARTS, "Le caben " + state(p).hearts().size());
        TrickState copy = new TrickState();
        copy.loadHearts(state(p).saveHearts());
        must(helper, copy.hearts().equals(state(p).hearts()), "No se guardan");

        // Lo que se le ve a la espalda: los cinco, y solo con el Hatsu en la barra.
        cap(p).setEquippedHatsus(List.of());
        HeartsLookPacket look = HeartsLookPacket.of(p);
        must(helper, look.colors().length == TrickState.MOST_HEARTS && !look.shown(), "Sin llevarlo en la barra, a la espalda: " + look);
        cap(p).setEquippedHatsus(List.of(Hearts.ID));
        must(helper, HeartsLookPacket.of(p).shown() && !HeartsLookPacket.of(p).looksLike(look), "Con él en la barra no se le ven");

        // Mantenerlo gasta el elegido; ir a morir, otro, pero no dos seguidos.
        state(p).wear(3);
        CastAnim.beginCharge(p, HatsuRegistry.get(Hearts.ID));
        helper.runAfterDelay(NenConfig.COMMON.hatsuChargeMaxTicks.get(), () -> {
            must(helper, use(p, Hearts.ID, true) && state(p).hearts().size() == 4, "Lanzarlo no gasta uno: quedan " + state(p).hearts().size());
            must(helper, state(p).lifeWait() == 0, "Ya ha gastado una vida");
            p.invulnerableTime = 0;
            p.hurt(p.damageSources().generic(), 10_000);
            must(helper, p.isAlive() && p.getHealth() > 1 && state(p).hearts().size() == 3 && state(p).lifeWait() > 0, "No le levanta: " + p.getHealth() + " con " + state(p).hearts().size());
            finish(helper, p);
        });
    }

    // ── El Arma con voluntad ──────────────────────────────────────────────────

    /** Muerde hasta que ha comido bastante contigo; aceptada, da parte de lo que come; a otra persona, vuelve a morder. */
    @GameTest(template = FLOOR, batch = "trucos_arma", timeoutTicks = 200)
    public static void theBladeChoosesItsHand(GameTestHelper helper) {
        ServerPlayer p = player(helper, 2.5, 2.5), other = player(helper, 4.5, 2.5);
        Mob plain = mob(helper, EntityType.HUSK, 2.5, 4.5, 1000), rich = mob(helper, ModWorldNpcs.CAZADOR_RENEGADO.get(), 4.5, 5.5, 1000);
        cap(rich).setNenUnlocked(true);
        cap(rich).setMaxAura(500);
        cap(rich).setCurrentAura(500);
        ItemStack blade = new ItemStack(ModItems.WILLFUL_BLADE.get());
        p.setItemInHand(InteractionHand.MAIN_HAND, blade);
        WillfulBladeItem item = ModItems.WILLFUL_BLADE.get();

        float life = p.getHealth();
        item.postHurtEnemy(blade, plain, p);
        must(helper, p.getHealth() < life, "No muerde a quien no conoce");
        must(helper, WillfulBladeItem.eaten(blade) == 0, "Come de quien no tiene aura");
        item.postHurtEnemy(blade, rich, p);
        float eaten = WillfulBladeItem.eaten(blade);
        must(helper, eaten > 0 && Math.abs(500 - cap(rich).getCurrentAura() - eaten) < 0.1, "Come " + eaten + " y le quita " + (500 - cap(rich).getCurrentAura()));
        p.setHealth(1);
        p.invulnerableTime = 0;
        item.postHurtEnemy(blade, plain, p);
        must(helper, p.isAlive() && p.getHealth() >= 1, "Mata a quien la lleva");

        p.setHealth(p.getMaxHealth());
        WillfulBladeItem.feed(blade, p, NenConfig.COMMON.trickBladeFood.get());
        must(helper, WillfulBladeItem.accepts(blade, p) && !WillfulBladeItem.accepts(blade, other), "No sabe quién le ha dado de comer");
        p.invulnerableTime = 0;
        life = p.getHealth();
        cap(p).setCurrentAura(10);
        item.postHurtEnemy(blade, rich, p);
        must(helper, p.getHealth() == life && cap(p).getCurrentAura() > 10, "Aceptada, o muerde o no reparte");
        WillfulBladeItem.feed(blade, other, 1);
        must(helper, !WillfulBladeItem.accepts(blade, p) && !WillfulBladeItem.accepts(blade, other), "En otras manos no vuelve a empezar");

        // Sin comer, se le pasa.
        int hunger = NenConfig.COMMON.trickBladeHunger.get();
        NenConfig.COMMON.trickBladeHunger.set(20);
        WillfulBladeItem.feed(blade, p, NenConfig.COMMON.trickBladeFood.get());
        helper.runAfterDelay(30, () -> {
            boolean hungry = !WillfulBladeItem.accepts(blade, p);
            NenConfig.COMMON.trickBladeHunger.set(hunger);
            must(helper, hungry, "Nunca tiene hambre");
            finish(helper, p, other);
        });
    }
}
