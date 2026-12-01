package usecase.castspell;

import entity.Game;
import entity.PendingCast;
import entity.Player;
import entity.board.Board;
import entity.board.Direction;
import entity.card.CharacterCard;
import entity.card.SpellCard;
import entity.card.SpellCardFactory;
import frameworks.GameCastDataAccess;
import yuhangusecase.castspell.CastInputData;
import yuhangusecase.castspell.CastInteractor;
import yuhangusecase.castspell.CastOutputData;

import java.util.ArrayList;

public class CastInteractorCheck {
    public static void main(String[] args) {
        // Create a game and use its board.
        Player player = new Player("Yuhang");
        Player opponent = new Player("Opponent");

        ArrayList<Player> players = new ArrayList<>();
        players.add(player);
        players.add(opponent);

        Game game = new Game(players);
        Board board = game.getBoard();

        for (int x = 0; x < 6; x++) {
            for (int y = 0; y < 6; y++) {
                board.getTile(x, y).setSpells(new ArrayList<>());
            }
        }

        // Equip two copies to verify which spell is selected.
        CharacterCard character =
                new CharacterCard(player, "Aki", 200, 3);
        SpellCard spell =
                new SpellCardFactory().create(player, "Fireball");

        board.playCard(2, 3, character);
        board.playCard(2, 3, new SpellCardFactory().create(player, "Fireball"));
        board.playCard(2, 3, spell);

        // Place an opponent's character.
        CharacterCard target =
                new CharacterCard(opponent, "Kia", 200, 3);

        board.playCard(3, 3, target);

        // Connect the interactor to the game.
        GameCastDataAccess dataAccess =
                new GameCastDataAccess(game);
        RecordingCastOutput output = new RecordingCastOutput();

        CastInteractor interactor =
                new CastInteractor(dataAccess, output);

        // Exercise the use case directly; controller submission is tested separately.
        if (character.hasCastThisTurn()) {
            throw new AssertionError(
                    "The character should not have cast before the request."
            );
        }

        interactor.execute(new CastInputData("Yuhang", 2, 3, 1, Direction.RIGHT, 0));

        if (!game.getBoard().getTile(2, 3)
                .getCharacterCard().hasCastThisTurn()) {
            throw new AssertionError(
                    "The game character's cast action was not recorded."
            );
        }

        // Verify the saved cast.
        PendingCast pending = game.getPendingCast();

        if (pending == null
                || pending.getPlayer() != player
                || pending.getCharacter() != character
                || pending.getSpell() != spell
                || pending.getX() != 2
                || pending.getY() != 3
                || pending.getDirection() != Direction.RIGHT) {
            throw new AssertionError(
                    "The expected pending cast was not saved."
            );
        }

        // Verify that the selected cast is sent exactly once.
        CastOutputData result = output.getOutputData();

        if (result == null
                || output.getSendCount() != 1
                || result.getSpellIndex() != 1
                || !"Yuhang".equals(result.getPlayerName())
                || !"Fireball".equals(result.getSpellName())
                || result.getDirection() != Direction.RIGHT
                || result.getX() != 2
                || result.getY() != 3) {
            throw new AssertionError(
                    "The expected cast information was not sent exactly once."
            );
        }

        // Damage must wait until cast resolution.
        if (character.getHP() != 200 || target.getHP() != 200) {
            throw new AssertionError(
                    "Casting should not apply damage before resolution."
            );
        }

        System.out.println("Cast interactor checks passed.");
    }
}
