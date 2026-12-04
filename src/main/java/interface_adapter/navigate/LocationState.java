package interface_adapter.navigate;

/**
 * What the location screen shows after a walk.
 *
 * @param arrivalMessage e.g. "You walked here (-5 Energy)."
 */
public record LocationState(String locationId, String name, String description, String arrivalMessage) {

    public static LocationState empty() {
        return new LocationState(null, "", "", "");
    }
}
