package com.myhunterxh.race.piece;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/** Los cinco sitios del cuerpo donde cabe algo. */
public enum Slot {
    CABEZA, BRAZOS, PECHO, PIERNAS, CORAZON;

    public final String id = name().toLowerCase(Locale.ROOT);

    public Component label() { return Component.translatable("piece.myhunterxh.slot." + id); }

    public static Slot byId(String id) {
        for (Slot s : values()) if (s.id.equals(id)) return s;
        return null;
    }
}
