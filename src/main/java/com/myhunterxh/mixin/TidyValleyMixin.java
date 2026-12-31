package com.myhunterxh.mixin;

import com.myhunterxh.worldgen.Calderas;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** En el valle de una Caldera hay un pueblo: el bosque de alrededor no le crece por las calles ni por los tejados. */
@Mixin(ConfiguredFeature.class)
public abstract class TidyValleyMixin {

    @Shadow
    @Final
    private Feature<?> feature;

    @Inject(method = "place", at = @At("HEAD"), cancellable = true)
    private void myhunterxh$keepOut(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (Calderas.keepsOut(level, pos, feature)) cir.setReturnValue(false);
    }
}
