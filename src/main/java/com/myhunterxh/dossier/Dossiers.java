package com.myhunterxh.dossier;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.DossierState.Step;
import com.myhunterxh.dossier.Rogue.Clue;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.mission.Missions;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.plot.fase.LaFaseQueQuitaron;
import com.myhunterxh.profession.Professions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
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

/**
 * Los expedientes del Cazador: cuáles se pueden abrir, por dónde se va y lo que pagan. En un cartel se busca a alguien; aquí se sabe quién es, y lo que falta es
 * cómo se le gana. El diseño, en {@code docs/archivados/GUION-LA-FASE-QUE-QUITARON.md}.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Dossiers {

    /** Lo de más que hay que alejarse para que se recoja. */
    private static final int LEAVE = 32;
    /** Lo que mide el día en que se puede poner el sol. */
    private static final long DUSK = 13_000, DAWN = 23_000;

    private static final Map<UUID, Stage> NOW = new HashMap<>();
    private static final Map<UUID, Step> STEPS = new HashMap<>();
    private static final List<Stage> GOING = new ArrayList<>();

    private Dossiers() {}

    public static Component tr(String key, Object... args) { return Component.translatable("dossier.myhunterxh." + key, args); }

    public static DossierState of(INenCapability cap) { return cap.profession().dossier(); }
    static DossierState of(ServerPlayer p) { return of(NenCapabilityProvider.get(p)); }
    public static @Nullable Stage scene(ServerPlayer p) { return NOW.get(p.getUUID()); }

    /** Las huellas que quedan por leer ahí, si es donde peleó. */
    public static List<Vec3> traces(Stage it) { return it instanceof Lead l ? l.traces() : List.of(); }

    public static boolean isNight(Level level) {
        long hour = level.getDayTime() % 24_000L;
        return hour >= DUSK && hour < DAWN;
    }

    // ── Qué se puede abrir ────────────────────────────────────────────────────

    /** Por qué no puede abrir ese, o null si puede. */
    public static @Nullable Component refusal(INenCapability cap, Rogue who, long day) {
        if (who.isLast() && !LaFaseQueQuitaron.isOver(cap)) return tr("after_plot");
        if (who.grade > 1 && Professions.gradeIn(cap, HunterRole.HUNTER) < who.grade) return tr("locked", Professions.roman(who.grade));
        long wait = of(cap).beaten(who) == 0 ? 0 : of(cap).last(who) + NenConfig.COMMON.dossierRest.get() - day;
        return wait > 0 ? tr("resting", wait) : null;
    }

    /** La primera vez es él; después, alguien que se ha aprendido su regla, y cada vez mejor. */
    public static int danger(INenCapability cap, Rogue who) { return Math.min(5, who.danger + Math.min(2, of(cap).beaten(who))); }

    public static Component name(INenCapability cap, Rogue who) { return of(cap).beaten(who) == 0 ? who.label() : tr("copy", who.label()); }

    public static Missions.Pay worth(INenCapability cap, Rogue who) {
        Missions.Pay pay = Missions.pay(cap, "caza", "");
        double times = times(cap, who);
        return new Missions.Pay((int) Math.round(pay.xp() * times), (int) Math.round(pay.jenny() * times), (int) Math.round(pay.reputation() * times), List.of());
    }

    private static double times(INenCapability cap, Rogue who) { return NenConfig.COMMON.dossierPay.get() + danger(cap, who) * NenConfig.COMMON.dossierPayDanger.get(); }

    /** Los puntos de Cazador que da. */
    public static int points(INenCapability cap, Rogue who) { return danger(cap, who) + 2; }

    // ── Lo que hace cada botón ────────────────────────────────────────────────

    public static void handle(ServerPlayer p, String action) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!cap.isNenUnlocked()) return;
        DossierState s = of(cap);
        if (action.startsWith("open:") && !s.isOpen()) {
            Rogue who = Rogue.byId(action.substring(5));
            if (who != null && refusal(cap, who, Bounties.day(p.server.overworld())) == null) begin(p, who, false);
        } else if (!s.isOpen()) return;
        else switch (action) {
            case "point" -> { if (s.step() != Step.READY) point(p, s); }
            case "drop" -> {
                p.sendSystemMessage(tr("dropped", name(cap, s.rogue())));
                close(p, s);
            }
            case "bait:day", "bait:night" -> bait(p, s, action.endsWith("night"));
            default -> { }
        }
    }

    /** Abre ese expediente. {@code close}: todo a unos pasos, para probar. */
    public static void begin(ServerPlayer p, Rogue who, boolean close) {
        INenCapability cap = NenCapabilityProvider.get(p);
        DossierState s = of(cap);
        if (s.isOpen()) close(p, s);
        s.begin(who, close);
        if (cap.getFollowed().isEmpty()) cap.setFollowed(MissionLog.Kind.DOSSIER.id());
        p.sendSystemMessage(tr("began", name(cap, who)));
        advance(p, s, Step.FIELD);
    }

    /** Se ha aprendido lo de esa parada. */
    static void learn(ServerPlayer p, Clue clue) {
        DossierState s = of(p);
        if (!s.isOpen() || s.knows(clue)) return;
        s.learn(clue);
        p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, 1);
        p.sendSystemMessage(tr("learnt", s.rogue().rule(clue)));
        advance(p, s, s.step() == Step.FIELD ? Step.SURVIVOR : s.step() == Step.SURVIVOR ? Step.CREW : Step.READY);
    }

    private static void advance(ServerPlayer p, DossierState s, Step to) {
        if (s.isOpen()) Compass.forget(p, label(s));
        if (to == Step.READY) {
            s.go(to, p.blockPosition());
            p.sendSystemMessage(tr("go.ready"));
        } else {
            ServerLevel level = p.server.overworld();
            s.go(to, Bounties.somewhere(p, s.isClose()));
            BlockPos from = p.level() == level ? p.blockPosition() : level.getSharedSpawnPos();
            long far = Math.round(Math.hypot(s.spot().getX() - from.getX(), s.spot().getZ() - from.getZ()));
            p.sendSystemMessage(tr("go." + to.id(), HappeningKind.tr("wind." + Happenings.wind(from, s.spot())), far));
            point(p, s);
        }
        NenCapabilityProvider.sync(p);
    }

    private static void point(ServerPlayer p, DossierState s) { Compass.point(p, Level.OVERWORLD, s.spot(), label(s)); }

    private static String label(DossierState s) { return "dossier.myhunterxh.goal." + s.step().id(); }

    // ── El cebo ───────────────────────────────────────────────────────────────

    /** Por qué no se puede poner el cebo donde está, o null si se puede. */
    static @Nullable Component noBait(ServerPlayer p, DossierState s, boolean night) {
        if (p.level() != p.server.overworld()) return tr("bait.away");
        if (s.rogue().hour == Rogue.Hour.NIGHT && !night) return tr("bait.night_only", s.rogue().label());
        BlockPos at = p.blockPosition();
        boolean room = p.level().getBlockState(at).canBeReplaced() && p.level().getBlockState(at.above()).canBeReplaced()
                && p.level().getBlockState(at.below()).isFaceSturdy(p.level(), at.below(), Direction.UP);
        return room ? null : tr("bait.no_room");
    }

    private static void bait(ServerPlayer p, DossierState s, boolean night) {
        Component why = noBait(p, s, night);
        if (why != null) {
            p.displayClientMessage(why, true);
            return;
        }
        Compass.forget(p, label(s));
        drop(p);
        s.set(p.blockPosition(), night, p.server.overworld().getGameTime());
        point(p, s);
        p.sendSystemMessage(tr(night ? "bait.night" : "bait.day", s.rogue().label(), NenConfig.COMMON.dossierPrepare.get()));
        NenCapabilityProvider.sync(p);
    }

    /** Se da por sabidas las primeras pistas, para probar. */
    public static void skip(ServerPlayer p, int known) { for (int i = 0; i < known; i++) learn(p, Clue.values()[i]); }

    /** El cebo aquí mismo y viene ya, para probar. */
    public static void lure(ServerPlayer p) {
        DossierState s = of(p);
        if (!s.isOpen()) return;
        for (Clue c : Clue.values()) s.learn(c);
        Compass.forget(p, label(s));
        drop(p);
        s.set(p.blockPosition(), isNight(p.level()), p.server.overworld().getGameTime() - NenConfig.COMMON.dossierPrepare.get() * 20L);
        NenCapabilityProvider.sync(p);
    }

    // ── Cómo acaba ────────────────────────────────────────────────────────────

    /** Se va: porque ha podido con quien lo buscaba, o porque se ha quedado solo. Se sigue sabiendo lo mismo, y hace falta otro cebo. */
    static void slipped(ServerPlayer p) {
        DossierState s = of(p);
        if (s.step() != Step.SET) return;
        p.sendSystemMessage(tr("slipped", name(NenCapabilityProvider.get(p), s.rogue())));
        Step back = s.before();
        Compass.forget(p, label(s));
        if (back == Step.READY) {
            s.go(back, p.blockPosition());
            NenCapabilityProvider.sync(p);
        } else advance(p, s, back);
    }

    static void beaten(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        DossierState s = of(cap);
        Rogue who = s.rogue();
        if (who == null) return;
        p.sendSystemMessage(tr("beaten", name(cap, who)));
        double times = times(cap, who);
        int points = points(cap, who);
        close(p, s);
        s.count(Bounties.day(p.server.overworld()));
        Happenings.pay(p, times, true);
        Professions.earn(p, HunterRole.HUNTER, points);
        NenCapabilityProvider.sync(p);
    }

    private static void close(ServerPlayer p, DossierState s) {
        Compass.forget(p, label(s));
        s.close();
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
        for (ServerPlayer p : List.copyOf(server.getPlayerList().getPlayers())) tick(p);
    }

    private static void tick(ServerPlayer p) {
        DossierState s = of(p);
        Stage it = NOW.get(p.getUUID());
        if (it != null && STEPS.get(p.getUUID()) != s.step()) {
            NOW.remove(p.getUUID());
            if (it instanceof Ambush) it.clean();
            else {
                it.leave();
                GOING.add(it);
            }
            it = null;
        }
        if (!s.isOpen() || s.step() == Step.READY) return;
        ServerLevel level = p.server.overworld();
        double far = p.level() == level && p.isAlive() && !p.isSpectator() ? Math.sqrt(s.spot().distToCenterSqr(p.position())) : Double.MAX_VALUE;
        double see = NenConfig.COMMON.happenSee.get();
        if (it == null) {
            if (far > see || !level.isPositionEntityTicking(s.spot())) return;
            GOING.removeIf(old -> {
                boolean near = old.owner.equals(p.getUUID()) && old.center().closerThan(s.spot(), LEAVE);
                if (near) old.clean();
                return near;
            });
            it = s.step() == Step.SET ? new Ambush(p, s, level) : new Lead(p, s, level);
            NOW.put(p.getUUID(), it);
            STEPS.put(p.getUUID(), s.step());
        } else if (it instanceof Ambush a) {
            // Se cuenta desde quien pelea, no desde el cebo: a golpes se van alejando los dos y eso no es dejarlo escapar
            if (a.isFighting() && far > NenConfig.COMMON.dossierLost.get() && (far == Double.MAX_VALUE || a.away(p) > NenConfig.COMMON.dossierLost.get())) {
                drop(p);
                slipped(p);
            } else if (far > see + LEAVE && !a.isFighting() || a.isBroken()) drop(p);
            else a.tick(p, s);
        } else if (far > see + LEAVE && !it.isFighting() || far == Double.MAX_VALUE || it.isBroken()) drop(p);
        else ((Lead) it).tick(p, s);
    }

    /** Recoge lo suyo ahora mismo. */
    static void drop(ServerPlayer p) {
        Stage it = NOW.remove(p.getUUID());
        if (it != null) it.clean();
    }

    // ── Sus bloques ───────────────────────────────────────────────────────────

    private static @Nullable Stage at(Level level, BlockPos pos) {
        for (Stage it : NOW.values()) if (it.level == level && it.owns(pos)) return it;
        for (Stage it : GOING) if (it.level == level && it.owns(pos)) return it;
        return null;
    }

    @SubscribeEvent
    public static void onTouch(final PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Stage it = at(p.level(), event.getPos());
        if (it == null) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (event.getHand() != InteractionHand.MAIN_HAND || NOW.get(p.getUUID()) != it) return;
        if (it instanceof Ambush a) a.touch(p, of(p));
        else if (it instanceof Lead l) l.touch(p, of(p));
    }

    @SubscribeEvent
    public static void onBreak(final BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer p && at(p.level(), event.getPos()) != null) event.setCanceled(true);
    }

    // ── Al salir ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) { if (event.getEntity() instanceof ServerPlayer p) drop(p); }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        NOW.values().forEach(Stage::clean);
        GOING.forEach(Stage::clean);
        NOW.clear();
        GOING.clear();
    }
}
