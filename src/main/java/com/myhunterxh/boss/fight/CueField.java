package com.myhunterxh.boss.fight;

import com.myhunterxh.network.BossCuePacket;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/** Lo que va a caer en el suelo de un combate: dónde, cuándo y cuánto quita. Lo que se pinta y lo que hace daño es lo mismo ({@link CueArea}). */
public final class CueField {

    private static final int DANGER = 0xFFFF5A3C;

    /** @param share parte de la vida máxima que quita */
    public record Strike(CueArea area, int made, int at, float share, ParticleOptions dust) {}

    private final List<Strike> strikes = new ArrayList<>();
    private int now;

    /** Avisa de una zona que recibirá un golpe dentro de {@code delay} ticks. */
    public void mark(ServerPlayer p, CueArea area, int delay, float share, ParticleOptions dust) { mark(List.of(p), area, delay, share, dust); }

    /** La misma, cuando pelean varios: cae una vez y la ven todos. */
    public void mark(List<ServerPlayer> all, CueArea area, int delay, float share, ParticleOptions dust) {
        strikes.add(new Strike(area, now, now + delay, share, dust));
        for (ServerPlayer p : all) PacketDistributor.sendToPlayer(p, new BossCuePacket(area, delay, DANGER, false));
    }

    /** Pasa un tick. Devuelve lo que cae ahora mismo. */
    public List<Strike> tick() {
        now++;
        List<Strike> falls = strikes.stream().filter(s -> s.at <= now).toList();
        strikes.removeAll(falls);
        return falls;
    }

    public void clear(ServerPlayer p) {
        strikes.clear();
        PacketDistributor.sendToPlayer(p, BossCuePacket.CLEAR);
    }

    // ── Para quien la juega en la CI ──────────────────────────────────────────

    /** ¿Dolería estar ahí? Solo cuenta lo que lleva a la vista al menos {@code react} ticks. */
    public boolean isDanger(Vec3 at, int react) {
        for (Strike s : strikes) if (s.made <= now - react && s.area.contains(at)) return true;
        return false;
    }

    /** ¿Se puede andar {@code far} bloques en esa dirección, a {@code run} por tick, sin que caiga nada encima por el camino? */
    public boolean isSafeWalk(Vec3 from, Vec3 step, double far, double run, int react) {
        for (Strike s : strikes) {
            if (s.made <= now - react && s.area.contains(from.add(step.scale(Math.min(far, run * Math.max(0, s.at - now)))))) return false;
        }
        return true;
    }
}
