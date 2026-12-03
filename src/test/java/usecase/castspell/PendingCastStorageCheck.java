package usecase.castspell;

import entity.PendingCast;
import entity.Player;
import entity.board.Board;
import entity.board.Direction;
import entity.card.CharacterCard;
import entity.card.SpellCardFactory;
import entity.card.SpellCard;

public class PendingCastStorageCheck {
    public static void main(String[] args) {
        Player player = new Player("Yuhang");
        Board board = new Board();

        CharacterCard character =
                new CharacterCard(player, "Aki", 200, 3);

        SpellCard spell =
                new SpellCardFactory().create(player, "Fireball");

        InMemoryCastGameDataAccess dataAccess =
                new InMemoryCastGameDataAccess(board, player);

        PendingCast firstCast = new PendingCast(
                player, character, 2, 3, spell, Direction.RIGHT
        );

        dataAccess.savePendingCast(firstCast);

        if (dataAccess.getPendingCast() != firstCast) {
            throw new AssertionError(
                    "The pending cast was not saved."
            );
        }

        System.out.println("Pending cast storage checks passed.");
    }
}
