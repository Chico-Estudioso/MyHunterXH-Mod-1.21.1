package com.myhunterxh.network;

import com.myhunterxh.MyHunterXH;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/** Servidor -> cliente: los nodos de los cuerpos de alrededor, a quien los mira con Gyo. Vacío, ninguno. */
public record NodesPacket(List<Node> nodes) implements CustomPacketPayload {

    private static final int MOST = 96;

    /** @param side de lado, de -1 a 1; {@code high}, de alto, de 0 a 1 */
    public record Node(int body, float side, float high) {}

    public static final Type<NodesPacket> TYPE = new Type<>(MyHunterXH.id("nodes"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NodesPacket> CODEC = StreamCodec.of(
            (buf, p) -> {
                int n = Math.min(MOST, p.nodes.size());
                buf.writeVarInt(n);
                for (Node node : p.nodes.subList(0, n)) {
                    buf.writeInt(node.body);
                    buf.writeFloat(node.side);
                    buf.writeFloat(node.high);
                }
            },
            buf -> {
                int n = Math.min(MOST, buf.readVarInt());
                List<Node> nodes = new ArrayList<>(n);
                for (int i = 0; i < n; i++) nodes.add(new Node(buf.readInt(), buf.readFloat(), buf.readFloat()));
                return new NodesPacket(nodes);
            });

    public static void handleClient(NodesPacket payload, IPayloadContext context) {
        context.enqueueWork(() -> com.myhunterxh.client.nodes.NodeSight.receive(payload.nodes));
    }

    @Override
    public Type<NodesPacket> type() { return TYPE; }
}
