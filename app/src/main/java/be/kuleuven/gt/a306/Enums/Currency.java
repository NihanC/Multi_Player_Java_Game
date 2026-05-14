package be.kuleuven.gt.a306.Enums;

import be.kuleuven.gt.a306.R;

public enum Currency {
    WOOD(1, "Wood", R.drawable.ic_wood),
    BERRY(2, "Berry", R.drawable.ic_berries),
    FISH(3, "Fish", R.drawable.ic_fish1);
    private final int currencyId;
    private final String name;
    private final int drawableRes;
    public int getCurrencyId() {
        return currencyId;
    }

    public String getName() {
        return name;
    }
    public int getDrawableRes()       { return drawableRes; }
    Currency(int currencyId, String name, int drawableRes) {
        this.currencyId = currencyId;
        this.name = name;
        this.drawableRes = drawableRes;
    }
}
