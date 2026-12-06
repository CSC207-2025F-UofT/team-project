
package use_case.packing_checklist;

import entity.PackingItem;
import java.util.List;

public interface PackingGateway {

    void save(PackingItem item);

    PackingItem findById(String itemId);

    List<PackingItem> findByTripId(String tripId);

    void delete(String itemId);

    // Remove all packing items belonging to one trip.
    void deleteByTripId(String tripId);
}
