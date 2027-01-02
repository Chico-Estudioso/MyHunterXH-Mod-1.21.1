package com.myhunterxh.story;

import com.myhunterxh.expedition.ActFour;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.plot.Cast;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Quién dice una línea. En la historia las líneas empiezan por su nombre, «§6[Netero] §f…», y de ahí sale todo lo demás. Un personaje nuevo que
 * hable se apunta en {@link #KNOWN}; si no, sale sin cara.
 *
 * @param name  cómo se llama; vacío en una acotación
 * @param color el de su nombre
 * @param face  la entidad que se enseña, o vacío si no se le ve
 * @param phone tiene número: si no está delante, llama
 */
public record Speaker(String name, int color, String face, Kind kind, boolean phone) {

    /** Cómo se enseña: una persona, una voz sin cuerpo, algo escrito, lo que toca hacer, un consejo, lo que pasa sin que lo diga nadie o quien solo sale por el chat. */
    public enum Kind { PERSON, VOICE, NOTE, NEXT, TIP, SCENE, CHAT }

    /** Lo que va delante del texto: colores, el nombre entre corchetes y más colores. */
    private static final Pattern NAMED = Pattern.compile("^((?:§.)*)\\[([^\\]]{1,40})\\] ?(?:§.)*");
    private static final int[] COLORS = {0x8A8A96, 0x5B74FF, 0x55C060, 0x3FB8B8, 0xE05A5A, 0xC062E8, 0xF0B040, 0xB4B4BE,
            0x8A8A96, 0x7C8CFF, 0x6BE07A, 0x63D8E8, 0xFF7070, 0xFF80E0, 0xFFE070, 0xFFFFFF};

    private record Known(String face, Kind kind, boolean phone) {}

    /** Cómo firma la voz del Palacio. */
    public static final String NOBODY = "???";

    private static final Map<String, Known> KNOWN = new HashMap<>();

    static {
        person("Netero", "netero", true);
        person("Isaac Netero", "netero", true);
        person("Gon", "gon", true);
        person("Kurapika", "kurapika", true);
        person("El más desconocido", "", true); // nadie le ha visto la cara
        person("Cartel Yevia", Cast.YEVIA_AGENTE.actor(), true);
        person("Examinador", "examiner", false);
        person("Meruem", "meruem", false);
        person("Yango Sergon", "despierta_contigo", false);
        person("Sargento Escarlata", "veterano_mafia", false);
        person("Krust Goldon", "escudo_nen", false);
        person("Denkonito", "perseguidor_nen", false);
        person("Pirs Sitto", "tirador_nen", false);
        person("El Primero", "el_primero", false);
        person(ActFour.IVEN, "el_primero", false);
        person("Forzado", "forzado", false);
        person("Furnadoom", "furnadoom", false);
        person("La Vena", "carmesi_vena", false);
        person("Polo el Carmesí", "carmesi_sangrador", false);
        person("Arteria Carmesí", "carmesi_arteria", false);
        person("Corazón Escarlata", "carmesi_corazon", false);
        person("Carretero", "comerciante_ambulante#carretero", false);
        person("Subastador", "mercado_negro#subastador", false);
        // Los de las tramas de las profesiones (plot/Cast)
        person("Vispen", Cast.VESNA.actor(), true);
        person("Rusa", Cast.ALDANA.actor(), true);
        person("Nero", Cast.ELIO.actor(), false);
        person("Masup", Cast.BRUNA.actor(), false);
        person("Reinycap", Cast.TEO.actor(), false);
        person("Tinta", Cast.TINTA.actor(), false);
        person("Mateo", Cast.ABEL.actor(), true);
        person("Kit", Cast.RUTH.actor(), false);
        person("Kasimir", Cast.KASIMIR.actor(), false);
        person("Odile", Cast.ODILE.actor(), false);
        person("Nadir", Cast.NADIR.actor(), true);
        person("Estrada", Cast.HUGO.actor(), true);
        person("Nico", Cast.NICO.actor(), true);
        person("Elvira", Cast.ELVIRA.actor(), true);
        person("Nora", Cast.NORA.actor(), true);
        person("Lila", Cast.LILA.actor(), true);
        person("Clara", Cast.CLARA.actor(), true);
        person("Julio", Cast.JULIO.actor(), true);
        person("Basaltar", Cast.BALTASAR.actor(), true);
        person("Luna", Cast.DALIA.actor(), true);
        person("Luna Fall", Cast.DALIA_CARA.actor(), false); // con la cara al aire, con su nombre entero
        person("Tino", Cast.TINO.actor(), false);
        person("Magna", Cast.MAGDA.actor(), false);
        person("Bravinio", Cast.OVIDIO.actor(), false);
        person("Kams", Cast.REMEDIOS.actor(), false);
        person("Lance", Cast.OSVALDO_HOY.actor(), true);
        person("YaporAky", Cast.TEMPRANO.actor(), false);
        person("Simón", Cast.TEMPRANO.actor(), false); // el mismo, con su nombre
        person("Leorio", "leorio", true);
        // Los demás instructores, por su nombre en pantalla (mentor/meet)
        for (String one : new String[] {"Killua", "Illumi", "Pairo", "Biscuit", "Hisoka", "Shizuku", "Kortopi", "Silva", "Morel", "Ging", "Razor", "Pouf", "Uvogin", "Neferpitou",
                "Machi", "Kalluto", "Melody", "Nobunaga", "Komonrra", "Quilate", "Virsical", "Ronoban", "Sosta"}) person(one, one.toLowerCase(java.util.Locale.ROOT), true);
        person("Kuin Lila", "kuin_lila", true);
        person("Porporoncho", "porporoncho_sharp", true);
        person("Ínfernal", "infernal", true);
        person("Lázaro", Cast.LAZARO.actor(), false);
        person("Mina", Cast.MINA.actor(), false);
        person("Crimson", Cast.GENARO.actor(), false);
        person("Tomasa", Cast.TOMASA.actor(), false);
        person("Rita", Cast.RITA.actor(), false);
        person("Celia", Cast.CELIA.actor(), false);
        person("Bartolo", Cast.BARTOLO.actor(), false);
        person("Pura", Cast.PURA.actor(), false);
        person("Eusebio", Cast.EUSEBIO.actor(), false);
        // Los de la aldea de los humanos (village/tale)
        person("Bilina", Cast.ALA_GUARDIA.actor(), false);
        person("Ruxiona", Cast.ALA_MAYOR.actor(), false);
        person("Kibara", Cast.ALA_HERRERA.actor(), false);
        person("Pablo", Cast.ALA_HUESPED.actor(), false);
        for (String eater : new String[] {"Caníbal", "Cannibal"}) person(eater, Cast.BOCA_VECINO.actor(), false); // y su vecina: la cara la dice quien habla (village/Sayings)
        for (String twin : new String[] {"Un Grin", "One Grin"}) person(twin, Cast.ALA_GEMELO.actor(), false);
        for (String other : new String[] {"El otro", "The other"}) person(other, Cast.ALA_OTRO.actor(), false);
        for (String guard : new String[] {"Guardia", "Guard"}) person(guard, Cast.GUARDIA.actor(), false);
        for (String thief : new String[] {"Ladrón", "Thief"}) person(thief, Cast.LADRON.actor(), false);
        for (String owner : new String[] {"Su dueño", "Its owner"}) person(owner, Cast.DUENO.actor(), false);
        for (String chaser : new String[] {"Perseguidor", "Pursuer"}) person(chaser, Cast.PERSEGUIDOR.actor(), false);
        for (String lost : new String[] {"Errante", "Wanderer"}) person(lost, Cast.ERRANTE.actor(), false); // happening/Wanderer
        for (String clerk : new String[] {"Funcionario", "Clerk"}) person(clerk, Cast.FUNCIONARIO.actor(), false);
        for (String door : new String[] {"Su madre", "Her mother"}) KNOWN.put(door, new Known("", Kind.VOICE, false)); // habla desde el otro lado de la puerta
        for (String fermin : new String[] {"Fermín", "Fermin"}) person(fermin, Cast.FERMIN.actor(), true);
        for (String she : new String[] {"La voz", "The voice"}) KNOWN.put(she, new Known("", Kind.VOICE, true)); // solo se le ve al final
        for (String lia : new String[] {"Lía", "Lia"}) person(lia, Cast.LIA.actor(), false);
        for (String he : new String[] {"El 201", "The 201"}) person(he, Cast.NADIR.actor(), false);
        for (String alive : new String[] {"Superviviente", "Survivor"}) person(alive, Cast.TESTIGO.actor(), false);
        for (String thug : new String[] {"Matón", "Thug"}) person(thug, Cast.MATON.actor(), false);
        for (String voice : new String[] {"Voz", "Voz de la isla", "La grieta", "Sunna", "Sergon"}) KNOWN.put(voice, new Known("", Kind.VOICE, false));
        KNOWN.put(NOBODY, new Known("", Kind.CHAT, false));
        for (String note : new String[] {"Cuaderno de Rimbanen", "Rimbanen's notebook", "Hoja de Sergon", "Sergon's page", "Recibo", "Receipt", "El papel", "The paper"}) KNOWN.put(note, new Known("", Kind.NOTE, false));
        for (String next : new String[] {"Objetivo", "Goal", "Objective"}) KNOWN.put(next, new Known("", Kind.NEXT, false));
        for (String tip : new String[] {"Consejo", "Tip", "Historia", "Story"}) KNOWN.put(tip, new Known("", Kind.TIP, false));
    }

    private static void person(String name, String face, boolean phone) { KNOWN.put(name, new Known(face, Kind.PERSON, phone)); }

    public static final Speaker SCENE = new Speaker("", 0x9A96A8, "", Kind.SCENE, false);

    /** De quién es una línea. Lo que no lleva nombre es una acotación. */
    public static Speaker of(String line) {
        Matcher m = NAMED.matcher(line);
        if (!m.find()) return SCENE;
        int color = 0xF0B040;
        for (int i = 0; i + 1 < m.group(1).length(); i += 2) {
            int digit = Character.digit(m.group(1).charAt(i + 1), 16);
            if (digit >= 0) color = COLORS[digit];
        }
        Known known = KNOWN.get(m.group(2));
        if (known == null) return new Speaker(m.group(2), color, "", Kind.PERSON, false);
        return new Speaker(m.group(2), color, known.face, known.kind, known.phone);
    }

    public static Speaker of(Teacher t) {
        return new Speaker(t.display().getString(), t.type().getColor(), t.id, Kind.PERSON, true);
    }

    /** ¿Sabe el juego quién es? Lo miran las pruebas. */
    public static boolean isKnown(String name) { return KNOWN.containsKey(name); }

    /** El nombre que pone en la línea, que ya va en el idioma de quien la lee; si no pone ninguno, {@code or}. */
    public static String nameIn(String line, String or) {
        Matcher m = NAMED.matcher(line);
        return m.find() ? m.group(2) : or;
    }

    /** La línea sin el nombre de delante. */
    public static String words(String line) {
        Matcher m = NAMED.matcher(line);
        return (m.find() ? line.substring(m.end()) : line.replaceFirst("^(?:§.)+", "")).strip();
    }

    /** El tono de su voz al escribirse el texto: siempre el mismo para la misma persona. */
    public float pitch() {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "gon" -> 1.45F;
            case "netero", "isaac netero" -> 0.78F;
            case "meruem", "el primero" -> 0.62F;
            case "kurapika" -> 1.12F;
            default -> 0.8F + Math.floorMod(name.hashCode(), 60) / 100.0F;
        };
    }
}
