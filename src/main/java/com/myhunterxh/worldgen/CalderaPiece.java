package com.myhunterxh.worldgen;

import com.myhunterxh.common.registry.ModStructures;
import com.myhunterxh.worldgen.island.IslandSitePiece;
import com.myhunterxh.worldgen.site.CalderaGround;
import com.myhunterxh.worldgen.site.CalderaShape;
import com.myhunterxh.worldgen.site.SitePen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

import java.util.Arrays;

/** La montaña de una Caldera, con su sendero, su túnel y el valle vacío. La forma es de {@link CalderaShape}, y de qué está hecha, de {@link CalderaGround}. */
public class CalderaPiece extends StructurePiece {

    private final BlockPos center;
    private final Rotation turn;
    private final int seed;
    private final int[] mouths;
    private volatile CalderaShape shape;

    CalderaPiece(Calderas.Spot spot) {
        super(ModStructures.CALDERA_PIECE.get(), 0, box(spot.center()));
        this.center = spot.center();
        this.turn = spot.turn();
        this.seed = spot.seed();
        this.mouths = spot.mouths();
    }

    public CalderaPiece(CompoundTag tag) {
        super(ModStructures.CALDERA_PIECE.get(), tag);
        this.center = new BlockPos(tag.getInt("X"), tag.getInt("Y"), tag.getInt("Z"));
        this.turn = Rotation.values()[Math.floorMod(tag.getInt("Turn"), Rotation.values().length)];
        this.seed = tag.getInt("Seed");
        this.mouths = Arrays.copyOf(tag.getIntArray("Mouths"), CalderaShape.MOUTHS.length);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("X", center.getX());
        tag.putInt("Y", center.getY());
        tag.putInt("Z", center.getZ());
        tag.putInt("Turn", turn.ordinal());
        tag.putInt("Seed", seed);
        tag.putIntArray("Mouths", mouths);
    }

    private static BoundingBox box(BlockPos c) {
        int r = CalderaShape.REACH;
        return new BoundingBox(c.getX() - r, c.getY() - CalderaShape.DEEP, c.getZ() - r, c.getX() + r, c.getY() + CalderaShape.HIGH, c.getZ() + r);
    }

    public CalderaShape shape() {
        CalderaShape s = shape;
        if (s == null) shape = s = new CalderaShape(seed, mouths);
        return s;
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos origin) {
        BoundingBox mine = getBoundingBox();
        CalderaShape s = shape();
        Hand hand = new Hand(level, box);
        for (int x = Math.max(box.minX(), mine.minX()); x <= Math.min(box.maxX(), mine.maxX()); x++) {
            for (int z = Math.max(box.minZ(), mine.minZ()); z <= Math.min(box.maxZ(), mine.maxZ()); z++) {
                int px = planX(x - center.getX(), z - center.getZ()), pz = planZ(x - center.getX(), z - center.getZ());
                hand.x = px;
                hand.z = pz;
                CalderaGround.draw(s, px, pz, natural(level, x, z), hand);
            }
        }
        CalderaGround.furnish(s, new SitePen(hand), (px, pz) -> {
            BlockPos at = at(px, 0, pz);
            if (at.getX() < box.minX() || at.getX() > box.maxX() || at.getZ() < box.minZ() || at.getZ() > box.maxZ()) return CalderaGround.Height.NOWHERE;
            return s.column(px, pz, natural(level, at.getX(), at.getZ())).top;
        });
    }

    /** Hasta dónde llegaba el terreno antes de tocarlo: este mapa de alturas no cuenta lo que se ha construido después. */
    private int natural(WorldGenLevel level, int x, int z) { return level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1 - center.getY(); }

    private BlockPos at(int x, int y, int z) { return new BlockPos(x, y, z).rotate(turn).offset(center); }

    /** Al revés que {@link #at}: del mundo al plano. */
    private int planX(int x, int z) {
        return switch (turn) {
            case CLOCKWISE_90 -> z;
            case CLOCKWISE_180 -> -x;
            case COUNTERCLOCKWISE_90 -> -z;
            default -> x;
        };
    }

    private int planZ(int x, int z) {
        return switch (turn) {
            case CLOCKWISE_90 -> -x;
            case CLOCKWISE_180 -> -z;
            case COUNTERCLOCKWISE_90 -> x;
            default -> z;
        };
    }

    /** Pone en el mundo lo que cae en el trozo que toca, girado. */
    private final class Hand implements CalderaGround.Sink, SitePen.Canvas {
        private final WorldGenLevel level;
        private final BoundingBox box;
        private int x, z;

        private Hand(WorldGenLevel level, BoundingBox box) {
            this.level = level;
            this.box = box;
        }

        @Override
        public void set(int y, String block) { set(x, y, z, block); }

        @Override
        public void clear(int y, int high) { for (int i = 0; i <= high; i++) set(x, y + i, z, SitePen.AIR); }

        @Override
        public void set(int px, int y, int pz, String block) {
            BlockPos pos = at(px, y, pz);
            if (!box.isInside(pos) || level.isOutsideBuildHeight(pos)) return;
            BlockState state = IslandSitePiece.state(block).rotate(turn);
            if (level.getBlockState(pos) != state) level.setBlock(pos, IslandSitePiece.connect(level, pos, state), Block.UPDATE_CLIENTS);
        }

        @Override
        public void npc(int px, int y, int pz, String entity, String name, int yaw) { }

        @Override
        public void chest(int px, int y, int pz, String facing, SitePen.Loot loot) { }
    }
}
