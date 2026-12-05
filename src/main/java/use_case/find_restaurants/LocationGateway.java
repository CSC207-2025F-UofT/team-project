package use_case.find_restaurants;

import java.util.Optional;

/** Finds the user's approximate current location. */
public interface LocationGateway {
    /** Returns empty if the current location can't be determined. */
    Optional<Coordinates> locate() throws GatewayException;
}
