package com.myhunterxh.race.birth;

import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.mau.MauEffects;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Niebla roja, el de la aldea de los vampiros. Un momento hecho niebla: no le hace daño nada, nada malo se le queda encima y pasa entre la gente.
 * Golpear o lanzar otra cosa la corta. Dónde se nota, en {@link BirthEvents}.
 */
public final class RedMist extends VillageHatsu {

    private static final int RED = 0x9C1026, DEEP = 0x4A0814;

    RedMist() { super("niebla_roja", Race.VAMPIRO, NenType.SPECIALIST); }

    @Override
    public float baseNenCost() { return cfg().villageMistAura.get().floatValue(); }

    @Override
    int rest() { return cfg().villageMistRest.get(); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) {
        int ticks = cfg().villageMistTicks.get();
        RaceState s = cap.race();
        s.setMist(p.level().getGameTime() + ticks);
        Races.share(p);
        HatsuLook.blow(p, id()).lasts(ticks).send();
        ServerLevel level = p.serverLevel();
        HatsuLook.sparks(id(), () -> {
            level.sendParticles(Dust.of(RED, 2.2F), p.getX(), p.getY(0.5), p.getZ(), 50, 0.5, 0.8, 0.5, 0);
            level.sendParticles(ParticleTypes.POOF, p.getX(), p.getY(0.3), p.getZ(), 12, 0.3, 0.4, 0.3, 0.04);
            HatsuLook.sound(level, p.position(), SoundEvents.FIRE_EXTINGUISH, 0.7F, 0.6F);
        });
        MauEffects.add(() -> {
            if (p.hasDisconnected() || p.level() != level || !s.isMist(level.getGameTime())) {
                HatsuLook.sparks("niebla_roja", () -> HatsuLook.sound(level, p.position(), ModSounds.vanilla("entity.phantom.flap"), 0.8F, 0.7F));
                return false;
            }
            HatsuLook.sparks("niebla_roja", () -> {
                level.sendParticles(Dust.of(RED, 2.4F), p.getX(), p.getY(0.5), p.getZ(), 10, 0.45, 0.6, 0.45, 0);
                level.sendParticles(Dust.of(DEEP, 2.0F), p.getX(), p.getY(0.4), p.getZ(), 6, 0.4, 0.5, 0.4, 0);
                level.sendParticles(ParticleTypes.CRIMSON_SPORE, p.getX(), p.getY(0.5), p.getZ(), 4, 0.6, 0.6, 0.6, 0);
            });
            return true;
        });
        return true;
    }

    /** ¿Es niebla ahora mismo? Vale igual en el servidor y en el cliente de quien lo ve. */
    public static boolean isMist(Entity who) {
        return who instanceof Player p && NenCapabilityProvider.get(p).race().isMist(p.level().getGameTime());
    }

    /** Va a hacer algo: recupera el cuerpo antes de hora. */
    public static void solid(Entity who) {
        if (!(who instanceof ServerPlayer p) || !isMist(p)) return;
        NenCapabilityProvider.get(p).race().setMist(0);
        Races.share(p);
    }
}
