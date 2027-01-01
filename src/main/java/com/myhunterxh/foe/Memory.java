package com.myhunterxh.foe;

import com.myhunterxh.common.config.NenConfig;

/** Lo último que le han lanzado, y cuántas veces seguidas: quien repite acaba siendo previsible. */
public final class Memory {

    public enum Saw { NOTHING, KNOWS, DODGES }

    private String last = "";
    private int times;

    /** Le lanzan eso. KNOWS: ya se la sabe, y lo enseña. DODGES: otra vez la misma; esta ya no le da. */
    public Saw sees(String techniqueId) {
        times = techniqueId.equals(last) ? times + 1 : 1;
        last = techniqueId;
        int knows = NenConfig.COMMON.mindLearn.get();
        return times == knows ? Saw.KNOWS : times > knows ? Saw.DODGES : Saw.NOTHING;
    }

    /** Al final no ha llegado a salir: esa no cuenta. */
    public void unsee(String techniqueId) { if (times > 0 && techniqueId.equals(last)) times--; }

    /** Ya la ha esquivado: empieza a contar otra vez. */
    public void forget() {
        last = "";
        times = 0;
    }
}
