package com.haitham.symbiote.network;

import com.haitham.symbiote.SymbioteMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class ModNetwork {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(SymbioteMod.MODID, "main"))
            .networkProtocolVersion(() -> PROTOCOL_VERSION)
            .clientAcceptedVersions(PROTOCOL_VERSION::equals)
            .serverAcceptedVersions(PROTOCOL_VERSION::equals)
            .simpleChannel();

    private static int nextId = 0;

    private ModNetwork() {
    }

    public static void register() {
        CHANNEL.messageBuilder(DialogueStatePacket.class, nextId++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(DialogueStatePacket::encode)
                .decoder(DialogueStatePacket::new)
                .consumerMainThread(DialogueStatePacket::handle)
                .add();

        CHANNEL.messageBuilder(ChooseChoicePacket.class, nextId++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ChooseChoicePacket::encode)
                .decoder(ChooseChoicePacket::new)
                .consumerMainThread(ChooseChoicePacket::handle)
                .add();
    }

    public static void sendToPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }
}
