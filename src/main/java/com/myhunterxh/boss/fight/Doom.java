package com.myhunterxh.boss.fight;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.expedition.Districts.Answer;
import com.myhunterxh.expedition.Expedition;
import com.myhunterxh.fusion.Blow;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.BossCuePacket;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Los golpes letales: los de las Calamidades, los dos gigantes y los siete jefes en su versión fuerte. Tumban aunque se tenga la vida entera, y ni el Ken los para.
 * Por eso son los que más avisan: el suelo se pone negro con el borde rojo, suena un latido que se acelera y en la pantalla sale cómo librarse. Siempre hay un sitio
 * donde no llegan y tiempo de sobra para estar en él, que lo mira la CI jugándolos todos.
 */
public final class Doom {

    /** El negro del suelo: lo que se pinta de este color tumba. Y el hueco en el que no. */
    public static final int COLOR = 0xFF14040A, HOLE = 0xFF6BFFA0;
    private static final int RED = 0xFF3B4E;
    /** Cuando queda menos que esto ya no se enseña lo que estaba escondido: no serviría de nada. */
    private static final int LAST_LOOK = 4;

    private static final class Strike {
        final CueArea area;
        final List<CueArea> holes;
        final int made, at;
        /** Con qué se ven los huecos, y si ya se han visto. Null: están a la vista. */
        @Nullable final Answer opens;
        boolean seen;
        @Nullable final Runnable then;

        Strike(CueArea area, List<CueArea> holes, int made, int at, @Nullable Answer opens, @Nullable Runnable then) {
            this.area = area;
            this.holes = holes;
            this.made = made;
            this.at = at;
            this.opens = opens;
            this.then = then;
            seen = opens == null;
        }

        boolean kills(Vec3 who) { return area.contains(who) && holes.stream().noneMatch(h -> h.contains(who)); }
    }

    private final ServerLevel level;
    private final List<Strike> strikes = new ArrayList<>();
    private int now, warned, taken;

    public Doom(ServerLevel level) { this.level = level; }

    public static boolean isOn() { return NenConfig.COMMON.doomOn.get(); }

    // ── Avisar ────────────────────────────────────────────────────────────────

    /** Dice cuál viene y cómo librarse de él. */
    public static void warn(ServerPlayer p, String id) {
        String key = "doom.myhunterxh." + id;
        Expedition.title(p, Component.translatable(key).withColor(RED), Component.translatable(key + ".how"));
        p.serverLevel().playSound(null, p.blockPosition(), ModSounds.DOOM.get(), SoundSource.HOSTILE, 1.4F, 1.0F);
    }

    /** El consejo del primero de todos, cuando ya ha caído: antes taparía la línea que dice cómo librarse. */
    static void tip(ServerPlayer p) { Tutorial.once(p, "doom", "tutorial.myhunterxh.doom"); }

    /** Dentro de {@code lead} ticks, quien esté ahí cae. {@code then}: lo que viene justo después. */
    public void kill(ServerPlayer p, CueArea area, int lead, @Nullable Runnable then) {
        strikes.add(new Strike(area, List.of(), now, now + lead, null, then));
        PacketDistributor.sendToPlayer(p, new BossCuePacket(area, lead, COLOR, false));
    }

    public void kill(ServerPlayer p, CueArea area, int lead) { kill(p, area, lead, null); }

    /** Cae en todo el suelo menos en {@code hole}. Con {@code opens}, el hueco solo se ve con esa técnica. */
    public void flood(ServerPlayer p, CueArea floor, CueArea hole, int lead, @Nullable Answer opens, @Nullable Runnable then) {
        Strike s = new Strike(floor, List.of(hole), now, now + lead, opens, then);
        strikes.add(s);
        PacketDistributor.sendToPlayer(p, new BossCuePacket(floor, lead, COLOR, false));
        if (s.seen) PacketDistributor.sendToPlayer(p, new BossCuePacket(hole, lead, HOLE, true));
    }

    /** Lo que se pinta en negro es el reflejo: donde cae de verdad es en la otra mitad. Con {@code opens}, lo negro se ve como lo que es, el sitio bueno. */
    public void mirror(ServerPlayer p, CueArea real, CueArea painted, int lead, Answer opens) {
        strikes.add(new Strike(real, List.of(painted), now, now + lead, opens, null));
        PacketDistributor.sendToPlayer(p, new BossCuePacket(painted, lead, COLOR, false));
    }

    // ── Cada tick ─────────────────────────────────────────────────────────────

    /** Pasa un tick. Devuelve si sigue habiendo alguno por caer. */
    public boolean tick(ServerPlayer p) {
        if (strikes.isEmpty()) return false;
        now++;
        int left = left();
        for (Strike s : strikes) {
            if (s.seen || s.at - now <= LAST_LOOK || !s.opens.isHeld(NenCapabilityProvider.get(p))) continue;
            s.seen = true;
            for (CueArea hole : s.holes) PacketDistributor.sendToPlayer(p, new BossCuePacket(hole, s.at - now, HOLE, true));
            sound(p, "block.amethyst_block.resonate", 1.2F, 1.3F);
        }
        beat(level, p.blockPosition(), left);
        for (Strike s : List.copyOf(strikes)) if (s.at <= now) land(p, s);
        return !strikes.isEmpty();
    }

    /** El latido, que se acelera según falta menos. */
    static void beat(ServerLevel level, BlockPos at, int left) {
        if (left <= 0 || left % (left > 40 ? 14 : left > 18 ? 9 : 5) != 0) return;
        level.playSound(null, at, ModSounds.vanilla("entity.warden.heartbeat"), SoundSource.HOSTILE, 2.0F, left > 40 ? 0.8F : left > 18 ? 1.0F : 1.25F);
    }

    /** Cae en esas zonas: lo que se ve y lo que se oye. */
    static void fall(ServerLevel level, BlockPos at, List<CueArea> areas) {
        for (CueArea a : areas) burst(level, a, List.of());
        level.playSound(null, at, ModSounds.vanilla("entity.warden.sonic_boom"), SoundSource.HOSTILE, 1.6F, 0.55F);
    }

    private void land(ServerPlayer p, Strike s) {
        strikes.remove(s);
        burst(level, s.area, s.holes);
        sound(p, "entity.warden.sonic_boom", 1.6F, 0.55F);
        if (s.kills(p.position())) strike(p, level.damageSources().magic());
        else sound(p, "block.amethyst_block.resonate", 1.2F, 1.5F);
        tip(p);
        if (s.then != null) s.then.run();
    }

    /** Lo que se ve al caer: el suelo entero que levanta humo negro. */
    static void burst(ServerLevel level, CueArea a, List<CueArea> holes) {
        double reach = a.shape() == CueArea.Shape.RING ? a.b() : a.a();
        for (int i = 0; i < 90; i++) {
            Vec3 at = new Vec3(a.x() + (level.random.nextDouble() * 2 - 1) * reach, a.y() + 0.2, a.z() + (level.random.nextDouble() * 2 - 1) * reach);
            if (!a.contains(at) || holes.stream().anyMatch(h -> h.contains(at))) continue;
            level.sendParticles(ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.4, at.z, 3, 0.4, 0.5, 0.4, 0.05);
            level.sendParticles(ParticleTypes.CRIMSON_SPORE, at.x, at.y + 0.8, at.z, 4, 0.4, 0.7, 0.4, 0.02);
        }
    }

    /** Lo tumba. No pasa por su defensa, ni por la postura ni por la armadura; un Tótem de la Inmortalidad, o lo que salve de morir, sí vale. */
    public static void tumble(ServerPlayer p, DamageSource by) { Blow.fixed(p, by, (float) (p.getMaxHealth() * NenConfig.COMMON.doomShare.get())); }

    /** Lo mismo, contándolo. */
    public void strike(ServerPlayer p, DamageSource by) {
        taken++;
        tumble(p, by);
    }

    /** Uno que no es una zona del suelo (la última estrofa de Nana): solo se avisa. */
    public void announce(ServerPlayer p, String id) {
        warned++;
        warn(p, id);
    }

    public void clear() { strikes.clear(); }

    private void sound(ServerPlayer p, String id, float volume, float pitch) { level.playSound(null, p.blockPosition(), ModSounds.vanilla(id), SoundSource.HOSTILE, volume, pitch); }

    // ── Para quien lo juega en la CI ──────────────────────────────────────────

    public boolean isComing() { return !strikes.isEmpty(); }

    /** Los ticks que le faltan al primero. */
    public int left() { return strikes.stream().mapToInt(s -> s.at - now).min().orElse(0); }

    /** Cuántos ha avisado y cuántos han tumbado a quien juega. */
    public int warned() { return warned; }
    public int taken() { return taken; }

    /** Hay un hueco, y aún no se le ha visto. */
    public boolean isUnseen() { return strikes.stream().anyMatch(s -> !s.seen && s.opens == Answer.GYO); }

    /** ¿Tumbaría estar ahí? Solo cuenta lo que lleva a la vista al menos {@code react} ticks. */
    public boolean isDanger(Vec3 at, int react) {
        for (Strike s : strikes) if (s.made <= now - react && (s.seen || s.opens != Answer.GYO) && s.kills(at)) return true;
        return false;
    }

    /** ¿Se puede ir a {@code far} bloques en esa dirección, a {@code run} por tick, y estar a salvo cuando caiga? */
    public boolean isSafeWalk(Vec3 from, Vec3 step, double far, double run, int react) {
        for (Strike s : strikes) {
            if (s.made <= now - react && (s.seen || s.opens != Answer.GYO) && s.kills(from.add(step.scale(Math.min(far, run * Math.max(0, s.at - now)))))) return false;
        }
        return true;
    }
}
