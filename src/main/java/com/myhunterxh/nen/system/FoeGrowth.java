package com.myhunterxh.nen.system;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.boss.fight.ArenaGuard;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.common.registry.ModWorldNpcs.NpcDef;
import com.myhunterxh.dimension.island.IslandZone;
import com.myhunterxh.entity.SceneEntity;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.foe.Awakening;
import com.myhunterxh.island.IslandAccess;
import com.myhunterxh.island.IslandFoes;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.NenTier;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.StoryEncounters;
import com.myhunterxh.story.Tutorial;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import java.util.Set;

/**
 * Los enemigos corrientes crecen con quien se enfrenta a ellos, mucho más despacio que él: un nivel por cada cinco, desde
 * que empiezan a salir. El Matón que era nivel 1 es nivel 21 cuando el jugador es 100: cae de un golpe, como debe ser, pero
 * si le dejan pegar todavía se nota. Los que ya empezaron siendo fuertes nunca llegan a caer así. Los que no tenían Nen lo
 * despiertan al llegar a {@code foe_growth.awaken_level}.
 *
 * <p>Los que nacen con Nen y salen sueltos por el mundo crecen el doble de deprisa y son algo más duros ({@code foe_growth.loose}): es la curva que
 * eligió el autor en {@code docs/PROPUESTA-DIFICULTAD.md}. Los de un campamento o un suceso, no: esos ya cuestan lo suyo.</p>
 *
 * <p>Se miden al empezar la pelea y no al aparecer: los de una guarida que se generó hace veinte niveles también cuentan,
 * y quien renace vuelve a encontrarlos como al principio. No crecen los de la historia ni los de un combate de jefe, que
 * tienen su propio balance.</p>
 */
public final class FoeGrowth {

    private static final ResourceLocation ID = MyHunterXH.id("foe_growth");
    /** Con qué nivel de jugador se midió. */
    private static final String MET = "FoeMet";
    private static final String LEVEL = "FoeLevel";
    /** Salió solo por el mundo, y no porque lo pusiera un campamento, un suceso o la historia. */
    private static final String LOOSE = "FoeLoose";
    /** Cómo aparece quien sale suelto. Los huevos y las órdenes cuentan: quien prueba uno así quiere ver el que se encontraría. */
    private static final Set<MobSpawnType> ALONE = Set.of(MobSpawnType.NATURAL, MobSpawnType.CHUNK_GENERATION, MobSpawnType.SPAWN_EGG, MobSpawnType.COMMAND, MobSpawnType.DISPENSER);
    /** Tipos que puede despertar quien no tenía Nen: los que se ven venir. Los de protegerse o frenar solo alargarían la pelea. */
    private static final NenType[] STREET = {NenType.ENHANCER, NenType.TRANSMUTER, NenType.EMITTER};
    /** Solo salen en la historia: siempre pelean con sus números. */
    private static final Set<String> STORY_ONLY = Set.of("forzado", "carmesi_vena", "carmesi_sangrador", "carmesi_corazon", "el_primero");

    private FoeGrowth() {}

    /** Con qué pelea a un nivel: si tiene Nen, y por cuánto se multiplican su vida y su daño de partida. */
    public record Grown(int level, boolean nen, double health, double attack) {}

    /** Cómo crece: niveles por cada uno del jugador, lo que se multiplican su vida y su golpe, y cuánto se le compensa su propio Ten. */
    private record Growth(double perLevel, double health, double attack, double forgives) {}

    // ── Las cuentas ───────────────────────────────────────────────────────────

    /** Nivel que tiene el jugador cuando este enemigo empieza a salir. */
    public static int startLevel(NpcDef def) {
        return def.requiredRank() == null ? 1 : NenProgression.levelFromXp(def.requiredRank().getXpThreshold());
    }

    private static Growth growth(String id, NpcDef def, boolean loose) {
        NenConfig c = NenConfig.COMMON;
        var own = c.foeOwnGrowth.get(id);
        if (own != null) return new Growth(own.get(), 1, 1, c.looseForgives.get()); // sus números ya están pensados para salir sueltos
        if (loose && def.hasNen()) return new Growth(c.looseBornPerLevel.get(), c.looseHealth.get(), c.looseDamage.get(), c.looseForgives.get());
        return new Growth(c.foePerPlayerLevel.get(), 1, 1, 1);
    }

    /** Cuánto ha crecido un enemigo de nivel {@code base} que empieza a crecer cuando el jugador es {@code from}. */
    private static Grown grow(NpcDef def, int base, int from, int playerLevel, Growth at) {
        NenConfig c = NenConfig.COMMON;
        int level = Math.min(100, base + (int) Math.round(at.perLevel * Math.max(0, playerLevel - from)));
        boolean nen = def.hasNen() || level >= c.foeAwakenLevel.get();
        double health = Math.pow(level / (double) base, c.foeHealthGrowth.get())
                * Math.pow(auraRelief(level, nen) / auraRelief(base, def.hasNen()), at.forgives);
        double bite = c.foeDamagePerLevel.get();
        return new Grown(level, nen, at.health * health, at.attack * (1.0 + bite * (level - 1)) / (1.0 + bite * (base - 1)));
    }

    /**
     * Parte de un golpe con aura que le entra, comparada con la de alguien sin Nen. Su vida se ajusta con esto: al subir de
     * tramo el Ten para mucho más de golpe, y sin contarlo pasaría de caer enseguida a no caer nunca. A los sueltos solo se les compensa una parte.
     */
    private static double auraRelief(int level, boolean nen) {
        NenConfig c = NenConfig.COMMON;
        return nen ? c.combatDamageTen.get() * (1.0 - NenTier.fromLevel(level).tenResistance()) / c.combatDamageNoNen.get() : 1.0;
    }

    /** Fuera de Pórpora. */
    private static Grown inTheWorld(String id, NpcDef def, int playerLevel, boolean loose) {
        return grow(def, def.nenLevel(), startLevel(def), playerLevel, growth(id, def, loose));
    }

    /** En Pórpora manda la zona: solo crecen para quien le saca muchos niveles. */
    private static Grown onIsland(String id, NpcDef def, int zone, int playerLevel) {
        int level = NenConfig.COMMON.islandFoeLevel[zone].get();
        return grow(def, level, level + NenConfig.COMMON.foeIslandMargin.get(), playerLevel, growth(id, def, false));
    }

    /** Cómo es hoy para ese jugador un enemigo que no tiene delante: el que le saldría suelto. Los de Pórpora, en la última zona que ha abierto. */
    static Grown preview(String id, NpcDef def, INenCapability player) {
        if (STORY_ONLY.contains(id)) return new Grown(def.nenLevel(), def.hasNen(), 1.0, 1.0);
        if (!IslandFoes.isFoe(id)) return inTheWorld(id, def, player.getHunterLevel(), true);
        int zone = 0;
        for (IslandZone z : IslandZone.sectors()) if (IslandAccess.isOpen(player, z)) zone = z.ordinal();
        Grown g = onIsland(id, def, zone, player.getHunterLevel());
        return new Grown(g.level(), true, g.health() * NenConfig.COMMON.islandFoeHealth[zone].get(),
                g.attack() * NenConfig.COMMON.islandFoeDamage[zone].get());
    }

    // ── En el mundo ───────────────────────────────────────────────────────────

    private static String id(WorldNpcEntity foe) { return foe.kind(); }

    private static boolean onIsland(WorldNpcEntity foe) {
        return IslandFoes.onIsland(foe.level()) && IslandFoes.isFoe(id(foe));
    }

    /** De los corrientes: ni de la historia, ni de una sala, ni un eco, ni el doble de nadie. */
    public static boolean isCommon(WorldNpcEntity foe) { return grows(foe, ModWorldNpcs.npcDef(id(foe))); }
    /** Uno de la calle: empezó sin Nen, y si se le ha despertado no lo domina. */
    public static boolean isStreet(LivingEntity entity) { return entity instanceof WorldNpcEntity foe && !(foe instanceof SceneEntity) && isCommon(foe) && !ModWorldNpcs.npcDef(id(foe)).hasNen(); }

    public static boolean isCommon(String id) { return ModWorldNpcs.npcDef(id) != null && !STORY_ONLY.contains(id); }

    private static boolean grows(WorldNpcEntity foe, NpcDef def) {
        return !foe.isTwin() && def != null && (def.hostile() || def.retaliates()) && !STORY_ONLY.contains(id(foe))
                && foe.echo() == 0 && !StoryEncounters.belongsToStory(foe) && !ArenaGuard.inRoom(foe.level(), foe.getX(), foe.getY(), foe.getZ());
    }

    /** Nivel con el que pelea ahora mismo; 0 si no es de los que crecen. */
    public static int level(LivingEntity entity) {
        if (!(entity instanceof WorldNpcEntity foe)) return 0;
        NpcDef def = ModWorldNpcs.npcDef(id(foe));
        if (def == null || !def.hostile() && !def.retaliates()) return 0;
        if (foe.echo() > 0) return 100;
        int grown = foe.getPersistentData().getInt(LEVEL);
        return grown > 0 ? grown : onIsland(foe) ? NenConfig.COMMON.islandFoeLevel[IslandFoes.homeOf(foe).ordinal()].get() : def.nenLevel();
    }

    /** Lo acaban de poner. Hay que decirlo antes de que se mida con nadie. */
    public static void appeared(WorldNpcEntity foe, MobSpawnType how) { if (ALONE.contains(how) && !IslandFoes.isFoe(id(foe))) foe.getPersistentData().putBoolean(LOOSE, true); }

    public static boolean isLoose(LivingEntity foe) { return foe.getPersistentData().getBoolean(LOOSE); }

    /** Experiencia de más por vencerlo: la de un suelto cunde el doble, porque cuesta más. */
    public static int xp(LivingEntity foe) {
        NenConfig c = NenConfig.COMMON;
        return (int) Math.round(level(foe) * (isLoose(foe) ? c.looseXpPerLevel : c.foeXpPerLevel).get());
    }

    /** Empieza (o está a punto de empezar) una pelea con {@code player}: el enemigo se pone a su altura. */
    public static void meet(WorldNpcEntity foe, Player player) {
        if (foe.level().isClientSide() || !foe.isAlive()) return;
        NpcDef def = ModWorldNpcs.npcDef(id(foe));
        if (!grows(foe, def)) return;
        int with = NenCapabilityProvider.get(player).getHunterLevel();
        var data = foe.getPersistentData();
        if (data.getInt(MET) != with && !(data.contains(MET) && foe.getHealth() < foe.getMaxHealth())) { // a media pelea no cambia
            data.putInt(MET, with);
            apply(foe, def, onIsland(foe) ? onIsland(id(foe), def, IslandFoes.homeOf(foe).ordinal(), with) : inTheWorld(id(foe), def, with, isLoose(foe)));
        }
        if (!def.hasNen() && !(foe.knack() instanceof Awakening) && NenCapabilityProvider.get(foe).isNenUnlocked() && player instanceof ServerPlayer p) {
            Tutorial.once(p, "street_nen", "§a[Gon] §fOjo: ese ha despertado el Nen. Los de la calle también aprenden: no te confíes.");
        }
    }

    private static void apply(WorldNpcEntity foe, NpcDef def, Grown to) {
        foe.getPersistentData().putInt(LEVEL, to.level());
        double left = foe.getHealth() / Math.max(1.0F, foe.getMaxHealth());
        scale(foe, Attributes.MAX_HEALTH, to.health());
        scale(foe, Attributes.ATTACK_DAMAGE, to.attack());
        foe.setHealth((float) (left * foe.getMaxHealth()));

        INenCapability cap = NenCapabilityProvider.get(foe);
        if (to.nen()) {
            if (!cap.isNenUnlocked()) {
                cap.setNenUnlocked(true);
                cap.setNenType(def.hasNen() ? def.nenType() : STREET[Math.floorMod(foe.getUUID().hashCode(), STREET.length)]);
            }
            cap.setHunterXP(NenProgression.xpForLevel(to.level()));
            NenProgression.recalculate(cap);
            cap.setCurrentAura(cap.getMaxAura());
            if (foe.knack() instanceof Awakening && !cap.isNenActivated()) return; // lo enciende él, y a la vista
            cap.setNenActivated(true);
            cap.setActiveTechnique(NenTechnique.TEN);
        } else if (cap.isNenUnlocked()) { // lo había despertado alguien de más nivel
            cap.setNenActivated(false);
            cap.setActiveTechnique(NenTechnique.NONE);
            cap.setNenUnlocked(false);
        }
    }

    private static void scale(LivingEntity foe, Holder<Attribute> attribute, double by) {
        AttributeInstance at = foe.getAttribute(attribute);
        if (at != null) at.addOrReplacePermanentModifier(new AttributeModifier(ID, by - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
    }
}
