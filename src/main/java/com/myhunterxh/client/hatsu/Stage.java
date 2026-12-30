package com.myhunterxh.client.hatsu;

import java.util.Map;

/**
 * Donde se dibuja un Hatsu. Hay dos: el juego y el ensayo de {@code art_templates/hatsus}. Así cada Hatsu se escribe una sola vez y lo que se enseña fuera es lo que sale dentro.
 *
 * <p>El cero está en los pies de quien lo lanza, +z es hacia donde lo lanza y +y, arriba. Todo en bloques.
 */
public interface Stage {

    enum Bit { TOP, UNDER, STONE }

    /** Desde dónde se mira, y hacia dónde cae la derecha, lo de arriba y lo de delante de la imagen. */
    double[] eye();
    double[] right();
    double[] up();
    double[] ahead();

    /** Los huesos de un modelo del taller, en orden y sin la raíz, con el pivote de cada uno en píxeles. */
    Map<String, float[]> bones(String model);

    /**
     * Un hueso. {@code m} lleva de los píxeles del modelo, con el pivote en el cero, a su sitio.
     *
     * @param tint  el color de lo macizo, al que le toca la luz
     * @param shine el de lo que brilla solo, y {@code glow}, cuánto
     */
    void bone(String model, String bone, double[] m, int tint, int shine, double glow);

    /** Una lámina de luz: cuatro esquinas desde arriba a la izquierda. Se mezcla con lo de detrás y no lo tapa. */
    void glow(double[][] at, Print print, int tint, double alpha);

    /** Un dibujo pegado al suelo, a dieciséis píxeles por bloque y alineado con los del suelo, se mire hacia donde se mire. */
    void decal(Print print, double x, double z, double alpha);

    /** Un trozo del propio suelo, suelto y girado. */
    void bit(double[] at, double[] turn, double size, Bit what);

    /** El brazo derecho de quien lanza, en primera persona. {@code m} lleva de los píxeles del brazo a su sitio. */
    void arm(double[] m);

    double floor(double x, double z);

    /** La luz que hay, de 0 a 1, para lo que se pinta y no brilla: el polvo. */
    double light();

    /** Lo que venga ahora va en la propia mano, en primera persona: se ve siempre por delante del mundo, como un objeto que se lleva, y no se mete en las paredes. */
    default void held(boolean inHand) {}

    default void sheet(double[] mid, double[] r, double[] u, Print print, int tint, double alpha) {
        glow(new double[][] {Space.add(Space.add(mid, r, -1), u, 1), Space.add(Space.add(mid, r, 1), u, 1), Space.add(Space.add(mid, r, 1), u, -1), Space.add(Space.add(mid, r, -1), u, -1)}, print, tint, alpha);
    }

    /** De cara a quien mira. */
    default void sprite(double[] mid, double wide, double high, Print print, int tint, double alpha) { sheet(mid, Space.scaled(right(), wide), Space.scaled(up(), high), print, tint, alpha); }
}
