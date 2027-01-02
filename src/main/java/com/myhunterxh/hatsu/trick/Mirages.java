package com.myhunterxh.hatsu.trick;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.SmokeSoldierEntity;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.trick.Pick.Mirage;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.mau.MauEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSetHealthPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Espejismos: ven lo que no hay. El suelo que se abre y nadie se atreve a pisar, tres como tú, o creer que no les queda vida. Cada engañado despierta por
 * su cuenta: con Gyo o En, con un segundo de Zetsu o en cuanto algo le hace daño. Nada de esto pega, y a quien ve lo escondido no se le engaña.
 */
public final class Mirages {

    public static final String ID = "mirages";

    private static final double RANGE = 18;
    /** Ticks de Zetsu que hacen falta para despertar, y los que se marea quien rompe a uno de los tres. */
    private static final int ZETSU = 20, DIZZY = 60;
    private static final int COLOR = 0xB48CFF;
    /** Sus tres maneras en el dibujo, y los ticks que tardan los cuatro en salir del espejo: {@code MiragesFx}. */
    private static final int PIT = 0, SAME = 1, DEATH = 2, BORN = 11;

    /** Los que están soñando. Uno a la vez por cabeza: el nuevo sustituye al de antes. */
    private static final Map<UUID, Dream> DREAMS = new HashMap<>();
    /** Los tres de cada cual. */
    private static final Map<UUID, List<SmokeSoldierEntity>> TWINS = new HashMap<>();

    private Mirages() {}

    @Nullable
    public static String cast(ServerPlayer p) {
        Mirage what = NenCapabilityProvider.get(p).tricks().mirage();
        int ticks = NenConfig.COMMON.trickMirageTicks.get();
        String why = switch (what) {
            case GROUND -> ground(p, ticks);
            case TWINS -> twins(p, ticks * 2);
            case LIFE -> life(p, ticks);
        };
        if (why == null) {
            p.displayClientMessage(what.label(), true);
            HatsuLook.sparks(ID, () -> Tricks.sound(p, "entity.illusioner.prepare_mirror", 1.0F, 1.2F));
        }
        return why;
    }

    /** ¿Se le puede engañar? */
    private static boolean fools(ServerPlayer p, LivingEntity e) { return Tricks.mayTouch(p, e) && !Unseen.pierces(e, p); }

    // ── El suelo que no es ────────────────────────────────────────────────────

    @Nullable
    private static String ground(ServerPlayer p, int ticks) {
        Vec3 at = Aim.ground(p, RANGE);
        double radius = NenConfig.COMMON.trickMirageRadius.get();
        List<LivingEntity> in = Aim.near(p.serverLevel(), at, radius, p).stream().filter(e -> e.position().distanceTo(at) <= radius + 1).toList();
        if (in.isEmpty()) return "nobody";
        List<LivingEntity> fooled = in.stream().filter(e -> fools(p, e)).toList();
        if (fooled.isEmpty()) return "sees_through";
        HatsuLook.blow(p, ID).at(at).reach(radius).lasts(ticks).send();
        HatsuLook.sparks(ID, () -> p.serverLevel().sendParticles(Dust.of(COLOR, 1.4F), at.x, at.y + 0.1, at.z, 50, radius * 0.5, 0.05, radius * 0.5, 0));
        List<Pit> all = new ArrayList<>();
        for (LivingEntity e : fooled) all.add(new Pit(p, e, shorter(e, ticks), at, radius, all));
        List.copyOf(all).forEach(Dream::begin);
        return null;
    }

    /** A un jefe se le engaña menos tiempo. */
    private static int shorter(LivingEntity e, int ticks) { return Boss.is(e) ? (int) (ticks * NenConfig.COMMON.hatsuBossControl.get()) : ticks; }

    // ── La vida que te queda ──────────────────────────────────────────────────

    @Nullable
    private static String life(ServerPlayer p, int ticks) {
        LivingEntity t = Aim.target(p, RANGE);
        if (t == null) return "target";
        if (Boss.is(t) || !fools(p, t)) return "sees_through";
        HatsuLook.blow(p, ID).on(t).lasts(ticks).mode(DEATH).send();
        new Doom(p, t, ticks).begin();
        return null;
    }

    // ── Tres como tú ──────────────────────────────────────────────────────────

    /** Salen tres y tú cambias de sitio con uno: quien iba a por ti ya no sabe cuál eres. Si te dan a ti, se deshacen los tres. */
    @Nullable
    private static String twins(ServerPlayer p, int ticks) {
        scatter(p);
        List<SmokeSoldierEntity> three = new ArrayList<>();
        Vec3 from = p.position();
        for (int i = 0; i < 3; i++) {
            SmokeSoldierEntity twin = SmokeSoldierEntity.summon(p, Tricks.beside(p, 90 * (i + 1), 2.5, 0.7F, 2.0F), NenCapabilityProvider.get(p).auraColor(), 1, 0, ticks);
            if (twin == null) continue;
            twin.look(SmokeSoldierEntity.Shape.DOUBLE, BORN);
            three.add(twin);
        }
        if (three.isEmpty()) return "no_way";
        // Con una pared al lado, alguno sale encima de ti: cambiar de sitio con ese no engañaría a nadie.
        List<SmokeSoldierEntity> apart = three.stream().filter(t -> t.distanceToSqr(from) > 1).toList();
        SmokeSoldierEntity swap = apart.isEmpty() ? three.getFirst() : apart.get(p.getRandom().nextInt(apart.size()));
        Vec3 to = swap.position();
        swap.setPos(from);
        p.teleportTo(to.x, to.y, to.z);
        for (LivingEntity e : Aim.near(p, 14)) {
            if (e instanceof Mob mob && !Boss.is(mob) && mob.getTarget() == p && fools(p, mob)) mob.setTarget(three.get(p.getRandom().nextInt(three.size())));
        }
        HatsuLook.blow(p, ID).out(three).lasts(ticks).mode(SAME).send();
        TWINS.put(p.getUUID(), three);
        return null;
    }

    private static void scatter(ServerPlayer p) {
        List<SmokeSoldierEntity> old = TWINS.remove(p.getUUID());
        if (old == null) return;
        for (SmokeSoldierEntity twin : old) {
            if (twin.isRemoved()) continue;
            HatsuLook.sparks(ID, () -> ((ServerLevel) twin.level()).sendParticles(ParticleTypes.POOF, twin.getX(), twin.getY(0.5), twin.getZ(), 12, 0.3, 0.6, 0.3, 0.02));
            twin.discard();
        }
        HatsuLook.over(p, ID, SAME, null);
    }

    // ── Lo que pasa fuera ─────────────────────────────────────────────────────

    /** Le han hecho daño: despierta. Y si es quien tenía a los tres, se deshacen. */
    static void onHurt(LivingEntity who) {
        if (DREAMS.get(who.getUUID()) instanceof Dream dream) dream.wake();
        if (who instanceof ServerPlayer p) scatter(p);
    }

    /** Ha caído uno de los tres: quien lo ha roto se marea. */
    static void onDeath(LivingEntity who, @Nullable Entity by) {
        if (!(who instanceof SmokeSoldierEntity twin) || !(by instanceof LivingEntity fooled) || TWINS.values().stream().noneMatch(l -> l.contains(twin))) return;
        fooled.addEffect(new MobEffectInstance(MobEffects.CONFUSION, DIZZY, 0));
    }

    /** ¿Está tan engañado que no va a por nadie? */
    static boolean isLost(LivingEntity who) { return !DREAMS.isEmpty() && !Boss.is(who) && DREAMS.containsKey(who.getUUID()); }

    /** Recoge lo que tenga en marcha ese jugador: sus tres y los sueños de los demás que sean suyos, y el que esté teniendo él. */
    static void forget(ServerPlayer p) {
        scatter(p);
        for (Dream d : List.copyOf(DREAMS.values())) if (d.by == p || d.who == p) d.wake();
    }

    static void clear() { TWINS.clear(); }

    /** Lo que cree ver uno. */
    private abstract static class Dream implements MauEffects.Active {

        final ServerPlayer by;
        final LivingEntity who;
        private int left, zetsu;
        private boolean over;

        Dream(ServerPlayer by, LivingEntity who, int ticks) {
            this.by = by;
            this.who = who;
            this.left = ticks;
        }

        final void begin() {
            if (DREAMS.get(who.getUUID()) instanceof Dream old) old.wake();
            DREAMS.put(who.getUUID(), this);
            start();
            MauEffects.add(this);
        }

        abstract void start();
        /** {@code left}, los ticks que le quedan. */
        abstract void dream(int left);
        /** Lo deja como estaba. */
        abstract void clear();

        final void wake() {
            if (over) return;
            over = true;
            DREAMS.remove(who.getUUID(), this);
            clear();
        }

        @Override
        public final boolean tick() {
            if (over) return false;
            zetsu = Tricks.isHidden(who) ? zetsu + 1 : 0;
            if (--left <= 0 || zetsu >= ZETSU || !who.isAlive() || who.isRemoved() || Unseen.looks(who)) {
                wake();
                return false;
            }
            dream(left);
            if (left % 10 == 0) HatsuLook.sparks(ID, () -> ((ServerLevel) who.level()).sendParticles(Dust.of(COLOR, 0.8F), who.getX(), who.getEyeY() + 0.5, who.getZ(), 3, 0.25, 0.1, 0.25, 0));
            return true;
        }

        @Override
        public final void close() { wake(); }
    }

    /** El suelo se abre: no se atreve a dar un paso. A una persona se le pinta el agujero; sigue pudiendo pisarlo, que es lo que descubre quien despierta. */
    private static final class Pit extends Dream {

        private static final BlockState HOLE = Blocks.BLACK_CONCRETE.defaultBlockState();

        private final int ticks;
        private final List<BlockPos> painted = new ArrayList<>();
        private final Vec3 at;
        /** Los que ven el mismo pozo. Cuando despierta el último, se cierra. */
        private final List<Pit> all;

        private Pit(ServerPlayer by, LivingEntity who, int ticks, Vec3 at, double radius, List<Pit> all) {
            super(by, who, ticks);
            this.ticks = ticks;
            this.at = at;
            this.all = all;
            if (!(who instanceof ServerPlayer)) return;
            int r = (int) radius;
            for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(at).offset(-r, -2, -r), BlockPos.containing(at).offset(r, 1, r))) {
                // Solo bloques enteros con aire encima: lo que se ve cambia, pero lo que se pisa no.
                if (pos.getCenter().distanceTo(at) <= radius && who.level().getBlockState(pos).isCollisionShapeFullBlock(who.level(), pos)
                        && who.level().getBlockState(pos.above()).getCollisionShape(who.level(), pos.above()).isEmpty()) painted.add(pos.immutable());
            }
        }

        @Override
        void start() {
            NenControl.bind(who, ticks);
            if (who instanceof Mob mob && !Boss.is(mob)) {
                mob.setTarget(null);
                mob.getNavigation().stop();
            }
            if (who instanceof ServerPlayer p) for (BlockPos pos : painted) p.connection.send(new ClientboundBlockUpdatePacket(pos, HOLE));
        }

        @Override
        void dream(int left) {}

        @Override
        void clear() {
            who.removeEffect(ModEffects.BOUND);
            if (all.remove(this) && all.isEmpty()) HatsuLook.over(by, ID, PIT, at);
            if (who instanceof ServerPlayer p && !p.hasDisconnected()) for (BlockPos pos : painted) p.connection.send(new ClientboundBlockUpdatePacket(p.level(), pos));
        }
    }

    /** Cree que le queda un hilo de vida: un enemigo huye, y a una persona se le enseña un solo corazón. */
    private static final class Doom extends Dream {

        private Doom(ServerPlayer by, LivingEntity who, int ticks) { super(by, who, ticks); }

        @Override
        void start() { dream(0); }

        @Override
        void dream(int left) {
            if (who instanceof ServerPlayer p && left % 5 == 0) show(p, 1);
            if (who instanceof Mob mob && mob.getTarget() != null) mob.setTarget(null);
            if (left % 10 != 0 || !(who instanceof PathfinderMob mob)) return;
            Vec3 away = DefaultRandomPos.getPosAway(mob, 16, 7, by.position());
            if (away != null) mob.getNavigation().moveTo(away.x, away.y, away.z, 1.3);
        }

        @Override
        void clear() {
            HatsuLook.over(by, ID, DEATH, null);
            if (who instanceof ServerPlayer p && p.isAlive() && !p.hasDisconnected()) show(p, p.getHealth());
        }

        private static void show(ServerPlayer p, float health) { p.connection.send(new ClientboundSetHealthPacket(health, p.getFoodData().getFoodLevel(), p.getFoodData().getSaturationLevel())); }
    }
}
