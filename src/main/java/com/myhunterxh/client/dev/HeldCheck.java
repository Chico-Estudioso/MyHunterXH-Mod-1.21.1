package com.myhunterxh.client.dev;

import com.mojang.blaze3d.vertex.PoseStack;
import com.myhunterxh.MyHunterXH;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Los objetos con cuerpo (los que en la mano son un modelo y en el inventario, su dibujo): en tus manos, en las de otros, en marcos, en el suelo y en el inventario. Los encuentra solo, así que uno nuevo sale
 * sin apuntarlo aquí. Deja una línea {@code OBJETO} por cada uno. Cómo se hacen: docs/blockbench/RECETA-OBJETOS.md.
 */
final class HeldCheck {

    private static final List<Item> HELD = new ArrayList<>();
    private static final List<ItemStack> KEPT = new ArrayList<>();
    private static Vec3 home;
    private static GameType mode = GameType.CREATIVE;

    private HeldCheck() {}

    static void plan(Minecraft mc) {
        ClientCheck.then(1, () -> {
            home = mc.player.position();
            find(mc);
            ClientCheck.server(p -> {
                KEPT.clear();
                for (int i = 0; i < p.getInventory().getContainerSize(); i++) KEPT.add(p.getInventory().getItem(i).copy());
                p.getInventory().clearContent();
                p.connection.teleport(home.x, home.y, home.z, 0, 0);
            });
            mc.player.getInventory().selected = 0;
            ClientCheck.inside(mc);
        });
        // De dos en dos: uno en cada mano. Dieciocho fotos como mucho, y las que sobren no salen.
        for (int i = 0; i < 18; i++) {
            int at = i;
            ClientCheck.then(1, () -> { if (2 * at < HELD.size()) ClientCheck.server(p -> hold(p, 2 * at)); });
            ClientCheck.when(() -> 2 * at >= HELD.size() || mc.player.getMainHandItem().is(HELD.get(2 * at)), 40, () -> { if (2 * at < HELD.size()) ClientCheck.photo(mc, "objetos-ojos-" + (at + 1)); }, 14);
        }
        ClientCheck.then(1, () -> { ClientCheck.server(p -> hold(p, 0)); ClientCheck.watch(mc, home, new double[] {-1.5, 1.7, 2.2}, new double[] {0, 1.1, 0}); });
        ClientCheck.then(14, () -> ClientCheck.photo(mc, "objetos-fuera"));
        ClientCheck.then(1, () -> {
            ClientCheck.server(p -> { p.getInventory().clearContent(); others(p); });
            ClientCheck.watch(mc, home, new double[] {0, 2.2, 0.4}, new double[] {0, 1.0, 5});
        });
        ClientCheck.then(20, () -> { ClientCheck.photo(mc, "objetos-otros"); ClientCheck.server(p -> { gone(p); frames(p); }); });
        ClientCheck.then(20, () -> {
            if (mc.level.getEntitiesOfClass(ItemFrame.class, mc.player.getBoundingBox().inflate(16)).size() < HELD.size()) ClientCheck.error("Faltan marcos en la pared");
            ClientCheck.watch(mc, home, new double[] {0, 1.7, 1.4}, new double[] {0, 1.7, 5});
        });
        ClientCheck.then(6, () -> { ClientCheck.photo(mc, "objetos-marcos"); ClientCheck.server(p -> { gone(p); floor(p); }); });
        ClientCheck.then(20, () -> { ClientCheck.watch(mc, home, new double[] {0, 2.6, 0.6}, new double[] {0, 0.2, 3.6}); });
        // En creativo se abriría por otra pestaña.
        ClientCheck.then(4, () -> { ClientCheck.photo(mc, "objetos-suelo"); ClientCheck.server(p -> { gone(p); mode = p.gameMode.getGameModeForPlayer(); p.setGameMode(GameType.SURVIVAL); for (int i = 0; i < Math.min(27, HELD.size()); i++) p.getInventory().setItem(9 + i, new ItemStack(HELD.get(i))); }); });
        ClientCheck.then(10, () -> { ClientCheck.inside(mc); mc.setScreen(new InventoryScreen(mc.player)); });
        ClientCheck.then(6, () -> { ClientCheck.photo(mc, "objetos-inventario"); mc.setScreen(null); });
        ClientCheck.then(1, () -> ClientCheck.server(p -> { p.setGameMode(mode); for (int i = 0; i < KEPT.size(); i++) p.getInventory().setItem(i, KEPT.get(i)); }));
    }

    /** Los del mod que en la mano no son lo mismo que en el inventario, y que no les falte ni una cara. */
    private static void find(Minecraft mc) {
        HELD.clear();
        for (Item item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(MyHunterXH.MOD_ID)) continue;
            BakedModel all = mc.getItemRenderer().getItemModelShaper().getItemModel(new ItemStack(item)), hand = all.applyTransform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, new PoseStack(), false), flat = all.applyTransform(ItemDisplayContext.GUI, new PoseStack(), false);
            if (hand == flat) continue;
            HELD.add(item);
            List<BakedQuad> faces = hand.getQuads(null, null, RandomSource.create()), icon = flat.getQuads(null, null, RandomSource.create());
            MyHunterXH.LOGGER.info("OBJETO {}: {} caras en la mano y {} en el inventario", id.getPath(), faces.size(), icon.size());
            if (faces.size() < 30) ClientCheck.error(id.getPath() + " no tiene cuerpo en la mano");
            if (icon.isEmpty()) ClientCheck.error(id.getPath() + " no se ve en el inventario");
            for (List<BakedQuad> some : List.of(faces, icon))
                if (some.stream().anyMatch(q -> q.getSprite().contents().name().equals(MissingTextureAtlasSprite.getLocation()))) ClientCheck.error("A " + id.getPath() + " le falta una textura");
        }
        if (HELD.isEmpty()) ClientCheck.error("Ningún objeto tiene cuerpo en la mano");
    }

    private static ItemStack stack(int at) { return at < HELD.size() ? new ItemStack(HELD.get(at)) : ItemStack.EMPTY; }

    private static void hold(ServerPlayer p, int first) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack(first));
        p.setItemInHand(InteractionHand.OFF_HAND, stack(first + 1));
    }

    /** Una fila de soportes de cara a la cámara, cada uno con dos. */
    private static void others(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        int many = (HELD.size() + 1) / 2;
        for (int i = 0; i < many; i++) {
            ArmorStand who = new ArmorStand(level, home.x + 1.1 * (i - (many - 1) / 2.0), home.y, home.z + 5);
            who.setShowArms(true);
            who.setYRot(180);
            who.setItemInHand(InteractionHand.MAIN_HAND, stack(2 * i));
            who.setItemInHand(InteractionHand.OFF_HAND, stack(2 * i + 1));
            level.addFreshEntity(who);
        }
    }

    /** Una pared de tablas con un marco por objeto. */
    private static void frames(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockPos base = BlockPos.containing(home).offset(0, 0, 5);
        for (BlockPos at : wall(base)) level.setBlock(at, Blocks.SPRUCE_PLANKS.defaultBlockState(), 2);
        for (int i = 0; i < HELD.size(); i++) {
            ItemFrame frame = new ItemFrame(level, base.offset(3 - i % 6, 2 - i / 6, -1), Direction.NORTH);
            frame.setItem(stack(i), false);
            level.addFreshEntity(frame);
        }
    }

    private static Iterable<BlockPos> wall(BlockPos base) { return BlockPos.betweenClosed(base.offset(-3, 0, 0), base.offset(4, 3, 0)); }

    private static void floor(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        for (int i = 0; i < HELD.size(); i++) {
            ItemEntity e = new ItemEntity(level, home.x + 0.9 * (i % 6 - 2.5), home.y + 0.1, home.z + 2.6 + i / 6, stack(i), 0, 0, 0);
            e.setNeverPickUp();
            level.addFreshEntity(e);
        }
    }

    private static void gone(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        level.getEntitiesOfClass(Entity.class, p.getBoundingBox().inflate(16), e -> e instanceof ArmorStand || e instanceof ItemFrame || e instanceof ItemEntity).forEach(Entity::discard);
        for (BlockPos at : wall(BlockPos.containing(home).offset(0, 0, 5))) if (level.getBlockState(at).is(Blocks.SPRUCE_PLANKS)) level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
    }
}
