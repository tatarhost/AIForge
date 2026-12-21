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
        addSlot(new Slot(targetItem, 0, 29, 64));
        addPlayerInventory(playerInventory);
    }

    public ItemStack getTargetItem() {
        return targetItem.getStack(0);
    }

    public ItemStack takeOneTargetItem() {
        ItemStack stack = targetItem.getStack(0);
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack output = stack.copy();
        output.setCount(1);
        stack.decrement(1);
        return output;
    }

    private void addPlayerInventory(PlayerInventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 159 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 217));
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
            if (!stack.isEmpty() && !player.getInventory().insertStack(stack)) player.dropItem(stack, false);
        }
    }
}
