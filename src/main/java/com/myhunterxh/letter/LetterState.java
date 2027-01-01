package com.myhunterxh.letter;

import net.minecraft.nbt.CompoundTag;

import java.util.EnumMap;
import java.util.Map;

/** Las letras que alguien ya sabe, con la mejor nota que ha sacado en cada una. Se conserva al renacer: es cosa de la mano, no del aura. */
public final class LetterState {

    private final Map<Glyph, Integer> best = new EnumMap<>(Glyph.class);

    /** Su mejor nota, o cero si aún no la sabe. */
    public int best(Glyph g) { return best.getOrDefault(g, 0); }

    public boolean knows(Glyph g) { return best.containsKey(g); }

    /** Cuántas sabe. */
    public int known() { return best.size(); }

    /** Le ha salido con esa nota. True si mejora lo que tenía. */
    public boolean record(Glyph g, int note) {
        if (note <= best(g)) return false;
        best.put(g, note);
        return true;
    }

    public void forget() { best.clear(); }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        best.forEach((g, note) -> tag.putInt(g.id, note));
        return tag;
    }

    public void load(CompoundTag tag) {
        best.clear();
        for (Glyph g : Glyph.values()) if (tag.getInt(g.id) > 0) best.put(g, Math.min(100, tag.getInt(g.id)));
    }
}
