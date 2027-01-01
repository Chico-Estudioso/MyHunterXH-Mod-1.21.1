package com.myhunterxh.dossier.duel;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Ambush;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.plot.Stage;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * «Siete Puertas»: aparece donde haya dejado su marca, y siempre a tu espalda. Mientras le quede una, los golpes le pillan yéndose. Las marcas se ven con el Gyo y se
 * rompen pisándolas. Sin ninguna, va a pie y no se cubre.
 */
public final class DoorsDuel extends Duel {

    private static final int HURT_REST = 30;
    private static final double STEP = 1.4;

    private final List<Vec3> doors = new ArrayList<>();
    private int next;

    public DoorsDuel(Ambush in) { super(in); }

    @Override
    public void begin(ServerPlayer p, int danger) {
        super.begin(p, danger);
        int many = NenConfig.COMMON.dossierDoors.get();
        for (int i = 0; i < many; i++) {
            double a = i * Math.PI * 2 / many + random.nextDouble() * 0.4, r = 4 + 5 * random.nextDouble();
            Vec3 pos = in.fits(in.middle().add(Math.cos(a) * r, 0, Math.sin(a) * r));
            if (pos != null) doors.add(pos);
        }
        next = NenConfig.COMMON.dossierHop.get();
    }

    @Override
    protected void turn(ServerPlayer p) {
        chase(p, foe());
        boolean sees = Stage.sees(p) || !Stage.canSee(p);
        if (sees && age % 4 == 0) for (Vec3 d : doors) level.sendParticles(p, Dust.of(rogue.type.getColor(), 1.3F), true, d.x, d.y + 0.1, d.z, 8, 0.35, 0.02, 0.35, 0);
        if (sees && doors.removeIf(d -> d.distanceTo(p.position()) < STEP)) {
            in.ring(SoundEvents.GLASS_BREAK, p.position(), 1.2F);
            p.displayClientMessage(doors.isEmpty() ? rogue.tr("none") : rogue.tr("left", doors.size()), true);
        }
        if (--next <= 0) hop(p);
    }

    /** Sale por la marca que quede más a la espalda de quien juega. */
    private void hop(ServerPlayer p) {
        next = NenConfig.COMMON.dossierHop.get();
        if (doors.isEmpty()) return;
        Vec3 back = p.position().subtract(flat(p.getLookAngle()).scale(4));
        Vec3 to = doors.stream().min(Comparator.comparingDouble(d -> d.distanceToSqr(back))).orElseThrow();
        CastEntity he = foe();
        in.puff(ParticleTypes.REVERSE_PORTAL, he.position().add(0, 1, 0), 30, 0.3);
        he.teleportTo(to.x, to.y, to.z);
        he.face(p.position());
        in.puff(ParticleTypes.PORTAL, to.add(0, 1, 0), 30, 0.3);
        in.ring(SoundEvents.ENDERMAN_TELEPORT, to, 0.8F);
    }

    @Override
    public float takes(ServerPlayer p, CastEntity who, DamageSource source, float amount) {
        if (doors.isEmpty()) return amount * NenConfig.COMMON.dossierOpen.get().floatValue();
        if (next > HURT_REST) { // se va antes
            next = HURT_REST / 2;
            hint(p, who, "hint");
        }
        return amount * NenConfig.COMMON.dossierLeaving.get().floatValue();
    }

    public List<Vec3> doors() { return List.copyOf(doors); }

    @Override
    public String phase() { return "doors" + doors.size(); }
}
