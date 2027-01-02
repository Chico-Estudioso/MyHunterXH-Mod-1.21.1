package com.myhunterxh.hatsu.strike;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.BossArena;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.island.IslandShape;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.form.Forms;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Ocho nodos. Cada pulsación abre uno: algo más de velocidad y de fuerza, y algo más de vida perdida por segundo. El octavo cobra aparte: días de
 * Minecraft sin Nen.
 *
 * <p>Lo que queda por pagar va con las recargas de los Hatsus, que ya se guardan, pasan la muerte y bajan solas; se apunta al abrir el octavo, así que
 * salirse de la partida no lo perdona. Para que nadie se quede atascado, la deuda espera mientras se está en una parte de la historia, un examen, una
 * lección o el Continente Oscuro ({@link #isSpared}); allí tampoco se abre el octavo. Dormir una noche entera quita medio día, y renacer, toda.</p>
 */
public final class EightNodes implements MauEffects.Active {

    public static final int ALL = 8;
    /** Ticks que quedan con alguno abierto, y los que faltan para recuperar el Nen. */
    private static final String OPEN = "nodos_abiertos", OWED = "octavo_nodo";
    public static final int DAY = 24_000;
    /** Para confirmar el octavo: ni de un doble toque sin querer, ni un rato después. */
    private static final int SURE_FROM = 10, SURE_TO = 120;
    /** Por debajo de un segundo la deuda se acaba sola, esté donde esté. */
    private static final int SLACK = 20;
    private static final ResourceLocation SPEED = MyHunterXH.id("eight_nodes_speed"), FORCE = MyHunterXH.id("eight_nodes_force");
    private static final int GOLD = 0xFFD23C, HOT = 0xFF4A2A;

    private static final Map<UUID, EightNodes> BY = new HashMap<>();

    private final ServerPlayer p;
    private final ServerLevel level;
    private int open, left, age;
    private long asked = Long.MIN_VALUE / 2;

    private EightNodes(ServerPlayer p) {
        this.p = p;
        this.level = p.serverLevel();
        this.left = NenConfig.COMMON.strikeEightTicks.get();
    }

    private static @Nullable EightNodes of(ServerPlayer p) { return BY.get(p.getUUID()); }

    /** Cuántos tiene abiertos. */
    public static int count(ServerPlayer p) { return of(p) == null ? 0 : of(p).open; }

    /** Los ticks que le quedan. */
    public static int left(ServerPlayer p) { return of(p) == null ? 0 : of(p).left; }

    /** ¿Tiene alguno abierto? Lo sabe también su pantalla. */
    public static boolean isOpen(INenCapability cap) { return cap.getHatsuCooldown(OPEN) > 0; }

    /** Ticks que le quedan sin Nen. */
    public static int owed(INenCapability cap) { return cap.getHatsuCooldown(OWED); }

    /** Donde la deuda espera: sitios de los que solo se sale con el Nen en la mano. En un combate de jefe se puede perder y volver, así que ahí no. */
    public static boolean isSpared(ServerPlayer p) {
        return Forms.isBarred(p) && !BossArena.isInFight(p.getUUID()) || Porpora.isInside(p) && !IslandShape.isNear(p.getX(), p.getZ());
    }

    // ── Abrir ─────────────────────────────────────────────────────────────────

    /** Una pulsación: abre el siguiente. Devuelve por qué no, o null si lo ha abierto. */
    public static @Nullable String next(ServerPlayer p) {
        EightNodes n = of(p);
        if (n == null) {
            if (p.getHealth() <= p.getMaxHealth() * floor()) return "no_life";
            n = new EightNodes(p);
            BY.put(p.getUUID(), n);
            MauEffects.add(n);
        }
        if (n.open == ALL) return "all_open";
        if (n.open == ALL - 1) {
            if (isSpared(p)) return "eighth_here";
            long since = p.level().getGameTime() - n.asked;
            if (since < SURE_FROM) return "eighth";
            if (since > SURE_TO) {
                n.asked = p.level().getGameTime();
                HatsuLook.sound(n.level, p.position(), SoundEvents.WARDEN_HEARTBEAT, 1.5F, 0.6F);
                return "eighth";
            }
            n.last();
        }
        n.open++;
        n.strengthen(n.open);
        n.mark();
        n.burst();
        p.displayClientMessage(Component.translatable("hatsu.myhunterxh.eight_nodes.open", n.open, ALL), true);
        return null;
    }

    /** Los cierra él. False si no tenía ninguno abierto. */
    public static boolean shut(ServerPlayer p) {
        EightNodes n = of(p);
        if (n == null) return false;
        n.end();
        return true;
    }

    /** El octavo: dura lo suyo, y lo que cuesta se apunta ya. */
    private void last() {
        left = NenConfig.COMMON.strikeEightLast.get();
        NenCapabilityProvider.get(p).setHatsuCooldown(OWED, left + NenConfig.COMMON.strikeEightDays.get() * DAY);
    }

    private static double floor() { return NenConfig.COMMON.strikeEightFloor.get(); }

    private void strengthen(int nodes) {
        NenConfig c = NenConfig.COMMON;
        Races.set(p, Attributes.MOVEMENT_SPEED, SPEED, nodes * c.strikeEightSpeed.get(), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        Races.set(p, Attributes.ATTACK_DAMAGE, FORCE, nodes * c.strikeEightDamage.get() + (nodes == ALL ? c.strikeEightDamageLast.get() : 0), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    /** Su pantalla tiene que saber que están abiertos, para enseñar lo que cuesta el siguiente. */
    private void mark() { NenCapabilityProvider.get(p).setHatsuCooldown(OPEN, left + 2); }

    // ── Mientras duran ────────────────────────────────────────────────────────

    @Override
    public boolean tick() {
        if (BY.get(p.getUUID()) != this) return false;
        if (!p.isAlive() || p.hasDisconnected() || p.level() != level || --left <= 0) {
            end();
            return false;
        }
        age++;
        if (age % 4 == 0) HatsuLook.sparks("eight_nodes", () -> level.sendParticles(Dust.of(Dust.mix(GOLD, HOT, open / (float) ALL), 0.9F + open * 0.06F), p.getX(), p.getY(0.55), p.getZ(), open, 0.3, 0.45, 0.3, 0));
        if (age % 20 != 0) return true;
        float least = (float) (p.getMaxHealth() * floor()), now = p.getHealth() - (float) (p.getMaxHealth() * open * NenConfig.COMMON.strikeEightLife.get());
        p.setHealth(Math.max(Math.min(p.getHealth(), least), now)); // se paga con vida, pero no mata
        if (open > 4) HatsuLook.sound(level, p.position(), SoundEvents.WARDEN_HEARTBEAT, 0.8F, 0.8F + open * 0.08F);
        if (p.getHealth() > least) return true;
        p.displayClientMessage(Component.translatable("hatsu.myhunterxh.eight_nodes.spent"), true);
        end();
        return false;
    }

    private void burst() {
        HatsuLook.sparks("eight_nodes", () -> {
            level.sendParticles(Dust.of(Dust.mix(GOLD, HOT, open / (float) ALL), 1.4F), p.getX(), p.getY(0.5), p.getZ(), 12 + open * 6, 0.4, 0.7, 0.4, 0);
            if (open == ALL) level.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY(0.5), p.getZ(), 3, 0.5, 0.5, 0.5, 0);
            HatsuLook.sound(level, p.position(), ModSounds.vanilla("block.beacon.power_select"), 0.9F, 0.6F + open * 0.14F);
        });
    }

    /** Se cierran: la recarga crece con los que abrió, y si fueron los ocho, ahí se acaba el Nen. */
    private void end() {
        if (!BY.remove(p.getUUID(), this)) return;
        strengthen(0);
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setHatsuCooldown(OPEN, 0);
        HatsuTechnique.applyCooldown(cap, HatsuRegistry.get("eight_nodes"));
        cap.setHatsuCooldown("eight_nodes", cap.getHatsuCooldown("eight_nodes") + open * NenConfig.COMMON.strikeEightRest.get());
        if (open == ALL) cap.setHatsuCooldown(OWED, NenConfig.COMMON.strikeEightDays.get() * DAY);
        if (owed(cap) > 0) collect(p, cap);
        if (p.hasDisconnected()) return;
        HatsuLook.over(p, "eight_nodes");
        HatsuLook.sound(level, p.position(), SoundEvents.BEACON_DEACTIVATE, 0.9F, 0.7F);
        NenCapabilityProvider.sync(p);
    }

    /** Perdona lo que se debe por el octavo. Para las pruebas. */
    public static void forgive(ServerPlayer p) {
        NenCapabilityProvider.get(p).setHatsuCooldown(OWED, 0);
        NenCapabilityProvider.sync(p);
    }

    @Override
    public void close() { end(); }

    // ── La deuda ──────────────────────────────────────────────────────────────

    /** Cada tick: mientras deba, está sin Nen; donde la deuda espera, lo recupera. */
    static void tick(ServerPlayer p, INenCapability cap) {
        int owed = owed(cap);
        if (owed <= SLACK || of(p) != null) return;
        // Las dos cuentas bajan a la vez, salvo un tick de diferencia por quién va primero.
        boolean paying = cap.getCollapseLockout() >= owed - SLACK;
        if (!isSpared(p)) {
            if (!paying) collect(p, cap);
            return;
        }
        cap.setHatsuCooldown(OWED, owed + 1); // aquí no corre: tampoco se paga
        if (!paying) return;
        cap.setCollapseLockout(0);
        p.displayClientMessage(Component.translatable("hatsu.myhunterxh.eight_nodes.spared"), true);
        NenCapabilityProvider.sync(p);
    }

    private static void collect(ServerPlayer p, INenCapability cap) {
        Stances.off(p, cap);
        cap.setCollapseLockout(owed(cap));
        if (p.hasDisconnected()) return;
        p.displayClientMessage(Component.translatable("hatsu.myhunterxh.eight_nodes.owed", (owed(cap) + DAY - 1) / DAY), false);
        NenCapabilityProvider.sync(p);
    }

    /** Una noche dormida entera: el mundo se la salta, así que la deuda también. */
    static void slept(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (owed(cap) <= 0) return;
        int now = Math.max(1, owed(cap) - DAY / 2);
        cap.setHatsuCooldown(OWED, now);
        if (cap.getCollapseLockout() > now) cap.setCollapseLockout(now);
        NenCapabilityProvider.sync(p);
    }

    static void clear() { BY.clear(); }
}
