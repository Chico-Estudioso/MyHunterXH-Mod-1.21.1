package com.myhunterxh.plot;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.lost.Lost;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.Tombs;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Las tramas de las profesiones, en marcha: cuándo toca cada capítulo, dónde pasa cada parte y quién la pone. Lo que cuenta cada una lo dice su
 * {@link Script}. Solo corre la de la profesión que se tiene; las demás esperan donde se dejaron.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Plots {

    /** Lo que tarda en llamar por primera vez, en ticks. */
    private static final int FIRST = 400;
    /** Lo de más que hay que alejarse para que se recoja. */
    private static final int LEAVE = 32;

    private static final Map<UUID, Scene> NOW = new HashMap<>();
    /** Las que ya han pasado: se quedan un rato. */
    private static final List<Scene> GOING = new ArrayList<>();

    private Plots() {}

    public static Component tr(String key, Object... args) { return Component.translatable("plot.myhunterxh." + key, args); }

    public static @Nullable Scene of(ServerPlayer p) { return NOW.get(p.getUUID()); }

    // ── Lo que usan los guiones ───────────────────────────────────────────────

    /**
     * Dice esas frases de la trama, una detrás de otra, y al acabar hace lo que sea. {@code 1.fuego#4} son cuatro: de {@code 1.fuego.1} a {@code 1.fuego.4}.
     */
    public static void say(ServerPlayer p, Plot plot, @Nullable Consumer<ServerPlayer> after, String... keys) {
        List<Component> lines = new ArrayList<>();
        for (String key : keys) {
            int many = key.indexOf('#');
            if (many < 0) lines.add(plot.tr(key));
            else for (int i = 1; i <= Integer.parseInt(key.substring(many + 1)); i++) lines.add(plot.tr(key.substring(0, many) + "." + i));
        }
        StoryDialogue.speak(p, lines, after);
    }

    /** Dice esa frase, detrás de lo que ya esté sonando. */
    public static void tell(ServerPlayer p, Component line) { StoryDialogue.speak(p, List.of(line), null); }

    /** Lo siguiente, en otro sitio: lo apunta, lo cuenta y pone la brújula. */
    public static void go(ServerPlayer p, Plot plot, String beat) {
        INenCapability cap = NenCapabilityProvider.get(p);
        PlotState s = plot.state(cap);
        ServerLevel level = p.server.overworld();
        s.beat(beat);
        s.moveTo(Bounties.somewhere(p, s.isClose()));
        BlockPos from = p.level() == level ? p.blockPosition() : level.getSharedSpawnPos();
        long far = Math.round(Math.hypot(s.spot().getX() - from.getX(), s.spot().getZ() - from.getZ()));
        p.sendSystemMessage(tr("go", plot.tr("goal." + beat), HappeningKind.tr("wind." + Happenings.wind(from, s.spot())), far));
        point(p, plot, s);
        NenCapabilityProvider.sync(p);
    }

    /** Lo siguiente, sin moverse de ahí. */
    public static void stay(ServerPlayer p, Plot plot, String beat) {
        PlotState s = plot.state(NenCapabilityProvider.get(p));
        Compass.forget(p, label(plot, s));
        s.beat(beat);
        if (canPoint(plot, beat)) point(p, plot, s);
        NenCapabilityProvider.sync(p);
    }

    /** Se acaba el capítulo. El siguiente, cuando se tenga el grado y haya pasado un rato. */
    public static void rest(ServerPlayer p, Plot plot) {
        INenCapability cap = NenCapabilityProvider.get(p);
        PlotState s = plot.state(cap);
        Compass.forget(p, label(plot, s));
        s.waitFor(s.chapter() + 1, s.isClose() ? 0 : now(p) + NenConfig.COMMON.plotRest.get() * 1200L);
        if (s.isOver() && cap.getFollowed().equals(MissionLog.Kind.PLOT.id())) cap.setFollowed("");
        NenCapabilityProvider.sync(p);
    }

    public static void point(ServerPlayer p, Plot plot, PlotState s) { Compass.point(p, Level.OVERWORLD, s.spot(), label(plot, s)); }

    /** ¿Hay adónde ir en la parte en la que está? */
    public static boolean canPoint(INenCapability cap) {
        Plot plot = Plot.of(cap);
        return plot != null && plot.state(cap).isOpen() && canPoint(plot, plot.state(cap).beat());
    }

    private static boolean canPoint(Plot plot, String beat) { return plot.script.hasPlace(beat) && !plot.script.follows(beat); }

    private static String label(Plot plot, PlotState s) { return plot.key("goal." + s.beat()); }

    private static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }

    // ── Lo que hace cada botón, y las pruebas ─────────────────────────────────

    public static void handle(ServerPlayer p, String action) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Plot plot = Plot.of(cap);
        if (plot == null) return;
        PlotState s = plot.state(cap);
        if (!s.isOpen()) return;
        if (!action.equals("point")) plot.script.press(p, s, action);
        else if (canPoint(plot, s.beat())) point(p, plot, s);
    }

    public static void jump(ServerPlayer p, int chapter) { jump(p, null, chapter); }

    /** Empieza ese capítulo ahora mismo y con todo a unos pasos, sin mirar el grado. Sin decir cuál, el de su profesión; si no tiene, la primera. */
    public static void jump(ServerPlayer p, @Nullable Plot which, int chapter) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Plot plot = which != null ? which : Plot.of(cap) != null ? Plot.of(cap) : Plot.CARTEL;
        if (Plot.of(cap) != plot) Professions.choose(p, cap, plot.role);
        StoryDialogue.clear(p);
        StoryChoices.clear(p);
        drop(p);
        if (Lost.of(cap).isOpen()) Lost.close(p);
        if (Heists.of(cap).isOpen()) Heists.close(p, false);
        if (Tombs.of(cap).isOpen()) Tombs.close(p);
        if (Clinic.of(cap).isOpen()) Clinic.close(p);
        plot.state(cap).restart(chapter, cap.innate().rebirths());
        NenCapabilityProvider.sync(p);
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
        for (ServerPlayer p : List.copyOf(server.getPlayerList().getPlayers())) {
            tick(p);
            if (server.getTickCount() % 20 == 0) second(p);
        }
    }

    private static void tick(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Plot plot = Plot.of(cap);
        PlotState s = plot == null ? null : plot.state(cap);
        Scene it = NOW.get(p.getUUID());
        if (it != null && (s == null || it.plot != plot || !it.covers(s.beat()))) {
            NOW.remove(p.getUUID());
            it.leave();
            GOING.add(it);
            it = null;
        }
        if (s == null || !s.isOpen() || !plot.script.hasPlace(s.beat())) return;
        ServerLevel level = p.server.overworld();
        BlockPos at = it == null ? s.spot() : it.center();
        double far = p.level() == level && p.isAlive() && !p.isSpectator() ? Math.hypot(at.getX() + 0.5 - p.getX(), at.getZ() + 0.5 - p.getZ()) : Double.MAX_VALUE;
        double see = NenConfig.COMMON.happenSee.get();
        if (it == null && far > see && far < Double.MAX_VALUE && plot.script.follows(s.beat())) {
            at = p.blockPosition();
            s.moveTo(at);
            far = 0;
        }
        if (it == null) {
            if (far > see || !level.isPositionEntityTicking(at)) return;
            // Si la anterior sigue ahí al lado, se recoge ya: no se pone una encima de otra.
            BlockPos here = at;
            GOING.removeIf(old -> {
                boolean near = old.owner.equals(p.getUUID()) && old.at.closerThan(here, LEAVE);
                if (near) old.clean();
                return near;
            });
            it = plot.script.scene(p, s, level);
            if (it != null) NOW.put(p.getUUID(), it);
        } else if (far > see + LEAVE || it.isBroken()) drop(p);
        else it.tick(p, s);
    }

    /** Un segundo más: si es buen momento, suena el Teléfono. */
    private static void second(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Plot plot = Plot.of(cap);
        if (plot == null || !cap.isNenUnlocked() || p.level().dimension() != Level.OVERWORLD) return;
        PlotState s = plot.state(cap);
        int lives = cap.innate().rebirths();
        if (s.isOver()) return;
        if (s.chapter() == 0) {
            s.waitFor(1, now(p) + FIRST);
            s.meet(lives);
            NenCapabilityProvider.sync(p);
            return;
        }
        if (now(p) < s.ready() || !Happenings.isCalm(p, cap) || StoryDialogue.isPlaying(p) || StoryChoices.openTicket(p) != 0 || Speech.isListening(p)) return;
        if (s.isOpen()) {
            if (!plot.script.hasPlace(s.beat())) plot.script.idle(p, s);
            return;
        }
        if (!s.isClose() && Professions.grade(cap) < s.chapter() || !plot.script.canBegin(p)) return;
        if (s.life() != lives) {
            s.meet(lives);
            if (s.chapter() > 1) say(p, plot, null, plot.script.again());
        }
        if (cap.getFollowed().isEmpty()) cap.setFollowed(MissionLog.Kind.PLOT.id());
        plot.script.begin(p, s, s.chapter());
        NenCapabilityProvider.sync(p);
    }

    /** Recoge lo suyo ahora mismo. */
    static void drop(ServerPlayer p) {
        Scene it = NOW.remove(p.getUUID());
        if (it != null) it.clean();
    }

    // ── Sus bloques ───────────────────────────────────────────────────────────

    private static @Nullable Scene at(Level level, BlockPos pos) {
        for (Scene it : NOW.values()) if (it.level == level && it.owns(pos)) return it;
        for (Scene it : GOING) if (it.level == level && it.owns(pos)) return it;
        return null;
    }

    @SubscribeEvent
    public static void onTouch(final PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Scene it = at(p.level(), event.getPos());
        if (it == null) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (event.getHand() == InteractionHand.MAIN_HAND && NOW.get(p.getUUID()) == it && !StoryDialogue.isPlaying(p)) it.touch(p, it.state(p), event.getPos());
    }

    @SubscribeEvent
    public static void onBreak(final BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer p && at(p.level(), event.getPos()) != null) event.setCanceled(true);
    }

    /** Hay noches en las que nadie más se mete. */
    @SubscribeEvent
    public static void onTarget(final LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer p && NOW.get(p.getUUID()) instanceof Scene it && it.isQuiet() && !(event.getEntity() instanceof CastEntity)) event.setCanceled(true);
    }

    // ── Al salir ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) { if (event.getEntity() instanceof ServerPlayer p) drop(p); }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        NOW.values().forEach(Scene::clean);
        GOING.forEach(Scene::clean);
        NOW.clear();
        GOING.clear();
    }
}
