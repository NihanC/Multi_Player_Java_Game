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

public class BankActivity extends AppCompatActivity {

    private String selectedItem = null;
    private FrameLayout selectedSlotFrame = null;
    private String[] friends = {};
    private ArrayList<String> inventoryItemNames = new ArrayList<>();
    private ArrayList<Integer> inventoryItems = new ArrayList<>();
    private ArrayList<String> postBoxItemNames = new ArrayList<>();
    private ArrayList<Integer> postBoxItems = new ArrayList<>();
    private ArrayList<String> postBoxSenders = new ArrayList<>();
    private LinearLayout inventoryLayout;
    private LinearLayout postBoxLayout;
    private String currentUser = "testuser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_bank);

        ImageView bankIcon = findViewById(R.id.bankIcon);

        bankIcon.setOnClickListener(v -> {
            finish();
        });

        if (getIntent().hasExtra("username")) {
            currentUser = getIntent().getStringExtra("username");
        }

        inventoryLayout = findViewById(R.id.inventorySlots);
        postBoxLayout = findViewById(R.id.postBoxSlots);

        PlayerState state = PlayerState.getInstance();
        TextView xpText = findViewById(R.id.xpText);
        TextView goldText = findViewById(R.id.goldText);
        if (xpText != null) xpText.setText("XP " + state.getXp());
        if (goldText != null) goldText.setText("gold " + state.getGold());

        loadInventoryFromDatabase();
        loadPostBoxFromDatabase();
        loadFriendsFromDatabase();

        findViewById(R.id.settingsBtn).setOnClickListener(v ->
                Toast.makeText(this, "Settings coming soon!", Toast.LENGTH_SHORT).show()
        );

        findViewById(R.id.sendBtn).setOnClickListener(v -> {
            if (selectedItem == null) {
                Toast.makeText(this, "Pick an item first!", Toast.LENGTH_SHORT).show();
            } else {
                showFriendSelector();
            }
        });
    }

    private void loadInventoryFromDatabase() {
        new Thread(() -> {
            DataBaseService db = new DataBaseService(this);
            JSONArray items = db.getInventory(currentUser);
            runOnUiThread(() -> {
                try {
                    inventoryItems.clear();
                    inventoryItemNames.clear();
                    if (items != null) {
                        for (int i = 0; i < items.length(); i++) {
                            JSONObject obj = items.getJSONObject(i);
                            String name = obj.getString("name");
                            inventoryItemNames.add(name);
                            inventoryItems.add(getImageForItem(name));
                        }
                    }
                    refreshInventory();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }).start();
    }

    private void loadPostBoxFromDatabase() {
        new Thread(() -> {
            DataBaseService db = new DataBaseService(this);
            JSONArray items = db.getPostBox(currentUser);
            runOnUiThread(() -> {
                try {
                    postBoxItems.clear();
                    postBoxItemNames.clear();
                    postBoxSenders.clear();
                    if (items != null) {
                        for (int i = 0; i < items.length(); i++) {
                            JSONObject obj = items.getJSONObject(i);
                            String name = obj.getString("item");
                            String sender = obj.getString("from_username");
                            postBoxItemNames.add(name);
                            postBoxSenders.add(sender);
                            postBoxItems.add(getImageForItem(name));
                        }
                    }
                    refreshPostBox();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }).start();
    }

    private void loadFriendsFromDatabase() {
        new Thread(() -> {
            DataBaseService db = new DataBaseService(this);
            JSONArray result = db.getFriends(currentUser);
            runOnUiThread(() -> {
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
            });
        }).start();
    }

    private void refreshInventory() {
        inventoryLayout.removeAllViews();
        for (int i = 0; i < 7; i++) {
            FrameLayout slot = createSlot();
            if (i < inventoryItems.size()) {
                int imageRes = inventoryItems.get(i);
                String itemName = inventoryItemNames.get(i);
                slot.addView(createImageView(imageRes));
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
            selectedItem = itemName;
            slot.setBackgroundColor(0xFF5C3A1E);
            FrameLayout sendSlot = findViewById(R.id.selectedItemSlot);
            sendSlot.removeAllViews();
            sendSlot.addView(createImageView(imageRes));
            Toast.makeText(this, itemName + " selected!", Toast.LENGTH_SHORT).show();
        }
    }

    private void refreshPostBox() {
        postBoxLayout.removeAllViews();
        for (int i = 0; i < 7; i++) {
            FrameLayout slot = createSlot();
            if (i < postBoxItems.size()) {
                int imageRes = postBoxItems.get(i);
                String itemName = postBoxItemNames.get(i);
                String sender = postBoxSenders.get(i);
                slot.addView(createImageView(imageRes));
                final int index = i;
                slot.setOnClickListener(v -> onPostBoxSlotClicked(slot, imageRes, itemName, sender, index));
            }
            postBoxLayout.addView(slot);
        }
    }

    private void onPostBoxSlotClicked(FrameLayout slot, int imageRes, String itemName, String sender, int index) {
        new AlertDialog.Builder(this)
                .setTitle("Collect Item")
                .setMessage("Add " + itemName + " from " + sender + " to your inventory?")
                .setPositiveButton("Collect", (dialog, which) -> {
                    postBoxItems.remove(index);
                    postBoxItemNames.remove(index);
                    postBoxSenders.remove(index);
                    inventoryItems.add(imageRes);
                    inventoryItemNames.add(itemName);
                    refreshInventory();
                    refreshPostBox();
                    Toast.makeText(this, itemName + " added to inventory!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showFriendSelector() {
        if (friends.length == 0) {
            Toast.makeText(this, "No friends found!", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Send " + selectedItem + " to:")
                .setItems(friends, (dialog, which) -> {
                    String friendName = friends[which];
                    new Thread(() -> {
                        DataBaseService db = new DataBaseService(this);
                        db.sendItem(currentUser, friendName, selectedItem, 1);
                        runOnUiThread(() -> {
                            Toast.makeText(this, selectedItem + " sent to " + friendName + "! 🎉", Toast.LENGTH_SHORT).show();
                            clearSendSlot();
                        });
                    }).start();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private int getImageForItem(String name) {
        switch (name.toLowerCase()) {
            case "berries": return R.drawable.ic_berries;
            case "wood": return R.drawable.ic_wood;
            case "potion": return R.drawable.ic_potion;
            case "crystal": return R.drawable.ic_crystal;
            case "money_bag": return R.drawable.ic_money_bag;
            case "fish": return R.drawable.ic_fish1;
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
}