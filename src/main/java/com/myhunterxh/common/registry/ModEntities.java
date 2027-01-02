package com.myhunterxh.common.registry;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.entity.CandidateEntity;
import com.myhunterxh.entity.ExaminerEntity;
import com.myhunterxh.entity.MentorEntity;
import com.myhunterxh.entity.NeteroEntity;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.nen.NenType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Registro de las entidades NPC del mod. */
public final class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MyHunterXH.MOD_ID);

    public static final Supplier<EntityType<ExaminerEntity>> EXAMINER = ENTITIES.register("examiner",
            () -> EntityType.Builder.of(ExaminerEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build(entityKey("examiner")));

    public static final Supplier<EntityType<CandidateEntity>> CANDIDATE = ENTITIES.register("candidate",
            () -> EntityType.Builder.of(CandidateEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(8)
                    .build(entityKey("candidate")));

    public static final Supplier<EntityType<NeteroEntity>> NETERO = ENTITIES.register("netero",
            () -> EntityType.Builder.of(NeteroEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.95F)
                    .clientTrackingRange(10)
                    .build(entityKey("netero")));

    /** Bestia/familiar de Nen conjurada por el jugador (compañero que escala con el dueño). */
    public static final Supplier<EntityType<com.myhunterxh.entity.NenBeastEntity>> NEN_BEAST =
            ENTITIES.register("nen_beast",
                    () -> EntityType.Builder.of(com.myhunterxh.entity.NenBeastEntity::new, MobCategory.CREATURE)
                            .sized(0.6F, 1.95F)
                            .clientTrackingRange(10)
                            .build(entityKey("nen_beast")));

    /** Soldado/clon de humo de Morel: constructo frágil que combate hostiles (modelo propio, color de aura). */
    public static final Supplier<EntityType<com.myhunterxh.entity.SmokeSoldierEntity>> SMOKE_SOLDIER =
            ENTITIES.register("smoke_soldier",
                    () -> EntityType.Builder.of(com.myhunterxh.entity.SmokeSoldierEntity::new, MobCategory.MISC)
                            .sized(0.7F, 2.0F)
                            .clientTrackingRange(10)
                            .updateInterval(2) // como un jugador: si no, al que le copia se le notaría en cómo anda
                            .build(entityKey("smoke_soldier")));

    /** Lo que alguien dibuja, pliega o llama con una flauta: pelea o hace recados por él y se deshace solo. No se guarda. */
    public static final Supplier<EntityType<com.myhunterxh.entity.ConjuredEntity>> CONJURED = ENTITIES.register("conjured",
            () -> EntityType.Builder.<com.myhunterxh.entity.ConjuredEntity>of(com.myhunterxh.entity.ConjuredEntity::new, MobCategory.MISC)
                    .sized(0.9F, 0.9F).noSave().clientTrackingRange(10).updateInterval(2).build(entityKey("conjured")));

    /** El Cristal. No se guarda: lo lleva {@code hatsu/AuraCrystal}. */
    public static final Supplier<EntityType<com.myhunterxh.entity.AuraCrystalEntity>> AURA_CRYSTAL = ENTITIES.register("aura_crystal",
            () -> EntityType.Builder.<com.myhunterxh.entity.AuraCrystalEntity>of(com.myhunterxh.entity.AuraCrystalEntity::new, MobCategory.MISC).sized(2.0F, 2.0F).fireImmune().noSave().clientTrackingRange(10)
                    .updateInterval(Integer.MAX_VALUE).build(entityKey("aura_crystal")));

    /** El cuerpo de una Calamidad. No se guarda ni se toca: lo pone y lo recoge {@code expedition/BreathEncounter}. */
    public static final Supplier<EntityType<com.myhunterxh.entity.CalamityEntity>> CALAMITY = ENTITIES.register("calamity",
            () -> EntityType.Builder.<com.myhunterxh.entity.CalamityEntity>of(com.myhunterxh.entity.CalamityEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).fireImmune().noSave().noSummon()
                    .clientTrackingRange(10).updateInterval(20).build(entityKey("calamity")));

    /** La raíz de Kolumflower. Solo se ve, no se guarda y se recoge sola: la saca {@code giant/KolumflowerFight}. */
    public static final Supplier<EntityType<com.myhunterxh.giant.RootEntity>> KOLUMFLOWER_ROOT = ENTITIES.register(com.myhunterxh.giant.RootEntity.ID,
            () -> EntityType.Builder.<com.myhunterxh.giant.RootEntity>of(com.myhunterxh.giant.RootEntity::new, MobCategory.MISC).sized(0.1F, 0.1F).fireImmune().noSave().noSummon()
                    .clientTrackingRange(10).updateInterval(20).build(entityKey(com.myhunterxh.giant.RootEntity.ID)));

    /** Alguien del clan de un jugador. No se guarda: lo pone {@code company.Townsfolk} cuando hay quien lo vea. */
    public static final Supplier<EntityType<com.myhunterxh.entity.ClanMemberEntity>> CLAN_MEMBER =
            ENTITIES.register("clan_member",
                    () -> EntityType.Builder.<com.myhunterxh.entity.ClanMemberEntity>of(com.myhunterxh.entity.ClanMemberEntity::new, MobCategory.MISC)
                            .sized(0.6F, 1.8F)
                            .eyeHeight(1.62F)
                            .noSave()
                            .clientTrackingRange(8)
                            .build(entityKey("clan_member")));

    /** Proyectil de aura de Nen (bola con estela del color del tipo). Entidad no-viva (sin atributos). */
    public static final Supplier<EntityType<com.myhunterxh.entity.NenProjectile>> NEN_PROJECTILE =
            ENTITIES.register("nen_projectile",
                    () -> EntityType.Builder.<com.myhunterxh.entity.NenProjectile>of(
                                    com.myhunterxh.entity.NenProjectile::new, MobCategory.MISC)
                            .sized(0.4F, 0.4F)
                            .clientTrackingRange(8)
                            .updateInterval(2)
                            .build(entityKey("nen_projectile")));

    /** Cuerpo de una presa de caza: su tamaño depende de lo que fuera. */
    public static final Supplier<EntityType<com.myhunterxh.entity.CarcassEntity>> CARCASS =
            ENTITIES.register("carcass",
                    () -> EntityType.Builder.<com.myhunterxh.entity.CarcassEntity>of(com.myhunterxh.entity.CarcassEntity::new, MobCategory.MISC)
                            .sized(1.0F, 0.7F)
                            .fireImmune()
                            .clientTrackingRange(8)
                            .build(entityKey("carcass")));

    /** Las seis bestias alfa de Pórpora. */
    public static final Map<com.myhunterxh.hunt.alpha.AlphaKind, Supplier<EntityType<com.myhunterxh.hunt.alpha.AlphaEntity>>> ALPHAS = alphas();

    private static Map<com.myhunterxh.hunt.alpha.AlphaKind, Supplier<EntityType<com.myhunterxh.hunt.alpha.AlphaEntity>>> alphas() {
        Map<com.myhunterxh.hunt.alpha.AlphaKind, Supplier<EntityType<com.myhunterxh.hunt.alpha.AlphaEntity>>> out =
                new java.util.EnumMap<>(com.myhunterxh.hunt.alpha.AlphaKind.class);
        for (com.myhunterxh.hunt.alpha.AlphaKind kind : com.myhunterxh.hunt.alpha.AlphaKind.values()) {
            out.put(kind, ENTITIES.register(kind.id, () -> {
                EntityType.Builder<com.myhunterxh.hunt.alpha.AlphaEntity> builder = EntityType.Builder.of(
                        (type, level) -> new com.myhunterxh.hunt.alpha.AlphaEntity(kind, type, level), MobCategory.MONSTER);
                if (kind == com.myhunterxh.hunt.alpha.AlphaKind.ROACH) builder.fireImmune();
                return builder.sized(kind.width, kind.height).clientTrackingRange(10).build(entityKey(kind.id));
            }));
        }
        return out;
    }

    /** Los enemigos enormes. No se guardan: los pone y los recoge su combate. */
    public static final Map<com.myhunterxh.giant.GiantKind, Supplier<EntityType<com.myhunterxh.giant.GiantEntity>>> GIANTS = giants();

    private static Map<com.myhunterxh.giant.GiantKind, Supplier<EntityType<com.myhunterxh.giant.GiantEntity>>> giants() {
        Map<com.myhunterxh.giant.GiantKind, Supplier<EntityType<com.myhunterxh.giant.GiantEntity>>> out = new java.util.EnumMap<>(com.myhunterxh.giant.GiantKind.class);
        for (com.myhunterxh.giant.GiantKind kind : com.myhunterxh.giant.GiantKind.values()) {
            out.put(kind, ENTITIES.register(kind.id, () -> EntityType.Builder.<com.myhunterxh.giant.GiantEntity>of(
                            (type, level) -> new com.myhunterxh.giant.GiantEntity(kind, type, level), MobCategory.MISC)
                    .sized(kind.width, kind.height).fireImmune().noSave().clientTrackingRange(10).build(entityKey(kind.id))));
        }
        return out;
    }

    /** La máquina que vigila la Caldera apagada. No se guarda: la pone y la recoge su pueblo. */
    public static final Supplier<EntityType<com.myhunterxh.caldera.FurnadoomEntity>> FURNADOOM = ENTITIES.register(com.myhunterxh.caldera.FurnadoomEntity.ID,
            () -> EntityType.Builder.<com.myhunterxh.caldera.FurnadoomEntity>of(com.myhunterxh.caldera.FurnadoomEntity::new, MobCategory.MISC)
                    .sized(1.6F, 2.6F).fireImmune().noSave().clientTrackingRange(10).build(entityKey(com.myhunterxh.caldera.FurnadoomEntity.ID)));

    private static String entityKey(String name) { return MyHunterXH.id(name).toString(); }

    // --- Mentores (data-driven) ---

    /** Un instructor: rango, tipo y cara. Qué enseña lo dice su rama ({@link com.myhunterxh.hatsu.umbrella.HatsuUmbrellas}); cuándo, {@link com.myhunterxh.mentor.Teacher}. */
    public record MentorDef(MentorRank rank, NenType type, ResourceLocation texture) {}

    private static final Map<String, MentorDef> MENTOR_DEFS = new HashMap<>();
    private static final Map<String, Supplier<EntityType<MentorEntity>>> MENTOR_BY_NAME = new HashMap<>();
    private static final List<Supplier<EntityType<MentorEntity>>> MENTOR_TYPES = new ArrayList<>();

    private static Supplier<EntityType<MentorEntity>> registerMentor(
            String name, MentorRank rank, NenType type) {
        MENTOR_DEFS.put(name, new MentorDef(rank, type, MyHunterXH.id("textures/entity/" + name + ".png")));
        Supplier<EntityType<MentorEntity>> sup = ENTITIES.register(name,
                () -> EntityType.Builder.of(MentorEntity::new, MobCategory.CREATURE)
                        .sized(0.6F, 1.95F)
                        .clientTrackingRange(10)
                        .build(entityKey(name)));
        MENTOR_TYPES.add(sup);
        MENTOR_BY_NAME.put(name, sup);
        return sup;
    }

    // PRINCIPIANTE (fase 4.2)
    public static final Supplier<EntityType<MentorEntity>> GON = registerMentor(
            "gon", MentorRank.PRINCIPIANTE, NenType.ENHANCER);
    public static final Supplier<EntityType<MentorEntity>> KILLUA = registerMentor(
            "killua", MentorRank.PRINCIPIANTE, NenType.TRANSMUTER);
    public static final Supplier<EntityType<MentorEntity>> LEORIO = registerMentor(
            "leorio", MentorRank.PRINCIPIANTE, NenType.EMITTER);
    public static final Supplier<EntityType<MentorEntity>> KURAPIKA = registerMentor(
            "kurapika", MentorRank.PRINCIPIANTE, NenType.CONJURER);
    public static final Supplier<EntityType<MentorEntity>> ILLUMI = registerMentor(
            "illumi", MentorRank.PRINCIPIANTE, NenType.MANIPULATOR);
    public static final Supplier<EntityType<MentorEntity>> PAIRO = registerMentor(
            "pairo", MentorRank.PRINCIPIANTE, NenType.SPECIALIST);

    // AVANZADO (fase 4.3)
    public static final Supplier<EntityType<MentorEntity>> BISCUIT = registerMentor(
            "biscuit", MentorRank.AVANZADO, NenType.ENHANCER);
    public static final Supplier<EntityType<MentorEntity>> HISOKA = registerMentor(
            "hisoka", MentorRank.AVANZADO, NenType.TRANSMUTER);
    public static final Supplier<EntityType<MentorEntity>> RAZOR = registerMentor(
            "razor", MentorRank.AVANZADO, NenType.EMITTER);
    public static final Supplier<EntityType<MentorEntity>> SHIZUKU = registerMentor(
            "shizuku", MentorRank.AVANZADO, NenType.CONJURER);
    public static final Supplier<EntityType<MentorEntity>> KORTOPI = registerMentor(
            "kortopi", MentorRank.AVANZADO, NenType.CONJURER);
    public static final Supplier<EntityType<MentorEntity>> POUF = registerMentor(
            "pouf", MentorRank.AVANZADO, NenType.MANIPULATOR);

    // MAESTRO (fase 4.4)
    public static final Supplier<EntityType<MentorEntity>> UVOGIN = registerMentor(
            "uvogin", MentorRank.MAESTRO, NenType.ENHANCER);
    public static final Supplier<EntityType<MentorEntity>> SILVA = registerMentor(
            "silva", MentorRank.MAESTRO, NenType.TRANSMUTER);
    public static final Supplier<EntityType<MentorEntity>> MERUEM = registerMentor(
            "meruem", MentorRank.MAESTRO, NenType.EMITTER);
    public static final Supplier<EntityType<MentorEntity>> NEFERPITOU = registerMentor(
            "neferpitou", MentorRank.MAESTRO, NenType.CONJURER);
    public static final Supplier<EntityType<MentorEntity>> MOREL = registerMentor(
            "morel", MentorRank.MAESTRO, NenType.MANIPULATOR);
    public static final Supplier<EntityType<MentorEntity>> GING = registerMentor(
            "ging", MentorRank.MAESTRO, NenType.SPECIALIST);

    // Los doce que llegaron después
    public static final Supplier<EntityType<MentorEntity>> MACHI = registerMentor("machi", MentorRank.AVANZADO, NenType.TRANSMUTER);
    public static final Supplier<EntityType<MentorEntity>> KALLUTO = registerMentor("kalluto", MentorRank.AVANZADO, NenType.MANIPULATOR);
    public static final Supplier<EntityType<MentorEntity>> MELODY = registerMentor("melody", MentorRank.MAESTRO, NenType.MANIPULATOR);
    public static final Supplier<EntityType<MentorEntity>> NOBUNAGA = registerMentor("nobunaga", MentorRank.AVANZADO, NenType.ENHANCER);
    public static final Supplier<EntityType<MentorEntity>> KOMONRRA = registerMentor("komonrra", MentorRank.AVANZADO, NenType.TRANSMUTER);
    public static final Supplier<EntityType<MentorEntity>> KUIN_LILA = registerMentor("kuin_lila", MentorRank.AVANZADO, NenType.ENHANCER);
    public static final Supplier<EntityType<MentorEntity>> PORPORONCHO_SHARP = registerMentor("porporoncho_sharp", MentorRank.AVANZADO, NenType.CONJURER);
    public static final Supplier<EntityType<MentorEntity>> QUILATE = registerMentor("quilate", MentorRank.MAESTRO, NenType.CONJURER);
    public static final Supplier<EntityType<MentorEntity>> VIRSICAL = registerMentor("virsical", MentorRank.AVANZADO, NenType.MANIPULATOR);
    public static final Supplier<EntityType<MentorEntity>> RONOBAN = registerMentor("ronoban", MentorRank.AVANZADO, NenType.MANIPULATOR);
    public static final Supplier<EntityType<MentorEntity>> SOSTA = registerMentor("sosta", MentorRank.AVANZADO, NenType.EMITTER);
    public static final Supplier<EntityType<MentorEntity>> INFERNAL = registerMentor("infernal", MentorRank.MAESTRO, NenType.ENHANCER);

    public static MentorDef mentorDef(String name) {
        return MENTOR_DEFS.get(name);
    }

    public static Supplier<EntityType<MentorEntity>> mentorType(String name) {
        return MENTOR_BY_NAME.get(name);
    }

    // --- Perfil de combate hostil (canon) ---

    /**
     * Multiplicadores de combate que se aplican SOLO cuando el mentor entra en modo hostil
     * (le golpean fuera de un duelo). Reflejan lo letal/destructivo que seria el personaje en
     * la serie. No afectan al sparring ni a los combates del Coliseo (que se escalan aparte).
     *
     * @param hpMult            multiplicador de vida maxima
     * @param dmgMult           multiplicador de dano (melee y Hatsu)
     * @param speedMult         multiplicador de velocidad de movimiento
     * @param knockbackResist   resistencia a empuje (0-1)
     * @param hatsuIntervalMult factor del intervalo entre Hatsus (&lt;1 = lanza mas a menudo)
     */
    public record CombatProfile(double hpMult, double dmgMult, double speedMult,
                                double knockbackResist, double hatsuIntervalMult) {
        public static final CombatProfile DEFAULT = new CombatProfile(1.0, 1.0, 1.0, 0.0, 1.0);
    }

    private static final Map<String, CombatProfile> COMBAT_PROFILES = new HashMap<>();
    static {
        // PRINCIPIANTE
        COMBAT_PROFILES.put("gon",        new CombatProfile(1.4, 1.9, 1.15, 0.3, 0.90)); // fuerza bruta
        COMBAT_PROFILES.put("killua",     new CombatProfile(1.2, 1.8, 1.90, 0.2, 0.55)); // velocidad/rayo
        COMBAT_PROFILES.put("leorio",     new CombatProfile(1.15, 1.2, 1.00, 0.1, 1.10));
        COMBAT_PROFILES.put("kurapika",   new CombatProfile(1.35, 1.7, 1.30, 0.25, 0.90));
        COMBAT_PROFILES.put("illumi",     new CombatProfile(1.2, 1.5, 1.35, 0.2, 0.80)); // agujas precisas
        COMBAT_PROFILES.put("pairo",      new CombatProfile(1.0, 1.0, 1.00, 0.0, 1.10));
        // AVANZADO
        COMBAT_PROFILES.put("biscuit",    new CombatProfile(1.9, 2.3, 1.30, 0.6, 0.90)); // fuerza oculta
        COMBAT_PROFILES.put("hisoka",     new CombatProfile(1.5, 2.1, 1.50, 0.3, 0.80)); // letal y agil
        COMBAT_PROFILES.put("razor",      new CombatProfile(1.6, 1.9, 1.00, 0.3, 0.65)); // bombardeo
        COMBAT_PROFILES.put("shizuku",    new CombatProfile(1.3, 1.4, 1.10, 0.2, 1.00));
        COMBAT_PROFILES.put("kortopi",    new CombatProfile(1.1, 1.1, 1.00, 0.1, 1.10));
        COMBAT_PROFILES.put("pouf",       new CombatProfile(1.4, 1.6, 1.50, 0.2, 0.75)); // movilidad
        // MAESTRO
        COMBAT_PROFILES.put("uvogin",     new CombatProfile(2.7, 3.2, 1.25, 0.95, 1.00)); // tanque devastador
        COMBAT_PROFILES.put("silva",      new CombatProfile(2.0, 2.5, 1.70, 0.5, 0.80));  // asesino veloz
        COMBAT_PROFILES.put("meruem",     new CombatProfile(3.0, 3.2, 1.80, 0.8, 0.55));  // apice absoluto
        COMBAT_PROFILES.put("neferpitou", new CombatProfile(2.3, 2.7, 2.30, 0.4, 0.55));  // ultra rapida
        COMBAT_PROFILES.put("morel",      new CombatProfile(2.2, 2.1, 1.10, 0.6, 0.70));
        COMBAT_PROFILES.put("ging",       new CombatProfile(2.4, 2.7, 1.85, 0.6, 0.70));  // todoterreno top
        // Los doce que llegaron después
        COMBAT_PROFILES.put("machi", new CombatProfile(1.3, 1.5, 1.35, 0.2, 0.85));
        COMBAT_PROFILES.put("kalluto", new CombatProfile(1.1, 1.4, 1.45, 0.1, 0.8));
        COMBAT_PROFILES.put("melody", new CombatProfile(1.2, 1.3, 1.05, 0.1, 0.9));
        COMBAT_PROFILES.put("nobunaga", new CombatProfile(1.5, 2.1, 1.25, 0.3, 1.0));
        COMBAT_PROFILES.put("komonrra", new CombatProfile(1.5, 1.6, 1.15, 0.3, 0.9));
        COMBAT_PROFILES.put("kuin_lila", new CombatProfile(1.7, 2.0, 1.7, 0.3, 0.85));
        COMBAT_PROFILES.put("porporoncho_sharp", new CombatProfile(1.2, 1.3, 1.1, 0.1, 0.9));
        COMBAT_PROFILES.put("quilate", new CombatProfile(1.4, 1.7, 1.5, 0.2, 0.85));
        COMBAT_PROFILES.put("virsical", new CombatProfile(1.5, 1.5, 1.1, 0.4, 0.95));
        COMBAT_PROFILES.put("ronoban", new CombatProfile(1.4, 1.5, 1.05, 0.4, 0.95));
        COMBAT_PROFILES.put("sosta", new CombatProfile(1.2, 1.4, 1.1, 0.1, 0.95));
        COMBAT_PROFILES.put("infernal", new CombatProfile(2.2, 2.4, 1.15, 0.7, 0.9));
    }

    /** Perfil de combate hostil de un mentor (o {@link CombatProfile#DEFAULT} si no tiene). */
    public static CombatProfile combatProfile(String name) {
        return COMBAT_PROFILES.getOrDefault(name, CombatProfile.DEFAULT);
    }

    public static List<Supplier<EntityType<MentorEntity>>> mentorTypes() {
        return MENTOR_TYPES;
    }

    private ModEntities() {}

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
    }
}
