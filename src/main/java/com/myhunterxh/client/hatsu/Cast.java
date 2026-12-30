package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

/** Todo lo que un Hatsu sabe de sí mismo en un momento. Lo rellena el juego, o el ensayo. */
public final class Cast {

    /** Segundos desde que se suelta: por debajo de cero, se está cargando. */
    public double t;
    /** Segundos desde que se empezó a cargar: por debajo de cero, aún no. */
    public double since;
    /** La carga de ahora, de 0 a 1. Al soltar se queda en la que hubiera. */
    public float charge;
    /** Los segundos que lleva llena, o menos de cero. */
    public float over = -1;
    /** Lo que dura de verdad, en segundos, si es de los que se mantienen o se quedan. */
    public double lasts;
    /** Hasta dónde llega de verdad, en bloques. */
    public double reach;
    public int rgb, seed;
    /** Los saltos del aura, doce por segundo: lo pintado cambia a la vez que ella. */
    public int beat;
    /** Se ve por los ojos de quien lo lanza. */
    public boolean mine;
    /** El aura que tendría sin el Hatsu. */
    public AuraPainter.Shape stance = AuraPainter.Shape.NONE;
    /** Los pies de quien lo lanza: si el suelo se abre, caen con él. */
    public double[] feet = {0, 0, 0};
    /** Las seis piezas del cuerpo, como en PoseRig, ya colocadas: la 2 es el brazo derecho y la 3, el izquierdo. */
    public double[][] body;
    /** Los pies de quien lo recibe, ahora y cuando le dio. */
    public double[] target, struck;
    /** El centro del bloque donde se abre el suelo, y hasta dónde se abre. */
    public double[] spot;
    public int crater;

    public int vivid() { return AuraPainter.tone(rgb, true); }
    public int pale() { return AuraPainter.mix(vivid(), 0xFFFFFF, 0.6F); }

    /** La mano: en primera persona, abajo a la derecha. {@code side}: 1 la derecha, -1 la izquierda. */
    public double[] hand(Stage s, int side) {
        return mine ? Space.add(Space.add(Space.add(s.eye(), s.right(), 0.42 * side), s.up(), -0.36), s.ahead(), 0.9) : Space.at(body[side > 0 ? 2 : 3], new double[] {-side, 10, 0});
    }

    /** A media altura de quien lo recibe. */
    public double[] chest() { return new double[] {target[0], target[1] + 1.05, target[2]}; }

    /** Dónde se junta el aura cuando va a una mano. */
    public AuraPainter.Focus focus(int side, double size) { return focus(body[side > 0 ? 2 : 3], new double[] {-side, 10, 0}, size); }

    /** Lo mismo, en un punto cualquiera de una pieza del cuerpo. */
    public AuraPainter.Focus focus(double[] piece, double[] point, double size) {
        double[] a = Space.at(piece, new double[] {0, 0, 0}), b = Space.at(piece, point);
        return new AuraPainter.Focus((float) a[0], (float) (a[1] - feet[1]), (float) a[2], (float) b[0], (float) (b[1] - feet[1]), (float) b[2], (float) size);
    }
}
