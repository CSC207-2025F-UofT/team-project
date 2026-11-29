package use_case.mark_item;

import entity.EventType;
import entity.PantryEvent;
import entity.PantryItem;
import use_case.HistoryDataAccessInterface;
import use_case.PantryDataAccessInterface;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.util.UUID;

public class MarkItemInteractor implements MarkItemInputBoundary {
    private final PantryDataAccessInterface pantryDataAccessObject;
    private final MarkItemOutputBoundary markItemPresenter;
    private final HistoryDataAccessInterface historyDataAccessObject;

    public MarkItemInteractor(PantryDataAccessInterface pantryDataAccessObject,
                              MarkItemOutputBoundary markItemPresenter,
                              HistoryDataAccessInterface historyDataAccessObject) {
        this.pantryDataAccessObject = pantryDataAccessObject;
        this.markItemPresenter = markItemPresenter;
        this.historyDataAccessObject = historyDataAccessObject;
    }

    @Override
    public void execute(MarkItemInputData inputData) {
        final EventType eventType = inputData.getEventType();
        /*if (eventType != EventType.USED && eventType != EventType.DISCARDED) {
            markItemPresenter.prepareFailView("Select Used or Discarded.");
            return;
        }*/

        final String itemId = inputData.getItemId();
        if (!pantryDataAccessObject.existsById(itemId)) {
            markItemPresenter.prepareFailView("This item is no longer in the pantry.");
            return;
        }

        final PantryItem item = pantryDataAccessObject.getById(itemId);
        final PantryEvent event = new PantryEvent(
                UUID.randomUUID().toString(),
                item.getId(),
                item.getName(),
                item.getQuantity(),
                eventType,
                LocalDate.now());

        try {
            pantryDataAccessObject.deleteById(itemId);
        } catch (UncheckedIOException exception) {
            markItemPresenter.prepareFailView("Could not save the change to the pantry file.");
            return;
        }

        historyDataAccessObject.record(event);
        markItemPresenter.prepareSuccessView(eventType);
    }
}
