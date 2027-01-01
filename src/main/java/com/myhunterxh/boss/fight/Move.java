package com.myhunterxh.boss.fight;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * Un ataque de un jefe. Todos siguen el mismo ritmo: <b>avisa</b> (la zona se pinta en el suelo y se llena), <b>cae</b>, a
 * veces <b>sigue</b> unos ticks más, y luego el jefe queda <b>abierto</b> un momento. Esa abertura es para pegarle.
 */
public final class Move {

    /** Lo que hace el cuerpo de todos mientras avisa. El gesto con el que lo suelta va emparejado. Con cuerpo propio, cada ataque tiene los suyos: {@link #wind} y {@link #hit}. */
    public enum Pose {
        JAB("wind_jab", "attack"), THROW("wind_throw", "hit_throw"), SLAM("wind_slam", "hit_slam"),
        CROUCH("wind_crouch", "hit_leap"), GATHER("wind_gather", "hit_release"), AIM("wind_aim", "hit_aim");

        public final String wind, hit;

        Pose(String wind, String hit) {
            this.wind = wind;
            this.hit = hit;
        }
    }

    /** Lo que pasa en cada tick después de caer. False = se acabó. */
    @FunctionalInterface
    public interface Step {
        boolean run(BossBrain b, int tick);
    }

    public final String id;
    final int windup, recover, cooldown;
    public double min = 0.0, max = 40.0;
    int phase = 1;
    double back;
    int weight = 10;
    boolean flurry, aside;
    /** Lo que avisa cuando va a matar, o 0 si este ataque nunca mata. */
    int doom;
    /** Lo que pega si pierde un choque, y si choca también después de caer. */
    double clash;
    boolean clashesOn;
    Pose pose = Pose.JAB;
    /** Cómo lo suelta, si no es siempre igual; qué tick de ese gesto cae cuándo, y con cuál acaba si se repite. */
    Function<BossBrain, Gesture> blow;
    int beat;
    ToIntFunction<BossBrain> falls;
    Gesture end;
    Consumer<BossBrain> cue = b -> {};
    Consumer<BossBrain> during = b -> {};
    Consumer<BossBrain> strike = b -> {};
    Step active;
    Predicate<BossBrain> when = b -> true;

    Move(String id, int windup, int recover, int cooldown) {
        this.id = id;
        this.windup = windup;
        this.recover = recover;
        this.cooldown = cooldown;
    }

    /** A qué distancia del jugador se usa. */
    public Move range(double min, double max) {
        this.min = min;
        this.max = max;
        return this;
    }

    /** Si tiene al jugador más cerca que esto, antes se aparta de un salto. */
    public Move back(double blocks) {
        this.back = blocks;
        return this;
    }

    /** Desde qué fase se usa. */
    public Move from(int phase) {
        this.phase = phase;
        return this;
    }

    public Move weight(int weight) {
        this.weight = weight;
        return this;
    }

    /** Es una ráfaga de golpes seguidos: puede chocar con la de quien va fundido. */
    public Move flurry() {
        this.flurry = true;
        return this;
    }

    /** En su versión fuerte, de vez en cuando este ataque tumba de un golpe: entonces avisa {@code windup} ticks, sin que ninguna prisa los acorte, y abarca más ({@link BossBrain#wide}). */
    public Move doom(int windup) {
        this.doom = windup;
        return this;
    }

    public boolean isDoom() { return doom > 0; }
    public int doom() { return doom; }

    /** No va a por nadie (se cura, se esconde, deja algo puesto): no le sirve para cortar una carga. */
    public Move aside() {
        this.aside = true;
        return this;
    }

    /** Se le puede chocar con un Hatsu, al final del aviso. {@code stake}: lo que pega este ataque, que es de lo que te llevas una parte si pierdes. */
    public Move clash(double stake) {
        this.clash = stake;
        return this;
    }

    /** Y también mientras dura, no solo en el aviso. */
    public Move clashOn(double stake) {
        this.clashesOn = true;
        return clash(stake);
    }

    public Move pose(Pose pose) {
        this.pose = pose;
        return this;
    }

    /** Ticks que avisa, sin contar la prisa de la fase ni del modo. */
    public int windup() { return windup; }

    /** El aviso y el golpe de su cuerpo se llaman como el ataque. */
    Gesture wind() { return new Gesture("wind_" + id, pose.wind); }
    Gesture hit() { return new Gesture("hit_" + id, pose.hit); }

    /** Cómo lo suelta, cuando depende de algo. Null: como siempre. */
    Move blow(Function<BossBrain, Gesture> blow) {
        this.blow = blow;
        return this;
    }

    /** El tick {@code beat} de su golpe cae a los {@code falls} de soltarlo: el gesto se estira o se encoge. */
    Move beat(int beat, ToIntFunction<BossBrain> falls) {
        this.beat = beat;
        this.falls = falls;
        return this;
    }

    /** Su golpe se repite hasta que se acaba, y entonces hace esto. */
    Move end(Gesture end) {
        this.end = end;
        return this;
    }

    /** Al empezar el aviso: aquí se marcan las zonas. */
    public Move cue(Consumer<BossBrain> cue) {
        this.cue = cue;
        return this;
    }

    /** En cada tick del aviso. */
    public Move during(Consumer<BossBrain> each) {
        this.during = each;
        return this;
    }

    /** Cuando cae. */
    public Move strike(Consumer<BossBrain> strike) {
        this.strike = strike;
        return this;
    }

    /** Lo que sigue después de caer, si sigue algo. */
    public Move active(Step active) {
        this.active = active;
        return this;
    }

    public Move when(Predicate<BossBrain> when) {
        this.when = when;
        return this;
    }
}
