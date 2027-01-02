package com.myhunterxh.block;

import com.myhunterxh.hatsu.matter.Loan;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Un bloque que ha puesto un Hatsu. Mira cada poco si alguien lo sostiene, y si no, se quita: así no queda ninguno aunque la partida se corte. */
public class LentBlock extends Block {

    /** A media altura: por una fila de estos se sube sin saltar. */
    public static final BooleanProperty LOW = BooleanProperty.create("low");

    /** Lo que mide la capa de hielo de un Paso elemental. */
    public static final double SHEET = 1.5 / 16;

    private static final int CHECK = 100;
    private static final VoxelShape HALF = box(0, 0, 0, 16, 8, 16);

    public LentBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LOW, false));
    }

    /** Empieza a contar. Lo que queda por contar se guarda con el terreno. */
    static void watch(Level level, BlockPos pos, Block block) { level.scheduleTick(pos, block, CHECK); }

    static void check(ServerLevel level, BlockPos pos, Block block) {
        if (Loan.isHeld(level, pos)) watch(level, pos, block);
        else level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()); // y no removeBlock, que del mar dejaría agua de verdad
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(LOW); }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) { watch(level, pos, this); }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) { check(level, pos, this); }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return state.getValue(LOW) ? HALF : super.getShape(state, level, pos, context); }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) { return state.getValue(LOW); }
}
