package be.kuleuven.gt.a306.Enums;

import be.kuleuven.gt.a306.R;

public enum Ingredient {
    FLOWERS    ("Flower",    R.drawable.flowers),
    MUSHROOMS("Mushrooms",   R.drawable.mushrooms),
    HAZELNUT  ("Hazelnut",   R.drawable.hazelnut),
    MANDRAKE ("Mandrake Root", R.drawable.mandrake),
    FEATHER ("Raven Feather", R.drawable.feather),
    CRYSTAL ("Quartz", R.drawable.crystal),
    HORN("Unicorn horn", R.drawable.horn),
    ROSEMARY("Rosemary", R.drawable.rosemary);

    private final String displayName;
    private final int drawableResId;

    Ingredient(String displayName, int drawableResId) {
        this.displayName = displayName;
        this.drawableResId = drawableResId;
    }

    public String getDisplayName() { return displayName; }
    public int getDrawableResId() { return drawableResId; }
}
