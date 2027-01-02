package com.myhunterxh.nen;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;

import java.util.ArrayList;
import java.util.List;

/**
 * Lo que el jugador sabe de un rival: su hexágono, su vida y cómo saldría la pelea. Lo calcula siempre el servidor
 * ({@link com.myhunterxh.nen.system.RivalSheets}); el cliente solo lo dibuja.
 *
 * @param entity    id de la entidad (sin el prefijo del mod), para dibujarlo en 3D
 * @param values    los seis atributos en el orden de {@link HunterAttribute}; -1 = no lo lees («?»)
 * @param health    vida actual, o -1 si no la lees
 * @param worst     atributo (índice) en el que más te gana de los que lees, o -1 si no te gana en ninguno
 * @param needs     lo que más ayudaría contra él, de más a menos; vacío si no hace falta nada o si nada ayuda
 * @param habits    sus costumbres ({@link com.myhunterxh.foe.Habit#mask})
 * @param tactics   lo que sabe de pelear ({@link com.myhunterxh.foe.Tactic#mask})
 */
public record RivalSheet(String entity, Component name, NenType type, int[] values, float health, float maxHealth,
                         Verdict verdict, int worst, List<Need> needs, int habits, int tactics) {

    /** Una sola cosa que cambiar, y cómo saldría la pelea con ella y todo lo demás igual. */
    public record Need(Component what, Verdict then) {}

    /** Valor de un atributo que no cabe en la ficha: el dibujo se sale de la rejilla. */
    public static final int BEYOND = 125;

    /** Cómo saldría la pelea, de mejor a peor para el jugador. */
    public enum Verdict {
        PAN_COMIDO("pan_comido", 0xFF78DC8C),
        FAVORABLE("favorable", 0xFFB5E05A),
        RENIDO("renido", 0xFFFFD23C),
        PELIGROSO("peligroso", 0xFFFF9A3C),
        HUYE("huye", 0xFFFF4650);

        private final String id;
        private final int color;

        Verdict(String id, int color) {
            this.id = id;
            this.color = color;
        }

        public String key() { return "verdict.myhunterxh." + id; }
        public int getColor() { return color; }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, RivalSheet> CODEC =
            StreamCodec.of(RivalSheet::write, RivalSheet::read);

    private static void write(RegistryFriendlyByteBuf buf, RivalSheet s) {
        buf.writeUtf(s.entity);
        ComponentSerialization.STREAM_CODEC.encode(buf, s.name);
        buf.writeVarInt(s.type == null ? -1 : s.type.ordinal());
        for (int v : s.values) buf.writeByte(v);
        buf.writeFloat(s.health);
        buf.writeFloat(s.maxHealth);
        buf.writeEnum(s.verdict);
        buf.writeByte(s.worst);
        buf.writeVarInt(s.needs.size());
        for (Need n : s.needs) {
            ComponentSerialization.STREAM_CODEC.encode(buf, n.what);
            buf.writeEnum(n.then);
        }
        buf.writeVarInt(s.habits);
        buf.writeVarInt(s.tactics);
    }

    private static RivalSheet read(RegistryFriendlyByteBuf buf) {
        String entity = buf.readUtf();
        Component name = ComponentSerialization.STREAM_CODEC.decode(buf);
        int t = buf.readVarInt();
        int[] values = new int[HunterAttribute.COUNT];
        for (int i = 0; i < values.length; i++) values[i] = buf.readByte();
        float health = buf.readFloat(), maxHealth = buf.readFloat();
        Verdict verdict = buf.readEnum(Verdict.class);
        int worst = buf.readByte(), many = buf.readVarInt();
        List<Need> needs = new ArrayList<>(many);
        for (int i = 0; i < many; i++) needs.add(new Need(ComponentSerialization.STREAM_CODEC.decode(buf), buf.readEnum(Verdict.class)));
        return new RivalSheet(entity, name, t >= 0 && t < NenType.values().length ? NenType.values()[t] : null, values, health, maxHealth, verdict, worst, needs, buf.readVarInt(), buf.readVarInt());
    }
}
