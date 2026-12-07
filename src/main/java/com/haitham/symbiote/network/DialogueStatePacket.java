package com.haitham.symbiote.network;

import com.haitham.symbiote.client.ClientDialogueHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Server -> client: what the symbiote is saying right now, the choices the player
 * may pick, the current trust value and whether the conversation is over.
 */
public class DialogueStatePacket {

    private final String nodeId;
    private final String text;
    private final int trust;
    private final List<String> choices;
    private final boolean ended;

    public DialogueStatePacket(String nodeId, String text, int trust, List<String> choices, boolean ended) {
        this.nodeId = nodeId;
        this.text = text;
        this.trust = trust;
        this.choices = choices;
        this.ended = ended;
    }

    public DialogueStatePacket(FriendlyByteBuf buffer) {
        this.nodeId = buffer.readUtf(128);
        this.text = buffer.readUtf(8192);
        this.trust = buffer.readVarInt();
        int size = buffer.readVarInt();
        List<String> read = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            read.add(buffer.readUtf(512));
        }
        this.choices = read;
        this.ended = buffer.readBoolean();
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUtf(this.nodeId, 128);
        buffer.writeUtf(this.text, 8192);
        buffer.writeVarInt(this.trust);
        buffer.writeVarInt(this.choices.size());
        for (String choice : this.choices) {
            buffer.writeUtf(choice, 512);
        }
        buffer.writeBoolean(this.ended);
    }

    public String getNodeId() {
        return this.nodeId;
    }

    public String getText() {
        return this.text;
    }

    public int getTrust() {
        return this.trust;
    }

    public List<String> getChoices() {
        return this.choices;
    }

    public boolean isEnded() {
        return this.ended;
    }

    public static void handle(DialogueStatePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientDialogueHandler.open(packet)));
        context.setPacketHandled(true);
    }
}
