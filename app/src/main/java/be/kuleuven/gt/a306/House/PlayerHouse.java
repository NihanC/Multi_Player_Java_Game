package be.kuleuven.gt.a306.House;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import be.kuleuven.gt.a306.DataBaseService;
import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.R;
import be.kuleuven.gt.a306.SettingsActivity;
import be.kuleuven.gt.a306.helperclass.HotbarManager;
import be.kuleuven.gt.a306.helperclass.InventoryManager;
import be.kuleuven.gt.a306.helperclass.InventorySlot;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;

public class PlayerHouse extends AppCompatActivity {

    private HotbarManager hotbarManager;
    // NEW — no listener, no implements

    //    private final HotbarManager.OnItemUsedListener hotbarListener =
//            new HotbarManager.OnItemUsedListener() {
//                @Override
//                public void onItemConsumed(int slotIndex, InventorySlot slot) {
//                    // TODO: apply consumable effect e.g. speed boost, heal
//                    Toast.makeText(PlayerHouse.this,
//                            "Used: " + slot.getItem().getName(), Toast.LENGTH_SHORT).show();
//                }
//                @Override
//                public void onItemEquipped(int slotIndex, InventorySlot slot) {
//                    // TODO: set active tool e.g. switch to axe mode
//                    Toast.makeText(PlayerHouse.this,
//                            "Equipped: " + slot.getItem().getName(), Toast.LENGTH_SHORT).show();
//                }
//            };
    private ImageView houseBed;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_player_house);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        hotbarManager = new HotbarManager(this, findViewById(android.R.id.content));

        Button toVillage = findViewById(R.id.houseToVillage);

        toVillage.setOnClickListener(v -> {
            finish();
        });

        View drawerClickArea = findViewById(R.id.drawerClickArea);

        drawerClickArea.setOnClickListener(v -> {
            Intent intent = new Intent(this, ClosetActivity.class);
            startActivity(intent);
        });

//        //for now, I'll try the settings with the backpack
//        View ic_settings = findViewById(R.id.ic_settings);
//
//        ic_settings.setOnClickListener(v -> {
//            Intent intent = new Intent(this, SettingsActivity.class);
//            startActivity(intent);
//        });

        findViewById(R.id.backpack).setOnClickListener(v ->
                startActivity(new Intent(this, BackpackActivity.class))
        );

        View rootView = findViewById(R.id.main); // e.g. R.id.main or R.id.forestRoot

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
    }
    @Override
    protected void onResume() {
        super.onResume();
        MusicController.resumeIfEnabled(this);
        if (hotbarManager != null)
            hotbarManager.refresh(findViewById(android.R.id.content));
    }
}