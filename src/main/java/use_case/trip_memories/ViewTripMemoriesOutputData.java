package use_case.trip_memories;

import entity.JournalEntry;
import entity.Trip;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ViewTripMemoriesOutputData {
  private final Trip trip;
  private final List<JournalEntry> entries;

  public ViewTripMemoriesOutputData(
      Trip trip,
      List<JournalEntry> entries) {

    this.trip = trip;
    this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
  }

  public Trip getTrip() {
    return trip;
  }

  public List<JournalEntry> getEntries() {
    return entries;
  }

  public int getEntryCount() {
    return entries.size();
  }

  public int getPhotoCount() {
    int count = 0;
    for (JournalEntry entry : entries) {
      count += entry.getPhotoPaths().size();
    }
    return count;
  }
}
