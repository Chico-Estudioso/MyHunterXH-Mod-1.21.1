package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Teacher;

import java.util.List;

import static com.myhunterxh.mentor.Teacher.*;

/** De quién te habla cada instructor cuando ya os lleváis bien. Es la columna del guion ({@code docs/GUION-INSTRUCTORES.md}), sin quien todavía no está en el mod. */
public final class Tells {

    private Tells() {}

    public static List<Teacher> of(Teacher from) {
        return switch (from) {
            case GON -> List.of(KILLUA, GING);
            case KILLUA -> List.of(GON);
            case LEORIO -> List.of(KURAPIKA);
            case KURAPIKA -> List.of(LEORIO, PAIRO);
            case ILLUMI -> List.of(HISOKA, KILLUA);
            case PAIRO -> List.of(KURAPIKA);
            case HISOKA, SILVA -> List.of(ILLUMI);
            case SHIZUKU -> List.of(KORTOPI);
            case KORTOPI -> List.of(SHIZUKU);
            case GING -> List.of(GON, RAZOR);
            case RAZOR -> List.of(GING);
            case POUF, NEFERPITOU -> List.of(MERUEM);
            case MERUEM -> List.of(POUF);
            case BISCUIT, MOREL, UVOGIN -> List.of(); // solo de gente que aún no está
        };
    }
}
