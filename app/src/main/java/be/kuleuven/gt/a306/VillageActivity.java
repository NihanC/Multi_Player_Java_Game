package be.kuleuven.gt.a306;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.ArrayList;
import java.util.List;

import be.kuleuven.gt.a306.Enums.Avatar;
import be.kuleuven.gt.a306.Enums.Level;
import be.kuleuven.gt.a306.Enums.MinigameType;
import be.kuleuven.gt.a306.House.PlayerHouse;
import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.helperclass.HotbarManager;
import be.kuleuven.gt.a306.helperclass.HudView;
import be.kuleuven.gt.a306.helperclass.InventoryManager;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;
import be.kuleuven.gt.a306.login.LoginPage;

public class VillageActivity extends AppCompatActivity {
    private HotbarManager hotbarManager;
    private static final float PIXELS_PER_SECOND = 300f;   // character walking speed
    private static final long MIN_DURATION_MS = 120;       // don't animate absurdly fast for tiny taps
    private static final int PORTAL_TRIGGER_RADIUS_PX = 60;

    private final List<View> marketPortals = new ArrayList<>();
    private final List<View> bankPortals = new ArrayList<>();
    private final List<View> housePortals = new ArrayList<>();
    private ConstraintLayout worldLayer;
    private ImageView character;
    private HudView hud;

    private final List<Portal> portals = new ArrayList<>();
    private AnimatorSet currentAnimation;
    private Button Btnlogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_village);

        worldLayer = findViewById(R.id.worldLayer);
        character = findViewById(R.id.avatar_default);
        hud = findViewById(R.id.hud);
        Btnlogout = findViewById(R.id.BtnLogout);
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
        Btnlogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginPage.class);
            startActivity(intent);
        });

        setupPortals();
        setupTapToMove();
//        setupSettingsButton();
    }

    private void setupPortals() {
        portals.add(new Portal(findViewById(R.id.portalGreen), MinigameType.POTION_BREWING));
        portals.add(new Portal(findViewById(R.id.forest), MinigameType.FOREST));
        portals.add(new Portal(findViewById(R.id.pond), MinigameType.FISHING));
        portals.add(new Portal(findViewById(R.id.bulletinBoard), MinigameType.FRIENDS));
        marketPortals.add(findViewById(R.id.market));
        bankPortals.add(findViewById(R.id.bank));
        housePortals.add(findViewById(R.id.houseLower));
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupTapToMove() {
        worldLayer.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                walkTo(event.getX(), event.getY());
                return true;
            }
            return false;
        });
    }

//    private void setupSettingsButton() {
//        ImageButton settings = findViewById(R.id.settingsButton);
//        settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
//    }

    private void walkTo(float targetX, float targetY) {
        if (currentAnimation != null && currentAnimation.isRunning()) {
            currentAnimation.cancel();
        }

        float destX = targetX - character.getWidth() / 2f;
        float destY = targetY - character.getHeight();

        float currentAbsX = character.getLeft() + character.getTranslationX();
        float currentAbsY = character.getTop() + character.getTranslationY();
        float translationTargetX = destX - character.getLeft();
        float translationTargetY = destY - character.getTop();

        float dx = destX - currentAbsX;
        float dy = destY - currentAbsY;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        long duration = Math.max(MIN_DURATION_MS, (long) (distance / PIXELS_PER_SECOND * 1000));

        ObjectAnimator animX = ObjectAnimator.ofFloat(character, "translationX", translationTargetX);
        ObjectAnimator animY = ObjectAnimator.ofFloat(character, "translationY", translationTargetY);

        currentAnimation = new AnimatorSet();
        currentAnimation.playTogether(animX, animY);
        currentAnimation.setDuration(duration);
        currentAnimation.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                checkPortalCollision();
            }
        });
        currentAnimation.start();
    }

    private void checkPortalCollision() {
        int[] charLoc = new int[2];
        character.getLocationOnScreen(charLoc);
        int charCenterX = charLoc[0] + character.getWidth() / 2;
        int charCenterY = charLoc[1] + character.getHeight() / 2;

        for (Portal portal : portals) {
            int[] portalLoc = new int[2];
            portal.view.getLocationOnScreen(portalLoc);
            int portalCenterX = portalLoc[0] + portal.view.getWidth() / 2;
            int portalCenterY = portalLoc[1] + portal.view.getHeight() / 2;

            int pdx = portalCenterX - charCenterX;
            int pdy = portalCenterY - charCenterY;
            double distance = Math.sqrt(pdx * pdx + pdy * pdy);

            android.util.Log.d("Village", "Char (" + charCenterX + "," + charCenterY +
                    ") vs portal " + portal.minigameType + " (" + portalCenterX + "," + portalCenterY +
                    "), distance=" + distance + ", trigger=" + (PORTAL_TRIGGER_RADIUS_PX + portal.view.getWidth() / 2.0));

            if (distance < PORTAL_TRIGGER_RADIUS_PX + portal.view.getWidth() / 2.0) {
                launchMinigame(portal.minigameType);
                return;
            }
        }

        for (View marketView : marketPortals) {
            int[] marketLoc = new int[2];
            marketView.getLocationOnScreen(marketLoc);
            int marketCenterX = marketLoc[0] + marketView.getWidth() / 2;
            int marketCenterY = marketLoc[1] + marketView.getHeight() / 2;

            int mdx = marketCenterX - charCenterX;
            int mdy = marketCenterY - charCenterY;
            double distance = Math.sqrt(mdx * mdx + mdy * mdy);

            if (distance < PORTAL_TRIGGER_RADIUS_PX + marketView.getWidth() / 2.0) {
                Intent intent = new Intent(this, MarketActivity.class);
                startActivity(intent);
                return;
            }
        }

        for (View bankView : bankPortals) {
            int[] bankLoc = new int[2];
            bankView.getLocationOnScreen(bankLoc);
            int bankCenterX = bankLoc[0] + bankView.getWidth() / 2;
            int bankCenterY = bankLoc[1] + bankView.getHeight() / 2;

            int bdx = bankCenterX - charCenterX;
            int bdy = bankCenterY - charCenterY;
            double distance = Math.sqrt(bdx * bdx + bdy * bdy);

            if (distance < PORTAL_TRIGGER_RADIUS_PX + bankView.getWidth() / 2.0) {
                Intent intent = new Intent(this, BankActivity.class);
                startActivity(intent);
                return;
            }
        }

        for (View houseView : housePortals) {
            int[] houseLoc = new int[2];
            houseView.getLocationOnScreen(houseLoc);

            int houseCenterX = houseLoc[0] + houseView.getWidth() / 2;
            int houseCenterY = houseLoc[1] + houseView.getHeight() / 2;

            int hdx = houseCenterX - charCenterX;
            int hdy = houseCenterY - charCenterY;
            double distance = Math.sqrt(hdx * hdx + hdy * hdy);

            if (distance < PORTAL_TRIGGER_RADIUS_PX + houseView.getWidth() / 2.0) {
                Intent intent = new Intent(this, PlayerHouse.class);
                startActivity(intent);
                return;
            }
        }
    }

    private void launchMinigame(MinigameType type) {
        MinigameLauncher.launch(this, type);
    }

    @Override
    protected void onResume() {
        Avatar current = PlayerState.getInstance().getAvatar();
        character.setImageResource(current.getDrawableRes());
        MusicController.resumeIfEnabled(this);
        if (hotbarManager != null)
            hotbarManager.refresh(findViewById(android.R.id.content));
        super.onResume();
    }

    private static class Portal {
        final View view;
        final MinigameType minigameType;

        Portal(View view, MinigameType minigameType) {
            this.view = view;
            this.minigameType = minigameType;
        }
    }
}