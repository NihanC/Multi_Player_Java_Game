package be.kuleuven.gt.a306.PointLogic;

import be.kuleuven.gt.a306.Enums.Action;
import be.kuleuven.gt.a306.Enums.Level;

public class XPManager {

    public static ActionResult applyAction(Action action, int currentXp) {
        int newXp = currentXp + action.getXpReward();

        Level oldLevel = Level.fromXp(currentXp);
        Level newLevel = Level.fromXp(newXp);

        boolean leveledUp = newLevel.getLevelNumber() > oldLevel.getLevelNumber();

        return new ActionResult(newXp, newLevel, leveledUp);
    }

    public static class ActionResult {
        public final int newXp;
        public final Level newLevel;
        public final boolean leveledUp;

        public ActionResult(int newXp, Level newLevel, boolean leveledUp) {
            this.newXp = newXp;
            this.newLevel = newLevel;
            this.leveledUp = leveledUp;
        }
    }
}

//example usage:
//XPManager.ActionResult result = XPManager.applyAction(
//        Action.CHOP_TREE,
//        player.getCurrentXp()
//);
//
//if (result.leveledUp) {
//        Toast.makeText(this,
//                               "Level up! You are now level " + result.newLevel.getLevelNumber(),
//Toast.LENGTH_SHORT).show();
//}
//
//        db.updatePlayerXP(player.getId(), result.newXp, result.newLevel.getLevelNumber());