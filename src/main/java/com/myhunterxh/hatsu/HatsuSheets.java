package com.myhunterxh.hatsu;

import com.myhunterxh.hatsu.element.Element;
import com.myhunterxh.hunt.Wound;
import com.myhunterxh.nen.NenType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.myhunterxh.hatsu.CastFocus.*;

/**
 * La ficha de cada Hatsu: todo lo que no es su efecto, en una línea. Quién lo enseña, el gesto, la herida que deja, su elemento, con qué choca, si solo te
 * toca a ti y si ya tiene dibujo. Las demás listas ({@link CastFocus}, {@code Clashing}, {@code Elements}, {@code Wounds}, {@code InHandler},
 * {@code HatsuLook} y {@code HatsuUmbrellas}) salen de aquí: <b>un Hatsu nuevo se apunta solo en esta</b>. Lo que hace va aparte, en {@code hatsu/techniques/}.
 */
public final class HatsuSheets {

    /** Lo que enseña un instructor, en el orden en que se aprende. */
    public record Lessons(String mentor, String id, String display, NenType type, MentorRank rank, List<Sheet> sheets) {}

    private static final Map<String, Sheet> ALL = new LinkedHashMap<>();
    private static final List<Lessons> LESSONS = new ArrayList<>();

    private HatsuSheets() {}

    static {
        // ── Principiante
        teaches("gon", "gon_jajanken", "Jajanken", NenType.ENHANCER, MentorRank.PRINCIPIANTE,
                is("jajanken_rock", ROCK).wound(Wound.BLUNT).element(Element.GOLPE).clash(6),
                is("aura_burst", SKY).element(Element.VIENTO).clash(5),
                is("jajanken_scissors", FINGER).wound(Wound.BLADE));
        teaches("killua", "killua_lightning", "Electricidad de los Zoldyck", NenType.TRANSMUTER, MentorRank.PRINCIPIANTE,
                is("lightning_palm", PALM).wound(Wound.FIRE).element(Element.RAYO),
                is("speed_burst", BODY).noClash().alone(),
                is("electric_dash", BODY).wound(Wound.FIRE).element(Element.RAYO),
                is("blink_step", BODY).alone());
        teaches("leorio", "leorio_medic", "Nen Médico", NenType.EMITTER, MentorRank.PRINCIPIANTE,
                is("nen_punch_ranged", FIST).wound(Wound.BLUNT).element(Element.GOLPE).clash(24).shared(),
                is("medical_nen", CLASP).alone(),
                is("nen_wave", PALMS).element(Element.VIENTO),
                is("blood_lance", THROW).wound(Wound.POINT).element(Element.FUEGO).clash(24).shared());
        teaches("kurapika", "kurapika_chains", "Cadenas del Clan Kurta", NenType.CONJURER, MentorRank.PRINCIPIANTE,
                is("nen_chain", GROUND).wound(Wound.POINT),
                is("dowsing_chain", THROW).unwritten().wound(Wound.BLUNT).element(Element.GOLPE),
                is("judgment_chain", THROW).wound(Wound.POINT));
        teaches("illumi", "illumi_needles", "Agujas de Illumi", NenType.MANIPULATOR, MentorRank.PRINCIPIANTE,
                is("needle_curse", THROW).wound(Wound.POINT),
                is("pin_needle", THROW).wound(Wound.POINT),
                is("hypnotic_needle", THROW).wound(Wound.POINT));
        teaches("pairo", "pairo_senses", "Sentidos de Pairo", NenType.SPECIALIST, MentorRank.PRINCIPIANTE,
                is("nen_vision", MIND).unwritten().alone(),
                is("nen_whisper", FIST).element(Element.HIELO).clash(20),
                is("aura_sense", MIND));

        // ── Avanzado
        teaches("biscuit", "biscuit_training", "Entrenamiento de Bisky", NenType.ENHANCER, MentorRank.AVANZADO,
                is("muscle_reinforce", BODY).noClash().alone(),
                is("nen_regen_boost", CLASP).unwritten().alone(),
                is("cookie_heal", CLASP).noClash().alone(),
                is("aura_ward", FIST).wound(Wound.BLUNT).element(Element.GOLPE).clash(6));
        teaches("hisoka", "hisoka_bungee", "Bungee Gum", NenType.TRANSMUTER, MentorRank.AVANZADO,
                is("bungee_gum", THROW).wound(Wound.BLUNT),
                is("texture_surprise", PALM).alone(),
                is("bungee_pull", PALM).unwritten().wound(Wound.BLUNT),
                is("frost_nova", GROUND).element(Element.HIELO));
        teaches("razor", "razor_demons", "Demonios de Razor", NenType.EMITTER, MentorRank.AVANZADO,
                is("nen_ball", PALMS).element(Element.FUEGO).clash(24).shared(),
                is("devils_gallery", FINGER),
                is("nen_volley", FINGER).element(Element.FUEGO).clash(16).shared(),
                is("flame_field", GROUND).wound(Wound.FIRE).element(Element.FUEGO).noClash());
        teaches("shizuku", "shizuku_demechan", "Deme-chan", NenType.CONJURER, MentorRank.AVANZADO,
                is("deme_chan", CLASP).wound(Wound.BLUNT),
                is("nen_shield", PALM).alone(),
                is("nen_barrier", PALMS).alone());
        teaches("kortopi", "kortopi_gallery", "Galería de Kortopi", NenType.CONJURER, MentorRank.AVANZADO,
                is("gallery_fake", CLASP).noClash().alone(),
                is("copy_object", CLASP).unwritten().noClash().alone(),
                is("fake_double", CLASP).alone());
        teaches("pouf", "pouf_powder", "Polvo de Pouf", NenType.MANIPULATOR, MentorRank.AVANZADO,
                is("scale_powder", PALM),
                is("spiritual_message", MIND).unwritten(),
                is("spore_cloud", GROUND).unwritten().again(THROW).element(Element.VENENO));

        // ── Maestro
        teaches("uvogin", "uvogin_bigbang", "Big Bang", NenType.ENHANCER, MentorRank.MAESTRO,
                is("big_bang_impact", SLAM).wound(Wound.BLUNT).element(Element.GOLPE).clash(10),
                is("skin_fortification", FIST).wound(Wound.BLUNT).element(Element.GOLPE).clash(10),
                is("nen_roar", BODY).wound(Wound.BLUNT).element(Element.VIENTO));
        teaches("silva", "silva_orbs", "Esferas de Silva", NenType.TRANSMUTER, MentorRank.MAESTRO,
                is("double_orb", PALMS).ownElement().clash(24).shared(),
                is("rhythm_echo", CLASP).ownElement(),
                is("ripper_cyclotron", FIST).wound(Wound.BLADE).ownElement().clash(24).shared(),
                is("chain_lightning", PALM).wound(Wound.FIRE).element(Element.RAYO));
        teaches("meruem", "meruem_king", "Aura del Rey", NenType.EMITTER, MentorRank.MAESTRO,
                is("aura_radiation", BODY).element(Element.VENENO).clash(6.5),
                is("nen_absorption", CLASP),
                is("rose_bomb", THROW).wound(Wound.FIRE).element(Element.FUEGO).clash(14).shared(),
                is("star_rain", SKY).element(Element.FUEGO));
        teaches("neferpitou", "pitou_puppets", "Marionetas de Pitou", NenType.CONJURER, MentorRank.MAESTRO,
                is("doctor_blythe", CLASP).noClash().alone(),
                is("terpsichora", SKY).wound(Wound.BLUNT).alone(),
                is("puppeteer_dance", FINGER).wound(Wound.BLADE));
        teaches("morel", "morel_smoke", "Humo de Morel", NenType.MANIPULATOR, MentorRank.MAESTRO,
                is("deep_purple", CLASP),
                is("smoky_jail", GROUND),
                is("smoke_clone", BODY).alone());
        teaches("ging", "ging_nen", "Nen de Ging", NenType.SPECIALIST, MentorRank.MAESTRO,
                is("nen_copy", MIND),
                is("aura_reading", MIND),
                is("nen_insight", MIND),
                is("gravity_well", SKY).wound(Wound.BLUNT));

        // ── Los doce que llegaron después: de uno a tres cada uno
        teaches("machi", "machi_threads", "Hilos de Machi", NenType.TRANSMUTER, MentorRank.AVANZADO,
                is("aura_web", THROW).wound(Wound.BLADE).clash(7).undrawn(),
                is("bone_thorns", PALM).wound(Wound.POINT).clash(7).undrawn());
        teaches("kalluto", "kalluto_paper", "Papeles de Kalluto", NenType.MANIPULATOR, MentorRank.AVANZADO,
                is("paper_folding", THROW).unwritten().undrawn(),
                is("mirages", MIND).unwritten().undrawn());
        teaches("nobunaga", "arms_shu", "Las armas y el Shu", NenType.ENHANCER, MentorRank.AVANZADO); // ningún Hatsu: weapon/Drill
        teaches("komonrra", "komonrra_nodes", "Nodos de Komonrra", NenType.TRANSMUTER, MentorRank.AVANZADO,
                is("node_fist", PALM).wound(Wound.BLUNT).element(Element.GOLPE).undrawn(),
                is("aura_whirl", GUARD).wound(Wound.BLUNT).element(Element.VIENTO).undrawn(),
                is("sixty_four", PALMS).wound(Wound.BLUNT).undrawn());
        teaches("kuin_lila", "kuin_lila_nodes", "Patadas de Kuin Lila", NenType.ENHANCER, MentorRank.AVANZADO,
                is("whirl_kick", BODY).unwritten().wound(Wound.BLUNT).element(Element.GOLPE).undrawn(),
                is("eight_nodes", BODY).alone().undrawn());
        teaches("porporoncho_sharp", "porporoncho_ink", "Tinta de Porporoncho", NenType.CONJURER, MentorRank.AVANZADO,
                is("living_ink", DRAW).unwritten().wound(Wound.BLADE).undrawn(),
                is("scale_model", PALMS).unwritten().alone().undrawn());
        teaches("virsical", "virsical_ground", "Bajo tierra", NenType.MANIPULATOR, MentorRank.AVANZADO,
                is("mole", GROUND).unwritten().again(LEAP).wound(Wound.BLUNT).element(Element.GOLPE).undrawn(),
                is("branches", GROUND).wound(Wound.BLUNT).element(Element.GOLPE).undrawn()); // de Conjurador, el tipo de al lado: así está en su ficha
        teaches("ronoban", "ronoban_iron", "Hierro de Ronoban", NenType.MANIPULATOR, MentorRank.AVANZADO,
                is("iron_dust", STRINGS).wound(Wound.BLUNT).noClash().undrawn());
        teaches("sosta", "sosta_scalpel", "Bisturí de Sosta", NenType.EMITTER, MentorRank.AVANZADO,
                is("aura_scalpel", DRAW).unwritten().wound(Wound.BLADE).undrawn());
        teaches("melody", "melody_flute", "Flauta de Melody", NenType.MANIPULATOR, MentorRank.MAESTRO,
                is("three_beast_flute", CLASP).wound(Wound.POINT).undrawn());
        teaches("quilate", "quilate_gold", "Oro de Quilate", NenType.CONJURER, MentorRank.MAESTRO,
                is("spider_gold", CLASP).unwritten().noClash().alone().undrawn());
        teaches("infernal", "infernal_fists", "Puños de Ínfernal", NenType.ENHANCER, MentorRank.MAESTRO,
                is("ember_fists", FIST).unwritten().element(Element.FUEGO).undrawn());

        // ── Los del cuerpo: no los enseña ningún instructor
        birth(is("rayo_vital", PALM),
                is("control_sangre", STRINGS).again(THROW).wound(Wound.POINT),
                is("brazo_cable", PALM).wound(Wound.BLUNT).element(Element.GOLPE),
                is("marea", RAISE).wound(Wound.BLUNT).element(Element.AGUA),
                is("aullido", HOWL),
                is("mollogones", GUARD).wound(Wound.BLADE).alone());
        birth(is("bandada", GUARD).undrawn(),
                is("niebla_roja", BODY).alone().undrawn(),
                is("canon_nucleo", CLASP).clash(14).undrawn(),
                is("burbuja", GROUND).alone().undrawn(),
                is("desgarro", DRAW).wound(Wound.BLADE).undrawn(),
                is("dentellada", PALM).wound(Wound.POINT).undrawn());

        // ── Montados y sin sitio: funcionan, pero no salen jugando hasta que el autor diga quién los enseña
        waiting( // materia: los de MatterHatsu
                is("mist_field", BODY).undrawn(),
                is("open_sea", RAISE).unwritten().wound(Wound.BLUNT).element(Element.AGUA).undrawn());
        waiting( // mente: los de TrickHatsu
                is("two_in_one", BODY).alone().undrawn(),
                is("blood_rite", GROUND).undrawn(),
                is("five_hearts", PALM).wound(Wound.POINT).noClash().undrawn());
        waiting( // dentro: los de InnerHatsu, que antes eran habilidades natas
                is("perfect_pulse", MIND).unwritten().alone().undrawn(),
                is("life_thread", STRINGS).alone().undrawn(),
                is("element_lord", BODY).unwritten().ownElement().undrawn()); // el que elija: hatsu/inner/Lord
    }

    private static void teaches(String mentor, String id, String display, NenType type, MentorRank rank, Sheet... sheets) {
        LESSONS.add(new Lessons(mentor, id, display, type, rank, List.of(sheets)));
        birth(sheets);
    }

    private static void birth(Sheet... sheets) {
        for (Sheet s : sheets) if (ALL.put(s.id, s) != null) throw new IllegalStateException("Dos fichas de " + s.id);
    }

    /** Hechos y probados, a la espera de quien los enseñe: entonces su ficha pasa a la de esa persona. */
    private static void waiting(Sheet... sheets) {
        birth(sheets);
        for (Sheet s : sheets) s.waiting = true;
    }

    /** ¿Está hecho y todavía no lo enseña nadie? Solo se aprende con una orden. */
    public static boolean isWaiting(String id) {
        Sheet s = ALL.get(id);
        return s != null && s.waiting;
    }

    private static Sheet is(String id, CastFocus gesture) { return new Sheet(id, gesture); }

    /** La ficha de una técnica, o null: las del Creador no tienen. */
    public static @Nullable Sheet get(String id) { return ALL.get(id); }

    /** ¿Lo pueden lanzar también los clones? */
    public static boolean isShared(String id) { return ALL.get(id) instanceof Sheet s && s.shared; }

    public static Collection<Sheet> all() { return Collections.unmodifiableCollection(ALL.values()); }

    public static List<Lessons> lessons() { return Collections.unmodifiableList(LESSONS); }

    public static final class Sheet {

        public final String id;
        private final CastFocus gesture;
        private CastFocus again;
        private Wound wound = Wound.AURA;
        private @Nullable Element element;
        private boolean own, alone, undrawn, waiting, shared, unwritten;
        private double clash = -1;

        private Sheet(String id, CastFocus gesture) {
            this.id = id;
            this.gesture = this.again = gesture;
        }

        /** El gesto del segundo toque, si no es el mismo. */
        private Sheet again(CastFocus other) { again = other; return this; }

        /** Cómo hiere a una presa, si no es solo con aura. */
        private Sheet wound(Wound kind) { wound = kind; return this; }

        /** De qué está hecha. Tiene que dejarlo de verdad: lo mira {@code HatsuTests}. */
        private Sheet element(Element kind) { element = kind; return this; }

        /** Lleva el elemento de quien la lanza. */
        private Sheet ownElement() { own = true; return this; }

        /** A cuántos bloques choca: algo menos de lo que alcanza a media carga, para que al ganar dé. */
        private Sheet clash(double blocks) { clash = blocks; return this; }

        /** Se carga, pero cura, mejora, invoca o deja una zona: no hay con qué chocar. */
        private Sheet noClash() { clash = 0; return this; }

        /** Solo te toca a ti: esconderla con In no serviría de nada. */
        private Sheet alone() { alone = true; return this; }

        /** Sale de quien lo lanza hacia donde mira: con el Clon de Humo pueden soltarlo todos a la vez ({@code hatsu/trick/Clones}). */
        private Sheet shared() { shared = true; return this; }

        /** No cabe en un pergamino ({@code letter/Written}): pide dos toques, algo elegido antes, más órdenes o algo en la mano de quien la lanza. */
        private Sheet unwritten() { unwritten = true; return this; }

        /** Todavía no tiene su dibujo en {@code client/hatsu/Looks}. */
        private Sheet undrawn() { undrawn = true; return this; }

        public CastFocus gesture() { return gesture; }
        public CastFocus gestureAgain() { return again; }
        public Wound wound() { return wound; }
        public @Nullable Element element() { return element; }
        public boolean hasOwnElement() { return own; }
        public boolean isAlone() { return alone; }
        public boolean isDrawn() { return !undrawn; }
        /** ¿Se puede escribir en un pergamino? Las que se mantienen y las que no se copian tampoco: eso ya lo dice {@code letter/Written}. */
        public boolean isWritable() { return !unwritten; }
        public double reach() { return Math.max(0, clash); }
        /** ¿Se ha pensado ya si choca? */
        public boolean isClashDecided() { return clash >= 0; }
    }
}
