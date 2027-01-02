package com.myhunterxh.nen.guard;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEffects;
import com.myhunterxh.common.registry.ModSounds;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.foe.Tactics;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenTier;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.in.Prick;
import com.myhunterxh.nen.in.Unseen;
import com.myhunterxh.nen.system.AuraLook;
import com.myhunterxh.nen.technique.KoHandler;
import com.myhunterxh.nen.technique.Mastery;
import com.myhunterxh.particle.GlowParticleOptions;
import com.myhunterxh.particle.SparkParticleOptions;
import com.myhunterxh.story.Tutorial;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Abrir y parar guardias. Cambiar a una postura que cubra más <b>justo antes</b> de que caiga un golpe lo para: entra la mitad, y quien lo daba de cerca se queda
 * abierto. Un Ko a tiempo parte un Ken. Quien lleva el Ko cargado no se cubre. Aquí está quién, cuándo y contra quién; los números, en {@code guard} de
 * {@code NenConfig}.
 *
 * <p>Entre personas vale todo. Contra un instructor en su duelo o un rival del Coliseo, también. Contra un enemigo corriente, solo parar. Contra un jefe, en el
 * Examen, en un capítulo y en un expediente no cambia nada, pero lo bien hecho cuenta para la maestría ({@link Mastery}).</p>
 */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Guard {

    /** Entre las recargas del jugador: lo que le queda abierto, lo que falta para que se le pueda volver a abrir y para poder volver a parar. */
    public static final String OPEN = "guard_open", SHUT = "guard_shut", REST = "guard_rest";

    /** Lo que se aplica según quién pelee con quién. */
    public enum Reach { NONE, PARRY, ALL }

    /** Ticks en los que tres golpes cuentan como seguidos en Ren, los que hay para contestar tras parar con Ryu, y los que una pelea sigue siendo la misma. */
    private static final int REN_SPAN = 100, RYU_SPAN = 40, REN_BLOWS = 3, FIGHT = 400;
    private static final float HIDDEN = 0.1F;
    private static final int PALE = 0xFFF1C8;

    /** Lo de estos últimos segundos. No se guarda. */
    private static final class Lately {
        NenTechnique from = NenTechnique.NONE, to = NenTechnique.NONE;
        int raised = -1000, lit = -1000, parried = -1000, fought = -1000, shared = -1000, blows;
        float aura, back, share = 1;
        @Nullable LivingEntity rival, beaten;
    }

    private static final Map<UUID, Lately> LATELY = new HashMap<>();

    private Guard() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }
    private static Lately of(ServerPlayer p) { return LATELY.computeIfAbsent(p.getUUID(), k -> new Lately()); }
    private static int now(ServerPlayer p) { return p.server.getTickCount(); }

    /** Lo que cubre cada una: para parar hay que pasar a una que no cubra menos que la de antes. */
    private static int cover(NenTechnique stance) {
        return switch (stance) {
            case KEN -> 3;
            case RYU -> 2;
            case TEN, REN -> 1;
            default -> 0;
        };
    }

    // ── Contra quién ──────────────────────────────────────────────────────────

    /** Qué vale entre esos dos: uno de ellos, al menos, es quien juega. */
    public static Reach between(LivingEntity a, LivingEntity b) {
        if (a instanceof ServerPlayer && b instanceof ServerPlayer) return Reach.ALL;
        LivingEntity other = a instanceof ServerPlayer ? b : a;
        if (other instanceof NenMentor mentor) return !mentor.isBoss() && mentor.mind().fightsBack() ? Reach.ALL : Reach.NONE;
        return other instanceof WorldNpcEntity foe && Tactics.isFair(foe) ? Reach.PARRY : Reach.NONE;
    }

    // ── La tecla ──────────────────────────────────────────────────────────────

    /** Ha cambiado de postura él mismo, con su tecla. {@code before}: la que llevaba. */
    public static void changed(ServerPlayer p, INenCapability cap, NenTechnique before) {
        NenTechnique to = cap.getActiveTechnique();
        if (to == before) return;
        Lately l = of(p);
        // Ha encendido el Ren, ha dado sus golpes y lo recoge antes de quedarse seco: así se usa.
        if (before == NenTechnique.REN && l.blows >= REN_BLOWS && l.rival != null && cap.getCurrentAura() > cap.getMaxAura() * 0.1F) Mastery.REN.well(p, l.rival);
        if (to == NenTechnique.REN) {
            l.lit = now(p);
            l.blows = 0;
        } else if (before == NenTechnique.REN) l.blows = 0;
        l.raised = -1000;
        if (to == NenTechnique.REN || cover(to) == 0 || cover(to) < cover(before) || cap.getHatsuCooldown(REST) > 0) return;
        l.from = before;
        l.to = to;
        l.raised = now(p);
        cap.setHatsuCooldown(REST, Mastery.of(to).missed(cap));
    }

    // ── Parar ─────────────────────────────────────────────────────────────────

    /** La parte que entra de un golpe que le está llegando: 1 si no lo ha parado. */
    public static float parries(ServerPlayer p, INenCapability cap, DamageSource source, float amount) {
        Lately l = LATELY.get(p.getUUID());
        if (l == null || l.raised < 0 || amount < 1 || p.invulnerableTime > 10 || !(source.getEntity() instanceof LivingEntity by) || by == p) return 1;
        Mastery used = Mastery.of(l.to);
        if (cap.getActiveTechnique() != l.to || !cap.isNenActivated() || isOpen(cap) || cap.isKoArmed() || Unseen.surprises(p)) return 1;
        int lag = Math.min(cfg().guardPing.get(), Math.round(p.connection.latency() / 50.0F));
        if (now(p) - l.raised > used.window(cap, l.from) + lag) return 1;
        l.raised = -1000;
        cap.setHatsuCooldown(REST, cfg().guardAgain.get());
        if (used == Mastery.RYU) { // la mitad es parar; la otra, contestar
            l.parried = now(p);
            l.beaten = by;
        } else used.well(p, by);
        Reach reach = between(p, by);
        if (reach == Reach.NONE) return 1;

        boolean whole = l.to != NenTechnique.TEN || l.from == NenTechnique.REN && Mastery.gathersRen(cap);
        cap.addAura(cap.getMaxAura() * cfg().guardAura.get().floatValue());
        ring(p, by);
        p.displayClientMessage(Component.translatable("combat.myhunterxh.parry"), true);
        if (whole && reach == Reach.ALL && isClose(source, by)) opens(by, p, cfg().guardOpenTicks.get());
        Tutorial.once(p, "parry", "tutorial.myhunterxh.parry");
        l.shared = now(p);
        return l.share = (whole ? cfg().guardShare : cfg().guardTenShare).get().floatValue();
    }

    /** La parte que le ha entrado del golpe que le está llegando en este mismo tick. Es para quien pone un tope a un golpe: sin esto, parar uno de los gordos no serviría de nada. */
    public static float share(ServerPlayer p) {
        Lately l = LATELY.get(p.getUUID());
        return l != null && l.shared == now(p) ? l.share : 1;
    }

    /** Se lo ha dado de cerca, con el cuerpo: ni de lejos, ni con una técnica. */
    private static boolean isClose(DamageSource source, LivingEntity by) { return source.getDirectEntity() == by && !HatsuTechnique.isCasting() && !source.is(DamageTypes.INDIRECT_MAGIC); }

    /** Un aro donde ha caído el golpe y un fogonazo del aura, para quien lo para y para quien mira. */
    public static void ring(LivingEntity who, LivingEntity by) {
        if (!(who.level() instanceof ServerLevel level)) return;
        Vec3 way = by.position().subtract(who.position()).multiply(1, 0, 1).normalize(), side = new Vec3(-way.z, 0, way.x), at = who.position().add(0, who.getBbHeight() * 0.6, 0).add(way.scale(0.7));
        for (int i = 0; i < 20; i++) {
            double a = Mth.TWO_PI * i / 20;
            Vec3 out = side.scale(Math.cos(a)).add(0, Math.sin(a), 0), dot = at.add(out.scale(0.45));
            level.sendParticles(new SparkParticleOptions(PALE, 0.45F), dot.x, dot.y, dot.z, 0, out.x, out.y, out.z, 0.16);
        }
        level.sendParticles(new GlowParticleOptions(0xFFFFFF, 1.6F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
        ModSounds.play(who, ModSounds.PARRY, 1.0F, 1.0F);
    }

    // ── Abrir ─────────────────────────────────────────────────────────────────

    public static boolean isOpen(INenCapability cap) { return cap.getHatsuCooldown(OPEN) > 0; }

    /** Abierto, sea quien sea. */
    public static boolean isOpen(LivingEntity who) {
        if (who instanceof ServerPlayer p) return isOpen(NenCapabilityProvider.get(p));
        return who instanceof AbstractNenNpc foe && !(foe instanceof NenMentor mentor && mentor.isBoss()) && foe.mind().isOpen();
    }

    /** Se le cae la guardia. False si acaba de pasarle, o si no es de los que se abren. */
    public static boolean opens(LivingEntity who, LivingEntity by, int ticks) {
        if (who instanceof ServerPlayer p) {
            INenCapability cap = NenCapabilityProvider.get(p);
            if (cap.getHatsuCooldown(SHUT) > 0) return false;
            cap.setHatsuCooldown(OPEN, ticks);
            cap.setHatsuCooldown(SHUT, ticks + cfg().guardOpenRest.get());
            p.addEffect(new MobEffectInstance(ModEffects.EXPOSED, ticks, cfg().guardOpenGrade.get() - 1));
            p.displayClientMessage(Component.translatable("combat.myhunterxh.guard_open"), true);
            Tutorial.once(p, "guard_open", "tutorial.myhunterxh.guard_open");
            NenCapabilityProvider.sync(p);
            AuraLook.now(p);
        } else if (!(who instanceof NenMentor mentor) || !(by instanceof ServerPlayer p) || !mentor.mind().opens(p, ticks)) return false;
        shatter(who);
        return true;
    }

    /** El aura le salta en trozos. */
    private static void shatter(LivingEntity who) {
        if (!(who.level() instanceof ServerLevel level)) return;
        level.sendParticles(new SparkParticleOptions(PALE, 0.7F), who.getX(), who.getY(0.55), who.getZ(), 26, 0.3, 0.5, 0.3, 0.22);
        ModSounds.play(who, ModSounds.VEIL_BREAK, 1.0F, 1.0F);
    }

    // ── Lo que cubre ahora mismo ──────────────────────────────────────────────

    /** La postura que cuenta para lo que le está llegando: abierto, o si una persona le da con algo escondido, el Ken y el Ryu se quedan en Ten. */
    public static NenTechnique stance(LivingEntity who, INenCapability cap) {
        NenTechnique is = cap.getActiveTechnique();
        if (cover(is) < 2) return is;
        return isOpen(cap) || who instanceof ServerPlayer && Unseen.owner() instanceof ServerPlayer && Unseen.surprises(who) ? NenTechnique.TEN : is;
    }

    /** Lleva el Ko cargado: toda el aura está en el puño y el cuerpo se queda sin nada. Solo ante quien sabe aprovecharlo. */
    public static boolean isBare(LivingEntity target, @Nullable LivingEntity by) {
        return target instanceof ServerPlayer p && by != null && by != p && NenCapabilityProvider.get(p).isKoArmed() && between(p, by) == Reach.ALL;
    }

    /** Los dos son personas: la Resistencia cuenta un tercio y cargar un Hatsu suma la mitad. */
    public static boolean isBetweenPeople(@Nullable LivingEntity by, LivingEntity target) { return by instanceof ServerPlayer && target instanceof ServerPlayer && by != target; }

    /** Lo que queda, entre personas, de un Hatsu cargado a {@code pct}. */
    public static float charged(float pct) {
        float most = cfg().hatsuChargeDamageMult.get().floatValue();
        return (1 + pct * most * cfg().guardPvpCharge.get().floatValue()) / (1 + pct * most);
    }

    // ── El Ko ─────────────────────────────────────────────────────────────────

    /** Ticks que lleva cargado, o -1. */
    public static int koAge(INenCapability cap) { return cap.isKoArmed() ? cfg().koWindowTicks.get() - cap.getHatsuCooldown(KoHandler.WINDOW) : -1; }

    /** ¿Partiría un Ken ahora mismo? Ni recién cargado ni pasado de tiempo. */
    public static boolean splits(INenCapability cap) { return koAge(cap) >= cfg().guardKoFrom.get() && koAge(cap) <= Mastery.splits(cap); }

    /** El puño da un destello cuando ya parte. */
    private static void flash(ServerPlayer p) {
        Vec3 hand = p.position().add(0, p.getBbHeight() * 0.55, 0).add(Vec3.directionFromRotation(0, p.yBodyRot + 25).scale(0.5));
        p.serverLevel().sendParticles(new GlowParticleOptions(0xFFFFFF, 1.2F), hand.x, hand.y, hand.z, 1, 0, 0, 0, 0);
        p.serverLevel().sendParticles(new SparkParticleOptions(PALE, 0.5F), hand.x, hand.y, hand.z, 8, 0.05, 0.05, 0.05, 0.14);
        p.playNotifySound(ModSounds.KO_READY.get(), net.minecraft.sounds.SoundSource.PLAYERS, 0.5F, 1.7F);
    }

    /** Su Ko ha partido un Ken: le vuelve parte de lo que costó. */
    public static void split(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.addAura(cap.getMaxAura() * NenTier.fromLevel(cap.getHunterLevel()).koAuraCost() * Mastery.KO.cost(cap) * cfg().guardKoBack.get().floatValue());
        NenCapabilityProvider.sync(p);
    }

    /** Un Ko suyo acaba de dar. {@code split}: a tiempo de partir; {@code stance}: la que llevaba el otro; {@code parried}: se lo han parado. */
    public static void koLands(ServerPlayer p, LivingEntity target, boolean split, NenTechnique stance, boolean parried) {
        if (parried) return;
        if (split && stance == NenTechnique.KEN && target instanceof ServerPlayer && opens(target, p, cfg().guardOpenTicks.get())) split(p);
        if (isOpen(target)) Mastery.KO.well(p, target); // a un enemigo se la ha roto ya, antes de contar el golpe
    }

    // ── Golpes ────────────────────────────────────────────────────────────────

    /** Le ha dado de cerca a alguien. */
    public static void strikes(ServerPlayer p, LivingEntity target) {
        Lately l = of(p);
        l.rival = target;
        l.fought = now(p);
        if (NenCapabilityProvider.get(p).getActiveTechnique() == NenTechnique.REN && now(p) - l.lit <= REN_SPAN) l.blows++;
        if (l.beaten != null && now(p) - l.parried <= RYU_SPAN) Mastery.RYU.well(p, l.beaten);
        l.beaten = null;
    }

    /** Le ha entrado algo que iba escondido: cuenta si el otro podía haberlo descubierto. */
    public static void hides(ServerPlayer p, LivingEntity target) {
        if (Unseen.owner() != p || !Unseen.surprises(target)) return;
        INenCapability his = NenCapabilityProvider.getOrNull(target);
        if (target instanceof ServerPlayer other ? Prick.canAnswer(other) : target instanceof NenMentor || his != null && his.isNenUnlocked() && his.isNenActivated()) Mastery.IN.well(p, target);
    }

    /** Le han dado. */
    public static void hurt(ServerPlayer p, @Nullable LivingEntity by) {
        Lately l = of(p);
        l.back = 0;
        if (by == null || by == p) return;
        l.rival = by;
        l.fought = now(p);
    }

    /** Cada tick: el destello del Ko, y el aura que recupera escondido en plena pelea. */
    public static void tick(ServerPlayer p, INenCapability cap) {
        if (cap.isKoArmed() && koAge(cap) == cfg().guardKoFrom.get()) flash(p);
        if (p.tickCount % 20 == 0) Mastery.tick(p, cap);
        Lately l = LATELY.get(p.getUUID());
        if (l == null) return;
        float aura = cap.getCurrentAura();
        if (cap.getActiveTechnique() == NenTechnique.ZETSU && l.rival != null && l.rival.isAlive() && now(p) - l.fought < FIGHT) {
            l.back += Math.max(0, aura - l.aura);
            if (l.back >= cap.getMaxAura() * HIDDEN) {
                l.back = 0;
                Mastery.ZETSU.well(p, l.rival);
            }
        } else l.back = 0;
        l.aura = aura;
    }

    @SubscribeEvent
    public static void onLogout(final PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        LATELY.remove(p.getUUID());
        Mastery.forget(p);
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) { LATELY.clear(); }
}
