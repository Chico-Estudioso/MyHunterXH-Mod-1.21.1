package com.myhunterxh.plot.nombre;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Siete nombres y siete fuegos, con media ciudad detrás. En cada uno se quema un nombre, y alguien, lejos, vuelve a tener cara. Si te cogen, te soltan: se les ha olvidado a quién buscaban. */
public final class SevenFires extends Scene {

    /** Los que ya han ardido. */
    public static final String BURNT = "burnt";
    public static final int NAMES = 7;
    private static final int CROWD = 4, FAR_AWAY = 24, HELD = 50;
    private static final double RING = 13, LIGHTS = 1.9, GRABS = 1.3, SPEED = 0.95, WAKES = 18;

    /** Los fuegos apagados, y los que corren detrás. */
    private final List<BlockPos> fires = new ArrayList<>();
    private final List<CastEntity> crowd = new ArrayList<>();
    private final int[] held = new int[CROWD];
    private int age;
    private boolean awake;

    SevenFires(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.NOMBRE, level, ElNombre.FIRES);
        for (int i = 0; i < NAMES; i++) {
            double a = Math.PI * 2 * i / NAMES + 0.3, far = i % 2 == 0 ? RING : RING * 0.6;
            BlockPos pos = BlockPos.containing(ground(Math.cos(a) * far, Math.sin(a) * far));
            blocks.set(pos, fire(i < s.note(BURNT)));
            if (i >= s.note(BURNT)) fires.add(pos);
        }
        Vec3 off = mid.subtract(p.position()).multiply(1, 0, 1), back = off.lengthSqr() < 0.5 ? new Vec3(0, 0, 1) : off.normalize();
        for (int i = 0; i < CROWD; i++) {
            CastEntity who = place(i == 0 ? Cast.CAPO : i == 1 ? Cast.FUNCIONARIO : Cast.GUARDIA, ground(back.x * FAR_AWAY + (i - 1.5) * 2 * -back.z, back.z * FAR_AWAY + (i - 1.5) * 2 * back.x), p.position());
            who.alone();
            who.setNoAi(false);
            crowd.add(who);
        }
    }

    private static BlockState fire(boolean lit) { return Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, lit); }

    @Override public String phase() { return awake ? "run" : "wait"; }
    @Override protected boolean isQuiet() { return !isLeaving(); }

    public @Nullable Vec3 next(Vec3 from) { return fires.stream().map(Vec3::atBottomCenterOf).min(Comparator.comparingDouble(f -> f.distanceToSqr(from))).orElse(null); }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        age++;
        if (!awake) {
            if (p.position().subtract(mid).horizontalDistance() > WAKES || StoryDialogue.isPlaying(p)) return;
            awake = true;
            sound(p.position(), SoundEvents.BELL_BLOCK, 0.9F);
            ElNombre.hint(p, "5.run");
        }
        chase(p);
        if (age % 10 == 0) for (BlockPos f : fires) level.sendParticles(p, ParticleTypes.SMALL_FLAME, true, f.getX() + 0.5, f.getY() + 0.7, f.getZ() + 0.5, 2, 0.15, 0.1, 0.15, 0.005);
        for (BlockPos f : List.copyOf(fires)) if (p.position().closerThan(Vec3.atBottomCenterOf(f), LIGHTS)) burn(p, s, f);
    }

    /** Arde el siguiente nombre de la lista, sea cual sea el fuego. El último es el de ella. */
    private void burn(ServerPlayer p, PlotState s, BlockPos at) {
        int burnt = s.note(BURNT) + 1;
        fires.remove(at);
        s.note(BURNT, burnt);
        blocks.set(at, fire(true));
        Vec3 c = Vec3.atCenterOf(at);
        burst(ParticleTypes.FLAME, c, 24, 0.3, 0.06);
        sound(c, SoundEvents.FIRECHARGE_USE, 0.8F + burnt * 0.07F);
        if (burnt < NAMES) {
            ElNombre.hint(p, "5.name." + burnt);
            return;
        }
        crowd.forEach(w -> {
            w.getNavigation().stop();
            w.triggerAnim("greet");
        });
        ElNombre.end(p, false);
    }

    /** Corren todo lo que pueden, que no es mucho. */
    private void chase(ServerPlayer p) {
        for (int i = 0; i < crowd.size(); i++) {
            CastEntity who = crowd.get(i);
            if (held[i] > 0) {
                held[i]--;
                continue;
            }
            if (age % 10 == i) who.getNavigation().moveTo(p, SPEED);
            if (who.distanceTo(p) > GRABS || p.isCreative()) continue;
            held[i] = HELD;
            who.getNavigation().stop();
            who.face(p.position());
            who.triggerAnim("talk_left");
            burst(ParticleTypes.POOF, who.position().add(0, 1, 0), 6, 0.3, 0.02);
            ElNombre.hint(p, "5.grab." + (1 + random.nextInt(3)));
        }
    }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) { ElNombre.hint(p, "5.grab." + (1 + random.nextInt(3))); }
}
