package com.myhunterxh.caldera;

import com.myhunterxh.worldgen.Calderas;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Lo que ha pasado en las Calderas que no estaban bien. Es del mundo y no de quien juega: arreglada una, lo está para todos y para siempre. */
public final class Fates extends SavedData {

    private static final String FILE = "myhunterxh_calderas";

    /** El de una. */
    static final class Fate {
        /** Qué está arreglado, un bit por parte: en la tomada hay una (echarlos); en la apagada, seis ({@code CalderaPlans.wakes}). */
        private int parts;
        /** Las partes que ya se notan en todo el pueblo. */
        private int settled;
        /** De cada parte, los trozos de terreno donde ya se nota. Los demás esperan a cargarse. */
        final LongSet[] mended = new LongSet[Repair.MOST];
        /** El cofre de la apagada, ya abierto. */
        boolean looted;
        /** Le han ganado a Furnadoom: ya es de los suyos. */
        boolean friend;
        /** Quién tiene ya el plano. */
        final Set<UUID> gifted = new HashSet<>();
        /** Cómo va quien la ocupa. */
        CompoundTag band = new CompoundTag();

        Fate() { for (int i = 0; i < mended.length; i++) mended[i] = new LongOpenHashSet(); }

        boolean has(int part) { return (parts >> part & 1) != 0; }
        boolean isSettled(int part) { return (settled >> part & 1) != 0; }
        boolean isDone(Calderas.Kind kind) { return parts == (1 << Repair.parts(kind)) - 1; }

        void fix(int part) { parts |= 1 << part; }

        void settle(int part) {
            settled |= 1 << part;
            mended[part].clear();
        }

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("parts", parts);
            tag.putInt("settled", settled);
            tag.putBoolean("looted", looted);
            tag.putBoolean("friend", friend);
            for (int i = 0; i < mended.length; i++) tag.putLongArray("mended" + i, mended[i].toLongArray());
            ListTag who = new ListTag();
            gifted.forEach(id -> who.add(NbtUtils.createUUID(id)));
            tag.put("gifted", who);
            tag.put("band", band);
            return tag;
        }

        static Fate load(CompoundTag tag) {
            Fate f = new Fate();
            f.parts = tag.getInt("parts");
            f.settled = tag.getInt("settled");
            f.looted = tag.getBoolean("looted");
            f.friend = tag.getBoolean("friend");
            for (int i = 0; i < f.mended.length; i++) f.mended[i] = new LongOpenHashSet(tag.getLongArray("mended" + i));
            for (Tag t : tag.getList("gifted", Tag.TAG_INT_ARRAY)) f.gifted.add(NbtUtils.loadUUID(t));
            f.band = tag.getCompound("band");
            return f;
        }
    }

    private final Map<Calderas.Kind, Fate> all = new EnumMap<>(Calderas.Kind.class);

    static Fates of(MinecraftServer server) { return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Fates::new, Fates::load), FILE); }

    static Fate of(MinecraftServer server, Calderas.Kind kind) { return of(server).all.computeIfAbsent(kind, k -> new Fate()); }

    /** Como al cerrar la partida y volver a abrirla: lo que no se escriba, se pierde. */
    static void reload(ServerLevel level) {
        CompoundTag kept = of(level.getServer()).save(new CompoundTag(), level.registryAccess());
        level.getServer().overworld().getDataStorage().set(FILE, load(kept, level.registryAccess()));
    }

    /** Como si no hubiera pasado nada. */
    void forget(Calderas.Kind kind) {
        all.remove(kind);
        setDirty();
    }

    public static Fates load(CompoundTag tag, HolderLookup.Provider registries) {
        Fates out = new Fates();
        for (Calderas.Kind kind : Calderas.Kind.values()) if (tag.contains(kind.id)) out.all.put(kind, Fate.load(tag.getCompound(kind.id)));
        return out;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        all.forEach((kind, fate) -> tag.put(kind.id, fate.save()));
        return tag;
    }
}
