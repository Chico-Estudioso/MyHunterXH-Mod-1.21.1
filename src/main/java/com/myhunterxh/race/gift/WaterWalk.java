package com.myhunterxh.race.gift;

import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.form.Forms;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * La gente del agua anda por encima del agua, y al agacharse se hunde. El agua les hace de suelo solo a ellos, y solo a quien ya está encima: quien
 * nada no se da con nada. Vale igual en el servidor y en su pantalla, porque la raza la saben los dos.
 */
public final class WaterWalk {

    /** Un pelo por encima del agua: pisándola no se cuenta como estar dentro. */
    private static final double SKIN = 0.012;
    /** Lo que sube el agua que corre de un bloque al siguiente: quien ya va por encima lo sube andando. */
    private static final double STEP = 0.13;
    /** Un bloque de agua entero, en octavos. */
    private static final int FULL = 8;
    private static final VoxelShape[] TOPS = new VoxelShape[FULL + 1];
    static {
        for (int i = 1; i < TOPS.length; i++) TOPS[i] = Shapes.box(0, 0, 0, 1, i / 9.0 + SKIN, 1);
    }

    private WaterWalk() {}

    /** ¿El agua le hace de suelo? Ni agachado, ni volando, ni con otra forma. */
    public static boolean walks(Player p) {
        return !p.isShiftKeyDown() && !p.isSpectator() && !p.isFallFlying() && !p.getAbilities().flying && Races.of(p) == Race.AGUA && !Forms.isWorn(p);
    }

    /** El suelo que le hace esa agua, o null si ahí no lo hay. */
    public static @Nullable VoxelShape floor(Player p, FluidState fluid, BlockGetter level, BlockPos pos) {
        if (!fluid.is(FluidTags.WATER) || !walks(p) || level.getFluidState(pos.above()).is(FluidTags.WATER)) return null;
        VoxelShape top = TOPS[Mth.clamp(fluid.getAmount(), 1, FULL)];
        return p.getY() > pos.getY() + top.max(Direction.Axis.Y) - 1.0E-5 - (p.onGround() ? STEP : 0) ? top : null;
    }

    /** ¿Está ahora mismo de pie encima del agua? */
    public static boolean isOn(Player p) {
        if (!walks(p) || p.isInWater()) return false;
        BlockPos under = BlockPos.containing(p.getX(), p.getY() - 0.1, p.getZ());
        Level level = p.level();
        return level.getFluidState(under).is(FluidTags.WATER) && level.getBlockState(under).getCollisionShape(level, under).isEmpty();
    }

    /** Las salpicaduras de andar por encima. */
    public static void tick(ServerPlayer p, RaceState s) {
        if (p.tickCount % 5 != 0 || !p.onGround() || !s.isMoving() || !isOn(p)) return;
        p.serverLevel().sendParticles(ParticleTypes.SPLASH, p.getX(), p.getY() + 0.05, p.getZ(), 4, 0.15, 0, 0.15, 0);
        if (p.tickCount % 10 == 0) p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_SWIM, SoundSource.PLAYERS, 0.12F, 1.5F);
    }
}
