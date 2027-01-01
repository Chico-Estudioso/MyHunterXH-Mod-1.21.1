package com.myhunterxh.nen.innate;

import com.myhunterxh.nen.NenType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Todo lo del renacer que se guarda con el jugador: cuántas veces, lo que recuerda, los tipos a los que se ha abierto y qué ha visto. Las reglas, en {@link Recall}. */
public final class InnateState {

    /** Escenas del Palacio que ya ha visto. */
    public static final int SEEN_PULSE = 1, SEEN_GUARDIANS = 2, SEEN_DOOR = 4, SEEN_EMPTY = 8, SEEN_RETURN = 16;
    /** Ya ha dado la ofrenda de este renacer: si pierde el combate que va después, no se le pide otra. */
    public static final int OFFERED = 32;
    /** Ya ha despertado de este renacer: ha elegido, y le han dicho lo que le dicen al abrir los ojos. */
    public static final int AWAKENED = 64;

    private int rebirths;
    /** Nivel que tenía al caer: hasta volver a él se aprende más deprisa. */
    private int formerLevel;
    /** Hatsu propio que sobrevivió y sigue dormido, o "". */
    private String dormantHatsu = "";
    /** Los Hatsus que ya no se le olvidan, en el orden en que los eligió. */
    private final Set<String> remembered = new LinkedHashSet<>();
    /** De esos, los que aún esperan a su estrella. */
    private final Set<String> asleep = new LinkedHashSet<>();
    /** Los tipos que ya cuentan como el suyo. */
    private final Set<NenType> opened = EnumSet.noneOf(NenType.class);
    /** Lo que sabía en la vida que acaba de dejar, y cuánto lo había usado. */
    private final Map<String, Integer> past = new TreeMap<>();
    private int scenes;

    public int rebirths() { return rebirths; }
    public void setRebirths(int value) { rebirths = Math.max(0, value); }
    public boolean isReborn() { return rebirths > 0; }

    public int formerLevel() { return formerLevel; }
    public void setFormerLevel(int value) { formerLevel = Math.max(0, value); }

    public String dormantHatsu() { return dormantHatsu; }
    public void setDormantHatsu(String id) { dormantHatsu = id == null ? "" : id; }

    public Collection<String> remembered() { return Collections.unmodifiableSet(remembered); }
    public boolean remembers(String id) { return remembered.contains(id); }
    public boolean isAsleep(String id) { return asleep.contains(id); }
    public Collection<String> asleep() { return Collections.unmodifiableSet(asleep); }
    public Set<NenType> opened() { return Collections.unmodifiableSet(opened); }
    public Map<String, Integer> past() { return Collections.unmodifiableMap(past); }

    /** Cuántas cosas ha elegido ya, contando todas sus vidas. */
    int chosen() { return remembered.size() + opened.size(); }

    void remember(String id, boolean sleeps) {
        remembered.add(id);
        setAsleep(id, sleeps);
    }
    void setAsleep(String id, boolean sleeps) {
        if (sleeps) asleep.add(id);
        else asleep.remove(id);
    }
    void open(NenType type) { opened.add(type); }
    void setPast(Map<String, Integer> known) {
        past.clear();
        past.putAll(known);
    }

    /** Como si no hubiera elegido nada: para volver a probarlo. */
    public void forgetChoices() {
        remembered.clear();
        asleep.clear();
        opened.clear();
        forget(AWAKENED);
    }

    public boolean hasSeen(int scene) { return (scenes & scene) != 0; }
    public void see(int scene) { scenes |= scene; }
    public void forget(int scene) { scenes &= ~scene; }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag(), known = new CompoundTag();
        tag.putInt("rebirths", rebirths);
        tag.putInt("formerLevel", formerLevel);
        tag.putString("dormant", dormantHatsu);
        tag.put("remembered", list(remembered));
        tag.put("asleep", list(asleep));
        tag.put("opened", list(opened.stream().map(NenType::getSerialName).toList()));
        past.forEach(known::putInt);
        tag.put("past", known);
        tag.putInt("scenes", scenes);
        return tag;
    }

    public void load(CompoundTag tag) {
        rebirths = Math.max(0, tag.getInt("rebirths"));
        formerLevel = Math.max(0, tag.getInt("formerLevel"));
        dormantHatsu = tag.getString("dormant");
        read(tag, "remembered", remembered);
        read(tag, "asleep", asleep);
        opened.clear();
        for (Tag each : tag.getList("opened", Tag.TAG_STRING)) opened.add(NenType.byName(each.getAsString()));
        opened.remove(NenType.UNKNOWN);
        past.clear();
        CompoundTag known = tag.getCompound("past");
        for (String id : known.getAllKeys()) past.put(id, known.getInt(id));
        scenes = tag.getInt("scenes");
        // De cuando había habilidades natas: quien ya tenía la suya ya había despertado.
        if (tag.contains("build")) see(AWAKENED);
    }

    private static ListTag list(Collection<String> ids) {
        ListTag out = new ListTag();
        for (String id : ids) out.add(StringTag.valueOf(id));
        return out;
    }

    private static void read(CompoundTag from, String key, Set<String> into) {
        into.clear();
        for (Tag each : from.getList(key, Tag.TAG_STRING)) into.add(each.getAsString());
    }
}
