package com.myhunterxh.tomb;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.TombPacket;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.caja.SiempreLlegaAntes;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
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
 * Las tumbas del Cazador de Tesoros: un mapa al día, partido en tres. Con dos trozos se sabe la zona; el tercero sale de los cofres con dueño y dice dónde está
 * la puerta. Dentro, toda trampa se puede ver antes de pisarla. El guion, en {@code docs/archivados/GUION-SIEMPRE-LLEGA-ANTES.md}.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Tombs {

    private static final String ZONE = "tomb.myhunterxh.goal.zone", DOOR = "tomb.myhunterxh.goal.door";
    /** Lo de más que hay que alejarse para que se recoja. */
    private static final int LEAVE = 40;
    /** Cuánto se busca la puerta por la zona antes de que Lance encuentre el trozo que faltaba, en ticks, y cómo de cerca hay que estar para que cuente. */
    private static final int LOOKS = 2400;
    private static final double THERE = 56;
    private static final int ASKS = 3, DONES = 3;

    private static final Map<UUID, Dig> NOW = new HashMap<>();
    private static final List<Dig> GOING = new ArrayList<>();
    /** Lo último que se le ha enseñado a cada uno, y lo que lleva buscando la puerta. */
    private static final Map<UUID, TombPacket> SHOWN = new HashMap<>();
    private static final Map<UUID, Integer> LOOKING = new HashMap<>();

    private Tombs() {}

    public static MutableComponent tr(String key, Object... args) { return Component.translatable("tomb.myhunterxh." + key, args); }

    public static TombState of(INenCapability cap) { return cap.profession().tomb(); }
    static TombState of(ServerPlayer p) { return of(NenCapabilityProvider.get(p)); }
    public static @Nullable Dig dig(ServerPlayer p) { return NOW.get(p.getUUID()); }

    /** Lo que se dice cuando salta una. */
    public static Component sprung(Tomb.Why why, int way) { return tr("sprung." + why.name().toLowerCase(java.util.Locale.ROOT) + "." + (1 + way)); }

    private static NenConfig cfg() { return NenConfig.COMMON; }
    private static long day(ServerPlayer p) { return Bounties.day(p.server.overworld()); }

    // ── Cuántas, y lo que dan ─────────────────────────────────────────────────

    public static int daily() { return cfg().tombDaily.get(); }

    /** ¿Le da Lance un mapa? Antes tiene que haber pasado la primera, que es la de la trama. Mientras haya un capítulo a medias, van a esa. */
    public static boolean canAsk(INenCapability cap, long day) { return cap.getHunterRole() == HunterRole.TREASURE && SiempreLlegaAntes.hasKey(cap) && !SiempreLlegaAntes.isBusy(cap) && !of(cap).isOpen() && of(cap).today(day) < daily(); }

    private static double times(INenCapability cap, TombState s, boolean clean) {
        return (cfg().tombPay.get() + Professions.grade(cap) * cfg().tombPayGrade.get()) * (s.isBig() ? cfg().tombBig.get() : 1) * (clean ? cfg().tombClean.get() : 1);
    }

    // ── Lo que hace cada botón ────────────────────────────────────────────────

    public static void handle(ServerPlayer p, String action) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!cap.isNenUnlocked() || StoryDialogue.isPlaying(p) || StoryChoices.openTicket(p) != 0) return;
        switch (action) {
            case "ask" -> { if (canAsk(cap, day(p))) ask(p, cap); }
            case "drop" -> { if (of(cap).isOpen()) close(p); }
            case "point" -> { if (of(cap).isOpen()) point(p, of(cap)); }
            default -> { }
        }
    }

    private static void ask(ServerPlayer p, INenCapability cap) {
        boolean big = Professions.grade(cap) >= cfg().tombBigFrom.get() && p.getRandom().nextDouble() < cfg().tombBigChance.get();
        begin(p, Bounties.somewhere(p, false), p.getRandom().nextLong() >>> 8, big ? 5 : 3);
    }

    /** Ahí, esa. Con un trozo guardado, el mapa sale entero. */
    public static void begin(ServerPlayer p, BlockPos door, long seed, int rooms) {
        TombState s = of(p);
        drop(p);
        LOOKING.remove(p.getUUID());
        boolean whole = s.spare() > 0;
        double a = p.getRandom().nextDouble() * Math.PI * 2, far = cfg().tombZone.get() * (0.4 + 0.6 * p.getRandom().nextDouble());
        s.begin(seed, door, door.offset((int) Math.round(Math.cos(a) * far), 0, (int) Math.round(Math.sin(a) * far)), rooms, whole ? TombState.PIECES : TombState.PIECES - 1);
        if (whole) s.useSpare();
        s.count(day(p));
        BlockPos from = p.level().dimension() == Level.OVERWORLD ? p.blockPosition() : p.server.overworld().getSharedSpawnPos(), to = whole ? s.door() : s.zone();
        p.sendSystemMessage(tr(whole ? "go.door" : "go.zone", HappeningKind.tr("wind." + Happenings.wind(from, to)), Math.round(Math.hypot(to.getX() - from.getX(), to.getZ() - from.getZ()))));
        point(p, s);
        StoryDialogue.speak(p, List.of(tr(whole ? "ask.whole" : "ask." + (1 + p.getRandom().nextInt(ASKS)))), null);
        NenCapabilityProvider.sync(p);
    }

    /** Para probar: una ahí mismo, con el mapa entero. {@code note}, de las que traen un papel, que solo salen al acabar la trama. */
    public static boolean demo(ServerPlayer p, boolean big, boolean note) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (p.level().dimension() != Level.OVERWORLD || SiempreLlegaAntes.isBusy(cap)) return false;
        if (cap.getHunterRole() != HunterRole.TREASURE) Professions.choose(p, cap, HunterRole.TREASURE);
        if (note && !SiempreLlegaAntes.isOver(cap)) SiempreLlegaAntes.finished(cap);
        of(cap).keep(Integer.MAX_VALUE);
        long seed = p.getRandom().nextLong() >>> 8;
        begin(p, Bounties.somewhere(p, true), note ? seed & ~1L : seed | 1L, big ? 5 : 3);
        return true;
    }

    private static void point(ServerPlayer p, TombState s) {
        Compass.forget(p, ZONE);
        Compass.point(p, Level.OVERWORLD, s.isWhole() ? s.door() : s.zone(), s.isWhole() ? DOOR : ZONE);
    }

    /** Ha vaciado un cofre con dueño: dentro había un trozo de mapa. */
    public static void found(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (cap.getHunterRole() != HunterRole.TREASURE || !SiempreLlegaAntes.hasKey(cap)) return;
        TombState s = of(cap);
        if (s.isOpen() && !s.isWhole()) {
            s.piece();
            if (!NOW.containsKey(p.getUUID())) point(p, s);
            p.sendSystemMessage(tr("piece"));
        } else if (s.spare() < cfg().tombSpare.get()) {
            s.keep(cfg().tombSpare.get());
            p.sendSystemMessage(tr("spare", s.spare()));
        } else return;
        p.playNotifySound(ModSounds.vanilla("item.book.page_turn"), SoundSource.PLAYERS, 1, 0.8F);
        NenCapabilityProvider.sync(p);
    }

    /** ¿Está buscando la puerta por la zona y no da con ella? Para no dejarle dando vueltas, Lance encuentra el trozo que faltaba. */
    private static void look(ServerPlayer p, TombState s) {
        if (s.isWhole() || Math.hypot(s.zone().getX() - p.getX(), s.zone().getZ() - p.getZ()) > THERE || LOOKING.merge(p.getUUID(), 1, Integer::sum) < LOOKS) return;
        LOOKING.remove(p.getUUID());
        s.piece();
        point(p, s);
        StoryDialogue.speak(p, List.of(tr("lent")), null);
        NenCapabilityProvider.sync(p);
    }

    // ── Cómo acaba ────────────────────────────────────────────────────────────

    private static void done(ServerPlayer p, TombState s, Dig it) {
        INenCapability cap = NenCapabilityProvider.get(p);
        boolean clean = it.tomb.sprung() == 0;
        double times = times(cap, s, clean);
        s.won(clean);
        close(p);
        Happenings.pay(p, times, true);
        Professions.earn(p, HunterRole.TREASURE, cfg().professionFind.get());
        StoryDialogue.speak(p, List.of(tr(clean ? "done.clean" : "done." + (1 + p.getRandom().nextInt(DONES)))), null);
        p.playNotifySound(ModSounds.vanilla("ui.toast.challenge_complete"), SoundSource.PLAYERS, 0.5F, 1.2F);
    }

    public static void close(ServerPlayer p) {
        of(p).close();
        LOOKING.remove(p.getUUID());
        Compass.forget(p, ZONE);
        Compass.forget(p, DOOR);
        NenCapabilityProvider.sync(p);
    }

    /** Lo que se ve en el panel, también en las de la trama. Null, nada. */
    public static void show(ServerPlayer p, @Nullable TombPacket is) {
        TombPacket was = is == null ? SHOWN.remove(p.getUUID()) : SHOWN.put(p.getUUID(), is);
        if (is == null ? was != null : !is.equals(was)) PacketDistributor.sendToPlayer(p, is == null ? TombPacket.NONE : is);
    }

    // ── En marcha ─────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(final ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        GOING.removeIf(it -> !it.fades());
        for (ServerPlayer p : List.copyOf(server.getPlayerList().getPlayers())) tick(p);
    }

    private static void tick(ServerPlayer p) {
        TombState s = of(p);
        Dig it = NOW.get(p.getUUID());
        if (!s.isOpen()) {
            if (it != null) {
                NOW.remove(p.getUUID());
                it.leave();
                GOING.add(it);
            }
            if (!SiempreLlegaAntes.isInside(p)) show(p, null);
            return;
        }
        ServerLevel level = p.server.overworld();
        BlockPos at = it == null ? s.door() : it.center();
        double far = p.level() == level && p.isAlive() && !p.isSpectator() ? Math.hypot(at.getX() + 0.5 - p.getX(), at.getZ() + 0.5 - p.getZ()) : Double.MAX_VALUE, see = cfg().happenSee.get();
        if (it == null) {
            if (far <= see && level.isPositionEntityTicking(at) && Tomb.isFree(p.getUUID(), level, at)) {
                // Las que se estén yendo por aquí, primero: no se pone una encima de otra.
                GOING.removeIf(old -> {
                    boolean near = old.owner.equals(p.getUUID());
                    if (near) old.clean();
                    return near;
                });
                NOW.put(p.getUUID(), new Dig(p, s, level));
            }
            if (far < Double.MAX_VALUE) look(p, s);
        } else if (far > see + LEAVE) drop(p);
        else if (it.tick(p, s)) done(p, s, it);
        else if (it.zone() == TombPlan.Zone.OUT) look(p, s);
    }

    /** La recoge ahora mismo. Lo que lleve hecho se queda apuntado. */
    private static void drop(ServerPlayer p) {
        Dig it = NOW.remove(p.getUUID());
        if (it != null) it.clean();
    }

    // ── Sus bloques ───────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTouch(final PlayerInteractEvent.RightClickBlock event) {
        Tomb it = event.getEntity() instanceof ServerPlayer ? Tomb.at(event.getLevel(), event.getPos()) : null;
        if (it == null) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (event.getHand() == InteractionHand.MAIN_HAND) it.touch((ServerPlayer) event.getEntity(), event.getPos());
    }

    /** Ni un cubo: lo que se eche dentro se iría con ella. */
    @SubscribeEvent
    public static void onPour(final PlayerInteractEvent.RightClickItem event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getItemStack().getItem() instanceof BucketItem && isInside(event.getLevel(), p.blockPosition())) event.setCanceled(true);
    }

    private static boolean isInside(Object level, BlockPos pos) { return level instanceof Level l && Tomb.at(l, pos) != null; }

    @SubscribeEvent
    public static void onBreak(final BlockEvent.BreakEvent event) { if (isInside(event.getLevel(), event.getPos())) event.setCanceled(true); }

    @SubscribeEvent
    public static void onPlace(final BlockEvent.EntityPlaceEvent event) { if (isInside(event.getLevel(), event.getPos())) event.setCanceled(true); }

    /** Un papel o la bola de una tumba que ya no está, que vuelve del disco. */
    @SubscribeEvent
    public static void onJoin(final EntityJoinLevelEvent event) {
        Entity who = event.getEntity();
        if (!event.getLevel().isClientSide() && event.loadedFromDisk() && Show.isPassing(who)) event.setCanceled(true);
    }

    // ── Al salir ──────────────────────────────────────────────────────────────

    /** Antes de que se guarde: quien se va desde dentro vuelve a la puerta. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        drop(p);
        SHOWN.remove(p.getUUID());
        LOOKING.remove(p.getUUID());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onStopping(final ServerStoppingEvent event) {
        NOW.clear();
        GOING.clear();
        SHOWN.clear();
        LOOKING.clear();
        Tomb.closeAll();
    }
}
