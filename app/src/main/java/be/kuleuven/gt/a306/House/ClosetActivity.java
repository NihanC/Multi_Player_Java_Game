package be.kuleuven.gt.a306.House;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import be.kuleuven.gt.a306.DataBaseService;
import be.kuleuven.gt.a306.Enums.Avatar;
import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.PlayerState;
import be.kuleuven.gt.a306.R;

public class ClosetActivity extends AppCompatActivity {
    private LinearLayout avatarContainer;
    private Avatar selectedAvatar;
    private View selectedCard;
    private int playerLevel;
    private DataBaseService db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_closet);
        avatarContainer = findViewById(R.id.avatarContainer);
        db = new DataBaseService(this);
        // Get player level and current avatar passed from VillageActivity
        playerLevel   = PlayerState.getInstance().getLevel();
        selectedAvatar = PlayerState.getInstance().getAvatar();
        buildAvatarList();
        findViewById(R.id.btnGoBack).setOnClickListener(v -> goBackToHouse());

    }

    private void buildAvatarList() {
        for (Avatar avatar : Avatar.values()) {
            // Inflate the card layout
            View card = LayoutInflater.from(this)
                    .inflate(R.layout.item_avatar, avatarContainer, false);

            LinearLayout avatarCard = card.findViewById(R.id.avatarCard);
            ImageView avatarImage = card.findViewById(R.id.avatarImage);
            TextView avatarName = card.findViewById(R.id.avatarName);
            TextView avatarLevel = card.findViewById(R.id.avatarLevel);

            boolean isUnlocked = playerLevel >= avatar.getRequiredLevel();

            // Set image: gray placeholder if locked, real image if unlocked
            if (isUnlocked) {
                avatarImage.setImageResource(avatar.getDrawableRes());
                avatarImage.setColorFilter(null);
            } else {
                avatarImage.setImageResource(avatar.getDrawableRes());
                // Apply gray color filter to lock it visually
                avatarImage.setColorFilter(
                        android.graphics.Color.GRAY,
                        android.graphics.PorterDuff.Mode.MULTIPLY
                );
            }

            avatarName.setText(avatar.getName());
            avatarLevel.setText(avatar.getRequiredLevel() == 0
                    ? "Default"
                    : "Level " + avatar.getRequiredLevel());

            // Highlight currently selected avatar on load
            if (avatar == selectedAvatar) {
                avatarCard.setBackgroundResource(R.drawable.border_selected);
                selectedCard = avatarCard;
            }

            // Handle click
            avatarCard.setOnClickListener(v -> {
                if (!isUnlocked) {
                    Toast.makeText(this,
                            "Not enough level. Avatar unlocked at Level " + avatar.getRequiredLevel(),
                            Toast.LENGTH_LONG).show();
                    return;
                }

                // Deselect previous card
                if (selectedCard != null) {
                    selectedCard.setBackgroundResource(R.drawable.border_unselected);
                }

                // Select new card
                avatarCard.setBackgroundResource(R.drawable.border_selected);
                selectedCard = avatarCard;
                selectedAvatar = avatar;
            });

            avatarContainer.addView(card);
        }
    }
    private void goBackToHouse() {
        PlayerState.getInstance().setAvatar(selectedAvatar); // save globally
        int playerId = PlayerState.getInstance().getPlayerId();
        db.updateAvatar(selectedAvatar.name(), playerId);
        Intent intent = new Intent(this, PlayerHouse.class);
        intent.putExtra("selectedAvatar", selectedAvatar.name());
        intent.putExtra("playerLevel", playerLevel);
        startActivity(intent);
        finish();
    }
    @Override
    protected void onResume() {
        super.onResume();
        MusicController.resumeIfEnabled(this);
    }

}