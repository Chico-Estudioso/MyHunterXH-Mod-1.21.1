package com.myhunterxh.giant;

import net.minecraft.network.chat.Component;
import net.minecraft.world.BossEvent.BossBarColor;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Los enemigos enormes hechos en Blockbench. No andan: pelean clavados en su sitio, y cada ataque es un gesto que su modelo ya tiene animado.
 *
 * <p>Los tiempos salen de {@code art_templates/modelos/<id>_mueve.js}: en qué tick cae el golpe y lo que dura entero. {@code GiantTests} mira que
 * sigan siendo los de su animación.</p>
 */
public enum GiantKind {

    /** Una flor cerrada sobre seis raíces. Se abre para beber, y es entonces cuando se le puede hacer daño. */
    KOLUMFLOWER("kolumflower", 5, 9, 11, BossBarColor.RED,
            new Act(Gesture.ATTACK, 26, 48), new Act(Gesture.CAST, 34, 58), new Act(Gesture.DRINK, 46, 66), new Act(Gesture.BURST, 16, 52), new Act(Gesture.SLEEP, 0, 64),
            new Act(Gesture.WAKE, 0, 50), new Act(Gesture.SHRUG, 0, 10), new Act(Gesture.STAGGER, 10, 60), new Act(Gesture.CATCH, 24, 44), new Act(Gesture.SWALLOW, 32, 64)),
    /** Alguien muy alto, cosido con vendas a un pilar. Antes de pedirte una postura la hace él. */
    PILARDEATH("pilardeath", 5, 16, 18, BossBarColor.WHITE,
            new Act(Gesture.ATTACK, 24, 48), new Act(Gesture.CAST, 30, 54), new Act(Gesture.BURST, 18, 56), new Act(Gesture.SLEEP, 28, 88), new Act(Gesture.WAKE, 52, 60),
            new Act(Gesture.ASK_TEN, 48, 62), new Act(Gesture.ASK_REN, 48, 62), new Act(Gesture.ASK_ZETSU, 48, 62), new Act(Gesture.ASK_KEN, 48, 62), new Act(Gesture.ASK_RYU, 48, 62));

    /** Lo que sabe hacer un cuerpo, y cómo se llama en su animación. */
    public enum Gesture {
        ATTACK("attack"), CAST("cast"), DRINK("drink"), BURST("phase2"), SLEEP("death"), WAKE("wake"), SHRUG("shrug"), STAGGER("stagger"), CATCH("catch"), SWALLOW("swallow"),
        ASK_TEN("ask_ten"), ASK_REN("ask_ren"), ASK_ZETSU("ask_zetsu"), ASK_KEN("ask_ken"), ASK_RYU("ask_ryu");

        public final String clip;

        Gesture(String clip) { this.clip = clip; }
    }

    /**
     * @param hit    en qué tick de la animación cae el golpe; en {@link Gesture#BURST} y {@link Gesture#STAGGER}, en cuál se queda abierto; en {@link Gesture#SLEEP}, en cuál corta el hilo
     * @param length lo que dura entera
     */
    public record Act(Gesture gesture, int hit, int length) {}

    public final String id;
    public final float width, height;
    /** Lo que hay que hundirlo para que no asome nada. */
    public final double deep;
    /** La barra mientras casi nada le entra. */
    public final BossBarColor color;
    private final Map<Gesture, Act> acts = new EnumMap<>(Gesture.class);

    GiantKind(String id, float width, float height, double deep, BossBarColor color, Act... acts) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.deep = deep;
        this.color = color;
        for (Act a : acts) this.acts.put(a.gesture, a);
    }

    public Act act(Gesture gesture) { return acts.get(gesture); }

    public Iterable<Act> acts() { return acts.values(); }

    public String key() { return "giant.myhunterxh." + id; }

    public Component title() { return Component.translatable("entity.myhunterxh." + id); }

    @Nullable
    public static GiantKind byId(String id) {
        for (GiantKind k : values()) if (k.id.equals(id)) return k;
        return null;
    }
}
