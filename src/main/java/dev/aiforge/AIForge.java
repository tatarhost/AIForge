package dev.aiforge;

import dev.aiforge.screen.AIUpgradeScreenHandler;
import dev.aiforge.screen.AIWorkbenchScreenHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureSet;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AIForge implements ModInitializer {
    public static final String MOD_ID = "aiforge";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ScreenHandlerType<AIWorkbenchScreenHandler> AI_WORKBENCH_HANDLER =
        Registry.register(Registries.SCREEN_HANDLER, Identifier.of(MOD_ID, "ai_workbench"),
            new ScreenHandlerType<>(AIWorkbenchScreenHandler::new, FeatureSet.empty()));

    public static final ScreenHandlerType<AIUpgradeScreenHandler> AI_UPGRADE_HANDLER =
        Registry.register(Registries.SCREEN_HANDLER, Identifier.of(MOD_ID, "ai_upgrade_station"),
            new ScreenHandlerType<>(AIUpgradeScreenHandler::new, FeatureSet.empty()));

    public static final Block AI_WORKBENCH = registerBlock("ai_workbench",
        new AIWorkbenchBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE)));

    public static final Block AI_UPGRADE_STATION = registerBlock("ai_upgrade_station",
        new AIUpgradeStationBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE)));

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return block;
    }

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(PromptSubmitPayload.ID, PromptSubmitPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(PromptSubmitPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            String prompt = payload.prompt().trim();
            if (prompt.isEmpty() || prompt.length() > 512) {
                return;
            }

            boolean validScreen = payload.upgrade()
                ? player.currentScreenHandler instanceof AIUpgradeScreenHandler
                : player.currentScreenHandler instanceof AIWorkbenchScreenHandler;
            if (!validScreen) {
                return;
            }

            player.sendMessage(Text.literal("Промпт получен. Подключение Groq для ИИ-обработки ещё не настроено."), true);
            LOGGER.info("Received {} prompt from {}: {}",
                payload.upgrade() ? "upgrade" : "creation",
                player.getName().getString(),
                prompt.length() > 120 ? prompt.substring(0, 120) : prompt);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(AI_WORKBENCH);
            entries.add(AI_UPGRADE_STATION);
        });
        LOGGER.info("AI Forge custom workbench screens registered.");
    }

    private static final class AIWorkbenchBlock extends Block {
        private AIWorkbenchBlock(AbstractBlock.Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, net.minecraft.util.math.BlockPos pos,
                                  PlayerEntity player, BlockHitResult hit) {
            if (!world.isClient) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                    (syncId, inventory, user) -> new AIWorkbenchScreenHandler(syncId, inventory),
                    Text.translatable("container.aiforge.ai_workbench")));
            }
            return ActionResult.SUCCESS;
        }
    }

    private static final class AIUpgradeStationBlock extends Block {
        private AIUpgradeStationBlock(AbstractBlock.Settings settings) {
            super(settings);
        }

        @Override
        public ActionResult onUse(BlockState state, World world, net.minecraft.util.math.BlockPos pos,
                                  PlayerEntity player, BlockHitResult hit) {
            if (!world.isClient) {
                player.openHandledScreen(new SimpleNamedScreenHandlerFactory(
                    (syncId, inventory, user) -> new AIUpgradeScreenHandler(syncId, inventory),
                    Text.translatable("container.aiforge.ai_upgrade_station")));
            }
            return ActionResult.SUCCESS;
        }
    }
}
