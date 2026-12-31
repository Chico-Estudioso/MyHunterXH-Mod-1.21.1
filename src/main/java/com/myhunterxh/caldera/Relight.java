package com.myhunterxh.caldera;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.worldgen.site.CalderaPlans;
import com.myhunterxh.worldgen.site.CalderaShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Volver a encender la apagada, por su orden: el agua, con la palanca de la compuerta; el carbón, horno a horno; y el vapor, con tres llaves, la de la
 * Prensa la última. Quien se lo salta se entera: sin agua no hay caldera que aguante, y sin presión el vapor revienta por la junta.
 */
final class Relight {

    /** Cada cuántos segundos suena algo a lo lejos: hay cosas que siguen moviéndose solas. */
    private static final int CLANG = 17;
    private static final int WATER = 0, STEAM = CalderaPlans.FURNACES.length + 1;

    private final Town town;
    /** Las llaves que ya están abiertas, y si se han puesto todas a cero desde que se llegó. */
    private final Set<Integer> valves = new TreeSet<>();
    private boolean fresh;
    private int seconds;

    Relight(Town town) { this.town = town; }

    void second(ServerLevel level) {
        if (town.isDone(level) || ++seconds % CLANG != 0) return;
        BlockPos at = town.spot.at(0, 6, -2);
        level.playSound(null, at, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.6F, 0.35F);
        level.sendParticles(ParticleTypes.ASH, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 30, 1.5, 1, 1, 0);
    }

    // ── Tocar algo ────────────────────────────────────────────────────────────

    /** {@code at}: qué punto del plano es. True si lo que ha tocado es de lo que hay que arreglar. */
    boolean click(ServerPlayer p, BlockPos at, BlockPos pos, BlockState state) {
        ServerLevel level = p.serverLevel();
        if (state.is(Blocks.LECTERN)) {
            notebook(p, pos);
            return true;
        }
        if (is(at, CalderaPlans.SLUICE_LEVER)) {
            water(p, pos, state);
            return true;
        }
        if (at.getZ() == CalderaPlans.MOUTH && at.getY() >= 1 && at.getY() <= 3) for (int i = 0; i < CalderaPlans.FURNACES.length; i++) if (Math.abs(at.getX() - CalderaPlans.FURNACES[i]) <= 1) {
            feed(p, i, pos);
            return true;
        }
        for (int i = 0; i < CalderaPlans.VALVES.length; i++) if (is(at, CalderaPlans.VALVES[i])) {
            turn(p, level, i);
            return true;
        }
        if (!state.is(Blocks.LEVER) || at.getY() >= 0) return false;
        // La del sótano también va con vapor.
        no(p, "stuck");
        return true;
    }

    private static boolean is(BlockPos at, int[] spot) { return at.getX() == spot[0] && at.getY() == spot[1] && at.getZ() == spot[2]; }

    private static void no(ServerPlayer p, String why, Object... args) {
        p.displayClientMessage(tr(why, args), true);
        p.playNotifySound(SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.6F, 0.5F);
    }

    // ── El agua ───────────────────────────────────────────────────────────────

    private void water(ServerPlayer p, BlockPos pos, BlockState state) {
        ServerLevel level = p.serverLevel();
        if (town.fate(level).has(WATER)) return;
        if (state.hasProperty(LeverBlock.POWERED)) level.setBlockAndUpdate(pos, state.setValue(LeverBlock.POWERED, true));
        town.fix(level, WATER);
        sound(level, pos, SoundEvents.PISTON_CONTRACT, 1.4F, 0.5F);
        sound(level, town.spot.at(0, 0, -40), SoundEvents.GENERIC_SPLASH, 2.0F, 0.6F);
        all(level, tr("water"));
    }

    // ── El carbón ─────────────────────────────────────────────────────────────

    private void feed(ServerPlayer p, int furnace, BlockPos pos) {
        ServerLevel level = p.serverLevel();
        Fates.Fate fate = town.fate(level);
        int cost = NenConfig.COMMON.calderaCoal.get();
        if (fate.has(furnace + 1)) return;
        if (!fate.has(WATER)) {
            no(p, "dry");
            return;
        }
        if (Pouch.count(p, s -> s.is(ItemTags.COALS)) < cost && !p.isCreative()) {
            no(p, "coal", cost);
            return;
        }
        if (!p.isCreative()) Pouch.spend(p, s -> s.is(ItemTags.COALS), cost);
        town.fix(level, furnace + 1);
        sound(level, pos, SoundEvents.FIRECHARGE_USE, 1.2F, 0.6F);
        level.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 30, 0.8, 0.6, 0.4, 0.02);
        int lit = lit(fate);
        all(level, lit < CalderaPlans.FURNACES.length ? tr("fire", lit, CalderaPlans.FURNACES.length) : tr("pressure"));
    }

    private static int lit(Fates.Fate fate) {
        int out = 0;
        for (int i = 0; i < CalderaPlans.FURNACES.length; i++) if (fate.has(i + 1)) out++;
        return out;
    }

    // ── El vapor ──────────────────────────────────────────────────────────────

    private void turn(ServerPlayer p, ServerLevel level, int valve) {
        if (lit(town.fate(level)) < CalderaPlans.FURNACES.length) {
            no(p, "cold");
            return;
        }
        // Si se quedó a medias la otra vez, se empieza con todas cerradas.
        if (!fresh) shut(level);
        fresh = true;
        if (valves.contains(valve)) return;
        BlockPos at = spot(CalderaPlans.VALVES[valve]);
        if (valve == CalderaPlans.VALVES.length - 1 && valves.size() < valve) {
            shut(level);
            sound(level, at, SoundEvents.FIRE_EXTINGUISH, 1.6F, 0.5F);
            Vec3 out = Vec3.atCenterOf(at);
            level.sendParticles(ParticleTypes.CLOUD, out.x, out.y, out.z, 60, 0.6, 0.6, 0.6, 0.15);
            if (!p.isCreative()) p.hurt(level.damageSources().hotFloor(), p.getMaxHealth() * NenConfig.COMMON.calderaBurst.get().floatValue());
            p.displayClientMessage(tr("burst"), true);
            return;
        }
        valves.add(valve);
        open(level, valve, true);
        sound(level, at, SoundEvents.IRON_TRAPDOOR_OPEN, 1.0F, 0.6F);
        sound(level, at, SoundEvents.LAVA_EXTINGUISH, 0.8F, 1.4F);
        if (valves.size() < CalderaPlans.VALVES.length) {
            p.displayClientMessage(tr("valve", valves.size(), CalderaPlans.VALVES.length), true);
            return;
        }
        town.fix(level, STEAM);
        town.wild = false;
        for (ServerPlayer each : level.players()) if (town.spot.from(each.getX(), each.getZ()) <= CalderaShape.VALLEY + 6) {
            INenCapability cap = NenCapabilityProvider.get(each);
            cap.addReputationAssociation(NenConfig.COMMON.groundFame.get());
            NenCapabilityProvider.sync(each);
            each.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.8F, 1.0F);
        }
        sound(level, town.spot.at(0, 14, 10), SoundEvents.BELL_BLOCK, 3.0F, 0.8F);
        all(level, tr("done"));
    }

    private BlockPos spot(int[] at) { return town.spot.at(at[0], at[1], at[2]); }

    private void shut(ServerLevel level) {
        valves.clear();
        for (int i = 0; i < CalderaPlans.VALVES.length; i++) open(level, i, false);
    }

    /** La palanca y la luz que tiene encima. */
    private void open(ServerLevel level, int valve, boolean on) {
        for (int[] at : new int[][] {CalderaPlans.VALVES[valve], CalderaPlans.VALVE_LAMPS[valve]}) {
            BlockPos pos = spot(at);
            BlockState state = level.getBlockState(pos);
            for (BooleanProperty key : List.of(BlockStateProperties.POWERED, BlockStateProperties.LIT)) if (state.hasProperty(key)) state = state.setValue(key, on);
            level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
    }

    private static void sound(ServerLevel level, BlockPos at, SoundEvent what, float loud, float pitch) { level.playSound(null, at, what, SoundSource.BLOCKS, loud, pitch); }

    private void all(ServerLevel level, Component what) { for (ServerPlayer p : level.players()) if (town.spot.from(p.getX(), p.getZ()) <= CalderaShape.VALLEY + 6) p.sendSystemMessage(what); }

    // ── El cuaderno ───────────────────────────────────────────────────────────

    /** El que hay en el atril de la estación: dice por qué orden se enciende. Uno por persona. */
    private void notebook(ServerPlayer p, BlockPos pos) {
        Fates.Fate fate = town.fate(p.serverLevel());
        if (!fate.gifted.add(p.getUUID())) {
            no(p, "notebook.had");
            return;
        }
        Fates.of(p.server).setDirty();
        Pouch.give(p, book());
        sound(p.serverLevel(), pos, SoundEvents.BOOK_PAGE_TURN, 1.0F, 0.9F);
        p.displayClientMessage(tr("notebook.got"), true);
    }

    static ItemStack book() {
        List<Filterable<Component>> pages = new ArrayList<>();
        for (int i = 1; i <= 4; i++) pages.add(Filterable.passThrough(tr("notebook." + i)));
        ItemStack out = new ItemStack(Items.WRITTEN_BOOK);
        out.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough("La Caldera"), "", 0, pages, true));
        out.set(DataComponents.ITEM_NAME, tr("notebook"));
        return out;
    }

    static Component tr(String key, Object... args) { return Towns.tr("dark." + key, args); }
}
