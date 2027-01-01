package com.myhunterxh.hatsu;

import com.myhunterxh.hatsu.custom.CustomEffect;
import com.myhunterxh.hatsu.custom.CustomHatsuTechnique;
import com.myhunterxh.nen.NenType;

import java.util.HashMap;
import java.util.Map;

/**
 * Dónde concentra la energía cada técnica: decide la postura del cuerpo y el punto en el que se junta el aura.
 * El de cada Hatsu está en su ficha, {@link HatsuSheets}; el de cada Mau, aquí.
 */
public enum CastFocus {
    /** El puño, atrás en la cadera. Sale en un directo. */
    FIST("fist"),
    /** Entre las dos manos, al costado. Sale con las dos palmas. */
    PALMS("palms"),
    /** Una palma al frente, con la otra mano sujetando el brazo. */
    PALM("palm"),
    /** La punta de los dedos, de perfil. */
    FINGER("finger"),
    /** Sobre la mano en alto. Cae de golpe. */
    SKY("sky"),
    /** Todo el cuerpo. Revienta hacia fuera. */
    BODY("body"),
    /** Entre las palmas, delante del pecho. */
    CLASP("clasp"),
    /** La frente, con dos dedos en la sien. */
    MIND("mind"),
    /** El suelo, con una rodilla en tierra. */
    GROUND("ground"),
    /** La mano atrás, como una jabalina. */
    THROW("throw"),
    /** El puño de la Roca: un pie atrás y el brazo cargado con todo el peso, que crece a tirones con ella. */
    ROCK("rock"),
    /** El puño en alto, que cae al suelo con todo el cuerpo y se queda clavado. */
    SLAM("slam"),

    // Gestos rápidos: no se cargan, solo se sueltan. El número es cuándo sale el golpe, en ticks.
    /** Los brazos de atrás hacia arriba, con todo el cuerpo. */
    LEAP("leap", 3),
    /** De la otra cadera al frente, en arco. */
    DRAW("draw", 4),
    /** Las dos manos en alto, tirando de algo. */
    STRINGS("strings", 4),
    /** Las palmas suben desde el suelo. */
    RAISE("raise", 5),
    /** Los brazos se cruzan delante del pecho y se abren. */
    GUARD("guard", 5),
    /** Se encoge, y echa el pecho y la cabeza hacia atrás con los brazos abiertos. */
    HOWL("howl", 5),
    /** Shu: la palma recorre el arma, de la empuñadura a la punta. */
    EDGE("edge", 8),
    /** Un salto con una vuelta entera y la pierna estirada, barriendo. */
    SWEEP("sweep", 3),
    /** Una patada al frente, con el cuerpo echado atrás. */
    KICK("kick", 3),
    /** Da vueltas sobre un pie, con los brazos abiertos, y se para en seco: después se tambalea. */
    WHIRL("whirl", 3),
    /** Una ráfaga de palmas, una mano detrás de otra. */
    FLURRY("flurry", 1);

    /** Cuándo empieza la palma a recorrer el arma, en ticks. Acaba en {@code EDGE.peak}. */
    public static final float EDGE_FROM = 2.4F;

    private static final Map<String, CastFocus> BY_MAU = new HashMap<>();

    static {
        mau(LEAP, "enhancer", "enhancer_quimera");
        mau(BODY, "enhancer_furia", "aura_nova");
        mau(FIST, "enhancer_puno_certero");
        mau(PALM, "transmuter", "manipulator_fundir");
        mau(PALMS, "transmuter_quimera", "emitter", "emitter_quimera");
        mau(GROUND, "transmuter_terreno");
        mau(GUARD, "transmuter_manto", "vacuum_step");
        mau(THROW, "emitter_granada");
        mau(FINGER, "emitter_perforante", "manipulator_aguja");
        mau(DRAW, "conjurer", "conjurer_quimera", "conjurer_hoja");
        mau(RAISE, "conjurer_muro", "specialist_cupula");
        mau(STRINGS, "manipulator", "manipulator_quimera");
        mau(CLASP, "specialist", "specialist_quimera");
        mau(MIND, "specialist_campo");
    }

    /** Nombre de sus animaciones en {@code player_animations/}: {@code <id>.charge}, {@code .release} y {@code .channel}. */
    public final String id;

    /** En un gesto rápido, en qué tick sale el golpe. 0 en los que se cargan. */
    public final int peak;

    CastFocus(String id) { this(id, 0); }

    CastFocus(String id, int peak) {
        this.id = id;
        this.peak = peak;
    }

    /** No se carga: solo tiene {@code .release}. */
    public boolean isQuick() { return peak > 0; }

    /** El segundo toque, si no se hace como el primero: las esporas se saltan desde el suelo y se tiran con la mano; la sangre se llama con las dos y se lanza con una. */
    public static CastFocus again(HatsuTechnique tech) { return HatsuSheets.get(tech.id()) instanceof HatsuSheets.Sheet sheet ? sheet.gestureAgain() : of(tech); }

    private static void mau(CastFocus focus, String... ids) {
        for (String id : ids) BY_MAU.put(id, focus);
    }

    /** El gesto de una Mau. */
    public static CastFocus ofMau(String mau, NenType type) { return BY_MAU.getOrDefault(mau, of(type)); }

    public static boolean isMauMapped(String mau) { return BY_MAU.containsKey(mau); }

    /** True si la técnica tiene su punto elegido a mano. */
    public static boolean isMapped(String techniqueId) { return HatsuSheets.get(techniqueId) != null; }

    public static CastFocus of(HatsuTechnique tech) {
        if (tech instanceof CustomHatsuTechnique custom && !custom.data().effects().isEmpty()) {
            return of(custom.data().effects().get(0));
        }
        return HatsuSheets.get(tech.id()) instanceof HatsuSheets.Sheet sheet ? sheet.gesture() : of(tech.type());
    }

    /** El punto natural de cada tipo, para lo que no tenga uno propio. */
    public static CastFocus of(NenType type) {
        return switch (type) {
            case ENHANCER -> FIST;
            case TRANSMUTER -> PALM;
            case EMITTER -> PALMS;
            case CONJURER -> CLASP;
            case MANIPULATOR -> FINGER;
            case SPECIALIST -> MIND;
            default -> BODY;
        };
    }

    private static CastFocus of(CustomEffect effect) {
        return switch (effect) {
            case PROJECTILE, BEAM -> PALMS;
            case ZONE, SEED -> GROUND;
            case IMPACT -> FIST;
            case PULL, ENSNARE -> PALM;
            case CHAIN -> FINGER;
            case DASH -> BODY;
        };
    }

    public static CastFocus byOrdinal(int i) {
        CastFocus[] all = values();
        return all[Math.floorMod(i, all.length)];
    }
}
