package com.myhunterxh.clinic;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.happening.HappeningKind;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Las consultas del Médico: una al día, en una carpa, con más pacientes que horas. Mirar no cuesta nada; escuchar y preguntar, una hora. El guion, en
 * {@code docs/archivados/GUION-LA-MISMA-CUENTA.md}.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Clinic {

    private static final String GOAL = "clinic.myhunterxh.goal";
    /** Lo de más que hay que alejarse para que se recoja. */
    private static final int LEAVE = 32;
    /** Las horas de más que hay, contando una por paciente, y las que aguanta quien tiene prisa. */
    private static final int SPARE = 1, HURRY = 2;
    private static final int ASKS = 3, DONES = 3;
    /** Quienes pueden estar en una camilla un día cualquiera. */
    public static final List<Cast> USUAL = List.of(Cast.GENARO, Cast.TOMASA, Cast.RITA, Cast.CELIA, Cast.BARTOLO, Cast.PURA, Cast.EUSEBIO);

    private static final Map<UUID, Consult> NOW = new HashMap<>();
    private static final List<Consult> GOING = new ArrayList<>();

    private Clinic() {}

    public static Component tr(String key, Object... args) { return Component.translatable("clinic.myhunterxh." + key, args); }

    public static ClinicState of(INenCapability cap) { return cap.profession().clinic(); }
    static ClinicState of(ServerPlayer p) { return of(NenCapabilityProvider.get(p)); }
    public static @Nullable Consult scene(ServerPlayer p) { return NOW.get(p.getUUID()); }

    private static NenConfig cfg() { return NenConfig.COMMON; }
    private static long day(ServerPlayer p) { return Bounties.day(p.server.overworld()); }

    // ── Cuántas, y lo que dan ─────────────────────────────────────────────────

    public static int daily() { return cfg().clinicDaily.get(); }

    /** ¿Le manda Leorio a alguien? Antes tiene que haber pasado la primera, que es la de la trama. */
    public static boolean canAsk(INenCapability cap, long day) { return cap.getHunterRole() == HunterRole.MEDIC && LaMismaCuenta.hasBag(cap) && !LaMismaCuenta.isBusy(cap) && !of(cap).isOpen() && of(cap).today(day) < daily(); }

    /** Lo que se cobra por esa consulta, en encargos de caza. */
    static double worth(INenCapability cap, ClinicState s) {
        double each = cfg().clinicPay.get() + Professions.grade(cap) * cfg().clinicPayGrade.get(), all = 0;
        for (Patient it : s.patients()) if (it.isCured()) all += each * (it.isUrgent() ? cfg().clinicUrgent.get() : 1) * (it.wrong() > 0 ? cfg().clinicWrong.get() : 1) * (it.isOwn() ? cfg().clinicOwn.get() : 1);
        return all * (isPerfect(s) ? cfg().clinicClean.get() : 1);
    }

    private static boolean isPerfect(ClinicState s) { return s.patients().stream().allMatch(it -> it.isCured() && it.wrong() == 0); }

    // ── Quién viene ───────────────────────────────────────────────────────────

    /** Las horas que hay para tantos. */
    public static int hours(int many) { return many + SPARE; }

    /** Los de hoy: cada uno con lo suyo, sin repetir ninguno, alguno que miente y uno con prisa, al que le basta con una hora. {@code knows}: con el cuaderno de Lázaro, de cada uno ya se sabe un síntoma de los que cuestan. */
    public static List<Patient> draw(RandomSource random, int many, boolean knows) {
        List<Cast> who = new ArrayList<>(USUAL);
        List<Ill> ills = new ArrayList<>(Ill.CURABLE);
        List<Patient> out = new ArrayList<>();
        int hurry = random.nextInt(many), liar = random.nextInt(many);
        for (int i = 0; i < many; i++) {
            List<Ill> from = i == hurry ? ills.stream().filter(Ill::isQuick).toList() : ills;
            Ill ill = from.get(random.nextInt(from.size()));
            ills.remove(ill);
            Patient it = new Patient(who.remove(random.nextInt(who.size())), ill, random.nextInt(3));
            boolean told = knows && random.nextBoolean();
            if (!told && (i == liar || random.nextInt(4) == 0)) it.says(lie(random, it.ill()), true);
            if (i == hurry) it.hurries(HURRY);
            if (told) it.ask();
            else if (knows) it.hear();
            out.add(it);
        }
        return out;
    }

    /** Lo que diría quien miente: otra cosa, y si puede ser, una que le pegue a otro mal del mismo sitio. */
    private static Ill.Cause lie(RandomSource random, Ill ill) {
        List<Ill.Cause> good = new ArrayList<>(), all = new ArrayList<>(List.of(Ill.Cause.values()));
        all.remove(ill.cause);
        for (Ill.Cause c : all) if (!Ill.fit(ill.knot, null, c).isEmpty()) good.add(c);
        List<Ill.Cause> from = good.isEmpty() ? all : good;
        return from.get(random.nextInt(from.size()));
    }

    // ── Lo que hace cada botón ────────────────────────────────────────────────

    public static void handle(ServerPlayer p, String action) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!cap.isNenUnlocked()) return;
        ClinicState s = of(cap);
        if (action.indexOf(':') > 0) { // con un paciente delante
            Ward ward = Plots.of(p) instanceof Ward.Host && s.isPlot() ? LaMismaCuenta.ward(p) : NOW.containsKey(p.getUUID()) ? NOW.get(p.getUUID()).ward : null;
            if (ward != null) ward.handle(p, s, action);
            return;
        }
        if (StoryDialogue.isPlaying(p) || StoryChoices.openTicket(p) != 0) return;
        switch (action) {
            case "ask" -> { if (canAsk(cap, day(p))) begin(p, Bounties.somewhere(p, false)); }
            case "drop" -> { if (s.isOpen()) finish(p); }
            case "point" -> { if (s.isOpen()) point(p, s); }
            default -> { }
        }
    }

    public static void begin(ServerPlayer p, BlockPos to) {
        INenCapability cap = NenCapabilityProvider.get(p);
        int many = Professions.grade(cap) >= cfg().clinicThirdFrom.get() ? Tent.BEDS : Tent.BEDS - 1;
        begin(p, to, draw(p.getRandom(), many, LaMismaCuenta.hasNotebook(cap)));
    }

    /** Esos pacientes, ahí. */
    public static void begin(ServerPlayer p, BlockPos to, List<Patient> who) {
        ClinicState s = of(p);
        drop(p);
        s.admit(who, hours(who.size()), false);
        s.moveTo(to);
        s.count(day(p));
        BlockPos from = p.level().dimension() == Level.OVERWORLD ? p.blockPosition() : p.server.overworld().getSharedSpawnPos();
        p.sendSystemMessage(tr("go", HappeningKind.tr("wind." + Happenings.wind(from, to)), Math.round(Math.hypot(to.getX() - from.getX(), to.getZ() - from.getZ()))));
        point(p, s);
        StoryDialogue.speak(p, List.of(tr("ask." + (1 + p.getRandom().nextInt(ASKS)))), null);
        NenCapabilityProvider.sync(p);
    }

    /** Para probar: una ahí mismo. {@code notebook}, con el cuaderno de Lázaro, que solo se tiene al acabar la trama. */
    public static boolean demo(ServerPlayer p, boolean notebook) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (p.level().dimension() != Level.OVERWORLD || LaMismaCuenta.isBusy(cap)) return false;
        if (cap.getHunterRole() != HunterRole.MEDIC) Professions.choose(p, cap, HunterRole.MEDIC);
        if (notebook && !LaMismaCuenta.isOver(cap)) LaMismaCuenta.finished(cap);
        begin(p, Bounties.somewhere(p, true), draw(p.getRandom(), Tent.BEDS, notebook));
        return true;
    }

    private static void point(ServerPlayer p, ClinicState s) { Compass.point(p, Level.OVERWORLD, s.spot(), GOAL); }

    // ── Cómo acaba ────────────────────────────────────────────────────────────

    /** No queda nadie por ver, o se deja. Se cobra por quien haya salido bien. */
    private static void finish(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        ClinicState s = of(cap);
        int cured = (int) s.patients().stream().filter(Patient::isCured).count();
        boolean perfect = isPerfect(s);
        double times = worth(cap, s);
        s.heal(cured, perfect);
        close(p);
        if (cured > 0) {
            Happenings.pay(p, times, true);
            Professions.earn(p, HunterRole.MEDIC, cfg().professionFind.get());
        }
        StoryDialogue.speak(p, List.of(tr(perfect ? "done.clean" : cured == 0 ? "done.none" : "done." + (1 + p.getRandom().nextInt(DONES)))), null);
        if (perfect) p.playNotifySound(ModSounds.vanilla("ui.toast.challenge_complete"), SoundSource.PLAYERS, 0.5F, 1.2F);
    }

    public static void close(ServerPlayer p) {
        of(p).close();
        Compass.forget(p, GOAL);
        NenCapabilityProvider.sync(p);
    }

    // ── En marcha ─────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(final ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        GOING.removeIf(it -> !it.fades());
        for (ServerPlayer p : List.copyOf(server.getPlayerList().getPlayers())) tick(p);
    }

    private static void tick(ServerPlayer p) {
        ClinicState s = of(p);
        Consult it = NOW.get(p.getUUID());
        if (!s.isOpen()) {
            if (it == null) return;
            NOW.remove(p.getUUID());
            it.leave();
            GOING.add(it);
            return;
        }
        ServerLevel level = p.server.overworld();
        BlockPos at = it == null ? s.spot() : it.center();
        double far = p.level() == level && p.isAlive() && !p.isSpectator() ? Math.hypot(at.getX() + 0.5 - p.getX(), at.getZ() + 0.5 - p.getZ()) : Double.MAX_VALUE, see = cfg().happenSee.get();
        if (it == null) {
            if (far > see || !level.isPositionEntityTicking(at)) return;
            GOING.removeIf(old -> {
                boolean near = old.owner.equals(p.getUUID()) && old.center().closerThan(at, LEAVE);
                if (near) old.clean();
                return near;
            });
            NOW.put(p.getUUID(), new Consult(p, s, level));
        } else if (far > see + LEAVE || it.isBroken()) drop(p);
        else {
            it.tick(p, s);
            if (s.isDone()) finish(p);
        }
    }

    private static void drop(ServerPlayer p) {
        Consult it = NOW.remove(p.getUUID());
        if (it != null) it.clean();
    }

    // ── Sus bloques ───────────────────────────────────────────────────────────

    private static boolean owns(Object level, BlockPos pos) {
        for (Consult it : NOW.values()) if (it.level == level && it.owns(pos)) return true;
        for (Consult it : GOING) if (it.level == level && it.owns(pos)) return true;
        return false;
    }

    @SubscribeEvent
    public static void onTouch(final PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !owns(p.level(), event.getPos())) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        Consult it = NOW.get(p.getUUID());
        if (event.getHand() == InteractionHand.MAIN_HAND && it != null && it.owns(event.getPos())) it.touch(p, event.getPos());
    }

    @SubscribeEvent
    public static void onBreak(final BlockEvent.BreakEvent event) { if (owns(event.getLevel(), event.getPos())) event.setCanceled(true); }

    // ── Al salir ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) { if (event.getEntity() instanceof ServerPlayer p) drop(p); }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        NOW.values().forEach(Consult::clean);
        GOING.forEach(Consult::clean);
        NOW.clear();
        GOING.clear();
    }
}
