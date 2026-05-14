package be.kuleuven.gt.a306.Enums;

//consumable and tools are gonna be in Items, but currency
//will be a different enum

import be.kuleuven.gt.a306.R;
public enum Items {
    AXE("Axe", Currency.WOOD, 3, Currency.WOOD, 2, false, R.drawable.axefinal),
    REINFORCED_AXE("Reinforced Axe", Currency.WOOD, 5, Currency.WOOD, 3, false, R.drawable.betteraxe),
    SWORD("Sword", Currency.FISH, 3, Currency.WOOD, 2, false, R.drawable.sword),
    WAND("Wand", Currency.BERRY, 4, Currency.WOOD, 2, false, R.drawable.wand),

    TIME_POTION("Time Potion", Currency.BERRY, 3, Currency.BERRY, 2, true, R.drawable.ic_potion),
    RESOURCE_POTION("x2 Resource Potion", Currency.FISH, 2, Currency.BERRY, 2, true, R.drawable.potion_resources),
    XP_POTION("x2 XP Potion", Currency.WOOD, 2, Currency.BERRY, 2, true, R.drawable.potion_xp),

    FLOWER_SEED("Flower Seed", Currency.BERRY, 2, Currency.FISH, 1, true, R.drawable.ic_settings),
    MAGIC_SEED("Magic Seed", Currency.FISH, 2, Currency.FISH, 1, true, R.drawable.ic_settings),
    TREE_SEED("Tree Seed", Currency.WOOD, 3, Currency.FISH, 2, true, R.drawable.ic_settings);

    private final String name;
    private final Currency buyCurrency;
    private final int buyPrice;
    private final Currency sellCurrency;
    private final int sellPrice;
    private final boolean consumable;
    private final int drawableRes;

    Items(String name, Currency buyCurrency, int buyPrice,
          Currency sellCurrency, int sellPrice, boolean consumable, int drawableRes) {
        this.name = name;
        this.buyCurrency = buyCurrency;
        this.buyPrice = buyPrice;
        this.sellCurrency = sellCurrency;
        this.sellPrice = sellPrice;
        this.consumable = consumable;
        this.drawableRes = drawableRes;
    }

    public int getDrawableRes() {
        return drawableRes;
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
