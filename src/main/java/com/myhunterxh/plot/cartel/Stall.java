package com.myhunterxh.plot.cartel;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.PlotState;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.prestige.Pouch;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.core.Direction;

import java.util.ArrayList;
import java.util.List;

/** Las tres personas que volvieron con las manos vacías. Cada una dice tres cosas y una es mentira: se saca pensando, o con el Gyo. */
final class Stall extends Scene {

    /** Quién es, cuál de las tres es mentira, qué hay que pagar si se falla y qué viene después. */
    private record Teller(Cast who, int lie, Item sells, int truth, String next) {}

    private final String beat;
    private final Teller it;

    Stall(ServerPlayer p, PlotState s, ServerLevel level) {
        super(p, Plot.CARTEL, level, s.beat());
        beat = s.beat();
        it = switch (beat) {
            case CartelEnBlanco.SOUP -> new Teller(Cast.BRUNA, 3, Items.MUSHROOM_STEW, 3, CartelEnBlanco.UMBRELLAS);
            case CartelEnBlanco.UMBRELLAS -> new Teller(Cast.TEO, 2, Items.STICK, 4, CartelEnBlanco.LETTERS);
            default -> new Teller(Cast.ALDANA, 2, Items.PAPER, 3, "");
        };
        switch (it.who) {
            case BRUNA -> {
                blocks.set(at, Blocks.SPRUCE_PLANKS.defaultBlockState());
                blocks.set(at.west(), Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
                blocks.set(at.east(2), Blocks.CAMPFIRE.defaultBlockState());
                blocks.set(at.east(2).above(), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
            }
            case TEO -> {
                umbrella(at.west(2), Blocks.RED_CARPET);
                umbrella(at.east(2), Blocks.YELLOW_CARPET);
                umbrella(at.offset(-3, 0, -2), Blocks.LIGHT_BLUE_CARPET);
                umbrella(at.offset(3, 0, -2), Blocks.LIME_CARPET);
                blocks.set(at, Blocks.CHEST.defaultBlockState());
            }
            default -> {
                blocks.set(at, Blocks.SPRUCE_FENCE.defaultBlockState());
                blocks.set(at.above(), Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));
                blocks.set(at.east(), Blocks.LANTERN.defaultBlockState());
            }
        }
        CastEntity who = place(it.who, ground(0, -1.4), mid.add(0, 0, 4));
        who.carry(new ItemStack(it.sells == Items.STICK ? Items.STICK : it.sells));
    }

    private void umbrella(BlockPos pos, Block cloth) {
        blocks.set(pos, Blocks.SPRUCE_FENCE.defaultBlockState());
        blocks.set(pos.above(), Blocks.SPRUCE_FENCE.defaultBlockState());
        blocks.set(pos.above(2), cloth.defaultBlockState());
    }

    @Override
    protected void tick(ServerPlayer p, PlotState s) {
        if (p.tickCount % 5 == 0 && p.position().closerThan(mid, 9)) people().forEach(c -> c.face(p.position()));
    }

    private String key(String part) { return "3." + it.who.id() + "." + part; }

    @Override
    protected void talk(ServerPlayer p, PlotState s, CastEntity who) {
        who.triggerAnim("talk_both");
        boolean sees = sees(p);
        List<StoryChoices.Option> claims = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            Component aura = !sees ? CommonComponents.EMPTY : plot.tr(i == it.lie ? "3.shakes" : "3.still");
            claims.add(new StoryChoices.Option(String.valueOf(i), plot.tr(key("claim." + i)), aura));
        }
        CartelEnBlanco.ask(p, it.who, Component.empty().append(plot.tr(key("hello"))).append("\n\n").append(plot.tr(sees ? "3.which.gyo" : "3.which")), (q, pick) -> {
            if (!state(q).is(beat) || Plots.of(q) != this) return;
            if (pick.equals(String.valueOf(it.lie))) caught(q);
            else pay(q);
        }, null, claims);
    }

    /** No era esa: hay que comprarle algo antes de volver a preguntar. */
    private void pay(ServerPlayer p) {
        INenCapability cap = NenCapabilityProvider.get(p);
        int cost = Math.min(cap.getJenny(), NenConfig.COMMON.plotMistake.get());
        cap.addJenny(-cost);
        NenCapabilityProvider.sync(p);
        if (it.sells == Items.MUSHROOM_STEW) Pouch.give(p, new ItemStack(it.sells)); // la sopa sí se la lleva
        sound(mid, SoundEvents.VILLAGER_NO, 1.1F);
        Plots.say(p, plot, null, key("wrong"));
        p.sendSystemMessage(Plots.tr("cost", cost));
    }

    private void caught(ServerPlayer p) {
        sound(mid, SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F);
        if (it.next.isEmpty()) Plots.rest(p, plot);
        else Plots.go(p, plot, it.next);
        Plots.say(p, plot, null, key("truth") + "#" + it.truth);
    }
}
