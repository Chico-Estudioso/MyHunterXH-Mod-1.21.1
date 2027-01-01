package com.myhunterxh.heist;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.events.NenSpawnGate;
import com.myhunterxh.happening.Happening;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.plot.nombre.ElNombre;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Quien viene de vez en cuando a por quien lleva el nombre. Lo tiene delante y no lo reconoce, así que pregunta. Se le puede mandar a otro sitio o decirle la
 * verdad: entonces pelea, hasta que se rinde o hasta que lo pierde de vista y se le olvida. No hacerle caso no cuesta nada, y perder tampoco.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Chaser extends Stage {

    private enum Phase { COMES, ASKS, FIGHT, LEAVES }

    /** Desde dónde viene, a cuánto se para, a cuánto se le deja atrás. */
    private static final double FROM = 22, NEAR = 3.5, AWAY = 56;
    /** Lo que tarda en cansarse de buscar, de esperar y de irse; y lo que tarda en olvidarse. */
    private static final int WALKS = 900, WAITS = 1200, GOES = 90, FORGETS = 60;
    private static final int EVERY = 100;

    private static final Map<UUID, Chaser> NOW = new HashMap<>();

    private final CastEntity who;
    private Phase phase = Phase.COMES;
    private int timer = WALKS, unseen;

    private Chaser(ServerPlayer p, ServerLevel level, BlockPos from) {
        super(p, level, from);
        who = place(Cast.PERSEGUIDOR, mid, p.position());
        who.calm();
        who.setNoAi(false);
        who.carry(new ItemStack(Items.SPYGLASS));
    }

    // ── Cuándo viene ──────────────────────────────────────────────────────────

    public static @Nullable Chaser of(ServerPlayer p) { return NOW.get(p.getUUID()); }

    /** Cada tantos días, en la superficie, lejos de su cama y sin nada a medias. El primero no llega hasta que pasan. */
    private static void watch(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        HeistState s = Heists.of(cap);
        int days = NenConfig.COMMON.heistChase.get();
        if (days == 0 || cap.getHunterRole() != HunterRole.OUTLAW || !ElNombre.isNobody(cap)) return;
        long day = Bounties.day(p.server.overworld());
        if (!s.expects(day, days)) s.chase(day + days);
        if (day < s.chase() || p.level().dimension() != Level.OVERWORLD || p.isCreative() || s.isOpen() || Plots.of(p) != null || !Happenings.isCalm(p, cap) || StoryDialogue.isPlaying(p) || StoryChoices.openTicket(p) != 0 || NenSpawnGate.isHome(p)
                || p.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getBlockX(), p.getBlockZ()) - p.getY() > 4) return;
        s.chase(day + days);
        come(p);
    }

    /** Ya viene, por la espalda. */
    public static void come(ServerPlayer p) {
        Chaser old = NOW.remove(p.getUUID());
        if (old != null) old.clean();
        ServerLevel level = p.serverLevel();
        BlockPos from = Bounties.isPinned(p.getUUID()) ? Bounties.somewhere(p, true) : Happening.settle(level, BlockPos.containing(p.position().subtract(Vec3.directionFromRotation(0, p.getYRot()).scale(FROM))));
        NOW.put(p.getUUID(), new Chaser(p, level, from));
    }

    @Override
    public String phase() { return phase.name().toLowerCase(Locale.ROOT); }

    @Override
    public boolean isFighting() { return phase == Phase.FIGHT; }

    // ── Lo que hace ───────────────────────────────────────────────────────────

    private boolean tick(ServerPlayer p) {
        if (who.isRemoved() || !who.isAlive() || p.level() != level || !p.isAlive() || who.distanceTo(p) > AWAY || --timer <= 0 && phase == Phase.LEAVES) return false;
        switch (phase) {
            case COMES -> {
                if (timer <= 0) leave(p, "bored");
                else if (who.distanceTo(p) > NEAR) { if (timer % 10 == 0) who.getNavigation().moveTo(p, 0.9); }
                else {
                    who.getNavigation().stop();
                    who.face(p.position());
                    who.triggerAnim("greet");
                    go(Phase.ASKS, WAITS);
                    say(p, "hello");
                }
            }
            case ASKS -> {
                who.getLookControl().setLookAt(p);
                if (who.distanceTo(p) > FROM || timer <= 0 && StoryChoices.openTicket(p) == 0) leave(p, "bored");
            }
            case FIGHT -> {
                if (!p.isCreative()) who.setTarget(p);
                boolean sees = NenCapabilityProvider.get(p).getActiveTechnique() != NenTechnique.ZETSU && who.hasLineOfSight(p);
                unseen = sees ? 0 : unseen + 1;
                if (unseen > FORGETS) leave(p, "forgot");
            }
            default -> { }
        }
        return true;
    }

    private void go(Phase to, int time) {
        phase = to;
        timer = time;
    }

    /** Dice lo suyo y se va por donde ha venido. */
    private void leave(ServerPlayer p, String line) {
        go(Phase.LEAVES, GOES);
        who.alone();
        who.glow(null);
        who.getNavigation().moveTo(mid.x, mid.y, mid.z, 1.1);
        say(p, line);
    }

    private static void say(ServerPlayer p, String line) { StoryDialogue.speak(p, List.of(Heists.tr("chase." + line)), null); }

    @Override
    protected void spoken(ServerPlayer p, CastEntity c) {
        if (phase != Phase.ASKS) return;
        c.triggerAnim("talk_both");
        StoryChoices.ask(p, c.actor(), c.cast().label(), Heists.tr("chase.ask"), List.of(option("there"), option("me")), this::told, null);
    }

    private static StoryChoices.Option option(String id) { return new StoryChoices.Option(id, Heists.tr("chase.ask." + id), Heists.tr("chase.ask." + id + ".what")); }

    private void told(ServerPlayer p, String pick) {
        if (of(p) != this || phase != Phase.ASKS) return;
        if (pick.equals("me")) fight(p);
        else {
            leave(p, "there");
            Happenings.pay(p, NenConfig.COMMON.heistChaseTip.get(), false);
        }
    }

    // ── Si se le dice la verdad ───────────────────────────────────────────────

    private void fight(ServerPlayer p) {
        go(Phase.FIGHT, WAITS);
        who.measure(p, 1, NenType.ENHANCER, random);
        who.setTarget(p);
        sound(who.position(), SoundEvents.BOOK_PAGE_TURN, 0.8F);
        say(p, "me");
    }

    /** Pegarle es contestarle. */
    @Override
    public boolean struck(CastEntity c, DamageSource source) {
        ServerPlayer p = player();
        if (p == null || source.getEntity() != p || phase == Phase.LEAVES) return false;
        if (phase != Phase.FIGHT) {
            StoryChoices.clear(p);
            fight(p);
        }
        return true;
    }

    @Override
    public boolean yields(CastEntity c) {
        ServerPlayer p = player();
        if (p == null || phase != Phase.FIGHT) return true;
        leave(p, "won");
        Happenings.pay(p, NenConfig.COMMON.heistChaseWin.get(), true);
        return true;
    }

    /** No mata a nadie: en cuanto lo tiene, se le olvida qué tenía. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLethal(final LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || of(p) == null || event.getSource().getEntity() != of(p).who) return;
        event.setCanceled(true);
        p.setHealth(p.getMaxHealth() * 0.5F);
        p.clearFire();
        of(p).leave(p, "caught");
    }

    // ── En marcha ─────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(final ServerTickEvent.Post event) {
        NOW.entrySet().removeIf(e -> {
            ServerPlayer p = event.getServer().getPlayerList().getPlayer(e.getKey());
            if (p != null && e.getValue().tick(p)) return false;
            e.getValue().clean();
            return true;
        });
        if (event.getServer().getTickCount() % EVERY == 0) for (ServerPlayer p : List.copyOf(event.getServer().getPlayerList().getPlayers())) if (of(p) == null) watch(p);
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        NOW.values().forEach(Chaser::clean);
        NOW.clear();
    }
}
