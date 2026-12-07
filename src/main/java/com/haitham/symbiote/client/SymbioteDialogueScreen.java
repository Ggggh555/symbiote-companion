package com.haitham.symbiote.client;

import com.haitham.symbiote.network.ChooseChoicePacket;
import com.haitham.symbiote.network.DialogueStatePacket;
import com.haitham.symbiote.network.ModNetwork;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * The dialogue screen. It draws whatever the server sent and sends the index of the
 * picked line back. All text, branches and effects are decided server side.
 */
public class SymbioteDialogueScreen extends Screen {

    private static final int DIM_COLOR = 0x90000000;
    private static final int PANEL_COLOR = 0xE6100B14;
    private static final int EDGE_COLOR = 0xFF6E3AFF;
    private static final int NAME_COLOR = 0xFFB388FF;
    private static final int BODY_COLOR = 0xFFE8E4F0;
    private static final int TRUST_GOOD = 0xFF7CFF9B;
    private static final int TRUST_BAD = 0xFFFF6B6B;

    private final String nodeId;
    private final String body;
    private final int trust;
    private final List<String> choices;

    public SymbioteDialogueScreen(DialogueStatePacket packet) {
        super(Component.translatable("gui.symbiote.dialogue"));
        this.nodeId = packet.getNodeId();
        this.body = packet.getText() == null ? "" : packet.getText();
        this.trust = packet.getTrust();
        this.choices = packet.getChoices();
    }

    @Override
    protected void init() {
        int textWidth = this.textWidth();
        int lineCount = this.font.split(Component.literal(this.body), textWidth).size();
        int buttonTop = this.panelTop(lineCount) + 32 + lineCount * 11 + 8;

        if (this.choices.isEmpty()) {
            int width = 120;
            this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> this.onClose())
                    .bounds((this.width - width) / 2, buttonTop, width, 20)
                    .build());
            return;
        }

        int index = 0;
        for (String choice : this.choices) {
            int width = Math.min(440, this.font.width(choice) + 24);
            int x = (this.width - width) / 2;
            int y = buttonTop + index * 24;
            if (y + 20 > this.height - 4) {
                break;
            }
            final int choiceIndex = index;
            this.addRenderableWidget(Button.builder(Component.literal(choice), button -> this.pick(choiceIndex))
                    .bounds(x, y, width, 20)
                    .build());
            index++;
        }
    }

    private void pick(int index) {
        ModNetwork.sendToServer(new ChooseChoicePacket(this.nodeId, index));
    }

    private int textWidth() {
        return Math.min(600, this.width - 64);
    }

    private int panelTop(int lineCount) {
        int needed = 32 + lineCount * 11 + 8 + Math.max(1, this.choices.size()) * 24 + 8;
        return Math.max(8, this.height - needed - 10);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, DIM_COLOR);

        int textWidth = this.textWidth();
        List<FormattedCharSequence> lines = this.font.split(Component.literal(this.body), textWidth);
        int panelTop = this.panelTop(lines.size());
        int left = 20;
        int right = this.width - 20;

        graphics.fill(left, panelTop, right, this.height, PANEL_COLOR);
        graphics.fill(left, panelTop, right, panelTop + 2, EDGE_COLOR);

        graphics.drawString(this.font, "VENOM", left + 16, panelTop + 10, NAME_COLOR, false);
        String trustLabel = "Trust " + (this.trust > 0 ? "+" : "") + this.trust;
        graphics.drawString(this.font, trustLabel, right - 16 - this.font.width(trustLabel), panelTop + 10,
                this.trust >= 0 ? TRUST_GOOD : TRUST_BAD, false);

        int y = panelTop + 28;
        for (FormattedCharSequence line : lines) {
            graphics.drawString(this.font, line, left + 16, y, BODY_COLOR, false);
            y += 11;
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
