package dev.aiforge.client.screen;

import dev.aiforge.PromptSubmitPayload;
import dev.aiforge.screen.AIWorkbenchScreenHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

public final class AIWorkbenchScreen extends HandledScreen<AIWorkbenchScreenHandler> {
    private TextFieldWidget promptField;

    public AIWorkbenchScreen(AIWorkbenchScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 256;
        this.backgroundHeight = 222;
    }

    @Override
    protected void init() {
        super.init();
        promptField = new TextFieldWidget(textRenderer, x + 106, y + 58, 136, 20, Text.literal("Prompt"));
        promptField.setMaxLength(512);
        promptField.setPlaceholder(Text.literal("Опиши предмет, который нужно создать..."));
        addDrawableChild(promptField);

        addDrawableChild(ButtonWidget.builder(Text.literal("ОТПРАВИТЬ ЗАПРОС"), button -> {
            String prompt = promptField.getText().trim();
            if (!prompt.isEmpty()) {
                ClientPlayNetworking.send(new PromptSubmitPayload(prompt, false));
            }
        }).dimensions(x + 106, y + 88, 136, 20).build());
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xF0101318);
        context.fill(x + 1, y + 1, x + backgroundWidth - 1, y + 31, 0xFF202832);
        context.fill(x + 9, y + 38, x + 94, y + 127, 0xFF1A2027);
        context.fill(x + 99, y + 38, x + 247, y + 127, 0xFF1A2027);

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                drawSlot(context, x + 17 + column * 18, y + 42 + row * 18);
            }
        }
        drawPlayerSlots(context);
        context.fill(x + 104, y + 56, x + 244, y + 80, 0xFF07090C);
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
        context.drawText(textRenderer, Text.literal("AI FORGE  /  СОЗДАНИЕ"), 12, 11, 0xFFF2F4F7, false);
        context.drawText(textRenderer, Text.literal("МАТЕРИАЛЫ"), 17, 29, 0xFF9BA7B5, false);
        context.drawText(textRenderer, Text.literal("ПРОМПТ"), 106, 42, 0xFF9BA7B5, false);
        context.drawText(textRenderer, Text.literal("Добавь ингредиенты в сетку 3×3"), 17, 104, 0xFF9BA7B5, false);
        context.drawText(textRenderer, Text.literal("ИНВЕНТАРЬ"), 8, 129, 0xFF9BA7B5, false);
    }
}
