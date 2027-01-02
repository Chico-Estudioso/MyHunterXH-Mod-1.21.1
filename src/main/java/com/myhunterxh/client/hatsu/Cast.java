package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

/** Todo lo que un Hatsu sabe de sí mismo en un momento. Lo rellena el juego, o el ensayo. */
public final class Cast implements Cloneable {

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
    /** Cuál de sus maneras es, si tiene varias, o cuál de sus brazos ha golpeado: lo que diga la técnica. */
    public int mode;
    public int rgb, seed;
    /** Los saltos del aura, doce por segundo: lo pintado cambia a la vez que ella. */
    public int beat;
    /** El reloj del mundo, en segundos: para lo que late a su compás. */
    public double clock;
    /** Se ve por los ojos de quien lo lanza. */
    public boolean mine;
    /** El aura que tendría sin el Hatsu. */
    public AuraPainter.Shape stance = AuraPainter.Shape.NONE;
    /** Los pies de quien lo lanza: si el suelo se abre, caen con él. */
    public double[] feet = {0, 0, 0};
    /** Las seis piezas del cuerpo, como en PoseRig, ya colocadas: la 2 es el brazo derecho y la 3, el izquierdo. */
    public double[][] body;
    /** El brazo con el que lo lanza: 1 si es el derecho, -1 si es zurdo. El suyo va siempre en la 2 de {@link #body}. */
    public int side = 1;
    /** Hacia dónde miraba al soltarlo. */
    public double[] aim = {0, 0, 1};
    /** Los pies de quien lo recibe, ahora y cuando le dio. Null si no le ha dado a nadie. */
    public double[] target, struck;
    /** Cuándo se ha sabido que ha dado, o que se ha perdido por el camino, en los que vuelan: por debajo de cero, aún no. */
    public double landed = -1;
    /** Por dónde va el proyectil de verdad, en los que vuelan, o dónde se le vio por última vez. Null si no se sabe. */
    public double[] flown;
    /** En los que lanzan varios: por dónde va cada uno y por dónde acaba de pasar, de ahora hacia atrás, y cuándo llegó: por debajo de cero, aún no. Vacíos si no se sabe. */
    public double[][][] swarm = {};
    public double[] down = {};
    /** En los que atraviesan, dónde ha mordido después de a quien le dio primero, en los que apartan lo que les tiran, dónde, y en los que pueden perder a alguno, dónde estaba; y cuándo ({x, y, z, segundos}). */
    public double[][] bites = {};
    /** En los que atraviesan, cuándo se ha deshecho: por debajo de cero, sigue volando. Solo cuenta si se sabe por dónde va ({@link #flown}). */
    public double gone = -1;
    /** Ha dado en un bloque, no en alguien: lo golpeado es ese punto. */
    public boolean wall;
    /** Segundos desde el segundo toque, en los que van en dos, o desde el último golpe, en los que se mantienen: por debajo de cero, aún no. */
    public double again = -1;
    /** El pecho de los demás a los que ha dado, si da a varios. En los que sacan criaturas, el de cada una; la que ya no está es null, salvo en los que apuntan las que pierden: ahí sale de la lista. */
    public double[][] others = {};
    /** A qué altura tiene el pecho quien lo recibe, y lo que abulta desde el centro. */
    public double tall = 1.05, wide = 0.3;
    /** En el juego, lo que se queda vivo (los soldados, el doble, el cristal) es una criatura y se dibuja sola: aquí solo se ve cómo sale. */
    public boolean alive;
    /** El centro del bloque donde se abre el suelo, y hasta dónde se abre: 0 si ahí no se rompe. Null si no hay suelo debajo. */
    public double[] spot;
    public int crater;

    /** De las casillas del juego a su sitio en el dibujo, desde la que pisaba quien lo lanzó: {0, 0, 0} es el centro de su suelo, y +z, el lado al que miraba de los cuatro. Lo que se monta con bloques no gira con la mirada. */
    public double[] grid = Space.move(0, 0, 0);
    /** Segundos desde que le han pegado a quien lo lanza, o menos de cero si hace más de medio. */
    public double hurt = -1;

    /** Por dónde ha pisado desde que lo soltó, de ahora hacia atrás: x, y, z y cuántos segundos hace. Vacío si no lo pide ({@link HatsuFx#treads}). */
    public double[][] trod = {};
    /** Por dónde han pasado las criaturas que ha sacado: x, y, z de sus pies, cuántos segundos hace y cuál es, por el orden en que salieron. De ahora hacia atrás, un punto por tic. Vacío si no se pide ({@link HatsuFx#tracks}). */
    public double[][] tracks = {};
    /** Los ojos del cuerpo en el que va metido, si lleva uno prestado: los dos puntos. Vacío si no se sabe dónde los tiene. */
    public double[][] eyes = {};
    /** Lo que lleva guardado de otras veces (los corazones), por su color, y cuál tiene delante. En un aviso, los que tenía contando el que entra o el que sale. */
    public int[] kept = {};
    public int front;
    /** Lo desplegado que está lo que se lleva puesto mientras se tiene elegido: de 0, recogido, a 1. */
    public double spread = 1;
    /** Lo que corre quien lo lanza, en bloques por segundo: lo que lleva suelto se le queda atrás. */
    public double[] run = {0, 0, 0};
    /** De los que dan varios golpes, desde dónde ha salido cada uno y hacia dónde: x, y, z, giro e inclinación. El que aún no ha salido va con quien lo lanza. */
    public double[][] swings = {};

    /** Del sitio de un golpe, con el cero en los pies y +z hacia donde se miraba al darlo, al del dibujo. {@code tilt}: cuánto cuenta si se miraba arriba o abajo, de 0 a 1. */
    public double[] swing(int k, double tilt) {
        double[] w = swings[k];
        return Space.mul(Space.move(w[0], w[1], w[2]), Space.turn(-w[4] * tilt, w[3], 0));
    }

    /** El mismo momento, con el aura de otro color: para lo que se vuelve de otra cosa. */
    public Cast dyed(int color) {
        try {
            Cast c = (Cast) clone();
            c.rgb = color;
            return c;
        } catch (CloneNotSupportedException e) { throw new AssertionError(e); }
    }

    public int vivid() { return AuraPainter.tone(rgb, true); }
    public int pale() { return AuraPainter.mix(vivid(), 0xFFFFFF, 0.6F); }

    /** La mano: en primera persona, abajo a la derecha. {@code side}: 1 la derecha, -1 la izquierda. */
    public double[] hand(Stage s, int side) {
        return mine ? Space.add(Space.add(Space.add(s.eye(), s.right(), 0.42 * side * this.side), s.up(), -0.36), s.ahead(), 0.9) : Space.at(body[side > 0 ? 2 : 3], new double[] {-side, 10, 0});
    }

    /** A media altura de quien lo recibe. */
    public double[] chest() { return new double[] {target[0], target[1] + tall, target[2]}; }

    /** Dónde se junta el aura cuando va a una mano. */
    public AuraPainter.Focus focus(int side, double size) { return focus(body[side > 0 ? 2 : 3], new double[] {-side, 10, 0}, size); }

    /** Lo mismo, en un punto cualquiera de una pieza del cuerpo. */
    public AuraPainter.Focus focus(double[] piece, double[] point, double size) {
        double[] a = Space.at(piece, new double[] {0, 0, 0}), b = Space.at(piece, point);
        return new AuraPainter.Focus((float) (a[0] - feet[0]), (float) (a[1] - feet[1]), (float) (a[2] - feet[2]), (float) (b[0] - feet[0]), (float) (b[1] - feet[1]), (float) (b[2] - feet[2]), (float) size);
    }
}
