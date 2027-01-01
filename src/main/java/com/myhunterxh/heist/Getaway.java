package com.myhunterxh.heist;

import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.plot.Stage;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** El punto donde espera la banda. No para siempre. */
final class Getaway extends Stage {

    private int age;

    Getaway(ServerPlayer p, HeistState s, ServerLevel level) {
        super(p, level, firm(p, level, s.meet()));
        List<Crew> all = Crew.of(s.crew());
        Vec3 off = p.position().subtract(mid).multiply(1, 0, 1), to = off.lengthSqr() < 1 ? new Vec3(0, 0, 1) : off.normalize(), side = new Vec3(-to.z, 0, to.x);
        for (int i = 0; i < all.size(); i++) {
            double out = (i - (all.size() - 1) / 2.0) * 1.6;
            place(all.get(i).who, ground(side.x * out - to.x, side.z * out - to.z), p.position());
        }
    }

    void tick(ServerPlayer p) {
        if (++age % 30 != 0) return;
        for (CastEntity who : people()) {
            who.face(p.position());
            who.triggerAnim("greet");
        }
        // Una chispa alta, para que se les encuentre entre los árboles.
        level.sendParticles(p, ParticleTypes.END_ROD, true, mid.x, mid.y + 3, mid.z, 12, 0.1, 1.6, 0.1, 0.01);
        sound(mid, SoundEvents.NOTE_BLOCK_BELL.value(), 1.6F);
    }

    @Override
    protected void spoken(ServerPlayer p, CastEntity who) { p.displayClientMessage(Heists.tr("hurry"), true); }
}
