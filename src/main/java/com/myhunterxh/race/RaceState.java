package com.myhunterxh.race;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** De qué raza es y lo que le va pasando por serlo. Es su cuerpo, no su aura: al renacer se queda entero. */
public final class RaceState {

    /** El cuerpo chorreando. */
    public static final int SOAKED = 100;

    private Race race = Race.HUMANA;
    /** Lo mojado que está, de 0 a {@link #SOAKED}. Solo lo lleva la gente del agua. */
    private double wet;
    /** De qué criaturas ha probado la carne, por su nombre de registro. */
    private final Set<String> tasted = new LinkedHashSet<>();
    /** Cuándo volvió a beber el último golpe. No se guarda. */
    private long sipAt = Long.MIN_VALUE / 2;
    private boolean dirty;

    public Race race() { return race; }
    public boolean is(Race which) { return race == which; }

    public void setRace(Race next) {
        if (next == race) return;
        race = next;
        wet = 0;
        dirty = true;
    }

    public double wet() { return wet; }

    public void setWet(double value) {
        double next = Math.clamp(value, 0, SOAKED);
        dirty |= (int) next != (int) wet; // al cliente, solo cuando se nota
        wet = next;
    }

    public Set<String> tasted() { return Collections.unmodifiableSet(tasted); }

    /** Cierto si es la primera vez. */
    public boolean taste(String who) {
        if (!tasted.add(who)) return false;
        return dirty = true;
    }

    /** ¿Puede volver a beber? Si puede, se apunta. */
    boolean sip(long now, int every) {
        if (sipAt <= now && now - sipAt < every) return false;
        sipAt = now;
        return true;
    }

    public boolean takeDirty() {
        boolean was = dirty;
        dirty = false;
        return was;
    }

    /** Lo que ven los demás. */
    public CompoundTag look() {
        CompoundTag tag = new CompoundTag();
        tag.putString("race", race.id);
        return tag;
    }

    public CompoundTag save() {
        CompoundTag tag = look();
        tag.putDouble("wet", wet);
        ListTag list = new ListTag();
        for (String s : tasted) list.add(StringTag.valueOf(s));
        tag.put("tasted", list);
        return tag;
    }

    public void load(CompoundTag tag) {
        race = Race.byId(tag.getString("race"));
        wet = Math.clamp(tag.getDouble("wet"), 0, SOAKED);
        tasted.clear();
        for (Tag t : tag.getList("tasted", Tag.TAG_STRING)) tasted.add(t.getAsString());
    }

    public void copyFrom(RaceState other) { load(other.save()); }
}
