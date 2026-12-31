package com.myhunterxh.bounty;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.WantedEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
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

/** Lo que hay ahora mismo en el mundo por culpa de un cartel: aparece al acercarse quien lo lleva y se recoge al irse. Uno por persona. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Pursuits {

    /** Lo de más que hay que alejarse para que se recoja. */
    private static final int LEAVE = 32;

    private static final Map<UUID, Pursuit> NOW = new HashMap<>();
    /** Los de una parada que ya ha pasado: se van por su pie. */
    private static final List<Pursuit> GOING = new ArrayList<>();

    private Pursuits() {}

    // ── Preguntar ─────────────────────────────────────────────────────────────

    public static @Nullable Pursuit of(ServerPlayer p) { return NOW.get(p.getUUID()); }

    private static @Nullable Pursuit of(WantedEntity who) {
        for (Pursuit it : NOW.values()) if (it.has(who)) return it;
        for (Pursuit it : GOING) if (it.has(who)) return it;
        return null;
    }

    private static @Nullable Pursuit at(ServerLevel level, BlockPos pos) {
        for (Pursuit it : NOW.values()) if (it.level == level && it.at.equals(pos) && it.hasFire()) return it;
        return null;
    }

    // ── Lo que le pasa a su gente ─────────────────────────────────────────────

    public static boolean canHurt(WantedEntity who, DamageSource source) {
        Pursuit it = of(who);
        return it == null || it.struck(who, source);
    }

    /** Le han dado el último golpe. True si en vez de caer se queda sin fuerzas. */
    public static boolean corner(WantedEntity who) {
        Pursuit it = of(who);
        return it != null && it.yields(who);
    }

    public static void talk(ServerPlayer p, WantedEntity who) {
        Pursuit it = of(who);
        if (it == null) return;
        if (it.owner.equals(p.getUUID())) it.talk(p, who);
        else p.displayClientMessage(Bounties.tr("not_yours"), true);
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
        BountyState s = Bounties.of(p);
        Pursuit it = NOW.get(p.getUUID());
        if (it != null && it.step != s.step()) {
            NOW.remove(p.getUUID());
            it.leave();
            GOING.add(it);
            it = null;
        }
        if (!s.isOpen()) return;
        ServerLevel level = p.server.overworld();
        double far = p.level() == level && p.isAlive() && !p.isSpectator() ? Math.hypot(s.spot().getX() + 0.5 - p.getX(), s.spot().getZ() + 0.5 - p.getZ()) : Double.MAX_VALUE;
        double see = NenConfig.COMMON.happenSee.get();
        if (it == null) {
            if (far > see || !level.isPositionEntityTicking(s.spot())) return;
            it = new Pursuit(p, s, level);
            NOW.put(p.getUUID(), it);
            if (s.step() != BountyState.Step.CUFFED) Bounties.cuffs(p);
        } else if (it.isLost(far)) {
            drop(p);
            it.escaped(p, s);
        } else if (far > see + LEAVE && !it.isFighting() || it.isBroken()) drop(p);
        else it.tick(p, s);
    }

    /** Recoge lo suyo ahora mismo. */
    static void drop(ServerPlayer p) {
        Pursuit it = NOW.remove(p.getUUID());
        if (it != null) it.clean();
    }

    // ── La hoguera ────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTouch(final PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.getHand() != InteractionHand.MAIN_HAND) return;
        Pursuit it = at(p.serverLevel(), event.getPos());
        if (it == null || it.step != BountyState.Step.CAMP) return;
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (it.owner.equals(p.getUUID())) it.search(p, Bounties.of(p));
    }

    @SubscribeEvent
    public static void onBreak(final BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer p && at(p.serverLevel(), event.getPos()) != null) event.setCanceled(true);
    }

    // ── Al salir ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) { if (event.getEntity() instanceof ServerPlayer p) drop(p); }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        NOW.values().forEach(Pursuit::clean);
        GOING.forEach(Pursuit::clean);
        NOW.clear();
        GOING.clear();
    }
}
