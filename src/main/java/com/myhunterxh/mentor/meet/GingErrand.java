package com.myhunterxh.mentor.meet;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Ging no está en su torre: hay una nota. Cada una dice hacia dónde queda la siguiente, y la tercera, que ya puedes volver: ha bajado en cuanto te has ido. Falta ganarle un duelo.
 * Cada parada es un encuentro aparte, que se monta al llegar; por cuál va lo dice {@link MeetState}.
 */
public final class GingErrand extends Errand {

    public static final int NOTES = 3;
    private static final String READ = "notes", FIND = "find", DUEL = "duel";
    /** De una nota a otra, cuando se prueba todo a unos pasos. */
    private static final double CLOSE = 22;
    /** Por cuántos lados puede quedar la siguiente. */
    private static final int WAYS = 16;

    /** Hasta dónde se le echa de menos en su torre. */
    private static final double AROUND = 72;

    private final int stage;
    private final boolean empty;
    /** El atril con la nota, o null cuando ya está él. */
    private final @Nullable BlockPos note;
    private Vec3 seat = Vec3.ZERO, fire = Vec3.ZERO;

    GingErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, stage(state(p)) % NOTES == 0 ? Places.house(p, level, want, teacher) : null); }

    private GingErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece tower) {
        // El campamento que hay al pie de su torre (worldgen/site/MentorPlans.windTower) o, si no es ahí, otro igual.
        super(p, level, tower != null ? tower.at(5, 1, -9) : firm(p, level, want), teacher);
        stage = stage(state(p));
        empty = tower != null && stage == 0;
        if (state(p).home() == null) state(p).settle(want);
        if (tower == null) camp();
        fire = mid;
        seat = tower != null ? Vec3.atBottomCenterOf(tower.at(5, 2, -11)) : mid.add(0, 1, -2);
        note = stage == NOTES ? null : tower != null ? tower.at(3, 1, -9) : at.west(2);
        if (note != null) blocks.set(note, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, Direction.SOUTH).setValue(LecternBlock.HAS_BOOK, true));
        else {
            bring(seat, fire);
            sit();
        }
    }

    /** Una hoguera con mucho humo, que se ve de lejos, y un tronco. */
    private void camp() {
        blocks.set(at.below(), Blocks.HAY_BLOCK.defaultBlockState());
        blocks.set(at, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.SIGNAL_FIRE, true));
        for (int x = -1; x <= 1; x++) blocks.set(at.offset(x, 0, -2), Blocks.STRIPPED_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
    }

    /** Las notas que ha leído; con las tres, ya es a él a quien se busca. */
    private static int stage(MeetState s) { return s.goal().equals(FIND) || s.goal().equals(DUEL) ? NOTES : s.have(); }

    /** Leída la nota, esta parada ya ha pasado. */
    @Override
    protected boolean lasts(INenCapability cap) { return super.lasts(cap) && stage(cap.meet()) == stage; }

    /** Mientras se siga cerca de su torre, arriba no hay nadie. */
    @Override
    public boolean fades() {
        ServerPlayer p = player();
        return empty && p != null && p.level() == level && p.position().closerThan(mid, AROUND) || super.fades();
    }

    // ── Las notas ─────────────────────────────────────────────────────────────

    @Override
    protected void ask(ServerPlayer p, MeetState s) { aim(p, READ, NOTES); }

    @Override
    protected void touched(ServerPlayer p, BlockPos pos) {
        MeetState s = state(p);
        if (!pos.equals(note) || !s.is(teacher) || stage(s) != stage) return;
        if (!s.isAsked() && !begin(p)) {
            p.displayClientMessage(Bonds.refusal(p, NenCapabilityProvider.get(p), teacher), true);
            return;
        }
        boolean last = stage == NOTES - 1;
        BlockPos to = last ? s.home() : next(p, s);
        s.moveTo(to);
        if (last) aim(p, FIND, 1);
        else progress(p, stage + 1);
        sound(Vec3.atCenterOf(pos), SoundEvents.BOOK_PAGE_TURN, 1);
        say(p, last ? "note.last" : "note." + stage);
        if (!last) p.sendSystemMessage(tr("way", HappeningKind.tr("wind." + Happenings.wind(at, to)), Math.round(Math.sqrt(at.atY(0).distSqr(to.atY(0))))));
    }

    /** Dónde está la siguiente: en tierra, siempre en el mismo sitio y nunca de vuelta en la primera, que con la torre ahí acabaría encima de ella. */
    private BlockPos next(ServerPlayer p, MeetState s) {
        boolean near = s.isClose() || Bounties.isPinned(p.getUUID());
        double far = near ? CLOSE : NenConfig.COMMON.meetNotes.get();
        int first = (int) Math.floorMod(s.seed() >>> stage * 8, (long) WAYS);
        BlockPos out = null, home = s.home();
        for (int i = 0; i < WAYS; i++) {
            double a = (first + i) * Math.PI * 2 / WAYS;
            BlockPos to = at.offset((int) Math.round(Math.cos(a) * far), 0, (int) Math.round(Math.sin(a) * far));
            if (home != null && Math.hypot(to.getX() - home.getX(), to.getZ() - home.getZ()) < far / 2) continue;
            if (out == null) out = to;
            if (near || Happenings.isFree(level, to)) return to;
        }
        return out; // en una isla, donde sea
    }

    public @Nullable BlockPos note() { return note; }

    @Override
    protected void waiting(ServerPlayer p, MeetState s) { if (age() % 100 == 20) hint(p, "empty"); }

    // ── El duelo ──────────────────────────────────────────────────────────────

    private void sit() {
        NenMentor who = host();
        if (who == null) return;
        who.setNoAi(true);
        who.teleportTo(seat.x, seat.y, seat.z);
        who.setPosture(AbstractNenNpc.Posture.SIT);
        face(fire);
    }

    @Override
    protected void again(ServerPlayer p, MeetState s) {
        NenMentor who = host();
        if (who == null || who.isBusy()) return;
        if (s.goal().equals(FIND)) {
            aim(p, DUEL, 1);
            say(p, "found#3");
            return;
        }
        who.setPosture(AbstractNenNpc.Posture.NONE);
        who.setNoAi(false);
        if (!who.startDuel(p)) sit(); // ya dice él por qué no
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        NenMentor who = host();
        if (who != null && !who.isNoAi() && !who.isBusy()) sit(); // ha perdido, o lo ha dejado: cuando quiera, otra vez
    }

    @Override
    protected boolean won(ServerPlayer p) {
        MeetState s = state(p);
        if (!s.is(teacher) || !s.isAsked() || !s.goal().equals(DUEL)) return false;
        progress(p, 1);
        done(p, "done#2");
        return true;
    }
}
