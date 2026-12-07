package Battle_Folder.Entities;

public class PrepCardFactory {
    public static PrepCard makeCard(HandCard card){
        if (card.getName().equals("Flint")){
            return new FlintPrep(card);
        }

        throw new IllegalArgumentException(card.getName() + " does not exist!");
    }
}
