// PLANTILLA · Hatsu instantáneo: se pulsa y sale.
// Sale de: hatsu/techniques/PrincipianteHatsu.java · nen_chain
// Va en:   hatsu/techniques/<Rango>Hatsu.java, dentro de register()
// Guía:    docs/AMPLIAR-EL-MOD.md. Lo marcado con ◆ se cambia. Esto no se compila: está para copiarlo.
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

final class HatsuInstantaneo {
    static void register() {
        // ✂ desde aquí
        // ◆ Qué hace, en una frase.
        HatsuRegistry.register(new HatsuTechnique("mi_hatsu", NenType.CONJURER, MentorRank.PRINCIPIANTE, 20F, 120, 45F) { // ◆ aura, recarga en ticks y aura de aprenderlo
            @Override public boolean execute(ServerPlayer p, INenCapability cap) {
                LivingEntity t = Aim.target(p, 6.0); // ◆ alcance. A varios: Aim.near(p, radio)
                if (t == null) return fail(p, "target"); // ni gasta ni recarga
                NenControl.bind(t, 80); // ◆ lo que le hace. A un jefe le dura menos, y de eso se encarga NenControl
                t.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 3));
                t.hurt(p.damageSources().playerAttack(p), scaled(2.0F)); // ◆ daño, siempre con scaled
                HatsuLook.blow(p, id()).on(t).lasts(80).send(); // para que se dibuje. Lo que dura, igual que arriba
                HatsuLook.before(() -> NenFlavor.handBurst(p, ParticleTypes.CRIT, 5)); // ◆ solo lo ve quien tiene lo 3D apagado
                return true;
            }
        });
        // ✂ hasta aquí
    }
}
