package com.myhunterxh.race.gift;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.QuickUse;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.form.Forms;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * De charco en charco, de la gente del agua. Agachado, con las manos vacías y mirando al agua se marca un charco; caben dos, no muy lejos uno de otro.
 * Y agachado dentro de uno se sale por el otro. Un golpe lo corta, y no vale donde tampoco vale cambiar de forma: combates, pruebas y sitios cerrados.
 */
public final class Puddles {

    public static final int MOST = 2;
    /** Desde tan cerca es el mismo charco, y hasta tan lejos, en horizontal y hacia abajo, se está dentro. */
    private static final double SAME = 2.5, WIDE = 1.5, DEEP = 4;
    private static final int BLUE = 0x7FD8FF;
    /** Desde dónde se ven los suyos, en bloques. */
    private static final double SEEN = 32;
    /** Lo más hondo que se busca por dónde sale el agua. */
    private static final int DEPTH = 24;

    private Puddles() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }
    private static Component tr(String key, Object... args) { return Component.translatable("race.myhunterxh.puddle." + key, args); }
    private static void say(ServerPlayer p, String key, Object... args) { p.displayClientMessage(tr(key, args), true); }

    private static boolean isWater(Level level, BlockPos pos) { return level.getFluidState(pos).is(FluidTags.WATER); }

    // ── Marcar ────────────────────────────────────────────────────────────────

    /**
     * El agua que marcaría ahora mismo con un clic, o null si el clic no es suyo. Vale igual en su pantalla, que así sabe si se lo queda. El que ya
     * tiene marcado no cuenta: ahí el clic hace lo de siempre.
     */
    public static @Nullable BlockPos aimed(Player p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!cap.race().is(Race.AGUA) || !p.isShiftKeyDown() || !p.getMainHandItem().isEmpty() || !p.getOffhandItem().isEmpty() || p.isSpectator()
                || QuickUse.PUDDLE.isOff(cap) || Forms.isWorn(p) || p.isEyeInFluid(FluidTags.WATER)) return null;
        if (!(p.pick(p.blockInteractionRange(), 1.0F, true) instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK || !isWater(p.level(), hit.getBlockPos())) return null;
        BlockPos top = hit.getBlockPos();
        for (int i = 0; i < DEPTH && isWater(p.level(), top.above()); i++) top = top.above();
        for (GlobalPos had : cap.race().puddles()) if (had.dimension() == p.level().dimension() && had.pos().closerThan(top, SAME)) return null;
        return top.immutable();
    }

    /** Lo ha pedido su pantalla: aquí se vuelve a mirar todo. */
    public static void mark(ServerPlayer p) {
        BlockPos at = p.isAlive() ? aimed(p) : null;
        if (at != null) mark(p, at);
    }

    public static void mark(ServerPlayer p, BlockPos at) {
        RaceState s = NenCapabilityProvider.get(p).race();
        if (Forms.isBarred(p)) {
            say(p, "place");
            return;
        }
        GlobalPos here = GlobalPos.of(p.level().dimension(), at);
        s.addPuddle(here);
        boolean far = false;
        for (GlobalPos other : List.copyOf(s.puddles())) {
            if (other.equals(here) || reach(other, here)) continue;
            s.dropPuddle(other);
            far = true;
        }
        int most = (int) Math.round(cfg().racePuddleFar.get());
        say(p, s.puddles().size() == MOST ? "both" : far ? "far" : "one", most);
        ServerLevel level = p.serverLevel();
        level.sendParticles(ParticleTypes.SPLASH, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 20, 0.3, 0.05, 0.3, 0.1);
        level.playSound(null, at, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 0.7F, 1.4F);
        shine(p, s);
    }

    /** ¿Están en el mismo mundo y a mano uno del otro? */
    private static boolean reach(GlobalPos a, GlobalPos b) { return a.dimension() == b.dimension() && a.pos().closerThan(b.pos(), cfg().racePuddleFar.get()); }

    // ── Viajar ────────────────────────────────────────────────────────────────

    public static void tick(ServerPlayer p, RaceState s) {
        if (s.puddles().isEmpty()) return;
        if (p.tickCount % 20 == 0) shine(p, s);
        if (!p.isShiftKeyDown()) s.setDip(0);
        if (s.dip() < 0 || !p.isShiftKeyDown()) return;
        GlobalPos in = s.puddles().size() == MOST && p.hurtTime == 0 && !QuickUse.PUDDLE.isOff(NenCapabilityProvider.get(p)) ? inside(p, s) : null;
        if (in == null) {
            s.setDip(0);
            return;
        }
        if (s.dip() == 0) {
            Component no = refusal(p, s);
            if (no != null) {
                p.displayClientMessage(no, true);
                s.setDip(-1);
                return;
            }
            p.level().playSound(null, p.blockPosition(), SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, SoundSource.PLAYERS, 0.5F, 1.3F);
        }
        s.setDip(s.dip() + 1);
        p.serverLevel().sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, p.getX(), p.getY() + 0.2, p.getZ(), 3, 0.3, 0.3, 0.3, 0.05);
        if (s.dip() < cfg().racePuddleHold.get()) return;
        s.setDip(-1); // y hasta que se levante, aquí no pasa nada más
        travel(p, s, in);
    }

    /** En cuál de los suyos está metido, o null. */
    private static @Nullable GlobalPos inside(ServerPlayer p, RaceState s) {
        if (!p.isInWater()) return null;
        for (GlobalPos at : s.puddles()) {
            Vec3 d = p.position().subtract(Vec3.atBottomCenterOf(at.pos()));
            if (at.dimension() == p.level().dimension() && Math.abs(d.x) <= WIDE && Math.abs(d.z) <= WIDE && d.y <= 1 && d.y >= -DEEP) return at;
        }
        return null;
    }

    /** Lo que gasta un viaje. Sin el Nen abierto, nada. */
    private static float cost(INenCapability cap) { return cap.isNenUnlocked() ? (float) (cap.getMaxAura() * cfg().racePuddleCost.get()) : 0; }

    private static @Nullable Component refusal(ServerPlayer p, RaceState s) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (Forms.isBarred(p) || p.isPassenger() || p.isVehicle()) return tr("place");
        long wait = s.puddleWait(p.level().getGameTime());
        if (wait > 0) return tr("wait", wait / 20 + 1);
        return cost(cap) > cap.getCurrentAura() ? tr("aura") : null;
    }

    private static void travel(ServerPlayer p, RaceState s, GlobalPos from) {
        GlobalPos to = s.puddles().stream().filter(at -> !at.equals(from)).findFirst().orElse(null);
        if (to == null) return;
        ServerLevel level = p.serverLevel();
        if (!isWater(level, to.pos())) { // esto carga el trozo
            s.dropPuddle(to);
            say(p, "gone");
            return;
        }
        Vec3 out = exit(p, level, to.pos());
        if (out == null) {
            say(p, "blocked");
            return;
        }
        INenCapability cap = NenCapabilityProvider.get(p);
        if (cost(cap) > 0) cap.consumeAura(cost(cap), false);
        s.restPuddles(level.getGameTime() + cfg().racePuddleRest.get());
        s.setWet(RaceState.SOAKED);
        s.tryOut(1);
        splash(level, p.position());
        Landing.to(p, level, out, p.getYRot(), p.getXRot());
        splash(level, out);
        NenCapabilityProvider.sync(p);
    }

    /** Dónde cabe de pie: encima del agua o, si hay un techo bajo, dentro. */
    private static @Nullable Vec3 exit(ServerPlayer p, ServerLevel level, BlockPos at) {
        for (double y : new double[] {0.9, 0, -0.9}) {
            Vec3 out = Vec3.atBottomCenterOf(at).add(0, y, 0);
            if (level.noCollision(p, p.getDimensions(Pose.STANDING).makeBoundingBox(out))) return out;
        }
        return null;
    }

    private static void splash(ServerLevel level, Vec3 at) {
        level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.4, at.z, 40, 0.4, 0.3, 0.4, 0.2);
        level.sendParticles(ParticleTypes.BUBBLE_POP, at.x, at.y + 0.8, at.z, 16, 0.4, 0.5, 0.4, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.PLAYERS, 0.7F, 1.2F);
    }

    /** Sus charcos brillan, solo para él: así sabe dónde están. */
    private static void shine(ServerPlayer p, RaceState s) {
        for (GlobalPos at : new ArrayList<>(s.puddles())) {
            if (at.dimension() != p.level().dimension() || at.pos().distToCenterSqr(p.position()) > SEEN * SEEN) continue;
            Vec3 c = Vec3.atBottomCenterOf(at.pos());
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4;
                p.serverLevel().sendParticles(p, Dust.of(BLUE, 0.8F), false, c.x + Math.cos(a) * 0.6, c.y + 1, c.z + Math.sin(a) * 0.6, 1, 0, 0.04, 0, 0);
            }
        }
    }
}
