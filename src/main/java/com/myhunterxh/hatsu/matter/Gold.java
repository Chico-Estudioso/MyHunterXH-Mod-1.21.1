package com.myhunterxh.hatsu.matter;

import com.myhunterxh.block.SpiderGoldBlock;
import com.myhunterxh.common.registry.ModBlocks;
import com.myhunterxh.hatsu.Dust;
import com.myhunterxh.hatsu.HatsuLook;
import com.myhunterxh.hatsu.NenFlavor;
import com.myhunterxh.items.Lent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Oro de araña: una gota de aura que se endurece. Con poca es como el hierro, y con toda, como el diamante. */
public final class Gold {

    public static final String ID = "spider_gold";

    private static final int GOLD = 0xFFC93C;
    /** Parte de la carga con la que ya es como el diamante. */
    private static final float HARD = 0.85F;

    private Gold() {}

    /** Lo que lleve elegido. Devuelve por qué no ha salido, o null si ha salido. */
    public static @Nullable String make(ServerPlayer p, Shape shape, float pct) {
        String why = shape == Shape.GOLD ? blocks(p, pct) : tool(p, shape, pct);
        if (why != null) return why;
        HatsuLook.sparks(ID, () -> {
            NenFlavor.handBurst(p, Dust.of(GOLD, 1.1F), 14);
            HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.ANVIL_PLACE, 0.5F, 1.6F);
            HatsuLook.sound(p.serverLevel(), p.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F, 0.8F + pct * 0.6F);
        });
        return null;
    }

    private static @Nullable String tool(ServerPlayer p, Shape shape, float pct) {
        boolean hard = pct >= HARD;
        Item model = switch (shape) {
            case PICKAXE -> hard ? Items.DIAMOND_PICKAXE : Items.IRON_PICKAXE;
            case AXE -> hard ? Items.DIAMOND_AXE : Items.IRON_AXE;
            case SHOVEL -> hard ? Items.DIAMOND_SHOVEL : Items.IRON_SHOVEL;
            default -> hard ? Items.DIAMOND_SWORD : Items.IRON_SWORD;
        };
        ItemStack like = new ItemStack(model), made = shape.icon();
        made.set(DataComponents.TOOL, like.get(DataComponents.TOOL));
        made.set(DataComponents.ATTRIBUTE_MODIFIERS, like.get(DataComponents.ATTRIBUTE_MODIFIERS));
        made.set(DataComponents.ITEM_NAME, Component.translatable("item.myhunterxh.spider_gold." + shape.id()));
        int seconds = Math.round(Work.cfg().goldSeconds.get() + Work.cfg().goldSecondsMore.get() * pct);
        Lent.drop(p, ID);
        if (!hand(p, Lent.of(made, ID, p.level().getGameTime() + seconds * 20L))) return "no_room";
        HatsuLook.blow(p, ID).charge(pct).lasts(seconds * 20).send();
        return null;
    }

    /** A la mano si la tiene libre y, si no, a la mochila. */
    static boolean hand(ServerPlayer p, ItemStack made) {
        if (!p.getMainHandItem().isEmpty()) return p.getInventory().add(made);
        p.setItemInHand(InteractionHand.MAIN_HAND, made);
        return true;
    }

    /** Contra la cara que mira: uno, cuatro o nueve. */
    private static @Nullable String blocks(ServerPlayer p, float pct) {
        HitResult seen = p.level().clip(new ClipContext(p.getEyePosition(), p.getEyePosition().add(p.getLookAngle().scale(8)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
        if (!(seen instanceof BlockHitResult hit) || seen.getType() == HitResult.Type.MISS) return "block";
        int wide = pct < 0.3F ? 1 : pct < HARD ? 2 : 3;
        BlockState state = ModBlocks.SPIDER_GOLD.get().defaultBlockState().setValue(SpiderGoldBlock.HARD, Math.round(pct * SpiderGoldBlock.HARDEST));
        BlockPos first = hit.getBlockPos().relative(hit.getDirection());
        // A lo ancho y a lo alto de esa cara; en el suelo o en el techo, hacia delante.
        Direction across = (hit.getDirection().getAxis().isVertical() ? p.getDirection() : hit.getDirection()).getClockWise();
        Direction along = hit.getDirection().getAxis().isVertical() ? p.getDirection() : Direction.UP;
        List<Build.Piece> plan = new ArrayList<>();
        for (int b = 0; b < wide; b++) for (int a = 0; a < wide; a++) {
            BlockPos pos = first.relative(across, a - (wide - 1) / 2).relative(along, b - (wide == 3 && along != Direction.UP ? 1 : 0));
            if (Loan.allows(p.serverLevel(), pos)) plan.add(new Build.Piece(pos, state));
        }
        if (plan.isEmpty()) return "protected";
        int ticks = Work.cfg().goldBlockSeconds.get() * 20;
        HatsuLook.blow(p, ID).at(hit.getLocation()).reach(wide).charge(pct).lasts(ticks).mode(1).send();
        new Build(p, plan, ticks, 3, false).start();
        return null;
    }
}
