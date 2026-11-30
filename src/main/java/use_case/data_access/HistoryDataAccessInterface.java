package use_case.data_access;

import entity.PantryEvent;

import java.time.LocalDate;
import java.util.List;

public interface HistoryDataAccessInterface {

  void record(PantryEvent event);

  List<PantryEvent> getEvents(LocalDate from, LocalDate to);
}
