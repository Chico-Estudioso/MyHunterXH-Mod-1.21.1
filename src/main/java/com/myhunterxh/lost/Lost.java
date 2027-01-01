package com.myhunterxh.lost;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.lost.LostState.Step;
import com.myhunterxh.lost.LostState.Trouble;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.SignalPacket;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.voz.LaVoz;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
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
 * Las llamadas del Buscador: alguien se ha perdido, contesta a tres preguntas y hay que dar con él sin brújula. Cuanto más cerca, mejor se le oye. El diseño,
 * en {@code docs/archivados/GUION-LA-VOZ.md}.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Lost {

    /** Las preguntas que da tiempo a hacer. */
    public static final int QUESTIONS = 3;
    /** Las rayas de cobertura. */
    public static final int BARS = 5;
    /** Desde cuántas veces lo lejos que empezó no se oye nada. */
    private static final double SILENCE = 1.25;
    /** Lo de más que hay que alejarse para que se recoja. */
    private static final int LEAVE = 32;

    private static final Map<UUID, Rescue> NOW = new HashMap<>();
    private static final List<Rescue> GOING = new ArrayList<>();
    /** Lo último que se le ha enseñado a cada uno. */
    private static final Map<UUID, SignalPacket> SHOWN = new HashMap<>();

    private Lost() {}

    public static Component tr(String key, Object... args) { return Component.translatable("lost.myhunterxh." + key, args); }

    public static LostState of(INenCapability cap) { return cap.profession().lost(); }
    static LostState of(ServerPlayer p) { return of(NenCapabilityProvider.get(p)); }
    public static @Nullable Rescue scene(ServerPlayer p) { return NOW.get(p.getUUID()); }

    private static NenConfig cfg() { return NenConfig.COMMON; }
    private static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }

    // ── Cuántas, y lo que dan ─────────────────────────────────────────────────

    public static int daily() { return cfg().lostDaily.get(); }

    /** ¿Le pasa Estrada a alguien? Antes tiene que haber encontrado al primero, que es el de la trama. */
    public static boolean canCall(INenCapability cap, long day) { return cap.getHunterRole() == HunterRole.SEEKER && LaVoz.hasStarted(cap) && !of(cap).isOpen() && of(cap).today(day) < daily(); }

    private static double times(INenCapability cap, LostState s) { return (cfg().lostPay.get() + Professions.grade(cap) * cfg().lostPayGrade.get()) * (s.isAided() ? cfg().lostAided.get() : 1); }

    // ── Lo que hace cada botón ────────────────────────────────────────────────

    public static void handle(ServerPlayer p, String action) {
        INenCapability cap = NenCapabilityProvider.get(p);
        LostState s = of(cap);
        if (!cap.isNenUnlocked() || StoryDialogue.isPlaying(p) || StoryChoices.openTicket(p) != 0) return;
        switch (action) {
            case "call" -> { if (canCall(cap, Bounties.day(p.server.overworld()))) offer(p); }
            case "ask" -> { if (canAsk(s)) ask(p); }
            case "aid" -> aid(p);
            case "drop" -> { if (s.isOpen() && isAnyDay(s.caller())) close(p); }
            case "gift" -> { if (canGift(cap, Bounties.day(p.server.overworld()))) LaVoz.gift(p, cap); }
            default -> { }
        }
    }

    /** ¿Le queda algo que preguntarle? A quien ya se conoce no le hace falta. */
    public static boolean canAsk(LostState s) { return s.isOpen() && s.asked() < QUESTIONS && s.caller() != Caller.NORA && s.caller() != Caller.CACHE; }

    /** ¿Es de las que se pueden dejar? Las de la trama, no. */
    public static boolean isAnyDay(Caller who) { return who == Caller.CACHE || Caller.USUAL.contains(who); }

    /** Lo que deja la trama al acabarla, una vez al día. */
    public static boolean canGift(INenCapability cap, long day) { return cap.getHunterRole() == HunterRole.SEEKER && LaVoz.isOver(cap) && !of(cap).isOpen() && of(cap).hasGift(day); }

    public static void given(ServerPlayer p) { of(p).give(Bounties.day(p.server.overworld())); }

    /** Estrada tiene a alguien al Teléfono. */
    private static void offer(ServerPlayer p) {
        LostState s = of(p);
        Caller who = Caller.USUAL.get(p.getRandom().nextInt(Caller.USUAL.size()));
        StoryDialogue.speak(p, List.of(tr("hugo.ring." + (1 + p.getRandom().nextInt(3))), who.tr(s.found(who) == 0 ? "about" : "again")), q -> StoryChoices.ask(q, Cast.HUGO.actor(), Cast.HUGO.label(), tr("offer", who.label()), List.of(
                new StoryChoices.Option("yes", tr("offer.yes"), tr("offer.yes.what")), new StoryChoices.Option("no", tr("offer.no"), CommonComponents.EMPTY)), (r, pick) -> {
            if (pick.equals("yes") && canCall(NenCapabilityProvider.get(r), Bounties.day(r.server.overworld()))) begin(r, who, trouble(r), false);
            else later(r);
        }, () -> later(q)));
    }

    private static void later(ServerPlayer p) { of(p).waitUntil(now(p) + cfg().lostEvery.get() * 1200L); }

    /** Lo que se complica: nada a la primera, y más cuanto más se sabe. */
    private static Trouble trouble(ServerPlayer p) {
        int grade = Professions.grade(NenCapabilityProvider.get(p));
        return p.getRandom().nextInt(6) >= grade + 1 ? Trouble.NONE : Trouble.values()[1 + p.getRandom().nextInt(Trouble.values().length - 1)];
    }

    // ── Al Teléfono ───────────────────────────────────────────────────────────

    /** Esa persona se ha perdido por ahí. {@code close}: a unos pasos, para probar. */
    public static void begin(ServerPlayer p, Caller who, Trouble trouble, boolean close) { begin(p, who, trouble, close, Bounties.somewhere(p, close)); }

    /** Lo mismo, ahí. */
    public static void begin(ServerPlayer p, Caller who, Trouble trouble, boolean close, BlockPos to) {
        INenCapability cap = NenCapabilityProvider.get(p);
        LostState s = of(cap);
        drop(p);
        ServerLevel level = p.server.overworld();
        BlockPos from = p.level() == level ? p.blockPosition() : level.getSharedSpawnPos();
        s.begin(who, trouble, to, Trail.of(level, from, to), (int) Math.hypot(to.getX() - from.getX(), to.getZ() - from.getZ()), close);
        if (who == Caller.NORA || who == Caller.CACHE) search(p); // de ella ya se sabe todo lo que se puede saber
        else StoryDialogue.speak(p, List.of(who.tr("hello")), Lost::ask);
        NenCapabilityProvider.sync(p);
    }

    private static void ask(ServerPlayer p) {
        LostState s = of(p);
        int left = QUESTIONS - s.asked();
        if (!s.isOpen()) return;
        if (left <= 0) {
            search(p);
            return;
        }
        Caller who = s.caller();
        List<StoryChoices.Option> all = new ArrayList<>();
        for (Question q : Question.values()) if (!s.hasAsked(q)) all.add(new StoryChoices.Option(q.id(), q.ask(), CommonComponents.EMPTY));
        StoryChoices.ask(p, who == Caller.VOICE ? "" : who.who.actor(), who.label(), tr("left." + left), all, (r, pick) -> {
            for (Question q : Question.values()) if (q.id().equals(pick)) answer(r, q);
        }, () -> search(p)); // ya preguntará lo que le quede
    }

    private static void answer(ServerPlayer p, Question q) {
        LostState s = of(p);
        if (!s.isOpen() || s.hasAsked(q) || s.asked() >= QUESTIONS) return;
        s.ask(q);
        StoryDialogue.speak(p, List.of(said(s, q)), Lost::ask);
        NenCapabilityProvider.sync(p);
    }

    /** Lo que contesta, con su nombre delante. La voz cuenta los pasos de quien pregunta, de uno en uno. */
    private static Component said(LostState s, Question q) {
        Caller who = s.caller();
        return who.tr("line", q == who.bad ? who.tr("bad") : who == Caller.VOICE && q == Question.STEPS ? who.tr("steps", s.far()) : s.trail().answer(q));
    }

    /** Lo que ha contado hasta ahora, en dos palabras cada cosa. */
    public static Component notes(LostState s) {
        var all = Component.empty();
        for (Question q : Question.values()) if (s.hasAsked(q) && q != s.caller().bad) all.append(all.getSiblings().isEmpty() ? CommonComponents.EMPTY : Component.literal(" · ")).append(s.trail().note(q));
        return all;
    }

    private static void search(ServerPlayer p) {
        LostState s = of(p);
        if (!s.is(Step.ASKING)) return;
        s.search(now(p));
        p.sendSystemMessage(tr(s.caller() == Caller.CACHE ? "go.cache" : "go"));
        NenCapabilityProvider.sync(p);
    }

    /** Que Estrada lo triangule: pone la brújula, y se cobra menos. A la voz no la encuentra ni él; pero si se le pregunta, se le escapa hacia dónde. */
    private static void aid(ServerPlayer p) {
        LostState s = of(p);
        if (!s.is(Step.SEARCHING) || s.isAided()) return;
        if (s.caller().who == Cast.NORA) {
            BlockPos from = p.level().dimension() == Level.OVERWORLD ? p.blockPosition() : p.server.overworld().getSharedSpawnPos();
            StoryDialogue.speak(p, List.of(s.caller().tr("line", tr("wind", HappeningKind.tr("wind." + Happenings.wind(from, s.spot()))))), null);
            return;
        }
        s.aid();
        StoryDialogue.speak(p, List.of(tr("hugo.aid")), null);
        Compass.point(p, Level.OVERWORLD, s.spot(), GOAL);
        NenCapabilityProvider.sync(p);
    }

    private static final String GOAL = "lost.myhunterxh.goal";

    // ── Encontrarlo ───────────────────────────────────────────────────────────

    /** Ya está: sabe volver desde ahí. */
    static void rescued(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        LostState s = of(cap);
        if (!s.isOpen()) return;
        Caller who = s.caller();
        double times = times(cap, s);
        s.count(Bounties.day(p.server.overworld()));
        close(p);
        Happenings.pay(p, times, true);
        Professions.earn(p, HunterRole.SEEKER, cfg().professionFind.get());
        if (who == Caller.NICO) LaVoz.found(p);
    }

    /** Ha abierto el escondrijo. */
    static void opened(ServerPlayer p) {
        close(p);
        StoryDialogue.speak(p, List.of(Caller.CACHE.tr("line", Caller.CACHE.tr("thanks"))), null);
    }

    /** Lo deja correr, o se acaba. */
    public static void close(ServerPlayer p) {
        LostState s = of(p);
        s.close();
        later(p);
        Compass.forget(p, GOAL);
        NenCapabilityProvider.sync(p);
    }

    // ── La cobertura ──────────────────────────────────────────────────────────

    /** De 0 a 100: cuánto se le oye desde ahí. */
    public static int strength(double far, int start) { return (int) Math.clamp(Math.round(100 * (1 - far / (start * SILENCE))), 0, 100); }

    /** Las rayas que son. Siempre hay alguna mientras se oiga algo. */
    public static int bars(int strength) { return strength <= 0 ? 0 : Math.min(BARS, 1 + strength * BARS / 100); }

    /** ¿Se ha quedado sin batería? */
    private static boolean isDead(LostState s, long now) { return s.trouble() == Trouble.BATTERY && now - s.since() > cfg().lostBattery.get() * 20L; }

    private static void signal(ServerPlayer p, LostState s, double far) {
        boolean dead = isDead(s, now(p));
        SignalPacket was = SHOWN.get(p.getUUID()), is = new SignalPacket(far == Double.MAX_VALUE ? 0 : strength(far, s.far()), dead);
        if (!is.equals(was)) {
            SHOWN.put(p.getUUID(), is);
            PacketDistributor.sendToPlayer(p, is);
        }
        if (dead) {
            if (was != null && !was.dead()) StoryDialogue.speak(p, List.of(tr("battery")), null);
            return;
        }
        int bars = bars(is.strength());
        if (bars <= s.heard()) return;
        // De lejos es ruido, y luego se le va entendiendo. Solo lo dice al oírse mejor que nunca.
        if (s.heard() > 0 && !Speech.isListening(p) && !StoryDialogue.isPlaying(p) && s.caller() != Caller.NORA) StoryDialogue.speak(p, List.of(s.caller().tr("line", hears(s.caller(), bars))), null);
        s.hear(bars);
    }

    private static Component hears(Caller who, int bars) {
        return bars >= BARS ? who.tr("near") : tr((who == Caller.CACHE ? "warm." : "hears.") + Math.max(2, bars));
    }

    private static void hush(ServerPlayer p) { if (SHOWN.remove(p.getUUID()) != null) PacketDistributor.sendToPlayer(p, SignalPacket.NONE); }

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
        LostState s = of(p);
        Rescue it = NOW.get(p.getUUID());
        if (it != null && !s.is(Step.SEARCHING)) {
            NOW.remove(p.getUUID());
            it.leave();
            GOING.add(it);
            it = null;
        }
        if (!s.is(Step.SEARCHING)) {
            hush(p);
            return;
        }
        ServerLevel level = p.server.overworld();
        double far = p.level() == level && p.isAlive() && !p.isSpectator() ? Math.hypot(s.spot().getX() + 0.5 - p.getX(), s.spot().getZ() + 0.5 - p.getZ()) : Double.MAX_VALUE;
        if (p.tickCount % 10 == 0) signal(p, s, far);
        double see = cfg().lostSee.get();
        if (it == null) {
            if (far > see || !level.isPositionEntityTicking(s.spot())) return;
            if (!s.caller().isThere()) {
                BlockPos at = s.spot();
                Caller who = s.caller();
                close(p);
                LaVoz.arrived(p, who, at);
                return;
            }
            GOING.removeIf(old -> {
                boolean near = old.owner.equals(p.getUUID()) && old.center().closerThan(s.spot(), LEAVE);
                if (near) old.clean();
                return near;
            });
            NOW.put(p.getUUID(), new Rescue(p, s, level));
        } else if (far > see + LEAVE && !it.isFighting() || far == Double.MAX_VALUE || it.isBroken()) drop(p);
        else it.tick(p);
    }

    /** De vez en cuando, suena el Teléfono. */
    private static void second(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (of(cap).is(Step.ASKING) && !StoryDialogue.isPlaying(p) && StoryChoices.openTicket(p) == 0 && !Speech.isListening(p)) { // se cortó: se le vuelve a preguntar
            ask(p);
            return;
        }
        if (p.level().dimension() != Level.OVERWORLD || !canCall(cap, Bounties.day(p.server.overworld())) || LaVoz.isBusy(cap)) return;
        LostState s = of(cap);
        if (s.next() == 0) later(p);
        if (now(p) < s.next() || !Happenings.isCalm(p, cap) || StoryDialogue.isPlaying(p) || StoryChoices.openTicket(p) != 0 || Speech.isListening(p)) return;
        later(p);
        offer(p);
    }

    static void drop(ServerPlayer p) {
        Rescue it = NOW.remove(p.getUUID());
        if (it != null) it.clean();
    }

    // ── Sus bloques ───────────────────────────────────────────────────────────

    private static boolean owns(Level level, BlockPos pos) {
        for (Rescue it : NOW.values()) if (it.level == level && it.owns(pos)) return true;
        for (Rescue it : GOING) if (it.level == level && it.owns(pos)) return true;
        return false;
    }

    @SubscribeEvent
    public static void onTouch(final PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !owns(p.level(), event.getPos())) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        Rescue it = NOW.get(p.getUUID());
        if (event.getHand() == InteractionHand.MAIN_HAND && it != null && it.owns(event.getPos()) && !StoryDialogue.isPlaying(p)) it.touch(p, event.getPos());
    }

    @SubscribeEvent
    public static void onBreak(final BlockEvent.BreakEvent event) { if (event.getPlayer() instanceof ServerPlayer p && owns(p.level(), event.getPos())) event.setCanceled(true); }

    // ── Al salir ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        drop(p);
        SHOWN.remove(p.getUUID());
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        NOW.values().forEach(Rescue::clean);
        GOING.forEach(Rescue::clean);
        NOW.clear();
        GOING.clear();
        SHOWN.clear();
    }
}
