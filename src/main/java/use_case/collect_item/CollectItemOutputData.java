package use_case.collect_item;

import use_case.ItemOutputData;

import java.util.List;

/**
 * @param message   what just happened, e.g. "You picked up Coffee."; empty
 *                  when the screen is only being refreshed
 * @param inventory what the player is carrying, in the order it was picked up
 * @param pickups   what can still be picked up here today
 */
public record CollectItemOutputData(String message, List<ItemOutputData> inventory,
                                    List<ItemOutputData> pickups) {
    public CollectItemOutputData {
        inventory = List.copyOf(inventory);
        pickups = List.copyOf(pickups);
    }
}
