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
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureSet;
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

import java.util.List;
import java.util.Optional;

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
        PayloadTypeRegistry.playC2S().register(ApplyVariantPayload.ID, ApplyVariantPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ApplyVariantPayload.ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            String name = safe(payload.name(), 40);
            String description = safe(payload.description(), 140);
            String stats = safe(payload.stats(), 100);
            if (name.isBlank() || description.isBlank()) return;

            ItemStack output;
            if (payload.upgrade()) {
                if (!(player.currentScreenHandler instanceof AIUpgradeScreenHandler handler)) return;
                ItemStack target = handler.getTargetItem();
                if (target.isEmpty() || !isAllowedItem(Registries.ITEM.getId(target.getItem()))) {
                    player.sendMessage(Text.literal("ИИ-улучшение доступно только для поддерживаемых предметов."), true);
                    return;
                }
                output = handler.takeOneTargetItem();
                if (output.isEmpty()) return;
            } else {
                if (!(player.currentScreenHandler instanceof AIWorkbenchScreenHandler handler)) return;
                boolean hasIngredients = false;
                for (int i = 0; i < handler.getMaterials().size(); i++) {
                    if (!handler.getMaterials().getStack(i).isEmpty()) {
                        hasIngredients = true;
                        break;
                    }
                }
                if (!hasIngredients) {
                    player.sendMessage(Text.literal("Добавь ингредиенты перед созданием."), true);
                    return;
                }

                Identifier itemId = Identifier.tryParse(payload.baseItem());
                if (!isAllowedItem(itemId)) {
                    player.sendMessage(Text.literal("ИИ вернул неподдерживаемый тип предмета."), true);
                    return;
                }
                Optional<Item> item = Registries.ITEM.getOrEmpty(itemId);
                if (item.isEmpty()) {
                    player.sendMessage(Text.literal("Такого предмета нет в Minecraft."), true);
                    return;
                }
                output = new ItemStack(item.get());
                for (int i = 0; i < handler.getMaterials().size(); i++) {
                    ItemStack material = handler.getMaterials().getStack(i);
                    if (!material.isEmpty()) material.decrement(1);
                }
            }

            output.set(DataComponentTypes.CUSTOM_NAME, Text.literal(name));
            output.set(DataComponentTypes.LORE, new LoreComponent(List.of(
                Text.literal(description),
                Text.literal("Характеристики: " + stats),
                Text.literal("Создано AI Forge")
            )));
            if (!player.getInventory().insertStack(output)) player.dropItem(output, false);
            player.sendMessage(Text.literal("Готово: " + name), true);
        });

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(AI_WORKBENCH);
            entries.add(AI_UPGRADE_STATION);
        });
        LOGGER.info("AI Forge registered with client-side AI generation support.");
    }

    private static boolean isAllowedItem(Identifier id) {
        if (id == null || !id.getNamespace().equals("minecraft")
            || id.equals(Identifier.of("minecraft", "air")) || !Registries.ITEM.containsId(id)) return false;
        String path = id.getPath();
        return !(path.contains("sword") || path.contains("bow") || path.contains("crossbow")
            || path.contains("trident") || path.contains("mace") || path.contains("axe")
            || path.contains("shield") || path.contains("arrow"));
    }

    private static String safe(String value, int maxLength) {
        if (value == null) return "";
        String clean = value.replaceAll("[\\r\\n\\t]", " ").trim();
        return clean.length() > maxLength ? clean.substring(0, maxLength) : clean;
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
