package com.myhunterxh.hatsu.matter;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.block.LentBlock;
import com.myhunterxh.boss.fight.ArenaGuard;
import com.myhunterxh.dimension.ArenaProtection;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.story.BlockKeeper;
import com.myhunterxh.tomb.Tomb;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Bloques prestados: los pone un Hatsu y se los lleva al acabar. Solo ocupan aire y hierba, y nunca en una arena ni en un sitio protegido. Si la
 * partida se corta a medias no queda nadie que los sostenga, y cada uno se quita solo ({@link LentBlock}).
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Loan {

    private static final Map<ResourceKey<Level>, LongOpenHashSet> HELD = new HashMap<>();

    private final ServerLevel level;
    private final BlockKeeper keeper;
    private final LongOpenHashSet mine = new LongOpenHashSet();

    public Loan(ServerLevel level) {
        this.level = level;
        this.keeper = new BlockKeeper(level);
    }

    /** ¿Lo sostiene alguien todavía? */
    public static boolean isHeld(Level level, BlockPos pos) {
        LongOpenHashSet held = HELD.get(level.dimension());
        return held != null && held.contains(pos.asLong());
    }

    /** ¿Se puede dejar algo ahí un rato? */
    public static boolean allows(ServerLevel level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos)) return false;
        BlockState there = level.getBlockState(pos);
        if (!there.isAir() && (!there.canBeReplaced() || !there.getFluidState().isEmpty())) return false;
        return !isKept(level, pos);
    }

    /** Arenas, el Coliseo, tumbas, aldeas de las razas y lo que no se toca de Pórpora y del Continente. */
    public static boolean isKept(ServerLevel level, BlockPos pos) {
        return ArenaProtection.isProtected(level, pos) || level.dimension() == Porpora.DIM && Hollow.at(pos.getX(), pos.getZ()) != null
                || ArenaGuard.inRoom(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) || Tomb.at(level, pos) != null;
    }

    /** Pone uno. False si ahí no se puede. */
    public boolean put(BlockPos pos, BlockState state) {
        if (!allows(level, pos)) return false;
        long key = pos.asLong();
        HELD.computeIfAbsent(level.dimension(), k -> new LongOpenHashSet()).add(key);
        mine.add(key);
        keeper.set(pos, state);
        return level.getBlockState(pos).is(state.getBlock());
    }

    public int size() { return mine.size(); }

    /** Devuelve {@code many}, empezando por los últimos. Lo que alguien haya puesto encima se queda. True si quedan más. */
    public boolean giveBack(int many) {
        if (keeper.fade(many)) return true;
        LongOpenHashSet held = HELD.get(level.dimension());
        if (held != null) held.removeAll(mine);
        mine.clear();
        return false;
    }

    /** Todo, ya. */
    public void giveBack() { giveBack(Integer.MAX_VALUE); }

    @SubscribeEvent
    public static void onStopped(final ServerStoppedEvent event) { HELD.clear(); }
}
