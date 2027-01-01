package com.myhunterxh.client.dev;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.client.ClientNenData;
import com.myhunterxh.client.screen.ClinicScreen;
import com.myhunterxh.client.screen.HeistScreen;
import com.myhunterxh.client.screen.HunterCardScreen;
import com.myhunterxh.client.screen.LostScreen;
import com.myhunterxh.client.screen.PlotBoxScreen;
import com.myhunterxh.client.screen.PlotDosesScreen;
import com.myhunterxh.client.screen.PlotLedgerScreen;
import com.myhunterxh.client.screen.PlotLetterScreen;
import com.myhunterxh.client.screen.PlotMapScreen;
import com.myhunterxh.client.screen.PlotPhotoScreen;
import com.myhunterxh.client.screen.PlotPosterScreen;
import com.myhunterxh.client.screen.PlotPulseScreen;
import com.myhunterxh.client.screen.StoryChoiceScreen;
import com.myhunterxh.client.screen.TombScreen;
import com.myhunterxh.client.screen.WantedScreen;
import com.myhunterxh.clinic.Clinic;
import com.myhunterxh.clinic.Ill;
import com.myhunterxh.entity.CastEntity;
import com.myhunterxh.heist.Chaser;
import com.myhunterxh.heist.Signature;
import com.myhunterxh.lost.Caller;
import com.myhunterxh.lost.Lost;
import com.myhunterxh.lost.LostState;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.AlarmPacket;
import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import com.myhunterxh.plot.Plots;
import com.myhunterxh.plot.Scene;
import com.myhunterxh.plot.caja.Crypt;
import com.myhunterxh.plot.caja.OwnTomb;
import com.myhunterxh.plot.caja.SiempreLlegaAntes;
import com.myhunterxh.plot.cartel.CartelEnBlanco;
import com.myhunterxh.plot.cuenta.LaMismaCuenta;
import com.myhunterxh.plot.fase.Archive;
import com.myhunterxh.plot.fase.Corral;
import com.myhunterxh.plot.fase.Hideout;
import com.myhunterxh.plot.fase.LaFaseQueQuitaron;
import com.myhunterxh.plot.fase.LastFire;
import com.myhunterxh.plot.fase.LongNight;
import com.myhunterxh.plot.nombre.ElNombre;
import com.myhunterxh.plot.voz.LaVoz;
import com.myhunterxh.plot.voz.MapSheet;
import com.myhunterxh.plot.voz.Stare;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.tomb.Tomb;
import com.myhunterxh.tomb.TombPlan;
import com.myhunterxh.tomb.Tombs;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

import java.util.function.Supplier;

/** Cada sitio de las tramas de las profesiones, con su gente, y las pantallas que cambian con ellas. */
final class PlotCheck {

    private static final int AHEAD = 9, WAIT = 900;

    private static GameType before;
    private static HunterRole role;
    private static Vec3 spot;
    /** En qué parte y en qué momento está, contado por el servidor, y qué hay que mirar. */
    private static volatile String now = "";
    private static volatile Vec3 there = Vec3.ZERO;
    private static volatile Tomb tomb;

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
        fase(mc);
        voz(mc);
        nombre(mc);
        caja(mc);
        cuenta(mc);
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
        at(mc, Plot.CARTEL, 1, CartelEnBlanco.FIRE, 13_200);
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
        at(mc, Plot.CARTEL, 2, CartelEnBlanco.CROSS, 1_000);
        shot(mc, "cruce", "quiet", 16, 4.2, 2.6, -5.4);
        ClientCheck.then(2, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - 5, 0, 8)));
        shot(mc, "cruce-imprenta", "speak", 10, -5.4, 2.8, -7.2);
        ClientCheck.then(2, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        // III
        at(mc, Plot.CARTEL, 3, CartelEnBlanco.SOUP, 1_000);
        shot(mc, "bruna", "", 20, 2.6, 2.3, 4.4);
        ask(mc, "mentira", Cast.BRUNA, true);
        at(mc, Plot.CARTEL, 3, CartelEnBlanco.UMBRELLAS, 1_000);
        shot(mc, "teo", "", 20, 3.2, 2.8, 5.4);
        at(mc, Plot.CARTEL, 3, CartelEnBlanco.LETTERS, 1_000);
        shot(mc, "aldana", "", 20, 2.2, 2.1, 4.0);
        // IV
        at(mc, Plot.CARTEL, 4, CartelEnBlanco.TAIL, 1_000);
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - 5, 0, 8)));
        ClientCheck.when(() -> look().startsWith("tail/seen"), WAIT, () -> ClientCheck.inside(mc), 1);
        ClientCheck.then(1, () -> ClientCheck.server(p -> { // que se le vea venga por donde venga
            CastEntity who = Plots.of(p).one(Cast.MENSAJERO);
            p.connection.teleport(who.getX(), who.getY(), who.getZ() - 4, 0, 6);
        }));
        ClientCheck.then(16, () -> ClientCheck.photo(mc, "trama-sobre"));
        ClientCheck.then(2, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        at(mc, Plot.CARTEL, 4, CartelEnBlanco.MAILBOX, 1_000);
        shot(mc, "buzon", "gone", 16, 3.4, 2.6, 7.4);
        // V
        at(mc, Plot.CARTEL, 5, CartelEnBlanco.TABLE, 13_200);
        shot(mc, "mesa", "calm", 20, 4.6, 3.6, 9.6);
        ask(mc, "pregunta", Cast.ELIO, false);
        at(mc, Plot.CARTEL, 5, CartelEnBlanco.SHELVES, 13_200);
        ClientCheck.when(() -> look().equals("shelves/wave1"), WAIT, () -> ClientCheck.view(mc, spot.add(2, 8.5, 14), spot), 1);
        ClientCheck.then(170, () -> ClientCheck.photo(mc, "trama-estanterias"));
        at(mc, Plot.CARTEL, 5, CartelEnBlanco.ENDING, 13_200);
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

    private static void fase(Minecraft mc) {
        // I
        at(mc, Plot.FASE, 1, LaFaseQueQuitaron.WATCH, 6_000);
        shot(mc, "corral", "limp", 30, () -> spot.subtract(there.subtract(spot).normalize().scale(5)).add(0, 2.6, 0), () -> there);
        ClientCheck.when(() -> look().endsWith("/attack"), WAIT, () -> { }, 80);
        shot(mc, "bestia", "attack", 6, () -> there.add(-5, 2.6, 4.5), () -> there.add(0, 1, 0));
        // II
        for (String beat : new String[] {LaFaseQueQuitaron.RUTH, LaFaseQueQuitaron.KASIMIR, LaFaseQueQuitaron.LIA}) {
            at(mc, Plot.FASE, 2, beat, 6_000);
            shot(mc, beat, "search", 20, 13, 10, 15);
        }
        ClientCheck.then(1, () -> ClientCheck.server(p -> { // lo que vio él desde su sitio
            Plot.FASE.state(NenCapabilityProvider.get(p)).note("told_" + LaFaseQueQuitaron.LIA, 1);
            NenCapabilityProvider.get(p).setGyoActiveTicks(400);
            if (!(Plots.of(p) instanceof Hideout it)) return;
            Vec3 to = it.spots().get(it.right());
            there = it.people().getFirst().position();
            p.connection.teleport(to.x, to.y, to.z, 0, 0);
        }));
        ClientCheck.when(() -> look().endsWith("/echo"), WAIT, () -> ClientCheck.view(mc, there.add(3.4, 2.2, 3.4), there.add(0, 0.9, 0)), 1);
        ClientCheck.then(16, () -> ClientCheck.photo(mc, "trama-eco"));
        // III
        ClientCheck.then(2, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        at(mc, Plot.FASE, 3, LaFaseQueQuitaron.ARCHIVE, 13_200);
        shot(mc, "archivo", "", 20, 2.6, 2.4, -6.6);
        ClientCheck.screen(mc, "trama-foto", PlotPhotoScreen::new);
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            Plot.FASE.state(NenCapabilityProvider.get(p)).note(Archive.FILED, 5);
            NenCapabilityProvider.sync(p);
        }));
        ClientCheck.then(8, () -> { });
        ClientCheck.screen(mc, "trama-foto-casi", PlotPhotoScreen::new);
        // IV
        at(mc, Plot.FASE, 4, LaFaseQueQuitaron.NIGHT, 18_000);
        ClientCheck.when(() -> look().endsWith("/looks"), WAIT, () -> ClientCheck.view(mc, there.add(3.2, 2, 4.4), there.add(0, 1, 0)), 1);
        ClientCheck.then(12, () -> ClientCheck.photo(mc, "trama-noche"));
        // V
        ClientCheck.then(2, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        at(mc, Plot.FASE, 5, LaFaseQueQuitaron.CORSO, 13_200);
        shot(mc, "corso", "talk", 20, 3.2, 2, -4.6);
        at(mc, Plot.FASE, 5, LaFaseQueQuitaron.CHOICE, 13_200);
        shot(mc, "tres", "choice", 20, 5.4, 2.8, -4.4);
        ask(mc, "ultima", Cast.NADIR, false);
        at(mc, Plot.FASE, 5, LaFaseQueQuitaron.DUEL, 13_200);
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            p.setGameMode(GameType.SURVIVAL); // a quien está en creativo no le pega
            p.setInvulnerable(true);
            p.connection.teleport(spot.x, spot.y, spot.z - 2, 0, 8);
        }));
        ClientCheck.when(() -> look().endsWith("/falls"), WAIT, () -> ClientCheck.view(mc, spot.add(5.4, 4.6, -3), spot), 1);
        ClientCheck.then(2, () -> ClientCheck.photo(mc, "trama-duelo"));
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            p.setInvulnerable(false);
            p.setGameMode(GameType.CREATIVE);
            p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8);
            Plots.jump(p, Plot.FASE, 1); // lo que queda en la Tarjeta
            Plot.FASE.state(NenCapabilityProvider.get(p)).note(LaFaseQueQuitaron.NUMBER, 173);
            NenCapabilityProvider.sync(p);
        }));
        ClientCheck.then(8, () -> { });
        ClientCheck.screen(mc, "tarjeta-numero", () -> new HunterCardScreen().at(0));
        ClientCheck.then(1, () -> ClientCheck.server(p -> Plot.FASE.state(NenCapabilityProvider.get(p)).note(LaFaseQueQuitaron.NUMBER, 0)));
    }

    private static void voz(Minecraft mc) {
        // I: la centralita, las preguntas y quien se ha perdido
        ClientCheck.then(4, () -> {
            mc.setScreen(null);
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                StoryDialogue.clear(p);
                StoryChoices.clear(p);
                p.serverLevel().setDayTime(6_000);
                Plots.jump(p, Plot.VOZ, 1);
                Lost.begin(p, Caller.NICO, LostState.Trouble.NONE, true);
            });
        });
        ClientCheck.when(() -> mc.screen instanceof StoryChoiceScreen, WAIT, () -> { }, 90);
        ClientCheck.then(1, () -> ClientCheck.photo(mc, "gui-trama-llamada"));
        for (int i = 0; i < Lost.QUESTIONS; i++) { // la segunda de cada vez: cuánto ha andado, y lo que viene detrás
            ClientCheck.when(() -> mc.screen instanceof StoryChoiceScreen, WAIT, () -> mc.screen.keyPressed(GLFW.GLFW_KEY_2, 0, 0), 4);
            ClientCheck.then(2, () -> ClientCheck.server(Speech::hurry));
        }
        ClientCheck.when(() -> look().startsWith("found/"), WAIT, () -> ClientCheck.view(mc, there.add(2.6, 1.9, -3.4), there.add(0, 0.7, 0)), 20);
        ClientCheck.then(30, () -> ClientCheck.photo(mc, "trama-nico"));
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        ClientCheck.then(1, () -> ClientCheck.inside(mc));
        ClientCheck.then(40, () -> ClientCheck.photo(mc, "trama-cobertura"));
        ClientCheck.screen(mc, "centralita", () -> new LostScreen(null));
        // II
        at(mc, Plot.VOZ, 2, LaVoz.CAMP, 6_000);
        shot(mc, "hoguera", "", 30, 4.6, 4.2, -6.8);
        // III
        at(mc, Plot.VOZ, 3, LaVoz.ROOM, 13_200);
        shot(mc, "dos-platos", "", 30, 0.6, 2.2, -7.4);
        ClientCheck.screen(mc, "trama-mapa", PlotMapScreen::new);
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            MapSheet sheet = new MapSheet(Plot.VOZ.state(NenCapabilityProvider.get(p)).note(LaVoz.SEED));
            StoryDialogue.clear(p);
            p.connection.teleport(spot.x, spot.y, spot.z - 2.5, 0, 8);
            Plots.handle(p, "hole:" + sheet.asked(0));
            Plots.handle(p, "hole:" + (sheet.asked(1) + 1) % MapSheet.HOLES);
        }));
        ClientCheck.then(8, () -> { });
        ClientCheck.screen(mc, "trama-mapa-falla", PlotMapScreen::new);
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        // IV
        at(mc, Plot.VOZ, 4, LaVoz.EYES, 18_000);
        ClientCheck.when(() -> look().endsWith("/stares"), WAIT, () -> ClientCheck.inside(mc), 30);
        ClientCheck.then(1, () -> ClientCheck.server(p -> { // de cara y a cinco pasos, con el Gyo
            if (!(Plots.of(p) instanceof Stare it) || it.eye() == null) return;
            Vec3 eye = it.eye();
            NenCapabilityProvider.get(p).setGyoActiveTicks(400);
            p.connection.teleport(eye.x, p.getY(), eye.z - 5, 0, 4);
        }));
        ClientCheck.then(44, () -> ClientCheck.photo(mc, "trama-mirada"));
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            NenCapabilityProvider.get(p).setGyoActiveTicks(0);
            p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8);
        }));
        // V
        at(mc, Plot.VOZ, 5, LaVoz.HOUSE, 6_000);
        shot(mc, "cuarto", "talks", 20, 0.3, 2.3, -2.2);
        ClientCheck.then(1, () -> ClientCheck.view(mc, spot.add(7.5, 4.6, -9), spot.add(0, 1.4, 0)));
        ClientCheck.then(4, () -> ClientCheck.photo(mc, "trama-casa-nora"));
        ClientCheck.then(1, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                Scene it = Plots.of(p);
                if (it == null || it.one(Cast.NORA) == null) ClientCheck.error("No está Nora en su casa");
                else it.talk(p, it.one(Cast.NORA));
            });
        });
        ClientCheck.when(() -> mc.screen instanceof StoryChoiceScreen, WAIT, () -> { }, 90); // antes cuenta lo suyo
        ClientCheck.then(1, () -> ClientCheck.photo(mc, "gui-trama-contarlo"));
        ClientCheck.then(1, () -> mc.setScreen(null));
        at(mc, Plot.VOZ, 5, LaVoz.WALK, 6_000);
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.connection.teleport(spot.x + 1.5, spot.y, spot.z - 7.5, 0, 8))); // solo anda si se va con ella
        ClientCheck.then(1, () -> ClientCheck.view(mc, spot.add(10, 5.5, -25), spot.add(-1, 1, -11)));
        ClientCheck.then(70, () -> ClientCheck.photo(mc, "trama-paseo"));
        ClientCheck.then(1, () -> ClientCheck.view(mc, spot.add(4, 2.4, -27), spot.add(0, 1, -31)));
        ClientCheck.then(4, () -> ClientCheck.photo(mc, "trama-mesa-fuera"));
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        at(mc, Plot.VOZ, 5, LaVoz.COUNT, 13_200);
        ClientCheck.when(() -> look().endsWith("/counts"), WAIT, () -> ClientCheck.inside(mc), 1);
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 180, 0))); // de espaldas a la puerta
        ClientCheck.then(175, () -> ClientCheck.view(mc, spot.add(3.4, 2.4, -14), spot.add(0, 1, -5)));
        ClientCheck.then(4, () -> ClientCheck.photo(mc, "trama-cuenta"));
        // Lo que queda
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            INenCapability cap = NenCapabilityProvider.get(p);
            StoryDialogue.clear(p);
            Plots.jump(p, Plot.VOZ, Plot.CHAPTERS);
            Plots.rest(p, Plot.VOZ);
            Plot.VOZ.state(cap).note(LaVoz.END, 2);
            NenCapabilityProvider.sync(p);
        }));
        ClientCheck.then(8, () -> { });
        ClientCheck.screen(mc, "centralita-despues", () -> new LostScreen(null));
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            Plots.jump(p, Plot.VOZ, 1);
            Plot.VOZ.state(NenCapabilityProvider.get(p)).note(LaVoz.END, 0);
            NenCapabilityProvider.sync(p);
        }));
    }

    private static void nombre(Minecraft mc) {
        // I: la hoguera, el reparto, la casa de empeños con la barra de la alarma y el cartel de broma
        at(mc, Plot.NOMBRE, 1, ElNombre.MEET, 13_200);
        shot(mc, "loma", ElNombre.MEET, 20, 3.4, 2.1, -4.4);
        asks(mc, "reparto", Cast.DALIA);
        at(mc, Plot.NOMBRE, 1, ElNombre.PAWN, 13_200);
        ClientCheck.then(1, () -> ClientCheck.server(p -> sign(p, Signature.CORONA, 0)));
        shot(mc, "empenos", "in", 20, () -> spot.add(4.3, 2.5, -4.3), () -> spot.add(-1, 0.6, 1.4));
        ClientCheck.then(1, () -> {
            ClientCheck.inside(mc);
            ClientNenData.setAlarm(new AlarmPacket(62, true, -1));
        });
        ClientCheck.then(6, () -> ClientCheck.photo(mc, "trama-alarma"));
        ClientCheck.then(1, () -> ClientNenData.setAlarm(null));
        ClientCheck.screen(mc, "trama-cartel-broma", PlotPosterScreen::new);
        // II
        at(mc, Plot.NOMBRE, 2, ElNombre.CHAMBER, 6_000);
        shot(mc, "tres-candados", "told", 20, () -> spot.add(-5, 3.4, -5), () -> spot.add(1, 0.6, 1.5));
        asks(mc, "tres-preguntas", Cast.REMEDIOS);
        // III
        at(mc, Plot.NOMBRE, 3, ElNombre.DOUBT, 13_200);
        shot(mc, "nadie-mira", ElNombre.DOUBT, 20, 3.8, 2.3, -4.8);
        at(mc, Plot.NOMBRE, 3, ElNombre.PAPERS, 18_000);
        shot(mc, "aduana", "in", 20, () -> spot.add(0, 2.3, -7.4), () -> spot.add(0, 0.9, 0));
        ClientCheck.then(1, () -> ClientCheck.view(mc, spot.add(2.8, 2.2, -6.6), spot.add(5.6, 0.9, -3.4)));
        ClientCheck.then(4, () -> ClientCheck.photo(mc, "trama-aduana-sala"));
        // IV
        at(mc, Plot.NOMBRE, 4, ElNombre.BAIT, 13_200);
        shot(mc, "cebo", "talks", 20, 4.4, 2.6, -10.5);
        at(mc, Plot.NOMBRE, 4, ElNombre.NIGHT, 18_000);
        shot(mc, "cuatro-ventanas", "waits", 20, () -> spot.add(-4, 2.5, -4), () -> spot.add(0.8, 0.8, 1));
        // V
        at(mc, Plot.NOMBRE, 5, ElNombre.TRUTH, 13_200);
        shot(mc, "dalia-cara", ElNombre.TRUTH, 20, () -> spot.add(2, 1.7, 0.6), () -> spot.add(0.6, 1.3, 3.2));
        asks(mc, "el-nombre", Cast.DALIA_CARA);
        at(mc, Plot.NOMBRE, 5, ElNombre.LAST, 18_000);
        shot(mc, "tres-candados-guardia", "in", 20, () -> spot.add(-5, 3.4, -5), () -> spot.add(1, 0.6, 1.5));
        at(mc, Plot.NOMBRE, 5, ElNombre.FIRES, 13_200);
        shot(mc, "siete-fuegos", "run", 30, 7, 6.5, -15);
        // Lo que queda
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            StoryDialogue.clear(p);
            Plots.jump(p, Plot.NOMBRE, Plot.CHAPTERS);
            Plots.rest(p, Plot.NOMBRE);
            sign(p, Signature.CORONA, 1);
        }));
        ClientCheck.then(8, () -> { });
        ClientCheck.screen(mc, "golpe", () -> new HeistScreen(null));
        ClientCheck.then(1, () -> ClientCheck.server(Chaser::come));
        ClientCheck.when(() -> chased().equals("asks"), WAIT, () -> ClientCheck.inside(mc), 1);
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            StoryDialogue.clear(p);
            CastEntity who = Chaser.of(p) == null ? null : Chaser.of(p).one(Cast.PERSEGUIDOR);
            if (who == null) ClientCheck.error("No viene nadie a por quien se quedó el nombre");
            else Chaser.of(p).talk(p, who);
        }));
        ClientCheck.when(() -> mc.screen instanceof StoryChoiceScreen, WAIT, () -> { }, 60);
        ClientCheck.then(1, () -> ClientCheck.photo(mc, "gui-trama-perseguidor"));
        ClientCheck.then(1, () -> mc.setScreen(null));
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            Plots.jump(p, Plot.NOMBRE, 1);
            sign(p, Signature.CORONA, 0);
        }));
    }

    private static void caja(Minecraft mc) {
        // I: el campamento, y la primera galería como la ve quien se para, con su panel
        at(mc, Plot.CAJA, 1, SiempreLlegaAntes.MEET, 1_000);
        shot(mc, "tumba-campamento", "out", 20, () -> spot.add(-2.4, 3.2, -9.6), () -> spot.add(3.6, 0.8, -1.4));
        asks(mc, "gafas", Cast.OSVALDO_HOY);
        at(mc, Plot.CAJA, 1, SiempreLlegaAntes.FIRST, 1_000);
        stands(2.5, 5.5, 22);
        ClientCheck.then(50, () -> ClientCheck.photo(mc, "trama-tumba-losas"));
        // II: los papeles que ha dejado alguien
        at(mc, Plot.CAJA, 2, SiempreLlegaAntes.SECOND, 1_000);
        shot(mc, "tumba-papeles", "out", 20, () -> in(2.2, 1.8, 15.2), () -> in(5, 1.3, 16.2));
        // III: el panadero y la bola, que salió cuadrada
        at(mc, Plot.CAJA, 3, SiempreLlegaAntes.RACE, 1_000);
        shot(mc, "temprano", "meets", 20, () -> spot.add(-1.2, 1.9, -4.2), () -> spot.add(1, 1, -0.8));
        stands(8.5, 23.5, 10);
        ClientCheck.when(() -> tomb != null && Math.abs(Math.floorMod(tomb.age(), TombPlan.CYCLE) - TombPlan.SLIDES - 12) < 5, WAIT, () -> ClientCheck.photo(mc, "trama-tumba-bola"), 1);
        // IV: la mesa de los papeles, y la panadería
        at(mc, Plot.CAJA, 4, SiempreLlegaAntes.LETTER, 1_000);
        shot(mc, "tumba-mesa", "", 20, 3.2, 2.4, -4.6);
        ClientCheck.screen(mc, "trama-letras", PlotLetterScreen::new);
        ClientCheck.screen(mc, "trama-letras-no", () -> new PlotLetterScreen().missed(1));
        at(mc, Plot.CAJA, 4, SiempreLlegaAntes.HOUSE, 1_000);
        shot(mc, "panaderia", "out", 20, () -> spot.add(-3.4, 2.6, -6.4), () -> spot.add(3.4, 0.9, -3));
        stands(2.5, 14.5, 10);
        ClientCheck.then(50, () -> ClientCheck.photo(mc, "trama-tumba-dardos"));
        // V: la caja, la carta, lo que se elige y las dos últimas
        at(mc, Plot.CAJA, 5, SiempreLlegaAntes.FIFTH, 1_000);
        shot(mc, "tumba-caja", "out", 20, () -> spot.add(0.6, 2, -6.4), () -> spot.add(0.8, 0.8, -1));
        ClientCheck.screen(mc, "trama-carta", PlotBoxScreen::new);
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            Plot.CAJA.state(NenCapabilityProvider.get(p)).note(Crypt.KEY, 1);
            Plot.CAJA.state(NenCapabilityProvider.get(p)).note("read", 1);
        }));
        asks(mc, "la-caja", Cast.OSVALDO_GAFAS);
        at(mc, Plot.CAJA, 5, SiempreLlegaAntes.SIXTH, 1_000);
        shot(mc, "tumba-los-tres", "out", 20, () -> in(8.5, 2, 12.6), () -> in(8.5, 1, 7));
        at(mc, Plot.CAJA, 5, SiempreLlegaAntes.OWN, 1_000);
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            if (Plots.of(p) instanceof OwnTomb it) for (int[] c : new int[][] {{1, 2}, {2, 3}, {3, 2}, {0, 5}, {2, 6}}) it.tomb.touch(p, it.tile(c[0], c[1]));
        }));
        stands(2.5, 5.5, 26);
        ClientCheck.then(30, () -> ClientCheck.photo(mc, "trama-tumba-propia"));
        // Las de cada día: el mapa a medias, entero, y la puerta
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            StoryDialogue.clear(p);
            Plots.jump(p, Plot.CAJA, Plot.CHAPTERS);
            Plots.rest(p, Plot.CAJA);
            SiempreLlegaAntes.finished(NenCapabilityProvider.get(p));
            p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8);
            Tombs.begin(p, BlockPos.containing(spot), 4, 3);
        }));
        ClientCheck.then(20, () -> { });
        ClientCheck.screen(mc, "tumba", () -> new TombScreen(null));
        ClientCheck.then(1, () -> ClientCheck.server(Tombs::found));
        ClientCheck.then(10, () -> ClientCheck.inside(mc));
        ClientCheck.then(20, () -> ClientCheck.photo(mc, "trama-tumba-puerta"));
        ClientCheck.screen(mc, "tumba-entera", () -> new TombScreen(null));
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            StoryDialogue.clear(p);
            Tombs.close(p);
            Plots.jump(p, Plot.CAJA, 1);
            p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8);
        }));
    }

    private static void cuenta(Minecraft mc) {
        // I: la carpa, el aura atascada como la ve quien mira con el Gyo, y el libro delante de quien miente
        at(mc, Plot.CUENTA, 1, LaMismaCuenta.FIRST, 1_000);
        shot(mc, "consulta", "sick", 20, -2.6, 2.1, -6.2);
        ClientCheck.screen(mc, "consulta-mira", () -> new ClinicScreen(null, 1));
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            StoryDialogue.clear(p);
            p.connection.teleport(spot.x + 1.5, spot.y, spot.z - 1.5, 30, 8);
            NenCapabilityProvider.get(p).setGyoActiveTicks(200);
        }));
        shot(mc, "consulta-gyo", "sick", 24, 0.4, 1.8, -2.4);
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            Clinic.handle(p, "hear:0");
            Clinic.handle(p, "ask:0");
        }));
        ClientCheck.then(20, () -> { });
        ClientCheck.screen(mc, "consulta-miente", () -> new ClinicScreen(null, 0).showing(Ill.CARBONILLA));
        shot(mc, "consulta-esconde", "sick", 10, () -> spot.add(-0.9, 1.6, -1.4), () -> spot.add(-2.6, 0.4, 1.2));
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8)));
        // II: la fiesta, y coger una mano
        at(mc, Plot.CUENTA, 2, LaMismaCuenta.VILLAGE, 11_000);
        shot(mc, "fiesta", "", 20, -3.8, 2.9, -6.6);
        ClientCheck.screen(mc, "trama-pulso", () -> new PlotPulseScreen(0));
        // III: la libreta
        at(mc, Plot.CUENTA, 3, LaMismaCuenta.LEDGER, 1_000);
        ClientCheck.screen(mc, "trama-libreta", () -> new PlotLedgerScreen().picking(0));
        // IV: la clínica cerrada, y la primera hoja de la lista
        at(mc, Plot.CUENTA, 4, LaMismaCuenta.WAITING, 14_000);
        shot(mc, "clinica", "", 20, -3.4, 2.4, -6.8);
        at(mc, Plot.CUENTA, 4, LaMismaCuenta.LIST, 14_000);
        asks(mc, "lista", Cast.LAZARO);
        // V: los seis remedios, la niña del banco, lo que se elige y la noche
        at(mc, Plot.CUENTA, 5, LaMismaCuenta.LAST, 14_000);
        shot(mc, "once", LaMismaCuenta.LAST, 20, () -> spot.add(-1.8, 1.9, -4.8), () -> spot.add(0, 0.6, -1));
        ClientCheck.screen(mc, "trama-remedios", PlotDosesScreen::new);
        at(mc, Plot.CUENTA, 5, LaMismaCuenta.GIRL, 14_000);
        shot(mc, "mina", LaMismaCuenta.GIRL, 20, () -> spot.add(0.6, 1.7, -7.4), () -> spot.add(2.6, 0.8, -4));
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            Plot.CUENTA.state(NenCapabilityProvider.get(p)).note(LaMismaCuenta.FELT, 1);
            NenCapabilityProvider.sync(p);
        }));
        asks(mc, "lazaro", Cast.MINA);
        at(mc, Plot.CUENTA, 5, LaMismaCuenta.NIGHT, 18_000);
        ClientCheck.screen(mc, "trama-noche", () -> new PlotPulseScreen(0));
        // Las de cada día, con el cuaderno de Lázaro: la carpa, su hoja en el Teléfono y alguien con prisa
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            StoryDialogue.clear(p);
            Plots.jump(p, Plot.CUENTA, Plot.CHAPTERS);
            Plots.rest(p, Plot.CUENTA);
            LaMismaCuenta.finished(NenCapabilityProvider.get(p));
            Clinic.close(p);
            p.serverLevel().setDayTime(1_000);
            p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8);
        }));
        ClientCheck.then(10, () -> ClientCheck.inside(mc));
        ClientCheck.screen(mc, "consulta-pedir", () -> new ClinicScreen(null, ClinicScreen.NOBODY));
        ClientCheck.then(1, () -> ClientCheck.server(p -> Clinic.begin(p, BlockPos.containing(spot), Clinic.draw(RandomSource.create(5), 3, true))));
        ClientCheck.then(60, () -> ClientCheck.view(mc, spot.add(2.8, 2.1, -6.2), spot.add(0, 0.9, 0)));
        ClientCheck.then(6, () -> ClientCheck.photo(mc, "trama-consulta-dia"));
        ClientCheck.screen(mc, "consulta-cuaderno", () -> new ClinicScreen(null, 0));
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            StoryDialogue.clear(p);
            Clinic.close(p);
            Plots.jump(p, Plot.CUENTA, 1);
            p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8);
        }));
    }

    /** Ese punto de la tumba que haya puesta, contado como en su plano. */
    private static Vec3 in(double x, double y, double z) { return tomb == null ? spot : tomb.world(x, y, z); }

    /** Le planta ahí dentro, mirando un poco hacia abajo, y la cámara en sus ojos: lo del panel y lo que se nota solo sale a quien está dentro. */
    private static void stands(double x, double z, int pitch) {
        ClientCheck.then(1, () -> ClientCheck.server(p -> {
            StoryDialogue.clear(p);
            if (!(Plots.of(p) instanceof Crypt it)) return;
            Vec3 to = it.tomb.stand(x, z);
            p.connection.teleport(to.x, to.y, to.z, it.tomb.yaw(x > 5.5 ? Direction.NORTH : Direction.SOUTH), pitch);
        }));
        ClientCheck.then(8, () -> ClientCheck.inside(Minecraft.getInstance()));
    }

    private static String chased() {
        ClientCheck.server(p -> now = Chaser.of(p) == null ? "" : Chaser.of(p).phase());
        return now;
    }

    private static void sign(ServerPlayer p, Signature with, int end) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Plot.NOMBRE.state(cap).note(ElNombre.SIGN, 1 + with.ordinal());
        Plot.NOMBRE.state(cap).note(ElNombre.END, end);
        NenCapabilityProvider.sync(p);
    }

    /** Como si hubiera acabado así. */
    private static void after(ServerPlayer p, int end) {
        Plots.jump(p, 1);
        Plot.CARTEL.state(NenCapabilityProvider.get(p)).note(CartelEnBlanco.END, end);
        NenCapabilityProvider.sync(p);
    }

    // ── Lo que comparten ──────────────────────────────────────────────────────

    /** Le pone en esa parte, con todo ahí delante. */
    private static void at(Minecraft mc, Plot plot, int chapter, String beat, int hour) {
        ClientCheck.then(4, () -> {
            mc.setScreen(null);
            ClientCheck.server(p -> {
                StoryDialogue.clear(p);
                StoryChoices.clear(p);
                p.serverLevel().setDayTime(hour);
                Plots.jump(p, plot, chapter);
                if (plot == Plot.CAJA || plot == Plot.CUENTA) { // lo que solo pasa al empezar: quién está en las camas, y la llave de antes, fuera
                    p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(48), e -> !(e instanceof CastEntity)).forEach(Mob::discard);
                    plot.script.begin(p, plot.state(NenCapabilityProvider.get(p)), chapter);
                    StoryDialogue.clear(p);
                }
                if (!p.blockPosition().closerThan(BlockPos.containing(spot), AHEAD + 6) || p.getZ() > spot.z - 1) p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8); // se ha quedado dentro de algo
                if (!plot.state(NenCapabilityProvider.get(p)).is(beat)) Plots.go(p, plot, beat);
            });
        });
        ClientCheck.when(() -> look().startsWith(beat + "/"), WAIT, () -> mc.gui.getChat().clearMessages(false), 6);
    }

    /** Pregunta al servidor por dónde va, y contesta con lo último que dijo. */
    private static String look() {
        ClientCheck.server(p -> {
            Scene it = Plots.of(p);
            if (Lost.scene(p) != null) { // a quien se busca, aunque la trama no tenga sitio
                there = Vec3.atBottomCenterOf(Lost.scene(p).center());
                now = "found/";
                return;
            }
            if (it != null && !it.covers(Plot.of(NenCapabilityProvider.get(p)).state(NenCapabilityProvider.get(p)).beat())) it = null; // la de antes, que aún no se ha recogido
            tomb = it instanceof Crypt c ? c.tomb : null;
            if (it instanceof LongNight n) there = n.hunter().position();
            else if (it instanceof Corral c && c.beast() != null) there = c.beast().position();
            now = it == null ? "" : Plot.of(NenCapabilityProvider.get(p)).state(NenCapabilityProvider.get(p)).beat() + "/" + it.phase() + (it instanceof LastFire f && f.field().isDanger(p.position(), 8) ? "/falls" : "");
        });
        return now;
    }

    private static void shot(Minecraft mc, String name, String phase, int wait, double x, double y, double z) { shot(mc, name, phase, wait, () -> spot.add(x, y, z), () -> spot.add(0, 0.9, 0)); }

    private static void shot(Minecraft mc, String name, String phase, int wait, Supplier<Vec3> eye, Supplier<Vec3> to) {
        ClientCheck.when(() -> look().endsWith("/" + phase), WAIT, () -> ClientCheck.view(mc, eye.get(), to.get()), 1);
        ClientCheck.then(wait, () -> ClientCheck.photo(mc, "trama-" + name));
    }

    /** Lo mismo, a quien antes de preguntar tiene algo que contar. */
    private static void asks(Minecraft mc, String name, Cast who) {
        ClientCheck.then(2, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                Scene it = Plots.of(p);
                if (it == null || it.one(who) == null) ClientCheck.error("No está " + who + " para " + name);
                else it.talk(p, it.one(who));
            });
        });
        ClientCheck.when(() -> mc.screen instanceof StoryChoiceScreen, WAIT, () -> { }, 120);
        ClientCheck.then(1, () -> ClientCheck.photo(mc, "gui-trama-" + name));
        ClientCheck.then(1, () -> mc.setScreen(null));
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
