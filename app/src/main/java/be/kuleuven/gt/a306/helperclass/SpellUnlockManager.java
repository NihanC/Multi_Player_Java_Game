package be.kuleuven.gt.a306.helperclass;


import android.content.Context;
import android.content.SharedPreferences;

import be.kuleuven.gt.a306.Enums.Items;

public class SpellUnlockManager {

    private static final String PREFS = "spell_unlocks";
    private static final String KEY_PREFIX = "unlocked_level_";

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
        return prefs.getInt(KEY_PREFIX + level, 0);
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

    public static Items unlockNextSpell(Context context, int level) {
        Items[] spells = getSpellsForLevel(level);
        int unlockedCount = getUnlockedCount(context, level);

        if (unlockedCount >= spells.length) {
            return null;
        }

        Items unlockedSpell = spells[unlockedCount];

        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putInt(KEY_PREFIX + level, unlockedCount + 1)
                .apply();

        return unlockedSpell;
    }
}

