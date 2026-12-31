package com.myhunterxh.caldera;

import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.SiteDrawing;
import com.myhunterxh.worldgen.site.CalderaPlans;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lo que cambia en el pueblo al arreglarlo: todo lo que en su plano no es como en el de la encendida pasa a ser como en ella. Va por trozos de
 * terreno, según se cargan, y no toca nada que haya cambiado quien juega.
 */
final class Repair {

    /** Cuántas partes tiene como mucho una. */
    static final int MOST = 6;

    private record Change(BlockPos at, BlockState from, BlockState to) {}

    private final Map<Long, List<Change>> chunks = new HashMap<>();
    /** Primero la fábrica y luego, calle a calle, lo demás. */
    final List<Long> order;

    /** Cuántas hay que arreglar en esa. */
    static int parts(Calderas.Kind kind) { return kind == Calderas.Kind.LIT ? 0 : kind == Calderas.Kind.TAKEN ? 1 : MOST; }

    /** {@code back}: al revés, para dejarla como estaba. */
    Repair(Calderas.Spot spot, int part, boolean back) {
        Map<BlockPos, BlockState> good = new HashMap<>(), bad = new HashMap<>();
        SiteDrawing.of(Site.CALDERA, 0, 0).each((x, y, z, state) -> good.put(new BlockPos(x, y, z), state));
        SiteDrawing.of(spot.kind().site(), 0, 0).each((x, y, z, state) -> {
            BlockPos at = new BlockPos(x, y, z);
            BlockState better = good.remove(at);
            if (better != state) bad.put(at, state);
            if (better != null && better != state) good.put(at, better);
        });
        // Lo que solo está en la encendida, y lo que solo está en esta: donde no hay nada, aire.
        good.keySet().forEach(at -> bad.putIfAbsent(at, Blocks.AIR.defaultBlockState()));
        bad.forEach((at, was) -> {
            BlockState better = good.getOrDefault(at, Blocks.AIR.defaultBlockState());
            if (was.isAir() && better.isAir() || spot.kind() == Calderas.Kind.DARK && CalderaPlans.wakes(at.getX(), at.getY(), at.getZ()) != part) return;
            BlockPos there = spot.at(at.getX(), at.getY(), at.getZ());
            BlockState from = was.rotate(spot.turn()), to = better.rotate(spot.turn());
            chunks.computeIfAbsent(ChunkPos.asLong(there), c -> new ArrayList<>()).add(back ? new Change(there, to, from) : new Change(there, from, to));
        });
        // De abajo arriba: lo que cuelga o se apoya va después de lo que lo sujeta.
        chunks.values().forEach(all -> all.sort(Comparator.comparing((Change c) -> c.to.getBlock() instanceof LanternBlock).thenComparingInt(c -> c.at.getY())));
        order = chunks.keySet().stream().sorted(Comparator.comparingDouble(c -> spot.from(ChunkPos.getX(c) * 16 + 8, ChunkPos.getZ(c) * 16 + 8))).toList();
    }

    int size() { return chunks.values().stream().mapToInt(List::size).sum(); }

    /** Lo cambia en ese trozo, que tiene que estar cargado. Devuelve cuántos bloques. */
    int mend(ServerLevel level, long chunk) {
        List<Change> all = chunks.getOrDefault(chunk, List.of()), done = new ArrayList<>();
        for (Change c : all) {
            BlockState now = level.getBlockState(c.at);
            if (!now.is(c.from.getBlock()) && !now.canBeReplaced() || now == c.to) continue;
            level.setBlock(c.at, c.to, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            done.add(c);
        }
        for (Change c : done) if (c.to.getBlock() instanceof CrossCollisionBlock || c.to.getBlock() instanceof WallBlock) {
            BlockState now = level.getBlockState(c.at), joined = Block.updateFromNeighbourShapes(now, level, c.at);
            if (joined != now) level.setBlock(c.at, joined, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        return done.size();
    }
}
