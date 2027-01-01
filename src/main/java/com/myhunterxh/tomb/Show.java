package com.myhunterxh.tomb;

import com.myhunterxh.MyHunterXH;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Lo que hay en una tumba y no es un bloque: un papel en la pared, una llave en el aire o la bola. Quien lo pone lo quita, y no vuelve del disco. */
public final class Show {

    private static final String PASSING = MyHunterXH.MOD_ID + "_tumba";
    /** El papel y la tinta. */
    public static final int PAPER = 0xFFE9DDB8, INK = 0x3A2A1C, CARVED = 0xE6DCC4;
    private static final int LINE = 110;

    private Show() {}

    /** Un papel pegado a una pared, mirando hacia ahí. Con {@code back} a cero, tallado en la piedra. */
    public static @Nullable Display paper(ServerLevel level, Vec3 at, float yaw, Component text, float size, int ink, int back) {
        CompoundTag how = new CompoundTag();
        how.putString("text", Component.Serializer.toJson(text.copy().withColor(ink), level.registryAccess()));
        how.putString("billboard", "fixed");
        how.putInt("background", back);
        how.putInt("line_width", LINE);
        return put(level, EntityType.TEXT_DISPLAY, how, at, yaw, size, new Vec3(0, 0, 0), 12);
    }

    /** Algo que flota y se ve desde cualquier lado. */
    public static @Nullable Display thing(ServerLevel level, Vec3 at, ItemStack what, float size) {
        CompoundTag how = new CompoundTag();
        how.put("item", what.save(level.registryAccess()));
        how.putString("billboard", "vertical");
        return put(level, EntityType.ITEM_DISPLAY, how, at, 0, size, Vec3.ZERO, 15);
    }

    /** Un bloque de ese tamaño, con el punto en mitad de su base. Se desliza de un sitio a otro. */
    public static @Nullable Display block(ServerLevel level, Vec3 at, BlockState what, float size) {
        CompoundTag how = new CompoundTag();
        how.put("block_state", NbtUtils.writeBlockState(what));
        how.putInt("teleport_duration", 2);
        return put(level, EntityType.BLOCK_DISPLAY, how, at, 0, size, new Vec3(-size / 2, 0, -size / 2), 11);
    }

    private static @Nullable Display put(ServerLevel level, EntityType<? extends Display> type, CompoundTag how, Vec3 at, float yaw, float size, Vec3 off, int lit) {
        Display it = type.create(level);
        if (it == null) return null;
        CompoundTag shape = new CompoundTag(), light = new CompoundTag();
        light.putInt("sky", 0);
        light.putInt("block", lit);
        how.put("brightness", light);
        shape.put("translation", floats(off.x, off.y, off.z));
        shape.put("left_rotation", floats(0, 0, 0, 1));
        shape.put("scale", floats(size, size, size));
        shape.put("right_rotation", floats(0, 0, 0, 1));
        how.put("transformation", shape);
        it.load(how);
        it.moveTo(at.x, at.y, at.z, yaw, 0);
        it.addTag(PASSING);
        level.addFreshEntity(it);
        return it;
    }

    private static ListTag floats(double... all) {
        ListTag out = new ListTag();
        for (double f : all) out.add(FloatTag.valueOf((float) f));
        return out;
    }

    /** ¿Es de una tumba que ya no está? */
    static boolean isPassing(Entity e) { return e.getTags().contains(PASSING); }
}
