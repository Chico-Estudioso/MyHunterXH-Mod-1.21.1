package com.myhunterxh.mentor.meet;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.post.Affair;
import com.myhunterxh.mentor.post.Post;
import com.myhunterxh.mentor.post.PostState;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.phone.GonStory;
import com.myhunterxh.story.FirstStep;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Cómo se conoce a un instructor: alguien te habla de él, la brújula te lleva a su sitio, te pide algo y, si lo haces, te enseña y te da su número. Aquí está
 * quién habla de quién, a quién se va a ver y el encuentro en marcha, que es uno por persona. Lo que pide cada uno es un {@link Errand}.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Meetings {

    /** Cómo se monta el encuentro de cada uno. Quien no está aquí conserva su prueba de siempre y solo hay que encontrarle ({@link Passing}). */
    private static final Map<Teacher, Maker> MAKERS = Map.ofEntries(
            Map.entry(Teacher.GON, GonErrand::new), Map.entry(Teacher.KILLUA, KilluaErrand::new), Map.entry(Teacher.LEORIO, LeorioErrand::new),
            Map.entry(Teacher.KURAPIKA, KurapikaErrand::new), Map.entry(Teacher.ILLUMI, IllumiErrand::new), Map.entry(Teacher.PAIRO, PairoErrand::new),
            Map.entry(Teacher.BISCUIT, BiscuitErrand::new), Map.entry(Teacher.SHIZUKU, ShizukuErrand::new), Map.entry(Teacher.KORTOPI, KortopiErrand::new),
            Map.entry(Teacher.MOREL, MorelErrand::new), Map.entry(Teacher.GING, GingErrand::new), Map.entry(Teacher.MACHI, MachiErrand::new),
            Map.entry(Teacher.KALLUTO, KallutoErrand::new), Map.entry(Teacher.NOBUNAGA, NobunagaErrand::new), Map.entry(Teacher.MELODY, MelodyErrand::new),
            Map.entry(Teacher.KOMONRRA, KomonrraErrand::new), Map.entry(Teacher.KUIN_LILA, KuinLilaErrand::new), Map.entry(Teacher.PORPORONCHO_SHARP, PorporonchoErrand::new),
            Map.entry(Teacher.QUILATE, QuilateErrand::new), Map.entry(Teacher.VIRSICAL, VirsicalErrand::new), Map.entry(Teacher.RONOBAN, RonobanErrand::new),
            Map.entry(Teacher.SOSTA, SostaErrand::new), Map.entry(Teacher.INFERNAL, InfernalErrand::new));

    @FunctionalInterface
    interface Maker { Meeting make(ServerPlayer p, ServerLevel level, BlockPos at, Teacher teacher); }

    /** Lo de más que hay que alejarse para que se recoja. */
    private static final int LEAVE = 32;
    /** A cuántos bloques se pone un encargo cuando se le pide a quien ya se tiene delante. */
    private static final int ASIDE = 14;
    /** De noche, en horas de Minecraft. */
    private static final long DUSK = 13500, DAWN = 23000;

    private static final Map<UUID, Meeting> NOW = new HashMap<>();
    private static final List<Meeting> GOING = new ArrayList<>();
    /** Segundos que lleva alguien en casa de quien espera un recado sin que haya nadie. */
    private static final Map<UUID, Integer> EMPTY = new HashMap<>();
    /** Cuántos son demasiados, y desde dónde se cuentan. */
    private static final int PATIENCE = 8;
    private static final double INSIDE = 24;
    /** Segundos hasta que Gon vuelva a llamar. */
    private static final Map<UUID, Integer> RINGS = new HashMap<>();

    private Meetings() {}

    public static Component tr(String key, Object... args) { return Component.translatable("meet.myhunterxh." + key, args); }

    public static @Nullable Meeting of(ServerPlayer p) { return NOW.get(p.getUUID()); }

    // ── Consultar (servidor y cliente) ────────────────────────────────────────

    /** Quien enseña a los de su tipo desde el principio, o null si aún no se sabe cuál es. */
    public static @Nullable Teacher first(INenCapability cap) {
        return Arrays.stream(Teacher.values()).filter(t -> t.rank() == MentorRank.PRINCIPIANTE && t.type() == cap.getNenType()).findFirst().orElse(null);
    }

    /** ¿Aún no le ha enseñado nadie? Mientras tanto, los seis primeros esperan junto a un Puesto. */
    public static boolean isStarting(INenCapability cap) { return cap.getUnlockedUmbrellas().isEmpty(); }

    /** ¿Tiene sentido ir a verle? A quien ya se conoce, o ya ha enseñado, no. */
    public static boolean canGo(INenCapability cap, Teacher t) {
        return t.gate != Teacher.Gate.BOSS && !(t.trial == Teacher.Trial.ERRAND ? Bonds.passed(cap, t) : Bonds.knows(cap, t));
    }

    /** Dónde está. Mientras no se sepa ningún Hatsu, los seis primeros no están en su sitio de siempre. */
    public static Component where(INenCapability cap, Teacher t) { return t.rank() == MentorRank.PRINCIPIANTE && isStarting(cap) ? tr(t.id + ".near") : t.where(); }

    /** ¿Está hecho lo que pide? Quien diga que tiene encargo y no lo tenga se quedaría sin enseñar: lo mira {@code MeetTests}. */
    public static boolean isBuilt(Teacher t) { return MAKERS.containsKey(t); }

    /** ¿Le debe dinero? Solo cobra uno. */
    public static boolean owes(INenCapability cap, Teacher t) { return t == Teacher.ILLUMI && cap.meet().debt() > 0; }

    // ── De quién le hablan ────────────────────────────────────────────────────

    /** Le han hablado de alguien a quien no conoce. Lo que se dice lo dice quien habla. */
    public static void hear(ServerPlayer p, INenCapability cap, Teacher t, String from) {
        if (canGo(cap, t) && !Bonds.knows(cap, t) && cap.meet().hear(t, from)) NenCapabilityProvider.sync(p);
    }

    /** Ya tiene su número, o ya le ha enseñado: deja de ser alguien a quien ir a ver. Su encargo, si lo hay, sigue hasta el final. */
    public static void met(ServerPlayer p, INenCapability cap, Teacher t) {
        MeetState s = cap.meet();
        s.forget(t);
        arrived(p, t);
        if (s.is(t) && !s.at(MeetState.Step.DONE) && !canGo(cap, t)) s.clear();
    }

    /** Le saluda uno que vive ahí, sin haber ido a verle. */
    public static void greet(ServerPlayer p, INenCapability cap, Teacher t) {
        if (Bonds.refusal(p, cap, t) != null) return;
        if (t.trial != Teacher.Trial.ERRAND || Bonds.passed(cap, t)) Bonds.meet(p, cap, t);
        Teacher own = first(cap);
        if (!isStarting(cap) || own == null || own == t || cap.meet().isTold()) return;
        cap.meet().tell();
        Bonds.say(p, t, "yours", own.display());
        hear(p, cap, own, t.id);
    }

    // ── Ir a verle ────────────────────────────────────────────────────────────

    /** Va a verle: elige dónde está, pone la brújula y lo cuenta. Si ya iba, solo vuelve a poner la brújula. Cambiar de idea no cuesta nada. */
    public static void go(ServerPlayer p, Teacher t) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (canGo(cap, t)) begin(p, cap, t, null, false);
    }

    /** Lo mismo, con quien ya se tiene delante: si está en su casa, lo suyo es ahí mismo; si no, al lado. */
    public static void go(ServerPlayer p, Teacher t, BlockPos from) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!canGo(cap, t)) return;
        boolean here = t == Teacher.ILLUMI || p.level() == p.server.overworld() && Places.isHome(p, p.serverLevel(), from, t);
        begin(p, cap, t, t == Teacher.ILLUMI ? p.blockPosition() : here ? from : from.relative(p.getDirection().getClockWise(), ASIDE), false);
    }

    /** Lo pone a unos pasos, aunque ya le conozca. Es lo que hace la orden de pruebas. */
    public static void jump(ServerPlayer p, Teacher t) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.meet().clear();
        drop(p);
        begin(p, cap, t, null, true);
    }

    private static void begin(ServerPlayer p, INenCapability cap, Teacher t, @Nullable BlockPos here, boolean close) {
        MeetState s = cap.meet();
        if (!s.is(t) || here != null && s.at(MeetState.Step.GO)) {
            drop(p);
            if (s.current() != null) Compass.forget(p, label(s.current()));
            s.begin(t, here != null ? here : Places.of(p, t, close, isStarting(cap)), p.getRandom().nextLong(), close);
        }
        ServerLevel level = p.server.overworld();
        if (s.spot() == null) p.sendSystemMessage(tr("nowhere", t.display()));
        else {
            BlockPos from = p.level() == level ? p.blockPosition() : level.getSharedSpawnPos();
            long far = Math.round(Math.hypot(s.spot().getX() - from.getX(), s.spot().getZ() - from.getZ()));
            p.sendSystemMessage(tr("go", t.display(), HappeningKind.tr("wind." + Happenings.wind(from, s.spot())), far));
            point(p, t, Places.way(p, t, s.spot()));
        }
        NenCapabilityProvider.sync(p);
    }

    static void point(ServerPlayer p, Teacher t, BlockPos at) { Compass.point(p, Level.OVERWORLD, at, label(t)); }

    /** Ya está con él: la brújula sobra. */
    static void arrived(ServerPlayer p, Teacher t) { Compass.forget(p, label(t)); }

    private static String label(Teacher t) { return "entity.myhunterxh." + t.id; }

    /** Lo que llega del Teléfono y del panel de misiones: {@code meet:<quién>}. */
    public static void handle(ServerPlayer p, String id) {
        Teacher t = Teacher.byId(id);
        INenCapability cap = NenCapabilityProvider.get(p);
        if (t != null && (cap.meet().hasHeard(t) || cap.meet().is(t) || Bonds.knows(cap, t))) go(p, t);
    }

    // ── La primera llamada ────────────────────────────────────────────────────

    private static void ring(ServerPlayer p) {
        int left = RINGS.getOrDefault(p.getUUID(), 0);
        RINGS.put(p.getUUID(), left > 0 ? left - 1 : NenConfig.COMMON.meetRing.get());
        if (left > 0) return;
        Component pick = tr("ring.pick").copy().withStyle(s -> s.withColor(ChatFormatting.AQUA).withUnderlined(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/descolgar")));
        p.sendSystemMessage(tr("ring").copy().append(" ").append(pick));
        for (float tone : new float[] {1.2F, 1.5F}) p.playNotifySound(SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 0.7F, tone);
    }

    /** Coge la llamada de Gon. False si no le está llamando. */
    public static boolean answer(ServerPlayer p) {
        if (!FirstStep.isAt(NenCapabilityProvider.get(p), FirstStep.Stage.CALL)) {
            p.sendSystemMessage(tr("ring.none"));
            return false;
        }
        GonStory.call(p);
        return true;
    }

    // ── El motor ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        GOING.removeIf(m -> !m.fades());
        boolean second = event.getServer().getTickCount() % 20 == 0;
        for (ServerPlayer p : List.copyOf(event.getServer().getPlayerList().getPlayers())) {
            if (second) second(p);
            tick(p);
        }
    }

    private static void tick(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        MeetState s = cap.meet();
        Meeting it = NOW.get(p.getUUID());
        if (it != null && !it.lasts(cap)) {
            NOW.remove(p.getUUID());
            it.leave();
            GOING.add(it);
            it = null;
        }
        if (it == null && (s.current() == null || s.spot() == null)) return;
        int see = NenConfig.COMMON.happenSee.get();
        if (it != null && it.yields() && s.current() != null && s.spot() != null && flat(p.position(), s.spot()) <= see) {
            drop(p);
            it = null;
        }
        double far = p.level().dimension() != Level.OVERWORLD || !p.isAlive() || p.isSpectator() ? Double.MAX_VALUE : flat(p.position(), it != null ? it.center() : s.spot());
        if (it != null) {
            if (far > see + LEAVE || it.isBroken()) drop(p);
            else it.run(p);
            return;
        }
        if (far <= see && p.serverLevel().isPositionEntityTicking(s.spot())) {
            GOING.removeIf(m -> {
                if (!m.owner.equals(p.getUUID())) return false;
                m.clean();
                return true;
            });
            it = MAKERS.getOrDefault(s.current(), Passing::new).make(p, p.serverLevel(), s.spot(), s.current());
            NOW.put(p.getUUID(), it);
            // El suelo firme, la orilla o la torre pueden quedar un poco más allá.
            Compass.Goal goal = Compass.goal(p);
            if (goal != null && goal.label().equals(label(s.current())) && !goal.at().equals(it.center())) point(p, s.current(), it.center());
        }
    }

    private static double flat(Vec3 from, BlockPos to) { return Math.hypot(from.x - to.getX() - 0.5, from.z - to.getZ() - 0.5); }

    private static void second(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        KallutoErrand.second(p, cap); // esté donde esté y haga lo que haga
        if (!cap.isExamCompleted() || !cap.isNenUnlocked() || cap.getNenType() == NenType.UNKNOWN || !Happenings.isCalm(p, cap)
                || StoryDialogue.isPlaying(p) || Speech.isListening(p) || StoryChoices.openTicket(p) != 0) return;
        MeetState s = cap.meet();
        if (FirstStep.isAt(cap, FirstStep.Stage.CALL)) ring(p);
        else if (s.current() == null && FirstStep.isAt(cap, FirstStep.Stage.GO)) go(p, FirstStep.teacher(cap)); // una partida de antes: ya conocía a alguien
        if (p.level().dimension() != Level.OVERWORLD) return;
        if (s.is(Teacher.ILLUMI) && s.isAsked() && !NOW.containsKey(p.getUUID())) s.moveTo(p.blockPosition()); // ya ha aparecido: esté donde esté, sigue detrás
        night(p, cap, s);
        Post.second(p, cap);
        if (!NOW.containsKey(p.getUUID())) affair(p, cap);
    }

    // ── Los asuntos entre dos ─────────────────────────────────────────────────

    /** La brújula hacia quien toca ver. Se busca la primera vez. */
    public static void point(ServerPlayer p, Affair a) {
        PostState s = NenCapabilityProvider.get(p).post();
        Teacher t = a.to(s.step(a));
        if (s.spot(a) == null) s.settle(a, Places.of(p, t, false, false));
        if (s.spot(a) == null) return;
        point(p, t, Places.way(p, t, s.spot(a)));
        NenCapabilityProvider.sync(p);
    }

    /** Ya le ha visto: la brújula sobra. */
    public static void leave(ServerPlayer p, Affair a) { arrived(p, a.to(NenCapabilityProvider.get(p).post().step(a))); }

    /** Le habla en su casa a quien es de la última escena, sin haber puesto la brújula: es ahí, y la otra persona no tarda. */
    public static boolean gather(ServerPlayer p, Teacher t, BlockPos at) {
        PostState s = NenCapabilityProvider.get(p).post();
        Affair a = Affair.of(t);
        if (a == null || a.host != t || !s.isOpen(a) || s.step(a) != Affair.SCENE || s.isWaiting(a) || s.spot(a) != null || NOW.containsKey(p.getUUID())) return false;
        s.settle(a, at);
        NOW.put(p.getUUID(), new Reunion(p, p.serverLevel(), at, a));
        return true;
    }

    /** Al llegar donde está quien espera un recado, o donde es la escena. Quien vive en su casa ya está allí: si no, se le pone. */
    private static void affair(ServerPlayer p, INenCapability cap) {
        PostState s = cap.post();
        for (Affair a : Affair.values()) {
            BlockPos at = s.spot(a);
            if (!s.isOpen(a) || s.isWaiting(a) || at == null || flat(p.position(), at) > NenConfig.COMMON.happenSee.get() || !p.serverLevel().isPositionEntityTicking(at)) continue;
            Teacher t = a.to(s.step(a));
            if (s.step(a) == Affair.SCENE) NOW.put(p.getUUID(), new Reunion(p, p.serverLevel(), at, a));
            else if (!Places.isHome(p, p.serverLevel(), at, t) || isEmpty(p, at, t)) NOW.put(p.getUUID(), new Handover(p, p.serverLevel(), at, a, s.step(a)));
            return;
        }
    }

    /** ¿Lleva un rato en su casa y no hay nadie? */
    private static boolean isEmpty(ServerPlayer p, BlockPos at, Teacher t) {
        int now = Places.resident(p.serverLevel(), at, t) != null || flat(p.position(), at) > INSIDE ? 0 : EMPTY.getOrDefault(p.getUUID(), 0) + 1;
        EMPTY.put(p.getUUID(), now > PATIENCE ? 0 : now);
        return now > PATIENCE;
    }

    /** El siguiente paso de un asunto, a unos pasos. Es lo que hace la orden de pruebas. */
    public static void jump(ServerPlayer p, Affair a) {
        PostState s = NenCapabilityProvider.get(p).post();
        NenCapabilityProvider.get(p).meet().clear(); // un encargo a medias al lado se le pondría delante
        drop(p);
        int step = s.isMended(a) ? 0 : s.step(a);
        if (step == 0) Arrays.stream(Affair.values()).filter(s::isOpen).forEach(o -> s.settle(o, null));
        s.go(a, Math.min(Affair.SCENE, step + 1));
        s.settle(a, Bounties.somewhere(p, true));
        point(p, a);
    }

    static boolean isNight(Level level) {
        long now = level.getDayTime() % 24000L;
        return now >= DUSK && now <= DAWN;
    }

    /** Illumi no tiene sitio: una noche está detrás de ti. */
    private static void night(ServerPlayer p, INenCapability cap, MeetState s) {
        boolean coming = s.is(Teacher.ILLUMI) && s.spot() == null, owes = s.debt() > 0 && s.night() != Bonds.today(p) && !NOW.containsKey(p.getUUID());
        if (!coming && !owes || !isNight(p.level()) || !p.serverLevel().canSeeSky(p.blockPosition())) return;
        BlockPos at = behind(p);
        if (at == null) return;
        if (coming) {
            s.moveTo(at);
            NenCapabilityProvider.sync(p);
        } else remind(p, at);
    }

    /** Le recuerda lo que le debe. */
    public static void remind(ServerPlayer p, BlockPos at) {
        drop(p);
        NenCapabilityProvider.get(p).meet().remind(Bonds.today(p));
        NOW.put(p.getUUID(), new Reminder(p, p.serverLevel(), at));
    }

    /** Un sitio a su espalda donde quepa alguien, o null. */
    static @Nullable BlockPos behind(ServerPlayer p) {
        Vec3 back = Vec3.directionFromRotation(0, p.getYRot()).scale(-1);
        for (double far : new double[] {3, 2, 4}) for (int dy : new int[] {0, 1, -1, 2, -2}) {
            BlockPos at = BlockPos.containing(p.position().add(back.scale(far))).above(dy);
            ServerLevel level = p.serverLevel();
            if (level.getBlockState(at.below()).isFaceSturdy(level, at.below(), Direction.UP) && level.getBlockState(at).getCollisionShape(level, at).isEmpty()
                    && level.getBlockState(at.above()).getCollisionShape(level, at.above()).isEmpty()) return at;
        }
        return null;
    }

    private static void drop(ServerPlayer p) {
        Meeting it = NOW.remove(p.getUUID());
        if (it != null) it.clean();
    }

    /** Le ha ganado un duelo. True: era parte de lo que le pide, y ya lo apunta su encargo. */
    public static boolean won(ServerPlayer p, Teacher t) {
        Meeting it = NOW.get(p.getUUID());
        return it != null && it.teacher == t && it.won(p);
    }

    /** ¿Es un bloque de alguno? Ni se rompen ni se usan: tocarlos, como mucho, es parte de lo que pide. */
    private static boolean owns(Level level, BlockPos pos) {
        return !NOW.isEmpty() && NOW.values().stream().anyMatch(m -> m.level == level && m.owns(pos)) || !GOING.isEmpty() && GOING.stream().anyMatch(m -> m.level == level && m.owns(pos));
    }

    @SubscribeEvent
    public static void onTouch(PlayerInteractEvent.RightClickBlock event) {
        Player p = event.getEntity();
        if (p.level().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND || !owns(p.level(), event.getPos())) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (p instanceof ServerPlayer who && NOW.get(p.getUUID()) instanceof Meeting it && it.level == p.level() && it.owns(event.getPos())) it.touched(who, event.getPos());
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof Level level && owns(level, event.getPos())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        drop(p);
        RINGS.remove(p.getUUID());
        EMPTY.remove(p.getUUID());
    }

    @SubscribeEvent
    public static void onStop(ServerStoppingEvent event) {
        NOW.values().forEach(Meeting::clean);
        NOW.clear();
        GOING.forEach(Meeting::clean);
        GOING.clear();
        RINGS.clear();
        EMPTY.clear();
    }
}
