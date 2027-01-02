package com.myhunterxh.race.piece;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.ZetsuHandler;
import com.myhunterxh.network.PieceActionPacket;
import com.myhunterxh.party.Parties;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.race.Race;
import com.myhunterxh.race.RaceState;
import com.myhunterxh.race.Races;
import com.myhunterxh.race.gift.Moon;
import com.myhunterxh.race.gift.Taste;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Ponerse, cambiarse y quitarse piezas, y lo que cambia por llevarlas. Las hace cada raza en su mesa. Lo que se quita se pierde, menos en los
 * autómatas, que lo guardan y lo cambian donde quieran mientras no estén peleando.
 */
public final class Pieces {

    /** Lo que alguna pieza toca del cuerpo. {@code factor} da el signo, y lo pasa a lo que mide Minecraft. */
    public record Body(Change change, Holder<Attribute> what, double factor, Operation how) {
        public ResourceLocation id() { return MyHunterXH.id("piece_" + change.id() + "_" + what.unwrapKey().orElseThrow().location().getPath().replace('.', '_')); }
    }

    public static final List<Body> BODY = List.of(
            new Body(Change.ALCANCE, Attributes.BLOCK_INTERACTION_RANGE, 1, Operation.ADD_VALUE),
            new Body(Change.AGUANTE, Attributes.FALL_DAMAGE_MULTIPLIER, -1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.CAIDA, Attributes.FALL_DAMAGE_MULTIPLIER, 1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.IGNIFUGO, Attributes.BURNING_TIME, -1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.SALTO, Attributes.JUMP_STRENGTH, 1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.BRINCO, Attributes.JUMP_STRENGTH, -1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.NADO, NeoForgeMod.SWIM_SPEED, 1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.NADO_LENTO, NeoForgeMod.SWIM_SPEED, -1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.LENTO, Attributes.MOVEMENT_SPEED, -1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.TALADRO, Attributes.BLOCK_BREAK_SPEED, 1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.PEGA_LENTO, Attributes.ATTACK_SPEED, -1, Operation.ADD_MULTIPLIED_BASE),
            new Body(Change.CLARO, Attributes.SUBMERGED_MINING_SPEED, 0.8, Operation.ADD_VALUE), // sin nada, bajo el agua se pica a un quinto
            new Body(Change.LIBRE, Attributes.MOVEMENT_EFFICIENCY, 1, Operation.ADD_VALUE),
            new Body(Change.ORUGAS, Attributes.MOVEMENT_EFFICIENCY, 1, Operation.ADD_VALUE));

    /** Con orugas se sube un bloque entero sin saltar, con cualquier nota. */
    public static final ResourceLocation STEP = MyHunterXH.id("piece_step");
    public static final double STEP_MORE = 0.5;

    /** Desde aquí Minecraft cura con el estómago lleno. */
    private static final int FULL = 18;

    private Pieces() {}

    private static Component tr(String key, Object... args) { return Component.translatable("piece.myhunterxh." + key, args); }

    // ── Con qué se hacen ──────────────────────────────────────────────────────

    /** Lo que lleva encima que sirve para esa pieza, de esa nota o mejor. */
    public static int count(Player p, Piece piece, Grade atLeast) {
        return Pouch.count(p, s -> piece.need.accepts(s) && Need.gradeOf(s).atLeast(atLeast));
    }

    /** Hierro que hace falta además: un componente no se monta sin metal. */
    public static int iron(Piece piece) { return piece.race == Race.AUTOMATA ? NenConfig.COMMON.racePieceIron.get() : 0; }

    public static int ironOf(Player p) { return Pouch.count(p, s -> s.is(Items.IRON_INGOT)); }

    public static boolean canMake(Player p, Piece piece, Grade grade) {
        return p.isCreative() || count(p, piece, grade) >= NenConfig.COMMON.racePieceCost.get() && ironOf(p) >= iron(piece);
    }

    /** La mejor que puede hacerse con lo que lleva, o null. */
    public static @Nullable Grade best(Player p, Piece piece) {
        for (int g = Grade.values().length - 1; g >= 0; g--) if (canMake(p, piece, Grade.values()[g])) return Grade.values()[g];
        return null;
    }

    /** Gasta primero lo peor que valga. */
    private static void spend(Player p, Piece piece, Grade grade) {
        int left = NenConfig.COMMON.racePieceCost.get();
        for (int g = grade.ordinal(); g < Grade.values().length && left > 0; g++) {
            Grade one = Grade.values()[g];
            left = Pouch.spend(p, s -> piece.need.accepts(s) && Need.gradeOf(s) == one, left);
        }
        if (iron(piece) > 0) Pouch.spend(p, s -> s.is(Items.IRON_INGOT), iron(piece));
    }

    // ── Ponérselas ────────────────────────────────────────────────────────────

    public static void act(ServerPlayer p, PieceActionPacket.Kind kind, String arg) {
        if (!p.isAlive() || p.isSpectator()) return;
        Component no = switch (kind) {
            case MAKE -> {
                int cut = arg.lastIndexOf(':');
                Grade grade = null;
                for (Grade g : Grade.values()) if (cut > 0 && g.name().equals(arg.substring(cut + 1))) grade = g;
                yield grade == null ? null : make(p, Piece.byId(arg.substring(0, cut)), grade);
            }
            case SWAP -> swap(p, Piece.byId(arg));
            case OFF -> takeOff(p, Slot.byId(arg));
            case HOLD -> openHold(p);
        };
        if (no != null) p.displayClientMessage(no, true);
    }

    /** Se hace una y se la pone. Devuelve por qué no, o null. */
    public static @Nullable Component make(ServerPlayer p, @Nullable Piece piece, Grade grade) {
        RaceState state = NenCapabilityProvider.get(p).race();
        if (piece == null || !state.is(piece.race) || !canMake(p, piece, grade)) return null; // la pantalla no deja pedirlo
        if (!isNearTable(p, piece.race)) return tr("no.table", ModBlocks.RACE_TABLES.get(piece.race).get().getName());
        Component no = refusal(p, state, piece.slot, piece);
        if (no != null) return no;
        Worn had = state.worn(piece.slot);
        if (had != null && had.piece() == piece && had.grade().atLeast(grade)) return tr("no.better");
        if (!p.isCreative()) spend(p, piece, grade);
        put(p, state, new Worn(piece, grade));
        return null;
    }

    /** Un autómata se pone una de las que guarda. */
    public static @Nullable Component swap(ServerPlayer p, @Nullable Piece piece) {
        RaceState state = NenCapabilityProvider.get(p).race();
        if (piece == null || !keeps(state) || state.spare(piece) == null) return null;
        Component no = refusal(p, state, piece.slot, piece);
        if (no != null) return no;
        put(p, state, state.takeSpare(piece));
        return null;
    }

    public static @Nullable Component takeOff(ServerPlayer p, @Nullable Slot slot) {
        RaceState state = NenCapabilityProvider.get(p).race();
        if (slot == null || state.worn(slot) == null) return null;
        if (!keeps(state) && !isNearTable(p, state.race())) return tr("no.table", ModBlocks.RACE_TABLES.get(state.race()).get().getName());
        Component no = refusal(p, state, slot, null);
        if (no != null) return no;
        leave(state, state.takeOff(slot));
        settle(p, state, SoundEvents.ARMOR_EQUIP_GENERIC.value());
        return null;
    }

    /** ¿Guarda lo que se quita? */
    public static boolean keeps(RaceState state) { return state.is(Race.AUTOMATA); }

    /** Por qué no puede tocarse ese sitio ahora mismo, o null. */
    private static @Nullable Component refusal(ServerPlayer p, RaceState state, Slot slot, @Nullable Piece next) {
        if (!isCalm(p)) return tr("no.fight");
        Worn had = state.worn(slot);
        boolean loses = had != null && had.piece().good == Change.BODEGA && next != had.piece();
        return loses && !state.hold().isEmpty() ? tr("no.hold") : null;
    }

    private static void put(ServerPlayer p, RaceState state, Worn piece) {
        leave(state, state.wear(piece));
        settle(p, state, state.is(Race.AUTOMATA) ? SoundEvents.SMITHING_TABLE_USE : SoundEvents.ARMOR_EQUIP_LEATHER.value());
        p.serverLevel().sendParticles(state.is(Race.AUTOMATA) ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.WAX_ON, p.getX(), p.getY(0.6), p.getZ(), 14, 0.35, 0.5, 0.35, 0.05);
        p.displayClientMessage(tr("on", piece.piece().label().copy().withColor(piece.grade().color), piece.grade().name()), true);
    }

    private static void leave(RaceState state, @Nullable Worn old) { if (old != null && keeps(state)) state.keep(old); }

    private static void settle(ServerPlayer p, RaceState state, SoundEvent sound) {
        p.level().playSound(null, p.blockPosition(), sound, SoundSource.PLAYERS, 1.0F, 1.0F);
        Races.refresh(p);
    }

    private static boolean isNearTable(ServerPlayer p, Race race) {
        for (BlockPos pos : BlockPos.betweenClosed(p.blockPosition().offset(-6, -4, -6), p.blockPosition().offset(6, 5, 6))) {
            if (p.level().getBlockState(pos).is(ModBlocks.RACE_TABLES.get(race).get())) return true;
        }
        return false;
    }

    // ── La bodega ─────────────────────────────────────────────────────────────

    public static int holdRows(RaceState state) { return (int) Math.round(state.worth(Change.BODEGA)); }

    private static @Nullable Component openHold(ServerPlayer p) {
        RaceState state = NenCapabilityProvider.get(p).race();
        int rows = holdRows(state);
        if (rows <= 0) return null;
        MenuType<ChestMenu> type = rows == 1 ? MenuType.GENERIC_9x1 : rows == 2 ? MenuType.GENERIC_9x2 : MenuType.GENERIC_9x3;
        p.openMenu(new SimpleMenuProvider((id, inv, who) -> new ChestMenu(type, id, inv, state.hold(), Math.min(rows, 3)), Piece.BODEGA_TORSO.label()));
        return null;
    }

    // ── Lo que cambia ─────────────────────────────────────────────────────────

    /** Ni ha pegado ni le han pegado hace un rato. */
    public static boolean isCalm(Player p) {
        int wait = NenConfig.COMMON.racePieceCalm.get() * 20;
        return (p.getLastHurtByMobTimestamp() == 0 || p.tickCount - p.getLastHurtByMobTimestamp() > wait)
                && (p.getLastHurtMobTimestamp() == 0 || p.tickCount - p.getLastHurtMobTimestamp() > wait);
    }

    /** Por cuánto se multiplica el aura que recupera. */
    public static double auraFactor(Player p, RaceState s) {
        if (s.worn().isEmpty()) return 1;
        double f = 1 + (Races.isDaylight(p.level()) ? -s.worth(Change.DIA) : s.worth(Change.NOCHE));
        if (s.isMoving()) f *= 1 - s.worth(Change.MOVER);
        if (p.isUnderWater()) f *= 1 - s.worth(Change.AGUA_MUERTA);
        if (p.level().isRainingAt(p.blockPosition())) f *= 1 + s.worth(Change.PARARRAYOS);
        return f;
    }

    /** Por cuánto se multiplica lo lejos que llega su En. */
    public static double enFactor(INenCapability cap) { return 1 + cap.race().worth(Change.EN) - cap.race().worth(Change.EN_CORTO); }

    /** Por cuánto se multiplica la distancia a la que lo notan. En Zetsu el aura no lo delata. */
    public static double presence(Player p) {
        INenCapability cap = NenCapabilityProvider.getOrNull(p);
        if (cap == null) return 1;
        return Moon.presence(p) * (1 - cap.race().worth(Change.SIGILO)) * (ZetsuHandler.isSuppressed(cap) ? 1 : 1 + cap.race().worth(Change.AURA_LEJOS));
    }

    /** Por cuánto se multiplica el hambre que le da cualquier esfuerzo. */
    public static float hunger(Player p) {
        RaceState s = NenCapabilityProvider.get(p).race();
        double less = Taste.HAMBRE.isOn(p) ? NenConfig.COMMON.raceMealHunger.get() : 1;
        if (s.worn().isEmpty() || !(p instanceof ServerPlayer sp)) return (float) less;
        double f = 1 + s.worth(Change.HAMBRE) + (s.wet() <= 0 ? s.worth(Change.SECO_HAMBRE) : 0);
        if (s.worth(Change.MANADA) > 0) f *= Parties.near(sp, NenConfig.COMMON.partyReach.get()).isEmpty() ? 1 + s.worth(Change.SOLO) : 1 - s.worth(Change.MANADA);
        return (float) (f * less);
    }

    /** Parte de la vida que le vuelve sola ahora mismo, cada dos segundos. */
    public static double mends(Player p, RaceState s) {
        double part = 0;
        if (p.getHealth() < p.getMaxHealth() * NenConfig.COMMON.racePieceLow.get()) part += s.worth(Change.ULTIMO);
        if (isCalm(p) && !Races.isInSun(p)) part += s.worth(Change.REPOSO);
        if (!s.isMoving()) part += s.worth(Change.DINAMO);
        if (p.getFoodData().getFoodLevel() >= FULL) part += s.worth(Change.COSTRA);
        if (s.wet() > 0) part += s.worth(Change.TERMAL);
        return part;
    }

    /** Lo justo para hacerse una con esa nota. */
    public static ItemStack sample(Piece piece, Grade grade) {
        ItemStack stack = piece.need.sample(grade);
        stack.setCount(NenConfig.COMMON.racePieceCost.get());
        return stack;
    }
}
