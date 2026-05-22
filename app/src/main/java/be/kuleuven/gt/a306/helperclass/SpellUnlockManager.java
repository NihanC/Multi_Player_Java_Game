package be.kuleuven.gt.a306.helperclass;


import android.content.Context;
import android.content.SharedPreferences;

import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.PlayerState;

public class SpellUnlockManager {

    private static final String PREFS = "spell_unlocks";
    //private static final String KEY_PREFIX = "unlocked_level_";

    private static String key(int playerId, int level) {
        return "unlocked_player_" + playerId + "_level_" + level;
    }

    public static Items[] getSpellsForLevel(int level) {
        switch (level) {
            case 4:
                return new Items[]{
                        Items.LUMINA,
                        Items.PETRUS,
                        Items.AQUARA,
                        Items.VENTUS,
                        Items.IGNIS
                };

            case 5:
                return new Items[]{
                        Items.LUMINA_PLUS,
                        Items.PETRUS_PLUS,
                        Items.AQUARA_PLUS,
                        Items.VENTUS_PLUS,
                        Items.IGNIS_PLUS
                };

            default:
                return new Items[]{};
        }
    }

    public static int getUnlockedCount(Context context, int level) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        int playerId = PlayerState.getInstance().getPlayerId();

        return prefs.getInt(key(playerId, level), 0);
    }

    public static boolean isUnlocked(Context context, int level, Items spell) {
        Items[] spells = getSpellsForLevel(level);
        int unlockedCount = getUnlockedCount(context, level);

        for (int i = 0; i < spells.length; i++) {
            if (spells[i] == spell) {
                return i < unlockedCount;
            }
        }

        return false;
    }

    public static void unlockNextSpell(Context context, int level) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        int playerId = PlayerState.getInstance().getPlayerId();

        int current = prefs.getInt(key(playerId, level), 0);

        int max = getSpellsForLevel(level).length;

        if (current < max) {
            prefs.edit()
                    .putInt(key(playerId, level), current + 1)
                    .apply();
        }
    }
}

