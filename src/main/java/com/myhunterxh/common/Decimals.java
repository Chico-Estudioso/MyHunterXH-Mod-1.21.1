package com.myhunterxh.common;

import net.minecraft.network.chat.Component;

/** Una cifra con un decimal como se escribe en cada idioma: «2,5» o «2.5». Sin nada detrás si es entera. */
public final class Decimals {

    private Decimals() {}

    public static Component of(double v) {
        long tenths = Math.round(v * 10);
        return tenths % 10 == 0 ? Component.literal(String.valueOf(tenths / 10))
                : Component.translatable("gui.myhunterxh.decimal", (tenths < 0 && tenths > -10 ? "-" : "") + tenths / 10, Math.abs(tenths % 10));
    }
}
