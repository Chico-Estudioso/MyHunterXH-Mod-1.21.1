package com.myhunterxh.client.dev;

import com.myhunterxh.client.fusion.BeastBodies;
import com.myhunterxh.dimension.Landing;
import com.myhunterxh.dimension.continent.ContinentSite;
import com.myhunterxh.entity.CalamityEntity;
import com.myhunterxh.entity.CalamityForm;
import com.myhunterxh.expedition.BreathEncounter;
import com.myhunterxh.expedition.Districts;
import com.myhunterxh.expedition.ExpeditionAccess;
import com.myhunterxh.expedition.ExpeditionEvents;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.story.StoryEncounters;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Las ocho Calamidades, en su guarida y en pleno combate: saliendo, en cada golpe, a mitad de camino, durmiéndose y despiertas. Parte {@code calamidades} de
 * {@link ClientCheck}. Cada golpe se fotografía en el tick en que cae su marca, así que en la foto tiene que estar pegando.
 */
final class LairCheck {

    /** Dónde se coloca quien aguanta: al sur del altar, dentro del círculo. */
    private static final double FROM = 9.5;

    private static volatile BreathEncounter now;

    private LairCheck() {}

    static void plan(Minecraft mc) {
        for (CalamityForm form : CalamityForm.values()) visit(mc, form);
    }

    /** Qué tick de su combate se mira, y cómo se llama la foto. Los números son los de {@link BreathEncounter}. */
    private record Shot(int at, String name) {}

    private static Shot[] shots(CalamityForm form) {
        return switch (form) {
            case HELLBELL -> new Shot[] {new Shot(27, "anillos"), new Shot(37, "anillos-2"), new Shot(76, "coge-impulso"), new Shot(85, "golpe"), new Shot(170, "toca"), new Shot(196, "escucha")};
            case BRION -> new Shot[] {new Shot(24, "coge-impulso"), new Shot(65, "bebe"), new Shot(76, "bebe-2"), new Shot(81, "traga"), new Shot(125, "radios-impulso"), new Shot(135, "radios")};
            case TIZNE -> new Shot[] {new Shot(29, "coge-impulso"), new Shot(37, "martillazo-1"), new Shot(51, "martillazo-2"), new Shot(65, "martillazo-3"), new Shot(127, "radios"), new Shot(192, "tizna"), new Shot(203, "tizna-2")};
            case NANA -> new Shot[] {new Shot(14, "coge-impulso"), new Shot(23, "juguetes"), new Shot(60, "silencio"), new Shot(273, "nota"), new Shot(350, "escucha")};
            case NUMA -> new Shot[] {new Shot(36, "coge-impulso"), new Shot(47, "cae"), new Shot(72, "no-esta"), new Shot(86, "aparece"), new Shot(158, "se-abre"), new Shot(172, "mirada"), new Shot(225, "busca"), new Shot(245, "te-ve")};
            case ZOBAE -> new Shot[] {new Shot(50, "pide-1"), new Shot(84, "coge-impulso"), new Shot(97, "golpe"), new Shot(150, "pide-2"), new Shot(250, "pide-3"), new Shot(350, "pide-4"), new Shot(397, "golpe-2")};
            case PAP -> new Shot[] {new Shot(27, "coge-impulso"), new Shot(35, "latigazo"), new Shot(50, "tira"), new Shot(78, "tira-2"), new Shot(155, "abre-los-brazos"), new Shot(169, "abraza")};
            case AI -> new Shot[] {new Shot(42, "coge-aire"), new Shot(90, "se-hincha"), new Shot(95, "gas"), new Shot(100, "ojos"), new Shot(229, "salta"), new Shot(237, "se-zambulle")};
        };
    }

    private static void visit(Minecraft mc, CalamityForm form) {
        ContinentSite lair = ContinentSite.of(form.realm, ContinentSite.Kind.LAIR);
        String name = "calamidad-" + form.id + "-";
        ClientCheck.then(5, () -> {
            if (!BeastBodies.has(form.id)) ClientCheck.error("No se carga el modelo de " + form.id);
            ClientCheck.server(p -> {
                ClientCheck.reach(p, form.realm);
                Districts.seals(form.realm).forEach(NenCapabilityProvider.get(p).expedition()::light);
                ExpeditionAccess.travel(p, lair);
            });
        });
        ClientCheck.when(() -> ClientCheck.isGroundLoaded(mc, lair), ClientCheck.GROUND_WAIT, () -> ClientCheck.server(p -> {
            p.setGameMode(GameType.SURVIVAL);
            p.setInvulnerable(true);
            stand(p, lair);
        }));
        ClientCheck.when(ClientCheck.drawn(mc), ClientCheck.DRAW_WAIT, () -> ClientCheck.standIn(mc));
        // Dormida, según se llega: desde los ojos y de lejos.
        ClientCheck.then(20, () -> {
            asleep(form);
            eyes(mc, form);
        });
        ClientCheck.then(2, () -> ClientCheck.photo(mc, name + "dormida-ojos"));
        ClientCheck.then(1, () -> far(mc, form, lair));
        ClientCheck.then(2, () -> ClientCheck.photo(mc, name + "dormida"));
        begin(mc, lair);
        ClientCheck.then(1, () -> far(mc, form, lair));
        ClientCheck.then(CalamityEntity.RISE / 2, () -> ClientCheck.photo(mc, name + "sale"));
        started(mc, form);
        // Primero, cada golpe desde los ojos.
        Shot[] shots = shots(form);
        for (int i = 0; i < shots.length; i++) {
            Shot s = shots[i];
            int before = i == 0 ? 0 : shots[i - 1].at;
            ClientCheck.then(Math.max(1, s.at - before - 3), () -> {
                hold(form, lair);
                eyes(mc, form);
            });
            ClientCheck.then(2, () -> ClientCheck.photo(mc, name + s.name + "-ojos"));
            ClientCheck.then(1, () -> far(mc, form, lair));
        }
        // Y otra vez entero, desde fuera.
        again(mc, form, lair, false);
        started(mc, form);
        for (int i = 0; i < shots.length; i++) {
            Shot s = shots[i];
            ClientCheck.then(s.at - (i == 0 ? 0 : shots[i - 1].at) - 3, () -> hold(form, lair));
            ClientCheck.then(3, () -> ClientCheck.photo(mc, name + s.name + "-fuera"));
        }
        // Donde el combate le deja un hueco; el de Nana, cuando se le pasa el turno a quien no contesta, y el de Ai, después de los tres saltos.
        ClientCheck.then(form == CalamityForm.NANA ? 50 : form == CalamityForm.AI ? 60 : 3, () -> ClientCheck.server(p -> {
            if (body() == null) ClientCheck.error("No hay cuerpo de " + form.id);
            else body().roar();
        }));
        ClientCheck.then(form.gesture(CalamityForm.Move.ROAR).first() + 8, () -> ClientCheck.photo(mc, name + "mitad"));
        if (form != CalamityForm.NANA) deadly(mc, form, lair, name); // el de ella es una estrofa: se canta, no se ve
        ClientCheck.then(30, () -> ClientCheck.server(p -> { if (body() != null) body().sleep(); }));
        ClientCheck.then(form.sleep - 4, () -> ClientCheck.photo(mc, name + "duerme"));
        // Y despierta, con su Aliento en la mano.
        again(mc, form, lair, true);
        started(mc, form);
        ClientCheck.then(1, () -> eyes(mc, form));
        ClientCheck.then(2, () -> ClientCheck.photo(mc, name + "despierta-ojos"));
        ClientCheck.then(1, () -> far(mc, form, lair));
        ClientCheck.then(shots[0].at + 2, () -> ClientCheck.photo(mc, name + "despierta"));
        ClientCheck.then(1, () -> {
            ClientCheck.inside(mc);
            ClientCheck.server(StoryEncounters::forget);
        });
        ClientCheck.then(form.sleep + 20, () -> asleep(form));
        ClientCheck.then(50, () -> { });
    }

    /** El golpe que tumba, desde fuera y desde los ojos. Ai esconde el hueco: se le mira con el Gyo puesto, que es como se encuentra. */
    private static void deadly(Minecraft mc, CalamityForm form, ContinentSite lair, String name) {
        ClientCheck.then(5, () -> ClientCheck.server(p -> { if (now != null) now.doomSoon(); }));
        ClientCheck.when(() -> now != null && now.doom().isComing(), 400, () -> {
            if (now == null || !now.doom().isComing()) ClientCheck.error(form.id + " no lanza su golpe letal");
            hold(form, lair);
            far(mc, form, lair);
        }, 1);
        ClientCheck.then(46, () -> ClientCheck.photo(mc, name + "letal-fuera"));
        ClientCheck.then(1, () -> eyes(mc, form));
        ClientCheck.then(2, () -> ClientCheck.photo(mc, name + "letal-ojos"));
        ClientCheck.then(1, () -> far(mc, form, lair));
        ClientCheck.when(() -> now == null || !now.doom().isComing(), 400, () -> { }, 1);
    }

    /** Hay una, y duerme. */
    private static void asleep(CalamityForm form) {
        ClientCheck.server(p -> {
            List<CalamityEntity> all = p.serverLevel().getEntitiesOfClass(CalamityEntity.class, p.getBoundingBox().inflate(40));
            if (all.size() != 1 || !all.getFirst().isDozing()) ClientCheck.error("En la guarida de " + form.id + " no duerme nadie, o hay " + all.size());
        });
    }

    private static CalamityEntity body() { return now == null ? null : now.body(); }

    private static void stand(ServerPlayer p, ContinentSite lair) { Landing.to(p, p.serverLevel(), lair.x + 0.5, lair.floor, lair.z + 0.5 + FROM, 180, -14); }

    /** Se toca el altar. */
    private static void begin(Minecraft mc, ContinentSite lair) {
        ClientCheck.then(5, () -> ClientCheck.server(p -> {
            NenCapabilityProvider.get(p).setGyoActiveTicks(4000);
            ExpeditionEvents.challenge(p, lair);
            now = StoryEncounters.current(p) instanceof BreathEncounter b ? b : null;
        }));
    }

    /** Se corta y se vuelve a empezar, cuando se le ha pasado la espera de haber perdido. */
    private static void again(Minecraft mc, CalamityForm form, ContinentSite lair, boolean awake) {
        ClientCheck.then(5, () -> ClientCheck.server(p -> {
            StoryEncounters.forget(p);
            now = null;
        }));
        ClientCheck.then(60, () -> ClientCheck.server(p -> {
            stand(p, lair);
            if (!awake) return;
            NenCapabilityProvider.get(p).expedition().addBreath(lair.realm);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BreathEncounter.breath(lair.realm)));
        }));
        begin(mc, lair);
        ClientCheck.then(1, () -> far(mc, form, lair));
    }

    /** Pap tira de quien aguanta hasta meterlo debajo: antes de cada foto, a su sitio. */
    private static void hold(CalamityForm form, ContinentSite lair) {
        if (form == CalamityForm.PAP) ClientCheck.server(p -> p.teleportTo(lair.x + 0.5, lair.floor, lair.z + 0.5 + FROM));
    }

    private static void started(Minecraft mc, CalamityForm form) {
        ClientCheck.when(() -> now != null && now.hasBegun(), 20 * 60, () -> {
            if (now == null || !now.hasBegun()) ClientCheck.error("La guarida de " + form.id + " no empieza");
            else if (now.body() == null || now.body().gestures() == null) ClientCheck.error("En la guarida de " + form.id + " no sale nadie");
            mc.setScreen(null);
        }, 1);
    }

    /** Desde los ojos de quien aguanta. */
    private static void eyes(Minecraft mc, CalamityForm form) {
        ClientCheck.inside(mc);
        mc.player.setYRot(180);
        mc.player.setXRot(form == CalamityForm.NUMA || form == CalamityForm.HELLBELL ? -30 : form == CalamityForm.AI ? -8 : -14);
    }

    /** Desde fuera y un poco alto, con ella y quien aguanta en la misma foto. */
    private static void far(Minecraft mc, CalamityForm form, ContinentSite lair) {
        Vec3 me = mc.player.position(), middle = new Vec3(lair.x + 0.5, lair.floor, lair.z + 0.5).subtract(me);
        // En el laberinto, desde dentro del primer muro, o solo se ven ladrillos.
        switch (form) {
            case BRION -> ClientCheck.look(mc, middle.add(11, 7.5, 9), middle.add(0, 6, 0));
            case NUMA -> ClientCheck.look(mc, middle.add(17, 9, 14), middle.add(0, 11, 2));
            case ZOBAE -> ClientCheck.look(mc, middle.add(9, 8, 19), middle.add(0, 5, 2)); // entre dos pilares
            case AI -> ClientCheck.look(mc, middle.add(3, 11, 21), middle.add(0, 3, -4)); // desde detrás de quien aguanta, que está en medio del corro
            default -> ClientCheck.look(mc, middle.add(17, 9, 14), middle.add(0, 7, 2));
        }
    }
}
