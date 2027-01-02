package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Komonrra, en su casa de baños. No ve, y sabe cómo está cualquiera antes de que hable. Hay que llevarle a tres personas cansadas de las cinco que hay por allí. Todas dirán que están
 * bien: a las cansadas se les doblan las rodillas. Van detrás de ti, a su paso, y si las dejas atrás se paran.
 */
public final class KomonrraErrand extends HomeErrand {

    private static final List<Cast> FACES = List.of(Cast.TOMASA, Cast.GENARO, Cast.CELIA, Cast.BARTOLO, Cast.PURA);
    private static final int TALKING = 0x9FB4C8;
    /** A cuántos bloques de la casa andan, en el plano; en campo abierto, {@link #OUT} alrededor. */
    private static final int[][] AROUND = {{-14, -14}, {14, -14}, {-16, 0}, {16, 0}, {2, -18}};
    private static final double OUT = 15;
    /** A cuánto se paran si las dejas atrás, lo cerca que van, desde dónde las nota Komonrra y lo que andan. */
    private static final double LOST = 11, NEAR = 2.5, HERE = 4.6, SPEED = 0.85;
    /** Cada cuántos ticks flojea quien está cansado, y cuánto le dura. */
    private static final int TIRED = 90, WEAK = 34;
    /** Los ticks sin encontrar por dónde seguir que se aguantan. */
    private static final int STUCK = 60;

    private final CastEntity[] folk = new CastEntity[FACES.size()];
    private final Set<Integer> behind = new HashSet<>();
    private final int[] stuck = new int[FACES.size()];

    KomonrraErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.house(p, level, want, teacher)); }

    private KomonrraErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece baths) {
        super(p, level, want, teacher, baths, 4, 1, 3);
        bring(mid, spot(0, 1, 3, 0, -4));
        MeetState s = state(p);
        for (int i = 0; i < folk.length; i++) {
            if (s.has(i) && !isTired(s, i)) continue; // ya se marchó
            Vec3 pos = home(i);
            folk[i] = place(FACES.get(i), pos, pos.add(pos.subtract(mid)));
            folk[i].setCustomName(tr("someone"));
            if (s.has(i)) sit(s, i);
        }
    }

    private Vec3 home(int i) {
        if (house != null) return Vec3.atBottomCenterOf(Happening.settle(level, house.at(AROUND[i][0], 1, AROUND[i][1])));
        double a = i * Math.PI * 2 / folk.length + 0.5;
        return Vec3.atBottomCenterOf(Happening.settle(level, at.offset((int) Math.round(Math.cos(a) * OUT), 0, (int) Math.round(Math.sin(a) * OUT))));
    }

    /** ¿Es de quienes necesitan un masaje? Sale del número de la partida. */
    public static boolean isTired(MeetState s, int which) {
        List<Integer> all = new ArrayList<>(List.of(0, 1, 2, 3, 4));
        Collections.shuffle(all, new java.util.Random(s.seed()));
        return all.indexOf(which) < NenConfig.COMMON.meetTired.get();
    }

    /** En una camilla, o en el suelo a su lado. */
    private void sit(MeetState s, int i) {
        int seat = 0;
        for (int k = 0; k < i; k++) if (s.has(k) && isTired(s, k)) seat++;
        Vec3 to = switch (seat) {
            case 0 -> spot(6, 2, 1, 1.6, -1.8);
            case 1 -> spot(6, 2, 5, 1.6, 1.8);
            default -> spot(7, 1, 3, 2.4, 0);
        };
        folk[i].getNavigation().stop();
        folk[i].setNoAi(true);
        folk[i].teleportTo(to.x, to.y, to.z);
        folk[i].setPosture(AbstractNenNpc.Posture.SIT);
        folk[i].face(mid);
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "tired", NenConfig.COMMON.meetTired.get());
        say(p, "ask#3");
    }

    // ── Por el camino ─────────────────────────────────────────────────────────

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        for (int i = 0; i < folk.length; i++) {
            CastEntity who = folk[i];
            if (who == null || s.has(i)) continue;
            if (isTired(s, i)) flag(who, i);
            if (!behind.contains(i)) continue;
            if (who.position().distanceTo(mid) < HERE) {
                arrive(p, s, i);
                return;
            }
            follow(p, s, i);
        }
        if (age() % 120 == 0 && behind.isEmpty()) hint(p, "how");
    }

    /** Se le doblan las rodillas un momento, y suda. */
    private void flag(CastEntity who, int i) {
        int now = (age() + i * 23) % TIRED;
        if (now == 0) who.setPosture(AbstractNenNpc.Posture.KNEEL);
        if (now < WEAK && now % 6 == 0) burst(ParticleTypes.SPLASH, who.position().add(0, 1.7, 0), 3, 0.2, 0);
        if (now == WEAK) who.setPosture(AbstractNenNpc.Posture.NONE);
    }

    private void follow(ServerPlayer p, MeetState s, int i) {
        CastEntity who = folk[i];
        double far = who.distanceTo(p);
        if (far > LOST + 2 * s.tries()) {
            stay(i);
            slip(p);
            hint(p, "behind");
            return;
        }
        if (far < NEAR) {
            who.getNavigation().stop();
            stuck[i] = 0;
            return;
        }
        if (age() % 10 == 0) who.getNavigation().moveTo(p, SPEED);
        stuck[i] = who.getNavigation().isDone() ? stuck[i] + 1 : 0;
        BlockPos back = stuck[i] < STUCK ? null : Meetings.behind(p);
        if (back == null) return; // no encuentra por dónde: se coloca detrás de ti
        who.teleportTo(back.getX() + 0.5, back.getY(), back.getZ() + 0.5);
        stuck[i] = 0;
    }

    private void stay(int i) {
        behind.remove(i);
        folk[i].getNavigation().stop();
        folk[i].setNoAi(true);
    }

    private void arrive(ServerPlayer p, MeetState s, int i) {
        boolean tired = isTired(s, i);
        behind.remove(i);
        if (!tired) {
            slip(p);
            s.mark(i);
            remove(folk[i]);
            folk[i] = null;
            say(p, "wrong");
            return;
        }
        s.mark(i);
        sit(s, i);
        sound(folk[i].position(), SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 1.4F);
        progress(p, s.have() + 1);
        if (s.have() >= s.need()) done(p, "done#3");
        else say(p, "here." + s.have());
    }

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) {
        MeetState s = state(p);
        int i = Arrays.asList(folk).indexOf(who);
        if (i < 0) return;
        boolean asked = s.isAsked();
        String what = s.has(i) ? "folk.seated" : !asked ? "folk.idle" : behind.contains(i) ? "folk.stays" : isTired(s, i) ? "folk.tired." + i : "folk.fine." + i % 2;
        who.face(p.position());
        Speech.remark(p, new Speaker(tr("someone").getString(), TALKING, who.actor(), Speaker.Kind.PERSON, false), tr("says", tr("someone"), tr(what)));
        if (!asked || s.has(i)) return;
        if (behind.contains(i)) {
            stay(i);
            return;
        }
        behind.add(i);
        who.setPosture(AbstractNenNpc.Posture.NONE);
        who.setNoAi(false);
    }

    /** Para las pruebas: quién es cada cual, por su sitio, o null si ya no está. */
    public @Nullable CastEntity folk(int which) { return folk[which]; }
    public boolean follows(int which) { return behind.contains(which); }
}
