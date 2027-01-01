package com.myhunterxh.mentor;

import com.myhunterxh.hatsu.HatsuRegistry;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas.Node;
import com.myhunterxh.hatsu.umbrella.HatsuUmbrellas.Umbrella;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.mentor.meet.Meetings;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Lo próximo que puede aprender de un instructor, y de quién: es la misión «Tu próxima técnica». Las reglas son las de {@link Learning} y
 * {@link Bonds}; aquí solo se elige. Mira lo que también sabe el cliente.
 */
public record NextTechnique(Stage stage, @Nullable Teacher teacher, @Nullable Node node) {

    public enum Stage {
        /** Una técnica de una rama que ya tiene abierta. */
        LEARN,
        /** No le queda ninguna: la rama de alguien a quien ya conoce. */
        OPEN,
        /** Alguien de quien le han hablado: hay que ir a verle. */
        MEET,
        /** Que Netero le presente a alguien. Tras renacer, es por donde se empieza. */
        CALL,
        /** Que alguien le tenga confianza: entonces Netero le presentará a otro. */
        BOND
    }

    /** Null si ya no hay nada que dependa de esto: lo sabe todo, o lo que le falta es una estrella. */
    public static @Nullable NextTechnique of(INenCapability cap) {
        NextTechnique learn = nodes(cap).min(Comparator.comparingInt(g -> g.missing(cap))).orElse(null);
        if (learn != null && !learn.isFar(cap)) return learn;
        NextTechnique open = Arrays.stream(Teacher.values()).filter(t -> !cap.hasUnlockedUmbrella(t.umbrella().id()) && Bonds.knows(cap, t) && !isShut(cap, t))
                .min(Comparator.comparing((Teacher t) -> !Bonds.passed(cap, t)).thenComparing(t -> cap.getNenType().hexDistance(t.type())).thenComparing(Teacher::rank))
                .map(t -> new NextTechnique(Stage.OPEN, t, null)).orElse(null);
        if (open != null) return open;
        NextTechnique meet = cap.meet().heard().stream().filter(t -> Meetings.canGo(cap, t) && !isShut(cap, t)).min(Comparator.comparing((Teacher t) -> !cap.meet().is(t)).thenComparing(t -> cap.getNenType().hexDistance(t.type())))
                .map(t -> new NextTechnique(Stage.MEET, t, null)).orElse(null);
        if (meet != null) return meet;
        if (Bonds.canIntroduce(cap)) return new NextTechnique(Stage.CALL, null, null);
        if (learn != null) return learn;
        if (Bonds.strangers(cap).noneMatch(t -> t.rank().canTrain(cap.getHunterRank()))) return null;
        return Arrays.stream(Teacher.values()).filter(t -> Bonds.knows(cap, t) && !Bonds.is(cap, t, Bonds.Level.DISCIPULO))
                .max(Comparator.comparingInt(t -> Bonds.points(cap, t))).map(t -> new NextTechnique(Stage.BOND, t, null)).orElse(null);
    }

    /** Las que aún no sabe de las ramas abiertas. */
    private static Stream<NextTechnique> nodes(INenCapability cap) {
        return Arrays.stream(Teacher.values()).filter(t -> cap.hasUnlockedUmbrella(t.umbrella().id()))
                .flatMap(t -> t.umbrella().nodes().stream().filter(n -> !n.isRoot() && !cap.hasLearnedHatsu(n.techniqueId())).map(n -> new NextTechnique(Stage.LEARN, t, n)));
    }

    /** ¿Hoy por hoy no puede abrirle su rama? */
    private static boolean isShut(INenCapability cap, Teacher t) {
        boolean low = t.gate != Teacher.Gate.BOSS && !t.rank().canTrain(cap.getHunterRank()); // a quien ha vencido a un jefe no se le pide estrella
        return low || Learning.isTooFar(cap, t) || t.gate == Teacher.Gate.ISLAND && !Bonds.isIslandOpen(cap);
    }

    public @Nullable Umbrella branch() { return teacher == null ? null : teacher.umbrella(); }

    public @Nullable HatsuTechnique technique() { return node == null ? null : HatsuRegistry.get(node.techniqueId()); }

    /** Los usos y el vínculo que le faltan, juntos. Lo que pide una estrella que no tiene va detrás de todo lo demás. */
    private int missing(INenCapability cap) {
        return Math.max(0, Learning.uses(node) - cap.getAbilityUsage(node.parentTechniqueId())) + Math.max(0, Learning.bond(node) - Bonds.points(cap, teacher)) + (isFar(cap) ? 10_000 : 0);
    }

    /** ¿Pide más rango del que tiene? */
    private boolean isFar(INenCapability cap) {
        HatsuTechnique tech = technique();
        return tech == null || !tech.rank().canTrain(cap.getHunterRank());
    }
}
