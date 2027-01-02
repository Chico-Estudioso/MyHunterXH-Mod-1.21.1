package com.myhunterxh.foe;

import com.myhunterxh.entity.SceneEntity;
import com.myhunterxh.entity.WorldNpcEntity;
import com.myhunterxh.story.Speech;
import com.myhunterxh.story.StoryEncounters;
import com.myhunterxh.story.Tutorial;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;

/**
 * Lo que cuenta de sí quien tiene nombre propio, al empezar a pelear. Una sola vez a cada cual, y nunca encima de otra cosa que le estén diciendo. Lo de
 * Yango Sergon sale al encender su Nen: está en {@link Awakening}.
 */
public final class Words {

    /** Su tipo de enemigo, y el final de su texto: {@code tutorial.myhunterxh.<eso>}. */
    public static final Map<String, String> OF = Map.of("veterano_mafia", "sargento", "escudo_nen", "krust", "perseguidor_nen", "denkonito", "tirador_nen", "pirs");
    /** Lo bastante cerca para que se sepa quién habla, y cada cuánto lo mira. */
    private static final double HEARD = 16;
    private static final int EVERY = 10;

    private Words() {}

    /** Un tick de quien pelea, solo en el servidor. */
    public static void tick(WorldNpcEntity foe) {
        String said = OF.get(foe.kind());
        if (said == null || foe.tickCount % EVERY != 0 || foe.isTwin() || foe.echo() != 0 || foe.hasCustomName() || foe instanceof SceneEntity || StoryEncounters.belongsToStory(foe)) return;
        if (!(foe.getTarget() instanceof ServerPlayer p) || Speech.isListening(p) || foe.distanceTo(p) > HEARD || !foe.hasLineOfSight(p)) return;
        Tutorial.once(p, said, "tutorial.myhunterxh." + said);
    }
}
