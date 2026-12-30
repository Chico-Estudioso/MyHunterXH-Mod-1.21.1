package com.myhunterxh.client.hatsu;

import java.util.Map;

/** Qué dibujo le toca a cada técnica. Las que no estén aquí se siguen viendo como antes. La misma lista, para el servidor, en {@code hatsu/HatsuLook}. */
public final class Looks {

    private Looks() {}

    private static final Map<String, HatsuFx> ALL = Map.of("jajanken_rock", new RockFx());

    /** Null si todavía no tiene el suyo. */
    public static HatsuFx of(String technique) { return ALL.get(technique); }

    public static java.util.Set<String> all() { return ALL.keySet(); }
}
