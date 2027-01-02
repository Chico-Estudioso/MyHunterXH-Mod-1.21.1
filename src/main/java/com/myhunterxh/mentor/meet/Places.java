package com.myhunterxh.mentor.meet;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.NenMentor;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.StoryPlaces;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.SitePiece;
import com.myhunterxh.worldgen.SiteStructure;
import com.myhunterxh.worldgen.site.CalderaShape;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.Map;

/**
 * Dónde está cada instructor. Los seis primeros, junto al Puesto de Cazadores más cercano mientras no se sepa ningún Hatsu; si no hay ninguno a mano, en otro
 * sitio que tampoco quede lejos. Los demás, en su casa.
 */
final class Places {

    private static final TagKey<Structure> POST = TagKey.create(Registries.STRUCTURE, MyHunterXH.id("hunter_post"));
    /** Cuánto se busca, en trozos del mundo. */
    private static final int REACH = 100;
    /** Del centro de un edificio a donde ya no estorba. */
    private static final int BESIDE = 19;
    /** Lo que mide un trozo del mundo por la mitad: la búsqueda da su esquina. */
    private static final int HALF = 8;

    /** El edificio en el que vive cada uno. Quien no sale aquí no para en ninguno. */
    private static final Map<Teacher, Site> HOMES = Map.ofEntries(Map.entry(Teacher.BISCUIT, Site.DOJO), Map.entry(Teacher.HISOKA, Site.ARENA), Map.entry(Teacher.KORTOPI, Site.THRONE),
            Map.entry(Teacher.SILVA, Site.KUKUROO), Map.entry(Teacher.MOREL, Site.FARO), Map.entry(Teacher.GING, Site.WIND_TOWER),
            Map.entry(Teacher.MACHI, Site.TAILOR), Map.entry(Teacher.KALLUTO, Site.PAPER_SHRINE), Map.entry(Teacher.NOBUNAGA, Site.EMPTY_HALL), Map.entry(Teacher.MELODY, Site.QUIET_GLADE),
            Map.entry(Teacher.KOMONRRA, Site.BATH_HOUSE), Map.entry(Teacher.KUIN_LILA, Site.WINDMILL), Map.entry(Teacher.PORPORONCHO_SHARP, Site.PAINTED_HOUSE));

    /** Y en qué Caldera, los que viven en una: su sitio, en el plano del pueblo. */
    private record Lodging(Calderas.Kind kind, int x, int y, int z) {}
    private static final Map<Teacher, Lodging> LODGINGS = Map.of(Teacher.VIRSICAL, new Lodging(Calderas.Kind.LIT, -21, 1, 19), Teacher.RONOBAN, new Lodging(Calderas.Kind.LIT, -3, 1, 18),
            Teacher.SOSTA, new Lodging(Calderas.Kind.TAKEN, 13, -9, -4), Teacher.INFERNAL, new Lodging(Calderas.Kind.DARK, 12, 1, -6));

    /** Hasta dónde se aparta alguien de su casa paseando. */
    private static final double AROUND = 64;
    /** Quilate: a cuántos bloques se empieza a buscar su pueblo de esta semana. */
    private static final int MOVES = 320;
    private static final int WEEK = 7;

    private Places() {}

    static boolean hasHome(Teacher t) { return HOMES.containsKey(t) || LODGINGS.containsKey(t); }

    /** ¿Está en su casa, y es ahí? */
    static boolean isHome(ServerPlayer p, ServerLevel level, BlockPos near, Teacher t) { return house(p, level, near, t) != null || town(p, level, near, t) != null; }

    /** La Caldera en la que vive, si es esa de ahí, está en pie y no se está probando a unos pasos. */
    static @Nullable Calderas.Spot town(ServerPlayer p, ServerLevel level, BlockPos near, Teacher t) {
        Lodging home = LODGINGS.get(t);
        if (home == null || NenCapabilityProvider.get(p).meet().isClose() || Bounties.isPinned(p.getUUID())) return null;
        Calderas.Spot spot = Calderas.known(level, home.kind);
        return spot != null && spot.from(near.getX(), near.getZ()) <= CalderaShape.REACH && Towns.isStanding(level, spot) ? spot : null;
    }

    private static @Nullable BlockPos lodging(ServerLevel level, Lodging home) {
        Calderas.Spot spot = Calderas.spot(level, home.kind);
        return !Towns.isStanding(level, spot) ? null : spot.at(home.x, home.y, home.z);
    }

    /** Donde está de pie en su casa, según el plano, o null si su casa no es esa de ahí. */
    static @Nullable BlockPos stand(ServerPlayer p, ServerLevel level, BlockPos near, Teacher t) {
        Calderas.Spot town = town(p, level, near, t);
        if (town != null) return town.at(LODGINGS.get(t).x, LODGINGS.get(t).y, LODGINGS.get(t).z);
        SitePiece house = house(p, level, near, t);
        return house == null ? null : house.drawing().people.stream().filter(who -> who.who().equals(t.id)).findFirst().map(who -> house.at(who.x(), who.y(), who.z())).orElse(null);
    }

    /** Quien vive por allí, si se le ve. La búsqueda de un edificio no da la altura: se mira a todas. */
    static @Nullable NenMentor resident(ServerLevel level, BlockPos near, Teacher t) {
        Vec3 from = Vec3.atBottomCenterOf(near);
        return level.getEntitiesOfClass(NenMentor.class, new AABB(near).inflate(AROUND, level.getHeight(), AROUND), m -> m.isResident() && !m.isHidden() && Teacher.of(m) == t).stream()
                .min(Comparator.comparingDouble(m -> m.position().subtract(from).horizontalDistance())).orElse(null);
    }

    /** Hacia dónde apunta la brújula: a su sitio o, si vive en una Caldera y se viene de fuera, al pie del sendero por el que se entra. */
    static BlockPos way(ServerPlayer p, Teacher t, BlockPos at) {
        Calderas.Spot spot = p.level().dimension() == Level.OVERWORLD ? town(p, p.serverLevel(), at, t) : null;
        if (spot == null || spot.from(p.getX(), p.getZ()) <= CalderaShape.VALLEY) return at;
        return spot.at(CalderaShape.MOUTHS[0][0], spot.mouths()[0], CalderaShape.MOUTHS[0][1]);
    }

    /** Cada semana, en un pueblo distinto: el que haya más cerca yendo hacia un lado, que con la semana cambia. */
    private static @Nullable BlockPos village(ServerPlayer p, ServerLevel level, BlockPos from) {
        long week = Bonds.today(p) / WEEK;
        double a = (week * 2.4 + Math.floorMod(level.getSeed(), 360L)) % (Math.PI * 2);
        BlockPos found = level.findNearestMapStructure(StructureTags.VILLAGE, from.offset((int) Math.round(Math.cos(a) * MOVES), 0, (int) Math.round(Math.sin(a) * MOVES)), REACH, false);
        return found == null ? null : found.offset(HALF, 0, HALF);
    }

    /** Su casa, si está ahí al lado y no se está probando a unos pasos. */
    static @Nullable SitePiece house(ServerPlayer p, ServerLevel level, BlockPos near, Teacher t) {
        return !HOMES.containsKey(t) || NenCapabilityProvider.get(p).meet().isClose() || Bounties.isPinned(p.getUUID()) ? null : piece(level, near, HOMES.get(t));
    }

    /** Dónde hay que ir a buscarle, o null si es él quien aparece. */
    static @Nullable BlockPos of(ServerPlayer p, Teacher t, boolean close, boolean first) {
        if (close || Bounties.isPinned(p.getUUID())) return Bounties.somewhere(p, true);
        if (t == Teacher.ILLUMI && !first) return null;
        ServerLevel level = p.server.overworld();
        BlockPos from = p.level() == level ? p.blockPosition() : level.getSharedSpawnPos(), at = null;
        if (t.rank() == MentorRank.PRINCIPIANTE) {
            boolean sede = t == Teacher.KURAPIKA && !first;
            BlockPos found = level.findNearestMapStructure(sede ? StoryPlaces.HEADQUARTERS : POST, from, REACH, false);
            if (found != null && (!first || Math.hypot(found.getX() - from.getX(), found.getZ() - from.getZ()) <= NenConfig.COMMON.meetFar.get())) at = sede ? found.offset(HALF, 0, HALF) : beside(found, t.ordinal());
        } else if (LODGINGS.containsKey(t)) at = lodging(level, LODGINGS.get(t));
        else if (t == Teacher.QUILATE) at = village(p, level, from);
        else if (HOMES.containsKey(t)) {
            BlockPos found = home(level, HOMES.get(t), from);
            if (found != null) at = found.offset(HALF, 0, HALF);
        }
        return at != null ? at : Bounties.somewhere(p, false);
    }

    /** Fuera del edificio y cada uno por un lado, que puede haber más de uno por allí. */
    private static BlockPos beside(BlockPos corner, int which) {
        return corner.offset(HALF, 0, HALF).relative(Direction.from2DDataValue(which), BESIDE);
    }

    private static @Nullable BlockPos home(ServerLevel level, Site site, BlockPos from) {
        if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) return null;
        var structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(ResourceKey.create(Registries.STRUCTURE, MyHunterXH.id(site.id)));
        if (structure.isEmpty()) return null;
        var near = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure.get()), from, REACH, false);
        return near == null ? null : near.getFirst();
    }

    /** Ese edificio, si hay uno ahí al lado y ya está levantado, o null. */
    static @Nullable SitePiece piece(ServerLevel level, BlockPos near, Site what) {
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow((near.getX() >> 4) + x, (near.getZ() >> 4) + z);
            if (chunk == null) continue;
            for (Map.Entry<Structure, StructureStart> e : chunk.getAllStarts().entrySet()) {
                if (!(e.getKey() instanceof SiteStructure s) || s.site() != what || !e.getValue().isValid()) continue;
                if (e.getValue().getPieces().getFirst() instanceof SitePiece piece) return piece;
            }
        }
        return null;
    }
}
