package com.myhunterxh.client.hatsu;

import com.myhunterxh.client.aura.AuraPainter;

/**
 * El aspecto de un Hatsu, de principio a fin: cargar, lanzar, golpear y desaparecer. Uno por técnica, sin clases de Minecraft y sin guardar nada: el mismo {@link Cast} da siempre el mismo dibujo.
 * Las piezas que se repiten están en {@link Pieces}. Cómo se hace uno: {@code docs/blockbench/RECETA-HATSUS.md}.
 */
public abstract class HatsuFx {

    /**
     * El aura de quien lo lanza.
     *
     * @param feet  dónde se centra: sus pies, o la mano si el cuerpo se ha quedado sin ella
     * @param bulk  lo que abulta lo que haya donde se junta, en bloques
     * @param focus dónde se junta
     */
    public record Look(double[] feet, AuraPainter.Shape shape, double bulk, AuraPainter.Focus... focus) {}

    /** Cuándo suena algo: al llegar a esa carga; desde que se suelta; desde que da, solo si le ha dado a alguien; o desde el segundo toque. */
    public enum When { CHARGE, LOOSE, HIT, AGAIN }

    /** Un sonido de Minecraft. {@code at}: la carga, de 0 a 1, o los segundos que pasan desde lo que diga {@code when}. */
    public record Cue(When when, double at, String sound, float volume, float pitch) {}

    public abstract void draw(Stage s, Cast c);

    /** Cuándo ha terminado del todo, en segundos desde que se suelta. */
    public abstract double ends(Cast c);

    /** Cuándo llega a quien lo recibe, en segundos desde que se suelta. Solo lo dicen los que vuelan: en los demás, los golpes ya cuentan desde ahí. */
    public double lands(Cast c) { return 0; }

    /** Los bloques que puede alejarse de quien lo lanza sin haber dado, si vuela. */
    public double flies() { return 0; }

    /** Cuántos lanza a la vez, como mucho, si el dibujo sigue a cada uno por su lado ({@link Cast#swarm}). Con uno, 0. */
    public int swarm() { return 0; }

    /** Si lo que lanza puede atravesar a alguien y seguir: cada uno al que da está en {@link Cast#bites}, y cuándo se deshace, en {@link Cast#gone}. */
    public boolean pierces() { return false; }

    /** Los bloques que pone el juego, para que el ensayo los enseñe: casilla (x, y, z), si es media losa, y cuándo sale y cuándo se va. En el juego no se pregunta. */
    public double[][] built(Cast c) { return NO_BLOCKS; }
    private static final double[][] NO_BLOCKS = {};

    /** El objeto que deja en la mano, si es de oro: {@link Stage#item} enseña ese y, mientras no se le vea, el de este nombre. Null si no hace ninguno. */
    public String makes() { return null; }

    /** De los que siguen puestos mientras pasan cosas: cada aviso que llega después es un sitio donde ha parado algo o ha pinchado a alguien, y se juntan todos en {@link Cast#bites}. */
    public boolean parries() { return false; }

    /** Si esa de sus maneras no se lanza: salta sola de algo que había dejado puesto. Así no se confunde con la que se esté cargando. Con un segundo aviso, lo mismo: cada uno es un dibujo aparte y el primero sigue (las olas del Mar abierto). */
    public boolean springs(int mode) { return false; }

    /** El segundo aviso es para uno de los que ya lo tenían: los demás siguen en {@link Cast#others} (el Hilo de vida). */
    public boolean gathers() { return false; }

    /** Si los que tiene se le pueden ir uno a uno: el que se rompe, cae o se suelta sale de {@link Cast#others}, y dónde estaba y cuándo queda en {@link Cast#bites}. */
    public boolean loses() { return false; }

    /** Si lo que cuenta el primer aviso son las criaturas que ha sacado: están siempre en {@link Cast#others}, por el orden en que salieron, aunque otro aviso le dé a alguien más. */
    public boolean summons() { return false; }

    /** Cuántos segundos se recuerda por dónde ha pisado quien lo lanza. Llega en {@link Cast#trod}. */
    public double treads() { return 0; }

    /** Cuántos segundos se recuerda por dónde han pasado las criaturas que saca. Llega en {@link Cast#tracks}. */
    public double tracks() { return 0; }

    /** De los que lanzan varios que cuentan como un solo golpe: a cuántos bloques del primero puede dar el segundo sin que se dibuje otra vez. */
    public double merges() { return 0; }

    /** Si el dibujo se gira hacia quien lo recibe, aunque quien lo lanza mirase un poco a otro lado. */
    public boolean turns() { return false; }

    /** De los que se mantienen: si cada golpe solo cuenta cuando le da a alguien. Si no, cuentan todos. En uno que se queda puesto y pelea solo, que puede golpear muchas veces. */
    public boolean bites() { return false; }

    /** De los que se mantienen y se calientan: lo que sube {@link Cast#charge} por segundo mientras le da a alguien, entre un aviso y otro. Empieza en frío. */
    public double warms() { return 0; }

    /** Si el segundo toque, en esa de sus maneras, lanza algo que vuela: a quién le da se sabe después. */
    public boolean throwsAgain(int mode) { return false; }

    /** En qué momento se queda parado su gesto mientras dura, en segundos desde que lo suelta: el brazo sigue estirado hasta que acaba. Con 0, sigue. */
    public double holds() { return 0; }

    /** Si va con quien lo lanza aunque ya lo haya soltado: lo que se queda a su lado. */
    public boolean follows() { return false; }

    /** De los que van con él, si además se giran con él: lo que tiene a la espalda se queda a su espalda. */
    public boolean faces() { return false; }

    /** Lo que espera a apagarse desde que el servidor lo da por acabado, en segundos. A quien se lleva a rastras se le ve llegar tres tics después de que haya llegado. */
    public double late() { return 0; }

    /** Si lo que dura es de quien lo lanza, aunque de paso le dé a alguien: que ese muera no lo acaba. */
    public boolean owns() { return false; }

    /** De los que avisan varias veces y cada aviso lo dibuja todo otra vez: el de antes se quita en el momento, sin despedirse. */
    public boolean renews() { return false; }

    /** Si lleva algo puesto en los brazos mientras dura: en primera persona va encima del brazo de Minecraft, se mueva como se mueva. */
    public boolean sleeves(Cast c) { return false; }

    /** Lo que lleva puesto en un brazo. {@code arm}: su número en {@link Cast#body}; {@code m}: de los píxeles de esa pieza a su sitio. */
    public void sleeve(Stage s, Cast c, int arm, double[] m) {}

    /** El gesto que hace con cada aviso de los que vienen después del primero, por el nombre que tiene en CastFocus, si el servidor no lo manda. Null, ninguno. */
    public String gesture(int mode) { return null; }

    /** El gesto que mantiene mientras lo tiene puesto, cuando acaba el de lanzarlo: el que se llama así y acaba en {@code .channel}. Null, ninguno. */
    public String poses(Cast c) { return null; }

    /** Lo que se le ve puesto mientras lo tiene elegido, lo esté lanzando o no. Si no lo lanza, {@link Cast#since} está por debajo de cero. */
    public void carries(Stage s, Cast c) {}

    /** Si se sigue viendo aunque quien lo lanza se haya vuelto invisible. */
    public boolean stays() { return false; }

    /** Si quien lo lanza sigue haciendo algo: mientras tanto manda en su cuerpo y en su aura. */
    public boolean busy(Cast c) { return c.t <= ends(c); }

    /** Hasta cuándo ocupa las manos en primera persona, en segundos desde que se suelta: después vuelve a verse lo que se llevaba. */
    public double hands() { return 0.5; }

    /** Si lo que llevaba en la mano se ha ido con el Hatsu: mientras tanto no se le ve puesto. */
    public boolean lends(Cast c) { return false; }

    /** ¿Lo que lleva en la mano es parte del Hatsu? Entonces no se le esconde mientras hace el gesto. */
    public boolean keeps() { return false; }

    /** Si mientras tanto no se dibuja a quien lo lanza: su cuerpo, o lo que quede de él, lo pone el dibujo. */
    public boolean hides(Cast c) { return false; }

    /** De los que dan varios golpes y cada uno sale hacia donde se mire entonces: cuándo sale cada uno, en segundos desde que se suelta. Su sitio, en {@link Cast#swing}. */
    public double[] swings() { return NO_SWINGS; }

    private static final double[] NO_SWINGS = {};

    /** Lo que tiembla la imagen de quien está cerca, de 0 a 1. */
    public double shock(Cast c) { return 0; }

    public java.util.List<Cue> cues() { return java.util.List.of(); }

    /** De los que avisan con varias maneras y no suenan igual en todas: si ese sonido es de esa. */
    public boolean sounds(Cue cue, int mode) { return true; }

    /** Si no dice otra cosa, crece con la carga y se junta en la mano. */
    public Look aura(Cast c) {
        if (c.since < 0 || c.t >= 0) return new Look(c.feet, c.stance, 0);
        return new Look(c.feet, c.stance.charge(c.charge, c.over < 0 ? -1 : c.over * AuraPainter.BEATS), 0, c.focus(1, 0.16 + 0.26 * c.charge));
    }
}
