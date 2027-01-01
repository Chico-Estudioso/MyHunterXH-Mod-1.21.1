package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.MobMinds;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.story.Tutorial;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.Nullable;

/**
 * Un cazador furtivo: lo que tienen en común. Cazan mirando, así que con el aura apagada y unos pasos de por medio se les pierde de vista, salvo que alguien te
 * haya señalado ({@link Whistle}) o que uno te siga las pisadas ({@link Tracks}). Lo que solo hace cada uno va en {@link #act}.
 */
public abstract class Poacher extends Knack {

    private static final int LOOKS = 5;

    private int lost;
    /** La vida que tenía al empezar lo suyo: si baja, se lo han cortado. */
    private float had;

    Poacher(WorldNpcEntity foe) { super(foe); }

    /** Un tick de lo suyo. */
    abstract void act();

    @Override
    public final void tick() {
        if (!foe.isAlive()) return;
        if (foe.tickCount % LOOKS == 0 && foe.squad() == null) seek(); // en un campamento, a quién ven lo decide el grupo
        act();
    }

    // ── Perderlo de vista ─────────────────────────────────────────────────────

    static boolean isHushed(ServerPlayer p) { return ZetsuHandler.isSuppressed(NenCapabilityProvider.get(p)); }

    /** No lo está viendo. De cerca y a la vista no hay quien se esconda. */
    boolean isHidden(ServerPlayer p) { return isHushed(p) && (foe.distanceTo(p) > NenConfig.COMMON.poachZetsu.get() || !foe.hasLineOfSight(p)); }

    /** Sabe dónde está aunque no lo vea. */
    public boolean follows(ServerPlayer p) { return Whistle.marks(p); }

    /** No se fija en él. Quien le acaba de pegar no se le despista. */
    public final boolean misses(ServerPlayer p) { return isHidden(p) && !follows(p) && foe.getLastHurtByMob() != p; }

    private void seek() {
        if (!(foe.getTarget() instanceof ServerPlayer p) || !misses(p)) {
            lost = 0;
            return;
        }
        lost += LOOKS;
        if (lost < NenConfig.COMMON.poachLose.get()) return;
        lost = 0;
        p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_lost", foe.getDisplayName()), true);
        foe.setTarget(null);
        foe.getNavigation().stop();
    }

    // ── Hacer lo suyo ─────────────────────────────────────────────────────────

    final @Nullable ServerPlayer prey() { return foe.getTarget() instanceof ServerPlayer p && p.isAlive() && p.level() == foe.level() ? p : null; }

    /** Nada se lo impide: despierto, con su Nen y sin nadie que lo mueva. */
    final boolean isFree() { return Minds.isAwake(foe) && !NenControl.isSilenced(foe) && !MobMinds.isHeld(foe) && !foe.mind().isBusy(); }

    /** Le toca a él, si va con más gente. */
    final boolean hasTurn() { return foe.squad() == null || !foe.squad().waits(foe); }

    /** Empieza algo que se le puede cortar. */
    final void starts() {
        had = foe.getHealth();
        foe.getNavigation().stop();
    }

    /** Le han dado desde que empezó, o ya no puede seguir. */
    final boolean isCut() { return foe.getHealth() < had - 0.01F || !isFree(); }

    /** Lo que quita un golpe suyo. */
    final float blow() { return (float) foe.getAttributeValue(Attributes.ATTACK_DAMAGE); }

    /** Lo que se dice encima de la barra, y la primera vez también su consejo. */
    final void tell(ServerPlayer p, String key) {
        p.displayClientMessage(Component.translatable("combat.myhunterxh." + key, foe.getDisplayName()), true);
        Tutorial.once(p, key, "tutorial.myhunterxh." + key);
    }
}
