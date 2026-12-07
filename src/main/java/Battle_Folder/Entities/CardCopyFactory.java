package Battle_Folder.Entities;

public class CardCopyFactory {
    public static CardAbstract copyCard(String name, String type, boolean owner){
        HandCard start = HandCardFactory.makeCard(name, owner);
        if (type.equals("Hand")){return start;}
        PrepCard prep = PrepCardFactory.makeCard(start);
        if(type.equals("Prep")){
            return prep;
        }
        ActionCard actionCard = ActionCardFactory.makeCard(prep);
        if(type.equals("Action")){
            return actionCard;
        }
        BattleCard battleCard = BattleCardFactory.makeCard((actionCard));
        if(type.equals("Battle")){return battleCard;}
        else{
            throw new IllegalArgumentException("This type does not exist! Choose from Prep, Battle, Action or Hand");
        }




    }
}
