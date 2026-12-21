package dev.aiforge;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class AIForge implements ModInitializer {
    public static final String MOD_ID = "aiforge";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Block AI_WORKBENCH = registerBlock("ai_workbench",
        AbstractBlock.Settings.copy(Blocks.CRAFTING_TABLE));
    public static final Block AI_UPGRADE_STATION = registerBlock("ai_upgrade_station",
        AbstractBlock.Settings.copy(Blocks.SMITHING_TABLE));

    private static Block registerBlock(String name, AbstractBlock.Settings settings) {
        Identifier id = Identifier.of(MOD_ID, name);
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        Block block = Registry.register(Registries.BLOCK, id,
            new Block(settings.registryKey(blockKey)));
        Registry.register(Registries.ITEM, id,
            new BlockItem(block, new Item.Settings().registryKey(itemKey)));
        return block;
    }

    @Override
    public void onInitialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL).register(entries -> {
            entries.add(AI_WORKBENCH);
            entries.add(AI_UPGRADE_STATION);
        });
        LOGGER.info("AI Forge workbenches registered.");
    }
}
