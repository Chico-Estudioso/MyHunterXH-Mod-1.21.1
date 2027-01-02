package com.myhunterxh.client.letter;

import com.myhunterxh.client.ui.NenUI;
import com.myhunterxh.letter.Ink;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** El talismán que lleva pegado un arma, en la esquina de su icono: la letra, y un punto por golpe que le quede. */
public final class WeaponTag {

    private WeaponTag() {}

    /** ¿Es de los que pueden llevar uno? Solo a esos se les mira al dibujarlos. Por lo que es el objeto: al arrancar aún no hay etiquetas ni ajustes. */
    public static boolean mayWear(Item item) {
        return item.components().has(DataComponents.MAX_DAMAGE)
                || !item.components().getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers().isEmpty();
    }

    public static boolean draw(GuiGraphics g, Font font, ItemStack stack, int x, int y) {
        Ink ink = Ink.on(stack);
        if (ink == null || ink.left() <= 0) return false;
        int color = 0xFF000000 | ink.glyph().color;
        g.pose().pushPose();
        g.pose().translate(0, 0, 200); // por delante del objeto
        g.fill(x + 8, y - 1, x + 17, y + 8, NenUI.lerp(color, 0xFF000000, 0.78F));
        GlyphArt.draw(g, ink.glyph(), x + 8.5F, y - 0.5F, 8, NenUI.lerp(color, 0xFFFFFFFF, 0.35F), 0.13F);
        for (int i = 0; i < Math.min(4, ink.left()); i++) g.fill(x + 15 - i * 2, y + 9, x + 16 - i * 2, y + 10, color);
        g.pose().popPose();
        return true;
    }
}
