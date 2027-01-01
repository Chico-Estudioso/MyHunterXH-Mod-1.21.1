package com.myhunterxh.race.form;

import com.myhunterxh.race.form.kit.Cuervo;
import com.myhunterxh.race.form.kit.Lobo;
import com.myhunterxh.race.form.kit.Murcielago;
import com.myhunterxh.race.form.kit.Orca;

import java.util.List;

/** Qué sabe hacer cada forma. Una nueva se apunta aquí. */
public final class FormKits {

    private FormKits() {}

    static FormKit make(Shift s) {
        return switch (s.form) {
            case CUERVO -> new Cuervo(s);
            case MURCIELAGO -> new Murcielago(s);
            case ORCA -> new Orca(s);
            case LOBO -> new Lobo(s);
            case ARMAZON, RAMPAGE -> new FormKit(s) {};
        };
    }

    /** Las casillas de una forma de pelea; las de viaje no tienen. */
    public static List<FormSkill> skills(Form form) { return List.of(); }
}
