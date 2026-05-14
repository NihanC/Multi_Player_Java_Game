package be.kuleuven.gt.a306.Enums;

public enum Level {
    LEVEL_1(1,   0),
    LEVEL_2(2,   100),
    LEVEL_3(3,   200),
    LEVEL_4(4,   300),
    LEVEL_5(5,   400);

    private final int levelNumber;
    private final int xpRequired;  // XP needed to REACH this level

    Level(int levelNumber, int xpRequired) {
        this.levelNumber = levelNumber;
        this.xpRequired = xpRequired;
    }

    public int getLevelNumber() { return levelNumber; }
    public int getXpRequired()  { return xpRequired; }

    // Get the correct level for a given XP amount
    public static Level fromXp(int xp) {
        Level[] all = values();
        for (int i = all.length - 1; i >= 0; i--) {
            if (xp >= all[i].xpRequired) return all[i];
        }
        return LEVEL_1;
    }
}