package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Kalluto, en su templete de papel. Da un muñeco que hay que llevar encima un día entero sin que se moje. El día pasa esté quien juega donde esté, también durmiendo, y no se pierde por
 * irse a ver a otra persona. Si se deshace o se queda por ahí, llega otro volando.
 */
public final class KallutoErrand extends HomeErrand {

    private static final String CARRY = "carry", BACK = "back";
    /** Los segundos que quita cada vez que se moja, y los que hay que llevarlo como poco. */
    private static final int SHORTER = 200, LEAST = 600;
    /** Los segundos que aguanta mojándose, y los que tarda en llegar otro. */
    private static final int SOAK = 6, ANOTHER = 20;
    /** Lo más que cuenta de una vez: lo que se pasa durmiendo. */
    private static final int ASLEEP = 600;
    private static final int PAPER = 0xF4F1E6;

    KallutoErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private KallutoErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece shrine) {
        super(p, level, want, teacher, shrine, 0, 2, 1);
        bring(mid, spot(0, 2, -8, 0, -8));
    }

    /** Los segundos que hay que llevarlo. Cada vez que se moja, menos. */
    public static int wanted(MeetState s) { return Math.max(Math.min(LEAST, NenConfig.COMMON.meetDoll.get()), NenConfig.COMMON.meetDoll.get() - SHORTER * s.soaked()); }

    private static boolean isDoll(ItemStack stack) { return stack.is(ModItems.PAPER_DOLL.get()); }

    private static boolean isReady(MeetState s) { return s.doll() >= wanted(s); }

    private static int minutes(int seconds) { return (seconds + 59) / 60; }

    // ── Con Kalluto delante ───────────────────────────────────────────────────

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        s.carry(0);
        aim(p, CARRY, minutes(wanted(s)));
        say(p, who -> give(who, "given"), "ask#3");
    }

    /** Se fue a ver a otra persona con el muñeco encima: se sigue por donde iba. */
    @Override
    protected void waiting(ServerPlayer p, MeetState s) {
        if (s.doll() < 0) return;
        s.step(MeetState.Step.ASKED);
        Meetings.arrived(p, teacher);
        tell(p, s);
    }

    @Override
    protected void again(ServerPlayer p, MeetState s) {
        if (!isReady(s)) {
            if (Pouch.count(p, KallutoErrand::isDoll) == 0) give(p, "given");
            say(p, "again");
            return;
        }
        Pouch.spend(p, KallutoErrand::isDoll, Integer.MAX_VALUE);
        s.unload();
        Meetings.arrived(p, teacher);
        progress(p, 1);
        burst(Dust.of(PAPER, 0.9F), mid.add(0, 1.2, 0), 30, 0.5, 0.05);
        done(p, "done#3");
    }

    @Override
    protected void work(ServerPlayer p, MeetState s) { if (age() % 30 == 0) burst(Dust.of(PAPER, 0.7F), mid.add(0, 1.4, 0), 2, 1.6, 0); }

    // ── Con el muñeco encima, en cualquier sitio ──────────────────────────────

    /** Una vez por segundo, aunque esté en mitad de una pelea o en otro mundo. */
    static void second(ServerPlayer p, INenCapability cap) {
        MeetState s = cap.meet();
        if (s.doll() < 0 || isReady(s) || !p.isAlive()) return;
        if (!Meetings.canGo(cap, Teacher.KALLUTO)) { // ya le ha enseñado de otra manera
            s.unload();
            return;
        }
        long now = p.level().getDayTime(), passed = s.clock < 0 ? 0 : (now - s.clock) / 20;
        s.clock = now;
        boolean wet = p.isInWaterRainOrBubble();
        if (Pouch.count(p, KallutoErrand::isDoll) == 0) {
            if (++s.adrift == 1) tell(p, "gone", 0.7F);
            if (s.adrift < ANOTHER || wet) return;
            s.adrift = 0;
            give(p, "another");
        } else if (wet) {
            if (++s.adrift == 1) tell(p, "wet", 0.5F);
            if (s.adrift < SOAK) return;
            s.adrift = 0;
            Pouch.spend(p, KallutoErrand::isDoll, Integer.MAX_VALUE);
            s.soak();
            if (s.is(Teacher.KALLUTO) && s.isAsked()) s.fail();
            tell(p, "soaked", 0.4F);
            tell(p, s);
        } else {
            s.adrift = 0;
            int had = s.doll() * 4 / wanted(s);
            s.carry(s.doll() + Math.clamp(passed, 1, ASLEEP));
            int have = s.doll() * 4 / wanted(s);
            if (isReady(s)) tell(p, "full", 1.4F);
            else if (have > had) tell(p, "ear." + have, 1.1F);
            tell(p, s);
        }
    }

    /** Lo que toca y lo que lleva, si es a Kalluto a quien va a ver. */
    private static void tell(ServerPlayer p, MeetState s) {
        if (!s.is(Teacher.KALLUTO) || !s.isAsked()) return;
        boolean back = isReady(s);
        int need = back ? 1 : minutes(wanted(s)), have = back ? 0 : Math.min(need - 1, s.doll() / 60);
        if (s.goal().equals(back ? BACK : CARRY) && s.need() == need && s.have() == have) return;
        if (back && s.spot() != null) Meetings.point(p, Teacher.KALLUTO, s.spot());
        s.aim(back ? BACK : CARRY, need);
        s.setHave(have);
        NenCapabilityProvider.sync(p);
    }

    private static void tell(ServerPlayer p, String key, float pitch) {
        p.sendSystemMessage(Meetings.tr("kalluto." + key));
        p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, pitch);
    }

    private static void give(ServerPlayer p, String key) {
        Pouch.give(p, new ItemStack(ModItems.PAPER_DOLL.get()));
        tell(p, key, 1.2F);
    }
}
