package be.kuleuven.gt.a306.helperclass;
public class SessionManager {
    private static SessionManager instance;
    private int playerId;
    private String username;
    private int points;
    private int village;
    private int wood;
    private int berry;
    private int fish;
    private String avatarName;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }
    // Call this once after login with data fetched from DB
    public void init(int playerId, String username, int points,
                     int village, int wood, int berry, int fish, String avatarName) {
        this.playerId  = playerId;
        this.username  = username;
        this.points    = points;
        this.village   = village;
        this.wood      = wood;
        this.berry     = berry;
        this.fish      = fish;
        this.avatarName = avatarName;
    }

    public void clear() {
        // Call on logout
        instance = null;
    }

    public int    getPlayerId() { return playerId; }
    public String getUsername() { return username; }
    public String getAvatarName(){return avatarName;}
    public int    getPoints()   { return points; }
    public int    getVillage()  { return village; }
    public int    getWood()     { return wood; }
    public int    getBerry()    { return berry; }
    public int    getFish()     { return fish; }

    // Local setters for updating without DB call
    public void setAvatarName(String avatarName){this.avatarName = avatarName;}
    public void setPoints(int points) { this.points = points; }
    public void setWood(int wood)     { this.wood = wood; }
    public void setBerry(int berry)   { this.berry = berry; }
    public void setFish(int fish)     { this.fish = fish; }
}
