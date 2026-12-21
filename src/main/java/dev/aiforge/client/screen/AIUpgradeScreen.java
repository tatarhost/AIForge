package dev.aiforge.client.screen;

import dev.aiforge.PromptSubmitPayload;
import dev.aiforge.screen.AIUpgradeScreenHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

public final class AIUpgradeScreen extends HandledScreen<AIUpgradeScreenHandler> {
    private TextFieldWidget promptField;

    public AIUpgradeScreen(AIUpgradeScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 256;
        this.backgroundHeight = 222;
    }

    @Override
    protected void init() {
        super.init();
        promptField = new TextFieldWidget(textRenderer, x + 84, y + 63, 158, 20, Text.literal("Prompt"));
        promptField.setMaxLength(512);
        promptField.setPlaceholder(Text.literal("Например: добавь скорость и прочность..."));
        addDrawableChild(promptField);

        addDrawableChild(ButtonWidget.builder(Text.literal("ПРИМЕНИТЬ ПРОМПТ"), button -> {
            String prompt = promptField.getText().trim();
            if (!prompt.isEmpty()) {
                ClientPlayNetworking.send(new PromptSubmitPayload(prompt, true));
            }
        }).dimensions(x + 84, y + 94, 158, 20).build());
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xF0101318);
        context.fill(x + 1, y + 1, x + backgroundWidth - 1, y + 31, 0xFF202832);
        context.fill(x + 9, y + 38, x + 247, y + 127, 0xFF1A2027);
        drawSlot(context, x + 28, y + 63);
        drawPlayerSlots(context);
        context.fill(x + 82, y + 61, x + 244, y + 85, 0xFF07090C);
    }

    private void drawPlayerSlots(DrawContext context) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                drawSlot(context, x + 7 + column * 18, y + 140 + row * 18);
            }
        }
        for (int column = 0; column < 9; column++) {
            drawSlot(context, x + 7 + column * 18, y + 198);
        }
    }

    private void drawSlot(DrawContext context, int slotX, int slotY) {
        context.fill(slotX - 1, slotY - 1, slotX + 17, slotY + 17, 0xFF3B444F);
        context.fill(slotX, slotY, slotX + 16, slotY + 16, 0xFF0A0D11);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawText(textRenderer, Text.literal("AI FORGE  /  УЛУЧШЕНИЕ"), 12, 11, 0xFFF2F4F7, false);
        context.drawText(textRenderer, Text.literal("ПРЕДМЕТ ДЛЯ АПГРЕЙДА"), 17, 44, 0xFF9BA7B5, false);
        context.drawText(textRenderer, Text.literal("ПРОМПТ ДЛЯ ИЗМЕНЕНИЯ"), 84, 45, 0xFF9BA7B5, false);
        context.drawText(textRenderer, Text.literal("Положи предмет в слот слева"), 17, 91, 0xFF9BA7B5, false);
        context.drawText(textRenderer, Text.literal("ИНВЕНТАРЬ"), 8, 129, 0xFF9BA7B5, false);
    }
}
