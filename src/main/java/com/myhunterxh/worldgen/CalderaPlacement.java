package com.myhunterxh.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.myhunterxh.common.registry.ModWorldgen;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

import java.util.Optional;

/**
 * Una sola en todo el mundo, donde diga {@link Calderas}. Hereda de las que salen por cuadros porque a esas las sabe buscar Minecraft: así
 * {@code /locate} la encuentra como a cualquier otra.
 */
public class CalderaPlacement extends RandomSpreadStructurePlacement {

    static final Codec<Calderas.Kind> KIND = Codec.STRING.comapFlatMap(id -> {
        Calderas.Kind kind = Calderas.Kind.byId(id);
        return kind != null ? DataResult.success(kind) : DataResult.error(() -> "No hay ninguna Caldera que se llame " + id);
    }, k -> k.id);

    public static final MapCodec<CalderaPlacement> CODEC = KIND.fieldOf("kind").xmap(CalderaPlacement::new, p -> p.kind);

    /** El lado de los cuadros en los que se busca, en trozos de terreno. */
    private static final int SPACING = 32;

    private final Calderas.Kind kind;

    public CalderaPlacement(Calderas.Kind kind) {
        super(new Vec3i(8, 0, 8), FrequencyReductionMethod.DEFAULT, 1.0F, 0, Optional.empty(), SPACING, SPACING / 2, RandomSpreadType.LINEAR);
        this.kind = kind;
    }

    @Override
    public ChunkPos getPotentialStructureChunk(long seed, int x, int z) {
        int cx = Math.floorDiv(x, SPACING), cz = Math.floorDiv(z, SPACING);
        Calderas.Spot spot = Calderas.spot(seed, kind);
        ChunkPos at = spot == null ? null : new ChunkPos(spot.center());
        if (at != null && Math.floorDiv(at.x, SPACING) == cx && Math.floorDiv(at.z, SPACING) == cz) return at;
        return new ChunkPos(cx * SPACING, cz * SPACING);
    }

    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState state, int x, int z) {
        return Calderas.mayStart(state.randomState(), state.getLevelSeed(), kind, x, z);
    }

    @Override
    public StructurePlacementType<?> type() { return ModWorldgen.CALDERA_PLACEMENT.get(); }
}
