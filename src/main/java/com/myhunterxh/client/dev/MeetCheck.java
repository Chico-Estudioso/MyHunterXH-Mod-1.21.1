package com.myhunterxh.client.dev;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.client.screen.StoryChoiceScreen;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.LeorioErrand;
import com.myhunterxh.mentor.meet.MeetState;
import com.myhunterxh.mentor.meet.Meeting;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.phone.Compass;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Los instructores que piden algo, cada uno en su sitio. Uno nuevo es una línea en {@link #plan}. */
final class MeetCheck {

    private static final int AHEAD = 9, WAIT = 600;

    private static GameType before;
    private static Vec3 spot;
    /** Quién está puesto y dónde, contado por el servidor. */
    private static volatile String now = "";
    private static volatile Vec3 there = Vec3.ZERO;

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
        shot(mc, Teacher.SHIZUKU, 13_200, 5.4, 3.4, 5.4);
        ClientCheck.then(4, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                NenCapabilityProvider.get(p).meet().clear();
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

    /** Quién está ahí delante, o "" si aún no hay nadie. */
    private static String look() {
        ClientCheck.server(p -> {
            Meeting it = Meetings.of(p);
            boolean here = it != null && it.host() != null;
            if (here) there = it.host().position();
            now = here ? it.teacher.id : "";
        });
        return now;
    }

    /** En su sitio, desde ahí respecto a él. */
    private static void shot(Minecraft mc, Teacher who, int hour, double x, double y, double z) {
        ClientCheck.then(4, () -> {
            mc.setScreen(null);
            ClientCheck.server(p -> {
                StoryDialogue.clear(p);
                StoryChoices.clear(p);
                p.serverLevel().setDayTime(hour);
                p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8);
                Meetings.jump(p, who);
            });
        });
        ClientCheck.when(() -> look().equals(who.id), WAIT, () -> {
            mc.gui.getChat().clearMessages(false);
            ClientCheck.view(mc, there.add(x, y, z), there.add(0, 0.9, 0));
        }, 20);
        ClientCheck.then(20, () -> ClientCheck.photo(mc, "encargo-" + who.id));
        ClientCheck.then(1, () -> ClientCheck.inside(mc));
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
