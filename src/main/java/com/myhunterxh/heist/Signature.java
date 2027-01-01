package com.myhunterxh.heist;

import com.myhunterxh.MyHunterXH;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/** Con qué firma un Forajido. Es un dibujo pegado a lo que ha vaciado, del color de su aura. */
public enum Signature {
    CORONA("♛"), SONRISA("☻"), ESTRELLA("★"), LUNA("☾"), PARAGUAS("☂");

    /** Cómo se reconoce en el mundo; la segunda es la de una escena, que no se guarda. */
    private static final String PAINTED = MyHunterXH.MOD_ID + "_firma", PASSING = MyHunterXH.MOD_ID + "_firma_escena";

    public final String glyph;

    Signature(String glyph) { this.glyph = glyph; }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public Component label() { return Heists.tr("sign." + id()); }
    public static Signature of(int which) { return values()[Math.clamp(which, 0, values().length - 1)]; }

    // ── Pintarla ──────────────────────────────────────────────────────────────

    /** En el frente de un cofre, por debajo del cierre. Se queda; si había otra, se borra. */
    void paint(ServerLevel level, BlockPos chest, Direction front, int color) {
        wash(level, chest);
        draw(level, Vec3.atBottomCenterOf(chest).add(Vec3.atLowerCornerOf(front.getNormal()).scale(0.45)).add(0, 0.02, 0), front, color, 2, PAINTED);
    }

    /** En una cara entera, para una escena: quien la pinta la quita. */
    public @Nullable Display paint(ServerLevel level, BlockPos box, Direction front, int color, float size) {
        return draw(level, Vec3.atBottomCenterOf(box).add(Vec3.atLowerCornerOf(front.getNormal()).scale(0.51)).add(0, 0.5 - size * 0.11, 0), front, color, size, PASSING);
    }

    private @Nullable Display draw(ServerLevel level, Vec3 at, Direction front, int color, float size, String tag) {
        Display.TextDisplay sign = EntityType.TEXT_DISPLAY.create(level);
        if (sign == null) return null;
        CompoundTag how = new CompoundTag(), shape = new CompoundTag(), light = new CompoundTag();
        how.putString("text", Component.Serializer.toJson(Component.literal(glyph).withColor(color & 0xFFFFFF), level.registryAccess()));
        how.putString("billboard", "fixed");
        how.putInt("background", 0);
        light.putInt("sky", 15);
        light.putInt("block", 11);
        how.put("brightness", light);
        shape.put("translation", floats(0, 0, 0));
        shape.put("left_rotation", floats(0, 0, 0, 1));
        shape.put("scale", floats(size, size, size));
        shape.put("right_rotation", floats(0, 0, 0, 1));
        how.put("transformation", shape);
        sign.load(how);
        sign.moveTo(at.x, at.y, at.z, front.toYRot(), 0);
        sign.addTag(tag);
        level.addFreshEntity(sign);
        return sign;
    }

    private static ListTag floats(float... all) {
        ListTag out = new ListTag();
        for (float f : all) out.add(FloatTag.valueOf(f));
        return out;
    }

    /** Borra la que hubiera en ese cofre. */
    static void wash(ServerLevel level, BlockPos chest) { level.getEntitiesOfClass(Display.TextDisplay.class, new AABB(chest).inflate(0.2), d -> d.getTags().contains(PAINTED)).forEach(Display::discard); }

    /** ¿Está firmado? */
    public static boolean isOn(ServerLevel level, BlockPos chest) { return !level.getEntitiesOfClass(Display.TextDisplay.class, new AABB(chest).inflate(0.2), d -> d.getTags().contains(PAINTED)).isEmpty(); }

    /** ¿Es de una escena que ya no está? */
    static boolean isPassing(net.minecraft.world.entity.Entity e) { return e.getTags().contains(PASSING); }
}
