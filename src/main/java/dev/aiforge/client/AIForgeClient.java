package dev.aiforge.client;

import dev.aiforge.AIForge;
import dev.aiforge.client.screen.AIUpgradeScreen;
import dev.aiforge.client.screen.AIWorkbenchScreen;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public final class AIForgeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HandledScreens.register(AIForge.AI_WORKBENCH_HANDLER, AIWorkbenchScreen::new);
        HandledScreens.register(AIForge.AI_UPGRADE_HANDLER, AIUpgradeScreen::new);
    }
}
