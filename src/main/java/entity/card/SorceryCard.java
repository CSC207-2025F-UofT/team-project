package entity.card;

import entity.Player;
import entity.board.Direction;

public class SorceryCard extends Card {
    private final boolean reaction;
    private Direction facing;

    public SorceryCard(Player owner, String name, boolean reaction) {
        super(owner, name);
        this.reaction = reaction;
    }

    public Direction getFacing() {
        return facing;
    }

    public void face(Direction direction) {
        facing = direction;
    }

    public boolean isReaction() {
        return reaction;
    }
}
