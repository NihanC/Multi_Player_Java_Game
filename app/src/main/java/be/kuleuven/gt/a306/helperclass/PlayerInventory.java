package be.kuleuven.gt.a306.helperclass;

import be.kuleuven.gt.a306.Enums.Items;

public class PlayerInventory {
    private static final int HOTBAR_SIZE   = 4;
    private static final int BACKPACK_SIZE = 10;

    private final InventorySlot[] hotbar;
    private final InventorySlot[] backpack;

    public PlayerInventory() {
        hotbar   = new InventorySlot[HOTBAR_SIZE];
        backpack = new InventorySlot[BACKPACK_SIZE];
        for (int i = 0; i < HOTBAR_SIZE;   i++) hotbar[i]   = new InventorySlot();
        for (int i = 0; i < BACKPACK_SIZE;  i++) backpack[i] = new InventorySlot();
    }

    public InventorySlot[] getHotbar()          { return hotbar; }
    public InventorySlot[] getBackpack()        { return backpack; }
    public InventorySlot getHotbarSlot(int i)   { return hotbar[i]; }
    public InventorySlot getBackpackSlot(int i) { return backpack[i]; }

    public void moveFromBackpackToHotbar(int backpackIndex, int hotbarIndex, int quantity) {
        InventorySlot from = backpack[backpackIndex];
        InventorySlot to   = hotbar[hotbarIndex];
        if (from.isEmpty()) return;

        Items movingItem = from.getItem();

        if (!to.isEmpty()) {
            // Swap: put hotbar item back into backpack slot
            from.setItem(to.getItem());
            from.setQuantity(to.getQuantity());
        } else {
            int remaining = from.getQuantity() - quantity;
            if (remaining <= 0) from.clear();
            else from.setQuantity(remaining);
        }

        to.setItem(movingItem);
        to.setQuantity(quantity);

        // Sync both slots to DB
        InventoryManager.getInstance().syncSlotToDB(hotbarIndex,   true);
        InventoryManager.getInstance().syncSlotToDB(backpackIndex, false);
    }

    public void consumeFromHotbar(int hotbarIndex) {
        InventorySlot slot = hotbar[hotbarIndex];
        if (slot.isEmpty()) return;

        slot.setQuantity(slot.getQuantity() - 1);
        if (slot.getQuantity() <= 0) slot.clear();

        // Sync to DB (will delete row if empty)
        InventoryManager.getInstance().syncSlotToDB(hotbarIndex, true);
    }
}