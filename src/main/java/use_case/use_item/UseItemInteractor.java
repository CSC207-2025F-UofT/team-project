package use_case.use_item;

import entity.GameState;
import entity.GameStatus;
import entity.Item;
import entity.Outcome;
import entity.Player;
import use_case.AutoSave;
import use_case.GamePersistenceException;
import use_case.GameStateDataAccessInterface;
import use_case.ItemDataAccessInterface;
import use_case.ItemOutputData;

/**
 * Using an item the player is carrying (Story 6): its effect is applied
 * and the item is gone. An item with a buff (the Earplugs) gets it ready
 * for the next challenge of that kind.
 */
public final class UseItemInteractor implements UseItemInputBoundary {
    private final GameStateDataAccessInterface games;
    private final ItemDataAccessInterface items;
    private final UseItemOutputBoundary presenter;
    private final AutoSave autoSave;

    /** @param autoSave saves a game that using an item has just lost; may be null in tests */
    public UseItemInteractor(GameStateDataAccessInterface games, ItemDataAccessInterface items,
                             UseItemOutputBoundary presenter, AutoSave autoSave) {
        this.games = games;
        this.items = items;
        this.presenter = presenter;
        this.autoSave = autoSave;
    }

    @Override
    public void execute(UseItemInputData input) {
        GameState game = games.getGameState();
        if (game == null) {
            presenter.prepareFailView("Start a new game before using items.");
            return;
        }
        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            presenter.prepareFailView("This game is over.");
            return;
        }
        Item item = items.getItem(input.itemId());
        if (item == null || !game.getInventory().contains(input.itemId())) {
            presenter.prepareFailView("You do not have that item.");
            return;
        }
        if (!item.hasEffect()) {
            presenter.prepareFailView("The " + item.getName() + " is not something you use by hand. "
                    + item.getDescription());
            return;
        }

        if (item.getBuff() != null && game.getBuffModifier(item.getBuff().getKind()) != 0) {
            // One at a time, or two pairs of Earplugs would both count in the same race.
            presenter.prepareFailView("You are already using " + item.getName()
                    + ". Keep this one for another time.");
            return;
        }

        String message = "You used " + item.getName() + ".";
        GameStatus status = game.apply(new Outcome.Builder().effects(item.getEffects())
                .loseItem(input.itemId()).message(message).build());
        if (item.getBuff() != null && status == GameStatus.IN_PROGRESS) {
            game.addBuff(item.getBuff());
        }
        games.saveGameState(game);

        String autoSaveError = null;
        if (status != GameStatus.IN_PROGRESS && autoSave != null) {
            // Save the loss now, or loading the run would bring the game back.
            try {
                autoSave.save(game);
            } catch (GamePersistenceException e) {
                autoSaveError = "Autosave failed. Please save manually.";
            }
        }

        Player player = game.getPlayer();
        presenter.prepareSuccessView(new UseItemOutputData(message, player.getEnergy(), player.getSanity(),
                player.getAcademicSurvival(), player.getMoney(), status,
                ItemOutputData.describe(game.getInventory().getItemIds(), items)));
        if (autoSaveError != null) {
            presenter.prepareFailView(autoSaveError);
        }
    }
}
