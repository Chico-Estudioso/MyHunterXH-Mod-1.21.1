package com.myhunterxh.plot.nombre;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.heist.Crew;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * La Aduana: apunta todo lo que pasa en la ciudad de noche y guarda los papeles en tres salas, a los lados de un pasillo con dos guardias. En cada sala está uno de
 * la banda, sudando. En la del fondo no hay nadie, y hay otro papel.
 */
public final class Customs extends Job {

    /** Los papeles leídos: uno por cada uno de la banda y, el cuarto, el de quien no consta. */
    public static final String READ = "papers";
    /** El cuarto, que no hace falta. */
    public static final int HERS = 3;
    private static final int WIDE = 7, DEEP = 8, HIGH = 3;
    private static final double OUT = 17;
    /** Por qué puerta se entra a cada sala, y hacia qué lado. */
    private static final int[][] ROOMS = {{-1, 4}, {1, 4}, {-1, -4}, {1, -4}};

    private final List<BlockPos> papers = new ArrayList<>();
    private int read;

    Customs(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, level, ElNombre.PAPERS);
        read = s.note(READ);
        box(WIDE, DEEP, HIGH, Blocks.DARK_OAK_PLANKS, Blocks.WHITE_TERRACOTTA, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.DARK_OAK_PLANKS);
        for (int z = -DEEP + 1; z < DEEP; z++) for (int y = 0; y < HIGH; y++) for (int x : new int[] {-2, 2}) put(x, y, z, y == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.WHITE_TERRACOTTA);
        for (int x = -WIDE + 1; x < WIDE; x++) if (Math.abs(x) > 2) for (int y = 0; y < HIGH; y++) put(x, y, 0, Blocks.WHITE_TERRACOTTA);
        Direction right = front.getClockWise();
        for (int i = 0; i < ROOMS.length; i++) {
            int side = ROOMS[i][0], z = ROOMS[i][1];
            for (int y = 0; y < 2; y++) put(2 * side, y, z, Blocks.AIR);
            BlockPos desk = spot((WIDE - 1) * side, 0, z);
            blocks.set(desk, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, side > 0 ? right.getOpposite() : right).setValue(LecternBlock.HAS_BOOK, true));
            papers.add(desk);
            for (int y = 0; y < 2; y++) for (int dz : new int[] {-2, 2}) put((WIDE - 1) * side, y, z + dz, y == 0 ? Blocks.BARREL : Blocks.CHISELED_BOOKSHELF);
            put(4 * side, 0, z + (z > 0 ? 3 : -3), Blocks.BOOKSHELF);
            if (i != HERS) hang(4 * side, HIGH - 1, z);
            else put((WIDE - 1) * side, 1, z + 3, Blocks.COBWEB); // ahí no entra nadie
            if (i >= Crew.values().length) continue;
            CastEntity who = place(Crew.values()[i].who, stand(5 * side, z + (z > 0 ? 2 : -2)), stand(3 * side, z));
            who.alone();
        }
        hang(0, HIGH - 1, 5);
        hang(0, HIGH - 1, -5);
        guard(Cast.GUARDIA, stand(0, 6), stand(0, 1));
        guard(Cast.GUARDIA, stand(0, -1), stand(0, -6));
    }

    @Override public String phase() { return hasAll() ? "out" : "in"; }
    @Override protected boolean isWatching() { return !isLeaving(); }
    @Override protected int street() { return DEEP; }

    public List<BlockPos> papers() { return List.copyOf(papers); }
    private boolean hasAll() { return (read & Crew.ALL) == Crew.ALL; }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        super.tick(p, s);
        if (age % 15 == 0) for (CastEntity c : people()) if (c.cast() != Cast.GUARDIA) burst(ParticleTypes.SPLASH, c.position().add(0, 1.9, 0), 3, 0.15, 0); // sudan
        if (!hasAll() || alarm.isSeen()) return;
        if (far(p) > OUT) away(p);
        else if (age % 40 == 0) ElNombre.hint(p, "1.leave");
    }

    private void away(ServerPlayer p) {
        Plots.go(p, plot, ElNombre.VERDICT);
        ElNombre.say(p, null, "3.truth");
    }

    /** Lo leído, leído está. */
    @Override
    protected void caught(ServerPlayer p, PlotState s) { ElNombre.hint(p, "3.caught"); }

    @Override
    protected void touch(ServerPlayer p, PlotState s, BlockPos pos) {
        int i = papers.indexOf(pos);
        if (i < 0) return;
        read |= 1 << i;
        s.note(READ, read);
        sound(Vec3.atCenterOf(pos), SoundEvents.BOOK_PAGE_TURN, 1);
        ElNombre.say(p, null, "3.paper." + i + (i == HERS ? "" : "#2"));
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        for (Crew c : Crew.values()) if (who.cast() == c.who) {
            who.face(p.position());
            ElNombre.hint(p, "3.sweat." + c.id());
            return;
        }
        ElNombre.hint(p, "1.guard");
    }
}
