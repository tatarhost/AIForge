package dev.aiforge.client.screen;

import dev.aiforge.ApplyVariantPayload;
import dev.aiforge.client.AIItemVariant;
import dev.aiforge.client.AIServiceClient;
import dev.aiforge.screen.AIUpgradeScreenHandler;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class AIUpgradeScreen extends HandledScreen<AIUpgradeScreenHandler> {
    private TextFieldWidget promptField;
    private final ButtonWidget[] optionButtons = new ButtonWidget[3];
    private ButtonWidget generateButton;
    private ButtonWidget confirmButton;
    private final List<AIItemVariant> variants = new ArrayList<>();
    private int selected = -1;
    private boolean generating;
    private String status = "Положи предмет и опиши, что изменить.";

    public AIUpgradeScreen(AIUpgradeScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        backgroundWidth = 256;
        backgroundHeight = 240;
    }

    @Override
    protected void init() {
        super.init();
        addDrawableChild(ButtonWidget.builder(Text.literal("ИИ НАСТРОЙКИ"), button ->
            client.setScreen(new AISettingsScreen(this)))
            .dimensions(x + 171, y + 7, 78, 18).build());

        promptField = new TextFieldWidget(textRenderer, x + 84, y + 61, 158, 20, Text.literal("Prompt"));
        promptField.setMaxLength(512);
        promptField.setPlaceholder(Text.literal("Например: добавь скорость и прочность..."));
        addDrawableChild(promptField);

        for (int i = 0; i < 3; i++) {
            final int index = i;
            optionButtons[i] = ButtonWidget.builder(Text.literal((i + 1) + ". Вариант ИИ"), button -> {
                selected = index;
                updateButtons();
            }).dimensions(x + 84, y + 48 + i * 26, 158, 22).build();
            optionButtons[i].visible = false;
            addDrawableChild(optionButtons[i]);
        }

        generateButton = ButtonWidget.builder(Text.literal("СГЕНЕРИРОВАТЬ УЛУЧШЕНИЯ"), button -> generate())
            .dimensions(x + 84, y + 91, 158, 20).build();
        addDrawableChild(generateButton);

        confirmButton = ButtonWidget.builder(Text.literal("ПРИМЕНИТЬ ВАРИАНТ"), button -> confirm())
            .dimensions(x + 84, y + 128, 158, 20).build();
        confirmButton.visible = false;
        confirmButton.active = false;
        addDrawableChild(confirmButton);
    }

    private void generate() {
        if (generating) return;
        var stack = handler.getTargetItem();
        if (stack.isEmpty()) {
            status = "Сначала положи предмет в левый слот.";
            return;
        }
        String prompt = promptField.getText().trim();
        if (prompt.isEmpty()) {
            status = "Напиши, что именно нужно изменить.";
            return;
        }
        String itemId = Registries.ITEM.getId(stack.getItem()).toString();
        String currentName = stack.getName().getString();
        generating = true;
        status = "ИИ подготавливает три улучшения...";
        updateButtons();
        AIServiceClient.generateUpgrade(itemId, currentName, prompt).whenComplete((result, error) ->
            MinecraftClient.getInstance().execute(() -> {
                generating = false;
                if (client.currentScreen != this) return;
                if (error != null) {
                    status = "Ошибка: " + shortError(error);
                    variants.clear();
                    selected = -1;
                } else {
                    variants.clear();
                    variants.addAll(result);
                    selected = 0;
                    status = "Выбери вариант улучшения.";
                    promptField.visible = false;
                    generateButton.visible = false;
                }
                updateButtons();
            }));
    }

    private void confirm() {
        if (selected < 0 || selected >= variants.size()) return;
        AIItemVariant variant = variants.get(selected);
        ClientPlayNetworking.send(new ApplyVariantPayload(true, variant.baseItem(),
            variant.name(), variant.description(), variant.stats()));
        status = "Отправлено на сервер...";
        variants.clear();
        selected = -1;
        promptField.visible = true;
        generateButton.visible = true;
        updateButtons();
    }

    private void updateButtons() {
        boolean hasVariants = variants.size() == 3;
        for (int i = 0; i < 3; i++) {
            optionButtons[i].visible = hasVariants;
            optionButtons[i].active = hasVariants;
            if (hasVariants) {
                AIItemVariant variant = variants.get(i);
                optionButtons[i].setMessage(Text.literal((selected == i ? "✓ " : "") + (i + 1) + ". " + variant.name()));
            }
        }
        confirmButton.visible = hasVariants;
        confirmButton.active = selected >= 0 && hasVariants;
        if (!hasVariants) {
            promptField.visible = true;
            generateButton.visible = true;
            generateButton.active = !generating;
        }
    }

    private static String shortError(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) cause = cause.getCause();
        String message = cause.getMessage();
        if (message == null) return "неизвестная ошибка";
        return message.length() > 105 ? message.substring(0, 105) : message;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xF0101318);
        context.fill(x + 1, y + 1, x + backgroundWidth - 1, y + 31, 0xFF202832);
        context.fill(x + 9, y + 38, x + 247, y + 151, 0xFF1A2027);
        drawSlot(context, x + 28, y + 63);
        drawPlayerSlots(context);
    }

    private void drawPlayerSlots(DrawContext context) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) drawSlot(context, x + 7 + column * 18, y + 158 + row * 18);
        }
        for (int column = 0; column < 9; column++) drawSlot(context, x + 7 + column * 18, y + 216);
    }

    private void drawSlot(DrawContext context, int slotX, int slotY) {
        context.fill(slotX - 1, slotY - 1, slotX + 17, slotY + 17, 0xFF3B444F);
        context.fill(slotX, slotY, slotX + 16, slotY + 16, 0xFF0A0D11);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawText(textRenderer, "AI FORGE / УЛУЧШЕНИЕ", 12, 11, 0xFFF2F4F7, false);
        context.drawText(textRenderer, "ТВОЙ ПРЕДМЕТ", 17, 44, 0xFF9BA7B5, false);
        context.drawText(textRenderer, "ЗАДАЧА / ВАРИАНТЫ ИИ", 84, 44, 0xFF9BA7B5, false);
        context.drawText(textRenderer, Text.literal(status), 12, 137, 0xFFCBD3DC, false);
        context.drawText(textRenderer, "ИНВЕНТАРЬ", 8, 147, 0xFF9BA7B5, false);
    }
}
