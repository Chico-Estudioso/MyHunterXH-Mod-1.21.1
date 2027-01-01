package com.myhunterxh.race.form;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.race.form.kit.Armazon;
import com.myhunterxh.race.form.kit.Cuervo;
import com.myhunterxh.race.form.kit.Lobo;
import com.myhunterxh.race.form.kit.Murcielago;
import com.myhunterxh.race.form.kit.Orca;
import com.myhunterxh.race.form.kit.Rampage;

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
            case ARMAZON -> new Armazon(s);
            case RAMPAGE -> new Rampage(s);
        };
    }

    /** Las casillas de una forma de pelea; las de viaje no tienen. */
    public static List<FormSkill> skills(Form form) {
        NenConfig cfg = NenConfig.COMMON;
        return switch (form) {
            case ARMAZON -> List.of(new FormSkill("puno_suelto", cfg.formFrameRest[Armazon.FIST].get()), new FormSkill("propulsores", cfg.formFrameRest[Armazon.LEAP].get()),
                    new FormSkill("cerrarse", cfg.formFrameRest[Armazon.SHUT].get(), cfg.formFrameShutTicks.get()), new FormSkill("abrir_pecho", cfg.formFrameRest[Armazon.CHEST].get()));
            case RAMPAGE -> List.of(new FormSkill("agarrar", cfg.formRampageRest[Rampage.GRAB].get()), new FormSkill("engancharse", cfg.formRampageRest[Rampage.HOOK].get()),
                    new FormSkill("abanico", cfg.formRampageRest[Rampage.FAN].get()), new FormSkill("atracon", cfg.formRampageRest[Rampage.BITE].get()));
            default -> List.of();
        };
    }
}
