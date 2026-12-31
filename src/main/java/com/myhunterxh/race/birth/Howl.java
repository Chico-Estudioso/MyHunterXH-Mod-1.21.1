package com.myhunterxh.race.birth;

import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.particle.AuraParticleOptions;
import com.myhunterxh.race.Race;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

/** Aullido, el de los hombres lobo. Los enemigos de alrededor se quedan clavados un momento, y él y los suyos corren más. */
final class Howl extends BirthHatsu {

    Howl() { super("aullido", Race.LOBO, NenType.ENHANCER); }

    @Override
    public float baseNenCost() { return cfg().birthHowlAura.get().floatValue(); }

    @Override
    int rest() { return cfg().birthHowlRest.get(); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) {
        double range = cfg().birthHowlRange.get() * farther(cap);
        ServerLevel level = p.serverLevel();
        List<LivingEntity> held = Aim.near(p, range);
        for (LivingEntity t : held) NenControl.bind(t, cfg().birthHowlBind.get());
        HatsuLook.blow(p, id()).all(held).reach(range).lasts(cfg().birthHowlBind.get()).send();
        MobEffectInstance haste = new MobEffectInstance(MobEffects.MOVEMENT_SPEED, cfg().birthHowlSpeed.get() * 20, 1);
        List<LivingEntity> pack = level.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range * 1.5),
                e -> e.isAlive() && Aim.friend(p, e) && !(e instanceof WorldNpcEntity)); // la gente que pasaba por allí no es de los suyos
        for (LivingEntity one : pack) one.addEffect(new MobEffectInstance(haste));
        HatsuLook.before(() -> {
            NenFlavor.shockwave(level, p.position().add(0, 0.2, 0), race.color, (float) range, true);
            NenFlavor.shockwave(level, p.position().add(0, 0.6, 0), race.color, (float) range * 0.6F, true);
            NenFlavor.ring(level, p.position().add(0, 0.4, 0), range * 0.5, new AuraParticleOptions(race.color), 30);
            HatsuLook.sound(level, p.position(), SoundEvents.WOLF_HOWL, 2.0F, 0.75F);
        });
        return true;
    }
}
