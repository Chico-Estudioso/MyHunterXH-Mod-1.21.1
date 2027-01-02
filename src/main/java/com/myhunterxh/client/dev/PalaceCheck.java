package com.myhunterxh.client.dev;

import com.myhunterxh.client.screen.OfferingScreen;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.dimension.Porpora;
import com.myhunterxh.dimension.island.IslandSite;
import com.myhunterxh.dimension.island.PalacePlan;
import com.myhunterxh.giant.GiantEntity;
import com.myhunterxh.giant.GiantFight;
import com.myhunterxh.giant.GiantKind;
import com.myhunterxh.giant.GiantKind.Gesture;
import com.myhunterxh.hunt.Grade;
import com.myhunterxh.hunt.PartKind;
import com.myhunterxh.items.HuntPartItem;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.prestige.Offering;
import com.myhunterxh.story.StoryDialogue;
import com.myhunterxh.story.StoryEncounters;
import com.myhunterxh.story.palace.PalaceStory;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * La avenida de los Guardianes y la sala del trono en los dos primeros renaceres, con la isla de verdad: la flor dormida, lo que dice la voz por el chat, la flor cogiendo a quien pelea y cerrándose, y
 * PilarDeath en su pilar, su ofrenda y el hilo que corta. Va la última de la parte {@code tramas}: deja al personaje como haga falta.
 */
final class PalaceCheck {

    private static final int WAIT = 2400;

    private static volatile GiantFight now;
    private static volatile boolean reborn;

    private PalaceCheck() {}

    static void plan(Minecraft mc) {
        avenue(mc);
        flower(mc);
        pillar(mc);
    }

    /** Donde duerme quien sea. */
    private static Vec3 middle() {
        IslandSite site = IslandSite.PALACIO;
        return new Vec3(site.x + 0.5, site.floor + PalacePlan.HALL_FLOOR, site.z + PalacePlan.SLEEPER_Z + 0.5);
    }

    /** Los Guardianes en sus peanas: los que tienes cerca, de rodillas; los demás, de pie. */
    private static void avenue(Minecraft mc) {
        IslandSite site = IslandSite.PALACIO;
        enter(mc, 0, GiantKind.KOLUMFLOWER);
        ClientCheck.then(1, () -> ClientCheck.server(p -> p.connection.teleport(site.x + 0.5, site.floor, site.z + 33.5, 180, 0)));
        ClientCheck.then(60, () -> ClientCheck.view(mc, new Vec3(site.x - 1, site.floor + 3.4, site.z + 50), new Vec3(site.x + 2.5, site.floor + 1, site.z + 34)));
        ClientCheck.then(6, () -> ClientCheck.photo(mc, "palacio-avenida"));
        ClientCheck.then(1, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(StoryDialogue::clear); // ya lo han dicho: que no se mezcle con lo de la sala
        });
    }

    private static void flower(Minecraft mc) {
        ClientCheck.then(1, () -> {
            NenConfig.COMMON.firstPatienceSeconds.set(3);
            NenConfig.COMMON.firstRestSeconds.set(1);
        });
        enter(mc, 0, GiantKind.KOLUMFLOWER);
        ClientCheck.then(1, () -> see(mc, 0, 5, 19, 4));
        ClientCheck.then(4, () -> ClientCheck.photo(mc, "palacio-flor-dormida"));
        approach(mc, 8); // la flor se despierta a menos de nueve y medio
        begun(mc);
        ClientCheck.when(() -> giant() != null && !giant().isAsleep(), WAIT, () -> { }, 6);
        ClientCheck.then(1, () -> ClientCheck.photo(mc, "palacio-flor-habla-ojos"));
        ClientCheck.then(1, () -> see(mc, -11, 6, 14, 4));
        ClientCheck.then(20, () -> ClientCheck.photo(mc, "palacio-flor-despierta"));
        // La tercera vez que va a beber, coge a quien pelea.
        ClientCheck.when(() -> mc.player.getVehicle() instanceof GiantEntity, WAIT * 2, () -> see(mc, -11, 5, 9, 4), 1);
        int caught = GiantKind.KOLUMFLOWER.act(Gesture.CATCH).hit(), up = GiantKind.KOLUMFLOWER.act(Gesture.CATCH).length() - caught;
        ClientCheck.then(caught - 8, () -> ClientCheck.photo(mc, "palacio-flor-arrastra"));
        ClientCheck.then(up / 2 + 8, () -> ClientCheck.photo(mc, "palacio-flor-levanta"));
        ClientCheck.then(1, () -> ClientCheck.inside(mc));
        ClientCheck.then(4, () -> ClientCheck.photo(mc, "palacio-flor-levanta-ojos"));
        ClientCheck.then(1, () -> see(mc, -11, 5, 9, 4));
        ClientCheck.then(up / 2 + 14, () -> ClientCheck.photo(mc, "palacio-flor-se-cierra"));
        risen(mc, 1);
        ClientCheck.then(30, () -> ClientCheck.photo(mc, "palacio-flor-cero"));
        ClientCheck.then(1, () -> mc.setScreen(null));
    }

    private static void pillar(Minecraft mc) {
        enter(mc, 1, GiantKind.PILARDEATH);
        ClientCheck.then(1, () -> see(mc, 0, 6, 20, 8));
        ClientCheck.then(4, () -> ClientCheck.photo(mc, "palacio-pilar-dormido"));
        ClientCheck.then(1, () -> ClientCheck.inside(mc));
        ClientCheck.then(200, () -> ClientCheck.photo(mc, "palacio-pilar-dormido-ojos")); // ya ha dicho lo suyo
        approach(mc, 6.5);
        ClientCheck.then(4, () -> ClientCheck.server(p -> {
            p.getInventory().add(HuntPartItem.create(PartKind.HIDE, "myhunterxh:alpha_tiger", Grade.A, 1));
            p.inventoryMenu.broadcastChanges();
            GiantEntity it = asleep(p);
            if (it == null) ClientCheck.error("Nadie duerme en el pilar");
            else PalaceStory.touch(p, it);
        }));
        ClientCheck.then(20, () -> {
            if (!(mc.screen instanceof OfferingScreen)) ClientCheck.error("Tocar el pilar no abre la ofrenda: " + mc.screen);
            ClientCheck.photo(mc, "gui-ofrenda-pilar");
            mc.setScreen(null);
            ClientCheck.server(p -> Offering.give(p, Offering.choices(p).stream().map(Offering::idOf).findFirst().orElse("")));
        });
        begun(mc);
        ClientCheck.when(() -> giant() != null && !giant().isAsleep(), WAIT, () -> see(mc, -11, 9, 15, 8), 1);
        ClientCheck.then(30, () -> ClientCheck.photo(mc, "palacio-pilar-despierta"));
        ClientCheck.then(70, () -> ClientCheck.server(p -> { if (giant() != null) giant().setHealth(1); }));
        ClientCheck.when(() -> now != null && now.isWon(), WAIT, () -> { }, GiantKind.PILARDEATH.act(Gesture.SLEEP).hit() - 4);
        ClientCheck.then(1, () -> ClientCheck.photo(mc, "palacio-pilar-hilo"));
        risen(mc, 2);
        ClientCheck.then(1, () -> {
            mc.setScreen(null);
            ClientCheck.inside(mc);
            NenConfig.COMMON.firstPatienceSeconds.set(NenConfig.COMMON.firstPatienceSeconds.getDefault());
            NenConfig.COMMON.firstRestSeconds.set(NenConfig.COMMON.firstRestSeconds.getDefault());
            ClientCheck.server(Porpora::leave);
        });
        ClientCheck.then(40, () -> { });
    }

    private static GiantEntity giant() { return now == null ? null : now.giant(); }

    // ── Lo que comparten ──────────────────────────────────────────────────────

    /** A la entrada de la sala, con todo hecho para renacer, y esperando a quien duerme. */
    private static void enter(Minecraft mc, int lives, GiantKind kind) {
        ClientCheck.then(5, () -> ClientCheck.server(p -> {
            StoryEncounters.forget(p);
            now = null;
            reborn = false;
            p.setGameMode(GameType.SURVIVAL);
            p.setInvulnerable(true); // lo que cae se ve, pero no le hace nada
            if (!PalaceStory.stage(p, lives)) ClientCheck.error("No se entra en el Palacio");
        }));
        ClientCheck.when(() -> mc.level.dimension() == Porpora.DIM && Math.abs(mc.player.getZ() - IslandSite.PALACIO.z) < 40 && ClientCheck.isGroundLoaded(mc), ClientCheck.GROUND_WAIT,
                () -> ClientCheck.standIn(mc));
        ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> ClientCheck.server(p -> {
            GiantEntity it = asleep(p);
            if (it == null || it.kind != kind) ClientCheck.error("En el renacer " + (lives + 1) + " espera " + it);
        }));
    }

    private static GiantEntity asleep(ServerPlayer p) {
        return p.serverLevel().getEntitiesOfClass(GiantEntity.class, AABB.ofSize(middle(), 8, 8, 8), GiantEntity::isAsleep).stream().findFirst().orElse(null);
    }

    /** Se acerca andando, que aquí es de un salto, y mira hacia arriba. */
    private static void approach(Minecraft mc, double near) {
        ClientCheck.then(1, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> p.connection.teleport(middle().x, middle().y, middle().z + near, 180, -24));
        });
    }

    private static void begun(Minecraft mc) {
        ClientCheck.when(() -> {
            ClientCheck.server(p -> now = StoryEncounters.current(p) instanceof GiantFight f ? f : null);
            return now != null;
        }, WAIT, () -> { if (now == null) ClientCheck.error("No empieza el combate del Palacio"); }, 1);
    }

    private static void risen(Minecraft mc, int times) {
        ClientCheck.when(() -> {
            ClientCheck.server(p -> reborn = NenCapabilityProvider.get(p).innate().rebirths() == times);
            return reborn;
        }, WAIT, () -> { }, 1);
    }

    /** La cámara, contada desde quien duerme, mirándolo a {@code height} del suelo. */
    private static void see(Minecraft mc, double dx, double dy, double dz, double height) { ClientCheck.view(mc, middle().add(dx, dy, dz), middle().add(0, height, 0)); }
}
