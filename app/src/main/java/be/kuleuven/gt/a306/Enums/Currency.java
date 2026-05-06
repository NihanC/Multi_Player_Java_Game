package be.kuleuven.gt.a306.Enums;

public enum Currency {
    WOOD(1, "Wood"),
    BERRY(2, "Berry"),
    FISH(3, "Fish");
    private final int currencyId;
    private final String name;

    public int getCurrencyId() {
        return currencyId;
    }

    public String getName() {
        return name;
    }
    Currency(int currencyId, String name) {
        this.currencyId = currencyId;
        this.name = name;
    }
}
