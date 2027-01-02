package com.myhunterxh.hatsu.trick;

import com.myhunterxh.coliseum.ColiseumTravel;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.exam.HunterExam;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuCastMode;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.nameless.Echoes;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.FoeGrowth;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.system.Sparring;
import com.myhunterxh.network.HeartsLookPacket;
import com.myhunterxh.party.Duels;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * Cinco corazones. De un toque se le mete la mano en el pecho a alguien fuerte: si cae mientras lo tienes cogido, su corazón es tuyo. Cada uno guarda dos
 * cosas y solo da una: un Hatsu suyo, que se lanza una vez manteniendo la tecla, o una vida, que se gasta sola al ir a morir. Cinco como mucho, y de cada cual, uno.
 */
public final class Hearts {

    public static final String ID = "five_hearts";

    private static final double REACH = 5, NEAR = 48;
    /** Daño base de meterle la mano. */
    private static final float GRAB = 8;

    private record Hook(LivingEntity from, long until) {}

    private static final Map<UUID, Hook> HOOKS = new HashMap<>();
    /** Lo último que se ha dicho de los que lleva cada cual. */
    private static final Map<UUID, HeartsLookPacket> SHOWN = new HashMap<>();

    private Hearts() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    // ── Robarlo ───────────────────────────────────────────────────────────────

    /** Le mete la mano en el pecho. Null si ha dado; si no, por qué no. */
    @Nullable
    public static String grab(ServerPlayer p, float power) {
        LivingEntity t = Aim.target(p, REACH);
        if (t == null || !Tricks.mayTouch(p, t)) return "target";
        TrickState state = NenCapabilityProvider.get(p).tricks();
        boolean worthy = isWorthy(t), full = state.hearts().size() >= TrickState.MOST_HEARTS, had = state.hearts().stream().anyMatch(h -> h.from().equals(name(t)));
        if (worthy && !full && !had) HOOKS.put(p.getUUID(), new Hook(t, p.level().getGameTime() + cfg().trickHeartHook.get()));
        Tricks.say(p, full ? "heart_full" : had ? "heart_had" : worthy ? "heart_hook" : "heart_weak", t.getDisplayName());
        Tricks.sound(t, "entity.warden.heartbeat", 1.2F, 1.0F);
        HatsuLook.blow(p, ID).on(t).lasts(worthy && !full && !had ? cfg().trickHeartHook.get() : 0).send();
        HatsuLook.sparks(ID, () -> p.serverLevel().sendParticles(Dust.of(0xC2182B, 1.2F), t.getX(), t.getY(0.7), t.getZ(), 16, 0.2, 0.2, 0.2, 0.02));
        t.hurt(p.damageSources().playerAttack(p), GRAB * power);
        return null;
    }

    private static String name(LivingEntity e) { return e.getType().getDescriptionId(); }

    /** Con Nen y de un nivel que valga la pena, o un jefe. A quien juega no se le roba, ni a un eco, ni a nadie de la historia. */
    private static boolean isWorthy(LivingEntity e) {
        if (e instanceof Player || Echoes.isEcho(e) || StoryEncounters.belongsToStory(e) || nenOf(e) == null) return false;
        return Boss.is(e) || Math.max(FoeGrowth.level(e), NenCapabilityProvider.get(e).getHunterLevel()) >= cfg().trickHeartLevel.get();
    }

    @Nullable
    private static NenType nenOf(LivingEntity e) {
        if (e instanceof NenMentor mentor) return mentor.getMentorType();
        INenCapability cap = NenCapabilityProvider.getOrNull(e);
        return cap != null && cap.isNenUnlocked() && cap.getNenType() != NenType.UNKNOWN ? cap.getNenType() : null;
    }

    /** Ha caído alguien: si alguien lo tenía cogido, se queda con su corazón. Da igual quién lo haya rematado. */
    static void onFall(LivingEntity who) {
        if (HOOKS.isEmpty() || !(who.level() instanceof net.minecraft.server.level.ServerLevel level)) return;
        HOOKS.entrySet().removeIf(e -> {
            Hook hook = e.getValue();
            if (hook.until < level.getGameTime()) return true;
            if (hook.from != who) return false;
            if (level.getPlayerByUUID(e.getKey()) instanceof ServerPlayer p && p.isAlive() && p.distanceTo(who) < NEAR) keep(p, who);
            return true;
        });
    }

    /** Se queda con el corazón de ese. */
    public static void keep(ServerPlayer p, LivingEntity from) {
        HatsuTechnique tech = techniqueOf(p, from);
        if (!NenCapabilityProvider.get(p).tricks().addHeart(new Heart(name(from), tech == null ? "" : tech.id()))) return;
        show(p); // antes que el golpe: quien lo dibuja ya lo cuenta, y lo ve llegar
        HatsuLook.blow(p, ID).on(from).mode(1).send();
        Tricks.sound(p, "entity.warden.heartbeat", 1.5F, 0.7F);
        p.displayClientMessage(Component.translatable("trick.myhunterxh.say.heart_won", from.getDisplayName(), tech == null ? "—" : Component.translatable(tech.nameKey())), false);
    }

    /** Un Hatsu suyo: de los que enseña, si es alguien con nombre; si no, uno de su tipo y de su altura. */
    @Nullable
    private static HatsuTechnique techniqueOf(ServerPlayer p, LivingEntity from) {
        NenType type = nenOf(from);
        List<HatsuTechnique> known;
        if (from instanceof NenMentor mentor) known = mentor.getTaughtTechniqueIds().stream().map(HatsuRegistry::get).filter(Objects::nonNull).filter(Hearts::fits).toList();
        else {
            int level = Math.max(FoeGrowth.level(from), NenCapabilityProvider.get(from).getHunterLevel());
            MentorRank top = level >= NenProgression.levelFromXp(HunterRank.STAR_3.getXpThreshold()) ? MentorRank.AVANZADO : MentorRank.PRINCIPIANTE;
            known = HatsuRegistry.all().stream().filter(t -> t.type() == type && t.rank().ordinal() <= top.ordinal() && !HatsuSheets.isWaiting(t.id()) && fits(t)).toList();
        }
        return known.isEmpty() ? null : known.get(p.getRandom().nextInt(known.size()));
    }

    /** Los que se mantienen no caben en un solo uso. */
    private static boolean fits(HatsuTechnique tech) { return tech.castMode() != HatsuCastMode.CHANNELED && tech.isCopyable(); }

    // ── Gastarlo ──────────────────────────────────────────────────────────────

    /** Lanza el Hatsu del corazón que lleva delante, a carga entera. False si no ha salido: la técnica ya ha dicho por qué. */
    public static boolean release(ServerPlayer p, INenCapability cap, HatsuTechnique tech) {
        p.displayClientMessage(Component.translatable(tech.nameKey()), true);
        return tech.isChargeable() ? tech.executeCharged(p, cap, 1.0F) : tech.execute(p, cap);
    }

    /** Ese corazón ya no late. */
    public static void spend(ServerPlayer p, TrickState state) {
        if (state.worn() == null) return;
        state.hearts().remove(state.wornIndex());
        state.wear(0);
        Tricks.sound(p, "entity.warden.heartbeat", 1.2F, 0.5F);
    }

    /** En un duelo, el Examen, el Coliseo o un entrenamiento, perder es perder: ahí no lo levanta ningún Hatsu. */
    public static boolean mustFall(ServerPlayer p) { return Duels.isDueling(p) || ColiseumTravel.isInside(p) || HunterExam.get().isInExam(p.getUUID()) || Sparring.isSparring(p); }

    /** Va a morir: si puede, se gasta un corazón y se levanta. True si se ha salvado. */
    static boolean save(ServerPlayer p, DamageSource source) {
        TrickState state = NenCapabilityProvider.get(p).tricks();
        if (state.worn() == null || state.lifeWait() > 0 || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || mustFall(p)) return false;
        Heart heart = state.worn();
        spend(p, state);
        HatsuLook.blow(p, ID).mode(3).send();
        state.setLifeWait(cfg().trickHeartWait.get());
        p.setHealth(p.getMaxHealth() * cfg().trickHeartLife.get().floatValue());
        p.clearFire();
        p.invulnerableTime = 40;
        HatsuLook.sparks(ID, () -> p.serverLevel().sendParticles(ParticleTypes.DAMAGE_INDICATOR, p.getX(), p.getY(0.6), p.getZ(), 24, 0.5, 0.6, 0.5, 0.1));
        p.displayClientMessage(Component.translatable("trick.myhunterxh.say.heart_saved", heart.owner(), state.hearts().size()), false);
        return true;
    }

    // ── Verse ─────────────────────────────────────────────────────────────────

    /** Los que lleva a la espalda, si han cambiado. Al gastar uno se dice después del golpe: así se le ve irse. */
    static void show(ServerPlayer p) {
        HeartsLookPacket old = SHOWN.get(p.getUUID());
        if (old == null && NenCapabilityProvider.get(p).tricks().hearts().isEmpty()) return;
        HeartsLookPacket now = HeartsLookPacket.of(p);
        if (now.looksLike(old)) return;
        SHOWN.put(p.getUUID(), now);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, now);
    }

    /** Alguien empieza a verlo. */
    static void seen(ServerPlayer who, ServerPlayer by) { if (SHOWN.get(who.getUUID()) instanceof HeartsLookPacket look) PacketDistributor.sendToPlayer(by, look); }

    static void forget(ServerPlayer p) {
        HOOKS.remove(p.getUUID());
        SHOWN.remove(p.getUUID());
    }

    static void clear() {
        HOOKS.clear();
        SHOWN.clear();
    }
}
