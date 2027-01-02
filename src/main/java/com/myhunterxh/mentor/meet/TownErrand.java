package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.worldgen.Calderas;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * El encargo de alguien que vive en una Caldera. Como los de {@link HomeErrand}, sus sitios se dicen dos veces: en el plano del pueblo y en campo abierto, por si se monta donde no hay
 * Caldera: se está probando, o en este mundo esa no está en pie.
 */
abstract class TownErrand extends Errand {

    /** Su Caldera, o null si esto se ha montado en campo abierto. */
    protected final @Nullable Calderas.Spot town;

    /** {@code seat}: dónde está, en el plano del pueblo. */
    protected TownErrand(ServerPlayer p, ServerLevel level, BlockPos want, Teacher teacher, @Nullable Calderas.Spot town, int... seat) {
        super(p, level, town != null ? town.at(seat[0], seat[1], seat[2]) : firm(p, level, want), teacher);
        this.town = town;
    }

    /** Ese punto del plano o, sin Caldera, a esos bloques del centro y a ras de suelo. */
    protected final Vec3 spot(int x, int y, int z, double outX, double outZ) { return town != null ? Vec3.atBottomCenterOf(town.at(x, y, z)) : ground(outX, outZ); }

    /** ¿Lleva el aura por delante? Lo mismo que hace falta para forzar la reja del túnel. */
    protected static boolean isStrong(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        return cap.isNenActivated() && (cap.getActiveTechnique() == NenTechnique.REN || cap.getActiveTechnique() == NenTechnique.KEN || cap.isKoArmed());
    }

    protected static double flat(Vec3 a, Vec3 b) { return a.subtract(b).horizontalDistance(); }
}
