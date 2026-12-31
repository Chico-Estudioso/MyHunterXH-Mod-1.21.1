package com.myhunterxh.story;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.exam.ExamPhase;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.phone.GonStory;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.story.underworld.UnderworldChapter;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Las primeras misiones, en orden: desde que se crea el personaje hasta que empieza el arco de las mafias. De aquí salen el panel de la pantalla,
 * la Solicitud del Examen, la pestaña de Misiones del Teléfono y lo que anuncia {@link StoryGuide}. Solo mira lo que también sabe el cliente.
 */
public enum FirstStep {
    EXAMINADOR, EXAMEN, COPA, HATSU, ENCARGO, NIVEL, GON, ESTRELLA, NETERO;

    /** ¿Ya va por los arcos siguientes? */
    public static boolean isOver(INenCapability cap) { return UnderworldChapter.of(cap) != null || cap.innate().mustChoose(); }

    /** La que toca. */
    public static FirstStep current(INenCapability cap) {
        if (!cap.isNenUnlocked()) return cap.getExamPhase() > ExamPhase.REGISTRATION.getIndex() ? EXAMEN : EXAMINADOR;
        if (cap.getNenType() == NenType.UNKNOWN) return COPA;
        // Quien ya conoce a Netero no vuelve atrás, aunque le falte algo de antes.
        if (cap.getStoryStage() >= NenConfig.COMMON.phoneNeteroStoryStage.get()) return cap.getHunterRank().ordinal() < HunterRank.STAR_1.ordinal() ? ESTRELLA : NETERO;
        if (Births.learned(cap) == 0) return HATSU;
        if (cap.getMissionsCompleted() == 0) return ENCARGO;
        return cap.getHunterLevel() < GonStory.neteroReadyLevel() ? NIVEL : GON;
    }

    public boolean isDone(INenCapability cap) { return isOver(cap) || ordinal() < current(cap).ordinal(); }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public Component title() { return this == NIVEL ? tr(id(), GonStory.neteroReadyLevel()) : tr(id()); }

    public Component text(INenCapability cap) {
        Teacher t = this == HATSU ? teacher(cap) : null;
        return t == null ? tr(id() + ".text") : tr(id() + ".teacher", t.display());
    }

    /** Quien puede enseñarle ya su primer Hatsu, o null si aún no conoce a nadie. */
    public static @Nullable Teacher teacher(INenCapability cap) { return Bonds.known(cap, MentorRank.PRINCIPIANTE).findFirst().orElse(null); }

    /** Cuánto hace falta. Con uno, o se ha hecho o no: no se cuenta. */
    public int need() {
        return switch (this) {
            case EXAMEN -> ExamPhase.FINAL.getIndex();
            case NIVEL -> GonStory.neteroReadyLevel();
            case ESTRELLA -> HunterRank.STAR_1.getXpThreshold();
            default -> 1;
        };
    }

    public int have(INenCapability cap) {
        if (isDone(cap)) return need();
        return Math.min(need(), switch (this) {
            case EXAMEN -> Math.max(0, cap.getExamPhase() - 1); // la fase en la que está todavía no la ha pasado
            case NIVEL -> cap.getHunterLevel();
            case ESTRELLA -> cap.getHunterXP();
            default -> 0;
        });
    }

    private static Component tr(String key, Object... args) { return Component.translatable("mission.myhunterxh.first." + key, args); }
}
