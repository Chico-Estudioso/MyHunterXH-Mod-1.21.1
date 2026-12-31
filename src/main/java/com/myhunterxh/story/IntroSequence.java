package com.myhunterxh.story;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModEntities;
import com.myhunterxh.exam.HunterExam;
import com.myhunterxh.items.ExamSheetItem;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * Cinemática de introducción (Fase 10.1): si el jugador elige "Seguir la historia" tras la
 * creación de personaje, se construye una sala sellada a su alrededor con Gon y Netero
 * (estáticos) y se reproduce una secuencia de diálogos con pausas. Al terminar, la sala se
 * restaura (no atrapa al jugador) y Gon indica la dirección hacia el Puesto del Examinador.
 *
 * <p>Todo es servidor y transitorio (mapa en memoria por jugador). La rotura de bloques dentro
 * de la sala se cancela en {@link StoryEvents}.</p>
 */
public final class IntroSequence {

    private IntroSequence() {}

    private static final int START_DELAY = 40;   // ~2s antes de la 1ª línea
    private static final int HALF = 4;           // semianchura de la sala (interior 7x7)
    private static final int CEIL = 5;           // altura del techo sobre el suelo del jugador

    /** Tag de estructura para localizar el Puesto del Examinador al terminar la intro. */
    public static final TagKey<Structure> EXAM_POST_TAG =
            TagKey.create(Registries.STRUCTURE, MyHunterXH.id("exam_post"));
    /** Cómo se llama el rumbo hacia él en la brújula. */
    public static final String EXAMINER = "entity.myhunterxh.examiner";

    private static final Map<UUID, Session> ACTIVE = new HashMap<>();

    private static final class Session {
        ServerLevel level;
        BlockPos origin;
        BlockKeeper room;
        UUID gon, netero;
        String[] lines;
        int index = -1;
        int timer = START_DELAY;
    }

    public static boolean isActive(UUID id) {
        return ACTIVE.containsKey(id);
    }

    // ── Inicio ───────────────────────────────────────────────────────────────

    public static void begin(ServerPlayer player) {
        if (ACTIVE.containsKey(player.getUUID())) return;
        if (!(player.level() instanceof ServerLevel level)) return;
        // Solo una vez: rehacer el perfil no repite la presentación.
        if (NenCapabilityProvider.get(player).getStoryStage() >= 1) return;

        Session s = new Session();
        s.level = level;
        s.room = new BlockKeeper(level);
        s.origin = player.blockPosition();
        buildRoom(s);
        spawnActors(s, player);
        buildDialogue(s, player);
        ACTIVE.put(player.getUUID(), s);

        Speech.tell(player, "§8« Una sala silenciosa se materializa a tu alrededor. »");
    }

    private static void buildRoom(Session s) {
        BlockPos o = s.origin;
        BlockState wall = Blocks.STONE_BRICKS.defaultBlockState();
        BlockState floor = Blocks.POLISHED_ANDESITE.defaultBlockState();
        BlockState light = Blocks.SEA_LANTERN.defaultBlockState();

        for (int x = -HALF; x <= HALF; x++) {
            for (int y = -1; y <= CEIL; y++) {
                for (int z = -HALF; z <= HALF; z++) {
                    BlockPos p = o.offset(x, y, z).immutable();
                    boolean shell = (x == -HALF || x == HALF || z == -HALF || z == HALF || y == -1 || y == CEIL);
                    s.room.set(p, shell ? (y == -1 ? floor : wall) : Blocks.AIR.defaultBlockState());
                }
            }
        }
        // Iluminación del techo .
        s.room.set(o.offset(0, CEIL, 0), light);
        s.room.set(o.offset(HALF - 1, CEIL, HALF - 1), light);
        s.room.set(o.offset(-(HALF - 1), CEIL, -(HALF - 1)), light);
    }

    private static void spawnActors(Session s, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        if (flat.lengthSqr() < 1.0E-4) flat = new Vec3(0, 0, 1);
        flat = flat.normalize();
        Vec3 perp = new Vec3(-flat.z, 0, flat.x);
        Vec3 base = Vec3.atBottomCenterOf(s.origin).add(flat.scale(2.5));

        s.gon = spawnActor(s.level, ModEntities.GON.get().spawn(s.level,
                BlockPos.containing(base.add(perp.scale(-1.0))), MobSpawnType.EVENT),
                base.add(perp.scale(-1.0)), player, "§aGon");
        s.netero = spawnActor(s.level, ModEntities.NETERO.get().spawn(s.level,
                BlockPos.containing(base.add(perp.scale(1.0))), MobSpawnType.EVENT),
                base.add(perp.scale(1.0)), player, "§6Isaac Netero");
    }

    private static UUID spawnActor(ServerLevel level, Mob actor, Vec3 pos, ServerPlayer player, String name) {
        if (actor == null) return null;
        actor.setPos(pos.x, pos.y, pos.z);
        actor.setNoAi(true);
        actor.setPersistenceRequired();
        actor.setInvulnerable(true);
        actor.setSilent(true);
        actor.setNoGravity(true);
        actor.setCustomName(Component.literal(name));
        actor.setCustomNameVisible(true);
        float yaw = (float) (Mth.atan2(player.getZ() - pos.z, player.getX() - pos.x) * (180.0 / Math.PI)) - 90.0F;
        actor.setYRot(yaw);
        actor.setYHeadRot(yaw);
        return actor.getUUID();
    }

    private static void buildDialogue(Session s, ServerPlayer player) {
        String name = player.getGameProfile().getName();
        s.lines = new String[] {
                "§a[Gon] §fNetero-san, es de quien te hablé. Hay algo distinto en su aura.",
                "§6[Netero] §fMmm... ¿Y si acaba en un camino oscuro? La Brigada Fantasma también busca gente así.",
                "§a[Gon] §fElija el camino que elija, me fío de su juicio.",
                "§6[Netero] §fEntonces que demuestre de lo que es capaz. El Examen no espera a nadie. §e" + name
                        + "§f, busca a quien te examine."
        };
    }

    // ── Tick (desde StoryEvents) ─────────────────────────────────────────────

    public static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) return;
        Iterator<Map.Entry<UUID, Session>> it = ACTIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Session> e = it.next();
            Session s = e.getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(e.getKey());
            if (player == null) { // no debería: de quien se va se encarga leave
                cleanup(s);
                it.remove();
                continue;
            }
            if (--s.timer > 0) continue;
            s.index++;
            if (s.index < s.lines.length) {
                s.timer = Speech.tell(player, s.lines[s.index]);
            } else {
                finish(player, s);
                it.remove();
            }
        }
    }

    /** Quien escucha ya ha leído la frase. */
    static void hurry(ServerPlayer p) {
        Session s = ACTIVE.get(p.getUUID());
        if (s != null) s.timer = Math.min(s.timer, 1);
    }

    private static void finish(ServerPlayer player, Session s) {
        settle(player, s);
        NenCapabilityProvider.sync(player);
        BlockPos target = examPostPos(s.level, s.origin);
        if (target == null) {
            Speech.tell(player, StoryGuide.NEXT + "Gon te ha indicado que busques a un Examinador. Explora para hallar su puesto.");
            ExamSheetItem.grant(player);
            return;
        }
        Compass.point(player, target, EXAMINER);
        Speech.tell(player, StoryGuide.NEXT + "Gon te ha indicado la dirección. El Examen Hunter te espera al §e" + direction(s.origin, target) + "§f. Sigue la brújula.");
        ExamSheetItem.grant(player);
    }

    /** Deja la sala como estaba y da la presentación por vista. */
    private static void settle(ServerPlayer player, Session s) {
        cleanup(s);
        INenCapability cap = NenCapabilityProvider.get(player);
        if (cap.getStoryStage() < 1) cap.setStoryStage(1);
    }

    /** Se va a mitad: al volver ya no está la sala, pero sigue la historia y {@link #remind} le dice adónde ir. */
    static void leave(ServerPlayer player) {
        Session s = ACTIVE.remove(player.getUUID());
        if (s != null) settle(player, s);
    }

    /** Al entrar sin rumbo: quien sigue la historia y no ha pasado el Examen tiene que saber siempre dónde está el Examinador. */
    static void remind(ServerPlayer player) {
        INenCapability cap = NenCapabilityProvider.get(player);
        if (cap.getStoryStage() < 1 || cap.isNenUnlocked() || cap.isExamCompleted() || HunterExam.get().isInExam(player.getUUID())) return;
        ServerLevel level = player.serverLevel();
        if (level.dimension() != Level.OVERWORLD) return;
        BlockPos target = examPostPos(level, player.blockPosition());
        if (target == null) return;
        Compass.point(player, target, EXAMINER);
        String line = StoryGuide.NEXT + "El Examen Hunter te espera al §e" + direction(player.blockPosition(), target) + "§f. Sigue la brújula.";
        Speech.remark(player, Speaker.of(line), Component.literal(line));
    }

    private static String direction(BlockPos from, BlockPos target) {
        int dx = target.getX() - from.getX();
        int dz = target.getZ() - from.getZ();
        if (Math.abs(dx) >= Math.abs(dz)) return dx >= 0 ? "Este" : "Oeste";
        return dz >= 0 ? "Sur" : "Norte";
    }

    /** El Puesto del Examinador más cercano, o null si no hay ninguno al alcance. */
    public static BlockPos examPostPos(ServerLevel level, BlockPos from) {
        BlockPos corner = level.findNearestMapStructure(EXAM_POST_TAG, from, NenConfig.COMMON.gpsSearchRadiusChunks.get(), false);
        return corner == null ? null : corner.offset(8, 0, 8); // la búsqueda da la esquina del chunk y se construye en el centro
    }

    /** El servidor se apaga: la sala no puede quedarse en el mundo. */
    static void endAll() {
        for (Map.Entry<UUID, Session> e : ACTIVE.entrySet()) {
            ServerPlayer player = e.getValue().level.getServer().getPlayerList().getPlayer(e.getKey());
            if (player == null) cleanup(e.getValue());
            else settle(player, e.getValue());
        }
        ACTIVE.clear();
    }

    /** Restaura los bloques originales de la sala y descarta a los actores. */
    private static void cleanup(Session s) {
        s.room.restore();
        discard(s.level, s.gon);
        discard(s.level, s.netero);
    }

    private static void discard(ServerLevel level, UUID id) {
        if (id == null) return;
        Entity e = level.getEntity(id);
        if (e != null) e.discard();
    }
}
