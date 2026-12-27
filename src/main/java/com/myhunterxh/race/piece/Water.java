package com.myhunterxh.race.piece;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.ContinentShape;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.items.HuntGrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Las diez aguas y dónde nace cada una. El agua de un sitio tiene siempre la misma nota: para una mejor hay que buscar otro. Cuanto más lejos del
 * principio, mejor sale, y la del Continente es la mejor de todas.
 */
public enum Water {
    ABISAL(0x1B2A6B), CENOTE(0x35C08A), RIO(0x4C9BE0), MAR(0x2F6FD0), LLUVIA(0xA8C4DC), DESHIELO(0xC8F0FF), RAPIDOS(0x7FD6F2), PANTANO(0x6B8A3C),
    TERMAL(0xF09A5A), MANANTIAL(0x9AE8E0);

    /** Biomas de pantano, también los de otros mods. */
    private static final TagKey<Biome> SWAMP = TagKey.create(Registries.BIOME, MyHunterXH.id("swampy"));
    /** Cuánto hay que bajar para que sea el fondo, y cuánto subir para que sea agua de montaña. */
    private static final int DEEP = 20, HIGH = 25, HEAT = 3;
    /** Lado de lo que se cuenta como un mismo sitio. */
    private static final int PLACE = 128;
    /** De cada mil sitios, cuántos dan como mucho esa nota. */
    private static final int[] ODDS = {350, 620, 800, 920, 980, 1000};

    public final int color;
    public final String id = name().toLowerCase(Locale.ROOT);

    Water(int color) { this.color = color; }

    public Item item() { return ModItems.WATERS.get(this).get(); }

    /** El agua de ese bloque, o null si no es de ninguna clase. */
    public static @Nullable Water at(Level level, BlockPos pos) {
        if (!level.getFluidState(pos).is(FluidTags.WATER)) return null;
        Holder<Biome> biome = level.getBiome(pos);
        int sea = sea(level);
        boolean ocean = biome.is(BiomeTags.IS_OCEAN), river = biome.is(BiomeTags.IS_RIVER);
        if (isHot(level, pos)) return TERMAL;
        if (ocean && pos.getY() < sea - DEEP) return ABISAL;
        if (biome.is(Biomes.LUSH_CAVES)) return CENOTE;
        if (!level.canSeeSkyFromBelowWater(pos) && pos.getY() < sea - 5) return MANANTIAL;
        if (biome.value().coldEnoughToSnow(pos)) return DESHIELO;
        if (biome.is(SWAMP)) return PANTANO;
        if (pos.getY() >= sea + HIGH) return RAPIDOS;
        if (river) return RIO;
        return ocean || biome.is(BiomeTags.IS_BEACH) ? MAR : null;
    }

    /** ¿Tiene lava, magma o fuego al lado? */
    private static boolean isHot(Level level, BlockPos pos) {
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-HEAT, -HEAT, -HEAT), pos.offset(HEAT, HEAT, HEAT))) {
            if (level.getBlockState(near).is(Blocks.MAGMA_BLOCK) || level.getFluidState(near).is(FluidTags.LAVA)) return true;
        }
        return false;
    }

    private static int sea(Level level) { return level instanceof ServerLevel s ? s.getChunkSource().getGenerator().getSeaLevel() : level.getSeaLevel(); }

    /** La nota del agua de ese sitio. No depende de cuándo se coja ni de quién. */
    public Grade grade(ServerLevel level, BlockPos pos) {
        long mix = level.getSeed() * 31 + ordinal() * 7_919L + Math.floorDiv(pos.getX(), PLACE) * 341_873_128_712L + Math.floorDiv(pos.getZ(), PLACE) * 132_897_987_541L;
        int luck = new java.util.Random(mix).nextInt(1000), best = Grade.values().length - 1, step = 0;
        while (step < best && luck >= ODDS[step]) step++;
        BlockPos start = level.getSharedSpawnPos();
        step += (int) Math.min(2, Math.hypot(pos.getX() - start.getX(), pos.getZ() - start.getZ()) / NenConfig.COMMON.raceWaterFar.get());
        if (level.dimension() == Porpora.DIM && ContinentShape.inWorld(pos.getX(), pos.getZ()) && ContinentShape.realmAt(pos.getX(), pos.getZ()).isContinent()) step += 2;
        return Grade.values()[Math.min(best, step)];
    }

    public ItemStack bottle(Grade grade) {
        ItemStack stack = new ItemStack(item());
        HuntGrade.set(stack, grade);
        return stack;
    }
}
