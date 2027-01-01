package com.myhunterxh.clinic;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Stage;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;

/** La consulta de hoy, puesta en el mundo. Quien ya está bien, o se ha cansado de esperar, se va andando a su casa. */
public final class Consult extends Stage implements Ward.Host {

    private static final int STAYS = 80;

    public final Ward ward;
    private final Map<CastEntity, Integer> going = new HashMap<>();

    Consult(ServerPlayer p, ClinicState s, ServerLevel level) {
        super(p, level, firm(p, level, s.spot()));
        s.moveTo(at);
        ward = new Ward(level, new Tent(level, blocks, mid, Tent.facing(mid, p.position())), s, this);
    }

    @Override public CastEntity seat(Cast who, Vec3 where, Vec3 towards) { return place(who, where, towards); }

    void tick(ServerPlayer p, ClinicState s) {
        ward.tick(p, s);
        going.entrySet().removeIf(e -> {
            if (e.setValue(e.getValue() - 1) > 0) return false;
            remove(e.getKey());
            return true;
        });
    }

    @Override
    public void happened(ServerPlayer p, int i, Ward.What what) {
        if (what == Ward.What.LEFT) p.displayClientMessage(Clinic.tr("left", ward.one(i).cast().label()), true);
        if (what == Ward.What.CURED || what == Ward.What.LEFT) going.put(ward.one(i), what == Ward.What.LEFT ? STAYS / 4 : STAYS);
    }

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) {
        ClinicState s = Clinic.of(NenCapabilityProvider.get(p));
        int bed = ward.bed(who);
        if (bed < 0 || bed >= s.size() || s.patient(bed).isDone()) return;
        who.triggerAnim("talk_left");
        Ward.open(p, bed);
    }

    void touch(ServerPlayer p, BlockPos pos) { if (pos.equals(ward.tent.book)) Ward.open(p, -1); }

    @Override
    public void clean() {
        ward.clean();
        super.clean();
    }
}
