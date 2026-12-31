package com.myhunterxh.client.dev;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.client.screen.StoryChoiceScreen;
import com.myhunterxh.client.screen.WantedScreen;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.cartel.CartelEnBlanco;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Cada sitio de las tramas de las profesiones, con su gente, y las pantallas que cambian con ellas. */
final class PlotCheck {

    private static final int AHEAD = 9, WAIT = 900;

    private static GameType before;
    private static HunterRole role;
    private static Vec3 spot;
    /** En qué parte y en qué momento está, contado por el servidor. */
    private static volatile String now = "";

    private PlotCheck() {}

    static void plan(Minecraft mc) {
        ClientCheck.then(4, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                before = p.gameMode.getGameModeForPlayer();
                INenCapability cap = NenCapabilityProvider.get(p);
                role = cap.getHunterRole();
                cap.setHunterRole(HunterRole.BOUNTY);
                p.server.setDifficulty(Difficulty.NORMAL, true);
                p.setGameMode(GameType.CREATIVE); // que nadie se mueva por él
                p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(100)).forEach(Mob::discard);
                p.moveTo(p.getX(), p.getY(), p.getZ(), 0, 8);
                Bounties.pin(p, p.blockPosition().south(AHEAD));
                spot = Vec3.atBottomCenterOf(p.blockPosition().south(AHEAD));
            });
        });
        cartel(mc);
        ClientCheck.then(4, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                Bounties.pin(p, null);
                StoryDialogue.clear(p);
                Plots.jump(p, 1);
                NenCapabilityProvider.get(p).setHunterRole(role);
                NenCapabilityProvider.sync(p);
                p.setGameMode(before);
                p.server.setDifficulty(Difficulty.PEACEFUL, true);
                p.serverLevel().setDayTime(3_000);
            });
        });
        ClientCheck.then(10, () -> mc.gui.getChat().clearMessages(false));
    }

    private static void cartel(Minecraft mc) {
        // I
        at(mc, 1, CartelEnBlanco.FIRE, 13_200);
        shot(mc, "fuego", "", 20, 3.4, 1.9, -4.2);
        ClientCheck.then(4, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> Plots.say(p, Plot.CARTEL, null, "1.fire#4"));
        });
        ClientCheck.then(50, () -> ClientCheck.photo(mc, "trama-vesna-habla"));
        // II
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            StoryDialogue.clear(p);
            Plots.jump(p, 2);
            Plots.stay(p, Plot.CARTEL, CartelEnBlanco.POSTER);
        }));
        ClientCheck.then(8, () -> mc.gui.getChat().clearMessages(false));
        ClientCheck.screen(mc, "carteles-blanco", () -> new WantedScreen(null));
        at(mc, 2, CartelEnBlanco.CROSS, 1_000);
        shot(mc, "cruce", "quiet", 16, 4.2, 2.6, -5.4);
        ClientCheck.then(2, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - 5, 0, 8)));
        shot(mc, "cruce-imprenta", "speak", 10, -5.4, 2.8, -7.2);
        ClientCheck.then(2, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        // III
        at(mc, 3, CartelEnBlanco.SOUP, 1_000);
        shot(mc, "bruna", "", 20, 2.6, 2.3, 4.4);
        ask(mc, "mentira", Cast.BRUNA, true);
        at(mc, 3, CartelEnBlanco.UMBRELLAS, 1_000);
        shot(mc, "teo", "", 20, 3.2, 2.8, 5.4);
        at(mc, 3, CartelEnBlanco.LETTERS, 1_000);
        shot(mc, "aldana", "", 20, 2.2, 2.1, 4.0);
        // IV
        at(mc, 4, CartelEnBlanco.TAIL, 1_000);
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - 5, 0, 8)));
        ClientCheck.when(() -> look().startsWith("tail/seen"), WAIT, () -> ClientCheck.inside(mc), 1);
        ClientCheck.then(1, () -> ClientCheck.server(p -> { // que se le vea venga por donde venga
            CastEntity who = Plots.of(p).one(Cast.MENSAJERO);
            p.connection.teleport(who.getX(), who.getY(), who.getZ() - 4, 0, 6);
        }));
        ClientCheck.then(16, () -> ClientCheck.photo(mc, "trama-sobre"));
        ClientCheck.then(2, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        at(mc, 4, CartelEnBlanco.MAILBOX, 1_000);
        shot(mc, "buzon", "gone", 16, 3.4, 2.6, 7.4);
        // V
        at(mc, 5, CartelEnBlanco.TABLE, 13_200);
        shot(mc, "mesa", "calm", 20, 4.6, 3.6, 9.6);
        ask(mc, "pregunta", Cast.ELIO, false);
        at(mc, 5, CartelEnBlanco.SHELVES, 13_200);
        ClientCheck.when(() -> look().equals("shelves/wave1"), WAIT, () -> ClientCheck.view(mc, spot.add(2, 8.5, 14), spot), 1);
        ClientCheck.then(170, () -> ClientCheck.photo(mc, "trama-estanterias"));
        at(mc, 5, CartelEnBlanco.ENDING, 13_200);
        shot(mc, "final", "held", 20, -1.8, 2.4, 7.4);
        ask(mc, "eleccion", Cast.ELIO, false);
        // Lo que deja
        ClientCheck.then(1, () -> ClientCheck.server(p -> after(p, 1)));
        ClientCheck.then(8, () -> { });
        ClientCheck.screen(mc, "carteles-cuatro", () -> new WantedScreen(null));
        ClientCheck.then(1, () -> ClientCheck.server(p -> after(p, 2)));
        ClientCheck.then(8, () -> { });
        ClientCheck.screen(mc, "carteles-lista", () -> new WantedScreen(null));
        ClientCheck.then(1, () -> ClientCheck.server(p -> after(p, 0)));
    }

    /** Como si hubiera acabado así. */
    private static void after(ServerPlayer p, int end) {
        Plots.jump(p, 1);
        Plot.CARTEL.state(NenCapabilityProvider.get(p)).note(CartelEnBlanco.END, end);
        NenCapabilityProvider.sync(p);
    }

    // ── Lo que comparten ──────────────────────────────────────────────────────

    /** Le pone en esa parte, con todo ahí delante. */
    private static void at(Minecraft mc, int chapter, String beat, int hour) {
        ClientCheck.then(4, () -> {
            mc.setScreen(null);
            ClientCheck.server(p -> {
                StoryDialogue.clear(p);
                StoryChoices.clear(p);
                p.serverLevel().setDayTime(hour);
                Plots.jump(p, chapter);
                Plots.go(p, Plot.CARTEL, beat);
            });
        });
        ClientCheck.when(() -> look().startsWith(beat + "/"), WAIT, () -> mc.gui.getChat().clearMessages(false), 6);
    }

    /** Pregunta al servidor por dónde va, y contesta con lo último que dijo. */
    private static String look() {
        ClientCheck.server(p -> {
            Scene it = Plots.of(p);
            now = it == null ? "" : Plot.CARTEL.state(NenCapabilityProvider.get(p)).beat() + "/" + it.phase();
        });
        return now;
    }

    private static void shot(Minecraft mc, String name, String phase, int wait, double x, double y, double z) {
        ClientCheck.when(() -> look().endsWith("/" + phase), WAIT, () -> ClientCheck.view(mc, spot.add(x, y, z), spot.add(0, 0.9, 0)), 1);
        ClientCheck.then(wait, () -> ClientCheck.photo(mc, "trama-" + name));
    }

    private static void ask(Minecraft mc, String name, Cast who, boolean gyo) {
        ClientCheck.then(2, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                NenCapabilityProvider.get(p).setGyoActiveTicks(gyo ? 400 : 0);
                Scene it = Plots.of(p);
                if (it == null || it.one(who) == null) ClientCheck.error("No está " + who + " para " + name);
                else it.talk(p, it.one(who));
            });
        });
        ClientCheck.then(120, () -> {
            if (!(mc.screen instanceof StoryChoiceScreen)) ClientCheck.error("al hablarle no se abre nada: " + name);
            ClientCheck.photo(mc, "gui-trama-" + name);
        });
        ClientCheck.then(1, () -> mc.setScreen(null));
    }
}
