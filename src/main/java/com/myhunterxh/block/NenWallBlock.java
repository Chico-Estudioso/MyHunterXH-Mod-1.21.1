package com.myhunterxh.block;

import com.myhunterxh.common.config.NenConfig;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Un trozo del muro de la Barrera de Nen. Las placas las dibuja {@code client/hatsu/BarrierFx}; con lo 3D apagado se ve como el cristal verde de antes. */
public class NenWallBlock extends TransparentBlock {

    public NenWallBlock(Properties properties) { super(properties); }

    /** Lo pregunta cada cliente, con su propio ajuste. */
    @Override
    protected RenderShape getRenderShape(BlockState state) { return NenConfig.COMMON.enable3dModels.get() ? RenderShape.INVISIBLE : RenderShape.MODEL; }
}
