package com.myhunterxh.clinic;

import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.quimera.Prep;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Locale;

/** Los remedios: lo que se prepara en la Mesa de Alquimia, y las vendas. En el maletín de Leorio hay de todos. */
public enum Dose {
    TE(Prep.TE), LENTE(Prep.LENTE), GOMINOLA(Prep.GOMINOLA), ARROZ(Prep.ARROZ), PAN(Prep.PAN), VENDA(null);

    private final @Nullable Prep prep;

    Dose(@Nullable Prep prep) { this.prep = prep; }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public Item item() { return prep == null ? ModItems.NEN_BANDAGES.get() : prep.item(); }
    public Component label() { return Clinic.tr("dose." + id()); }
    /** Lo que pasa si no era eso. */
    public Component wrong() { return Clinic.tr("wrong." + id()); }

    public static @Nullable Dose byId(String id) { return Arrays.stream(values()).filter(d -> d.id().equals(id)).findFirst().orElse(null); }
}
