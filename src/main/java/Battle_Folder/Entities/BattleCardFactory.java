package Battle_Folder.Entities;

public class BattleCardFactory {
    public static BattleCard makeCard(ActionCard card){
        if (card.getName().equals("Flint")){
            return new FlintBattle(card);
        }

        throw new IllegalArgumentException(card.getName() + " does not exist!");
    }
}
