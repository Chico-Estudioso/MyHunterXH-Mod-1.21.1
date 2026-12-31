package com.myhunterxh.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.myhunterxh.common.registry.ModStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/** Una Caldera: primero la montaña ({@link CalderaPiece}) y encima el pueblo ({@link SitePiece}). Cómo está, lo dice su JSON. */
public class CalderaStructure extends Structure {

    public static final MapCodec<CalderaStructure> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            settingsCodec(inst),
            CalderaPlacement.KIND.fieldOf("kind").forGetter(s -> s.kind)
    ).apply(inst, CalderaStructure::new));

    private final Calderas.Kind kind;

    public CalderaStructure(StructureSettings settings, Calderas.Kind kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        Calderas.Spot spot = Calderas.spot(context, kind);
        if (kind.site() == null || !spot.isIn(context.chunkPos().x, context.chunkPos().z)) return Optional.empty();
        return Optional.of(new GenerationStub(spot.center(), builder -> {
            builder.addPiece(new CalderaPiece(spot));
            builder.addPiece(new SitePiece(kind.site(), spot.center(), spot.turn()));
        }));
    }

    /** Dónde vale ya lo ha mirado {@link Calderas}, que además sabe conformarse: siempre hay una. */
    @Override
    public Optional<GenerationStub> findValidGenerationPoint(GenerationContext context) { return findGenerationPoint(context); }

    @Override
    public StructureType<?> type() { return ModStructures.CALDERA.get(); }
}
