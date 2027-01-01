package com.myhunterxh.village;

import com.myhunterxh.boss.BossArena;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.expedition.Expedition;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.Sparring;
import com.myhunterxh.race.Races;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryEncounters;
import com.myhunterxh.village.bout.Bout;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * El torneo de una aldea: cuatro combates en la piedra de la plaza, de uno en uno y en orden. Quien pierde vuelve al día siguiente y sigue por donde iba. Cómo
 * pelea cada rival está en {@link Bout}; por dónde va cada uno, en {@link VillageState}.
 */
public final class Tourney {

    private static final Map<UUID, Bout> NOW = new HashMap<>();

    private Tourney() {}

    public static MutableComponent tr(String key, Object... args) { return Component.translatable("village.myhunterxh.tourney." + key, args); }

    /** El combate que está jugando, o null. */
    public static @Nullable Bout of(ServerPlayer p) { return NOW.get(p.getUUID()); }

    /** El que se está jugando en esa aldea, o null. */
    static @Nullable Bout in(Hollow home) {
        for (Bout b : NOW.values()) if (b.home == home) return b;
        return null;
    }

    /** ¿Ha dejado su sitio para pelear? */
    static boolean isOut(Hollow home, Kin kin) {
        Bout b = in(home);
        return b != null && b.round.who.contains(kin);
    }

    private static long day(ServerLevel level) { return level.getDayTime() / 24_000; }

    // ── Apuntarse ─────────────────────────────────────────────────────────────

    /** Por qué no puede pelear ahora, o null. */
    public static @Nullable Component refusal(ServerPlayer p, Hollow home) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (cap.village().isChief(home)) return tr("chief");
        if (cap.village().isSpent(home, day(p.serverLevel()))) return tr("tomorrow");
        if (in(home) != null) return tr("busy");
        if (Sparring.isSparring(p) || BossArena.isInFight(p.getUUID()) || StoryEncounters.isFighting(p)) return tr("busy_you");
        return null;
    }

    /** Al hablar con quien lo lleva. */
    static void offer(ServerPlayer p, Hollow home, CastEntity who) {
        if (StoryChoices.openTicket(p) != 0) return;
        Component no = refusal(p, home);
        Round next = NenCapabilityProvider.get(p).village().next(home);
        if (no != null || next == null) {
            p.displayClientMessage(no == null ? tr("chief") : no, true);
            return;
        }
        Component text = tr("offer", next.ordinal() + 1, Round.values().length, next.who.getFirst().who(home, 0).label());
        StoryChoices.ask(p, who.actor(), who.cast().label(), text, List.of(
                new StoryChoices.Option("fight", tr("offer.fight"), tr("offer.fight.detail")),
                new StoryChoices.Option("later", tr("offer.later"), Component.empty())), (q, pick) -> { if (pick.equals("fight")) start(q, home); }, null);
    }

    /** Empieza el que le toca, si puede. */
    public static boolean start(ServerPlayer p, Hollow home) {
        Round next = NenCapabilityProvider.get(p).village().next(home);
        if (next == null || refusal(p, home) != null || Villages.where(p) != home) return false;
        BlockPos at = Villages.at(home, 0, 1, 0);
        p.teleportTo(at.getX() + 0.5, at.getY(), at.getZ() - 4.5);
        start(p, next, home, p.serverLevel(), at);
        return true;
    }

    /** Ese mismo, en ese sitio. */
    public static Bout start(ServerPlayer p, Round round, Hollow home, ServerLevel level, BlockPos at) {
        Bout old = NOW.remove(p.getUUID());
        if (old != null) old.clean();
        Bout bout = round.bout(new Bout.Call(p, round, home, level, at));
        NOW.put(p.getUUID(), bout);
        Expedition.title(p, round.who.getFirst().who(home, 0).label(), tr("round", round.ordinal() + 1, Round.values().length));
        return bout;
    }

    // ── Mientras ──────────────────────────────────────────────────────────────

    static void tick(MinecraftServer server) {
        if (NOW.isEmpty()) return;
        for (Map.Entry<UUID, Bout> e : List.copyOf(NOW.entrySet())) {
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p != null && e.getValue().tick(p)) continue;
            NOW.remove(e.getKey());
            e.getValue().clean();
        }
    }

    /** Ya hay quien ha caído. */
    public static void ended(ServerPlayer p, Bout bout, boolean won) {
        VillageState mine = NenCapabilityProvider.get(p).village();
        int all = Round.values().length;
        if (won) {
            if (mine.next(bout.home) == bout.round) mine.win(bout.home);
            boolean last = mine.isChief(bout.home);
            Expedition.title(p, tr(last ? "champion" : "won").withStyle(ChatFormatting.GOLD), last ? Component.empty() : tr("left", all - mine.wins(bout.home)));
        } else {
            mine.lose(bout.home, day(bout.level));
            Expedition.title(p, tr("lost").withStyle(ChatFormatting.GRAY), tr("tomorrow"));
        }
        NenCapabilityProvider.sync(p);
        Races.share(p);
    }

    static void forget(ServerPlayer p) {
        Bout bout = NOW.remove(p.getUUID());
        if (bout != null) bout.clean();
    }

    static void forgetAll() {
        NOW.values().forEach(Bout::clean);
        NOW.clear();
    }
}
