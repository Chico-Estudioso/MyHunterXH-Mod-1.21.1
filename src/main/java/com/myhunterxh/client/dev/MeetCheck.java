package com.myhunterxh.client.dev;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.client.screen.StoryChoiceScreen;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.GingErrand;
import com.myhunterxh.mentor.meet.KomonrraErrand;
import com.myhunterxh.mentor.meet.LeorioErrand;
import com.myhunterxh.mentor.meet.MeetState;
import com.myhunterxh.mentor.meet.Meeting;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.mentor.meet.QuilateErrand;
import com.myhunterxh.mentor.meet.Reunion;
import com.myhunterxh.mentor.post.Affair;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/** Los instructores que piden algo, cada uno en su sitio. Uno nuevo es una línea en {@link #plan}. */
final class MeetCheck {

    /** {@code APART}: cada uno en suelo limpio, lejos de lo que haya dejado el de antes. */
    private static final int AHEAD = 9, FAR = 16, WAIT = 600, APART = 96;

    private static GameType before;
    private static Vec3 spot;
    /** Quién está puesto y dónde, contado por el servidor. */
    private static volatile String now = "";
    private static volatile Vec3 there = Vec3.ZERO;
    /** ¿Están ya los dos? */
    private static volatile boolean whole;

    private MeetCheck() {}

    static void plan(Minecraft mc) {
        ClientCheck.then(4, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                before = p.gameMode.getGameModeForPlayer();
                p.setGameMode(GameType.CREATIVE); // que nadie se mueva por él
                p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(100)).forEach(Mob::discard);
                p.moveTo(p.getX(), p.getY(), p.getZ(), 0, 8);
                Bounties.pin(p, p.blockPosition().south(AHEAD));
                spot = Vec3.atBottomCenterOf(p.blockPosition().south(AHEAD));
            });
        });
        shot(mc, Teacher.GON, 6_000, 4.6, 3, -4.2);
        shot(mc, Teacher.KILLUA, 6_000, 4.6, 0.6, -2.8);
        shot(mc, Teacher.LEORIO, 6_000, 4.4, 3, 9);
        ask(mc, Teacher.LEORIO, () -> ClientCheck.server(p -> { // ya ha preguntado a los cuatro
            MeetState s = NenCapabilityProvider.get(p).meet();
            StoryDialogue.clear(p);
            s.step(MeetState.Step.ASKED);
            s.aim("ask", LeorioErrand.QUEUE);
            s.setHave(LeorioErrand.QUEUE);
            greet(p);
        }));
        shot(mc, Teacher.KURAPIKA, 13_200, 2.6, 2, 3.6);
        shot(mc, Teacher.PAIRO, 13_200, 5.4, 6.4, -5.6);
        shot(mc, Teacher.ILLUMI, 18_000, 1.6, 0.6, 5.4);
        ask(mc, Teacher.ILLUMI, () -> { }); // habla él
        shot(mc, Teacher.SHIZUKU, 13_200, -5.6, 2.8, 2.6);
        shot(mc, Teacher.BISCUIT, "", 6_000, s -> { }, new Vec3(4, 3.2, 6.5), new Vec3(4.5, 0.8, -1), 20);
        shot(mc, Teacher.KORTOPI, "", 6_000, s -> asked(s, "real", 1), new Vec3(4.5, 4.8, -4), new Vec3(0, 0.4, 5), 20);
        shot(mc, Teacher.MOREL, "", 18_000, s -> asked(s, "light", 10), new Vec3(7.5, 3.4, 1), new Vec3(0, 1.3, 4.6), 130); // que les dé tiempo a salir
        shot(mc, Teacher.GING, "-nota", 13_200, s -> { }, new Vec3(1.4, 2.2, 4.6), new Vec3(1, 0.7, 0), 20);
        shot(mc, Teacher.GING, "", 13_200, s -> asked(s, "find", 1), new Vec3(3.2, 1.2, 5.2), new Vec3(0, 0.6, 0.6), 20);
        shot(mc, Teacher.MACHI, "", 6_000, s -> asked(s, "hold", 12), new Vec3(-3.6, 2.1, -2.4), new Vec3(-0.5, 0.8, 0.1), 20);
        shot(mc, Teacher.KALLUTO, 6_000, 1.8, 1.7, -3.4);
        shot(mc, Teacher.NOBUNAGA, "", 6_000, s -> asked(s, "enter", 3), new Vec3(4.4, 3.4, -5), new Vec3(0, 0.3, 0), 20);
        shot(mc, Teacher.MELODY, 13_200, 2.2, 1.2, -3.8);
        shot(mc, Teacher.KOMONRRA, "", 6_000, s -> {
            asked(s, "tired", 3);
            for (int i = 0; i < 5; i++) if (KomonrraErrand.isTired(s, i)) s.mark(i);
        }, new Vec3(0.6, 2, -4.6), new Vec3(0.9, 0.7, 0), 20);
        shot(mc, Teacher.KUIN_LILA, 6_000, 3.4, 1.5, -4.2);
        shot(mc, Teacher.PORPORONCHO_SHARP, 6_000, 2, 1.7, -3.6);
        shot(mc, Teacher.QUILATE, 6_000, 2.2, 1.7, -3.4);
        ask(mc, Teacher.QUILATE, () -> ClientCheck.server(p -> { // lo que le preguntan en la calle
            StoryDialogue.clear(p);
            asked(NenCapabilityProvider.get(p).meet(), "pay", 1);
            NenCapabilityProvider.get(p).addJenny(5_000);
            if (Meetings.of(p) instanceof QuilateErrand it) it.talk(p, it.owed());
        }));
        shot(mc, Teacher.VIRSICAL, 6_000, 2, 1.7, -3.4);
        shot(mc, Teacher.RONOBAN, "", 6_000, s -> asked(s, "scraps", 8), new Vec3(3, 3.6, -3.4), new Vec3(-2, 0.4, 4), 60); // que le dé tiempo a andar
        shot(mc, Teacher.SOSTA, "", 6_000, s -> asked(s, "free", 1), new Vec3(1.8, 1.9, -4.6), new Vec3(0, 1, -1), 20);
        shot(mc, Teacher.INFERNAL, "", 18_000, s -> asked(s, "light", 3), new Vec3(3.6, 2.6, -6), new Vec3(0, 0.9, 1), 20);
        for (Affair a : Affair.values()) scene(mc, a);
        ClientCheck.then(4, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                NenCapabilityProvider.get(p).meet().clear();
                NenCapabilityProvider.get(p).post().clear();
                NenCapabilityProvider.sync(p);
                Compass.forget(p);
                StoryDialogue.clear(p);
                StoryChoices.clear(p);
                Bounties.pin(p, null);
                p.setGameMode(before);
                p.serverLevel().setDayTime(3_000);
            });
        });
        ClientCheck.then(10, () -> mc.gui.getChat().clearMessages(false));
    }

    /** El siguiente, en suelo limpio. */
    private static void apart(ServerPlayer p) {
        spot = spot.add(APART, 0, 0);
        Bounties.pin(p, BlockPos.containing(spot));
    }

    /** Quién está ahí delante, o "" si aún no hay nadie. */
    private static String look() {
        ClientCheck.server(p -> {
            Meeting it = Meetings.of(p);
            Vec3 at = it == null ? null : it.host() != null ? it.host().position() : it instanceof GingErrand camp && camp.note() != null ? Vec3.atBottomCenterOf(camp.note()) : null;
            boolean here = at != null && at.closerThan(spot, APART / 2); // y no donde estaba el de antes
            if (here) there = at;
            now = here ? it.teacher.id : "";
        });
        return now;
    }

    /** En su sitio, desde ahí respecto a él. */
    private static void shot(Minecraft mc, Teacher who, int hour, double x, double y, double z) { shot(mc, who, "", hour, s -> { }, new Vec3(x, y, z), new Vec3(0, 0.9, 0), 20); }

    /** Su encargo ya en marcha. */
    private static void asked(MeetState s, String goal, int need) {
        s.step(MeetState.Step.ASKED);
        s.aim(goal, need);
    }

    /** Lo mismo, dejándolo antes como haga falta y mirando a otro punto. */
    private static void shot(Minecraft mc, Teacher who, String tail, int hour, Consumer<MeetState> first, Vec3 eye, Vec3 to, int wait) {
        ClientCheck.then(4, () -> {
            mc.setScreen(null);
            ClientCheck.server(p -> {
                StoryDialogue.clear(p);
                StoryChoices.clear(p);
                p.serverLevel().setDayTime(hour);
                apart(p);
                p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8);
                Meetings.jump(p, who);
                first.accept(NenCapabilityProvider.get(p).meet());
            });
        });
        ClientCheck.when(() -> look().equals(who.id), WAIT, () -> {
            mc.gui.getChat().clearMessages(false);
            ClientCheck.view(mc, there.add(eye), there.add(to));
        }, wait);
        ClientCheck.then(40, () -> ClientCheck.photo(mc, "encargo-" + who.id + tail));
        ClientCheck.then(1, () -> ClientCheck.inside(mc));
    }

    /** El final de un asunto, con quien tiene que estar. A Uvogin hay que esperarle a que salga de la consola. */
    private static void scene(Minecraft mc, Affair a) {
        ClientCheck.then(4, () -> {
            mc.setScreen(null);
            whole = false;
            ClientCheck.server(p -> {
                StoryDialogue.clear(p);
                StoryChoices.clear(p);
                p.serverLevel().setDayTime(6_000);
                apart(p);
                p.connection.teleport(spot.x, spot.y, spot.z - FAR, 0, 8); // de lejos, quien viene ya está allí
                NenCapabilityProvider.get(p).post().go(a, Affair.TRIPS);
                Meetings.jump(p, a);
            });
        });
        ClientCheck.when(() -> look().equals(a.host.id), WAIT, () -> ClientCheck.view(mc, there.add(2.6, 1.9, -3.6), there.add(0, 1, 0)), 20);
        ClientCheck.when(() -> isWhole(a), WAIT, () -> mc.gui.getChat().clearMessages(false), 20);
        ClientCheck.then(1, () -> ClientCheck.photo(mc, "asunto-" + a.id()));
        ClientCheck.then(1, () -> ClientCheck.inside(mc));
    }

    private static boolean isWhole(Affair a) {
        ClientCheck.server(p -> whole = a.guest() == null || Meetings.of(p) instanceof Reunion it && it.guest() != null);
        return whole;
    }

    /** Lo que pregunta. */
    private static void ask(Minecraft mc, Teacher who, Runnable first) {
        ClientCheck.then(2, first);
        ClientCheck.when(() -> mc.screen instanceof StoryChoiceScreen, WAIT, () -> { }, 60);
        ClientCheck.then(1, () -> ClientCheck.photo(mc, "gui-encargo-" + who.id));
        ClientCheck.then(1, () -> mc.setScreen(null));
    }

    private static void greet(ServerPlayer p) {
        Meeting it = Meetings.of(p);
        if (it == null) ClientCheck.error("No hay nadie a quien hablar");
        else it.greet(p);
    }
}
