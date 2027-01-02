package com.myhunterxh.race.form;

import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Las animaciones del modelo de cada forma: lo que duran, en segundos, y los bloques que avanza una vuelta, para que los pies no patinen. Las usa
 * quien las dibuja, y {@code FormTests} mira que el modelo las tenga y duren eso.
 */
public record FormClip(String name, double seconds, double stride, boolean loops) {

    private static final Map<Form, Map<String, FormClip>> ALL = new EnumMap<>(Form.class);
    static {
        add(Form.CUERVO, loop("idle", 5.2), step("hop", 0.4, 1.73), loop("fly", 0.48), loop("glide", 4), once("flap", 0.4), once("land", 0.5), once("caw", 0.6));
        add(Form.MURCIELAGO, loop("stand", 5), step("hop", 0.4, 1.1), loop("fly", 1.1), once("land", 0.4), once("echo", 0.5));
        add(Form.ORCA, loop("idle", 5), step("swim", 1, 7), loop("dash", 0.4), loop("stranded", 3), once("leap", 1.2), once("blow", 0.8));
        add(Form.LOBO, loop("idle", 6), step("walk", 1.05, 1.41), step("run", 0.5, 4.95), loop("sniff", 3), step("sniff_walk", 1.3, 0.85), once("leap", 0.7), once("land", 0.4),
                once("howl", 1.5));
        add(Form.ARMAZON, loop("idle", 4), step("walk", 0.9, 1.6), step("run", 0.64, 2.7), loop("air", 0.8), loop("shut", 1), once("punch_right", 0.5), once("punch_left", 0.5),
                once("fist", 0.8), once("catch", 0.5), once("launch", 0.3), once("slam", 0.5), once("chest", 2));
        add(Form.RAMPAGE, loop("idle", 4), step("walk", 0.7, 1.75), step("run", 0.6, 3.75), step("climb", 0.8, 3.2), once("claws", 0.62), once("grab", 1.8), once("throw", 0.7),
                once("hook", 0.4), once("fan", 1), once("bite", 0.9));
    }

    private static FormClip loop(String name, double seconds) { return new FormClip(name, seconds, 0, true); }

    private static FormClip step(String name, double seconds, double stride) { return new FormClip(name, seconds, stride, true); }

    private static FormClip once(String name, double seconds) { return new FormClip(name, seconds, 0, false); }

    private static void add(Form form, FormClip... clips) {
        Map<String, FormClip> mine = new LinkedHashMap<>();
        for (FormClip clip : clips) mine.put(clip.name, clip);
        ALL.put(form, mine);
    }

    public static FormClip of(Form form, String name) { return Objects.requireNonNull(ALL.get(form).get(name), () -> form.id + " no tiene " + name); }

    /** Cómo está quieta: la primera de su lista. El murciélago la llama de otra manera. */
    public static FormClip rest(Form form) { return ALL.get(form).values().iterator().next(); }

    public static Collection<FormClip> all(Form form) { return ALL.get(form).values(); }

    /** Lo que dura, en ticks. */
    public double ticks() { return seconds * 20; }

    /** A cuántos bloques por segundo va sin acelerarla ni frenarla. */
    public double pace() { return stride / seconds; }
}
