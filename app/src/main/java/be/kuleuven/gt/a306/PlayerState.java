package be.kuleuven.gt.a306;

public final class PlayerState {

    private static final PlayerState INSTANCE = new PlayerState();

    public static PlayerState getInstance() {
        return INSTANCE;
    }

    private PlayerState() {}

    private int xp = 11;
    private int gold = 22;

    public int getXp() { return xp; }
    public int getGold() { return gold; }

    public void addXp(int amount) { xp += amount; }
    public void addGold(int amount) { gold += amount; }
}
