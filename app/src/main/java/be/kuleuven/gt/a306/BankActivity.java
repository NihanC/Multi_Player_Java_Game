package be.kuleuven.gt.a306;

import android.app.AlertDialog;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import be.kuleuven.gt.a306.Enums.Currency;
import be.kuleuven.gt.a306.helperclass.SessionManager;
import android.widget.ProgressBar;

public class BankActivity extends AppCompatActivity {

    private String selectedItem = null;
    private FrameLayout selectedSlotFrame = null;
    private String[] friends = {};
    private ArrayList<String> inventoryItemNames = new ArrayList<>();
    private ArrayList<Integer> inventoryItems = new ArrayList<>();
    private ArrayList<String> postBoxItemNames = new ArrayList<>();
    private ArrayList<Integer> postBoxItems = new ArrayList<>();
    private ArrayList<String> postBoxSenders = new ArrayList<>();
    private ArrayList<Integer> postBoxQuantities = new ArrayList<>();
    private ArrayList<Integer> postBoxIds = new ArrayList<>();
    private LinearLayout inventoryLayout;
    private LinearLayout postBoxLayout;
    private String currentUser = "testuser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_bank);

        // Get username from SessionManager
        SessionManager session = SessionManager.getInstance();
        if (session.getUsername() != null && !session.getUsername().isEmpty()) {
            currentUser = session.getUsername();
        } else if (getIntent().hasExtra("username")) {
            currentUser = getIntent().getStringExtra("username");
        }

        inventoryLayout = findViewById(R.id.inventorySlots);
        postBoxLayout = findViewById(R.id.postBoxSlots);

        // Show XP from PlayerState
        PlayerState state = PlayerState.getInstance();
        TextView xpText = findViewById(R.id.xpText);
        if (xpText != null) xpText.setText("XP " + state.getXp());

        loadInventoryFromDatabase();
        loadPostBoxFromDatabase();
        loadFriendsFromDatabase();
        loadPlayerStats();

        findViewById(R.id.settingsBtn).setOnClickListener(v ->
                Toast.makeText(this, "Settings coming soon!", Toast.LENGTH_SHORT).show()
        );
        findViewById(R.id.exitBtn).setOnClickListener(v -> finish());

        findViewById(R.id.sendBtn).setOnClickListener(v -> {
            if (selectedItem == null) {
                Toast.makeText(this, "Pick an item first!", Toast.LENGTH_SHORT).show();
            } else {
                showFriendSelector();
            }
        });
    }

    //database

    private void loadInventoryFromDatabase() {
        DataBaseService db = new DataBaseService(this);
        inventoryItems.clear();
        inventoryItemNames.clear();

        db.getPlayerCurrencies(currentUser, new DataBaseService.CurrencyCallback() {
            @Override
            public void onSuccess(int wood, int berry, int fish) {
                // Add currencies with quantities
                if (wood > 0) {
                    inventoryItemNames.add("Wood x" + wood);
                    inventoryItems.add(R.drawable.ic_wood);
                }
                if (berry > 0) {
                    inventoryItemNames.add("Berry x" + berry);
                    inventoryItems.add(R.drawable.ic_berries);
                }
                if (fish > 0) {
                    inventoryItemNames.add("Fish x" + fish);
                    inventoryItems.add(R.drawable.ic_fish1);
                }

                // Load items from PlayerResource
                db.getPlayerResources(currentUser, new DataBaseService.JSONCallback() {
                    @Override
                    public void onSuccess(JSONArray items) {
                        try {
                            for (int i = 0; i < items.length(); i++) {
                                JSONObject obj = items.getJSONObject(i);
                                String name = obj.getString("item_name");
                                int qty = obj.getInt("quantity");
                                inventoryItemNames.add(name + " x" + qty);
                                inventoryItems.add(getImageForItem(name));
                            }
                            refreshInventory();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    @Override
                    public void onFailure(String error) {
                        refreshInventory();
                    }
                });
            }
            @Override
            public void onFailure(String error) {
                Toast.makeText(BankActivity.this, "Failed to load inventory", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadPostBoxFromDatabase() {
        DataBaseService db = new DataBaseService(this);
        db.getPostBox(currentUser, new DataBaseService.JSONCallback() {
            @Override
            public void onSuccess(JSONArray items) {
                try {
                    postBoxItems.clear();
                    postBoxItemNames.clear();
                    postBoxSenders.clear();
                    postBoxQuantities.clear();
                    postBoxIds.clear();
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject obj = items.getJSONObject(i);
                        String name = obj.getString("item");
                        String sender = obj.getString("from_username");
                        int quantity = obj.getInt("quantity");
                        int id = obj.getInt("id");
                        postBoxItemNames.add(name);
                        postBoxSenders.add(sender);
                        postBoxQuantities.add(quantity);
                        postBoxIds.add(id);
                        postBoxItems.add(getImageForItem(name));
                    }
                    refreshPostBox();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(String error) {
                Toast.makeText(BankActivity.this, "Failed to load post box", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFriendsFromDatabase() {
        DataBaseService db = new DataBaseService(this);
        db.getFriends(currentUser, new DataBaseService.JSONCallback() {
            @Override
            public void onSuccess(JSONArray result) {
                try {
                    if (result != null && result.length() > 0) {
                        friends = new String[result.length()];
                        for (int i = 0; i < result.length(); i++) {
                            friends[i] = result.getJSONObject(i).getString("friend_username");
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override
            public void onFailure(String error) {
                Toast.makeText(BankActivity.this, "Failed to load friends", Toast.LENGTH_SHORT).show();
            }
        });
    }

    //inventory methods

    private void refreshInventory() {
        inventoryLayout.removeAllViews();
        for (int i = 0; i < 7; i++) {
            FrameLayout slot = createSlot();
            if (i < inventoryItems.size()) {
                int imageRes = inventoryItems.get(i);
                String itemName = inventoryItemNames.get(i);
                slot.addView(createImageView(imageRes));

                // Add quantity badge
                if (itemName.contains(" x")) {
                    TextView badge = new TextView(this);
                    FrameLayout.LayoutParams badgeParams = new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.WRAP_CONTENT,
                            FrameLayout.LayoutParams.WRAP_CONTENT
                    );
                    badgeParams.gravity = Gravity.BOTTOM | Gravity.END;
                    badge.setLayoutParams(badgeParams);
                    badge.setText(itemName.split(" x")[1]);
                    badge.setTextColor(0xFFFFFFFF);
                    badge.setTextSize(10);
                    badge.setBackgroundColor(0xFF5C3A1E);
                    badge.setPadding(4, 2, 4, 2);
                    slot.addView(badge);
                }

                final int index = i;
                slot.setOnClickListener(v -> onInventorySlotClicked(slot, imageRes, itemName, index));
            }
            inventoryLayout.addView(slot);
        }
    }

    private void onInventorySlotClicked(FrameLayout slot, int imageRes, String itemName, int index) {
        if (selectedSlotFrame != null) selectedSlotFrame.setBackgroundColor(0xFFBF8F65);
        if (selectedSlotFrame == slot) {
            selectedItem = null;
            selectedSlotFrame = null;
            clearSendSlot();
        } else {
            selectedSlotFrame = slot;
            selectedItem = itemName.contains(" x") ? itemName.split(" x")[0] : itemName;
            slot.setBackgroundColor(0xFF5C3A1E);
            FrameLayout sendSlot = findViewById(R.id.selectedItemSlot);
            sendSlot.removeAllViews();
            sendSlot.addView(createImageView(imageRes));
            Toast.makeText(this, itemName + " selected!", Toast.LENGTH_SHORT).show();
        }
    }

    //post box methods
    private void refreshPostBox() {
        postBoxLayout.removeAllViews();
        for (int i = 0; i < 7; i++) {
            FrameLayout slot = createSlot();
            if (i < postBoxItems.size()) {
                int imageRes = postBoxItems.get(i);
                String itemName = postBoxItemNames.get(i);
                String sender = postBoxSenders.get(i);
                int quantity = postBoxQuantities.get(i);

                slot.addView(createImageView(imageRes));

                TextView badge = new TextView(this);
                FrameLayout.LayoutParams badgeParams = new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT
                );
                badgeParams.gravity = Gravity.BOTTOM | Gravity.END;
                badge.setLayoutParams(badgeParams);
                badge.setText(String.valueOf(quantity));
                badge.setTextColor(0xFFFFFFFF);
                badge.setTextSize(10);
                badge.setBackgroundColor(0xFF5C3A1E);
                badge.setPadding(4, 2, 4, 2);
                slot.addView(badge);

                final int index = i;
                slot.setOnClickListener(v -> onPostBoxSlotClicked(slot, imageRes, itemName, sender, quantity, index));
            }
            postBoxLayout.addView(slot);
        }
    }

    private void onPostBoxSlotClicked(FrameLayout slot, int imageRes, String itemName, String sender, int quantity, int index) {
        new AlertDialog.Builder(this)
                .setTitle("Collect Item")
                .setMessage("Add 1 " + itemName + " from " + sender + " to your inventory?\n(" + quantity + " remaining)")
                .setPositiveButton("Collect 1", (dialog, which) -> {
                    int itemId = postBoxIds.get(index);
                    DataBaseService db = new DataBaseService(this);
                    db.collectItem(itemId, new DataBaseService.VolleyCallback() {
                        @Override
                        public void onSuccess(boolean result) {
                            // Update currencies in database
                            SessionManager session = SessionManager.getInstance();
                            if (itemName.equalsIgnoreCase("fish")) session.setFish(session.getFish() + 1);
                            else if (itemName.equalsIgnoreCase("wood")) session.setWood(session.getWood() + 1);
                            else if (itemName.equalsIgnoreCase("berry")) session.setBerry(session.getBerry() + 1);
                            db.updatePlayerCurrencies(currentUser, session.getWood(), session.getBerry(), session.getFish(), new DataBaseService.VolleyCallback() {
                                @Override public void onSuccess(boolean r) { loadInventoryFromDatabase(); }
                                @Override public void onFailure(String e) {}
                            });
                        }
                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(BankActivity.this, "Failed to collect item", Toast.LENGTH_SHORT).show();
                        }
                    });

                    if (quantity - 1 <= 0) {
                        postBoxItems.remove(index);
                        postBoxItemNames.remove(index);
                        postBoxSenders.remove(index);
                        postBoxQuantities.remove(index);
                        postBoxIds.remove(index);
                    } else {
                        postBoxQuantities.set(index, quantity - 1);
                    }
                    refreshPostBox();
                    Toast.makeText(this, itemName + " added to inventory!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    //friend selector

    private void showFriendSelector() {
        if (friends.length == 0) {
            Toast.makeText(this, "No friends found!", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Send " + selectedItem + " to:")
                .setItems(friends, (dialog, which) -> {
                    String friendName = friends[which];
                    DataBaseService db = new DataBaseService(this);
                    db.sendItem(currentUser, friendName, selectedItem, 1, new DataBaseService.VolleyCallback() {
                        @Override
                        public void onSuccess(boolean result) {
                            Toast.makeText(BankActivity.this, selectedItem + " sent to " + friendName + "! 🎉", Toast.LENGTH_SHORT).show();
                            clearSendSlot();

                            // Decrease quantity in database
                            SessionManager session = SessionManager.getInstance();
                            String itemLower = selectedItem.toLowerCase();

                            if (itemLower.equals("wood")) {
                                session.setWood(session.getWood() - 1);
                                db.updatePlayerCurrencies(currentUser, session.getWood(), session.getBerry(), session.getFish(), new DataBaseService.VolleyCallback() {
                                    @Override public void onSuccess(boolean r) { loadInventoryFromDatabase(); }
                                    @Override public void onFailure(String e) {}
                                });
                            } else if (itemLower.equals("berry")) {
                                session.setBerry(session.getBerry() - 1);
                                db.updatePlayerCurrencies(currentUser, session.getWood(), session.getBerry(), session.getFish(), new DataBaseService.VolleyCallback() {
                                    @Override public void onSuccess(boolean r) { loadInventoryFromDatabase(); }
                                    @Override public void onFailure(String e) {}
                                });
                            } else if (itemLower.equals("fish")) {
                                session.setFish(session.getFish() - 1);
                                db.updatePlayerCurrencies(currentUser, session.getWood(), session.getBerry(), session.getFish(), new DataBaseService.VolleyCallback() {
                                    @Override public void onSuccess(boolean r) { loadInventoryFromDatabase(); }
                                    @Override public void onFailure(String e) {}
                                });
                            } else {
                                // For items like Axe, Potions etc.
                                db.removePlayerResource(currentUser, selectedItem, new DataBaseService.VolleyCallback() {
                                    @Override public void onSuccess(boolean r) { loadInventoryFromDatabase(); }
                                    @Override public void onFailure(String e) {}
                                });
                            }
                        }
                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(BankActivity.this, "Failed to send item", Toast.LENGTH_SHORT).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    //helper methods

    private int getImageForItem(String name) {
        if (name == null) return R.drawable.ic_settings;
        switch (name.toLowerCase().trim()) {
            case "berry":
            case "berries": return R.drawable.ic_berries;
            case "wood": return R.drawable.ic_wood;
            case "fish": return R.drawable.ic_fish1;
            case "axe": return R.drawable.axefinal;
            case "reinforced axe": return R.drawable.betteraxe;
            case "sword": return R.drawable.sword;
            case "wand": return R.drawable.wand;
            case "time potion": return R.drawable.ic_potion;
            case "x2 resource potion": return R.drawable.potion_resources;
            case "x2 xp potion": return R.drawable.potion_xp;
            case "flower seed":
            case "magic seed":
            case "tree seed": return R.drawable.ic_settings;
            default: return R.drawable.ic_settings;
        }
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

    private void clearSendSlot() {
        if (selectedSlotFrame != null) {
            selectedSlotFrame.setBackgroundColor(0xFFBF8F65);
            selectedSlotFrame = null;
        }
        selectedItem = null;
        FrameLayout sendSlot = findViewById(R.id.selectedItemSlot);
        if (sendSlot != null) sendSlot.removeAllViews();
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
    private void loadPlayerStats() {
        DataBaseService db = new DataBaseService(this);
        db.getPlayerCurrencies(currentUser, new DataBaseService.CurrencyCallback() {
            @Override
            public void onSuccess(int wood, int berry, int fish) {
                SessionManager session = SessionManager.getInstance();
                session.setWood(wood);
                session.setBerry(berry);
                session.setFish(fish);

                ProgressBar stat1Bar = findViewById(R.id.stat1Bar);
                ProgressBar stat2Bar = findViewById(R.id.stat2Bar);
                ProgressBar stat3Bar = findViewById(R.id.stat3Bar);

                if (stat1Bar != null) stat1Bar.setProgress(Math.min(berry, 100));
                if (stat2Bar != null) stat2Bar.setProgress(Math.min(wood, 100));
                if (stat3Bar != null) stat3Bar.setProgress(Math.min(fish, 100));
            }
            @Override
            public void onFailure(String error) {}
        });
    }
}