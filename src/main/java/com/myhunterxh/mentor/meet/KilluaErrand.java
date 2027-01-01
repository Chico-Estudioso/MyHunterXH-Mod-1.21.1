package com.myhunterxh.mentor.meet;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.worldgen.SitePiece;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.Vec3;

/**
 * Killua, en lo alto, con los pies colgando y una chocolatina en la mano. Hay que quitársela, y a su velocidad no se la quita nadie mientras mira: solo cuando da un
 * bocado y se queda mirando a lo lejos. Cada vez que se falla, se distrae un poco más.
 */
public final class KilluaErrand extends Errand {

    /** Entre bocado y bocado, en ticks; lo que se alarga cada fallo; el tope, y lo que espera quien ha fallado. */
    private static final int REST = 50, MORE = 6, MOST = 60, MISSED = 40;
    /** Lo que asoma del borde. */
    private static final double EDGE = 0.3;

    private final Vec3 out;
    private int next, until, locked;

    KilluaErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, perch(p, level, want), teacher); }

    /** Dónde se sienta y hacia dónde le cuelgan los pies. {@code build}: no hay ninguna torre, y se pone un mirador. */
    private record Perch(BlockPos seat, Direction side, boolean build) {}

    private KilluaErrand(ServerPlayer p, ServerLevel level, Perch perch, Teacher teacher) {
        super(p, level, perch.seat, teacher);
        if (perch.build) build(perch);
        else blocks.set(perch.seat, Blocks.AIR.defaultBlockState()); // el tramo de valla donde se ha sentado
        out = mid.add(Vec3.atLowerCornerOf(perch.side.getNormal()).scale(20));
        NenMentor killua = bring(mid.add(Vec3.atLowerCornerOf(perch.side.getNormal()).scale(EDGE)), out);
        killua.setPosture(AbstractNenNpc.Posture.SIT);
        hold(new ItemStack(Items.COOKIE));
        next = REST;
    }

    private static Perch perch(ServerPlayer p, ServerLevel level, BlockPos want) {
        SitePiece post = state(p).isClose() || Bounties.isPinned(p.getUUID()) ? null : Places.piece(level, want, Site.HUNTER_POST);
        if (post != null) {
            // La torre de vigía del Puesto: el lado de fuera (worldgen/site/AssociationPlans.hunterPost).
            BlockPos seat = post.at(9, 11, 5), beyond = post.at(9, 11, 6);
            return new Perch(seat, Direction.getNearest(beyond.getX() - seat.getX(), 0, beyond.getZ() - seat.getZ()), false);
        }
        BlockPos firm = firm(p, level, want);
        return new Perch(firm.above(3), Direction.EAST, true);
    }

    /** Un mirador de madera con su escalera. El asiento es el borde de un lado; se sube por el otro. */
    private void build(Perch perch) {
        Direction side = perch.side, wide = side.getClockWise();
        BlockPos top = at.below();
        for (int back = 0; back <= 2; back++) for (int across = -1; across <= 1; across++) {
            BlockPos pos = top.relative(side.getOpposite(), back).relative(wide, across);
            blocks.set(pos, Blocks.SPRUCE_PLANKS.defaultBlockState());
            if (back != 1 && across != 0) for (int down = 1; down <= 2; down++) blocks.set(pos.below(down), Blocks.SPRUCE_LOG.defaultBlockState());
        }
        for (int step = 0; step < 3; step++) {
            BlockPos pos = top.relative(side.getOpposite(), 3 + step).below(step);
            blocks.set(pos, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, side));
            for (int down = 1; down <= 2 - step; down++) blocks.set(pos.below(down), Blocks.SPRUCE_PLANKS.defaultBlockState());
        }
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "grab", 1);
        say(p, "ask#3");
        next = age() + REST;
    }

    /** Solo mira a quien se le acerca cuando no está con el bocado. */
    @Override
    protected boolean watches() { return !isOff(); }

    /** ¿Está mirando a otro lado? */
    public boolean isOff() { return until > 0; }

    @Override
    protected void waiting(ServerPlayer p, MeetState s) { if (age() % 40 == 0) bite(); }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (isOff()) {
            face(out);
            if (--until == 0) next = age() + REST + random.nextInt(REST);
        } else if (age() >= next) {
            until = Math.min(MOST, NenConfig.COMMON.meetBite.get() + MORE * s.tries());
            face(out);
            bite();
            hint(p, "off");
        } else if (age() % 20 == 0 && age() > locked) hint(p, "watching");
    }

    private void bite() {
        if (host() == null) return;
        host().triggerAnim("talk_right");
        sound(host().position(), SoundEvents.GENERIC_EAT, 1.2F);
    }

    /** Le echa mano. */
    @Override
    protected void again(ServerPlayer p, MeetState s) {
        if (age() < locked) return;
        if (isOff()) {
            hold(ItemStack.EMPTY);
            sound(mid, SoundEvents.ITEM_PICKUP, 1.4F);
            progress(p, 1);
            done(p, "done#2");
            return;
        }
        locked = age() + MISSED;
        next = Math.max(next, locked);
        fail(p);
        hint(p, "missed." + (1 + s.tries() % 3));
        sound(mid, SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F);
    }
}
