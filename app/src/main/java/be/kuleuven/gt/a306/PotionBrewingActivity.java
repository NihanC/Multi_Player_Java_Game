package be.kuleuven.gt.a306;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.Map;

import be.kuleuven.gt.a306.Enums.Ingredient;
import be.kuleuven.gt.a306.Enums.Level;
import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.helperclass.BrewingScorer;
import be.kuleuven.gt.a306.helperclass.BrewingScorer.BrewingResult;
import be.kuleuven.gt.a306.helperclass.HotbarManager;
import be.kuleuven.gt.a306.helperclass.InventoryManager;
import be.kuleuven.gt.a306.helperclass.MemorizationPhase;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;
import be.kuleuven.gt.a306.helperclass.Recipe;
import be.kuleuven.gt.a306.helperclass.RecipeGenerator;
import be.kuleuven.gt.a306.helperclass.ShakeDetector;
import be.kuleuven.gt.a306.helperclass.XpBoostable;

public class PotionBrewingActivity extends AppCompatActivity
        implements MemorizationPhase, XpBoostable {

    private Button toVillage;
    private HotbarManager hotbarManager;
    private Button activateButton;
    private double xpMultiplier = 1.0;

    private static final int RECIPE_LENGTH = 5;          // total ingredient items
    private long recipeTimeRemainingMs;
    private static final long INITIAL_RECIPE_MS = 5000;     // how long the recipe is visible
    private static final long COUNTDOWN_TICK_MS = 1000;
    private static final int XP_PER_CORRECT_INGREDIENT = 5;

    private SensorManager sensorManager;
    private Sensor accelerometer;
    private ShakeDetector shakeDetector;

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

    private TextView levelValue;


    private Recipe targetRecipe;
    private final Map<Ingredient, Integer> playerInput = new HashMap<>();
    private CountDownTimer recipeTimer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_potion_brewing);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        shakeDetector = new ShakeDetector();

        shakeDetector.setOnShakeListener(this::enterResultPhase);

        hotbarManager = new HotbarManager(this, findViewById(android.R.id.content));
        if (InventoryManager.getInstance().getInventory() != null) {
            // Already loaded — refresh immediately
            hotbarManager.refresh(findViewById(android.R.id.content));
        } else {
            // Not yet loaded — load then refresh
            InventoryManager.getInstance().loadFromDB(new DataBaseService.PlayerItemsCallback() {

                @Override
                public void onSuccess(PlayerInventory inventory) {
                    hotbarManager.refresh(findViewById(android.R.id.content));
                }
                @Override
                public void onFailure(String error) {
                    // Hotbar stays empty, not a crash
                }
            });
        }
        InventoryManager.getInstance().ensureDb(this);

        bindViews();
        setupListeners();

        startNewRound();

        toVillage = findViewById(R.id.potionToVillage);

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
        levelValue = findViewById(R.id.levelValue);

        activateButton = findViewById(R.id.activateButton);
    }

    private void setupListeners() {
        Button villageButton = findViewById(R.id.potionToVillage);
        villageButton.setOnClickListener(v -> finish());

        brewButton.setOnClickListener(v -> enterResultPhase());
        continueButton.setOnClickListener(v -> finish());
        activateButton.setOnClickListener(v -> {
            if (hotbarManager.getSelectedItem() != null) {
                hotbarManager.onWorldTap(0f, 0f, null);
            } else {
                android.widget.Toast.makeText(this,
                        "Select an item first", android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startNewRound() {
        playerInput.clear();
        targetRecipe = new RecipeGenerator().generate(RECIPE_LENGTH);
        recipeTimeRemainingMs = INITIAL_RECIPE_MS;
        enterShowRecipePhase();
    }

    private void enterShowRecipePhase() {
        sensorManager.unregisterListener(shakeDetector);
        recipeScrollPhase.setVisibility(View.VISIBLE);
        activateButton.setVisibility(View.VISIBLE);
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
        recipeTimer = new CountDownTimer(recipeTimeRemainingMs, COUNTDOWN_TICK_MS) {
            @Override
            public void onTick(long millisUntilFinished) {
                recipeTimeRemainingMs = millisUntilFinished;
                int seconds = (int) Math.ceil(millisUntilFinished / 1000.0);
                recipeCountdown.setText(String.valueOf(seconds));
            }
            @Override
            public void onFinish() {
                recipeTimeRemainingMs = 0;
                enterBrewingPhase();
            }
        }.start();
    }

    private void enterBrewingPhase() {
        recipeScrollPhase.setVisibility(View.GONE);
        activateButton.setVisibility(View.GONE);
        brewingPhase.setVisibility(View.VISIBLE);
        resultPhase.setVisibility(View.GONE);

        populateIngredientShelf();

        if (accelerometer != null) {
            sensorManager.registerListener(
                    shakeDetector,
                    accelerometer,
                    SensorManager.SENSOR_DELAY_GAME // sampling rate
            );
        }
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
        sensorManager.unregisterListener(shakeDetector);
        recipeScrollPhase.setVisibility(View.GONE);
        activateButton.setVisibility(View.GONE);
        brewingPhase.setVisibility(View.GONE);
        resultPhase.setVisibility(View.VISIBLE);

        BrewingResult result = new BrewingScorer().score(targetRecipe, playerInput);
        awardRewards(result);
        showResult(result);
    }

    private void awardRewards(BrewingResult result) {
        int xpEarned = (int) (result.correctCount * XP_PER_CORRECT_INGREDIENT * xpMultiplier);        PlayerState.getInstance().addXp(xpEarned);
        if (result.perfect) {
            // could get an extra thing for a perfect score
        }
        persistPlayerStats();
    }

    private void persistPlayerStats() {
        String username = PlayerState.getInstance().getUsername();
        if (username == null) return;  // cheat-button case: no logged-in user

        int xp = PlayerState.getInstance().getXp();

        DataBaseService db = new DataBaseService(this);
        db.updatePlayerStats(username, xp, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean ok) {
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

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (recipeTimer != null) recipeTimer.cancel();
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(shakeDetector);
    }
    @Override
    protected void onResume() {
        super.onResume();
        MusicController.resumeIfEnabled(this);
        if (hotbarManager != null)
            hotbarManager.refresh(findViewById(android.R.id.content));
    }

    @Override
    public void extendViewingTime(long extraMillis) {
        if (recipeScrollPhase.getVisibility() != View.VISIBLE) return;
        if (recipeTimer != null) recipeTimer.cancel();
        recipeTimeRemainingMs += extraMillis;
        startRecipeCountdown();
        android.widget.Toast.makeText(this,
                "+" + (extraMillis / 1000) + "s to memorize",
                android.widget.Toast.LENGTH_SHORT).show();
    }

    @Override
    public void applyXpMultiplier(double multiplier) {
        this.xpMultiplier = multiplier;
        android.widget.Toast.makeText(this, "XP ×" + multiplier + " for this brew!",
                android.widget.Toast.LENGTH_SHORT).show();
    }
}