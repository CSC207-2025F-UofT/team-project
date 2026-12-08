package use_case.collect_item;

import java.util.ArrayList;
import java.util.List;

import entity.GameState;
import entity.GameStatus;
import entity.Item;
import entity.Location;
import entity.Outcome;
import use_case.GameStateDataAccessInterface;
import use_case.ItemDataAccessInterface;
import use_case.ItemOutputData;
import use_case.LocationDataAccessInterface;

/**
 * Picking an item up at the building the player is in (Story 6). Each
 * pickup can be taken once a day, and only while there is room for it.
 */
public final class CollectItemInteractor implements CollectItemInputBoundary {
    private final GameStateDataAccessInterface games;
    private final ItemDataAccessInterface items;
    private final LocationDataAccessInterface locations;
    private final CollectItemOutputBoundary presenter;

    public CollectItemInteractor(GameStateDataAccessInterface games, ItemDataAccessInterface items,
                                 LocationDataAccessInterface locations, CollectItemOutputBoundary presenter) {
        this.games = games;
        this.items = items;
        this.locations = locations;
        this.presenter = presenter;
    }

    @Override
    public void execute(CollectItemInputData input) {
        GameState game = games.getGameState();
        if (game == null) {
            presenter.prepareFailView("Start a new game before picking up items.");
            return;
        }
        if (game.getStatus() != GameStatus.IN_PROGRESS) {
            presenter.prepareFailView("This game is over.");
            return;
        }
        Item item = items.getItem(input.itemId());
        if (item == null) {
            presenter.prepareFailView("That item does not exist.");
            return;
        }
        Location location = locations.getLocation(game.getCurrentLocationId());
        if (location == null || !location.getPickupItemIds().contains(input.itemId())) {
            presenter.prepareFailView("That item is not available here.");
            return;
        }
        if (game.getPickedUpToday().contains(input.itemId())) {
            presenter.prepareFailView("You already picked up that item today.");
            return;
        }
        if (game.getInventory().isFull()) {
            presenter.prepareFailView("Your inventory is full.");
            return;
        }

        String message = "You picked up " + item.getName() + ".";
        game.apply(new Outcome.Builder().gainItem(input.itemId()).message(message).build());
        game.markPickedUpToday(input.itemId());
        games.saveGameState(game);
        presenter.prepareSuccessView(describe(game, message));
    }

    /** Refreshes the inventory and the pickups after the player may have moved. */
    @Override
    public void lookAround() {
        GameState game = games.getGameState();
        if (game == null || game.getStatus() != GameStatus.IN_PROGRESS) {
            presenter.prepareItemView(new CollectItemOutputData("",
                    new ArrayList<ItemOutputData>(), new ArrayList<ItemOutputData>()));
            return;
        }
        presenter.prepareItemView(describe(game, ""));
    }

    private CollectItemOutputData describe(GameState game, String message) {
        // Something already taken today is left out, so its button goes away.
        List<String> stillHere = new ArrayList<String>();
        Location location = locations.getLocation(game.getCurrentLocationId());
        if (location != null) {
            for (String itemId : location.getPickupItemIds()) {
                if (!game.getPickedUpToday().contains(itemId)) {
                    stillHere.add(itemId);
                }
            }
        }
        return new CollectItemOutputData(message,
                ItemOutputData.describe(game.getInventory().getItemIds(), items),
                ItemOutputData.describe(stillHere, items));
    }
}
