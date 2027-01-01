package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.mentor.Teacher;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.properties.BellAttachType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Pairo, en un jardín de campanillas colgadas. Se cruza con los ojos cerrados: se mira antes desde la entrada y, una vez dentro, se oyen las de cerca, cada una por su lado. Si
 * suena alguna, otra vez a la entrada, sin más. Cada pocas veces quita una de cada fila.
 */
public final class PairoErrand extends Errand {

    /** Medio ancho del jardín; cada cuánto hay una fila, y el hueco que deja cada una al principio. */
    private static final int HALF = 3, STEP = 3, GAP = 2;
    /** Cada cuántos fallos se abre un poco más cada hueco. */
    private static final int EASIER = 3;
    /** Desde dónde se cierran los ojos. */
    private static final double DOOR = 1.5;
    /** Lo que se acorta una campana para no castigar un roce, y hasta dónde se oye. */
    private static final double GRAZE = 0.12, EARS = 2.8;

    private final int rows, end;
    private boolean inside;

    PairoErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) {
        super(p, level, firm(p, level, want), teacher);
        rows = NenConfig.COMMON.meetRows.get();
        end = rows * STEP + STEP;
        garden();
        bells(state(p));
        bring(mid.add(HALF - 0.5, 0, 0.2), mid.add(0, 0, -4));
    }

    private void garden() {
        for (int z = 0; z <= end; z++) for (int x = -HALF - 1; x <= HALF + 1; x++) {
            boolean hedge = Math.abs(x) > HALF && z > 0;
            blocks.set(at.offset(x, -1, z), (hedge ? Blocks.ROOTED_DIRT : Blocks.MOSS_BLOCK).defaultBlockState());
            for (int y = 0; y <= 3; y++) {
                boolean leaf = hedge && y < 3, beam = z % STEP == 0 && z > 0 && z < end && y == 3;
                blocks.set(at.offset(x, y, z), leaf ? Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true)
                        : (beam ? Blocks.CHERRY_PLANKS : Blocks.AIR).defaultBlockState());
            }
        }
    }

    /** Cuelga las campanas de cada fila, menos las del hueco. */
    private void bells(MeetState s) {
        for (int row = 0; row < rows; row++) for (int x = -HALF; x <= HALF; x++) {
            BlockPos pos = at.offset(x, 2, (row + 1) * STEP);
            boolean gap = isGap(s.seed(), s.tries(), row, x);
            blocks.set(pos, gap ? Blocks.AIR.defaultBlockState() : Blocks.CHAIN.defaultBlockState());
            blocks.set(pos.below(), gap ? Blocks.AIR.defaultBlockState() : Blocks.BELL.defaultBlockState().setValue(BellBlock.ATTACHMENT, BellAttachType.CEILING));
        }
    }

    /** ¿Se pasa por ahí? Sale del número del encuentro: al volver, el jardín es el mismo. */
    public static boolean isGap(long seed, int tries, int row, int x) {
        int wide = GAP + tries / EASIER;
        int from = RandomSource.create(seed * 31 + row * 7919L).nextInt(2 * HALF + 2 - GAP) - HALF;
        int to = from + wide;
        if (to > HALF + 1) { // no cabe por ese lado: se abre por el otro
            from -= to - HALF - 1;
            to = HALF + 1;
        }
        return x >= from && x < to;
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "cross", rows);
        say(p, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        Vec3 me = p.position().subtract(mid);
        boolean in = Math.abs(me.x) <= HALF + 0.5 && me.z > DOOR && me.z < end - 0.5 && Math.abs(me.y) < 3;
        if (in != inside) {
            inside = in;
            if (in) hint(p, "shut");
            else open(p);
        }
        if (!in) {
            if (me.z >= end - 0.5 && s.have() >= rows) {
                // Mientras no se le veía, ha dado la vuelta: está a la salida.
                open(p);
                done(p, "done#2");
            } else if (age() % 40 == 0) hint(p, "how");
            return;
        }
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, true, false, false));
        if (host() != null && host().getZ() < mid.z + end - 1) host().teleportTo(mid.x, mid.y, mid.z + end);
        if (age() % 10 == 0) listen(p, s);
        for (int row = 0; row < rows; row++) {
            if (Math.abs(me.z - (row + 1) * STEP) > 1) continue;
            for (int x = -HALF; x <= HALF; x++) if (!isGap(s.seed(), s.tries(), row, x) && p.getBoundingBox().intersects(new AABB(at.offset(x, 0, (row + 1) * STEP)).expandTowards(0, 2, 0).deflate(GRAZE, 0, GRAZE))) {
                ring(p, s, row, x);
                return;
            }
        }
        int passed = (int) Math.floor((me.z - 0.8) / STEP);
        if (passed == s.have() + 1) progress(p, passed); // de una en una: quien entra por la salida no ha cruzado nada
    }

    /** Las de cerca tintinean solas, cada una en su sitio: así se sabe por dónde no es. */
    private void listen(ServerPlayer p, MeetState s) {
        for (int row = 0; row < rows; row++) for (int x = -HALF; x <= HALF; x++) {
            Vec3 bell = Vec3.atCenterOf(at.offset(x, 1, (row + 1) * STEP));
            if (isGap(s.seed(), s.tries(), row, x) || bell.z < p.getZ() || !bell.closerThan(p.getEyePosition(), EARS)) continue;
            level.playSound(null, bell.x, bell.y, bell.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.35F, 1.2F + 0.1F * (x + HALF));
        }
    }

    private void ring(ServerPlayer p, MeetState s, int row, int x) {
        sound(Vec3.atCenterOf(at.offset(x, 2, (row + 1) * STEP)), SoundEvents.BELL_BLOCK, 1.5F);
        fail(p);
        if (s.tries() % EASIER == 0) bells(s);
        inside = false;
        open(p);
        p.teleportTo(level, mid.x, mid.y, mid.z, 0, 0);
        if (host() != null) host().teleportTo(mid.x + HALF - 0.5, mid.y, mid.z + 0.2);
        hint(p, s.tries() % EASIER == 0 ? "easier" : "rang");
    }

    private static void open(ServerPlayer p) { p.removeEffect(MobEffects.BLINDNESS); }

    /** Dónde empieza el jardín, y cuánto hay hasta la salida. */
    public BlockPos door() { return at; }
    public int length() { return end; }
    public int rows() { return rows; }
    public static int rowAt(int row) { return (row + 1) * STEP; }

    /** Al irse no se queda nadie a ciegas. */
    @Override
    public void clean() {
        ServerPlayer p = player();
        if (p != null && inside) open(p);
        super.clean();
    }
}
