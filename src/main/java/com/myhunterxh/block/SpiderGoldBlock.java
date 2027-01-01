package com.myhunterxh.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** El bloque de Oro de araña: cuanta más aura lleva, más cuesta romperlo. */
public class SpiderGoldBlock extends LentBlock {

    public static final int HARDEST = 3;
    public static final IntegerProperty HARD = IntegerProperty.create("hard", 0, HARDEST);

    public SpiderGoldBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(HARD, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HARD);
    }

    private static float times(BlockState state) { return 1 + 3 * state.getValue(HARD); }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) { return super.getDestroyProgress(state, player, level, pos) / times(state); }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) { return super.getExplosionResistance(state, level, pos, explosion) * times(state); }
}
