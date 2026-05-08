package be.kuleuven.gt.a306;

import android.content.Context;
import android.content.Intent;

import be.kuleuven.gt.a306.Enums.MinigameType;

/**
 * Central entry point for launching any minigame from any screen.
 *
 * Usage:
 *   MinigameLauncher.launch(context, MinigameType.POTION_BREWING);
 *
 * Why a dedicated launcher rather than startActivity everywhere:
 *   - Single place to add pre-minigame logic (item selection screen,
 *     difficulty picker, loading the user's active boosts, etc.)
 *   - Keeps VillageActivity and other callers ignorant of concrete
 *     Activity classes — they only know the enum.
 *   - Makes it trivial to A/B test pre-game flows or add telemetry.
 */
public final class MinigameLauncher {

    public static final String EXTRA_MINIGAME_TYPE = "extra_minigame_type";
    public static final String EXTRA_DIFFICULTY = "extra_difficulty";

    private MinigameLauncher() {
        // Utility class — no instances
    }

    /** Launch a minigame with default difficulty. */
    public static void launch(Context context, MinigameType type) {
        launch(context, type, Difficulty.NORMAL);
    }

    /** Launch a minigame at a specific difficulty. */
    public static void launch(Context context, MinigameType type, Difficulty difficulty) {
        Intent intent = new Intent(context, type.getActivityClass());
        intent.putExtra(EXTRA_MINIGAME_TYPE, type.name());
        intent.putExtra(EXTRA_DIFFICULTY, difficulty.name());
        context.startActivity(intent);
    }

    /**
     * Convenience for reading the minigame type back out inside an Activity's onCreate.
     * Returns null if the intent didn't carry a minigame type (shouldn't happen for
     * minigame activities, but handle gracefully).
     */
    public static MinigameType getTypeFromIntent(Intent intent) {
        if (intent == null) return null;
        String name = intent.getStringExtra(EXTRA_MINIGAME_TYPE);
        if (name == null) return null;
        try {
            return MinigameType.valueOf(name);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** Convenience for reading difficulty; defaults to NORMAL if missing. */
    public static Difficulty getDifficultyFromIntent(Intent intent) {
        if (intent == null) return Difficulty.NORMAL;
        String name = intent.getStringExtra(EXTRA_DIFFICULTY);
        if (name == null) return Difficulty.NORMAL;
        try {
            return Difficulty.valueOf(name);
        } catch (IllegalArgumentException e) {
            return Difficulty.NORMAL;
        }
    }

    /** Difficulty tiers — maps naturally to score multipliers and unlock gating. */
    public enum Difficulty {
        EASY,
        NORMAL,
        HARD
    }
}
