package com.myhunterxh.race;

import com.myhunterxh.common.config.NenConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Lo que se le da mejor o peor a cada raza, tal como lo cuentan el creador de personaje y el carnet. */
public enum Trait {
    LINAJE(Race.HUMANA, true, Items.NAME_TAG),
    CORRIENTE(Race.HUMANA, true, Items.WHITE_BED),

    DEUDA(Race.VAMPIRO, true, Items.NETHER_WART),
    SED(Race.VAMPIRO, true, Items.REDSTONE),
    OJOS(Race.VAMPIRO, true, Items.ENDER_EYE),
    SOL(Race.VAMPIRO, false, Items.SUNFLOWER),
    MUSTIA(Race.VAMPIRO, false, Items.WITHER_ROSE),

    NUEVE(Race.AUTOMATA, true, Items.COMPARATOR),
    MAQUINA(Race.AUTOMATA, true, Items.CLOCK),
    SIN_PULMONES(Race.AUTOMATA, true, Items.TURTLE_HELMET),
    REPARARSE(Race.AUTOMATA, false, Items.IRON_INGOT),
    POCIONES(Race.AUTOMATA, false, Items.GLASS_BOTTLE),

    CHARCO(Race.AGUA, true, Items.HEART_OF_THE_SEA),
    SOBRE_AGUA(Race.AGUA, true, Items.LILY_PAD),
    BRANQUIAS(Race.AGUA, true, Items.TROPICAL_FISH),
    MOJADO(Race.AGUA, true, Items.WATER_BUCKET),
    SECO(Race.AGUA, false, Items.DEAD_BUSH),

    LUNA_MANDA(Race.LOBO, true, Items.END_CRYSTAL),
    ZANCADA(Race.LOBO, true, Items.RABBIT_FOOT),
    OLFATO(Race.LOBO, true, Items.BONE),
    DIETA(Race.LOBO, false, Items.CARROT),
    LUNA(Race.LOBO, false, Items.SNOWBALL),

    LO_QUE_COMES(Race.CANIBAL, true, Items.MAGMA_CREAM),
    CARNE(Race.CANIBAL, true, Items.BEEF),
    PODRIDA(Race.CANIBAL, true, Items.ROTTEN_FLESH),
    ASCO(Race.CANIBAL, false, Items.BREAD);

    public final Race race;
    public final boolean good;
    private final Item icon;

    Trait(Race race, boolean good, Item icon) {
        this.race = race;
        this.good = good;
        this.icon = icon;
    }

    private static final Map<Race, List<Trait>> BY_RACE = new EnumMap<>(Race.class);
    static {
        for (Trait t : values()) BY_RACE.computeIfAbsent(t.race, r -> new ArrayList<>()).add(t);
    }

    static List<Trait> of(Race race) { return BY_RACE.getOrDefault(race, List.of()); }

    public ItemStack icon() { return new ItemStack(icon); }

    private String key() { return "race.myhunterxh.trait." + name().toLowerCase(Locale.ROOT); }

    public Component label() { return Component.translatable(key()); }

    /** Qué hace, con sus cifras. */
    public Component text() {
        NenConfig c = NenConfig.COMMON;
        Object[] with = switch (this) {
            case SED -> new Object[]{percent(c.raceSip.get())};
            case MUSTIA -> new Object[]{percent(1 - c.raceSunAura.get())};
            case REPARARSE -> new Object[]{percent(c.raceRepairIron.get()), percent(c.raceRepairCopper.get())};
            case MOJADO -> new Object[]{percent(c.raceWetAura.get() - 1)};
            case SECO -> new Object[]{percent(1 - c.raceDryAura.get())};
            case ZANCADA -> new Object[]{percent(c.raceStride.get())};
            default -> new Object[0];
        };
        return Component.translatable(key() + ".desc", with);
    }

    private static int percent(double part) { return (int) Math.round(part * 100); }
}
