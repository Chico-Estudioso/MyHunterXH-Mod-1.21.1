package com.myhunterxh.client;

import com.myhunterxh.client.pose.CastPoses;
import com.myhunterxh.network.StopCastPacket;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que se ve en tu pantalla cuando un rival te corta la carga. */
public final class ClientMinds {

    private ClientMinds() {}

    /** La barra se vacía y el cuerpo lo suelta. La tecla, aunque siga pulsada, no vuelve a cargar hasta que se levante. */
    public static void cut() {
        // Si entre medias ya había soltado esa y empezado otra, el servidor tiene que saber que tampoco sigue.
        if (NenCombatBar.isCharging() || NenCombatBar.isCasting()) PacketDistributor.sendToServer(new StopCastPacket());
        NenCombatBar.stopCharge();
        NenCombatBar.stopCast();
        if (Minecraft.getInstance().player != null) CastPoses.stopLocal(Minecraft.getInstance().player);
    }
}
