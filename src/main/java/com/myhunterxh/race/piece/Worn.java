package com.myhunterxh.race.piece;

import com.myhunterxh.hunt.Grade;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/** Una pieza hecha, con su nota. */
public record Worn(Piece piece, Grade grade) {

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("piece", piece.id);
        tag.putByte("grade", (byte) grade.ordinal());
        return tag;
    }

    /** Null si ya no existe. */
    public static @Nullable Worn load(CompoundTag tag) {
        Piece piece = Piece.byId(tag.getString("piece"));
        Grade grade = Grade.of(tag.getByte("grade"));
        return piece == null || grade == null ? null : new Worn(piece, grade);
    }
}
