package com.myhunterxh.letter;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

/**
 * La letra que lleva escrita un objeto: cuál, con qué nota y, en un arma, los golpes que le quedan. Va en una etiqueta suya, aparte del Shu y de lo que otros
 * guarden en el mismo objeto: quitarla no toca nada más.
 */
public record Ink(Glyph glyph, int note, int left) {

    private static final String KEY = "myhunterxh_letter";

    /** La de ese objeto, o null. */
    public static @Nullable Ink on(ItemStack stack) {
        CompoundTag tag = tag(stack);
        Glyph g = Glyph.byId(tag.getString("glyph"));
        return g == null ? null : new Ink(g, tag.getInt("note"), tag.getInt("left"));
    }

    /** Lo escrito, tal cual: una copia, o una etiqueta vacía. */
    static CompoundTag tag(ItemStack stack) {
        CustomData data = stack.isEmpty() ? null : stack.get(DataComponents.CUSTOM_DATA);
        return data == null || !data.contains(KEY) ? new CompoundTag() : data.copyTag().getCompound(KEY);
    }

    static void write(ItemStack stack, CompoundTag written) { CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.put(KEY, written)); }

    /** La escribe, encima de la que hubiera. */
    public ItemStack write(ItemStack stack) {
        CompoundTag tag = new CompoundTag();
        tag.putString("glyph", glyph.id);
        tag.putInt("note", note);
        if (left > 0) tag.putInt("left", left);
        write(stack, tag);
        return stack;
    }

    public static void wipe(ItemStack stack) {
        if (on(stack) != null) CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(KEY));
    }

    /** ¿No se gasta? */
    public boolean isPerfect() { return note >= Letters.cfg().letterPerfect.get(); }
}
