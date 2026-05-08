package be.kuleuven.gt.a306;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashMap;
import java.util.Map;

import be.kuleuven.gt.a306.Enums.Ingredient;
import be.kuleuven.gt.a306.BrewingScorer;
import be.kuleuven.gt.a306.BrewingScorer.BrewingResult;
import be.kuleuven.gt.a306.Recipe;
import be.kuleuven.gt.a306.RecipeGenerator;

public class PotionBrewingActivity extends AppCompatActivity {

    private Button toVillage;

    private static final int RECIPE_LENGTH = 5;          // total ingredient items
    private static final long SHOW_RECIPE_MS = 5000;     // how long the recipe is visible
    private static final long COUNTDOWN_TICK_MS = 1000;
    private static final int XP_PER_CORRECT_INGREDIENT = 5;
    private static final int GOLD_PER_PERFECT_BREW = 25;

    private LinearLayout recipeScrollPhase;
    private LinearLayout brewingPhase;
    private LinearLayout resultPhase;

    private LinearLayout recipeIngredientList;
    private TextView recipeCountdown;

    private GridLayout ingredientShelf;
    private Button brewButton;

    private TextView resultTitle;
    private TextView resultScore;
    private Button continueButton;

    private TextView xpValue;
    private TextView goldValue;

    private Recipe targetRecipe;
    private final Map<Ingredient, Integer> playerInput = new HashMap<>();
    private CountDownTimer recipeTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_potion_brewing);

        bindViews();
        setupListeners();
        refreshHud();

        startNewRound();

        toVillage = findViewById(R.id.potionToVillage);

        toVillage.setOnClickListener(v -> {
            Intent intent = new Intent(this, VillageActivity.class);
            startActivity(intent);
        });

    }

    private void bindViews() {
        recipeScrollPhase = findViewById(R.id.recipeScrollPhase);
        brewingPhase = findViewById(R.id.brewingPhase);
        resultPhase = findViewById(R.id.resultPhase);

        recipeIngredientList = findViewById(R.id.recipeIngredientList);
        recipeCountdown = findViewById(R.id.recipeCountdown);

        ingredientShelf = findViewById(R.id.ingredientShelf);
        brewButton = findViewById(R.id.brewButton);

        resultTitle = findViewById(R.id.resultTitle);
        resultScore = findViewById(R.id.resultScore);
        continueButton = findViewById(R.id.continueButton);

        xpValue = findViewById(R.id.xpValue);
        goldValue = findViewById(R.id.goldValue);
    }

    private void setupListeners() {
        Button villageButton = findViewById(R.id.potionToVillage);
        villageButton.setOnClickListener(v -> finish());

        brewButton.setOnClickListener(v -> enterResultPhase());
        continueButton.setOnClickListener(v -> finish());
    }

    private void startNewRound() {
        playerInput.clear();
        targetRecipe = new RecipeGenerator().generate(RECIPE_LENGTH);
        enterShowRecipePhase();
    }

    private void enterShowRecipePhase() {
        recipeScrollPhase.setVisibility(View.VISIBLE);
        brewingPhase.setVisibility(View.GONE);
        resultPhase.setVisibility(View.GONE);

        renderRecipeOnScroll();
        startRecipeCountdown();
    }

    private void renderRecipeOnScroll() {
        recipeIngredientList.removeAllViews();
        int iconSize = dpToPx(32);  // tweak to taste

        for (Map.Entry<Ingredient, Integer> entry : targetRecipe.getIngredients().entrySet()) {
            TextView row = new TextView(this);
            row.setText(entry.getValue() + "× " + entry.getKey().getDisplayName());
            row.setTextSize(18);

            android.graphics.drawable.Drawable icon =
                    androidx.core.content.ContextCompat.getDrawable(this, entry.getKey().getDrawableResId());
            if (icon != null) {
                icon.setBounds(0, 0, iconSize, iconSize);
                row.setCompoundDrawables(icon, null, null, null);
            }
            row.setCompoundDrawablePadding(dpToPx(12));
            row.setPadding(0, dpToPx(8), 0, dpToPx(8));
            recipeIngredientList.addView(row);
        }
    }

    private void startRecipeCountdown() {
        if (recipeTimer != null) recipeTimer.cancel();
        recipeTimer = new CountDownTimer(SHOW_RECIPE_MS, COUNTDOWN_TICK_MS) {
            @Override
            public void onTick(long millisUntilFinished) {
                int seconds = (int) Math.ceil(millisUntilFinished / 1000.0);
                recipeCountdown.setText(String.valueOf(seconds));
            }

            @Override
            public void onFinish() {
                enterBrewingPhase();
            }
        }.start();
    }

    private void enterBrewingPhase() {
        recipeScrollPhase.setVisibility(View.GONE);
        brewingPhase.setVisibility(View.VISIBLE);
        resultPhase.setVisibility(View.GONE);

        populateIngredientShelf();
    }

    private void populateIngredientShelf() {
        ingredientShelf.removeAllViews();
        for (Ingredient ingredient : Ingredient.values()) {
            ImageButton btn = createIngredientButton(ingredient);
            ingredientShelf.addView(btn);
        }
    }

    private ImageButton createIngredientButton(Ingredient ingredient) {
        ImageButton btn = new ImageButton(this);
        btn.setImageResource(ingredient.getDrawableResId());
        btn.setContentDescription(ingredient.getDisplayName());
        btn.setBackgroundColor(0x33FFFFFF);  // subtle translucent background

        btn.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        btn.setAdjustViewBounds(true);
        btn.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));


        // Set fixed size so the grid lays out cleanly
        GridLayout.LayoutParams params = new GridLayout.LayoutParams();
        params.width = dpToPx(64);
        params.height = dpToPx(64);
        params.setMargins(8, 8, 8, 8);
        btn.setLayoutParams(params);

        btn.setOnClickListener(v -> handleIngredientTap(ingredient));
        return btn;
    }

    private void handleIngredientTap(Ingredient ingredient) {
        playerInput.merge(ingredient, 1, Integer::sum);
        // update a small "current cauldron contents" UI here
    }

    private void enterResultPhase() {
        recipeScrollPhase.setVisibility(View.GONE);
        brewingPhase.setVisibility(View.GONE);
        resultPhase.setVisibility(View.VISIBLE);

        BrewingResult result = new BrewingScorer().score(targetRecipe, playerInput);
        awardRewards(result);
        showResult(result);
    }

    private void awardRewards(BrewingResult result) {
        int xpEarned = result.correctCount * XP_PER_CORRECT_INGREDIENT;
        PlayerState.getInstance().addXp(xpEarned);
        if (result.perfect) {
            PlayerState.getInstance().addGold(GOLD_PER_PERFECT_BREW);
        }
        refreshHud();
        persistPlayerStats();
    }

    private void persistPlayerStats() {
        String username = PlayerState.getInstance().getUsername();
        if (username == null) return;  // cheat-button case: no logged-in user

        int xp = PlayerState.getInstance().getXp();
        int gold = PlayerState.getInstance().getGold();

        DataBaseService db = new DataBaseService(this);
        db.updatePlayerStats(username, xp, gold, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean ok) {
                // silent success — no need to bother the user
            }

            @Override
            public void onFailure(String error) {
                android.util.Log.w("PotionBrewing", "Failed to persist stats: " + error);
                // optionally: Toast.makeText(...).show();
            }
        });
    }

    private void showResult(BrewingResult result) {
        if (result.perfect) {
            resultTitle.setText("Perfect brew!");
        } else if (result.score > 0) {
            resultTitle.setText("Brew complete");
        } else {
            resultTitle.setText("Brew failed");
        }
        resultScore.setText("Score: " + result.score
                + "\nCorrect: " + result.correctCount
                + "\nMistakes: " + result.wrongCount);
    }

    private void refreshHud() {
        xpValue.setText(String.valueOf(PlayerState.getInstance().getXp()));
        goldValue.setText(String.valueOf(PlayerState.getInstance().getGold()));
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (recipeTimer != null) recipeTimer.cancel();
    }
}