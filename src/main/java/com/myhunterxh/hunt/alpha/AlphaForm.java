package com.myhunterxh.hunt.alpha;

import java.util.List;

/**
 * El cuerpo de una alfa, tal como salió de Blockbench. Su caja de golpes va aparte, en {@link AlphaKind}, y no depende de esto.
 *
 * @param size lo que crece al ponerla en el mundo
 * @param walk lo que avanza en una vuelta de sus patas al paso, en píxeles del modelo: {@code stride / part} de su {@code _mueve.js}
 * @param run  y corriendo
 * @param neck los huesos con los que mira, del cuello a la cabeza
 * @param bend hasta dónde los gira entre todos, en grados
 */
public record AlphaForm(float size, double walk, double run, List<String> neck, float bend) {

    private static final List<String> NECK = List.of("neck", "neck_top", "head"), HEAD = List.of("head");

    public static AlphaForm of(AlphaKind kind) {
        return switch (kind) {
            case ROACH -> new AlphaForm(1.25F, 9 / 0.6, 15 / 0.5, HEAD, 25);
            case WOLF -> new AlphaForm(1.1F, 15 / 0.64, 23 / 0.28, NECK, 55);
            case TIGER -> new AlphaForm(1.1F, 16 / 0.66, 24 / 0.3, NECK, 55);
            case TURTLE -> new AlphaForm(1.1F, 9 / 0.72, 13 / 0.5, NECK, 40);
            case STALKER -> new AlphaForm(1.1F, 11 / 0.66, 20 / 0.5, HEAD, 20);
            case WORM -> new AlphaForm(1.25F, 40, 46, List.of("seg_11", "seg_12", "head"), 45);
        };
    }

    /** Lo que avanza en una vuelta, en bloques. */
    public double stride(boolean running) { return (running ? run : walk) / 16 * size; }
}
