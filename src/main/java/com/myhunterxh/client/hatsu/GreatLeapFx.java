package com.myhunterxh.client.hatsu;

import java.util.List;

import static com.myhunterxh.client.hatsu.Pieces.*;
import static com.myhunterxh.client.hatsu.Space.*;

/**
 * El Gran salto (Mau del Potenciador). Un muelle de cuatro aros sale del suelo bajo los pies, se aplasta y se suelta: él sale volando y el muelle se queda donde estaba, botando solo, cada vez menos, hasta que se cae.
 * Al llegar ({@link Cast#bites}: dónde, y cuándo), un aro suelto se aplasta debajo y se come la caída.
 */
public final class GreatLeapFx extends HatsuFx {

    /** Cuándo está aplastado, cuándo salta, lo que bota solo y lo que tarda en caerse. */
    static final double SQUASH = 0.07, SPRINGS = 0.13, BOUNCES = 0.95, FALLS = 0.25, GONE = 0.45;
    private static final double R = 0.46, WIDE = 0.19, HIGH = 1.05;

    @Override public boolean parries() { return true; }
    @Override public boolean owns() { return true; }
    @Override public boolean busy(Cast c) { return c.t < 0.5; }
    @Override public double ends(Cast c) { return Math.max(SPRINGS + BOUNCES + FALLS, c.bites.length > 0 ? c.bites[0][3] + GONE : c.lasts); }
    @Override public double shock(Cast c) { return c.t < SPRINGS ? 0 : 0.22 * Math.max(0, 1 - (c.t - SPRINGS) / 0.2); }
    @Override public List<Cue> cues() { return CUES; }

    private static final List<Cue> CUES = List.of(new Cue(When.LOOSE, 0, "block.copper.place", 0.9F, 0.7F), new Cue(When.LOOSE, SQUASH, "entity.iron_golem.attack", 1.0F, 1.3F), new Cue(When.LOOSE, SPRINGS, "item.trident.riptide_1", 0.5F, 1.5F),
            new Cue(When.LOOSE, SPRINGS + 0.37, "block.copper.hit", 0.8F, 1.2F), new Cue(When.LOOSE, SPRINGS + 0.66, "block.copper.hit", 0.6F, 1.4F), new Cue(When.AGAIN, 0, "block.copper.place", 0.9F, 1.1F));

    @Override public Look aura(Cast c) { return new Look(c.feet, c.stance, 0); }

    @Override public void draw(Stage s, Cast c) {
        if (c.t < 0 || c.t > ends(c)) return;
        double free = c.t - SPRINGS, low = s.floor(0, 0), tip = 0, hop = 0, tall, falls = span(free, BOUNCES, BOUNCES + FALLS);
        if (c.t < SQUASH) tall = 0.55 - 0.33 * smooth(c.t / SQUASH);
        else if (free < 0) tall = 0.22 + (HIGH * 1.45 - 0.22) * smooth(span(c.t, SQUASH, SPRINGS));
        else { // solo: da dos botes, y en cada caída se aplasta
            double first = 0.37, second = 0.29;
            tall = HIGH;
            if (free < first) { double u = free / first; hop = 0.85 * 4 * u * (1 - u); tall += 0.42 * Math.exp(-free * 7) * Math.cos(free * 34); tip = 0.22 * Math.sin(Math.PI * u); }
            else if (free < first + second) { double u = (free - first) / second, flat = Math.max(0, 1 - (free - first) / 0.08); hop = 0.34 * 4 * u * (1 - u); tall -= 0.6 * flat; tip = -0.20 * Math.sin(Math.PI * u); }
            else { double ago = free - first - second; tall -= 0.5 * Math.exp(-ago * 9) * Math.cos(ago * 38); }
        }
        double born = snap(span(c.t, 0, 0.05)), left = 1 - span(falls, 0.55, 1), lit = Math.max(c.t < SPRINGS ? 0.8 : Math.exp(-free * 4), 0.36);
        tall *= 1 - 0.85 * smooth(falls / 0.6);
        if (left > 0) {
            double[][] path = coil(new double[3], R * (1 + 0.16 * (1 - Math.min(1, tall / HIGH))) * born, WIDE * 0.4, WIDE * 0.4 + tall * born, 4, 0.6, 56);
            double[] m = mul(move(0, low + hop, 0), turn(tip, 0, tip * 0.6));
            for (int i = 0; i < path.length; i++) path[i] = at(m, path[i]);
            Gilt.coil(s, c, path, WIDE * left, lit);
            Gilt.plate(s, c, mul(m, move(0, WIDE * 0.5 + tall * born, 0)), 0.62 * born * left, lit); // la tapa, donde pisa
        }
        double[] foot = {0, low + 0.05, 0};
        Gilt.chips(s, c, foot, new double[] {0, 0.2, 0}, 9, 2.4, 0.8, 9, c.t - SQUASH);
        Gilt.chips(s, c, foot, new double[3], 5, 1.4, 0.6, 12, free - 0.37);
        Gilt.chips(s, c, add(foot, new double[] {0, 0.15, 0}, 1), new double[3], 10, 1.7, 0.8, 15, free - BOUNCES - FALLS * 0.45);
        Gilt.rush(s, c, free);
        if (free > 0 && free < 0.22) for (int k = 0; k < 5; k++) { // la estela de los pies
            double a = k * 1.2566, u = free / 0.22;
            double[] to = add(c.feet, new double[] {Math.cos(a) * 0.3, 0.1, Math.sin(a) * 0.3}, 1), from = lerp(new double[] {Math.cos(a) * 0.3, low + tall, Math.sin(a) * 0.3}, to, 0.25 + 0.6 * u);
            if (!c.mine && length(sub(to, from)) > 0.05) streak(s, from, to, 0.05 * (1 - u) + 0.01, Gilt.shine(c), 0.9 * (1 - u));
        }
        if (c.bites.length > 0) { // llega: un aro que se aplasta y se abre
            double ago = c.t - c.bites[0][3], gone = span(ago, 0.16, GONE);
            double[] at = {c.bites[0][0], s.floor(c.bites[0][0], c.bites[0][2]), c.bites[0][2]};
            if (ago >= 0 && gone < 1) Gilt.coil(s, c, coil(at, 0.42 + 0.35 * smooth(ago / 0.18), 0.07, 0.07 + 0.34 * Math.max(0, 1 - ago / 0.07), 1.02, 0.6, 18), WIDE * (1 - gone), Math.max(0.4, 1 - ago * 4));
            Gilt.chips(s, c, add(at, new double[] {0, 0.05, 0}, 1), new double[3], 6, 1.6, 0.6, 18, ago);
        }
    }
}
