package com.myhunterxh.foe;

import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Una costumbre de quien pelea: en qué se fija y qué hace cuando lo ve. Cada uno sabe una o dos ({@link Habits}), y el más fuerte no es el que
 * más pega, sino el que más sabe. Siempre reacciona a algo que se ve, con el retraso de una persona, y siempre avisa: ninguna lee las teclas de nadie.
 */
public enum Habit {
    /** Te ve cargar un Hatsu y te tira algo rápido, o se te echa encima. */
    CUTS("corta"),
    /** Responde a tu carga con la suya: si las sueltas a la vez, chocan. */
    CLASHES("choca"),
    /** Con poca vida se va, se esconde en Zetsu y vuelve recuperado. */
    RETREATS("se_aparta"),
    /** Un golpe escondido con In, o un doble. */
    TRICKS("engana"),
    /** A la cuarta vez seguida que le lanzas lo mismo, lo esquiva. */
    LEARNS("se_cansa"),
    /** Cosa de jefes: te ve cargar y manda a uno de los suyos a cortarte. */
    ORDERS("manda");

    public final String id;

    Habit(String id) { this.id = id; }

    public Component title() { return Component.translatable("habit.myhunterxh." + id); }
    /** Qué hace y cómo se le gana. */
    public Component about() { return Component.translatable("habit.myhunterxh." + id + ".text"); }

    public static Habit byId(String id) {
        for (Habit h : values()) if (h.id.equals(id)) return h;
        return null;
    }

    public static int mask(Set<Habit> some) {
        int mask = 0;
        for (Habit h : some) mask |= 1 << h.ordinal();
        return mask;
    }

    public static List<Habit> read(int mask) {
        List<Habit> out = new ArrayList<>();
        for (Habit h : values()) if ((mask & 1 << h.ordinal()) != 0) out.add(h);
        return out;
    }
}
