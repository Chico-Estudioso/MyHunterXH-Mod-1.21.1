package com.myhunterxh.client.dev;

import com.myhunterxh.expedition.Districts.Answer;
import com.myhunterxh.giant.GiantEntity;
import com.myhunterxh.giant.GiantFight;
import com.myhunterxh.giant.GiantFight.Guard;
import com.myhunterxh.giant.GiantKind;
import com.myhunterxh.giant.GiantKind.Gesture;
import com.myhunterxh.nen.NenTechnique;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.nen.technique.Stances;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/** Kolumflower y PilarDeath en pleno combate. Cada golpe se fotografía en el tick en que cae, así que en la foto tiene que estar pegando. */
final class GiantCheck {

    private static final int AHEAD = 9, WAIT = 1200;
    /** Cuándo empieza su primer gesto. */
    private static final int FIRST = 60;

    private static volatile GiantFight now;
    private static GameType before;
    private static Vec3 home, middle;

    private GiantCheck() {}

    static void plan(Minecraft mc) {
        kolumflower(mc);
        pilarDeath(mc);
    }

    private static void kolumflower(Minecraft mc) {
        GiantKind kind = GiantKind.KOLUMFLOWER;
        begin(mc, kind);
        int roots = FIRST, thorns = roots + 63, drink = thorns + 73, sip = drink + GiantEntity.BLEND + kind.act(Gesture.DRINK).hit();
        far(mc, kind, 14, "sale");
        far(mc, kind, roots + 16, "raices-impulso");
        far(mc, kind, roots + 31, "raices");
        eyes(mc, kind, thorns + 26, "radios-aviso");
        far(mc, kind, thorns + 39, "radios");
        far(mc, kind, drink + 26, "se-abre");
        eyes(mc, kind, drink + 36, "bebe");
        server(sip - 6, p -> Stances.enter(p, NenCapabilityProvider.get(p), NenTechnique.REN));
        server(sip + 2, p -> { if (now.guard() != Guard.WIDE) ClientCheck.error("Con Ren, Kolumflower no se atraganta"); });
        far(mc, kind, sip + 24, "atragantada");
        end(mc, kind);
    }

    private static void pilarDeath(Minecraft mc) {
        GiantKind kind = GiantKind.PILARDEATH;
        begin(mc, kind);
        int sew = FIRST, pose = sew + 63, asked = pose + GiantEntity.BLEND + kind.act(Gesture.ASK_TEN).hit(), coil = asked + 71;
        far(mc, kind, 14, "sale");
        far(mc, kind, sew + 14, "puntadas-impulso");
        far(mc, kind, sew + 30, "puntadas");
        far(mc, kind, pose + 24, "postura");
        eyes(mc, kind, pose + 34, "postura");
        server(asked - 8, p -> {
            Answer want = now.asking(0);
            if (want == null) ClientCheck.error("PilarDeath no pide ninguna postura");
            else Stances.enter(p, NenCapabilityProvider.get(p), NenTechnique.valueOf(want.name()));
        });
        server(asked + 2, p -> { if (now.guard() == Guard.SHUT) ClientCheck.error("Con su misma postura no se le abre el pecho"); });
        far(mc, kind, asked + 26, "se-abre");
        far(mc, kind, coil + 22, "rosca-aviso");
        far(mc, kind, coil + 36, "rosca");
        end(mc, kind);
    }

    // ── Lo que comparten ──────────────────────────────────────────────────────

    private static void begin(Minecraft mc, GiantKind kind) {
        ClientCheck.then(5, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                before = p.gameMode.getGameModeForPlayer();
                p.setGameMode(GameType.CREATIVE); // lo que cae se ve, pero no le hace nada
                p.getAbilities().flying = false;
                p.onUpdateAbilities();
                p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(100)).forEach(Mob::discard);
                home = p.position();
                middle = Vec3.atBottomCenterOf(p.blockPosition().south(AHEAD));
                p.connection.teleport(home.x, home.y, home.z, 0, kind == GiantKind.PILARDEATH ? -34 : -18);
                Component why = GiantFight.start(p, kind, p.blockPosition().south(AHEAD));
                now = StoryEncounters.current(p) instanceof GiantFight f ? f : null;
                if (now == null) ClientCheck.error(kind.id + " no empieza: " + (why == null ? "" : why.getString()));
            });
        });
        ClientCheck.when(() -> now != null, 60, () -> { }, 1);
    }

    /** Se le deja a media vida, ruge, y después se le vence: se vuelve a dormir y el suelo se lo traga. */
    private static void end(Minecraft mc, GiantKind kind) {
        String name = "gigante-" + kind.id;
        ClientCheck.then(1, () -> ClientCheck.server(p -> { if (now.giant() != null) now.giant().setHealth(GiantEntity.HEALTH * 0.45F); }));
        ClientCheck.when(() -> now.isLate(), WAIT, () -> look(mc, kind), 1);
        ClientCheck.then(GiantEntity.BLEND + kind.act(Gesture.BURST).hit() + 6, () -> ClientCheck.photo(mc, name + "-ruge"));
        // Lo primero que hace después de rugir es el que tumba.
        ClientCheck.when(() -> now.doom().isComing(), WAIT, () -> look(mc, kind), 1);
        ClientCheck.then(kind == GiantKind.KOLUMFLOWER ? 66 : 48, () -> {
            if (!now.doom().isComing()) ClientCheck.error(kind.id + " no lanza su golpe letal");
            ClientCheck.photo(mc, name + "-letal");
        });
        ClientCheck.then(1, () -> ClientCheck.inside(mc));
        ClientCheck.then(2, () -> ClientCheck.photo(mc, name + "-letal-ojos"));
        ClientCheck.then(1, () -> look(mc, kind));
        ClientCheck.then(1, () -> ClientCheck.server(p -> { if (now.giant() != null) now.giant().setHealth(1); }));
        ClientCheck.then(kind.act(Gesture.SLEEP).length() - 6, () -> {
            if (!now.isWon()) ClientCheck.error(kind.id + " no se da por vencido");
            ClientCheck.photo(mc, name + "-duerme");
        });
        ClientCheck.then(GiantEntity.SINK + 20, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                if (!p.serverLevel().getEntitiesOfClass(GiantEntity.class, p.getBoundingBox().inflate(40)).isEmpty()) ClientCheck.error(kind.id + " no se marcha");
                StoryEncounters.forget(p);
                Stances.rest(p, NenCapabilityProvider.get(p));
                p.connection.teleport(home.x, home.y, home.z, 0, 0);
                p.setGameMode(before);
                now = null;
            });
        });
        ClientCheck.then(10, () -> mc.gui.getChat().clearMessages(false));
    }

    private static void look(Minecraft mc, GiantKind kind) {
        boolean tall = kind == GiantKind.PILARDEATH;
        ClientCheck.view(mc, middle.add(tall ? -14 : -10, tall ? 9 : 6, tall ? -20 : -14), middle.add(0, tall ? 7 : 3.6, 0));
    }

    private static void far(Minecraft mc, GiantKind kind, int at, String name) {
        ClientCheck.when(() -> now.age() >= at - 3, WAIT, () -> look(mc, kind), 1);
        ClientCheck.when(() -> now.age() >= at, WAIT, () -> ClientCheck.photo(mc, "gigante-" + kind.id + "-" + name), 1);
    }

    private static void eyes(Minecraft mc, GiantKind kind, int at, String name) {
        ClientCheck.when(() -> now.age() >= at - 4, WAIT, () -> ClientCheck.inside(mc), 1);
        ClientCheck.when(() -> now.age() >= at, WAIT, () -> ClientCheck.photo(mc, "gigante-" + kind.id + "-" + name + "-ojos"), 1);
    }

    private static void server(int at, Consumer<ServerPlayer> what) { ClientCheck.when(() -> now.age() >= at, WAIT, () -> ClientCheck.server(what), 1); }
}
