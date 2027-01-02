package com.myhunterxh.mixin;

import com.myhunterxh.race.gift.WaterWalk;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** El agua es suelo para quien anda por encima: lo dice {@link WaterWalk#floor}. También donde crecen algas, que no son un bloque de agua. */
@Mixin({LiquidBlock.class, BlockBehaviour.class})
public abstract class WaterWalkMixin {

    @Inject(method = "getCollisionShape", at = @At("RETURN"), cancellable = true)
    private void myhunterxh$walk(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        if (!(context instanceof EntityCollisionContext who) || !(who.getEntity() instanceof Player p) || !cir.getReturnValue().isEmpty()) return;
        VoxelShape floor = WaterWalk.floor(p, state.getFluidState(), level, pos);
        if (floor != null) cir.setReturnValue(floor);
    }
}
