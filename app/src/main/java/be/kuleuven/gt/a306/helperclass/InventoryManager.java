package be.kuleuven.gt.a306.helperclass;

import be.kuleuven.gt.a306.DataBaseService;
import be.kuleuven.gt.a306.helperclass.InventorySlot;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;

public class InventoryManager {
    private static InventoryManager instance;
    private PlayerInventory inventory;
    private int playerId;
    private DataBaseService db;

    private InventoryManager() {
        inventory = new PlayerInventory();
    }

    public static InventoryManager getInstance() {
        if (instance == null) instance = new InventoryManager();
        return instance;
    }

    // Call once after login
    public void init(int playerId, DataBaseService db) {
        this.playerId = playerId;
        this.db       = db;
    }

    // Load inventory from DB after login
    public void loadFromDB(DataBaseService.PlayerItemsCallback callback) {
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

    // Call after any inventory change
    public void syncSlotToDB(int slotIndex, boolean isHotbar) {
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

    public PlayerInventory getInventory() { return inventory; }
}