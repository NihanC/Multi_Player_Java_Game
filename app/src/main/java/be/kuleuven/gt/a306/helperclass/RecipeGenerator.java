package be.kuleuven.gt.a306.helperclass;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import be.kuleuven.gt.a306.Enums.Ingredient;

/**
 * Each recipe has between 3 and 7 ingredient items total, depending on
 * difficulty. Ingredients are picked uniformly at random from all
 * Ingredient values; duplicates roll their quantity up rather than
 * appearing twice.
 */
public class RecipeGenerator {

    private final Random random = new Random();

    public Recipe generate(int totalIngredientCount) {
        if (totalIngredientCount < 1) {
            throw new IllegalArgumentException("Recipe must have at least 1 ingredient");
        }

        Map<Ingredient, Integer> recipe = new HashMap<>();
        Ingredient[] all = Ingredient.values();

        for (int i = 0; i < totalIngredientCount; i++) {
            Ingredient pick = all[random.nextInt(all.length)];
            recipe.merge(pick, 1, Integer::sum);
        }

        return new Recipe(recipe);
    }
}