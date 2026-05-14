package be.kuleuven.gt.a306.helperclass;

import android.app.Activity;
import android.view.View;
import android.widget.Toast;

import be.kuleuven.gt.a306.R;

/**
 * HotbarManager
 * ─────────────
 * Attaches to any Activity that includes fragment_hotbar.xml.
 * Renders 4 hotbar slots from InventoryManager and forwards taps
 * to OnItemUsedListener.
 *
 * There is NO backpack button here. To swap items the player must
 * physically walk to HouseActivity and open the backpack from there.
 *
 * Usage in Activity.onCreate():
 *   hotbarManager = new HotbarManager(this,
 *       findViewById(android.R.id.content), listener);
 *
 * Usage in Activity.onResume():
 *   hotbarManager.refresh(findViewById(android.R.id.content));
 */
public class HotbarManager {

    // ── Callback ───────────────────────────────────────────────────────────
    public interface OnItemUsedListener {
        /** Called when a consumable slot is tapped (berry, fish, potion…). */
        void onItemConsumed(int slotIndex, InventorySlot slot);
        /** Called when an equippable slot is tapped (axe, rod…). */
        void onItemEquipped(int slotIndex, InventorySlot slot);
    }

    // ── Fields ─────────────────────────────────────────────────────────────
    private final Activity           activity;
    private final OnItemUsedListener listener;
    private final SlotView[]         slotViews = new SlotView[4];

    private static final int[] SLOT_VIEW_IDS = {
            R.id.hotbarSlot0,
            R.id.hotbarSlot1,
            R.id.hotbarSlot2,
            R.id.hotbarSlot3
    };

    // ── Constructor ────────────────────────────────────────────────────────
    public HotbarManager(Activity activity, View rootView, OnItemUsedListener listener) {
        this.activity = activity;
        this.listener = listener;

        for (int i = 0; i < 4; i++) {
            View slotRoot = rootView.findViewById(SLOT_VIEW_IDS[i]);
            if (slotRoot != null) slotViews[i] = new SlotView(slotRoot);
        }

        refresh(rootView);
        attachClickListeners();
    }

    // ── Public API ─────────────────────────────────────────────────────────

    /**
     * Re-reads InventoryManager and repaints all 4 slots.
     * Call from onResume() so slots stay fresh after BackpackActivity.
     */
    public void refresh(View rootView) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot[] hotbar = inv.getHotbar();
        for (int i = 0; i < 4; i++) {
            if (slotViews[i] == null) continue;
            slotViews[i].bind(i < hotbar.length ? hotbar[i] : null);
        }
    }

    // ── Private ────────────────────────────────────────────────────────────

    private void attachClickListeners() {
        for (int i = 0; i < 4; i++) {
            if (slotViews[i] == null) continue;
            final int idx = i;
            slotViews[i].getRoot().setOnClickListener(v -> handleTap(idx));
        }
    }

    private void handleTap(int slotIndex) {
        if (listener == null) return;

        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot[] hotbar = inv.getHotbar();
        if (slotIndex >= hotbar.length || hotbar[slotIndex] == null) {
            Toast.makeText(activity, "Empty slot", Toast.LENGTH_SHORT).show();
            return;
        }

        InventorySlot slot = hotbar[slotIndex];
        if (isConsumable(slot)) {
            listener.onItemConsumed(slotIndex, slot);
        } else {
            listener.onItemEquipped(slotIndex, slot);
        }
    }

    /**
     * Simple heuristic — extend to match your Items enum exactly.
     * Consumables: berries, fish, potions, food.
     * Everything else (axe, rod, …) is equippable.
     */
    private boolean isConsumable(InventorySlot slot) {
        if (slot == null || slot.getItem() == null) return false;
        String n = slot.getItem().getName().toLowerCase();
        return n.contains("berry") || n.contains("berr")
                || n.contains("fish")
                || n.contains("potion")
                || n.contains("food");
    }
}