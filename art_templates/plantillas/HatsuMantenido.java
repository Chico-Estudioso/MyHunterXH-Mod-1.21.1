// PLANTILLA · Hatsu mantenido: hace efecto mientras dura la tecla, y gasta aura todo el rato.
// Sale de: hatsu/techniques/PrincipianteHatsu.java · lightning_palm
// Va en:   hatsu/techniques/<Rango>Hatsu.java, dentro de register()
// Guía:    docs/AMPLIAR-EL-MOD.md. Lo marcado con ◆ se cambia. Esto no se compila: está para copiarlo.
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.HatsuCastMode;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.NenBeam;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

final class HatsuMantenido {
    static void register() {
        // ✂ desde aquí
        // ◆ Qué hace, en una frase.
        HatsuRegistry.register(new HatsuTechnique("mi_hatsu", NenType.TRANSMUTER, MentorRank.PRINCIPIANTE, 15F, 60, 40F) { // ◆ aura, recarga en ticks y aura de aprenderlo
            @Override public HatsuCastMode castMode() { return HatsuCastMode.CHANNELED; }
            @Override public int maxChannelTicks() { return NenConfig.COMMON.hatsuChannelMaxTicks.get(); }
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return onChannelTick(p, cap, 0); }
            @Override public boolean onChannelTick(ServerPlayer p, INenCapability cap, int elapsed) { // devuelve false para cortarlo
                HatsuLook.before(() -> NenFlavor.handBurst(p, ParticleTypes.ELECTRIC_SPARK, 3)); // ◆ solo lo ve quien tiene lo 3D apagado
                if (elapsed % 10 != 0) return true; // ◆ cada cuánto pega
                List<LivingEntity> hit = NenBeam.inCone(p, 7.0, 16.0); // ◆ alcance y ángulo
                for (LivingEntity t : hit) {
                    t.hurt(p.damageSources().playerAttack(p), scaled(3.0F)); // ◆ daño de cada golpe
                    t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 3)); // ◆
                }
                HatsuLook.blow(p, id()).all(hit).reach(7.0).pulse().send(); // uno por golpe, dé o no: a los 1,5 s sin ninguno el dibujo se apaga
                return true;
            }
        });
        // ✂ hasta aquí
    }
}
