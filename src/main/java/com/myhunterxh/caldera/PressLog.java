package com.myhunterxh.caldera;

import com.myhunterxh.common.config.NenConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Cuántas veces ha usado hoy la Prensa cada persona. Vive en el mundo, así que da igual morir, renacer o cambiar de Caldera. */
public final class PressLog extends SavedData {

    private static final String FILE = "myhunterxh_prensa";
    private static final int DAY = 24000;

    /** El día que es, las veces que la ha usado y las que le ha echado carbón. */
    private record Today(long day, int used, int stoked) {}

    private final Map<UUID, Today> all = new HashMap<>();

    public static PressLog of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(PressLog::new, PressLog::load), FILE);
    }

    public static PressLog load(CompoundTag tag, HolderLookup.Provider registries) {
        PressLog log = new PressLog();
        for (String id : tag.getAllKeys()) {
            CompoundTag t = tag.getCompound(id);
            log.all.put(UUID.fromString(id), new Today(t.getLong("Day"), t.getInt("Used"), t.getInt("Coal")));
        }
        return log;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        all.forEach((id, today) -> {
            CompoundTag t = new CompoundTag();
            t.putLong("Day", today.day);
            t.putInt("Used", today.used);
            t.putInt("Coal", today.stoked);
            tag.put(id.toString(), t);
        });
        return tag;
    }

    private Today today(Player p) {
        long day = p.getServer().overworld().getDayTime() / DAY;
        Today last = all.get(p.getUUID());
        return last == null || last.day != day ? new Today(day, 0, 0) : last;
    }

    /** Las veces que le quedan hoy. */
    public int left(Player p) {
        Today t = today(p);
        return Math.max(0, NenConfig.COMMON.pressDaily.get() + t.stoked - t.used);
    }

    /** Las veces que todavía se le puede echar carbón hoy. */
    public int extra(Player p) { return Math.max(0, NenConfig.COMMON.pressExtra.get() - today(p).stoked); }

    void use(Player p) { put(p, 1, 0); }

    void stoke(Player p) { put(p, 0, 1); }

    private void put(Player p, int used, int stoked) {
        Today t = today(p);
        all.put(p.getUUID(), new Today(t.day, t.used + used, t.stoked + stoked));
        setDirty();
    }

    /** Como si hoy no la hubiera tocado. */
    void forget(Player p) {
        all.remove(p.getUUID());
        setDirty();
    }
}
