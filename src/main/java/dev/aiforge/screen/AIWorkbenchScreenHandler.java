package dev.aiforge.screen;

import dev.aiforge.AIForge;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public final class AIWorkbenchScreenHandler extends ScreenHandler {
    private final SimpleInventory materials = new SimpleInventory(9);

    public AIWorkbenchScreenHandler(int syncId, PlayerInventory playerInventory) {
        super(AIForge.AI_WORKBENCH_HANDLER, syncId);

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                addSlot(new Slot(materials, column + row * 3,
                    18 + column * 18, 42 + row * 18));
            }
        }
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
        // The handler is not tied to a block entity, so it must not self-close
        // while the custom screen is open.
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
            for (int i = 0; i < materials.size(); i++) {
                ItemStack stack = materials.removeStack(i);
                if (!stack.isEmpty() && !player.getInventory().insertStack(stack)) {
                    player.dropItem(stack, false);
                }
            }
        }
    }
}
