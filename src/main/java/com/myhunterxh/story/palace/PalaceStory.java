package com.myhunterxh.story.palace;

import com.myhunterxh.boss.BossArena;
import com.myhunterxh.boss.Bosses;
import com.myhunterxh.common.registry.ModWorldNpcs;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.continent.Realm;
import com.myhunterxh.dimension.island.IslandSite;
import com.myhunterxh.dimension.island.PalacePlan;
import com.myhunterxh.entity.AbstractNenNpc.Posture;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.expedition.ActFour;
import com.myhunterxh.expedition.ActThree;
import com.myhunterxh.expedition.Districts;
import com.myhunterxh.giant.GiantEntity;
import com.myhunterxh.giant.GiantKind;
import com.myhunterxh.island.IslandFolk;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.innate.InnateState;
import com.myhunterxh.nen.innate.Rebirth;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.network.ExpeditionSyncPacket;
import com.myhunterxh.prestige.Mineral;
import com.myhunterxh.prestige.Offering;
import com.myhunterxh.prestige.PrestigeState;
import com.myhunterxh.nen.system.HunterAttributes;
import com.myhunterxh.nen.system.NenProgression;
import com.myhunterxh.nen.system.RivalSheets;
import com.myhunterxh.network.RebornPacket;
import com.myhunterxh.network.RivalSheetsPacket;
import com.myhunterxh.phone.Bestiary;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;

/**
 * El arco 4: el latido, los que esperan, la puerta, quien duerme delante del trono y el despertar. En cada renacer hay alguien distinto en la misma sala
 * ({@link Host}): la flor en el primero y PilarDeath en el segundo. Y en todos, una voz ({@link Voice}).
 */
public final class PalaceStory {

    /** A cuántos bloques se arrodilla un Guardián. */
    public static final double KNEEL = 11.0;
    /** Dentro de la sala, a cuántos bloques del centro empieza la conversación. */
    private static final int THRONE_REACH = 6;

    /** El papel del Primero cuando está en su escalón. */
    private static final String HOST = "primero";

    /** Quién hay en la sala del trono para alguien, según las veces que haya renacido. */
    enum Host {
        /** Kolumflower, la del primer renacer. Empieza sola en cuanto alguien se acerca. */
        FLOWER(GiantKind.KOLUMFLOWER),
        /** PilarDeath, el del segundo. No se despierta hasta que le dan la ofrenda. */
        PILLAR(GiantKind.PILARDEATH),
        /** El Primero, en su escalón. */
        FIRST(null),
        NOBODY(null);

        final GiantKind kind;

        Host(GiantKind kind) { this.kind = kind; }

        static Host of(INenCapability cap) {
            if (!cap.isNenUnlocked()) return NOBODY;
            if (!cap.innate().isReborn()) return FLOWER;
            if (Recall.mustChoose(cap)) return NOBODY;
            if (ActThree.isAwaited(cap)) return cap.expedition().isOpen() ? FIRST : NOBODY; // las Puertas las abre la voz, con la sala vacía
            return !Offering.isWaiting(cap) ? NOBODY : Offering.isForPillar(cap) ? PILLAR : FIRST;
        }
    }

    private PalaceStory() {}

    static String scene(String line) { return "§8§o(" + line + ")"; }

    private static String voice(String line) { return "§f[" + Speaker.NOBODY + "] " + line; }

    // ── Escena 1: el latido ───────────────────────────────────────────────────

    /** Al caer Meruem. Después de la quinta vez ya no queda nada que buscar en el Palacio. */
    public static void pulse(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (ActThree.isAwaited(cap)) {
            StoryDialogue.play(p, ActThree.pulse(cap), PalaceStory::guide);
            return;
        }
        if (cap.innate().isReborn()) {
            if (!Offering.isWaiting(cap)) return;
            StoryDialogue.play(p, List.of(
                    scene("El latido otra vez. Ahora sabes de quién es."),
                    "§8[Objetivo] §f" + (Host.of(cap) == Host.FIRST ? ActFour.host(cap) + " espera en el §bPalacio§f." : "Te esperan en el §bPalacio§f.")
                            + " Quiere algo que no haya visto: una pieza §e" + PrestigeState.asked(cap).name() + "§f de una especie nueva."), PalaceStory::guide);
            return;
        }
        cap.innate().see(InnateState.SEEN_PULSE);
        NenCapabilityProvider.sync(p);
        StoryDialogue.play(p, List.of(
                scene("El talismán late. No al ritmo de tu corazón: a otro."),
                scene("Tira de ti hacia el centro de la isla. Por primera vez, no te obedece."),
                "§8[Objetivo] §fEl centro de la isla está abierto. Sigue el latido hasta el §bPalacio§f."), PalaceStory::guide);
    }

    private static void guide(ServerPlayer p) {
        IslandSite site = IslandSite.PALACIO;
        Compass.point(p, Porpora.DIM, new BlockPos(site.x, site.floor, site.z), site.key());
        p.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.5F, 0.7F);
    }

    // ── Escenas 2 a 4: de la avenida al trono ─────────────────────────────────

    /** Dos veces por segundo. */
    public static void tick(ServerLevel island) {
        IslandSite site = IslandSite.PALACIO;
        host(island);
        for (ServerPlayer p : List.copyOf(island.players())) {
            double x = p.getX() - site.x, z = p.getZ() - site.z;
            if (Math.abs(x) > 62 || Math.abs(z) > 62 || !p.isAlive() || p.isSpectator()) continue;
            INenCapability cap = NenCapabilityProvider.get(p);
            boolean guards = kneel(island, p);
            InnateState state = cap.innate();
            boolean inHall = Math.abs(x) <= PalacePlan.HALL_HALF && z <= PalacePlan.HALL_SOUTH && z >= PalacePlan.HALL_NORTH
                    && p.getY() >= site.floor + PalacePlan.HALL_FLOOR - 1;
            boolean comes = inHall && Voice.enters(p);
            if (!cap.isNenUnlocked() || StoryDialogue.isPlaying(p) || StoryEncounters.isFighting(p)) continue;
            if (!state.isReborn() && guards) once(p, cap, InnateState.SEEN_GUARDIANS, List.of(
                    scene("Los Guardianes no te atacan. Se apartan y se arrodillan, uno tras otro."),
                    scene("No es por ti. Miran lo que llevas.")));
            if (!inHall || Recall.mustChoose(cap)) continue;
            Host who = Host.of(cap);
            if (!arrive(p, cap, who) && comes) Voice.greet(p, who);
            if (who != Host.FLOWER || z > PalacePlan.ARENA_Z + THRONE_REACH || StoryDialogue.isPlaying(p) || StoryEncounters.recentlyLost(p)) continue;
            GiantEntity flower = asleep(island, GiantKind.KOLUMFLOWER);
            if (flower != null) StoryEncounters.start(p, new FlowerEncounter(p, flower));
        }
    }

    /** Lo que pasa al entrar en la sala por primera vez en cada renacer. True si pasa algo. */
    private static boolean arrive(ServerPlayer p, INenCapability cap, Host who) {
        if (who == Host.FLOWER) return once(p, cap, InnateState.SEEN_DOOR, List.of(
                scene("Usas Gyo por costumbre. No ves un color. No ves nada: solo blanco.")));
        if (ActThree.isAwaited(cap)) {
            ActThree.hall(p, cap);
            return StoryDialogue.isPlaying(p);
        }
        return switch (who) {
            case PILLAR -> once(p, cap, InnateState.SEEN_RETURN, List.of(
                    scene("Donde estaba la flor hay un pilar. Y alguien, de pie contra él, con los brazos cruzados."),
                    voice("Dijiste que me traerías algo que no hubiera visto. Enséñamelo."),
                    "§8[Objetivo] §fToca a quien duerme en el pilar para hacer la §eofrenda§f: una pieza §e" + PrestigeState.asked(cap).name() + "§f o mejor."));
            case FIRST -> once(p, cap, InnateState.SEEN_RETURN, List.of(
                    scene("Está sentado en el mismo escalón. Esta vez levanta la vista antes de que llegues."),
                    "§f[" + ActFour.host(cap) + "] Dijiste que me traerías algo que no hubiera visto. Enséñamelo."));
            default -> once(p, cap, InnateState.SEEN_EMPTY, List.of(scene("La sala está vacía. El escalón todavía está tibio.")));
        };
    }

    /** Pone en la sala a quien espera a la persona más cercana al trono, y recoge a los demás. En mitad de un combate no se toca nada. */
    private static void host(ServerLevel island) {
        List<ServerPlayer> near = island.players().stream().filter(p -> isNear(p, 62) && !p.isSpectator()).toList();
        if (near.isEmpty() || near.stream().anyMatch(StoryEncounters::isFighting)) return;
        Vec3 seat = seat(), floor = sleeper();
        ServerPlayer next = near.stream().filter(p -> Host.of(NenCapabilityProvider.get(p)) != Host.NOBODY).min(Comparator.comparingDouble(p -> p.distanceToSqr(floor))).orElse(null);
        INenCapability cap = next == null ? null : NenCapabilityProvider.get(next);
        Host who = cap == null ? Host.NOBODY : Host.of(cap);
        List<WorldNpcEntity> seated = island.getEntitiesOfClass(WorldNpcEntity.class, AABB.ofSize(seat, 12, 12, 12), n -> IslandFolk.isRole(n, HOST));
        if (who != Host.FIRST) seated.forEach(Entity::discard);
        else if (seated.isEmpty()) sit(island, seat, ActFour.host(cap));
        boolean there = false;
        for (GiantEntity it : island.getEntitiesOfClass(GiantEntity.class, AABB.ofSize(floor, 6, 6, 6), GiantEntity::isRooted)) {
            if (it.kind != who.kind || there) it.discard();
            else {
                there = true;
                it.keep();
            }
        }
        if (who.kind != null && !there) GiantEntity.asleep(island, who.kind, floor, 0);
    }

    private static void sit(ServerLevel island, Vec3 seat, String name) {
        WorldNpcEntity first = ModWorldNpcs.EL_PRIMERO.get().create(island);
        if (first == null) return;
        first.moveTo(seat.x, seat.y, seat.z, 0.0F, 0.0F);
        IslandFolk.settle(first, HOST, "§f" + name, 0);
        first.setPosture(Posture.SIT);
        island.addFreshEntity(first);
    }

    /** Quien duerme delante del trono, o null si no está. */
    private static @Nullable GiantEntity asleep(ServerLevel island, GiantKind kind) {
        return island.getEntitiesOfClass(GiantEntity.class, AABB.ofSize(sleeper(), 6, 6, 6), it -> it.kind == kind && it.isAsleep()).stream().findFirst().orElse(null);
    }

    /** Donde se sienta el Primero: el segundo escalón, no el trono. */
    private static Vec3 seat() {
        IslandSite site = IslandSite.PALACIO;
        return new Vec3(site.x + 0.5, site.floor + PalacePlan.SEAT_Y, site.z + PalacePlan.SEAT_Z + 0.9);
    }

    /** Donde duerme quien sea. */
    private static Vec3 sleeper() {
        IslandSite site = IslandSite.PALACIO;
        return new Vec3(site.x + 0.5, site.floor + PalacePlan.HALL_FLOOR, site.z + PalacePlan.SLEEPER_Z + 0.5);
    }

    private static boolean isNear(ServerPlayer p, double reach) {
        return Math.abs(p.getX() - IslandSite.PALACIO.x) <= reach && Math.abs(p.getZ() - IslandSite.PALACIO.z) <= reach;
    }

    /** Está en la isla, delante de quien le espera, y no hay ningún combate por medio. */
    public static boolean isBeforeHost(ServerPlayer p) {
        if (!Porpora.isInside(p) || StoryEncounters.isFighting(p)) return false;
        Host who = Host.of(NenCapabilityProvider.get(p));
        AABB around = p.getBoundingBox().inflate(8);
        return who.kind != null ? !p.serverLevel().getEntitiesOfClass(GiantEntity.class, around, it -> it.kind == who.kind && it.isAsleep()).isEmpty()
                : !p.serverLevel().getEntitiesOfClass(WorldNpcEntity.class, around, n -> IslandFolk.isRole(n, HOST)).isEmpty();
    }

    /** Toca a quien duerme. Solo PilarDeath lo nota: la primera vez pide la ofrenda y, si ya la tiene, se despierta. */
    public static void touch(ServerPlayer p, GiantEntity it) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (it.kind != GiantKind.PILARDEATH || Host.of(cap) != Host.PILLAR || StoryDialogue.isPlaying(p) || !isBeforeHost(p)) return;
        if (cap.innate().hasSeen(InnateState.OFFERED)) wakePillar(p);
        else Offering.open(p);
    }

    /** Ya ha dado la ofrenda. A PilarDeath hay que ganarle; el Primero hace renacer sin más. */
    public static void offered(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (Host.of(cap) != Host.PILLAR) {
            fall(p, "");
            return;
        }
        cap.innate().see(InnateState.OFFERED);
        NenCapabilityProvider.sync(p);
        wakePillar(p);
    }

    private static void wakePillar(ServerPlayer p) {
        GiantEntity pillar = asleep(p.serverLevel(), GiantKind.PILARDEATH);
        if (pillar != null) StoryEncounters.start(p, new PillarEncounter(p, pillar));
    }

    /** Lo que se puede probar con {@code /hxh palacio}, por las veces que ya se haya renacido. */
    public static final List<String> TRIES = List.of("flor", "pilar", "puertas", "primero");

    /** Lo deja a la entrada de la sala con todo lo que hace falta para renacer, habiendo renacido {@code lives} veces; con 3, es el tercer renacer con los cinco Alientos. */
    public static boolean stage(ServerPlayer p, int lives) {
        if (StoryEncounters.isFighting(p) || BossArena.isInFight(p.getUUID())) return false;
        INenCapability cap = NenCapabilityProvider.get(p);
        InnateState state = cap.innate();
        int times = Math.min(lives, Districts.ACT_THREE);
        state.setRebirths(times);
        state.forget(~0);
        if (times == 0) state.forgetChoices();
        else Recall.settle(cap);
        cap.expedition().beginLap(times);
        if (times == Districts.ACT_THREE) {
            cap.expedition().setLungs(true);
            cap.expedition().setOpen(lives > times);
            if (lives > times) for (Realm realm : Realm.inner()) if (!realm.calamity.isEmpty()) cap.expedition().addBreath(realm);
        }
        Bosses.ordered().forEach(b -> cap.markBossDefeated(b.id()));
        if (!Offering.hasRank(cap)) {
            cap.setHunterXP(Math.max(cap.getHunterXP(), Offering.rank(cap).getXpThreshold()));
            NenProgression.recalculate(cap);
            cap.setHunterRank(Offering.rank(cap));
        }
        NenCapabilityProvider.sync(p);
        ExpeditionSyncPacket.send(p);
        if (!Porpora.enter(p)) return false;
        IslandSite site = IslandSite.PALACIO;
        Landing.to(p, p.serverLevel(), site.x + 0.5, site.floor + PalacePlan.HALL_FLOOR, site.z + PalacePlan.HALL_SOUTH + 6.5, 180, 0);
        return true;
    }

    public static void forget(ServerPlayer p) { Voice.forget(p); }

    public static void forgetAll() { Voice.forgetAll(); }

    private static boolean once(ServerPlayer p, INenCapability cap, int scene, List<String> lines) {
        if (cap.innate().hasSeen(scene)) return false;
        cap.innate().see(scene);
        NenCapabilityProvider.sync(p);
        StoryDialogue.play(p, lines);
        return true;
    }

    /** Los Guardianes se arrodillan ante quien trae el talismán, y se levantan cuando pasa. True si hay alguno cerca. */
    private static boolean kneel(ServerLevel island, ServerPlayer p) {
        boolean any = false;
        for (WorldNpcEntity guard : island.getEntitiesOfClass(WorldNpcEntity.class, p.getBoundingBox().inflate(KNEEL + 6),
                g -> IslandFolk.isRole(g, "guardian"))) {
            boolean down = island.players().stream().anyMatch(q -> !q.isSpectator() && q.distanceTo(guard) < KNEEL
                    && !NenCapabilityProvider.get(q).innate().isReborn());
            guard.setPosture(down ? Posture.KNEEL : Posture.NONE);
            any |= down;
        }
        return any;
    }

    /** La lectura de Gyo, sin que tenga que usarlo: es la primera vez que el hexágono de alguien no cabe. */
    static void read(ServerPlayer p, LivingEntity who) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.setGyoActiveTicks(Math.max(cap.getGyoActiveTicks(), 200));
        Bestiary.discover(p, who);
        NenCapabilityProvider.sync(p);
        PacketDistributor.sendToPlayer(p, new RivalSheetsPacket(who.getId(), List.of(RivalSheets.read(p, who))));
        p.playNotifySound(SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.0F, 0.5F);
    }

    // ── Escenas 6 y 7: cero ───────────────────────────────────────────────────

    /** La flor se cierra, PilarDeath corta el hilo o el Primero acepta lo que se le trae. Se guarda todo antes de enseñar nada. */
    public static void fall(ServerPlayer p, String ownHatsu) {
        INenCapability cap = NenCapabilityProvider.get(p);
        int[] hexagon = HunterAttributes.values(cap);
        int level = cap.getHunterLevel(), hatsus = Births.learned(cap), jenny = cap.getJenny();
        Rebirth.run(p, ownHatsu);
        String kept = cap.innate().dormantHatsu().isEmpty() ? ""
                : cap.getCustomHatsu(cap.innate().dormantHatsu()).name();
        PacketDistributor.sendToPlayer(p, new RebornPacket(hexagon, level, hatsus, jenny, kept, cap.innate().rebirths()));
    }

    // ── El despertar ──────────────────────────────────────────────────────────

    /** Ha elegido el Hatsu que recuerda o el tipo al que se abre, o ha cerrado la pantalla (las dos vacías) para elegir más tarde. */
    public static void chosen(ServerPlayer p, String hatsu, String type) {
        INenCapability cap = NenCapabilityProvider.get(p);
        if (!Recall.mustChoose(cap)) return;
        NenType door = Recall.doors(cap).stream().filter(t -> t.getSerialName().equals(type)).findFirst().orElse(null);
        boolean picked = door != null ? Recall.open(cap, door) : Recall.remember(cap, hatsu);
        boolean first = picked && !cap.innate().hasSeen(InnateState.AWAKENED);
        if (first) cap.innate().see(InnateState.AWAKENED);
        if (picked) NenCapabilityProvider.sync(p);
        wake(p);
        if (!picked) {
            p.sendSystemMessage(Component.translatable("innate.myhunterxh.later"));
            return;
        }
        p.serverLevel().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY(0.5), p.getZ(), 60, 0.4, 0.8, 0.4, 0.08);
        p.playNotifySound(SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.6F, 1.4F);
        p.sendSystemMessage(door != null ? Component.translatable("innate.myhunterxh.recall.opened", Component.translatable(door.getTranslationKey())) : Recall.told(cap, hatsu));
        // Si aún le queda algo por elegir, se le vuelve a abrir. Lo que se dice al despertar espera a que acabe, y se dice una vez por renacer.
        if (Recall.mustChoose(cap)) PacketDistributor.sendToPlayer(p, RebornPacket.CHOOSE);
        if (!first) return;
        Mineral mineral = Mineral.of(cap.innate().rebirths());
        if (mineral != null) {
            p.sendSystemMessage(Component.translatable("prestige.myhunterxh.recognised",
                    Component.translatable(mineral.item().getDescriptionId()).withColor(mineral.color), Component.translatable(mineral.key() + ".where")));
        }
        if (cap.innate().rebirths() > 1) {
            StoryDialogue.play(p, ActThree.awakening(cap));
            return;
        }
        StoryDialogue.play(p, List.of(
                "§6[Netero] §fHola. No nos conocemos, creo. Pero esa mirada sí la he visto antes.",
                "§6[Netero] §fNadie va a acordarse de ti. Es lo más parecido a la libertad que conozco.",
                "§8[Objetivo] §fVuelve a subir: hasta tu antiguo nivel aprendes más deprisa. Netero puede presentarte otra vez a alguien que te enseñe."));
    }

    /** Despierta en su cama (o en el inicio del mundo), si sigue en el Palacio. */
    private static void wake(ServerPlayer p) {
        if (!Porpora.isInside(p)) return;
        DimensionTransition home = p.findRespawnPositionAndUseSpawnBlock(false, DimensionTransition.DO_NOTHING);
        if (home.newLevel().dimension() == Porpora.DIM) Porpora.leave(p);
        else {
            Landing.prepare(p, home.newLevel(), home.pos().x, home.pos().z);
            p.changeDimension(home);
        }
        p.resetFallDistance();
    }
}
