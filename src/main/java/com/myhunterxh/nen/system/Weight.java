package com.myhunterxh.nen.system;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.Boss;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.hatsu.Aim;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.NenControl;
import com.myhunterxh.hatsu.custom.CustomHatsuCast;
import com.myhunterxh.hunt.Prey;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.items.HuntWeaponItem;
import com.myhunterxh.items.Lent;
import com.myhunterxh.items.NenImbuedItem;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.party.Parties;
import com.myhunterxh.race.Races;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Lo que pesa cada cosa en una pelea contra quien domina el Nen: <b>primero los Hatsus, después el puño con aura y al final las armas</b>. Un arma apenas le hace
 * nada; con Shu, algo más; el puño, más que las dos, y cada golpe que llega devuelve aura para el siguiente Hatsu. Un Hatsu hace siempre lo suyo. Y de una vez, un
 * arma nunca le quita más que un puñetazo: ni con Filo V, ni cayéndole encima con una maza. Sin Shu se queda algo antes, para que el Shu se note también ahí.
 *
 * <p>Contra quien no usa el Nen no cambia nada, y contra quien lo está aprendiendo, casi nada. Un arma de caza, contra lo que se caza, entra entera: para eso se hace.
 * Solo cuenta para lo que pega quien juega.</p>
 */
public final class Weight {

    /** Con qué se pega. {@code HATSU} es también todo lo que no es un golpe: una Mau, un veneno, algo que explota. */
    public enum Kind { HATSU, FIST, SHU, ARM }

    /** Lo que se está usando para un golpe que no sale del brazo: un corte a distancia, una flecha que salta a otro. */
    private static @Nullable ItemStack using;
    /** Lo que se está pegando sale de un cuerpo que no es el suyo, pero es un golpe y no una técnica. */
    private static boolean bare;

    /** Cuándo le ha devuelto aura un golpe por última vez. Es de segundos: no se guarda. */
    private static final Map<UUID, Long> LAST = new HashMap<>();

    private Weight() {}

    private static NenConfig cfg() { return NenConfig.COMMON; }

    // ── Con qué ───────────────────────────────────────────────────────────────

    /** Lo que pase ahí dentro lo hace un arma, aunque no sea un golpe de cerca. */
    public static void with(@Nullable ItemStack weapon, Runnable strike) {
        ItemStack before = using;
        using = weapon == null ? ItemStack.EMPTY : weapon;
        try {
            strike.run();
        } finally {
            using = before;
        }
    }

    /** Lo que pase ahí dentro es un puñetazo, aunque lo dé con otra forma. */
    public static void bare(Runnable strike) {
        boolean before = bare;
        bare = true;
        try {
            strike.run();
        } finally {
            bare = before;
        }
    }

    public static Kind of(ServerPlayer p, DamageSource source) {
        if (bare) return Kind.FIST;
        if (using != null) return arm(p, using);
        if (HatsuTechnique.isCasting()) return Kind.HATSU;
        if (source.getDirectEntity() instanceof AbstractArrow shot) return arm(p, shot.getWeaponItem() == null ? ItemStack.EMPTY : shot.getWeaponItem());
        return source.getDirectEntity() == p && AttributeBonuses.isSwinging(p) ? inHand(p) : Kind.HATSU;
    }

    /** Con lo que pegaría ahora de cerca. */
    public static Kind inHand(ServerPlayer p) {
        ItemStack held = p.getMainHandItem();
        // Lo que se ha hecho con aura pega como el puño. Y un puño sin aura no es más que una mano.
        if (held.isEmpty()) return hasAuraInFists(NenCapabilityProvider.get(p)) ? Kind.FIST : Kind.ARM;
        return Lent.is(held) ? Kind.FIST : arm(p, held);
    }

    private static Kind arm(ServerPlayer p, ItemStack weapon) { return NenImbuedItem.isImbued(weapon, p.level().getGameTime()) ? Kind.SHU : Kind.ARM; }

    // ── A quién ───────────────────────────────────────────────────────────────

    /** Cuánto domina el Nen, de 0 a 1. Sin aura encendida, en Zetsu o con el Nen cortado, nada. Tampoco uno de la calle: se le despierta, pero no lo domina. */
    public static float mastery(LivingEntity who) {
        if (NenControl.isSilenced(who) || FoeGrowth.isStreet(who)) return 0.0F;
        INenCapability cap = NenCapabilityProvider.getOrNull(who);
        boolean covered = cap != null && cap.isNenUnlocked() && cap.isNenActivated() && cap.getActiveTechnique() != NenTechnique.ZETSU;
        // Un instructor lo domina siempre, pelee o enseñe. Un gigante no lleva nivel: es lo que es.
        if (who instanceof NenMentor mentor) return mastery(Math.max(mentor.foughtLevel(), covered ? cap.getHunterLevel() : 0));
        if (covered) return mastery(cap.getHunterLevel());
        return cap == null && Boss.is(who) ? 1.0F : 0.0F;
    }

    /** ¿Va a pegarle a una presa con un arma de caza? Las alfas y las presas gigantes llevan aura, pero para ellas se hizo. Las personas no son presas. */
    public static boolean isHunting(ServerPlayer p, LivingEntity target) {
        return (using == null ? p.getMainHandItem() : using).getItem() instanceof HuntWeaponItem && PreyBook.of(target) instanceof Prey prey && prey.kind() != Prey.Kind.PERSON;
    }

    public static float mastery(int level) {
        float from = cfg().weightFrom.get(), full = Math.max(from + 1, cfg().weightFull.get());
        return Math.max(0.0F, Math.min(1.0F, (level - from) / (full - from)));
    }

    // ── Cuánto ────────────────────────────────────────────────────────────────

    /** Por cuánto se multiplica un golpe. */
    public static float factor(Kind kind, LivingEntity target) { return factor(kind, mastery(target)); }

    /** Lo mismo, con lo que lleva ahora en la mano. */
    public static float factorNow(ServerPlayer p, LivingEntity target) {
        Kind with = inHand(p);
        return with != Kind.FIST && isHunting(p, target) ? 1.0F : factor(with, target);
    }

    public static float factor(Kind kind, float mastery) {
        double whole = switch (kind) {
            case HATSU -> 1;
            case FIST -> cfg().weightFist.get();
            case SHU -> cfg().weightShu.get();
            case ARM -> cfg().weightArm.get();
        };
        return (float) (1 + (whole - 1) * mastery);
    }

    /** Lo que entra de un golpe suyo de {@code whole}. */
    public static float lands(ServerPlayer p, LivingEntity target, DamageSource source, float whole) {
        Kind with = of(p, source);
        if ((with == Kind.SHU || with == Kind.ARM) && !(source.getDirectEntity() instanceof AbstractArrow) && isHunting(p, target)) return whole;
        return (float) lands(with, whole, NenAttributes.punch(p, NenCapabilityProvider.get(p)), mastery(target));
    }

    /** {@code punch}: lo que pega quien da el golpe de un puñetazo con aura. Es el tope de un arma con Shu; sin él, la misma parte menos que le falta a su golpe. */
    public static double lands(Kind kind, double whole, double punch, float mastery) {
        double in = whole * factor(kind, mastery);
        if (kind == Kind.HATSU || kind == Kind.FIST) return in;
        double shu = factor(Kind.SHU, mastery), most = punch * factor(Kind.FIST, mastery) * (shu > 0 ? Math.min(1, factor(kind, mastery) / shu) : 1);
        return Math.min(in, Math.max(most, whole * (1 - mastery)));
    }

    // ── El puño ───────────────────────────────────────────────────────────────

    /** ¿Llevan aura sus golpes? En Ten, en Ryu y en Ren. */
    public static boolean hasAuraInFists(INenCapability cap) { return cap.isNenUnlocked() && cap.isNenActivated() && Stances.offense(cap) > 0; }

    /** Lo que suma el aura a un puñetazo a ese nivel. */
    public static double fist(int level) { return cfg().weightFistBase.get() + cfg().weightFistLevel.get() * level; }

    /**
     * Lo rápido que golpea por su linaje, su reliquia, su talismán, su Agilidad o una pieza: 1 es lo normal. A un arma le da más golpes. A puño no cabe ninguno más, que
     * Minecraft no deja entrar más de dos por segundo y ya los da: ahí es aura, más o menos en cada uno.
     */
    public static double pace(LivingEntity who) {
        AttributeInstance speed = who.getAttribute(Attributes.ATTACK_SPEED);
        double pace = 1;
        if (speed != null) for (AttributeModifier m : speed.getModifiers()) if (m.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_BASE && m.id().getNamespace().equals(MyHunterXH.MOD_ID)) pace += m.amount();
        return Math.max(0, pace);
    }

    /** El aura que devuelve un golpe suyo que llega, con lo que lleve en la mano y en la postura en la que esté. */
    public static float auraBack(ServerPlayer p, INenCapability cap) {
        // Mientras percibe con En no recupera, y ni el ayuno ni los nodos cerrados dejan entrar nada.
        if (!cap.isNenActivated() || cap.getActiveTechnique() == NenTechnique.ZETSU || cap.isEnActive() || CustomHatsuCast.isNenFast(cap) || AuraEye.isClosed(cap)) return 0.0F;
        double part = inHand(p) != Kind.FIST ? cfg().weightAuraArm.get() : pace(p) * (cap.getActiveTechnique() == NenTechnique.REN ? cfg().weightAuraRen.get() : 1);
        return (float) (cfg().weightAura.get() * part) * Races.auraFactor(p, cap);
    }

    /** Un golpe suyo ha llegado: le vuelve algo de aura, si era de verdad, entero y a alguien que pelea contra él. */
    static void landed(ServerPlayer p, LivingEntity target, DamageSource source) {
        if (!AttributeBonuses.isMelee(p, target, source) || !AttributeBonuses.isCharged(p) || !fights(p, target)) return;
        INenCapability cap = NenCapabilityProvider.get(p);
        long now = p.serverLevel().getGameTime();
        Long before = LAST.get(p.getUUID());
        if (before != null && now >= before && now - before < cfg().weightAuraTicks.get()) return;
        float back = auraBack(p, cap);
        if (back <= 0 || cap.getCurrentAura() >= cap.getMaxAura()) return;
        LAST.put(p.getUUID(), now);
        cap.addAura(back);
        NenCapabilityProvider.sync(p);
    }

    /** Ni un muñeco, ni un animal tranquilo, ni los suyos: nada de cargarse pegando a quien no se defiende. */
    private static boolean fights(ServerPlayer p, LivingEntity target) {
        return target instanceof ServerPlayer other ? Parties.canFight(p, other) : Aim.hostile(target) && !Aim.friend(p, target);
    }

    static void forget(ServerPlayer p) { LAST.remove(p.getUUID()); }
}
