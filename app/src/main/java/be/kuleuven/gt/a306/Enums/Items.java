package be.kuleuven.gt.a306.Enums;

//consumable and tools are gonna be in Items, but currency
//will be a different enum

public enum Items {
    AXE("Axe", Currency.WOOD, 3, Currency.WOOD, 2, false),
    REINFORCED_AXE("Reinforced Axe", Currency.WOOD, 5, Currency.WOOD, 3, false),
    SWORD("Sword", Currency.FISH, 3, Currency.WOOD, 2, false),
    WAND("Wand", Currency.BERRY, 4, Currency.WOOD, 2, false),

    TIME_POTION("Time Potion", Currency.BERRY, 3, Currency.BERRY, 2, true),
    RESOURCE_POTION("x2 Resource Potion", Currency.FISH, 2, Currency.BERRY, 2, true),
    XP_POTION("x2 XP Potion", Currency.WOOD, 2, Currency.BERRY, 2, true),

    FLOWER_SEED("Flower Seed", Currency.BERRY, 2, Currency.FISH, 1, true),
    MAGIC_SEED("Magic Seed", Currency.FISH, 2, Currency.FISH, 1, true),
    TREE_SEED("Tree Seed", Currency.WOOD, 3, Currency.FISH, 2, true);

    private final String name;
    private final Currency buyCurrency;
    private final int buyPrice;
    private final Currency sellCurrency;
    private final int sellPrice;
    private final boolean consumable;

    Items(String name, Currency buyCurrency, int buyPrice,
          Currency sellCurrency, int sellPrice, boolean consumable) {
        this.name = name;
        this.buyCurrency = buyCurrency;
        this.buyPrice = buyPrice;
        this.sellCurrency = sellCurrency;
        this.sellPrice = sellPrice;
        this.consumable = consumable;
    }

    public String getName() {
        return name;
    }

    public Currency getBuyCurrency() {
        return buyCurrency;
    }

    public int getBuyPrice() {
        return buyPrice;
    }

    public Currency getSellCurrency() {
        return sellCurrency;
    }

    public int getSellPrice() {
        return sellPrice;
    }

    public boolean isConsumable() {
        return consumable;
    }

    public static Items fromName(String name) {
        for (Items item : values()) {
            if (item.name.equals(name)) return item;
        }
        return null;
    }
}
