package be.kuleuven.gt.a306.House;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import be.kuleuven.gt.a306.R;
import be.kuleuven.gt.a306.helperclass.InventoryManager;
import be.kuleuven.gt.a306.helperclass.InventorySlot;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;
import be.kuleuven.gt.a306.helperclass.SlotView;

/**
 * BackpackActivity
 * ─────────────────
 * Only reachable from HouseActivity — never from the hotbar.
 *
 * Shows the player's 4-slot hotbar and 10-slot backpack side-by-side
 * and lets them swap items between the two.
 *
 * Swap flow:
 *   1. Tap a slot in *either* panel  → it glows gold (pending source)
 *   2. Tap a slot in the *other* panel → swap executes
 *      OR tap the same slot again    → deselect
 *
 * Persistence:
 *   Uses InventoryManager.syncSlotToDB() for both affected slots,
 *   which internally calls updatePlayerSlot() or deletePlayerSlot()
 *   depending on whether the slot is now empty.
 */
public class BackpackActivity extends AppCompatActivity {

    // ── View arrays ────────────────────────────────────────────────────────
    private final SlotView[] hotbarViews   = new SlotView[4];
    private final SlotView[] backpackViews = new SlotView[10];

    // ── Pending-selection state ────────────────────────────────────────────
    private static final int NONE = -1;

    /** Which panel the user tapped first: true = hotbar, false = backpack. */
    private boolean pendingIsHotbar    = false;
    private int     pendingSlotIndex   = NONE;   // index within its panel

    // ── Layout IDs ────────────────────────────────────────────────────────
    private static final int[] HOTBAR_IDS = {
            R.id.hSlot0, R.id.hSlot1, R.id.hSlot2, R.id.hSlot3
    };
    private static final int[] BACKPACK_IDS = {
            R.id.bSlot0, R.id.bSlot1, R.id.bSlot2, R.id.bSlot3, R.id.bSlot4,
            R.id.bSlot5, R.id.bSlot6, R.id.bSlot7, R.id.bSlot8, R.id.bSlot9
    };

    // ── Other views ────────────────────────────────────────────────────────
    private TextView     swapHint;
    private LinearLayout cancelBar;

    // ── Lifecycle ──────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backpack);

        swapHint  = findViewById(R.id.swapHint);
        cancelBar = findViewById(R.id.cancelBar);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.cancelSwapButton).setOnClickListener(v -> clearPending());

        // Build SlotView wrappers
        for (int i = 0; i < 4;  i++) hotbarViews[i]   = new SlotView(findViewById(HOTBAR_IDS[i]));
        for (int i = 0; i < 10; i++) backpackViews[i]  = new SlotView(findViewById(BACKPACK_IDS[i]));

        // Inventory is already loaded by InventoryManager; just render it.
        renderAll();
        attachAllClicks();
    }

    // ── Render ─────────────────────────────────────────────────────────────
    private void renderAll() {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot[] hotbar   = inv.getHotbar();
        InventorySlot[] backpack = inv.getBackpack();

        for (int i = 0; i < 4;  i++) hotbarViews[i].bind(safeGet(hotbar,   i));
        for (int i = 0; i < 10; i++) backpackViews[i].bind(safeGet(backpack, i));
    }

    // ── Click wiring ───────────────────────────────────────────────────────
    private void attachAllClicks() {
        for (int i = 0; i < 4;  i++) { final int idx = i; hotbarViews[i].getRoot().setOnClickListener(v   -> onHotbarTap(idx));   }
        for (int i = 0; i < 10; i++) { final int idx = i; backpackViews[i].getRoot().setOnClickListener(v -> onBackpackTap(idx)); }
    }

    // ── Tap handlers ───────────────────────────────────────────────────────

    private void onHotbarTap(int idx) {
        if (pendingSlotIndex == NONE) {
            // First tap — select this hotbar slot
            setPending(true, idx);
            hotbarViews[idx].setSelected(true);
            pulse(hotbarViews[idx].getRoot());
            showHint("Now tap a backpack slot to swap");
        } else if (pendingIsHotbar && pendingSlotIndex == idx) {
            // Tap same slot → deselect
            clearPending();
        } else if (!pendingIsHotbar) {
            // Backpack slot was pending → complete swap: backpack[pendingSlotIndex] ↔ hotbar[idx]
            executeSwap(idx, pendingSlotIndex);
        } else {
            // Another hotbar slot tapped → move selection
            hotbarViews[pendingSlotIndex].setSelected(false);
            setPending(true, idx);
            hotbarViews[idx].setSelected(true);
            pulse(hotbarViews[idx].getRoot());
            showHint("Now tap a backpack slot to swap");
        }
    }

    private void onBackpackTap(int idx) {
        if (pendingSlotIndex == NONE) {
            // First tap — select this backpack slot
            setPending(false, idx);
            backpackViews[idx].setSelected(true);
            pulse(backpackViews[idx].getRoot());
            showHint("Now tap a hotbar slot to swap");
        } else if (!pendingIsHotbar && pendingSlotIndex == idx) {
            // Tap same slot → deselect
            clearPending();
        } else if (pendingIsHotbar) {
            // Hotbar slot was pending → complete swap: hotbar[pendingSlotIndex] ↔ backpack[idx]
            executeSwap(pendingSlotIndex, idx);
        } else {
            // Another backpack slot tapped → move selection
            backpackViews[pendingSlotIndex].setSelected(false);
            setPending(false, idx);
            backpackViews[idx].setSelected(true);
            pulse(backpackViews[idx].getRoot());
            showHint("Now tap a hotbar slot to swap");
        }
    }

    // ── Core swap ──────────────────────────────────────────────────────────

    /**
     * Swaps hotbar[hotbarIdx] ↔ backpack[backpackIdx].
     * Updates in-memory inventory, re-renders, then syncs both slots to DB.
     */
    private void executeSwap(int hotbarIdx, int backpackIdx) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot[] hotbar   = inv.getHotbar();
        InventorySlot[] backpack = inv.getBackpack();

        InventorySlot hotbarSlot   = safeGet(hotbar,   hotbarIdx);
        InventorySlot backpackSlot = safeGet(backpack, backpackIdx);

        if (hotbarSlot == null && backpackSlot == null) {
            Toast.makeText(this, "Both slots are empty", Toast.LENGTH_SHORT).show();
            clearPending();
            return;
        }

        // In-memory swap
        if (hotbarIdx   < hotbar.length)   hotbar[hotbarIdx]     = backpackSlot;
        if (backpackIdx < backpack.length) backpack[backpackIdx] = hotbarSlot;

        // Refresh UI immediately for snappy feedback
        clearPending();
        renderAll();

        // Persist both affected slots via InventoryManager
        // syncSlotToDB calls updatePlayerSlot or deletePlayerSlot as needed
        InventoryManager.getInstance().syncSlotToDB(hotbarIdx,   true);   // hotbar slot
        InventoryManager.getInstance().syncSlotToDB(backpackIdx, false);  // backpack slot

        Toast.makeText(this, "Swapped!", Toast.LENGTH_SHORT).show();
    }

    // ── Selection state helpers ────────────────────────────────────────────

    private void setPending(boolean isHotbar, int idx) {
        pendingIsHotbar  = isHotbar;
        pendingSlotIndex = idx;
    }

    private void clearPending() {
        if (pendingSlotIndex != NONE) {
            if (pendingIsHotbar) hotbarViews[pendingSlotIndex].setSelected(false);
            else                 backpackViews[pendingSlotIndex].setSelected(false);
        }
        pendingSlotIndex = NONE;
        hideHint();
    }

    private void showHint(String msg) {
        swapHint.setText(msg);
        swapHint.setVisibility(View.VISIBLE);
        cancelBar.setVisibility(View.VISIBLE);
    }

    private void hideHint() {
        swapHint.setVisibility(View.GONE);
        cancelBar.setVisibility(View.GONE);
    }

    // ── Micro-animation ────────────────────────────────────────────────────
    private void pulse(View v) {
        ObjectAnimator sx = ObjectAnimator.ofFloat(v, "scaleX", 1f, 1.15f, 1f);
        ObjectAnimator sy = ObjectAnimator.ofFloat(v, "scaleY", 1f, 1.15f, 1f);
        sx.setDuration(180); sy.setDuration(180);
        sx.start();          sy.start();
    }

    // ── Null-safe array access ─────────────────────────────────────────────
    private static InventorySlot safeGet(InventorySlot[] arr, int idx) {
        return (arr != null && idx < arr.length) ? arr[idx] : null;
    }
}