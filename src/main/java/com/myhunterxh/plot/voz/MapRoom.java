package com.myhunterxh.plot.voz;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * La casa de Nora, forrada de mapa. Las paredes se apagan una a una: ya sabe alguien dónde está. Luego, o se la acompaña hasta su madre, despacio, que lleva doce
 * años sin salir; o se le guarda el secreto, que es contar hasta cien sin mirar atrás.
 */
public final class MapRoom extends Scene {

    private enum Phase { TALKS, WALKS, COUNTS, OVER }

    /** Lo que tarda en apagarse cada pared, y cuántas se apagan mientras habla. */
    private static final int DIMS = 70, FACES = 4;
    /** Lo que se le acerca a cada parada, lo lejos que puede irse quien la lleva, y lo que tarda en desatascarse. */
    private static final double THERE = 1.8, HERS = 9, NEAR_TABLE = 3.2;
    private static final int LOOKS = 60, STUCK = 60, REST = 1200;
    /** A cuántos bloques de la puerta va cada parada, y su madre. */
    private static final double[] STOPS = {10, 17, 24};
    private static final double MOTHER = 31;
    /** Dónde hay que ponerse para contar, y desde qué ángulo ya se está mirando. */
    private static final double OUT = 6, AWAY = 15, PEEKS = 75;
    public static final int HUNDRED = 100;
    /** Lo que se oye detrás, y en qué número. */
    private static final int[] NOISES = {12, 26, 41, 58, 73, 88};
    private static final double SPEED = 0.75;

    private final Direction front;
    private final int seed;
    private final CastEntity nora;
    private Phase phase = Phase.TALKS;
    private boolean heard;
    private int age, dark, timer;
    // El paseo
    private final List<Vec3> way = new ArrayList<>();
    private @Nullable CastEntity elvira;
    private @Nullable Vec3 before;
    private int stop, looks, stuck;
    // La cuenta
    private double count;
    private int turned;

    MapRoom(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.VOZ, level, LaVoz.HOUSE, LaVoz.WALK, LaVoz.COUNT);
        Vec3 to = p.position().subtract(mid);
        front = Direction.getNearest(to.x, 0, to.z);
        seed = s.note(LaVoz.SEED);
        build(s.note(LaVoz.SUN));
        nora = place(Cast.NORA, Vec3.atBottomCenterOf(spot(0, 0, -1)), p.position());
        nora.setPosture(Posture.SIT);
        if (s.is(LaVoz.WALK)) walk();
        if (s.is(LaVoz.COUNT)) count();
    }

    // ── La casa ───────────────────────────────────────────────────────────────

    private BlockPos spot(int side, int up, int out) { return at.relative(front, out).relative(front.getClockWise(), side).above(up); }

    /** Madera por fuera y, por dentro, el mapa. Solo entra luz por donde se dijo: 0, por la mañana; 1, a mediodía; 2, por la tarde. */
    private void build(int sun) {
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) for (int y = -1; y <= 4; y++) {
            int out = Math.max(Math.abs(x), Math.abs(z));
            boolean in = out < 3 && y >= 0 && y < 3, map = !in && out < 4 && y < 4;
            BlockState what = in ? Blocks.AIR.defaultBlockState() : map ? paper(x, y, z) : Math.abs(x) == 4 && Math.abs(z) == 4 ? Blocks.SPRUCE_LOG.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState();
            if (y == 4 && out == 4) what = Blocks.SPRUCE_SLAB.defaultBlockState();
            blocks.set(spot(x, y, z), what);
        }
        for (int z = 3; z <= 4; z++) for (int y = 0; y < 2; y++) blocks.set(spot(0, y, z), Blocks.AIR.defaultBlockState());
        door(true);
        // El trozo que falta, del tamaño de una mano: este.
        blocks.set(spot(1, 1, -3), Blocks.SPRUCE_PLANKS.defaultBlockState());
        BlockPos light = sun == 1 ? at.above(3) : at.above(1).relative(sun == 0 ? Direction.EAST : Direction.WEST, 3);
        BlockPos past = sun == 1 ? light.above() : light.relative(sun == 0 ? Direction.EAST : Direction.WEST);
        // Si por ese lado cae la puerta, al lado.
        if (light.getX() == spot(0, 1, 3).getX() && light.getZ() == spot(0, 1, 3).getZ() && sun != 1) {
            light = light.relative(front.getClockWise(), 2);
            past = past.relative(front.getClockWise(), 2);
        }
        blocks.set(light, Blocks.GLASS.defaultBlockState());
        blocks.set(past, Blocks.GLASS.defaultBlockState());
        blocks.set(spot(-2, 0, -2), Blocks.CARTOGRAPHY_TABLE.defaultBlockState());
        blocks.set(spot(2, 0, -2), Blocks.LANTERN.defaultBlockState());
    }

    private void door(boolean open) {
        BlockState door = Blocks.SPRUCE_DOOR.defaultBlockState().setValue(DoorBlock.FACING, front.getOpposite()).setValue(DoorBlock.OPEN, open);
        blocks.set(spot(0, 0, 4), door);
        blocks.set(spot(0, 1, 4), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /** Un trozo del mismo mapa que se dejó en casa de su madre, seis casillas por bloque. */
    private BlockState paper(int x, int y, int z) {
        int u = y < 0 || y == 3 ? x + 3 + (y == 3 ? 7 : 0) : z == -3 ? x + 3 : z == 3 ? x + 10 : x < 0 ? z + 3 : z + 10, v = y < 0 || y == 3 ? z + 3 : 7 + y;
        MapSheet.Tile what = sheet().at(4 + u * 7 % (MapSheet.W - 8), 3 + v * 5 % (MapSheet.H - 6));
        Block block = switch (what) {
            case LAND -> Blocks.SMOOTH_SANDSTONE;
            case SEA -> Blocks.LIGHT_BLUE_TERRACOTTA;
            case RIVER -> Blocks.CYAN_TERRACOTTA;
            case ROAD -> Blocks.BROWN_TERRACOTTA;
            case FOREST -> Blocks.GREEN_TERRACOTTA;
            case MOUNTAIN -> Blocks.LIGHT_GRAY_TERRACOTTA;
            case PEAK -> Blocks.CALCITE;
            case TOWN -> Blocks.RED_TERRACOTTA;
            case SHORE -> Blocks.CLAY;
        };
        return block.defaultBlockState();
    }

    private @Nullable MapSheet sheet;

    private MapSheet sheet() { return sheet == null ? sheet = new MapSheet(seed) : sheet; }

    /** Se apaga una pared. */
    private void dim(int face, Block to) {
        for (int i = -2; i <= 2; i++) for (int y = 0; y < 3; y++) {
            BlockPos pos = switch (face) {
                case 0 -> spot(i, y, -3);
                case 1 -> spot(-3, y, i);
                case 2 -> spot(3, y, i);
                default -> spot(i, y, 3);
            };
            BlockState was = level.getBlockState(pos);
            if (was.isAir() || was.is(Blocks.GLASS) || was.is(Blocks.SPRUCE_PLANKS)) continue;
            blocks.set(pos, to.defaultBlockState());
        }
        sound(mid.add(0, 1, 0), SoundEvents.BEACON_DEACTIVATE, 1.3F + face * 0.1F);
    }

    // ── Hablar ────────────────────────────────────────────────────────────────

    @Override
    public String phase() { return phase.name().toLowerCase(Locale.ROOT); }

    public CastEntity nora() { return nora; }
    public double counted() { return count; }
    /** Adónde va ahora, si se la acompaña. */
    public @Nullable Vec3 next() { return phase != Phase.WALKS ? null : stop < way.size() ? way.get(stop) : elvira == null ? null : elvira.position(); }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        switch (phase) {
            case TALKS -> {
                nora.triggerAnim("talk_both");
                LaVoz.say(p, this::ask, heard ? "5.nora.4" : "5.nora#4");
                heard = true;
            }
            case WALKS -> LaVoz.hint(p, who == nora ? "5.walk.go" : "5.walk.her");
            default -> { }
        }
    }

    private void ask(ServerPlayer p) {
        if (Plots.of(p) == this && phase == Phase.TALKS) LaVoz.ask(p, Cast.NORA, "5.choose", this::chosen, null, LaVoz.option("tell", "5.choose.tell"), LaVoz.option("keep", "5.choose.keep"));
    }

    private void chosen(ServerPlayer p, String pick) {
        if (Plots.of(p) != this || phase != Phase.TALKS) return;
        boolean tell = pick.equals("tell");
        Plots.stay(p, plot, tell ? LaVoz.WALK : LaVoz.COUNT);
        LaVoz.say(p, null, tell ? "5.tell#3" : "5.keep#2");
        if (tell) walk();
        else count();
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        age++;
        if (heard && dark < FACES && age % DIMS == 0) dim(dark++, Blocks.BLACK_TERRACOTTA);
        switch (phase) {
            case WALKS -> lead(p);
            case COUNTS -> listen(p);
            default -> { }
        }
    }

    // ── Decir dónde está ──────────────────────────────────────────────────────

    private Vec3 outside(double far, double side) {
        Vec3 want = mid.add(Vec3.atLowerCornerOf(front.getNormal()).scale(far)).add(Vec3.atLowerCornerOf(front.getClockWise().getNormal()).scale(side));
        return Vec3.atBottomCenterOf(Happening.settle(level, BlockPos.containing(want)));
    }

    private void put(Vec3 where, BlockState what) { blocks.set(BlockPos.containing(where), what); }

    /** Flores, un árbol y agua: tres cosas que lleva doce años viendo sin tocar. Y al final, una mesa con dos platos. */
    private void walk() {
        phase = Phase.WALKS;
        door(true);
        for (int i = 0; i < STOPS.length; i++) way.add(outside(STOPS[i], i == 1 ? -3 : 2));
        Vec3 flowers = way.get(0), tree = way.get(1), water = way.get(2);
        Block[] all = {Blocks.POPPY, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.DANDELION, Blocks.AZURE_BLUET, Blocks.ALLIUM};
        for (int i = 0; i < 8; i++) {
            Vec3 at = Happening.ground(level, flowers.add(Math.round(Math.cos(i * 0.8) * 2), 0, Math.round(Math.sin(i * 0.8) * 2)));
            put(at.subtract(0, 1, 0), Blocks.GRASS_BLOCK.defaultBlockState());
            put(at, all[i % all.length].defaultBlockState());
        }
        Vec3 trunk = Happening.ground(level, tree.add(Vec3.atLowerCornerOf(front.getClockWise().getNormal()).scale(-1.5)));
        for (int y = 0; y < 4; y++) put(trunk.add(0, y, 0), Blocks.BIRCH_LOG.defaultBlockState());
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = 3; y < 6; y++) {
            if ((x != 0 || z != 0 || y > 3) && Math.abs(x) + Math.abs(z) + Math.max(0, y - 4) < 3) put(trunk.add(x, y, z), Blocks.BIRCH_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        }
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            Vec3 floor = Happening.ground(level, water.add(x, 0, z));
            if (floor.y == water.y) put(floor.subtract(0, 1, 0), Blocks.WATER.defaultBlockState()); // en una cuesta se saldría
        }
        Vec3 table = outside(MOTHER, 0), side = Vec3.atLowerCornerOf(front.getClockWise().getNormal());
        for (int i = -1; i <= 1; i++) {
            Vec3 top = Happening.ground(level, table.add(side.scale(i)));
            if (top.y != table.y) continue;
            put(top, Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
            if (i != 0) put(top.add(0, 1, 0), Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE.defaultBlockState());
        }
        elvira = place(Cast.ELVIRA, Happening.ground(level, table.add(Vec3.atLowerCornerOf(front.getNormal()).scale(1.4))), mid);
        nora.setPosture(Posture.NONE);
        nora.alone();
        nora.setNoAi(false);
        stop = 0;
        before = nora.position();
    }

    /** Anda mientras se vaya con ella, y se para a tocarlo todo. */
    private void lead(ServerPlayer p) {
        Vec3 goal = next();
        if (goal == null) return;
        if (looks > 0) {
            if (age % 8 == 0) burst(ParticleTypes.HAPPY_VILLAGER, nora.position().add(0, 1, 0), 1, 0.4, 0);
            if (StoryDialogue.isPlaying(p)) looks = Math.max(looks, 10);
            if (--looks == 0) stop++;
            return;
        }
        double off = goal.subtract(nora.position()).horizontalDistance();
        if (stop < way.size() && off < THERE) {
            nora.getNavigation().stop();
            nora.triggerAnim("talk_left");
            looks = LOOKS;
            if (stop == way.size() - 1) sound(nora.position(), SoundEvents.PLAYER_SPLASH, 1.2F);
            LaVoz.say(p, null, "5.stop." + (stop + 1));
            return;
        }
        if (stop == way.size() && off < NEAR_TABLE) {
            phase = Phase.OVER;
            timer = REST;
            nora.getNavigation().stop();
            nora.face(elvira.position());
            elvira.face(nora.position());
            elvira.triggerAnim("talk_both");
            LaVoz.end(p, true);
            return;
        }
        if (nora.distanceTo(p) > HERS) {
            nora.getNavigation().stop();
            nora.getLookControl().setLookAt(p);
            before = nora.position();
            if (age % 20 == 0) LaVoz.hint(p, "5.walk.waits");
            return;
        }
        if (age % 10 == 0) nora.getNavigation().moveTo(goal.x, goal.y, goal.z, SPEED);
        if (age % 40 == 0) LaVoz.hint(p, "5.walk.on");
        if (age % STUCK != 0) return;
        // No encuentra por dónde: unos pasos más allá, sin que se note mucho.
        if (nora.position().distanceTo(before) < 1 && ++stuck > 1) {
            stuck = 0;
            Vec3 to = Vec3.atBottomCenterOf(Happening.settle(level, BlockPos.containing(nora.position().add(goal.subtract(nora.position()).multiply(1, 0, 1).normalize().scale(Math.min(3, off))))));
            nora.moveTo(to.x, to.y, to.z);
        } else if (nora.position().distanceTo(before) >= 1) stuck = 0;
        before = nora.position();
    }

    // ── Guardarle el secreto ──────────────────────────────────────────────────

    private void count() {
        phase = Phase.COUNTS;
        nora.setPosture(Posture.NONE);
        back();
    }

    /** Otra vez detrás de la puerta. */
    private void back() {
        count = 0;
        door(false);
        Vec3 in = Vec3.atBottomCenterOf(spot(0, 0, 1));
        nora.moveTo(in.x, in.y, in.z);
        nora.face(Vec3.atBottomCenterOf(spot(0, 0, 6)));
    }

    private boolean peeks(ServerPlayer p) {
        Vec3 off = mid.subtract(p.position());
        return Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-off.x, off.z)) - p.getYHeadRot())) < PEEKS;
    }

    private void listen(ServerPlayer p) {
        double far = p.position().subtract(mid).horizontalDistance();
        boolean out = far >= OUT && far <= AWAY;
        if (!out || peeks(p)) {
            if (count > 1 && out) caught(p);
            else if (count > 1) back();
            else if (age % 10 == 0) LaVoz.hint(p, far > AWAY ? "5.count.far" : out ? "5.count.turn" : "5.count.out");
            return;
        }
        double was = count;
        count += HUNDRED / (NenConfig.COMMON.vozCount.get() * 20.0);
        if ((int) count != (int) was) LaVoz.hint(p, "5.count", Math.min(HUNDRED, (int) count));
        for (int i = 0; i < NOISES.length; i++) if (was < NOISES[i] && count >= NOISES[i]) noise(p, i);
        if (count < HUNDRED) return;
        phase = Phase.OVER;
        timer = REST;
        remove(nora);
        for (int face = 0; face < FACES; face++) dim(face, Blocks.STRIPPED_SPRUCE_WOOD);
        door(true);
        LaVoz.end(p, false);
    }

    /** Se ha girado: ahí está, y se queda un rato más. */
    private void caught(ServerPlayer p) {
        turned++;
        nora.face(p.position());
        if (!StoryDialogue.isPlaying(p)) LaVoz.say(p, null, "5.turned." + (1 + (turned - 1) % 3));
        back();
    }

    /** Lo que pasa a tu espalda. Ella va saliendo, por si alguien mira. */
    private void noise(ServerPlayer p, int which) {
        Vec3 step = Vec3.atBottomCenterOf(spot(which < 2 ? 0 : which - 1, 0, which < 1 ? 2 : 5));
        SoundEvent what = switch (which) {
            case 0 -> SoundEvents.WOODEN_DOOR_OPEN;
            case 1, 3 -> SoundEvents.GRASS_STEP;
            case 2 -> SoundEvents.DECORATED_POT_BREAK;
            case 4 -> SoundEvents.PLAYER_BREATH;
            default -> SoundEvents.WOODEN_DOOR_CLOSE;
        };
        if (which == 0) door(true);
        if (which == 5) door(false);
        else {
            Vec3 at = which == 0 ? step : Happening.ground(level, step);
            nora.moveTo(at.x, at.y, at.z);
            nora.face(p.position());
        }
        Vec3 from = which == 4 ? p.position().add(mid.subtract(p.position()).normalize().scale(1.5)) : step;
        level.playSound(null, from.x, from.y, from.z, what, SoundSource.NEUTRAL, which == 4 ? 0.8F : 1.4F, which == 4 ? 1.3F : 1);
        if (which == 2 || which == 4) LaVoz.say(p, null, "5.noise." + which);
    }

    // ── Recoger ───────────────────────────────────────────────────────────────

    /** Al final están lejos de donde se empezó: se quedan mientras se esté cerca de ellas. */
    @Override
    public boolean fades() {
        ServerPlayer p = player();
        if (phase != Phase.OVER) return super.fades();
        if (--timer > 0 && p != null && p.level() == level && p.position().closerThan(elvira == null ? mid : elvira.position(), HERS * 3)) return true;
        clean();
        return false;
    }
}
