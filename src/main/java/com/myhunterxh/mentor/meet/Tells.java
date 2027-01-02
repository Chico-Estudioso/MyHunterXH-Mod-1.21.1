package com.myhunterxh.mentor.meet;

import com.myhunterxh.mentor.Teacher;

import java.util.List;

import static com.myhunterxh.mentor.Teacher.*;

/** De quién te habla cada instructor cuando ya os lleváis bien. Es la columna del guion ({@code docs/GUION-INSTRUCTORES.md}). */
public final class Tells {

    private Tells() {}

    public static List<Teacher> of(Teacher from) {
        return switch (from) {
            case GON -> List.of(KILLUA, GING);
            case KILLUA -> List.of(GON, KALLUTO);
            case LEORIO -> List.of(KURAPIKA, SOSTA);
            case KURAPIKA -> List.of(LEORIO, PAIRO, MELODY);
            case ILLUMI -> List.of(HISOKA, KILLUA);
            case PAIRO -> List.of(KURAPIKA, KOMONRRA);
            case BISCUIT -> List.of(KUIN_LILA);
            case HISOKA -> List.of(ILLUMI, MACHI);
            case SHIZUKU -> List.of(KORTOPI, NOBUNAGA);
            case KORTOPI -> List.of(SHIZUKU, PORPORONCHO_SHARP);
            case SILVA -> List.of(ILLUMI, KALLUTO);
            case MOREL -> List.of(MELODY, INFERNAL);
            case GING -> List.of(GON, RAZOR);
            case RAZOR -> List.of(GING);
            case POUF -> List.of(MELODY, MERUEM);
            case UVOGIN -> List.of(NOBUNAGA);
            case NEFERPITOU -> List.of(MERUEM);
            case MERUEM -> List.of(KOMONRRA, POUF);
            case MACHI -> List.of(QUILATE, HISOKA);
            case KALLUTO -> List.of(KILLUA, SILVA);
            case MELODY -> List.of(KURAPIKA, POUF);
            case NOBUNAGA -> List.of(UVOGIN, SHIZUKU);
            case KOMONRRA -> List.of(PAIRO, MERUEM);
            case KUIN_LILA -> List.of(BISCUIT, INFERNAL);
            case PORPORONCHO_SHARP -> List.of(KORTOPI);
            case QUILATE -> List.of(MACHI, VIRSICAL);
            case VIRSICAL -> List.of(RONOBAN);
            case RONOBAN -> List.of(VIRSICAL);
            case SOSTA -> List.of(LEORIO);
            case INFERNAL -> List.of(KUIN_LILA);
        };
    }
}
