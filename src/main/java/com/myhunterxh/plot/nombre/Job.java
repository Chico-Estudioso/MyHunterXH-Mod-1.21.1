package com.myhunterxh.plot.nombre;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.heist.Alarm;
import com.myhunterxh.heist.Crew;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.network.AlarmPacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Un sitio de la trama del Forajido con guardia dentro. La alarma es la de {@link Heists}: sube mientras te ven y baja cuando te pierden. Si llega arriba, te
 * echan a la calle y se vuelve a entrar: nadie pega a nadie. También es quien pone las paredes.
 */
public abstract class Job extends Scene {

    /** Un guardia y por dónde pasa. Con un solo punto, no se mueve. */
    private static final class Post {
        final CastEntity who;
        final List<Vec3> way;
        int next, rests, stuck;

        Post(CastEntity who, List<Vec3> way) {
            this.who = who;
            this.way = way;
        }
    }

    private static final int EVERY = 5, RESTS = 30, STUCK = 120;
    private static final double SPEED = 0.55, THERE = 0.9, CONE = 0.4, TOUCH = 1.4, CROUCHED = 0.6;
    /** Con el nombre: lo que aguanta gritando quien no te pierde de vista, en ticks. */
    private static final int HOLDS = 100;
    /** A cuántos bloques de la puerta lo dejan al echarlo. */
    private static final double STREET = 9;

    protected final Direction front;
    protected final Alarm alarm = new Alarm();
    private final List<Post> posts = new ArrayList<>();
    private final List<Display> signs = new ArrayList<>();
    private @Nullable Vec3 lure;
    private int lured, held;
    protected int age;

    Job(ServerPlayer p, ServerLevel level, String... beats) {
        super(p, Plot.NOMBRE, level, beats);
        Vec3 to = p.position().subtract(mid);
        front = Direction.getNearest(to.x, 0, to.z);
    }

    // ── Paredes ───────────────────────────────────────────────────────────────

    /** {@code side}, a la derecha de quien sale; {@code out}, hacia la puerta. */
    protected BlockPos spot(int side, int up, int out) { return at.relative(front, out).relative(front.getClockWise(), side).above(up); }

    protected Vec3 stand(int side, int out) { return Vec3.atBottomCenterOf(spot(side, 0, out)); }

    protected void put(int side, int up, int out, Block what) { blocks.set(spot(side, up, out), what.defaultBlockState()); }
    protected void put(int side, int up, int out, BlockState what) { blocks.set(spot(side, up, out), what); }

    /** Una caja hueca con su suelo, su techo y una puerta de dos de alto en medio. */
    protected void box(int wide, int deep, int high, Block floor, Block wall, Block corner, Block roof) {
        for (int x = -wide; x <= wide; x++) for (int z = -deep; z <= deep; z++) for (int y = -1; y <= high; y++) {
            boolean side = Math.abs(x) == wide, end = Math.abs(z) == deep;
            put(x, y, z, y < 0 ? floor : y == high ? roof : side && end ? corner : side || end ? wall : Blocks.AIR);
        }
        for (int y = 0; y < 2; y++) put(0, y, deep, Blocks.AIR);
        porch(0, deep);
    }

    /** Delante de la puerta siempre se puede pisar, caiga donde caiga la casa. */
    protected void porch(int side, int deep) {
        for (int x = side - 1; x <= side + 1; x++) for (int z = deep + 1; z <= deep + 3; z++) for (int y = -1; y < 3; y++) put(x, y, z, y < 0 ? Blocks.DIRT_PATH : Blocks.AIR);
    }

    /** Fuera de las paredes, sobre el suelo que haya. */
    protected Vec3 outside(int side, int out) {
        BlockPos b = spot(side, 0, out);
        return ground(b.getX() - at.getX(), b.getZ() - at.getZ());
    }

    /** Una luz colgada del techo. */
    protected void hang(int side, int up, int out) { put(side, up, out, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true)); }

    /** Lo pone en la cara de ese bloque y se lo lleva al recoger. */
    protected void paint(ServerPlayer p, BlockPos on) {
        var cap = NenCapabilityProvider.get(p);
        Display d = ElNombre.sign(cap).paint(level, on, front, cap.auraColor(), 3);
        if (d != null) signs.add(d);
    }

    protected void wipe() {
        signs.forEach(Display::discard);
        signs.clear();
    }

    /** ¿Está dentro de las paredes? */
    protected boolean isIn(ServerPlayer p, int wide, int deep) {
        Vec3 off = p.position().subtract(mid);
        Direction right = front.getClockWise();
        return Math.abs(off.x * right.getStepX() + off.z * right.getStepZ()) < wide && Math.abs(off.x * front.getStepX() + off.z * front.getStepZ()) < deep && Math.abs(off.y) < 6;
    }

    protected double far(ServerPlayer p) { return p.position().subtract(mid).horizontalDistance(); }

    // ── La guardia ────────────────────────────────────────────────────────────

    protected CastEntity guard(Cast cast, Vec3... way) {
        CastEntity who = place(cast, way[0], way.length > 1 ? way[1] : mid);
        who.alone();
        who.setNoAi(way.length < 2);
        posts.add(new Post(who, List.of(way)));
        return who;
    }

    /** ¿Hay que esconderse ahora? */
    protected abstract boolean isWatching();

    /** ¿Lleva el nombre? */
    protected boolean isNobody() { return false; }

    protected boolean brings(PlotState s, Crew who) { return false; }

    /** Lo han visto demasiado. Lo echan a la calle; lo que se pierda, aquí. */
    protected abstract void caught(ServerPlayer p, PlotState s);

    public Alarm alarm() { return alarm; }
    /** Por dónde se entra, para las pruebas. */
    public Vec3 door(int deep) { return stand(0, deep); }
    public Vec3 inside(int side, int out) { return stand(side, out); }

    @Override
    protected boolean isQuiet() { return isWatching(); }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        age++;
        // Mientras se lee o se elige, nadie da un paso.
        boolean waits = StoryDialogue.isPlaying(p) || StoryChoices.openTicket(p) != 0;
        if (lured > 0 && !waits) lured--;
        for (Post g : posts) patrol(g, p, waits || !isWatching());
        if (!isWatching() || waits || age % EVERY != 0) return;
        double near = -1;
        for (Post g : posts) {
            if (!sees(g.who, p)) continue;
            double far = g.who.distanceTo(p);
            g.who.getLookControl().setLookAt(p, 30, 30);
            if (near < 0 || far < near) near = far;
        }
        switch (alarm.tick(EVERY, near, brings(s, Crew.MAGDA), isNobody())) {
            case SINGS -> sing(p);
            case FULL -> {
                shout();
                if (!isNobody()) out(p, s);
            }
            case FORGOTTEN -> {
                held = 0;
                ElNombre.hint(p, "job.forgot." + (1 + random.nextInt(3)));
            }
            default -> { }
        }
        if (isNobody() && alarm.isShouting() && alarm.isSeen() && (held += EVERY) > HOLDS) out(p, s);
        Heists.show(p, new AlarmPacket((int) Math.round(alarm.level()), alarm.isSeen(), -1));
    }

    private void patrol(Post g, ServerPlayer p, boolean waits) {
        if (g.way.size() < 2 || g.who.isRemoved()) return;
        if (waits) {
            g.who.getNavigation().stop();
            return;
        }
        if (alarm.isShouting()) { // va adonde lo ha visto; si ya no está, se queda pensando
            if (alarm.isSeen() && age % 10 == 0) g.who.getNavigation().moveTo(p, SPEED);
            return;
        }
        if (lured > 0 && lure != null) {
            g.who.getNavigation().stop();
            g.who.getLookControl().setLookAt(lure.x, lure.y, lure.z, 30, 30);
            return;
        }
        Vec3 to = g.way.get(g.next);
        boolean there = g.who.position().subtract(to).horizontalDistance() < THERE;
        if (there || ++g.stuck > STUCK) {
            if (g.rests == 0) g.who.getNavigation().stop();
            if (++g.rests < RESTS && there) return;
            g.rests = g.stuck = 0;
            g.next = (g.next + 1) % g.way.size();
        } else if (age % 10 == 0) g.who.getNavigation().moveTo(to.x, to.y, to.z, SPEED);
    }

    private boolean sees(CastEntity who, ServerPlayer p) {
        if (p.isCreative() || p.isSpectator() || !p.isAlive() || who.isRemoved()) return false;
        NenConfig c = NenConfig.COMMON;
        double sight = (ZetsuHandler.isSuppressed(NenCapabilityProvider.get(p)) ? c.nombreZetsu.get() : c.nombreSight.get()) * (p.isCrouching() ? CROUCHED : 1), far = who.distanceTo(p);
        if (far > sight || !who.hasLineOfSight(p)) return false;
        Vec3 looks = lured > 0 && lure != null ? lure.subtract(who.getEyePosition()).normalize() : Vec3.directionFromRotation(0, who.getYHeadRot());
        return far < TOUCH || p.getEyePosition().subtract(who.getEyePosition()).normalize().dot(looks) > CONE;
    }

    /** Canta fuera, por el lado contrario. */
    private void sing(ServerPlayer p) {
        Vec3 off = mid.subtract(p.position()).multiply(1, 0, 1);
        lure = mid.add((off.lengthSqr() < 0.5 ? Vec3.atLowerCornerOf(front.getNormal()) : off.normalize()).scale(14)).add(0, 1.5, 0);
        lured = NenConfig.COMMON.heistSong.get() * 20;
        for (int i = 0; i < 5; i++) sound(lure, i % 2 == 0 ? SoundEvents.NOTE_BLOCK_BIT.value() : SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 0.6F + random.nextFloat() * 1.2F);
        level.sendParticles(p, ParticleTypes.NOTE, true, lure.x, lure.y + 2, lure.z, 16, 1.5, 1, 1.5, 1);
        ElNombre.hint(p, "job.sings");
    }

    private void shout() {
        for (Post g : posts) {
            burst(ParticleTypes.ANGRY_VILLAGER, g.who.position().add(0, 2.1, 0), 2, 0.2, 0);
            sound(g.who.position(), SoundEvents.VILLAGER_NO, 0.7F + random.nextFloat() * 0.3F);
        }
    }

    /** A la calle. Ni un rasguño. */
    private void out(ServerPlayer p, PlotState s) {
        alarm.clear();
        held = 0;
        Vec3 to = ground(front.getStepX() * (street() + STREET), front.getStepZ() * (street() + STREET));
        Landing.to(p, level, to, front.toYRot(), 0);
        sound(to, SoundEvents.WOODEN_DOOR_CLOSE, 0.8F);
        burst(ParticleTypes.POOF, to.add(0, 0.5, 0), 12, 0.4, 0.05);
        Heists.show(p, new AlarmPacket(0, false, -1));
        caught(p, s);
    }

    /** Lo que hay del centro a la puerta. */
    protected abstract int street();

    @Override
    public void leave() {
        super.leave();
        posts.forEach(g -> g.who.getNavigation().stop());
    }

    @Override
    public void clean() {
        wipe();
        super.clean();
    }
}
