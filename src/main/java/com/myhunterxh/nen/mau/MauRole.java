package com.myhunterxh.nen.mau;

import com.myhunterxh.common.config.NenConfig;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/** Para qué sirve una Mau. Es lo que decide cuánto cuesta y cuánto hay que esperar después. */
public enum MauRole {
    /** Un golpe rápido. Pega menos que un Hatsu de Principiante sin cargar. */
    OFFENSE(0xFF9A6A),
    /** Corta, desvía, encierra o aparta: el daño lo pone lo que se lance después. */
    GAP(0x8FD0FF),
    /** Para moverse y mirar. No hace daño. */
    EXPLORE(0x9AE6A0);

    public final String id = name().toLowerCase(Locale.ROOT);
    public final int color;

    MauRole(int color) { this.color = color; }

    public float aura() {
        NenConfig c = NenConfig.COMMON;
        return (switch (this) {
            case OFFENSE -> c.mauAuraOffense;
            case GAP -> c.mauAuraGap;
            case EXPLORE -> c.mauAuraExplore;
        }).get().floatValue();
    }

    /** Ticks hasta poder lanzar otra, sea la que sea. */
    public int rest() {
        NenConfig c = NenConfig.COMMON;
        return Math.max(1, (switch (this) {
            case OFFENSE -> c.mauRestOffense;
            case GAP -> c.mauRestGap;
            case EXPLORE -> c.mauRestExplore;
        }).get());
    }

    public Component title() { return Component.translatable("mau.myhunterxh.role." + id); }
}
