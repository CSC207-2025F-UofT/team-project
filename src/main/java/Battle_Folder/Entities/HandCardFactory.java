package Battle_Folder.Entities;

public class HandCardFactory{


    public static HandCard makeCard(String name, boolean owner){
        if (name.equals("Flint")){
            return new FlintHand(owner);
        }

        throw new IllegalArgumentException(name + " does not exist!");
    }

}
