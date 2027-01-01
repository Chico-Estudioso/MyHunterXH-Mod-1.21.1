package com.myhunterxh.letter;

import com.myhunterxh.hatsu.matter.Loan;
import com.myhunterxh.items.ConjuredCopy;
import com.myhunterxh.items.Lent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;

import java.util.ArrayList;
import java.util.List;

/**
 * El pergamino de guardar: se lleva lo que hay en un cofre y lo deja en otro. Cada cosa está siempre en un sitio y solo en uno: sale del cofre y entra en el
 * pergamino en el mismo tick, y lo que no quepa al sacarlo se queda dentro.
 */
public final class Sealing {

    /** De una fila a seis, que es un cofre doble. */
    public static final int ROWS = 6, ROW = 9;

    private Sealing() {}

    /** Las filas que le caben con esa nota. Con una casi perfecta, todas. */
    public static int rows(int note) {
        int learn = Letters.cfg().letterLearn.get(), perfect = Letters.cfg().letterPerfect.get();
        return 1 + Math.clamp((int) Math.floor((ROWS - 1) * (note - learn) / (double) Math.max(1, perfect - learn)), 0, ROWS - 1);
    }

    /** Lo que lleva dentro. Son copias: no se tocan. */
    public static List<ItemStack> inside(ItemStack scroll) { return scroll.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyStream().toList(); }

    public static boolean isFull(ItemStack scroll) { return scroll.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems().iterator().hasNext(); }

    /** ¿Entra en un pergamino? Nada que lleve cosas dentro como una caja de shulker u otro pergamino, ni lo prestado por un Hatsu. */
    public static boolean fits(ItemStack stack) { return stack.getItem().canFitInsideContainerItems() && !Lent.is(stack) && !ConjuredCopy.isCopy(stack); }

    // ── Con un cofre delante ──────────────────────────────────────────────────

    /** Los bloques de ese cofre: uno, o los dos del doble. Vacío si ahí no hay nada donde guardar. */
    private static List<RandomizableContainerBlockEntity> blocks(ServerLevel level, BlockPos pos) {
        List<RandomizableContainerBlockEntity> out = new ArrayList<>();
        BlockState state = level.getBlockState(pos);
        if (level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity c) out.add(c);
        if (!out.isEmpty() && state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE
                && level.getBlockEntity(pos.relative(ChestBlock.getConnectedDirection(state))) instanceof RandomizableContainerBlockEntity other) out.add(other);
        return out;
    }

    public static boolean isChest(ServerLevel level, BlockPos pos) { return !blocks(level, pos).isEmpty(); }

    /** Guarda o saca, según lo que lleve. True si ha movido algo; si no, dice por qué. */
    public static boolean use(ServerPlayer p, ItemStack scroll, BlockPos pos) {
        Ink ink = Ink.on(scroll);
        ServerLevel level = p.serverLevel();
        List<RandomizableContainerBlockEntity> blocks = blocks(level, pos);
        if (ink == null || blocks.isEmpty()) return false;
        if (!level.mayInteract(p, pos) || Loan.isKept(level, pos)) return say(p, "not_here");
        for (RandomizableContainerBlockEntity b : blocks) {
            if (b.getLootTable() != null) return say(p, "unopened"); // lo que toque aún no se ha echado a suertes
            if (!b.canOpen(p)) return false; // ya lo dice el propio cofre
        }
        if (isWatched(level, blocks)) return say(p, "watched");
        BlockState state = level.getBlockState(pos);
        Container chest = state.getBlock() instanceof ChestBlock block ? ChestBlock.getContainer(block, state, level, pos, false) : blocks.getFirst();
        if (chest == null) return say(p, "blocked");
        return isFull(scroll) ? empty(p, scroll, ink, chest, pos) : fill(p, scroll, ink, chest, pos);
    }

    /** ¿Lo tiene alguien abierto? */
    private static boolean isWatched(ServerLevel level, List<RandomizableContainerBlockEntity> blocks) {
        for (ServerPlayer o : level.players()) {
            for (Slot slot : o.containerMenu.slots) for (RandomizableContainerBlockEntity b : blocks) if (slot.container == b || slot.container instanceof CompoundContainer two && two.contains(b)) return true;
        }
        return false;
    }

    private static boolean fill(ServerPlayer p, ItemStack scroll, Ink ink, Container chest, BlockPos pos) {
        int room = rows(ink.note()) * ROW, left = 0;
        List<ItemStack> taken = new ArrayList<>();
        for (int i = 0; i < chest.getContainerSize(); i++) {
            ItemStack there = chest.getItem(i);
            if (there.isEmpty()) continue;
            if (taken.size() >= room || !fits(there)) left++;
            else taken.add(chest.removeItemNoUpdate(i));
        }
        if (taken.isEmpty()) return say(p, left > 0 ? "wont_fit" : "empty_chest");
        scroll.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(taken));
        done(p, chest, pos, 0.8F);
        p.displayClientMessage(Component.translatable("letter.myhunterxh.store." + (left > 0 ? "sealed_some" : "sealed"), taken.size(), left), true);
        return true;
    }

    private static boolean empty(ServerPlayer p, ItemStack scroll, Ink ink, Container chest, BlockPos pos) {
        List<ItemStack> left = new ArrayList<>();
        int before = 0, after = 0;
        for (ItemStack held : inside(scroll)) {
            before += held.getCount();
            ItemStack rest = HopperBlockEntity.addItem(null, chest, held.copy(), null);
            if (rest.isEmpty()) continue;
            after += rest.getCount();
            left.add(rest);
        }
        if (after == before) return say(p, "no_room");
        done(p, chest, pos, 1.2F);
        if (!left.isEmpty()) {
            scroll.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(left));
            p.displayClientMessage(Component.translatable("letter.myhunterxh.store.opened_some", left.size()), true);
            return true;
        }
        scroll.remove(DataComponents.CONTAINER);
        if (!ink.isPerfect()) scroll.shrink(1);
        p.displayClientMessage(Component.translatable("letter.myhunterxh.store." + (ink.isPerfect() ? "opened_keeps" : "opened")), true);
        return true;
    }

    private static void done(ServerPlayer p, Container chest, BlockPos pos, float pitch) {
        chest.setChanged();
        ServerLevel level = p.serverLevel();
        level.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 24, 0.3, 0.3, 0.3, 0.4);
        level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8F, pitch);
    }

    private static boolean say(ServerPlayer p, String key) {
        p.displayClientMessage(Component.translatable("letter.myhunterxh.store." + key), true);
        return false;
    }
}
