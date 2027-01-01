// PLANTILLA · Hatsu de proyectil: sale de la mano, vuela y da. Este además se carga.
// Sale de: hatsu/techniques/PrincipianteHatsu.java · nen_punch_ranged
// Va en:   hatsu/techniques/<Rango>Hatsu.java, dentro de register()
// Guía:    docs/AMPLIAR-EL-MOD.md. Lo marcado con ◆ se cambia. Esto no se compila: está para copiarlo.
// Se carga, así que hay que decidir si choca: .clash(…) o .noClash() en su ficha, hatsu/HatsuSheets.java. Si no se carga: quita maxChargeTicks y pasa todo a execute, con pct a 0.
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenProjectile;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;

final class HatsuProyectil {
    static void register() {
        // ✂ desde aquí
        // ◆ Qué hace, en una frase.
        HatsuRegistry.register(new HatsuTechnique("mi_hatsu", NenType.EMITTER, MentorRank.PRINCIPIANTE, 20F, 60, 45F) { // ◆ aura, recarga en ticks y aura de aprenderlo
            @Override public boolean execute(ServerPlayer p, INenCapability cap) { return executeCharged(p, cap, 0F); }
            @Override public int maxChargeTicks() { return NenConfig.COMMON.hatsuChargeMaxTicks.get(); }
            @Override public boolean executeCharged(ServerPlayer p, INenCapability cap, float pct) { // pct: de 0 a 1
                HatsuLook.before(() -> NenFlavor.handBurst(p, ParticleTypes.CRIT, 6)); // ◆ solo lo ve quien tiene lo 3D apagado
                // El daño lo hace el proyectil al dar, con el nombre de esta técnica: no hace falta asHatsu.
                NenProjectile pr = NenProjectile.shoot(p, type(), scaledCharged(8.0F, pct), 1.8F + pct * 0.6F, false); // ◆ daño, velocidad y si abre cráter
                pr.setTrailAccent(Dust.of(type().getColor(), 1.5F));
                pr.setRenderScale(0.85F + pct * 0.7F);
                if (pct > 0.5F) pr.setPierce(1); // ◆ también setHoming, setGravity, setLifesteal, setSplash, onStrike
                pr.drawnAs(id(), pct, 1); // avisa de que sale y de dónde da. Uno de muchos: drawnAmong(id())
                return true;
            }
        });
        // ✂ hasta aquí
    }
}
