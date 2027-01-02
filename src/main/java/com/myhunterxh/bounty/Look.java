package com.myhunterxh.bounty;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.NenType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Cómo es alguien a quien se busca, o con quien se le puede confundir. Las tres cosas que lo distinguen son la ropa, lo que lleva siempre en la mano y el
 * color de su aura. La cara del cartel la tienen los cuatro, cada uno con otro pelo, otra piel y otros ojos; el cartel va en sepia, así que de eso no dice nada.
 *
 * @param face    cuál de las {@link #FACES} de los carteles
 * @param tone    de qué color tiene el pelo, la piel y los ojos
 * @param trinket null si no lleva nada
 * @param aura    null si no se sabe: a la pantalla de los demás no se le cuenta
 */
public record Look(Outfit outfit, int face, int tone, @Nullable Trinket trinket, @Nullable NenType aura) {

    /** Las caras de los carteles, tres por peligro y por orden: las tres primeras, de peligro 1. */
    public static final int FACES = 15;
    /** De cuántos colores está cada cara. */
    public static final int TONES = 4;

    /** Las seis ropas. Cada una, con sus skins en {@code textures/entity/buscado/} ({@code <ropa>_<cara>_<tono>}): salen de {@code art_templates/bounty/generar.py}. */
    public enum Outfit {
        GABARDINA, MONO, KIMONO, CAPUCHA, TRAJE, CHALECO;

        public String id() { return name().toLowerCase(Locale.ROOT); }
        public Component label() { return Bounties.tr("outfit." + id()); }
    }

    /** Lo que no suelta nunca. */
    public enum Trinket {
        FAROL(() -> Items.LANTERN), LIBRO(() -> Items.BOOK), CATALEJO(() -> Items.SPYGLASS), CUERNO(() -> Items.GOAT_HORN), RELOJ(() -> Items.CLOCK), AMAPOLA(() -> Items.POPPY);

        private final Supplier<Item> item;

        Trinket(Supplier<Item> item) { this.item = item; }

        public ItemStack stack() { return new ItemStack(item.get()); }
        public Component label() { return Bounties.tr("trinket." + name().toLowerCase(Locale.ROOT)); }
    }

    /** ¿En cuántas de las tres cosas se parecen? */
    int alike(Look other) { return (outfit == other.outfit ? 1 : 0) + (trinket == other.trinket ? 1 : 0) + (aura == other.aura ? 1 : 0); }

    // ── Para enseñarlo ────────────────────────────────────────────────────────

    /** Lo que se le ve a simple vista, en un número. El aura no va. */
    public int pack() { return outfit.ordinal() | face << 4 | (trinket == null ? 0 : trinket.ordinal() + 1) << 8 | tone << 12; }

    public static Look unpack(int packed) {
        int held = packed >> 8 & 15;
        return new Look(Outfit.values()[Math.min(packed & 15, Outfit.values().length - 1)], Math.min(packed >> 4 & 15, FACES - 1), Math.min(packed >> 12 & 15, TONES - 1),
                held == 0 || held > Trinket.values().length ? null : Trinket.values()[held - 1], null);
    }

    /** El cartel que pintó el autor con esa cara, para colgarlo: un cuadro de Minecraft ya elegido. */
    public static ItemStack picture(int face) {
        CompoundTag which = new CompoundTag();
        which.putString("id", "minecraft:painting");
        which.putString("variant", MyHunterXH.id("wanted_" + (face + 1)).toString());
        ItemStack out = new ItemStack(Items.PAINTING);
        out.set(DataComponents.ENTITY_DATA, CustomData.of(which));
        return out;
    }

    public ResourceLocation texture() { return texture(outfit, face, tone); }
    public static ResourceLocation texture(Outfit outfit, int face, int tone) { return MyHunterXH.id("textures/entity/buscado/" + outfit.id() + "_" + face + "_" + tone + ".png"); }
}
