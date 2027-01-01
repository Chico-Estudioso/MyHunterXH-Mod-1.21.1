package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

/**
 * Se aparta: con poca vida echa a correr, apaga el aura y deja de verse mientras se recupera. Dura poco y pasa una vez por pelea. Quien lo mire con Gyo
 * lo encuentra, y cualquier golpe también: en Zetsu no tiene defensa.
 */
final class Retreat extends Move {

    /** Ticks que corre a la vista como poco y como mucho. */
    private static final int STARTS = 16, RUNS = 50;
    private static final double AWAY = 9, NEAR = 7, FAST = 1.35;
    /** Que está escondido, apuntado en él por si el terreno se descarga. */
    private static final String HIDING = "FoeHiding";

    private boolean gone;
    private int out;

    Retreat(AbstractNenNpc foe, ServerPlayer p) {
        super(foe, p);
        foe.triggerAnim("neutral");
        run();
    }

    static boolean wants(AbstractNenNpc foe) { return foe.getHealth() <= foe.getMaxHealth() * NenConfig.COMMON.mindFleeAt.get(); }

    private double enough() { return foe.getMaxHealth() * NenConfig.COMMON.mindFleeTo.get(); }

    private void run() {
        Vec3 to = DefaultRandomPos.getPosAway(foe, 16, 7, p.position());
        if (to != null) foe.getNavigation().moveTo(to.x, to.y, to.z, FAST);
    }

    boolean isHidden() { return gone; }

    @Override
    boolean tick() {
        age++;
        if (!gone) {
            // Al ponerse a ello suelta lo que tuviera entre manos, y con eso el camino: se busca otro.
            if (age % 4 == 2 && foe.getNavigation().isDone()) run();
            if (age >= RUNS || age >= STARTS && (foe.distanceTo(p) > AWAY || !foe.hasLineOfSight(p))) vanish();
            return true;
        }
        out++;
        if (out % 4 == 0) {
            for (ServerPlayer who : level.players()) {
                if (!Minds.spots(who, foe)) continue;
                found(who);
                return false;
            }
        }
        if (out % 30 == 0 && foe.distanceTo(p) < NEAR) run();
        if (out % 10 == 0 && foe.getHealth() < enough()) foe.heal(foe.getMaxHealth() * 0.03F);
        // Quien no tiene Gyo lo puede seguir de oído.
        if (out % 40 == 0) level.playSound(null, foe.blockPosition(), ModSounds.vanilla("block.grass.step"), SoundSource.HOSTILE, 0.9F, 0.7F);
        return out < NenConfig.COMMON.mindFleeTicks.get() && foe.getHealth() < enough();
    }

    private void vanish() {
        gone = true;
        foe.getPersistentData().putBoolean(HIDING, true);
        stance(foe, NenTechnique.ZETSU);
        foe.hide(true);
        ModSounds.play(foe, ModSounds.ZETSU, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.CLOUD, foe.getX(), foe.getY(0.5), foe.getZ(), 14, 0.3, 0.5, 0.3, 0.02);
        Tutorial.once(p, "foe_retreat", "tutorial.myhunterxh.foe_retreat");
    }

    private static void stance(AbstractNenNpc foe, NenTechnique which) {
        INenCapability cap = NenCapabilityProvider.get(foe);
        if (cap.isNenUnlocked()) Stances.enter(foe, cap, which);
    }

    /** El terreno se guardó con él escondido: vuelve sin su escondite, así que también sin el Zetsu. */
    static void recover(AbstractNenNpc foe) {
        if (!foe.getPersistentData().contains(HIDING)) return;
        foe.getPersistentData().remove(HIDING);
        stance(foe, NenTechnique.TEN);
    }

    private void found(ServerPlayer who) {
        foe.addEffect(new MobEffectInstance(ModEffects.EXPOSED, NenConfig.COMMON.inOpenTicks.get(), 1));
        who.displayClientMessage(Component.translatable("combat.myhunterxh.foe_found", foe.getDisplayName()), true);
        ModSounds.play(foe, ModSounds.VEIL_BREAK, 1.0F, 1.0F);
    }

    @Override
    void end(boolean done) {
        foe.getNavigation().stop();
        if (!gone) return;
        foe.hide(false);
        foe.getPersistentData().remove(HIDING);
        if (!foe.isAlive()) return;
        stance(foe, NenTechnique.TEN);
        ModSounds.play(foe, ModSounds.TEN, 0.8F, 1.0F);
    }

    /** Mientras corre, no: si no, bastaría con rozarlo. Escondido, lo descubre cualquier cosa. */
    @Override
    boolean breaks(double share) { return gone; }
}
