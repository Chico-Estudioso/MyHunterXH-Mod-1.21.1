package com.myhunterxh.mentor.post;

import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.capability.INenCapability;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
/**
 * Los ocho asuntos entre dos instructores ({@code docs/GUION-INSTRUCTORES.md}): tres recados y una escena en casa de uno de los dos. Lo que se dice está en
 * {@code affair.myhunterxh.<asunto>.*}, con el nombre de quien habla delante; lo que no lleva nombre es lo que pasa. Quién lleva qué a quién lo dicen los dos nombres: los recados
 * van del primero al segundo, de vuelta, y otra vez al segundo.
 */
public enum Affair {

    HERMANOS(Teacher.MACHI, Teacher.QUILATE, Teacher.MACHI, 7, 3, 3, 4),
    ESPERA(Teacher.NOBUNAGA, Teacher.UVOGIN, Teacher.NOBUNAGA, 7, 3, 3, 3),
    COPIA(Teacher.PORPORONCHO_SHARP, Teacher.KORTOPI, Teacher.KORTOPI, 4, 3, 2, 2),
    CARTAS(Teacher.LEORIO, Teacher.SOSTA, Teacher.LEORIO, 5, 3, 3, 3),
    PARTIDA(Teacher.MERUEM, Teacher.KOMONRRA, Teacher.KOMONRRA, 7, 2, 3, 3),
    MAESTRAS(Teacher.KUIN_LILA, Teacher.BISCUIT, Teacher.KUIN_LILA, 8, 3, 3, 3),
    VECINOS(Teacher.VIRSICAL, Teacher.RONOBAN, Teacher.RONOBAN, 6, 2, 3, 3),
    PADRE(Teacher.GON, Teacher.GING, Teacher.GON, 4, 3, 3, 3);

    /** Cuántos recados hay, y el número de la escena, que va detrás. */
    public static final int TRIPS = 3, SCENE = TRIPS + 1;

    public final Teacher first, second;
    /** En casa de quién acaba. */
    public final Teacher host;
    private final int scene;
    private final int[] answers;

    /** {@code scene}: cuántas líneas tiene la escena; {@code answers}, cuántas dice quien recibe cada recado. */
    Affair(Teacher first, Teacher second, Teacher host, int scene, int... answers) {
        this.first = first;
        this.second = second;
        this.host = host;
        this.scene = scene;
        this.answers = answers;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    /** A quién hay que ir a ver en ese paso. */
    public Teacher to(int step) { return step == SCENE ? host : step == 2 ? first : second; }

    public Teacher from(int step) { return to(step) == first ? second : first; }

    /** El otro, si está en la escena. A Sosta se le lee, y Ging no viene. */
    public @Nullable Teacher guest() { return this == CARTAS || this == PADRE ? null : host == first ? second : first; }

    public boolean has(Teacher t) { return t == first || t == second; }

    /** El asunto de esa persona, o null: nadie está en dos. */
    public static @Nullable Affair of(Teacher t) { return Arrays.stream(values()).filter(a -> a.has(t)).findFirst().orElse(null); }

    public Component tr(String key, Object... args) { return Component.translatable("affair.myhunterxh." + id() + "." + key, args); }

    /** Lo que contesta quien recibe ese recado. */
    public List<Component> answer(int step) { return lines(step + ".answer", answers[step - 1]); }

    public List<Component> scene() { return lines("scene", scene); }

    List<Component> lines(String key, int many) { return IntStream.rangeClosed(1, many).mapToObj(i -> tr(key + "." + i)).toList(); }

    /** ¿Están los dos donde se les puede encontrar? A los de Greed Island, solo después de vencerlos; y Gon no cuenta nada a quien no sabe dónde está su padre. */
    public boolean isPossible(INenCapability cap) {
        if (this == PADRE) return Bonds.knows(cap, second);
        return (first.gate != Teacher.Gate.BOSS || Bonds.knows(cap, first)) && (second.gate != Teacher.Gate.BOSS || Bonds.knows(cap, second));
    }

    /** ¿Le pediría ya el primer recado? Quien lo pide tiene que fiarse de él. */
    public boolean canStart(INenCapability cap) { return Bonds.knows(cap, first) && Bonds.is(cap, first, Bonds.Level.DISCIPULO) && isPossible(cap); }
}
