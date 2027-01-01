package com.myhunterxh.gametest;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.matter.Mist;
import com.myhunterxh.hatsu.matter.Sea;
import com.myhunterxh.hatsu.matter.Shape;
import com.myhunterxh.items.Lent;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Objects;

/** Los Hatsus de materia, en lo que no cabe en {@code HatsuTests}: lo que hacen agachado, que lo prestado no se quede y que a los suyos no les toque. */
@GameTestHolder(MyHunterXH.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MatterTests {

    private static final String FLOOR = "test_floor";

    /** Quien los lanza, en medio del suelo de la prueba. */
    private record Spot(GameTestHelper helper, ServerPlayer p, INenCapability cap, ServerLevel level, Vec3 home) {

        static Spot of(GameTestHelper helper) {
            ServerPlayer p = HatsuTests.player(helper);
            Vec3 home = helper.absoluteVec(new Vec3(3.5, 2, 2.5));
            p.teleportTo(home.x, home.y, home.z);
            p.getInventory().clearContent();
            helper.onEachTick(() -> { if (!p.hasDisconnected()) p.doTick(); });
            return new Spot(helper, p, NenCapabilityProvider.get(p), helper.getLevel(), home);
        }

        Vec3 at(double x, double y, double z) { return home.add(x, y, z); }

        BlockPos pos(double x, double y, double z) { return BlockPos.containing(at(x, y, z)); }

        void look(Vec3 at) { p.lookAt(EntityAnchorArgument.Anchor.EYES, at); }

        <T extends Mob> T put(EntityType<T> type, Vec3 at) {
            T mob = Objects.requireNonNull(type.create(level));
            mob.setPos(at);
            level.addFreshEntity(mob);
            mob.setNoAi(true);
            mob.setPersistenceRequired();
            Objects.requireNonNull(mob.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(200);
            mob.setHealth(200);
            return mob;
        }

        Wolf pet(Vec3 at) {
            Wolf wolf = put(EntityType.WOLF, at);
            wolf.tame(p);
            wolf.setHealth(wolf.getMaxHealth());
            return wolf;
        }

        /** Sin mirar aura ni recarga: eso ya lo prueba {@code HatsuTests}. */
        void cast(String id, boolean sneak, float charge) {
            HatsuTechnique tech = HatsuRegistry.get(id);
            p.setShiftKeyDown(sneak);
            boolean out = charge > 0 ? tech.executeCharged(p, cap, charge) : tech.execute(p, cap);
            p.setShiftKeyDown(false);
            check(out, id + " no sale");
        }

        void check(boolean ok, String wrong) { if (!ok) helper.fail(wrong); }

        int count(Item item) { return p.getInventory().countItem(item); }

        void done() {
            level.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24)).forEach(Mob::discard);
            level.getServer().getPlayerList().remove(p);
            helper.succeed();
        }
    }

    /** ¿Ni una gota de mar en {@code reach} bloques a la redonda? */
    static boolean isDry(ServerLevel level, BlockPos at, int reach) {
        return BlockPos.betweenClosedStream(at.offset(-reach, -4, -reach), at.offset(reach, 6, reach)).noneMatch(pos -> level.getBlockState(pos).is(ModBlocks.LENT_SEA));
    }

    /** El hilo tendido ata al enemigo que lo cruza y no a tu mascota, y las púas del cuerpo tampoco la pinchan. */
    @GameTest(template = FLOOR, batch = "materia_hilo", timeoutTicks = 200)
    public static void threadAndThorns(GameTestHelper helper) {
        Spot s = Spot.of(helper);
        s.look(s.at(0, 0, 2));
        s.cast("aura_web", true, 0);
        Wolf pet = s.pet(s.at(0, 0, 2));
        helper.runAfterDelay(5, () -> {
            s.check(!pet.hasEffect(ModEffects.BOUND), "El hilo ata a tu mascota");
            Mob foe = s.put(EntityType.HUSK, s.at(1, 0, 2));
            helper.runAfterDelay(3, () -> {
                s.check(foe.hasEffect(ModEffects.BOUND) && foe.hasEffect(MobEffects.GLOWING), "El hilo no ata a quien lo cruza");
                Mob next = s.put(EntityType.HUSK, s.at(-1, 0, 2));
                helper.runAfterDelay(3, () -> {
                    s.check(!next.hasEffect(ModEffects.BOUND), "El hilo no se rompe al atar a uno");
                    float before = pet.getHealth(), his = foe.getHealth();
                    s.cast("bone_thorns", true, 0);
                    s.check(pet.getHealth() == before, "Las púas pinchan a tu mascota");
                    s.check(foe.getHealth() < his, "Las púas del cuerpo no pinchan a quien está pegado");
                    s.cast("bone_thorns", true, 1);
                    s.check(Lent.is(s.p.getMainHandItem()), "Agachado y a plena carga no te quedas con una púa");
                    s.check(Bonds.giftValue(Teacher.SILVA, s.p.getMainHandItem()) == 0, "Una púa prestada vale como regalo");
                    s.done();
                });
            });
        });
    }

    /** Lo de oro no se tira, no se guarda y no se junta: solo hay uno. */
    @GameTest(template = FLOOR, batch = "materia_prestado", timeoutTicks = 200)
    public static void lentThingsStayWithYou(GameTestHelper helper) {
        Spot s = Spot.of(helper);
        s.check(Shape.chosen(s.cap, "spider_gold") == Shape.SWORD, "Sin elegir nada, el oro no es una espada");
        s.cast("spider_gold", false, 0.1F);
        s.cap.setShape("spider_gold", "pickaxe");
        s.cast("spider_gold", false, 1);
        s.check(s.count(Items.GOLDEN_SWORD) == 0 && s.count(Items.GOLDEN_PICKAXE) == 1, "Se sostienen dos cosas de oro a la vez");
        ItemStack made = s.p.getMainHandItem();
        s.check(made.isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()), "A plena carga no pica como el diamante");
        s.p.drop(true);
        s.check(s.count(Items.GOLDEN_PICKAXE) == 0, "No se deshace al tirarlo");
        s.check(s.level.getEntitiesOfClass(ItemEntity.class, s.p.getBoundingBox().inflate(8)).stream().noneMatch(e -> Lent.is(e.getItem())), "Se puede tirar al suelo");

        s.cast("spider_gold", false, 0.1F);
        SimpleContainer box = new SimpleContainer(27);
        s.p.openMenu(new SimpleMenuProvider((id, mine, who) -> ChestMenu.threeRows(id, mine, box), Component.literal("caja")));
        box.setItem(0, s.p.getMainHandItem().copy());
        s.p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.runAfterDelay(2, () -> {
            s.check(box.isEmpty(), "Se puede guardar en un cofre");
            s.p.closeContainer();
            // Lo elegido aguanta al guardarse y al salir; lo que no existe vuelve a lo primero.
            s.cap.setShape("scale_model", "tower");
            NenCapability loaded = new NenCapability();
            loaded.deserializeNBT(s.p.registryAccess(), ((NenCapability) s.cap).serializeNBT(s.p.registryAccess()));
            s.check(Shape.chosen(loaded, "scale_model") == Shape.TOWER, "No se guarda la forma elegida");
            loaded.setShape("scale_model", "castillo");
            s.check(Shape.chosen(loaded, "scale_model") == Shape.WALL, "Una forma que no existe no vuelve a la primera");
            s.done();
        });
    }

    /** Los bloques prestados se recogen al acabar y, si nadie los sostiene, solos. Y quien levanta una torre acaba encima. */
    @GameTest(template = FLOOR, batch = "materia_bloques", skyAccess = true, timeoutTicks = 400)
    public static void lentBlocksGoAway(GameTestHelper helper) {
        Spot s = Spot.of(helper);
        NenConfig cfg = NenConfig.COMMON;
        cfg.branchSeconds.set(3);
        s.cast("branches", true, 0);
        List<Block> kinds = List.of(ModBlocks.LENT_MODEL.get(), ModBlocks.LENT_WOOD.get(), ModBlocks.SPIDER_GOLD.get(), ModBlocks.LENT_SEA.get());
        // Como los que quedarían de una partida que se ha cortado: puestos, y sin nadie.
        for (int i = 0; i < kinds.size(); i++) s.level.setBlockAndUpdate(s.pos(-3, 1 + i, 2), kinds.get(i).defaultBlockState());
        helper.runAfterDelay(30, () -> {
            cfg.branchSeconds.set(cfg.branchSeconds.getDefault());
            s.check(s.p.getY() > s.home.y + 5, "El tronco no sube a quien lo lanza: está a " + (s.p.getY() - s.home.y));
            s.check(s.level.getBlockState(s.pos(0, 2, 0)).is(ModBlocks.LENT_WOOD), "No hay tronco debajo");
        });
        helper.runAfterDelay(120, () -> {
            for (int y = 0; y < 9; y++) for (int x = -1; x <= 1; x++) s.check(s.level.getBlockState(s.pos(x, y, 0)).isAir(), "El tronco no se recoge");
            for (int i = 0; i < kinds.size(); i++) s.check(s.level.getBlockState(s.pos(-3, 1 + i, 2)).isAir(), "Nadie lo sostiene y se queda: " + kinds.get(i));
            s.p.teleportTo(s.home.x, s.home.y, s.home.z);
            s.look(s.at(0, 1, 6));
            s.cap.setShape("scale_model", "wall");
            s.cast("scale_model", false, 0);
        });
        helper.runAfterDelay(140, () -> {
            s.check(s.level.getBlockState(s.pos(0, 1, 2)).is(ModBlocks.LENT_MODEL), "No sale el muro");
            leave(s);
        });
        helper.runAfterDelay(160, () -> {
            s.check(s.level.getBlockState(s.pos(0, 1, 2)).isAir(), "Se va quien lo levantó y el muro se queda");
            helper.succeed();
        });
    }

    /** Como si cerrara el juego. */
    private static void leave(Spot s) {
        s.p.disconnect();
        s.level.getServer().getPlayerList().remove(s.p);
    }

    /** En la niebla no se ve a más de tres bloques, menos quien la ha lanzado y los suyos que no son personas. */
    @GameTest(template = FLOOR, batch = "materia_niebla", timeoutTicks = 200)
    public static void mistHides(GameTestHelper helper) {
        Spot s = Spot.of(helper);
        Mob far = s.put(EntityType.HUSK, s.at(0, 0, 4)), near = s.put(EntityType.HUSK, s.at(0, 0, 2));
        Wolf pet = s.pet(s.at(-2, 0, 4));
        s.check(!Mist.hides(far, s.p), "Hay niebla sin haberla lanzado");
        NenConfig.COMMON.mistSeconds.set(1);
        s.cast("mist_field", false, 0);
        NenConfig.COMMON.mistSeconds.set(NenConfig.COMMON.mistSeconds.getDefault());
        s.check(Mist.hides(far, s.p), "Se ve a cuatro bloques dentro de la niebla");
        s.check(!Mist.hides(near, s.p), "No se ve ni a dos bloques");
        s.check(!Mist.hides(s.p, far), "Quien la lanza tampoco ve");
        s.check(!Mist.hides(pet, s.p), "Tu mascota se pierde");
        helper.runAfterDelay(30, () -> {
            s.check(!Mist.hides(far, s.p), "La niebla no se quita");
            s.done();
        });
    }

    /** El mar no atraviesa paredes, sube al agacharse y se recoge entero aunque quien lo lanzó cierre el juego. */
    @GameTest(template = FLOOR, batch = "materia_mar", timeoutTicks = 200)
    public static void seaKeepsToItself(GameTestHelper helper) {
        Spot s = Spot.of(helper);
        NenConfig cfg = NenConfig.COMMON;
        BlockPos dry = s.pos(2, 1, 1);
        List<BlockPos> walls = List.of(dry.above(), dry.below(), dry.north(), dry.south(), dry.east(), dry.west());
        for (BlockPos pos : walls) s.level.setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        String why = Sea.hindrance(s.p);
        s.check(why == null, "Aquí no se abre: " + why);
        cfg.seaRadius.set(5);
        s.cast("open_sea", false, 0);
        helper.runAfterDelay(10, () -> {
            cfg.seaRadius.set(cfg.seaRadius.getDefault());
            s.check(s.level.getBlockState(s.pos(0, 1, 2)).is(ModBlocks.LENT_SEA), "No sube dos bloques");
            s.check(!s.level.getBlockState(s.pos(0, 2, 2)).is(ModBlocks.LENT_SEA), "Sube de más");
            s.check(s.level.getBlockState(dry).isAir(), "El agua atraviesa las paredes");
            s.check(Sea.isOpen(s.cap), "No queda apuntado que está abierto");
            s.cast("open_sea", true, 0);
        });
        helper.runAfterDelay(20, () -> {
            s.check(s.level.getBlockState(s.pos(0, 2, 2)).is(ModBlocks.LENT_SEA), "Agachado no sube otro bloque");
            for (BlockPos pos : walls) s.level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            leave(s);
            helper.runAfterDelay(20, () -> {
                s.check(isDry(s.level, BlockPos.containing(s.home), 8), "Se va quien lo abrió y queda agua");
                s.check(Sea.of(s.p) == null, "El mar sigue abierto");
                int rest = HatsuRegistry.get("open_sea").cooldownTicks();
                s.check(s.cap.getHatsuCooldown("open_sea") > rest * 0.5, "Saliendo se libra de la recarga: le quedan " + s.cap.getHatsuCooldown("open_sea"));
                helper.succeed();
            });
        });
    }

    /** El escudo de hierro para una flecha, y la arena sujeta sin hacer daño. */
    @GameTest(template = FLOOR, batch = "materia_hierro", timeoutTicks = 200)
    public static void ironHolds(GameTestHelper helper) {
        Spot s = Spot.of(helper);
        Mob foe = s.put(EntityType.HUSK, s.at(0, 0, 4));
        s.cast("iron_dust", true, 0);
        Arrow arrow = new Arrow(s.level, s.home.x, s.home.y + 1.2, s.home.z + 3.4, new ItemStack(Items.ARROW), null);
        arrow.setOwner(foe);
        arrow.shoot(0, 0, -1, 1, 0);
        s.level.addFreshEntity(arrow);
        float whole = s.p.getHealth();
        helper.runAfterDelay(15, () -> {
            s.check(s.p.getHealth() >= whole, "El escudo deja pasar la flecha");
            arrow.discard();
            s.look(s.at(0, 0, 3.5));
            s.cast("iron_dust", true, 1);
            helper.runAfterDelay(15, () -> {
                s.check(foe.hasEffect(ModEffects.BOUND), "La arena no sujeta");
                s.check(foe.getHealth() == foe.getMaxHealth(), "La arena hace daño");
                s.done();
            });
        });
    }
}
