package be.kuleuven.gt.a306.helperclass;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import be.kuleuven.gt.a306.R;

/**
 * SlotView — binds an InventorySlot to the child views of item_slot.xml.
 *
 * Usage:
 *   SlotView sv = new SlotView(findViewById(R.id.hotbarSlot0));
 *   sv.bind(slot);         // populate
 *   sv.setSelected(true);  // gold highlight
 *   sv.clear();            // empty look
 */
public class SlotView {

    private final View      root;
    private final ImageView icon;
    private final TextView  qty;
    private final View      overlay;

    public SlotView(View slotRoot) {
        this.root    = slotRoot;
        this.icon    = slotRoot.findViewById(R.id.itemIcon);
        this.qty     = slotRoot.findViewById(R.id.itemQuantity);
        this.overlay = slotRoot.findViewById(R.id.slotSelectedOverlay);
    }

    /** Populate slot. Pass null to clear. */
    public void bind(InventorySlot slot) {
        if (slot == null || slot.getItem() == null) {
            clear();
            return;
        }

        // Use the drawable resource ID directly from the Items enum —
        icon.setImageResource(slot.getItem().getDrawableRes());
        icon.setVisibility(View.VISIBLE);

        if (slot.getQuantity() > 1) {
            qty.setText(String.valueOf(slot.getQuantity()));
            qty.setVisibility(View.VISIBLE);
        } else {
            qty.setVisibility(View.GONE);}
    }

    /** Clear icon and badge (empty slot look). */
    public void clear() {
        icon.setVisibility(View.INVISIBLE);
        qty.setVisibility(View.GONE);
        setSelected(false);
    }

    /** Show/hide the gold selection border. */
    public void setSelected(boolean selected) {
        if (overlay != null)
            overlay.setVisibility(selected ? View.VISIBLE : View.GONE);
    }

    public View getRoot() { return root; }
}