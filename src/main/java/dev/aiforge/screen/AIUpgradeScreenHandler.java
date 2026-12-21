package dev.aiforge.screen;

import dev.aiforge.AIForge;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public final class AIUpgradeScreenHandler extends ScreenHandler {
    private final SimpleInventory targetItem = new SimpleInventory(1);

    public AIUpgradeScreenHandler(int syncId, PlayerInventory playerInventory) {
        super(AIForge.AI_UPGRADE_HANDLER, syncId);

        // The single input slot accepts the item that the player wants to upgrade.
        addSlot(new Slot(targetItem, 0, 29, 64));
        addPlayerInventory(playerInventory);
    }

    private void addPlayerInventory(PlayerInventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9,
                    8 + column * 18, 141 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 199));
        }
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return true;
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        if (!player.getWorld().isClient) {
            ItemStack stack = targetItem.removeStack(0);
            if (!stack.isEmpty() && !player.getInventory().insertStack(stack)) {
                player.dropItem(stack, false);
            }
        }
    }
}
