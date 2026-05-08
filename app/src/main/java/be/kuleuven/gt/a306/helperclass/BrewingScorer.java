package be.kuleuven.gt.a306.helperclass;

import java.util.Map;

import be.kuleuven.gt.a306.Enums.Ingredient;

/**
 * The score rewards getting the right ingredients in the right quantities.
 * Wrong quantities or extra ingredients cost points.
 */
public class BrewingScorer {

    private static final int POINTS_PER_CORRECT_INGREDIENT = 100;
    private static final int PENALTY_PER_WRONG_INGREDIENT = 50;

    public BrewingResult score(Recipe target, Map<Ingredient, Integer> playerInput) {
        int correctCount = 0;
        int wrongCount = 0;

        // For each ingredient in the target, check how close the player got
        for (Map.Entry<Ingredient, Integer> entry : target.getIngredients().entrySet()) {
            Ingredient ingredient = entry.getKey();
            int needed = entry.getValue();
            int submitted = playerInput.getOrDefault(ingredient, 0);
            correctCount += Math.min(needed, submitted);
            // If they added too many, the excess counts as wrong
            if (submitted > needed) wrongCount += submitted - needed;
            // If they added too few, the missing count as wrong
            if (submitted < needed) wrongCount += needed - submitted;
        }

        // Catch ingredients the player added that aren't in the recipe at all
        for (Map.Entry<Ingredient, Integer> entry : playerInput.entrySet()) {
            if (!target.getIngredients().containsKey(entry.getKey())) {
                wrongCount += entry.getValue();
            }
        }

        int score = Math.max(0,
                correctCount * POINTS_PER_CORRECT_INGREDIENT
                        - wrongCount * PENALTY_PER_WRONG_INGREDIENT);

        boolean perfect = (wrongCount == 0)
                && correctCount == target.totalItemCount();

        return new BrewingResult(score, correctCount, wrongCount, perfect);
    }

    public static class BrewingResult {
        public final int score;
        public final int correctCount;
        public final int wrongCount;
        public final boolean perfect;

        BrewingResult(int score, int correctCount, int wrongCount, boolean perfect) {
            this.score = score;
            this.correctCount = correctCount;
            this.wrongCount = wrongCount;
            this.perfect = perfect;
        }
    }
}
