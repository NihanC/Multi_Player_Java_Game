package be.kuleuven.gt.a306.Enums;

//consumable and tools are gonna be in Items, but currency
//will be a different enum
public enum Items {
    AXE(1, "Axe", Currency.WOOD, 10,false),
    BETTER_AXE(2, "BetterAxe", Currency.BERRY,5, false),
    SPEED_POTION(3, "SpeedPotion", Currency.BERRY,10, true);
    private final int itemID;
    private final String name;
    private final Currency curr;
    private final int currAmount;
    private final boolean isConsumable;
    public int getResourceId()        { return itemID; }

    public String getName()           { return name; }
    public Currency getCostCurrency() { return curr; }
    public int getCostAmount()        { return currAmount; }
    public boolean isConsumable()     { return isConsumable; }

    Items(int itemID, String name, Currency curr, int currAmount, boolean isConsumable) {
        this.itemID = itemID;
        this.name = name;
        this.curr = curr;
        this.currAmount = currAmount;
        this.isConsumable = isConsumable;
    }
    // Helper: can the player afford this item?
    public boolean canAfford(int playerCurrencyAmount) {
        return playerCurrencyAmount >= this.currAmount;
    }

}
