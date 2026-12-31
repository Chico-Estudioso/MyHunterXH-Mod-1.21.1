package com.myhunterxh.caldera;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.dimension.Landing;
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
import net.minecraft.world.phys.Vec3;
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
    /** En el plano, la plaza de delante de la fábrica, junto a la vía. */
    private static final BlockPos SQUARE = new BlockPos(3, 1, 24);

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

    /** ¿Es el valle de una con gente, o su túnel? Ahí no salen monstruos ni matones. */
    public static boolean isHomely(BlockPos pos) {
        for (Town town : TOWNS.values()) if (town.spot.isInside(pos)) return true;
        return false;
    }

    /** Desde donde ya pueden salir monstruos dentro: antes de que se vea a nadie. */
    private static boolean isNear(ServerLevel level, Calderas.Spot spot) {
        for (ServerPlayer p : level.players()) if (spot.from(p.getX(), p.getZ()) <= CalderaShape.REACH + 128) return true;
        return false;
    }

    @SubscribeEvent
    public static void onStopping(final ServerStoppingEvent event) {
        TOWNS.values().forEach(Town::close);
        TOWNS.clear();
        HEARD.clear();
    }

    /** Pone a uno donde se diga, igual que en su pueblo. */
    public static WorldNpcEntity place(ServerLevel level, Folk folk, BlockPos at, float yaw) { return Town.place(level, folk, at, yaw); }

    /** Los que hay ahora mismo en ese pueblo y los que tendría que haber. */
    public static int[] headcount(Calderas.Kind kind) {
        Town town = TOWNS.get(kind);
        return town == null ? new int[2] : town.headcount();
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
    public static List<String> lines(ServerPlayer p, Folk folk) {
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

    /** Se entera de que existe, y se le dice. */
    public static void tell(ServerPlayer p) { if (learn(p)) p.sendSystemMessage(tr("told")); }

    /** Desde ahora el GPS del Teléfono sabe buscarla. True si no lo sabía. */
    public static boolean learn(ServerPlayer p) {
        if (isTold(p)) return false;
        CompoundTag kept = kept(p);
        kept.putBoolean(TOLD, true);
        p.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, kept);
        return true;
    }

    /** Un periodista la ha visto desde lejos. True si acaba de contárselo. */
    public static boolean rumor(ServerPlayer p, WorldNpcEntity who) {
        if (isTold(p) || Speech.isListening(p)) return false;
        Component name = who.getType().getDescription();
        Speech.remark(p, new Speaker(name.getString(), GOLD, "periodista", Speaker.Kind.PERSON, false), Component.literal("§6[").append(name).append("] §f").append(tr("rumor")));
        tell(p);
        return true;
    }

    /** Te lleva al pueblo de esa, delante de la fábrica y ya con gente. False si no está en pie: ese terreno ya estaba hecho. */
    public static boolean visit(ServerPlayer p, Calderas.Kind kind) {
        ServerLevel level = p.server.overworld();
        if (kind == null || kind.site() == null) return false;
        Calderas.Spot spot = Calderas.spot(level, kind);
        if (Calderas.standing(level, spot) == null) return false;
        Landing.to(p, level, Vec3.atBottomCenterOf(spot.at(SQUARE.getX(), SQUARE.getY(), SQUARE.getZ())), 180.0F + 90.0F * spot.turn().ordinal(), -8);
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
