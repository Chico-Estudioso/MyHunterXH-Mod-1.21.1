package com.myhunterxh.mentor.meet;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.worldgen.Calderas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
/**
 * Ronoban barre, y las virutas de hierro van detrás de quien pasa. Unas cuantas se han ido con otra persona: hay que cogerlas de una en una, andando. Si te ven correr se asustan y se
 * ponen delante de ella. Las que coges se vienen detrás de ti, y así se las llevas.
 */
public final class RonobanErrand extends TownErrand {

    private static final int TALKING = 0x9FB4C8;
    /** Por dónde pasea la otra persona: en el plano, la plaza de delante de la fábrica; en campo abierto, un cuadrado. */
    private static final int[][] ROUND = {{-6, 24}, {14, 24}, {14, 28}, {-6, 28}};
    private static final double SIDE = 7, SPEED = 0.55;
    /** A cuánto se cogen, desde dónde te oyen correr, y lo que es correr, en bloques por tick. */
    private static final double GRAB = 1.3, HEAR = 5, RUNNING = 0.25;
    /** Los ticks que les dura el susto, y los que tienen que pasar hasta el siguiente. */
    private static final int SCARED = 70, AGAIN = 100;
    /** Entre una viruta y la siguiente, en pasos de los que se guardan. */
    private static final int APART = 2;
    private static final double STEP = 0.4;

    private final CastEntity other;
    private final List<Vec3> round = new ArrayList<>();
    private final ItemEntity[] scraps;
    /** Por dónde han pasado quien pasea y quien juega, de lo último a lo primero. */
    private final List<Vec3> trail = new ArrayList<>(), mine = new ArrayList<>();
    private Vec3 was = Vec3.ZERO;
    private int leg, scared, rest;

    RonobanErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher) { this(p, level, want, teacher, Places.town(p, level, want, teacher)); }

    private RonobanErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable Calderas.Spot town) {
        super(p, level, want, teacher, town, -3, 1, 18);
        bring(mid, spot(-3, 1, 22, 0, -4));
        hold(new ItemStack(Items.BRUSH)); // lo más parecido a una escoba
        for (int i = 0; i < ROUND.length; i++) round.add(spot(ROUND[i][0], 1, ROUND[i][1], i == 1 || i == 2 ? SIDE : -SIDE, i < 2 ? 4 : 4 + SIDE));
        other = place(Cast.GENARO, round.getFirst(), round.get(1));
        other.setCustomName(tr("someone"));
        other.setNoAi(false);
        scraps = new ItemEntity[NenConfig.COMMON.meetScraps.get()];
        for (int i = 0; i < scraps.length; i++) {
            scraps[i] = new ItemEntity(level, other.getX(), other.getY() + 0.2, other.getZ(), new ItemStack(Items.IRON_NUGGET), 0, 0, 0);
            scraps[i].setNeverPickUp();
            scraps[i].setUnlimitedLifetime();
            scraps[i].setNoGravity(true);
            level.addFreshEntity(scraps[i]);
        }
    }

    @Override
    protected void ask(ServerPlayer p, MeetState s) {
        aim(p, "scraps", scraps.length);
        say(p, "ask#3");
    }

    // ── Lo que anda ───────────────────────────────────────────────────────────

    @Override
    protected void waiting(ServerPlayer p, MeetState s) { stroll(p, s); }

    private void stroll(ServerPlayer p, MeetState s) {
        if (flat(other.position(), round.get(leg)) < 1.6) leg = (leg + 1) % round.size();
        if (age() % 10 == 0) other.getNavigation().moveTo(round.get(leg).x, round.get(leg).y, round.get(leg).z, SPEED);
        walked(trail, other.position());
        walked(mine, p.position());
        int theirs = 0, yours = 0;
        for (int i = 0; i < scraps.length; i++) {
            boolean got = s.has(i);
            List<Vec3> path = got ? mine : trail;
            int place = ((got ? yours++ : theirs++) + 1) * APART;
            Vec3 head = got ? p.position() : other.position(), to = path.isEmpty() ? head : path.get(Math.min(place, path.size() - 1));
            if (!got && scared > 0) to = head.scale(2).subtract(to); // por delante
            glide(scraps[i], to.add(0, 0.25 + 0.1 * Math.sin((age() + i * 7) * 0.2), 0));
        }
    }

    private static void walked(List<Vec3> path, Vec3 now) {
        if (!path.isEmpty() && path.getFirst().distanceTo(now) < STEP) return;
        path.addFirst(now);
        if (path.size() > 64) path.removeLast();
    }

    /** Poco a poco, y contándoselo a quien mira: de un objeto suelto, el juego solo dice dónde está una vez por segundo. */
    private static void glide(ItemEntity what, Vec3 to) {
        Vec3 way = to.subtract(what.position());
        double far = way.length();
        Vec3 next = far < 0.35 ? to : what.position().add(way.scale(0.35 / far));
        what.setPos(next);
        what.setDeltaMovement(Vec3.ZERO);
        what.hasImpulse = true;
    }

    // ── Cogerlas ──────────────────────────────────────────────────────────────

    @Override
    protected void work(ServerPlayer p, MeetState s) {
        if (scared > 0) scared--;
        if (rest > 0) rest--;
        stroll(p, s);
        double fast = flat(p.position(), was);
        was = p.position();
        if (s.goal().equals("back")) {
            if (age() % 160 == 0) hint(p, "how.back");
            return;
        }
        if (age() % 160 == 0) hint(p, "how");
        boolean runs = p.isSprinting() || fast > RUNNING && fast < 2;
        double reach = GRAB + 0.2 * Math.min(s.tries(), 4);
        for (int i = 0; i < scraps.length; i++) {
            if (s.has(i) || scared > 0) continue;
            double far = scraps[i].position().distanceTo(p.position());
            if (runs && far < HEAR && rest == 0) {
                scare(p);
                return;
            }
            if (far < reach) {
                take(p, s, i);
                return;
            }
        }
    }

    private void scare(ServerPlayer p) {
        scared = SCARED;
        rest = SCARED + AGAIN;
        slip(p);
        sound(other.position(), SoundEvents.CHAIN_BREAK, 1.6F);
        hint(p, "scared");
    }

    private void take(ServerPlayer p, MeetState s, int i) {
        s.mark(i);
        progress(p, s.have() + 1);
        sound(scraps[i].position(), SoundEvents.CHAIN_PLACE, 1 + 0.08F * s.have());
        burst(ParticleTypes.ELECTRIC_SPARK, scraps[i].position(), 6, 0.15, 0.05);
        if (s.have() < s.need()) return;
        aim(p, "back", 1);
        hint(p, "all");
    }

    // ── Hablar ────────────────────────────────────────────────────────────────

    @Override
    protected void again(ServerPlayer p, MeetState s) {
        if (!s.goal().equals("back")) {
            say(p, "again");
            return;
        }
        progress(p, 1);
        sweep();
        done(p, "done#3");
    }

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) {
        who.face(p.position());
        MeetState s = state(p);
        String what = !s.isAsked() ? "other.idle" : s.goal().equals("back") ? "other.free" : "other.asked";
        Speech.remark(p, new Speaker(tr("someone").getString(), TALKING, who.actor(), Speaker.Kind.PERSON, false), tr("says", tr("someone"), tr(what)));
    }

    /** Al montón. */
    private void sweep() {
        for (ItemEntity each : scraps) {
            if (each.isRemoved()) continue;
            burst(ParticleTypes.ELECTRIC_SPARK, each.position(), 3, 0.1, 0.02);
            each.discard();
        }
        sound(mid, SoundEvents.BRUSH_GENERIC, 1);
    }

    /** Si el juego se ha llevado alguna, se vuelve a montar. */
    @Override
    public boolean isBroken() {
        ServerPlayer p = player();
        return super.isBroken() || p != null && state(p).is(teacher) && !state(p).at(MeetState.Step.DONE) && Arrays.stream(scraps).anyMatch(ItemEntity::isRemoved);
    }

    @Override
    public void clean() {
        for (ItemEntity each : scraps) each.discard();
        super.clean();
    }

    /** Para las pruebas: dónde está esa viruta. */
    public Vec3 scrap(int which) { return scraps[which].position(); }
    public boolean areScared() { return scared > 0; }
}
