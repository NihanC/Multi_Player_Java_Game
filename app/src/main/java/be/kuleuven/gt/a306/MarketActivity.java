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



import org.json.JSONArray;
import org.json.JSONObject;

import be.kuleuven.gt.a306.Enums.Currency;
import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.helperclass.InventoryManager;

import java.util.ArrayList;

public class MarketActivity extends AppCompatActivity{
    private TextView messageText;
    private TextView inventoryPanel;

    private View abandonedStall;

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

    private int berries = 0;
    private int wood = 0;
    private int fish = 0;

    private ArrayList<String> inventoryNames=new ArrayList<>();
    private ArrayList<Integer> inventoryImages=new ArrayList<>();

    private String selectedSellItem=null;
    private int selectedSellImage=0;

    private Button potionStallButton;
    private Button toolStallButton;
    private Button seedStallButton;
    private View mainLayout;

    private DataBaseService db;
    private String currentUser;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_market);



        messageText = findViewById(R.id.messageText);
        inventoryPanel = findViewById(R.id.inventoryPanel);

        abandonedStall = findViewById(R.id.abandonedStall);

        mainLayout = findViewById(R.id.main);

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

        potionStallButton.setOnClickListener(v -> openPotionShop()); //intentar canviar un sense la fletxa (explorar lambda expression)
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


        db = new DataBaseService(this);
        currentUser = PlayerState.getInstance().getUsername();

        setupCleaningStall();
        loadMarketData();


    }


    private void openPotionShop(){
        shopTitle.setText("Potion Shop");
        shopGrid.removeAllViews();
        shopBox.setVisibility(View.VISIBLE);
        myStallBox.setVisibility(View.GONE);

        addShopItem(Items.TIME_POTION);
        addShopItem(Items.RESOURCE_POTION);
        addShopItem(Items.XP_POTION);
        //addShopItem("Magic Potion", R.drawable.ic_potion, "berries", 5);
        //addShopItem("Strong Potion", R.drawable.ic_potion, "wood", 4);

    }

    private void openToolShop() {
        shopTitle.setText("Tool Shop");
        shopGrid.removeAllViews();
        shopBox.setVisibility(View.VISIBLE);
        myStallBox.setVisibility(View.GONE);

        addShopItem(Items.AXE);
        addShopItem(Items.REINFORCED_AXE);
        addShopItem(Items.SWORD);
        addShopItem(Items.WAND);
        //addShopItem("Hammer", R.drawable.ic_settings, "wood", 4);
    }

    private void openSeedShop() {
        shopTitle.setText("Seed Shop");
        shopGrid.removeAllViews();
        shopBox.setVisibility(View.VISIBLE);
        myStallBox.setVisibility(View.GONE);

        addShopItem(Items.FLOWER_SEED);
        addShopItem(Items.MAGIC_SEED);
        addShopItem(Items.TREE_SEED);
        //addShopItem("Berry Seed", R.drawable.ic_settings, "berries", 4);
        //addShopItem("Rare Seed", R.drawable.ic_settings, "berries", 6);
    }

    private void addShopItem(Items item) {
        LinearLayout itemBox = createItemBox();

        ImageView image = createImageView(item.getDrawableRes());

        TextView nameText = new TextView(this);
        nameText.setText(item.getName());
        nameText.setTextSize(11);
        nameText.setGravity(Gravity.CENTER);

        TextView priceText = new TextView(this);
        priceText.setText(item.getBuyPrice() + " " + item.getBuyCurrency().getName());
        priceText.setTextSize(11);
        priceText.setGravity(Gravity.CENTER);

        itemBox.addView(image);
        itemBox.addView(nameText);
        itemBox.addView(priceText);

        itemBox.setOnClickListener(v -> buyShopItem(item));

        shopGrid.addView(itemBox);
    }

    private void buyShopItem(Items item) {
        if (!canAfford(item.getBuyCurrency(), item.getBuyPrice())) {
            messageText.setText("Not enough " + item.getBuyCurrency().getName() + "!");
            return;
        }

        payCurrency(item.getBuyCurrency(), item.getBuyPrice());

        db.updatePlayerCurrencies(currentUser, wood, berries, fish, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean result) {
                db.addPlayerResource(currentUser, item.getName(), 1, new DataBaseService.VolleyCallback() {
                    @Override
                    public void onSuccess(boolean result) {
                        // Hand off to InventoryManager — it handles slot + toast + DB
                        InventoryManager.getInstance().addItem(
                                item, 1, MarketActivity.this,
                                new InventoryManager.AddItemCallback() {
                                    @Override
                                    public void onSuccess(boolean wentToHotbar) {
                                        inventoryNames.add(item.getName());
                                        inventoryImages.add(item.getDrawableRes());
                                        messageText.setText("Bought: " + item.getName());
                                        refreshUI();
                                    }
                                    @Override
                                    public void onFull() {
                                        // Roll back the purchase — refund currency and DB resource
                                        addCurrency(item.getBuyCurrency(), item.getBuyPrice());
                                        db.updatePlayerCurrencies(currentUser, wood, berries, fish, null);
                                        db.removePlayerResource(currentUser, item.getName(), null);
                                        messageText.setText("No space! Purchase cancelled.");
                                    }
                                }
                        );
                    }
                    @Override
                    public void onFailure(String error) {
                        messageText.setText("Error saving item.");
                    }
                });
            }

            @Override
            public void onFailure(String error) {
                messageText.setText("Error updating resources.");
            }
        });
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

        String soldItem = selectedSellItem;
        giveSellValue(soldItem);

        db.updatePlayerCurrencies(currentUser, wood, berries, fish, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean result) {
                db.removePlayerResource(currentUser, soldItem, new DataBaseService.VolleyCallback() {
                    @Override
                    public void onSuccess(boolean result) {
                        db.deleteEmptyResources(new DataBaseService.VolleyCallback() {
                            @Override
                            public void onSuccess(boolean result) {}

                            @Override
                            public void onFailure(String error) {}
                        });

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

                    @Override
                    public void onFailure(String error) {
                        messageText.setText("Error removing item.");
                    }
                });
            }

            @Override
            public void onFailure(String error) {
                messageText.setText("Error updating currencies.");
            }
        });
    }

    private String getSellValueText(String itemName) {
        Items item = Items.fromName(itemName);

        if (item == null) {
            return itemName + " value: 1 Berry";
        }

        return itemName + " value: " + item.getSellPrice() + " " + item.getSellCurrency().getName();
    }

    private void giveSellValue(String itemName) {
        Items item = Items.fromName(itemName);

        if (item == null) {
            berries += 1;
            return;
        }

        addCurrency(item.getSellCurrency(), item.getSellPrice());
    }


    private boolean canAfford(Currency currency, int price) {
        if (currency == Currency.BERRY) return berries >= price;
        if (currency == Currency.WOOD) return wood >= price;
        if (currency == Currency.FISH) return fish >= price;
        return false;
    }

    private void payCurrency(Currency currency, int price) {
        if (currency == Currency.BERRY) berries -= price;
        else if (currency == Currency.WOOD) wood -= price;
        else if (currency == Currency.FISH) fish -= price;
    }

    private void addCurrency(Currency currency, int amount) {
        if (currency == Currency.BERRY) berries += amount;
        else if (currency == Currency.WOOD) wood += amount;
        else if (currency == Currency.FISH) fish += amount;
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

        mainLayout.setBackgroundResource(R.drawable.clean_market);

        abandonedStall.setOnClickListener(v -> openMyStall());

        messageText.setText("Stall cleaned! Click your stall to sell items.");
    }

    //M

    private void loadMarketData() {
        db.getPlayerCurrencies(currentUser, new DataBaseService.CurrencyCallback() {
            @Override
            public void onSuccess(int woodDb, int berryDb, int fishDb) {
                wood = woodDb;
                berries = berryDb;
                fish = fishDb;
                refreshUI();
            }

            @Override
            public void onFailure(String error) {
                messageText.setText("Error loading currencies.");
            }
        });

        db.getPlayerResources(currentUser, new DataBaseService.JSONCallback() {
            @Override
            public void onSuccess(JSONArray result) {
                try {
                    inventoryNames.clear();
                    inventoryImages.clear();

                    for (int i = 0; i < result.length(); i++) {
                        JSONObject obj = result.getJSONObject(i);
                        String itemName = obj.getString("item_name");
                        int quantity = obj.getInt("quantity");

                        for (int q = 0; q < quantity; q++) {
                            inventoryNames.add(itemName);
                            inventoryImages.add(getImageForItem(itemName));
                        }
                    }

                    refreshUI();
                } catch (Exception e) {
                    messageText.setText("Error reading inventory.");
                }
            }

            @Override
            public void onFailure(String error) {
                messageText.setText("Error loading inventory.");
            }
        });
    }
    //M

    private int getImageForItem(String itemName) {
        Items item = Items.fromName(itemName);

        if (item == null) return R.drawable.ic_settings;

        return item.getDrawableRes();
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