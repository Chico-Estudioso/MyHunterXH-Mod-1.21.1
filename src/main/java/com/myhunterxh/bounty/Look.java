package com.myhunterxh.bounty;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.nen.NenType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Cómo es alguien a quien se busca, o con quien se le puede confundir. Las tres cosas que lo distinguen son la ropa, lo que lleva siempre en la mano y el
 * color de su aura; la cara no la sabe nadie, así que no cuenta.
 *
 * @param trinket null si no lleva nada
 * @param aura    null si no se sabe: a la pantalla de los demás no se le cuenta
 */
public record Look(Outfit outfit, int face, @Nullable Trinket trinket, @Nullable NenType aura) {

    /** Caras que hay pintadas de cada ropa. */
    public static final int FACES = 2;

    /** Las seis ropas. Cada una, con sus skins en {@code textures/entity/buscado/}: salen de {@code art_templates/bounty/generar.py}. */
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
    public int pack() { return outfit.ordinal() | face << 4 | (trinket == null ? 0 : trinket.ordinal() + 1) << 8; }

    public static Look unpack(int packed) {
        int held = packed >> 8 & 15;
        return new Look(Outfit.values()[Math.min(packed & 15, Outfit.values().length - 1)], Math.min(packed >> 4 & 15, FACES - 1),
                held == 0 || held > Trinket.values().length ? null : Trinket.values()[held - 1], null);
    }

    public ResourceLocation texture() { return texture(outfit, face); }
    public static ResourceLocation texture(Outfit outfit, int face) { return MyHunterXH.id("textures/entity/buscado/" + outfit.id() + "_" + face + ".png"); }
}
