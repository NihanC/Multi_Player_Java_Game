package be.kuleuven.gt.a306;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
public class VillageActivity extends AppCompatActivity {

    private static final float PIXELS_PER_SECOND = 300f;   // character walking speed
    private static final long MIN_DURATION_MS = 120;       // don't animate absurdly fast for tiny taps
    private static final int PORTAL_TRIGGER_RADIUS_PX = 60;

    private FrameLayout worldLayer;
    private ImageView character;
    private TextView xpValue;
    private TextView goldValue;

    private final List<Portal> portals = new ArrayList<>();
    private AnimatorSet currentAnimation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_village);

        //worldLayer = findViewById(R.id.worldLayer);
        //character = findViewById(R.id.character);
        //xpValue = findViewById(R.id.xpValue);
        //goldValue = findViewById(R.id.goldValue);

        setupPortals();
        setupTapToMove();
//        setupSettingsButton();
        refreshHud();
    }

    private void setupPortals() {
//        portals.add(new Portal(findViewById(R.id.market), MinigameType.POTION_BREWING));
//        portals.add(new Portal(findViewById(R.id.pond), MinigameType.CONSTELLATION));
//        portals.add(new Portal(findViewById(R.id.bank), MinigameType.BANK));
//        portals.add(new Portal(findViewById(R.id.forest), MinigameType.ENCHANTED_GARDEN));
//        portals.add(new Portal(findViewById(R.id.mountain), MinigameType.TROLL_RIDDLE));
//        portals.add(new Portal(findViewById(R.id.houseUpper), MinigameType.MEMORY_BALL));
//        portals.add(new Portal(findViewById(R.id.houseLower), MinigameType.TEA_PARTY));
//        portals.add(new Portal(findViewById(R.id.portalBlue), MinigameType.MAGIC_MIRROR));
    }

    /**
     * Listen for taps on the world layer and walk the character to where the user tapped.
     * Using an OnTouchListener (rather than OnClickListener) gives us the exact tap coordinates.
     */
    private void setupTapToMove() {
        worldLayer.setOnTouchListener((view, event) -> {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                view.performClick();  // accessibility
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

    /**
     * Animate the character to (targetX, targetY), then check for portal collisions.
     * Cancels any in-progress walk first so the character always goes to the latest tap.
     */
    private void walkTo(float targetX, float targetY) {
        if (currentAnimation != null && currentAnimation.isRunning()) {
            currentAnimation.cancel();
        }

        // Center the character's feet on the tap, not its top-left corner
        float destX = targetX - character.getWidth() / 2f;
        float destY = targetY - character.getHeight();

        // Convert from parent coordinates to translation offsets
        // (translationX/Y is relative to the view's layout position)
        float currentAbsX = character.getLeft() + character.getTranslationX();
        float currentAbsY = character.getTop() + character.getTranslationY();
        float translationTargetX = destX - character.getLeft();
        float translationTargetY = destY - character.getTop();

        // Duration proportional to distance — short taps resolve quickly, long walks take longer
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

    /** If the character ends up within trigger radius of a portal, launch its minigame. */
    private void checkPortalCollision() {
        Rect charBounds = new Rect();
        character.getHitRect(charBounds);
        charBounds.offset(
                (int) character.getTranslationX(),
                (int) character.getTranslationY()
        );
        int charCenterX = charBounds.centerX();
        int charCenterY = charBounds.centerY();

        for (Portal portal : portals) {
            Rect portalBounds = new Rect();
            portal.view.getHitRect(portalBounds);
            int pdx = portalBounds.centerX() - charCenterX;
            int pdy = portalBounds.centerY() - charCenterY;
            double distance = Math.sqrt(pdx * pdx + pdy * pdy);

            if (distance < PORTAL_TRIGGER_RADIUS_PX + portalBounds.width() / 2.0) {
                launchMinigame(portal.minigameType);
                return;
            }
        }
    }

    private void launchMinigame(MinigameType type) {
        Intent intent = new Intent(this, MinigameLauncher.class);
        intent.putExtra(MinigameLauncher.EXTRA_MINIGAME_TYPE, type.name());
        startActivity(intent);
    }

    private void refreshHud() {
        xpValue.setText(String.valueOf(PlayerState.getInstance().getXp()));
        goldValue.setText(String.valueOf(PlayerState.getInstance().getGold()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshHud();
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