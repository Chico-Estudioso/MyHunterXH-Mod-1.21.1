package com.myhunterxh.foe;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.BossArena;
import com.myhunterxh.boss.fight.BossBrain;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.hatsu.CastAnim;
import com.myhunterxh.hatsu.HatsuCasting;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.TwoStep;
import com.myhunterxh.hatsu.clash.Clashing;
import com.myhunterxh.hatsu.custom.HatsuLookup;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.guard.Guard;
import com.myhunterxh.nen.in.InHandler;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.network.ChargeCutPacket;
import com.myhunterxh.particle.GlowParticleOptions;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Lo que tienen en común todos los que se fijan: qué se ve de quien juega, a quién le toca contestar y qué pasa cuando le cortan la carga. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Minds {

    /** Hasta dónde se fijan en lo que lanza alguien, y desde dónde se descubre con Gyo a quien se esconde. */
    private static final double WATCHES = 24, SPOTS = 32;

    /** Tick del servidor hasta el que nadie más contesta a cada cual, y cuándo le cortaron la última carga. */
    private static final Map<UUID, Integer> TURN = new HashMap<>(), CUT = new HashMap<>();

    private Minds() {}

    // ── Lo que se ve ──────────────────────────────────────────────────────────

    private static String holding(ServerPlayer p) {
        String id = CastAnim.charging(p);
        return id.isEmpty() ? NenCapabilityProvider.get(p).getCastingHatsu() : id;
    }

    /** ¿Se le ve juntar energía? Con In no se ve nada. */
    static boolean isCharging(ServerPlayer p) { return !holding(p).isEmpty() && !InHandler.isReady(NenCapabilityProvider.get(p)); }

    /** Lo mismo, para quien mira: con Gyo se ve también lo que se carga con In. */
    public static boolean isCharging(ServerPlayer p, LivingEntity who) { return who instanceof AbstractNenNpc npc && npc.mind().sees() ? !holding(p).isEmpty() : isCharging(p); }

    /** ¿Chocaría lo que está cargando, desde donde está? */
    static boolean canClash(ServerPlayer p, LivingEntity foe) {
        HatsuTechnique tech = HatsuLookup.resolve(NenCapabilityProvider.get(p), CastAnim.charging(p));
        return tech != null && tech.isChargeable() && p.distanceTo(foe) < Clashing.reach(tech);
    }

    /** Lo ve aunque se esconda: lleva Gyo o En y no hay nada en medio. */
    static boolean spots(ServerPlayer who, LivingEntity hidden) {
        return Unseen.looks(who) && who.level() == hidden.level() && who.distanceTo(hidden) < SPOTS && who.hasLineOfSight(hidden);
    }

    static boolean isAwake(AbstractNenNpc foe) {
        INenCapability cap = NenCapabilityProvider.get(foe);
        return foe instanceof NenMentor || cap.isNenUnlocked() && cap.isNenActivated();
    }

    static NenType type(AbstractNenNpc foe) { return foe instanceof NenMentor m ? m.getMentorType() : NenCapabilityProvider.get(foe).getNenType(); }
    public static int color(AbstractNenNpc foe) { return foe instanceof NenMentor m ? m.getMentorType().getColor() : NenCapabilityProvider.get(foe).auraColor(); }
    /** Lo despierto que está, como nivel de Cazador. */
    public static int level(AbstractNenNpc foe) { return foe instanceof NenMentor m ? 20 + 20 * m.getMentorRank().ordinal() : FoeGrowth.level(foe); }

    // ── A quién le toca ───────────────────────────────────────────────────────

    /** Solo contesta uno a la vez, y no siempre. */
    static boolean takeTurn(ServerPlayer p, LivingEntity who) {
        int now = p.server.getTickCount();
        if (TURN.getOrDefault(p.getUUID(), 0) > now || who.getRandom().nextDouble() >= NenConfig.COMMON.mindChance.get()) return false;
        TURN.put(p.getUUID(), now + NenConfig.COMMON.mindTurn.get());
        return true;
    }

    // ── Cortar ────────────────────────────────────────────────────────────────

    /** Le ha dado mientras cargaba: lo que estaba juntando se pierde, sin gastar aura ni recarga. Lo que ya estuviera soltando (un rayo que se mantiene) se acaba ahí. */
    public static boolean cut(ServerPlayer p, LivingEntity by) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!CastAnim.charging(p).isEmpty()) CastAnim.cancelCharge(p);
        else if (!cap.getCastingHatsu().isEmpty()) HatsuCasting.release(p, cap);
        else return false;
        CUT.put(p.getUUID(), p.server.getTickCount());
        PacketDistributor.sendToPlayer(p, ChargeCutPacket.INSTANCE);
        p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_cut", by.getDisplayName()), true);
        p.level().playSound(null, p.blockPosition(), ModSounds.VEIL_BREAK.get(), SoundSource.HOSTILE, 0.8F, 0.7F);
        Tutorial.once(p, "foe_cut", "tutorial.myhunterxh.foe_cut");
        return true;
    }

    /** Lo que suelta el cliente justo después de que se la corten ya no vale: aún no se había enterado. */
    public static boolean wasCut(ServerPlayer p) { return p.server.getTickCount() - CUT.getOrDefault(p.getUUID(), -1000) < 20 && CastAnim.charging(p).isEmpty(); }

    // ── Cansarse de lo mismo ──────────────────────────────────────────────────

    /**
     * Va a soltar eso, a la vista: se fijan quienes pelean con él. Hay que avisar justo antes de que salga, para que les dé tiempo a quitarse. Lo que uno se hace a sí
     * mismo no se esquiva, y el segundo toque de una técnica es la misma de antes.
     */
    public static void launching(ServerPlayer p, String techniqueId, boolean hidden) {
        if (hidden || InHandler.isPlain(techniqueId) || TwoStep.isArmed(p, NenCapabilityProvider.get(p), techniqueId)) return;
        for (AbstractNenNpc foe : watching(p)) {
            BossBrain boss = brain(foe);
            if (boss != null) boss.watched(techniqueId);
            else foe.mind().watched(p, techniqueId);
        }
    }

    /** Al final no ha salido (no había nadie a tiro): no la han visto. */
    public static void fizzled(ServerPlayer p, String techniqueId) {
        if (techniqueId.isEmpty()) return;
        for (AbstractNenNpc foe : watching(p)) {
            BossBrain boss = brain(foe);
            if (boss != null) boss.unsaw(techniqueId);
            else foe.mind().unsaw(techniqueId);
        }
    }

    private static List<AbstractNenNpc> watching(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(AbstractNenNpc.class, p.getBoundingBox().inflate(WATCHES), e -> e.isAlive() && e.getTarget() == p && e.hasLineOfSight(p));
    }

    /** Quien lo mueve, si es uno de los siete grandes en su sala. */
    private static @Nullable BossBrain brain(AbstractNenNpc foe) {
        BossBrain boss = BossArena.brainOf(foe);
        return boss != null && boss.boss == foe ? boss : null;
    }

    /** ¿Se ha quitado de esa técnica? No le llega nada de ella: ni el daño ni lo que deja puesto. */
    public static boolean slips(Entity e, String techniqueId) {
        if (techniqueId.isEmpty() || !(e instanceof AbstractNenNpc foe) || foe.level().isClientSide()) return false;
        BossBrain boss = brain(foe);
        return boss != null ? boss.dodges(techniqueId) : foe.mind().dodges(techniqueId);
    }

    /** Lo mismo, con la que esté haciendo algo ahora. */
    public static boolean slips(Entity e) { return slips(e, HatsuTechnique.casting()); }

    /** Ya se la sabe, y se le nota. */
    public static void learned(AbstractNenNpc foe, ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        level.sendParticles(new GlowParticleOptions(0xFFFFFF, 0.5F), foe.getX(), foe.getEyeY(), foe.getZ(), 3, 0.15, 0.05, 0.15, 0);
        level.playSound(null, foe.blockPosition(), ModSounds.GYO.get(), SoundSource.HOSTILE, 0.9F, 0.8F);
        p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_learned", foe.getDisplayName()), true);
        Tutorial.once(p, "foe_learned", "tutorial.myhunterxh.foe_learned");
    }

    /** Se ha quitado. */
    public static void sidestep(AbstractNenNpc foe, ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        level.sendParticles(ParticleTypes.POOF, foe.getX(), foe.getY(0.3), foe.getZ(), 8, 0.3, 0.2, 0.3, 0.02);
        level.playSound(null, foe.blockPosition(), ModSounds.vanilla("entity.player.attack.nodamage"), SoundSource.HOSTILE, 1.0F, 1.5F);
        p.displayClientMessage(Component.translatable("combat.myhunterxh.foe_dodged", foe.getDisplayName()), true);
    }

    // ── Golpes ────────────────────────────────────────────────────────────────

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncoming(final LivingIncomingDamageEvent event) {
        if (slips(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEffect(final MobEffectEvent.Applicable event) {
        if (slips(event.getEntity())) event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    @SubscribeEvent
    public static void onHurt(final LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof AbstractNenNpc foe && !foe.level().isClientSide()) foe.mind().hurt(event.getSource(), event.getNewDamage() / foe.getMaxHealth());
        if (event.getEntity() instanceof ServerPlayer && event.getSource().getDirectEntity() instanceof AbstractNenNpc foe && event.getNewDamage() > 0) foe.mind().landed();
    }

    /** Por fuerte que pegue, su Ko no quita más de una parte de la vida. Y nada de un instructor ni de un rival del Coliseo tampoco. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLanding(final LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getSource().getEntity() instanceof WorldNpcEntity foe && foe.mind().isSmashing())
            event.setNewDamage(Math.min(event.getNewDamage(), p.getMaxHealth() * NenConfig.COMMON.tacticKoMost.get().floatValue() * Guard.share(p)));
        if (event.getEntity() instanceof ServerPlayer p && event.getSource().getEntity() instanceof NenMentor mentor && mentor.mind().fightsBack())
            event.setNewDamage(Math.min(event.getNewDamage(), p.getMaxHealth() * NenConfig.COMMON.rivalMost.get().floatValue() * Guard.share(p)));
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        TURN.remove(event.getEntity().getUUID());
        CUT.remove(event.getEntity().getUUID());
        Tactics.forget(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        TURN.clear();
        CUT.clear();
        Tactics.clear();
    }
}
