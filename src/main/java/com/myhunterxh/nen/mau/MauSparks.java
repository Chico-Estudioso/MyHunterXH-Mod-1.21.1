package com.myhunterxh.nen.mau;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.particle.GlowParticleOptions;
import com.myhunterxh.particle.SparkParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/**
 * Cómo se ven las Maus mientras no tengan su dibujo de Blockbench: cada tipo con su material (placas de oro, guiones de luz roja, hierro con filo verde, hilo
 * morado, velo rosa). Todo lo que pintan pasa por aquí: el día que llegue un dibujo, se quita de aquí y no de la Mau.
 */
public final class MauSparks {

    public static final int GOLD = 0xFFD24A, RED = 0xFF2A2A, WHITE = 0xFFFFFF, IRON = 0x9AA1AD, EDGE = 0x4BE06A, THREAD = 0xB45CFF, VEIL = 0xFF8AC8;

    private MauSparks() {}

    public static ParticleOptions dust(int color, float size) { return Dust.of(color, size); }
    public static ParticleOptions glow(int color, float size) { return new GlowParticleOptions(color, size); }
    public static ParticleOptions spark(int color, float size) { return new SparkParticleOptions(color, size); }

    /** El color del material de cada tipo. */
    public static int color(NenType type) {
        return switch (type) {
            case ENHANCER -> GOLD;
            case EMITTER -> RED;
            case CONJURER -> IRON;
            case MANIPULATOR -> THREAD;
            case SPECIALIST -> VEIL;
            default -> type.getColor();
        };
    }

    public static void sound(ServerLevel level, Vec3 at, String vanilla, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, ModSounds.vanilla(vanilla), SoundSource.PLAYERS, volume, pitch);
    }

    public static void dot(ServerLevel level, ParticleOptions what, Vec3 at) { level.sendParticles(what, at.x, at.y, at.z, 1, 0, 0, 0, 0); }

    public static void burst(ServerLevel level, ParticleOptions what, Vec3 at, int many, double spread, double speed) {
        level.sendParticles(what, at.x, at.y, at.z, many, spread, spread, spread, speed);
    }

    /** Un punto cada {@code step} bloques. */
    public static void line(ServerLevel level, ParticleOptions what, Vec3 from, Vec3 to, double step) {
        Vec3 way = to.subtract(from);
        int many = (int) Math.floor(way.length() / step);
        for (int i = 0; i <= many; i++) dot(level, what, from.add(way.scale(many == 0 ? 0 : (double) i / many)));
    }

    /** Guiones sueltos, que corren con {@code shift}: así se ve hacia dónde va. */
    public static void dashes(ServerLevel level, ParticleOptions what, ParticleOptions core, Vec3 from, Vec3 to, double shift) {
        Vec3 way = to.subtract(from);
        double far = way.length();
        if (far < 0.1) return;
        Vec3 one = way.scale(1 / far);
        for (double d = shift % 1.6; d < far; d += 1.6) {
            for (double in = 0; in < 0.8 && d + in < far; in += 0.25) dot(level, what, from.add(one.scale(d + in)));
            dot(level, core, from.add(one.scale(Math.min(far, d + 0.4))));
        }
    }

    public static void ring(ServerLevel level, ParticleOptions what, Vec3 at, double radius, int many) {
        for (int i = 0; i < many; i++) {
            double a = 2 * Math.PI * i / many;
            dot(level, what, at.add(Math.cos(a) * radius, 0, Math.sin(a) * radius));
        }
    }

    /** Una placa plana, de canto hacia quien la mira: cuatro lados y nada dentro. */
    public static void plate(ServerLevel level, ParticleOptions what, Vec3 at, Vec3 side, double w, double h) {
        Vec3 a = side.scale(w / 2), up = new Vec3(0, h / 2, 0);
        Vec3 tl = at.subtract(a).add(up), tr = at.add(a).add(up), bl = at.subtract(a).subtract(up), br = at.add(a).subtract(up);
        line(level, what, tl, tr, 0.16);
        line(level, what, bl, br, 0.16);
        line(level, what, tl, bl, 0.16);
        line(level, what, tr, br, 0.16);
    }

    /** Hacia la derecha de quien mira en esa dirección, sin inclinarse. */
    public static Vec3 side(Vec3 look) {
        Vec3 flat = new Vec3(-look.z, 0, look.x);
        return flat.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : flat.normalize();
    }
}
