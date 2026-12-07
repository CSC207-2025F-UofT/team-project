package interface_adapter.navigate;

import java.util.List;

/**
 * What the map shows.
 *
 * @param currentLocationId where the player is, or null before a game starts
 * @param travelEnergyCost  what a walk costs today
 * @param buildings         every building, in map order
 * @param errorMessage      the last refused walk, for the "error" property
 */
public record MapState(String currentLocationId, int travelEnergyCost, List<Building> buildings,
                       String errorMessage) {

    public MapState {
        buildings = List.copyOf(buildings);
    }

    public static MapState empty() {
        return new MapState(null, 0, List.of(), "");
    }

    public MapState withError(String message) {
        return new MapState(currentLocationId, travelEnergyCost, buildings, message);
    }

    /** @param closedReason why it is closed today; null when open */
    public record Building(String id, String name, String closedReason) {
        public boolean isOpen() {
            return closedReason == null;
        }
    }
}
