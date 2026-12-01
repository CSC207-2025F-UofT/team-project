package interface_adapter.history;

import entity.PantryEvent;
import entity.WasteStats;
import use_case.history.HistoryOutputBoundary;
import use_case.history.HistoryOutputData;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryPresenter implements HistoryOutputBoundary {

  private final HistoryViewModel historyViewModel;

  public HistoryPresenter(HistoryViewModel historyViewModel) {
    this.historyViewModel = historyViewModel;
  }

  @Override
  public void prepareSuccessView(HistoryOutputData outputData) {

    List<HistoryState.HistoryRow> historyRows =
            new ArrayList<>();

    for (PantryEvent event : outputData.getEvents()) {

      String quantity = event.getQuantity().getAmount()
              + " " + event.getQuantity().getUnit();

      HistoryState.HistoryRow row =
              new HistoryState.HistoryRow(
                      event.getOccurredAt().toString(),
                      event.getItemName(),
                      quantity,
                      event.getType().name()
              );

      historyRows.add(row);
    }

    List<HistoryState.WasteRow> wasteRows =
            new ArrayList<>();

    for (WasteStats stats : outputData.getWasteStats()) {

      String wasteRate = String.format(Locale.ROOT, "%.1f%%", stats.wasteRate() * 100);

      HistoryState.WasteRow row =
              new HistoryState.WasteRow(
                      stats.getFood(),
                      stats.getTimesPurchased(),
                      stats.getTimesUsed(),
                      stats.getTimesDiscarded(),
                      wasteRate,
                      stats.isFrequentlyWasted()
              );

      wasteRows.add(row);
    }

    HistoryState state = new HistoryState();

    state.setHistoryRows(historyRows);
    state.setWasteRows(wasteRows);
    state.setErrorMessage("");

    historyViewModel.setState(state);
    historyViewModel.notifyStateChanged();
  }

  @Override
  public void prepareFailView(String errorMessage) {

    HistoryState state = historyViewModel.getState();

    state.setErrorMessage(errorMessage);

    historyViewModel.setState(state);
    historyViewModel.notifyStateChanged();
  }
}
