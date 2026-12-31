package com.myhunterxh.entity;

import com.myhunterxh.dimension.continent.Realm;
import com.myhunterxh.expedition.Districts;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Las Calamidades que ya tienen cuerpo, y cuándo pega cada uno de sus gestos. No son enemigos: el combate sigue siendo de {@code BreathEncounter} y esto solo dice qué hace ella
 * mientras. Los tics salen de sus animaciones en {@code art_templates/modelos/<id>_mueve.js}, y {@code CalamityTests} mira que sean los mismos.
 */
public enum CalamityForm {

    /** Va enroscada en un travesaño que cuelga del badajo de la campana grande: baja de ahí y ahí se vuelve. */
    HELLBELL(Realm.DUNAS, From.BELL, 4.2, 2, 1.6F, "", 0, 0, 60, Map.of(
            Move.BLOW, new Gesture("attack", 24, 24, 44, 1),
            Move.SWEEP, new Gesture("cast", 14, 34, 52, 1),
            Move.ASK, new Gesture("listen", 54, 54, 68, 2),
            Move.ROAR, new Gesture("phase2", 16, 30, 48, 1))),
    /** De las rodillas para abajo son raíces: los pies no se mueven, y se gira por la cintura, hasta donde haga falta, como un tallo. */
    BRION(Realm.TIERRA_ROJA, From.PIT, 0, 2, 0, "waist", 360, 2.2F, 64, Map.of(
            Move.BLOW, new Gesture("attack", 26, 26, 48, 0),
            Move.SWEEP, new Gesture("cast", 34, 34, 58, 1),
            Move.ASK, new Gesture("drink", 46, 46, 66, 2),
            Move.ROAR, new Gesture("phase2", 16, 30, 52, 1))),
    TIZNE(Realm.FRAGUAS, From.PIT, 0, 2, 2.4F, "head", 35, 4, 80, Map.of(
            Move.BLOW, new Gesture("attack", 28, 56, 78, 1),
            Move.SWEEP, new Gesture("cast", 34, 34, 60, 1),
            Move.ASK, new Gesture("brand", 52, 52, 68, 1), // espera a dar el tercer martillazo
            Move.ROAR, new Gesture("phase2", 17, 30, 56, 1))),
    /** La cuna pesa: ella gira la cabeza antes. */
    NANA(Realm.TIERRA_VIVA, From.PIT, 0, 2, 0.8F, "head", 50, 3, 88, Map.of(
            Move.BLOW, new Gesture("attack", 22, 22, 40, 1),
            Move.ASK, new Gesture("hush", 48, 48, 64, 2),
            Move.NOTE, new Gesture("cast", 8, 8, 22, 1),
            Move.LISTEN, new Gesture("listen", 0, 0, 0, 1),
            Move.ROAR, new Gesture("phase2", 17, 30, 56, 1))),
    /** Cuelga boca abajo de un trozo de su lago. Cierra el ojo cuando no está donde la ves, y lo pasea como un faro cuando te busca. */
    NUMA(Realm.MAR_COLGANTE, From.WATER, 5.5, 2, 1.4F, "head", 25, 3, 72, Map.of(
            Move.BLOW, new Gesture("attack", 28, 28, 48, 1),
            Move.SWEEP, new Gesture("cast", 40, 52, 64, 1),
            Move.ASK_EN, new Gesture("veil", 50, 50, 62, 1),
            Move.ASK_ZETSU, new Gesture("search", 50, 50, 64, 1),
            Move.ROAR, new Gesture("phase2", 17, 30, 52, 1))),
    /** Sentada en el suelo, sin levantarse nunca. La postura que pide la hace ella antes. */
    ZOBAE(Realm.BLANCO, From.PIT, 0, 2, 1, "head", 35, 3, 64, Map.of(
            Move.BLOW, new Gesture("attack", 24, 28, 46, 1),
            Move.SWEEP, new Gesture("cast", 30, 30, 52, 1),
            Move.ASK_TEN, new Gesture("ask_ten", 48, 48, 62, 1),
            Move.ASK_REN, new Gesture("ask_ren", 48, 48, 62, 1),
            Move.ASK_ZETSU, new Gesture("ask_zetsu", 48, 48, 62, 1),
            Move.ASK_KEN, new Gesture("ask_ken", 48, 48, 62, 1),
            Move.ASK_RYU, new Gesture("ask_ryu", 48, 48, 62, 1),
            Move.ROAR, new Gesture("phase2", 30, 38, 52, 1))),
    /** Un montón de pelo que se gira entero, con los suyos atados. Los latigazos caen tan seguidos que tirar de ti y abrazarte pasan por delante. */
    PAP(Realm.GRIETA, From.PIT, 0, 2, 1.2F, "", 0, 0, 72, Map.of(
            Move.BLOW, new Gesture("attack", 26, 26, 38, 0),
            Move.SWEEP, new Gesture("cast", 26, 48, 60, 1),
            Move.ASK, new Gesture("hug", 48, 48, 68, 2),
            Move.ROAR, new Gesture("phase2", 30, 38, 52, 1))),
    /** Son ocho, en corro por fuera del círculo: en medio taparían los huecos del gas. No pide nada: se suelta. */
    AI(Realm.SELVA, From.PIT, 0, 2.6F, 0, "", 0, 0, 76, Map.of(
            Move.BLOW, new Gesture("attack", 26, 26, 44, 0),
            Move.SWEEP, new Gesture("cast", 74, 74, 94, 1),
            Move.ROAR, new Gesture("phase2", 28, 42, 52, 1)));

    /** Por dónde sale, y por dónde se va. */
    public enum From {
        /** Del foso, de abajo arriba. */ PIT,
        /** De dentro de la campana grande, de arriba abajo. */ BELL,
        /** Del agua de la que cuelga: se abre un charco en el aire, y cae de él. */ WATER
    }

    /** Lo que se le puede pedir. Cada una lo hace a su manera, y lo que no tenga no lo hace. */
    public enum Move {
        /** El golpe que cae bajo tus pies. */ BLOW,
        /** Los anillos o los radios: lo que barre el círculo. */ SWEEP,
        /** Lo que te pide, si siempre lo hace igual. */ ASK,
        /** Y si no, según qué técnica te pida. */ ASK_TEN, ASK_REN, ASK_ZETSU, ASK_KEN, ASK_RYU, ASK_EN,
        /** Una nota de la serie. */ NOTE,
        /** Ahora te toca a ti. */ LISTEN,
        /** A mitad de camino, o nada más despertar. */ ROAR;

        public boolean isAsk() { return ordinal() >= ASK.ordinal() && ordinal() <= ASK_EN.ordinal(); }

        private static Move of(Districts.Answer what) {
            return switch (what) {
                case TEN -> ASK_TEN;
                case REN -> ASK_REN;
                case ZETSU -> ASK_ZETSU;
                case KEN -> ASK_KEN;
                case RYU -> ASK_RYU;
                case EN -> ASK_EN;
                default -> ASK;
            };
        }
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

    public final String id;
    public final Realm realm;
    public final From from;
    /** Lo alto que va sobre el suelo. */
    public final double lift;
    /** Lo que crece al salir del taller: allí se modelan, casi todas, a la mitad. */
    public final float size;
    /** Grados que gira por tick para mirarte. */
    public final float turn;
    /** El hueso con el que mira de más, hasta dónde y a qué paso. */
    public final String neck;
    public final float twist, bend;
    /** Los tics que tarda en dormirse. */
    public final int sleep;
    private final Map<Move, Gesture> gestures = new EnumMap<>(Move.class);

    CalamityForm(Realm realm, From from, double lift, float size, float turn, String neck, float twist, float bend, int sleep, Map<Move, Gesture> gestures) {
        this.id = realm.calamity;
        this.realm = realm;
        this.from = from;
        this.lift = lift;
        this.size = size;
        this.turn = turn;
        this.neck = neck;
        this.twist = twist;
        this.bend = bend;
        this.sleep = sleep;
        this.gestures.putAll(gestures);
    }

    @Nullable
    public Gesture gesture(Move move) { return gestures.get(move); }

    /** El gesto con el que pide esa técnica: el suyo propio, si lo tiene. */
    public Move ask(Districts.Answer what) { return gestures.containsKey(Move.of(what)) ? Move.of(what) : Move.ASK; }

    /** Ai no pide nada. */
    public boolean asks() { return gestures.keySet().stream().anyMatch(Move::isAsk); }

    /** Hasta dónde llega desde el centro, en bloques. */
    public double reach() { return this == AI ? 26 : 11; }

    /** La de esa guarida, o null si ahí no duerme ninguna. */
    @Nullable
    public static CalamityForm of(Realm realm) {
        for (CalamityForm f : values()) if (f.realm == realm) return f;
        return null;
    }
}
