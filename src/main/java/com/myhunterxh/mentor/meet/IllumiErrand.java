package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Illumi no está donde te han dicho: está detrás de ti. Es el único que cobra. A quien no le llega, le enseña igual y se lo apunta, y hasta que pague se lo recuerda
 * de noche ({@link Reminder}).
 */
public final class IllumiErrand extends Errand {

    /** A cuánto hay que acercarse al sitio, y lo que tarda en estar detrás. */
    private static final double NEAR = 10;
    private static final int WAITS = 50;
    /** Si se le deja atrás, vuelve a estar detrás. */
    private static final double LOST = 14;

    private int near;

    IllumiErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { super(p, level, firm(p, level, want), teacher); }

    /** Cuando ya ha aparecido, no hay sitio del que alejarse. */
    @Override
    public BlockPos center() { return host() != null ? host().blockPosition() : at; }

    @Override
    protected void waiting(ServerPlayer p, MeetState s) {
        if (!p.position().closerThan(mid.with(Direction.Axis.Y, p.getY()), NEAR)) return;
        if (++near == WAITS / 2) hint(p, "nobody");
        if (near >= WAITS && !StoryDialogue.isPlaying(p) && appear(p)) greet(p); // habla él primero
    }

    private boolean appear(ServerPlayer p) {
        BlockPos back = Meetings.behind(p);
        if (back == null) return false;
        sound(Vec3.atCenterOf(back), SoundEvents.AMETHYST_BLOCK_CHIME, 0.5F);
        if (host() == null) bring(Vec3.atBottomCenterOf(back), p.position());
        else host().teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5);
        face(p.position());
        return true;
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "pay", 1);
        say(p, this::offer, "ask#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (age() % 20 != 0 || host() != null && host().distanceTo(p) < LOST) return;
        if (appear(p)) s.moveTo(p.blockPosition());
    }

    @Override
    protected void again(ServerPlayer p, MeetState s) { offer(p); }

    private void offer(ServerPlayer p) {
        if (!state(p).is(teacher) || !state(p).isAsked()) return;
        INenCapability cap = NenCapabilityProvider.get(p);
        List<StoryChoices.Option> options = new ArrayList<>();
        if (cap.getJenny() >= Bonds.price()) options.add(new StoryChoices.Option("pay", tr("pay", money(Bonds.price())), Component.empty()));
        options.add(new StoryChoices.Option("owe", tr("owe"), tr("owe.detail")));
        StoryChoices.ask(p, teacher.id, teacher.display(), tr("offer", money(Bonds.price())), options, this::answered, null);
    }

    private void answered(ServerPlayer p, String id) {
        INenCapability cap = NenCapabilityProvider.get(p);
        MeetState s = cap.meet();
        if (!s.is(teacher) || !s.isAsked()) return;
        boolean pays = id.equals("pay") && cap.getJenny() >= Bonds.price();
        if (pays) cap.addJenny(-Bonds.price());
        else {
            s.owe(Bonds.price());
            s.remind(Bonds.today(p)); // esta noche ya se han visto
        }
        progress(p, 1);
        done(p, pays ? "done.paid" : "done.owed#2");
    }

    static String money(int jenny) { return String.format("%,d", jenny); }
}
