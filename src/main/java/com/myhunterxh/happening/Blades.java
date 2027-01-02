package com.myhunterxh.happening;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * De quién es cada Arma con voluntad que se ha ganado. Una por persona: mientras la lleve encima de vez en cuando no vuelve a salir nadie con otra. Si la pierde o
 * la deja guardada muchos días, la espada se busca otra mano y se la puede volver a ganar, y entonces la de antes, si aparece, se queda en una espada corriente.
 * Vive en el mundo, así que da igual morir o renacer. Las que salen de una orden o del modo creativo no cuentan.
 */
public final class Blades extends SavedData {

    private static final String FILE = "myhunterxh_armas_con_voluntad", BLADE = "blade", CHOSEN = "chosen";
    private static final int DAY = 24000;
    /** Cada cuánto se apunta que la sigue llevando. */
    private static final int NOTES = 1200;

    /** Cuál es la suya y la última vez que la llevaba encima. */
    private record Bond(UUID blade, long seen) {}

    private final Map<UUID, Bond> all = new HashMap<>();

    public static Blades of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Blades::new, Blades::load), FILE);
    }

    public static Blades load(CompoundTag tag, HolderLookup.Provider registries) {
        Blades out = new Blades();
        for (String id : tag.getAllKeys()) {
            CompoundTag t = tag.getCompound(id);
            out.all.put(UUID.fromString(id), new Bond(t.getUUID(BLADE), t.getLong("seen")));
        }
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        all.forEach((id, bond) -> {
            CompoundTag t = new CompoundTag();
            t.putUUID(BLADE, bond.blade);
            t.putLong("seen", bond.seen);
            tag.put(id.toString(), t);
        });
        return tag;
    }

    private static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }

    /** ¿Tiene la suya? La lleva encima, o hace poco que la llevaba. */
    public boolean has(ServerPlayer p) {
        Bond bond = all.get(p.getUUID());
        if (bond != null && now(p) - bond.seen < Math.round(NenConfig.COMMON.happenWandererLost.get() * DAY)) return true;
        return p.getInventory().hasAnyMatching(Blades::is) || p.getEnderChestInventory().hasAnyMatching(Blades::is);
    }

    private static boolean is(ItemStack stack) { return stack.is(ModItems.WILLFUL_BLADE.get()); }

    /** La espada le elige: hace la suya. Si tenía otra de antes, deja de valer. */
    public ItemStack forge(ServerPlayer p) {
        UUID blade = UUID.randomUUID();
        all.put(p.getUUID(), new Bond(blade, now(p)));
        setDirty();
        ItemStack made = new ItemStack(ModItems.WILLFUL_BLADE.get());
        CustomData.update(DataComponents.CUSTOM_DATA, made, tag -> {
            tag.putUUID(BLADE, blade);
            tag.putUUID(CHOSEN, p.getUUID());
        });
        return made;
    }

    /** Alguien la lleva encima. Si la ganó él, se apunta; si quien la ganó ya tiene otra, esta se queda en una espada corriente, con sus encantamientos. */
    public static void carried(ServerPlayer p, ItemStack stack) {
        CompoundTag mind = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!mind.hasUUID(BLADE) || !mind.hasUUID(CHOSEN)) return;
        Blades blades = of(p.server);
        UUID first = mind.getUUID(CHOSEN), blade = mind.getUUID(BLADE);
        Bond bond = blades.all.get(first);
        if (bond != null && !bond.blade.equals(blade)) {
            fade(p, stack);
            return;
        }
        if (!first.equals(p.getUUID()) || bond != null && now(p) - bond.seen < NOTES) return;
        blades.all.put(first, new Bond(blade, now(p)));
        blades.setDirty();
    }

    private static void fade(ServerPlayer p, ItemStack old) {
        Inventory bag = p.getInventory();
        for (int i = 0; i < bag.getContainerSize(); i++) {
            if (bag.getItem(i) != old) continue;
            ItemStack plain = old.transmuteCopy(Items.DIAMOND_SWORD, 1);
            plain.remove(DataComponents.CUSTOM_DATA);
            bag.setItem(i, plain);
            p.sendSystemMessage(HappeningKind.tr("wanderer.faded"));
            return;
        }
    }
}
