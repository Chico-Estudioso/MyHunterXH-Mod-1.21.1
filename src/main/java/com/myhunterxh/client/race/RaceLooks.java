package com.myhunterxh.client.race;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.robe.RobeLooks;
import com.myhunterxh.client.screen.RaceScreen;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.network.RaceLookPacket;
import com.myhunterxh.race.Race;
import com.myhunterxh.robe.RobeExtra;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.EnumMap;
import java.util.Map;

/** Qué raza se le ve a cada jugador. Sobre su propia skin, que no se toca, y solo si no ha pedido esconderla. */
public final class RaceLooks {

    /** Los dos dibujos de una raza: lo que se pinta sobre el cuerpo y lo que brilla en la oscuridad. */
    record Skin(ResourceLocation body, ResourceLocation glow) {}

    private static final Map<Race, Skin> SKINS = new EnumMap<>(Race.class);
    static {
        for (Race r : Race.values()) {
            if (r == Race.HUMANA) continue; // no se le nota nada
            SKINS.put(r, new Skin(MyHunterXH.id("textures/entity/race/" + r.id + ".png"), MyHunterXH.id("textures/entity/race/" + r.id + "_glow.png")));
        }
    }

    /** La que se está mirando en el creador de personaje o en el carnet, o null. Solo cambia cómo se ve a uno mismo. */
    private static Race trying;

    private RaceLooks() {}

    public static void receive(RaceLookPacket look) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(look.entityId()) instanceof Player seen)) return;
        NenCapabilityProvider.get(seen).race().load(look.look());
        if (look.open() && seen == mc.player) mc.setScreen(new RaceScreen());
    }

    /** Con la pantalla abierta, el propio jugador se ve de esa raza. Con null, como es. */
    public static void tryOn(Race race) { trying = race; }

    /** La que se le ve, o null si no se le nota nada. */
    static Race seen(Player p) {
        if (trying != null && p == Minecraft.getInstance().player) return SKINS.containsKey(trying) ? trying : null;
        Race race = NenCapabilityProvider.get(p).race().race();
        if (!SKINS.containsKey(race)) return null;
        return NenCapabilityProvider.get(p).robe().hides(RobeExtra.RACE) ? null : race;
    }

    static Skin skin(Race race) { return SKINS.get(race); }

    /** Con la túnica puesta, los brazos y el cuerpo van tapados: de la raza solo se ve la cara. */
    static boolean isDressed(Player p) { return RobeLooks.worn(p) != null; }
}
