package com.myhunterxh.client.dev;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.bounty.Pursuit;
import com.myhunterxh.bounty.Pursuits;
import com.myhunterxh.client.screen.StoryChoiceScreen;
import com.myhunterxh.client.screen.WantedScreen;
import com.myhunterxh.entity.WantedEntity;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.StoryChoices;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

/** Un cartel de «Se busca» de principio a fin, por donde lo lleva quien juega: los de hoy, quien lo vio, la hoguera, los cuatro, la rendición y qué hacer. */
final class WantedCheck {

    private static final int AHEAD = 6;
    private static GameType before;

    private WantedCheck() {}

    static void plan(Minecraft mc) {
        ClientCheck.then(4, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                before = p.gameMode.getGameModeForPlayer();
                p.server.setDifficulty(Difficulty.NORMAL, true);
                p.setGameMode(GameType.CREATIVE); // que nadie se mueva por él
                p.serverLevel().setDayTime(13_200); // al caer la tarde, que es cuando se ve un fuego
                p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(100)).forEach(Mob::discard);
                p.moveTo(p.getX(), p.getY(), p.getZ(), 0, 8);
                Bounties.pin(p, p.blockPosition().south(AHEAD));
            });
        });
        ClientCheck.screen(mc, "carteles", () -> new WantedScreen(null));
        ClientCheck.then(2, () -> ClientCheck.server(p -> Bounties.summon(p, 3)));
        ClientCheck.then(8, () -> { });
        ClientCheck.screen(mc, "cartel-nuevo", () -> new WantedScreen(null));
        ask(mc, "cartel-testigo", it -> it.people().getFirst(), 0);
        ClientCheck.then(30, () -> {
            mc.gui.getChat().clearMessages(false);
            ClientCheck.server(p -> {
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.setGyoActiveTicks(400);
                NenCapabilityProvider.sync(p);
            });
        });
        ClientCheck.then(16, () -> photo(mc, "cartel-hoguera", "camp/wait"));
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            BlockPos fire = p.blockPosition().south(AHEAD);
            p.gameMode.useItemOn(p, p.level(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(fire), Direction.UP, fire, false));
        }));
        ClientCheck.then(90, () -> mc.gui.getChat().clearMessages(false));
        ClientCheck.then(6, () -> photo(mc, "cartel-fuego", "fire/wait"));
        ClientCheck.screen(mc, "cartel-pistas", () -> new WantedScreen(null));
        ask(mc, "cartel-sospechoso", Pursuit::wanted, 0);
        ClientCheck.then(12, () -> photo(mc, "cartel-sorpresa", "fire/fight"));
        ClientCheck.then(1, () -> ClientCheck.server(p -> Pursuits.of(p).wanted().setHealth(1)));
        ClientCheck.then(1, () -> mc.gui.getChat().clearMessages(false));
        ClientCheck.then(24, () -> photo(mc, "cartel-acorralado", "fire/cornered"));
        ask(mc, "cartel-decide", Pursuit::wanted, 0);
        ClientCheck.then(10, () -> ClientCheck.server(p -> {
            if (Bounties.of(NenCapabilityProvider.get(p)).isOpen()) ClientCheck.error("entregado, y el cartel sigue abierto");
            Bounties.pin(p, null);
            p.setGameMode(before);
            p.server.setDifficulty(Difficulty.PEACEFUL, true);
            p.serverLevel().setDayTime(3_000);
        }));
        ClientCheck.then(10, () -> { });
    }

    /** Le habla, enseña lo que dice cuando ya está todo escrito, y contesta. */
    private static void ask(Minecraft mc, String name, Function<Pursuit, WantedEntity> who, int pick) {
        ClientCheck.then(6, () -> ClientCheck.server(p -> Pursuits.talk(p, who.apply(Pursuits.of(p)))));
        ClientCheck.then(220, () -> {
            if (!(mc.screen instanceof StoryChoiceScreen)) ClientCheck.error("al hablarle no se abre nada: " + name);
            ClientCheck.photo(mc, "gui-" + name);
        });
        ClientCheck.then(1, () -> {
            ClientCheck.server(p -> StoryChoices.answer(p, StoryChoices.openTicket(p), pick));
            mc.setScreen(null);
        });
    }

    private static void photo(Minecraft mc, String name, String state) {
        ClientCheck.server(p -> {
            Pursuit it = Pursuits.of(p);
            if (it == null || !it.state().equals(state)) ClientCheck.error(name + ": se esperaba " + state + " y está en " + (it == null ? "nada" : it.state()));
        });
        ClientCheck.photo(mc, name);
    }
}
