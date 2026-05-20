package be.kuleuven.gt.a306.House;

import android.animation.ObjectAnimator;
import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import be.kuleuven.gt.a306.R;
import be.kuleuven.gt.a306.helperclass.InventoryManager;
import be.kuleuven.gt.a306.helperclass.InventorySlot;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;
import be.kuleuven.gt.a306.helperclass.SlotView;
import be.kuleuven.gt.a306.Enums.Items;

public class BackpackActivity extends AppCompatActivity {

    private final SlotView[] hotbarViews   = new SlotView[4];
    private final SlotView[] backpackViews = new SlotView[15];

    private static final int NONE = -1;

    /**
     * Which panel the FIRST tap came from.
     * true  = hotbar slot was tapped first  → transfer will go hotbar → backpack
     * false = backpack slot was tapped first → transfer will go backpack → hotbar
     */
    private boolean pendingIsHotbar  = false;
    private int     pendingSlotIndex = NONE;

    private static final int[] HOTBAR_IDS = {
            R.id.hSlot0, R.id.hSlot1, R.id.hSlot2, R.id.hSlot3
    };
    private static final int[] BACKPACK_IDS = {
            R.id.bSlot0, R.id.bSlot1, R.id.bSlot2, R.id.bSlot3, R.id.bSlot4,
            R.id.bSlot5, R.id.bSlot6, R.id.bSlot7, R.id.bSlot8, R.id.bSlot9,
            R.id.bSlot10, R.id.bSlot11, R.id.bSlot12, R.id.bSlot13, R.id.bSlot14
    };

    private TextView     swapHint;
    private LinearLayout cancelBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_backpack);

        swapHint  = findViewById(R.id.swapHint);
        cancelBar = findViewById(R.id.cancelBar);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.cancelSwapButton).setOnClickListener(v -> clearPending());

        for (int i = 0; i < 4;  i++) hotbarViews[i]  = new SlotView(findViewById(HOTBAR_IDS[i]));
        for (int i = 0; i < 15; i++) backpackViews[i] = new SlotView(findViewById(BACKPACK_IDS[i]));

        // Guarantee the DB connection is alive regardless of how we got here
        InventoryManager.getInstance().ensureDb(this);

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
        for (int i = 0; i < 15; i++) backpackViews[i].bind(safeGet(backpack, i));
    }

    // ── Click wiring ───────────────────────────────────────────────────────

    private void attachAllClicks() {
        for (int i = 0; i < 4; i++) {
            final int idx = i;

            hotbarViews[i].getRoot().setOnClickListener(v -> onHotbarTap(idx));

            hotbarViews[i].getRoot().setOnLongClickListener(v -> {
                onHotbarLongTap(idx);
                return true;
            });
        }

        for (int i = 0; i < 15; i++) {
            final int idx = i;

            backpackViews[i].getRoot().setOnClickListener(v -> onBackpackTap(idx));

            backpackViews[i].getRoot().setOnLongClickListener(v -> {
                onBackpackLongTap(idx);
                return true;
            });
        }
    }





    // ── Tap handlers ───────────────────────────────────────────────────────

    private void onHotbarTap(int idx) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot hotbarSlot = inv.getHotbarSlot(idx);

        if (hotbarSlot == null || hotbarSlot.isEmpty()) {
            Toast.makeText(this, "Empty slot", Toast.LENGTH_SHORT).show();
            return;
        }

        hotbarSlot.clear();
        renderAll();
    }

    private void onHotbarLongTap(int hotbarIndex) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot slot = inv.getHotbarSlot(hotbarIndex);

        if (slot == null || slot.isEmpty()) {
            Toast.makeText(this, "Empty slot", Toast.LENGTH_SHORT).show();
            return;
        }

        hotbarViews[hotbarIndex].setSelected(true);
        pulse(hotbarViews[hotbarIndex].getRoot());
        showHint("Choose quantity to unequip");

        showQuantityDialog(true, hotbarIndex, 0);
    }

    private void onBackpackTap(int backpackIndex) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot backpackSlot = inv.getBackpackSlot(backpackIndex);

        if (backpackSlot == null || backpackSlot.isEmpty()) return;

        if (isItemAlreadyInHotbar(backpackSlot.getItem())) {
            Toast.makeText(this, "Item already in hotbar", Toast.LENGTH_SHORT).show();
            return;
        }

        int emptyHotbarIndex = findEmptyHotbarSlot();

        if (emptyHotbarIndex == -1) {
            Toast.makeText(this, "Hotbar is full", Toast.LENGTH_SHORT).show();
            return;
        }

        inv.moveFromBackpackToHotbar(
                backpackIndex,
                emptyHotbarIndex,
                backpackSlot.getQuantity()
        );

        renderAll();
    }

    private void onBackpackLongTap(int backpackIndex) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot slot = inv.getBackpackSlot(backpackIndex);

        if (slot == null || slot.isEmpty()) return;

        int emptyHotbarIndex = findEmptyHotbarSlot();

        if (emptyHotbarIndex == -1) {
            Toast.makeText(this, "Hotbar is full", Toast.LENGTH_SHORT).show();
            return;
        }

        backpackViews[backpackIndex].setSelected(true);
        pulse(backpackViews[backpackIndex].getRoot());
        showHint("Choose quantity to equip");

        showQuantityDialog(false, backpackIndex, emptyHotbarIndex);
    }

    private boolean isItemAlreadyInHotbar(Items item) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null || item == null) return false;

        for (InventorySlot slot : inv.getHotbar()) {
            if (slot != null && !slot.isEmpty() && slot.getItem() == item) {
                return true;
            }
        }

        return false;
    }

    private int findEmptyHotbarSlot() {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return -1;

        for (int i = 0; i < inv.getHotbar().length; i++) {
            InventorySlot slot = inv.getHotbarSlot(i);

            if (slot == null || slot.isEmpty()) {
                return i;
            }
        }

        return -1;
    }

    // ── Quantity dialog ────────────────────────────────────────────────────

    /**
     * Asks the player how many items to transfer, then calls executeTransfer.
     *
     * @param sourceIsHotbar true  → source slot is hotbar[sourceIdx], dest is backpack[destIdx]
     *                       false → source slot is backpack[sourceIdx], dest is hotbar[destIdx]
     * @param sourceIdx      Index within the source panel.
     * @param destIdx        Index within the destination panel.
     */
    private void showQuantityDialog(boolean sourceIsHotbar, int sourceIdx, int destIdx) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot sourceSlot = sourceIsHotbar
                ? safeGet(inv.getHotbar(),   sourceIdx)
                : safeGet(inv.getBackpack(), sourceIdx);

        if (sourceSlot == null || sourceSlot.isEmpty()) {
            Toast.makeText(this, "Nothing to transfer", Toast.LENGTH_SHORT).show();
            return;
        }

        int    available = sourceSlot.getQuantity();
        String itemName  = sourceSlot.getItem().getName();
        String direction = sourceIsHotbar ? "hotbar → backpack" : "backpack → hotbar";

        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("1 – " + available);
        input.setFilters(new InputFilter[]{ new InputFilter.LengthFilter(6) });

        new AlertDialog.Builder(this)
                .setTitle("Transfer " + itemName)
                .setMessage("How many to move? (" + direction + ")\nYou have: " + available)
                .setView(input)
                .setPositiveButton("TRANSFER", (dialog, which) -> {
                    String raw = input.getText().toString().trim();

                    int requested;

                    if (raw.isEmpty()) {
                        requested = available;
                    } else {
                        try {
                            requested = Integer.parseInt(raw);
                        } catch (NumberFormatException e) {
                            requested = available;
                        }
                    }

                    // Clamp: <0 → 0,  >available → available
                    int quantity = Math.max(0, Math.min(requested, available));

                    if (quantity == 0) {
                        Toast.makeText(this, "Transfer cancelled (0 items)", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    executeTransfer(sourceIsHotbar, sourceIdx, destIdx, quantity);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ── Core transfer ──────────────────────────────────────────────────────

    private void executeTransfer(boolean sourceIsHotbar, int sourceIdx, int destIdx, int quantity) {
        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        InventorySlot sourceSlot = sourceIsHotbar
                ? safeGet(inv.getHotbar(),   sourceIdx)
                : safeGet(inv.getBackpack(), sourceIdx);
        InventorySlot destSlot = sourceIsHotbar
                ? safeGet(inv.getBackpack(), destIdx)
                : safeGet(inv.getHotbar(),   destIdx);

        if (sourceSlot == null || sourceSlot.isEmpty()) {
            Toast.makeText(this, "Nothing to transfer", Toast.LENGTH_SHORT).show();
            return;
        }

        // Snapshot name BEFORE the move mutates the slot object
        String transferredName = sourceSlot.getItem().getName();

        // Warn if a different item will be swapped back in the other direction
        if (destSlot != null && !destSlot.isEmpty()
                && destSlot.getItem() != sourceSlot.getItem()) {
            Toast.makeText(this,
                    destSlot.getItem().getName() + " swapped to other panel",
                    Toast.LENGTH_SHORT).show();
        }

        if (sourceIsHotbar) {
            inv.getHotbarSlot(sourceIdx).clear();
        } else {
            inv.moveFromBackpackToHotbar(sourceIdx, destIdx, quantity);
        }

        renderAll();
        Toast.makeText(this,
                "Transferred " + quantity + "× " + transferredName,
                Toast.LENGTH_SHORT).show();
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