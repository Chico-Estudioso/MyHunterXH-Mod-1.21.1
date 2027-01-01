package com.myhunterxh.mentor.meet;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Gon, pescando: él tira del pez grande y tú no le sueltas. Agachado a su lado se aguanta; el pez da tirones y te separa. Soltarle solo cuesta un poco de lo que llevabas. */
public final class GonErrand extends Errand {

    /** Hasta dónde se busca una orilla. Si no hay ninguna, está en una poza. */
    private static final int SHORE = 32;
    /** A cuánto hay que estar para sujetarle. */
    public static final double GRIP = 2.6;
    /** Cada cuánto tira el pez, y con cuánta fuerza. */
    private static final int TUG = 55;
    private static final double PULL = 0.7;
    private static final double BIG = 2.6;

    private final Vec3 water;
    private int held;
    private @Nullable Salmon fish;

    GonErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, shore(p, level, want), teacher); }

    private GonErrand(ServerPlayer p, ServerLevel level, Shore shore, Teacher teacher) {
        super(p, level, shore.stand, teacher);
        if (shore.dig) dig(shore);
        water = Vec3.atBottomCenterOf(at.relative(shore.side, 3));
        held = state(p).have() * 20;
        NenMentor gon = bring(mid, water);
        hold(new ItemStack(Items.FISHING_ROD));
        gon.triggerAnim("cast");
    }

    /** Dónde se pone, hacia dónde cae el agua, y si hay que cavarla. */
    private record Shore(BlockPos stand, Direction side, boolean dig) {}

    private static Shore shore(ServerPlayer p, ServerLevel level, BlockPos want) {
        BlockPos firm = firm(p, level, want);
        if (!Bounties.isPinned(p.getUUID())) {
            for (BlockPos each : BlockPos.spiralAround(firm, SHORE, Direction.EAST, Direction.SOUTH)) {
                if (!level.isLoaded(each)) continue;
                BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, each);
                if (level.getFluidState(top.below()).isEmpty() && level.getBlockState(top.below()).isFaceSturdy(level, top.below(), Direction.UP)) {
                    for (Direction side : Direction.Plane.HORIZONTAL) if (isWater(level, top.relative(side)) && isWater(level, top.relative(side, 3))) return new Shore(top, side, false);
                }
            }
        }
        return new Shore(firm, Direction.from2DDataValue(firm.getX() + firm.getZ()), true);
    }

    private static boolean isWater(ServerLevel level, BlockPos over) { return level.isLoaded(over) && level.getFluidState(over.below()).is(FluidTags.WATER) && level.getBlockState(over).isAir(); }

    private void dig(Shore shore) {
        Direction across = shore.side.getClockWise();
        for (int out = 1; out <= 5; out++) for (int wide = -2; wide <= 2; wide++) {
            if (out % 4 == 1 && Math.abs(wide) == 2) continue; // sin esquinas
            BlockPos pos = at.relative(shore.side, out).relative(across, wide).below();
            blocks.set(pos.below(), Blocks.CLAY.defaultBlockState());
            blocks.set(pos, Blocks.WATER.defaultBlockState());
            blocks.set(pos.above(), Blocks.AIR.defaultBlockState());
        }
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "hold", NenConfig.COMMON.meetHold.get());
        say(p, "ask#3");
    }

    /** Mira al agua, menos cuando se le habla. */
    @Override
    protected boolean watches() { return StoryDialogue.isPlaying(player()); }

    @Override
    protected void waiting(ServerPlayer p, MeetState s) {
        face(water);
        if (age() % 60 == 0) splash(4);
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        face(water);
        if (isHolding(p)) {
            held++;
            if (age() % 20 == 0) hint(p, "holding", s.have(), s.need());
            if (held % TUG == 0) tug(p);
        } else {
            if (age() % 4 == 0) held = Math.max(0, held - 1);
            if (age() % 20 == 0) hint(p, held > 0 ? "slipping" : "how");
        }
        if (age() % 8 == 0) splash(2);
        progress(p, held / 20);
        if (s.have() >= s.need()) land(p);
    }

    boolean isHolding(ServerPlayer p) { return p.isShiftKeyDown() && p.position().closerThan(mid, GRIP); }

    /** El pez tira, y a quien le sujeta lo manda un par de pasos a un lado: hay que volver. */
    private void tug(ServerPlayer p) {
        Vec3 out = water.subtract(mid).normalize(), side = new Vec3(-out.z, 0, out.x).scale(random.nextBoolean() ? 1 : -1);
        p.push(side.x * PULL, 0.08, side.z * PULL);
        p.hurtMarked = true;
        if (host() != null) host().triggerAnim("stagger");
        splash(24);
        sound(water, SoundEvents.FISHING_BOBBER_SPLASH, 0.7F);
    }

    private void splash(int many) { burst(ParticleTypes.SPLASH, water, many, 0.5, 0.1); }

    /** Sale, y es enorme. */
    private void land(ServerPlayer p) {
        splash(60);
        sound(water, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0.8F);
        fish = EntityType.SALMON.create(level);
        if (fish != null) {
            Vec3 by = mid.add(water.subtract(mid).normalize().yRot((float) Math.PI / 2).scale(1.6));
            fish.moveTo(by.x, by.y, by.z, random.nextFloat() * 360, 0);
            var size = fish.getAttribute(Attributes.SCALE);
            if (size != null) size.setBaseValue(BIG);
            fish.setNoAi(true);
            fish.setInvulnerable(true);
            fish.setPersistenceRequired();
            level.addFreshEntity(fish);
        }
        if (host() != null) host().triggerAnim("greet");
        done(p, "done#2");
    }

    @Override
    public void clean() {
        if (fish != null) fish.discard();
        super.clean();
    }
}
