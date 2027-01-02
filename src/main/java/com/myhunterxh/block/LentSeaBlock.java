package com.myhunterxh.block;

import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.race.gift.WaterWalk;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * El agua de Mar abierto. Moja, se nada y se ve como la de siempre, pero no corre ni cabe en un cubo: es un bloque quieto y no es una fuente. Quien
 * lleva {@link ModEffects#SEA_LEGS} anda por encima, igual que la gente del agua, y si se agacha se hunde.
 */
public class LentSeaBlock extends Block {

    /** Un dedo menos que el agua llena: así no se puede plantar un alga, que se quedaría con agua de verdad al acabar. */
    private static final int LEVEL = 7;
    /** Un pelo por encima de eso: pisándola no se cuenta como estar dentro. */
    private static final VoxelShape TOP = box(0, 0, 0, 16, 13, 16);

    public LentSeaBlock(Properties properties) { super(properties); }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) { LentBlock.watch(level, pos, this); }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) { LentBlock.check(level, pos, this); }

    @Override
    public FluidState getFluidState(BlockState state) { return Fluids.FLOWING_WATER.getFlowing(LEVEL, false); }

    @Override
    protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) { return Shapes.empty(); }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return context instanceof EntityCollisionContext who && who.getEntity() instanceof LivingEntity e && (e.hasEffect(ModEffects.SEA_LEGS) || e instanceof Player p && WaterWalk.walks(p))
                && !context.isDescending() && context.isAbove(TOP, pos, true) && !level.getBlockState(pos.above()).is(this) ? TOP : Shapes.empty();
    }

    /** Deja pasar toda la luz: poner y quitar cientos no obliga a recalcularla. */
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return true; }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) { entity.resetFallDistance(); }
}
