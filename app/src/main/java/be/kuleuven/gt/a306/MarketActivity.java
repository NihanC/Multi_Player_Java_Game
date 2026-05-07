package be.kuleuven.gt.a306;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MarketActivity extends AppCompatActivity{
    private TextView goldText;
    private TextView messageText;
    private TextView inventoryPanel;

    private View abandonedStall;
    private ImageView cleanStallImage;
    private View inventoryBox;

    private int cleaningProgress = 0;
    private boolean stallCleaned = false;

    private int gold = 50;
    private int berries = 8;
    private int wood = 6;
    private int potions = 0;
    private int tools = 0;
    private int seeds = 0;

    private boolean inventoryVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_market);

        goldText = findViewById(R.id.goldText);
        messageText = findViewById(R.id.messageText);
        inventoryPanel = findViewById(R.id.inventoryPanel);

        abandonedStall = findViewById(R.id.abandonedStall);
        cleanStallImage = findViewById(R.id.cleanStallImage);
        inventoryBox = findViewById(R.id.inventoryBox);

        Button buyPotionButton = findViewById(R.id.buyPotionButton);
        Button buyToolButton = findViewById(R.id.buyToolButton);
        Button buyMagicSeedButton = findViewById(R.id.buyMagicSeedButton);

        Button sellBerriesButton = findViewById(R.id.sellBerriesButton);
        Button sellWoodButton = findViewById(R.id.sellWoodButton);

        Button backButton = findViewById(R.id.backButton);

        buyPotionButton.setOnClickListener(v -> buyItem("Potion", 10));
        buyToolButton.setOnClickListener(v -> buyItem("Tool", 15));
        buyMagicSeedButton.setOnClickListener(v -> buyItem("Seed", 20));

        sellBerriesButton.setOnClickListener(v -> sellBerries());
        sellWoodButton.setOnClickListener(v -> sellWood());

        backButton.setOnClickListener(v -> finish());

        setupCleaningStall();
        refreshUI();
    }

    private void buyItem(String itemName, int price) {
        if (gold >= price) {
            gold -= price;

            if (itemName.equals("Potion")) {
                potions++;
            } else if (itemName.equals("Tool")) {
                tools++;
            } else if (itemName.equals("Seed")) {
                seeds++;
            }

            messageText.setText("Bought: " + itemName);
        } else {
            messageText.setText("Not enough gold!");
        }

        refreshUI();
    }

    private void sellBerries() {
        if (berries > 0) {
            berries--;
            gold += 2;
            messageText.setText("Sold 1 berry for 2 gold");
        } else {
            messageText.setText("No berries left!");
        }

        refreshUI();
    }

    private void sellWood() {
        if (wood > 0) {
            wood--;
            gold += 3;
            messageText.setText("Sold 1 wood for 3 gold");
        } else {
            messageText.setText("No wood left!");
        }

        refreshUI();
    }

    private void setupCleaningStall() {
        abandonedStall.setOnTouchListener((view, event) -> {
            if (stallCleaned) {
                return true;
            }

            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                messageText.setText("Hold and move to clean the abandoned stall");
                return true;
            }

            if (event.getAction() == MotionEvent.ACTION_MOVE) {
                cleaningProgress += 5;

                if (cleaningProgress > 100) {
                    cleaningProgress = 100;
                }

                messageText.setText("Cleaning stall... " + cleaningProgress + "%");

                if (cleaningProgress >= 100) {
                    cleanStall();
                }

                return true;
            }

            return true;
        });
    }

    private void cleanStall() {
        stallCleaned = true;

        cleanStallImage.setVisibility(View.VISIBLE);
        inventoryBox.setVisibility(View.VISIBLE);
        inventoryVisible = true;

        cleanStallImage.setOnClickListener(v -> toggleInventory());

        messageText.setText("Stall cleaned and set! Click your stall to open/ close the inventory.");
    }

    private void toggleInventory() {
        if (inventoryVisible) {
            inventoryBox.setVisibility(View.GONE);
            inventoryVisible = false;
            messageText.setText("Inventory closed.");
        } else {
            inventoryBox.setVisibility(View.VISIBLE);
            inventoryVisible = true;
            messageText.setText("Inventory opened.");
        }
    }

    private void refreshUI() {
        goldText.setText("Gold: " + gold);

        inventoryPanel.setText(
                "Inventory\n" +
                        "Berries: " + berries + "\n" +
                        "Wood: " + wood + "\n" +
                        "Potions: " + potions + "\n" +
                        "Tools: " + tools + "\n" +
                        "Seeds: " + seeds
        );
    }
}