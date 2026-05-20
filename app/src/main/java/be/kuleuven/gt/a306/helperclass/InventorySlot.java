package be.kuleuven.gt.a306.helperclass;

import be.kuleuven.gt.a306.Enums.Items;


public class InventorySlot {
    private Items item;
    private int quantity;

    public InventorySlot() {
        this.item = null;
        this.quantity = 0;
    }

    public InventorySlot(Items item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public Items getItem() {
        return item;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setItem(Items item) {
        this.item = item;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;

        if (this.quantity <= 0) {
            clear();
        }
    }

    public boolean isEmpty() {
        return item == null || quantity <= 0;
    }

    public void decreaseOne() {
        quantity--;

        if (quantity <= 0) {
            clear();
        }
    }

    public void clear() {
        item = null;
        quantity = 0;
    }
}