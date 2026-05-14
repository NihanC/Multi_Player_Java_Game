package be.kuleuven.gt.a306;

import java.util.ArrayList;
import java.util.List;

import be.kuleuven.gt.a306.Enums.Level;

public final class PlayerState {

    public interface Listener {
        void onPlayerStateChanged();
    }

    private static final PlayerState INSTANCE = new PlayerState();

    public static PlayerState getInstance() {
        return INSTANCE;
    }

    private PlayerState() {}

    private String username;
    private int xp;
    private int level;
    private final List<Listener> listeners = new ArrayList<>();

    public void addListener(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
    }

    public void removeListener(Listener l) {
        listeners.remove(l);
    }

    private void notifyListeners() {
        for (Listener l : listeners) {
            l.onPlayerStateChanged();
        }
    }

    public void login(String username, int xp) {
        this.username = username;
        this.xp = xp;
        notifyListeners();
    }

    public void logout() {
        this.username = null;
        this.xp = 0;
        notifyListeners();
    }

    public boolean isLoggedIn() {
        return username != null;
    }

    public String getUsername() { return username; }
    public int getXp() { return xp; }
    public int getLevel() { return Level.fromXp(xp).getLevelNumber(); }

    public void addXp(int amount) {
        xp += amount;
        notifyListeners();
    }

}