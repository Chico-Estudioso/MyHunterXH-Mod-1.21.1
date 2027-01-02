package com.myhunterxh.caldera;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.common.registry.ModItems;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.OpenShopPacket;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.profession.Professions;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.Races;
import com.myhunterxh.squad.Occupation;
import com.myhunterxh.squad.Spoil;
import com.myhunterxh.squad.Spoils;
import com.myhunterxh.story.Speaker;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.underworld.UnderworldStory;
import com.myhunterxh.worldgen.Calderas;
import com.myhunterxh.worldgen.SiteDrawing;
import com.myhunterxh.worldgen.site.CalderaPlans;
import com.myhunterxh.worldgen.site.CalderaShape;
import com.myhunterxh.worldgen.site.Site;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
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
    /** Y en cuáles ha estado, un bit por cada una. */
    private static final String SEEN = "myhunterxh_caldera_seen";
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
        TOWNS.values().forEach(Town::fast);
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
            for (ServerPlayer p : level.players()) if (town.spot.from(p.getX(), p.getZ()) <= CalderaShape.VALLEY) {
                if (!isTold(p)) tell(p);
                see(p, kind);
                Professions.arrived(p, town.spot.center());
            }
        }
    }

    /** ¿Es el valle de una con gente, o su túnel? Ahí no salen monstruos ni matones. */
    public static boolean isHomely(BlockPos pos) {
        for (Town town : TOWNS.values()) if (!town.wild && town.spot.isInside(pos)) return true;
        return false;
    }

    private static @Nullable Town at(BlockPos pos) {
        for (Town town : TOWNS.values()) if (town.spot.from(pos.getX(), pos.getZ()) <= CalderaShape.REACH) return town;
        return null;
    }

    // ── Tocar algo ────────────────────────────────────────────────────────────

    /** Lo que en estos pueblos no hace lo de siempre: la reja del túnel, lo que enciende la apagada y su cofre. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onUse(final PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer p) || p.isSpectator() || p.level().dimension() != Level.OVERWORLD) return;
        Town town = at(event.getPos());
        if (town == null || !use(p, town, event.getPos())) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private static boolean use(ServerPlayer p, Town town, BlockPos pos) {
        BlockState state = p.level().getBlockState(pos);
        BlockPos at = town.spot.plan(pos);
        if (state.getBlock() instanceof DoorBlock door && at.getZ() == CalderaPlans.GATE && !state.getValue(DoorBlock.OPEN) && town.spot.plan(p.blockPosition()).getZ() > CalderaPlans.GATE) {
            force(p, town, pos, state, door);
            return true;
        }
        return refusesChest(p, town, pos, state) || town.works != null && town.isDark(p.serverLevel()) && town.works.click(p, at, pos, state);
    }

    /** Desde fuera, la reja solo cede con el aura por delante. Donde vive gente en paz no se fuerza la puerta. */
    private static void force(ServerPlayer p, Town town, BlockPos pos, BlockState state, DoorBlock door) {
        INenCapability cap = NenCapabilityProvider.get(p);
        boolean strong = cap.isNenActivated() && (cap.getActiveTechnique() == NenTechnique.REN || cap.getActiveTechnique() == NenTechnique.KEN || cap.isKoArmed());
        boolean home = town.spot.kind() != Calderas.Kind.DARK && !town.isHeld(p.serverLevel());
        if (home || !strong) {
            p.displayClientMessage(tr(home ? "gate.inside" : "gate.hint"), true);
            p.playNotifySound(SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.8F, 0.6F);
            return;
        }
        door.setOpen(null, p.level(), state, pos, true);
        p.level().playSound(null, pos, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.BLOCKS, 0.9F, 0.6F);
        p.serverLevel().sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 20, 0.4, 0.8, 0.4, 0.2);
        p.displayClientMessage(tr("gate.open"), true);
        // Eso se oye.
        if (town.band != null) town.band.rouse("station", p);
    }

    /** El cofre de la apagada tiene un cierre de vapor: no se abre ni se rompe hasta que lo haya. La primera vez, lo que guarda. */
    private static boolean refusesChest(ServerPlayer p, Town town, BlockPos pos, BlockState state) {
        if (town.spot.kind() != Calderas.Kind.DARK || !(p.level().getBlockEntity(pos) instanceof ChestBlockEntity box) || !town.isCoffer(pos)) return false;
        if (town.isDark(p.serverLevel())) {
            p.displayClientMessage(tr("dark.coffer"), true);
            return true;
        }
        Fates.Fate fate = town.fate(p.serverLevel());
        if (fate.looted || !box.isEmpty()) return false;
        fate.looted = true;
        Fates.of(p.server).setDirty();
        Spoils.fill(box, Spoil.LODE, Professions.loot(NenCapabilityProvider.get(p)), NenCapabilityProvider.get(p), p.getRandom());
        Professions.looted(p, false);
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(final BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p) || p.level().dimension() != Level.OVERWORLD) return;
        Town town = at(event.getPos());
        if (town == null) return;
        if (event.getState().is(ModBlocks.CALDERA_PRESS.get()) && !p.isCreative()) {
            p.displayClientMessage(tr("press.stays"), true);
            event.setCanceled(true);
        } else if (refusesChest(p, town, event.getPos(), event.getState())) event.setCanceled(true);
    }

    /** Por qué no se puede usar esa Prensa ahora mismo, o null. */
    static @Nullable Component pressRefusal(ServerLevel level, BlockPos pos) {
        Town town = level.dimension() == Level.OVERWORLD ? at(pos) : null;
        return town == null ? null : town.isHeld(level) ? tr("taken.press") : town.isDark(level) ? tr("dark.press") : null;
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
        Town town = at(who.blockPosition());
        boolean held = town != null && town.isHeld(p.serverLevel());
        if (!folk.vendor.isEmpty() && !held) {
            who.triggerAnim("greet");
            PacketDistributor.sendToPlayer(p, new OpenShopPacket(folk.vendor));
            return;
        }
        if (Speech.isListening(p)) return;
        boolean plan = folk == Folk.KEEPER && !held && town != null && town.spot.kind() == Calderas.Kind.TAKEN && gift(p, town);
        List<String> all = plan ? List.of("freed.keeper.plan") : lines(p, folk, town == null ? Calderas.Kind.LIT : town.spot.kind(), held);
        int next = HEARD.computeIfAbsent(p.getUUID(), id -> new EnumMap<>(Folk.class)).merge(folk, 1, Integer::sum) - 1;
        who.triggerAnim(next % 2 == 0 ? "talk_right" : "talk_left");
        String face = BuiltInRegistries.ENTITY_TYPE.getKey(who.getType()).getPath();
        Component name = folk.label(), line = Component.literal("§6[").append(name).append("] §f").append(tr(all.get(next % all.size())));
        Speech.remark(p, new Speaker(name.getString(), GOLD, face, Speaker.Kind.PERSON, false), line);
    }

    /** El plano de la Prensa, uno por persona. */
    private static boolean gift(ServerPlayer p, Town town) {
        if (!town.fate(p.serverLevel()).gifted.add(p.getUUID())) return false;
        Fates.of(p.server).setDirty();
        Pouch.give(p, new ItemStack(ModItems.PRESS_BLUEPRINT.get()));
        return true;
    }

    /** Lo que tiene que contarle, por orden. Lo primero, lo que solo le dice a quien es como es o ha hecho lo que ha hecho. */
    public static List<String> lines(ServerPlayer p, Folk folk, Calderas.Kind kind, boolean held) {
        List<String> out = new ArrayList<>();
        if (held) return List.of("held." + folk.id());
        if (kind == Calderas.Kind.TAKEN) {
            for (int i = 1; i <= folk.freed(); i++) out.add("freed." + folk.id() + "." + i);
            return out;
        }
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

    private static void see(ServerPlayer p, Calderas.Kind kind) {
        CompoundTag kept = kept(p);
        int seen = kept.getInt(SEEN);
        if ((seen >> kind.ordinal() & 1) != 0) return;
        kept.putInt(SEEN, seen | 1 << kind.ordinal());
        p.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, kept);
    }

    /** ¿Ha estado en la apagada y Furnadoom sigue sin ser de los suyos? */
    public static boolean isWatched(ServerPlayer p) {
        return (kept(p).getInt(SEEN) >> Calderas.Kind.DARK.ordinal() & 1) != 0 && !Fates.of(p.server, Calderas.Kind.DARK).friend;
    }

    /** El pie del sendero de esa, o null si no está en pie. */
    public static @Nullable BlockPos foot(ServerPlayer p, Calderas.Kind kind) {
        Calderas.Spot spot = Calderas.spot(p.server.overworld(), kind);
        return Calderas.standing(p.server.overworld(), spot) == null ? null : trail(spot);
    }

    private static BlockPos trail(Calderas.Spot spot) { return spot.at(CalderaShape.MOUTHS[0][0], spot.mouths()[0], CalderaShape.MOUTHS[0][1]); }

    /**
     * El pie del sendero de la que le toca: por orden, la primera en la que no ha estado; vistas todas, la más cercana. Null si no hay ninguna en pie:
     * en una partida de antes, ese terreno podía estar ya hecho.
     */
    public static @Nullable BlockPos next(ServerPlayer p) {
        ServerLevel level = p.server.overworld();
        BlockPos best = null;
        for (Calderas.Kind kind : Calderas.Kind.values()) {
            if (kind.site() == null) continue;
            Calderas.Spot spot = Calderas.spot(level, kind);
            if (Calderas.standing(level, spot) == null) continue;
            BlockPos foot = trail(spot);
            if ((kept(p).getInt(SEEN) >> kind.ordinal() & 1) == 0) return foot;
            if (best == null || foot.distSqr(p.blockPosition()) < best.distSqr(p.blockPosition())) best = foot;
        }
        return best;
    }

    // ── Para probar ───────────────────────────────────────────────────────────

    /** La deja arreglada de golpe, o como estaba al principio. False si esa no se arregla o no está en pie. */
    public static boolean settle(ServerLevel level, Calderas.Kind kind, boolean good) {
        Calderas.Spot spot = Calderas.spot(level, kind);
        if (Repair.parts(kind) == 0 || kind.site() == null || Calderas.standing(level, spot) == null) return false;
        TOWNS.computeIfAbsent(kind, k -> new Town(spot)).rush(level, !good);
        return true;
    }

    /** Furnadoom, otra vez en su sitio: como si nadie la hubiera tocado, o ya de aliada. */
    public static void watch(ServerLevel level, boolean friend) {
        Fates.of(level.getServer(), Calderas.Kind.DARK).friend = friend;
        Fates.of(level.getServer()).setDirty();
        FurnadoomEntity it = furnadoom();
        if (it != null) it.discard(); // su pueblo la vuelve a poner
    }

    /** Furnadoom, si hay alguien cerca. */
    public static @Nullable FurnadoomEntity furnadoom() {
        Town town = TOWNS.get(Calderas.Kind.DARK);
        return town == null ? null : town.watch;
    }

    /** ¿Le ha ganado ya alguien? */
    public static boolean isFriend(ServerLevel level) { return Fates.of(level.getServer(), Calderas.Kind.DARK).friend; }

    /** Como si alguien acabara de llegar a una que nadie ha tocado, aunque no la haya hecho el terreno: la han puesto con una orden. */
    public static void open(ServerLevel level, Calderas.Spot spot) {
        Town had = TOWNS.put(spot.kind(), new Town(spot));
        if (had != null) had.close();
        Fates.of(level.getServer()).forget(spot.kind());
    }

    /** Como si se cerrara la partida y se volviera a abrir con alguien allí. */
    public static void reload(ServerLevel level, Calderas.Spot spot) {
        Town had = TOWNS.put(spot.kind(), new Town(spot));
        if (had != null) had.close();
        Fates.reload(level);
    }

    /** Deja de estar pendiente de ella. */
    public static void shut(ServerLevel level, Calderas.Kind kind) {
        Town town = TOWNS.remove(kind);
        if (town != null) town.close();
        Fates.of(level.getServer()).forget(kind);
    }

    // ── Lo que lleva hecho ────────────────────────────────────────────────────

    /** ¿Está ahí de verdad? La ha hecho el terreno, o la han puesto con una orden. */
    public static boolean isStanding(ServerLevel level, Calderas.Spot spot) { return TOWNS.containsKey(spot.kind()) || Calderas.standing(level, spot) != null; }

    /** Cuántas partes hay que arreglar en esa, y cuántas lo están ya. */
    public static int parts(Calderas.Kind kind) { return Repair.parts(kind); }

    public static int fixed(ServerLevel level, Calderas.Kind kind) {
        Fates.Fate fate = Fates.of(level.getServer(), kind);
        int out = 0;
        for (int part = 0; part < Repair.parts(kind); part++) if (fate.has(part)) out++;
        return out;
    }

    /** ¿Hay alguien ocupando la tomada? En Pacífico, o donde no la hay, no. */
    public static boolean isHeld(ServerLevel level) {
        if (level.getDifficulty() == Difficulty.PEACEFUL || fixed(level, Calderas.Kind.TAKEN) >= parts(Calderas.Kind.TAKEN)) return false;
        Calderas.Spot spot = Calderas.known(level, Calderas.Kind.TAKEN);
        return spot != null && isStanding(level, spot);
    }

    /** ¿Arde ya ese horno de la apagada? */
    public static boolean isBurning(ServerLevel level, int furnace) { return Fates.of(level.getServer(), Calderas.Kind.DARK).has(furnace + 1); }

    /** ¿Se ve ya en todo el pueblo lo que se ha arreglado? */
    public static boolean isSettled(ServerLevel level, Calderas.Kind kind) {
        Fates.Fate fate = Fates.of(level.getServer(), kind);
        for (int part = 0; part < Repair.parts(kind); part++) if (!fate.isSettled(part)) return false;
        return true;
    }

    /** En qué se diferencia de la encendida, bloque a bloque. Con ella cargada. */
    public static List<String> unlike(ServerLevel level, Calderas.Spot spot) {
        List<String> out = new ArrayList<>();
        SiteDrawing.of(Site.CALDERA, 0, 0).each((x, y, z, state) -> {
            BlockState now = level.getBlockState(spot.at(x, y, z));
            if (now.is(Blocks.CHEST)) return; // el suyo se queda
            // Un camino con algo encima se vuelve tierra: es cosa de Minecraft, y no se ve.
            boolean same = state.is(Blocks.DIRT_PATH) && now.is(Blocks.DIRT) || now.is(state.getBlock()) && (!state.hasProperty(BlockStateProperties.LIT) || now.getValue(BlockStateProperties.LIT).equals(state.getValue(BlockStateProperties.LIT)));
            if (!same) out.add(x + "," + y + "," + z + ": " + BuiltInRegistries.BLOCK.getKey(now.getBlock()).getPath() + " y no " + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath());
        });
        return out;
    }

    /** Lo que queda por arreglar en ella: quien la ocupa y las máquinas, o lo que falta por encender. Null si no hay nadie cerca. */
    public static @Nullable String state(ServerLevel level, Calderas.Kind kind) {
        Town town = TOWNS.get(kind);
        return town == null ? null : town.state(level);
    }

    /** Quien la ocupa, si hay alguien cerca. */
    public static @Nullable Occupation band(Calderas.Kind kind) {
        Town town = TOWNS.get(kind);
        return town == null ? null : town.band;
    }
}
