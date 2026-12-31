package ly.ssc_furniture.menu;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class DigestionWebBoxMenu extends ScreenHandler {

    public static final int CONTAINER_SIZE = 15;
    public static final int GRID_COLS = 5;
    public static final int GRID_ROWS = 3;

    private final Inventory container;

    public DigestionWebBoxMenu(int syncId, PlayerInventory playerInv) {
        this(syncId, playerInv, new SimpleInventory(CONTAINER_SIZE));
    }

    public DigestionWebBoxMenu(int syncId, PlayerInventory playerInv, Inventory container) {
        super(ModMenus.DIGESTION_WEB_BOX, syncId);
        checkSize(container, CONTAINER_SIZE);
        this.container = container;
        container.onOpen(playerInv.player);

        // 3x5 grid, centered: x = 44, y = 18
        for (int row = 0; row < GRID_ROWS; row++) {
            for (int col = 0; col < GRID_COLS; col++) {
                int index = col + row * GRID_COLS;
                this.addSlot(new FilteredSlot(container, index, 44 + col * 18, 18 + row * 18));
            }
        }

        // player inventory 3x9 at x = 8, y = 84
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // hotbar at y = 142
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
        }
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return this.container.canPlayerUse(player);
    }

    public Inventory getContainer() {
        return this.container;
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        this.container.onClose(player);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasStack()) {
            ItemStack stack = slot.getStack();
            result = stack.copy();
            if (index < CONTAINER_SIZE) {
                // container -> player inv
                if (!this.insertItem(stack, CONTAINER_SIZE, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // player -> container (respect filter)
                if (!this.container.isValid(0, stack)) {
                    return ItemStack.EMPTY;
                }
                if (!this.insertItem(stack, 0, CONTAINER_SIZE, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.setStackNoCallbacks(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
        }
        return result;
    }

    private static class FilteredSlot extends Slot {
        public FilteredSlot(Inventory container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean canInsert(ItemStack stack) {
            return this.inventory.isValid(this.getIndex(), stack);
        }
    }
}
