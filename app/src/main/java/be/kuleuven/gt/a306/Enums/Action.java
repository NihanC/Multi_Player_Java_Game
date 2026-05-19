package be.kuleuven.gt.a306.Enums;
public enum Action {
    CHOP_TREE(1,  "Chop Tree",  5, Items.AXE,        Currency.WOOD),
    CATCH_FISH(2, "Catch Fish", 15, null,             Currency.FISH),
    PICK_BERRY(3, "Pick Berry", 10, null,             Currency.BERRY),
    KILL_MONSTER(4, "Kill Monster", 10, null, null);

    private final int actionId;
    private final String name;
    private final int xpReward;
    private final Items requiredItem;    // null if no item needed
    private final Currency rewardCurrency;

    Action(int actionId, String name, int xpReward, Items requiredItem, Currency rewardCurrency) {
        this.actionId = actionId;
        this.name = name;
        this.xpReward = xpReward;
        this.requiredItem = requiredItem;
        this.rewardCurrency = rewardCurrency;
    }

    public int getActionId()              { return actionId; }
    public String getName()               { return name; }
    public int getXpReward()              { return xpReward; }
    public Items getRequiredItem()         { return requiredItem; }
    public Currency getRewardCurrency()   { return rewardCurrency; }

    public boolean hasRequiredItem()      { return requiredItem != null; }
}