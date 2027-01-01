package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Illumi, una noche, detrás de quien le debe dinero. Se lo recuerda y se va. No hace nada más, que ya es bastante. */
public final class Reminder extends Meeting {

    /** Lo que tarda en hablar, y lo que se queda si nadie le contesta. */
    private static final int SPEAKS = 30, GIVES_UP = 400;

    private boolean over;

    Reminder(ServerPlayer p, ServerLevel level, BlockPos at) {
        super(p, level, at, Teacher.ILLUMI);
        bring(Vec3.atBottomCenterOf(at), p.position());
        sound(mid, SoundEvents.AMETHYST_BLOCK_CHIME, 0.5F);
    }

    @Override
    protected boolean lasts(INenCapability cap) { return !over && cap.meet().debt() > 0; }

    @Override
    protected void tick(ServerPlayer p) {
        if (age() == SPEAKS) say(p, this::offer, "reminds");
        else if (age() > GIVES_UP && StoryChoices.openTicket(p) == 0) over = true;
    }

    @Override
    protected boolean asked(ServerPlayer p) {
        offer(p);
        return true;
    }

    private void offer(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        int debt = cap.meet().debt();
        if (over || debt == 0) return;
        List<StoryChoices.Option> options = new ArrayList<>();
        if (cap.getJenny() >= debt) options.add(new StoryChoices.Option("pay", tr("pay", IllumiErrand.money(debt)), Component.empty()));
        options.add(new StoryChoices.Option("later", tr("later"), Component.empty()));
        StoryChoices.ask(p, teacher.id, teacher.display(), tr("debt", IllumiErrand.money(debt)), options, (who, id) -> {
            over = true;
            if (!id.equals("pay") || !Bonds.pay(who, NenCapabilityProvider.get(who), teacher)) say(who, "waits");
        }, null);
    }

    /** No se queda a charlar. */
    @Override
    public boolean fades() {
        clean();
        return false;
    }
}
