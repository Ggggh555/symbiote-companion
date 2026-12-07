package com.haitham.symbiote.client;

import com.haitham.symbiote.network.DialogueStatePacket;
import net.minecraft.client.Minecraft;

public final class ClientDialogueHandler {

    private ClientDialogueHandler() {
    }

    public static void open(DialogueStatePacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean nothingToSay = packet.isEnded() && (packet.getText() == null || packet.getText().isEmpty());
        if (nothingToSay) {
            minecraft.setScreen(null);
            return;
        }
        minecraft.setScreen(new SymbioteDialogueScreen(packet));
    }
}
