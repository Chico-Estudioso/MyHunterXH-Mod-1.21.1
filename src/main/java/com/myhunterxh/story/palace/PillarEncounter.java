package com.myhunterxh.story.palace;

import com.myhunterxh.expedition.Expedition;
import com.myhunterxh.giant.GiantEntity;
import com.myhunterxh.giant.GiantKind.Gesture;
import com.myhunterxh.giant.PilarDeathFight;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * PilarDeath delante del trono, en el segundo renacer. A este hay que ganarle, con su combate de siempre. Al caer corta el hilo que llevaba todo el rato cosiendo, y ese
 * hilo es lo que eras: así se renace. Quien pierde puede volver a despertarlo sin ofrecer nada más.
 */
final class PillarEncounter extends PilarDeathFight {

    /** Cada cuánto se ve el hilo que sale de ti. */
    private static final int STITCH = 16;

    private boolean awake;

    PillarEncounter(ServerPlayer p, GiantEntity asleep) { super(p, asleep); }

    @Override
    protected void greet(ServerPlayer p) {
        barName(kind.title());
        speak(p, List.of(Voice.line("pillar.wake")), () -> {
            awake = true;
            wake(p);
            sound("block.wool.break", 3, 0.5F);
            sound("block.beacon.activate", 2, 0.5F);
            Expedition.title(p, kind.title().copy().withColor(0xFFB35C), Component.translatable(kind.key() + ".tag"));
            p.sendSystemMessage(Component.translatable(kind.key() + ".goal"));
        });
    }

    @Override
    protected void tick(ServerPlayer p) {
        if (awake && ticks() % STITCH == 0) thread(p.position().add(0, 1, 0), toward(yawTo(p), 3).add(0, 7, 0), ParticleTypes.END_ROD);
        super.tick(p);
    }

    /** Cruza los brazos y, antes de volver a ser piedra, lo corta. */
    @Override
    protected int curtain(ServerPlayer p) {
        awake = false;
        giant().rest();
        int cut = kind.act(Gesture.SLEEP).hit() + GiantEntity.BLEND;
        thread(p.position().add(0, 1, 0), middle.add(0, 7, 0), ParticleTypes.END_ROD);
        speak(p, List.of(Voice.line("pillar.cut")), () -> { });
        sound("block.beacon.deactivate", 3, 0.5F);
        return cut;
    }

    @Override
    protected void onWin(ServerPlayer p) {
        clear(p);
        sound("entity.sheep.shear", 3, 0.5F);
        PalaceStory.fall(p, "");
    }
}
