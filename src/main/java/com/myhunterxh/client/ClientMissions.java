package com.myhunterxh.client;

import com.myhunterxh.client.happening.ClientHappening;
import com.myhunterxh.client.screen.ContractScreen;
import com.myhunterxh.mission.MissionLog;
import com.myhunterxh.mission.Missions;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.story.FirstStep;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** La lista de misiones de quien juega, con lo que solo se sabe en su pantalla: cuánto lleva encima, qué pasa cerca y lo último que ha dicho el servidor. */
public final class ClientMissions {

    private ClientMissions() {}

    private static MissionLog.Live live(INenCapability cap) {
        Minecraft mc = Minecraft.getInstance();
        MissionLog.Job job = !cap.hasMission() ? null
                : new MissionLog.Job(Missions.describeActive(cap), ContractScreen.progress(cap), ContractScreen.need(cap), ContractScreen.color(cap.getMissionType()));
        return new MissionLog.Live(FirstStep.isOver(cap) ? ClientNenData.story() : null, job, ClientHappening.kind(), ClientHappening.isSettled(), ClientHappening.seconds(),
                ClientNenData.clanAdvice(), ClientNenData.knowsCaldera(), ClientNenData.isWatched(), mc.level == null ? 0 : mc.level.getDayTime() / 24000L, ClientNenData.bond());
    }

    public static List<MissionLog.Entry> all() {
        INenCapability cap = ClientNenData.localPlayer();
        return cap == null ? List.of() : MissionLog.of(cap, live(cap));
    }

    /** La que ha elegido llevar en pantalla en vez de la historia, o null. */
    public static @Nullable MissionLog.Entry followed(INenCapability cap) { return cap.getFollowed().isEmpty() ? null : MissionLog.followed(cap, live(cap)); }
}
