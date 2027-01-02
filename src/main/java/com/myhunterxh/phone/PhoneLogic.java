package com.myhunterxh.phone;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.coliseum.ColiseumTravel;
import com.myhunterxh.caldera.Towns;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dossier.Dossiers;
import com.myhunterxh.heist.Heists;
import com.myhunterxh.lost.Lost;
import com.myhunterxh.happening.Happenings;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.system.HeavensArena;
import com.myhunterxh.party.Parties;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.story.IntroSequence;
import com.myhunterxh.story.underworld.UnderworldStory;
import com.myhunterxh.tomb.Tombs;
import com.myhunterxh.village.tale.Tales;
import com.myhunterxh.worldgen.Calderas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Lo que hace el servidor con cada botón del Teléfono: llamadas, visitas ({@link Visits}), GPS y el Coliseo ({@link ColiseumTravel}). */
public final class PhoneLogic {

    private PhoneLogic() {}

    private static final Map<String, TagKey<Structure>> PLACES = Map.of(
            "village", StructureTags.VILLAGE,
            "examiner", IntroSequence.EXAM_POST_TAG,
            "post", TagKey.create(Registries.STRUCTURE, MyHunterXH.id("hunter_post")),
            "mafia", TagKey.create(Registries.STRUCTURE, MyHunterXH.id("mafia")),
            "special", TagKey.create(Registries.STRUCTURE, MyHunterXH.id("special")),
            "grounds", TagKey.create(Registries.STRUCTURE, MyHunterXH.id("grounds")));

    /** Cuándo puede volver a buscar cada uno. */
    private static final Map<UUID, Long> NEXT_SEARCH = new HashMap<>();

    public static void handle(ServerPlayer sp, String action) {
        String[] parts = action.split(":", 2);
        if (parts.length < 2) return;
        switch (parts[0]) {
            case "call" -> {
                switch (parts[1]) {
                    case "gon" -> GonStory.call(sp);
                    case "netero" -> NeteroStory.call(sp);
                    case "corredor" -> UnderworldStory.call(sp);
                    case "sorede" -> UnderworldStory.callSorede(sp);
                    default -> { }
                }
            }
            case "visit" -> {
                Teacher t = Teacher.byId(parts[1]);
                if (t != null) Visits.call(sp, t);
            }
            case "gps" -> locate(sp, parts[1]);
            case "follow" -> follow(sp, parts[1]);
            case "bounty" -> Bounties.handle(sp, parts[1]);
            case "plot" -> Plots.handle(sp, parts[1]);
            case "dossier" -> Dossiers.handle(sp, parts[1]);
            case "lost" -> Lost.handle(sp, parts[1]);
            case "heist" -> Heists.handle(sp, parts[1]);
            case "tomb" -> Tombs.handle(sp, parts[1]);
            case "clinic" -> Clinic.handle(sp, parts[1]);
            case "origin" -> Tales.handle(sp, parts[1]);
            case "meet" -> com.myhunterxh.mentor.meet.Meetings.handle(sp, parts[1]);
            case "note" -> com.myhunterxh.mentor.post.Post.read(sp, parts[1]);
            case "favor" -> com.myhunterxh.mentor.post.Post.point(sp, parts[1]);
            case "party" -> Parties.handle(sp, parts[1]);
            case "coliseum" -> {
                if (parts[1].equals("fight")) HeavensArena.requestBout(sp);
                else ColiseumTravel.handle(sp, parts[1]);
            }
            default -> { }
        }
    }

    /** Qué misión se lleva en pantalla. Con cualquier otra cosa, la de la historia. */
    private static void follow(ServerPlayer sp, String mission) {
        MissionLog.Kind kind = MissionLog.Kind.byId(mission);
        NenCapabilityProvider.get(sp).setFollowed(kind != null && kind.canFollow() ? mission : "");
        NenCapabilityProvider.sync(sp);
    }

    private static Component gps(String key, Object... args) { return Component.translatable("phone.myhunterxh.gps." + key, args); }

    private static void locate(ServerPlayer sp, String key) {
        switch (key) {
            case "off" -> Compass.forget(sp);
            case "here" -> Compass.reached(sp);
            case "happening" -> Happenings.guide(sp); // ya se sabe dónde está
            default -> search(sp, key);
        }
    }

    private static void search(ServerPlayer sp, String key) {
        ServerLevel level = sp.serverLevel();
        boolean examiner = key.equals("examiner");
        String name = examiner ? IntroSequence.EXAMINER : "screen.myhunterxh.phone.gps." + key;
        BlockPos target;
        if (key.equals("home")) {
            // La cama no espera ni cuesta nada: no hay que buscarla.
            BlockPos bed = sp.getRespawnPosition();
            if (level.dimension() != (bed == null ? net.minecraft.world.level.Level.OVERWORLD : sp.getRespawnDimension())) {
                sp.sendSystemMessage(gps("no_signal"));
                return;
            }
            target = bed != null ? bed : level.getSharedSpawnPos();
        } else {
            TagKey<Structure> tag = PLACES.get(key);
            boolean caldera = key.equals("caldera") && Towns.isTold(sp), watch = key.equals("furnadoom") && Towns.isWatched(sp);
            if (tag == null && !caldera && !watch) return;
            if (!Visits.hasSignal(level)) {
                sp.sendSystemMessage(gps("no_signal"));
                return;
            }
            long now = System.currentTimeMillis(), wait = NEXT_SEARCH.getOrDefault(sp.getUUID(), 0L) - now;
            if (wait > 0) {
                sp.sendSystemMessage(gps("wait", wait / 1000 + 1));
                return;
            }
            NEXT_SEARCH.put(sp.getUUID(), now + (long) (NenConfig.COMMON.gpsWaitSeconds.get() * 1000L * com.myhunterxh.profession.Professions.gps(NenCapabilityProvider.get(sp))));
            // Una Caldera está más lejos de lo que alcanza una búsqueda, pero ya se sabe dónde.
            target = examiner ? IntroSequence.examPostPos(level, sp.blockPosition()) : caldera || watch ? level.dimension() != Level.OVERWORLD ? null : watch ? Towns.foot(sp, Calderas.Kind.DARK) : Towns.next(sp)
                    : level.findNearestMapStructure(tag, sp.blockPosition(), NenConfig.COMMON.gpsSearchRadiusChunks.get(), false);
            if (target == null) {
                sp.sendSystemMessage(gps(caldera ? "none.caldera" : "none", Component.translatable(name)));
                return;
            }
        }
        Compass.point(sp, target, name);
        sp.sendSystemMessage(gps("found", Component.translatable(name), target.getX(), target.getZ()));
    }
}
