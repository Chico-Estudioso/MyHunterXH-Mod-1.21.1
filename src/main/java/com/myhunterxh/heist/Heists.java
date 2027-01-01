package com.myhunterxh.heist;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.heist.HeistState.Step;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.network.AlarmPacket;
import com.myhunterxh.party.Parties;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.nombre.ElNombre;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.squad.Garrison;
import com.myhunterxh.squad.Grounds;
import com.myhunterxh.squad.Layout;
import com.myhunterxh.squad.Place;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Los golpes del Forajido: uno al día, a un sitio con guardia de los que ya hay en el mundo ({@link Garrison}). Se entra sin permiso, se vacía el cofre y se
 * sale sin que nadie grite. Si gritan, hay que llegar al punto antes de que la banda se vaya. Perderlo no cuesta nada: mañana, otro. El guion de la trama, en
 * {@code docs/archivados/GUION-EL-NOMBRE.md}.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Heists {

    /** Los sitios que se pueden robar. El bosque no: lo que hay allí no es de nadie. */
    public static final List<Place> PLACES = List.of(Place.BRIDGE, Place.BARRACKS, Place.FORTRESS);
    private static final String GOAL = "heist.myhunterxh.goal", MEET = "heist.myhunterxh.meet";
    /** Cada cuántos ticks miran. */
    private static final int EVERY = 5;
    /** Lo lejos que hay que estar del borde para haber salido, y lo cerca del punto para haber llegado. */
    private static final double OUT = 12, THERE = 5;
    /** A cuántos bloques se ve a los que esperan, y lo de más para que se recojan. */
    private static final double SEE = 48, LEAVE = 32;
    /** Lo que se puede torcer el camino del punto, en grados. */
    private static final int BEND = 35;
    /** Lo que hay que esperar entre buscar un sitio y otro, en ticks. */
    private static final int SEARCH = 60;
    /** Los del grupo que cuentan como de la partida. */
    private static final double TOGETHER = 48;

    private static final Map<UUID, Getaway> NOW = new HashMap<>();
    private static final List<Getaway> GOING = new ArrayList<>();
    /** Lo último que se le ha enseñado a cada uno, y cuándo buscó por última vez. */
    private static final Map<UUID, AlarmPacket> SHOWN = new HashMap<>();
    private static final Map<UUID, Long> SEARCHED = new HashMap<>();

    private Heists() {}

    public static Component tr(String key, Object... args) { return Component.translatable("heist.myhunterxh." + key, args); }

    public static HeistState of(INenCapability cap) { return cap.profession().heist(); }
    static HeistState of(ServerPlayer p) { return of(NenCapabilityProvider.get(p)); }

    private static NenConfig cfg() { return NenConfig.COMMON; }
    private static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }
    private static long day(ServerPlayer p) { return Bounties.day(p.server.overworld()); }

    // ── Cuántos, y lo que dan ─────────────────────────────────────────────────

    public static int daily() { return cfg().heistDaily.get(); }

    /** ¿Puede dar uno hoy? Antes tiene que conocer a la banda. */
    public static boolean canPlan(INenCapability cap, long day) { return cap.getHunterRole() == HunterRole.OUTLAW && ElNombre.hasCrew(cap) && !of(cap).isOpen() && of(cap).today(day) < daily(); }

    /** ¿Y uno de los imposibles? Solo quien lleva el nombre. */
    public static boolean canDare(INenCapability cap, long day) { return cap.getHunterRole() == HunterRole.OUTLAW && ElNombre.isNobody(cap) && !of(cap).isOpen() && of(cap).hasHard(day); }

    /** Los que van: los dos elegidos o, si se quemó el nombre, los tres. */
    public static int crew(INenCapability cap, int chosen) { return ElNombre.isFree(cap) ? Crew.ALL : chosen & Crew.ALL; }

    /** ¿Es una banda? */
    public static boolean isCrew(INenCapability cap, int chosen) { return Integer.bitCount(crew(cap, chosen)) == (ElNombre.isFree(cap) ? Crew.values().length : Crew.GO); }

    /** Lo que ofrecen por él. Se lee en su propio cartel, y no sirve para nada más. */
    public static int price(HeistState s) { return 50 + 150 * s.done() + 100 * s.clean() + 500 * s.harder(); }

    private static double times(INenCapability cap, HeistState s, boolean quiet) {
        return (cfg().heistPay.get() + Professions.grade(cap) * cfg().heistPayGrade.get()) * (quiet ? cfg().heistQuiet.get() : 1) * (s.hasFallen() ? 1 : cfg().heistNobody.get()) * (s.isHard() ? cfg().heistHard.get() : 1);
    }

    // ── Lo que hace cada botón ────────────────────────────────────────────────

    /** «go:sitio:banda», «hard:sitio» o «drop». */
    public static void handle(ServerPlayer p, String action) {
        INenCapability cap = NenCapabilityProvider.get(p);
        String[] parts = action.split(":");
        if (!cap.isNenUnlocked() || StoryDialogue.isPlaying(p) || StoryChoices.openTicket(p) != 0) return;
        if (parts[0].equals("drop")) {
            if (of(cap).isOpen()) close(p, of(cap).hasTaken());
            return;
        }
        boolean hard = parts[0].equals("hard");
        Place place = parts.length > 1 ? Place.byId(parts[1]) : null;
        if (place == null || !PLACES.contains(place) || !hard && !parts[0].equals("go") || !(hard ? canDare(cap, day(p)) : canPlan(cap, day(p)))) return;
        int crew = hard ? 0 : crew(cap, parts.length > 2 && parts[2].matches("[0-7]") ? Integer.parseInt(parts[2]) : 0);
        if (!hard && !isCrew(cap, crew) || now(p) - SEARCHED.getOrDefault(p.getUUID(), -1000L) < SEARCH) return;
        SEARCHED.put(p.getUUID(), now(p));
        Grounds.Found found = Grounds.seek(p, place);
        if (found.layout() == null) p.sendSystemMessage(tr(found.robbed() ? "robbed" : "none", place.label()));
        else begin(p, found.layout(), crew, hard);
    }

    /** Ahí, con esos. */
    public static void begin(ServerPlayer p, Layout layout, int crew, boolean hard) {
        INenCapability cap = NenCapabilityProvider.get(p);
        HeistState s = of(cap);
        drop(p);
        s.begin(layout.place(), layout.center(), layout.gate(), crew, hard);
        BlockPos from = p.level().dimension() == Level.OVERWORLD ? p.blockPosition() : p.server.overworld().getSharedSpawnPos();
        Compass.point(p, Level.OVERWORLD, layout.gate(), GOAL);
        p.sendSystemMessage(tr("go", layout.place().label(), HappeningKind.tr("wind." + Happenings.wind(from, layout.gate())), Math.round(Math.hypot(layout.gate().getX() - from.getX(), layout.gate().getZ() - from.getZ()))));
        StoryDialogue.speak(p, List.of(tr(hard ? "start.hard" : "start." + (1 + p.getRandom().nextInt(3)))), null);
        NenCapabilityProvider.sync(p);
    }

    // ── Lo que preguntan los que guardan el sitio ─────────────────────────────

    /** Quién lleva la partida: él mismo o, si van en grupo, alguien de los suyos que esté al lado. */
    private static @Nullable ServerPlayer leader(ServerPlayer p, BlockPos center) {
        if (isOn(of(p), center)) return p;
        for (ServerPlayer o : Parties.near(p, TOGETHER)) if (isOn(of(o), center)) return o;
        return null;
    }

    private static boolean isOn(HeistState s, BlockPos center) { return s.isOpen() && s.center().equals(center); }

    /** ¿Está dando un golpe ahí? */
    public static boolean isHere(ServerPlayer p, BlockPos center) { return leader(p, center) != null; }

    /** ¿Van a por él por eso? */
    public static boolean isHunted(ServerPlayer p, BlockPos center) { return leader(p, center) instanceof ServerPlayer who && of(who).isHunted(); }

    /** ¿Va con él? */
    public static boolean brings(ServerPlayer p, BlockPos center, Crew crew) { return leader(p, center) instanceof ServerPlayer who && of(who).brings(crew); }

    /** Le ha pegado a uno sin que hubieran gritado: gritan. */
    public static void blow(ServerPlayer p, BlockPos center) { if (leader(p, center) instanceof ServerPlayer who) of(who).alarm().add(Alarm.FULL); }

    /** Ha caído uno. */
    public static void fell(ServerPlayer p, BlockPos center) { if (leader(p, center) instanceof ServerPlayer who) of(who).fell(); }

    /** Ha abierto el cofre de un sitio. {@code guarded}: con sus dueños delante. Lo firma, si tiene con qué. */
    public static void opened(ServerPlayer p, ServerLevel level, BlockPos center, BlockPos chest, boolean guarded) {
        INenCapability cap = NenCapabilityProvider.get(p);
        ServerPlayer who = leader(p, center);
        if (guarded && cap.getHunterRole() == HunterRole.OUTLAW && ElNombre.hasCrew(cap)) {
            BlockState box = level.getBlockState(chest);
            ElNombre.sign(cap).paint(level, chest, box.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? box.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH, cap.auraColor());
            level.playSound(null, chest, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 0.8F, 1.3F);
        }
        if (who == null || of(who).hasTaken()) return;
        of(who).take();
        who.displayClientMessage(tr("taken"), true);
        NenCapabilityProvider.sync(who);
    }

    // ── Dentro ────────────────────────────────────────────────────────────────

    /** Quién lo ve, a él o a los suyos: a cuántos bloques, o -1. */
    private static double spotted(Garrison g, ServerPlayer p) {
        double near = g.spots(p);
        for (ServerPlayer o : Parties.near(p, TOGETHER)) {
            double its = g.spots(o);
            if (its >= 0 && (near < 0 || its < near)) near = its;
        }
        return near;
    }

    private static void watch(ServerPlayer p, HeistState s, ServerLevel level, boolean there) {
        Garrison g = Grounds.garrison(s.center());
        double far = g == null || !there ? Double.MAX_VALUE : g.far(p);
        if (s.is(Step.GOING)) {
            if (g != null && g.isEmptied() && !s.hasTaken()) {
                close(p, false);
                p.sendSystemMessage(tr("late"));
                return;
            }
            switch (s.alarm().tick(EVERY, g == null || !there ? -1 : spotted(g, p), s.brings(Crew.MAGDA), s.isHard())) {
                case SINGS -> sing(p, s, g);
                case FULL -> {
                    level.playSound(null, p.blockPosition(), ModSounds.vanilla("item.goat_horn.sound.2"), SoundSource.HOSTILE, 1.2F, 1.1F);
                    if (s.isHard()) p.sendSystemMessage(tr("shout"));
                    else flee(p, s, level);
                }
                case FORGOTTEN -> {
                    if (g != null) g.forgets(p);
                    p.sendSystemMessage(tr("forgotten"));
                }
                default -> { }
            }
            if (s.is(Step.GOING) && s.hasTaken() && there && !s.isHunted() && !s.alarm().isSeen() && (g == null ? Math.hypot(s.center().getX() - p.getX(), s.center().getZ() - p.getZ()) > SEE : far > OUT)) {
                done(p, s, true);
                return;
            }
        }
        long left = s.is(Step.FLEEING) ? Math.max(0, (s.until() - now(p) + 19) / 20) : -1;
        show(p, new AlarmPacket((int) Math.round(s.alarm().level()), s.alarm().isSeen() || s.isHunted(), (int) left));
    }

    /** Lo hace fatal, y de eso se trata. Canta fuera, por el lado contrario. */
    private static void sing(ServerPlayer p, HeistState s, @Nullable Garrison g) {
        if (g == null) return;
        Vec3 c = Vec3.atCenterOf(s.center()), off = c.subtract(p.position()).multiply(1, 0, 1), away = off.lengthSqr() < 1 ? new Vec3(0, 0, 1) : off.normalize();
        Vec3 at = c.add(away.scale(s.place().site.reach + 10)).add(0, 2, 0);
        g.lure(at, cfg().heistSong.get() * 20);
        for (int i = 0; i < 6; i++) g.level().playSound(null, at.x, at.y, at.z, i % 2 == 0 ? SoundEvents.NOTE_BLOCK_BIT.value() : SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.NEUTRAL, 2.5F, 0.6F + p.getRandom().nextFloat() * 1.2F);
        g.level().sendParticles(p, ParticleTypes.NOTE, true, at.x, at.y + 2, at.z, 20, 2, 1, 2, 1);
        StoryDialogue.speak(p, List.of(tr("sing." + (1 + p.getRandom().nextInt(3)))), null);
    }

    // ── A correr ──────────────────────────────────────────────────────────────

    private static void flee(ServerPlayer p, HeistState s, ServerLevel level) {
        boolean mule = s.brings(Crew.OVIDIO);
        int wait = cfg().heistWait.get() * (mule ? 2 : 1);
        s.flee(point(p, s, level, mule ? cfg().heistMeetMule.get() : cfg().heistMeet.get()), now(p) + wait * 20L);
        Compass.point(p, Level.OVERWORLD, s.meet(), MEET);
        p.sendSystemMessage(tr("flee", wait));
        NenCapabilityProvider.sync(p);
    }

    /** Más allá de la puerta, un poco hacia un lado. */
    private static BlockPos point(ServerPlayer p, HeistState s, ServerLevel level, double far) {
        if (Bounties.isPinned(p.getUUID())) return Bounties.somewhere(p, true);
        Vec3 out = Vec3.atCenterOf(s.gate()).subtract(Vec3.atCenterOf(s.center())).multiply(1, 0, 1);
        Vec3 way = (out.lengthSqr() < 1 ? new Vec3(0, 0, 1) : out.normalize()).yRot((float) Math.toRadians(p.getRandom().nextInt(2 * BEND + 1) - BEND));
        return Happening.settle(level, BlockPos.containing(Vec3.atCenterOf(s.gate()).add(way.scale(far))));
    }

    private static void run(ServerPlayer p, HeistState s, ServerLevel level, boolean there) {
        if (now(p) > s.until()) {
            lost(p, s, "time");
            return;
        }
        double far = there ? Math.hypot(s.meet().getX() + 0.5 - p.getX(), s.meet().getZ() + 0.5 - p.getZ()) : Double.MAX_VALUE;
        Getaway it = NOW.get(p.getUUID());
        if (it == null) {
            if (far < SEE && level.isPositionEntityTicking(s.meet())) NOW.put(p.getUUID(), new Getaway(p, s, level));
        } else if (far > SEE + LEAVE || it.isBroken()) drop(p);
        else it.tick(p);
        if (far > THERE) return;
        if (s.hasTaken()) done(p, s, false);
        else lost(p, s, "empty");
    }

    // ── Cómo acaba ────────────────────────────────────────────────────────────

    private static void done(ServerPlayer p, HeistState s, boolean quiet) {
        double times = times(NenCapabilityProvider.get(p), s, quiet);
        int crew = s.crew();
        s.won(quiet);
        close(p, true);
        Happenings.pay(p, times, true);
        Professions.earn(p, HunterRole.OUTLAW, cfg().professionFind.get());
        List<Crew> all = Crew.of(crew);
        StoryDialogue.speak(p, List.of(all.isEmpty() ? tr("done.hard") : tr((quiet ? "quiet." : "done.") + all.get(p.getRandom().nextInt(all.size())).id())), null);
        p.playNotifySound(ModSounds.vanilla("ui.toast.challenge_complete"), SoundSource.PLAYERS, 0.5F, 1.2F);
    }

    /** No ha salido. Se queda con lo que lleve encima, y nada más. */
    private static void lost(ServerPlayer p, HeistState s, String why) {
        close(p, true);
        StoryDialogue.speak(p, List.of(tr("lost." + why)), null);
    }

    /** {@code counts}: ya es el de hoy. */
    public static void close(ServerPlayer p, boolean counts) {
        HeistState s = of(p);
        if (counts) s.count(day(p));
        s.close();
        Compass.forget(p, GOAL);
        Compass.forget(p, MEET);
        NenCapabilityProvider.sync(p);
    }

    /** La alarma, también la de las escenas de la trama. Null, ninguna. */
    public static void show(ServerPlayer p, @Nullable AlarmPacket is) {
        AlarmPacket was = is == null ? SHOWN.remove(p.getUUID()) : SHOWN.put(p.getUUID(), is);
        if (is == null ? was != null : !is.equals(was)) PacketDistributor.sendToPlayer(p, is == null ? AlarmPacket.NONE : is);
    }

    // ── En marcha ─────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(final ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        NOW.entrySet().removeIf(e -> {
            boolean gone = server.getPlayerList().getPlayer(e.getKey()) == null;
            if (gone) e.getValue().clean();
            return gone;
        });
        GOING.removeIf(it -> !it.fades());
        for (ServerPlayer p : List.copyOf(server.getPlayerList().getPlayers())) tick(p);
    }

    private static void tick(ServerPlayer p) {
        HeistState s = of(p);
        Getaway it = NOW.get(p.getUUID());
        if (it != null && !s.is(Step.FLEEING)) {
            NOW.remove(p.getUUID());
            it.leave();
            GOING.add(it);
        }
        if (!s.isOpen()) {
            if (!ElNombre.isWatched(p)) show(p, null);
            return;
        }
        ServerLevel level = p.server.overworld();
        boolean there = p.level() == level && p.isAlive() && !p.isSpectator();
        if (s.is(Step.FLEEING)) run(p, s, level, there);
        if (s.isOpen() && p.server.getTickCount() % EVERY == 0) watch(p, s, level, there);
    }

    static void drop(ServerPlayer p) {
        Getaway it = NOW.remove(p.getUUID());
        if (it != null) it.clean();
    }

    /** No matan a nadie por un cofre: lo echan a la calle. El primero de la cola, para no gastar ninguna otra protección. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLethal(final LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(event.getSource().getEntity() instanceof WorldNpcEntity npc) || !(npc.squad() instanceof Garrison g)) return;
        HeistState s = of(p);
        if (!isOn(s, g.at())) return;
        event.setCanceled(true);
        p.setHealth(p.getMaxHealth() * 0.5F);
        p.clearFire();
        g.forgets(p);
        Vec3 to = Vec3.atBottomCenterOf(Bounties.isPinned(p.getUUID()) ? Bounties.somewhere(p, true) : Happening.settle(p.serverLevel(), s.gate()));
        Landing.to(p, p.serverLevel(), to, p.getYRot(), 0);
        lost(p, s, "caught");
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(final LivingDeathEvent event) { if (event.getEntity() instanceof ServerPlayer p && of(p).isOpen()) lost(p, of(p), "down"); }

    /** Una firma de una escena que vuelve del disco: la escena ya no está. */
    @SubscribeEvent
    public static void onJoin(final EntityJoinLevelEvent event) { if (!event.getLevel().isClientSide() && event.loadedFromDisk() && Signature.isPassing(event.getEntity())) event.setCanceled(true); }

    // ── Al salir ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        drop(p);
        SHOWN.remove(p.getUUID());
        SEARCHED.remove(p.getUUID());
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        NOW.values().forEach(Getaway::clean);
        GOING.forEach(Getaway::clean);
        NOW.clear();
        GOING.clear();
        SHOWN.clear();
        SEARCHED.clear();
    }
}
