package com.myhunterxh.client.dev;

import com.myhunterxh.bounty.Bounties;
import com.myhunterxh.client.screen.DossierScreen;
import com.myhunterxh.dossier.Dossiers;
import com.myhunterxh.dossier.Rogue;
import com.myhunterxh.nen.HunterRole;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.plot.Stage;
import com.myhunterxh.profession.ProfessionState;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** Los expedientes del Cazador, fotografiados: la pantalla en sus tres momentos, las tres paradas, el cebo y los siete combates. */
final class DossierCheck {

    private static final int AHEAD = 11, WAIT = 300;

    private static GameType before;
    private static CompoundTag kept;
    private static HunterRole role;
    private static Vec3 spot;
    private static volatile String now = "";

    private DossierCheck() {}

    static void plan(Minecraft mc) {
        ClientCheck.then(4, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                before = p.gameMode.getGameModeForPlayer();
                INenCapability cap = NenCapabilityProvider.get(p);
                role = cap.getHunterRole();
                kept = cap.profession().save();
                cap.setHunterRole(HunterRole.HUNTER);
                p.server.setDifficulty(Difficulty.NORMAL, true);
                p.setGameMode(GameType.SURVIVAL);
                p.setInvulnerable(true);
                p.serverLevel().getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(100)).forEach(Mob::discard);
                p.moveTo(p.getX(), p.getY(), p.getZ(), 0, 8);
                Bounties.pin(p, p.blockPosition().south(AHEAD));
                spot = Vec3.atBottomCenterOf(p.blockPosition().south(AHEAD));
            });
        });
        files(mc);
        stop(mc, Rogue.OSCOS, 0, "field", 13_200, 20, "campo");
        stop(mc, Rogue.OSCOS, 1, "survivor", 13_200, 20, "superviviente");
        stop(mc, Rogue.OSCOS, 2, "crew", 13_200, 20, "gente");
        duel(mc, Rogue.PELL, 6_000, 50);
        duel(mc, Rogue.OSCOS, 18_000, 50);
        duel(mc, Rogue.HAZE, 6_000, 60);
        duel(mc, Rogue.VARELA, 6_000, 60);
        duel(mc, Rogue.ROEN, 6_000, 68);
        duel(mc, Rogue.MERK, 6_000, 58);
        duel(mc, Rogue.SEGUNDA, 6_000, 50);
        ClientCheck.then(4, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(p -> {
                Dossiers.handle(p, "drop");
                Bounties.pin(p, null);
                StoryDialogue.clear(p);
                StoryChoices.clear(p);
                INenCapability cap = NenCapabilityProvider.get(p);
                cap.profession().load(kept);
                cap.setHunterRole(role);
                NenCapabilityProvider.sync(p);
                p.setInvulnerable(false);
                p.setGameMode(before);
                p.server.setDifficulty(Difficulty.PEACEFUL, true);
                p.serverLevel().setDayTime(3_000);
            });
        });
        ClientCheck.then(10, () -> mc.gui.getChat().clearMessages(false));
    }

    // ── La pantalla ───────────────────────────────────────────────────────────

    private static void files(Minecraft mc) {
        ClientCheck.screen(mc, "expedientes", () -> new DossierScreen(null).on(Rogue.PELL));
        state(mc, tag -> {
            tag.putString("rogue", Rogue.HAZE.id());
            tag.putInt("step", 3);
            tag.putInt("clues", 3);
        });
        ClientCheck.screen(mc, "expedientes-a-medias", () -> new DossierScreen(null));
        state(mc, tag -> {
            tag.putInt("step", 0);
            CompoundTag done = new CompoundTag();
            done.putInt(Rogue.VARELA.id(), 1);
            done.putInt(Rogue.OSCOS.id(), 2);
            done.putLong(Rogue.VARELA.id() + "_day", -10);
            done.putLong(Rogue.OSCOS.id() + "_day", -10);
            tag.put("beaten", done);
        });
        ClientCheck.screen(mc, "expedientes-cerrado", () -> new DossierScreen(null).on(Rogue.VARELA));
        state(mc, tag -> tag.remove("beaten"));
    }

    private static void state(Minecraft mc, java.util.function.Consumer<CompoundTag> change) {
        ClientCheck.then(2, () -> ClientCheck.server(p -> {
            ProfessionState s = NenCapabilityProvider.get(p).profession();
            CompoundTag all = s.save(), mine = all.getCompound("dossier");
            change.accept(mine);
            all.put("dossier", mine);
            s.load(all);
            NenCapabilityProvider.sync(p);
        }));
        ClientCheck.then(8, () -> { });
    }

    // ── En el mundo ───────────────────────────────────────────────────────────

    private static String look() {
        ClientCheck.server(p -> {
            Stage it = Dossiers.scene(p);
            now = it == null ? "" : it.phase();
        });
        return now;
    }

    /** Una de las tres paradas. {@code known}: cuántas pistas tiene ya. */
    private static void stop(Minecraft mc, Rogue who, int known, String phase, int hour, int wait, String name) {
        ClientCheck.then(4, () -> {
            mc.setScreen(null);
            ClientCheck.server(p -> {
                StoryDialogue.clear(p);
                p.serverLevel().setDayTime(hour);
                Dossiers.begin(p, who, true);
                Dossiers.skip(p, known);
                NenCapabilityProvider.get(p).setGyoActiveTicks(400);
            });
        });
        ClientCheck.when(() -> look().startsWith(phase), WAIT, () -> {
            mc.gui.getChat().clearMessages(false);
            ClientCheck.view(mc, spot.add(3.6, 2.8, 5.6), spot.add(0, 0.7, 0));
        }, 6);
        ClientCheck.then(wait, () -> ClientCheck.photo(mc, "expediente-" + name));
    }

    private static void duel(Minecraft mc, Rogue who, int hour, int wait) {
        ClientCheck.then(4, () -> {
            mc.setScreen(null);
            ClientCheck.server(p -> {
                StoryDialogue.clear(p);
                p.serverLevel().setDayTime(hour);
                NenCapabilityProvider.get(p).setGyoActiveTicks(400);
                p.connection.teleport(spot.x, spot.y, spot.z, 0, 8);
                Dossiers.begin(p, who, true);
                Dossiers.lure(p);
                p.connection.teleport(spot.x, spot.y, spot.z - 4, 0, 8);
            });
        });
        ClientCheck.when(() -> look().startsWith("fight"), WAIT, () -> {
            mc.gui.getChat().clearMessages(false);
            ClientCheck.view(mc, spot.add(5.5, 4.2, 5.5), spot.add(0, 0.8, -1.5));
        }, 2);
        ClientCheck.then(wait, () -> ClientCheck.photo(mc, "expediente-" + who.id()));
        ClientCheck.then(2, () -> ClientCheck.server(p -> {
            Dossiers.handle(p, "drop");
            p.connection.teleport(spot.x, spot.y, spot.z - AHEAD, 0, 8);
        }));
    }
}
