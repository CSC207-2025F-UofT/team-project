package interface_adapter.history;

import use_case.history.HistoryInputBoundary;
import use_case.history.HistoryInputData;

import java.time.LocalDate;

public class HistoryController {

  private final HistoryInputBoundary historyInteractor;

  public HistoryController(HistoryInputBoundary historyInteractor) {
    this.historyInteractor = historyInteractor;
  }

  public void execute(LocalDate fromDate, LocalDate toDate) {
    final HistoryInputData inputData =
            new HistoryInputData(fromDate, toDate);

    historyInteractor.execute(inputData);
  }
}
