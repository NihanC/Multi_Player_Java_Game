package be.kuleuven.gt.a306;

import java.util.ArrayList;
import java.util.List;

import be.kuleuven.gt.a306.Enums.Avatar;
import be.kuleuven.gt.a306.Enums.Items;
import be.kuleuven.gt.a306.Enums.Level;
import be.kuleuven.gt.a306.helperclass.SessionManager;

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

    //to sync with sessionManager
    private int playerId;
    private int village;
    private int wood;
    private int berry;
    private int fish;

    private Avatar avatar = Avatar.DEFAULT ;
    private String avatarName = avatar.getName();
    public Items equippedItem;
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

    //level
    public void login(String username, int xp) {
        this.username = username;
        this.xp = xp;
        notifyListeners();
    }

    /** Full login — call this after getPlayerData() succeeds. */
    //full login with avatar
    public void login(int playerId, String username, int points,
                      int village, int wood, int berry, int fish, String avatarName) {
        this.playerId  = playerId;
        this.username  = username;
        this.xp        = points;
        this.village   = village;
        this.wood      = wood;
        this.berry     = berry;
        this.fish      = fish;
        this.avatarName = avatarName;
        avatar = Avatar.fromName(avatarName);
        // Keep SessionManager in sync automatically
        SessionManager.getInstance().init(
                playerId, username, points, village, wood, berry, fish, avatarName);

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
    // ── New getters ────────────────────────────────────────────────────
    public int getPlayerId() { return playerId; }
    public int getVillage()  { return village; }
    public int getWood()     { return wood; }
    public int getBerry()    { return berry; }
    public int getFish()     { return fish; }
    public String getAvatarName() {return avatarName;}
    public Avatar getAvatar() { return avatar; }

    public Items getItem(){return equippedItem;}

    public void setEquippedItem(Items equippedItem){this.equippedItem = equippedItem;}
    public void setAvatarName(String avatarName){
        this.avatarName = avatarName;
    }
    public void setAvatar(Avatar avatar) {
        this.avatar = avatar;
        notifyListeners(); // triggers HUD refresh etc. automatically
    }
    // ── New local setters (mirror SessionManager's) ────────────────────
    public void setWood(int wood)   { this.wood = wood;     SessionManager.getInstance().setWood(wood); }
    public void setBerry(int berry) { this.berry = berry;   SessionManager.getInstance().setBerry(berry); }
    public void setFish(int fish)   { this.fish = fish;     SessionManager.getInstance().setFish(fish); }

    public void addXp(int amount) {
        xp += amount;
        notifyListeners();
    }
    // Add these three methods to PlayerState.java
    public void activateTimePotion() {
        // TODO: colleague implements the time bonus effect
        // e.g. this.timeBonusActive = true; notifyListeners();
    }

    public void activateResourcePotion() {
        // TODO: colleague implements x2 resource effect
        // e.g. this.resourceMultiplier = 2; notifyListeners();
    }

    public void activateXpPotion() {
        // TODO: colleague implements x2 XP effect
        // e.g. this.xpMultiplier = 2; notifyListeners();
    }

}