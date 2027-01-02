package com.myhunterxh.hatsu;

import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.race.Race;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Aprender un Hatsu, venga de donde venga: un instructor, La Vena, el Creador o la raza. Se queda puesto en la primera ranura libre de la barra, para que
 * nadie tenga un Hatsu que no está en ninguna tecla. Con todas llenas se queda en la lista.
 *
 * <p>Y <b>cuántas ranuras hay</b>: ocho, y la novena tecla es de la Mau. Un autómata lleva nueve, que es su ventaja, y su Mau sale solo con el gesto. Quien
 * quiera saberlo pregunta a {@link #slots}.
 */
public final class Loadout {

    /** Las de todos, y las que puede llegar a tener alguien. No hay más teclas. */
    public static final int USUAL = 8, MOST = 9;

    private Loadout() {}

    /** Cuántas ranuras tiene su barra. */
    public static int slots(INenCapability cap) { return cap.race().is(Race.AUTOMATA) ? MOST : USUAL; }

    /** ¿Lleva un Hatsu en la novena? Entonces la Mau no tiene tecla: sale solo con el gesto. */
    public static boolean hasNinth(INenCapability cap) { return slots(cap) == MOST; }

    /** El texto que explica cómo se lanza una Mau: el de siempre o, sin la novena tecla, el de quien solo tiene el gesto, que acaba en {@code .hand}. */
    public static String mauKey(@Nullable INenCapability cap, String key) { return cap != null && hasNinth(cap) ? key + ".hand" : key; }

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
