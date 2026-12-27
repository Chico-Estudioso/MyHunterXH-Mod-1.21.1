package com.myhunterxh.race;

import net.minecraft.world.entity.LivingEntity;

/** A quién está curando ahora mismo una poción. Lo apuntan los mixins de los dos efectos que curan, y dura lo que dura esa llamada. */
public final class Potion {

    private static LivingEntity healing;

    private Potion() {}

    public static void starts(LivingEntity who) {
        if (!who.level().isClientSide()) healing = who;
    }

    public static void ends() { healing = null; }

    static boolean isHealing(LivingEntity who) { return who == healing; }
}
