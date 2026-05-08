package be.kuleuven.gt.a306;

public final class PlayerState {

    private static final PlayerState INSTANCE = new PlayerState();

    public static PlayerState getInstance() {
        return INSTANCE;
    }

    private PlayerState() {}

    private String username;
    private int xp;
    private int gold;

    public void login(String username, int xp, int gold) {
        this.username = username;
        this.xp = xp;
        this.gold = gold;
    }

    public void logout() {
        this.username = null;
        this.xp = 0;
        this.gold = 0;
    }

    public boolean isLoggedIn() {
        return username != null;
    }

    public String getUsername() { return username; }
    public int getXp() { return xp; }
    public int getGold() { return gold; }

    public void addXp(int amount) { xp += amount; }
    public void addGold(int amount) { gold += amount; }
}