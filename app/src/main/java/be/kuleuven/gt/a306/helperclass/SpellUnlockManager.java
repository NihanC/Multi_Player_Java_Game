package be.kuleuven.gt.a306.helperclass;


import android.content.Context;
import android.content.SharedPreferences;

import be.kuleuven.gt.a306.Enums.Items;

public class SpellUnlockManager {

    private static final String PREFS = "spell_unlocks";
    private static final String KEY_PREFIX = "unlocked_level_";

    public static Items[] getSpellsForLevel(int level) {
        switch (level) {
            case 1:
                return new Items[]{
                        Items.LUMOS,
                        Items.PROTECTUM,
                        Items.IGNIS,
                        Items.AQUARA,
                        Items.VENTIS
                };
            case 2:
                return new Items[]{
                        Items.LUMOS_PLUS,
                        Items.PROTECTUM_PLUS,
                        Items.IGNIS_PLUS,
                        Items.AQUARA_PLUS,
                        Items.VENTIS_PLUS
                };
            default:
                return new Items[]{
                        Items.LUMOS,
                        Items.PROTECTUM,
                        Items.IGNIS,
                        Items.AQUARA,
                        Items.VENTIS
                };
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

