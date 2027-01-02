package com.myhunterxh.mentor.meet;

import com.myhunterxh.caldera.Towns;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.site.CalderaPlans;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
/**
 * Ínfernal está dentro del último horno de la Caldera apagada, calentándolo a puñetazos. Pide que se encienda de verdad: el agua, los cuatro hornos y el vapor. Con su horno en marcha sale
 * fuera. En campo abierto, tres bocas que se encienden con el aura y se apagan solas: hay que tener las tres ardiendo a la vez.
 */
public final class InfernalErrand extends TownErrand {

    private static final String LIGHT = "light", TELL = "tell";
    /** Cada cuántos ticks da un puñetazo, y a cuánto tiene que haber alguien para que se oiga. */
    private static final int PUNCH = 16;
    private static final double LOUD = 20;
    /** Las bocas en campo abierto: cuántas, y a cuánto del centro. */
    private static final int MOUTHS = 3;
    private static final double AROUND = 5;
    /** Lo que aguanta de más cada boca por cada vez que ha salido mal, en segundos. */
    private static final int EASIER = 8;

    private final List<BlockPos> mouths = new ArrayList<>();
    /** Hasta cuándo arde cada una. */
    private final int[] until = new int[MOUTHS];

    InfernalErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.town(p, level, want, teacher)); }

    private InfernalErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable Calderas.Spot town) {
        super(p, level, want, teacher, town, CalderaPlans.FREE);
        if (town == null) for (int i = 0; i < MOUTHS; i++) {
            double a = Math.PI / 2 + i * Math.PI * 2 / MOUTHS;
            BlockPos pos = BlockPos.containing(ground(Math.cos(a) * AROUND, Math.sin(a) * AROUND));
            mouths.add(pos);
            blocks.set(pos, furnace(state(p).goal().equals(TELL)));
            blocks.set(pos.above(), Blocks.DEEPSLATE_TILE_WALL.defaultBlockState());
        }
        int[] oven = CalderaPlans.OVEN;
        if (inside()) bring(spot(oven[0], oven[1], oven[2], 0, 0), spot(oven[0], oven[1], oven[2] - 2, 0, 0)); // de cara a la pared
        else bring(mid, spot(12, 1, 2, 0, -4));
    }

    /** ¿Sigue metido en su horno? */
    private boolean inside() { return town != null && !Towns.isBurning(level, CalderaPlans.FURNACES.length - 1); }

    private static BlockState furnace(boolean lit) { return Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlockStateProperties.LIT, lit); }

    private int parts() { return town != null ? Towns.parts(Calderas.Kind.DARK) : MOUTHS; }

    private int lit() { return town != null ? Towns.fixed(level, Calderas.Kind.DARK) : (int) Arrays.stream(until).filter(t -> t > age()).count(); }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, LIGHT, parts());
        if (town != null && lit() >= parts()) {
            progress(p, parts());
            done(p, "already", "done.2", "done.3");
        } else say(p, "ask#3");
    }

    // ── A puñetazos ───────────────────────────────────────────────────────────

    @Override
    protected void waiting(ServerPlayer p, MeetState s) { punch(p); }

    private void punch(ServerPlayer p) {
        NenMentor who = host();
        if (who == null || age() % PUNCH != 0 || p.distanceTo(who) > LOUD) return;
        who.triggerAnim("attack");
        Vec3 ahead = Vec3.directionFromRotation(0, who.yBodyRot), fist = who.position().add(0, 1.2, 0).add(ahead.scale(0.9));
        burst(ParticleTypes.FLAME, fist, 10, 0.15, 0.04);
        burst(ParticleTypes.LAVA, fist, 2, 0.1, 0);
        level.playSound(null, fist.x, fist.y, fist.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.35F, 0.7F);
    }

    @Override
    protected boolean watches() { return !inside(); }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (s.goal().equals(TELL)) {
            if (age() % 200 == 0) hint(p, "how.tell");
            return;
        }
        if (inside() || town == null) punch(p);
        for (int i = 0; i < mouths.size(); i++) if (until[i] > 0 && until[i] <= age()) { // se ha apagado antes de tener las tres
            until[i] = 0;
            blocks.set(mouths.get(i), furnace(false));
            sound(Vec3.atCenterOf(mouths.get(i)), SoundEvents.FIRE_EXTINGUISH, 0.8F);
            slip(p);
            hint(p, "out");
        } else if (until[i] > age() && age() % 10 == 0) burst(ParticleTypes.FLAME, Vec3.atCenterOf(mouths.get(i)).add(0, 0.2, 0), 2, 0.3, 0.01);
        if (age() % 10 != 0) return;
        progress(p, lit());
        if (s.have() >= s.need()) {
            aim(p, TELL, 1);
            hint(p, "lit");
        } else if (age() % 200 == 0) hint(p, town != null ? "how" : "how.field");
    }

    /** Una de las bocas de campo abierto. */
    @Override
    protected void touched(ServerPlayer p, BlockPos pos) {
        int i = mouths.indexOf(pos);
        MeetState s = state(p);
        if (i < 0 || !s.is(teacher) || !s.isAsked() || !s.goal().equals(LIGHT) || until[i] > age()) return;
        if (!isStrong(p)) {
            hint(p, "how.field");
            sound(Vec3.atCenterOf(pos), SoundEvents.ANVIL_HIT, 0.6F);
            return;
        }
        until[i] = age() + 20 * (NenConfig.COMMON.meetSears.get() + EASIER * s.tries());
        blocks.set(pos, furnace(true));
        sound(Vec3.atCenterOf(pos), SoundEvents.FIRECHARGE_USE, 0.8F);
        burst(ParticleTypes.FLAME, Vec3.atCenterOf(pos), 20, 0.4, 0.03);
    }

    @Override
    protected void again(ServerPlayer p, MeetState s) {
        if (!s.goal().equals(TELL)) {
            say(p, "again");
            return;
        }
        progress(p, 1);
        done(p, "done#3");
    }

    /** Para las pruebas: las bocas de campo abierto, y si arde cada una. */
    public List<BlockPos> mouths() { return List.copyOf(mouths); }
    public boolean burns(int which) { return until[which] > age(); }
}
