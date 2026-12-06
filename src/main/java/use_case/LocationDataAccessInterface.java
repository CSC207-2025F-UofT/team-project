package use_case;

import entity.Location;

import java.util.List;

/** Where the campus buildings come from. Shared by every use case that needs locations. */
public interface LocationDataAccessInterface {

    /** @return the location with this id, or null if there is none */
    Location getLocation(String locationId);

    /** @return every location, in the order the map shows them */
    List<Location> getAllLocations();
}
