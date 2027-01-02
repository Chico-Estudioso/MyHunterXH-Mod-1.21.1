package com.myhunterxh.race;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.nen.HunterAttribute;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * De qué raza es un jugador. Se elige al crear el personaje, vale para todo ese mundo y no se pierde al renacer. Lo que se le da mejor y peor a
 * cada una es de {@link Trait}, y lo que hace, de {@link Races}. <b>Ninguna pega más fuerte que otra.</b>
 */
public enum Race {
    /** La de siempre: es la única que elige linaje. */
    HUMANA("humana", 0xD6AA5A, null),
    VAMPIRO("vampiro", 0xD62842, HunterAttribute.RESISTENCIA, HunterAttribute.PERCEPCION, HunterAttribute.AGILIDAD),
    AUTOMATA("automata", 0x60CEE2, HunterAttribute.AGILIDAD, HunterAttribute.RESISTENCIA, HunterAttribute.CONTROL),
    AGUA("agua", 0x3C96DC, HunterAttribute.FUERZA, HunterAttribute.AURA, HunterAttribute.CONTROL),
    LOBO("lobo", 0xC4A078, HunterAttribute.CONTROL, HunterAttribute.AGILIDAD, HunterAttribute.PERCEPCION),
    CANIBAL("canibal", 0xC83C7C, HunterAttribute.CONTROL, HunterAttribute.RESISTENCIA, HunterAttribute.AGILIDAD);

    public final String id;
    public final int color;
    /** Los atributos que se le dan mejor y el que se le da peor. Cuánto, en {@code HunterAttributes.race}. A la humana, ninguno. */
    public final List<HunterAttribute> better;
    public final @Nullable HunterAttribute worse;

    Race(String id, int color, @Nullable HunterAttribute worse, HunterAttribute... better) {
        this.id = id;
        this.color = color;
        this.worse = worse;
        this.better = List.of(better);
    }

    /** El nombre del pueblo: «Vampiros». */
    public Component label() { return Component.translatable("race.myhunterxh." + id); }

    /** Lo que pone en su carnet: «Carnet de vampiro». */
    public Component card() { return Component.translatable("race.myhunterxh." + id + ".card"); }

    /** Una línea sobre quiénes son. */
    public Component about() { return Component.translatable("race.myhunterxh." + id + ".about"); }

    /** «▲ Percepción, Agilidad +10». Solo tiene sentido donde hay un {@link #worse}. */
    public Component gains() {
        return Component.translatable("race.myhunterxh.gains", Component.translatable(better.get(0).key()), Component.translatable(better.get(1).key()), NenConfig.COMMON.raceBetter.get());
    }

    /** «▼ Resistencia −10». */
    public Component loses() { return Component.translatable("race.myhunterxh.loses", Component.translatable(worse.key()), NenConfig.COMMON.raceWorse.get()); }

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
