package com.myhunterxh.race.form;

/**
 * Una casilla de la barra de una forma de pelea.
 *
 * @param seconds recarga
 * @param hold    ticks que se puede mantener pulsada, o 0 si sale al pulsarla
 */
public record FormSkill(String id, double seconds, int hold) {

    public FormSkill(String id, double seconds) { this(id, seconds, 0); }

    public String key() { return "form.myhunterxh.skill." + id; }
    public String descKey() { return key() + ".desc"; }
}
