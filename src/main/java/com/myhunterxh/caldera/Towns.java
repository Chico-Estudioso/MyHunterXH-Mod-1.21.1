package com.myhunterxh.caldera;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenShopPacket;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.underworld.UnderworldStory;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.site.CalderaShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Los pueblos de las Calderas: quién hay en ellos, qué dice cada cual y quién sabe ya que existen. Dónde están lo dice {@link Calderas}. */
@EventBusSubscriber(modid = MyHunterXH.MOD_ID)
public final class Towns {

    /** Cada cuánto se mira quién hay cerca, en ticks. */
    private static final int EVERY = 20;
    /** En los datos del jugador que no se pierden al morir ni al renacer: ya le han hablado de La Caldera. */
    private static final String TOLD = "myhunterxh_caldera";
    private static final int GOLD = 0xF0B040;

    private static final Map<Calderas.Kind, Town> TOWNS = new EnumMap<>(Calderas.Kind.class);
    /** Por dónde va cada cual en lo que le cuentan. */
    private static final Map<UUID, Map<Folk, Integer>> HEARD = new HashMap<>();

    private Towns() {}

    static Component tr(String key, Object... args) { return Component.translatable("caldera.myhunterxh." + key, args); }

    // ── La gente ──────────────────────────────────────────────────────────────

    @SubscribeEvent
    public static void onTick(final ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % EVERY != 0) return;
        ServerLevel level = event.getServer().overworld();
        for (Calderas.Kind kind : Calderas.Kind.values()) {
            Town town = TOWNS.get(kind);
            if (town == null) {
                Calderas.Spot spot = kind.site() == null ? null : Calderas.known(level, kind);
                if (spot == null || !isNear(level, spot) || Calderas.standing(level, spot) == null) continue;
                TOWNS.put(kind, town = new Town(spot));
            }
            town.tick(level);
            for (ServerPlayer p : level.players()) if (!isTold(p) && town.spot.from(p.getX(), p.getZ()) <= CalderaShape.VALLEY) tell(p);
        }
    }

    private static boolean isNear(ServerLevel level, Calderas.Spot spot) {
        for (ServerPlayer p : level.players()) if (spot.from(p.getX(), p.getZ()) <= CalderaShape.REACH) return true;
        return false;
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        TOWNS.values().forEach(Town::close);
        TOWNS.clear();
        HEARD.clear();
    }

    // ── Lo que dicen ──────────────────────────────────────────────────────────

    /** Se le habla a alguien del pueblo: o abre la tienda, o cuenta la siguiente de las suyas. */
    public static void talk(ServerPlayer p, WorldNpcEntity who, Folk folk) {
        who.getNavigation().stop();
        who.getLookControl().setLookAt(p, 60, 30);
        if (!folk.vendor.isEmpty()) {
            who.triggerAnim("greet");
            PacketDistributor.sendToPlayer(p, new OpenShopPacket(folk.vendor));
            return;
        }
        if (Speech.isListening(p)) return;
        List<String> all = lines(p, folk);
        int next = HEARD.computeIfAbsent(p.getUUID(), id -> new EnumMap<>(Folk.class)).merge(folk, 1, Integer::sum) - 1;
        who.triggerAnim(next % 2 == 0 ? "talk_right" : "talk_left");
        String face = BuiltInRegistries.ENTITY_TYPE.getKey(who.getType()).getPath();
        Component name = folk.label(), line = Component.literal("§6[").append(name).append("] §f").append(tr(all.get(next % all.size())));
        Speech.remark(p, new Speaker(name.getString(), GOLD, face, Speaker.Kind.PERSON, false), line);
    }

    /** Lo que tiene que contarle, por orden. Lo primero, lo que solo le dice a quien es como es o ha hecho lo que ha hecho. */
    static List<String> lines(ServerPlayer p, Folk folk) {
        List<String> out = new ArrayList<>();
        INenCapability cap = NenCapabilityProvider.get(p);
        // El sello de la fábrica es una de las pistas de un autómata sobre su origen.
        if (folk == Folk.PRESS && Races.of(p) == Race.AUTOMATA) out.add("press.seal");
        for (int i = 1; i <= folk.lines; i++) out.add(folk.id() + "." + i);
        if (folk == Folk.MAKER && UnderworldStory.knowsWorkshopFormula(cap)) out.add("maker.workshop");
        return out;
    }

    // ── Quién sabe que existe ─────────────────────────────────────────────────

    private static CompoundTag kept(ServerPlayer p) { return p.getPersistentData().getCompound(ServerPlayer.PERSISTED_NBT_TAG); }

    public static boolean isTold(ServerPlayer p) { return kept(p).getBoolean(TOLD); }

    /** Desde ahora el GPS del Teléfono sabe buscarla. */
    public static void tell(ServerPlayer p) {
        if (isTold(p)) return;
        CompoundTag kept = kept(p);
        kept.putBoolean(TOLD, true);
        p.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, kept);
        p.sendSystemMessage(tr("told"));
    }

    /** Un periodista la ha visto desde lejos. True si acaba de contárselo. */
    public static boolean rumor(ServerPlayer p, WorldNpcEntity who) {
        if (isTold(p) || Speech.isListening(p)) return false;
        Component name = who.getType().getDescription();
        Speech.remark(p, new Speaker(name.getString(), GOLD, "periodista", Speaker.Kind.PERSON, false), Component.literal("§6[").append(name).append("] §f").append(tr("rumor")));
        tell(p);
        return true;
    }

    /** El pie del sendero de la más cercana de las que hay en pie, o null: en una partida de antes, ese terreno podía estar ya hecho. */
    public static @Nullable BlockPos nearest(ServerLevel level, BlockPos from) {
        BlockPos best = null;
        for (Calderas.Kind kind : Calderas.Kind.values()) {
            if (kind.site() == null) continue;
            Calderas.Spot spot = Calderas.spot(level, kind);
            if (Calderas.standing(level, spot) == null) continue;
            BlockPos foot = spot.at(CalderaShape.MOUTHS[0][0], spot.mouths()[0], CalderaShape.MOUTHS[0][1]);
            if (best == null || foot.distSqr(from) < best.distSqr(from)) best = foot;
        }
        return best;
    }
}
