// PLANTILLA · Hatsu cargado: se mantiene, y al soltar pega más cuanto más se ha cargado.
// Sale de: hatsu/techniques/PrincipianteHatsu.java · jajanken_rock
// Va en:   hatsu/techniques/<Rango>Hatsu.java, dentro de register()
// Guía:    docs/AMPLIAR-EL-MOD.md. Lo marcado con ◆ se cambia. Esto no se compila: está para copiarlo.
// Se carga, así que hay que decidir si choca: .clash(…) o .noClash() en su ficha, hatsu/HatsuSheets.java.
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.hatsu.NenImpact;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.system.HunterAttributes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

final class HatsuCargado {
    static void register() {
        // ✂ desde aquí
        // ◆ Qué hace, en una frase.
        HatsuRegistry.register(new HatsuTechnique("mi_hatsu", NenType.ENHANCER, MentorRank.PRINCIPIANTE, 25F, 60, 50F) { // ◆ aura, recarga en ticks y aura de aprenderlo
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return executeCharged(p, cap, 0F); }
            @Override public int maxChargeTicks() { return NenConfig.COMMON.hatsuChargeMaxTicks.get(); }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) { // pct: de 0 a 1
                LivingEntity t = Aim.target(p, 5.0 + pct * 2.0); // ◆ alcance
                if (t == null) return fail(p, "target");
                float dmg = scaledCharged(9.0F * HunterAttributes.meleeMult(cap), pct); // ◆ daño. meleeMult, solo si es un golpe con el cuerpo
                t.hurt(p.damageSources().playerAttack(p), dmg);
                HatsuLook.blow(p, id()).on(t).charge(pct).crater(t.blockPosition(), 4 + (int) (pct * 6), 1, 5).send(); // ◆ sin .crater si no rompe suelo
                HatsuLook.before(() -> NenFlavor.handBurst(p, ParticleTypes.CRIT, 6 + (int) (pct * 6))); // ◆ solo lo ve quien tiene lo 3D apagado
                NenImpact.apply(p.serverLevel(), t.position(), type(), p, dmg, true); // ◆ lo que deja un golpe de su tipo. Se puede quitar
                return true;
            }
        });
        // ✂ hasta aquí
    }
}
