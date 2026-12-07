package use_case.trip_memories;

import entity.JournalEntry;
import java.util.List;

public interface TripMemoriesGateway {
  List<JournalEntry> findByTripId(String tripId);
}
