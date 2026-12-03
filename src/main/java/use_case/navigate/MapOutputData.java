package use_case.navigate;

import java.util.List;

/**
 * Everything the map shows for today.
 *
 * @param currentLocationId where the player is; null if there is no game
 * @param travelEnergyCost  what one walk costs today
 * @param buildings         every building, in map order
 */
public record MapOutputData(String currentLocationId, int travelEnergyCost, List<Building> buildings) {

    public MapOutputData {
        buildings = List.copyOf(buildings);
    }

    /**
     * One building on the map.
     *
     * @param closedReason why it is closed today, or null if it is open
     */
    public record Building(String id, String name, String closedReason) {
        public boolean isOpen() {
            return closedReason == null;
        }
    }
}
