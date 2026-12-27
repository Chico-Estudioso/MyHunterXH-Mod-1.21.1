package com.myhunterxh.race;

import com.myhunterxh.common.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * De qué raza es un jugador. Se elige al crear el personaje, vale para todo ese mundo y no se pierde al renacer. Lo que se le da mejor y peor a
 * cada una es de {@link Trait}, y lo que hace, de {@link Races}. <b>Ninguna pega más fuerte que otra.</b>
 */
public enum Race {
    /** La de siempre: es la única que elige linaje. */
    HUMANA("humana", 0xD6AA5A),
    VAMPIRO("vampiro", 0xD62842),
    AUTOMATA("automata", 0x60CEE2),
    AGUA("agua", 0x3C96DC),
    LOBO("lobo", 0xC4A078),
    CANIBAL("canibal", 0xC83C7C);

    public final String id;
    public final int color;

    Race(String id, int color) {
        this.id = id;
        this.color = color;
    }

    /** El nombre del pueblo: «Vampiros». */
    public Component label() { return Component.translatable("race.myhunterxh." + id); }

    /** Lo que pone en su carnet: «Carnet de vampiro». */
    public Component card() { return Component.translatable("race.myhunterxh." + id + ".card"); }

    /** Una línea sobre quiénes son. */
    public Component about() { return Component.translatable("race.myhunterxh." + id + ".about"); }

    public List<Trait> traits() { return Trait.of(this); }

    public ItemStack emblem() {
        return new ItemStack(switch (this) {
            case HUMANA -> Items.BREAD;
            case VAMPIRO -> ModItems.BLOOD_VIAL.get();
            case AUTOMATA -> Items.IRON_INGOT;
            case AGUA -> Items.HEART_OF_THE_SEA;
            case LOBO -> Items.BONE;
            case CANIBAL -> ModItems.FLESH_PERSON.get();
        });
    }

    /** La de ese nombre; quien no diga ninguna es humana, como todas las partidas de antes. */
    public static Race byId(String id) {
        for (Race r : values()) if (r.id.equals(id)) return r;
        return HUMANA;
    }
}
