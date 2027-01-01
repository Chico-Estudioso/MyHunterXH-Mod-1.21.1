package com.myhunterxh.village.tale;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.nen.skills.SkillTree;
import com.myhunterxh.nen.technique.GyoHandler;
import com.myhunterxh.network.OpenTalePacket;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.phone.Visits;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.race.Races;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.story.StoryPlaces;
import com.myhunterxh.village.Villages;
import com.myhunterxh.village.tale.Tale.Once;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;

/**
 * «¿De dónde vengo?», la misión de tu gente: cuándo toca cada parte y lo que pasa fuera de la aldea. Lo que se habla dentro está en {@link Elder}; por dónde va
 * cada uno, en {@link Tale}. Lo que dicen es el guion de {@code docs/GUION-ORIGEN.md}, palabra por palabra.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Tales {

    /** Cada cuánto se mira lo que pasa despacio y lo que pide puntería, en ticks. */
    private static final int SLOW = 20, LOOK = 5;
    /** Desde dónde se ve uno en el agua. */
    private static final double WATER = 5;
    /** Cada cuántos segundos se vuelve a intentar la visión, si tenía algo abierto. */
    private static final int AGAIN = 5;

    /** Los que tienen la hoja delante. */
    private static final Set<UUID> READING = new HashSet<>();
    private static final Map<UUID, Shadow> BEHIND = new HashMap<>();

    private Tales() {}

    public static MutableComponent tr(String key, Object... args) { return Component.translatable("tale.myhunterxh." + key, args); }

    /** «Un día», «3 días». */
    public static Component days(long many) { return many == 1 ? tr("days.one") : tr("days", many); }

    // ── De quién es y por dónde va ────────────────────────────────────────────

    /** La aldea de los suyos, o null si aún no ha renacido o a su raza todavía no se la conoce. */
    public static @Nullable Hollow home(INenCapability cap) {
        Hollow home = Villages.of(cap.race().race());
        return home != null && (cap.innate().isReborn() || cap.village().tale(home).has(Once.RUSHED)) ? home : null;
    }

    public static @Nullable Tale of(INenCapability cap) { return home(cap) == null ? null : cap.village().tale(home(cap)); }

    /** ¿Está ya en esa parte, o más allá, con la gente de esa aldea? */
    public static boolean has(ServerPlayer p, Hollow home, Beat beat) {
        INenCapability cap = NenCapabilityProvider.get(p);
        return home(cap) == home && cap.village().tale(home).beat().compareTo(beat) >= 0;
    }

    /** ¿Puede dar con la entrada? Hace falta que le hayan dicho dónde mirar; quien está de visita, para probar, puede siempre. */
    public static boolean knowsWay(ServerPlayer p, Hollow home) { return has(p, home, Beat.DOOR) || NenCapabilityProvider.get(p).expedition().isGuest(); }

    /** La estrella con la que toca esa parte, en la segunda vida. Después ya van seguidas. */
    private static int star(Beat beat) {
        return switch (beat) {
            case MARK -> 1;
            case PAGE -> 2;
            case TRAIL -> 3;
            default -> 0;
        };
    }

    /** Lo que le falta para la parte en la que está, o null si no le falta nada. Igual en los dos lados. */
    public static @Nullable Component missing(INenCapability cap, Tale t) {
        int star = star(t.beat());
        if (t.is(Beat.DOOR)) return cap.expedition().isOpen() || cap.expedition().isGuest() ? null : tr("wait.sea");
        if (star == 0 || t.has(Once.RUSHED)) return null;
        if (cap.innate().rebirths() == 1 && cap.getHunterRank().ordinal() < HunterRank.STAR_1.ordinal() + star - 1) return tr("wait.star", star);
        return SkillTree.GYO.isUnlocked(cap) ? null : tr("wait.gyo");
    }

    private static boolean isDue(ServerPlayer p, INenCapability cap, Tale t) { return missing(cap, t) == null && now(p) >= t.ready(); }

    static long now(ServerPlayer p) { return p.server.overworld().getGameTime(); }
    static long day(ServerPlayer p) { return p.server.overworld().getDayTime() / 24_000; }

    /** A la parte siguiente, con un rato de por medio. Se guarda antes de decir nada. */
    static void go(ServerPlayer p, Tale t, Beat next) {
        t.go(next, t.has(Once.RUSHED) ? 0 : now(p) + NenConfig.COMMON.taleRest.get() * 20L);
        share(p);
    }

    static void share(ServerPlayer p) {
        NenCapabilityProvider.sync(p);
        Races.share(p);
    }

    /** ¿Se le puede hablar ahora? */
    static boolean isFree(ServerPlayer p) {
        return Happenings.isCalm(p, NenCapabilityProvider.get(p)) && !StoryDialogue.isPlaying(p) && StoryChoices.openTicket(p) == 0 && !Speech.isListening(p) && Plots.of(p) == null;
    }

    /** Dice esas frases, una detrás de otra, y al acabar hace lo que sea. {@code mark.call#2} son dos: {@code mark.call.1} y {@code mark.call.2}. */
    static void say(ServerPlayer p, Hollow home, @Nullable Consumer<ServerPlayer> after, String... keys) {
        List<Component> lines = new ArrayList<>();
        for (String key : keys) {
            int many = key.indexOf('#');
            if (many < 0) lines.add(tr(home.id() + "." + key));
            else for (int i = 1; i <= Integer.parseInt(key.substring(many + 1)); i++) lines.add(tr(home.id() + "." + key.substring(0, many) + "." + i));
        }
        StoryDialogue.speak(p, lines, after);
    }

    private static void open(ServerPlayer p, String scene) { PacketDistributor.sendToPlayer(p, new OpenTalePacket(scene)); }

    // ── En marcha ─────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(final ServerTickEvent.Post event) {
        int now = event.getServer().getTickCount();
        BEHIND.entrySet().removeIf(e -> {
            ServerPlayer p = event.getServer().getPlayerList().getPlayer(e.getKey());
            boolean stays = p != null && e.getValue().tick(p);
            if (!stays) e.getValue().clean();
            return !stays;
        });
        if (now % LOOK != 0) return;
        for (ServerPlayer p : List.copyOf(event.getServer().getPlayerList().getPlayers())) {
            INenCapability cap = NenCapabilityProvider.get(p);
            Hollow home = home(cap);
            if (home == null || !p.isAlive() || p.isSpectator()) continue;
            Tale t = cap.village().tale(home);
            if (t.is(Beat.MARK) && t.isTold() && GyoHandler.isActive(cap) && isMirrored(p)) reflect(p, t);
            if (now % SLOW == 0) second(p, cap, home, t, now / SLOW);
        }
    }

    private static void second(ServerPlayer p, INenCapability cap, Hollow home, Tale t, int second) {
        if (t.isPast(Beat.DOOR)) {
            Elder.second(p, cap, home, t);
            return;
        }
        boolean auto = NenConfig.COMMON.taleOn.get() || t.has(Once.RUSHED);
        if (!auto || t.is(Beat.VISION) && Recall.mustChoose(cap) || !isDue(p, cap, t) || !isFree(p)) return;
        switch (t.beat()) {
            case VISION -> { if (second % AGAIN == 0) open(p, "vision"); }
            case MARK -> { if (!t.isTold() && Visits.hasSignal(p.level())) call(p, home, t, null, "mark.call#2"); }
            case PAGE -> { if (!t.isTold() && Visits.hasSignal(p.level())) call(p, home, t, q -> guide(q, t), "page.call#2"); }
            case TRAIL -> { if (!BEHIND.containsKey(p.getUUID()) && Visits.hasSignal(p.level())) trail(p, home, t); }
            case DOOR -> {
                if (t.isTold()) return;
                t.tell();
                p.sendSystemMessage(tr("open"));
                share(p);
            }
            default -> { }
        }
    }

    private static void call(ServerPlayer p, Hollow home, Tale t, @Nullable Consumer<ServerPlayer> after, String lines) {
        t.tell();
        share(p);
        say(p, home, after, lines);
    }

    // ── La marca ──────────────────────────────────────────────────────────────

    /** ¿Se está mirando en el agua? */
    private static boolean isMirrored(ServerPlayer p) {
        return !p.isUnderWater() && p.pick(WATER, 1, true) instanceof BlockHitResult hit && p.level().getFluidState(hit.getBlockPos()).is(FluidTags.WATER);
    }

    private static void reflect(ServerPlayer p, Tale t) {
        go(p, t, Beat.PAGE);
        open(p, "mark");
    }

    // ── La hoja de más ────────────────────────────────────────────────────────

    /** Hacia la Sede. Si no hay ninguna a mano, la hoja se puede leer desde el Teléfono. */
    private static void guide(ServerPlayer p, Tale t) {
        if (!t.is(Beat.PAGE) || t.has(Once.COPY) || !Visits.hasSignal(p.level())) return;
        if (StoryPlaces.guide(p, StoryPlaces.HEADQUARTERS, tr("place.hq").getString())) return;
        t.mark(Once.COPY);
        p.sendSystemMessage(tr("copy"));
        share(p);
    }

    private static boolean isBook(BlockState state) { return state.is(Tags.Blocks.BOOKSHELVES) || state.is(Blocks.LECTERN) || state.is(Blocks.CHISELED_BOOKSHELF); }

    @SubscribeEvent
    public static void onBook(final PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getHand() != InteractionHand.MAIN_HAND || !isBook(p.level().getBlockState(event.getPos()))) return;
        Tale t = of(NenCapabilityProvider.get(p));
        if (t == null || !t.is(Beat.PAGE) || !t.isTold() || !p.serverLevel().structureManager().getStructureWithPieceAt(event.getPos(), StoryPlaces.HEADQUARTERS).isValid()) return;
        read(p);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static void read(ServerPlayer p) {
        READING.add(p.getUUID());
        open(p, "page");
    }

    // ── Quien te sigue ────────────────────────────────────────────────────────

    /** De noche y a cielo abierto, una vez por noche: primero señales; después, alguien. */
    private static void trail(ServerPlayer p, Hollow home, Tale t) {
        long time = p.level().getDayTime() % 24_000;
        boolean rushed = t.has(Once.RUSHED);
        if (!rushed && (t.night() == day(p) || time < Shadow.DUSK || time > Shadow.DAWN) || !p.level().canSeeSky(p.blockPosition())) return;
        t.spend(day(p));
        if (rushed || NenCapabilityProvider.get(p).innate().rebirths() > 1 || t.nights() >= NenConfig.COMMON.taleNights.get()) {
            BEHIND.put(p.getUUID(), new Shadow(p, home));
            return;
        }
        Signs.leave(p, home, t.nights());
        t.nightPassed();
        share(p);
    }

    /** Le ha ganado, o no, a quien le seguía. */
    static void caught(ServerPlayer p, Hollow home, boolean won) {
        Tale t = NenCapabilityProvider.get(p).village().tale(home);
        if (!won || !t.is(Beat.TRAIL)) return;
        go(p, t, Beat.DOOR);
        provide(p, ModItems.RAVEN_FEATHER.get());
    }

    /** Se lo da, si no lo lleva ya encima. */
    static void provide(ServerPlayer p, Item item) {
        if (!carries(p, item)) com.myhunterxh.prestige.Pouch.give(p, new ItemStack(item));
    }

    static boolean carries(Player p, Item item) { return p.getInventory().contains(new ItemStack(item)); }

    /** Nadie más se mete mientras dura. */
    @SubscribeEvent
    public static void onTarget(final LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer p && BEHIND.containsKey(p.getUUID()) && !(event.getEntity() instanceof com.myhunterxh.entity.CastEntity)) event.setCanceled(true);
    }

    // ── La entrada ────────────────────────────────────────────────────────────

    /** Ha cruzado. */
    public static void entered(ServerPlayer p, Hollow home) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (home(cap) != home || !cap.village().tale(home).is(Beat.DOOR)) return;
        cap.village().tale(home).go(Beat.TALK, 0);
        Compass.forget(p, tr("place.door").getString());
        share(p);
    }

    /** La brújula, a donde toque ahora. Lo hacen la pluma, el medallón y el botón de Misiones. */
    public static void point(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Hollow home = home(cap);
        Tale t = of(cap);
        if (t == null || t.beat().compareTo(Beat.DOOR) < 0 && !t.is(Beat.PAGE)) p.displayClientMessage(tr("still"), true);
        else if (t.is(Beat.PAGE)) guide(p, t);
        else if (!cap.expedition().isOpen() && !cap.expedition().isGuest()) p.displayClientMessage(tr("wait.sea"), true);
        else {
            Compass.point(p, Porpora.DIM, new BlockPos(home.doorX, Hollow.FLOOR, home.doorZ), tr("place.door").getString());
            p.displayClientMessage(tr("points"), true);
        }
    }

    // ── Lo que llega de la pantalla ───────────────────────────────────────────

    public static void handle(ServerPlayer p, String action) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Hollow home = home(cap);
        if (home == null) return;
        Tale t = cap.village().tale(home);
        switch (action) {
            case "woke" -> {
                if (!t.is(Beat.VISION) || Recall.mustChoose(cap)) return;
                go(p, t, Beat.MARK);
                if (cap.getFollowed().isEmpty()) cap.setFollowed(com.myhunterxh.mission.MissionLog.Kind.ORIGIN.id());
                say(p, home, null, "vision.call#3");
            }
            case "read" -> { if (t.is(Beat.PAGE) && t.isTold() && t.has(Once.COPY)) read(p); }
            case "page" -> {
                // Solo se lee mirándola con el Gyo, y con la hoja delante.
                if (!t.is(Beat.PAGE) || !GyoHandler.isActive(cap) || !READING.remove(p.getUUID())) return;
                Compass.forget(p, tr("place.hq").getString());
                go(p, t, Beat.TRAIL);
                say(p, home, null, "page.after#2");
            }
            case "point" -> point(p);
            default -> { }
        }
    }

    /** Por donde se quiera, sin esperar a nada. Para probar. */
    public static void jump(ServerPlayer p, Beat to) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Hollow home = Villages.of(cap.race().race());
        if (home == null) return;
        drop(p);
        StoryDialogue.clear(p);
        StoryChoices.clear(p);
        Tale t = cap.village().tale(home);
        t.jump(to);
        cap.village().set(home, to == Beat.CHIEF ? com.myhunterxh.village.Round.values().length : 0);
        if (to == Beat.CHIEF) t.receive(day(p) - NenConfig.COMMON.taleGift.get());
        if (to == Beat.DOOR) provide(p, ModItems.RAVEN_FEATHER.get());
        if (to == Beat.CHIEF) provide(p, ModItems.RAVEN_MEDALLION.get());
        share(p);
        if (to.compareTo(Beat.DOOR) >= 0) Villages.visit(p, home, to != Beat.DOOR);
    }

    /** Quien le sigue ahora mismo, o null. */
    public static @Nullable Shadow behind(ServerPlayer p) { return BEHIND.get(p.getUUID()); }

    // ── Al salir ──────────────────────────────────────────────────────────────

    private static void drop(ServerPlayer p) {
        READING.remove(p.getUUID());
        Shadow it = BEHIND.remove(p.getUUID());
        if (it != null) it.clean();
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        drop(p);
        Elder.forget(p);
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        BEHIND.values().forEach(Shadow::clean);
        BEHIND.clear();
        READING.clear();
        Elder.forgetAll();
    }
}
