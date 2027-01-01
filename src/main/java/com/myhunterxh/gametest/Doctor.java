package com.myhunterxh.gametest;

import com.myhunterxh.clinic.Dose;
import com.myhunterxh.clinic.Ill;
import com.myhunterxh.clinic.Patient;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Quien se ha leído el libro: mira primero, pregunta solo lo que le hace falta y nunca da un remedio sin estar seguro. Lo usan las pruebas del Médico. */
record Doctor(Ill ill, boolean heard, boolean asked) {

    /** Qué hace ahora con ese paciente. */
    enum Act { HEAR, ASK, GIVE }

    static Doctor of(Patient it) { return new Doctor(it.ill(), it.isHeard(), it.isAsked()); }

    Doctor hear() { return new Doctor(ill, true, asked); }
    Doctor ask() { return new Doctor(ill, heard, true); }

    /** Los que aún pueden ser: no hay dos con lo mismo, así que los de quienes ya están bien no cuentan. Quien miente esconde la verdad debajo de la cama. */
    private List<Ill> left(Collection<Ill> seen) { return Ill.fit(ill.knot, heard ? ill.pulse : null, asked ? ill.cause : null).stream().filter(i -> !seen.contains(i)).toList(); }

    Act next(Collection<Ill> seen) {
        List<Ill> left = left(seen);
        if (doses(left) <= 1 || heard && asked) return Act.GIVE;
        return asked || !heard && worst(left, i -> i.pulse) <= worst(left, i -> i.cause) ? Act.HEAR : Act.ASK;
    }

    /** Con cuántos remedios se puede quedar todavía, en el peor caso, si pregunta eso. */
    private static long worst(List<Ill> left, Function<Ill, Object> sign) {
        return left.stream().collect(Collectors.groupingBy(sign)).values().stream().mapToLong(Doctor::doses).max().orElse(0);
    }

    private static long doses(List<Ill> some) { return some.stream().map(i -> i.dose).distinct().count(); }

    /** Otro mal que se cura con otra cosa. */
    static Ill other(Ill ill) { return Ill.CURABLE.stream().filter(i -> i.dose != ill.dose).findFirst().orElseThrow(); }

    /** Lo que hay que apretar. */
    static String press(Act act, int bed, Ill ill) {
        return switch (act) {
            case HEAR -> "hear:" + bed;
            case ASK -> "ask:" + bed;
            case GIVE -> "give:" + bed + ":" + ill.id() + ":bag";
        };
    }

    static Dose dose(Patient it) { return it.ill().dose; }
}
