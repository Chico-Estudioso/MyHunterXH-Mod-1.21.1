package com.myhunterxh.race.birth;

import com.myhunterxh.common.Decimals;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenBeam;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.hatsu.TwoStep;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Control de sangre, el de los vampiros. En dos toques: el primero se la arranca a los heridos de alrededor, que les duele y a él lo cura un poco;
 * el segundo la lanza, de pie como una lanza contra uno y agachado como un látigo contra todos los de delante. Cuesta aura y un poco de
 * sangre: un vial de la reserva y, si no queda ninguno, algo de su propia vida.
 */
final class BloodControl extends BirthHatsu {

    private static final int BLOOD = 0xC4102A;
    /** De cuántos bebe como mucho. */
    private static final int MOUTHFULS = 3;
    private static final double WHIP_HALF = 55;
    /** Sus dos maneras de soltarla, como las llama el dibujo. */
    private static final int LANCE = 0, WHIP = 1;

    BloodControl() { super("control_sangre", Race.VAMPIRO, NenType.MANIPULATOR); }

    @Override
    int rest() { return cfg().birthBloodRest.get(); }

    @Override
    public float baseNenCost() { return cfg().birthBloodAura.get().floatValue(); }

    /** Lo que costaría ahora: con la reserva vacía, la sangre la pone él. */
    @Override
    public Component price(INenCapability cap) {
        return cap.race().isAwake() && cap.race().blood() <= 0
                ? Component.translatable("birth.myhunterxh.control_sangre.price.dry", Math.round(usualCost(cap)), Decimals.of(cfg().birthBloodLife.get() * 100))
                : super.price(cap);
    }

    @Override
    public String mark(INenCapability cap) { return cap.race().blood() > 0 ? String.valueOf(cap.race().blood()) : "♥"; }

    @Override
    public boolean canPay(Player p, INenCapability cap) { return cap.race().blood() > 0 || canBleed(p); }

    @Override
    public boolean execute(ServerPlayer p, INenCapability cap) { return isSecondTap() ? loose(p, cap) : gather(p, cap); }

    private boolean gather(ServerPlayer p, INenCapability cap) {
        RaceState s = cap.race();
        if (!canPay(p, cap)) return fail(p, "no_blood");
        if (payment(cap) > 0) {
            if (s.blood() > 0) s.setBlood(s.blood() - 1);
            else bleed(p, (float) (p.getMaxHealth() * cfg().birthBloodLife.get()) * payment(cap));
        }
        List<LivingEntity> bled = new ArrayList<>();
        for (LivingEntity t : Aim.near(p, cfg().birthBloodRange.get() * farther(cap))) {
            if (t.getHealth() >= t.getMaxHealth()) continue;
            t.hurt(p.damageSources().playerAttack(p), scaled(cfg().birthBloodPull.get().floatValue()));
            HatsuLook.before(() -> NenFlavor.tetherToEntity(p, t, blood()));
            bled.add(t);
        }
        if (!bled.isEmpty()) p.heal((float) (p.getMaxHealth() * cfg().birthBloodSip.get() * Math.min(bled.size(), MOUTHFULS)));
        HatsuLook.before(() -> {
            NenFlavor.ring(p.serverLevel(), p.position().add(0, 1.1, 0), 0.9, blood(), 18);
            HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.HONEY_BLOCK_SLIDE, 1.0F, 0.6F);
        });
        // Sin nadie herido cerca, la sangre es la suya: el aro sale igual.
        HatsuLook.Blow look = HatsuLook.blow(p, id()).lasts(TwoStep.windowTicks());
        (bled.isEmpty() ? look.at(p.position()) : look.all(bled)).send();
        markPrimed();
        return true;
    }

    private boolean loose(ServerPlayer p, INenCapability cap) {
        if (p.isShiftKeyDown()) {
            double far = cfg().birthWhipRange.get() * farther(cap);
            List<LivingEntity> hit = NenBeam.inCone(p, far, WHIP_HALF);
            for (LivingEntity t : hit) t.hurt(p.damageSources().playerAttack(p), scaled(cfg().birthWhipDamage.get().floatValue()));
            HatsuLook.blow(p, id()).all(hit).again().mode(WHIP).reach(far).send();
            HatsuLook.before(() -> {
                sweep(p, cap, far);
                HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
            });
            return true;
        }
        NenProjectile lance = NenProjectile.shoot(p, type(), scaled(cfg().birthLanceDamage.get().floatValue()), (float) (2.0 * farther(cap)), false);
        lance.setColorRgb(BLOOD);
        lance.setShape("lance");
        lance.setTypeless(true); // la sangre no confunde a nadie: eso es de los Manipuladores
        lance.setTrailAccent(aura(cap)); // la sangre va envuelta en su aura
        lance.drawnWith(id(), 1, 0);
        HatsuLook.blow(p, id()).again().mode(LANCE).send();
        HatsuLook.before(() -> HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.TRIDENT_THROW.value(), 1.0F, 0.7F));
        return true;
    }

    /** Lo que se ve del látigo: un arco de lado a lado. */
    private static void sweep(ServerPlayer p, INenCapability cap, double far) {
        Vec3 from = p.getEyePosition().add(0, -0.4, 0), look = p.getLookAngle();
        double facing = Math.atan2(look.z, look.x), flat = Math.max(0.2, look.horizontalDistance());
        for (int i = 0; i <= 26; i++) {
            double turn = facing + Math.toRadians(WHIP_HALF) * (i / 13.0 - 1);
            for (int k = 0; k < 3; k++) {
                double r = far * (0.55 + 0.2 * k);
                p.serverLevel().sendParticles(k == 2 ? aura(cap) : blood(), from.x + Math.cos(turn) * r * flat, from.y + look.y * r, from.z + Math.sin(turn) * r * flat, 1, 0.05, 0.05, 0.05, 0);
            }
        }
    }

    private static ParticleOptions blood() { return Dust.of(BLOOD, 1.3F); }

    private static ParticleOptions aura(INenCapability cap) { return Dust.of(cap.auraColor(), 1.0F); }

    /** Entre un toque y otro, la sangre y el aura dan vueltas a su alrededor. */
    @Override
    public void onArmedTick(ServerPlayer p, INenCapability cap, LivingEntity target) {
        HatsuLook.before(() -> {
            for (int i = 0; i < 3; i++) {
                double a = p.tickCount * 0.35 + i * Math.PI * 2 / 3;
                p.serverLevel().sendParticles(i == 0 ? aura(cap) : blood(), p.getX() + Math.cos(a) * 0.9, p.getY() + 1.1 + Math.sin(a * 2) * 0.2, p.getZ() + Math.sin(a) * 0.9, 1, 0, 0, 0, 0);
            }
        });
    }
}
