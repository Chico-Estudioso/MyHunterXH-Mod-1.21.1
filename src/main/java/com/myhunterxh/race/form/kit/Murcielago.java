package com.myhunterxh.race.form.kit;

import com.myhunterxh.network.FormLookPacket.Act;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.form.Shift;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.Comparator;
import java.util.List;

/** Cada poco, un eco le dice quién hay cerca, también al otro lado de una pared. Al sol dura menos. Ver a oscuras ya lo hace cualquier vampiro. */
public final class Murcielago extends Traveller {

    /** A cuántos reconoce como mucho de una vez: los más cercanos. */
    private static final int MOST = 48;

    private int[] heard = {};
    private int at;

    public Murcielago(Shift s) { super(s); }

    @Override
    protected double spends() { return Races.isInSun(p) ? cfg().formBatSun.get() : 1; }

    @Override
    protected void tick() {
        super.tick();
        if (s.age() % cfg().formEchoEvery.get() != 1) return;
        heard = around(p).stream().mapToInt(LivingEntity::getId).toArray();
        at = s.age();
        s.show(Act.USE);
        s.sound("entity.bat.ambient", 0.35F, 1.7F);
        s.refresh();
    }

    /** A quién le llega el eco, del más cercano al más lejano. Oye los cuerpos, no el aura: esconderla no sirve. */
    public static List<LivingEntity> around(ServerPlayer p) {
        double reach = cfg().formEchoRange.get();
        return p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(reach), e -> e != p && e.isAlive() && !e.isSpectator() && e.distanceToSqr(p) <= reach * reach)
                .stream().sorted(Comparator.comparingDouble(p::distanceToSqr)).limit(MOST).toList();
    }

    @Override
    protected void write(CompoundTag tag) {
        tag.putIntArray("echo", heard);
        tag.putInt("echo_age", s.age() - at);
    }
}
