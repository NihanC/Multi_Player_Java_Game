package be.kuleuven.gt.a306;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.widget.GridLayout;
import android.widget.ImageView;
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
import be.kuleuven.gt.a306.helperclass.ResourceBoostable;
import be.kuleuven.gt.a306.Enums.Items;

public class FishingMinigame extends AppCompatActivity implements ResourceBoostable {

    private static final int GRID_SIZE = 6;
    private static final int[] FISH_IMAGES = {
            R.drawable.ic_fish1,
            R.drawable.ic_fish2,
            R.drawable.ic_fish3
    };

    private int[][] grid = new int[GRID_SIZE][GRID_SIZE];
    private ImageView[][] tiles = new ImageView[GRID_SIZE][GRID_SIZE];
    private int selectedRow = -1;
    private int selectedCol = -1;
    private int score = 0;
    private int moves = 5;
    private int fishEarned = 0;
    private String currentUser;

    private int wood = 0;
    private int berries = 0;
    private int fish = 0;

    private TextView scoreText;
    private TextView movesText;
    private TextView fishEarnedText;
    private HotbarManager hotbarManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        setContentView(R.layout.activity_fishing);

        currentUser = PlayerState.getInstance().getUsername();

        scoreText = findViewById(R.id.scoreText);
        movesText = findViewById(R.id.movesText);
        fishEarnedText = findViewById(R.id.fishEarnedText);

        findViewById(R.id.exitBtn).setOnClickListener(v -> finish());

        if ((currentUser == null || currentUser.isEmpty()) && getIntent().hasExtra("username")) {
            currentUser = getIntent().getStringExtra("username");
        }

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
        loadCurrencies();
        setupGrid();
    }

    private void loadCurrencies() {
        DataBaseService db = new DataBaseService(this);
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
                Toast.makeText(FishingMinigame.this, "Failed to load currencies", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupGrid() {
        GridLayout gridLayout = findViewById(R.id.fishingGrid);
        gridLayout.removeAllViews();

        DisplayMetrics dm = getResources().getDisplayMetrics();
        int screenWidth = dm.widthPixels;
        int screenHeight = dm.heightPixels;

        int longSide = Math.max(screenWidth, screenHeight);
        int shortSide = Math.min(screenWidth, screenHeight);

        int availableWidth = (int)(longSide * 0.55);
        int availableHeight = (int)(shortSide * 0.70);
        int tileSize = Math.min(availableWidth / GRID_SIZE, availableHeight / GRID_SIZE) - 8;

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                ImageView tile = new ImageView(this);
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = tileSize;
                params.height = tileSize;
                params.setMargins(4, 4, 4, 4);
                params.rowSpec = GridLayout.spec(row);
                params.columnSpec = GridLayout.spec(col);
                tile.setLayoutParams(params);
                tile.setBackgroundColor(0xFF0d2b4a);
                tile.setScaleType(ImageView.ScaleType.FIT_CENTER);
                tile.setPadding(6, 6, 6, 6);

                final int r = row;
                final int c = col;
                tile.setOnClickListener(v -> onTileClicked(r, c));

                tiles[row][col] = tile;
                gridLayout.addView(tile);
            }
        }

        fillGrid();
        renderGrid();
    }

    private void fillGrid() {
        Random random = new Random();
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                grid[row][col] = random.nextInt(FISH_IMAGES.length);
            }
        }
    }

    private void renderGrid() {
        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                tiles[row][col].setImageResource(FISH_IMAGES[grid[row][col]]);
                tiles[row][col].setBackgroundColor(0xFF0d2b4a);
            }
        }
    }

    private void onTileClicked(int row, int col) {
        Items selectedItem = hotbarManager.getSelectedItem();
        if (selectedItem != null && selectedItem.isPotion()) {
            hotbarManager.onWorldTap(0, 0, null);
            return;
        }
        if (moves <= 0) return;

        if (selectedRow == -1) {
            selectedRow = row;
            selectedCol = col;
            tiles[row][col].setBackgroundColor(0xFFFFD700);
        } else {
            if (isAdjacent(selectedRow, selectedCol, row, col)) {
                swapTiles(selectedRow, selectedCol, row, col);
                moves--;
                updateUI();

                if (checkAndClearMatches()) {
                    // chain reaction — keep clearing until no more matches
                    while (checkAndClearMatches()) {}
                } else {
                    swapTiles(selectedRow, selectedCol, row, col);
                    Toast.makeText(this, "No match! Try again", Toast.LENGTH_SHORT).show();
                    moves++;
                    updateUI();
                }
            }
            tiles[selectedRow][selectedCol].setBackgroundColor(0xFF0d2b4a);
            selectedRow = -1;
            selectedCol = -1;

            if (moves <= 0) endGame();
        }
    }

    private boolean isAdjacent(int r1, int c1, int r2, int c2) {
        return (Math.abs(r1 - r2) == 1 && c1 == c2) ||
                (Math.abs(c1 - c2) == 1 && r1 == r2);
    }

    private void swapTiles(int r1, int c1, int r2, int c2) {
        int temp = grid[r1][c1];
        grid[r1][c1] = grid[r2][c2];
        grid[r2][c2] = temp;
        renderGrid();
    }

    private boolean checkAndClearMatches() {
        boolean[][] toRemove = new boolean[GRID_SIZE][GRID_SIZE];
        boolean found = false;

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE - 2; col++) {
                if (grid[row][col] == grid[row][col + 1] &&
                        grid[row][col] == grid[row][col + 2]) {
                    toRemove[row][col] = true;
                    toRemove[row][col + 1] = true;
                    toRemove[row][col + 2] = true;
                    found = true;
                }
            }
        }

        for (int row = 0; row < GRID_SIZE - 2; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                if (grid[row][col] == grid[row + 1][col] &&
                        grid[row][col] == grid[row + 2][col]) {
                    toRemove[row][col] = true;
                    toRemove[row + 1][col] = true;
                    toRemove[row + 2][col] = true;
                    found = true;
                }
            }
        }

        if (found) {
            int matchCount = 0;
            for (int row = 0; row < GRID_SIZE; row++) {
                for (int col = 0; col < GRID_SIZE; col++) {
                    if (toRemove[row][col]) matchCount++;
                }
            }
            score += matchCount * 10;
            int newFish = matchCount / 3;
            fishEarned += newFish;

            dropTiles(toRemove);
            renderGrid();
            updateUI();

            if (newFish > 0) saveFishToDatabase(newFish);
        }

        return found;
    }

    private void dropTiles(boolean[][] toRemove) {
        Random random = new Random();
        for (int col = 0; col < GRID_SIZE; col++) {
            int emptyRow = GRID_SIZE - 1;
            for (int row = GRID_SIZE - 1; row >= 0; row--) {
                if (!toRemove[row][col]) {
                    grid[emptyRow][col] = grid[row][col];
                    emptyRow--;
                }
            }
            for (int row = emptyRow; row >= 0; row--) {
                grid[row][col] = random.nextInt(FISH_IMAGES.length);
            }
        }
    }

    private void saveFishToDatabase(int fishToSave) {
        PlayerState state = PlayerState.getInstance();
        int currentXp = state.getXp();

        XPManager.ActionResult result = XPManager.applyAction(
                Action.CATCH_FISH,
                currentXp
        );

        state.addXp(Action.CATCH_FISH.getXpReward() * fishToSave);

        fish += fishToSave;

        PlayerState.getInstance().setWood(wood);
        PlayerState.getInstance().setBerry(berries);
        PlayerState.getInstance().setFish(fish);

        DataBaseService db = new DataBaseService(this);

        db.updatePlayerCurrencies(
                currentUser,
                wood,
                berries,
                fish,
                new DataBaseService.VolleyCallback() {
                    @Override
                    public void onSuccess(boolean r) {
                        if (result.leveledUp) {
                            Toast.makeText(FishingMinigame.this,
                                    "Level up! You are now level " + result.newLevel.getLevelNumber(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(String error) {
                        Toast.makeText(FishingMinigame.this, "Failed to save fish", Toast.LENGTH_SHORT).show();
                    }
                }
        );

        db.updatePlayerStats(currentUser, result.newXp, new DataBaseService.VolleyCallback() {
            @Override public void onSuccess(boolean r) {}
            @Override public void onFailure(String error) {}
        });
    }

    private void updateUI() {
        scoreText.setText("Score: " + score);
        movesText.setText("Moves: " + moves);
        fishEarnedText.setText("Fish earned: " + fishEarned);
    }

    private void endGame() {
        Toast.makeText(this,
                "Game Over! Score: " + score + " | Fish: " + fishEarned,
                Toast.LENGTH_LONG).show();
        findViewById(R.id.exitBtn).setEnabled(true);
    }
    @Override
    public void applyResourceMultiplier(double multiplier) {
        moves += 5;
        updateUI();
        Toast.makeText(this, "+5 moves added!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        MusicController.resumeIfEnabled(this);
        if (hotbarManager != null)
            hotbarManager.refresh(findViewById(android.R.id.content));
        super.onResume();
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}