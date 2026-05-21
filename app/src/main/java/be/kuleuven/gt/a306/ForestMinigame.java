package be.kuleuven.gt.a306;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.helperclass.HotbarManager;
import be.kuleuven.gt.a306.helperclass.InventoryManager;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;
import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.helperclass.InventorySlot;

public class ForestMinigame extends AppCompatActivity {

    private TextView textTreeChop;
    private TextView textBerryGrab;

    private View treeButton1;
    private View treeButton2;

    private View berryButton1;
    private View berryButton2;
    private View berryButton3;
    private View berryButton4;

    private DataBaseService db;
    private String currentUser;

    private int wood = 0;
    private int berries = 0;
    private int fish = 0;
    private HotbarManager hotbarManager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forest_minigame);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button toVillage = findViewById(R.id.forestToVillage);

        toVillage.setOnClickListener(v -> {
            finish();
        });

        textTreeChop=findViewById(R.id.treeChopText);
        textBerryGrab=findViewById(R.id.berryGrabText);
        treeButton1=findViewById(R.id.tree1);
        treeButton2=findViewById(R.id.tree2);
        berryButton1=findViewById(R.id.berry1);
        berryButton2=findViewById(R.id.berry2);
        berryButton3=findViewById(R.id.berry3);
        berryButton4=findViewById(R.id.berry4);

        db = new DataBaseService(this);
        currentUser = PlayerState.getInstance().getUsername();

        loadCurrencies();

        //treeButton1.setOnClickListener(v -> showPopupTree("+10 wood", v));
        //treeButton2.setOnClickListener(v -> showPopupTree("+10 wood", v));
        //berryButton1.setOnClickListener(v -> showPopupBerry("+5 berries", v));
        //berryButton2.setOnClickListener(v -> showPopupBerry("+5 berries", v));
        //berryButton3.setOnClickListener(v -> showPopupBerry("+5 berries", v));
        //berryButton4.setOnClickListener(v -> showPopupBerry("+5 berries", v));

        treeButton1.setOnClickListener(v -> collectWood(v));
        treeButton2.setOnClickListener(v -> collectWood(v));

        berryButton1.setOnClickListener(v -> collectBerries(v));
        berryButton2.setOnClickListener(v -> collectBerries(v));
        berryButton3.setOnClickListener(v -> collectBerries(v));
        berryButton4.setOnClickListener(v -> collectBerries(v));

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
        //hotbarManager.enableWorldTap(findViewById(R.id.main));

    }

    private void consumeSelectedHotbarItem() {
        if (hotbarManager == null) return;

        int selectedIndex = hotbarManager.getSelectedIndex();
        InventorySlot slot = hotbarManager.getSelectedSlot();

        if (selectedIndex == -1 || slot == null || slot.isEmpty()) return;

        Items item = slot.getItem();
        String itemName = item.getName();

        InventoryManager.getInstance().getInventory().decreaseHotbarItem(selectedIndex);
        InventoryManager.getInstance().getInventory().decreaseBackpackItem(item);

        db.decreaseInventoryItem(
                PlayerState.getInstance().getPlayerId(),
                itemName,
                new DataBaseService.VolleyCallback() {
                    @Override
                    public void onSuccess(boolean result) {
                        db.deleteEmptyInventoryItems(
                                PlayerState.getInstance().getPlayerId(),
                                new DataBaseService.VolleyCallback() {
                                    @Override
                                    public void onSuccess(boolean result) {}

                                    @Override
                                    public void onFailure(String error) {}
                                }
                        );
                    }

                    @Override
                    public void onFailure(String error) {}
                }
        );

        hotbarManager.refresh(findViewById(android.R.id.content));
    }

    private Items getSelectedHotbarItem() {
        if (hotbarManager == null) return null;
        return hotbarManager.getSelectedItem();
    }
    private void loadCurrencies() {
        db.getPlayerCurrencies(currentUser, new DataBaseService.CurrencyCallback() {
            @Override
            public void onSuccess(int woodDb, int berryDb, int fishDb) {
                wood = woodDb;
                berries = berryDb;
                fish = fishDb;

                PlayerState.getInstance().setWood(woodDb);
                PlayerState.getInstance().setBerry(berryDb);
                PlayerState.getInstance().setFish(fishDb);
            }

            @Override
            public void onFailure(String error) {
                showPopupTree("Error loading resources", treeButton1);
            }
        });
    }

    private void collectWood(View v) {
        Items selected = getSelectedHotbarItem();

        int amount = 2;

        if (selected != null) {
            amount = selected.getForestWoodPower();
        }

        wood += amount;
        PlayerState.getInstance().setWood(wood);
        PlayerState.getInstance().setBerry(berries);
        PlayerState.getInstance().setFish(fish);
        PlayerState.getInstance().addXp(5);

        int finalAmount = amount;
        int finalXp = PlayerState.getInstance().getXp();

        db.updatePlayerCurrencies(currentUser, wood, berries, fish, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean result) {
                db.updatePlayerStats(currentUser, finalXp, new DataBaseService.VolleyCallback() {
                    @Override
                    public void onSuccess(boolean result) {}

                    @Override
                    public void onFailure(String error) {}
                });

                consumeSelectedHotbarItem();
                showPopupTree("+" + finalAmount + " wood\n+5 XP", v);
            }

            @Override
            public void onFailure(String error) {
                wood -= finalAmount;
                showPopupTree("Error saving wood", v);
            }
        });
    }

    private void collectBerries(View v) {
        Items selected = getSelectedHotbarItem();

        int amount = 2;

        if (selected != null) {
            amount = selected.getForestBerryPower();
        }

        berries += amount;
        PlayerState.getInstance().setWood(wood);
        PlayerState.getInstance().setBerry(berries);
        PlayerState.getInstance().setFish(fish);
        PlayerState.getInstance().addXp(5);

        int finalAmount = amount;
        int finalXp = PlayerState.getInstance().getXp();

        db.updatePlayerCurrencies(currentUser, wood, berries, fish, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean result) {
                db.updatePlayerStats(currentUser, finalXp, new DataBaseService.VolleyCallback() {
                    @Override
                    public void onSuccess(boolean result) {}

                    @Override
                    public void onFailure(String error) {}
                });

                consumeSelectedHotbarItem();
                showPopupBerry("+" + finalAmount + " berries\n+5 XP", v);
            }

            @Override
            public void onFailure(String error) {
                berries -= finalAmount;
                showPopupBerry("Error saving berries", v);
            }
        });
    }

    private void showPopupTree(String text, View clickedView){
        textTreeChop.animate().cancel();

        textTreeChop.setText(text);
        textTreeChop.setVisibility(View.VISIBLE);
        textTreeChop.setAlpha(1f);

        textTreeChop.measure(
                View.MeasureSpec.UNSPECIFIED,
                View.MeasureSpec.UNSPECIFIED
        );

        float centerX = clickedView.getX() + clickedView.getWidth() / 2f;
        float centerY = clickedView.getY() + clickedView.getHeight() / 2f;

        float startX = centerX + 50f;
        float startY = centerY + 25f;

        float endY = centerY - 75f;

        textTreeChop.setX(startX);
        textTreeChop.setY(startY);

        textTreeChop.animate()
                .x(startX)
                .y(endY)
                .alpha(0f)
                .setDuration(1000)
                .withEndAction(() -> {
                    textTreeChop.setVisibility(View.GONE);
                    textTreeChop.setAlpha(1f);
                })
                .start();




    }

    private void showPopupBerry(String text, View clickedView){
        textBerryGrab.animate().cancel();

        textBerryGrab.setText(text);
        textBerryGrab.setVisibility(View.VISIBLE);
        textBerryGrab.setAlpha(1f);

        textBerryGrab.measure(
                View.MeasureSpec.UNSPECIFIED,
                View.MeasureSpec.UNSPECIFIED
        );

        float centerX = clickedView.getX() + clickedView.getWidth() / 2f;
        float centerY = clickedView.getY() + clickedView.getHeight() / 2f;

        float startX = centerX + 125f;
        float startY = centerY + 25f;

        float endY = centerY - 75f;

        textBerryGrab.setX(startX);
        textBerryGrab.setY(startY);

        textBerryGrab.animate()
                .x(startX)
                .y(endY)
                .alpha(0f)
                .setDuration(1000)
                .withEndAction(() -> {
                    textBerryGrab.setVisibility(View.GONE);
                    textBerryGrab.setAlpha(1f);
                })
                .start();
    }
    @Override
    protected void onResume() {
        MusicController.resumeIfEnabled(this);
        if (hotbarManager != null)
            hotbarManager.refresh(findViewById(android.R.id.content));
        super.onResume();
    }
}