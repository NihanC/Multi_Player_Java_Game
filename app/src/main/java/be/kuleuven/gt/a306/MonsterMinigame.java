package be.kuleuven.gt.a306;

import android.animation.ObjectAnimator;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;
import be.kuleuven.gt.a306.Enums.Action;
import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.Music.MusicController;
import be.kuleuven.gt.a306.PointLogic.XPManager;
import be.kuleuven.gt.a306.helperclass.HotbarManager;
import be.kuleuven.gt.a306.helperclass.InventoryManager;
import be.kuleuven.gt.a306.helperclass.PlayerInventory;
import be.kuleuven.gt.a306.helperclass.SessionManager;
import android.widget.FrameLayout;

public class MonsterMinigame extends AppCompatActivity {

    private static final int MONSTER_MAX_HP = 10;
    private static final int GAME_DURATION = 30000;
    private static final int XP_PER_HIT = 1;
    private static final int XP_KILL_BONUS = 10;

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
            hotbarManager.refresh(findViewById(android.R.id.content));
        } else {
            InventoryManager.getInstance().loadFromDB(new DataBaseService.PlayerItemsCallback() {
                @Override
                public void onSuccess(PlayerInventory inventory) {
                    hotbarManager.refresh(findViewById(android.R.id.content));
                }
                @Override
                public void onFailure(String error) {}
            });
        }
        InventoryManager.getInstance().ensureDb(this);
        hotbarManager.enableWorldTap(findViewById(android.R.id.content));
        startGame();
    }

    private void startGame() {
        gameRunning = true;
        score = 0;
        xpEarned = 0;
        monsterHp = MONSTER_MAX_HP;
        monstersKilled = 0;
        updateUI();

        monsterImage.setOnClickListener(v -> onMonsterTapped());
        moveMonsterToRandomPosition();

        countDownTimer = new CountDownTimer(GAME_DURATION, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000);
                timerText.setText("⏱ " + secondsLeft);
                if (secondsLeft % 2 == 0) {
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

        // Check if weapon is selected in hotbar
        Items selectedItem = hotbarManager.getSelectedItem();
        int damage = 1; // default tap damage
        if (selectedItem != null && selectedItem.isTool()) {
            damage = selectedItem.getMobDamage();
            hotbarManager.onWorldTap(monsterImage.getX(), monsterImage.getY(), null);
        }

        monsterHp -= damage;
        score += damage;
        xpEarned += damage;

        showHitEffect();

        monsterHpBar.setProgress(Math.max(0, (monsterHp * 100) / MONSTER_MAX_HP));
        moveMonsterToRandomPosition();
        updateUI();

        if (monsterHp <= 0) {
            killMonster();
        }
    }



    private void moveMonsterToRandomPosition() {
        monsterImage.post(() -> {
            int maxX = getWindow().getDecorView().getWidth() - monsterImage.getWidth();
            int maxY = getWindow().getDecorView().getHeight() - monsterImage.getHeight();

            if (maxX <= 0 || maxY <= 0) return;

            int newX = random.nextInt(maxX);
            int newY = random.nextInt(maxY);

            ObjectAnimator animX = ObjectAnimator.ofFloat(monsterImage, "x", monsterImage.getX(), newX);
            ObjectAnimator animY = ObjectAnimator.ofFloat(monsterImage, "y", monsterImage.getY(), newY);

            animX.setDuration(300);
            animY.setDuration(300);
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

        saveXpToDatabase();
    }

    private void saveXpToDatabase() {
        PlayerState state = PlayerState.getInstance();
        int currentXp = state.getXp();

        XPManager.ActionResult result = XPManager.applyAction(
                Action.KILL_MONSTER,
                currentXp
        );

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
    private void killMonster() {
        monstersKilled++;
        score += XP_KILL_BONUS;
        xpEarned += XP_KILL_BONUS;

        Toast.makeText(this, "Monster killed! 💀 +" + XP_KILL_BONUS + " bonus!", Toast.LENGTH_SHORT).show();

        // Stop the timer
        if (countDownTimer != null) countDownTimer.cancel();

        // Show amethyst overlay
        FrameLayout root = findViewById(android.R.id.content);

        ImageView amethyst = new ImageView(this);
        amethyst.setImageResource(R.drawable.amethyst);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(200, 200);
        params.gravity = android.view.Gravity.CENTER;
        params.topMargin = -100;
        amethyst.setLayoutParams(params);
        root.addView(amethyst);

        TextView acquired = new TextView(this);
        acquired.setText("Amethyst Acquired!");
        acquired.setTextColor(0xFFFFD700);
        acquired.setTextSize(24);
        acquired.setTypeface(null, android.graphics.Typeface.BOLD);
        FrameLayout.LayoutParams textParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        textParams.gravity = android.view.Gravity.CENTER;
        textParams.topMargin = 120;
        acquired.setLayoutParams(textParams);
        root.addView(acquired);

        // End game and remove overlay after 4 seconds
        root.postDelayed(() -> {
            root.removeView(amethyst);
            root.removeView(acquired);
            endGame();
        }, 4000);

        gameRunning = false;
        monsterImage.setOnClickListener(null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        MusicController.resumeIfEnabled(this);
        if (hotbarManager != null)
            hotbarManager.refresh(findViewById(android.R.id.content));
    }

    private void updateUI() {
        scoreText.setText("Score: " + score);
        xpText.setText("XP: " + xpEarned);
    }
}