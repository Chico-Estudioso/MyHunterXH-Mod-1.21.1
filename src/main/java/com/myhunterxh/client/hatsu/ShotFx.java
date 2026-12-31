package com.myhunterxh.client.hatsu;

import static com.myhunterxh.client.hatsu.Space.*;

/** Lo que tienen en común los que salen de la mano y vuelan. En el juego, el sitio lo dice el proyectil de verdad y cuándo llega, el servidor; en el ensayo se calcula. */
abstract class ShotFx extends HatsuFx {

    /** Lo que tarda en salir, en segundos; lo deprisa que va, en bloques por segundo, y lo que gana con la carga; y lo que puede alejarse sin dar. */
    final double leave, speed, more, far;

    ShotFx(double leave, double speed, double more, double far) {
        this.leave = leave;
        this.speed = speed;
        this.more = more;
        this.far = far;
    }

    /** Cuándo llega: cuando lo diga el servidor, pero nunca de golpe. */
    final double hit(Cast c) {
        double takes = (c.struck == null ? far : length(c.struck)) / (speed + more * c.charge);
        return c.landed < 0 ? leave + takes : c.struck == null ? c.landed : Math.max(c.landed, leave + 0.75 * takes);
    }

    @Override public final double lands(Cast c) { return hit(c); }
    @Override public final double flies() { return far; }
    @Override public boolean turns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }

    /** A dónde va: al pecho de quien lo recibe, un poco por delante, o todo recto si no le ha dado a nadie. */
    static double[] goal(Cast c, double[] hand, double far, double before) {
        if (c.struck == null) return add(hand, norm(c.aim), far);
        double[] chest = c.wall ? c.struck : new double[] {c.struck[0], c.struck[1] + c.tall, c.struck[2]};
        return add(chest, norm(sub(chest, hand)), -before);
    }

    /** De los que atraviesan: si le ha dado a alguien y de verdad sigue volando, o ha seguido. En el ensayo no se sabe. */
    static boolean goes(Cast c, double hit) { return c.flown != null && c.struck != null && !c.wall && (c.gone < 0 ? c.t - hit < 4.5 : c.gone > hit + 0.09); }

    /** Por dónde va ahora. */
    final double[] at(Cast c, double[] hand, double[] goal) { return c.t > leave && c.t < hit(c) && c.flown != null ? c.flown : lerp(hand, goal, span(c.t, leave, hit(c))); }
}
