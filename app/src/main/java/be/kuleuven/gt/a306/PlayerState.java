package be.kuleuven.gt.a306;

public final class PlayerState {

    private static final PlayerState INSTANCE = new PlayerState();

    public static PlayerState getInstance() {
        return INSTANCE;
    }

    private PlayerState() {}

    private String username;
    private int xp;
    private int level;


    public void login(String username, int xp) {
        this.username = username;
        this.xp = xp;
    }

    public void logout() {
        this.username = null;
        this.xp = 0;
    }

    public boolean isLoggedIn() {
        return username != null;
    }

    public String getUsername() { return username; }
    public int getXp() { return xp; }

    public void addXp(int amount) { xp += amount; }

}