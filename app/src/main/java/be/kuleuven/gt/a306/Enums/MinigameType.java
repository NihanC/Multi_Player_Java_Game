package be.kuleuven.gt.a306.Enums;

import be.kuleuven.gt.a306.FishingMinigame;
import be.kuleuven.gt.a306.ForestMinigame;
import be.kuleuven.gt.a306.FriendsActivity;
import be.kuleuven.gt.a306.MonsterMinigame;
import be.kuleuven.gt.a306.PotionBrewingActivity;
import be.kuleuven.gt.a306.SpellMinigameActivity;
import be.kuleuven.gt.a306.login.LoginPage;

public enum MinigameType {
    example(0, "example", LoginPage.class),
    POTION_BREWING(1, "Potion Brewing", PotionBrewingActivity.class),
    FOREST(2, "Forest", ForestMinigame.class),
    FISHING(3, "Fishing", FishingMinigame.class),
    FRIENDS(4,"Friends",FriendsActivity.class),
    SPELL_ACADEMY(5, "Spell Academy", SpellMinigameActivity.class),
    MONSTER(6, "Monster", MonsterMinigame.class);

//    BANK(3, "Royal Bank", BankActivity.class),
//    ENCHANTED_GARDEN(4, "Enchanted Garden", EnchantedGardenActivity.class),
//    TROLL_RIDDLE(5, "Troll's Riddle", TrollRiddleActivity.class),
//    MEMORY_BALL(6, "Princess's Memory Ball", MemoryBallActivity.class),
//    TEA_PARTY(7, "Tea Party Seating", TeaPartyActivity.class),
//    MAGIC_MIRROR(8, "Magic Mirror", MagicMirrorActivity.class);
    private final int minigameId;
    private final String displayName;
    private final Class<?> activityClass;

    MinigameType(int minigameId, String displayName, Class<?> activityClass) {
        this.minigameId = minigameId;
        this.displayName = displayName;
        this.activityClass = activityClass;
    }

    public int getMinigameId() {
        return minigameId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Class<?> getActivityClass() {
        return activityClass;
    }

    /** Look up a MinigameType by its stable database ID. */
    public static MinigameType fromId(int id) {
        for (MinigameType type : values()) {
            if (type.minigameId == id) return type;
        }
        throw new IllegalArgumentException("No MinigameType with id " + id);
    }
}
