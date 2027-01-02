package com.myhunterxh.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un {@link LentBlock} más fino que un bloque: la capa de hielo de un Paso elemental, que va encima del agua, y un Peldaño. */
public class LentSheetBlock extends LentBlock {

    private final VoxelShape shape;

    /** Desde qué altura y hasta cuál, en dieciseisavos. */
    public LentSheetBlock(Properties properties, double from, double to) {
        super(properties);
        shape = box(0, from, 0, 16, to, 16);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return shape; }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) { return true; }

    /** Deja pasar la luz: poner y quitar muchos no obliga a recalcularla. */
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return true; }
}
