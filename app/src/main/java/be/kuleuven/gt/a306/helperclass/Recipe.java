package be.kuleuven.gt.a306.helperclass;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import be.kuleuven.gt.a306.Enums.Ingredient;

/**
 * A potion recipe — what ingredients are needed and in what quantities.
 * Immutable once created.
 */
public class Recipe {

    private final Map<Ingredient, Integer> ingredients;

    public Recipe(Map<Ingredient, Integer> ingredients) {
        this.ingredients = new HashMap<>(ingredients);
    }

    /** Unmodifiable view of the recipe's ingredient → quantity map. */
    public Map<Ingredient, Integer> getIngredients() {
        return Collections.unmodifiableMap(ingredients);
    }

    /** Total number of ingredient items in the recipe (sum of all quantities). */
    public int totalItemCount() {
        return ingredients.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** How many of a specific ingredient this recipe needs (0 if not in the recipe). */
    public int quantityOf(Ingredient ingredient) {
        return ingredients.getOrDefault(ingredient, 0);
    }
}
