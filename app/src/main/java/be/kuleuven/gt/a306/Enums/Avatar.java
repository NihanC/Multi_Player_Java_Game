package be.kuleuven.gt.a306.Enums;

import be.kuleuven.gt.a306.R;

public enum Avatar {
    DEFAULT(0,  "DEFAULT",  0,  R.drawable.avatar_default),
    RED(1,      "RED",      1,  R.drawable.avatar_red),
    BALD(2,     "BALD",     2,  R.drawable.avatar_bald),
    CAPED(3,    "CAPED",    3,  R.drawable.avatar_caped),
    WHITE(4,    "WHITE",    4,  R.drawable.avatar_white),
    VIKING(5,   "VIKING",   5,  R.drawable.avatar_viking);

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
    public static Avatar fromName(String name) {
        for (Avatar avatar : values()) {
            if (avatar.getName().equalsIgnoreCase(name)) {
                return avatar;
            }
        }
        return DEFAULT;
    }
}