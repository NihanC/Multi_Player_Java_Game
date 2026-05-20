package be.kuleuven.gt.a306.helperclass;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;

import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.R;

/**
 * HotbarManager
 * ─────────────
 * Renders 4 hotbar slots and manages the "selected item" state.
 *
 * Flow:
 *   1. Player taps a hotbar slot → that slot becomes selected (gold border).
 *      Tapping it again deselects it.
 *   2. When the player taps something in the game world, the host Activity
 *      calls hotbarManager.onWorldTap(x, y, entity).
 *   3. If a slot is selected, HotbarManager calls useFromHotbar(), which
 *      triggers item.use() and decrements the stack.
 *   4. The slot badge and icon update immediately.
 *  Registers as an InventoryManager.OnInventoryChangedListener so the hotbar
 *  *    repaints immediately whenever inventory changes (buy, sell, use, load from DB).
 *  *    Call detach() from Activity.onDestroy() to avoid leaks.
 *  *  - New enableWorldTap(rootView) method: attaches a touch listener to any View
 *  *    so a tap outside the hotbar while an item is selected will use that item.
 *  *    Pass the activity's root content view or any game-world view.
 *
 * Usage in Activity.onCreate():
 *   hotbarManager = new HotbarManager(this, findViewById(android.R.id.content));
 *
 * Usage in Activity.onResume():
 *   hotbarManager.refresh(findViewById(android.R.id.content));
 *
 * Usage when player taps world (colleague hooks this into their tap/touch handler):
 *   hotbarManager.onWorldTap(tapX, tapY, tappedEntity);   // entity may be null
 */
public class HotbarManager implements InventoryManager.OnInventoryChangedListener {

    // ── Fields ─────────────────────────────────────────────────────────────
    private final Activity   activity;
    private final SlotView[] slotViews    = new SlotView[4];
    private int              selectedSlot = -1;   // -1 = nothing selected

    private static final int[] SLOT_VIEW_IDS = {
            R.id.hotbarSlot0,
            R.id.hotbarSlot1,
            R.id.hotbarSlot2,
            R.id.hotbarSlot3
    };

    // ── Constructor ───────────────────────────────────────────────────────
    public HotbarManager(Activity activity, View rootView) {
        this.activity = activity;

        for (int i = 0; i < 4; i++) {
            View slotRoot = rootView.findViewById(SLOT_VIEW_IDS[i]);
            if (slotRoot != null) slotViews[i] = new SlotView(slotRoot);
        }
        refresh(rootView);
        attachClickListeners();

        // Register for automatic repaints whenever inventory changes.
        InventoryManager.getInstance().addOnInventoryChangedListener(this);
    }

    // ── InventoryManager.OnInventoryChangedListener ───────────────────────

    @Override
    public void onInventoryChanged() {
        // Must run on the UI thread — InventoryManager fires this from Volley
        // callbacks which already run on the main thread, so this is safe.
        activity.runOnUiThread(() -> refresh(activity.findViewById(android.R.id.content)));
    }

    /**
     * Call from Activity.onDestroy() to unregister and prevent memory leaks.
     *
     *   @Override
     *   protected void onDestroy() {
     *       super.onDestroy();
     *       hotbarManager.detach();
     *   }
     */
    public void detach() {
        InventoryManager.getInstance().removeOnInventoryChangedListener(this);
    }

    // ── Public API ─────────────────────────────────────────────────────────

    /**
     * Re-reads InventoryManager and repaints all 4 slots.
     * Call from Activity.onResume() so slots stay fresh after BackpackActivity.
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
    @SuppressLint("ClickableViewAccessibility")
    public void enableWorldTap(View worldView) {
        worldView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                // Don't fire if the tap was on the hotbar itself
                if (!isTapOnHotbar(event.getRawX(), event.getRawY())) {
                    onWorldTap(event.getX(), event.getY(), null);
                }
            }
            return false;
        });
    }

    private boolean isTapOnHotbar(float rawX, float rawY) {
        for (SlotView sv : slotViews) {
            if (sv == null) continue;
            View root = sv.getRoot();
            int[] loc = new int[2];
            root.getLocationOnScreen(loc);
            if (rawX >= loc[0] && rawX <= loc[0] + root.getWidth()
                    && rawY >= loc[1] && rawY <= loc[1] + root.getHeight()) {
                return true;
            }
        }
        return false;
    }
    /**
     * Call this from wherever the game detects a world tap.
     * If no slot is currently selected this is a no-op.
     *
     * @param worldX   X coordinate of the tap.
     * @param worldY   Y coordinate of the tap.
     * @param entity   The game object tapped, or null for empty ground.
     */
    public void onWorldTap(float worldX, float worldY, Object entity) {
        if (selectedSlot == -1) return;

        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot[] hotbar = inv.getHotbar();
        if (selectedSlot >= hotbar.length
                || hotbar[selectedSlot] == null
                || hotbar[selectedSlot].isEmpty()) {
            deselect();
            return;
        }

        Items.UseTarget target = new Items.UseTarget(worldX, worldY, entity);
        boolean slotNowEmpty   = inv.useFromHotbar(selectedSlot, activity, target);

        // Repaint the used slot
        if (slotViews[selectedSlot] != null) {
            slotViews[selectedSlot].bind(hotbar[selectedSlot]);
        }

        // Deselect if the slot is now empty
        if (slotNowEmpty) {
            deselect();
        }
    }

    /** Returns the Items in the currently selected hotbar slot, or null if none selected. */
    public Items getSelectedItem() {
        if (selectedSlot == -1) return null;
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return null;
        InventorySlot slot = inv.getHotbarSlot(selectedSlot);
        return (slot == null || slot.isEmpty()) ? null : slot.getItem();
    }

    public int getSelectedIndex() {
        return selectedSlot;
    }

    public InventorySlot getSelectedSlot() {
        if (selectedSlot == -1) return null;

        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return null;

        return inv.getHotbarSlot(selectedSlot);
    }


    // ── Private ────────────────────────────────────────────────────────────

    private void attachClickListeners() {
        for (int i = 0; i < 4; i++) {
            if (slotViews[i] == null) continue;
            final int idx = i;
            slotViews[i].getRoot().setOnClickListener(v -> onHotbarSlotTapped(idx));
        }
    }

    private void onHotbarSlotTapped(int slotIndex) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot[] hotbar = inv.getHotbar();
        boolean isEmpty = slotIndex >= hotbar.length
                || hotbar[slotIndex] == null
                || hotbar[slotIndex].isEmpty();

        if (isEmpty) {
            Toast.makeText(activity, "Empty slot", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedSlot == slotIndex) {
            // Tap the already-selected slot → deselect
            deselect();
        } else {
            // Select this slot (deselect any previous)
            if (selectedSlot != -1 && slotViews[selectedSlot] != null) {
                slotViews[selectedSlot].setSelected(false);
            }
            selectedSlot = slotIndex;
            slotViews[slotIndex].setSelected(true);
            Toast.makeText(activity,
                    hotbar[slotIndex].getItem().getName() + " selected",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void deselect() {
        if (selectedSlot != -1 && slotViews[selectedSlot] != null) {
            slotViews[selectedSlot].setSelected(false);
        }
        selectedSlot = -1;
    }
}