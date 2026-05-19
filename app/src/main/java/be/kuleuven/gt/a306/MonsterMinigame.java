package be.kuleuven.gt.a306;

import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;
import be.kuleuven.gt.a306.Enums.Action;
import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.PointLogic.XPManager;
import be.kuleuven.gt.a306.helperclass.HotbarManager;
import be.kuleuven.gt.a306.helperclass.InventoryManager;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;
import be.kuleuven.gt.a306.helperclass.SessionManager;

public class MonsterMinigame extends AppCompatActivity {

    private static final int MONSTER_MAX_HP = 10;
    private static final int GAME_DURATION = 30000; // 30 seconds
    private static final int XP_PER_HIT = 10;
    private static final int XP_KILL_BONUS = 50;

    private ImageView monsterImage;
    private TextView timerText;
    private TextView scoreText;
    private TextView xpText;
    private TextView hitText;
    private ProgressBar monsterHpBar;

    private int score = 0;
    private int xpEarned = 0;
    private int monsterHp = MONSTER_MAX_HP;
    private int monstersKilled = 0;
    private boolean gameRunning = false;

    private CountDownTimer countDownTimer;
    private Random random = new Random();
    private String currentUser = "testuser";
    private HotbarManager hotbarManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_monster);

        // Get username from SessionManager
        SessionManager session = SessionManager.getInstance();
        if (session.getUsername() != null && !session.getUsername().isEmpty()) {
            currentUser = session.getUsername();
        }

        monsterImage = findViewById(R.id.monsterImage);
        timerText = findViewById(R.id.timerText);
        scoreText = findViewById(R.id.scoreText);
        xpText = findViewById(R.id.xpText);
        hitText = findViewById(R.id.hitText);
        monsterHpBar = findViewById(R.id.monsterHpBar);

        findViewById(R.id.exitBtn).setOnClickListener(v -> {
            if (countDownTimer != null) countDownTimer.cancel();
            finish();
        });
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
        hotbarManager.enableWorldTap(findViewById(android.R.id.content));
        // Start game when screen loads
        startGame();
    }



    private void startGame() {
        gameRunning = true;
        score = 0;
        xpEarned = 0;
        monsterHp = MONSTER_MAX_HP;
        monstersKilled = 0;
        updateUI();

        // Make monster clickable
        monsterImage.setOnClickListener(v -> onMonsterTapped());

        // Start moving monster
        moveMonsterToRandomPosition();

        // Start countdown timer
        countDownTimer = new CountDownTimer(GAME_DURATION, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000);
                timerText.setText("⏱ " + secondsLeft);

                // Monster moves faster as time runs out!
                if (secondsLeft % 3 == 0) {
                    moveMonsterToRandomPosition();
                }
            }

            @Override
            public void onFinish() {
                endGame();
            }
        }.start();
    }

    private void onMonsterTapped() {
        if (!gameRunning) return;

        // Deal damage
        monsterHp--;
        score += 10;
        xpEarned += XP_PER_HIT;

        // Show hit effect
        showHitEffect();

        // Update HP bar
        monsterHpBar.setProgress((monsterHp * 100) / MONSTER_MAX_HP);

        // Move monster after being hit
        moveMonsterToRandomPosition();

        updateUI();

        // Check if monster is dead
        if (monsterHp <= 0) {
            killMonster();
        }
    }

    private void killMonster() {
        monstersKilled++;
        score += XP_KILL_BONUS;
        xpEarned += XP_KILL_BONUS;

        Toast.makeText(this, "Monster killed! 💀 +" + XP_KILL_BONUS + " bonus XP!", Toast.LENGTH_SHORT).show();

        // Respawn monster with full HP
        monsterHp = MONSTER_MAX_HP;
        monsterHpBar.setProgress(100);

        // Move to new position
        moveMonsterToRandomPosition();
        updateUI();
    }

    private void moveMonsterToRandomPosition() {
        // Wait for layout to be ready
        monsterImage.post(() -> {
            int maxX = getWindow().getDecorView().getWidth() - monsterImage.getWidth();
            int maxY = getWindow().getDecorView().getHeight() - monsterImage.getHeight();

            if (maxX <= 0 || maxY <= 0) return;

            int newX = random.nextInt(maxX);
            int newY = random.nextInt(maxY);

            // Smooth animation to new position
            ObjectAnimator animX = ObjectAnimator.ofFloat(monsterImage, "x", monsterImage.getX(), newX);
            ObjectAnimator animY = ObjectAnimator.ofFloat(monsterImage, "y", monsterImage.getY(), newY);

            animX.setDuration(500);
            animY.setDuration(500);
            animX.setInterpolator(new DecelerateInterpolator());
            animY.setInterpolator(new DecelerateInterpolator());

            animX.start();
            animY.start();
        });
    }

    private void showHitEffect() {
        hitText.setVisibility(android.view.View.VISIBLE);
        hitText.animate()
                .alpha(0f)
                .setDuration(800)
                .withEndAction(() -> {
                    hitText.setVisibility(android.view.View.INVISIBLE);
                    hitText.setAlpha(1f);
                })
                .start();
    }

    private void endGame() {
        gameRunning = false;
        monsterImage.setOnClickListener(null);

        Toast.makeText(this,
                "Game Over! Score: " + score + " | XP earned: " + xpEarned + " | Monsters killed: " + monstersKilled,
                Toast.LENGTH_LONG).show();

        // Save XP to database
        saveXpToDatabase();
    }


    // DATABASE


    private void saveXpToDatabase() {
        PlayerState state = PlayerState.getInstance();
        int currentXp = state.getXp();

        // Calculate XP per monster kill using XPManager
        XPManager.ActionResult result = XPManager.applyAction(
                Action.KILL_MONSTER,
                currentXp
        );

        // Add earned XP
        state.addXp(xpEarned);

        DataBaseService db = new DataBaseService(this);
        db.updatePlayerStats(currentUser, currentXp + xpEarned, new DataBaseService.VolleyCallback() {
            @Override
            public void onSuccess(boolean r) {
                if (result.leveledUp) {
                    Toast.makeText(MonsterMinigame.this,
                            "Level up! You are now level " + result.newLevel.getLevelNumber(),
                            Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(String error) {}
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        MusicController.resumeIfEnabled(this);
        if (hotbarManager != null)
            hotbarManager.refresh(findViewById(android.R.id.content));
    }

    // UI
    private void updateUI() {
        scoreText.setText("Score: " + score);
        xpText.setText("XP: " + xpEarned);
    }
}