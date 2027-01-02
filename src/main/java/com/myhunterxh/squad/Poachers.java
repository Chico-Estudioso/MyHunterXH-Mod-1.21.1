package com.myhunterxh.squad;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.expedition.Expedition;
import com.myhunterxh.hunt.HuntState;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.HuntSyncPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Los cazadores furtivos: quiénes son, qué caras lleva cada papel y quién sale en cada puesto. Un tipo por papel; la cara la elige cada uno entre las de su rango y solo cambia cómo se le ve y
 * cómo se le llama. Lo que hace cada cual está en {@code foe/Poacher} y los suyos.
 */
public final class Poachers {

    /** Una cara: su skin y, si no se le llama como a los demás de su papel, cómo. */
    public record Face(String skin, String name) {
        public ResourceLocation texture() { return MyHunterXH.id("textures/entity/cartel_" + skin + ".png"); }
    }

    private static final String LEADER = "furtivo_mando";
    /** En las de quien manda: los tres capitanes, los dos lugartenientes y la jefa. */
    private static final int SECOND = 3, BOSS = 5;
    /** A cuántos bloques se cuenta que alguien ha estado en la pelea. */
    private static final double SEES = 64;

    private static final Map<String, List<Face>> FACES = new LinkedHashMap<>();

    static {
        add("furtivo_novato", "novata_correo.f", "novato_muelle", "novato_ojeador", "novata_guia.f", "novato_pugil");
        add("furtivo_trampero", "veterana_vigia.f", "veterana_cobradora.f", "veterano_escolta");
        add("furtivo_rastreador", "veterano_rastreador", "veterano_sabueso");
        add("furtivo_tirador", "elite_tiradora");
        add("furtivo_medico", "elite_medico");
        add("furtivo_duelista", "elite_duelista", "elite_sombra");
        add(LEADER, "capitan_puerto.captain", "capitana_rutas.captain.f", "capitan_cantera.captain", "lugarteniente_cobros.lieutenant", "lugarteniente_caza.lieutenant", "jefa.boss");
    }

    private static void add(String id, String... faces) {
        FACES.put(id, List.of(faces).stream().map(f -> {
            int dot = f.indexOf('.');
            return dot < 0 ? new Face(f, "") : new Face(f.substring(0, dot), f.substring(dot));
        }).toList());
    }

    private Poachers() {}

    // ── Quiénes son ───────────────────────────────────────────────────────────

    public static Set<String> kinds() { return FACES.keySet(); }
    public static boolean isOne(Entity e) { return e instanceof WorldNpcEntity npc && FACES.containsKey(npc.kind()); }
    /** Las caras de ese papel; vacío si no es de los suyos. */
    public static List<Face> faces(String kind) { return FACES.getOrDefault(kind, List.of()); }

    public static @Nullable Face face(String kind, int which) {
        List<Face> all = faces(kind);
        return all.isEmpty() ? null : all.get(Math.floorMod(which, all.size()));
    }

    /** Cómo se le llama, o null si como a todos los de su tipo. */
    public static @Nullable Component name(String kind, int which) {
        Face face = face(kind, which);
        return face == null || face.name.isEmpty() ? null : Component.translatable("entity." + MyHunterXH.MOD_ID + "." + kind + face.name);
    }

    /** La cara con la que aparece. La jefa no sale por su cuenta. */
    public static int roll(String kind, RandomSource random) {
        int many = faces(kind).size();
        return many == 0 ? 0 : random.nextInt(kind.equals(LEADER) ? BOSS : many);
    }

    public static boolean isBoss(WorldNpcEntity e) { return e.kind().equals(LEADER) && e.face() == BOSS; }

    /** Ha caído la jefa: quien estaba allí descubre para quién cazaban. La primera vez se dice; desde entonces, su misión lleva ese nombre. */
    public static void unmask(WorldNpcEntity boss) {
        if (!(boss.level() instanceof ServerLevel level)) return;
        for (ServerPlayer p : level.players()) {
            HuntState hunt = NenCapabilityProvider.get(p).hunt();
            if (p.isSpectator() || p.distanceTo(boss) > SEES || hunt.knowsAmber()) continue;
            hunt.learnAmber();
            HuntSyncPacket.send(p);
            Expedition.title(p, Band.tr("amber").withColor(0xFFB52E), Band.tr("amber.tag"));
            p.sendSystemMessage(Band.tr("amber.text"));
        }
    }

    /** Quién manda depende de hasta dónde ha llegado quien llega: capitanes, luego lugartenientes y, donde ella esté, la jefa. */
    static void promote(WorldNpcEntity e, Player near, boolean boss) {
        if (!e.kind().equals(LEADER)) return;
        NenConfig c = NenConfig.COMMON;
        int level = NenCapabilityProvider.get(near).getHunterLevel();
        e.setFace(boss ? BOSS : level >= c.poachSecondLevel.get() ? SECOND + e.getRandom().nextInt(BOSS - SECOND) : e.getRandom().nextInt(SECOND));
    }

    // ── Quién sale en cada puesto ─────────────────────────────────────────────

    /** {@code tier}: 1 con la licencia recién sacada, 4 desde las tres estrellas ({@code Happenings.tier}). */
    static EntityType<WorldNpcEntity> pick(String role, int tier, RandomSource random) {
        if (role.equals("lead") && tier >= 4) return ModWorldNpcs.FURTIVO_MANDO.get();
        if (role.equals("watch") && tier >= 3) return ModWorldNpcs.FURTIVO_TIRADOR.get();
        if (role.equals("fire") && tier >= 3 && random.nextBoolean()) return ModWorldNpcs.FURTIVO_MEDICO.get(); // al fuego, con los demás
        boolean strong = role.equals("lead") || role.equals("post") && random.nextInt(2) == 0;
        return one(random, switch (strong ? tier : tier - 1) {
            case 0, 1 -> List.of(ModWorldNpcs.FURTIVO_NOVATO);
            case 2 -> role.equals("lead") ? List.of(ModWorldNpcs.FURTIVO_TRAMPERO)
                    : List.of(ModWorldNpcs.FURTIVO_NOVATO, ModWorldNpcs.FURTIVO_TRAMPERO, ModWorldNpcs.FURTIVO_RASTREADOR);
            default -> role.equals("lead") ? List.of(ModWorldNpcs.FURTIVO_DUELISTA)
                    : List.of(ModWorldNpcs.FURTIVO_TRAMPERO, ModWorldNpcs.FURTIVO_RASTREADOR, ModWorldNpcs.FURTIVO_TIRADOR, ModWorldNpcs.FURTIVO_DUELISTA);
        });
    }

    private static EntityType<WorldNpcEntity> one(RandomSource random, List<Supplier<EntityType<WorldNpcEntity>>> of) { return of.get(random.nextInt(of.size())).get(); }
}
