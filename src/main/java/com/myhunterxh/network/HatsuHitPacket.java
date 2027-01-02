package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import com.myhunterxh.client.render.hatsu.HatsuRenderer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Servidor -> quien lo vea: lo que ha hecho un Hatsu con aspecto propio. Se rellena con {@code HatsuLook.blow}.
 *
 * @param targetId a quién le da, o {@link #WALL} o {@link #NOBODY}
 * @param at       los pies de quien lo recibe, el punto donde ha dado, o los pies de quien lo lanza si no da a nadie
 * @param others   los demás a los que da a la vez
 * @param reach    hasta dónde llega, en bloques
 * @param ground   el centro del bloque donde se abre el suelo
 * @param crater   hasta dónde se abre, o 0
 * @param lasts    lo que se le queda a quien lo recibe, en ticks
 * @param mode     cuál de sus maneras es, si tiene varias, o cuál de sus brazos ha golpeado. En uno que se mantiene, {@link #TOUCH} si solo lo toca
 * @param stand    el clon desde el que sale, o {@link #HIMSELF}
 */
public record HatsuHitPacket(int entityId, String technique, int color, When when, float charge, int targetId, Vec3 at, List<Integer> others, float reach, Vec3 ground, int crater, int lasts, int mode, int stand)
        implements CustomPacketPayload {

    /** Ha salido y va por el aire, ha dado, es el segundo toque, es uno de los golpes de uno que se mantiene, o se ha acabado antes de tiempo. */
    public enum When { FREE, HIT, AGAIN, PULSE, OVER }

    /** Ha dado contra algo que no es nadie. */
    public static final int WALL = -1;
    /** No ha dado a nadie. */
    public static final int NOBODY = -2;
    /** Lo lanza él, y no uno de sus clones. */
    public static final int HIMSELF = -1;
    /** Le está dando, pero todavía no es uno de sus golpes: solo cuenta a quién. */
    public static final int TOUCH = -1;
    /** Se ha acabado el último que tenga puesto, sea de la manera que sea. */
    public static final int ANY = -1;

    public static final Type<HatsuHitPacket> TYPE = new Type<>(MyHunterXH.id("hatsu_hit"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HatsuHitPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                buf.writeVarInt(p.entityId);
                buf.writeUtf(p.technique);
                buf.writeInt(p.color);
                buf.writeEnum(p.when);
                buf.writeFloat(p.charge);
                buf.writeVarInt(p.targetId);
                buf.writeVec3(p.at);
                buf.writeCollection(p.others, (b, id) -> b.writeVarInt(id));
                buf.writeFloat(p.reach);
                buf.writeVec3(p.ground);
                buf.writeVarInt(p.crater);
                buf.writeVarInt(p.lasts);
                buf.writeVarInt(p.mode);
                buf.writeVarInt(p.stand);
            },
            buf -> new HatsuHitPacket(buf.readVarInt(), buf.readUtf(), buf.readInt(), buf.readEnum(When.class), buf.readFloat(), buf.readVarInt(), buf.readVec3(), buf.readList(b -> b.readVarInt()),
                    buf.readFloat(), buf.readVec3(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

    public static void handleClient(HatsuHitPacket payload, IPayloadContext context) { context.enqueueWork(() -> HatsuRenderer.hit(payload)); }

    @Override
    public Type<HatsuHitPacket> type() { return TYPE; }
}
