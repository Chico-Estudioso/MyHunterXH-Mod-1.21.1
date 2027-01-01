package com.myhunterxh.hatsu.matter;

import com.myhunterxh.hatsu.HatsuLook;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** Maqueta: lo que lleve elegido, construido de golpe ({@link Blueprint}). */
public final class Model {

    public static final String ID = "scale_model";

    /** Bloques por tick: lo más grande tarda medio segundo en salir. */
    private static final int PACE = 9;

    private Model() {}

    /** False si ahí no cabe nada. */
    public static boolean raise(ServerPlayer p, Shape shape) {
        List<Build.Piece> plan = Blueprint.of(p, shape);
        if (plan.isEmpty()) return false;
        int ticks = Work.cfg().modelSeconds.get() * 20;
        HatsuLook.blow(p, ID).at(p.position()).lasts(ticks).mode(shape.ordinal() - Shape.WALL.ordinal()).send();
        new Build(p, plan, ticks, PACE, shape == Shape.PATH).start();
        return true;
    }
}
