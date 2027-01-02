package com.myhunterxh.weapon;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Lo que enseña Nobunaga, que no enseña ningún Hatsu: a llevar un arma de Nen. El Shu le dura más y, con confianza, le cuesta menos y las esperas son más cortas, igual que
 * con las técnicas de los demás. <b>No pega más fuerte.</b>
 */
public final class Drill {

    private Drill() {}

    public static boolean knows(INenCapability cap) {
        HatsuUmbrellas.Umbrella u = HatsuUmbrellas.forMentor(Teacher.NOBUNAGA.id);
        return u != null && cap.hasUnlockedUmbrella(u.id());
    }

    private static boolean has(INenCapability cap, Bonds.Level least) { return knows(cap) && Bonds.is(cap, Teacher.NOBUNAGA, least); }

    /** Lo que dura el Shu en eso que empuña, en ticks. */
    public static long lasts(INenCapability cap, ItemStack stack) {
        int normal = NenConfig.COMMON.imbueDurationTicks.get();
        return Arm.of(stack) != null && knows(cap) ? Math.round(normal * NenConfig.COMMON.armDrillShu.get()) : normal;
    }

    /** Y el aura que cuesta ponérselo. */
    public static float cost(INenCapability cap, ItemStack stack) {
        float normal = NenConfig.COMMON.imbueAuraCost.get().floatValue();
        return Arm.of(stack) != null && has(cap, Bonds.Level.DISCIPULO) ? normal * (1 - NenConfig.COMMON.bondAura.get().floatValue()) : normal;
    }

    /** Lo que tarda el arma en poder repetir lo suyo. */
    static void rest(ServerPlayer p, ItemStack arm, int ticks) {
        double less = has(NenCapabilityProvider.get(p), Bonds.Level.COMPANERO) ? NenConfig.COMMON.bondCooldown.get() : 0;
        p.getCooldowns().addCooldown(arm.getItem(), (int) Math.round(ticks * (1 - less)));
    }

    /** Al empezar con él. A quien no lleve ninguna le deja una katana: sin arma no hay nada que enseñar. */
    public static void begin(ServerPlayer p) {
        p.sendSystemMessage(Component.translatable("arm.myhunterxh.drill.learned"));
        if (p.getInventory().items.stream().anyMatch(s -> Arm.of(s) != null) || Arm.of(p.getOffhandItem()) != null) return;
        ItemStack blade = new ItemStack(Arm.KATANA.item());
        p.sendSystemMessage(Component.translatable("arm.myhunterxh.drill.gift", blade.getHoverName()));
        if (!p.getInventory().add(blade)) p.drop(blade, false);
    }
}
