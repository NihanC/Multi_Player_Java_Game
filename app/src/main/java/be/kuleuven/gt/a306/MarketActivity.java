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

import androidx.appcompat.app.AppCompatActivity;



import org.json.JSONArray;
import org.json.JSONObject;

import be.kuleuven.gt.a306.Enums.Currency;
import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.helperclass.HotbarManager;
import be.kuleuven.gt.a306.helperclass.InventoryManager;
import be.kuleuven.gt.a306.helperclass.InventorySlot;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;
import be.kuleuven.gt.a306.helperclass.SpellUnlockManager;

import be.kuleuven.gt.a306.helperclass.LevelRules;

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

    private Button potionStallButton;
    private Button toolStallButton;
    private Button spellStallButton;
    private View mainLayout;

    private DataBaseService db;
    private String currentUser;

    private ArrayList<Integer> inventoryQuantities = new ArrayList<>();
    private int inventoryPage = 0;
    private static final int ITEMS_PER_PAGE = 7;
    private HotbarManager hotbarManager;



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
        spellStallButton = findViewById(R.id.buySpellButton);

        Button closeShopButton = findViewById(R.id.closeShopButton);
        Button closeMyStallButton = findViewById(R.id.closeMyStallButton);
        Button confirmSellButton = findViewById(R.id.confirmSellButton);
        Button backButton = findViewById(R.id.backButton);

        potionStallButton.setOnClickListener(v -> openPotionShop()); //intentar canviar un sense la fletxa (explorar lambda expression)
        toolStallButton.setOnClickListener(v -> openToolShop());
        spellStallButton.setOnClickListener(v -> openSpellShop());

        closeShopButton.setOnClickListener(v -> shopBox.setVisibility(View.GONE));

        closeMyStallButton.setOnClickListener(v -> closeMyStall());

        confirmSellButton.setOnClickListener(v -> sellSelectedItem());
        backButton.setOnClickListener(v -> finish());


        this.db = new DataBaseService(getApplicationContext());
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
        currentUser = PlayerState.getInstance().getUsername();

        InventoryManager.getInstance().ensureDb(this);
        setupCleaningStall();
        loadMarketData();
        updateMarketButtonsByLevel();

    }

    private void updateMarketButtonsByLevel() {
        int level = PlayerState.getInstance().getLevel();

        toolStallButton.setVisibility(View.VISIBLE);
        potionStallButton.setVisibility(level >= 2 ? View.VISIBLE : View.GONE);
        spellStallButton.setVisibility(level >= 4 ? View.VISIBLE : View.GONE);
    }


    private void closeMyStall() {
        myStallBox.setVisibility(View.GONE);
        potionStallButton.setEnabled(true);
        toolStallButton.setEnabled(true);
        spellStallButton.setEnabled(true);
        messageText.setText("Welcome to the market");
    }


    //buy (1)


    private void openPotionShop() {
        if (PlayerState.getInstance().getLevel() < 2) {
            messageText.setText("Potions unlock at level 2.");
            return;
        }

        shopTitle.setText("Potion Shop");
        shopGrid.removeAllViews();
        shopBox.setVisibility(View.VISIBLE);
        myStallBox.setVisibility(View.GONE);

        addShopItem(Items.TIME_POTION);
        addShopItem(Items.RESOURCE_POTION);
        addShopItem(Items.XP_POTION);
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

    private void openSpellShop() {
        if (PlayerState.getInstance().getLevel() < 4) {
            messageText.setText("Spells unlock at level 4.");
            return;
        }

        shopTitle.setText("Spell Shop");
        shopGrid.removeAllViews();
        shopBox.setVisibility(View.VISIBLE);
        myStallBox.setVisibility(View.GONE);

        int level = PlayerState.getInstance().getLevel();
        Items[] levelSpells = SpellUnlockManager.getSpellsForLevel(level);

        for (Items spell : levelSpells) {
            addSpellShopItem(spell, level);
        }
    }

    //buy (2)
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

    private void addSpellShopItem(Items spell, int level) {
        LinearLayout itemBox = createItemBox();

        ImageView image = createImageView(spell.getDrawableRes());

        TextView nameText = new TextView(this);
        nameText.setText(spell.getName());
        nameText.setTextSize(11);
        nameText.setGravity(Gravity.CENTER);

        TextView priceText = new TextView(this);
        priceText.setText(spell.getBuyPrice() + " " + spell.getBuyCurrency().getName());
        priceText.setTextSize(11);
        priceText.setGravity(Gravity.CENTER);

        TextView lockText = new TextView(this);
        lockText.setTextSize(10);
        lockText.setGravity(Gravity.CENTER);

        boolean unlocked = SpellUnlockManager.isUnlocked(this, level, spell);

        if (unlocked) {
            lockText.setText("Unlocked");
            itemBox.setAlpha(1f);
            itemBox.setOnClickListener(v -> buyShopItem(spell));
        } else {
            lockText.setText("Locked");
            itemBox.setAlpha(0.4f);
            itemBox.setOnClickListener(v ->
                    messageText.setText("Locked! Complete Spell Academy perfectly to unlock this spell.")
            );
        }

        itemBox.addView(image);
        itemBox.addView(nameText);
        itemBox.addView(priceText);
        itemBox.addView(lockText);

        shopGrid.addView(itemBox);
    }

    //buy (3)
    private void buyShopItem(Items item) {

        if (!LevelRules.canBuyItem(item)) {
            messageText.setText("This item is not unlocked at your level yet.");
            return;
        }

        if (!canAfford(item.getBuyCurrency(), item.getBuyPrice())) {
            messageText.setText("Not enough " + item.getBuyCurrency().getName() + "!");
            return;
        }
        payCurrency(item.getBuyCurrency(), item.getBuyPrice());

        db.updatePlayerCurrencies(currentUser, wood, berries, fish, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean result) {
                InventoryManager.getInstance().addItem(
                        item,
                        1,
                        MarketActivity.this,
                        new InventoryManager.AddItemCallback() {
                            @Override
                            public void onSuccess(boolean wentToHotbar) {
                                addOrIncreaseLocalItem(item);
                                messageText.setText("Bought: " + item.getName());
                                InventoryManager.getInstance().syncAllToDB();
                                refreshUI();
                            }

                            @Override
                            public void onFull() {
                                addCurrency(item.getBuyCurrency(), item.getBuyPrice());
                                refreshUI();

                                db.updatePlayerCurrencies(currentUser, wood, berries, fish,
                                        new DataBaseService.VolleyCallback() {
                                            @Override
                                            public void onSuccess(boolean result) {}

                                            @Override
                                            public void onFailure(String error) {}
                                        });

                                messageText.setText("No space! Purchase cancelled.");
                            }
                        }
                );
            }

            @Override
            public void onFailure(String error) {
                addCurrency(item.getBuyCurrency(), item.getBuyPrice());
                refreshUI();
                messageText.setText("Error updating resources.");
            }
        });
    }

    private void addOrIncreaseLocalItem(Items item) {
        int index = inventoryNames.indexOf(item.getName());

        if (index == -1) {
            inventoryNames.add(item.getName());
            inventoryImages.add(item.getDrawableRes());
            inventoryQuantities.add(1);
        } else {
            int currentQuantity = inventoryQuantities.get(index);
            inventoryQuantities.set(index, currentQuantity + 1);
        }
    }

    //sell (1)
    private void openMyStall() {
        shopBox.setVisibility(View.GONE);
        myStallBox.setVisibility(View.VISIBLE);
        myStallBox.bringToFront();

        selectedSellItem = null;

        sellSlot.removeAllViews();
        sellValueText.setText("Select an item to sell");

        potionStallButton.setEnabled(false);
        toolStallButton.setEnabled(false);
        spellStallButton.setEnabled(false);

        Button closeMyStallButton = findViewById(R.id.closeMyStallButton);
        closeMyStallButton.setVisibility(View.VISIBLE);
        closeMyStallButton.bringToFront();

        refreshMyInventoryGrid();
        refreshUI();
    }

    //sell (2)
    private void refreshMyInventoryGrid() {
        myInventoryGrid.removeAllViews();

        Button leftButton = new Button(this);
        leftButton.setText("<");
        leftButton.setTextSize(14);
        leftButton.setEnabled(inventoryPage > 0);

        leftButton.setOnClickListener(v -> {
            if (inventoryPage > 0) {
                inventoryPage--;
                refreshMyInventoryGrid();
            }
        });

        myInventoryGrid.addView(leftButton, new LinearLayout.LayoutParams(dpToPx(38), dpToPx(55)));

        int start = inventoryPage * ITEMS_PER_PAGE;
        int end = Math.min(start + ITEMS_PER_PAGE, inventoryNames.size());

        for (int i = start; i < end; i++) {
            LinearLayout itemBox = new LinearLayout(this);
            itemBox.setOrientation(LinearLayout.VERTICAL);
            itemBox.setGravity(Gravity.CENTER);

            FrameLayout slot = createSlot();

            String itemName = inventoryNames.get(i);
            int imageRes = inventoryImages.get(i);
            int quantity = inventoryQuantities.get(i);

            slot.addView(createImageView(imageRes));

            TextView quantityText = new TextView(this);
            quantityText.setText("x" + quantity);
            quantityText.setTextSize(10);
            quantityText.setGravity(Gravity.CENTER);

            itemBox.addView(slot);
            itemBox.addView(quantityText);

            slot.setOnClickListener(v -> {
                selectedSellItem = itemName;

                sellSlot.removeAllViews();
                sellSlot.addView(createImageView(imageRes));

                sellValueText.setText(getSellValueText(itemName));
            });

            myInventoryGrid.addView(itemBox);
        }

        for (int i = end; i < start + ITEMS_PER_PAGE; i++) {
            LinearLayout emptyBox = new LinearLayout(this);
            emptyBox.setOrientation(LinearLayout.VERTICAL);
            emptyBox.setGravity(Gravity.CENTER);

            FrameLayout emptySlot = createSlot();
            TextView emptyText = new TextView(this);
            emptyText.setText("");
            emptyText.setTextSize(10);

            emptyBox.addView(emptySlot);
            emptyBox.addView(emptyText);

            myInventoryGrid.addView(emptyBox);
        }

        Button rightButton = new Button(this);
        rightButton.setText(">");
        rightButton.setTextSize(14);

        int maxPage = inventoryNames.size() == 0 ? 0 : (inventoryNames.size() - 1) / ITEMS_PER_PAGE;
        rightButton.setEnabled(inventoryPage < maxPage);

        rightButton.setOnClickListener(v -> {
            if (inventoryPage < maxPage) {
                inventoryPage++;
                refreshMyInventoryGrid();
            }
        });

        myInventoryGrid.addView(rightButton, new LinearLayout.LayoutParams(dpToPx(38), dpToPx(55)));
    }

    //sell (3)
//    private void sellSelectedItem() {
//        if (selectedSellItem == null) {
//            messageText.setText("Select an item first.");
//            return;
//        }
//
//        int index = inventoryNames.indexOf(selectedSellItem);
//
//        if (index == -1) {
//            messageText.setText("Item not found.");
//            return;
//        }
//
//        String soldItem = selectedSellItem;
//        giveSellValue(soldItem);
//
//        db.updatePlayerCurrencies(currentUser, wood, berries, fish, new DataBaseService.VolleyCallback() {
//            @Override
//            public void onSuccess(boolean result) {
//                db.removePlayerResource(currentUser, soldItem, new DataBaseService.VolleyCallback() {
//                    @Override
//                    public void onSuccess(boolean result) {
//
//                        db.deleteEmptyResources(new DataBaseService.VolleyCallback() {
//                            @Override
//                            public void onSuccess(boolean result) {}
//
//                            @Override
//                            public void onFailure(String error) {}
//                        });
//                        InventoryManager.getInstance().removeItem(soldItem);
//                        int currentQuantity = inventoryQuantities.get(index);
//
//                        if (currentQuantity > 1) {
//                            inventoryQuantities.set(index, currentQuantity - 1);
//                        } else {
//                            inventoryNames.remove(index);
//                            inventoryImages.remove(index);
//                            inventoryQuantities.remove(index);
//                        }
//
//                        int maxPage = inventoryNames.size() == 0 ? 0 : (inventoryNames.size() - 1) / ITEMS_PER_PAGE;
//
//                        if (inventoryPage > maxPage) {
//                            inventoryPage = maxPage;
//                        }
//
//                        selectedSellItem = null;
//
//                        sellSlot.removeAllViews();
//                        sellValueText.setText("Select an item to sell");
//
//                        messageText.setText("Item sold!");
//                        refreshMyInventoryGrid();
//                        refreshUI();
//                    }
//
//                    @Override
//                    public void onFailure(String error) {
//                        messageText.setText("Error removing item.");
//                    }
//                });
//            }
//
//            @Override
//            public void onFailure(String error) {
//                messageText.setText("Error updating resources.");
//            }
//        });
//    }
    // Replace sellSelectedItem() — no old DB calls, just InventoryManager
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
                // InventoryManager handles slot-aware DB delete internally
                InventoryManager.getInstance().removeItem(soldItem);

                // Rebuild display lists from updated InventoryManager state
                loadInventoryFromInventoryManager();

                selectedSellItem = null;
                sellSlot.removeAllViews();
                sellValueText.setText("Select an item to sell");
                messageText.setText("Item sold!");
                refreshMyInventoryGrid();
                refreshUI();
            }
            @Override
            public void onFailure(String error) {
                messageText.setText("Error updating resources.");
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

    //clean stall (1)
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

    //clean stall (2)
    private void cleanStall() {
        stallCleaned = true;

        mainLayout.setBackgroundResource(R.drawable.thesecondmarket);

        messageText.setText("Stall cleaned! Click your stall to sell items.");
    }

    //M

//    private void loadMarketData() {
//        db.getPlayerCurrencies(currentUser, new DataBaseService.CurrencyCallback() {
//            @Override
//            public void onSuccess(int woodDb, int berryDb, int fishDb) {
//                wood = woodDb;
//                berries = berryDb;
//                fish = fishDb;
//                refreshUI();
//            }
//
//            @Override
//            public void onFailure(String error) {
//                messageText.setText("Error loading currencies.");
//            }
//        });
//
//        db.getPlayerResources(currentUser, new DataBaseService.JSONCallback() {
//            @Override
//            public void onSuccess(JSONArray result) {
//                try {
//                    inventoryNames.clear();
//                    inventoryImages.clear();
//                    inventoryQuantities.clear();
//
//                    for (int i = 0; i < result.length(); i++) {
//                        JSONObject obj = result.getJSONObject(i);
//
//                        String itemName = obj.getString("item_name");
//                        int quantity = obj.getInt("quantity");
//
//                        inventoryNames.add(itemName);
//                        inventoryImages.add(getImageForItem(itemName));
//                        inventoryQuantities.add(quantity);
//                    }
//
//                    inventoryPage = 0;
//
//                    refreshUI();
//                } catch (Exception e) {
//                    messageText.setText("Error reading inventory.");
//                }
//            }
//
//            @Override
//            public void onFailure(String error) {
//                messageText.setText("Error loading inventory.");
//            }
//        });
//    }
    //M
// Replace loadMarketData() — keep currencies, ditch getPlayerResources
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

    // Load inventory from InventoryManager (slot-based), not from old PlayerResource table
    loadInventoryFromInventoryManager();
}

    // New helper — rebuilds local display lists from InventoryManager's in-memory state
    private void loadInventoryFromInventoryManager() {
        inventoryNames.clear();
        inventoryImages.clear();
        inventoryQuantities.clear();

        PlayerInventory inv = InventoryManager.getInstance().getInventory();
        if (inv == null) return;

        // Merge hotbar + backpack into the display lists
        for (InventorySlot slot : inv.getHotbar()) {
            if (slot != null && !slot.isEmpty()) addToLocalList(slot);
        }
        for (InventorySlot slot : inv.getBackpack()) {
            if (slot != null && !slot.isEmpty()) addToLocalList(slot);
        }

        inventoryPage = 0;
        refreshUI();
    }

    private void addToLocalList(InventorySlot slot) {
        String name = slot.getItem().getName();
        int idx = inventoryNames.indexOf(name);
        if (idx == -1) {
            inventoryNames.add(name);
            inventoryImages.add(slot.getItem().getDrawableRes());
            inventoryQuantities.add(slot.getQuantity());
        } else {
            inventoryQuantities.set(idx, inventoryQuantities.get(idx) + slot.getQuantity());
        }
    }

    private int getImageForItem(String itemName) {
        Items item = Items.fromName(itemName);

        if (item == null) return R.drawable.ic_settings;

        return item.getDrawableRes();
    }

    private void refreshUI() {
        String panelText =
                "Resources:\n" +
                        "Berries: " + berries + "\n" +
                        "Wood: " + wood + "\n" +
                        "Fish: " + fish + "\n" +
                        "Items: " + getTotalItemCount();

        String stallText =
                "Resources: " +
                        "Berries: " + berries + " | Wood: " + wood + " | Fish: " + fish +
                        " | Items: " + getTotalItemCount();

        inventoryPanel.setText(panelText);
        myStallResources.setText(stallText);
    }

    private int getTotalItemCount() {
        int total = 0;

        for (int quantity : inventoryQuantities) {
            total += quantity;
        }

        return total;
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
    @Override
    protected void onResume() {
        super.onResume();
        MusicController.resumeIfEnabled(this);
        if (hotbarManager != null)
            hotbarManager.refresh(findViewById(android.R.id.content));
    }
    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }


}