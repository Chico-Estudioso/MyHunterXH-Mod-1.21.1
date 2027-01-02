package com.myhunterxh.nen.technique;

import net.minecraft.nbt.CompoundTag;

import java.util.EnumMap;
import java.util.Map;

/** Las veces que alguien ha usado bien cada postura y cada técnica de aura <b>en esta vida</b>. Qué cuenta y qué da, en {@link Mastery}. Al renacer empieza de cero. */
public final class MasteryState {

    private final Map<Mastery, Integer> uses = new EnumMap<>(Mastery.class);

    public int uses(Mastery of) { return uses.getOrDefault(of, 0); }
    public void set(Mastery of, int times) { uses.put(of, Math.max(0, times)); }
    void add(Mastery of) { uses.merge(of, 1, Integer::sum); }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        uses.forEach((of, times) -> tag.putInt(of.id(), times));
        return tag;
    }

    public void load(CompoundTag tag) {
        uses.clear();
        for (Mastery of : Mastery.values()) if (tag.contains(of.id())) uses.put(of, tag.getInt(of.id()));
    }

    public void copyFrom(MasteryState other) { load(other.save()); }
}
