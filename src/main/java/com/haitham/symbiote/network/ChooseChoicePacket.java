package com.haitham.symbiote.network;

import com.haitham.symbiote.dialogue.DialogueManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: the player picked choice number {@code index} on node {@code nodeId}. */
public class ChooseChoicePacket {

    private final String nodeId;
    private final int index;

    public ChooseChoicePacket(String nodeId, int index) {
        this.nodeId = nodeId;
        this.index = index;
    }

    public ChooseChoicePacket(FriendlyByteBuf buffer) {
        this.nodeId = buffer.readUtf(128);
        this.index = buffer.readVarInt();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.nodeId, 128);
        buffer.writeVarInt(this.index);
    }

    public static void handle(ChooseChoicePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                DialogueManager.choose(player, packet.nodeId, packet.index);
            }
        });
        context.setPacketHandled(true);
    }
}
