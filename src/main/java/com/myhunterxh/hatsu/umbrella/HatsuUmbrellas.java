package com.myhunterxh.hatsu.umbrella;

import com.myhunterxh.hatsu.HatsuSheets;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.nen.NenType;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <b>Hatsus-paraguas</b> (rework del aprendizaje de Hatsus). Cada mentor tiene UN Hatsu-paraguas
 * (p. ej. Killua → "Electricidad de los Zoldyck") que agrupa sus técnicas en un pequeño <b>sub-árbol</b>
 * ramificado: una técnica raíz y dos o tres ramas que escalan. El paraguas se desbloquea completando una
 * misión de confianza del mentor; lo que pide cada rama lo dice {@link com.myhunterxh.mentor.Learning}.
 */
public final class HatsuUmbrellas {

    /** La profundidad de la cuarta técnica. No todos los instructores tienen una. */
    private static final int FOURTH = 3;

    private HatsuUmbrellas() {}

    /** Un nodo del sub-árbol: una técnica, su técnica padre (vacío si es la raíz) y su profundidad. */
    public record Node(String techniqueId, String parentTechniqueId, int depth) {
        public boolean isRoot() {
            return parentTechniqueId == null || parentTechniqueId.isEmpty();
        }
    }

    /** Un Hatsu-paraguas de un mentor: nombre, mentor, tipo, rango y sus nodos (raíz en el índice 0). */
    public record Umbrella(String id, String display, String mentorId, NenType type, MentorRank rank,
                           List<Node> nodes) {
        /** No enseña ningún Hatsu: lo suyo es otra cosa ({@code weapon/Drill}). No sale en {@link #all}. */
        public boolean isBare() { return nodes.isEmpty(); }
        /** Su primera técnica, o "" si no enseña ninguna. */
        public String rootTechniqueId() { return isBare() ? "" : nodes.get(0).techniqueId(); }
        /** Clave de traducción del nombre del paraguas (lang). {@link #display()} es el literal de respaldo. */
        public String nameKey() { return "hatsu_umbrella.myhunterxh." + id; }
    }

    private static final List<Umbrella> ALL = new ArrayList<>();
    private static final Map<String, Umbrella> BY_ID = new HashMap<>();
    private static final Map<String, Umbrella> BY_MENTOR = new HashMap<>();
    private static final Map<String, Umbrella> BY_TECHNIQUE = new HashMap<>();

    static { build(); }

    private static void def(String id, String display, String mentorId, NenType type, MentorRank rank,
                            String... techniqueIds) {
        List<Node> nodes = new ArrayList<>();
        // Todas cuelgan de la primera; la profundidad (su sitio en la lista) es lo que hace que cada una pida más que la anterior.
        for (int i = 0; i < techniqueIds.length; i++) nodes.add(new Node(techniqueIds[i], i == 0 ? "" : techniqueIds[0], i));
        Umbrella u = new Umbrella(id, display, mentorId, type, rank, nodes);
        if (!u.isBare()) ALL.add(u);
        BY_ID.put(id, u);
        BY_MENTOR.put(mentorId, u);
        for (Node n : nodes) BY_TECHNIQUE.put(n.techniqueId(), u);
    }

    /** Quién enseña qué, y en qué orden, está en {@link HatsuSheets}. Cada paraguas es el árbol de su instructor y de nadie más. */
    private static void build() {
        for (HatsuSheets.Lessons l : HatsuSheets.lessons()) def(l.id(), l.display(), l.mentor(), l.type(), l.rank(), l.sheets().stream().map(t -> t.id).toArray(String[]::new));
    }

    // ── Consulta ────────────────────────────────────────────────────────────────

    public static Collection<Umbrella> all() { return ALL; }
    public static Umbrella byId(String id) { return BY_ID.get(id); }
    public static Umbrella forMentor(String mentorId) { return BY_MENTOR.get(mentorId); }
    public static Umbrella forTechnique(String techniqueId) { return BY_TECHNIQUE.get(techniqueId); }

    /** Paraguas de un tipo de Nen concreto (puede haber varios por tipo: distintos mentores). */
    public static List<Umbrella> forType(NenType type) {
        List<Umbrella> out = new ArrayList<>();
        for (Umbrella u : ALL) if (u.type() == type) out.add(u);
        return out;
    }

    /** ¿Es la cuarta de algún instructor? Son las que más cuesta aprender, y las que puede regalar La Vena. */
    public static boolean isRare(String techniqueId) {
        Node node = nodeOf(techniqueId);
        return node != null && node.depth() >= FOURTH;
    }

    /** Busca el nodo de una técnica dentro de su paraguas (null si no pertenece a ninguno). */
    public static Node nodeOf(String techniqueId) {
        Umbrella u = BY_TECHNIQUE.get(techniqueId);
        if (u == null) return null;
        for (Node n : u.nodes()) if (n.techniqueId().equals(techniqueId)) return n;
        return null;
    }

}
