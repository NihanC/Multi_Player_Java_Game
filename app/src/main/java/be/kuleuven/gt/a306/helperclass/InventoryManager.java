package be.kuleuven.gt.a306.helperclass;

import android.content.Context;
import android.widget.Toast;

import be.kuleuven.gt.a306.DataBaseService;
import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.PlayerState;
import be.kuleuven.gt.a306.helperclass.InventorySlot;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;

public class InventoryManager {
    private static InventoryManager instance;
    private PlayerInventory inventory;
    private DataBaseService db;

    private InventoryManager() {
        inventory = new PlayerInventory();
    }

    public static InventoryManager getInstance() {
        if (instance == null) instance = new InventoryManager();
        return instance;
    }

    // Call once after login
    public void init(DataBaseService db) {
        this.db       = db;
    }
    // Load inventory from DB after login
    public void loadFromDB(DataBaseService.PlayerItemsCallback callback) {
        int playerId = PlayerState.getInstance().getPlayerId();
        db.getPlayerItems(playerId, new DataBaseService.PlayerItemsCallback() {
            @Override
            public void onSuccess(PlayerInventory loaded) {
                inventory = loaded;
                callback.onSuccess(loaded);
            }
            @Override
            public void onFailure(String error) {
                callback.onFailure(error);
            }
        });
    }

    // Call after any inventory change!!!
    public void syncSlotToDB(int slotIndex, boolean isHotbar) {
        int playerId = PlayerState.getInstance().getPlayerId();
        InventorySlot slot = isHotbar
                ? inventory.getHotbarSlot(slotIndex)
                : inventory.getBackpackSlot(slotIndex);

        int onPlayer = isHotbar ? 1 : 0;

        if (slot.isEmpty()) {
            db.deletePlayerSlot(playerId, onPlayer, slotIndex);
        } else {
            db.updatePlayerSlot(
                    playerId,
                    slot.getItem().getName(),
                    slot.getQuantity(),
                    onPlayer,
                    slotIndex
            );
        }
    }
    /**
     * Universal item-acquisition entry point.
     * Call this from ANY activity whenever the player gains an item.
     *
     * Logic:
     *   1. Find the first empty hotbar slot (index 0→3)  → place there
     *   2. If hotbar full, find first empty backpack slot (index 0→9) → place there
     *   3. If both full → toast "Backpack and hotbar full", call onFull()
     *
     * After placing, syncs the slot to DB via syncSlotToDB().
     */
    public void addItem(Items item, int quantity, Context context,
                        AddItemCallback callback) {

        InventorySlot[] hotbar   = inventory.getHotbar();
        InventorySlot[] backpack = inventory.getBackpack();

        // ── 1. Try hotbar ──────────────────────────────────────────────────
        for (int i = 0; i < hotbar.length; i++) {
            if (hotbar[i] == null || hotbar[i].isEmpty()) {
                hotbar[i] = new InventorySlot(item, quantity);
                syncSlotToDB(i, true);
                Toast.makeText(context,
                        item.getName() + " → hotbar slot " + i,
                        Toast.LENGTH_SHORT).show();
                callback.onSuccess(true); // true = went to hotbar
                return;
            }
        }

        // ── 2. Try backpack ────────────────────────────────────────────────
        for (int i = 0; i < backpack.length; i++) {
            if (backpack[i] == null || backpack[i].isEmpty()) {
                backpack[i] = new InventorySlot(item, quantity);
                syncSlotToDB(i, false);
                Toast.makeText(context,
                        item.getName() + " → backpack slot " + i,
                        Toast.LENGTH_SHORT).show();
                callback.onSuccess(false); // false = went to backpack
                return;
            }
        }

        // ── 3. Both full ───────────────────────────────────────────────────
        Toast.makeText(context,
                "Backpack and hotbar full!", Toast.LENGTH_LONG).show();
        callback.onFull();
    }

    /** Callback for addItem(). */
    public interface AddItemCallback {
        /** @param wentToHotbar true if placed in hotbar, false if backpack */
        void onSuccess(boolean wentToHotbar);
        void onFull();
    }
    public PlayerInventory getInventory() { return inventory; }
}