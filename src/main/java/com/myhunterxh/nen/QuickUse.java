package com.myhunterxh.nen;

import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.Nullable;

/**
 * Lo que hace el Nen al agacharse y hacer clic derecho. Es un gesto que usan muchos mods: cada uno se puede apagar. Apagado no se
 * escucha, y ya está: la recarga la lleva el servidor y corre igual, así que apagarlo y encenderlo no la salta.
 */
public enum QuickUse {
    /** Con las manos vacías. */
    MAU("mau"),
    /** Con un arma o una herramienta en la mano. */
    SHU("shu"),
    /** Con las manos vacías, la gente del agua, mirando al agua: marca un charco. */
    PUDDLE("puddle");

    public final String id;

    QuickUse(String id) { this.id = id; }

    public boolean isOff(INenCapability cap) { return (cap.getQuickOff() >> ordinal() & 1) != 0; }

    public void set(INenCapability cap, boolean off) {
        int bit = 1 << ordinal();
        cap.setQuickOff(off ? cap.getQuickOff() | bit : cap.getQuickOff() & ~bit);
    }

    /** Lo que se dice al cambiarlo. */
    public MutableComponent told(INenCapability cap, boolean off) { return Component.translatable(off ? key(cap, ".off") : "quick.myhunterxh." + id + ".on"); }

    /** Para qué sirve apagarlo. */
    public MutableComponent about(@Nullable INenCapability cap) { return Component.translatable(key(cap, ".what")); }

    /** Apagar el de la Mau no le cuesta lo mismo a quien no tiene tecla para ella. */
    private String key(@Nullable INenCapability cap, String end) {
        String key = "quick.myhunterxh." + id + end;
        return this == MAU ? Loadout.mauKey(cap, key) : key;
    }
}
