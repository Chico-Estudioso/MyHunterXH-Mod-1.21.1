package com.myhunterxh.mentor.post;

import com.myhunterxh.caldera.Towns;
import com.myhunterxh.common.config.NenConfig;
import com.myhunterxh.mentor.Bonds;
import com.myhunterxh.mentor.Teacher;
import com.myhunterxh.mentor.meet.Meetings;
import com.myhunterxh.nen.capability.INenCapability;
import com.myhunterxh.nen.capability.NenCapabilityProvider;
import com.myhunterxh.robe.Robes;
import com.myhunterxh.story.StoryChoices;
import com.myhunterxh.story.StoryDialogue;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
/**
 * Los instructores escriben ellos: uno al día como mucho y nunca en mitad de una pelea. Con Trato hablan de lo suyo; con Enseñanza, de la otra persona; con Confianza piden un recado, y
 * ahí empieza un {@link Affair}. Un recado no es un objeto: no se puede perder, no cuesta nada dejarlo y se da hablando, en su sitio o llamando a esa persona.
 */
public final class Post {

    /** Los mensajes de cada uno: dos de lo suyo, dos de la otra persona, el primer recado, y el de quien no sabe quién lo arregló. */
    public static final int OWN = 0, OTHER = 2, ASK = 4, AFTER = 5;
    /** Cada cuántos segundos se mira si ya puede seguir quien esperaba a algo. */
    private static final int LOOK = 10;

    private Post() {}

    public static Component tr(String key, Object... args) { return Component.translatable("post.myhunterxh." + key, args); }

    /** Lo que dice un mensaje. */
    public static Component note(Teacher t, int which) {
        Affair a = Affair.of(t);
        if (which >= ASK && a != null) return a.tr(which == ASK ? "ask" : "after");
        return Component.translatable("note.myhunterxh." + t.id + (which < OTHER ? ".own." + (which + 1) : ".other." + (which - OTHER + 1)));
    }

    // ── Quién escribe ─────────────────────────────────────────────────────────

    /** Cada segundo, con quien juega tranquilo y el Teléfono con cobertura. */
    public static void second(ServerPlayer p, INenCapability cap) {
        PostState s = cap.post();
        if (p.tickCount / 20 % LOOK == 0 && s.isOpen(Affair.CARTAS) && s.step(Affair.CARTAS) == Affair.SCENE && s.hold(Affair.CARTAS, isHeld(p, Affair.CARTAS))) NenCapabilityProvider.sync(p);
        long today = Bonds.today(p);
        if (!NenConfig.COMMON.postOn.get() || s.day() == today || p.getRandom().nextInt(NenConfig.COMMON.postWait.get()) != 0) return;
        write(p, cap);
    }

    /** Las cuarenta y una respuestas llegan cuando quien las escribe puede salir. */
    private static boolean isHeld(ServerPlayer p, Affair a) { return a == Affair.CARTAS && Towns.isHeld(p.server.overworld()); }

    /** Le llega uno. False si a nadie le queda nada que decir. */
    public static boolean write(ServerPlayer p, INenCapability cap) {
        PostState s = cap.post();
        Teacher who = null;
        int note = -1;
        // Lo primero, un recado, si no tiene ya otro entre manos. Quien espera a algo no cuenta.
        boolean busy = Arrays.stream(Affair.values()).anyMatch(a -> s.isOpen(a) && !s.isWaiting(a));
        for (Affair a : Affair.values()) {
            if (who != null) break;
            if (s.isMended(a) ? s.isOld(a) && Bonds.knows(cap, a.first) && !s.has(a.first, AFTER) : !busy && s.step(a) == 0 && a.canStart(cap)) {
                who = a.first;
                note = s.isMended(a) ? AFTER : ASK;
            }
        }
        if (who == null) {
            List<Teacher> left = Arrays.stream(Teacher.values()).filter(t -> next(cap, t) >= 0).toList();
            if (left.isEmpty()) return false;
            who = left.get(p.getRandom().nextInt(left.size()));
            note = next(cap, who);
        }
        send(p, cap, who, note);
        return true;
    }

    /** El siguiente suyo que aún no ha leído, o -1. De la otra persona solo habla a quien ya ha enseñado. */
    static int next(INenCapability cap, Teacher t) {
        if (!Bonds.knows(cap, t) || !Bonds.is(cap, t, Bonds.Level.CONOCIDO)) return -1;
        int until = Bonds.is(cap, t, Bonds.Level.ALUMNO) ? ASK : OTHER;
        for (int i = 0; i < until; i++) if (!cap.post().has(t, i)) return i;
        return -1;
    }

    private static void send(ServerPlayer p, INenCapability cap, Teacher t, int note) {
        PostState s = cap.post();
        s.add(t, note);
        s.wrote(Bonds.today(p));
        if (note == ASK) s.go(Affair.of(t), 1);
        NenCapabilityProvider.sync(p);
        p.sendSystemMessage(tr(note == ASK ? "favour" : "arrived", t.display()));
        p.playNotifySound(SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.6F, 1.6F);
        // Desde el faro se veía el humo de una montaña: así se encuentra la Caldera apagada.
        if (t == Teacher.MOREL && note == OTHER) Towns.tell(p);
    }

    /** Ha abierto sus mensajes en el Teléfono. */
    public static void read(ServerPlayer p, String id) {
        Teacher t = Teacher.byId(id);
        if (t != null && NenCapabilityProvider.get(p).post().read(t)) NenCapabilityProvider.sync(p);
    }

    // ── Llevar un recado ──────────────────────────────────────────────────────

    /** El asunto en el que toca ver a esa persona, o null. */
    public static @Nullable Affair pending(INenCapability cap, Teacher t) {
        Affair a = Affair.of(t);
        PostState s = cap.post();
        return a != null && s.isOpen(a) && s.step(a) <= Affair.TRIPS && a.to(s.step(a)) == t ? a : null;
    }

    /** Le habla a quien espera un recado. False: que conteste como siempre. */
    public static boolean deliver(ServerPlayer p, Teacher t) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Affair a = pending(cap, t);
        if (a == null) return false;
        if (StoryDialogue.isPlaying(p)) return true;
        int step = cap.post().step(a);
        if (a == Affair.COPIA && step == 2) choose(p, a);
        else hand(p, a, step, List.of());
        return true;
    }

    /** Porporoncho tiene colgada la copia. Decírselo o no da igual: le lleva la hoja en blanco de las dos maneras. */
    private static void choose(ServerPlayer p, Affair a) {
        StoryChoices.ask(p, a.first.id, a.first.display(), a.tr("2.choose"), List.of(new StoryChoices.Option("yes", a.tr("2.yes"), a.tr("2.yes.detail")), new StoryChoices.Option("no", a.tr("2.no"), a.tr("2.no.detail"))),
                (who, id) -> {
                    if (pending(NenCapabilityProvider.get(who), a.first) == a) hand(who, a, 2, a.lines("2." + (id.equals("yes") ? "yes" : "no") + ".answer", 2));
                }, null);
    }

    /** Queda apuntado antes de que conteste. */
    private static void hand(ServerPlayer p, Affair a, int step, List<Component> before) {
        INenCapability cap = NenCapabilityProvider.get(p);
        Meetings.leave(p, a);
        cap.post().go(a, step + 1);
        cap.post().hold(a, step + 1 == Affair.SCENE && isHeld(p, a));
        NenCapabilityProvider.sync(p);
        List<Component> lines = new ArrayList<>(before);
        lines.addAll(a.answer(step));
        StoryDialogue.speak(p, lines, who -> {
            who.sendSystemMessage(tr("next", a.tr((step + 1) + ".goal")));
            who.playNotifySound(SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.4F, 1.3F);
        });
    }

    /** Se ha visto la escena: el asunto queda arreglado, y su pegatina es suya. */
    public static void mend(ServerPlayer p, Affair a) {
        INenCapability cap = NenCapabilityProvider.get(p);
        cap.post().mend(a);
        Robes.award(p, cap);
        NenCapabilityProvider.sync(p);
    }

    // ── La misión ─────────────────────────────────────────────────────────────

    /** Lo que toca hacer. */
    public static Component goal(PostState s, Affair a) { return a.tr(s.step(a) + ".goal"); }

    /** Qué se lleva y dónde está a quien hay que verle. */
    public static Component goalText(INenCapability cap, Affair a) {
        PostState s = cap.post();
        int step = s.step(a);
        Teacher t = a.to(step);
        if (s.isWaiting(a)) return a.tr(step + ".wait");
        Component where = t.gate == Teacher.Gate.BOSS ? tr("where.call") : step < Affair.SCENE && Bonds.knows(cap, t) ? tr("where.both", Meetings.where(cap, t)) : Meetings.where(cap, t);
        return tr("goal", a.tr(step + ".text"), where);
    }

    /** ¿Se le puede poner la brújula? A quien solo viene si se le llama, no. */
    public static boolean hasPlace(INenCapability cap, Affair a) { return a.to(cap.post().step(a)).gate != Teacher.Gate.BOSS; }

    /** La brújula, hacia quien toca ver: {@code favor:<quién>}. */
    public static void point(ServerPlayer p, String id) {
        Teacher t = Teacher.byId(id);
        Affair a = t == null ? null : Affair.of(t);
        INenCapability cap = NenCapabilityProvider.get(p);
        if (a != null && cap.post().isOpen(a) && hasPlace(cap, a)) Meetings.point(p, a);
    }
}
