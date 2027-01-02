package com.myhunterxh.nen.technique;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.MafiaBossEntity;
import com.myhunterxh.entity.SceneEntity;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.foe.Poacher;
import com.myhunterxh.foe.Pursuit;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.FoeGrowth;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;

import java.util.List;

/**
 * De quién esconde el Zetsu. A los monstruos de Minecraft, de todos. Los enemigos corrientes que andan sueltos también te pierden y no se fijan en ti, salvo que te
 * tengan muy cerca y a la vista, que les acabes de pegar o que estén mirando con Gyo. Los demás siguen a su manera: un grupo decide junto, los furtivos y quien
 * te persigue tienen la suya, y los jefes, la historia, el Examen, los instructores y los expedientes no te pierden.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Hiding {

    /** Hasta dónde llega lo de perderte, y cada cuánto se mira. */
    private static final double RANGE = 32.0;
    private static final int EVERY = 10;

    private Hiding() {}

    /** Un enemigo corriente de los que van sueltos. */
    public static boolean isLoose(LivingEntity who) {
        return who instanceof WorldNpcEntity foe && foe.squad() == null && !(foe instanceof SceneEntity) && !(foe instanceof MafiaBossEntity)
                && !(foe.knack() instanceof Poacher) && !(foe.knack() instanceof Pursuit)
                && !foe.getPersistentData().getBoolean(BossBrain.MINION) && FoeGrowth.isCommon(foe);
    }

    /** No se fija en él, o deja de verlo. */
    public static boolean misses(LivingEntity who, ServerPlayer p) {
        if (!ZetsuHandler.isSuppressed(NenCapabilityProvider.get(p))) return false;
        if (who instanceof Enemy) return true;
        return isLoose(who) && who.getLastHurtByMob() != p && !((WorldNpcEntity) who).mind().sees()
                && (who.distanceTo(p) > NenConfig.COMMON.zetsuNotice.get() || !who.hasLineOfSight(p));
    }

    /** Acaba de entrar en Zetsu: quien fuera a por él y ya no lo vea, se queda sin saber dónde está. */
    static void start(ServerPlayer p) {
        for (Mob mob : after(p)) {
            if (mob instanceof Enemy) mob.setTarget(null);
            else loses(mob, p);
        }
    }

    /** Mientras siga en Zetsu: quien lo tenía cerca al apagarse lo pierde en cuanto se aleja. */
    public static void tick(ServerPlayer p) {
        if (p.tickCount % EVERY != 0 || !ZetsuHandler.isSuppressed(NenCapabilityProvider.get(p))) return;
        for (Mob mob : after(p)) if (!(mob instanceof Enemy)) loses(mob, p);
    }

    private static List<Mob> after(ServerPlayer p) { return p.level().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(RANGE), m -> m.getTarget() == p && misses(m, p)); }

    private static void loses(Mob mob, ServerPlayer p) {
        mob.setTarget(null);
        mob.getNavigation().stop();
        p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_lost", mob.getDisplayName()), true);
    }

    @SubscribeEvent
    public static void onChangeTarget(final LivingChangeTargetEvent event) {
        if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer p && misses(event.getEntity(), p)) event.setCanceled(true);
    }
}
