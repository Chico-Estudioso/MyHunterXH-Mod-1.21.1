package com.myhunterxh.village;

import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.village.tale.Tale;
import net.minecraft.nbt.CompoundTag;

import java.util.EnumMap;
import java.util.Map;

/** Lo que lleva hecho alguien en la aldea de cada raza. Se queda al renacer, también si se cambia de raza: al volver a ser de esa, sigue por donde iba. */
public final class VillageState {

    private static final class Mine {
        /** Combates ganados y el día en que perdió el último, o -1. */
        int wins;
        long lost = -1;
        /** Ha cruzado su entrada alguna vez. */
        boolean found;
        /** Por dónde va en «¿De dónde vengo?». */
        final Tale tale = new Tale();
    }

    private final Map<Hollow, Mine> homes = new EnumMap<>(Hollow.class);

    private Mine of(Hollow home) { return homes.computeIfAbsent(home, h -> new Mine()); }

    /** El combate que le toca, o null si ya los ha ganado todos. */
    public Round next(Hollow home) {
        int wins = of(home).wins;
        return wins >= Round.values().length ? null : Round.values()[wins];
    }

    public Tale tale(Hollow home) { return of(home).tale; }

    public boolean isFound(Hollow home) { return of(home).found; }

    public void find(Hollow home) { of(home).found = true; }

    public int wins(Hollow home) { return of(home).wins; }

    /** Ha ganado el torneo: manda en esa aldea. */
    public boolean isChief(Hollow home) { return of(home).wins >= Round.values().length; }

    /** ¿Ha perdido hoy? */
    public boolean isSpent(Hollow home, long day) { return of(home).lost == day; }

    void win(Hollow home) { of(home).wins = Math.min(Round.values().length, of(home).wins + 1); }
    void lose(Hollow home, long day) { of(home).lost = day; }

    /** Por donde se quiera. Para probar. */
    public void set(Hollow home, int wins) {
        of(home).wins = Math.clamp(wins, 0, Round.values().length);
        of(home).lost = -1;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        homes.forEach((home, mine) -> {
            CompoundTag one = new CompoundTag();
            one.putInt("wins", mine.wins);
            one.putLong("lost", mine.lost);
            one.putBoolean("found", mine.found);
            one.put("tale", mine.tale.save());
            tag.put(home.id(), one);
        });
        return tag;
    }

    public void load(CompoundTag tag) {
        homes.clear();
        for (Hollow home : Hollow.values()) {
            if (!tag.contains(home.id())) continue;
            CompoundTag one = tag.getCompound(home.id());
            set(home, one.getInt("wins"));
            of(home).lost = one.getLong("lost");
            of(home).found = one.getBoolean("found");
            of(home).tale.load(one.getCompound("tale"));
        }
    }

    public void copyFrom(VillageState other) { load(other.save()); }
}
