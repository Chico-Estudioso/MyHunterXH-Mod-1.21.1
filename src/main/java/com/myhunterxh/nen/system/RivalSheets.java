package com.myhunterxh.nen.system;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.caldera.FurnadoomEntity;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.AbstractNenNpc;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.entity.ai.NenCombatGoal;
import com.myhunterxh.foe.Awakening;
import com.myhunterxh.foe.Habit;
import com.myhunterxh.foe.Habits;
import com.myhunterxh.foe.Schools;
import com.myhunterxh.foe.Tactic;
import com.myhunterxh.foe.Reflex;
import com.myhunterxh.giant.GiantEntity;
import com.myhunterxh.giant.GiantKind;
import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hunt.Prey;
import com.myhunterxh.hunt.PreyBook;
import com.myhunterxh.items.HuntWeaponItem;
import com.myhunterxh.items.NenImbuedItem;
import com.myhunterxh.nen.HunterAttribute;
import com.myhunterxh.nen.NenTier;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.RivalSheet;
import com.myhunterxh.nen.RivalSheet.Need;
import com.myhunterxh.nen.RivalSheet.Verdict;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.RivalSheetsPacket;
import com.myhunterxh.phone.Bestiary;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Hexágono y veredicto de un rival, sacados de <b>los mismos números con los que pelea</b>: sus atributos de
 * Minecraft, su nivel de Nen y la fórmula de los mentores. No hay valores escritos a mano por enemigo.
 *
 * <p>El veredicto compara cuánto tardarías en matarlo con cuánto tardaría él, los dos con Ten, contando tu armadura, lo mejor entre tu
 * arma y tus puños ({@link Weight}) y los Hatsus de tu barra, a ojo. No cuenta que esquives ni que te cures: es una estimación, y peca de prudente.</p>
 */
public final class RivalSheets {

    private RivalSheets() {}

    /** Ticks entre dos ataques de un jefe, contando aviso y abertura. */
    private static final int BOSS_CAST = 70;
    /** Lo mismo, de una bestia alfa. */
    private static final int ALPHA_MOVE = 48;

    /** Bloques a los que Gyo lee a un rival, y lo centrado que hay que tenerlo en la mira. */
    static final double READ_RANGE = 24.0;
    private static final double READ_AIM = 0.96;

    /**
     * @param level     nivel de Nen con el que pelea (0 = sin Nen)
     * @param aura      true si va cubierto con Ten
     * @param hatsu     daño de su Hatsu (solo mentores)
     * @param castTicks ticks entre técnicas (0 = no usa)
     * @param senses    parte de Percepción que no depende de la distancia, 0-100
     * @param common    nivel con el que cuenta para tus reflejos ({@link Reflex}), o -1 si no es de los corrientes
     * @param street    true si es de la calle: aunque lleve aura no la domina, y un arma le hace lo de siempre
     * @param prey      true si se caza: un arma de caza le hace lo de siempre
     */
    private record Stats(double health, double maxHealth, double attack, double speed, double follow,
                         int level, boolean aura, double maxAura, double hatsu, int castTicks, int senses, int common, boolean street, boolean prey) {

        /** Como antes de que nadie le tocara. */
        Stats fresh() { return new Stats(maxHealth, maxHealth, attack, speed, follow, level, aura, maxAura, hatsu, castTicks, senses, common, street, prey); }
    }

    // ── De dónde salen los números ────────────────────────────────────────────

    private static Stats ofEntity(LivingEntity e) {
        double attack = attr(e, Attributes.ATTACK_DAMAGE);
        double speed = attr(e, Attributes.MOVEMENT_SPEED);
        double follow = attr(e, Attributes.FOLLOW_RANGE);
        if (e instanceof NenMentor m && m.isBoss()) {
            // En su combate pelea con aura: nivel, Ten y golpes como los de un jugador.
            INenCapability cap = NenCapabilityProvider.get(e);
            NenConfig cfg = NenConfig.COMMON;
            double strike = attack * cfg.tenOffenseMultiplier.get() * cfg.combatDamageTen.get()
                    * NenProgression.nenDamageScale(cap.getHunterLevel());
            return new Stats(e.getHealth() * m.toughness(), e.getMaxHealth() * m.toughness(), attack, speed, follow,
                    cap.getHunterLevel(), true, cap.getMaxAura(), strike, BOSS_CAST, rankSenses(m.getMentorRank()), -1, false, false);
        }
        if (e instanceof NenMentor m) {
            return new Stats(e.getHealth() * m.toughness(), e.getMaxHealth() * m.toughness(), attack, speed, follow, 0, false, 0,
                    attack * NenConfig.COMMON.mentorHatsuDamageFactor.get(), m.hatsuIntervalTicks(),
                    rankSenses(m.getMentorRank()), -1, false, false);
        }
        INenCapability cap = NenCapabilityProvider.getOrNull(e);
        boolean nen = cap != null && cap.isNenUnlocked();
        int cast = e instanceof com.myhunterxh.hunt.alpha.AlphaEntity ? ALPHA_MOVE : nen && e instanceof WorldNpcEntity ? NenCombatGoal.AVERAGE_INTERVAL : 0;
        return new Stats(e.getHealth(), e.getMaxHealth(), attack, speed, follow, nen ? cap.getHunterLevel() : 0,
                nen && (cap.isNenActivated() || e instanceof WorldNpcEntity w && w.knack() instanceof Awakening), nen ? cap.getMaxAura() : 0, 0, cast, nen ? cap.getHunterLevel() : 0,
                e instanceof WorldNpcEntity npc && FoeGrowth.isCommon(npc) ? FoeGrowth.level(npc) : -1, FoeGrowth.isStreet(e), isPrey(PreyBook.of(e)));
    }

    private static boolean isPrey(@Nullable Prey prey) { return prey != null && prey.kind() != Prey.Kind.PERSON; }

    /** Su nivel de Nen, o 0 si no lo usa. */
    public static int levelOf(LivingEntity e) { return ofEntity(e).level; }

    /** Un rival del Bestiario que no está delante, como sería hoy para quien lo mira. Los mentores, ya enfadados. */
    @SuppressWarnings("unchecked")
    private static Stats ofEntry(INenCapability me, Bestiary.Entry entry) {
        ModEntities.MentorDef mentor = ModEntities.mentorDef(entry.id());
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(MyHunterXH.id(entry.id()));
        AttributeSupplier base = DefaultAttributes.hasSupplier(type)
                ? DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type) : null;
        double follow = attr(base, Attributes.FOLLOW_RANGE);
        if (mentor != null) {
            ModEntities.CombatProfile prof = ModEntities.combatProfile(entry.id());
            NenMentor.BaseStats s = NenMentor.against(mentor.rank(), me.getHunterLevel(), prof, true);
            return new Stats(s.health(), s.health(), s.attack(), s.speed(), follow, 0, false, 0,
                    s.attack() * NenConfig.COMMON.mentorHatsuDamageFactor.get(),
                    (int) (NenConfig.COMMON.mentorHatsuIntervalTicks.get() * prof.hatsuIntervalMult() * NenConfig.COMMON.rivalPace.get()),
                    rankSenses(mentor.rank()), -1, false, false);
        }
        com.myhunterxh.hunt.alpha.AlphaKind alpha = com.myhunterxh.hunt.alpha.AlphaKind.byId(entry.id());
        if (alpha != null) {
            int level = com.myhunterxh.hunt.alpha.AlphaEntity.levelAgainst(alpha, me.getHunterLevel());
            double hp = com.myhunterxh.hunt.alpha.AlphaEntity.healthAt(alpha, level);
            return new Stats(hp, hp, com.myhunterxh.hunt.alpha.AlphaEntity.attackAt(alpha, level), alpha.speed, follow, level, true,
                    NenProgression.maxAuraForLevel(level), 0, ALPHA_MOVE, level, -1, false, true);
        }
        ModWorldNpcs.NpcDef def = ModWorldNpcs.npcDef(entry.id());
        FoeGrowth.Grown now = def != null ? FoeGrowth.preview(entry.id(), def, me) : new FoeGrowth.Grown(0, false, 1.0, 1.0);
        boolean nen = now.nen();
        int level = nen ? now.level() : 0;
        double hp = attr(base, Attributes.MAX_HEALTH) * now.health();
        return new Stats(hp, hp, attr(base, Attributes.ATTACK_DAMAGE) * now.attack(), attr(base, Attributes.MOVEMENT_SPEED), follow,
                level, nen, nen ? NenProgression.maxAuraForLevel(level) : 0, 0,
                nen ? NenCombatGoal.AVERAGE_INTERVAL : 0, level, FoeGrowth.isCommon(entry.id()) ? now.level() : -1, FoeGrowth.isCommon(entry.id()) && !def.hasNen(), isPrey(PreyBook.of(type)));
    }

    /** Los mentores no llevan nivel de Nen: su rango hace de nivel (un tercio de 100 por rango). */
    private static int rankSenses(MentorRank rank) {
        return 100 * (rank.ordinal() + 1) / MentorRank.values().length;
    }

    private static double attr(LivingEntity e, Holder<Attribute> a) {
        return e.getAttributes().hasAttribute(a) ? e.getAttributeValue(a) : 0.0;
    }

    private static double attr(AttributeSupplier s, Holder<Attribute> a) {
        return s != null && s.hasAttribute(a) ? s.getValue(a) : 0.0;
    }

    // ── Hexágono ──────────────────────────────────────────────────────────────

    private static int[] hexagon(Stats s) {
        NenConfig cfg = NenConfig.COMMON;
        double hit = s.attack * (s.level > 0 ? NenProgression.nenDamageScale(s.level) : 1.0);
        double resist = s.aura ? NenTier.fromLevel(s.level).tenResistance() : 0.0;
        double toughness = s.maxHealth / Math.max(0.01, 1.0 - resist);
        double span = Math.max(0.01, cfg.cmpRefSpeedMax.get() - cfg.cmpRefSpeedMin.get());
        double aura = s.hatsu > 0 ? s.hatsu * cfg.cmpAuraPerHatsu.get() : s.maxAura;
        int[] v = new int[HunterAttribute.COUNT];
        v[HunterAttribute.FUERZA.ordinal()] = percent(hit / cfg.cmpRefDamage.get());
        // Raíz: si no, entre 26 y 1500 de vida casi todos quedarían pegados al centro.
        v[HunterAttribute.RESISTENCIA.ordinal()] = percent(Math.sqrt(toughness / cfg.cmpRefHealth.get()));
        v[HunterAttribute.AGILIDAD.ordinal()] = percent((s.speed - cfg.cmpRefSpeedMin.get()) / span);
        v[HunterAttribute.AURA.ordinal()] = percent(aura / cfg.cmpRefAura.get());
        v[HunterAttribute.CONTROL.ordinal()] = s.castTicks > 0 ? percent(cfg.cmpRefCast.get() / s.castTicks) : 0;
        v[HunterAttribute.PERCEPCION.ordinal()] =
                percent(0.6 * Math.min(1.0, s.follow / cfg.cmpRefFollow.get()) + 0.4 * s.senses / 100.0);
        return v;
    }

    private static int percent(double fraction) {
        return (int) Math.round(100.0 * Math.max(0.0, Math.min(1.0, fraction)));
    }

    // ── Quien mira ────────────────────────────────────────────────────────────

    /** Con qué se cuenta de quien mira. Se cambia una cosa, se vuelven a echar las cuentas y así se sabe qué le falta. */
    private record Self(INenCapability cap, double health, double bare, double weapon, double channel, boolean coated, boolean hunting, int hatsus, double armor, double toughness, double guard) {

        static Self of(Player me, INenCapability cap) {
            ItemStack weapon = RivalSheets.weapon(me);
            double bare = me.getAttributeValue(Attributes.ATTACK_DAMAGE) - gives(me.getMainHandItem(), Attributes.ATTACK_DAMAGE) - NenAttributes.fistNow(me);
            long now = me.level().getGameTime();
            return new Self(cap, me.getMaxHealth() + me.getAbsorptionAmount(), bare, bare + gives(weapon, Attributes.ATTACK_DAMAGE), NenImbuedItem.channelingFactor(weapon, now),
                    NenImbuedItem.isImbued(weapon, now), weapon.getItem() instanceof HuntWeaponItem, hitting(cap),
                    me.getAttributeValue(Attributes.ARMOR), me.getAttributeValue(Attributes.ARMOR_TOUGHNESS), HunterAttributes.auraDefense(me, cap));
        }

        /** Los de la barra que hacen daño. Los propios, que no llevan ficha, cuentan. */
        private static int hitting(INenCapability cap) {
            return (int) cap.getEquippedHatsus().stream().filter(id -> !id.isEmpty() && cap.hasLearnedHatsu(id) && !(HatsuSheets.get(id) instanceof HatsuSheets.Sheet s && s.isAlone())).count();
        }

        Self armed(double more, double channel) { return new Self(cap, health, bare, weapon + more, channel, false, false, hatsus, armor, toughness, guard); }
        Self clad(double more, double tougher) { return new Self(cap, health, bare, weapon, channel, coated, hunting, hatsus, armor + more, toughness + tougher, guard); }
        Self casting(int many) { return new Self(cap, health, bare, weapon, channel, coated, hunting, many, armor, toughness, guard); }

        /** Con otro nivel u otros atributos. */
        Self grown(Player me, INenCapability now) {
            double more = NenConfig.COMMON.attrEnduranceHealth.get() * (HunterAttributes.frac(now, HunterAttribute.RESISTENCIA) - HunterAttributes.frac(cap, HunterAttribute.RESISTENCIA));
            return new Self(now, health + more, bare, weapon, channel, coated, hunting, hatsus, armor, toughness, HunterAttributes.auraDefense(me, now));
        }
    }

    // ── Veredicto ─────────────────────────────────────────────────────────────

    /** Segundos en matarlo partido por segundos en que te mata. Menos de 1 = ganas tú. */
    private static double ratio(Self me, Stats foe, float foeDefense) { return toKill(me, foe, foeDefense, true) * Math.max(0.01, danger(me, foe)) / me.health; }

    /** Hatsus que hacen falta para tener siempre uno listo, y segundos en los que se gasta el aura con la que se llega. */
    private static final int FULL_BAR = 4;
    private static final double SPENDING = 30.0;

    /** Segundos en matarlo, con lo mejor que tenga: a puño o con su arma, y el aura en Hatsus o en Ko. {@code opens}: llega con el aura y el Ko listos. */
    private static double toKill(Self me, Stats foe, float foeDefense, boolean opens) {
        NenConfig cfg = NenConfig.COMMON;
        INenCapability cap = me.cap;
        int level = cap.getHunterLevel();
        double foeResist = foe.aura ? NenTier.fromLevel(foe.level).tenResistance() * foeDefense : 0.0;
        double aura = cfg.tenOffenseMultiplier.get() * (foe.aura ? cfg.combatDamageTen.get() : cfg.combatDamageNoNen.get()) * NenProgression.nenDamageScale(level) * (1.0 - foeResist);
        // Un instructor lo domina tanto como quien va a por él.
        float mastery = foe.street ? 0 : foe.aura || foe.hatsu > 0 ? Weight.mastery(foe.hatsu > 0 ? Math.max(foe.level, level) : foe.level) : 0;
        double punch = me.bare + Weight.fist(level), fist = punch * Weight.factor(Weight.Kind.FIST, mastery), arm = me.hunting && foe.prey ? me.weapon
                : Weight.lands(me.coated ? Weight.Kind.SHU : Weight.Kind.ARM, me.weapon, punch, mastery);
        return Math.max(0.5, Math.min(inTime(me, foe, aura, arm, me.channel, cfg.cmpMyHits.get(), cfg.weightAuraArm.get(), opens),
                inTime(me, foe, aura, fist, 1.0, cfg.weightCardFists.get(), 1.0, opens)));
    }

    /** Lo mismo, pegando así: {@code hit} por golpe, {@code pace} golpes por segundo y {@code back}, la parte del aura que devuelve cada uno. */
    private static double inTime(Self me, Stats foe, double aura, double hit, double channel, double pace, double back, boolean opens) {
        NenConfig cfg = NenConfig.COMMON;
        INenCapability cap = me.cap;
        double melee = aura * HunterAttributes.meleeMult(cap), blows = hit * melee * pace;
        // Con Ko: uno cada vez que se recarga, el primero para abrir.
        double ko = Math.max(hit, NenTier.fromLevel(cap.getHunterLevel()).koMultiplier() * channel) * melee;
        double withKo = (foe.health - (opens ? ko : 0)) / Math.max(0.01, blows + ko / Math.max(1.0, cfg.koCooldownTicks.get() / 20.0));
        // Con Hatsus: el aura que se trae y la que va entrando.
        double perAura = aura * cfg.weightCardHatsu.get() * HatsuTechnique.auraScale(cap) * Math.min(1.0, (double) me.hatsus / FULL_BAR);
        double pool = opens ? cap.getMaxAura() * perAura : 0, steady = blows + perAura * (cfg.weightAura.get() * back * pace + cap.getMaxAura() / cfg.regenRefillSeconds.get());
        if (foe.castTicks == ALPHA_MOVE) { // a una alfa, los Hatsus no le quitan más de una parte de su vida por segundo
            double most = foe.maxHealth * cfg.alphaHatsuMost.get();
            return Math.min(withKo, foe.health / Math.max(0.01, Math.min(steady + pool / SPENDING, blows + most)));
        }
        double quick = foe.health / Math.max(0.01, steady + pool / SPENDING);
        return Math.min(withKo, quick <= SPENDING ? quick : (foe.health - pool) / Math.max(0.01, steady));
    }

    /** Lo que te quita por segundo: golpe con tu Ten y tu armadura; el Hatsu de los mentores es magia y la ignora. */
    private static double danger(Self me, Stats foe) {
        NenConfig cfg = NenConfig.COMMON;
        double tenOut = cfg.tenOffenseMultiplier.get();
        double myResist = NenTier.fromLevel(me.cap.getHunterLevel()).tenResistance() * me.guard;
        double hit = foe.attack * (foe.aura
                ? tenOut * cfg.combatDamageTen.get() * NenProgression.nenDamageScale(foe.level) : 1.0);
        if (foe.common >= 0) hit *= 1.0 - Reflex.chance(me.cap.getHunterLevel(), foe.common);
        double foeDps = afterArmor(me, hit * (1.0 - myResist)) * cfg.cmpFoeHits.get();
        if (foe.hatsu > 0 && foe.castTicks > 0) foeDps += Math.min(foe.hatsu * (1.0 - myResist), foe.aura ? foe.hatsu : me.health * cfg.rivalMost.get()) * 20.0 / foe.castTicks; // el de un instructor tiene tope
        return foeDps;
    }

    /**
     * El veredicto de un grupo entero, con las mismas cuentas: tardas lo que tardes en vencerlos uno detrás de otro, y mientras te pegan los
     * que sigan en pie, hasta los que caben a la vez. Por muchos que sean, tampoco entran más de dos golpes por segundo.
     */
    public static Verdict group(Player me, java.util.Collection<? extends LivingEntity> foes) { return verdictFor(groupRatio(me, foes, false)); }

    /** Cuántas veces te matarían en lo que tardas en vencerlos a todos, sin esquivar ni curarte. {@code fresh}: como si nadie los hubiera tocado. */
    public static double groupRatio(Player me, java.util.Collection<? extends LivingEntity> foes, boolean fresh) {
        NenConfig cfg = NenConfig.COMMON;
        Self self = Self.of(me, NenCapabilityProvider.get(me));
        List<double[]> each = new ArrayList<>(); // segundos en vencerlo y lo que quita por segundo
        for (LivingEntity e : foes) {
            Stats s = fresh ? ofEntity(e).fresh() : ofEntity(e);
            each.add(new double[] {toKill(self, s, 1.0F, each.isEmpty()), danger(self, s)});
        }
        each.sort(Comparator.comparingDouble(e -> e[0] / Math.max(0.001, e[1]))); // primero, el que más quita por lo que cuesta
        double lost = 0;
        int most = cfg.squadClose.get() + cfg.squadRanged.get();
        for (int i = 0; i < each.size(); i++) {
            double[] left = each.subList(i, each.size()).stream().mapToDouble(e -> e[1]).sorted().toArray();
            double all = 0, top = left[left.length - 1];
            for (int j = left.length - 1; j >= Math.max(0, left.length - most); j--) all += left[j];
            if (cfg.cmpFoeHits.get() > 0) all = Math.min(all, top * Math.max(1.0, 2.0 / cfg.cmpFoeHits.get()));
            lost += each.get(i)[0] * all;
        }
        return lost / self.health;
    }

    /** Fórmula de armadura de Minecraft. */
    private static double afterArmor(Self me, double damage) {
        double f = 2.0 + me.toughness / 4.0;
        return damage * (1.0 - Math.max(me.armor * 0.2, Math.min(20.0, me.armor - damage / f)) / 25.0);
    }

    public static Verdict verdictFor(double ratio) {
        NenConfig cfg = NenConfig.COMMON;
        if (ratio < cfg.cmpEasy.get()) return Verdict.PAN_COMIDO;
        if (ratio < cfg.cmpGood.get()) return Verdict.FAVORABLE;
        if (ratio < cfg.cmpEven.get()) return Verdict.RENIDO;
        if (ratio < cfg.cmpHard.get()) return Verdict.PELIGROSO;
        return Verdict.HUYE;
    }

    // ── Qué le falta ──────────────────────────────────────────────────────────

    /** Lo que se puede conseguir de arma y de armadura, de peor a mejor. */
    private static final List<Item> BLADES = List.of(Items.IRON_SWORD, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD);
    private static final List<Suit> SUITS = List.of(new Suit("iron", 15, 0), new Suit("diamond", 20, 8), new Suit("netherite", 20, 12));
    /** Cuántos niveles se miran por delante, y lo que tiene que ayudar algo para nombrarlo. */
    private static final int AHEAD = 10;
    private static final double HELPS = 0.97;

    private record Suit(String id, double armor, double toughness) {}

    /** Quien mira, con una sola cosa cambiada. {@code either}: de todas las que lo llevan se cuenta solo la mejor. */
    private record Step(Component what, Self then, boolean either) {}

    private record Try(Step step, double ratio) {}

    private static Component need(String key, Object... args) { return Component.translatable("screen.myhunterxh.card.need." + key, args); }

    private static double gives(ItemStack stack, Holder<Attribute> what) {
        return stack.getAttributeModifiers().modifiers().stream().filter(e -> e.attribute().value() == what.value()).mapToDouble(e -> e.modifier().amount()).sum();
    }

    /** El arma con la que pega: lo que tiene en la mano o, si es la Tarjeta u otra cosa que no pega, lo mejor de su barra. */
    private static ItemStack weapon(Player me) {
        ItemStack best = me.getMainHandItem();
        if (gives(best, Attributes.ATTACK_DAMAGE) > 0) return best;
        for (int i = 0; i < 9; i++) if (gives(me.getInventory().getItem(i), Attributes.ATTACK_DAMAGE) > gives(best, Attributes.ATTACK_DAMAGE)) best = me.getInventory().getItem(i);
        return best;
    }

    /** Lo que se puede cambiar, de una en una: los Hatsus de la barra, la espada, la armadura, los puntos sin gastar o el nivel. */
    private static List<Step> steps(Player me, Self now) {
        List<Step> out = new ArrayList<>();
        if (now.hatsus < FULL_BAR) out.add(new Step(need("hatsus", FULL_BAR), now.casting(FULL_BAR), false));
        double blade = gives(weapon(me), Attributes.ATTACK_DAMAGE);
        BLADES.stream().map(Item::getDefaultInstance).filter(s -> gives(s, Attributes.ATTACK_DAMAGE) > blade).findFirst().ifPresent(s -> out.add(new Step(s.getHoverName(),
                now.armed(gives(s, Attributes.ATTACK_DAMAGE) - blade, NenImbuedItem.channelingFactor(s, me.level().getGameTime())), false)));
        double armor = 0, tough = 0;
        for (ItemStack worn : me.getArmorSlots()) {
            armor += gives(worn, Attributes.ARMOR);
            tough += gives(worn, Attributes.ARMOR_TOUGHNESS);
        }
        for (Suit suit : SUITS) {
            if (suit.armor + suit.toughness <= armor + tough) continue;
            out.add(new Step(need("armor." + suit.id), now.clad(suit.armor - armor, suit.toughness - tough), false));
            break;
        }
        for (HunterAttribute a : new HunterAttribute[] {HunterAttribute.FUERZA, HunterAttribute.RESISTENCIA}) {
            int points = Math.min(HunterAttributes.pointsFree(now.cap), NenConfig.COMMON.attrPointsMax.get() - now.cap.getAttributePoints(a));
            if (points <= 0) continue;
            INenCapability spent = copy(now.cap);
            spent.setAttributePoints(a, spent.getAttributePoints(a) + points);
            out.add(new Step(need("points", points, Component.translatable(a.key())), now.grown(me, spent), true));
        }
        int level = Math.min(100, now.cap.getHunterLevel() + AHEAD);
        if (level > now.cap.getHunterLevel()) {
            INenCapability later = copy(now.cap);
            later.setHunterXP(NenProgression.xpForLevel(level));
            NenProgression.recalculate(later);
            out.add(new Step(need("level", level), now.grown(me, later), false));
        }
        return out;
    }

    /** De esas, las que ayudan contra él, de más a menos. Los rivales que crecen, crecen. */
    private static List<Need> needs(Self now, List<Step> steps, Function<INenCapability, Stats> foe) {
        double ratio = ratio(now, foe.apply(now.cap), 1.0F);
        if (verdictFor(ratio).ordinal() <= Verdict.FAVORABLE.ordinal()) return List.of();
        List<Try> all = new ArrayList<>(steps.stream().map(s -> new Try(s, ratio(s.then, foe.apply(s.then.cap), 1.0F))).filter(t -> t.ratio < ratio * HELPS)
                .sorted(Comparator.comparingDouble(Try::ratio)).toList());
        all.stream().filter(t -> t.step.either).findFirst().ifPresent(best -> all.removeIf(t -> t.step.either && t != best));
        return all.stream().map(t -> new Need(t.step.what, verdictFor(t.ratio))).toList();
    }

    private static INenCapability copy(INenCapability cap) {
        INenCapability out = new NenCapability();
        out.copyFrom(cap);
        return out;
    }

    // ── Ficha completa ────────────────────────────────────────────────────────

    private static RivalSheet sheet(Player me, INenCapability cap, String entity, Component name, NenType type,
                                    Stats foe, int[] hexagon, float foeDefense, List<Need> needs, Set<Habit> habits, Set<Tactic> tactics) {
        int[] mine = HunterAttributes.values(cap);
        int[] seen = hide(cap, hexagon);
        int worst = -1;
        int gap = 0;
        for (int i = 0; i < seen.length; i++) {
            if (seen[i] >= 0 && seen[i] - mine[i] > gap) {
                gap = seen[i] - mine[i];
                worst = i;
            }
        }
        boolean readsHealth = HunterAttributes.has(cap, HunterAttribute.PERCEPCION, 1);
        return new RivalSheet(entity, name, type, seen, readsHealth ? (float) foe.health : -1.0F, (float) foe.maxHealth,
                verdictFor(ratio(Self.of(me, cap), foe, foeDefense)), worst, needs, Habit.mask(habits), Tactic.mask(tactics));
    }

    /** Con poca Percepción no se leen los vértices que no se ven a simple vista. */
    private static int[] hide(INenCapability cap, int[] values) {
        int perception = HunterAttributes.value(cap, HunterAttribute.PERCEPCION);
        int[] out = values.clone();
        if (perception >= NenConfig.COMMON.cmpHiddenBelow.get()) return out;
        out[HunterAttribute.CONTROL.ordinal()] = -1;
        out[HunterAttribute.PERCEPCION.ordinal()] = -1;
        if (perception < HunterAttributes.tierValue(1)) out[HunterAttribute.AURA.ordinal()] = -1;
        return out;
    }

    /** Hexágono de un rival que está delante, sin esconder nada. */
    public static int[] values(LivingEntity foe) {
        return hexagon(ofEntity(foe));
    }

    /** Un gigante: no cabe en la ficha, pero se sabe para qué nivel es. Quien llega a ese y juega bien, lo vence. */
    private static RivalSheet beyond(INenCapability cap, GiantKind kind) { return beyond(cap, kind.id, kind.title(), NenConfig.COMMON.giantLevel[kind.ordinal()].get()); }

    /** Furnadoom: una máquina, sin Nen que medir. También se sabe para qué nivel es. */
    private static RivalSheet machine(INenCapability cap) { return beyond(cap, FurnadoomEntity.ID, ModEntities.FURNADOOM.get().getDescription(), NenConfig.COMMON.furnadoomLevel.get()); }

    private static RivalSheet beyond(INenCapability cap, String entity, Component name, int meant) {
        int off = cap.getHunterLevel() - meant;
        Verdict verdict = off >= 10 ? Verdict.FAVORABLE : off >= -5 ? Verdict.RENIDO : off >= -20 ? Verdict.PELIGROSO : Verdict.HUYE;
        return beyond(entity, name, verdict, off >= 0 ? List.of() : List.of(new Need(need("level", meant), Verdict.RENIDO)));
    }

    /** Alguien que no tiene tipo ni cabe en la ficha. */
    private static RivalSheet beyond(String entity, Component name, Verdict verdict, List<Need> needs) {
        int[] all = new int[HunterAttribute.COUNT];
        java.util.Arrays.fill(all, RivalSheet.BEYOND);
        return new RivalSheet(entity, name, null, all, -1.0F, 1.0F, verdict, -1, needs, 0, 0);
    }

    /** Ficha de alguien que está delante. Otro jugador enseña sus atributos de verdad. */
    public static RivalSheet read(Player me, LivingEntity foe) {
        if (foe.getType() == ModWorldNpcs.EL_PRIMERO.get()) return beyond("el_primero", foe.getDisplayName(), Verdict.HUYE, List.of());
        INenCapability cap = NenCapabilityProvider.get(me);
        // A la del primer renacer no se le puede ganar, se tenga el nivel que se tenga.
        if (foe instanceof GiantEntity giant) return giant.isRooted() && !cap.innate().isReborn() ? beyond(giant.kind.id, giant.kind.title(), Verdict.HUYE, List.of()) : beyond(cap, giant.kind);
        if (foe instanceof FurnadoomEntity) return machine(cap);
        if (foe instanceof WorldNpcEntity npc) FoeGrowth.meet(npc, me); // se lee como va a pelear
        INenCapability foeCap = NenCapabilityProvider.getOrNull(foe);
        Stats stats = ofEntity(foe);
        boolean player = foe instanceof Player && foeCap != null;
        NenType type = foe instanceof NenMentor m ? m.getMentorType()
                : foeCap != null && foeCap.isNenUnlocked() ? foeCap.getNenType() : null;
        return sheet(me, cap, foe instanceof WorldNpcEntity someone ? someone.actor() : BuiltInRegistries.ENTITY_TYPE.getKey(foe.getType()).getPath(), foe.getDisplayName(), type, stats,
                player ? HunterAttributes.values(foeCap) : hexagon(stats),
                player ? HunterAttributes.auraDefense(foe, foeCap) : foe instanceof NenMentor m && m.isBoss()
                        ? m.getAuraGuard() / NenTier.fromLevel(stats.level).tenResistance() : 1.0F, List.of(),
                foe instanceof AbstractNenNpc npc ? Habits.shown(npc.habits(), foe instanceof NenMentor || stats.level > 0) : Set.of(),
                foe instanceof NenMentor m ? m.isBoss() ? Set.of() : m.mind().fightsBack() ? m.mind().tactics().known() : Schools.of(m) : foe instanceof WorldNpcEntity npc ? npc.mind().tactics().known() : Set.of());
    }

    /** Ficha de un rival del Bestiario. */
    public static RivalSheet read(Player me, Bestiary.Entry entry) {
        Self self = Self.of(me, NenCapabilityProvider.get(me));
        return read(me, entry, self, steps(me, self));
    }

    private static RivalSheet read(Player me, Bestiary.Entry entry, Self self, List<Step> steps) {
        if ("el_primero".equals(entry.id())) return beyond(entry.id(), entry.name(), Verdict.HUYE, List.of());
        INenCapability cap = self.cap;
        GiantKind giant = GiantKind.byId(entry.id());
        if (giant != null) return beyond(cap, giant);
        if (FurnadoomEntity.ID.equals(entry.id())) return machine(cap);
        Stats stats = ofEntry(cap, entry);
        return sheet(me, cap, entry.id(), entry.name(), entry.type(), stats, hexagon(stats), 1.0F, needs(self, steps, c -> ofEntry(c, entry)),
                Habits.shown(Habits.of(entry.id()), ModEntities.mentorDef(entry.id()) != null || stats.level > 0), tactics(entry.id(), stats));
    }

    /** Lo que sabrá de pelear uno de esos si te lo encuentras suelto: solo los corrientes, y según el nivel al que te sale. */
    private static Set<Tactic> tactics(String id, Stats stats) {
        if (ModEntities.mentorDef(id) != null) return Schools.of(id);
        ModWorldNpcs.NpcDef def = ModWorldNpcs.npcDef(id);
        if (def == null || stats.common < 0 || !NenConfig.COMMON.tacticsOn.get()) return Set.of();
        return Tactic.of(BuiltInRegistries.ENTITY_TYPE.get(MyHunterXH.id(id)), stats.common, stats.aura, def.ranged());
    }

    /** Todos los rivales que conoce, en el orden del Bestiario. */
    public static List<RivalSheet> book(ServerPlayer me) {
        INenCapability cap = NenCapabilityProvider.get(me);
        Self self = Self.of(me, cap);
        List<Step> steps = steps(me, self);
        List<RivalSheet> out = new ArrayList<>();
        for (Bestiary.Entry e : Bestiary.all()) {
            if (cap.getBestiaryDiscovered().contains(e.id())) out.add(read(me, e, self, steps));
        }
        return out;
    }

    public static void sendBook(ServerPlayer me) {
        PacketDistributor.sendToPlayer(me, new RivalSheetsPacket(RivalSheetsPacket.BOOK, book(me)));
    }

    // ── Gyo ───────────────────────────────────────────────────────────────────

    /** Con Gyo activo: manda al HUD la ficha del rival que tiene en la mira, si hay uno. */
    public static void sendReading(ServerPlayer me, INenCapability cap) {
        Vec3 eye = me.getEyePosition();
        Vec3 look = me.getLookAngle();
        double range = READ_RANGE * HunterAttributes.perceptionMult(cap);
        LivingEntity best = null;
        double bestAim = READ_AIM;
        for (LivingEntity e : me.serverLevel().getEntitiesOfClass(LivingEntity.class,
                me.getBoundingBox().inflate(range), e -> e != me && e.isAlive() && isRival(e))) {
            double aim = e.getBoundingBox().getCenter().subtract(eye).normalize().dot(look);
            if (aim > bestAim && me.hasLineOfSight(e)) {
                bestAim = aim;
                best = e;
            }
        }
        if (best != null) {
            PacketDistributor.sendToPlayer(me, new RivalSheetsPacket(best.getId(), List.of(read(me, best))));
        }
    }

    private static boolean isRival(LivingEntity e) {
        return e instanceof Enemy || e instanceof AbstractNenNpc || e instanceof FurnadoomEntity machine && machine.mood() != FurnadoomEntity.Mood.FRIEND || (e instanceof Player p && !p.isSpectator());
    }
}
