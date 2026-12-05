package Battle_Folder.Entities;

public class ActionTurnFactory {
    public static ActionCard makeCard(PrepCard card){
        if (card.getName().equals("Flint")){
            return new FlintAction(card);
        }

        throw new IllegalArgumentException(card.getName() + " does not exist!");
    }
}
