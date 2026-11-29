package Battle_Folder;

public class PrepCard extends CardAbstract {

    public PrepCard(String name, int hp, int atk, boolean owner) {
        super(name, hp, atk, owner);
    }

    public PrepCard(CardAbstract other) {
        super(other);
    }

    @Override
    public CardAbstract nextPhase() {
        return new ActionCard(this);
    }
}