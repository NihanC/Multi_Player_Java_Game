package be.kuleuven.gt.a306.Enums;

import be.kuleuven.gt.a306.R;

public enum Avatar {
    DEFAULT(0,  "Default",  0,  R.drawable.avatar_default),
    RED(1,      "Red",      1,  R.drawable.avatar_red),
    BALD(2,     "Bald",     2,  R.drawable.avatar_bald),
    CAPED(3,    "Caped",    3,  R.drawable.avatar_caped),
    WHITE(4,    "White",    4,  R.drawable.avatar_white),
    VIKING(5,   "Viking",   5,  R.drawable.avatar_viking);

    private final int avatarId;
    private final String name;
    private final int requiredLevel;
    private final int drawableRes;

    Avatar(int avatarId, String name, int requiredLevel, int drawableRes) {
        this.avatarId = avatarId;
        this.name = name;
        this.requiredLevel = requiredLevel;
        this.drawableRes = drawableRes;
    }

    public int getAvatarId()      { return avatarId; }
    public String getName()       { return name; }
    public int getRequiredLevel() { return requiredLevel; }
    public int getDrawableRes()   { return drawableRes; }
}