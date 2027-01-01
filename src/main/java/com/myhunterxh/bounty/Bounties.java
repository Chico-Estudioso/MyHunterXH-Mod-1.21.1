package com.myhunterxh.bounty;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.mission.Missions;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.cartel.CartelEnBlanco;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.profession.Professions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Los carteles de «Se busca»: cuáles se pueden coger, por dónde se va, lo que pagan y cómo acaban. Lo que hay en el mundo es cosa de {@link Pursuits}.
 * Los puede coger cualquiera con Nen; los puntos son solo para quien es Cazarrecompensas. El diseño, en {@code docs/archivados/DISENO-PROFESIONES.md}.
 */
public final class Bounties {

    /** Hasta qué peligro llega quien no es Cazarrecompensas. */
    private static final int ANYONE = 2;
    private static final int CLOSE = 28;

    /** Quien está en una prueba lo tiene todo en el mismo sitio. */
    private static final Map<UUID, BlockPos> PINNED = new HashMap<>();

    /** Cómo acaba uno. */
    public enum End { DELIVERED, FREED, BEATEN }

    private Bounties() {}

    public static Component tr(String key, Object... args) { return Component.translatable("bounty.myhunterxh." + key, args); }

    /** De qué color es esa aura, escrito y de ese color. */
    public static Component colour(NenType type) { return tr("aura." + type.getSerialName()).copy().withColor(type.getColor()); }

    public static BountyState of(INenCapability cap) { return cap.profession().bounty(); }
    static BountyState of(ServerPlayer p) { return of(NenCapabilityProvider.get(p)); }

    public static long day(Level level) { return level.getDayTime() / 24000L; }

    // ── Qué se puede coger ────────────────────────────────────────────────────

    /** El más peligroso que le dan. */
    public static int most(INenCapability cap) { return Math.min(Poster.TOP, ANYONE + Professions.gradeIn(cap, HunterRole.BOUNTY)); }

    /** Cuántos carteles tiene al día. */
    public static int daily(INenCapability cap) { return Poster.DAILY + (CartelEnBlanco.hasWritten(cap) ? 1 : 0); }

    /** Tiene la lista de quienes no han hecho nada, y ese sale en ella. */
    public static boolean knowsInnocent(INenCapability cap, Poster poster) { return CartelEnBlanco.hasList(cap) && poster.isInnocent(); }

    /** Por qué no puede coger ese, o null si puede. */
    public static @Nullable Component refusal(INenCapability cap, int index, Poster poster, long day) {
        if (of(cap).isTaken(index, day)) return tr("taken");
        return poster.danger() > most(cap) ? tr("locked", Professions.roman(poster.danger() - ANYONE)) : null;
    }

    /** Lo que paga entregarlo. */
    public static Missions.Pay worth(INenCapability cap, int danger) { return part(cap, times(danger)); }

    /** Lo que paga si no se le coge vivo. */
    public static Missions.Pay less(INenCapability cap, int danger) { return part(cap, times(danger) * NenConfig.COMMON.bountyBeaten.get()); }

    private static double times(int danger) { return NenConfig.COMMON.bountyPay[danger - 1].get(); }

    private static Missions.Pay part(INenCapability cap, double times) {
        Missions.Pay pay = Missions.pay(cap, "caza", "");
        return new Missions.Pay((int) Math.round(pay.xp() * times), (int) Math.round(pay.jenny() * times), (int) Math.round(pay.reputation() * times), List.of());
    }

    /** Los puntos de Cazarrecompensas que da cogerlo vivo. */
    public static int points(int danger) { return danger + 1; }

    // ── Lo que hace cada botón ────────────────────────────────────────────────

    public static void handle(ServerPlayer p, String action) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!cap.isNenUnlocked()) return;
        BountyState s = of(cap);
        if (action.startsWith("take:") && !s.isOpen()) {
            int index = action.length() == 6 ? action.charAt(5) - '0' : -1;
            if (index < 0 || index >= daily(cap)) return;
            long day = day(p.server.overworld());
            Poster poster = Poster.today(p.getUUID(), day, daily(cap)).get(index);
            if (refusal(cap, index, poster, day) != null) return;
            s.take(index, day);
            begin(p, poster, false);
        } else if (action.equals("point") && s.isOpen()) point(p, s);
        else if (action.equals("drop") && s.isOpen()) {
            p.sendSystemMessage(tr("dropped", s.poster().name()));
            close(p, s);
        }
    }

    /** Uno nuevo, de ese peligro y con todo a unos pasos. Para probar. */
    public static void summon(ServerPlayer p, int danger) {
        BountyState s = of(p);
        if (s.isOpen()) close(p, s);
        begin(p, new Poster(p.getRandom().nextLong(), danger), true);
    }

    /** Coge ese cartel y pone la primera parada. {@code close}: todo a unos pasos. */
    public static void begin(ServerPlayer p, Poster poster, boolean close) {
        BountyState s = of(p);
        s.begin(poster, close);
        INenCapability cap = NenCapabilityProvider.get(p);
        if (cap.getFollowed().isEmpty() && !poster.isLesson()) cap.setFollowed(MissionLog.Kind.BOUNTY.id());
        p.sendSystemMessage(tr("began", poster.name(), poster.crime()));
        if (s.favours() > 0) { // a quien se dejó ir le tocaba devolverla
            s.spendFavour();
            s.learn(BountyState.Clue.TRINKET);
            p.sendSystemMessage(tr("favour", poster.open().wanted().trinket().label()));
        }
        advance(p, s, BountyState.Step.WITNESS);
    }

    // ── De una parada a otra ──────────────────────────────────────────────────

    /** Lo siguiente, en otro sitio: lo apunta, lo cuenta y pone la brújula. */
    static void advance(ServerPlayer p, BountyState s, BountyState.Step to) {
        ServerLevel level = p.server.overworld();
        s.go(to, somewhere(p, s.isClose()));
        BlockPos from = p.level() == level ? p.blockPosition() : level.getSharedSpawnPos();
        long far = Math.round(Math.hypot(s.spot().getX() - from.getX(), s.spot().getZ() - from.getZ()));
        p.sendSystemMessage(tr("go." + to.id(), HappeningKind.tr("wind." + Happenings.wind(from, s.spot())), far));
        point(p, s);
        NenCapabilityProvider.sync(p);
    }

    /** Un sitio nuevo: a la distancia de siempre, o a unos pasos por delante. */
    public static BlockPos somewhere(ServerPlayer p, boolean close) {
        ServerLevel level = p.server.overworld();
        if (PINNED.containsKey(p.getUUID())) return PINNED.get(p.getUUID());
        BlockPos from = p.level() == level ? p.blockPosition() : level.getSharedSpawnPos();
        if (close) return BlockPos.containing(p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(CLOSE)));
        BlockPos at = Happenings.spot(level, from, p.getRandom());
        return at != null ? at : from.offset(p.getRandom().nextBoolean() ? 90 : -90, 0, p.getRandom().nextBoolean() ? 90 : -90); // en mitad del mar, donde sea
    }

    private static void point(ServerPlayer p, BountyState s) { Compass.point(p, Level.OVERWORLD, s.spot(), label(s)); }

    /** Ya está con él: la brújula sobra. Se llama antes de cambiar de parada, que cada una tiene su rótulo. */
    static void arrived(ServerPlayer p, BountyState s) { Compass.forget(p, label(s)); }

    private static String label(BountyState s) { return "bounty.myhunterxh.goal." + s.step().id(); }

    /** Sin esposas no hay manera, así que nunca faltan. Se dan al llegar a cada parada, y no antes: a quien acaba de caer se le perderían. */
    public static void cuffs(ServerPlayer p) { if (!hasCuffs(p)) Pouch.give(p, new ItemStack(ModItems.NEN_CUFFS.get())); }

    public static boolean hasCuffs(ServerPlayer p) { return Pouch.count(p, s -> s.is(ModItems.NEN_CUFFS.get())) > 0; }

    /** Una pista más. False si ya la tenía. */
    static boolean learn(ServerPlayer p, BountyState s, BountyState.Clue clue) {
        if (s.knows(clue)) return false;
        s.learn(clue);
        p.playNotifySound(SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, 1);
        NenCapabilityProvider.sync(p);
        return true;
    }

    // ── Cómo acaba ────────────────────────────────────────────────────────────

    static void finish(ServerPlayer p, End how) {
        INenCapability cap = NenCapabilityProvider.get(p);
        BountyState s = of(cap);
        Poster poster = s.poster();
        if (poster == null) return;
        p.sendSystemMessage(tr("end." + how.name().toLowerCase(java.util.Locale.ROOT), poster.name()));
        close(p, s);
        double times = times(poster.danger());
        switch (how) {
            case DELIVERED -> {
                s.count();
                Happenings.pay(p, times, true);
                Professions.earn(p, HunterRole.BOUNTY, points(poster.danger()));
            }
            case BEATEN -> {
                Happenings.pay(p, times * NenConfig.COMMON.bountyBeaten.get(), true);
                Professions.earn(p, HunterRole.BOUNTY, 1);
            }
            case FREED -> {
                s.owe();
                if (knowsInnocent(cap, poster)) { // con la lista en la mano, la Asociación prefiere que no se hable de ello
                    Happenings.pay(p, times, true);
                    Professions.earn(p, HunterRole.BOUNTY, points(poster.danger()));
                }
            }
        }
        if (poster.isLesson()) CartelEnBlanco.lesson(p, how);
        NenCapabilityProvider.sync(p);
    }

    private static void close(ServerPlayer p, BountyState s) {
        arrived(p, s);
        s.close();
        NenCapabilityProvider.sync(p);
    }

    /** Desde ahora todo lo suyo sale justo ahí. Con null, donde toque. */
    public static void pin(ServerPlayer p, @Nullable BlockPos at) {
        if (at == null) PINNED.remove(p.getUUID());
        else PINNED.put(p.getUUID(), at.immutable());
    }

    public static boolean isPinned(UUID who) { return PINNED.containsKey(who); }
}
