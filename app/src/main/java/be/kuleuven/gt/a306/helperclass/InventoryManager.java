package be.kuleuven.gt.a306.helperclass;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import be.kuleuven.gt.a306.DataBaseService;
import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.PlayerState;

public class InventoryManager {

    private static final String TAG = "InventoryManager";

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

    //listeneers
    public interface OnInventoryChangedListener {
        void onInventoryChanged();
    }

    private final List<OnInventoryChangedListener> changeListeners = new ArrayList<>();

    public void addOnInventoryChangedListener(OnInventoryChangedListener l) {
        if (!changeListeners.contains(l)) changeListeners.add(l);
    }

    public void removeOnInventoryChangedListener(OnInventoryChangedListener l) {
        changeListeners.remove(l);
    }

    private void notifyChanged() {
        for (OnInventoryChangedListener l : changeListeners) l.onInventoryChanged();
    }
    // ── Init ───────────────────────────────────────────────────────────────

    /**
     * Call once after login with a fresh DataBaseService.
     * Also safe to call again from any Activity that notices db might be null
     * (e.g. after navigating from BackpackActivity).
     */
    public void init(DataBaseService db) {
        this.db = db;
    }

    /**
     * Makes sure db is non-null. Any Activity can call this at the top of
     * onCreate / onResume to guarantee DB calls will work.
     *
     *   InventoryManager.getInstance().ensureDb(this);
     */
    public void ensureDb(Context context) {
        if (db == null) {
            Log.w(TAG, "db was null — reinitialising from context");
            db = new DataBaseService(context.getApplicationContext());
        }
    }

    // ── Load ───────────────────────────────────────────────────────────────

    public void loadFromDB(DataBaseService.PlayerItemsCallback callback) {
        if (db == null) { callback.onFailure("InventoryManager not initialised"); return; }
        int playerId = PlayerState.getInstance().getPlayerId();
        db.getPlayerItems(playerId, new DataBaseService.PlayerItemsCallback() {
            @Override public void onSuccess(PlayerInventory loaded) { inventory = loaded; callback.onSuccess(loaded); }
            @Override public void onFailure(String error)           { callback.onFailure(error); }
        });
    }


    /**
     * NEW — Call this from any Activity's onResume() to guarantee the
     * inventory is populated after a cold start or process kill.
     *
     * If playerId == 0 (not logged in / cheat path) it skips the DB fetch
     * so we never query with an invalid id.
     *
     * Usage:
     *   InventoryManager.getInstance().ensureLoaded(this, () -> hotbarManager.refresh(...));
     */
    public void ensureLoaded(Context context, Runnable onReady) {
        ensureDb(context);

        int playerId = PlayerState.getInstance().getPlayerId();
        if (playerId == 0) {
            // Cheat / dev path: no real player in DB, nothing to load.
            if (onReady != null) onReady.run();
            return;
        }

        boolean alreadyLoaded = false;
        InventorySlot[] hotbar   = inventory.getHotbar();
        InventorySlot[] backpack = inventory.getBackpack();
        for (InventorySlot s : hotbar)   { if (s != null && !s.isEmpty()) { alreadyLoaded = true; break; } }
        if (!alreadyLoaded)
            for (InventorySlot s : backpack) { if (s != null && !s.isEmpty()) { alreadyLoaded = true; break; } }

        if (alreadyLoaded) {
            if (onReady != null) onReady.run();
            return;
        }
        // Nothing in memory — reload from DB (handles cold starts / process kills)
        loadFromDB(new DataBaseService.PlayerItemsCallback() {
            @Override public void onSuccess(PlayerInventory inv) { if (onReady != null) onReady.run(); }
            @Override public void onFailure(String error) {
                Log.e(TAG, "ensureLoaded failed: " + error);
                if (onReady != null) onReady.run(); // still proceed, just empty
            }
        });
    }

    // ── Sync ───────────────────────────────────────────────────────────────

    /**
     * Persists a single slot to the DB.
     * Safe to call even if db is null — logs a warning instead of crashing.
     */
    public void syncSlotToDB(int slotIndex, boolean isHotbar) {
        if (isHotbar) return;

        if (db == null) {
            Log.e(TAG, "syncSlotToDB called but db is null");
            return;
        }

        int playerId = PlayerState.getInstance().getPlayerId();
        InventorySlot slot = inventory.getBackpackSlot(slotIndex);

        if (slot == null || slot.isEmpty()) {
            db.deleteInventorySlot(
                    playerId,
                    false,
                    slotIndex,
                    new DataBaseService.VolleyCallback() {
                        @Override public void onSuccess(boolean result) {}
                        @Override public void onFailure(String error) {}
                    }
            );

            notifyChanged();
            return;
        }

        db.saveInventorySlot(
                playerId,
                slot.getItem().getName(),
                slot.getQuantity(),
                slotIndex,
                new DataBaseService.VolleyCallback() {
                    @Override public void onSuccess(boolean result) {}
                    @Override public void onFailure(String error) {}
                }
        );

        notifyChanged();
    }

    /**
     * Persists every hotbar and backpack slot to the DB in one go.
     */
    public void syncAllToDB() {
        if (db == null) return;

        for (int i = 0; i < 12; i++) {
            syncSlotToDB(i, false);
        }
    }

    // ── Add item ───────────────────────────────────────────────────────────

    /**
     * Universal item-acquisition entry point.
     *
     * Stacking logic:
     *   1. Existing hotbar slot with same item  → increment quantity.
     *   2. Existing backpack slot with same item → increment quantity.
     *   3. First empty hotbar slot              → place there.
     *   4. First empty backpack slot            → place there.
     *   5. Both full                            → onFull().
     */
    public void addItem(Items item, int quantity, Context context,
                        AddItemCallback callback) {

        ensureDb(context);

        InventorySlot[] backpack = inventory.getBackpack();

        for (int i = 0; i < backpack.length; i++) {
            if (backpack[i] != null && !backpack[i].isEmpty()
                    && backpack[i].getItem() == item) {

                backpack[i].setQuantity(backpack[i].getQuantity() + quantity);
                syncSlotToDB(i, false);
                autoEquipToHotbarIfPossible(item);

                Toast.makeText(context,
                        item.getName() + " stacked in backpack (x" + backpack[i].getQuantity() + ")",
                        Toast.LENGTH_SHORT).show();

                callback.onSuccess(false);
                notifyChanged();
                return;
            }
        }

        for (int i = 0; i < backpack.length; i++) {
            if (backpack[i] == null || backpack[i].isEmpty()) {
                backpack[i] = new InventorySlot(item, quantity);
                syncSlotToDB(i, false);
                autoEquipToHotbarIfPossible(item);

                Toast.makeText(context,
                        item.getName() + " → backpack slot " + i,
                        Toast.LENGTH_SHORT).show();

                callback.onSuccess(false);
                notifyChanged();
                return;
            }
        }

        Toast.makeText(context, "Backpack full!", Toast.LENGTH_LONG).show();
        callback.onFull();
    }

    private void autoEquipToHotbarIfPossible(Items item) {
        if (inventory == null || item == null) return;

        InventorySlot backpackSlot = null;
        int backpackIndex = -1;

        for (int i = 0; i < inventory.getBackpack().length; i++) {
            InventorySlot slot = inventory.getBackpackSlot(i);

            if (slot != null && !slot.isEmpty() && slot.getItem() == item) {
                backpackSlot = slot;
                backpackIndex = i;
                break;
            }
        }

        if (backpackSlot == null || backpackIndex == -1) return;

        for (InventorySlot hotbarSlot : inventory.getHotbar()) {
            if (hotbarSlot != null && !hotbarSlot.isEmpty() && hotbarSlot.getItem() == item) {
                hotbarSlot.setQuantity(backpackSlot.getQuantity());
                notifyChanged();
                return;
            }
        }

        for (int i = 0; i < inventory.getHotbar().length; i++) {
            InventorySlot hotbarSlot = inventory.getHotbarSlot(i);

            if (hotbarSlot == null || hotbarSlot.isEmpty()) {
                inventory.getHotbar()[i] = new InventorySlot(
                        backpackSlot.getItem(),
                        backpackSlot.getQuantity()
                );

                notifyChanged();
                return;
            }
        }
    }

    public interface AddItemCallback {
        void onSuccess(boolean wentToHotbar);
        void onFull();
    }

    public boolean removeItem(String itemName) {
        InventorySlot[] backpack = inventory.getBackpack();

        for (int i = 0; i < backpack.length; i++) {
            if (backpack[i] != null && !backpack[i].isEmpty()
                    && backpack[i].getItem().getName().equals(itemName)) {

                Items item = backpack[i].getItem();

                int remaining = backpack[i].getQuantity() - 1;

                if (remaining <= 0) {
                    backpack[i].clear();
                } else {
                    backpack[i].setQuantity(remaining);
                }

                syncSlotToDB(i, false);
                refreshHotbarFromBackpack(itemName);

                notifyChanged();
                return true;
            }
        }

        Log.w(TAG, "removeItem: '" + itemName + "' not found in backpack");
        return false;
    }

    private void refreshHotbarFromBackpack(String itemName) {
        Items foundItem = null;
        int quantity = 0;

        for (InventorySlot slot : inventory.getBackpack()) {
            if (slot != null && !slot.isEmpty()
                    && slot.getItem().getName().equals(itemName)) {
                foundItem = slot.getItem();
                quantity = slot.getQuantity();
                break;
            }
        }

        for (InventorySlot hotbarSlot : inventory.getHotbar()) {
            if (hotbarSlot != null && !hotbarSlot.isEmpty()
                    && hotbarSlot.getItem().getName().equals(itemName)) {

                if (foundItem == null || quantity <= 0) {
                    hotbarSlot.clear();
                } else {
                    hotbarSlot.setQuantity(quantity);
                }
            }
        }
    }

    public PlayerInventory getInventory() { return inventory; }
}