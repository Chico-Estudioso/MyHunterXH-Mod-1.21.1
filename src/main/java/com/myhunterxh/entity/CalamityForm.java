package com.myhunterxh.entity;

import com.myhunterxh.dimension.continent.Realm;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Las Calamidades que ya tienen cuerpo, y cuándo pega cada uno de sus gestos. No son enemigos: el combate sigue siendo de {@code BreathEncounter} y esto solo dice qué hace ella
 * mientras. Los tics salen de sus animaciones en {@code art_templates/modelos/<id>_mueve.js}, y {@code CalamityTests} mira que sean los mismos.
 */
public enum CalamityForm {

    /** Va enroscada en un travesaño que cuelga del badajo de la campana grande: baja de ahí y ahí se vuelve. */
    HELLBELL(Realm.DUNAS, 4.2, true, 1.6F, "", 0, 0, 60, Map.of(
            Move.BLOW, new Gesture("attack", 24, 24, 44, 1),
            Move.SWEEP, new Gesture("cast", 14, 34, 52, 1),
            Move.ASK, new Gesture("listen", 54, 54, 68, 2),
            Move.ROAR, new Gesture("phase2", 16, 30, 48, 1))),
    /** De las rodillas para abajo son raíces: los pies no se mueven, y se gira por la cintura, hasta donde haga falta, como un tallo. */
    BRION(Realm.TIERRA_ROJA, 0, false, 0, "waist", 360, 2.2F, 64, Map.of(
            Move.BLOW, new Gesture("attack", 26, 26, 48, 0),
            Move.SWEEP, new Gesture("cast", 34, 34, 58, 1),
            Move.ASK, new Gesture("drink", 46, 46, 66, 2),
            Move.ROAR, new Gesture("phase2", 16, 30, 52, 1))),
    TIZNE(Realm.FRAGUAS, 0, false, 2.4F, "head", 35, 4, 80, Map.of(
            Move.BLOW, new Gesture("attack", 28, 56, 78, 1),
            Move.SWEEP, new Gesture("cast", 34, 34, 60, 1),
            Move.ASK, new Gesture("brand", 52, 52, 68, 1), // espera a dar el tercer martillazo
            Move.ROAR, new Gesture("phase2", 17, 30, 56, 1))),
    /** La cuna pesa: ella gira la cabeza antes. */
    NANA(Realm.TIERRA_VIVA, 0, false, 0.8F, "head", 50, 3, 88, Map.of(
            Move.BLOW, new Gesture("attack", 22, 22, 40, 1),
            Move.ASK, new Gesture("hush", 48, 48, 64, 2),
            Move.NOTE, new Gesture("cast", 8, 8, 22, 1),
            Move.LISTEN, new Gesture("listen", 0, 0, 0, 1),
            Move.ROAR, new Gesture("phase2", 17, 30, 56, 1)));

    /** Lo que se le puede pedir. Cada una lo hace a su manera, y lo que no tenga no lo hace. */
    public enum Move {
        /** El golpe que cae bajo tus pies. */ BLOW,
        /** Los anillos o los radios: lo que barre el círculo. */ SWEEP,
        /** Lo que te pide. */ ASK,
        /** Una nota de la serie. */ NOTE,
        /** Ahora te toca a ti. */ LISTEN,
        /** A mitad de camino, o nada más despertar. */ ROAR
    }

    /**
     * @param clip   el nombre de la animación
     * @param first  el tic en que da el primer golpe, o en que acaba lo que pide
     * @param last   el del último: hasta ahí nadie la corta porque sí
     * @param length lo que dura entera, o 0 si se repite hasta que se le diga otra cosa
     * @param rank   lo que importa que se vea: lo que más, corta a lo que menos
     */
    public record Gesture(String clip, int first, int last, int length, int rank) {
        public boolean isLoop() { return length == 0; }
    }

    /** Lo que crecen al salir del taller: allí se modelan a la mitad. */
    public static final float SCALE = 2;

    public final String id;
    public final Realm realm;
    /** Lo alto que va sobre el suelo, y si llega desde arriba en vez de salir del foso. */
    public final double lift;
    public final boolean fromAbove;
    /** Grados que gira por tick para mirarte. */
    public final float turn;
    /** El hueso con el que mira de más, hasta dónde y a qué paso. */
    public final String neck;
    public final float twist, bend;
    /** Los tics que tarda en dormirse. */
    public final int sleep;
    private final Map<Move, Gesture> gestures = new EnumMap<>(Move.class);

    CalamityForm(Realm realm, double lift, boolean fromAbove, float turn, String neck, float twist, float bend, int sleep, Map<Move, Gesture> gestures) {
        this.id = realm.calamity;
        this.realm = realm;
        this.lift = lift;
        this.fromAbove = fromAbove;
        this.turn = turn;
        this.neck = neck;
        this.twist = twist;
        this.bend = bend;
        this.sleep = sleep;
        this.gestures.putAll(gestures);
    }

    @Nullable
    public Gesture gesture(Move move) { return gestures.get(move); }

    /** La de esa guarida, o null si todavía no tiene modelo. */
    @Nullable
    public static CalamityForm of(Realm realm) {
        for (CalamityForm f : values()) if (f.realm == realm) return f;
        return null;
    }
}
