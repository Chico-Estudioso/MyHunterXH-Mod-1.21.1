package com.myhunterxh.hatsu.matter;

import com.myhunterxh.entity.Boss;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.network.MistPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * Campo de niebla. Dentro nadie ve a más de tres bloques, tampoco los del grupo; solo quien la lanza. Con En o Gyo se aguanta. Los enemigos se pierden
 * de verdad ({@link com.myhunterxh.nen.system.MobMinds}); a cada persona se la pinta su pantalla ({@code client/matter/MistVeil}).
 */
public final class Mist extends Work {

    public static final String ID = "mist_field";

    private static final List<Mist> OPEN = new ArrayList<>();
    private static int last;

    private final int id = ++last;
    private final Vec3 center;
    private final double radius = cfg().mistRadius.get();
    private final int ticks = cfg().mistSeconds.get() * 20;

    private Mist(ServerPlayer p) {
        super(p);
        this.center = p.position();
    }

    public static void open(ServerPlayer p) {
        Mist mist = new Mist(p);
        HatsuLook.blow(p, ID).at(mist.center).reach(mist.radius).lasts(mist.ticks).send();
        HatsuLook.sparks(ID, () -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.CANDLE_EXTINGUISH, 1.4F, 0.5F));
        OPEN.add(mist);
        mist.tell(mist.ticks);
        mist.start();
    }

    /** ¿Le tapa la niebla a uno dónde está el otro? */
    public static boolean hides(LivingEntity who, LivingEntity to) {
        for (Mist m : OPEN) {
            if (m.level != who.level() || who == m.p || !m.holds(who) && !m.holds(to) || Aim.friend(m.p, who) && !(who instanceof ServerPlayer)) continue;
            if (who.distanceTo(to) > cfg().mistSight.get() && !Unseen.pierces(who, m.p)) return true;
        }
        return false;
    }

    public boolean holds(LivingEntity e) { return e.position().subtract(center).horizontalDistance() <= radius && Math.abs(e.getY() - center.y) <= radius * 0.7; }

    @Override
    boolean go() {
        if (gone() || p.position().distanceTo(center) > radius + 24 || age++ >= ticks) return false;
        if (age % 10 == 1) for (LivingEntity t : Aim.near(level, center, radius, p)) {
            if (!(t instanceof Mob mob) || Boss.is(t) || !holds(t) || Unseen.pierces(t, p)) continue;
            t.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false));
            if (mob.getTarget() != null && hides(t, mob.getTarget())) mob.setTarget(null);
        }
        if (age % 20 == 0) tell(ticks - age); // para quien llegue a mitad
        return true;
    }

    private void tell(int left) {
        PacketDistributor.sendToPlayersNear(level, null, center.x, center.y, center.z, 96, new MistPacket(id, center, (float) radius, cfg().mistSight.get().floatValue(), left, p.getId()));
    }

    @Override
    public void close() {
        if (!OPEN.remove(this)) return;
        tell(0);
        HatsuLook.over(p, ID, 0, center);
    }
}
