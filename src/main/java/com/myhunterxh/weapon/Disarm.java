package com.myhunterxh.weapon;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.NenMentor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Set;

/**
 * Sin lo que llevaba en la mano un rato. A un enemigo se le guarda en sus propios datos y se le devuelve: aunque la partida se corte, al volver a cargarlo lo
 * recupera. A otra persona solo se le mete en la mochila: nunca se le cae ni se le quita.
 */
public final class Disarm {

    private static final String KEY = "myhunterxh_disarmed";
    private static final ResourceLocation WEAK = MyHunterXH.id("disarmed");
    private static final Set<Mob> WITHOUT = new HashSet<>();

    private Disarm() {}

    /** True si se la ha quitado. Ni jefes ni instructores la sueltan, ni hay nada que quitar a quien va con las manos vacías. */
    static boolean take(LivingEntity e, int ticks) {
        if (Boss.is(e) || e instanceof NenMentor || e.getMainHandItem().isEmpty()) return false;
        if (e instanceof Player p) return stow(p);
        if (!(e instanceof Mob mob) || isDisarmed(mob)) return false;
        CompoundTag kept = new CompoundTag();
        kept.put("item", mob.getMainHandItem().save(mob.registryAccess()));
        kept.putLong("until", mob.level().getGameTime() + ticks);
        mob.getPersistentData().put(KEY, kept);
        mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        AttributeInstance hits = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (hits != null) hits.addOrUpdateTransientModifier(new AttributeModifier(WEAK, -NenConfig.COMMON.armDisarmWeak.get(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        WITHOUT.add(mob);
        return true;
    }

    public static boolean isDisarmed(LivingEntity e) { return e.getPersistentData().contains(KEY); }

    /** A la mochila, fuera de la barra. Si no le cabe, se queda como estaba. */
    private static boolean stow(Player p) {
        Inventory bag = p.getInventory();
        for (int slot = Inventory.getSelectionSize(); slot < Inventory.INVENTORY_SIZE; slot++) {
            if (!bag.getItem(slot).isEmpty()) continue;
            bag.setItem(slot, bag.getItem(bag.selected));
            bag.setItem(bag.selected, ItemStack.EMPTY);
            return true;
        }
        return false;
    }

    /** Vuelve a tener lo suyo. Si entretanto ha cogido otra cosa, se queda con la de antes. */
    static void giveBack(Mob mob) {
        WITHOUT.remove(mob);
        CompoundTag kept = mob.getPersistentData().getCompound(KEY);
        mob.getPersistentData().remove(KEY);
        AttributeInstance hits = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        if (hits != null) hits.removeModifier(WEAK);
        ItemStack.parse(mob.registryAccess(), kept.getCompound("item")).ifPresent(had -> {
            if (!mob.getMainHandItem().isEmpty()) mob.spawnAtLocation(mob.getMainHandItem());
            mob.setItemSlot(EquipmentSlot.MAINHAND, had);
        });
    }

    static void tick() {
        if (WITHOUT.isEmpty()) return;
        for (Mob mob : Set.copyOf(WITHOUT)) {
            if (mob.isRemoved()) WITHOUT.remove(mob); // al volver a cargarse lo cuenta loaded()
            else if (mob.level().getGameTime() >= mob.getPersistentData().getCompound(KEY).getLong("until")) giveBack(mob);
        }
    }

    /** Si tiene algo suyo todavía guardado, se le devuelve ya. */
    static void loaded(Mob mob) { if (isDisarmed(mob)) giveBack(mob); }

    static void clear() { WITHOUT.clear(); }
}
