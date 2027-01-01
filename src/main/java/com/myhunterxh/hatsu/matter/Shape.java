package com.myhunterxh.hatsu.matter;

import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Lo que se puede elegir en un Hatsu que sabe hacer varias cosas. Se elige agachado, en {@code client/screen/ShapeScreen}, y se queda puesto. */
public enum Shape {
    SWORD("spider_gold", Items.GOLDEN_SWORD),
    PICKAXE("spider_gold", Items.GOLDEN_PICKAXE),
    AXE("spider_gold", Items.GOLDEN_AXE),
    SHOVEL("spider_gold", Items.GOLDEN_SHOVEL),
    GOLD("spider_gold", Items.GOLD_BLOCK),

    WALL("scale_model", Items.BRICK_WALL),
    BRIDGE("scale_model", Items.BAMBOO_FENCE),
    PATH("scale_model", Items.DIRT_PATH),
    STAIRS("scale_model", Items.BAMBOO_STAIRS),
    TOWER("scale_model", Items.LIGHTNING_ROD),
    REFUGE("scale_model", Items.BAMBOO_DOOR),

    FIRE("element_lord", Items.BLAZE_POWDER),
    WATER("element_lord", Items.WATER_BUCKET),
    ICE("element_lord", Items.BLUE_ICE),
    BOLT("element_lord", Items.LIGHTNING_ROD),
    EARTH("element_lord", Items.ROOTED_DIRT),
    WIND("element_lord", Items.WIND_CHARGE),
    VENOM("element_lord", Items.SPIDER_EYE);

    /** El Hatsu que la sabe hacer. */
    public final String technique;
    private final ItemLike icon;

    Shape(String technique, ItemLike icon) {
        this.technique = technique;
        this.icon = icon;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    public String nameKey() { return "shape.myhunterxh." + id(); }
    public ItemStack icon() { return new ItemStack(icon); }

    /** Las de una técnica. Vacía si no hay nada que elegir. */
    public static List<Shape> of(String technique) { return Arrays.stream(values()).filter(s -> s.technique.equals(technique)).toList(); }

    /** La que lleva puesta: la primera, mientras no elija otra. Null si no hay nada que elegir. */
    public static @Nullable Shape chosen(INenCapability cap, String technique) {
        List<Shape> all = of(technique);
        String id = cap.getShape(technique);
        return all.stream().filter(s -> s.id().equals(id)).findFirst().orElse(all.isEmpty() ? null : all.getFirst());
    }
}
