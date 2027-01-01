package com.myhunterxh.client;

import com.myhunterxh.client.pose.CastPoses;
import net.minecraft.client.Minecraft;

/** Lo que se ve en tu pantalla cuando un rival te corta la carga. */
public final class ClientMinds {

    private ClientMinds() {}

    /** La barra se vacía y el cuerpo lo suelta. La tecla, aunque siga pulsada, no vuelve a cargar hasta que se levante. */
    public static void cut() {
        NenCombatBar.stopCharge();
        NenCombatBar.stopCast();
        if (Minecraft.getInstance().player != null) CastPoses.stopLocal(Minecraft.getInstance().player);
    }
}
