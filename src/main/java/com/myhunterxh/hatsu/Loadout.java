package com.myhunterxh.hatsu;

import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Aprender un Hatsu, venga de donde venga: un instructor, La Vena, el Creador o la raza. Se queda puesto en la primera ranura libre de la barra, para que
 * nadie tenga un Hatsu que no está en ninguna tecla. Con las ocho llenas se queda en la lista.
 */
public final class Loadout {

    private Loadout() {}

    /** Lo aprende y, si no lo sabía ya, lo pone en la barra. A quien lo quitó a propósito no se le vuelve a poner. */
    public static void learn(INenCapability cap, String id) {
        if (cap.hasLearnedHatsu(id)) return;
        cap.learnHatsu(id);
        List<String> on = new ArrayList<>(cap.getEquippedHatsus());
        int free = on.indexOf("");
        if (free < 0 || on.contains(id)) return;
        on.set(free, id);
        cap.setEquippedHatsus(on);
    }

    /** En qué ranura está, desde 0; -1 si no está puesto. */
    public static int slot(INenCapability cap, String id) { return cap.getEquippedHatsus().indexOf(id); }

    /** La tecla de una ranura, la que tenga puesta quien juega. */
    public static Component key(int slot) { return Component.keybind("key.hotbar." + (slot + 1)); }

    /** La de la barra de Hatsus. */
    public static Component barKey() { return Component.keybind("key.myhunterxh.hatsu_bar"); }

    /** La de la pantalla donde se reparten. */
    public static Component equipKey() { return Component.keybind("key.myhunterxh.hatsu_loadout"); }

    /** Le dice qué acaba de aprender y con qué teclas sale. */
    public static void tell(ServerPlayer p, INenCapability cap, HatsuTechnique tech) {
        int slot = slot(cap, tech.id());
        p.sendSystemMessage(Component.translatable("mentor.myhunterxh.learned", Component.translatable(tech.nameKey())).append(" ")
                .append(slot < 0 ? Component.translatable("mentor.myhunterxh.learned.full", equipKey()) : Component.translatable("mentor.myhunterxh.learned.bar", barKey(), key(slot))));
    }
}
