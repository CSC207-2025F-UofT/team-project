package use_case.use_item;

import entity.GameStatus;
import use_case.ItemOutputData;

import java.util.List;

/**
 * The player's stats and what they are still carrying after using an item.
 *
 * @param message what just happened, e.g. "You used Coffee."
 */
public record UseItemOutputData(String message, int energy, int sanity, int academicSurvival,
                                int money, GameStatus status, List<ItemOutputData> inventory) {
    public UseItemOutputData {
        inventory = List.copyOf(inventory);
    }
}
