package com.myhunterxh.block;

import com.mojang.serialization.MapCodec;
import com.myhunterxh.network.OpenRaceTablePacket;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;

/** La mesa de una raza, donde se hace las piezas del cuerpo. A quien es de otra no le sirve. */
public class RaceTableBlock extends HorizontalDirectionalBlock {

    private final Race race;
    private final VoxelShape shape;

    public RaceTableBlock(Race race, Properties properties) {
        super(properties);
        this.race = race;
        // Lo que ocupa: la altura de cada modelo.
        this.shape = switch (race) {
            case VAMPIRO, LOBO -> Block.box(1, 0, 1, 15, 16, 15);
            case CANIBAL -> Block.box(1, 0, 1, 15, 13, 15);
            default -> Block.box(0, 0, 0, 16, 15, 16);
        };
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(props -> new RaceTableBlock(race, props)); }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) { builder.add(FACING); }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) { return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite()); }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return shape; }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer p) {
            if (Races.of(p) == race) PacketDistributor.sendToPlayer(p, new OpenRaceTablePacket());
            else p.displayClientMessage(Component.translatable("piece.myhunterxh.table.other", getName(), race.label()), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
