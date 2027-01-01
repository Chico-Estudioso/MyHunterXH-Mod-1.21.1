package com.myhunterxh.story;

import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.exam.ExamPhase;
import com.myhunterxh.hatsu.HatsuTechnique;
import com.myhunterxh.hatsu.Loadout;
import com.myhunterxh.hatsu.MentorRank;
import com.myhunterxh.hatsu.custom.HatsuLookup;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Learning;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.MeetState;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.nen.HunterRank;
import com.myhunterxh.nen.NenType;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.innate.Recall;
import com.myhunterxh.phone.GonStory;
import com.myhunterxh.race.birth.Births;
import com.myhunterxh.story.underworld.UnderworldChapter;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Las primeras misiones, en orden: desde que se crea el personaje hasta que empieza el arco de las mafias. De aquí salen el panel de la pantalla,
 * la Solicitud del Examen, la pestaña de Misiones del Teléfono y lo que anuncia {@link StoryGuide}. Solo mira lo que también sabe el cliente.
 */
public enum FirstStep {
    EXAMINADOR, EXAMEN, COPA, HATSU, ENCARGO, NIVEL, GON, ESTRELLA, NETERO;

    /** ¿Ya va por los arcos siguientes? */
    public static boolean isOver(INenCapability cap) { return UnderworldChapter.of(cap) != null || Recall.mustChoose(cap); }

    /** La que toca. */
    public static FirstStep current(INenCapability cap) {
        if (!cap.isNenUnlocked()) return cap.getExamPhase() > ExamPhase.REGISTRATION.getIndex() ? EXAMEN : EXAMINADOR;
        if (cap.getNenType() == NenType.UNKNOWN) return COPA;
        // Quien ya conoce a Netero no vuelve atrás, aunque le falte algo de antes.
        if (cap.getStoryStage() >= NenConfig.COMMON.phoneNeteroStoryStage.get()) return cap.getHunterRank().ordinal() < HunterRank.STAR_1.ordinal() ? ESTRELLA : NETERO;
        if (!hasCast(cap)) return HATSU;
        if (cap.getMissionsCompleted() == 0) return ENCARGO;
        return cap.getHunterLevel() < GonStory.neteroReadyLevel() ? NIVEL : GON;
    }

    public boolean isDone(INenCapability cap) { return isOver(cap) || ordinal() < current(cap).ordinal(); }

    public String id() { return name().toLowerCase(Locale.ROOT); }

    public Component title(INenCapability cap) {
        if (this == NIVEL) return tr(id(), GonStory.neteroReadyLevel());
        if (this != HATSU || isDone(cap)) return tr(id());
        Teacher t = teacher(cap);
        return switch (Stage.of(cap)) {
            case CALL -> tr("hatsu.call");
            case GO -> tr("hatsu.go", t.display());
            case ERRAND -> goal(cap);
            case CAST -> tr("hatsu.cast");
            case OPEN -> tr(id());
        };
    }

    public Component text(INenCapability cap) {
        if (this != HATSU || isDone(cap)) return tr(id() + ".text");
        Teacher t = teacher(cap);
        return switch (Stage.of(cap)) {
            case CALL -> tr("hatsu.text");
            case GO -> cap.meet().is(t) ? cap.meet().spot() == null ? Meetings.tr("nowhere", t.display()) : tr("hatsu.go.text", Meetings.where(cap, t)) : tr("hatsu.go.mark", Meetings.where(cap, t));
            case ERRAND -> goalText(cap);
            case OPEN -> tr("hatsu.open", t.display());
            case CAST -> cast(cap);
        };
    }

    /** Lo que le ha pedido el instructor con quien está: en corto, y explicado. */
    public static Component goal(INenCapability cap) { return goal(cap, ""); }

    public static Component goalText(INenCapability cap) { return goal(cap, ".text"); }

    private static Component goal(INenCapability cap, String what) { return Meetings.tr(cap.meet().current().id + ".goal." + cap.meet().goal() + what); }

    /** Con qué teclas sale el que ya sabe, o con cuál se pone en la barra si lo ha quitado. */
    private static Component cast(INenCapability cap) {
        String id = ready(cap);
        HatsuTechnique tech = HatsuLookup.resolve(cap, id);
        Component name = tech == null ? tr("hatsu.yours") : Component.translatable(tech.nameKey());
        int slot = Loadout.slot(cap, id);
        return slot < 0 ? tr("hatsu.cast.equip", name, Loadout.equipKey()) : tr("hatsu.cast.text", Loadout.barKey(), Loadout.key(slot), name);
    }

    // ── El primer Hatsu ───────────────────────────────────────────────────────

    /** Por dónde va el primer Hatsu: es la misión con más pasos, y cada uno dice el suyo. */
    public enum Stage {
        /** Gon le llama: conoce a quien enseña a los de su tipo. */
        CALL,
        /** Ya sabe quién es: hay que ir a verle. */
        GO,
        /** Le ha pedido algo. */
        ERRAND,
        /** Hecho: falta que le enseñe. */
        OPEN,
        /** Ya lo sabe: falta lanzarlo. */
        CAST;

        public static Stage of(INenCapability cap) {
            if (Births.learned(cap) > 0) return CAST;
            Teacher t = teacher(cap);
            if (t == null) return CALL;
            MeetState s = cap.meet();
            if (Bonds.passed(cap, t) || s.is(t) && s.at(MeetState.Step.DONE)) return OPEN;
            return s.is(t) && s.isAsked() ? ERRAND : GO;
        }
    }

    /** ¿Ha lanzado ya algo de lo que le han enseñado? */
    private static boolean hasCast(INenCapability cap) { return Births.taught(cap).stream().anyMatch(id -> cap.getAbilityUsage(id) > 0); }

    /** El que puede lanzar: mejor uno que ya esté en la barra. */
    public static String ready(INenCapability cap) {
        List<String> own = Births.taught(cap);
        return cap.getEquippedHatsus().stream().filter(own::contains).findFirst().orElse(own.isEmpty() ? "" : own.getFirst());
    }

    /**
     * Quien va a enseñarle su primer Hatsu, o null si aún no le han hablado de nadie: con quien ya haya cumplido o, si no, el más cercano a su tipo, que siempre es el
     * suyo, aunque por el camino se pare con otro. Quien es de su tipo opuesto no cuenta: hasta mucho más adelante no le enseña nada.
     */
    public static @Nullable Teacher teacher(INenCapability cap) {
        MeetState s = cap.meet();
        return Arrays.stream(Teacher.values()).filter(t -> t.rank() == MentorRank.PRINCIPIANTE && (Bonds.knows(cap, t) || s.hasHeard(t) || s.is(t)) && !Learning.isTooFar(cap, t))
                .min(Comparator.comparingInt((Teacher t) -> Bonds.passed(cap, t) ? -1 : cap.getNenType().hexDistance(t.type())).thenComparing(t -> !s.is(t))).orElse(null);
    }

    /** ¿Anda con su primer Hatsu y va justo por ahí? */
    public static boolean isAt(INenCapability cap, Stage stage) { return !isOver(cap) && current(cap) == HATSU && Stage.of(cap) == stage; }

    /** Cuánto hace falta. Con uno, o se ha hecho o no: no se cuenta. */
    public int need(INenCapability cap) {
        return switch (this) {
            case HATSU -> !isDone(cap) && Stage.of(cap) == Stage.ERRAND ? cap.meet().need() : 1;
            case EXAMEN -> ExamPhase.FINAL.getIndex();
            case NIVEL -> GonStory.neteroReadyLevel();
            case ESTRELLA -> HunterRank.STAR_1.getXpThreshold();
            default -> 1;
        };
    }

    public int have(INenCapability cap) {
        if (isDone(cap)) return need(cap);
        return Math.min(need(cap), switch (this) {
            case HATSU -> Stage.of(cap) == Stage.ERRAND ? cap.meet().have() : 0;
            case EXAMEN -> Math.max(0, cap.getExamPhase() - 1); // la fase en la que está todavía no la ha pasado
            case NIVEL -> cap.getHunterLevel();
            case ESTRELLA -> cap.getHunterXP();
            default -> 0;
        });
    }

    private static Component tr(String key, Object... args) { return Component.translatable("mission.myhunterxh.first." + key, args); }
}
