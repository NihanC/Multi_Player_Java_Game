package be.kuleuven.gt.a306.helperclass;

import be.kuleuven.gt.a306.Enums.Items;

public class InventorySlot {
    private Items item;
    private int quantity;

    public InventorySlot(Items item, int quantity) {
        this.item     = item;
        this.quantity = quantity;
    }

    public InventorySlot() {
        this.item     = null;
        this.quantity = 0;
    }

    public boolean isEmpty()          { return item == null || quantity <= 0; }
    public Items getItem()            { return item; }
    public int getQuantity()          { return quantity; }
    public void setItem(Items item)   { this.item = item; }
    public void setQuantity(int qty)  { this.quantity = qty; }

    public void clear() {
        this.item     = null;
        this.quantity = 0;
    }
}