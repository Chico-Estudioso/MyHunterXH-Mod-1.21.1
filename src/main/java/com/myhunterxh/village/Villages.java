package com.myhunterxh.village;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.boss.BossArena;
import com.myhunterxh.dimension.continent.Hollow;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.expedition.Expedition;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import com.myhunterxh.village.tale.Tales;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.EnumMap;
import java.util.Map;
import javax.annotation.Nullable;

/**
 * Las aldeas escondidas de cada raza: quién puede entrar, por dónde se entra y se sale, y quién hay dentro. Dónde está cada una lo dice {@link Hollow}; cómo se ve
 * su entrada, {@link Threshold}; quién vive en ella, {@link Kin}.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Villages {

    /** Cada cuánto se mira quién hay cerca, en ticks. */
    private static final int EVERY = 20, LOOK = 5;
    /** Hasta dónde se puede trepar por la pared de la hoya. Más allá no hay nada. */
    private static final double CREST = 88;
    /** Donde se aparece al entrar: en el callejón, ya pasada la puerta. */
    private static final BlockPos ARRIVAL = new BlockPos(0, 1, Hollow.GATE + 4);

    private static final Map<Hollow, Village> OPEN = new EnumMap<>(Hollow.class);

    private Villages() {}

    /** Cómo se llama la aldea. */
    public static Component label(Hollow home) { return tr(home.id()); }

    static Component tr(String key, Object... args) { return Component.translatable("village.myhunterxh." + key, args); }

    // ── Dónde ─────────────────────────────────────────────────────────────────

    /** La aldea de esa raza, o null si todavía no tiene. */
    public static @Nullable Hollow of(Race race) {
        for (Hollow home : Hollow.values()) if (home.name().equals(race.name())) return home;
        return null;
    }

    /** De qué raza es esa aldea. */
    public static Race race(Hollow home) { return Race.valueOf(home.name()); }

    /** El sitio del mundo que le toca a un punto de su plano. */
    public static BlockPos at(Hollow home, int x, int y, int z) { return new BlockPos(home.x + x, Hollow.FLOOR + y, home.z + z); }

    /** En qué aldea está, o null. */
    public static @Nullable Hollow where(ServerPlayer p) { return Porpora.isInside(p) ? Hollow.at(p.getX(), p.getZ()) : null; }

    // ── Quién puede ───────────────────────────────────────────────────────────

    /** ¿Es de los suyos? Quien está de visita, para probar, también. */
    public static boolean isWelcome(ServerPlayer p, Hollow home) {
        INenCapability cap = NenCapabilityProvider.get(p);
        return of(cap.race().race()) == home || cap.expedition().isGuest();
    }

    /** ¿Puede estar en ese punto? Dentro de su hoya, hasta la cresta. */
    public static boolean holds(ServerPlayer p, double x, double z) {
        Hollow home = Hollow.at(x, z);
        return home != null && home.from(x, z) <= CREST && isWelcome(p, home);
    }

    // ── Entrar y salir ────────────────────────────────────────────────────────

    public static void enter(ServerPlayer p, Hollow home) {
        ServerLevel level = p.server.getLevel(Porpora.DIM);
        if (level == null || BossArena.isInFight(p.getUUID())) return;
        p.stopRiding();
        NenCapabilityProvider.get(p).village().find(home);
        Tales.entered(p, home);
        Races.share(p);
        Landing.to(p, level, Vec3.atBottomCenterOf(at(home, ARRIVAL.getX(), ARRIVAL.getY(), ARRIVAL.getZ())), 0, 0);
        Expedition.title(p, tr(home.id()), Component.empty());
        p.playNotifySound(SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.AMBIENT, 1, 0.6F);
    }

    /** Por la puerta grande, de vuelta al claro. */
    public static void leave(ServerPlayer p, Hollow home) {
        Threshold.travel(p, home, 4);
        p.playNotifySound(SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.AMBIENT, 1, 0.8F);
    }

    /** Donde vuelve a levantarse quien cae en su aldea, o null si no estaba en ella. */
    public static @Nullable Vec3 shelter(ServerPlayer p) {
        return holds(p, p.getX(), p.getZ()) ? Vec3.atBottomCenterOf(at(Hollow.at(p.getX(), p.getZ()), ARRIVAL.getX(), ARRIVAL.getY(), ARRIVAL.getZ())) : null;
    }

    /** Delante de su entrada, a esos pasos, con el Continente abierto. Para probar. */
    public static void visit(ServerPlayer p, Hollow home, boolean inside) {
        if (!Porpora.isInside(p) && !Porpora.enter(p)) return;
        NenCapabilityProvider.get(p).expedition().setGuest(true);
        if (inside) enter(p, home);
        else Threshold.travel(p, home, 14);
    }

    /** ¿Ha visto ya la entrada? */
    public static boolean sees(ServerPlayer p, Hollow home) { return Threshold.isSeen(p, home); }

    /** El suelo del centro de su entrada. */
    public static BlockPos door(ServerLevel level, Hollow home) { return Threshold.feet(level, home); }

    @SubscribeEvent
    public static void onUse(final PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        Hollow home = where(p);
        if (home == null || !isGate(home, event.getPos())) return;
        leave(p, home);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    /** Una de las hojas de la puerta, o su tranca. */
    private static boolean isGate(Hollow home, BlockPos pos) {
        int x = pos.getX() - home.x, y = pos.getY() - Hollow.FLOOR, z = pos.getZ() - home.z;
        return Math.abs(x) <= Hollow.LANE && y >= 1 && y <= 9 && (z == Hollow.GATE || z == Hollow.GATE + 1);
    }

    // ── La gente ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(final ServerTickEvent.Post event) {
        int now = event.getServer().getTickCount();
        Tourney.tick(event.getServer());
        Passers.tick(event.getServer());
        ServerLevel level = now % LOOK == 0 ? event.getServer().getLevel(Porpora.DIM) : null;
        if (level == null) return;
        for (ServerPlayer p : java.util.List.copyOf(level.players())) if (p.isAlive() && !p.isSpectator()) Threshold.tick(p, now % EVERY == 0);
        if (now % EVERY != 0) return;
        for (Hollow home : Hollow.values()) {
            Village it = OPEN.get(home);
            if (it == null && level.players().stream().anyMatch(p -> home.from(p.getX(), p.getZ()) < Hollow.REACH)) OPEN.put(home, it = new Village(home));
            if (it != null) it.tick(level);
        }
    }

    /** Lo manda a otro sitio del plano, andando. Con {@code from}, sale de ahí. False si no está. */
    public static boolean send(Hollow home, Kin kin, @Nullable BlockPos from, BlockPos to) {
        Village it = OPEN.get(home);
        return it != null && it.send(kin, from, to);
    }

    /** Los que pasean se acercan a mirar. */
    public static void gather(Hollow home, BlockPos to) { if (OPEN.get(home) != null) OPEN.get(home).gather(to); }

    /** Cada uno vuelve a lo suyo. */
    public static void settle(Hollow home) { if (OPEN.get(home) != null) OPEN.get(home).settle(); }

    /** Los que hay ahora mismo en esa aldea y los que tendría que haber. */
    public static int[] headcount(Hollow home) {
        Village it = OPEN.get(home);
        return it == null ? new int[2] : it.headcount();
    }

    /** Quien hace eso en esa aldea, si hay alguien para verlo. */
    public static @Nullable CastEntity one(Hollow home, Kin kin) {
        Village it = OPEN.get(home);
        return it == null ? null : it.one(kin);
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Threshold.forget(p);
        Tourney.forget(p);
        Passers.forget(p);
        Sayings.forget(p);
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        Tourney.forgetAll();
        OPEN.values().forEach(Village::close);
        OPEN.clear();
        Threshold.forgetAll();
        Passers.forgetAll();
        Sayings.forgetAll();
    }
}
