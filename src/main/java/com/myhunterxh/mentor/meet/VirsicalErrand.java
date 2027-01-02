package com.myhunterxh.mentor.meet;

import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.site.CalderaPlans;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Virsical enterró su casa y no se acuerda de dónde. Hay que agacharse y escuchar el suelo: cuanto más hueco suena, más cerca está, y a la tercera dice hacia qué lado. En la Caldera está
 * debajo de la puerta de la fábrica. Al dar con ella asoma la chimenea, y Virsical sale del suelo y se lleva un susto.
 */
public final class VirsicalErrand extends TownErrand {

    /** A cuántos bloques está en campo abierto, desde dónde se da con ella, y hasta dónde suena a hueco y a algo. */
    private static final double OUT = 12, HERE = 2, NEAR = 5, WARM = 11;
    /** Los ticks que hay que estar sin moverse, agachado, y cada cuántas escuchas dice hacia dónde. */
    private static final int LISTEN = 22, HELP = 3;
    /** Desde que asoma la chimenea: cuándo se mete en la tierra, cuándo llega y cuándo ha salido del todo. */
    private static final int DIVE = 20, COME = 50, OUTSIDE = 70;
    private static final double DEEP = 2.3;

    private final BlockPos house;
    private Vec3 was = Vec3.ZERO, from = Vec3.ZERO, out = Vec3.ZERO;
    private int still, heard, found = -1;

    VirsicalErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.town(p, level, want, teacher)); }

    private VirsicalErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable Calderas.Spot town) {
        super(p, level, want, teacher, town, -21, 1, 19);
        double a = Math.floorMod(state(p).seed(), 360L) * Mth.DEG_TO_RAD;
        int[] door = CalderaPlans.BURIED;
        house = BlockPos.containing(spot(door[0], door[1], door[2], Math.cos(a) * OUT, Math.sin(a) * OUT));
        bring(mid, spot(-21, 1, 24, 0, -4));
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "house", 1);
        say(p, "ask#3");
    }

    // ── Escuchar ──────────────────────────────────────────────────────────────

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (found >= 0) {
            rise(p);
            return;
        }
        Vec3 now = p.position(), home = Vec3.atBottomCenterOf(house);
        double far = flat(now, home);
        // Con el Gyo se ve salir el aire por las rendijas, si se está cerca.
        if (sees(p) && far < WARM && age() % 8 == 0) show(p, ParticleTypes.WHITE_SMOKE, home.add(0, 0.2, 0), 3, 0.3);
        still = p.isShiftKeyDown() && now.distanceTo(was) < 0.05 ? still + 1 : 0;
        was = now;
        if (still == 0 && age() % 160 == 0) hint(p, "how");
        if (still == 1) sound(now, SoundEvents.ROOTED_DIRT_HIT, 0.7F);
        if (still < LISTEN) return;
        still = -LISTEN;
        if (far <= HERE) {
            find(p);
            return;
        }
        heard++;
        sound(now, far < WARM ? SoundEvents.WOOD_HIT : SoundEvents.ROOTED_DIRT_HIT, far < NEAR ? 1.3F : 0.8F);
        if (heard % HELP == 0) hint(p, "side", HappeningKind.tr("wind." + Happenings.wind(p.blockPosition(), house)));
        else hint(p, far < NEAR ? "hot" : far < WARM ? "warm" : "cold");
    }

    private void show(ServerPlayer p, ParticleOptions what, Vec3 at, int many, double wide) { level.sendParticles(p, what, true, at.x, at.y, at.z, many, wide, 0.1, wide, 0.01); }

    private void find(ServerPlayer p) {
        found = 0;
        progress(p, 1);
        blocks.set(house, Blocks.BRICKS.defaultBlockState());
        blocks.set(house.above(), Blocks.BRICK_WALL.defaultBlockState());
        Vec3 top = Vec3.atCenterOf(house);
        from = host() == null ? mid : host().position();
        Vec3 side = from.subtract(top).multiply(1, 0, 1).normalize().scale(1.8);
        out = new Vec3(top.x + side.x, house.getY(), top.z + side.z);
        dust(top, 30);
        sound(top, SoundEvents.ROOTED_DIRT_BREAK, 0.6F);
        hint(p, "found");
    }

    // ── El susto ──────────────────────────────────────────────────────────────

    /** Se mete en el suelo, viene por debajo, y sale al lado de su chimenea. */
    private void rise(ServerPlayer p) {
        NenMentor who = host();
        found++;
        if (found % 6 == 0) burst(ParticleTypes.CAMPFIRE_COSY_SMOKE, Vec3.atCenterOf(house).add(0, 1.6, 0), 2, 0.1, 0.01);
        if (who == null) return;
        if (found == DIVE) {
            dust(from, 30);
            sound(from, SoundEvents.ROOTED_DIRT_BREAK, 0.8F);
        } else if (found > DIVE && found < COME) {
            Vec3 now = from.lerp(out, (found - DIVE) / (double) (COME - DIVE));
            who.teleportTo(now.x, now.y - DEEP, now.z);
            if (found % 3 == 0) dust(Happening.ground(level, now), 8);
        } else if (found >= COME && found <= OUTSIDE) {
            who.teleportTo(out.x, out.y - DEEP * (OUTSIDE - found) / (OUTSIDE - COME), out.z);
            face(p.position());
            if (found % 4 == 0) dust(out, 10);
        }
        if (found != OUTSIDE) return;
        who.triggerAnim("stagger");
        sound(out, SoundEvents.ROOTED_DIRT_PLACE, 1.2F);
        done(p, "done#3");
    }

    private void dust(Vec3 where, int many) { burst(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), where.add(0, 0.3, 0), many, 0.4, 0.1); }

    @Override
    protected boolean watches() { return found < 0; }

    /** Para las pruebas: dónde está la casa. */
    public Vec3 house() { return Vec3.atBottomCenterOf(house); }
}
