package dev.aiforge;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.SmithingTableBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AIForge implements ModInitializer {
    public static final String MOD_ID = "aiforge";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // These subclasses preserve the vanilla interaction logic and open their
    // respective handled screens when the player right-clicks the block.
    public static final Block AI_WORKBENCH = registerBlock(
        "ai_workbench",
        new AIWorkbenchBlock(AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE))
    );

    public static final Block AI_UPGRADE_STATION = registerBlock(
        "ai_upgrade_station",
        new AIUpgradeStationBlock(AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE))
    );

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(MOD_ID, name);
        Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
        return block;
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(AI_WORKBENCH);
            entries.add(AI_UPGRADE_STATION);
        });
        LOGGER.info("AI Forge workbenches registered with interactive screens.");
    }

    private static final class AIWorkbenchBlock extends CraftingTableBlock {
        private AIWorkbenchBlock(AbstractBlock.Settings settings) {
            super(settings);
        }
    }

    private static final class AIUpgradeStationBlock extends SmithingTableBlock {
        private AIUpgradeStationBlock(AbstractBlock.Settings settings) {
            super(settings);
        }
    }
}
