package com.myhunterxh.race.form;

import java.util.List;

/** Qué sabe hacer cada forma. Una nueva se apunta aquí. */
public final class FormKits {

    private FormKits() {}

    static FormKit make(Shift s) { return new FormKit(s) {}; }

    /** Las casillas de una forma de pelea; las de viaje no tienen. */
    public static List<FormSkill> skills(Form form) { return List.of(); }
}
