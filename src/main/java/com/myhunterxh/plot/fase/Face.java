package com.myhunterxh.plot.fase;

import com.myhunterxh.plot.Cast;
import com.myhunterxh.plot.Plot;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Las siete caras de la foto del Examen, de izquierda a derecha, y las siete fichas del archivo. Lo miran la pantalla y el servidor. */
public enum Face {
    DALIA(Cast.DALIA, 45, true), OSVALDO(Cast.OSVALDO, 112, true), ABEL(Cast.ABEL_JOVEN, 118, true), VESNA(Cast.VESNA_JOVEN, 77, true),
    HUGO(Cast.HUGO_JOVEN, 160, false), INES(Cast.INES, 9, true), NADIR(Cast.NADIR, 201, true);

    /** Las fichas, en el orden en que las saca Odile: la que no tiene sello, la última. */
    public static final List<Face> FILES = List.of(OSVALDO, INES, VESNA, HUGO, DALIA, ABEL, NADIR);

    public final Cast who;
    public final int number;
    /** ¿Mira a la cámara? */
    public final boolean looks;

    Face(Cast who, int number, boolean looks) {
        this.who = who;
        this.number = number;
        this.looks = looks;
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
    /** Lo que pone la ficha en esa línea, de la 1 a la 3. */
    public Component line(int i) { return Plot.FASE.tr("3.file." + id() + "." + i); }
    public Component title() { return Plot.FASE.tr("3.file." + id()); }
    public boolean hasSeal() { return this != NADIR; }

    public static @Nullable Face byNumber(int n) { return Arrays.stream(values()).filter(f -> f.number == n).findFirst().orElse(null); }
}
