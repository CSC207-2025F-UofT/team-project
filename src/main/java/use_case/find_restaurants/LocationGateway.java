package use_case.find_restaurants;

import java.util.Optional;

public interface LocationGateway {
    /** Returns empty if the current location can't be determined. */
    Optional<Coordinates> locate() throws GatewayException;
}
