package com.myhunterxh.phone;

import com.myhunterxh.network.GpsTargetPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Adónde va cada cual con la brújula. El rumbo se guarda con el jugador y se le devuelve al entrar: si solo lo supiera su pantalla, se perdería
 * al salir de la partida. Lo que se mueve o se acaba (un suceso, alguien del grupo, una carrera) se enseña con {@link #show} y no se guarda.
 */
public final class Compass {

    private static final String KEPT = "myhunterxh_brujula";
    /** La pantalla da por llegado a quien está a menos de seis bloques; aquí, algo más, porque el aviso tarda en llegar. */
    private static final double THERE = 16;

    private Compass() {}

    /** @param dimension en qué mundo está: desde los demás no se enseña. {@code label}, un texto o una clave de traducción. */
    public record Goal(BlockPos at, String dimension, String label) {}

    /** Pone rumbo a un sitio y lo recuerda hasta que llegue, lo quite o vaya a otro. */
    public static void point(ServerPlayer p, ResourceKey<Level> dimension, BlockPos at, String label) {
        CompoundTag goal = new CompoundTag();
        goal.putLong("at", at.asLong());
        goal.putString("dimension", dimension.location().toString());
        goal.putString("label", label);
        CompoundTag all = kept(p);
        all.put(KEPT, goal);
        p.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, all);
        restore(p);
    }

    public static void point(ServerPlayer p, BlockPos at, String label) { point(p, p.level().dimension(), at, label); }

    /** Pone rumbo a algo que dentro de un rato no estará ahí. Al volver a entrar no sale. */
    public static void show(ServerPlayer p, BlockPos at, String label) {
        PacketDistributor.sendToPlayer(p, new GpsTargetPacket(at, p.level().dimension().location().toString(), label));
    }

    /** Vuelve a enseñar el rumbo guardado. Si no hay ninguno, quita el que se vea y devuelve false. */
    public static boolean restore(ServerPlayer p) {
        Goal goal = goal(p);
        PacketDistributor.sendToPlayer(p, goal == null ? GpsTargetPacket.NONE : new GpsTargetPacket(goal.at, goal.dimension, goal.label));
        return goal != null;
    }

    public static @Nullable Goal goal(ServerPlayer p) {
        CompoundTag all = kept(p);
        if (!all.contains(KEPT, Tag.TAG_COMPOUND)) return null;
        CompoundTag goal = all.getCompound(KEPT);
        return new Goal(BlockPos.of(goal.getLong("at")), goal.getString("dimension"), goal.getString("label"));
    }

    /** Quita el rumbo, guardado o no. */
    public static void forget(ServerPlayer p) {
        kept(p).remove(KEPT);
        restore(p);
    }

    /** Lo mismo, si iba hacia eso. */
    public static void forget(ServerPlayer p, String label) {
        Goal goal = goal(p);
        if (goal != null && goal.label.equals(label)) forget(p);
    }

    /** Su pantalla dice que ha llegado y ya lo ha quitado. Si era a otra cosa, el guardado sigue. */
    static void reached(ServerPlayer p) {
        Goal goal = goal(p);
        if (goal == null || !goal.dimension.equals(p.level().dimension().location().toString())) return;
        double dx = goal.at.getX() + 0.5 - p.getX(), dz = goal.at.getZ() + 0.5 - p.getZ();
        if (dx * dx + dz * dz < THERE * THERE) kept(p).remove(KEPT);
    }

    private static CompoundTag kept(ServerPlayer p) { return p.getPersistentData().getCompound(ServerPlayer.PERSISTED_NBT_TAG); }
}
