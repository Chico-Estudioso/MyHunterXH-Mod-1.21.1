package com.myhunterxh.client.hatsu;

import static com.myhunterxh.client.hatsu.Space.*;

import com.myhunterxh.client.aura.AuraPainter;
import java.util.List;

/**
 * Un pájaro del taller con los huesos del cuervo (art_templates/modelos/bandada.js): volando, posado o tapándole los ojos a alguien. Vale para cualquier modelo que los llame igual; el hueso que no
 * tenga, se salta. {@code size}: 1 son 32 píxeles de modelo por dos bloques; los pájaros van hechos al doble, así que lo suyo es 0,5.
 */
final class Bird {

    private final Stage s;
    private final String model;
    int tint, shine;
    double glow;

    Bird(Stage s, String model, int tint, int shine, double glow) {
        this.s = s;
        this.model = model;
        this.tint = tint;
        this.shine = shine;
        this.glow = glow;
    }

    /** Volando, con el centro del cuerpo en {@code at}. {@code beat}: por dónde va el aleteo, en radianes; {@code glide}: de 0, aletea, a 1, planea. {@code caw}: el pico, de 0 a 1. */
    void fly(double[] at, double[] ahead, double roll, double size, double beat, double glide, double caw) {
        double k = 1 - 0.88 * glide, stroke = Math.sin(beat), a = 0.10 + 0.10 * glide + 0.82 * k * stroke, mid = -0.10 + 0.40 * k * Math.sin(beat - 0.95), tip = 0.12 * glide + 0.50 * k * Math.sin(beat - 1.60), fold = 0.45 * k * Math.max(0, Math.cos(beat - 0.3));
        double[] way = facing(at, ahead, roll), up = {way[1], way[5], way[9]};
        Doll d = new Doll(s, model, add(at, up, -10 * PX * size - 0.14 * size * k * stroke), ahead, roll, size, tint, shine, glow);
        double[] body = d.set("body", -0.06 * k * stroke, 0, 0);
        head(d, body, 0.05, 0, 0, caw);
        d.set("tail", body, "body", 0.10 * k * Math.sin(beat - 1.2), 0, 0, 1);
        for (int x = 1; x >= -1; x -= 2) {
            String wing = x > 0 ? "right_wing" : "left_wing";
            double[] arm = d.set(wing, body, "body", 0, x * (0.10 - 0.25 * fold), x * a, 1), fore = d.set(wing + "_mid", arm, wing, 0, -x * 0.55 * fold, x * mid, 1);
            d.set(wing + "_tip", fore, wing + "_mid", 0, -x * 0.35 * fold, x * tip, 1);
        }
    }

    /** Posado, con los pies en {@code at} y las alas plegadas. {@code look}: hacia dónde gira la cabeza; {@code tilt}: cuánto la ladea. */
    void perch(double[] at, double[] ahead, double roll, double size, double look, double tilt, double caw) {
        Doll d = new Doll(s, model, at, ahead, roll, size, tint, shine, glow);
        double[] body = d.set("body", 0.46 - 0.16 * caw, 0, 0);
        head(d, body, -0.42 + 0.30 * caw, look, tilt, caw);
        d.set("tail", body, "body", -0.14, 0, 0, 1);
        for (String side : new String[] {"right", "left"}) { d.set(side + "_shut", body, "body", 0, 0, 0, 1); legs(d, side); }
    }

    /** Agarrado a una cabeza, de cara a {@code ahead}, con las alas echadas por delante: las plumas cuelgan y tapan los ojos. {@code shut}: de 0, abiertas de par en par, a 1, cerradas. */
    void blind(double[] at, double[] ahead, double size, double shut, double shake, double look, double tilt, double caw) {
        Doll d = new Doll(s, model, at, ahead, 0, size, tint, shine, glow);
        double[] body = d.set("body", 0.20 - 0.16 * caw, 0, 0);
        head(d, body, -0.30 + 0.25 * caw, look, tilt, caw);
        d.set("tail", body, "body", 0.16 + 0.1 * shake, 0, 0, 1);
        for (int x = 1; x >= -1; x -= 2) {
            String wing = x > 0 ? "right_wing" : "left_wing";
            // Con las plumas ya colgando, cerrarse es girar en z: así cada tramo del ala dobla hacia dentro, por delante de la cara.
            double[] arm = shut < 0.5 ? d.set(wing, body, "body", 0, x * 0.3 * shut, x * (0.95 - 0.6 * shut), 1) : d.fold(wing, body, "body", x * (0.55 * shut + 0.05 * shake), 1.15 * shut, 1);
            double[] fore = d.set(wing + "_mid", arm, wing, 0, 0.05 * x * shake, x * (0.30 * (1 - shut) - 1.42 * shut), 1);
            d.set(wing + "_tip", fore, wing + "_mid", 0, 0.10 * x * shake, x * -0.50 * shut, 1);
            legs(d, x > 0 ? "right" : "left");
        }
    }

    private void head(Doll d, double[] body, double nod, double look, double tilt, double caw) {
        double[] neck = d.set("neck", body, "body", nod * 0.3, look * 0.3, 0, 1), head = d.set("head", neck, "neck", nod * 0.7, look * 0.7, tilt, 1);
        d.set("jaw", head, "head", -0.55 * caw, 0, 0, 1);
    }

    private static void legs(Doll d, String side) {
        double[] leg = d.set(side + "_leg", 0, 0, 0), shin = d.set(side + "_shin", leg, side + "_leg", 0, 0, 0, 1);
        d.set(side + "_foot", shin, side + "_shin", 0, 0, 0, 1);
    }

    /** Su sombra por el suelo, a píxeles: el cuerpo, la cola y las dos alas, más o menos abiertas según el aleteo. {@code wide}: de punta a punta, en bloques. */
    static void shadow(Stage s, double x, double z, double[] ahead, double wide, double beat, double alpha) {
        int turn = Math.floorMod((int) Math.round(Math.atan2(ahead[0], ahead[2]) / 6.2832 * 16), 16), open = (int) Math.round(2 + 2 * Math.abs(Math.cos(beat * 0.5))), half = (int) Math.ceil(wide * 8) + 1, side = half * 2;
        s.decal(new Print(List.of("bird", turn, open, side), side, side, p -> {
            double a = turn * 6.2832 / 16, sin = Math.sin(a), cos = Math.cos(a), span = (half - 1) * (0.6 + 0.1 * open);
            for (int py = 0; py < side; py++) for (int px = 0; px < side; px++) {
                double dx = px + 0.5 - half, dy = py + 0.5 - half, far = (dx * sin + dy * cos) / half, off = Math.abs(dx * cos - dy * sin) / span;
                boolean body = off < 0.13 && far < 0.42 && far > -0.5, wing = off < 1 && far < 0.24 - 0.22 * off * off && far > -0.16 - 0.20 * off + 0.34 * Math.max(0, off - 0.55);
                if (body || wing) p[py * side + px] = AuraPainter.argb(0x0A0810, 1);
            }
        }), x, z, alpha);
    }
}
