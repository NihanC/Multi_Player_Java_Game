package be.kuleuven.gt.a306.helperclass;

import android.content.Context;

import be.kuleuven.gt.a306.Enums.Items;

public class PlayerInventory {
    private static final int HOTBAR_SIZE   = 4;
    private static final int BACKPACK_SIZE = 10;

    private final InventorySlot[] hotbar;
    private final InventorySlot[] backpack;

    public PlayerInventory() {
        hotbar   = new InventorySlot[HOTBAR_SIZE];
        backpack = new InventorySlot[BACKPACK_SIZE];
        for (int i = 0; i < HOTBAR_SIZE;  i++) hotbar[i]   = new InventorySlot();
        for (int i = 0; i < BACKPACK_SIZE; i++) backpack[i] = new InventorySlot();
    }

    public InventorySlot[] getHotbar()          { return hotbar; }
    public InventorySlot[] getBackpack()        { return backpack; }
    public InventorySlot getHotbarSlot(int i)   { return hotbar[i]; }
    public InventorySlot getBackpackSlot(int i) { return backpack[i]; }

    /**
     * Use the item in hotbar[hotbarIndex] against a world target.
     * Decrements stack by 1; clears slot if exhausted.
     * @return true if the slot is now empty.
     */
    public boolean useFromHotbar(int hotbarIndex, Context context, Items.UseTarget target) {
        InventorySlot slot = hotbar[hotbarIndex];
        if (slot == null || slot.isEmpty()) return false;

        slot.getItem().use(context, target);

        int remaining = slot.getQuantity() - 1;
        if (remaining <= 0) slot.clear();
        else slot.setQuantity(remaining);

        InventoryManager.getInstance().syncSlotToDB(hotbarIndex, true);
        return slot.isEmpty();
    }

    /**
     * Moves [quantity] of backpack[backpackIdx] into hotbar[hotbarIdx].
     * If the hotbar slot is occupied by a DIFFERENT item, that item is
     * swapped back into the backpack slot.
     */
    public void moveFromBackpackToHotbar(int backpackIdx, int hotbarIdx, int quantity) {
        InventorySlot from = backpack[backpackIdx];
        InventorySlot to   = hotbar[hotbarIdx];
        if (from == null || from.isEmpty()) return;

        Items movingItem = from.getItem();

        if (to != null && !to.isEmpty()) {
            // Swap the hotbar item back into the backpack slot
            from.setItem(to.getItem());
            from.setQuantity(to.getQuantity());
        } else {
            int remaining = from.getQuantity() - quantity;
            if (remaining <= 0) from.clear();
            else from.setQuantity(remaining);
        }

        to.setItem(movingItem);
        to.setQuantity(quantity);

        InventoryManager.getInstance().syncSlotToDB(hotbarIdx,   true);
        InventoryManager.getInstance().syncSlotToDB(backpackIdx, false);
    }

    /**
     * Moves [quantity] of hotbar[hotbarIdx] into backpack[backpackIdx].
     * If the backpack slot is occupied by a DIFFERENT item, that item is
     * swapped back into the hotbar slot.
     */
    public void moveFromHotbarToBackpack(int hotbarIdx, int backpackIdx, int quantity) {
        InventorySlot from = hotbar[hotbarIdx];
        InventorySlot to   = backpack[backpackIdx];
        if (from == null || from.isEmpty()) return;

        Items movingItem = from.getItem();

        if (to != null && !to.isEmpty()) {
            // Swap the backpack item back into the hotbar slot
            from.setItem(to.getItem());
            from.setQuantity(to.getQuantity());
        } else {
            int remaining = from.getQuantity() - quantity;
            if (remaining <= 0) from.clear();
            else from.setQuantity(remaining);
        }

        to.setItem(movingItem);
        to.setQuantity(quantity);

        InventoryManager.getInstance().syncSlotToDB(hotbarIdx,   true);
        InventoryManager.getInstance().syncSlotToDB(backpackIdx, false);
    }
}