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
import android.widget.Toast;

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
import be.kuleuven.gt.a306.helperclass.LevelRules;

public class VillageActivity extends AppCompatActivity {
    private HotbarManager hotbarManager;
    private static final float PIXELS_PER_SECOND = 300f;   // character walking speed
    private static final long MIN_DURATION_MS = 120;       // don't animate absurdly fast for tiny taps
    private static final int PORTAL_TRIGGER_RADIUS_PX = 60;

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
        InventoryManager.getInstance().ensureLoaded(this, () ->
                hotbarManager.refresh(findViewById(android.R.id.content)));
        Btnlogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginPage.class);
            startActivity(intent);
        });

        setupPortals();
        setupTapToMove();
    }

    private void setupPortals() {
        portals.clear();
        portals.add(new Portal(findViewById(R.id.mountain), 5, () -> launchMinigame(MinigameType.MONSTER)));

        portals.add(new Portal(findViewById(R.id.forest), 1, () -> launchMinigame(MinigameType.FOREST)));

        portals.add(new Portal(findViewById(R.id.bulletinBoard), 1, () -> launchMinigame(MinigameType.FRIENDS)));

        portals.add(new Portal(findViewById(R.id.market), 1, () -> startActivity(new Intent(this, MarketActivity.class))));

        portals.add(new Portal(findViewById(R.id.bank), 1, () -> startActivity(new Intent(this, BankActivity.class))));

        portals.add(new Portal(findViewById(R.id.houseLower), 1, () -> startActivity(new Intent(this, PlayerHouse.class))));

        portals.add(new Portal(findViewById(R.id.pond), 2, () -> launchMinigame(MinigameType.FISHING)));

        portals.add(new Portal(findViewById(R.id.portalGreen), 3, () -> launchMinigame(MinigameType.POTION_BREWING)));

        portals.add(new Portal(findViewById(R.id.spellAcademyPortal), 4, () -> launchMinigame(MinigameType.SPELL_ACADEMY)));


    }

    @SuppressLint("ClickableViewAccessibility")
    private void setupTapToMove() {
        worldLayer.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                hotbarManager.onWorldTap(event.getX(), event.getY(), null);
                walkTo(event.getX(), event.getY());
                return true;
            }
            return false;
        });
    }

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

            if (distance < PORTAL_TRIGGER_RADIUS_PX + portal.view.getWidth() / 2.0) {
                int currentLevel = PlayerState.getInstance().getLevel();
                if (currentLevel < portal.requiredLevel) {
                    Toast.makeText(this,
                            "Reach level " + portal.requiredLevel + " to unlock this area",
                            Toast.LENGTH_SHORT).show();
                } else {
                    portal.onEnter.run();
                }
                return;
            }
        }
    }

    private void launchMinigame(MinigameType type) {
        MinigameLauncher.launch(this, type);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Avatar current = PlayerState.getInstance().getAvatar();
        character.setImageResource(current.getDrawableRes());
        MusicController.resumeIfEnabled(this);
        if (hotbarManager != null)
            hotbarManager.refresh(findViewById(android.R.id.content));
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Unregister from InventoryManager to prevent memory leaks.
        if (hotbarManager != null) hotbarManager.detach();
    }
    private static class Portal {
        final View view;
        final Runnable onEnter;
        final int requiredLevel;

        Portal(View view, int requiredLevel, Runnable onEnter) {
            this.view = view;
            this.requiredLevel = requiredLevel;
            this.onEnter = onEnter;
        }
    }
}