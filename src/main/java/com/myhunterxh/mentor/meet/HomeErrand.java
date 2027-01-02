package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.worldgen.SitePiece;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * El encargo de alguien con casa propia. Sus sitios se dicen dos veces: en el plano de su casa y en campo abierto, contados desde donde está esa persona, por si se monta donde no
 * hay casa.
 */
abstract class HomeErrand extends Errand {

    /** Su casa, o null si esto se ha montado en campo abierto. */
    protected final @Nullable SitePiece house;

    /** {@code x, y, z}: en qué punto de su casa está el centro. */
    protected HomeErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable SitePiece house, int x, int y, int z) {
        super(p, level, house != null ? house.at(x, y, z) : firm(p, level, want), teacher);
        this.house = house;
    }

    /** Ese punto del plano o, sin casa, a esos bloques del centro y a ras de suelo. */
    protected final Vec3 spot(int x, int y, int z, double outX, double outZ) { return house != null ? Vec3.atBottomCenterOf(house.at(x, y, z)) : ground(outX, outZ); }

    /** ¿Lo tiene en la mira? */
    protected static boolean looks(ServerPlayer p, Vec3 at, double degrees) {
        Vec3 to = at.subtract(p.getEyePosition());
        return to.lengthSqr() > 1e-4 && p.getViewVector(1).dot(to.normalize()) >= Math.cos(Math.toRadians(degrees));
    }

    /** Solo lo ve quien juega, también de lejos. */
    protected final void show(ServerPlayer p, ParticleOptions what, Vec3 at, int many, double wide) { level.sendParticles(p, what, true, at.x, at.y, at.z, many, wide, wide, wide, 0); }

    /** A ras de suelo: sin contar la altura. */
    protected static double flat(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance(); }
}
