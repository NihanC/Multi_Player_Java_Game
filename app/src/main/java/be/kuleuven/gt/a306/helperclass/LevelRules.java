package be.kuleuven.gt.a306.helperclass;


import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.Enums.MinigameType;
import be.kuleuven.gt.a306.PlayerState;

public class LevelRules {

    public static int level() {
        return PlayerState.getInstance().getLevel();
    }

    public static boolean isMinigameUnlocked(MinigameType type) {
        int level = level();

        switch (type) {
            case FOREST:
            case FRIENDS:
                return level >= 1;

            case FISHING:
                return level >= 2;

            case POTION_BREWING:
                return level >= 3;

            case SPELL_ACADEMY:
                return level >= 4;

            case MONSTER:
                return level >= 5;

            default:
                return false;
        }
    }

    public static boolean canBuyItem(Items item) {
        int level = level();

        if (item.isTool()) return level >= 1;
        if (item.isPotion()) return level >= 2;
        if (item.isSpell()) return level >= 4;

        return false;
    }
}
