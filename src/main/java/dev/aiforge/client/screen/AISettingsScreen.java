package dev.aiforge.client.screen;

import dev.aiforge.client.AIClientConfig;
import dev.aiforge.client.AIServiceClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public final class AISettingsScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget keyField;
    private TextFieldWidget endpointField;
    private TextFieldWidget modelField;
    private String status = "Ключ хранится локально в config/aiforge-client.properties.";

    public AISettingsScreen(Screen parent) {
        super(Text.literal("AI Forge — настройки ИИ"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int panelX = (width - 340) / 2;
        int top = Math.max(24, (height - 220) / 2);
        keyField = new TextFieldWidget(textRenderer, panelX, top + 48, 340, 20, Text.literal("API Key"));
        keyField.setMaxLength(512);
        keyField.setText(AIClientConfig.getApiKey());
        addDrawableChild(keyField);

        endpointField = new TextFieldWidget(textRenderer, panelX, top + 91, 340, 20, Text.literal("API URL"));
        endpointField.setMaxLength(300);
        endpointField.setText(AIClientConfig.getEndpoint());
        addDrawableChild(endpointField);

        modelField = new TextFieldWidget(textRenderer, panelX, top + 134, 340, 20, Text.literal("Model"));
        modelField.setMaxLength(128);
        modelField.setText(AIClientConfig.getModel());
        addDrawableChild(modelField);

        addDrawableChild(ButtonWidget.builder(Text.literal("ПРОВЕРИТЬ ПОДКЛЮЧЕНИЕ"), button -> {
            saveFields();
            status = "Проверяю подключение...";
            AIServiceClient.testConnection().whenComplete((ignored, error) ->
                MinecraftClient.getInstance().execute(() -> {
                    status = error == null ? "Подключение успешно. API отвечает." :
                        "Ошибка: " + shortError(error);
                }));
        }).dimensions(panelX, top + 171, 166, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("СОХРАНИТЬ"), button -> {
            saveFields();
            MinecraftClient.getInstance().setScreen(parent);
        }).dimensions(panelX + 174, top + 171, 80, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("НАЗАД"), button ->
            MinecraftClient.getInstance().setScreen(parent))
            .dimensions(panelX + 262, top + 171, 78, 20).build());
    }

    private void saveFields() {
        try {
            AIClientConfig.save(keyField.getText(), endpointField.getText(), modelField.getText());
            status = "Настройки сохранены локально.";
        } catch (Exception exception) {
            status = "Не удалось сохранить настройки: " + exception.getMessage();
        }
    }

    private static String shortError(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) cause = cause.getCause();
        String message = cause.getMessage();
        if (message == null || message.isBlank()) return "неизвестная ошибка";
        return message.length() > 120 ? message.substring(0, 120) : message;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelX = (width - 360) / 2;
        int top = Math.max(24, (height - 220) / 2);
        context.fill(panelX - 10, top - 12, panelX + 370, top + 207, 0xF0101318);
        context.fill(panelX - 9, top - 11, panelX + 369, top + 19, 0xFF202832);
        context.drawText(textRenderer, "AI FORGE / НАСТРОЙКИ ИИ", panelX + 2, top - 2, 0xFFF2F4F7, false);
        context.drawText(textRenderer, "GROQ API KEY", panelX, top + 35, 0xFF9BA7B5, false);
        context.drawText(textRenderer, "API URL", panelX, top + 78, 0xFF9BA7B5, false);
        context.drawText(textRenderer, "МОДЕЛЬ", panelX, top + 121, 0xFF9BA7B5, false);
        context.drawText(textRenderer, Text.literal(status), panelX, top + 199, 0xFFCBD3DC, false);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }
}
