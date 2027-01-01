package com.myhunterxh.expedition;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.fusion.Fusions;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.custom.CustomHatsuTechnique;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.race.form.Forms;
import net.minecraft.network.chat.Component;

/**
 * El voto con el que empieza el tercer acto: hasta comer el fruto solo responden lo que se recuerda de otras vidas, las técnicas base y los tres
 * Hatsus propios. Lo que enseñan los instructores se puede aprender, pero duerme. A cambio, lo propio pega más.
 * Se hace una sola vez, al renacer por segunda vez.
 */
public enum Vow {
    NONE, SWORN, KEPT;

    /** ¿Lo tiene hecho y sin cumplir? */
    public boolean isSworn() { return this == SWORN && NenConfig.COMMON.vow.get(); }

    /** ¿Lo cumplió? */
    public boolean isKept() { return this == KEPT; }

    /** Lo que se multiplica el golpe de un Hatsu propio. */
    public float strength() { return isSworn() ? NenConfig.COMMON.vowStrength.get().floatValue() : 1.0F; }

    /**
     * ¿Duerme esta técnica? Por el voto, porque ahora mismo lleva otro cuerpo (fundido con una bestia, o con la forma de su raza) o porque la recuerda de otra
     * vida y aún no tiene su estrella. Con ella, lo que recuerda responde también durante el voto: es suyo, no de quien se lo enseñó.
     */
    public static boolean sleeps(INenCapability cap, HatsuTechnique tech) {
        if (cap.fusion().isFused() || cap.form().worn() != null) return true;
        if (cap.innate().remembers(tech.id())) return Recall.sleeps(cap, tech);
        return cap.expedition().vow().isSworn() && !(tech instanceof CustomHatsuTechnique);
    }

    /** Lo que se le dice a quien intenta lanzar una que duerme. */
    public static Component why(INenCapability cap, HatsuTechnique tech) {
        if (cap.form().worn() != null) return Component.translatable(Forms.ASLEEP);
        if (cap.fusion().isFused()) return Component.translatable(Fusions.ASLEEP);
        return Recall.sleeps(cap, tech) ? Component.translatable("innate.myhunterxh.recall.asleep", tech.rank().getMinHunterRank().getDisplayName())
                : Component.translatable("expedition.myhunterxh.vow.asleep");
    }

    static Vow byName(String name) {
        for (Vow v : values()) if (v.name().equals(name)) return v;
        return NONE;
    }
}
