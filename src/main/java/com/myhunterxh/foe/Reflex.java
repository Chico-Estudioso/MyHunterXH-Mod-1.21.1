package com.myhunterxh.foe;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.fight.ArenaGuard;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Reflejos: a quien le saca mucho nivel a un enemigo corriente, ese casi no le toca. Entre personas, no: ahí manda la maña. Tampoco vale con los de la historia, los de una
 * sala ni los jefes, que tienen su propio balance.
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Reflex {

    /** Hasta qué vida cuenta como corriente un monstruo de Minecraft. */
    private static final float WILD_HEALTH = 40;

    private Reflex() {}

    /** Parte de los golpes de alguien de nivel {@code theirs} que ni rozan a quien tiene nivel {@code mine}. */
    public static double chance(int mine, int theirs) {
        NenConfig c = NenConfig.COMMON;
        int from = c.reflexFrom.get();
        return c.reflexMost.get() * Mth.clamp((mine - theirs - from) / (double) Math.max(1, c.reflexFull.get() - from), 0, 1);
    }

    /** El nivel que cuenta de quien pega, o -1 si de él no se esquiva solo. */
    private static int levelOf(Entity by) {
        if (!(by instanceof Mob mob) || mob.isNoAi() || ArenaGuard.inRoom(by.level(), by.getX(), by.getY(), by.getZ())) return -1;
        if (by instanceof WorldNpcEntity npc) return FoeGrowth.isCommon(npc) ? FoeGrowth.level(npc) : -1;
        boolean wild = by instanceof Enemy && mob.getMaxHealth() <= WILD_HEALTH && by.getType().getDescriptionId().startsWith("entity.minecraft.");
        return wild ? NenConfig.COMMON.reflexWild.get() : -1;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        INenCapability cap = NenCapabilityProvider.get(p);
        // En Zetsu no hay aura que avise, y quien se cubre con un escudo ya sabe lo que hace.
        if (!cap.isNenActivated() || cap.getActiveTechnique() == NenTechnique.ZETSU || p.isBlocking()) return;
        int theirs = levelOf(event.getSource().getEntity());
        if (theirs < 0 || p.getRandom().nextDouble() >= chance(cap.getHunterLevel(), theirs)) return;
        event.setCanceled(true);
        p.serverLevel().sendParticles(ParticleTypes.POOF, p.getX(), p.getY(0.4), p.getZ(), 3, 0.3, 0.3, 0.3, 0.01);
        p.level().playSound(null, p.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_NODAMAGE, SoundSource.PLAYERS, 0.5F, 1.6F);
        Tutorial.once(p, "reflex", "tutorial.myhunterxh.reflex");
    }
}
