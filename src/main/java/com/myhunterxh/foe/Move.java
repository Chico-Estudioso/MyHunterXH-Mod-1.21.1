package com.myhunterxh.foe;

import com.myhunterxh.entity.AbstractNenNpc;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/** Lo que alguien está haciendo por una costumbre suya. Mientras dura no hace nada más: ni pega ni lanza su técnica. */
abstract class Move {

    final AbstractNenNpc foe;
    final ServerPlayer p;
    final ServerLevel level;
    int age;

    Move(AbstractNenNpc foe, ServerPlayer p) {
        this.foe = foe;
        this.p = p;
        this.level = (ServerLevel) foe.level();
    }

    /** Un tick. False cuando ha acabado. */
    abstract boolean tick();

    /** Se acaba, por lo que sea. {@code done}: porque ha terminado, y no porque se lo hayan cortado. */
    void end(boolean done) {}

    /** Le han quitado esa parte de su vida. True si con eso lo suelta. */
    boolean breaks(double share) { return false; }

    final void face(Vec3 at) { foe.getLookControl().setLookAt(at.x, at.y, at.z, 40, 40); }

    /** De donde salen las cosas que lanza. */
    final Vec3 hand() { return foe.getEyePosition().add(0, -0.3, 0).add(foe.getLookAngle().scale(0.6)); }

    /** Esa parte de lo que quita su golpe de siempre. */
    final float bite(double share) { return (float) (foe.getAttributeValue(Attributes.ATTACK_DAMAGE) * share); }
}
