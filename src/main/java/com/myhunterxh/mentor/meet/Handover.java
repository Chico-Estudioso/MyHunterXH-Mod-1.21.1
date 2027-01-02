package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.post.Affair;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Quien tiene que recibir un recado y no tiene casa, o no está en ella: espera ahí a que se lo den. Lo que dice es de {@link Post}. */
final class Handover extends Meeting {

    private final Affair affair;
    private final int step;

    Handover(ServerPlayer p, ServerLevel level, BlockPos want, Affair affair, int step) {
        super(p, level, place(p, level, want, affair.to(step)), affair.to(step));
        this.affair = affair;
        this.step = step;
        bring(mid, mid.add(0, 0, -4));
    }

    /** En su casa, en su sitio de siempre; si no, a ras de suelo. */
    static BlockPos place(ServerPlayer p, ServerLevel level, BlockPos want, Teacher who) {
        BlockPos home = Places.stand(p, level, want, who);
        return home != null ? home : firm(p, level, want);
    }

    @Override
    protected boolean lasts(INenCapability cap) { return cap.post().isOpen(affair) && cap.post().step(affair) == step; }

    @Override
    protected void tick(ServerPlayer p) {}

    /** El recado ya lo ha cogido {@link Post#deliver} antes de llegar aquí. */
    @Override
    protected boolean asked(ServerPlayer p) { return false; }

    /** Si hay que montar un encargo ahí al lado, deja el sitio. */
    @Override
    protected boolean yields() { return true; }
}
