package com.myhunterxh.foe;

import com.myhunterxh.entity.WorldNpcEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Lo que sabe hacer uno solo y nadie más: es lo que lo distingue, y siempre se nota y tiene su manera de ganarle. Lo que saben varios es una
 * costumbre ({@link Habit}). Quien no está en {@link #of} pelea como todos.
 */
public abstract class Knack {

    final WorldNpcEntity foe;

    Knack(WorldNpcEntity foe) { this.foe = foe; }

    public static @Nullable Knack of(WorldNpcEntity foe) {
        return switch (BuiltInRegistries.ENTITY_TYPE.getKey(foe.getType()).getPath()) {
            case "despierta_contigo" -> new Awakening(foe);
            case "escudo_nen" -> new Bulwark(foe);
            case "perseguidor_nen" -> new Pursuit(foe);
            // Los cazadores furtivos.
            case "furtivo_novato" -> new Whistle(foe);
            case "furtivo_trampero" -> new Snares(foe);
            case "furtivo_rastreador" -> new Tracks(foe);
            case "furtivo_tirador" -> new LongShot(foe);
            case "furtivo_medico" -> new Mending(foe);
            case "furtivo_duelista" -> new Riposte(foe);
            case "furtivo_mando" -> new CastNet(foe);
            default -> null;
        };
    }

    /** ¿Lo tiene parado lo suyo? */
    public static boolean holds(LivingEntity who) { return who instanceof WorldNpcEntity npc && npc.knack() != null && npc.knack().holds(); }

    final ServerLevel level() { return (ServerLevel) foe.level(); }

    /** Un tick, solo en el servidor. */
    public abstract void tick();

    /** Está en mitad de un gesto: ni anda ni pega. */
    public boolean holds() { return false; }

    /** Le toca usar la técnica de su tipo, y dura esos ticks. True si en su lugar hace lo suyo. */
    public boolean cast(int ticks) { return false; }

    /** Para probar: acaba ya lo que le falte para pelear en serio. */
    public void hurry() {}
}
