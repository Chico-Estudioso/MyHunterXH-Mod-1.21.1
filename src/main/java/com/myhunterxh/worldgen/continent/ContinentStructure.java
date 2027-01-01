package com.myhunterxh.worldgen.continent;

import com.mojang.serialization.MapCodec;
import com.myhunterxh.common.registry.ModStructures;
import com.myhunterxh.dimension.Nameless;
import com.myhunterxh.dimension.continent.ContinentSite;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.dimension.continent.Landmark;
import com.myhunterxh.dimension.continent.Terrain;
import com.myhunterxh.worldgen.SitePiece;
import com.myhunterxh.worldgen.nameless.NamelessBiomeSource;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.Optional;

/** Puertas, guaridas, sellos, maravillas y restos del Continente; de Lo Olvidado, solo los restos. Y la aldea de cada hoya. Qué se construye lo dice el chunk. */
public class ContinentStructure extends Structure {

    public static final MapCodec<ContinentStructure> CODEC = simpleCodec(ContinentStructure::new);

    public ContinentStructure(StructureSettings settings) {
        super(settings);
    }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        int x = context.chunkPos().x, z = context.chunkPos().z;
        boolean nameless = context.biomeSource() instanceof NamelessBiomeSource;
        ContinentSite site = nameless ? null : ContinentPlacement.siteIn(x, z);
        if (site != null) {
            return Optional.of(new GenerationStub(new BlockPos(site.x, site.floor, site.z), builder -> builder.addPiece(ContinentPiece.of(site))));
        }
        Hollow hollow = nameless ? null : ContinentPlacement.hollowIn(x, z);
        if (hollow != null) {
            BlockPos square = new BlockPos(hollow.x, Hollow.FLOOR, hollow.z);
            return Optional.of(new GenerationStub(square, builder -> builder.addPiece(new SitePiece(Site.of(hollow), square, Rotation.NONE))));
        }
        Landmark mark = Landmark.at(nameless ? Nameless.shape() : Terrain.CONTINENT, x, z);
        if (mark == null) return Optional.empty();
        return Optional.of(new GenerationStub(new BlockPos(mark.x, mark.floor, mark.z), builder -> builder.addPiece(ContinentPiece.of(mark))));
    }

    @Override
    public StructureType<?> type() {
        return ModStructures.CONTINENT.get();
    }
}
