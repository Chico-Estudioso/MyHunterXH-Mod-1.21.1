package com.myhunterxh.entity;

import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/**
 * Lo que solo sabe hacer un cuerpo, con los ticks que dura en su modelo. Lo pide el combate con {@link AbstractNenNpc#perform} y solo se ve: no cambia ni un golpe. Que cada uno
 * exista y dure lo que pone aquí lo mira {@code BodyTests}.
 */
public enum NpcFeat {
    /** Se clava el Ojo de Aura en el pecho. */
    TALISMAN("carmesi_corazon", "phase2", 52, true),
    NODES_OPEN("carmesi_corazon", "open", 18, true),
    NODES_SHUT("carmesi_corazon", "shut", 20, true),
    /** Las raíces que le salen de la espalda, lo que dura su aviso; y el tirón con el que brotan. */
    ROOTS_WARN("carmesi_corazon", "wind_roots", 26, false),
    ROOTS("carmesi_corazon", "hit_roots", 24, false),
    HEART_FALLS("carmesi_corazon", "death", 80, true),
    /** Chasquea los dedos en el 12. */
    LIGHTS("carmesi_arteria", "lights", 48, true),
    ARTERY_FALLS("carmesi_arteria", "death", 80, true),
    /** El aviso de su carrera. Lo que dura se queda parada y se le puede pegar ({@link com.myhunterxh.foe.FoeMind#warns}). */
    CHARGE("carmesi_vena", "charge", 25, false),
    DASH("carmesi_vena", "dash", 14, false),
    VEIN_FALLS("carmesi_vena", "death", 88, true),
    /** Le rompes una máquina, y le rompes la última. */
    BROKEN("carmesi_sangrador", "broken", 18, true),
    ALONE("carmesi_sangrador", "alone", 38, true),
    BLEEDER_FALLS("carmesi_sangrador", "death", 88, true),
    /** El aura le revienta el brazo. */
    BURST("forzado", "burst", 28, true),
    FORCED_FALLS("forzado", "death", 92, true);

    /** Otra manera de andar, además de {@code walk}, con lo que avanza en una vuelta de piernas, en píxeles del modelo. */
    public enum Gait {
        NODES_OPEN("carmesi_corazon", "walk_open", 43.3F), NODES_SHUT("carmesi_corazon", "walk_shut", 22);

        public final String body, clip;
        public final float step;

        Gait(String who, String clip, float step) {
            this.body = who + "_body";
            this.clip = clip;
            this.step = step;
        }

        @Nullable
        static Gait of(String body, String clip) {
            for (Gait g : values()) if (g.body.equals(body) && g.clip.equals(clip)) return g;
            return null;
        }
    }

    public final String body, clip;
    public final int ticks;
    /** Ni un golpe corriente ni un gesto menor lo cortan. */
    public final boolean whole;

    NpcFeat(String who, String clip, int ticks, boolean whole) {
        this.body = who + "_body";
        this.clip = clip;
        this.ticks = ticks;
        this.whole = whole;
    }

    static List<NpcFeat> of(String body) { return Arrays.stream(values()).filter(f -> f.body.equals(body)).toList(); }

    /** Lo que tarda en caer a su manera. Cero: cae como cualquiera. */
    public static int fall(String body) { return of(body).stream().filter(f -> f.clip.equals("death")).mapToInt(f -> f.ticks).findFirst().orElse(0); }

    /** Lo que se queda de rodillas después. Da tiempo a su última frase: la que más tarda en llegar es la del Corazón, en la vuelta de la semilla. El Forzado no dice nada. */
    public static int kneels(String body) { return body.equals(FORCED_FALLS.body) ? 30 : 110; }
}
