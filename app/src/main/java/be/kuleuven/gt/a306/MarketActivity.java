package be.kuleuven.gt.a306;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MarketActivity extends AppCompatActivity{
    private TextView messageText;
    private TextView inventoryPanel;

    private View abandonedStall;
    private ImageView cleanStallImage;

    private LinearLayout shopBox;
    private LinearLayout shopGrid;
    private TextView shopTitle;

    private LinearLayout myStallBox;
    private LinearLayout myInventoryGrid;
    private FrameLayout sellSlot;

    private TextView sellValueText;
    private TextView myStallResources;

    private int cleaningProgress = 0;
    private boolean stallCleaned = false;

    private int berries = 8;
    private int wood = 6;
    private int fish = 5;

    private ArrayList<String> inventoryNames=new ArrayList<>();
    private ArrayList<Integer> inventoryImages=new ArrayList<>();

    private String selectedSellItem=null;
    private int selectedSellImage=0;

    private Button potionStallButton;
    private Button toolStallButton;
    private Button seedStallButton;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_market);

        messageText = findViewById(R.id.messageText);
        inventoryPanel = findViewById(R.id.inventoryPanel);

        abandonedStall = findViewById(R.id.abandonedStall);
        cleanStallImage = findViewById(R.id.cleanStallImage);

        shopBox=findViewById(R.id.shopBox);
        shopGrid=findViewById(R.id.shopGrid);
        shopTitle=findViewById(R.id.shopTitle);

        myStallBox=findViewById(R.id.myStallBox);
        myInventoryGrid=findViewById(R.id.myInventoryGrid);
        sellSlot=findViewById(R.id.sellSlot);
        sellValueText=findViewById(R.id.sellValueText);
        myStallResources=findViewById(R.id.myStallResources);

        potionStallButton = findViewById(R.id.buyPotionButton);
        toolStallButton = findViewById(R.id.buyToolButton);
        seedStallButton = findViewById(R.id.buyMagicSeedButton);

        Button closeShopButton = findViewById(R.id.closeShopButton);
        Button closeMyStallButton = findViewById(R.id.closeMyStallButton);
        Button confirmSellButton = findViewById(R.id.confirmSellButton);
        Button backButton = findViewById(R.id.backButton);

        potionStallButton.setOnClickListener(v -> openPotionShop());
        toolStallButton.setOnClickListener(v -> openToolShop());
        seedStallButton.setOnClickListener(v -> openSeedShop());

        closeShopButton.setOnClickListener(v -> shopBox.setVisibility(View.GONE));
        closeMyStallButton.setOnClickListener(v -> {
            myStallBox.setVisibility(View.GONE);
            potionStallButton.setEnabled(true);
            toolStallButton.setEnabled(true);
            seedStallButton.setEnabled(true);
        });

        confirmSellButton.setOnClickListener(v -> sellSelectedItem());
        backButton.setOnClickListener(v -> finish());

        setupStarterInventory();
        setupCleaningStall();
        refreshUI();

    }

    private void setupStarterInventory(){
        inventoryNames.add("Potion");
        inventoryImages.add(R.drawable.ic_potion);

        inventoryNames.add("Tool");
        inventoryImages.add(R.drawable.ic_settings);

        inventoryNames.add("Seed");
        inventoryImages.add(R.drawable.ic_settings);
    }

    private void openPotionShop(){
        shopTitle.setText("Potion Shop");
        shopGrid.removeAllViews();
        shopBox.setVisibility(View.VISIBLE);
        myStallBox.setVisibility(View.GONE);

        addShopItem("Speed Potion", R.drawable.ic_potion, "berries", 3);
        addShopItem("Health Potion", R.drawable.ic_potion, "fish", 2);
        addShopItem("Energy Potion", R.drawable.ic_potion, "wood", 2);
        addShopItem("Magic Potion", R.drawable.ic_potion, "berries", 5);
        addShopItem("Strong Potion", R.drawable.ic_potion, "wood", 4);

    }

    private void openToolShop() {
        shopTitle.setText("Tool Shop");
        shopGrid.removeAllViews();
        shopBox.setVisibility(View.VISIBLE);
        myStallBox.setVisibility(View.GONE);

        addShopItem("Axe", R.drawable.ic_settings, "wood", 3);
        addShopItem("Better Axe", R.drawable.ic_settings, "wood", 5);
        addShopItem("Fishing Rod", R.drawable.ic_settings, "fish", 3);
        addShopItem("Basket", R.drawable.ic_settings, "berries", 4);
        addShopItem("Hammer", R.drawable.ic_settings, "wood", 4);
    }

    private void openSeedShop() {
        shopTitle.setText("Seed Shop");
        shopGrid.removeAllViews();
        shopBox.setVisibility(View.VISIBLE);
        myStallBox.setVisibility(View.GONE);

        addShopItem("Flower Seed", R.drawable.ic_settings, "berries", 2);
        addShopItem("Magic Seed", R.drawable.ic_settings, "fish", 2);
        addShopItem("Tree Seed", R.drawable.ic_settings, "wood", 3);
        addShopItem("Berry Seed", R.drawable.ic_settings, "berries", 4);
        addShopItem("Rare Seed", R.drawable.ic_settings, "berries", 6);
    }

    private void addShopItem(String name, int imageRes, String currency, int price) {
        LinearLayout itemBox = createItemBox();

        ImageView image = createImageView(imageRes);

        TextView nameText = new TextView(this);
        nameText.setText(name);
        nameText.setTextSize(11);
        nameText.setGravity(Gravity.CENTER);

        TextView priceText = new TextView(this);
        priceText.setText(price + " " + currency);
        priceText.setTextSize(11);
        priceText.setGravity(Gravity.CENTER);

        itemBox.addView(image);
        itemBox.addView(nameText);
        itemBox.addView(priceText);

        itemBox.setOnClickListener(v -> buyShopItem(name, imageRes, currency, price));

        shopGrid.addView(itemBox);
    }

    private void buyShopItem(String itemName, int imageRes, String currency, int price) {
        if (!canAfford(currency, price)) {
            messageText.setText("Not enough " + currency + "!");
            return;
        }

        payCurrency(currency, price);

        inventoryNames.add(itemName);
        inventoryImages.add(imageRes);

        messageText.setText("Bought: " + itemName);
        refreshUI();
    }

    private void openMyStall() {
        shopBox.setVisibility(View.GONE);
        myStallBox.setVisibility(View.VISIBLE);

        selectedSellItem = null;
        selectedSellImage = 0;
        sellSlot.removeAllViews();
        sellValueText.setText("Select an item to sell");

        potionStallButton.setEnabled(false);
        toolStallButton.setEnabled(false);
        seedStallButton.setEnabled(false);

        refreshMyInventoryGrid();
        refreshUI();
    }

    private void refreshMyInventoryGrid() {
        myInventoryGrid.removeAllViews();

        for (int i = 0; i < 7; i++) {
            FrameLayout slot = createSlot();

            if (i < inventoryNames.size()) {
                String itemName = inventoryNames.get(i);
                int imageRes = inventoryImages.get(i);

                slot.addView(createImageView(imageRes));

                slot.setOnClickListener(v -> {
                    selectedSellItem = itemName;
                    selectedSellImage = imageRes;

                    sellSlot.removeAllViews();
                    sellSlot.addView(createImageView(imageRes));

                    sellValueText.setText(getSellValueText(itemName));
                });
            }

            myInventoryGrid.addView(slot);
        }
    }

    private void sellSelectedItem() {
        if (selectedSellItem == null) {
            messageText.setText("Select an item first.");
            return;
        }

        int index = inventoryNames.indexOf(selectedSellItem);

        if (index == -1) {
            messageText.setText("Item not found.");
            return;
        }

        giveSellValue(selectedSellItem);

        inventoryNames.remove(index);
        inventoryImages.remove(index);

        selectedSellItem = null;
        selectedSellImage = 0;

        sellSlot.removeAllViews();
        sellValueText.setText("Select an item to sell");

        messageText.setText("Item sold!");
        refreshMyInventoryGrid();
        refreshUI();
    }

    private String getSellValueText(String itemName) {
        if (itemName.toLowerCase().contains("potion")) {
            return itemName + " value: 2 berries";
        } else if (itemName.toLowerCase().contains("axe") ||
                itemName.toLowerCase().contains("tool") ||
                itemName.toLowerCase().contains("rod") ||
                itemName.toLowerCase().contains("basket") ||
                itemName.toLowerCase().contains("hammer")) {
            return itemName + " value: 2 wood";
        } else if (itemName.toLowerCase().contains("seed")) {
            return itemName + " value: 2 fish";
        }

        return itemName + " value: 1 berries";
    }

    private void giveSellValue(String itemName) {
        if (itemName.toLowerCase().contains("potion")) {
            berries += 2;
        } else if (itemName.toLowerCase().contains("axe") ||
                itemName.toLowerCase().contains("tool") ||
                itemName.toLowerCase().contains("rod") ||
                itemName.toLowerCase().contains("basket") ||
                itemName.toLowerCase().contains("hammer")) {
            wood += 2;
        } else if (itemName.toLowerCase().contains("seed")) {
            fish += 2;
        } else {
            berries += 1;
        }
    }

    private boolean canAfford(String currency, int price) {
        if (currency.equals("berries")) return berries >= price;
        if (currency.equals("wood")) return wood >= price;
        if (currency.equals("fish")) return fish >= price;
        return false;
    }

    private void payCurrency(String currency, int price) {
        if (currency.equals("berries")) berries -= price;
        else if (currency.equals("wood")) wood -= price;
        else if (currency.equals("fish")) fish -= price;
    }

    private void setupCleaningStall() {
        abandonedStall.setOnTouchListener((view, event) -> {
            if (stallCleaned) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    openMyStall();
                }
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
        cleanStallImage.setOnClickListener(v -> openMyStall());
        messageText.setText("Stall cleaned! Click your stall to sell items.");
    }

    private void refreshUI() {
        inventoryPanel.setText(
                "Resources\n" +
                        "Berries: " + berries + "\n" +
                        "Wood: " + wood + "\n" +
                        "Fish: " + fish + "\n\n" +
                        "Items: " + inventoryNames.size()
        );

        if (myStallResources != null) {
            myStallResources.setText(
                    "Berries: " + berries +
                            " | Wood: " + wood +
                            " | Fish: " + fish
            );
        }
    }

    private LinearLayout createItemBox() {
        LinearLayout itemBox = new LinearLayout(this);
        itemBox.setOrientation(LinearLayout.VERTICAL);
        itemBox.setGravity(Gravity.CENTER);
        itemBox.setPadding(6, 6, 6, 6);
        itemBox.setBackgroundColor(0xFFBF8F65);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dpToPx(95), dpToPx(110));
        params.setMargins(6, 6, 6, 6);
        itemBox.setLayoutParams(params);

        return itemBox;
    }

    private FrameLayout createSlot() {
        FrameLayout slot = new FrameLayout(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dpToPx(60), dpToPx(60));
        params.setMargins(0, 0, dpToPx(8), 0);
        slot.setLayoutParams(params);
        slot.setBackgroundColor(0xFFBF8F65);
        return slot;
    }

    private ImageView createImageView(int imageRes) {
        ImageView imageView = new ImageView(this);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(dpToPx(44), dpToPx(44));
        params.gravity = Gravity.CENTER;
        imageView.setLayoutParams(params);
        imageView.setImageResource(imageRes);
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        return imageView;
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }



}